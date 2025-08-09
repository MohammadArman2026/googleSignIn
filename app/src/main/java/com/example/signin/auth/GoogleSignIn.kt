package com.example.signin.auth

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResult
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class GoogleSignIn {
    companion object{

        fun doGoogleSignIn(
            context: Context,
            scope: CoroutineScope,
            launcher: ManagedActivityResultLauncher<Intent, ActivityResult>?,
            login:()-> Unit
        ){
            val credentialManager= CredentialManager.create(context)

            val request= GetCredentialRequest.Builder()
                .addCredentialOption(getCredentialOption())
                .build()

            scope.launch {
                try{
                    val result= credentialManager.getCredential(context,request)
                    when(result.credential){
                        is CustomCredential->{
                           if(result.credential.type== GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL){
                               val googleIdTokenCredential=GoogleIdTokenCredential.createFrom(result.credential.data)
                               val googleTokenId=googleIdTokenCredential.idToken
                               val authCredential= GoogleAuthProvider.getCredential(googleTokenId,null)
                               val user= Firebase.auth.signInWithCredential(authCredential).await().user

                               user?.let{
                                   if(it.isAnonymous.not()){
                                       login.invoke()
                                   }
                               }
                           }
                        }
                        else->{

                        }
                    }
                }catch(e: NoCredentialException){
                    launcher?.launch(getIntent())
                }catch (e: GetCredentialException){
                    e.printStackTrace()
                }
            }

        }

        fun getCredentialOption(): CredentialOption{
            return GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .setServerClientId("566693473597-cs5a6fkpjipbsj5v0912pebn46fdl8ub.apps.googleusercontent.com")
                .build()
        }

        fun getIntent():Intent{
            return Intent(Settings.ACTION_ADD_ACCOUNT).apply {
                putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
            }
        }

        fun signOut(context: Context, onSignedOut: () -> Unit) {
            // Firebase sign out
            Firebase.auth.signOut()

            // Google sign out
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("566693473597-cs5a6fkpjipbsj5v0912pebn46fdl8ub.apps.googleusercontent.com")
                .requestEmail()
                .build()

            val googleSignInClient = GoogleSignIn.getClient(context, gso)

            googleSignInClient.signOut().addOnCompleteListener {
                onSignedOut()
            }
        }



    }
}