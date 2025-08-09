package com.example.signin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.signin.auth.GoogleSignIn
import com.example.signin.auth.GoogleSignIn.Companion.signOut
import com.example.signin.ui.theme.SignInTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SignInTheme {

                val navController= rememberNavController()
                val user = FirebaseAuth.getInstance().currentUser
//                val name = user?.displayName ?: "Unknown"
//                val email = user?.email ?: "No email"

                val startDestination = if (user!=null) {
                    "new"
                } else {
                    "main"
                }

//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }

                NavHost(navController=navController,
                    startDestination = startDestination
                ) {
                    composable("main"){
                        MainScreen(navController)
                    }
                    composable("new"){
                        NewScreen(navController)
                    }
                }

            }
        }
    }
}


@Composable
fun MainScreen(
    navController: NavController,
){
    val context= LocalContext.current
    val scope=rememberCoroutineScope()

//
//    val user = FirebaseAuth.getInstance().currentUser
//    val name = user?.displayName ?: "Unknown"
//    val email = user?.email ?: "No email"

    val launcher= rememberLauncherForActivityResult(
        contract= ActivityResultContracts.StartActivityForResult()
    ){
        GoogleSignIn.doGoogleSignIn(
            context = context,
            scope = scope,
            launcher = null,
            login = {
                navController.navigate("new")
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Button(
            onClick ={
                GoogleSignIn.doGoogleSignIn(
                    context = context,
                    scope = scope,
                    launcher =launcher,
                    login = {
                        navController.navigate("new"){
                            popUpTo(0){
                                inclusive=true
                            }
                        }
                    }
                )
            }
        ){
            Text(text="sign_in")
        }
    }
}


@Composable
fun NewScreen(navController: NavController){

    val user = FirebaseAuth.getInstance().currentUser
    val name = user?.displayName ?: "Unknown"
    val email = user?.email ?: "No email"
    val profilePic = user?.photoUrl ?: "No profile pic"

    val context=LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "New Screen")
        Button(onClick = {
            signOut(context) {
                // Clear nav backstack and go to login
                navController.navigate("main") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }) {
            Text("Logout")
        }

        Spacer(modifier=Modifier.height(10.dp))
        Text(text = "Email: $email")
        Spacer(modifier=Modifier.height(10.dp))
        Text(text = "Username: $name")

        Spacer(modifier = Modifier.height(100.dp))

        Box(
            Modifier.size(30.dp).clip(CircleShape)
        ){
            AsyncImage(
                model=profilePic,
                contentDescription = null
            )
        }
    }
}

//
//@Serializable
//data class route(
//    val email:String="no email",
//    val username: String="unknown"
//)