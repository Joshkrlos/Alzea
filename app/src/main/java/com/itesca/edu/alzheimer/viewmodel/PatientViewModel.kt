package com.itesca.edu.alzheimer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itesca.edu.alzheimer.data.model.Patient
import com.itesca.edu.alzheimer.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PatientState {
    data object Idle : PatientState()
    data object Loading : PatientState()
    data class Success(val patients: List<Patient>) : PatientState()
    data class Error(val message: String) : PatientState()
}

class PatientViewModel : ViewModel() {
    private val repo = PatientRepository()

    private val _state = MutableStateFlow<PatientState>(PatientState.Idle)
    val state: StateFlow<PatientState> = _state

    private val _selected = MutableStateFlow<Patient?>(null)
    val selected: StateFlow<Patient?> = _selected

    private val _opState = MutableStateFlow<String?>(null)
    val opState: StateFlow<String?> = _opState

    fun loadAll() {
        viewModelScope.launch {
            _state.value = PatientState.Loading
            repo.getAll().fold(
                onSuccess = { _state.value = PatientState.Success(it) },
                onFailure = { _state.value = PatientState.Error(it.localizedMessage ?: "Error") }
            )
        }
    }

    fun loadById(id: String) {
        viewModelScope.launch {
            repo.getById(id).fold(
                onSuccess = { _selected.value = it },
                onFailure = { _opState.value = it.localizedMessage }
            )
        }
    }

    fun save(patient: Patient, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.save(patient).fold(
                onSuccess = {
                    loadAll()
                    onDone()
                },
                onFailure = { _opState.value = it.localizedMessage }
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = { loadAll() },
                onFailure = { _opState.value = it.localizedMessage }
            )
        }
    }

    fun clearOpState() {
        _opState.value = null
    }

    fun clearSelected() {
        _selected.value = null
    }
}
