package com.example.myapplication.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.navigation.NavController
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.models.SubspaceCreate
import com.example.myapplication.models.SubspaceOut
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSubspaceScreen( navController: NavController
) {
    var name by remember { mutableStateOf(TextFieldValue("")) }
    var description by remember { mutableStateOf(TextFieldValue("")) }
    var type by remember { mutableStateOf(TextFieldValue("")) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val scrollState= rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Subspace") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp).verticalScroll(scrollState)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Subspace Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.text.isBlank() || description.text.isBlank()) {
                        message = "Please fill in all fields"
                        return@Button
                    }

                    isLoading = true
                    val newSubspace = SubspaceCreate(
                        name = name.text,
                        description = description.text,
                        type = type.text
                    )

                    RetrofitClient.api.createSubspace(newSubspace)
                        .enqueue(object : Callback<SubspaceOut> {
                            override fun onResponse(
                                call: Call<SubspaceOut>,
                                response: Response<SubspaceOut>
                            ) {
                                isLoading = false
                                if (response.isSuccessful) {
                                    message = "Subspace created!"
                                    Log.d("CreateSubspace", "Created: ${response.body()}")
                                    Toast.makeText(context, "Subspace created!", Toast.LENGTH_SHORT).show()
                                    name = TextFieldValue("")
                                    description = TextFieldValue("")
                                } else {
                                    message = "Failed: ${response.code()}"
                                    Log.e("CreateSubspace", "Failed with code: ${response.code()}")
                                }
                            }

                            override fun onFailure(call: Call<SubspaceOut>, t: Throwable) {
                                isLoading = false
                                message = "Error: ${t.message}"
                                Log.e("CreateSubspace", "Error: ${t.message}")
                                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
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
                    Text("Create Subspace")
                }
            }

            message?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
