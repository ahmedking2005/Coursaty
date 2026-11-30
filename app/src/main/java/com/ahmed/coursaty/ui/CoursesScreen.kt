package com.ahmed.coursaty.ui

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import com.ahmed.coursaty.data.Course
import com.ahmed.coursaty.data.Platforms
import com.ahmed.coursaty.data.Progress
import com.ahmed.coursaty.data.Store

class CoursesScreen(
    private val ctx: Context,
    private val store: Store,
    private val p: Palette,
    private val openUrl: (String) -> Unit,
    private val shareCourse: (Course) -> Unit,
    private val refresh: () -> Unit,
    private val toast: (String) -> Unit
) {
    var openCourseId: String? = null
    private var query: String = ""
    private var statusFilter: Int = -1 // -1 all, 0 not started, 1 learning, 2 done, 3 favourites
    private var platformFilter: String? = null
    private var searchField: EditText? = null

    fun build(): View {
        val id = openCourseId
        val course = id?.let { cid -> store.loadCourses().firstOrNull { it.id == cid } }
        if (id != null && course != null) return buildDetail(course)
        openCourseId = null
        return buildList()
    }

    private fun buildList(): View {
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 110))
        }

        // search (state kept in this screen instance; text restored on rebuild)
        val search = EditText(ctx).apply {
            hint = "ابحث في كورساتك…"
            setText(query)
            setSelection(query.length)
            textSize = 15f
            setTextColor(p.text)
            setHintTextColor(p.subtext)
            background = cardDrawable(ctx, p, 16)
            setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10))
            isSingleLine = true
            addTextChangedListener(object : android.text.TextWatcher {
                override fun afterTextChanged(s: android.text.Editable?) {
                    val newQ = s?.toString() ?: ""
                    if (newQ != query) {
                        query = newQ
                        refresh()
                        searchField?.requestFocus()
                    }
                }
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
        }
        searchField = search
        col.addView(search)
        col.addView(vSpace(ctx, 10))

        // status chips
        val chips = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(chip("الكل", statusFilter == -1) { statusFilter = -1; refresh() })
        chips.addView(hSpace(ctx, 6))
        chips.addView(chip("قيد التعلم", statusFilter == 1) { statusFilter = 1; refresh() })
        chips.addView(hSpace(ctx, 6))
        chips.addView(chip("مكتملة", statusFilter == 2) { statusFilter = 2; refresh() })
        chips.addView(hSpace(ctx, 6))
        chips.addView(chip("★ المفضلة", statusFilter == 3) { statusFilter = 3; refresh() })
        col.addView(chips)
        col.addView(vSpace(ctx, 8))

        // platform chips
        val pchips = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        pchips.addView(chip("كل المنصات", platformFilter == null) { platformFilter = null; refresh() })
        pchips.addView(hSpace(ctx, 6))
        pchips.addView(chip("يوتيوب", platformFilter == Platforms.YOUTUBE) { platformFilter = Platforms.YOUTUBE; refresh() })
        pchips.addView(hSpace(ctx, 6))
        pchips.addView(chip("freeCodeCamp", platformFilter == Platforms.FREECODECAMP) { platformFilter = Platforms.FREECODECAMP; refresh() })
        pchips.addView(hSpace(ctx, 6))
        pchips.addView(chip("roadmap.sh", platformFilter == Platforms.ROADMAP) { platformFilter = Platforms.ROADMAP; refresh() })
        col.addView(pchips)
        col.addView(vSpace(ctx, 12))

        val addRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        addRow.addView(capsuleButton(ctx, p, "+ إضافة كورس") { showCourseForm(null) })
        col.addView(addRow)
        col.addView(vSpace(ctx, 14))

        val all = store.loadCourses()
        val filtered = all.filter { c ->
            (query.isBlank() || c.title.contains(query, ignoreCase = true)) &&
                (platformFilter == null || c.platform == platformFilter) &&
                when (statusFilter) {
                    -1 -> true
                    3 -> c.favourite
                    else -> Progress.status(c) == statusFilter
                }
        }
        if (filtered.isEmpty()) {
            col.addView(tv(ctx, if (all.isEmpty()) "لا توجد كورسات بعد — أضف أول كورس أو اختر من الاقتراحات." else "لا نتائج مطابقة للبحث أو التصفية.", 14f, p.subtext))
        }
        for (c in filtered) {
            col.addView(courseCard(c))
            col.addView(vSpace(ctx, 12))
        }
        return ScrollView(ctx).apply { addView(col) }
    }

    private fun courseCard(c: Course): View {
        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
            isClickable = true
            setOnClickListener { openCourseId = c.id; refresh() }
        }
        val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val title = tv(ctx, c.title, 16f, p.text, bold = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        head.addView(title)
        head.addView(tv(ctx, if (c.favourite) "★" else "☆", 20f, if (c.favourite) android.graphics.Color.rgb(245, 176, 0) else p.subtext))
        card.addView(head)
        card.addView(vSpace(ctx, 4))
        val meta = "${Platforms.label(c.platform)} • ${Progress.statusLabel(c)}" +
            if (c.totalLessons > 0) " • ${c.doneLessons}/${c.totalLessons} درسًا" else " • ${c.doneLessons} درسًا منجزًا"
        card.addView(tv(ctx, meta, 12f, p.subtext))
        card.addView(vSpace(ctx, 10))
        val bar = BarView(ctx, p, p.accent).apply {
            percent = Progress.percent(c)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 8))
        }
        card.addView(bar)
        card.addView(vSpace(ctx, 12))
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(capsuleButton(ctx, p, "أنجزت درسًا +١") {
            c.doneLessons += 1
            if (c.totalLessons > 0 && c.doneLessons > c.totalLessons) c.doneLessons = c.totalLessons
            store.updateCourse(c)
            refresh()
        })
        if (c.link.isNotBlank()) {
            row.addView(hSpace(ctx, 8))
            row.addView(capsuleButton(ctx, p, "فتح", filled = false) { openUrl(c.link) })
        }
        card.addView(row)
        return card
    }

    private fun buildDetail(c: Course): View {
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 110))
        }
        val backRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        backRow.addView(capsuleButton(ctx, p, "→ كل كورساتي", filled = false) { openCourseId = null; refresh() })
        col.addView(backRow)
        col.addView(vSpace(ctx, 12))

        col.addView(tv(ctx, c.title, 23f, p.text, bold = true))
        col.addView(vSpace(ctx, 4))
        col.addView(tv(ctx, "${Platforms.label(c.platform)} • ${Progress.statusLabel(c)}", 13f, p.accentBright, bold = true))
        col.addView(vSpace(ctx, 12))

        val progCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
        }
        val pct = Progress.percent(c)
        val ptxt = if (c.totalLessons > 0) "أنجزت ${c.doneLessons} من ${c.totalLessons} درسًا — $pct٪"
        else "أنجزت ${c.doneLessons} درسًا"
        progCard.addView(tv(ctx, ptxt, 15f, p.text, bold = true))
        progCard.addView(vSpace(ctx, 10))
        val bar = BarView(ctx, p, p.accent).apply {
            percent = pct
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 10))
        }
        progCard.addView(bar)
        progCard.addView(vSpace(ctx, 12))
        val prow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        prow.addView(capsuleButton(ctx, p, "أنجزت درسًا +١") {
            c.doneLessons += 1
            if (c.totalLessons > 0 && c.doneLessons > c.totalLessons) c.doneLessons = c.totalLessons
            store.updateCourse(c); refresh()
        })
        if (c.doneLessons > 0) {
            prow.addView(hSpace(ctx, 8))
            prow.addView(capsuleButton(ctx, p, "تراجع −١", filled = false) {
                c.doneLessons = (c.doneLessons - 1).coerceAtLeast(0)
                if (c.completed && c.totalLessons > 0 && c.doneLessons < c.totalLessons) c.completed = false
                store.updateCourse(c); refresh()
            })
        }
        progCard.addView(prow)
        col.addView(progCard)
        col.addView(vSpace(ctx, 12))

        // actions
        val actions = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        if (c.link.isNotBlank()) {
            actions.addView(actionRow("فتح الكورس في مصدره") { openUrl(c.link) })
            actions.addView(vSpace(ctx, 8))
        }
        actions.addView(actionRow(if (c.favourite) "★ إزالة من المفضلة" else "☆ إضافة إلى المفضلة") {
            c.favourite = !c.favourite; store.updateCourse(c); refresh()
        })
        actions.addView(vSpace(ctx, 8))
        actions.addView(actionRow(if (Progress.isCompleted(c)) "وضع علامة: غير مكتمل" else "وضع علامة: مكتمل") {
            c.completed = !Progress.isCompleted(c)
            if (c.completed && c.totalLessons > 0) c.doneLessons = c.totalLessons
            store.updateCourse(c); refresh()
        })
        actions.addView(vSpace(ctx, 8))
        if (c.link.isNotBlank()) {
            actions.addView(actionRow("مشاركة الكورس") { shareCourse(c) })
            actions.addView(vSpace(ctx, 8))
        }
        actions.addView(actionRow("تعديل بيانات الكورس") { showCourseForm(c) })
        actions.addView(vSpace(ctx, 8))
        actions.addView(actionRow("حذف الكورس") {
            AlertDialog.Builder(ctx)
                .setTitle("حذف الكورس")
                .setMessage("سيُحذف «${c.title}» وملاحظاته نهائيًا من جهازك.")
                .setPositiveButton("حذف") { _, _ ->
                    store.deleteCourse(c.id)
                    openCourseId = null
                    toast("حُذف الكورس")
                    refresh()
                }
                .setNegativeButton("إلغاء", null)
                .show()
        })
        col.addView(actions)
        col.addView(vSpace(ctx, 16))

        // notes
        col.addView(tv(ctx, "ملاحظاتي أثناء الكورس", 17f, p.text, bold = true))
        col.addView(vSpace(ctx, 8))
        val notes = EditText(ctx).apply {
            setText(c.notes)
            hint = "اكتب ملاحظاتك هنا أثناء متابعة الكورس…"
            textSize = 15f
            setTextColor(p.text)
            setHintTextColor(p.subtext)
            background = cardDrawable(ctx, p, 16)
            setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12))
            minLines = 4
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        col.addView(notes)
        col.addView(vSpace(ctx, 10))
        val saveRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        saveRow.addView(capsuleButton(ctx, p, "حفظ الملاحظات") {
            c.notes = notes.text.toString()
            store.updateCourse(c)
            toast("حُفظت الملاحظات")
        })
        col.addView(saveRow)

        return ScrollView(ctx).apply { addView(col) }
    }

    private fun actionRow(label: String, onClick: () -> Unit): View =
        tv(ctx, label, 15f, p.text, gravity = Gravity.START).apply {
            background = cardDrawable(ctx, p, 16)
            setPadding(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13))
            isClickable = true
            setOnClickListener { onClick() }
        }

    private fun chip(label: String, selected: Boolean, onClick: () -> Unit): View =
        tv(ctx, label, 13f, if (selected) android.graphics.Color.WHITE else p.text, bold = selected, gravity = Gravity.CENTER).apply {
            background = capsuleDrawable(ctx, if (selected) p.accent else p.chipBg, if (selected) null else p.stroke)
            setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8))
            isClickable = true
            setOnClickListener { onClick() }
        }

    /** Add (existing == null) or edit a course. */
    fun showCourseForm(existing: Course?) {
        val form = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(ctx, 20), dp(ctx, 10), dp(ctx, 20), 0)
        }
        val titleIn = EditText(ctx).apply {
            hint = "اسم الكورس"
            setText(existing?.title ?: "")
            isSingleLine = true
        }
        val platformIn = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, Platforms.labels())
            setSelection(Platforms.ALL.indexOf(existing?.platform ?: Platforms.YOUTUBE).coerceAtLeast(0))
        }
        val linkIn = EditText(ctx).apply {
            hint = "رابط الكورس (اختياري)"
            setText(existing?.link ?: "")
            isSingleLine = true
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }
        val totalIn = EditText(ctx).apply {
            hint = "عدد الدروس الكلي (0 = غير محدد)"
            setText((existing?.totalLessons ?: 0).toString())
            inputType = InputType.TYPE_CLASS_NUMBER
            isSingleLine = true
        }
        val doneIn = EditText(ctx).apply {
            hint = "الدروس المنجزة"
            setText((existing?.doneLessons ?: 0).toString())
            inputType = InputType.TYPE_CLASS_NUMBER
            isSingleLine = true
        }
        form.addView(titleIn); form.addView(platformIn); form.addView(linkIn)
        form.addView(totalIn); form.addView(doneIn)

        AlertDialog.Builder(ctx)
            .setTitle(if (existing == null) "إضافة كورس" else "تعديل الكورس")
            .setView(form)
            .setPositiveButton("حفظ") { _, _ ->
                val title = titleIn.text.toString().trim()
                if (title.isBlank()) {
                    toast("اكتب اسم الكورس أولًا")
                    return@setPositiveButton
                }
                val total = totalIn.text.toString().toIntOrNull()?.coerceAtLeast(0) ?: 0
                var done = doneIn.text.toString().toIntOrNull()?.coerceAtLeast(0) ?: 0
                if (total > 0 && done > total) done = total
                val platform = Platforms.fromLabel(platformIn.selectedItem?.toString() ?: "يوتيوب")
                if (existing == null) {
                    val c = Course(
                        id = Store.newId(), title = title, platform = platform,
                        link = linkIn.text.toString().trim(),
                        totalLessons = total, doneLessons = done,
                        updatedAt = System.currentTimeMillis()
                    )
                    store.addCourse(c)
                    toast("أُضيف الكورس")
                } else {
                    existing.title = title
                    existing.platform = platform
                    existing.link = linkIn.text.toString().trim()
                    existing.totalLessons = total
                    existing.doneLessons = done
                    store.updateCourse(existing)
                    toast("حُفظت التعديلات")
                }
                refresh()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
