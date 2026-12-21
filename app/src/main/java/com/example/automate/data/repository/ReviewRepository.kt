
package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.CreateReviewRequest
import com.example.automate.data.model.ReviewDto
import com.example.automate.data.model.WorkshopReviewsResponse
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response

object ReviewRepository {

    suspend fun submitReview(
        bookingId: Int,
        rating: Int,
        comment: String?
    ): Result<ReviewDto> {
        return try {
            if (rating !in 1..5) {
                return Result.failure(
                    IllegalArgumentException("Rating must be between 1 and 5")
                )
            }

            val response = ApiClient.reviewApi.createReview(
                CreateReviewRequest(
                    bookingId = bookingId,
                    rating = rating,
                    comment = comment?.trim()?.takeIf { it.isNotEmpty() }
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(
                        Exception("Server returned an empty review")
                    )

                Result.success(body)
            } else {
                Result.failure(
                    Exception(readableError(response, "Failed to submit review"))
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWorkshopReviews(
        workshopId: Int
    ): Result<WorkshopReviewsResponse> {
        return try {
            val response = ApiClient.reviewApi.getWorkshopReviews(workshopId)

            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(
                        Exception("Empty workshop review response")
                    )

                Result.success(body)
            } else {
                Result.failure(
                    Exception(readableError(response, "Failed to load reviews"))
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBookingReview(
        bookingId: Int
    ): Result<Boolean> {
        return try {
            val response = ApiClient.reviewApi.getBookingReview(bookingId)

            if (response.isSuccessful) {
                val responseText = response.body()?.string().orEmpty().trim()

                // Empty response or JSON null means no review exists.
                val hasReview = responseText.isNotBlank() &&
                        responseText != "null"

                Result.success(hasReview)
            } else {
                Result.failure(
                    Exception(
                        readableError(response, "Failed to check booking review")
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readableError(
        response: Response<*>,
        fallback: String
    ): String {
        return try {
            val message = JSONObject(
                response.errorBody()?.string().orEmpty()
            ).opt("message")

            when (message) {
                is JSONArray -> (0 until message.length())
                    .joinToString("\n") { message.getString(it) }

                is String -> message

                else -> "$fallback (${response.code()})"
            }
        } catch (_: Exception) {
            "$fallback (${response.code()})"
        }
    }
}
