package com.itesca.edu.alzheimer.data.model

data class Evaluation(
    val id: String = "",
    val patientId: String = "",
    val instrumentType: String = "",
    val score: Int = 0,
    val maxScore: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val interpretation: String = "",
    val appliedAt: Long = System.currentTimeMillis(),
    val appliedBy: String = ""
) {
    constructor() : this("", "", "", 0, 0, emptyMap(), "", 0L, "")

    val percentage: Float
        get() = if (maxScore > 0) score.toFloat() / maxScore.toFloat() else 0f
}
