package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HangoutDao {
    @Query("SELECT * FROM hangouts ORDER BY id ASC")
    fun getAllHangouts(): Flow<List<HangoutEntity>>

    @Query("SELECT * FROM hangouts WHERE id = :id")
    fun getHangoutById(id: Int): Flow<HangoutEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(hangouts: List<HangoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(hangout: HangoutEntity): Long

    @Update
    suspend fun update(hangout: HangoutEntity)

    @Delete
    suspend fun delete(hangout: HangoutEntity)
}
