package com.example.automate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.vehicle.Vehicle
import com.google.android.material.card.MaterialCardView

class VehicleAdapter(
    private val onSelect: (Vehicle) -> Unit,
    private val onEdit: (Vehicle) -> Unit,
    private val onDelete: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    private val vehicles = mutableListOf<Vehicle>()
    private var activeVehicleId: String? = null

    class VehicleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtVehicleName: TextView =
            view.findViewById(R.id.txtVehicleName)

        val txtActive: TextView =
            view.findViewById(R.id.txtActive)

        val txtVehicleDetails: TextView =
            view.findViewById(R.id.txtVehicleDetails)

        val btnSelectVehicle: Button =
            view.findViewById(R.id.btnSelectVehicle)

        val btnEditVehicle: Button =
            view.findViewById(R.id.btnEditVehicle)

        val btnDeleteVehicle: Button =
            view.findViewById(R.id.btnDeleteVehicle)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VehicleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vehicle, parent, false)

        return VehicleViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: VehicleViewHolder,
        position: Int
    ) {
        val vehicle = vehicles[position]
        val isActive = vehicle.id == activeVehicleId

        val card = holder.itemView as MaterialCardView

        if (isActive) {
            card.strokeColor = android.graphics.Color.parseColor("#FF9800")
            card.strokeWidth = (2 * holder.itemView.resources.displayMetrics.density).toInt()
        } else {
            card.strokeColor = android.graphics.Color.parseColor("#DDDDDD")
            card.strokeWidth = (1 * holder.itemView.resources.displayMetrics.density).toInt()
        }

        holder.txtVehicleName.text = vehicle.getDisplayName()
        holder.txtVehicleDetails.text = vehicle.getDisplayDetails()

        holder.txtActive.visibility =
            if (isActive) View.VISIBLE else View.GONE

        holder.btnSelectVehicle.visibility =
            if (isActive) View.GONE else View.VISIBLE

        holder.btnSelectVehicle.setOnClickListener {
            onSelect(vehicle)
        }

        holder.btnEditVehicle.setOnClickListener {
            onEdit(vehicle)
        }

        holder.btnDeleteVehicle.setOnClickListener {
            onDelete(vehicle)
        }
    }

    override fun getItemCount(): Int = vehicles.size

    fun submitList(
        newVehicles: List<Vehicle>,
        activeId: String?
    ) {
        vehicles.clear()
        vehicles.addAll(newVehicles)
        activeVehicleId = activeId
        notifyDataSetChanged()
    }

    fun updateActiveVehicle(activeId: String?) {
        activeVehicleId = activeId
        notifyDataSetChanged()
    }

}