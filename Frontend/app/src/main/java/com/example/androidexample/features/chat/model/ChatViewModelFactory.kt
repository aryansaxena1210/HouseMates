package com.example.androidexample.features.chat.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.androidexample.features.chat.viewmodel.ChatViewModel

class ChatViewModelFactory(private val userId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
