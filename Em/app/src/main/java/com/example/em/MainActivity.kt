package com.example.em

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.net.URLEncoder
import java.util.Locale

class MainActivity : AppCompatActivity() {

    lateinit var name: EditText
    lateinit var blood: EditText
    lateinit var condition: EditText
    lateinit var contact: EditText
    lateinit var fusedLocationClient: FusedLocationProviderClient

    companion object {
        const val REQUEST_LOCATION_PERMISSION = 1003
        const val REQUEST_VOICE_RECOGNITION = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI components
        name = findViewById(R.id.name)
        blood = findViewById(R.id.blood)
        condition = findViewById(R.id.condition)
        contact = findViewById(R.id.contact)
        val saveBtn: Button = findViewById(R.id.saveBtn)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        saveBtn.setOnClickListener {
            if (validateInputs()) {
                val prefs = getSharedPreferences("emergency", MODE_PRIVATE).edit()
                prefs.putString("name", name.text.toString())
                prefs.putString("blood", blood.text.toString())
                prefs.putString("condition", condition.text.toString())
                prefs.putString("contact", contact.text.toString())
                prefs.apply()

                Toast.makeText(this, "Details saved successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, EmergencyActivity::class.java))
            } else {
                Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            }
        }

        val callEmergencyBtn: Button = findViewById(R.id.callEmergencyBtn)
        callEmergencyBtn.setOnClickListener {
            makeEmergencyCall()
        }

        val showHospitalsBtn: Button = findViewById(R.id.showHospitalsBtn)
        showHospitalsBtn.setOnClickListener {
            startActivity(Intent(this, HospitalFinderActivity::class.java))
        }

        val policeBtn: Button = findViewById(R.id.findPoliceBtn)
        policeBtn.setOnClickListener {
            openMapWithQuery("police station")
        }

        val fireBtn: Button = findViewById(R.id.findFireBtn)
        fireBtn.setOnClickListener {
            openMapWithQuery("fire station")
        }

        val sosButton: Button = findViewById(R.id.sosButton)
        sosButton.setOnClickListener {
            sendSOSAlert()
        }

        val voiceBtn: Button = findViewById(R.id.voiceAlertBtn)
        voiceBtn.setOnClickListener {
            val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            startActivityForResult(intent, REQUEST_VOICE_RECOGNITION)
        }
    }

    private fun validateInputs(): Boolean {
        return name.text.isNotEmpty() && blood.text.isNotEmpty() &&
                condition.text.isNotEmpty() && contact.text.isNotEmpty()
    }

    private fun openMapWithQuery(query: String) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_LOCATION_PERMISSION)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val uri = Uri.parse("geo:${location.latitude},${location.longitude}?q=$query")
                val mapIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                startActivity(mapIntent)
            } else {
                Toast.makeText(this, "Unable to fetch location.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendSOSAlert() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val address = getAddressFromLocation(location.latitude, location.longitude)

                val message = """
                    🚨 SOS ALERT 🚨
                    Name: ${name.text}
                    Blood Group: ${blood.text}
                    Condition: ${condition.text}
                    Location: https://maps.google.com/?q=${location.latitude},${location.longitude}
                    Address: $address
                """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                startActivity(Intent.createChooser(intent, "Send SOS via:"))
            } else {
                Toast.makeText(this, "Unable to fetch location for SOS.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getAddressFromLocation(latitude: Double, longitude: Double): String {
        val geocoder = Geocoder(this, Locale.getDefault())
        val addresses: List<Address> = geocoder.getFromLocation(latitude, longitude, 1) ?: emptyList()
        return if (addresses.isNotEmpty()) {
            addresses[0].getAddressLine(0) ?: "Address not available"
        } else {
            "Address not available"
        }
    }


    @SuppressLint("MissingPermission")
    private fun sendHealthDataToEmergencyContacts(heartRate: Int, oxygenLevel: Int, activityLevel: String) {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                // Get the address from the location
                val address = getAddressFromLocation(location.latitude, location.longitude)

                // Construct the message with health data
                val message = """
                🚨 Emergency Alert 🚨
                Heart Rate: $heartRate bpm
                Oxygen Level: $oxygenLevel%
                Activity Level: $activityLevel
                Location: https://maps.google.com/?q=${location.latitude},${location.longitude}
                Address: $address
            """.trimIndent()

                try {
                    // URL encode the message
                    val encodedMessage = URLEncoder.encode(message, "UTF-8")
                    val url = "https://wa.me/?text=$encodedMessage"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

                    // Check if WhatsApp is installed
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "WhatsApp is not installed.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    // Handle potential exceptions
                    Toast.makeText(this, "Error while preparing WhatsApp message: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Unable to fetch location.", Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun syncHealthData() {
        // Simulating health data retrieval from a fitness tracker (e.g., Google Fit)
        val fitnessData = getHealthDataFromGoogleFit()

        if (fitnessData != null) {
            val heartRate = fitnessData.heartRate
            val oxygenLevel = fitnessData.oxygenLevel
            val activityLevel = fitnessData.activityLevel

            // Automatically send health data to emergency contacts
            sendHealthDataToEmergencyContacts(heartRate, oxygenLevel, activityLevel)
        } else {
            Toast.makeText(this, "Unable to sync health data.", Toast.LENGTH_SHORT).show()
        }
    }


    private fun getHealthDataFromGoogleFit(): FitnessData? {
        // Replace with actual integration code with Google Fit or other fitness trackers
        // For demonstration, we'll return mock data
        return FitnessData(
            heartRate = 80,   // Example value
            oxygenLevel = 98, // Example value
            activityLevel = "Active" // Example value
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.view_medical_history -> {
                val intent = Intent(this, MedicalHistoryActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.create_alert -> {
                val intent = Intent(this, CreateAlertActivity::class.java)
                startActivity(intent)
                true
            }

            R.id.sync_health_data -> {
                // Open the Health Report Activity when Sync Health Data is clicked
                val intent = Intent(this, HealthReportActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.action_health_suggestions -> {
                // Navigate to the Health Suggestions Activity
                val intent = Intent(this, HealthSuggestionsActivity::class.java)
                startActivity(intent)
                return true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun makeEmergencyCall() {
        val phoneNumber = "tel:1234567890" // Example number, could be the saved contact
        val intent = Intent(Intent.ACTION_CALL, Uri.parse(phoneNumber))

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 1)
        } else {
            startActivity(intent)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            makeEmergencyCall()
        } else {
            Toast.makeText(this, "CALL_PHONE permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_VOICE_RECOGNITION && resultCode == RESULT_OK && data != null) {
            val result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = result?.get(0)?.lowercase(Locale.getDefault()) ?: ""

            Toast.makeText(this, "You said: $spokenText", Toast.LENGTH_LONG).show()  // Debugging

            if ("help me" in spokenText || "emergency" in spokenText) {
                sendSOSAlert()
            }
        }
    }

    data class FitnessData(
        val heartRate: Int,
        val oxygenLevel: Int,
        val activityLevel: String
    )
}
