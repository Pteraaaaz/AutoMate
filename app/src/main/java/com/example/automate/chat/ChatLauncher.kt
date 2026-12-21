package com.example.automate.chat

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Membuka layar chat dengan sebuah bengkel; percakapan dibuat di server bila belum ada.
object ChatLauncher {

    fun open(
        context: Context,
        scope: CoroutineScope,
        name: String,
        kind: String? = null,
        showTowingForm: Boolean = false
    ) {
        scope.launch {
            val id = ChatRepository.openWorkshop(name, kind)
            if (id == null) {
                Toast.makeText(
                    context,
                    "Chat belum bisa dibuka. Pastikan server menyala dan bengkel terdaftar.",
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }

            val intent = ChatActivity.newIntent(context, id)
            if (showTowingForm) intent.putExtra("show_towing_form", true)
            context.startActivity(intent)
        }
    }
}
