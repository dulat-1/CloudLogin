package kz.edu.lab.cloudlogin
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.credentials.exceptions.GetCredentialCancellationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Loading : UiState
    data class Success(val profile: Profile?) : UiState
    data class Error(val message: String, val profile: Profile?) : UiState
}
class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()
    private val mutable = MutableStateFlow<UiState>(UiState.Success(runCatching { repo.profile() }.getOrNull()))
    val state = mutable.asStateFlow()
    private fun execute(action: suspend () -> Unit) {
        if (mutable.value == UiState.Loading) return
        viewModelScope.launch {
            mutable.value = UiState.Loading
            try { action(); mutable.value = UiState.Success(repo.profile()) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val message = when (e) {
                    is GetCredentialCancellationException -> "Кіру тоқтатылды."
                    is com.google.firebase.FirebaseNetworkException -> "Интернет байланысын тексеріңіз."
                    else -> e.localizedMessage ?: "Операция орындалмады"
                }
                mutable.value = UiState.Error(message, runCatching { repo.profile() }.getOrNull())
            }
        }
    }
    fun login(context: Context) = execute { repo.login(context) }
    fun logout(context: Context) = execute { repo.logout(context) }
    fun delete(context: Context) = execute { repo.delete(context) }
}
