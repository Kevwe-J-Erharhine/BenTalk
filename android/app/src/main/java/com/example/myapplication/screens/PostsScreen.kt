package com.example.myapplication.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.models.PostResponse
import com.example.myapplication.models.CommentCreate
import com.example.myapplication.models.CommentOut
import com.example.myapplication.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.navigation.NavController

@Composable
fun PostsScreen(navController: NavController) {
    var posts by remember { mutableStateOf<List<PostResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        RetrofitClient.api.getPosts().enqueue(object : Callback<List<PostResponse>> {
            override fun onResponse(call: Call<List<PostResponse>>, response: Response<List<PostResponse>>) {
                if (response.isSuccessful) {
                    posts = response.body() ?: emptyList()
                } else {
                    errorMessage = "Failed: ${response.code()}"
                    Log.e("APIERROR", errorMessage!!)
                }
                isLoading = false
            }

            override fun onFailure(call: Call<List<PostResponse>>, t: Throwable) {
                errorMessage = "Error: ${t.message}"
                isLoading = false
                Log.e("APIERROR", "Error", t)
            }
        })
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(posts) { post ->
                PostCardWithComments(post)
            }
        }
    }
}

@Composable
fun PostCardWithComments(post: PostResponse) {
    var expanded by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }
    var localComments by remember { mutableStateOf(post.comments.toMutableList()) }
    var isPosting by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Post content
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(post.content)
            Spacer(modifier = Modifier.height(4.dp))
            Text("By: ${post.user.username}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(8.dp))

            // Toggle comments button
            Button(
                onClick = { expanded = !expanded },
                colors = ButtonDefaults.textButtonColors()
            ) {
                Text(if (expanded) "Hide Comments" else "Show Comments (${localComments.size})")
            }

            // Comments section
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    if (localComments.isEmpty()) {
                        Text("No comments yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        // Use LazyColumn if you expect a lot of comments
                        localComments.forEach { comment ->
                            CommentItem(comment)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Comment input
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        label = { Text("Add a comment...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (commentText.isNotBlank() && !isPosting) {
                                isPosting = true
                                val newComment = CommentCreate(
                                    post_id = post.id,
                                    user_id = 1, // Replace with actual user ID
                                    content = commentText.trim()
                                )
                                RetrofitClient.api.createComment(post.id, newComment)
                                    .enqueue(object : Callback<CommentOut> {
                                        override fun onResponse(
                                            call: Call<CommentOut>,
                                            response: Response<CommentOut>
                                        ) {
                                            isPosting = false
                                            if (response.isSuccessful) {
                                                response.body()?.let {
                                                    localComments.add(it)
                                                    commentText = ""
                                                }
                                            } else {
                                                Log.e("COMMENT", "Failed: ${response.code()}")
                                            }
                                        }

                                        override fun onFailure(call: Call<CommentOut>, t: Throwable) {
                                            isPosting = false
                                            Log.e("COMMENT", "Error", t)
                                        }
                                    })
                            }
                        },
                        enabled = !isPosting && commentText.isNotBlank(),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(if (isPosting) "Posting..." else "Post Comment")
                    }
                }
            }
        }
    }
}

@Composable
fun CommentItem(comment: CommentOut) {
    Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
        Text("${comment.user.username}:", style = MaterialTheme.typography.bodyMedium)
        Text(comment.content, style = MaterialTheme.typography.bodySmall)
        Divider(modifier = Modifier.padding(vertical = 4.dp))
    }
}
