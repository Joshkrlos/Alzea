package com.itesca.edu.alzheimer.data.model

data class Patient(
    val id: String = "",
    val name: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val diagnosis: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", "", "", 0L)
}
