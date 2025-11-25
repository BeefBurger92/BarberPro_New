package com.example.barberpro.data

import com.example.barberpro.model.Capster
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class CapsterRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val capstersCol = firestore.collection("capsters")

    // CREATE
    suspend fun addCapster(capster: Capster): String {
        val docRef = capstersCol.document()
        val newCapster = capster.copy(id = docRef.id)
        docRef.set(newCapster).await()
        return docRef.id
    }

    // READ ALL (realtime with Flow)
    fun getAllCapsters(): Flow<List<Capster>> = callbackFlow {
        val listener = capstersCol.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val capsters = snapshot?.documents?.mapNotNull {
                it.toObject(Capster::class.java)
            } ?: emptyList()
            trySend(capsters)
        }
        awaitClose { listener.remove() }
    }

    // READ ONE
    suspend fun getCapsterById(id: String): Capster? {
        val doc = capstersCol.document(id).get().await()
        return doc.toObject(Capster::class.java)
    }

    // UPDATE
    suspend fun updateCapster(capster: Capster) {
        capstersCol.document(capster.id).set(capster).await()
    }

    // DELETE
    suspend fun deleteCapster(capsterId: String) {
        capstersCol.document(capsterId).delete().await()
    }
}