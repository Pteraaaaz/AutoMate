package com.example.automate.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.adapters.TowingAdapter
import com.example.automate.data.model.TowingProviderResponse
import com.example.automate.data.repository.TowingRepository
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.example.automate.towing.Towing
import com.example.automate.towing.TowingDetailActivity
import kotlinx.coroutines.launch

class TowingFragment : Fragment(R.layout.fragment_towing) {

    private val repository = TowingRepository()

    private lateinit var towingAdapter: TowingAdapter
    private lateinit var searchInput: EditText

    private var towingList: List<Towing> = emptyList()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupProfile(view)
        setupRecyclerView(view)
        setupSearch(view)
        setupButtons(view)

        loadTowingProviders()
    }

    private fun setupProfile(view: View) {
        val profileImage =
            view.findViewById<ImageView>(R.id.btnProfileTowing)

        val savedImage =
            ProfileStorage.getProfileImage(requireContext())

        if (savedImage != null) {
            profileImage.setImageURI(savedImage)
        } else {
            profileImage.setImageResource(R.drawable.am_profile)
        }

        profileImage.setOnClickListener {
            startActivity(
                Intent(requireContext(), ProfileActivity::class.java)
            )
        }
    }

    private fun setupButtons(view: View) {
        view.findViewById<View>(R.id.btnNotificationTowing)
            .setOnClickListener {
                startActivity(
                    Intent(requireContext(), NotificationActivity::class.java)
                )
            }
    }

    private fun setupRecyclerView(view: View) {
        val rvTowing =
            view.findViewById<RecyclerView>(R.id.rvTowing)

        towingAdapter = TowingAdapter(
            onCall = { towing ->
                openTowingDetail(towing)
            },
            onDetail = { towing ->
                openTowingDetail(towing)
            }
        )

        rvTowing.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = towingAdapter
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }

    private fun loadTowingProviders() {

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val providers = repository.getProviders()

                towingList = providers.map { provider ->
                    provider.toTowing()
                }

                applySearch(searchInput.text.toString())

            } catch (e: Exception) {
                if (!isAdded) return@launch

                Toast.makeText(
                    requireContext(),
                    e.message ?: "Gagal memuat penyedia derek.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun TowingProviderResponse.toTowing(): Towing {
        return Towing(
            id = id,
            name = name,
            imageRes = R.drawable.ic_towing,
            rating = rating,
            distance = "-",
            startingPrice = startingPrice,
            address = address,
            description = description,
            phoneNumber = phoneNumber,
            isAvailable = isAvailable,
            isOpen24Hours = isOpen24Hours
        )
    }

    private fun setupSearch(view: View) {
        searchInput = view.findViewById(R.id.edtSearchTowing)

        searchInput.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    applySearch(s?.toString().orEmpty())
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }

    private fun applySearch(keyword: String) {
        val filtered = towingList.filter {
            it.name.contains(keyword, ignoreCase = true) ||
                    it.address.contains(keyword, ignoreCase = true)
        }

        towingAdapter.submitList(filtered)
    }

    private fun openTowingDetail(towing: Towing) {

        val intent = Intent(
            requireContext(),
            TowingDetailActivity::class.java
        ).apply {
            putExtra("towing_id", towing.id)
        }

        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()

        view?.findViewById<ImageView>(R.id.btnProfileTowing)?.let {
            val savedImage =
                ProfileStorage.getProfileImage(requireContext())

            if (savedImage != null) {
                it.setImageURI(savedImage)
            } else {
                it.setImageResource(R.drawable.am_profile)
            }
        }
    }
}
