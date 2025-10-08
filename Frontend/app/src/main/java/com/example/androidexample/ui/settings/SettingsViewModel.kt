// File: com/example/androidexample/ui/settings/SettingsViewModel.kt
package com.example.androidexample.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.retrofit.RetrofitInstance
import com.example.androidexample.user.UserSession
import com.example.androidexample.user.api.UserApi
import com.example.androidexample.user.dto.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val loading: Boolean = false,
    val userId: Long? = UserSession.userId,
    val name: String = UserSession.userName.orEmpty(),
    val email: String = UserSession.userEmail.orEmpty(),
    val password: String = "",
    val message: String? = null
)

class SettingsViewModel : ViewModel() {

    private val api: UserApi by lazy {
        RetrofitInstance.getInstance().create(UserApi::class.java)
    }

    private val _state = MutableStateFlow(SettingsUiState())
    val state = _state.asStateFlow()

    // ✅ you call this from LaunchedEffect in SettingsScreen
    fun loadUser() {
        _state.value = _state.value.copy(
            userId   = UserSession.userId,
            name     = UserSession.userName.orEmpty(),
            email    = UserSession.userEmail.orEmpty(),
            password = "",
            message  = "Loaded"
        )
    }

    fun onUserIdChange(value: String) { _state.value = _state.value.copy(userId = value.toLongOrNull()) }
    fun onNameChange(v: String)       { _state.value = _state.value.copy(name = v) }
    fun onEmailChange(v: String)      { _state.value = _state.value.copy(email = v) }
    fun onPasswordChange(v: String)   { _state.value = _state.value.copy(password = v) }
    fun clearMessage()                { _state.value = _state.value.copy(message = null) }

    fun updateUser() {
        val id = _state.value.userId ?: run {
            _state.value = _state.value.copy(message = "Missing user ID")
            return
        }
        _state.value = _state.value.copy(loading = true, message = null)
        viewModelScope.launch {
            try {
                val body = UserUpdateRequest(
                    name = _state.value.name.ifBlank { null },
                    email = _state.value.email.ifBlank { null },
                    password_hash = _state.value.password.ifBlank { null }
                )
                val res = api.updateUser(id, body)
                val updated = res.body()
                if (res.isSuccessful && updated != null) {
                    UserSession.userId   = updated.id
                    UserSession.userName = updated.name
                    UserSession.userEmail= updated.email
                    _state.value = _state.value.copy(
                        loading = false,
                        password = "",
                        userId  = updated.id,
                        name    = updated.name.orEmpty(),
                        email   = updated.email.orEmpty(),
                        message = "Updated"
                    )
                } else {
                    _state.value = _state.value.copy(loading = false, message = "Update failed: ${res.code()}")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, message = "Error: ${e.message}")
            }
        }
    }

    fun deleteUser(onDeleted: () -> Unit) {
        val id = _state.value.userId ?: run {
            _state.value = _state.value.copy(message = "Missing user ID")
            return
        }
        _state.value = _state.value.copy(loading = true, message = null)
        viewModelScope.launch {
            try {
                val res = api.deleteUser(id)
                if (res.isSuccessful) {
                    UserSession.userId   = null
                    UserSession.userName = null
                    UserSession.userEmail= null
                    _state.value = _state.value.copy(loading = false, message = "Deleted")
                    onDeleted()
                } else {
                    _state.value = _state.value.copy(loading = false, message = "Delete failed: ${res.code()}")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, message = "Error: ${e.message}")
            }
        }
    }
}