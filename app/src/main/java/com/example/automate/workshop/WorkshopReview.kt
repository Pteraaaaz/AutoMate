
package com.example.automate.workshop

import com.example.automate.R
import com.example.automate.data.model.ReviewDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class WorkshopReview(
    val id: Int,
    val userName: String,
    val userPhoto: Int,
    val rating: Float,
    val comment: String,
    val date: String
)

fun ReviewDto.toWorkshopReview(): WorkshopReview {
    val formattedDate = runCatching {
        val date = Instant.parse(createdAt)
            .atZone(ZoneId.systemDefault())

        date.format(
            DateTimeFormatter.ofPattern(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )
        )
    }.getOrDefault(createdAt)

    return WorkshopReview(
        id = id,
        userName = user.name?.takeIf { it.isNotBlank() }
            ?: "Pengguna AutoMate",
        userPhoto = R.drawable.ic_profile_default,
        rating = rating.toFloat(),
        comment = comment.orEmpty(),
        date = formattedDate
    )
}
