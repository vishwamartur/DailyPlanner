package com.example.dailyplanner

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

/** First-run sign-in screen shown when Firebase is configured and no user is signed in. */
class FirebaseSignInActivity : Activity() {
    private lateinit var controller: FirebaseAuthController
    private lateinit var phone: EditText
    private lateinit var code: EditText
    private lateinit var verifyButton: Button
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = FirebaseAuthController(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(32), dp(28), dp(32))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(229, 235, 255), Color.rgb(245, 247, 253), Color.rgb(232, 242, 248))
            )
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), Color.rgb(222, 228, 242))
            }
            elevation = dp(4).toFloat()
        }
        val heading = TextView(this).apply {
            text = "Welcome to DailyPlanner"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(26, 35, 55))
        }
        val subtitle = TextView(this).apply {
            text = "Sign in to securely sync your plans, customer follow-ups and paint stock across devices."
            textSize = 14f
            setTextColor(Color.rgb(112, 124, 146))
            setPadding(0, dp(10), 0, dp(18))
        }
        val google = Button(this).apply {
            text = "Continue with Google"
            setOnClickListener {
                setBusy(true)
                controller.signInWithGoogle { result -> runOnUiThread {
                    setBusy(false)
                    result.onSuccess { openPlanner() }.onFailure { showError(it) }
                } }
            }
        }
        val divider = TextView(this).apply {
            text = "OR USE PHONE NUMBER"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(112, 124, 146))
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(10))
        }
        phone = EditText(this).apply {
            hint = "Phone number with country code (+91...)"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            textSize = 14f
        }
        val send = Button(this).apply {
            text = "Send verification code"
            setOnClickListener {
                setBusy(true)
                controller.sendPhoneCode(phone.text.toString(), {
                    runOnUiThread {
                        setBusy(false)
                        code.visibility = View.VISIBLE
                        verifyButton.visibility = View.VISIBLE
                        status.text = "Code sent. SMS charges may apply."
                    }
                }) { result -> runOnUiThread {
                    setBusy(false)
                    result.onFailure { showError(it) }
                } }
            }
        }
        code = EditText(this).apply {
            hint = "6-digit verification code"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            textSize = 14f
            visibility = View.GONE
        }
        verifyButton = Button(this).apply {
            text = "Verify and sign in"
            visibility = View.GONE
            setOnClickListener {
                setBusy(true)
                controller.verifyPhoneCode(code.text.toString()) { result -> runOnUiThread {
                    setBusy(false)
                    result.onSuccess { openPlanner() }.onFailure { showError(it) }
                } }
            }
        }
        status = TextView(this).apply {
            text = "Phone verification uses SMS. Standard carrier rates may apply."
            textSize = 12f
            setTextColor(Color.rgb(112, 124, 146))
            setPadding(0, dp(12), 0, 0)
        }
        listOf<View>(heading, subtitle, google, divider, phone, send, code, verifyButton, status)
            .forEach { card.addView(it) }
        root.addView(card, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun setBusy(busy: Boolean) {
        status.text = if (busy) "Please wait…" else status.text
    }

    private fun showError(error: Throwable) {
        val message = error.localizedMessage ?: "Sign-in failed. Please try again."
        status.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun openPlanner() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
