package com.example.em

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.em.databinding.ActivityCreateAlertBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class CreateAlertActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateAlertBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val locationPermissionRequestCode = 1000

    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var locationAddress: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        requestAllPermissions()

        binding.btnCreateAlert.setOnClickListener {
            val alertType = binding.etAlertType.text.toString()
            val alertDescription = binding.etAlertDescription.text.toString()

            if (alertType.isNotEmpty() && alertDescription.isNotEmpty() && locationAddress.isNotEmpty()) {
                sendEmergencyAlert(alertType, alertDescription)

                val intent = Intent(this, ViewAlertsActivity::class.java)
                intent.putExtra("alertType", alertType)
                intent.putExtra("alertDescription", alertDescription)
                intent.putExtra("alertLocation", locationAddress)
                startActivity(intent)

                binding.etAlertType.text.clear()
                binding.etAlertDescription.text.clear()
            } else {
                showError("Please enter all fields and allow location access.")
            }
        }

        val isInstalled = isAppInstalled("com.whatsapp")
        Log.d("WhatsAppCheck", "Installed: $isInstalled")
    }

    private fun requestAllPermissions() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED)
            permissions.add(Manifest.permission.READ_CONTACTS)

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 1)
        } else {
            getLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location: Location? ->
            if (location != null) {
                latitude = location.latitude
                longitude = location.longitude
                getAddressFromLocation(latitude, longitude)
            } else {
                Toast.makeText(this, "Unable to get location.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getAddressFromLocation(lat: Double, lng: Double) {
        try {
            val geocoder = Geocoder(this)
            val addresses: List<Address>? = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val address: Address = addresses[0]
                locationAddress = address.getAddressLine(0)
                Toast.makeText(this, "Location: $locationAddress", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Unable to get address.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error fetching address: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendEmergencyAlert(alertType: String, alertDescription: String) {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val message = """
                🚨 Emergency Alert 🚨
                Type: $alertType
                Description: $alertDescription
                Location: https://maps.google.com/?q=${location.latitude},${location.longitude}
            """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    setPackage("com.whatsapp")
                }

                try {
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "WhatsApp is not installed or failed to open.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Unable to get location.", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun getContacts(): List<String> {
        val contactsList = mutableListOf<String>()
        val cursor: Cursor? = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, null, null, null
        )

        cursor?.use {
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            if (numberIndex >= 0) {
                while (it.moveToNext()) {
                    val number = it.getString(numberIndex)
                    contactsList.add(number)
                }
            }
        }

        return contactsList
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
