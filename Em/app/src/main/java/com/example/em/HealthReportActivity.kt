package com.example.em

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.pow

class HealthReportActivity : AppCompatActivity() {

    lateinit var nameEditText: EditText
    lateinit var ageEditText: EditText
    lateinit var heightEditText: EditText
    lateinit var weightEditText: EditText
    lateinit var healthReportTextView: TextView
    lateinit var calculateReportBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_report)

        nameEditText = findViewById(R.id.healthName)
        ageEditText = findViewById(R.id.healthAge)
        heightEditText = findViewById(R.id.healthHeight)
        weightEditText = findViewById(R.id.healthWeight)
        healthReportTextView = findViewById(R.id.healthReport)
        calculateReportBtn = findViewById(R.id.calculateReportBtn)

        calculateReportBtn.setOnClickListener {
            val name = nameEditText.text.toString()
            val age = ageEditText.text.toString().toIntOrNull()
            val height = heightEditText.text.toString().toFloatOrNull()
            val weight = weightEditText.text.toString().toFloatOrNull()

            if (name.isNotEmpty() && age != null && height != null && weight != null) {
                val bmi = calculateBMI(weight, height)
                val bmr = calculateBMR(age, weight, height)
                val idealWeight = calculateIdealWeight(height)

                val healthReport = """
                    Name: $name
                    Age: $age
                    Height: ${height}cm
                    Weight: ${weight}kg
                    BMI: $bmi
                    BMR: $bmr kcal/day
                    Ideal Weight: $idealWeight kg
                """.trimIndent()

                healthReportTextView.text = healthReport
            } else {
                Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Calculate BMI (Body Mass Index)
    private fun calculateBMI(weight: Float, height: Float): Float {
        return weight / (height / 100).pow(2)
    }

    // Calculate BMR (Basal Metabolic Rate) using Mifflin-St Jeor Equation
    private fun calculateBMR(age: Int, weight: Float, height: Float): Number {
        return if (age < 18) {
            // BMR calculation for children (use appropriate formula for your app)
            weight * 22 + 500 // This is a simplified example for children.
        } else {
            // For adults: Mifflin-St Jeor Equation for BMR calculation
            10 * weight + 6.25 * height - 5 * age + 5 // For men
        }
    }

    // Calculate Ideal Weight (BMI of 22 is considered healthy for most people)
    private fun calculateIdealWeight(height: Float): Float {
        val idealBMI = 22f
        return idealBMI * (height / 100).pow(2)
    }
}
