package com.example.automate.reservation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import java.time.format.DateTimeFormatter
import java.util.Locale

class ReservationAdapter(
    private val onCostClick: (Reservation) -> Unit,
    private val onChatClick: (Reservation) -> Unit,
    private val onTrackClick: (Reservation) -> Unit,
    private val onCallClick: (Reservation) -> Unit,
    private val isMitra: Boolean = false,
    private val onMitraAction: (Reservation) -> Unit = {},
    private val onDetailClick: (Reservation) -> Unit = {},
    private val onCustomerDetailClick: (Reservation) -> Unit = {},
    private val onReviewClick: (Reservation) -> Unit = {}
) : RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder>() {

    private var reservations: List<Reservation> = emptyList()

    private val dateFormat = DateTimeFormatter.ofPattern(
        "EEE, dd MMM '•' HH:mm",
        Locale.forLanguageTag("id-ID")
    )

    fun submit(items: List<Reservation>) {
        reservations = items
        notifyDataSetChanged()
    }

    class ReservationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgReservation)
        val status: TextView = view.findViewById(R.id.txtReservationStatus)
        val date: TextView = view.findViewById(R.id.txtReservationDate)
        val workshop: TextView = view.findViewById(R.id.txtReservationWorkshop)
        val service: TextView = view.findViewById(R.id.txtReservationService)
        val plate: TextView = view.findViewById(R.id.txtReservationPlate)
        val car: TextView = view.findViewById(R.id.txtReservationCar)
        val progressSection: View = view.findViewById(R.id.progressSection)
        val progressLabel: TextView = view.findViewById(R.id.txtProgressLabel)
        val progressBar: ProgressBar = view.findViewById(R.id.progressService)
        val mechanicSection: View = view.findViewById(R.id.mechanicSection)
        val mechanicChat: View = view.findViewById(R.id.btnMechanicChat)
        val mechanicCall: View = view.findViewById(R.id.btnMechanicCall)
        val cost: View = view.findViewById(R.id.btnCost)
        val action: View = view.findViewById(R.id.btnReservationAction)
        val actionLabel: TextView = view.findViewById(R.id.txtActionLabel)
        val actionIcon: ImageView = view.findViewById(R.id.imgActionIcon)
        val customer: TextView =
            view.findViewById(R.id.txtReservationCustomer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reservation, parent, false)
        return ReservationViewHolder(view)
    }

    override fun getItemCount(): Int = reservations.size

    override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
        val item = reservations[position]
        holder.itemView.setOnClickListener {
            if (isMitra) {
                onDetailClick(item)
            } else {
                onCustomerDetailClick(item)
            }
        }
        val inProgress = item.status == ReservationStatus.IN_PROGRESS

        holder.image.setImageResource(item.imageRes)
        holder.status.text = statusLabel(item.status)
        holder.date.text = item.appointmentAt.format(dateFormat)
        holder.workshop.text = if (isMitra) item.customerName else item.workshopName
        holder.service.text = item.serviceName
        holder.customer.visibility = View.GONE

        if (isMitra) {
            holder.customer.text = "Customer: ${item.customerName}"
        }
        holder.plate.text = item.plateNumber
        holder.car.text = item.carName

        // Progres belum ada di server, jadi hanya tampil jika nilainya ada
        holder.progressSection.visibility =
            if (inProgress && item.progress > 0) View.VISIBLE else View.GONE
        holder.mechanicSection.visibility = if (inProgress) View.VISIBLE else View.GONE

        if (inProgress) {
            holder.progressLabel.text = "Pengerjaan Unit (${item.progress}%)"
            holder.progressBar.progress = item.progress
        }

        holder.cost.setOnClickListener { onCostClick(item) }
        holder.mechanicChat.setOnClickListener { onChatClick(item) }
        holder.mechanicCall.setOnClickListener { onCallClick(item) }

        if (isMitra) {
            holder.mechanicSection.visibility = View.GONE
            holder.progressSection.visibility =
                if (inProgress) View.VISIBLE else View.GONE

            holder.action.visibility = View.VISIBLE

            when (item.status) {
                ReservationStatus.PENDING -> {
                    holder.actionLabel.text = "Konfirmasi Reservasi"
                    holder.actionIcon.setImageResource(R.drawable.am_ic_ask)
                }

                ReservationStatus.CONFIRMED -> {
                    holder.actionLabel.text = "Mulai Pengerjaan"
                    holder.actionIcon.setImageResource(R.drawable.am_ic_ask)
                }

                ReservationStatus.IN_PROGRESS -> {
                    holder.actionLabel.text = "Selesaikan Pengerjaan"
                    holder.actionIcon.setImageResource(R.drawable.am_ic_ask)
                }

                else -> {
                    holder.action.visibility = View.GONE
                }
            }

            holder.action.setOnClickListener {
                onMitraAction(item)
            }

            return
        }

        // Tombol kanan: lacak posisi saat dikerjakan, chat untuk jadwal mendatang
        // Customer actions
        when {
            inProgress -> {
                holder.action.visibility = View.VISIBLE
                holder.actionLabel.text = "Live CCTV & Posisi"
                holder.actionIcon.setImageResource(R.drawable.am_ic_cctv)
                holder.action.setOnClickListener {
                    onTrackClick(item)
                }
            }

            item.status == ReservationStatus.PENDING ||
                    item.status == ReservationStatus.CONFIRMED -> {
                holder.action.visibility = View.VISIBLE
                holder.actionLabel.text = "Chat Bengkel"
                holder.actionIcon.setImageResource(R.drawable.am_ic_ask)
                holder.action.setOnClickListener {
                    onChatClick(item)
                }
            }

            item.status == ReservationStatus.COMPLETED -> {
                holder.action.visibility = View.VISIBLE
                holder.actionLabel.text = "Tulis Ulasan"
                holder.actionIcon.setImageResource(R.drawable.am_ic_ask)
                holder.action.setOnClickListener {
                    onReviewClick(item)
                }
            }

            else -> {
                holder.action.visibility = View.GONE
            }
        }
    }

    private fun statusLabel(status: ReservationStatus) = when (status) {
        ReservationStatus.PENDING -> "Menunggu"
        ReservationStatus.CONFIRMED -> "Terkonfirmasi"
        ReservationStatus.IN_PROGRESS -> "Sedang Dikerjakan"
        ReservationStatus.COMPLETED -> "Selesai"
        ReservationStatus.CANCELLED -> "Dibatalkan"
        ReservationStatus.REJECTED -> "Ditolak"
    }
}
