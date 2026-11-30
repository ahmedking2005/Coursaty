package com.ahmed.coursaty.ui

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import com.ahmed.coursaty.data.Catalog
import com.ahmed.coursaty.data.Course
import com.ahmed.coursaty.data.Platforms
import com.ahmed.coursaty.data.Store

class SuggestionsScreen(
    private val ctx: Context,
    private val store: Store,
    private val p: Palette,
    private val openUrl: (String) -> Unit,
    private val refresh: () -> Unit,
    private val toast: (String) -> Unit
) {
    /** null = all sources. */
    var sourceFilter: String? = null

    fun build(): View {
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 110))
        }
        col.addView(tv(ctx, "اقتراحات حقيقية بروابط رسمية من roadmap.sh و freeCodeCamp ويوتيوب. أضف أي اقتراح إلى كورساتك بضغطة واحدة.", 13f, p.subtext))
        col.addView(vSpace(ctx, 12))

        // source filter chips
        val chips = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(chip("الكل", sourceFilter == null) { sourceFilter = null; refresh() })
        chips.addView(hSpace(ctx, 8))
        chips.addView(chip("roadmap.sh", sourceFilter == Platforms.ROADMAP) { sourceFilter = Platforms.ROADMAP; refresh() })
        chips.addView(hSpace(ctx, 8))
        chips.addView(chip("freeCodeCamp", sourceFilter == Platforms.FREECODECAMP) { sourceFilter = Platforms.FREECODECAMP; refresh() })
        chips.addView(hSpace(ctx, 8))
        chips.addView(chip("يوتيوب", sourceFilter == Platforms.YOUTUBE) { sourceFilter = Platforms.YOUTUBE; refresh() })
        col.addView(chips)
        col.addView(vSpace(ctx, 14))

        val mine = store.loadCourses()
        val myLinks = mine.map { it.link }.toSet()
        val items = Catalog.SUGGESTIONS.filter { sourceFilter == null || it.source == sourceFilter }
        for (sug in items) {
            val added = myLinks.contains(sug.link)
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                background = cardDrawable(ctx, p, 20)
                setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
            }
            card.addView(tv(ctx, sug.title, 16f, p.text, bold = true))
            card.addView(vSpace(ctx, 4))
            val meta = StringBuilder()
            meta.append(Platforms.label(sug.source)).append(" • ").append(sug.level)
            if (sug.hours > 0) meta.append(" • حوالي ").append(sug.hours).append(" ساعة")
            card.addView(tv(ctx, meta.toString(), 12f, p.accentBright, bold = true))
            card.addView(vSpace(ctx, 4))
            card.addView(tv(ctx, sug.description, 13f, p.subtext))
            card.addView(vSpace(ctx, 10))
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            if (added) {
                row.addView(capsuleButton(ctx, p, "✓ في كورساتك", filled = false) { })
            } else {
                row.addView(capsuleButton(ctx, p, "+ أضف إلى كورساتي") {
                    store.addCourse(
                        Course(
                            id = Store.newId(),
                            title = sug.title,
                            platform = sug.source,
                            link = sug.link,
                            totalLessons = sug.suggestedLessons,
                            doneLessons = 0,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    toast("أُضيف «${sug.title}» إلى كورساتك")
                    refresh()
                })
            }
            row.addView(hSpace(ctx, 8))
            row.addView(capsuleButton(ctx, p, "فتح المصدر", filled = false) { openUrl(sug.link) })
            card.addView(row)
            col.addView(card)
            col.addView(vSpace(ctx, 12))
        }
        return ScrollView(ctx).apply { addView(col) }
    }

    private fun chip(label: String, selected: Boolean, onClick: () -> Unit): View =
        tv(ctx, label, 13f, if (selected) android.graphics.Color.WHITE else p.text, bold = selected, gravity = android.view.Gravity.CENTER).apply {
            background = capsuleDrawable(ctx, if (selected) p.accent else p.chipBg, if (selected) null else p.stroke)
            setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8))
            isClickable = true
            setOnClickListener { onClick() }
        }
}
