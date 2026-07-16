package com.wanlearning.plus.core.common.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "token_prefs")

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_IS_LOGIN = booleanPreferencesKey("is_login")
    }

    /** 保存登录信息 */
    suspend fun saveLoginInfo(token: String, username: String, userId: Int) {
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USERNAME] = username
            prefs[KEY_USER_ID] = userId
            prefs[KEY_IS_LOGIN] = true
        }
    }

    /** 清除登录信息 */
    suspend fun clearLoginInfo() {
        context.tokenDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    /** 观察 Token */
    val tokenFlow: Flow<String?> = context.tokenDataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }

    /** 获取当前 Token（一次性） */
    suspend fun getToken(): String? {
        return context.tokenDataStore.data.first()[KEY_TOKEN]
    }

    /** 观察用户名 */
    val usernameFlow: Flow<String?> = context.tokenDataStore.data.map { prefs ->
        prefs[KEY_USERNAME]
    }

    /** 观察登录状态 */
    val isLoginFlow: Flow<Boolean> = context.tokenDataStore.data.map { prefs ->
        prefs[KEY_IS_LOGIN] == true
    }

    /** 获取登录状态（一次性） */
    suspend fun isLogin(): Boolean {
        return context.tokenDataStore.data.first()[KEY_IS_LOGIN] == true
    }
}
