package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.ui.unit.dp
import com.example.myapplication.navigation.Routes

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = {navController.navigate(Routes.LOGIN) }) {
            Text("LOG IN")
        }
        Button(onClick = { navController.navigate(Routes.POSTS) }) {
            Text("View Posts")
        }
        Button(onClick = { navController.navigate(Routes.SUBSPACES) }) {
            Text("View Subspaces")
        }
        Button(onClick = { navController.navigate(Routes.PROFILE) }) {
            Text("My Profile")
        }
        Divider()
        Button(onClick = { navController.navigate(Routes.CREATE_POST) }) {
            Text("Create Post")
        }
        Button(onClick = { navController.navigate(Routes.CREATE_SUBSPACE) }) {
            Text("Create Subspace")
        }
    }
}