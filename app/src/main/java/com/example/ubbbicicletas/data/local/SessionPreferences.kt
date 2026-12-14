package com.example.ubbbicicletas.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(loadUserId())
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private fun loadUserId(): Long? {
        val id = prefs.getLong(KEY_USER_ID, -1L)
        return if (id > 0L) id else null
    }

    fun setCurrentUserId(userId: Long?) {
        if (userId == null) {
            prefs.edit().remove(KEY_USER_ID).apply()
        } else {
            prefs.edit().putLong(KEY_USER_ID, userId).apply()
        }
        _currentUserId.value = userId
    }

    companion object {
        private const val PREFS_NAME = "bike_ubb_session_v2"
        private const val KEY_USER_ID = "current_user_id"
    }
}
