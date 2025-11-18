package com.example.bloom.domain.model

data class WaterIntake(
    val id: Long,
    val userId: Long,
    val amount: Int, // en ml
    val date: Long, // timestamp du jour
    val timestamp: Long // timestamp exact
)





