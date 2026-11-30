package com.ahmed.coursaty.ui

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import com.ahmed.coursaty.data.Catalog
import com.ahmed.coursaty.data.Progress
import com.ahmed.coursaty.data.Store
import java.util.Calendar

class DashboardScreen(
    private val ctx: Context,
    private val store: Store,
    private val p: Palette,
    private val openCourse: (String) -> Unit,
    private val openUrl: (String) -> Unit,
    private val goSuggestions: () -> Unit
) {
    fun build(): View {
        val courses = store.loadCourses()
        val total = courses.size
        val completed = courses.count { Progress.isCompleted(it) }
        val inProgress = courses.count { Progress.status(it) == 1 }
        val lessonsDone = courses.sumOf { it.doneLessons }
        val overall = if (total == 0) 0 else courses.sumOf { Progress.percent(it) } / total

        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 110))
        }

        col.addView(tv(ctx, "أهلًا بك في كورساتي", 15f, p.subtext))
        col.addView(tv(ctx, "واصل تعلّمك اليوم", 26f, p.text, bold = true))
        col.addView(vSpace(ctx, 16))

        // ---- stats row ----
        val stats = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 14), dp(ctx, 14), dp(ctx, 14), dp(ctx, 14))
        }
        stats.addView(statCell("كورساتي", total.toString()))
        stats.addView(statCell("قيد التعلم", inProgress.toString()))
        stats.addView(statCell("مكتملة", completed.toString()))
        stats.addView(statCell("دروس منجزة", lessonsDone.toString()))
        col.addView(stats)
        col.addView(vSpace(ctx, 14))

        // ---- overall progress card ----
        val overallCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16))
        }
        val ring = RingView(ctx, p, p.accent).apply {
            percent = overall
            layoutParams = LinearLayout.LayoutParams(dp(ctx, 84), dp(ctx, 84))
        }
        overallCard.addView(ring)
        val oc = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(ctx, 14), 0, 0, 0)
        }
        oc.addView(tv(ctx, "تقدمك الإجمالي", 17f, p.text, bold = true))
        oc.addView(tv(ctx, "متوسط إنجاز كل كورساتك المسجلة", 13f, p.subtext))
        overallCard.addView(oc)
        col.addView(overallCard)
        col.addView(vSpace(ctx, 14))

        // ---- continue learning ----
        val next = courses.filter { !Progress.isCompleted(it) }
            .maxByOrNull { it.updatedAt }
        col.addView(tv(ctx, "أكمل التعلم", 19f, p.text, bold = true))
        col.addView(vSpace(ctx, 8))
        if (next == null) {
            val empty = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                background = cardDrawable(ctx, p, 20)
                setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16))
            }
            empty.addView(tv(ctx, "لا توجد كورسات بعد", 16f, p.text, bold = true))
            empty.addView(tv(ctx, "أضف أول كورس من تبويب الاقتراحات أو من «كورساتي».", 13f, p.subtext))
            empty.addView(vSpace(ctx, 10))
            val btn = capsuleButton(ctx, p, "تصفح الاقتراحات") { goSuggestions() }
            empty.addView(btn)
            col.addView(empty)
        } else {
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                background = cardDrawable(ctx, p, 20)
                setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16))
                isClickable = true
                setOnClickListener { openCourse(next.id) }
            }
            card.addView(tv(ctx, next.title, 17f, p.text, bold = true))
            card.addView(vSpace(ctx, 4))
            val meta = if (next.totalLessons > 0)
                "أنجزت ${next.doneLessons} من ${next.totalLessons} درسًا"
            else "أنجزت ${next.doneLessons} درسًا"
            card.addView(tv(ctx, meta, 13f, p.subtext))
            card.addView(vSpace(ctx, 10))
            val bar = BarView(ctx, p, p.accent).apply {
                percent = Progress.percent(next)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 10))
            }
            card.addView(bar)
            card.addView(vSpace(ctx, 12))
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            val resume = capsuleButton(ctx, p, "استئناف الكورس") {
                if (next.link.isNotBlank()) openUrl(next.link) else openCourse(next.id)
            }
            row.addView(resume)
            row.addView(hSpace(ctx, 8))
            val details = capsuleButton(ctx, p, "التفاصيل", filled = false) { openCourse(next.id) }
            row.addView(details)
            card.addView(row)
            col.addView(card)
        }
        col.addView(vSpace(ctx, 18))

        // ---- today's suggestion (rotates daily through the catalog) ----
        col.addView(tv(ctx, "اقتراح اليوم", 19f, p.text, bold = true))
        col.addView(vSpace(ctx, 8))
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val sug = Catalog.SUGGESTIONS[day % Catalog.SUGGESTIONS.size]
        val sc = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16))
            isClickable = true
            setOnClickListener { goSuggestions() }
        }
        sc.addView(tv(ctx, sug.title, 16f, p.text, bold = true))
        sc.addView(vSpace(ctx, 4))
        sc.addView(tv(ctx, sug.description, 13f, p.subtext))
        col.addView(sc)

        return ScrollView(ctx).apply { addView(col) }
    }

    private fun statCell(label: String, value: String): View {
        val cell = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        cell.addView(tv(ctx, value, 22f, p.accentBright, bold = true, gravity = Gravity.CENTER))
        cell.addView(tv(ctx, label, 12f, p.subtext, gravity = Gravity.CENTER))
        return cell
    }

}
