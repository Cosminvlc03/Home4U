package com.example.home4u

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GrocerySelectionAdapter(
    private val items: MutableList<GroceryListSelection>
) : RecyclerView.Adapter<GrocerySelectionAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity_selection, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val selectionItem = items[position]
        val count = selectionItem.groceryList.items.size
        holder.infoText.text = "${selectionItem.groceryList.name} ($count items)"
        holder.checkBox.isChecked = selectionItem.isSelected
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            selectionItem.isSelected = isChecked
        }
    }

    override fun getItemCount() = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkbox_select)
        val infoText: TextView = itemView.findViewById(R.id.text_activity_info)
    }
}