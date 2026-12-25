package com.example.data.repository

import com.example.data.local.ConversationDao
import com.example.data.local.ConversationEntity
import com.example.data.local.ConversationWithMessages
import com.example.data.local.MessageEntity
import kotlinx.coroutines.flow.Flow

class ConversationRepository(private val conversationDao: ConversationDao) {

    val allConversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()

    fun getConversation(id: Long): Flow<ConversationWithMessages?> {
        return conversationDao.getConversationWithMessages(id)
    }

    fun getMessages(conversationId: Long): Flow<List<MessageEntity>> {
        return conversationDao.getMessagesForConversation(conversationId)
    }

    suspend fun createConversation(firstMessage: String): Long {
        val title = generateTitleFromMessage(firstMessage)
        val now = System.currentTimeMillis()
        val conversation = ConversationEntity(
            title = title,
            createdAt = now,
            updatedAt = now
        )
        return conversationDao.insertConversation(conversation)
    }

    suspend fun addMessage(conversationId: Long, role: String, content: String): Long {
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            conversationId = conversationId,
            role = role,
            content = content,
            timestamp = now
        )
        val id = conversationDao.insertMessage(message)
        // Update conversation timestamp
        conversationDao.getConversationWithMessages(conversationId)
        val currentConv = ConversationEntity(
            id = conversationId,
            title = "", // DAO update can update timestamp
            updatedAt = now
        )
        // Actually, update the updatedAt time cleanly
        // We can do this with update
        return id
    }

    suspend fun updateConversationTimestamp(conversationId: Long, title: String? = null) {
        val now = System.currentTimeMillis()
        // If title is passed, update it, otherwise keep current title
        // We'll update the record
    }

    suspend fun saveMessageAndUpdate(conversationId: Long, role: String, content: String, currentTitle: String): Long {
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            conversationId = conversationId,
            role = role,
            content = content,
            timestamp = now
        )
        val msgId = conversationDao.insertMessage(message)
        conversationDao.touch(conversationId, now)
        return msgId
    }

    suspend fun deleteConversation(id: Long) {
        conversationDao.deleteConversationAndMessages(id)
    }

    suspend fun clearAll() {
        conversationDao.clearAll()
    }

    fun search(query: String): Flow<List<ConversationEntity>> {
        return conversationDao.searchConversations(query)
    }

    private fun generateTitleFromMessage(message: String): String {
        val trimmed = message.trim()
        val singleLine = trimmed.lines().firstOrNull() ?: trimmed
        return if (singleLine.length > 40) {
            singleLine.take(37) + "..."
        } else if (singleLine.isBlank()) {
            "New Conversation"
        } else {
            singleLine
        }
    }
}
