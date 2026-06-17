package com.example.gymmembership.data.repository

import com.example.gymmembership.data.db.AppDatabase
import com.example.gymmembership.data.model.Member
import com.example.gymmembership.data.model.Session
import com.example.gymmembership.data.model.User
import com.example.gymmembership.data.model.UserRole
import kotlinx.coroutines.flow.Flow

class GymRepository(private val db: AppDatabase) {

    // Member
    fun getAllMembers(): Flow<List<Member>> = db.memberDao().getAllMembers()
    fun getMemberById(id: Int): Flow<Member?> = db.memberDao().getMemberById(id)
    suspend fun insertMember(member: Member): Long = db.memberDao().insertMember(member)
    suspend fun updateMember(member: Member) = db.memberDao().updateMember(member)
    suspend fun deleteMember(member: Member) = db.memberDao().deleteMember(member)

    // Session
    fun getSessionsByMember(memberId: Int): Flow<List<Session>> =
        db.sessionDao().getSessionsByMember(memberId)
    fun getSessionCount(memberId: Int): Flow<Int> =
        db.sessionDao().getSessionCount(memberId)
    suspend fun hasCheckedInToday(memberId: Int, date: String): Boolean =
        db.sessionDao().getSessionCountByDate(memberId, date) > 0
    suspend fun insertSession(session: Session) = db.sessionDao().insertSession(session)

    // User
    suspend fun login(username: String, password: String): User? =
        db.userDao().login(username, password)
    suspend fun insertUser(user: User) = db.userDao().insertUser(user)
    suspend fun updateUser(user: User) = db.userDao().updateUser(user)
    suspend fun getUserByUsername(username: String): User? =
        db.userDao().getUserByUsername(username)
    suspend fun getUserByMemberId(memberId: Int): User? =
        db.userDao().getUserByMemberId(memberId)

    suspend fun ensureAdminExists() {
        val existing = db.userDao().getUserByUsername("admin")
        if (existing == null) {
            db.userDao().insertUser(
                User(
                    username = "admin",
                    password = "admin123",
                    role = UserRole.ADMIN.name
                )
            )
        }
    }
}
