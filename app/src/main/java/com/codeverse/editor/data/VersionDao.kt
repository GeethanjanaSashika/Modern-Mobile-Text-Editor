// Member 3 Contribution: Version Control Data Access Object
package com.codeverse.editor.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VersionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: FileVersionEntity): Long

    @Query("SELECT * FROM file_versions WHERE fileUri = :fileUri ORDER BY versionNumber ASC")
    fun getVersionsForFile(fileUri: String): Flow<List<FileVersionEntity>>

    @Query("SELECT * FROM file_versions WHERE fileUri = :fileUri ORDER BY versionNumber ASC")
    suspend fun getVersionsListForFile(fileUri: String): List<FileVersionEntity>

    @Query("SELECT * FROM file_versions WHERE fileUri = :fileUri AND isBaseVersion = 1 LIMIT 1")
    suspend fun getBaseVersion(fileUri: String): FileVersionEntity?

    @Query("SELECT MAX(versionNumber) FROM file_versions WHERE fileUri = :fileUri")
    suspend fun getMaxVersionNumber(fileUri: String): Int?

    @Query("DELETE FROM file_versions WHERE fileUri = :fileUri")
    suspend fun deleteAllVersionsForFile(fileUri: String)
}
