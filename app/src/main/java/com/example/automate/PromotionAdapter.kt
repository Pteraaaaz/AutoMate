package com.example.automate

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class PromotionAdapter(
    private val promotions: List<Int>
) : RecyclerView.Adapter<PromotionAdapter.PromotionViewHolder>() {

    class PromotionViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val image: ImageView =
            itemView.findViewById(R.id.imgPromotion)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PromotionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_promotion, parent, false)

        return PromotionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PromotionViewHolder,
        position: Int
    ) {
        holder.image.setImageResource(promotions[position])
    }

    override fun getItemCount(): Int {
        return promotions.size
    }
}
