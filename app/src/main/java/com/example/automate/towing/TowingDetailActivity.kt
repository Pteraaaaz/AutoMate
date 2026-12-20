package com.example.automate.towing

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.adapters.WorkshopReviewAdapter
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatRepository
import com.example.automate.workshop.WorkshopReview
import com.google.android.material.button.MaterialButton

class TowingDetailActivity : AppCompatActivity() {

    private var towingName: String = ""
    private var isAvailable: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_towing_detail)

        displayTowingData()
        setupReviews()
        setupButtons()
    }

    private fun displayTowingData() {
        towingName = intent.getStringExtra("towing_name")
            ?: "Penyedia Derek"

        val imageRes = intent.getIntExtra(
            "towing_image",
            R.drawable.ic_towing
        )

        val rating = intent.getFloatExtra("towing_rating", 0f)
        val reviewCount = intent.getIntExtra("towing_review_count", 0)
        val distance = intent.getStringExtra("towing_distance") ?: "-"
        val price = intent.getStringExtra("towing_price") ?: "-"
        isAvailable = intent.getBooleanExtra("towing_available", false)

        val is24Hours = intent.getBooleanExtra("towing_24_hours", false)
        val eta = intent.getStringExtra("towing_eta") ?: "-"
        val services = intent.getStringArrayListExtra("towing_services")
            ?: arrayListOf()

        findViewById<ImageView>(R.id.imgTowingDetail)
            .setImageResource(imageRes)

        findViewById<TextView>(R.id.txtTowingDetailName)
            .text = towingName

        findViewById<TextView>(R.id.txtTowingDetailRating)
            .text = "★ $rating ($reviewCount ulasan)"

        findViewById<TextView>(R.id.txtTowingDetailDistance)
            .text = "$distance dari lokasi kamu"

        val availability = findViewById<TextView>(
            R.id.txtTowingDetailAvailability
        )

        availability.text = when {
            !isAvailable -> "● Tidak tersedia"
            is24Hours -> "● Tersedia 24 Jam"
            else -> "● Tersedia"
        }

        availability.setTextColor(
            if (isAvailable) Color.parseColor("#2E7D32")
            else Color.parseColor("#D32F2F")
        )

        findViewById<TextView>(R.id.txtTowingDetailETA)
            .text = "Estimasi tiba: $eta"

        findViewById<TextView>(R.id.txtTowingDetailPrice)
            .text = "Mulai dari $price"

        findViewById<TextView>(R.id.txtTowingDetailServices)
            .text = services.joinToString(" • ")

        findViewById<TextView>(R.id.txtTowingReviewSummary)
            .text = "$rating dari 5.0"

        findViewById<MaterialButton>(
            R.id.btnCallTowingDetail
        ).apply {
            isEnabled = isAvailable

            if (!isAvailable) {
                text = "Tidak Tersedia"
            }
        }
    }

    private fun setupReviews() {
        val reviews = listOf(
            WorkshopReview(
                id = 1,
                userName = "Andi",
                userPhoto = R.drawable.ic_profile_default,
                rating = 5.0f,
                comment = "Petugas datang dengan cepat dan pelayanan sangat baik.",
                date = "10 Desember 2026"
            ),
            WorkshopReview(
                id = 2,
                userName = "Budi",
                userPhoto = R.drawable.ic_profile_default,
                rating = 4.5f,
                comment = "Proses derek berjalan lancar dan petugas ramah.",
                date = "8 Desember 2026"
            ),
            WorkshopReview(
                id = 3,
                userName = "Citra",
                userPhoto = R.drawable.ic_profile_default,
                rating = 4.0f,
                comment = "Pelayanan cukup memuaskan.",
                date = "5 Desember 2026"
            )
        )

        val rvReviews = findViewById<RecyclerView>(
            R.id.rvTowingReviews
        )

        rvReviews.layoutManager = LinearLayoutManager(this)
        rvReviews.adapter = WorkshopReviewAdapter(
            reviews
        )
        rvReviews.isNestedScrollingEnabled = false
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.btnBackTowingDetail)
            .setOnClickListener {
                finish()
            }

        // Tombol Chat: langsung membuka percakapan
        findViewById<MaterialButton>(
            R.id.btnChatTowing
        ).setOnClickListener {
            openTowingChat(showForm = false)
        }

        // Tombol Panggil Derek: membuka chat dan formulir
        findViewById<MaterialButton>(
            R.id.btnCallTowingDetail
        ).setOnClickListener {
            if (isAvailable) {
                openTowingChat(showForm = true)
            } else {
                Toast.makeText(
                    this,
                    "Penyedia derek sedang tidak tersedia.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun openTowingChat(showForm: Boolean) {
        val towing = Towing(
            id = intent.getIntExtra("towing_id", 0),
            name = towingName,
            imageRes = intent.getIntExtra(
                "towing_image",
                R.drawable.ic_towing
            ),
            rating = intent.getFloatExtra("towing_rating", 0f).toDouble(),
            reviewCount = intent.getIntExtra("towing_review_count", 0),
            distance = intent.getStringExtra("towing_distance") ?: "-",
            startingPrice = intent.getStringExtra("towing_price") ?: "-",
            isAvailable = isAvailable,
            isOpen24Hours = intent.getBooleanExtra(
                "towing_24_hours",
                false
            ),
            estimatedArrival = intent.getStringExtra("towing_eta") ?: "-",
            services = intent.getStringArrayListExtra("towing_services")
                ?: arrayListOf()
        )

        val conversationId =
            ChatRepository.createTowingConversation(towing)

        val chatIntent = ChatActivity.newIntent(
            this,
            conversationId
        ).apply {
            if (showForm) {
                putExtra("show_towing_form", true)
            }
        }

        startActivity(chatIntent)
    }
}
