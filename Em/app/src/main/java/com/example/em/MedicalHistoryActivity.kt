package com.example.em

import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream

class MedicalHistoryActivity : AppCompatActivity() {

    private lateinit var dbHelper: MedicalRecordDatabaseHelper
    private lateinit var adapter: MedicalRecordAdapter
    private lateinit var medicalRecords: MutableList<MedicalRecord>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medical_history)

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val ageInput = findViewById<EditText>(R.id.ageInput)
        val categoryInput = findViewById<EditText>(R.id.categoryInput)
        val conditionInput = findViewById<EditText>(R.id.conditionInput)
        val addBtn = findViewById<Button>(R.id.addMedicalBtn)
        //val shareBtn = findViewById<Button>(R.id.sharePdfBtn)
        val exportBtn = findViewById<Button>(R.id.exportPdfBtn)
        val recyclerView = findViewById<RecyclerView>(R.id.medicalRecycler)

        dbHelper = MedicalRecordDatabaseHelper(this)
        medicalRecords = dbHelper.getAllRecords().toMutableList()
        adapter = MedicalRecordAdapter(medicalRecords)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        addBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val age = ageInput.text.toString().trim()
            val category = categoryInput.text.toString().trim()
            val condition = conditionInput.text.toString().trim()

            if (name.isNotEmpty() && age.isNotEmpty() && category.isNotEmpty() && condition.isNotEmpty()) {
                val record = MedicalRecord(name = name, age = age, category = category, condition = condition)
                val id = dbHelper.addRecord(record)
                if (id != -1L) {
                    medicalRecords.add(record.copy(id = id))
                    adapter.notifyItemInserted(medicalRecords.size - 1)

                    nameInput.text.clear()
                    ageInput.text.clear()
                    categoryInput.text.clear()
                    conditionInput.text.clear()
                    Toast.makeText(this, "Record added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error saving record", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

   /*     shareBtn.setOnClickListener {
            if (medicalRecords.isEmpty()) {
                Toast.makeText(this, "No records to share", Toast.LENGTH_SHORT).show()
            } else {
                shareRecordsAsPDF()
            }
        } */

        exportBtn.setOnClickListener {
            if (medicalRecords.isEmpty()) {
                Toast.makeText(this, "No records to export", Toast.LENGTH_SHORT).show()
            } else {
                exportRecordsToPdf()
            }
        }
    }

   /* private fun shareRecordsAsPDF() {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply { textSize = 12f }

        var y = 25f
        for ((i, record) in medicalRecords.withIndex()) {
            canvas.drawText("${i + 1}. ${record.name}, ${record.age}, ${record.category}, ${record.condition}", 10f, y, paint)
            y += 25f
        }

        document.finishPage(page)

        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "MedicalHistory.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()

        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            `package` = "com.whatsapp"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp not installed!", Toast.LENGTH_SHORT).show()
        }
    } */

    private fun exportRecordsToPdf() {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply { textSize = 12f }

        var y = 25f
        medicalRecords.forEachIndexed { i, record ->
            canvas.drawText("${i + 1}. ${record.name}, ${record.age}, ${record.category}, ${record.condition}", 10f, y, paint)
            y += 25f
        }

        document.finishPage(page)

        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "MedicalHistory.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()

        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(intent, "Share PDF via:"))
    }
}
