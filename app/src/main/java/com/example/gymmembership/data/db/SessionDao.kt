package com.example.gymmembership.data.db

import androidx.room.*
import com.example.gymmembership.data.model.Session
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE memberId = :memberId ORDER BY id DESC")
    fun getSessionsByMember(memberId: Int): Flow<List<Session>>

    @Query("SELECT COUNT(*) FROM sessions WHERE memberId = :memberId")
    fun getSessionCount(memberId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM sessions WHERE memberId = :memberId AND checkInDate = :date")
    suspend fun getSessionCountByDate(memberId: Int, date: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: Session)
}
