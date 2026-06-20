package com.secureshare.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SecureFileDao {
    @Query("SELECT * FROM secure_files WHERE owner_uid = :uid ORDER BY upload_time DESC")
    fun getFilesByUser(uid: String): Flow<List<SecureFile>>

    @Insert
    suspend fun insertFile(file: SecureFile)

    @Delete
    suspend fun deleteFile(file: SecureFile)
}
