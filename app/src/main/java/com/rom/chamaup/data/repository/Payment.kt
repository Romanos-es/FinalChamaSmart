package com.rom.chamaup.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.rom.chamaup.data.local.entity.Contribution
import kotlinx.coroutines.tasks.await

class MpesaRepository {

    private val functions = Firebase.functions
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun initiatePayment(
        phone: String,
        amount: Int,
        userId: String
    ): Result<String> {
        return try {
            val data = hashMapOf(
                "phone" to phone,
                "amount" to amount,
                "userId" to userId
            )

            functions
                .getHttpsCallable("stkPush")
                .call(data)
                .await()

            Result.success("STK Push sent")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenToContributions(
        userId: String,
        onUpdate: (List<Contribution>) -> Unit
    ) {
        firestore.collection("contributions")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(Contribution::class.java)
                } ?: emptyList()

                onUpdate(list)
            }
    }
}
