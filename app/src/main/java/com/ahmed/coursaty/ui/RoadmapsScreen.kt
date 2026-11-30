package com.ahmed.coursaty.ui

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import com.ahmed.coursaty.data.Catalog
import com.ahmed.coursaty.data.Progress
import com.ahmed.coursaty.data.Store

class RoadmapsScreen(
    private val ctx: Context,
    private val store: Store,
    private val p: Palette,
    private val openUrl: (String) -> Unit,
    private val refresh: () -> Unit
) {
    var openRoadmapId: String? = null

    fun build(): View {
        val id = openRoadmapId
        return if (id != null && Catalog.roadmapById(id) != null) buildDetail(id)
        else buildList()
    }

    private fun wrap(col: LinearLayout): ScrollView {
        col.setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 110))
        return ScrollView(ctx).apply { addView(col) }
    }

    private fun buildList(): View {
        val col = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        col.addView(tv(ctx, "مسارات منظمة بترتيب roadmap.sh — علّم على كل خطوة تنجزها، وتقدمك محفوظ على جهازك.", 13f, p.subtext))
        col.addView(vSpace(ctx, 12))
        for (rm in Catalog.ROADMAPS) {
            val checked = store.checkedSteps(rm.id)
            val pct = Progress.roadmapPercent(checked.size, rm.steps.size)
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                background = cardDrawable(ctx, p, 20)
                setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
                isClickable = true
                setOnClickListener { openRoadmapId = rm.id; refresh() }
            }
            val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val dot = View(ctx).apply {
                background = capsuleDrawable(ctx, rm.accent)
                layoutParams = LinearLayout.LayoutParams(dp(ctx, 12), dp(ctx, 12))
            }
            head.addView(dot)
            head.addView(hSpace(ctx, 10))
            val titles = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            titles.addView(tv(ctx, rm.titleAr, 17f, p.text, bold = true))
            titles.addView(tv(ctx, rm.titleEn, 12f, p.subtext))
            head.addView(titles)
            head.addView(tv(ctx, "$pct٪", 16f, p.accentBright, bold = true))
            card.addView(head)
            card.addView(vSpace(ctx, 8))
            card.addView(tv(ctx, rm.description, 13f, p.subtext))
            card.addView(vSpace(ctx, 10))
            val bar = BarView(ctx, p, rm.accent).apply {
                percent = pct
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 8))
            }
            card.addView(bar)
            card.addView(vSpace(ctx, 6))
            card.addView(tv(ctx, "أنجزت ${checked.size} من ${rm.steps.size} خطوة", 12f, p.subtext))
            col.addView(card)
            col.addView(vSpace(ctx, 12))
        }
        return wrap(col)
    }

    private fun buildDetail(id: String): View {
        val rm = Catalog.roadmapById(id)!!
        val checked = store.checkedSteps(rm.id)
        val pct = Progress.roadmapPercent(checked.size, rm.steps.size)
        val col = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

        val back = capsuleButton(ctx, p, "→ كل المسارات", filled = false) {
            openRoadmapId = null; refresh()
        }
        val backRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        backRow.addView(back)
        col.addView(backRow)
        col.addView(vSpace(ctx, 12))

        col.addView(tv(ctx, rm.titleAr, 24f, p.text, bold = true))
        col.addView(tv(ctx, rm.description, 13f, p.subtext))
        col.addView(vSpace(ctx, 10))
        val bar = BarView(ctx, p, rm.accent).apply {
            percent = pct
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 10))
        }
        col.addView(bar)
        col.addView(vSpace(ctx, 6))
        col.addView(tv(ctx, "تقدمك: $pct٪ — ${checked.size} من ${rm.steps.size} خطوة", 13f, p.subtext))
        col.addView(vSpace(ctx, 12))

        val stepsCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable(ctx, p, 20)
            setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8))
        }
        rm.steps.forEachIndexed { idx, step ->
            val cb = CheckBox(ctx).apply {
                text = "${idx + 1}. $step"
                textSize = 15f
                setTextColor(p.text)
                isChecked = checked.contains(idx)
                buttonTintList = android.content.res.ColorStateList.valueOf(rm.accent)
                setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6))
                setOnCheckedChangeListener { _, isChecked ->
                    store.setStepChecked(rm.id, idx, isChecked)
                    refresh()
                }
            }
            stepsCard.addView(cb)
            if (idx < rm.steps.size - 1) {
                val divider = View(ctx).apply {
                    setBackgroundColor(p.track)
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
                }
                stepsCard.addView(divider)
            }
        }
        col.addView(stepsCard)
        col.addView(vSpace(ctx, 14))
        val openBtn = capsuleButton(ctx, p, "فتح المسار على roadmap.sh") { openUrl(rm.link) }
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(openBtn)
        col.addView(row)
        return wrap(col)
    }
}
