package com.example.automate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.workshop.WorkshopReview

class WorkshopReviewAdapter(
    private val reviews: List<WorkshopReview>
) : RecyclerView.Adapter<WorkshopReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgUser: ImageView =
            itemView.findViewById(R.id.imgReviewUser)

        val txtUserName: TextView =
            itemView.findViewById(R.id.txtReviewUserName)

        val txtDate: TextView =
            itemView.findViewById(R.id.txtReviewDate)

        val txtRating: TextView =
            itemView.findViewById(R.id.txtReviewRating)

        val txtComment: TextView =
            itemView.findViewById(R.id.txtReviewComment)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workshop_review, parent, false)

        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ReviewViewHolder,
        position: Int
    ) {
        val review = reviews[position]

        holder.imgUser.setImageResource(review.userPhoto)
        holder.txtUserName.text = review.userName
        holder.txtDate.text = review.date
        holder.txtRating.text = "★ ${review.rating}"
        holder.txtComment.text = review.comment
    }

    override fun getItemCount(): Int = reviews.size
}
