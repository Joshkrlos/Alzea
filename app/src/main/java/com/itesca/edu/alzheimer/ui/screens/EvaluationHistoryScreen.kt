package com.itesca.edu.alzheimer.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itesca.edu.alzheimer.data.model.Evaluation
import com.itesca.edu.alzheimer.ui.components.LoadingScreen
import com.itesca.edu.alzheimer.ui.components.ScoreProgressBar
import com.itesca.edu.alzheimer.ui.components.SectionCard
import com.itesca.edu.alzheimer.ui.components.interpretationColor
import com.itesca.edu.alzheimer.viewmodel.EvaluationViewModel
import com.itesca.edu.alzheimer.viewmodel.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvaluationHistoryScreen(
    viewModel: EvaluationViewModel,
    patientViewModel: PatientViewModel,
    patientId: String,
    onBack: () -> Unit
) {
    val evaluations by viewModel.evaluations.collectAsState()
    val loading by viewModel.loading.collectAsState()
    patientViewModel.selected.collectAsState()

    var selectedType by remember { mutableStateOf("ALL") }

    LaunchedEffect(patientId) { viewModel.loadByPatient(patientId) }

    val filtered = when (selectedType) {
        "MMSE" -> evaluations.filter { it.instrumentType == "MMSE" }
        "TINETTI" -> evaluations.filter { it.instrumentType == "TINETTI" }
        else -> evaluations
    }

    val mmseList = evaluations.filter { it.instrumentType == "MMSE" }.sortedBy { it.appliedAt }
    val tinettiList = evaluations.filter { it.instrumentType == "TINETTI" }.sortedBy { it.appliedAt }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de evaluaciones", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
        if (loading) {
            LoadingScreen()
        } else {
            LazyColumn(
                Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                if (mmseList.size >= 2) {
                    item {
                        SectionCard(title = "Progreso MMSE") {
                            ProgressChart(
                                evaluations = mmseList,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (tinettiList.size >= 2) {
                    item {
                        SectionCard(title = "Progreso Tinetti") {
                            ProgressChart(
                                evaluations = tinettiList,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "Todos", "MMSE" to "MMSE", "TINETTI" to "Tinetti").forEach { (key, label) ->
                            FilterChip(
                                selected = selectedType == key,
                                onClick = { selectedType = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Sin evaluaciones",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { eval ->
                        EvaluationHistoryCard(
                            evaluation = eval,
                            onDelete = { viewModel.deleteEvaluation(eval.id, patientId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluationHistoryCard(
    evaluation: Evaluation,
    onDelete: () -> Unit
) {
    var showDelete by remember { mutableStateOf(false) }
    val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Eliminar evaluación") },
            text = { Text("¿Eliminar esta evaluación del ${fmt.format(Date(evaluation.appliedAt))}?") },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        if (evaluation.instrumentType == "MMSE") {
                            Icons.Default.Psychology
                        } else {
                            Icons.AutoMirrored.Filled.DirectionsWalk
                        },
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        evaluation.instrumentType,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        fmt.format(Date(evaluation.appliedAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    IconButton(onClick = { showDelete = true }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            null,
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            ScoreProgressBar(
                score = evaluation.score,
                maxScore = evaluation.maxScore,
                interpretation = evaluation.interpretation
            )

            if (evaluation.appliedBy.isNotBlank()) {
                Text(
                    "Aplicado por: ${evaluation.appliedBy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun ProgressChart(
    evaluations: List<Evaluation>,
    color: Color
) {
    val fmt = SimpleDateFormat("dd/MM", Locale.getDefault())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            val maxVal = evaluations.maxOf { it.maxScore }.toFloat()
            val pts = evaluations.size
            if (pts < 2) return@Canvas

            val xStep = size.width / (pts - 1).toFloat()
            val padding = 16f

            val path = Path()
            evaluations.forEachIndexed { i, eval ->
                val x = i * xStep
                val y = size.height - padding - ((eval.score / maxVal) * (size.height - 2 * padding))
                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            drawPath(path, color = color, style = Stroke(width = 3f))

            evaluations.forEachIndexed { i, eval ->
                val x = i * xStep
                val y = size.height - padding - ((eval.score / maxVal) * (size.height - 2 * padding))
                drawCircle(color = color, radius = 6f, center = Offset(x, y))
                drawCircle(color = Color.White, radius = 3f, center = Offset(x, y))
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            evaluations.forEach { eval ->
                Text(
                    fmt.format(Date(eval.appliedAt)),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            evaluations.forEach { eval ->
                Text(
                    "${eval.score}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = interpretationColor(eval.interpretation)
                )
            }
        }
    }
}
