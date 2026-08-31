package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import android.content.Context
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun ProfileScreen(navController:NavController){
    val context= LocalContext.current
    val sharedPref = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    val userName = sharedPref.getString("username", "Unknown")
    val fullname = sharedPref.getString("full_mame", "Unknown")
    val departMent = sharedPref.getString("department", "Unknown")
    val facuLty = sharedPref.getString("faculty", "Unknown")
    val session = sharedPref.getString("session", "Unknown")
    val level = sharedPref.getString("level", "Unknown")
    val Email = sharedPref.getString("email", "Unknown")
    val matricNum = sharedPref.getString("matric_id", "Unknown")

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { Text("User Profile", style = MaterialTheme.typography.titleLarge)
        Text("Full Name: $fullname")
        Text("Codename: $userName")
        Text("Email: $Email")
        Text("Matriculation Number: $matricNum")
        Text("Faculty: $facuLty")
        Text("Department: $departMent")
        Text("Session: $session")
        Text("Level: $level")
        Button(onClick = {sharedPref.edit().clear().apply()
            navController.navigate("login"){
                popUpTo("home") {inclusive = true }
            }
          }
        )
        {
        Text("LogOut")
    }
    }
}