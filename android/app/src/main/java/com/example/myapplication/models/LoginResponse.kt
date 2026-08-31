package com.example.myapplication.models

class User (
    val id: Int,
    val username : String,
    val email : String
)
data class LoginResponse (
    val access_token: String,
    val token_type: String,
    val user: User
)