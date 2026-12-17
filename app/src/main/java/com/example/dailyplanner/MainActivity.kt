package com.example.dailyplanner

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.UUID
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

/**
 * DailyPlanner's native glass dashboard.
 * Uses platform widgets and guarded APIs so the experience remains usable on API 26+.
 */
class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var scroll: ScrollView
    private var selectedDate = LocalDate.now()
    private var selectedDueAt = 0L

    private val ink = Color.rgb(26, 35, 55)
    private val muted = Color.rgb(112, 124, 146)
    private val accent = Color.rgb(91, 95, 232)
    private val canvas = Color.rgb(239, 243, 252)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isNotEmpty() && FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, FirebaseSignInActivity::class.java))
            finish()
            return
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        requestNotificationPermission()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(229, 235, 255), Color.rgb(245, 247, 253), Color.rgb(232, 242, 248))
            )
        }
        scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(36))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        setContentView(root)
        render()
        if (FirebaseApp.getApps(this).isNotEmpty() && FirebaseAuth.getInstance().currentUser != null) {
            FirebaseCloudStore.syncLocalData(this) { result ->
                runOnUiThread {
                    result.onFailure {
                        Toast.makeText(this, "Cloud sync unavailable. Your local data is still available.", Toast.LENGTH_LONG).show()
                    }
                    render()
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 41)
        }
    }

    private fun render() {
        content.removeAllViews()
        val today = LocalDate.now()
        val tasks = PlannerStore.all(this)
        val todayTasks = tasks.filter { it.day == today.toString() && it.type == "TASK" }
        val completed = todayTasks.count { it.done }
        val pendingFollowups = tasks.count { it.type == "FOLLOW_UP" && !it.done }
        val stock = PlannerStore.allStock(this)
        val needsOrder = stock.count { it.status == "LOW_STOCK" || it.status == "OUT_OF_STOCK" }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        label(brand, "DAILY PLANNER", 11, accent, true, 1)
        label(brand, today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), 14, muted, false, 2)
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val avatar = TextView(this).apply {
            text = "DP"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(114, 121, 247), Color.rgb(77, 86, 207))).apply { cornerRadius = dp(18).toFloat() }
        }
        top.addView(avatar, LinearLayout.LayoutParams(dp(46), dp(46)))
        content.addView(top)
        space(22)

        val hero = glassCard(24, Color.argb(238, 255, 255, 255))
        hero.background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(87, 96, 225), Color.rgb(119, 126, 242), Color.rgb(91, 157, 207))).apply {
            cornerRadius = dp(26).toFloat()
            setStroke(dp(1), Color.argb(100, 255, 255, 255))
        }
        label(hero, "YOUR DAY, IN CONTROL", 10, Color.argb(210, 255, 255, 255), true, 2)
        label(hero, "Make today count.", 26, Color.WHITE, true, 3)
        label(hero, if (todayTasks.isEmpty()) "A fresh start. Add your first plan." else "$completed of ${todayTasks.size} tasks completed today",
            14, Color.argb(225, 255, 255, 255), false, 8)
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = maxOf(1, todayTasks.size)
            progress = completed
            progressTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.argb(75, 255, 255, 255))
        }
        hero.addView(progress, LinearLayout.LayoutParams(-1, dp(7)).apply { topMargin = dp(8) })
        content.addView(hero)
        space(14)

        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metric(metrics, "${todayTasks.size}", "Today's tasks", Color.rgb(93, 99, 224))
        metric(metrics, "$pendingFollowups", "Follow-ups", Color.rgb(28, 151, 137))
        metric(metrics, "$needsOrder", "Need ordering", Color.rgb(226, 139, 61))
        content.addView(metrics)
        space(22)

        val actionRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        actionButton(actionRow, "＋  Add plan", true) { showAddDialog() }
        actionButton(actionRow, "＋  Quick stock note", false) { showStockDialog() }
        content.addView(actionRow)
        space(24)

        sectionHeader("Your schedule", "Plan one step at a time")
        val dateRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        dateChip(dateRow, "Today", selectedDate == today) { selectedDate = today; render() }
        dateChip(dateRow, "Tomorrow", selectedDate == today.plusDays(1)) { selectedDate = today.plusDays(1); render() }
        dateChip(dateRow, "Choose date", selectedDate != today && selectedDate != today.plusDays(1)) {
            DatePickerDialog(this, { _, y, m, d -> selectedDate = LocalDate.of(y, m + 1, d); render() },
                selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth).show()
        }
        content.addView(dateRow)
        space(10)

        val dayItems = tasks.filter { it.day == selectedDate.toString() && it.type == "TASK" }
        if (dayItems.isEmpty()) emptyCard("Nothing on the schedule", "Add a task and give your day a clear direction.")
        dayItems.forEach { task ->
            val card = glassCard()
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val check = CheckBox(this).apply {
                isChecked = task.done
                buttonTintList = android.content.res.ColorStateList.valueOf(if (task.done) Color.rgb(43, 169, 137) else accent)
                setOnCheckedChangeListener { _, checked ->
                    PlannerStore.save(this@MainActivity, PlannerStore.all(this@MainActivity).map {
                        if (it.id == task.id) it.copy(done = checked) else it
                    })
                    render()
                }
            }
            row.addView(check)
            val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            label(details, task.title, 15, if (task.done) muted else ink, true, 2)
            if (task.note.isNotBlank()) label(details, task.note, 12, muted, false, 0)
            row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
            if (task.priority == "HIGH") smallTag(row, "HIGH", Color.rgb(209, 93, 99))
            textAction(row, "×") { delete(task.id) }
            card.addView(row)
            content.addView(card, bottomSpace())
        }

        space(18)
        sectionHeader("Follow-ups", "Keep every conversation moving")
        val followups = tasks.filter { it.type == "FOLLOW_UP" && !it.done }
            .sortedBy { if (it.dueAt == 0L) Long.MAX_VALUE else it.dueAt }
        if (followups.isEmpty()) emptyCard("You're all caught up", "Pending reminders and customer follow-ups will appear here.")
        followups.forEach { task ->
            val card = glassCard()
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            label(info, task.title, 14, ink, true, 2)
            if (task.dueAt > 0) label(info, "Due " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(task.dueAt)),
                11, muted, false, 0)
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            textAction(row, "Done") { complete(task.id) }
            textAction(row, "×") { delete(task.id) }
            card.addView(row)
            content.addView(card, bottomSpace())
        }

        space(18)
        sectionHeader("Paint stock & orders", "Know what needs replenishing")
        val stockNotes = stock.sortedBy {
            when (it.status) { "OUT_OF_STOCK" -> 0; "LOW_STOCK" -> 1; "ORDERED" -> 2; else -> 3 }
        }
        if (stockNotes.isEmpty()) emptyCard("Your stock list starts here", "Track Asian Paints, Birla Opus and other products that need reordering.")
        stockNotes.forEach { item ->
            val card = glassCard(14)
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            label(info, item.product, 15, ink, true, 3)
            val detail = buildString {
                append(item.brand)
                if (item.variant.isNotBlank()) append(" · ").append(item.variant)
                if (item.quantityLeft.isNotBlank()) append(" · Left: ").append(item.quantityLeft)
            }
            label(info, detail, 11, muted, false, 0)
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val status = when (item.status) {
                "OUT_OF_STOCK" -> "OUT"
                "LOW_STOCK" -> "LOW"
                "ORDERED" -> "ORDERED"
                else -> "IN STOCK"
            }
            smallTag(row, status, when (item.status) {
                "OUT_OF_STOCK" -> Color.rgb(204, 76, 83)
                "LOW_STOCK" -> Color.rgb(218, 135, 48)
                "ORDERED" -> Color.rgb(54, 135, 170)
                else -> Color.rgb(39, 148, 119)
            })
            card.addView(row)
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            if (item.status != "ORDERED") textAction(actions, "✓ Ordered") {
                PlannerStore.saveStock(this@MainActivity, PlannerStore.allStock(this@MainActivity).map {
                    if (it.id == item.id) it.copy(status = "ORDERED", updatedAt = System.currentTimeMillis()) else it
                })
                render()
            }
            textAction(actions, "Delete") {
                PlannerStore.saveStock(this@MainActivity, PlannerStore.allStock(this@MainActivity).filterNot { it.id == item.id })
                render()
            }
            card.addView(actions)
            content.addView(card, bottomSpace())
        }
        space(24)
        label(content, "DAILY PLANNER  ·  SIMPLE DAYS, CLEAR MINDS", 10, muted, true, 8)
    }

    /**
     * Fast stock note: only product, brand and status are required.
     * Extra details stay hidden until the user asks for them.
     */
    private fun showStockDialog() {
        val box = dialogContainer()
        label(box, "Just add what is running low. You can add details later.", 12, muted, false, 10)

        val product = field("Product name (e.g. Royale, Apex, putty)")
        val brand = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Asian Paints", "Birla Opus", "Other"))
        }
        val status = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Running low", "Out of stock", "Order placed", "In stock"))
        }

        val moreToggle = CheckBox(this).apply {
            text = "Add more details (optional)"
            textSize = 13f
            setTextColor(ink)
        }
        val extra = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        val variant = field("Shade / pack size (optional)")
        val quantityLeft = field("How much stock is left? (optional)")
        val orderQuantity = field("How much to order? (optional)")
        val note = field("Supplier or other note (optional)")
        listOf<View>(variant, quantityLeft, orderQuantity, note).forEach { extra.addView(it) }
        moreToggle.setOnCheckedChangeListener { _, checked ->
            extra.visibility = if (checked) View.VISIBLE else View.GONE
        }

        label(box, "PRODUCT", 10, muted, true, 2)
        box.addView(product)
        label(box, "BRAND", 10, muted, true, 2)
        box.addView(brand)
        label(box, "STATUS", 10, muted, true, 2)
        box.addView(status)
        box.addView(moreToggle)
        box.addView(extra)

        android.app.AlertDialog.Builder(this)
            .setTitle("Quick stock note")
            .setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val name = product.text.toString().trim()
                        if (name.isEmpty()) {
                            product.error = "Enter a product name"
                            product.requestFocus()
                            return@setOnClickListener
                        }
                        val state = when (status.selectedItemPosition) {
                            1 -> "OUT_OF_STOCK"
                            2 -> "ORDERED"
                            3 -> "IN_STOCK"
                            else -> "LOW_STOCK"
                        }
                        PlannerStore.addStock(this, InventoryNote(
                            UUID.randomUUID().toString(),
                            brand.selectedItem.toString(),
                            name,
                            variant.text.toString().trim(),
                            quantityLeft.text.toString().trim(),
                            state,
                            orderQuantity.text.toString().trim(),
                            note.text.toString().trim()
                        ))
                        dialog.dismiss()
                        render()
                    }
                }
                dialog.show()
            }
    }

    private fun showAddDialog() {
        val box = dialogContainer()
        val title = field("What do you need to do?")
        val note = field("Notes (optional)")
        val type = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Plan", "Follow-up"))
        }
        val date = Button(this).apply {
            text = "Date: $selectedDate"
            setOnClickListener {
                DatePickerDialog(this@MainActivity, { _, y, m, d ->
                    selectedDate = LocalDate.of(y, m + 1, d); text = "Date: $selectedDate"
                }, selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth).show()
            }
        }
        val priority = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Normal", "High"))
        }
        val reminder = Button(this).apply {
            text = "Set reminder (optional)"
            setOnClickListener {
                val now = Calendar.getInstance()
                DatePickerDialog(this@MainActivity, { _, y, m, d ->
                    TimePickerDialog(this@MainActivity, { _, h, min ->
                        val c = Calendar.getInstance().apply { set(y, m, d, h, min, 0) }
                        selectedDueAt = c.timeInMillis
                        text = "Reminder: " + java.text.DateFormat.getDateTimeInstance().format(c.time)
                    }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show()
                }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        listOf<View>(title, type, date, priority, note, reminder).forEach { box.addView(it) }
        android.app.AlertDialog.Builder(this).setTitle("Add to planner").setView(box)
            .setNegativeButton("Cancel", null).setPositiveButton("Save") { _, _ ->
                val value = title.text.toString().trim()
                if (value.isNotEmpty()) {
                    val kind = if (type.selectedItemPosition == 1) "FOLLOW_UP" else "TASK"
                    PlannerStore.add(this, value, selectedDate, kind,
                        if (priority.selectedItemPosition == 1) "HIGH" else "NORMAL", selectedDueAt, note.text.toString())
                    if (selectedDueAt > System.currentTimeMillis()) ReminderScheduler.schedule(this, value, selectedDueAt)
                    selectedDate = LocalDate.now()
                    selectedDueAt = 0L
                    render()
                }
            }.show()
    }

    private fun dialogContainer() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(8), dp(22), 0)
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText
        textSize = 14f
        setPadding(dp(12), dp(10), dp(12), dp(10))
    }

    private fun sectionHeader(title: String, subtitle: String) {
        label(content, title, 19, ink, true, 2)
        label(content, subtitle, 12, muted, false, 10)
    }

    private fun metric(parent: LinearLayout, value: String, caption: String, color: Int) {
        val card = glassCard(14)
        label(card, value, 23, color, true, 1)
        label(card, caption, 10, muted, true, 0)
        parent.addView(card, LinearLayout.LayoutParams(0, dp(82), 1f).apply {
            if (parent.childCount > 0) marginStart = dp(8)
            marginEnd = dp(2)
        })
    }

    private fun dateChip(parent: LinearLayout, title: String, active: Boolean, click: () -> Unit) {
        val chip = TextView(this).apply {
            text = title
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setTextColor(if (active) Color.WHITE else ink)
            background = rounded(if (active) accent else Color.argb(150, 255, 255, 255), 18,
                if (active) accent else Color.argb(180, 255, 255, 255))
            setOnClickListener { click() }
        }
        parent.addView(chip, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(8) })
    }

    private fun actionButton(parent: LinearLayout, title: String, primary: Boolean, click: () -> Unit) {
        val button = TextView(this).apply {
            text = title
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(14), dp(15), dp(14))
            setTextColor(if (primary) Color.WHITE else accent)
            background = rounded(if (primary) accent else Color.argb(180, 255, 255, 255), 16,
                if (primary) accent else Color.argb(220, 255, 255, 255))
            elevation = dp(2).toFloat()
            setOnClickListener { click() }
        }
        parent.addView(button, LinearLayout.LayoutParams(0, -2, 1f).apply {
            if (parent.childCount > 0) marginStart = dp(10)
        })
    }

    private fun glassCard(padding: Int = 16, fill: Int = Color.argb(205, 255, 255, 255)) =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
            background = rounded(fill, 20, Color.argb(210, 255, 255, 255))
            elevation = dp(3).toFloat()
        }

    private fun emptyCard(title: String, subtitle: String) {
        val card = glassCard()
        label(card, title, 14, ink, true, 4)
        label(card, subtitle, 12, muted, false, 0)
        content.addView(card)
    }

    private fun smallTag(parent: LinearLayout, value: String, color: Int) {
        val tag = TextView(this).apply {
            text = value
            textSize = 9f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = rounded(Color.argb(24, Color.red(color), Color.green(color), Color.blue(color)), 10,
                Color.argb(35, Color.red(color), Color.green(color), Color.blue(color)))
        }
        parent.addView(tag)
    }

    private fun textAction(parent: LinearLayout, value: String, click: () -> Unit) {
        val action = TextView(this).apply {
            text = value
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(accent)
            setPadding(dp(9), dp(8), dp(9), dp(8))
            setOnClickListener { click() }
        }
        parent.addView(action)
    }

    private fun label(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean, bottom: Int) {
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
            setLineSpacing(dp(2).toFloat(), 1f)
        }
        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(bottom) })
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun space(height: Int) {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun bottomSpace() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun delete(id: String) {
        PlannerStore.save(this, PlannerStore.all(this).filterNot { it.id == id })
        render()
    }

    private fun complete(id: String) {
        PlannerStore.save(this, PlannerStore.all(this).map { if (it.id == id) it.copy(done = true) else it })
        render()
    }
}
