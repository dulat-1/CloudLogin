package kz.edu.lab.cloudlogin

import android.content.Context
import androidx.credentials.*
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.*
import kotlinx.coroutines.tasks.await

data class Profile(val name: String, val email: String, val photo: String?)
class AuthRepository {
    private fun auth() = FirebaseAuth.getInstance()
    fun profile(): Profile? = auth().currentUser?.let {
        Profile(it.displayName ?: "Google user", it.email.orEmpty(), it.photoUrl?.toString())
    }
    private suspend fun credential(context: Context): AuthCredential {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        check(id != 0) { "Firebase конфигурациясы жоқ: app/google-services.json файлын қосыңыз." }
        val option = GetGoogleIdOption.Builder()
            .setServerClientId(context.getString(id))
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = CredentialManager.create(context).getCredential(context, request).credential
        check(result is CustomCredential && result.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) { "Google тіркелгісі таңдалмады" }
        val token = GoogleIdTokenCredential.createFrom(result.data).idToken
        return GoogleAuthProvider.getCredential(token, null)
    }
    suspend fun login(context: Context): Profile {
        auth().signInWithCredential(credential(context)).await()
        return checkNotNull(profile())
    }
    suspend fun logout(context: Context) {
        auth().signOut()
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
    suspend fun delete(context: Context) {
        val user = checkNotNull(auth().currentUser)
        try { user.delete().await() } catch (e: FirebaseAuthRecentLoginRequiredException) {
            user.reauthenticate(credential(context)).await()
            user.delete().await()
        }
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}
