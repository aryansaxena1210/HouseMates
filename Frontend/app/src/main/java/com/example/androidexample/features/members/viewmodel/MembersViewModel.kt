package com.example.androidexample.features.members.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.RetrofitInstance
import com.example.androidexample.features.house.api.HouseApi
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

    private val houseApi: HouseApi = RetrofitInstance.getInstance().create(HouseApi::class.java)

    private val _state = MutableStateFlow(MembersUiState(loading = true))
    val state: StateFlow<MembersUiState> = _state

    init { refresh() }
    fun refresh() {
        val houseId = UserSession.houseId
        if (houseId == null) {
            _state.value = MembersUiState(loading = false, error = "No house selected.")
            return
        }

        _state.value = MembersUiState(loading = true)
        viewModelScope.launch {
            try {
                val resp = houseApi.getById(houseId)
                if (!resp.isSuccessful || resp.body() == null) {
                    _state.value = MembersUiState(
                        loading = false,
                        error = "Failed to load house (${resp.code()})"
                    )
                    return@launch
                }

                val house = resp.body()!!
                val members = (house.users ?: emptyList())
                    .map { u ->
                        val backendRole = (u.role ?: "MEMBER").uppercase()
                        val uiRole = when (backendRole) {
                            "PRESIDENT" -> "PRESIDENT"
                            "MANAGER"   -> "ADMIN"   // MANAGER in DB → ADMIN in UI
                            else        -> "MEMBER"
                        }

                        MemberUi(
                            id   = u.id ?: -1L,
                            name = u.name ?: (u.email ?: "Unknown"),
                            roles = listOf(uiRole),
                            email = u.email
                        )
                    }
                    .sortedBy { it.name.lowercase() }

                _state.value = MembersUiState(loading = false, members = members)
            } catch (t: Throwable) {
                _state.value = MembersUiState(loading = false, error = t.message ?: "Error")
            }
        }
    }
}