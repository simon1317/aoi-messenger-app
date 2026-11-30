package com.jeonyu.aoimsg

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object Outbox {
    private const val ROOM = "jeonyu-aoi"

    /** "확인" 시 해당 라인 쪽지를 읽음 처리 (브릿지가 outbox의 kind=read 를 읽어 사무실에 전달) */
    fun markRead(ctx: Context, line: String) {
        if (line.isBlank()) return
        val auth = try { FirebaseAuth.getInstance() } catch (e: Exception) { return }
        val write = {
            try {
                val data = hashMapOf(
                    "kind" to "read",
                    "line" to line,
                    "ts" to System.currentTimeMillis(),
                    "by" to "android"
                )
                FirebaseFirestore.getInstance()
                    .collection("rooms").document(ROOM)
                    .collection("outbox").add(data)
            } catch (e: Exception) { /* ignore */ }
        }
        try {
            if (auth.currentUser == null) {
                auth.signInAnonymously().addOnSuccessListener { write() }
            } else {
                write()
            }
        } catch (e: Exception) { /* ignore */ }
    }
}
