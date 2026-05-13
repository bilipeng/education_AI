package com.example.education_ai.data.repository

import com.example.education_ai.data.local.dao.UserDao
import com.example.education_ai.data.local.entity.UserEntity
import com.example.education_ai.data.remote.ApiClient
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val currentUser: Flow<UserEntity?> = userDao.getCurrentUser()

    suspend fun getCurrentUserSync(): UserEntity? = userDao.getCurrentUserSync()

    suspend fun register(username: String, password: String, nickname: String, grade: String): UserEntity {
        val response = ApiClient.register(username, password, nickname, grade)
        val user = response.user ?: throw Exception("注册响应缺少用户信息")

        val entity = UserEntity(
            id = user.id,
            username = user.username,
            nickname = user.nickname,
            grade = user.grade,
            avatarUrl = user.avatar_url,
            isVip = user.is_vip,
            token = response.access_token,
        )
        userDao.insert(entity)
        ApiClient.authToken = response.access_token
        return entity
    }

    suspend fun login(username: String, password: String): UserEntity {
        val response = ApiClient.login(username, password)
        val user = response.user ?: throw Exception("登录响应缺少用户信息")

        val entity = UserEntity(
            id = user.id,
            username = user.username,
            nickname = user.nickname,
            grade = user.grade,
            avatarUrl = user.avatar_url,
            isVip = user.is_vip,
            token = response.access_token,
        )
        userDao.insert(entity)
        ApiClient.authToken = response.access_token
        return entity
    }

    suspend fun logout() {
        userDao.clear()
        ApiClient.authToken = ""
    }

    suspend fun restoreSession(): Boolean {
        val user = userDao.getCurrentUserSync()
        if (user != null && user.token.isNotBlank()) {
            ApiClient.authToken = user.token
            return true
        }
        return false
    }
}
