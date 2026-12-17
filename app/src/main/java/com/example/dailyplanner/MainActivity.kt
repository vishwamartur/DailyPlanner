package com.example.dailyplanner

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private var selectedDate = LocalDate.now()
    private var selectedDueAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(Color.rgb(250, 248, 244))
        }
        scroll.addView(content)
        setContentView(scroll)
        render()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 41)
        }
    }

    private fun render() {
        content.removeAllViews()
        text("My Daily Planner", 26, true)
        text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")), 14, false)
        button("＋ Add plan or follow-up") { showAddDialog() }
        button("Today") { selectedDate = LocalDate.now(); render() }
        button("Tomorrow") { selectedDate = LocalDate.now().plusDays(1); render() }

        section("Paint stock & order notes")
        button("＋ Add stock / order note") { showStockDialog() }
        val stockNotes = PlannerStore.allStock(this).sortedBy {
            when (it.status) { "OUT_OF_STOCK" -> 0; "LOW_STOCK" -> 1; "ORDERED" -> 2; else -> 3 }
        }
        if (stockNotes.isEmpty()) text("Track Asian Paints and Birla Opus items that are running low or need ordering.", 14, false)
        stockNotes.forEach { stock ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(Color.WHITE)
            }
            val statusLabel = when (stock.status) {
                "OUT_OF_STOCK" -> "OUT OF STOCK"
                "LOW_STOCK" -> "LOW STOCK"
                "ORDERED" -> "ORDER PLACED"
                else -> "IN STOCK"
            }
            val heading = TextView(this).apply {
                text = "${stock.brand} • ${stock.product}"
                textSize = 16f; setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(Color.rgb(35, 39, 45))
            }
            card.addView(heading)
            val details = listOf(
                stock.variant.takeIf { it.isNotBlank() }?.let { "Variant: $it" },
                stock.quantityLeft.takeIf { it.isNotBlank() }?.let { "Stock left: $it" },
                "Status: $statusLabel",
                stock.orderQuantity.takeIf { it.isNotBlank() }?.let { "Order quantity: $it" },
                stock.note.takeIf { it.isNotBlank() }?.let { "Note: $it" }
            ).filterNotNull().joinToString("\n")
            card.addView(TextView(this).apply {
                text = details; textSize = 14f; setTextColor(Color.DKGRAY); setPadding(0, 6, 0, 8)
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            if (stock.status != "ORDERED") actions.addView(Button(this@MainActivity).apply {
                text = "Mark ordered"
                setOnClickListener {
                    val updated = PlannerStore.allStock(this@MainActivity).map {
                        if (it.id == stock.id) it.copy(status = "ORDERED", updatedAt = System.currentTimeMillis()) else it
                    }
                    PlannerStore.saveStock(this@MainActivity, updated); render()
                }
            })
            actions.addView(Button(this).apply {
                text = "×"; setOnClickListener {
                    PlannerStore.saveStock(this@MainActivity, PlannerStore.allStock(this@MainActivity).filterNot { it.id == stock.id })
                    render()
                }
            })
            card.addView(actions)
            content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
        }

        section(if (selectedDate == LocalDate.now()) "Today's plans" else "Plans for ${selectedDate.format(DateTimeFormatter.ofPattern("d MMM"))}")
        val items = PlannerStore.all(this)
        val dayItems = items.filter { it.day == selectedDate.toString() && it.type == "TASK" }
        if (dayItems.isEmpty()) text("Nothing planned yet. Add your first task.", 14, false)
        dayItems.forEach { task ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val cb = CheckBox(this).apply {
                text = task.title + if (task.priority == "HIGH") "  • HIGH" else ""
                isChecked = task.done
                setOnCheckedChangeListener { _, checked ->
                    val updated = PlannerStore.all(this@MainActivity).map { if (it.id == task.id) it.copy(done = checked) else it }
                    PlannerStore.save(this@MainActivity, updated); render()
                }
            }
            row.addView(cb, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply { text = "×"; setOnClickListener { delete(task.id) } })
            content.addView(row)
            if (task.note.isNotBlank()) text(task.note, 13, false)
        }

        section("Follow-ups")
        val followups = items.filter { it.type == "FOLLOW_UP" && !it.done }.sortedBy { if (it.dueAt == 0L) Long.MAX_VALUE else it.dueAt }
        if (followups.isEmpty()) text("No pending follow-ups.", 14, false)
        followups.forEach { task ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val label = TextView(this).apply {
                text = task.title + if (task.dueAt > 0) "\nDue " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(task.dueAt)) else ""
                textSize = 14f; setTextColor(Color.DKGRAY); setPadding(4, 10, 4, 10)
            }
            row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply { text = "Done"; setOnClickListener { complete(task.id) } })
            row.addView(Button(this).apply { text = "×"; setOnClickListener { delete(task.id) } })
            content.addView(row)
        }
        section("Tomorrow preview")
        val tomorrow = items.filter { it.day == LocalDate.now().plusDays(1).toString() && it.type == "TASK" }
        text(if (tomorrow.isEmpty()) "No plans added for tomorrow." else tomorrow.joinToString("\n") { (if (it.done) "✓ " else "• ") + it.title }, 14, false)
    }

    private fun showStockDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 8, 24, 0) }
        fun field(hintText: String) = EditText(this).apply { hint = hintText }
        val brand = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Asian Paints", "Birla Opus", "Other"))
        }
        val product = field("Product name (e.g. Royale, Apex, putty)")
        val variant = field("Variant / shade / pack size")
        val quantityLeft = field("Current stock left (e.g. 2 buckets)")
        val status = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Low stock", "Out of stock", "In stock", "Order placed"))
        }
        val orderQuantity = field("Quantity to order")
        val note = field("Supplier / customer / other notes")
        box.addView(brand); box.addView(product); box.addView(variant); box.addView(quantityLeft)
        box.addView(status); box.addView(orderQuantity); box.addView(note)
        android.app.AlertDialog.Builder(this).setTitle("New stock / order note").setView(box)
            .setNegativeButton("Cancel", null).setPositiveButton("Save note") { _, _ ->
                val name = product.text.toString().trim()
                if (name.isNotEmpty()) {
                    val state = when (status.selectedItemPosition) {
                        1 -> "OUT_OF_STOCK"; 2 -> "IN_STOCK"; 3 -> "ORDERED"; else -> "LOW_STOCK"
                    }
                    PlannerStore.addStock(this, InventoryNote(
                        UUID.randomUUID().toString(), brand.selectedItem.toString(), name,
                        variant.text.toString().trim(), quantityLeft.text.toString().trim(), state,
                        orderQuantity.text.toString().trim(), note.text.toString().trim()
                    ))
                    render()
                } else Toast.makeText(this, "Enter a product name", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun showAddDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 8, 24, 0) }
        val title = EditText(this).apply { hint = "What do you need to do?" }
        val note = EditText(this).apply { hint = "Notes (optional)" }
        val type = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Plan", "Follow-up")) }
        val date = Button(this).apply { text = "Date: $selectedDate"; setOnClickListener {
            DatePickerDialog(this@MainActivity, { _, y, m, d ->
                selectedDate = LocalDate.of(y, m + 1, d); text = "Date: $selectedDate"
            }, selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth).show()
        } }
        val priority = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Normal", "High")) }
        val reminder = Button(this).apply { text = "Set reminder (optional)"; setOnClickListener {
            val now = java.util.Calendar.getInstance()
            DatePickerDialog(this@MainActivity, { _, y, m, d ->
                TimePickerDialog(this@MainActivity, { _, h, min ->
                    val c = java.util.Calendar.getInstance().apply { set(y, m, d, h, min, 0) }
                    selectedDueAt = c.timeInMillis
                    text = "Reminder: " + java.text.DateFormat.getDateTimeInstance().format(c.time)
                }, now.get(java.util.Calendar.HOUR_OF_DAY), now.get(java.util.Calendar.MINUTE), false).show()
            }, now.get(java.util.Calendar.YEAR), now.get(java.util.Calendar.MONTH), now.get(java.util.Calendar.DAY_OF_MONTH)).show()
        } }
        box.addView(title); box.addView(type); box.addView(date); box.addView(priority); box.addView(note); box.addView(reminder)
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

    private fun delete(id: String) {
        PlannerStore.save(this, PlannerStore.all(this).filterNot { it.id == id }); render()
    }
    private fun complete(id: String) {
        PlannerStore.save(this, PlannerStore.all(this).map { if (it.id == id) it.copy(done = true) else it }); render()
    }
    private fun text(value: String, size: Int, bold: Boolean) {
        content.addView(TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(Color.rgb(35, 39, 45))
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 8, 0, 8)
        })
    }
    private fun section(value: String) {
        content.addView(TextView(this).apply {
            text = value; textSize = 18f; setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.rgb(49, 82, 125)); setPadding(0, 22, 0, 8)
        })
    }
    private fun button(value: String, action: () -> Unit) {
        content.addView(Button(this).apply { text = value; setOnClickListener { action() } })
    }
}
