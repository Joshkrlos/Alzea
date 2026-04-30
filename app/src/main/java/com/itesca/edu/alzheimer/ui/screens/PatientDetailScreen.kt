package com.itesca.edu.alzheimer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.itesca.edu.alzheimer.ui.components.ScoreProgressBar
import com.itesca.edu.alzheimer.ui.components.SectionCard
import com.itesca.edu.alzheimer.viewmodel.EvaluationViewModel
import com.itesca.edu.alzheimer.viewmodel.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScreen(
    patientViewModel: PatientViewModel,
    evaluationViewModel: EvaluationViewModel,
    patientId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onStartMMSE: () -> Unit,
    onStartTinetti: () -> Unit,
    onHistory: () -> Unit
) {
    val patient by patientViewModel.selected.collectAsState()
    val evaluations by evaluationViewModel.evaluations.collectAsState()
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(patientId) {
        patientViewModel.loadById(patientId)
        evaluationViewModel.loadByPatient(patientId)
    }

    val lastMMSE = evaluations.firstOrNull { it.instrumentType == "MMSE" }
    val lastTinetti = evaluations.firstOrNull { it.instrumentType == "TINETTI" }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            icon = { Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Eliminar paciente") },
            text = {
                Text("¿Seguro que deseas eliminar a ${patient?.name}? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = { patientViewModel.delete(patientId); onBack() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(patient?.name ?: "Paciente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { patientViewModel.clearSelected(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar") }
                    IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, "Eliminar") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            patient?.let { p ->
                SectionCard(title = "Información del paciente") {
                    InfoRow(Icons.Default.Person, "Nombre", p.name)
                    if (p.dateOfBirth.isNotBlank()) {
                        InfoRow(Icons.Default.CalendarToday, "Nacimiento", p.dateOfBirth)
                    }
                    if (p.gender.isNotBlank()) {
                        InfoRow(Icons.Default.Wc, "Género", p.gender)
                    }
                    if (p.diagnosis.isNotBlank()) {
                        InfoRow(Icons.Default.MedicalServices, "Diagnóstico", p.diagnosis)
                    }
                    if (p.notes.isNotBlank()) {
                        InfoRow(Icons.AutoMirrored.Filled.Notes, "Notas", p.notes)
                    }
                }
            }

            SectionCard(title = "Últimas evaluaciones") {
                if (lastMMSE == null && lastTinetti == null) {
                    Text(
                        "Aún no se han aplicado evaluaciones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                lastMMSE?.let { eval ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Psychology,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "MMSE",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(eval.appliedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        ScoreProgressBar(
                            score = eval.score,
                            maxScore = eval.maxScore,
                            interpretation = eval.interpretation
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                lastTinetti?.let { eval ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.DirectionsWalk,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "Tinetti",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(eval.appliedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        ScoreProgressBar(
                            score = eval.score,
                            maxScore = eval.maxScore,
                            interpretation = eval.interpretation
                        )
                    }
                }
            }

            SectionCard(title = "Aplicar instrumento") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EvaluationButton(
                        label = "MMSE",
                        subtitle = "30 ítems · Cognición",
                        icon = Icons.Default.Psychology,
                        modifier = Modifier.weight(1f),
                        onClick = onStartMMSE
                    )
                    EvaluationButton(
                        label = "Tinetti",
                        subtitle = "28 ítems · Marcha",
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        modifier = Modifier.weight(1f),
                        onClick = onStartTinetti
                    )
                }
            }

            OutlinedButton(
                onClick = onHistory,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ver historial completo (${evaluations.size})")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            icon,
            null,
            modifier = Modifier
                .size(18.dp)
                .padding(top = 2.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        )
        Column {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluationButton(
    label: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}
