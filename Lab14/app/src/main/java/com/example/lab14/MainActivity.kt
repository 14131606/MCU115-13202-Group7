package com.example.lab14

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.android.PolyUtil
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private var currentPolyline: Polyline? = null

    private val taipei101 = LatLng(25.033611, 121.565000)
    private val taipeiMainStation = LatLng(25.047924, 121.517081)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnCar).setOnClickListener {
            fetchDirections("driving")
        }
        findViewById<Button>(R.id.btnWalk).setOnClickListener {
            fetchDirections("walking")
        }
        findViewById<Button>(R.id.btnBike).setOnClickListener {
            fetchDirections("bicycling")
        }

        loadMap()
    }

    private fun loadMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        map.addMarker(
            MarkerOptions()
                .position(taipei101)
                .title("台北101")
                .draggable(true)
        )
        map.addMarker(
            MarkerOptions()
                .position(taipeiMainStation)
                .title("台北車站")
                .draggable(true)
        )

        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(25.04, 121.54), 13f)
        )

        // 預設載入走路路線
        fetchDirections("walking")

        val isFineGranted = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val isCoarseGranted = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (isFineGranted || isCoarseGranted) {
            map.isMyLocationEnabled = true
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                0
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 0 && grantResults.isNotEmpty() &&
            grantResults.any { it == PackageManager.PERMISSION_GRANTED }
        ) {
            loadMap()
        }
    }

    private fun getApiKey(): String? {
        val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
        return appInfo.metaData?.getString("com.google.android.geo.API_KEY")
    }

    private fun fetchDirections(mode: String) {
        val apiKey = getApiKey()
        if (apiKey.isNullOrEmpty()) {
            Toast.makeText(this, "API Key Missing", Toast.LENGTH_SHORT).show()
            return
        }

        val travelMode = when (mode) {
            "driving" -> "DRIVE"
            "walking" -> "WALK"
            "bicycling" -> "BICYCLE"
            else -> "WALK"
        }

        val urlString = "https://routes.googleapis.com/directions/v2:computeRoutes"

        thread {
            try {
                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("X-Goog-Api-Key", apiKey)
                conn.setRequestProperty("X-Goog-FieldMask", "routes.polyline.encodedPolyline")
                conn.doOutput = true

                val jsonBody = """
                    {
                      "origin": {
                        "location": {
                          "latLng": {
                            "latitude": ${taipei101.latitude},
                            "longitude": ${taipei101.longitude}
                          }
                        }
                      },
                      "destination": {
                        "location": {
                          "latLng": {
                            "latitude": ${taipeiMainStation.latitude},
                            "longitude": ${taipeiMainStation.longitude}
                          }
                        }
                      },
                      "travelMode": "$travelMode"
                    }
                """.trimIndent()

                conn.outputStream.use { os ->
                    os.write(jsonBody.toByteArray(Charsets.UTF_8))
                }

                val responseCode = conn.responseCode
                val stream = if (responseCode == 200) conn.inputStream else conn.errorStream
                val jsonResult = stream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(jsonResult)

                if (responseCode == 200 && jsonObject.has("routes")) {
                    val routes = jsonObject.getJSONArray("routes")
                    if (routes.length() > 0) {
                        val encodedPoints = routes.getJSONObject(0)
                            .getJSONObject("polyline")
                            .getString("encodedPolyline")
                        val decodedPath = PolyUtil.decode(encodedPoints)

                        runOnUiThread {
                            currentPolyline?.remove()
                            val polylineOptions = PolylineOptions()
                                .addAll(decodedPath)
                                .color(Color.RED)
                                .width(15f)
                            currentPolyline = googleMap?.addPolyline(polylineOptions)
                        }
                    }
                } else {
                    val errMsg = jsonObject.optJSONObject("error")?.optString("message") ?: "HTTP $responseCode"
                    runOnUiThread {
                        Toast.makeText(this, "路線查詢失敗: $errMsg", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "錯誤: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}