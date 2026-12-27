package org.jafariyeh
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import kotlin.math.cos
import kotlin.math.sin
class MainActivity : Activity(), SensorEventListener{
    // NAVIGATION SENSOR

private lateinit var sensorManager: SensorManager

private var rotationSensor: Sensor? = null

private var compassHeading = 0.0

private var compassAvailable = false

    private val deepTeal = Color.rgb(9, 31, 35)
    private val gold = Color.rgb(224, 181, 91)
    private val cream = Color.rgb(235, 225, 200)
    private val muted = Color.rgb(130, 157, 150)

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private lateinit var dial: InstrumentDial

    private var selectedMode = "ASTROLABE"
    // ATLAS — MapLibre
private var mapView: MapView? = null
private var atlasMap: MapLibreMap? = null

// Preserve the distinction between GPS and manually selected map location
private var manualLocationSelected = false

private var gpsLatitude = 34.08
private var gpsLongitude = 74.83
private var gpsAltitude = 0.0
// OBSERVER LOCATION

private lateinit var locationManager: LocationManager

private var observerLatitude = 34.08
private var observerLongitude = 74.83
private var observerAltitude = 0.0
private var hasGpsFix = false
private var hasAltitudeFix = false
private lateinit var latitudeText: TextView
private lateinit var longitudeText: TextView
private lateinit var altitudeText: TextView 

private val locationPermissionRequestCode = 1001
    // GPS LOCATION LISTENER

private val locationListener = LocationListener { location ->

    observerLatitude = location.latitude
    observerLongitude = location.longitude
    hasGpsFix = true
    if (location.hasAltitude()) {
    observerAltitude = location.altitude
    hasAltitudeFix = true
} else {
    observerAltitude = 0.0
    hasAltitudeFix = false
}

    runOnUiThread {
        updateClock()
    }
}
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
// ATLAS — CREATE MAP
private fun createAtlasMap() {

    MapLibre.getInstance(this)

    mapView = MapView(this)

    mapView?.onCreate(null)

    // Place the map in the same screen area as the instrument dial

val parent = dial.parent as android.view.ViewGroup
val dialIndex = parent.indexOfChild(dial)

mapView?.visibility = View.GONE

parent.addView(
    mapView,
    dialIndex + 1,
    LinearLayout.LayoutParams(
        -1,
        0,
        1f
    ).apply {
        topMargin = dp(4)
        bottomMargin = dp(4)
    }
)

    mapView?.getMapAsync { map ->

        atlasMap = map

        map.setStyle(
            "https://tiles.openfreemap.org/styles/liberty"
        ) {

            map.cameraPosition = CameraPosition.Builder()
                .target(
                    LatLng(
                        observerLatitude,
                        observerLongitude
                    )
                )
                .zoom(5.0)
                .build()

            map.addOnMapClickListener { point ->

                observerLatitude = point.latitude
                observerLongitude = point.longitude

                updateClock()

                true
            }
        }
    }
}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = deepTeal
        window.navigationBarColor = deepTeal

        createInterface()
        createAtlasMap()
        locationManager =
    getSystemService(LOCATION_SERVICE) as LocationManager
        updateClock()
        handler.post(clockUpdater)
        checkLocationPermission()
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

