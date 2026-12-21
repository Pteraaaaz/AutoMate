
package com.example.automate.workshop

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.adapters.WorkshopReviewAdapter
import com.example.automate.booking.BookingActivity
import com.example.automate.chat.ChatLauncher
import com.example.automate.data.repository.ReviewRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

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
    private var workshopId: Int = 0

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

        rvReviews.layoutManager = LinearLayoutManager(this)
        rvReviews.isNestedScrollingEnabled = false
    }

    private fun displayWorkshopData() {
        workshopId = intent.getIntExtra("workshop_id", 0)
        workshopName = intent.getStringExtra("workshop_name")
            ?: "Nama Bengkel"

        val imageRes = intent.getIntExtra(
            "workshop_image",
            R.drawable.ic_towing
        )

        val rating = intent.getFloatExtra("workshop_rating", 0f)
        val reviewCount = intent.getIntExtra("workshop_review_count", 0)
        val distance = intent.getStringExtra("workshop_distance") ?: "-"
        val isOpen = intent.getBooleanExtra("workshop_is_open", false)
        val hasOpenStatus = intent.getBooleanExtra(
            "workshop_has_open_status",
            true
        )
        val openingHours = intent.getStringExtra("workshop_hours") ?: "-"
        val facilities = intent.getStringArrayListExtra("workshop_facilities")
            ?: arrayListOf()

        imgWorkshop.setImageResource(imageRes)
        txtName.text = workshopName
        txtRating.text = "★ $rating ($reviewCount ulasan)"
        txtDistance.text = "$distance dari lokasi Anda"

        if (hasOpenStatus) {
            txtStatus.text = if (isOpen) "Buka" else "Tutup"
            txtStatus.setTextColor(
                if (isOpen) getColor(android.R.color.holo_green_dark)
                else getColor(android.R.color.holo_red_dark)
            )
        } else {
            txtStatus.text = "Status tidak tersedia"
            txtStatus.setTextColor(getColor(android.R.color.darker_gray))
        }

        txtHours.text = "Jam operasional: $openingHours"
        txtFacilities.text = "Fasilitas: ${facilities.joinToString(", ")}"
        txtReviewSummary.text = "$rating dari 5.0"
    }

    private fun setupReviews() {
        if (workshopId <= 0) {
            txtReviewSummary.text = "ID bengkel tidak tersedia"
            return
        }

        lifecycleScope.launch {
            val result = ReviewRepository.getWorkshopReviews(workshopId)

            result.onSuccess { response ->
                val reviews = response.reviews.map {
                    it.toWorkshopReview()
                }

                rvReviews.adapter = WorkshopReviewAdapter(reviews)

                txtReviewSummary.text =
                    "${"%.1f".format(response.averageRating)} dari 5.0 • " +
                            "${response.totalReviews} ulasan"

                txtRating.text =
                    "★ ${"%.1f".format(response.averageRating)} " +
                            "(${response.totalReviews} ulasan)"

            }.onFailure {
                txtReviewSummary.text = "Gagal memuat ulasan"
                Toast.makeText(
                    this@WorkshopDetailActivity,
                    it.message ?: "Tidak dapat memuat ulasan",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.btnBackDetail).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(
            R.id.btnBookWorkshop
        ).setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            intent.putExtra("workshop_id", workshopId)
            intent.putExtra("workshop_name", workshopName)
            startActivity(intent)
        }

        findViewById<MaterialButton>(
            R.id.btnChatWorkshop
        ).setOnClickListener {
            ChatLauncher.open(this, lifecycleScope, workshopName)
        }
    }
}
