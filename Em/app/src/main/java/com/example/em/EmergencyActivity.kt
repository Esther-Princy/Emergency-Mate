package com.example.em
import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class EmergencyActivity : AppCompatActivity() {

    lateinit var alertMsg: TextView
    lateinit var userInfo: TextView
    lateinit var callBtn: Button
    lateinit var fusedLocationClient: FusedLocationProviderClient

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency)

        alertMsg = findViewById(R.id.alertMsg)
        userInfo = findViewById(R.id.userInfo)
        callBtn = findViewById(R.id.callBtn)

        val prefs = getSharedPreferences("emergency", MODE_PRIVATE)
        val name = prefs.getString("name", "")
        val blood = prefs.getString("blood", "")
        val condition = prefs.getString("condition", "")
        val contact = prefs.getString("contact", "")

        userInfo.text = """
            Name: $name
            Blood Group: $blood
            Condition: $condition
            Contact: $contact
        """.trimIndent()

        callBtn.setOnClickListener {
            val callIntent = Intent(Intent.ACTION_CALL)
            callIntent.data = Uri.parse("tel:$contact")
            startActivity(callIntent)
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        getLastLocation()
    }

    @SuppressLint("SetTextI18n")
    private fun getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = location.latitude
                val lon = location.longitude

                // Simulate emergency zone (e.g., if lat/lon near 10.0/77.0)
                if (lat in 9.5..10.5 && lon in 76.5..77.5) {
                    alertMsg.text = "⚠️ Emergency Nearby! Stay alert!"
                } else {
                    alertMsg.text = "✅ You're in a safe zone."
                }
            } else {
                alertMsg.text = "Couldn't get location."
            }
        }
    }
}
