package com.example.myapplication.models

import android.R
import org.w3c.dom.Text
import com.example.myapplication.models.Subspace

data class PostResponse (
    val id: Int=0,
    val title: String="",
    val content: String= "",
    val user: UserOut,
    val subspace: Subspace?,
    val comments: List <CommentOut> = emptyList()
    )

data class PostCreate(
    val title: String,
    val content: String,
    val user_id:  Int
)
data class boring_details(
    val return_message: String
)
