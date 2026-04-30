package com.itesca.edu.alzheimer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.itesca.edu.alzheimer.data.model.Patient
import com.itesca.edu.alzheimer.ui.components.AppTextField
import com.itesca.edu.alzheimer.ui.components.AppTextFieldValue
import com.itesca.edu.alzheimer.ui.components.PrimaryButton
import com.itesca.edu.alzheimer.viewmodel.PatientViewModel

/**
 * Converts raw digits (max 8) into dd/MM/yyyy format inserting slashes.
 * Only called with the pure digit string extracted from user input.
 */
private fun digitsToDate(digits: String): String {
    val d = digits.take(8)
    return buildString {
        d.forEachIndexed { i, c ->
            if (i == 2 || i == 4) append('/')
            append(c)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPatientScreen(
    viewModel: PatientViewModel,
    patientId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit = onBack
) {
    val isEdit = patientId != null
    val selected by viewModel.selected.collectAsState()

    var name by remember { mutableStateOf("") }
    // Use TextFieldValue so we can control cursor position after auto-inserting slashes
    var dobField by remember { mutableStateOf(TextFieldValue("")) }
    var gender by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    val genders = listOf("Masculino", "Femenino", "Otro")
    var genderExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(patientId) {
        if (patientId != null) viewModel.loadById(patientId)
    }
    LaunchedEffect(selected) {
        selected?.let { p ->
            name = p.name
            // Restore formatted date from storage
            val digits = p.dateOfBirth.filter { it.isDigit() }
            val formatted = digitsToDate(digits)
            dobField = TextFieldValue(formatted, selection = TextRange(formatted.length))
            gender = p.gender
            diagnosis = p.diagnosis
            notes = p.notes
        }
    }

    fun validate(): Boolean {
        val e = mutableMapOf<String, String>()
        if (name.isBlank()) e["name"] = "El nombre es obligatorio"
        errors = e
        return e.isEmpty()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Editar paciente" else "Nuevo paciente",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.clearSelected(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nombre
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nombre completo *",
                isError = errors.containsKey("name"),
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )
            if (errors.containsKey("name")) {
                Text(
                    errors["name"]!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Fecha de nacimiento — teclado numérico, slashes automáticos
            AppTextFieldValue(
                value = dobField,
                onValueChange = { incoming ->
                    // Extract only the newly typed digits from the new text
                    val newDigits = incoming.text.filter { it.isDigit() }.take(8)
                    val formatted = digitsToDate(newDigits)
                    // Place cursor at end of formatted string
                    dobField = TextFieldValue(
                        text = formatted,
                        selection = TextRange(formatted.length)
                    )
                },
                label = "Fecha de nacimiento (dd/MM/yyyy)",
                leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Género
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = it }
            ) {
                OutlinedTextField(
                    value = gender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Género") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = genderExpanded,
                    onDismissRequest = { genderExpanded = false }
                ) {
                    genders.forEach { g ->
                        DropdownMenuItem(
                            text = { Text(g) },
                            onClick = { gender = g; genderExpanded = false }
                        )
                    }
                }
            }

            // Diagnóstico
            AppTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = "Diagnóstico",
                leadingIcon = { Icon(Icons.Default.MedicalServices, null) }
            )

            // Notas
            AppTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Notas adicionales",
                singleLine = false,
                maxLines = 4,
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, null) }
            )

            Spacer(Modifier.height(8.dp))

            PrimaryButton(
                text = if (isEdit) "Guardar cambios" else "Registrar paciente",
                onClick = {
                    if (validate()) {
                        val patient = Patient(
                            id = selected?.id ?: "",
                            name = name.trim(),
                            dateOfBirth = dobField.text.trim(),
                            gender = gender,
                            diagnosis = diagnosis.trim(),
                            notes = notes.trim()
                        )
                        viewModel.save(patient) {
                            viewModel.clearSelected()
                            onSaved()
                        }
                    }
                }
            )
        }
    }
}
