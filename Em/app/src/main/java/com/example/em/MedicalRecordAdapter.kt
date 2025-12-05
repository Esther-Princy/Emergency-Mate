package com.example.em

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class MedicalRecordAdapter(private val records: List<MedicalRecord>) :
    RecyclerView.Adapter<MedicalRecordAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameText: TextView = view.findViewById(R.id.nameText)
        val ageText: TextView = view.findViewById(R.id.ageText)
        val categoryText: TextView = view.findViewById(R.id.categoryText)
        val conditionText: TextView = view.findViewById(R.id.conditionText)
        val qrImage: ImageView = view.findViewById(R.id.qrImage)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_medical_record_item, parent, false)  // Inflate the layout
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = records.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        holder.nameText.text = "Name: ${record.name}"
        holder.ageText.text = "Age: ${record.age}"
        holder.categoryText.text = "Category: ${record.category}"
        holder.conditionText.text = "Condition: ${record.condition}"

        val qrText = "Name: ${record.name}\nAge: ${record.age}\nCategory: ${record.category}\nCondition: ${record.condition}"
        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(qrText, BarcodeFormat.QR_CODE, 400, 400)
            holder.qrImage.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}