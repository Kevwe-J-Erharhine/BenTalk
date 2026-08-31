package com.example.myapplication.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.models.SubspaceOut
import com.example.myapplication.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.navigation.NavController

@Composable
fun SubspacesScreen(navController: NavController) {
    var subs by remember { mutableStateOf<List<SubspaceOut>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        RetrofitClient.api.getSubspaces().enqueue(object : Callback<List<SubspaceOut>> {
            override fun onResponse(call: Call<List<SubspaceOut>>, response: Response<List<SubspaceOut>>) {
                if (response.isSuccessful) {
                    subs = response.body() ?: emptyList()
                } else {
                    Log.e("API", "Failed to load subspaces")
                }
                isLoading = false
            }

            override fun onFailure(call: Call<List<SubspaceOut>>, t: Throwable) {
                Log.e("API", "Error: ${t.message}")
                isLoading = false
            }
        })
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        else -> LazyColumn(modifier = Modifier.padding(16.dp)) {
            items(subs) { s ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}