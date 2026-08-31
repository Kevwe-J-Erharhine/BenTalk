package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.models.UserCreate
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.navigation.Routes
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun SignUpScreen(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var matric by remember { mutableStateOf("") }
    var session by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState) // <-- scrollable
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Create Account", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = faculty,
            onValueChange = { faculty = it },
            label = { Text("Faculty") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = department,
            onValueChange = { department = it },
            label = { Text("Department") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = matric,
            onValueChange = { matric = it },
            label = { Text("Matric Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = session,
            onValueChange = { session = it },
            label = { Text("Session") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = level,
            onValueChange = { level = it },
            label = { Text("Level") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                if (username.isBlank() || fullName.isBlank() || email.isBlank() ||
                    password.isBlank() || faculty.isBlank() || department.isBlank() ||
                    matric.isBlank() || session.isBlank() || level.isBlank()
                ) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }

                isLoading = true
                errorMessage = null

                val user = UserCreate(
                    username = username,
                    full_name = fullName,
                    faculty = faculty,
                    department = department,
                    matric_id = matric,
                    session = session,
                    level = level,
                    email = email,
                    password = password
                )

                RetrofitClient.api.signup(user).enqueue(object : Callback<com.example.myapplication.models.UserOut> {
                    override fun onResponse(call: Call<com.example.myapplication.models.UserOut>, response: Response<com.example.myapplication.models.UserOut>) {
                        isLoading = false
                        if (response.isSuccessful) {
                            navController.navigate(Routes.LOGIN) || navController.navigate(Routes.HOME)
                        } else {
                            errorMessage = "Signup failed: ${response.code()}"
                        }
                    }

                    override fun onFailure(call: Call<com.example.myapplication.models.UserOut>, t: Throwable) {
                        isLoading = false
                        errorMessage = "Signup failed: ${t.message}"
                    }
                })
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Signing Up..." else "Sign Up")
        }

        TextButton(onClick = { navController.navigate(Routes.LOGIN) }) {
            Text("Already have an account? Log in")
        }
    }
}
