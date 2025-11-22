// features/chat/viewmodel/ChannelListViewModel.kt
package com.example.androidexample.features.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.RetrofitProvider
import com.example.androidexample.features.chat.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.androidexample.features.user.api.UserApi
import com.example.androidexample.features.user.dto.UserDto

class ChannelListViewModel : ViewModel() {

    private val channelApi = RetrofitProvider.retrofit.create(ChannelApi::class.java)
    private val userApi = RetrofitProvider.retrofit.create(UserApi::class.java)

    private val _channels = MutableStateFlow<List<ChannelDto>>(emptyList())
    val channels: StateFlow<List<ChannelDto>> = _channels

    private val _users = MutableStateFlow<List<UserDto>>(emptyList())
    val users: StateFlow<List<UserDto>> = _users

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun load(force: Boolean = false) {
        viewModelScope.launch {
            if (force || _channels.value.isEmpty()) {
                runCatching { channelApi.getChannels() }
                    .onSuccess { _channels.value = it; _error.value = if (it.isEmpty()) "No channels yet." else null }
                    .onFailure { _channels.value = emptyList(); _error.value = it.message }
            }
            if (_users.value.isEmpty()) {
                runCatching { userApi.getUsers() }
                    .onSuccess { _users.value = it }
                    .onFailure { /* non-blocking */ }
            }
        }
    }

    fun createChannel(name: String, memberIds: List<Long>, onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                channelApi.createChannel(ChannelCreateRequest(name, memberIds)) // userId field on wire
            }
                .onSuccess { load(force = true); onDone() }
                .onFailure { _error.value = "Create failed: ${it.localizedMessage}" }
        }
    }
}