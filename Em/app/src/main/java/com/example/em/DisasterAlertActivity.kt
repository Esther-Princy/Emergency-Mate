package com.example.em

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class DisasterAlertActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var userLocation: Location? = null
    private lateinit var alertTextView: TextView
    private lateinit var checkAlertsButton: Button

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disaster_alert)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        alertTextView = findViewById(R.id.alertTextView)
        checkAlertsButton = findViewById(R.id.checkAlertsButton)

        if (checkLocationPermission()) {
            getLastKnownLocation()
        }

        checkAlertsButton.setOnClickListener {
            userLocation?.let { location ->
                fetchDisasterAlerts(location.latitude, location.longitude)
            } ?: run {
                alertTextView.text = "Location not available."
            }
        }
    }

    private fun checkLocationPermission(): Boolean {
        return if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            false
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                userLocation = location
                fetchDisasterAlerts(location.latitude, location.longitude)
            } else {
                alertTextView.text = "Unable to retrieve location."
            }
        }.addOnFailureListener {
            alertTextView.text = "Error retrieving location."
        }
    }

    private fun fetchDisasterAlerts(latitude: Double, longitude: Double) {
      //  val apiKey = "010f06c3a13f06507605ab1c37a1734a" // Replace with your actual API key
        val apiKey = "b1f4e940ba197c4c4d43e365b9d58782"
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        apiService.getWeatherAlerts(latitude, longitude, "current,minutely,daily", apiKey)
            .enqueue(object : Callback<WeatherAlerts> {
                override fun onResponse(call: Call<WeatherAlerts>, response: Response<WeatherAlerts>) {
                    if (response.isSuccessful) {
                        val alerts = response.body()?.alerts
                        if (alerts.isNullOrEmpty()) {
                            alertTextView.text = "No alerts found."
                        } else {
                            val alertMessages = alerts.joinToString("\n\n") {
                                "Event: ${it.event}\nDescription: ${it.description}"
                            }
                            alertTextView.text = alertMessages
                        }
                    } else {
                        alertTextView.text = "Failed to fetch alerts."
                    }
                }

                override fun onFailure(call: Call<WeatherAlerts>, t: Throwable) {
                    alertTextView.text = "Failed to load alerts: ${t.localizedMessage}"
                }
            })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                getLastKnownLocation()
            } else {
                Toast.makeText(this, "Location permission is required for disaster alerts.", Toast.LENGTH_LONG).show()
            }
        }
    }
}

// Retrofit API service interface
interface ApiService {
    @GET("data/2.5/onecall")
    fun getWeatherAlerts(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("exclude") exclude: String,
        @Query("appid") apiKey: String
    ): Call<WeatherAlerts>
}

// Data model for WeatherAlerts response
data class WeatherAlerts(
    val alerts: List<Alert>?
)

data class Alert(
    val event: String,
    val description: String
)
