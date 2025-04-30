package com.example.malvoyantapp.objectDetection

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.malvoyantapp.R

class DetectedObjectsAdapter : RecyclerView.Adapter<DetectedObjectsAdapter.ViewHolder>() {

    private val items = mutableListOf<BoundingBox>()


    fun updateItems(newItems: List<BoundingBox>) {
        items.clear()
        items.addAll(newItems.take(3)) // Show a maximum of 3 items
        notifyDataSetChanged()
    }
    fun updateItem(updatedItem: BoundingBox) {
        val position = items.indexOfFirst { it == updatedItem }
        if (position != -1) {
            items[position] = updatedItem
            notifyItemChanged(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detected_object, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)
    }



    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val objectClass: TextView = itemView.findViewById(R.id.objectClass)
        private val ocrText: TextView = itemView.findViewById(R.id.ocrText)

        fun bind(boundingBox: BoundingBox) {
            // Display object class
            objectClass.text = boundingBox.clsName

            // Display OCR text if available
            boundingBox.recognizedText?.let { text ->
                ocrText.text = text
                ocrText.visibility = View.VISIBLE
            } ?: run {
                ocrText.visibility = View.GONE
            }
        }
    }
}