package com.itesca.edu.alzheimer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itesca.edu.alzheimer.data.model.Evaluation
import com.itesca.edu.alzheimer.data.model.interpretMMSE
import com.itesca.edu.alzheimer.data.model.interpretTinetti
import com.itesca.edu.alzheimer.data.repository.AuthRepository
import com.itesca.edu.alzheimer.data.repository.EvaluationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EvaluationViewModel : ViewModel() {
    private val repo = EvaluationRepository()
    private val authRepo = AuthRepository()

    private val _evaluations = MutableStateFlow<List<Evaluation>>(emptyList())
    val evaluations: StateFlow<List<Evaluation>> = _evaluations

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved

    fun loadByPatient(patientId: String) {
        viewModelScope.launch {
            _loading.value = true
            repo.getByPatient(patientId).fold(
                onSuccess = { _evaluations.value = it },
                onFailure = { _error.value = it.localizedMessage }
            )
            _loading.value = false
        }
    }

    fun loadByPatientAndType(patientId: String, type: String) {
        viewModelScope.launch {
            _loading.value = true
            repo.getByPatientAndType(patientId, type).fold(
                onSuccess = { _evaluations.value = it },
                onFailure = { _error.value = it.localizedMessage }
            )
            _loading.value = false
        }
    }

    fun saveEvaluation(
        patientId: String,
        type: String,
        maxScore: Int,
        answers: Map<String, Int>
    ) {
        val total = answers.values.sum()
        val interpretation = if (type == "MMSE") interpretMMSE(total) else interpretTinetti(total)

        val eval = Evaluation(
            patientId = patientId,
            instrumentType = type,
            score = total,
            maxScore = maxScore,
            answers = answers,
            interpretation = interpretation,
            appliedAt = System.currentTimeMillis(),
            appliedBy = authRepo.currentUser?.email ?: "desconocido"
        )

        viewModelScope.launch {
            _loading.value = true
            repo.save(patientId, eval).fold(
                onSuccess = { _saved.value = true },
                onFailure = { _error.value = it.localizedMessage }
            )
            _loading.value = false
        }
    }

    fun deleteEvaluation(id: String, patientId: String) {
        viewModelScope.launch {
            repo.delete(patientId, id).fold(
                onSuccess = { loadByPatient(patientId) },
                onFailure = { _error.value = it.localizedMessage }
            )
        }
    }

    fun resetSaved() {
        _saved.value = false
    }

    fun clearError() {
        _error.value = null
    }
}
