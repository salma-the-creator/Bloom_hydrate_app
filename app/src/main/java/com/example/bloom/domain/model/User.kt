package com.example.bloom.domain.model

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val age: Int?,
    val height: Int?, // en cm
    val weight: Int?, // en kg
    val dailyGoal: Int, // en ml
    val level: Int,
    val levelTitle: String,
    val createdAt: Long
)


