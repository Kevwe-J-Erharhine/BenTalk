package com.example.myapplication.models

data class UserOut(
    val id: Int,
    val username: String,
    val matric_id: String,
    val full_name: String,
    val faculty: String,
    val department: String,
    val session: String,
    val level: String,
    val email: String
)

data class UserCreate(
    val username: String,
    val full_name: String,
    val matric_id: String,
    val faculty: String,
    val department: String,
    val session: String,
    val level: String,
    val email: String,
    val password: String
)