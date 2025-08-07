package com.f19.chat.conversation.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinnedConversationManager @Inject constructor(
    private val context: Context
) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PINNED_CONVERSATIONS_PREFS, 
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    companion object {
        private const val PINNED_CONVERSATIONS_PREFS = "pinned_conversations_prefs"
        private const val PINNED_THREAD_IDS_KEY = "pinned_thread_ids"
    }

    /**
     * Lấy danh sách threadId đã ghim
     */
    fun getPinnedThreadIds(): Set<Long> {
        val json = sharedPreferences.getString(PINNED_THREAD_IDS_KEY, "[]")
        val type = object : TypeToken<Set<Long>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    /**
     * Thêm threadId vào danh sách ghim
     */
    fun pinConversation(threadId: Long) {
        val pinnedIds = getPinnedThreadIds().toMutableSet()
        pinnedIds.add(threadId)
        savePinnedThreadIds(pinnedIds)
    }

    /**
     * Xóa threadId khỏi danh sách ghim
     */
    fun unpinConversation(threadId: Long) {
        val pinnedIds = getPinnedThreadIds().toMutableSet()
        pinnedIds.remove(threadId)
        savePinnedThreadIds(pinnedIds)
    }

    /**
     * Ghim nhiều cuộc trò chuyện
     */
    fun pinConversations(threadIds: List<Long>) {
        val pinnedIds = getPinnedThreadIds().toMutableSet()
        pinnedIds.addAll(threadIds)
        savePinnedThreadIds(pinnedIds)
    }

    /**
     * Bỏ ghim nhiều cuộc trò chuyện
     */
    fun unpinConversations(threadIds: List<Long>) {
        val pinnedIds = getPinnedThreadIds().toMutableSet()
        pinnedIds.removeAll(threadIds.toSet())
        savePinnedThreadIds(pinnedIds)
    }

    /**
     * Kiểm tra cuộc trò chuyện có được ghim không
     */
    fun isPinned(threadId: Long): Boolean {
        return getPinnedThreadIds().contains(threadId)
    }

    /**
     * Lưu danh sách threadId đã ghim
     */
    private fun savePinnedThreadIds(threadIds: Set<Long>) {
        val json = gson.toJson(threadIds)
        sharedPreferences.edit().putString(PINNED_THREAD_IDS_KEY, json).apply()
    }

    /**
     * Xóa tất cả cuộc trò chuyện đã ghim
     */
    fun clearAllPinnedConversations() {
        sharedPreferences.edit().remove(PINNED_THREAD_IDS_KEY).apply()
    }
} 