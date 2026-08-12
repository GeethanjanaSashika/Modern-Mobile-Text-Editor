// Member 3 Contribution: Delta Version Entity Model
package com.codeverse.editor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "file_versions")
data class FileVersionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fileUri: String,
    val versionNumber: Int,
    val versionName: String,
    val commitMessage: String,
    val timestamp: Long = System.currentTimeMillis(),
    val deltaPatch: String,
    val isBaseVersion: Boolean = false,
    val author: String = "Local User"
)
