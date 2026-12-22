package com.example.automate.data.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.data.model.TowingRequestResponse

class TowingRequestAdapter(
    private val onDetailClick: (TowingRequestResponse) -> Unit,
    private val onCancelClick: (TowingRequestResponse) -> Unit
) : RecyclerView.Adapter<TowingRequestAdapter.TowingViewHolder>() {

    private var requests: List<TowingRequestResponse> = emptyList()

    fun submit(items: List<TowingRequestResponse>) {
        requests = items
        notifyDataSetChanged()
    }

    class TowingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val status: TextView =
            view.findViewById(R.id.txtTowingStatus)

        val pickup: TextView =
            view.findViewById(R.id.txtTowingPickup)

        val destination: TextView =
            view.findViewById(R.id.txtTowingDestination)

        val vehicle: TextView =
            view.findViewById(R.id.txtTowingVehicle)

        val date: TextView =
            view.findViewById(R.id.txtTowingDate)

        val price: TextView =
            view.findViewById(R.id.txtTowingPrice)

        val cancel: TextView =
            view.findViewById(R.id.btnCancelTowing)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TowingViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_towing_request, parent, false)

        return TowingViewHolder(view)
    }

    override fun getItemCount(): Int = requests.size

    override fun onBindViewHolder(
        holder: TowingViewHolder,
        position: Int
    ) {
        val item = requests[position]

        holder.status.text = statusLabel(item.status)
        holder.pickup.text = item.pickupAddress
        holder.destination.text = item.destinationAddress
        holder.vehicle.text = item.vehicleDescription
        holder.date.text = item.createdAt

        val amount = item.finalPrice ?: item.estimatedPrice

        holder.price.text = if (amount != null) {
            "Rp ${String.format("%,.0f", amount)}"
        } else {
            "Menunggu estimasi harga"
        }

        val normalizedStatus = item.status.uppercase()

        holder.cancel.visibility =
            if (normalizedStatus == "REQUESTED" ||
                normalizedStatus == "ACCEPTED"
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }

        holder.itemView.setOnClickListener {
            onDetailClick(item)
        }

        holder.cancel.setOnClickListener {
            onCancelClick(item)
        }
    }

    private fun statusLabel(status: String): String {
        return when (status.uppercase()) {
            "REQUESTED" -> "Menunggu Konfirmasi"
            "ACCEPTED" -> "Diterima"
            "REJECTED" -> "Ditolak"
            "DRIVER_EN_ROUTE" -> "Driver Menuju Lokasi"
            "ARRIVED" -> "Driver Telah Tiba"
            "IN_PROGRESS" -> "Sedang Berlangsung"
            "COMPLETED" -> "Selesai"
            "CANCELLED" -> "Dibatalkan"
            else -> status
        }
    }
}