package org.jafariyeh

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val deepTeal = Color.rgb(9, 31, 35)
    private val gold = Color.rgb(224, 181, 91)
    private val cream = Color.rgb(235, 225, 200)
    private val muted = Color.rgb(130, 157, 150)

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private lateinit var dial: InstrumentDial

    private var selectedMode = "ASTROLABE"

    private val handler = Handler(Looper.getMainLooper())

    private val clockUpdater = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    private val modes = listOf(
        "TIME",
        "ASTROLABE",
        "SKY",
        "ATLAS",
        "NAV"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = deepTeal
        window.navigationBarColor = deepTeal

        createInterface()
        updateClock()
        handler.post(clockUpdater)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setBackgroundColor(deepTeal)
        }

        // HEADER

        val title = TextView(this).apply {
            text = "J A F A R I Y E H"
            textSize = 25f
            setTextColor(gold)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }

        root.addView(title, LinearLayout.LayoutParams(
            -1, dp(38)
        ))

        val subtitle = TextView(this).apply {
            text = "UNIVERSAL TEMPORAL • CELESTIAL • GEOGRAPHICAL INSTRUMENT"
            textSize = 8f
            setTextColor(cream)
            gravity = Gravity.CENTER
        }

        root.addView(subtitle, LinearLayout.LayoutParams(
            -1, dp(24)
        ))

        // QUADRANS VI PANEL

        val timePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(17, 44, 46))
            setPadding(dp(8), dp(5), dp(8), dp(5))
        }

        val timeHeading = TextView(this).apply {
            text = "Q U A D R A N S   V I"
            textSize = 11f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }

        clockText = TextView(this).apply {
            text = "--:--:--"
            textSize = 30f
            setTextColor(cream)
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
        }

        dateText = TextView(this).apply {
            text = "LOCAL DATE"
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }

        timePanel.addView(timeHeading)
        timePanel.addView(clockText)
        timePanel.addView(dateText)

        root.addView(timePanel, LinearLayout.LayoutParams(
            -1, dp(92)
        ).apply {
            topMargin = dp(5)
            bottomMargin = dp(5)
        })

        // CENTRAL INSTRUMENT

        dial = InstrumentDial(this, gold, cream, muted, deepTeal)

        root.addView(dial, LinearLayout.LayoutParams(
            -1, 0, 1f
        ).apply {
            topMargin = dp(4)
            bottomMargin = dp(4)
        })

        // GEOGRAPHICAL STRIP

        val locationPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(17, 44, 46))
        }

        val locationInfo = listOf(
            "LATITUDE\n34.08° N",
            "LONGITUDE\n74.83° E",
            "ALTITUDE\nGPS PENDING"
        )

        locationInfo.forEach { info ->

            val item = TextView(this).apply {
                text = info
                textSize = 10f
                setTextColor(cream)
                gravity = Gravity.CENTER
                setLineSpacing(dp(3).toFloat(), 1f)
            }

            locationPanel.addView(item, LinearLayout.LayoutParams(
                0, dp(49), 1f
            ))
        }

        root.addView(locationPanel, LinearLayout.LayoutParams(
            -1, dp(49)
        ))

        // INTEGRATED CONTROLS

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        modes.forEach { mode ->

            val button = Button(this).apply {
                text = mode
                textSize = 9f
                setTextColor(gold)
                isAllCaps = false
                setPadding(dp(2), 0, dp(2), 0)
                setBackgroundColor(Color.rgb(20, 52, 55))

                setOnClickListener {
                    selectedMode = mode
                    dial.setMode(mode)
                }
            }

            controls.addView(button, LinearLayout.LayoutParams(
                0, dp(46), 1f
            ).apply {
                setMargins(dp(2), dp(5), dp(2), dp(2))
            })
        }

        root.addView(controls)

        setContentView(root)
    }

   private fun updateClock() {

    val now = java.util.Calendar.getInstance()

    val hour = now.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = now.get(java.util.Calendar.MINUTE)
    val second = now.get(java.util.Calendar.SECOND)

    var quarter = ""
    var quadransHour = 0

    when (hour) {

        18 -> {
            quarter = "IV"
            quadransHour = 6
        }

        19, 20, 21, 22, 23 -> {
            quarter = "I"
            quadransHour = hour - 18
        }

        0 -> {
            quarter = "I"
            quadransHour = 6
        }

        in 1..5 -> {
            quarter = "II"
            quadransHour = hour
        }

        6 -> {
            quarter = "II"
            quadransHour = 6
        }

        in 7..11 -> {
            quarter = "III"
            quadransHour = hour - 6
        }

        12 -> {
            quarter = "III"
            quadransHour = 6
        }

        in 13..17 -> {
            quarter = "IV"
            quadransHour = hour - 12
        }
    }

    fun persianDigits(value: Int, length: Int = 1): String {
        return value.toString()
            .padStart(length, '0')
            .map {
                when (it) {
                    '0' -> '۰'
                    '1' -> '۱'
                    '2' -> '۲'
                    '3' -> '۳'
                    '4' -> '۴'
                    '5' -> '۵'
                    '6' -> '۶'
                    '7' -> '۷'
                    '8' -> '۸'
                    '9' -> '۹'
                    else -> it
                }
            }.joinToString("")
    }

    clockText.text =
        "$quarter : ${persianDigits(quadransHour)} : " +
        "${persianDigits(minute, 2)} : ${persianDigits(second, 2)}"

    val dateFormat = java.text.SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        java.util.Locale.getDefault()
    )

    dateText.text = dateFormat.format(now.time)

    dial.setTemporalTime(quadransHour, minute, second)
}

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)
        super.onDestroy()
    }

    // CENTRAL CELESTIAL INSTRUMENT

    private class InstrumentDial(
        context: android.content.Context,
        private val gold: Int,
        private val cream: Int,
        private val muted: Int,
        private val background: Int
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var mode = "ASTROLABE"
        private var handAngle = -90f

fun setTemporalTime(hour: Int, minute: Int, second: Int) {

    val elapsedHours =
        (hour % 6) + minute / 60f + second / 3600f

    handAngle = -90f + elapsedHours * 60f

    invalidate()
}

        fun setMode(newMode: String) {
            mode = newMode
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            val cx = w / 2f
            val cy = h / 2f

            val radius = minOf(w, h) * 0.43f

            canvas.drawColor(background)

            // OUTER RING

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f
            paint.color = gold

            canvas.drawCircle(cx, cy, radius, paint)

            // CONCENTRIC RINGS

            paint.strokeWidth = 1f
            paint.color = muted

            canvas.drawCircle(cx, cy, radius * 0.90f, paint)
            canvas.drawCircle(cx, cy, radius * 0.76f, paint)
            canvas.drawCircle(cx, cy, radius * 0.58f, paint)
            canvas.drawCircle(cx, cy, radius * 0.34f, paint)

            // RADIAL GRADUATIONS

            for (i in 0 until 72) {

                val angle = Math.toRadians(
                    i * 5.0 - 90.0
                )

                val major = i % 6 == 0

                val inner = if (major) {
                    radius * 0.77f
                } else {
                    radius * 0.84f
                }

                val outer = radius * 0.90f

                val x1 = cx + inner * kotlin.math.cos(angle).toFloat()
                val y1 = cy + inner * kotlin.math.sin(angle).toFloat()

                val x2 = cx + outer * kotlin.math.cos(angle).toFloat()
                val y2 = cy + outer * kotlin.math.sin(angle).toFloat()

                paint.color = if (major) gold else muted
                paint.strokeWidth = if (major) 2f else 0.8f

                canvas.drawLine(x1, y1, x2, y2, paint)
            }

            // SIX-HOUR NUMERAL RING

            val numerals = listOf("۶", "۱", "۲", "۳", "۴", "۵")

            paint.style = Paint.Style.FILL
            paint.textSize = radius * 0.13f
            paint.textAlign = Paint.Align.CENTER
            paint.color = gold

            for (i in 0 until 6) {

                val angle = Math.toRadians(
                    i * 60.0 - 90.0
                )

                val nr = radius * 0.68f

                val x = cx + nr * kotlin.math.cos(angle).toFloat()
                val y = cy + nr * kotlin.math.sin(angle).toFloat()

                canvas.drawText(
                    numerals[i],
                    x,
                    y + paint.textSize / 3f,
                    paint
                )
            }

            // CENTRAL CROSS

            paint.color = muted
            paint.strokeWidth = 1f

            canvas.drawLine(
                cx - radius * 0.48f, cy,
                cx + radius * 0.48f, cy,
                paint
            )

            canvas.drawLine(
                cx, cy - radius * 0.48f,
                cx, cy + radius * 0.48f,
                paint
            )

            // MODE TITLE

            paint.color = gold
            paint.textSize = radius * 0.105f
            paint.textAlign = Paint.Align.CENTER

            canvas.drawText(
                mode,
                cx,
                cy - radius * 0.19f,
                paint
            )

            // CENTRAL SYMBOL

            paint.style = Paint.Style.STROKE
            paint.color = gold
            paint.strokeWidth = 2f

            canvas.drawCircle(
                cx, cy, radius * 0.23f, paint
            )

            paint.style = Paint.Style.FILL
            paint.color = cream
            paint.textSize = radius * 0.17f

            val symbol = when (mode) {
                "TIME" -> "◷"
                "ASTROLABE" -> "☼"
                "SKY" -> "✦"
                "ATLAS" -> "⊕"
                "NAV" -> "➤"
                else -> "☼"
            }

            canvas.drawText(
                symbol,
                cx,
                cy + radius * 0.07f,
                paint
            )

            // LOWER DESCRIPTION

            paint.color = cream
            paint.textSize = radius * 0.075f

            val description = when (mode) {
                "TIME" -> "SIX-HOUR TEMPORAL DIAL"
                "ASTROLABE" -> "CELESTIAL INSTRUMENT"
                "SKY" -> "CELESTIAL PLANISPHERE"
                "ATLAS" -> "GEOGRAPHICAL ATLAS"
                "NAV" -> "POSITION & NAVIGATION"
                else -> ""
            }

            canvas.drawText(
                description,
                cx,
                cy + radius * 0.40f,
                paint
            )
// QUADRANS VI MOVING HAND

val handRadians = Math.toRadians(handAngle.toDouble())

val handLength = radius * 0.52f

val handX = cx +
    handLength * kotlin.math.cos(handRadians).toFloat()

val handY = cy +
    handLength * kotlin.math.sin(handRadians).toFloat()

paint.style = Paint.Style.STROKE
paint.color = gold
paint.strokeWidth = 3f

canvas.drawLine(
    cx, cy,
    handX, handY,
    paint
)
            // CENTRE POINT

            paint.color = gold
            canvas.drawCircle(
                cx, cy, radius * 0.025f, paint
            )
        }
    }
}
