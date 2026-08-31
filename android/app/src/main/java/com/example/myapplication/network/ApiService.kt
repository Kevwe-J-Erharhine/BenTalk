package com.example.myapplication.network

import com.example.myapplication.models.*
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.Path

interface ApiService{
    @GET("posts")
    fun  getPosts(): Call<List<PostResponse>>
    @GET("users")
    fun getUsers(): Call<List<UserOut>>
    @POST("users")
    fun createUser(@Body user:UserCreate): Call<UserOut>
    @GET("subspace")
    fun getSubspaces(): Call<List<SubspaceOut>>
    @POST("posts")
    fun createPost(@Body post: PostCreate): Call<PostResponse>

    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("auth/signup")
    fun signup (@Body user: UserCreate):Call<UserOut>
    @POST("subspace")
    fun createSubspace(@Body subspace: SubspaceCreate): Call<SubspaceOut>
    @GET("posts/{post_id}/comments")
    fun getComments(@Path("post_id") postId: Int): Call<List<CommentOut>>

    @POST("posts/{post_id}/comments")
    fun createComment(
        @Path("post_id") postId: Int,
        @Body comment: CommentCreate
    ): Call<CommentOut>
}