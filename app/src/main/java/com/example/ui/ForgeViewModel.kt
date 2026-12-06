package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Blueprint
import com.example.data.BlueprintRepository
import com.example.service.ForgeState
import com.example.service.GeminiForgeService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ForgeViewModel(
    private val repository: BlueprintRepository,
    private val forgeService: GeminiForgeService
) : ViewModel() {

    // Tab Index: 0 = Forge, 1 = Blueprints, 2 = Sparks
    var currentTab by mutableStateOf(0)

    // Form inputs
    var inputConcept by mutableStateOf("")
    var selectedStack by mutableStateOf("Android/Compose")
    var forceMockMode by mutableStateOf(false)

    // Forge UI State
    private val _forgeState = MutableStateFlow<ForgeState>(ForgeState.Idle)
    val forgeState: StateFlow<ForgeState> = _forgeState.asStateFlow()

    private var activeForgeJob: Job? = null

    // Room database records
    val allBlueprints: StateFlow<List<Blueprint>> = repository.allBlueprints
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun forgeBlueprint() {
        val trimmedConcept = inputConcept.trim()
        if (trimmedConcept.isEmpty()) {
            _forgeState.value = ForgeState.Error("Please enter a concept first!")
            return
        }

        val stackSnapshot = selectedStack
        activeForgeJob?.cancel()
        activeForgeJob = viewModelScope.launch {
            _forgeState.value = ForgeState.Loading("Initializing Forge cycle...")
            forgeService.generateBlueprint(trimmedConcept, stackSnapshot, forceMockMode)
                .collect { state ->
                    _forgeState.value = state
                    if (state is ForgeState.Success) {
                        // Automatically save the forged blueprint to Room database
                        saveBlueprintToDatabase(trimmedConcept, stackSnapshot, state)
                    }
                }
        }
    }

    private suspend fun saveBlueprintToDatabase(
        concept: String,
        stack: String,
        state: ForgeState.Success
    ) {
        val blueprint = Blueprint(
            name = state.name,
            tagline = state.tagline,
            concept = concept,
            techStack = stack,
            stage1Text = state.stages.getOrNull(0) ?: "Define Core Entities",
            stage2Text = state.stages.getOrNull(1) ?: "Build UI Layouts",
            stage3Text = state.stages.getOrNull(2) ?: "Implement Background Sync",
            stage4Text = state.stages.getOrNull(3) ?: "Deploy and Monitor",
            architectureSchema = state.schema
        )
        repository.insert(blueprint)
    }

    fun toggleStage(blueprint: Blueprint, stageIndex: Int) {
        viewModelScope.launch {
            val updated = when (stageIndex) {
                1 -> blueprint.copy(stage1Completed = !blueprint.stage1Completed)
                2 -> blueprint.copy(stage2Completed = !blueprint.stage2Completed)
                3 -> blueprint.copy(stage3Completed = !blueprint.stage3Completed)
                4 -> blueprint.copy(stage4Completed = !blueprint.stage4Completed)
                else -> blueprint
            }
            repository.update(updated)
        }
    }

    fun deleteBlueprint(blueprint: Blueprint) {
        viewModelScope.launch {
            repository.deleteById(blueprint.id)
        }
    }

    fun remixSpark(concept: String, stack: String) {
        activeForgeJob?.cancel()
        inputConcept = concept
        selectedStack = stack
        currentTab = 0 // Switch to Forge Tab
        _forgeState.value = ForgeState.Idle
        // Auto-run the forge immediately for a fluid transition
        forgeBlueprint()
    }

    fun resetForgeState() {
        activeForgeJob?.cancel()
        _forgeState.value = ForgeState.Idle
    }

    class Factory(
        private val repository: BlueprintRepository,
        private val forgeService: GeminiForgeService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ForgeViewModel::class.java)) {
                return ForgeViewModel(repository, forgeService) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
