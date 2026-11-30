package com.ahmed.coursaty

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.ahmed.coursaty.data.Course
import com.ahmed.coursaty.data.Store
import com.ahmed.coursaty.ui.CoursesScreen
import com.ahmed.coursaty.ui.DashboardScreen
import com.ahmed.coursaty.ui.GlowView
import com.ahmed.coursaty.ui.Palette
import com.ahmed.coursaty.ui.RoadmapsScreen
import com.ahmed.coursaty.ui.SuggestionsScreen
import com.ahmed.coursaty.ui.capsuleButton
import com.ahmed.coursaty.ui.cardDrawable
import com.ahmed.coursaty.ui.dp
import com.ahmed.coursaty.ui.tv

class MainActivity : Activity() {

    private lateinit var store: Store
    private lateinit var p: Palette
    private var tab: Int = 0

    private lateinit var contentBox: FrameLayout
    private lateinit var titleView: android.widget.TextView
    private lateinit var themeBtn: android.widget.TextView
    private lateinit var barItems: List<LinearLayout>

    private val dashboard by lazy {
        DashboardScreen(this, store, p,
            openCourse = { id -> courses.openCourseId = id; showTab(2) },
            openUrl = { openUrl(it) },
            goSuggestions = { showTab(3) })
    }
    private val roadmaps by lazy {
        RoadmapsScreen(this, store, p, openUrl = { openUrl(it) }, refresh = { rebuildContent() })
    }
    private val courses by lazy {
        CoursesScreen(this, store, p,
            openUrl = { openUrl(it) },
            shareCourse = { shareCourse(it) },
            refresh = { rebuildContent() },
            toast = { toast(it) })
    }
    private val suggestions by lazy {
        SuggestionsScreen(this, store, p,
            openUrl = { openUrl(it) },
            refresh = { rebuildContent() },
            toast = { toast(it) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        p = resolvePalette()
        buildUi()
        showTab(0)
    }

    private fun resolvePalette(): Palette {
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val dark = when (store.themeMode) {
            1 -> false
            2 -> true
            else -> systemDark
        }
        return Palette(dark)
    }

    private fun buildUi() {
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        if (!p.dark) {
            window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }

        val root = FrameLayout(this)
        root.addView(GlowView(this, p), FrameLayout.LayoutParams(-1, -1))

        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        // header: large title + theme capsule
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(this@MainActivity, 20), dp(this@MainActivity, 40), dp(this@MainActivity, 20), dp(this@MainActivity, 8))
        }
        titleView = tv(this, "الرئيسية", 30f, p.text, bold = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        header.addView(titleView)
        themeBtn = capsuleButton(this, p, themeLabel(), filled = false) { cycleTheme() }
        header.addView(themeBtn)
        column.addView(header)

        contentBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        column.addView(contentBox)
        root.addView(column, FrameLayout.LayoutParams(-1, -1))

        // floating glass bottom bar — exactly 4 destinations (checklist §أ: ≤5)
        val barWrap = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
                setMargins(dp(this@MainActivity, 16), 0, dp(this@MainActivity, 16), dp(this@MainActivity, 14))
            }
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = cardDrawable(this@MainActivity, p, 28)
            setPadding(dp(this@MainActivity, 8), dp(this@MainActivity, 8), dp(this@MainActivity, 8), dp(this@MainActivity, 8))
            elevation = dp(this@MainActivity, 10).toFloat()
        }
        val labels = listOf("الرئيسية", "المسارات", "كورساتي", "الاقتراحات")
        val icons = listOf(R.drawable.ic_tab_home, R.drawable.ic_tab_road, R.drawable.ic_tab_book, R.drawable.ic_tab_spark)
        barItems = labels.mapIndexed { i, label ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(0, dp(this@MainActivity, 6), 0, dp(this@MainActivity, 6))
                isClickable = true
                setOnClickListener { showTab(i) }
            }
            val iv = ImageView(this).apply {
                setImageResource(icons[i])
                layoutParams = LinearLayout.LayoutParams(dp(this@MainActivity, 24), dp(this@MainActivity, 24))
            }
            item.addView(iv)
            item.addView(tv(this, label, 11f, p.subtext, gravity = Gravity.CENTER))
            bar.addView(item)
            item
        }
        barWrap.addView(bar)
        root.addView(barWrap)

        setContentView(root)
    }

    private fun themeLabel(): String = when (store.themeMode) {
        1 -> "المظهر: فاتح"
        2 -> "المظهر: غامق"
        else -> "المظهر: نظام"
    }

    private fun cycleTheme() {
        store.themeMode = (store.themeMode + 1) % 3
        p = resolvePalette()
        // screens hold the old palette; simplest correct refresh is a full rebuild
        recreate()
    }

    fun showTab(i: Int) {
        tab = i
        titleView.text = listOf("الرئيسية", "المسارات", "كورساتي", "الاقتراحات")[i]
        barItems.forEachIndexed { idx, item ->
            val selected = idx == i
            val iv = item.getChildAt(0) as ImageView
            val label = item.getChildAt(1) as android.widget.TextView
            iv.setColorFilter(if (selected) p.accentBright else p.subtext)
            label.setTextColor(if (selected) p.accentBright else p.subtext)
            label.setTypeface(label.typeface, if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            item.background = if (selected)
                com.ahmed.coursaty.ui.capsuleDrawable(this, p.chipBg, p.stroke) else null
        }
        rebuildContent()
    }

    private fun rebuildContent() {
        contentBox.removeAllViews()
        val view = when (tab) {
            0 -> dashboard.build()
            1 -> roadmaps.build()
            2 -> courses.build()
            else -> suggestions.build()
        }
        contentBox.addView(view, FrameLayout.LayoutParams(-1, -1))
    }

    fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            toast("لا يوجد تطبيق لفتح هذا الرابط")
        }
    }

    private fun shareCourse(c: Course) {
        val text = if (c.link.isNotBlank()) "${c.title}\n${c.link}" else c.title
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, c.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "مشاركة الكورس"))
    }

    fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
