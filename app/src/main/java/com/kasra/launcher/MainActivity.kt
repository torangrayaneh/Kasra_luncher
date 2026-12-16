package com.kasra.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var darkMode = true
    private lateinit var root: LinearLayout
    private lateinit var appsContainer: LinearLayout
    private lateinit var search: EditText
    private val appItems = mutableListOf<Pair<String, android.graphics.drawable.Drawable>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadApps()
        buildScreen()
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        appItems.clear()
        resolved
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
            .forEach { appItems.add(it.loadLabel(packageManager).toString() to it.loadIcon(packageManager)) }
    }

    private fun buildScreen() {
        val bg = if (darkMode) Color.rgb(17, 19, 27) else Color.rgb(241, 244, 250)
        val fg = if (darkMode) Color.WHITE else Color.rgb(25, 30, 42)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 34, 22, 18)
            setBackgroundColor(bg)
        }

        val top = TextView(this).apply {
            text = "KASRA"
            textSize = 13f
            letterSpacing = 0.28f
            setTextColor(if (darkMode) Color.rgb(207, 177, 112) else Color.rgb(133, 94, 35))
            gravity = Gravity.CENTER
        }
        root.addView(top, matchWrap())

        val clock = TextView(this).apply {
            text = DateFormat.getTimeInstance(DateFormat.SHORT, Locale("fa", "IR")).format(Date())
            textSize = 48f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(fg)
            setPadding(0, 22, 0, 0)
        }
        root.addView(clock, matchWrap())

        val date = TextView(this).apply {
            text = DateFormat.getDateInstance(DateFormat.FULL, Locale("fa", "IR")).format(Date())
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(if (darkMode) 0xFF9EA6B8.toInt() else 0xFF687184.toInt())
            setPadding(0, 4, 0, 22)
        }
        root.addView(date, matchWrap())

        search = EditText(this).apply {
            hint = "جستجوی برنامه‌ها"
            textSize = 15f
            singleLine = true
            setTextColor(fg)
            setHintTextColor(if (darkMode) 0xFF9EA6B8.toInt() else 0xFF687184.toInt())
            setPadding(18, 10, 18, 10)
            background = rounded(if (darkMode) 0xFF292E3B.toInt() else Color.WHITE)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, 52))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 14)
        }
        val themeButton = Button(this).apply {
            text = if (darkMode) "حالت روشن" else "حالت تیره"
            setOnClickListener {
                darkMode = !darkMode
                buildScreen()
            }
        }
        val refreshButton = Button(this).apply {
            text = "بروزرسانی برنامه‌ها"
            setOnClickListener { loadApps(); renderApps("") }
        }
        actions.addView(themeButton, LinearLayout.LayoutParams(0, 48, 1f))
        actions.addView(refreshButton, LinearLayout.LayoutParams(0, 48, 1f))
        root.addView(actions)

        val heading = TextView(this).apply {
            text = "برنامه‌های من"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(fg)
            setPadding(2, 8, 2, 12)
        }
        root.addView(heading)

        val scroll = ScrollView(this)
        appsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(appsContainer)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        search.addTextChangedListener(SimpleTextWatcher { renderApps(it) })
        renderApps("")
        setContentView(root)
    }

    private fun renderApps(query: String) {
        if (!::appsContainer.isInitialized) return
        appsContainer.removeAllViews()
        val fg = if (darkMode) Color.WHITE else Color.rgb(25, 30, 42)
        appItems.filter { it.first.contains(query, true) }.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 9, 12, 9)
                background = rounded(if (darkMode) 0xFF222633.toInt() else Color.WHITE)
                val icon = ImageView(this@MainActivity).apply {
                    setImageDrawable(item.second)
                    layoutParams = LinearLayout.LayoutParams(42, 42)
                }
                addView(icon)
                val label = TextView(this@MainActivity).apply {
                    text = item.first
                    textSize = 15f
                    setTextColor(fg)
                    setPadding(14, 0, 0, 0)
                }
                addView(label, LinearLayout.LayoutParams(0, -2, 1f))
                setOnClickListener { launchApp(item.first) }
            }
            val lp = LinearLayout.LayoutParams(-1, 62)
            lp.bottomMargin = 8
            appsContainer.addView(row, lp)
        }
    }

    private fun launchApp(label: String) {
        val match = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            PackageManager.MATCH_ALL
        ).firstOrNull { it.loadLabel(packageManager).toString() == label }
        match?.activityInfo?.let {
            startActivity(packageManager.getLaunchIntentForPackage(it.packageName))
        }
    }

    private fun rounded(color: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = 24f
        }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT)
}
