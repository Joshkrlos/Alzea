package com.itesca.edu.alzheimer.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.itesca.edu.alzheimer.data.model.Evaluation
import kotlinx.coroutines.tasks.await

class EvaluationRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun collection(patientId: String) =
        db.collection("users")
            .document(auth.currentUser!!.uid)
            .collection("patients")
            .document(patientId)
            .collection("evaluations")

    suspend fun getByPatient(patientId: String): Result<List<Evaluation>> = runCatching {
        collection(patientId)
            .orderBy("appliedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Evaluation::class.java)
    }

    suspend fun getByPatientAndType(patientId: String, type: String): Result<List<Evaluation>> = runCatching {
        collection(patientId)
            .whereEqualTo("instrumentType", type)
            .orderBy("appliedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Evaluation::class.java)
    }

    suspend fun save(patientId: String, evaluation: Evaluation): Result<Evaluation> = runCatching {
        val ref = collection(patientId).document()
        val newEval = evaluation.copy(id = ref.id)
        ref.set(newEval).await()
        newEval
    }

    suspend fun delete(patientId: String, id: String): Result<Unit> = runCatching {
        collection(patientId).document(id).delete().await()
    }
}