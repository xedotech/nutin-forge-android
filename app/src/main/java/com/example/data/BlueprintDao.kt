package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlueprintDao {
    @Query("SELECT * FROM blueprints ORDER BY dateForged DESC")
    fun getAllBlueprints(): Flow<List<Blueprint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlueprint(blueprint: Blueprint): Long

    @Update
    suspend fun updateBlueprint(blueprint: Blueprint)

    @Query("DELETE FROM blueprints WHERE id = :id")
    suspend fun deleteBlueprintById(id: Long)
}
