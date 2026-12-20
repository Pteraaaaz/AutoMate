package com.example.automate.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.automate.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

// Kerangka popup: judul, daftar baris, total, dan maksimal dua tombol
class AmSheet(context: Context, icon: Int, title: String, subtitle: String) {

    private val dialog = BottomSheetDialog(context)
    private val inflater = LayoutInflater.from(dialog.context)
    private val root: View = inflater.inflate(R.layout.am_sheet, null)
    private val content: LinearLayout = root.findViewById(R.id.sheetContent)
    private val accent = ContextCompat.getColorStateList(context, R.color.am_orange_dark)

    init {
        root.findViewById<ImageView>(R.id.imgSheetIcon).apply {
            setImageResource(icon)
            imageTintList = accent
        }
        root.findViewById<TextView>(R.id.txtSheetTitle).text = title
        root.findViewById<TextView>(R.id.txtSheetSubtitle).text = subtitle
        root.findViewById<View>(R.id.btnSheetClose).setOnClickListener { dialog.dismiss() }
    }

    fun row(
        title: String,
        subtitle: String? = null,
        value: String? = null,
        icon: Int? = null,
        onClick: (() -> Unit)? = null
    ): AmSheet {
        val row = inflater.inflate(R.layout.am_sheet_row, content, false)

        row.findViewById<TextView>(R.id.txtRowTitle).text = title
        row.findViewById<TextView>(R.id.txtRowSubtitle).showIfNotNull(subtitle)
        row.findViewById<TextView>(R.id.txtRowValue).showIfNotNull(value)

        val image = row.findViewById<ImageView>(R.id.imgRowIcon)
        if (icon == null) {
            image.visibility = View.GONE
        } else {
            image.setImageResource(icon)
            image.imageTintList = accent
        }

        if (onClick != null) {
            row.setOnClickListener {
                dialog.dismiss()
                onClick()
            }
        }

        content.addView(row)
        return this
    }

    fun total(label: String, value: String): AmSheet {
        val view = inflater.inflate(R.layout.am_sheet_total, content, false)
        view.findViewById<TextView>(R.id.txtTotalLabel).text = label
        view.findViewById<TextView>(R.id.txtTotalValue).text = value
        content.addView(view)
        return this
    }

    fun primary(label: String, onClick: () -> Unit = {}): AmSheet =
        button(R.id.btnSheetPrimary, label, onClick)

    fun secondary(label: String, onClick: () -> Unit = {}): AmSheet =
        button(R.id.btnSheetSecondary, label, onClick)

    fun show() {
        dialog.setContentView(root)

        // Latar bawaan dibuat transparan supaya sudut membulat terlihat
        dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundResource(android.R.color.transparent)

        dialog.behavior.skipCollapsed = true
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.show()
    }

    private fun button(id: Int, label: String, onClick: () -> Unit): AmSheet {
        root.findViewById<TextView>(id).apply {
            text = label
            visibility = View.VISIBLE
            setOnClickListener {
                dialog.dismiss()
                onClick()
            }
        }
        return this
    }

    private fun TextView.showIfNotNull(value: String?) {
        text = value
        visibility = if (value == null) View.GONE else View.VISIBLE
    }
}
