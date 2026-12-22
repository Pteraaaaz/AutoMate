package com.example.automate.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.towing.Towing
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class TowingAdapter(
    private val onCall: (Towing) -> Unit,
    private val onDetail: (Towing) -> Unit
) : RecyclerView.Adapter<TowingAdapter.TowingViewHolder>() {

    private val towingList = mutableListOf<Towing>()

    inner class TowingViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val imgTowing: ImageView =
            itemView.findViewById(R.id.imgTowing)

        private val txtTowingName: TextView =
            itemView.findViewById(R.id.txtTowingName)

        private val txtTowingRating: TextView =
            itemView.findViewById(R.id.txtTowingRating)

        private val txtTowingDistance: TextView =
            itemView.findViewById(R.id.txtTowingDistance)

        private val txtTowingAvailability: TextView =
            itemView.findViewById(R.id.txtTowingAvailability)

        private val txtTowingPrice: TextView =
            itemView.findViewById(R.id.txtTowingPrice)

        private val txtTowingETA: TextView =
            itemView.findViewById(R.id.txtTowingETA)

        private val btnCallTowing: MaterialButton =
            itemView.findViewById(R.id.btnCallTowing)

        fun bind(towing: Towing) {

            imgTowing.setImageResource(towing.imageRes)

            txtTowingName.text = towing.name

            txtTowingRating.text = towing.rating?.let {
                "★ ${"%.1f".format(it)}"
            } ?: "Belum ada rating"

            txtTowingDistance.text = towing.address

            val formattedPrice = NumberFormat
                .getCurrencyInstance(Locale("id", "ID"))
                .format(towing.startingPrice)

            txtTowingPrice.text = "Mulai dari $formattedPrice"

            txtTowingETA.visibility = View.GONE

            if (towing.isAvailable) {
                txtTowingAvailability.text =
                    if (towing.isOpen24Hours) {
                        "● Tersedia 24 Jam"
                    } else {
                        "● Tersedia"
                    }

                txtTowingAvailability.setTextColor(
                    Color.parseColor("#2E7D32")
                )

                btnCallTowing.isEnabled = true
                btnCallTowing.text = "Panggil Derek"

            } else {
                txtTowingAvailability.text = "● Tidak tersedia"

                txtTowingAvailability.setTextColor(
                    Color.parseColor("#D32F2F")
                )

                btnCallTowing.isEnabled = false
                btnCallTowing.text = "Tidak Tersedia"
            }

            itemView.setOnClickListener {
                onDetail(towing)
            }

            btnCallTowing.setOnClickListener {
                if (towing.isAvailable) {
                    onCall(towing)
                }
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TowingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_towing, parent, false)

        return TowingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TowingViewHolder,
        position: Int
    ) {
        holder.bind(towingList[position])
    }

    override fun getItemCount(): Int = towingList.size

    fun submitList(newList: List<Towing>) {
        towingList.clear()
        towingList.addAll(newList)
        notifyDataSetChanged()
    }
}
