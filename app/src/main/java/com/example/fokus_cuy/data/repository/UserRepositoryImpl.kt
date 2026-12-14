package com.example.fokus_cuy.data.repository

import androidx.room.withTransaction
import com.example.fokus_cuy.data.local.AppDatabase
import com.example.fokus_cuy.data.local.mapper.toDomainModel
import com.example.fokus_cuy.data.local.mapper.toEntity
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.User
import com.example.fokus_cuy.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock

class UserRepositoryImpl(
    private val database: AppDatabase,
    private val clock: Clock = Clock.systemDefaultZone()
) : UserRepository {

    private val userDao = database.userDao()

    override fun observeCurrentUser(): Flow<User?> {
        return userDao.observeCurrentUser().map { it?.toDomainModel() }
    }

    override suspend fun upsertUser(user: User) {
        userDao.upsertUser(user.toEntity())
    }

    override suspend fun ensureLocalGuestUser(): User {
        val current = userDao.getCurrentUser()
        if (current != null) {
            return current.toDomainModel()
        }

        val now = clock.millis()
        val defaultGuest = createGuestUser(now)
        userDao.upsertUser(defaultGuest.toEntity())
        return defaultGuest
    }

    override suspend fun signInStudent(
        name: String,
        email: String?,
        campus: String?,
        provider: AuthProvider,
        avatarUrl: String?
    ): User {
        val cleanName = name.trim().ifBlank { "Mahasiswa Fokus" }.take(100)
        val cleanEmail = email?.trim()?.ifBlank { null }
        val cleanCampus = campus?.trim()?.ifBlank { null }
        return database.withTransaction {
            val baseNow = clock.millis()
            val prevLogin = userDao.getCurrentUser()?.lastLoginAt ?: 0L
            val loginTs = maxOf(baseNow, prevLogin + 1L)

            val accountId = buildAccountId(cleanEmail, cleanName)
            val existing = userDao.getUserById(accountId)?.toDomainModel()
            val user = if (existing != null) {
                existing.copy(
                    name = cleanName,
                    email = cleanEmail ?: existing.email,
                    campus = cleanCampus ?: existing.campus,
                    avatarUrl = avatarUrl ?: existing.avatarUrl,
                    authProvider = provider,
                    lastLoginAt = loginTs,
                    updatedAt = baseNow
                )
            } else {
                User(
                    id = accountId,
                    name = cleanName,
                    email = cleanEmail,
                    campus = cleanCampus,
                    avatarUrl = avatarUrl,
                    authProvider = provider,
                    targetDailyMinutes = 100,
                    soundFxEnabled = true,
                    lastLoginAt = loginTs,
                    createdAt = baseNow,
                    updatedAt = baseNow,
                    deletedAt = null
                )
            }

            userDao.upsertUser(user.toEntity())
            user
        }
    }

    override suspend fun switchToGuest(): User {
        return database.withTransaction {
            val baseNow = clock.millis()
            val prevLogin = userDao.getCurrentUser()?.lastLoginAt ?: 0L
            val loginTs = maxOf(baseNow, prevLogin + 1L)
            val existingGuest = userDao.getUserById(GUEST_USER_ID)?.toDomainModel()
            val guest = existingGuest?.copy(
                lastLoginAt = loginTs,
                updatedAt = baseNow
            ) ?: createGuestUser(baseNow).copy(lastLoginAt = loginTs)

            userDao.upsertUser(guest.toEntity())
            guest
        }
    }

    private fun buildAccountId(email: String?, name: String): String {
        val key = email?.lowercase()?.replace(Regex("[^a-z0-9@._-]"), "_")
            ?: name.lowercase().replace(Regex("[^a-z0-9]"), "_").take(32)
        val candidate = "user_${key.ifBlank { "student" }}"
        return if (candidate == GUEST_USER_ID) "${candidate}_account" else candidate
    }

    private fun createGuestUser(now: Long): User = User(
        id = GUEST_USER_ID,
        name = "Sobat Fokus",
        email = null,
        campus = null,
        avatarUrl = null,
        authProvider = AuthProvider.GUEST,
        targetDailyMinutes = 100,
        soundFxEnabled = true,
        lastLoginAt = now,
        createdAt = now,
        updatedAt = now,
        deletedAt = null
    )

    companion object {
        const val GUEST_USER_ID = "user_guest_local"
    }
}
