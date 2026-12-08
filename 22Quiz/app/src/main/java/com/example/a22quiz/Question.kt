package com.example.a22quiz

data class Question(
    val text: String,
    val answers: List<String>,
    val correctIndex: Int
)
