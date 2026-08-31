package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.navigation.NavController
import com.example.myapplication.navigation.Routes
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.models.LoginResponse
import com.example.myapplication.models.LoginRequest
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController){
    var identifier by remember{mutableStateOf(TextFieldValue(""))}
    var password by remember {mutableStateOf(TextFieldValue(""))}
    var isLoading by remember {mutableStateOf(false) }
    var errorMessage by remember {mutableStateOf<String?>(null)}
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {CenterAlignedTopAppBar(title = {Text("BenTalk Login")})}
    ) {paddingValues ->
    Column(modifier = Modifier.padding(paddingValues).padding(24.dp).verticalScroll(scrollState).fillMaxSize(), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Sorry, I would prefer you set this yourself. But I don't know how to do that'^'", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(24.dp))
            Text("JOIN THE CONVERSATION", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = identifier,
                onValueChange = {identifier = it},
                label = {Text("Email - codename - matric ID")},
                modifier = Modifier.fillMaxWidth()
            )
        Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {password = it},
                label = {Text("your password")},
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            if (errorMessage != null){
                Text(
                    text = errorMessage ?:"",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = {if (identifier.text.isBlank() || password.text.isBlank()) {
                    errorMessage = "could you fill all fields? pretty please?"
                    return@Button
                }
                    isLoading = true
                    errorMessage = null
                    performLogin(identifier.text, password.text, navController) {success, message -> isLoading = false
                        if(!success)errorMessage = message}
                }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading
            ) {
                if (isLoading)
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                else
                    Text("login?")

            }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(
            onClick = { navController.navigate(Routes.SIGNUP) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Don't have an account? Sign up")
        }
        }
    }
}

private fun performLogin (identifier: String, password: String, navController: NavController, onResult: (Boolean, String?)-> Unit){
    val request = LoginRequest(identifier, password)
    RetrofitClient.api.login(request).enqueue(object: Callback<LoginResponse> {
        override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>){
            if (response.isSuccessful){
                val body = response.body()
                if (body != null) {
                    val context = navController.context
                    val prefs = context.getSharedPreferences("BenTalkPrefs", 0)
                    prefs.edit().putBoolean("isLoggedIn", true).apply()

                    println("Logged in as: ${body.user?.username ?: "unknown"}")
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                    onResult(true, null)
                } else {
                    onResult(false, "invalid server response")
                }
            } else {
                onResult(false, "Login failed: ${response.message()}")
            }
        }

        override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
            onResult(false, "Error: ${t.message}")
        }
    })
}