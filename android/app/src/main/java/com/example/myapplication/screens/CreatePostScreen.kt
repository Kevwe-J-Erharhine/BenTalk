package com.example.myapplication.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.models.PostCreate
import com.example.myapplication.models.PostResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.http.GET


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(navController: NavController) {
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var content by remember { mutableStateOf(TextFieldValue("")) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var userId = 1
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Post") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Post Title") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Post Content") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.text.isBlank() || content.text.isBlank()) {
                        message = "Please fill in all fields"
                        return@Button
                    }

                    isLoading = true
                    val newPost = PostCreate(
                        title = title.text,
                        content = content.text,
                        user_id = userId
                    )

                    RetrofitClient.api.createPost(newPost)
                        .enqueue(object : Callback<PostResponse> {
                            override fun onResponse(
                                call: Call<PostResponse>,
                                response: Response<PostResponse>
                            ) {
                                isLoading = false
                                if (response.isSuccessful) {
                                    message = "Post created successfully!"
                                    Log.d("CreatePost", "Response: ${response.body()}")
                                    title = TextFieldValue("")
                                    content = TextFieldValue("")
                                    // Optional: go back to post list
                                    navController.popBackStack()
                                } else {
                                    message = "Failed: ${response.code()}"
                                }
                            }

                            override fun onFailure(call: Call<PostResponse>, t: Throwable) {
                                isLoading = false
                                message = "Error: ${t.message}"
                                Log.e("CreatePost", "Error: ${t.message}")
                            }
                        })
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Submit Post")
                }
            }

            message?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
