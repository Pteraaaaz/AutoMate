package com.example.automate.workshop

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.adapters.WorkshopReviewAdapter
import com.example.automate.booking.BookingActivity
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatRepository
import com.google.android.material.button.MaterialButton

class WorkshopDetailActivity : AppCompatActivity() {

    private lateinit var imgWorkshop: ImageView
    private lateinit var txtName: TextView
    private lateinit var txtRating: TextView
    private lateinit var txtDistance: TextView
    private lateinit var txtStatus: TextView
    private lateinit var txtHours: TextView
    private lateinit var txtFacilities: TextView
    private lateinit var txtReviewSummary: TextView
    private lateinit var rvReviews: RecyclerView

    private var workshopName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workshop_detail)

        initializeViews()
        displayWorkshopData()
        setupReviews()
        setupButtons()
    }

    private fun initializeViews() {
        imgWorkshop = findViewById(R.id.imgWorkshopDetail)
        txtName = findViewById(R.id.txtWorkshopDetailName)
        txtRating = findViewById(R.id.txtWorkshopDetailRating)
        txtDistance = findViewById(R.id.txtWorkshopDetailDistance)
        txtStatus = findViewById(R.id.txtWorkshopDetailStatus)
        txtHours = findViewById(R.id.txtWorkshopDetailHours)
        txtFacilities = findViewById(R.id.txtWorkshopDetailFacilities)
        txtReviewSummary = findViewById(R.id.txtReviewSummary)
        rvReviews = findViewById(R.id.rvWorkshopReviews)
    }

    private fun displayWorkshopData() {
        workshopName = intent.getStringExtra("workshop_name") ?: "Nama Bengkel"

        val imageRes = intent.getIntExtra(
            "workshop_image",
            R.drawable.ic_towing
        )

        val rating = intent.getFloatExtra("workshop_rating", 0f)
        val reviewCount = intent.getIntExtra("workshop_review_count", 0)
        val distance = intent.getStringExtra("workshop_distance") ?: "-"
        val isOpen = intent.getBooleanExtra("workshop_is_open", false)
        val openingHours = intent.getStringExtra("workshop_hours") ?: "-"
        val facilities = intent.getStringArrayListExtra("workshop_facilities")
            ?: arrayListOf()

        imgWorkshop.setImageResource(imageRes)
        txtName.text = workshopName
        txtRating.text = "★ $rating ($reviewCount ulasan)"
        txtDistance.text = "$distance dari lokasi Anda"

        txtStatus.text = if (isOpen) "Buka" else "Tutup"
        txtStatus.setTextColor(
            if (isOpen) getColor(android.R.color.holo_green_dark)
            else getColor(android.R.color.holo_red_dark)
        )

        txtHours.text = "Jam operasional: $openingHours"
        txtFacilities.text = "Fasilitas: ${facilities.joinToString(", ")}"
        txtReviewSummary.text = "$rating dari 5.0"
    }

    private fun setupReviews() {
        val reviews = listOf(
            WorkshopReview(
                id = 1,
                userName = "Andi",
                userPhoto = R.drawable.ic_profile_default,
                rating = 5.0f,
                comment = "Pelayanan sangat baik dan pengerjaan cepat.",
                date = "10 Desember 2026"
            ),
            WorkshopReview(
                id = 2,
                userName = "Budi",
                userPhoto = R.drawable.ic_profile_default,
                rating = 4.5f,
                comment = "Mekanik ramah dan harga cukup terjangkau.",
                date = "8 Desember 2026"
            ),
            WorkshopReview(
                id = 3,
                userName = "Citra",
                userPhoto = R.drawable.ic_profile_default,
                rating = 4.0f,
                comment = "Tempatnya nyaman dan pelayanan cukup memuaskan.",
                date = "5 Desember 2026"
            )
        )

        rvReviews.layoutManager = LinearLayoutManager(this)
        rvReviews.adapter = WorkshopReviewAdapter(reviews)
        rvReviews.isNestedScrollingEnabled = false
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.btnBackDetail).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(
            R.id.btnBookWorkshop
        ).setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            intent.putExtra("workshop_name", workshopName)
            startActivity(intent)
        }

        findViewById<MaterialButton>(
            R.id.btnChatWorkshop
        ).setOnClickListener {

            val workshopId = intent.getIntExtra("workshop_id", -1)

            val existingConversation =
                ChatRepository.findByWorkshopId(workshopId)

            val conversationId = existingConversation?.id
                ?: ChatRepository.createConversation(
                    Workshop(
                        id = workshopId,
                        name = workshopName,
                        imageRes = intent.getIntExtra(
                            "workshop_image",
                            R.drawable.ic_towing
                        ),
                        tag = "",
                        rating = 0.0,
                        reviewCount = 0,
                        distance = "",
                        startingPrice = "",
                        isOpen = true,
                        openingHours = "",
                        facilities = emptyList()
                    )
                )

            startActivity(
                ChatActivity.newIntent(this, conversationId)
            )
        }
    }
}