        latitudeText = TextView(this).apply {
    text = "LATITUDE\n34.08° N"
    textSize = 10f
    setTextColor(cream)
    gravity = Gravity.CENTER
    setLineSpacing(dp(3).toFloat(), 1f)
}

longitudeText = TextView(this).apply {
    text = "LONGITUDE\n74.83° E"
    textSize = 10f
    setTextColor(cream)
    gravity = Gravity.CENTER
    setLineSpacing(dp(3).toFloat(), 1f)
}

altitudeText = TextView(this).apply {
    text = "ALTITUDE\nGPS PENDING"
    textSize = 10f
    setTextColor(cream)
    gravity = Gravity.CENTER
    setLineSpacing(dp(3).toFloat(), 1f)
}

locationPanel.addView(latitudeText, LinearLayout.LayoutParams(
    0, dp(49), 1f
))

locationPanel.addView(longitudeText, LinearLayout.LayoutParams(
    0, dp(49), 1f
))

locationPanel.addView(altitudeText, LinearLayout.LayoutParams(
    0, dp(49), 1f
))
    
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

if (mode == "ATLAS") {
    dial.visibility = View.GONE
    mapView?.visibility = View.VISIBLE
} else {
    mapView?.visibility = View.GONE
    dial.visibility = View.VISIBLE
    dial.setMode(mode)
}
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
   // SOLAR POSITION ENGINE

private data class SolarPosition(
    val altitude: Double,
    val azimuth: Double,
    val declination: Double
)

private fun calculateSolarPosition(
    timeMillis: Long,
    latitude: Double,
    longitude: Double
): SolarPosition {

    val jd = timeMillis / 86400000.0 + 2440587.5

    val t = (jd - 2451545.0) / 36525.0

    val l0 = (280.46646 + t *
        (36000.76983 + t * 0.0003032)) % 360.0

    val m = Math.toRadians(
        357.52911 + t *
        (35999.05029 - 0.0001537 * t)
    )

    val eccentricity =
        0.016708634 - t *
        (0.000042037 + 0.0000001267 * t)

    val c =
        (1.914602 - t * (0.004817 + 0.000014 * t)) *
        kotlin.math.sin(m) +
        (0.019993 - 0.000101 * t) *
        kotlin.math.sin(2 * m) +
        0.000289 * kotlin.math.sin(3 * m)

    val trueLongitude = l0 + c

    val omega = Math.toRadians(
        125.04 - 1934.136 * t
    )

    val apparentLongitude = Math.toRadians(
        trueLongitude - 0.00569 -
        0.00478 * kotlin.math.sin(omega)
    )

    val meanObliquity =
        23.0 + (26.0 +
        (21.448 - t * (46.815 +
        t * (0.00059 - t * 0.001813))) / 60.0
        ) / 60.0

    val obliquity = Math.toRadians(
        meanObliquity + 0.00256 *
        kotlin.math.cos(omega)
    )

    val declination = kotlin.math.asin(
        kotlin.math.sin(obliquity) *
        kotlin.math.sin(apparentLongitude)
    )

    val rightAscension = Math.atan2(
        kotlin.math.cos(obliquity) *
        kotlin.math.sin(apparentLongitude),
        kotlin.math.cos(apparentLongitude)
    )

    val gmst = Math.toRadians(
        (280.46061837 +
        360.98564736629 * (jd - 2451545.0) +
        0.000387933 * t * t -
        t * t * t / 38710000.0) % 360.0
    )

    val hourAngle = Math.toRadians(
        longitude
    ) + gmst - rightAscension

    val lat = Math.toRadians(latitude)

    val altitude = kotlin.math.asin(
        kotlin.math.sin(lat) * kotlin.math.sin(declination) +
        kotlin.math.cos(lat) * kotlin.math.cos(declination) *
        kotlin.math.cos(hourAngle)
    )

    val azimuth = Math.atan2(
        kotlin.math.sin(hourAngle),
        kotlin.math.cos(hourAngle) * kotlin.math.sin(lat) -
        kotlin.math.tan(declination) * kotlin.math.cos(lat)
    ) + Math.PI

    fun normalize(degrees: Double): Double {
        return ((degrees % 360.0) + 360.0) % 360.0
    }

    return SolarPosition(
        altitude = Math.toDegrees(altitude),
        azimuth = normalize(Math.toDegrees(azimuth)),
        declination = Math.toDegrees(declination)
    )
} 
// ==========================================
// JAFARIYEH — LUNAR POSITION ENGINE
// ==========================================

private data class LunarPosition(
    val altitude: Double,
    val azimuth: Double,
    val declination: Double,
    val phase: String,
    val illumination: Double,
    val separation: Double,
    val waxing: Boolean
)

private fun calculateLunarPosition(
    timeMillis: Long,
    latitude: Double,
    longitude: Double
): LunarPosition {

    val jd = timeMillis / 86400000.0 + 2440587.5
    val d = jd - 2451543.5

    fun radians(degrees: Double) =
        Math.toRadians(degrees)

    fun degrees(radians: Double) =
        Math.toDegrees(radians)

    fun normalize(value: Double): Double {
        return ((value % 360.0) + 360.0) % 360.0
    }

    // SUN POSITION

    val t = (jd - 2451545.0) / 36525.0

    val sunMeanLongitude = normalize(
        280.46646 +
        36000.76983 * t +
        0.0003032 * t * t
    )

    val sunMeanAnomaly = radians(
        357.52911 +
        35999.05029 * t -
        0.0001537 * t * t
    )

    val sunEquation =
        (1.914602 - 0.004817 * t) *
        kotlin.math.sin(sunMeanAnomaly) +
        0.019993 *
        kotlin.math.sin(2.0 * sunMeanAnomaly) +
        0.000289 *
        kotlin.math.sin(3.0 * sunMeanAnomaly)

    val sunLongitude = normalize(
        sunMeanLongitude + sunEquation
    )

    // MOON ORBITAL ELEMENTS

    val node = normalize(
        125.1228 - 0.0529538083 * d
    )

    val inclination = 5.1454

    val perihelion = normalize(
        318.0634 + 0.1643573223 * d
    )

    val eccentricity = 0.054900

    val meanAnomaly = normalize(
        115.3654 + 13.0649929509 * d
    )

    // ECCENTRIC ANOMALY

    val m = radians(meanAnomaly)

    var eccentricAnomaly =
        meanAnomaly +
        degrees(eccentricity * kotlin.math.sin(m)) *
        (1.0 + eccentricity * kotlin.math.cos(m))

    repeat(5) {

        val e = radians(eccentricAnomaly)

        eccentricAnomaly -= degrees(
            (eccentricAnomaly -
                eccentricity * kotlin.math.sin(e) -
                meanAnomaly) /
                (1.0 - eccentricity * kotlin.math.cos(e))
        )
    }

    val e = radians(eccentricAnomaly)

    val xv = kotlin.math.cos(e) - eccentricity

    val yv =
        kotlin.math.sqrt(1.0 - eccentricity * eccentricity) *
        kotlin.math.sin(e)

    val trueAnomaly = Math.atan2(yv, xv)

    val distance = kotlin.math.sqrt(xv * xv + yv * yv)

    // ECLIPTIC COORDINATES

    val n = radians(node)
    val w = radians(perihelion)
    val i = radians(inclination)

    val longitudeOrbit = trueAnomaly + w

    val xh = distance * (
        kotlin.math.cos(n) * kotlin.math.cos(longitudeOrbit) -
        kotlin.math.sin(n) * kotlin.math.sin(longitudeOrbit) *
        kotlin.math.cos(i)
    )

    val yh = distance * (
        kotlin.math.sin(n) * kotlin.math.cos(longitudeOrbit) +
        kotlin.math.cos(n) * kotlin.math.sin(longitudeOrbit) *
        kotlin.math.cos(i)
    )

    val zh = distance *
        kotlin.math.sin(longitudeOrbit) *
        kotlin.math.sin(i)

    val moonLongitude = normalize(
        degrees(Math.atan2(yh, xh))
    )

    val moonLatitude = degrees(
        Math.atan2(
            zh,
            kotlin.math.sqrt(xh * xh + yh * yh)
        )
    )

    // OBLIQUITY OF THE ECLIPTIC

    val obliquity = radians(
        23.4393 - 0.0000004 * d
    )

    val lambda = radians(moonLongitude)
    val beta = radians(moonLatitude)

    // EQUATORIAL COORDINATES

    val moonRa = Math.atan2(
        kotlin.math.sin(lambda) * kotlin.math.cos(obliquity) -
            kotlin.math.tan(beta) * kotlin.math.sin(obliquity),
        kotlin.math.cos(lambda)
    )

    val moonDec = Math.asin(
        kotlin.math.sin(beta) * kotlin.math.cos(obliquity) +
            kotlin.math.cos(beta) *
            kotlin.math.sin(obliquity) *
            kotlin.math.sin(lambda)
    )

    // LOCAL SIDEREAL TIME

    val gmst = radians(
        normalize(
            280.46061837 +
            360.98564736629 * (jd - 2451545.0) +
            0.000387933 * t * t -
            t * t * t / 38710000.0
        )
    )

    val hourAngle =
        gmst + radians(longitude) - moonRa

    val lat = radians(latitude)

    // LUNAR ALTITUDE

    val altitude = Math.asin(
        kotlin.math.sin(lat) * kotlin.math.sin(moonDec) +
        kotlin.math.cos(lat) * kotlin.math.cos(moonDec) *
        kotlin.math.cos(hourAngle)
    )

    // LUNAR AZIMUTH

    val azimuth = Math.atan2(
        kotlin.math.sin(hourAngle),
        kotlin.math.cos(hourAngle) * kotlin.math.sin(lat) -
        kotlin.math.tan(moonDec) * kotlin.math.cos(lat)
    ) + Math.PI

    // SUN EQUATORIAL COORDINATES
    // Used for angular separation.

    val sunLambda = radians(sunLongitude)

    val sunRa = Math.atan2(
        kotlin.math.sin(sunLambda) *
            kotlin.math.cos(obliquity),
        kotlin.math.cos(sunLambda)
    )

    val sunDec = Math.asin(
        kotlin.math.sin(obliquity) *
            kotlin.math.sin(sunLambda)
    )

    // SUN-MOON ANGULAR SEPARATION

    val separationCos =
        kotlin.math.sin(sunDec) * kotlin.math.sin(moonDec) +
        kotlin.math.cos(sunDec) * kotlin.math.cos(moonDec) *
        kotlin.math.cos(moonRa - sunRa)

    val separation = degrees(
        kotlin.math.acos(
            separationCos.coerceIn(-1.0, 1.0)
        )
    )

    // LUNAR ILLUMINATION

    val illumination =
        (1.0 - kotlin.math.cos(radians(separation))) *
        50.0

    // WAXING OR WANING

    val elongation = normalize(
        moonLongitude - sunLongitude
    )

    val waxing = elongation < 180.0

    // LUNAR PHASE

    val phase = when {
        elongation < 22.5 ||
            elongation >= 337.5 -> "NEW MOON"

        elongation < 67.5 -> "WAXING CRESCENT"

        elongation < 112.5 -> "FIRST QUARTER"

        elongation < 157.5 -> "WAXING GIBBOUS"

        elongation < 202.5 -> "FULL MOON"

        elongation < 247.5 -> "WANING GIBBOUS"

        elongation < 292.5 -> "LAST QUARTER"

        else -> "WANING CRESCENT"
    }

    return LunarPosition(
        altitude = degrees(altitude),
        azimuth = normalize(degrees(azimuth)),
        declination = degrees(moonDec),
        phase = phase,
        illumination = illumination,
        separation = separation,
        waxing = waxing
    )
}
private fun refreshLocationDisplay() {

    val latitudeDirection =
        if (observerLatitude >= 0) "N" else "S"

    val longitudeDirection =
        if (observerLongitude >= 0) "E" else "W"

    val gpsStatus =
        if (hasGpsFix) "" else " (FALLBACK)"

    latitudeText.text = String.format(
        Locale.US,
        "LATITUDE\n%.4f° %s%s",
        kotlin.math.abs(observerLatitude),
        latitudeDirection,
        gpsStatus
    )

    longitudeText.text = String.format(
        Locale.US,
        "LONGITUDE\n%.4f° %s%s",
        kotlin.math.abs(observerLongitude),
        longitudeDirection,
        gpsStatus
    )

    altitudeText.text =
        if (hasGpsFix) {
            String.format(
                Locale.US,
                "ALTITUDE\n%.1f m",
                observerAltitude
            )
        } else {
            "ALTITUDE\nGPS PENDING"
        }
}
   private fun updateClock() {
    refreshLocationDisplay()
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
    dial.setObservationContext(
    now.timeInMillis,
    observerLatitude,
    observerLongitude
)

// UPDATE SOLAR POSITION

val solar = calculateSolarPosition(
    now.timeInMillis,
    observerLatitude,
    observerLongitude
)

dial.setSolarPosition(solar)

// UPDATE LUNAR POSITION

val lunar = calculateLunarPosition(
    now.timeInMillis,
    observerLatitude,
    observerLongitude
)
dial.setLunarPosition(lunar)

// UPDATE NAVIGATION DATA

dial.setNavigationData(
    compassHeading,
    calculateQiblaBearing(
        observerLatitude,
        observerLongitude
    ),
    compassAvailable
)
}

private fun startLocationUpdates() {

    val fineGranted =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

    val coarseGranted =
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

    if (!fineGranted && !coarseGranted) return

    try {

        val providers = mutableListOf<String>()

        if (fineGranted &&
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        ) {
            providers.add(LocationManager.GPS_PROVIDER)
        }

        if (coarseGranted &&
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        ) {
            providers.add(LocationManager.NETWORK_PROVIDER)
        }

        for (provider in providers) {

            val lastLocation =
                locationManager.getLastKnownLocation(provider)

            if (lastLocation != null) {
                locationListener.onLocationChanged(lastLocation)
            }

            locationManager.requestLocationUpdates(
                provider,
                5000L,
                5f,
                locationListener
            )
        }

    } catch (e: SecurityException) {
        e.printStackTrace()
    }
}
   override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
) {
    super.onRequestPermissionsResult(
        requestCode,
        permissions,
        grantResults
    )

    if (requestCode == locationPermissionRequestCode) {

        val granted = grantResults.any {
            it == PackageManager.PERMISSION_GRANTED
        }

        if (granted) {
            startLocationUpdates()
        }
    }
}
private fun checkLocationPermission() {

    val fineGranted =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

    val coarseGranted =
        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

    if (fineGranted || coarseGranted) {
        startLocationUpdates()
    } else {
        requestPermissions(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            locationPermissionRequestCode
        )
    }
}
override fun onDestroy() {
    handler.removeCallbacks(clockUpdater)
    locationManager.removeUpdates(locationListener)
    mapView?.onDestroy()
    super.onDestroy()
}
private fun calculateQiblaBearing(
    latitude: Double,
    longitude: Double
): Double {

    val kaabaLatitude = Math.toRadians(21.4225)
    val kaabaLongitude = Math.toRadians(39.8262)

    val userLatitude = Math.toRadians(latitude)
    val userLongitude = Math.toRadians(longitude)

    val deltaLongitude = kaabaLongitude - userLongitude

    val y = kotlin.math.sin(deltaLongitude)

    val x =
        kotlin.math.cos(userLatitude) * kotlin.math.tan(kaabaLatitude) -
        kotlin.math.sin(userLatitude) * kotlin.math.cos(deltaLongitude)

    return (
        (Math.toDegrees(Math.atan2(y, x)) + 360.0) % 360.0
    )
}
override fun onSensorChanged(event: SensorEvent?) {

    if (event == null) return

    if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {

        val rotationMatrix = FloatArray(9)

        SensorManager.getRotationMatrixFromVector(
            rotationMatrix,
            event.values
        )

        val remappedMatrix = FloatArray(9)

        val rotation = windowManager.defaultDisplay.rotation

        val remapped = when (rotation) {

            android.view.Surface.ROTATION_90 ->
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_Y,
                    SensorManager.AXIS_MINUS_X,
                    remappedMatrix
                )

            android.view.Surface.ROTATION_180 ->
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_X,
                    SensorManager.AXIS_MINUS_Y,
                    remappedMatrix
                )

            android.view.Surface.ROTATION_270 ->
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_Y,
                    SensorManager.AXIS_X,
                    remappedMatrix
                )

            else -> {
                rotationMatrix.copyInto(remappedMatrix)
                true
            }
        }

        if (!remapped) return

        val orientation = FloatArray(3)

        SensorManager.getOrientation(
            remappedMatrix,
            orientation
        )

        compassHeading =
            (Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0

        compassAvailable = true

        val qibla = calculateQiblaBearing(
            observerLatitude,
            observerLongitude
        )

        dial.setNavigationData(
            compassHeading,
            qibla,
            compassAvailable
        )
    }
}

