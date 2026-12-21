package com.example.automate.workshop

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.google.android.material.button.MaterialButton

class WorkshopAdapter(
    workshops: List<Workshop>,
    private val showChatButton: Boolean = true,
    private val showBookingButton: Boolean = true,
    private val onAction: (Workshop, WorkshopAction) -> Unit
) : RecyclerView.Adapter<WorkshopAdapter.WorkshopViewHolder>() {

    private val workshopItems = mutableListOf<Workshop>().apply {
        addAll(workshops)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkshopViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workshop, parent, false)

        return WorkshopViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkshopViewHolder,
        position: Int
    ) {
        holder.bind(
            workshopItems[position],
            showChatButton,
            showBookingButton,
            onAction
        )
    }

    override fun getItemCount(): Int = workshopItems.size

    class WorkshopViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val imgWorkshop =
            itemView.findViewById<ImageView>(R.id.imgWorkshop)

        private val txtTag =
            itemView.findViewById<TextView>(R.id.txtWorkshopTag)

        private val txtName =
            itemView.findViewById<TextView>(R.id.txtWorkshopName)

        private val txtPrice =
            itemView.findViewById<TextView>(R.id.txtWorkshopPrice)

        private val txtRating =
            itemView.findViewById<TextView>(R.id.txtWorkshopRating)

        private val txtStatus =
            itemView.findViewById<TextView>(R.id.txtWorkshopStatus)

        private val txtHours =
            itemView.findViewById<TextView>(R.id.txtWorkshopHours)

        private val txtFacilities =
            itemView.findViewById<TextView>(R.id.txtWorkshopFacilities)

        private val btnChat =
            itemView.findViewById<MaterialButton>(R.id.btnWorkshopChat)

        private val btnBooking =
            itemView.findViewById<MaterialButton>(R.id.btnWorkshopBooking)

        fun bind(
            workshop: Workshop,
            showChatButton: Boolean,
            showBookingButton: Boolean,
            onAction: (Workshop, WorkshopAction) -> Unit
        ) {

            imgWorkshop.setImageResource(workshop.imageRes)

            txtTag.text = workshop.tag
            txtName.text = workshop.name
            txtPrice.text = "Mulai dari ${workshop.startingPrice}"

            txtRating.text = if (workshop.rating > 0) {
                "★ ${workshop.rating} • ${workshop.distance}"
            } else {
                "Belum ada rating • ${workshop.distance}"
            }

            txtStatus.text = when (workshop.isOpen) {
                true -> "Buka"
                false -> "Tutup"
                null -> "Status tidak tersedia"
            }

            when (workshop.isOpen) {
                true -> txtStatus.setTextColor(Color.rgb(22, 131, 68))
                false -> txtStatus.setTextColor(Color.rgb(190, 40, 40))
                null -> txtStatus.setTextColor(Color.GRAY)
            }

            txtHours.text = workshop.openingHours

            txtFacilities.text = workshop.facilities.joinToString(" • ") {
                when (it) {
                    "ROUTINE" -> "Servis Rutin"
                    "OIL_FILTER" -> "Oli & Filter"
                    "BRAKES" -> "Rem & Ban"
                    "ELECTRICAL" -> "AC & Listrik"
                    "BODY_PAINT" -> "Body & Cat"
                    "TUNE_UP" -> "Tune Up"
                    else -> it.replace("_", " ")
                }
            }

            btnChat.visibility =
                if (showChatButton) View.VISIBLE else View.GONE

            btnBooking.visibility =
                if (showBookingButton) View.VISIBLE else View.GONE

            itemView.setOnClickListener {
                onAction(workshop, WorkshopAction.DETAIL)
            }

            btnChat.setOnClickListener {
                onAction(workshop, WorkshopAction.CHAT)
            }

            btnBooking.setOnClickListener {
                onAction(workshop, WorkshopAction.BOOKING)
            }
        }
    }

    fun updateData(newWorkshops: List<Workshop>) {
        workshopItems.clear()
        workshopItems.addAll(newWorkshops)
        notifyDataSetChanged()
    }
}
