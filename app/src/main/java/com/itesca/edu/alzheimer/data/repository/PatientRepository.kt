package com.itesca.edu.alzheimer.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.itesca.edu.alzheimer.data.model.Patient
import kotlinx.coroutines.tasks.await

class PatientRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Each doctor only sees their own patients — sub-collection under their uid
    private val collection
        get() = db.collection("users")
            .document(auth.currentUser?.uid ?: "anonymous")
            .collection("patients")

    suspend fun getAll(): Result<List<Patient>> = runCatching {
        collection
            .orderBy("name", Query.Direction.ASCENDING)
            .get()
            .await()
            .toObjects(Patient::class.java)
    }

    suspend fun getById(id: String): Result<Patient?> = runCatching {
        collection.document(id).get().await().toObject(Patient::class.java)
    }

    suspend fun save(patient: Patient): Result<Patient> = runCatching {
        if (patient.id.isBlank()) {
            val ref = collection.document()
            val newPatient = patient.copy(id = ref.id)
            ref.set(newPatient).await()
            newPatient
        } else {
            collection.document(patient.id).set(patient).await()
            patient
        }
    }

    suspend fun delete(id: String): Result<Unit> = runCatching {
        collection.document(id).delete().await()
    }
}
