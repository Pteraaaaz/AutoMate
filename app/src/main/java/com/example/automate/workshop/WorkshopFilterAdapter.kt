package com.example.automate.workshop

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R

class WorkshopFilterAdapter(
    private val filters: List<String>,
    private val onFilterSelected: (String) -> Unit,
    private var selectedFilter: String = "Semua"
) : RecyclerView.Adapter<WorkshopFilterAdapter.FilterViewHolder>() {

    class FilterViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val name: TextView =
            view.findViewById(R.id.txtFilterName)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FilterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workshop_filter, parent, false)

        return FilterViewHolder(view)
    }


    override fun onBindViewHolder(
        holder: FilterViewHolder,
        position: Int
    ) {
        val filter = filters[position]

        holder.name.text = filter

        val isSelected = filter == selectedFilter

        holder.name.setTextColor(
            holder.itemView.context.getColor(
                if (isSelected) R.color.white
                else R.color.navy
            )
        )

        holder.name.setBackgroundResource(
            if (isSelected) R.drawable.bg_filter_selected
            else R.drawable.bg_filter_unselected
        )

        holder.itemView.setOnClickListener {
            val oldPosition = filters.indexOf(selectedFilter)
            selectedFilter = filter

            if (oldPosition >= 0) notifyItemChanged(oldPosition)
            notifyItemChanged(position)

            onFilterSelected(filter)
        }
    }


    override fun getItemCount(): Int = filters.size
}