package com.example.automate.promotion

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R

class PromotionAdapter(
    private val promotions: List<Promotion>,
    private val onPromotionClick: (PromotionDestination) -> Unit
) : RecyclerView.Adapter<PromotionAdapter.PromotionViewHolder>() {

    class PromotionViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val image = itemView.findViewById<ImageView>(
            R.id.imgPromotion
        )

        fun bind(
            promotion: Promotion,
            onPromotionClick: (PromotionDestination) -> Unit
        ) {
            image.setImageResource(promotion.imageRes)
        
            if (promotion.destination != null) {
                itemView.setOnClickListener {
                    onPromotionClick(promotion.destination)
                }
            } else {
                itemView.setOnClickListener(null)
                itemView.isClickable = false
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PromotionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_promotion, parent, false)

        val params = view.layoutParams

        val density = parent.context.resources.displayMetrics.density

        // Sisakan ruang 16dp di kiri dan 48dp untuk peek banner berikutnya
        params.width = parent.width - (64 * density).toInt()

        view.layoutParams = params

        return PromotionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PromotionViewHolder,
        position: Int
    ) {
        holder.bind(
            promotions[position],
            onPromotionClick
        )
    }

    override fun getItemCount(): Int {
        return promotions.size
    }
}
