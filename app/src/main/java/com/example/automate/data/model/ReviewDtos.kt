
package com.example.automate.data.model

data class CreateReviewRequest(
    val bookingId: Int,
    val rating: Int,
    val comment: String?
)

data class ReviewUserDto(
    val id: Int,
    val name: String?
)

data class ReviewDto(
    val id: Int,
    val rating: Int,
    val comment: String?,
    val createdAt: String,
    val user: ReviewUserDto
)

data class WorkshopReviewsResponse(
    val averageRating: Double,
    val totalReviews: Int,
    val reviews: List<ReviewDto>
)
