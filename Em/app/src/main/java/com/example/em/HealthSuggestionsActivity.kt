package com.example.em

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HealthSuggestionsActivity : AppCompatActivity() {

    private lateinit var activityLevelInput: EditText
    private lateinit var systolicInput: EditText
    private lateinit var diastolicInput: EditText
    private lateinit var waterIntakeInput: EditText
    private lateinit var suggestionsTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_suggestions)

        // Initialize input fields
        activityLevelInput = findViewById(R.id.activityLevelInput)
        systolicInput = findViewById(R.id.bloodPressureSystolicInput)
        diastolicInput = findViewById(R.id.bloodPressureDiastolicInput)
        waterIntakeInput = findViewById(R.id.waterIntakeInput)
        suggestionsTextView = findViewById(R.id.suggestionsTextView)
    }

    // Called when the user clicks the "Get Health Suggestions" button
    fun onGetSuggestionsClicked(view: View) {
        // Validate and collect user input
        val activityLevel = activityLevelInput.text.toString().toIntOrNull() ?: 0
        val systolic = systolicInput.text.toString().toIntOrNull() ?: 0
        val diastolic = diastolicInput.text.toString().toIntOrNull() ?: 0
        val waterIntake = waterIntakeInput.text.toString().toFloatOrNull() ?: 0f

        // Generate health suggestions based on the input data
        generateHealthSuggestions(activityLevel, systolic, diastolic, waterIntake)
    }

    // Generate personalized health suggestions
    private fun generateHealthSuggestions(activityLevel: Int, systolic: Int, diastolic: Int, waterIntake: Float) {
        val suggestions = ArrayList<String>()

        // Suggest increasing activity if the level is low
        if (activityLevel < LOW_ACTIVITY_THRESHOLD) {
            suggestions.add("Consider increasing your daily physical activity.")
        }

        // Suggest hydration based on activity level
        if (activityLevel > HIGH_ACTIVITY_THRESHOLD && waterIntake < MIN_WATER_INTAKE) {
            suggestions.add("You might need to increase your daily water intake, especially after intense activity.")
        }

        // Suggest scheduling a check-up based on blood pressure
        if (systolic > HIGH_BLOOD_PRESSURE_SYS || diastolic > HIGH_BLOOD_PRESSURE_DIA) {
            suggestions.add("Your blood pressure is high. It's a good idea to schedule a check-up with your doctor.")
        }

        // Display the suggestions
        if (suggestions.isNotEmpty()) {
            suggestionsTextView.text = suggestions.joinToString("\n\n")
        } else {
            suggestionsTextView.text = "Your health data seems normal. Keep maintaining a healthy lifestyle!"
        }
    }

    companion object {
        private const val LOW_ACTIVITY_THRESHOLD = 30
        private const val HIGH_ACTIVITY_THRESHOLD = 50
        private const val MIN_WATER_INTAKE = 2.0f
        private const val HIGH_BLOOD_PRESSURE_SYS = 140
        private const val HIGH_BLOOD_PRESSURE_DIA = 90
    }
}