package com.example.service

import com.example.BuildConfig
import com.example.api.Content
import com.example.api.ForgedBlueprintJson
import com.example.api.GeminiRequest
import com.example.api.GenerationConfig
import com.example.api.Part
import com.example.api.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

sealed interface ForgeState {
    object Idle : ForgeState
    data class Loading(val message: String) : ForgeState
    data class Success(
        val name: String,
        val tagline: String,
        val stages: List<String>,
        val schema: String,
        val isMock: Boolean = false
    ) : ForgeState
    data class Error(val errorMsg: String) : ForgeState
}

interface GeminiForgeService {
    fun generateBlueprint(concept: String, stack: String, forceMock: Boolean = false): Flow<ForgeState>
}

class GeminiForgeServiceImpl : GeminiForgeService {
    override fun generateBlueprint(concept: String, stack: String, forceMock: Boolean): Flow<ForgeState> = flow {
        val cleanConcept = concept.trim().take(1000)
        val cleanStack = stack.trim().take(64).ifEmpty { "Android/Compose" }
        if (cleanConcept.isEmpty()) {
            emit(ForgeState.Error("Please enter a concept first!"))
            return@flow
        }

        emit(ForgeState.Loading("Architecting layout..."))
        delay(1200)
        emit(ForgeState.Loading("Generating data models..."))
        delay(1200)
        emit(ForgeState.Loading("Mapping MVP scope..."))
        delay(1000)

        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        val isKeyPlaceholder = apiKey.isBlank() ||
            apiKey == "MY_GEMINI_API_KEY" ||
            apiKey.contains("PLACEHOLDER", ignoreCase = true)

        if (forceMock || isKeyPlaceholder) {
            val mockBlueprint = generateMockBlueprint(cleanConcept, cleanStack)
            emit(ForgeState.Success(
                name = mockBlueprint.name,
                tagline = mockBlueprint.tagline,
                stages = listOf(mockBlueprint.stage1, mockBlueprint.stage2, mockBlueprint.stage3, mockBlueprint.stage4),
                schema = mockBlueprint.schema,
                isMock = true
            ))
            return@flow
        }

        try {
            val systemInst = "You are an expert software architect. Given a project concept and a tech stack, generate a digital blueprint in JSON format. The JSON must contain exactly these keys: name (catchy project name), tagline (compelling tagline), stage1, stage2, stage3, stage4 (the 4 sequential development stages), schema (monospaced database/object schema). Return ONLY raw JSON without any markdown formatting wrappers, ticks, or code block markers. Do not wrap in ```json."
            val prompt = "Tech Stack Focus: $cleanStack. Project Concept: $cleanConcept."

            val request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                systemInstruction = Content(parts = listOf(Part(text = systemInst))),
                generationConfig = GenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.7f
                )
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw IllegalStateException("Empty response from Gemini")

            val cleanJson = cleanJsonString(jsonText)
            val adapter = RetrofitClient.jsonParser.adapter(ForgedBlueprintJson::class.java)
            val result = adapter.fromJson(cleanJson) ?: throw IllegalStateException("Failed to parse JSON")

            emit(ForgeState.Success(
                name = result.name,
                tagline = result.tagline,
                stages = listOf(result.stage1, result.stage2, result.stage3, result.stage4),
                schema = result.schema,
                isMock = false
            ))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Graceful fallback without exposing raw exception internals or credentials
            val fallbackReason = when (e) {
                is HttpException -> "Service HTTP ${e.code()}"
                is IOException -> "Network unavailable"
                else -> "Offline simulation"
            }
            val mockBlueprint = generateMockBlueprint(cleanConcept, cleanStack)
            emit(ForgeState.Success(
                name = mockBlueprint.name,
                tagline = "${mockBlueprint.tagline} ($fallbackReason fallback)",
                stages = listOf(mockBlueprint.stage1, mockBlueprint.stage2, mockBlueprint.stage3, mockBlueprint.stage4),
                schema = mockBlueprint.schema,
                isMock = true
            ))
        }
    }

    private fun cleanJsonString(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```")) {
            clean = clean.substringAfter("```")
            if (clean.startsWith("json", ignoreCase = true)) {
                clean = clean.substring(4)
            }
            clean = clean.substringBeforeLast("```")
        }
        return clean.trim()
    }

    private fun generateMockBlueprint(concept: String, stack: String): ForgedBlueprintJson {
        val lower = concept.lowercase(Locale.getDefault())
        
        val name: String
        val tagline: String
        val stage1: String
        val stage2: String
        val stage3: String
        val stage4: String
        val schema: String

        when {
            lower.contains("dog") || lower.contains("pet") || lower.contains("cat") || lower.contains("animal") -> {
                name = "PawsForge"
                tagline = "The complete digital companion blueprint for smart animal parenting"
                stage1 = "Design native offline-first Room tables for pet profiles, medical alerts, and logs."
                stage2 = "Implement standard MVVM controllers to coordinate feeding schedules and goal inputs."
                stage3 = "Incorporate real-time sensor trackers or maps to locate nearby veterinarians or parks."
                stage4 = "Deploy serverless backend APIs to dispatch push alerts for dehydration warning levels."
                schema = """
// Tech Stack: $stack
TABLE PetProfile (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    breed TEXT,
    birth_timestamp INTEGER
);

TABLE CareLog (
    id INTEGER PRIMARY KEY,
    pet_id INTEGER,
    log_type TEXT, // "FEEDING", "WATER", "MED"
    val_amount REAL,
    timestamp INTEGER
);
                """.trimIndent()
            }
            lower.contains("water") || lower.contains("drink") || lower.contains("hydrate") || lower.contains("liquid") -> {
                name = "HydroPulse"
                tagline = "Intelligent automated hydration tracking and smart group challenges"
                stage1 = "Model local core entities tracking daily target goals, intake ml logs, and reminders."
                stage2 = "Compose premium modern home dashboards featuring high-contrast interactive rings."
                stage3 = "Configure alarm receivers or work-managers to alert users during warm weather periods."
                stage4 = "Integrate social sync APIs enabling peers to share real-time hydration challenges."
                schema = """
// Tech Stack: $stack
TABLE HydrationGoal (
    id INTEGER PRIMARY KEY,
    daily_target_ml INTEGER,
    frequency_minutes INTEGER
);

TABLE WaterIntakeLog (
    id INTEGER PRIMARY KEY,
    amount_ml INTEGER,
    timestamp INTEGER NOT NULL
);
                """.trimIndent()
            }
            lower.contains("task") || lower.contains("todo") || lower.contains("manage") || lower.contains("project") -> {
                name = "ZenFlow"
                tagline = "An asymmetric aesthetic kanban engine to eliminate creator friction"
                stage1 = "Formulate relational local databases connecting tasks, labels, and deadlines."
                stage2 = "Build drag-and-drop or swipeable board column UI flows utilizing Compose anims."
                stage3 = "Develop background analytics models computing daily productivity velocity metrics."
                stage4 = "Integrate offline local conflict resolution logic syncing task trees globally."
                schema = """
// Tech Stack: $stack
TABLE TaskItem (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    notes TEXT,
    priority INTEGER,
    status TEXT, // "TODO", "DOING", "DONE"
    due_timestamp INTEGER
);

TABLE TaskTag (
    task_id INTEGER,
    tag_name TEXT
);
                """.trimIndent()
            }
            lower.contains("recipe") || lower.contains("food") || lower.contains("cook") || lower.contains("meal") -> {
                name = "ChefForge"
                tagline = "Generative meal blueprinting and local pantry inventory intelligence"
                stage1 = "Establish database collections tracking ingredients list, dietary tags, and calories."
                stage2 = "Create elegant card grids featuring smooth item swipe-actions for quick recipe searches."
                stage3 = "Integrate device cameras to process barcode inputs and scan shelf grocery items."
                stage4 = "Incorporate local AI models predicting weekly expiration warnings and recipe ideas."
                schema = """
// Tech Stack: $stack
TABLE PantryItem (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    quantity_grams REAL,
    expiry_timestamp INTEGER
);

TABLE Recipe (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    prep_time_mins INTEGER,
    instructions_markdown TEXT
);
                """.trimIndent()
            }
            lower.contains("fit") || lower.contains("run") || lower.contains("workout") || lower.contains("gym") || lower.contains("health") -> {
                name = "PulseForge"
                tagline = "The minimal offline telemetry and athletic planning suite"
                stage1 = "Set up database stores mapping workout sessions, exercise routines, and target reps."
                stage2 = "Construct custom Canvas diagrams plotting performance history and heart rate indexes."
                stage3 = "Subscribe to Android health telemetry APIs to capture physical step inputs."
                stage4 = "Add local audio prompt triggers pacing high-intensity interval training loops."
                schema = """
// Tech Stack: $stack
TABLE WorkoutSession (
    id INTEGER PRIMARY KEY,
    exercise_name TEXT NOT NULL,
    sets_count INTEGER,
    reps_count INTEGER,
    weight_kg REAL,
    timestamp INTEGER
);

TABLE TelemetryMarker (
    session_id INTEGER,
    avg_heart_rate INTEGER,
    duration_seconds INTEGER
);
                """.trimIndent()
            }
            else -> {
                // Default fallback based on concept hash or default creator theme
                val hash = (concept.hashCode() and 0x7fffffff) % 1000
                name = "ForgeProject_$hash"
                tagline = "An adaptive digital system crafted specifically for creator MVP needs"
                stage1 = "Define core domain entities and local state repositories using modern tech patterns."
                stage2 = "Construct responsive client interfaces displaying high-density custom dashboard widgets."
                stage3 = "Configure asynchronous task chains or local background listeners to parse state feeds."
                stage4 = "Compile full deployment pipelines mapping endpoints to secure API services."
                schema = """
// Tech Stack: $stack
TABLE CoreEntity (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    created_at INTEGER
);

TABLE AttributeField (
    entity_id INTEGER,
    key_name TEXT,
    val_string TEXT
);
                """.trimIndent()
            }
        }

        return ForgedBlueprintJson(
            name = name,
            tagline = tagline,
            stage1 = stage1,
            stage2 = stage2,
            stage3 = stage3,
            stage4 = stage4,
            schema = schema
        )
    }
}
