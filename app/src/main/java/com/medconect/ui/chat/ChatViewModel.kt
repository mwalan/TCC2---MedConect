package com.medconect.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medconect.data.model.Message
import com.medconect.data.repository.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            repository.getMessages(chatId).collect {
                _messages.value = it
            }
        }
    }

    fun markMessagesAsRead(chatId: String, currentUserId: String) {
        viewModelScope.launch {
            repository.markMessagesAsRead(chatId, currentUserId)
        }
    }

    fun sendMessage(chatId: String, text: String, senderId: String, senderType: String, recipientId: String) {
        val message = Message(
            senderId = senderId,
            recipientId = recipientId,
            senderType = senderType,
            text = text,
            timestamp = System.currentTimeMillis(),
            read = false
        )
        viewModelScope.launch {
            repository.sendMessage(chatId, message)
        }
    }
}
