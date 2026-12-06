package com.example.data

import kotlinx.coroutines.flow.Flow

class BlueprintRepository(private val blueprintDao: BlueprintDao) {
    val allBlueprints: Flow<List<Blueprint>> = blueprintDao.getAllBlueprints()

    suspend fun insert(blueprint: Blueprint): Long {
        return blueprintDao.insertBlueprint(blueprint)
    }

    suspend fun update(blueprint: Blueprint) {
        blueprintDao.updateBlueprint(blueprint)
    }

    suspend fun deleteById(id: Long) {
        blueprintDao.deleteBlueprintById(id)
    }
}
