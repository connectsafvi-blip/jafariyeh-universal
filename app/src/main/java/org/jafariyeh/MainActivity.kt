package org.jafariyeh

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val appBackgroundColor = Color.rgb(9, 31, 35)
    private val gold = Color.rgb(224, 181, 91)
    private val cream = Color.rgb(235, 225, 200)

    private val modules = listOf(
        "QUADRANS VI",
        "ASTROLABE",
        "PLANISPHERE",
        "ATLAS",
        "NAVIGATOR"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(this@MainActivity.appBackgroundColor)
        }

        val title = TextView(this).apply {
            text = "J A F A R I Y E H"
            textSize = 29f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "TEMPORAL • CELESTIAL • GEOGRAPHICAL"
            textSize = 11f
            setTextColor(cream)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        val space = View(this)
        root.addView(space, LinearLayout.LayoutParams(
            1, 45
        ))

        modules.forEach { module ->

            val button = Button(this).apply {
                text = module
                textSize = 14f
                setTextColor(gold)
                setBackgroundColor(this@MainActivity.appBackgroundColor)
                setOnClickListener {
                    showModule(module)
                }
            }

            root.addView(button, LinearLayout.LayoutParams(
                -1, 65
            ).apply {
                bottomMargin = 12
            })
        }

        setContentView(root)
    }

    private fun showModule(module: String) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(this@MainActivity.appBackgroundColor)
        }

        val heading = TextView(this).apply {
            text = module
            textSize = 26f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "JAFARIYEH\n\nThis instrument is under development."
            textSize = 17f
            setTextColor(cream)
            gravity = Gravity.CENTER
        }

        val back = Button(this).apply {
            text = "RETURN"
            setOnClickListener { showHome() }
        }

        layout.addView(heading)
        layout.addView(description)
        layout.addView(back)

        setContentView(layout)
    }
}
