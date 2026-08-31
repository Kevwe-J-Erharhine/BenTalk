package com.example.myapplication.models
data class CommentOut(
    val id: Int,
    val content: String,
    val user: UserOut
)

data class CommentCreate(
    val post_id: Int,
    val user_id: Int,
    val content: String
)