override fun onAccuracyChanged(
    sensor: Sensor?,
    accuracy: Int
) {
    // No additional action required.
}
override fun onResume() {
    super.onResume()

    sensorManager =
        getSystemService(SENSOR_SERVICE) as SensorManager

    rotationSensor = sensorManager.getDefaultSensor(
        Sensor.TYPE_ROTATION_VECTOR
    )

    compassAvailable = rotationSensor != null

    rotationSensor?.let {
        sensorManager.registerListener(
            this,
            it,
            SensorManager.SENSOR_DELAY_UI
        )
    }

    mapView?.onResume()

    dial.setNavigationData(
        compassHeading,
        calculateQiblaBearing(
            observerLatitude,
            observerLongitude
        ),
        compassAvailable
    )
}

override fun onPause() {

    if (::sensorManager.isInitialized) {
        sensorManager.unregisterListener(this)
    }

    mapView?.onPause()

    super.onPause()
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
private var navigationHeading = 0.0
private var qiblaBearing = 0.0
private var navigationSensorAvailable = false

fun setNavigationData(
    heading: Double,
    qibla: Double,
    available: Boolean
) {
    navigationHeading = heading
    qiblaBearing = qibla
    navigationSensorAvailable = available
    invalidate()
}
private var mode = "ASTROLABE"
        // SOLAR POSITION DATA

private var solarAltitude = 0.0
private var solarAzimuth = 0.0
private var solarDeclination = 0.0

fun setSolarPosition(position: SolarPosition) {

    solarAltitude = position.altitude
    solarAzimuth = position.azimuth
    solarDeclination = position.declination

    invalidate()
}
// LUNAR POSITION DATA

private var lunarAltitude = 0.0
private var lunarAzimuth = 0.0
private var lunarDeclination = 0.0

private var lunarPhase = "NEW MOON"
private var lunarIllumination = 0.0
private var lunarSeparation = 0.0
private var lunarWaxing = true

fun setLunarPosition(position: LunarPosition) {

    lunarAltitude = position.altitude
    lunarAzimuth = position.azimuth
    lunarDeclination = position.declination

    lunarPhase = position.phase
    lunarIllumination = position.illumination
    lunarSeparation = position.separation
    lunarWaxing = position.waxing

    invalidate()
}

private var hourHandAngle = -90f
private var minuteHandAngle = -90f
private var secondHandAngle = -90f

fun setTemporalTime(hour: Int, minute: Int, second: Int) {

    val elapsedHours =
        (hour % 6) + minute / 60f + second / 3600f

    hourHandAngle = -90f + elapsedHours * 60f

    minuteHandAngle = -90f +
        (minute + second / 60f) * 6f

    secondHandAngle = -90f + second * 6f

    invalidate()
}
// ==========================================
// JAFARIYEH — LOCAL CELESTIAL COORDINATES
// STEREOGRAPHIC PROJECTION
// ==========================================

private var observationTimeMillis = System.currentTimeMillis()
private var observerLatitude = 34.08
private var observerLongitude = 74.83

fun setObservationContext(
    timeMillis: Long,
    latitude: Double,
    longitude: Double
) {
    observationTimeMillis = timeMillis
    observerLatitude = latitude
    observerLongitude = longitude
    invalidate()
}

private data class SkyPoint(
    val x: Float,
    val y: Float
)
// JAFARIYEH — ESSENTIAL STAR CATALOGUE

private data class Star(
    val name: String,
    val ra: Double,
    val dec: Double
)

private val starCatalogue = listOf(

    // ORION
    Star("Betelgeuse", 88.793, 7.407),
    Star("Rigel", 78.634, -8.202),
    Star("Bellatrix", 81.283, 6.350),
    Star("Saiph", 86.939, -9.670),

    // URSA MAJOR
    Star("Dubhe", 165.932, 61.751),
    Star("Merak", 165.460, 56.382),
    Star("Phecda", 178.458, 53.695),
    Star("Megrez", 183.857, 57.033),
    Star("Alioth", 193.507, 55.960),
    Star("Mizar", 200.981, 54.925),
    Star("Alkaid", 206.885, 49.313),

    // CASSIOPEIA
    Star("Schedar", 10.127, 56.537),
    Star("Caph", 2.295, 59.150),
    Star("Gamma Cas", 14.177, 60.717),
    Star("Ruchbah", 21.454, 60.235),
    Star("Segin", 28.599, 63.670),

    // NAVIGATION STARS
    Star("Sirius", 101.287, -16.716),
    Star("Polaris", 37.955, 89.264),
    Star("Vega", 279.234, 38.784),
    Star("Arcturus", 213.915, 19.182),
    Star("Capella", 79.172, 45.998),
    Star("Aldebaran", 68.980, 16.509),
    Star("Spica", 201.298, -11.161),
    Star("Altair", 297.695, 8.868)
)
private fun normalizeAngle(value: Double): Double {
    return ((value % 360.0) + 360.0) % 360.0
}

// EQUATORIAL TO HORIZONTAL COORDINATES

private fun precessJ2000ToDate(
    ra: Double,
    dec: Double
): Pair<Double, Double> {

    val jd =
        observationTimeMillis / 86400000.0 + 2440587.5

    val t = (jd - 2451545.0) / 36525.0

    val zeta = Math.toRadians(
        (2306.2181 * t +
         0.30188 * t * t +
         0.017998 * t * t * t) / 3600.0
    )

    val z = Math.toRadians(
        (2306.2181 * t +
         1.09468 * t * t +
         0.018203 * t * t * t) / 3600.0
    )

    val theta = Math.toRadians(
        (2004.3109 * t -
         0.42665 * t * t -
         0.041833 * t * t * t) / 3600.0
    )

    val alpha = Math.toRadians(ra)
    val delta = Math.toRadians(dec)

    val a = cos(delta) * sin(alpha + zeta)

    val b =
        cos(theta) * cos(delta) * cos(alpha + zeta) -
        sin(theta) * sin(delta)

    val c =
        sin(theta) * cos(delta) * cos(alpha + zeta) +
        cos(theta) * sin(delta)

    val correctedRa = Math.atan2(a, b) + z
    val correctedDec = Math.asin(c)

    return Pair(
        normalizeAngle(Math.toDegrees(correctedRa)),
        Math.toDegrees(correctedDec)
    )
}
        private fun equatorialToHorizontal(
    ra: Double,
    dec: Double
): Pair<Double, Double> {

    val jd =
        observationTimeMillis / 86400000.0 + 2440587.5

    val t = (jd - 2451545.0) / 36525.0

    val gmst = normalizeAngle(
        280.46061837 +
        360.98564736629 * (jd - 2451545.0) +
        0.000387933 * t * t -
        t * t * t / 38710000.0
    )

    val lst = Math.toRadians(
        normalizeAngle(gmst + observerLongitude)
    )

    val hourAngle = lst - Math.toRadians(ra)

    val latitude = Math.toRadians(observerLatitude)
    val declination = Math.toRadians(dec)

    val altitude = Math.asin(
        kotlin.math.sin(latitude) *
        kotlin.math.sin(declination) +
        kotlin.math.cos(latitude) *
        kotlin.math.cos(declination) *
        kotlin.math.cos(hourAngle)
    )

    val azimuth = Math.atan2(
        kotlin.math.sin(hourAngle),
        kotlin.math.cos(hourAngle) *
        kotlin.math.sin(latitude) -
        kotlin.math.tan(declination) *
        kotlin.math.cos(latitude)
    ) + Math.PI

    return Pair(
        Math.toDegrees(altitude),
        normalizeAngle(Math.toDegrees(azimuth))
    )
}

// STEREOGRAPHIC PROJECTION

private fun projectSkyPosition(
    altitude: Double,
    azimuth: Double,
    cx: Float,
    cy: Float,
    skyRadius: Float
): SkyPoint? {

    if (altitude < 0.0) return null

    val altitudeClamped =
        altitude.coerceAtMost(90.0)

    val angularDistance = Math.toRadians(
        (90.0 - altitudeClamped) / 2.0
    )

    val distance =
        skyRadius * kotlin.math.tan(angularDistance).toFloat()

    val az = Math.toRadians(azimuth)

    return SkyPoint(
        cx + distance * kotlin.math.sin(az).toFloat(),
        cy - distance * kotlin.math.cos(az).toFloat()
    )
}

// DRAW A CELESTIAL CURVE

private fun drawCelestialCurve(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    skyRadius: Float,
    declinationFunction: (Double) -> Pair<Double, Double>,
    curveColor: Int,
    thickness: Float
) {

    val path = android.graphics.Path()

    var drawing = false

    for (degree in 0..360 step 2) {

        val coordinates =
            declinationFunction(degree.toDouble())

        val position = equatorialToHorizontal(
            coordinates.first,
            coordinates.second
        )

        val point = projectSkyPosition(
            position.first,
            position.second,
            cx,
            cy,
            skyRadius
        )

        if (point != null) {

            if (!drawing) {
                path.moveTo(point.x, point.y)
                drawing = true
            } else {
                path.lineTo(point.x, point.y)
            }

        } else {
            drawing = false
        }
    }

    paint.style = Paint.Style.STROKE
    paint.color = curveColor
    paint.strokeWidth = thickness

    canvas.drawPath(path, paint)
}

// COMPLETE COORDINATE GRID

private fun drawCoordinateSystem(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float
) {

    val skyRadius = radius * 0.56f

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.3f
    paint.color = gold

    // HORIZON

    canvas.drawCircle(
        cx, cy, skyRadius, paint
    )

    // ALTITUDE CIRCLES

    val altitudeLevels = listOf(
        15.0, 30.0, 45.0, 60.0, 75.0
    )

    for (altitude in altitudeLevels) {

        val distance =
            skyRadius *
            kotlin.math.tan(
                Math.toRadians((90.0 - altitude) / 2.0)
            ).toFloat()

        paint.color = muted
        paint.strokeWidth = 0.8f

        canvas.drawCircle(
            cx, cy, distance, paint
        )

        paint.style = Paint.Style.FILL
        paint.color = cream
        paint.textSize = radius * 0.045f
        paint.textAlign = Paint.Align.LEFT

        canvas.drawText(
            "${altitude.toInt()}°",
            cx + distance + radius * 0.012f,
            cy,
            paint
        )

        paint.style = Paint.Style.STROKE
    }

    // AZIMUTH LINES

    for (azimuth in 0 until 360 step 15) {

        val angle = Math.toRadians(
            azimuth.toDouble()
        )

        val x = cx +
            skyRadius * kotlin.math.sin(angle).toFloat()

        val y = cy -
            skyRadius * kotlin.math.cos(angle).toFloat()

        paint.color =
            if (azimuth % 45 == 0) gold else muted

        paint.strokeWidth =
            if (azimuth % 45 == 0) 1.3f else 0.6f

        canvas.drawLine(
            cx, cy, x, y, paint
        )
    }

    // NORTH-SOUTH MERIDIAN

    paint.color = gold
    paint.strokeWidth = 2f

    canvas.drawLine(
        cx,
        cy - skyRadius,
        cx,
        cy + skyRadius,
        paint
    )

    // ZENITH

    paint.style = Paint.Style.FILL
    paint.color = gold

    canvas.drawCircle(
        cx, cy, radius * 0.018f, paint
    )

    paint.textSize = radius * 0.045f
    paint.textAlign = Paint.Align.CENTER

    canvas.drawText(
        "ZENITH",
        cx,
        cy - radius * 0.025f,
        paint
    )

    // CARDINAL LABELS

    val directions = listOf(
        "N", "E", "S", "W"
    )

    for (i in 0 until 4) {

        val azimuth = Math.toRadians(
            i * 90.0
        )

        val x = cx +
            (skyRadius + radius * 0.035f) *
            kotlin.math.sin(azimuth).toFloat()

        val y = cy -
            (skyRadius + radius * 0.035f) *
            kotlin.math.cos(azimuth).toFloat()

        paint.color = gold
        paint.textSize = radius * 0.065f

        canvas.drawText(
            directions[i],
            x,
            y + paint.textSize / 3f,
            paint
        )
    }

    // CELESTIAL EQUATOR

    drawCelestialCurve(
        canvas,
        cx,
        cy,
        skyRadius,
        { ra ->
            Pair(ra, 0.0)
        },
        cream,
        1.5f
    )

    // ECLIPTIC

    val jd =
        observationTimeMillis / 86400000.0 + 2440587.5

    val d = jd - 2451545.0

    val obliquity = 23.4393 -
        0.0000004 * d

    drawCelestialCurve(
        canvas,
        cx,
        cy,
        skyRadius,
        { longitude ->

            val lambda = Math.toRadians(longitude)
            val epsilon = Math.toRadians(obliquity)

            val ra = normalizeAngle(
                Math.toDegrees(
                    Math.atan2(
                        kotlin.math.sin(lambda) *
                            kotlin.math.cos(epsilon),
                        kotlin.math.cos(lambda)
                    )
                )
            )

            val dec = Math.toDegrees(
                Math.asin(
                    kotlin.math.sin(epsilon) *
                    kotlin.math.sin(lambda)
                )
            )

            Pair(ra, dec)
        },
        gold,
        2f
    )

    // LEGEND

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.LEFT
    paint.textSize = radius * 0.045f

    paint.color = cream

    canvas.drawText(
        "EQUATOR",
        cx - skyRadius * 0.92f,
        cy + skyRadius * 0.88f,
        paint
    )

    paint.color = gold

    canvas.drawText(
        "ECLIPTIC",
        cx + skyRadius * 0.30f,
        cy + skyRadius * 0.88f,
        paint
    )

    paint.color = muted

    canvas.drawText(
        "NADIR: OPPOSITE HEMISPHERE",
        cx,
        cy + radius * 0.64f,
        paint
    )
}
    // JAFARIYEH — CONSTELLATION CONNECTIONS

private val constellationLines = listOf(

    // ORION
    "Betelgeuse" to "Bellatrix",
    "Bellatrix" to "Rigel",
    "Rigel" to "Saiph",
    "Saiph" to "Betelgeuse",

    // URSA MAJOR
    "Dubhe" to "Merak",
    "Merak" to "Phecda",
    "Phecda" to "Megrez",
    "Megrez" to "Alioth",
    "Alioth" to "Mizar",
    "Mizar" to "Alkaid",

    // CASSIOPEIA
    "Caph" to "Schedar",
    "Schedar" to "Gamma Cas",
    "Gamma Cas" to "Ruchbah",
    "Ruchbah" to "Segin"
)

// DRAW STARS AND CONSTELLATIONS

private fun drawStarField(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float
) {

    val skyRadius = radius * 0.56f

    // PROJECT VISIBLE STARS

    val projectedStars = starCatalogue.mapNotNull { star ->

        val currentCoordinates = precessJ2000ToDate(
    star.ra,
    star.dec
)

val horizontal = equatorialToHorizontal(
    currentCoordinates.first,
    currentCoordinates.second
)

        val point = projectSkyPosition(
            horizontal.first,
            horizontal.second,
            cx,
            cy,
            skyRadius
        )

        if (point != null) {
            star.name to point
        } else {
            null
        }

    }.toMap()

    // DRAW CONSTELLATION CONNECTIONS

    paint.style = Paint.Style.STROKE
    paint.color = muted
    paint.strokeWidth = radius * 0.0025f

    for ((first, second) in constellationLines) {

        val p1 = projectedStars[first]
        val p2 = projectedStars[second]

        if (p1 != null && p2 != null) {

            canvas.drawLine(
                p1.x, p1.y,
                p2.x, p2.y,
                paint
            )
        }
    }

    // DRAW STAR POINTS

    paint.style = Paint.Style.FILL

    val brightStars = setOf(
        "Sirius",
        "Vega",
        "Arcturus",
        "Capella",
        "Rigel",
        "Betelgeuse",
        "Polaris"
    )

    for (star in starCatalogue) {

        val point = projectedStars[star.name] ?: continue

        paint.color = gold

        val size = if (star.name in brightStars) {
            radius * 0.018f
        } else {
            radius * 0.010f
        }

        canvas.drawCircle(
            point.x,
            point.y,
            size,
            paint
        )
    }

    // LABEL PRINCIPAL STARS

    val labelledStars = listOf(
        "Sirius",
        "Polaris",
        "Vega",
        "Arcturus",
        "Rigel",
        "Betelgeuse",
        "Capella"
    )

    paint.color = cream
    paint.textSize = radius * 0.035f
    paint.textAlign = Paint.Align.LEFT
    paint.style = Paint.Style.FILL

    for (name in labelledStars) {

        val point = projectedStars[name]

        if (point != null) {

            canvas.drawText(
                name,
                point.x + radius * 0.018f,
                point.y - radius * 0.018f,
                paint
            )
        }
    }
}
        fun setMode(newMode: String) {
            mode = newMode
            invalidate()
        }
private fun drawNavigation(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float
) {
    val compassPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    compassPaint.style = Paint.Style.STROKE
    compassPaint.strokeWidth = 2f
    compassPaint.color = Color.rgb(224, 181, 91)

    // Outer compass circle
    canvas.drawCircle(
        cx,
        cy,
        radius * 0.82f,
        compassPaint
    )

    // Inner compass circle
    canvas.drawCircle(
        cx,
        cy,
        radius * 0.72f,
        compassPaint
    )

    // Rotate compass according to device heading
    canvas.save()
    canvas.rotate(
        -navigationHeading.toFloat(),
        cx,
        cy
    )

    // Compass markings
    for (i in 0 until 360 step 5) {

        val angle = Math.toRadians(i.toDouble())

        val major = i % 30 == 0

        val innerRadius =
            if (major) radius * 0.70f
            else radius * 0.76f

        val outerRadius = radius * 0.82f

        val x1 = cx + kotlin.math.sin(angle).toFloat() * innerRadius
        val y1 = cy - kotlin.math.cos(angle).toFloat() * innerRadius

        val x2 = cx + kotlin.math.sin(angle).toFloat() * outerRadius
        val y2 = cy - kotlin.math.cos(angle).toFloat() * outerRadius

        compassPaint.strokeWidth =
            if (major) 3f else 1.2f

        canvas.drawLine(
            x1,
            y1,
            x2,
            y2,
            compassPaint
        )
    }

    // Cardinal directions
    compassPaint.style = Paint.Style.FILL
    compassPaint.textAlign = Paint.Align.CENTER
    compassPaint.textSize = radius * 0.10f
    compassPaint.typeface = android.graphics.Typeface.DEFAULT_BOLD

    val directions = listOf(
        "N" to 0,
        "E" to 90,
        "S" to 180,
        "W" to 270
    )

    for ((label, degree) in directions) {

        val angle = Math.toRadians(degree.toDouble())

        val x = cx +
            kotlin.math.sin(angle).toFloat() * radius * 0.61f

        val y = cy -
            kotlin.math.cos(angle).toFloat() * radius * 0.61f

        canvas.drawText(
            label,
            x,
            y + radius * 0.035f,
            compassPaint
        )
    }

    // Qibla direction
    val qiblaAngle = Math.toRadians(qiblaBearing)

    val qiblaX = cx +
        kotlin.math.sin(qiblaAngle).toFloat() * radius * 0.68f

    val qiblaY = cy -
        kotlin.math.cos(qiblaAngle).toFloat() * radius * 0.68f

    compassPaint.color = Color.rgb(224, 181, 91)
    compassPaint.strokeWidth = 5f

    canvas.drawLine(
        cx,
        cy,
        qiblaX,
        qiblaY,
        compassPaint
    )

    canvas.restore()

    // Centre point
    compassPaint.color = Color.WHITE
    canvas.drawCircle(
        cx,
        cy,
        radius * 0.035f,
        compassPaint
    )

    // Heading information
    compassPaint.color = Color.WHITE
    compassPaint.textAlign = Paint.Align.CENTER
    compassPaint.textSize = radius * 0.10f

    canvas.drawText(
        "HEADING: ${navigationHeading.toInt()}°",
        cx,
        cy + radius * 1.02f,
        compassPaint
    )

    canvas.drawText(
        "QIBLA: ${qiblaBearing.toInt()}°",
        cx,
        cy + radius * 1.16f,
        compassPaint
    )

    compassPaint.textSize = radius * 0.075f

    canvas.drawText(
        if (navigationSensorAvailable)
            "COMPASS ACTIVE"
        else
            "COMPASS UNAVAILABLE",
        cx,
        cy + radius * 1.29f,
        compassPaint
    )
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
// ASTROLABE CELESTIAL COORDINATE SYSTEM

if (mode == "ASTROLABE" || mode == "SKY") {

    drawCoordinateSystem(
        canvas,
        cx,
        cy,
        radius
    )

    drawStarField(
        canvas,
        cx,
        cy,
        radius
    )
}
            if (mode != "ASTROLABE" && mode != "NAV") {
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
    }
          // ==========================================
// SOLAR–LUNAR INFORMATION DISPLAY
// ==========================================

paint.color = cream
paint.textAlign = Paint.Align.CENTER
paint.textSize = radius * 0.060f

if (mode == "ASTROLABE") {

    // SUN INFORMATION

    paint.color = gold

    canvas.drawText(
        String.format(
            Locale.US,
            "SUN  ALT %.1f°  AZ %.1f°  DEC %.1f°",
            solarAltitude,
            solarAzimuth,
            solarDeclination
        ),
        cx,
        cy + radius * 0.30f,
        paint
    )

    // MOON POSITION

    paint.color = cream

    canvas.drawText(
        String.format(
            Locale.US,
            "MOON  ALT %.1f°  AZ %.1f°",
            lunarAltitude,
            lunarAzimuth
        ),
        cx,
        cy + radius * 0.38f,
        paint
    )

    // LUNAR PHASE

    paint.color = gold

    paint.textSize = radius * 0.055f

    canvas.drawText(
        lunarPhase,
        cx,
        cy + radius * 0.46f,
        paint
    )

    // ILLUMINATION AND SEPARATION

    paint.color = cream

    canvas.drawText(
        String.format(
            Locale.US,
            "ILLUM %.1f%%   SEP %.1f°",
            lunarIllumination,
            lunarSeparation
        ),
        cx,
        cy + radius * 0.54f,
        paint
    )

} else {

    paint.textSize = radius * 0.075f

    val description = when (mode) {
        "TIME" -> "SIX-HOUR TEMPORAL DIAL"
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
}  
if (mode == "TIME") {
// QUADRANS VI — THREE-HAND SYSTEM

// HOUR HAND
val hourRadians = Math.toRadians(hourHandAngle.toDouble())
val hourLength = radius * 0.38f

paint.style = Paint.Style.STROKE
paint.strokeCap = Paint.Cap.ROUND
paint.color = gold
paint.strokeWidth = 5f

canvas.drawLine(
    cx, cy,
    cx + hourLength * kotlin.math.cos(hourRadians).toFloat(),
    cy + hourLength * kotlin.math.sin(hourRadians).toFloat(),
    paint
)

// MINUTE HAND
val minuteRadians = Math.toRadians(minuteHandAngle.toDouble())
val minuteLength = radius * 0.53f

paint.color = cream
paint.strokeWidth = 3f

canvas.drawLine(
    cx, cy,
    cx + minuteLength * kotlin.math.cos(minuteRadians).toFloat(),
    cy + minuteLength * kotlin.math.sin(minuteRadians).toFloat(),
    paint
)

// SECOND HAND
val secondRadians = Math.toRadians(secondHandAngle.toDouble())
val secondLength = radius * 0.62f

paint.color = gold
paint.strokeWidth = 1.5f

canvas.drawLine(
    cx, cy,
    cx + secondLength * kotlin.math.cos(secondRadians).toFloat(),
    cy + secondLength * kotlin.math.sin(secondRadians).toFloat(),
    paint
)

// SECOND HAND COUNTERWEIGHT
val counterLength = radius * 0.12f

canvas.drawLine(
    cx, cy,
    cx - counterLength * kotlin.math.cos(secondRadians).toFloat(),
    cy - counterLength * kotlin.math.sin(secondRadians).toFloat(),
    paint
)
}
// ==========================================
// SUN AND MOON — STEREOGRAPHIC PROJECTION
// ==========================================

if (mode == "ASTROLABE") {

    val skyRadius = radius * 0.56f

    // SUN

    val sunPoint = projectSkyPosition(
        solarAltitude,
        solarAzimuth,
        cx,
        cy,
        skyRadius
    )

    if (sunPoint != null) {

        paint.style = Paint.Style.FILL
        paint.color = gold

        canvas.drawCircle(
            sunPoint.x,
            sunPoint.y,
            radius * 0.035f,
            paint
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f

        canvas.drawCircle(
            sunPoint.x,
            sunPoint.y,
            radius * 0.055f,
            paint
        )
    }

    // MOON

    val moonPoint = projectSkyPosition(
        lunarAltitude,
        lunarAzimuth,
        cx,
        cy,
        skyRadius
    )

    if (moonPoint != null) {

        paint.style = Paint.Style.FILL
        paint.color = cream

        canvas.drawCircle(
            moonPoint.x,
            moonPoint.y,
            radius * 0.032f,
            paint
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f

        canvas.drawCircle(
            moonPoint.x,
            moonPoint.y,
            radius * 0.052f,
            paint
        )
    }
}
if (mode == "NAV") {
    drawNavigation(
        canvas,
        cx,
        cy,
        radius
    )
}
            // CENTRE POINT

            paint.color = gold
            canvas.drawCircle(
                cx, cy, radius * 0.025f, paint
            )
        }
    }
}
