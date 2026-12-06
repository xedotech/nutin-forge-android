package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blueprints")
data class Blueprint(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val tagline: String,
    val concept: String,
    val techStack: String,
    val dateForged: Long = System.currentTimeMillis(),
    val stage1Text: String,
    val stage1Completed: Boolean = false,
    val stage2Text: String,
    val stage2Completed: Boolean = false,
    val stage3Text: String,
    val stage3Completed: Boolean = false,
    val stage4Text: String,
    val stage4Completed: Boolean = false,
    val architectureSchema: String
)
