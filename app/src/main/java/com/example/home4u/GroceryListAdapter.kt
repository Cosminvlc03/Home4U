package com.example.home4u

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GroceryListAdapter(
    private val lists: List<GroceryList>,
    private val onClick: (GroceryList) -> Unit
) : RecyclerView.Adapter<GroceryListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val infoText: TextView = view.findViewById(R.id.text_list_info)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grocery_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val list = lists[position]
        holder.infoText.text = "${list.name} (${list.items.size} items)"
        holder.itemView.setOnClickListener {
            onClick(list)
        }
    }

    override fun getItemCount() = lists.size
}