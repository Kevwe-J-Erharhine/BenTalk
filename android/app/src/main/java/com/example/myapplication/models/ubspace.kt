package com.example.myapplication.models


data class Subspace(
    val id: Int,
    val type: String,
    val name: String,
    val created_at: String?,
    val description: String,
    val parent_id: Int?
)
data class SubspaceOut(
    val id: Int,
    val name: String
)

data class SubspaceCreate(
    val name: String,
    val description: String,
    val type: String
)
data class userProfile(
        val all_about_my_profile: boring_details,
        val more: UserOut,
        val profile_picture: ByteArray?
        )