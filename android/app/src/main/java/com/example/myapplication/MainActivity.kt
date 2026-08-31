package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.models.PostCreate
import com.example.myapplication.models.PostResponse
import com.example.myapplication.models.UserOut
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.screens.*
import com.example.myapplication.navigation.Routes
import com.example.myapplication.network.LiveSocketClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    private lateinit var liveSocket: LiveSocketClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        liveSocket= LiveSocketClient()
        liveSocket.connect()
        setContent {
            MyApplicationTheme {
                AppNavigator()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    val context = LocalContext.current


    val prefs = context.getSharedPreferences("BenTalkPrefs", 0)
    val startDestination = if (prefs.getBoolean("isLoggedIn", false)) {
        Routes.HOME
    } else {
        Routes.LOGIN
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("BenTalk") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Routes.HOME) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Routes.SUBSPACES) },
                    icon = { Icon(Icons.Default.List, contentDescription = "Subspaces") },
                    label = { Text("Subspaces") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Routes.PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->


        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) { HomeScreen(navController) }
            composable(Routes.SIGNUP) { SignUpScreen(navController) }
            composable(Routes.POSTS) { PostsScreen(navController) }
            composable(Routes.SUBSPACES) { SubspacesScreen(navController) }
            composable(Routes.PROFILE) { ProfileScreen(navController) }
            composable(Routes.CREATE_POST) { CreatePostScreen(navController) }
            composable(Routes.CREATE_SUBSPACE) { CreateSubspaceScreen(navController) }
            composable(Routes.LOGIN) { LoginScreen(navController) }
        }
    }
}

@Composable
fun PostItem(post: PostResponse,modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = post.user.username,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(height = 4.dp))
        Text(
            text = post.title,
            style = MaterialTheme.typography.titleSmall

        )
        Spacer(modifier = Modifier.height(height = 4.dp))
        Text(
            text= post.content,
            style=  MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        HorizontalDivider()
    }
}

@Composable
fun PostListScreen(modifier:Modifier = Modifier) {
    var posts by remember { mutableStateOf<List<PostResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

LaunchedEffect(Unit) {
    RetrofitClient.api.getPosts().enqueue(object : Callback<List<PostResponse>> {
        override fun onResponse(call: Call<List<PostResponse>>, response: Response<List<PostResponse>>) {
            if (response.isSuccessful) {
                posts = response.body() ?: emptyList()
                errorMessage = null
            } else {
                errorMessage = "Failed ${response.code()} - ${response.errorBody()?.string()}"
                Log.e("APIERROR", errorMessage!!)
            }
            isLoading = false
        }
            override fun onFailure(call: Call<List<PostResponse>>, t: Throwable)
            {
            errorMessage= "Error: ${t.message}"
            isLoading= false
            Log.e("MainActivity", "API call failed", t)
             }
    })
}
    Column(modifier= modifier.fillMaxSize()) {
        Button(
            onClick = {
                val newPost= PostCreate(
                    title= "TestPost",
                    content= "created from Android",
                   user_id= 1
            )
                RetrofitClient.api.createPost(newPost).enqueue(object: Callback<PostResponse>{
                    override fun onResponse(call: Call<PostResponse>, response: Response<PostResponse>) {
                        if (response.isSuccessful){
                            posts= posts + (response.body()!!)
                    } else { Log.e("APIERROR", "Failed to create post")}
                }

                    override fun onFailure(call: Call<PostResponse>, t: Throwable) {
                     Log.e("APIERROR", "Error: ${t.message}")
                    }
            }
        )
    },
            modifier= Modifier.padding(16.dp)
        ){
            Text("Add test Post")
        }



    when {
        isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            )
            { CircularProgressIndicator() }
        }
        errorMessage != null->
        { Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        )
        {
            errorMessage?.let { msg -> Text(text = msg, color = MaterialTheme.colorScheme.error) }
        }
    }
        else -> LazyColumn(modifier= modifier.fillMaxSize()){
            items(posts) {post ->
                PostItem(post= post, modifier= modifier.padding(12.dp))
            }
        }
    }
}}