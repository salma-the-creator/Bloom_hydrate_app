package com.example.bloom.domain.model

data class Reminder(
    val id: Long,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean,
    val message: String,
    val workRequestId: String?
)





