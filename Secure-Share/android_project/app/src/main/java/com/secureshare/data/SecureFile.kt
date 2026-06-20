package com.secureshare.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "secure_files")
data class SecureFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "original_name") val originalName: String,
    @ColumnInfo(name = "local_path") val localPath: String,
    @ColumnInfo(name = "owner_uid") val ownerUid: String,
    @ColumnInfo(name = "upload_time") val uploadTime: Long,
    @ColumnInfo(name = "mime_type") val mimeType: String
)
