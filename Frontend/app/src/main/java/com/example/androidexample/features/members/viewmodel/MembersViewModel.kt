package com.example.androidexample.features.members.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.RetrofitInstance
import com.example.androidexample.features.members.ui.MemberUi
import com.example.androidexample.features.user.UserSession
import com.example.androidexample.features.user.api.UserApi
import com.example.androidexample.features.user.dto.UserDto
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class MembersUiState(
    val loading: Boolean = false,
    val members: List<MemberUi> = emptyList(),
    val error: String? = null
)

class MembersViewModel : ViewModel() {

    private val api: UserApi = RetrofitInstance.getInstance().create(UserApi::class.java)

    private val _state = MutableStateFlow(MembersUiState(loading = true))
    val state: StateFlow<MembersUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        val houseId = UserSession.houseId
        if (houseId == null) {
            _state.value = MembersUiState(
                loading = false,
                members = emptyList(),
                error = "No house selected."
            )
            return
        }

        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val allUsers: List<UserDto> = api.getUsers()  // suspend
                val inMyHouse = allUsers.filter { it.house?.id == houseId }

                val memberUis = inMyHouse.map { u ->
                    MemberUi(
                        id = u.id ?: -1L,
                        name = u.name ?: (u.email ?: "Unknown"),
                        roles = listOf((u.role ?: "MEMBER").uppercase())
                    )
                }.sortedBy { it.name.lowercase() }

                _state.value = MembersUiState(
                    loading = false,
                    members = memberUis,
                    error = null
                )
            } catch (t: Throwable) {
                _state.value = MembersUiState(
                    loading = false,
                    members = emptyList(),
                    error = t.message ?: "Failed to load members"
                )
            }
        }
    }
}