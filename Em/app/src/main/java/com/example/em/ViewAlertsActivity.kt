package com.example.em

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.em.databinding.ActivityViewAlertsBinding

class ViewAlertsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewAlertsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewAlertsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve the alert data passed from com.example.em.CreateAlertActivity
        val alertType = intent.getStringExtra("alertType")
        val alertDescription = intent.getStringExtra("alertDescription")
        val alertLocation = intent.getStringExtra("alertLocation")

        // Set the alert details in the TextViews
        binding.tvAlertType.text = "Alert Type: $alertType"
        binding.tvAlertDescription.text = "Description: $alertDescription"
        binding.tvAlertLocation.text = "Location: $alertLocation"
    }
}
