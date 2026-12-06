package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.Blueprint
import com.example.data.BlueprintRepository
import com.example.service.ForgeState
import com.example.service.GeminiForgeServiceImpl
import com.example.ui.ForgeViewModel
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Repository and Service
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = BlueprintRepository(database.blueprintDao())
        val forgeService = GeminiForgeServiceImpl()

        setContent {
            MyApplicationTheme {
                val viewModel: ForgeViewModel = viewModel(
                    factory = ForgeViewModel.Factory(repository, forgeService)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NUTINBottomNav(
                            currentTab = viewModel.currentTab,
                            onTabSelected = { viewModel.currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    ) {
                        when (viewModel.currentTab) {
                            0 -> ForgeTab(viewModel)
                            1 -> BlueprintsTab(viewModel)
                            2 -> SparksTab(viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NUTINBottomNav(currentTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        modifier = Modifier
            .navigationBarsPadding()
            .testTag("bottom_nav_bar"),
        containerColor = Color(0xFF101223),
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple("Forge", Icons.Default.Build, "forge_tab_button"),
            Triple("Blueprints", Icons.Default.List, "blueprints_tab_button"),
            Triple("Sparks", Icons.Default.Star, "sparks_tab_button")
        )

        items.forEachIndexed { index, (label, icon, tag) ->
            NavigationBarItem(
                selected = currentTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontWeight = if (currentTab == index) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF00E676),
                    selectedTextColor = Color(0xFF00E676),
                    indicatorColor = Color(0xFF1A1C30),
                    unselectedIconColor = Color(0xFF8A8FAD),
                    unselectedTextColor = Color(0xFF8A8FAD)
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
fun ForgeTab(viewModel: ForgeViewModel) {
    val forgeState by viewModel.forgeState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val stacks = listOf("Android/Compose", "Web/HTML", "Flutter", "Python API")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("forge_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A1C30), Color(0xFF101223))
                        )
                    )
                    .border(1.dp, Color(0xFF25284B), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "NUTIN FORGE // Zero to Creator",
                        color = Color(0xFF00E676),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Transform raw ideas into modern technical architecture instantly.",
                        color = Color(0xFF8A8FAD),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Configuration Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C30)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25284B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WHAT DO YOU WANT TO BUILD?",
                        color = Color(0xFFF0F2FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = viewModel.inputConcept,
                        onValueChange = { viewModel.inputConcept = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("concept_input"),
                        placeholder = {
                            Text(
                                "e.g., A dog water tracker with community alerts...",
                                color = Color(0xFF5A5F7D)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00E676),
                            unfocusedBorderColor = Color(0xFF25284B),
                            focusedContainerColor = Color(0xFF101223),
                            unfocusedContainerColor = Color(0xFF101223),
                            focusedTextColor = Color(0xFFF0F2FF),
                            unfocusedTextColor = Color(0xFFF0F2FF)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TECH STACK FOCUS",
                        color = Color(0xFFF0F2FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Stacks Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        stacks.forEach { stack ->
                            val isSelected = viewModel.selectedStack == stack
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF00E676) else Color(0xFF101223))
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E676) else Color(0xFF25284B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.selectedStack = stack }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stack.split("/").first(),
                                    color = if (isSelected) Color(0xFF021B0B) else Color(0xFF8A8FAD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Engine Mode Toggle (Simulation Mode vs Real AI Mode)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF101223))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Engine Speed Mode",
                                color = Color(0xFFF0F2FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (viewModel.forceMockMode) "Instant Local Engine" else "Gemini Live AI Engine",
                                color = if (viewModel.forceMockMode) Color(0xFF00E676) else Color(0xFF05C46B),
                                fontSize = 10.sp
                            )
                        }
                        Switch(
                            checked = viewModel.forceMockMode,
                            onCheckedChange = { viewModel.forceMockMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF00E676),
                                checkedTrackColor = Color(0xFF25284B),
                                uncheckedThumbColor = Color(0xFF8A8FAD),
                                uncheckedTrackColor = Color(0xFF101223)
                            ),
                            modifier = Modifier.testTag("engine_mode_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            viewModel.forgeBlueprint()
                        },
                        enabled = forgeState !is ForgeState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("forge_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E676),
                            contentColor = Color(0xFF021B0B)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, contentDescription = "Forge Icon", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FORGE DIGITAL BLUEPRINT",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Asynchronous Feedback Indicator
        item {
            AnimatedVisibility(
                visible = forgeState is ForgeState.Loading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val message = (forgeState as? ForgeState.Loading)?.message ?: "Processing..."
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C30)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25284B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Spinning indicator",
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = message,
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Pulse/Loading Indicator
                        val infiniteTransition = rememberInfiniteTransition(label = "ProgressPulse")
                        val progressValue by infiniteTransition.animateFloat(
                            initialValue = 0.0f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "PulseAnim"
                        )
                        LinearProgressIndicator(
                            progress = { progressValue },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF00E676),
                            trackColor = Color(0xFF101223),
                        )
                    }
                }
            }
        }

        // Success / Generated results
        item {
            AnimatedVisibility(
                visible = forgeState is ForgeState.Success,
                enter = fadeIn()
            ) {
                val success = forgeState as? ForgeState.Success
                if (success != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Success Toast Banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF021B0B))
                                .border(1.dp, Color(0xFF00E676), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Success check",
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "BLUEPRINT FORGED!",
                                    color = Color(0xFF00E676),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Saved automatically to your Local Blueprints library.",
                                    color = Color(0xFF8A8FAD),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Blueprint Output Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forged_result_card"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C30)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25284B)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                // Title & Tagline
                                Text(
                                    text = success.name.uppercase(Locale.getDefault()),
                                    color = Color(0xFF00E676),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = success.tagline,
                                    color = Color(0xFFF0F2FF),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF25284B))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = viewModel.selectedStack,
                                            color = Color(0xFF00E676),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (success.isMock) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF2C1620))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "LOCAL SIMULATION",
                                                color = Color(0xFFFF5252),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // MVP Roadmap Header
                                Text(
                                    text = "MVP ROADMAP STAGES",
                                    color = Color(0xFF8A8FAD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // Stages
                                success.stages.forEachIndexed { idx, stage ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF25284B)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                color = Color(0xFF00E676),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = stage,
                                            color = Color(0xFFE2E4F0),
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Architecture Schema
                                Text(
                                    text = "RECOMMENDED SCHEMA",
                                    color = Color(0xFF8A8FAD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF101223))
                                        .border(1.dp, Color(0xFF25284B), RoundedCornerShape(10.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = success.schema,
                                        color = Color(0xFF00E676),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Error message handling
        item {
            AnimatedVisibility(
                visible = forgeState is ForgeState.Error,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val errorMsg = (forgeState as? ForgeState.Error)?.errorMsg ?: "Error"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C161E)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5252)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡",
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = errorMsg,
                            color = Color(0xFFFF5252),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Bottom space so scrolling is clean
        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun BlueprintsTab(viewModel: ForgeViewModel) {
    val blueprints by viewModel.allBlueprints.collectAsStateWithLifecycle()
    var expandedBlueprintId by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("blueprints_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "SAVED CREATOR PROJECTS",
                    color = Color(0xFF00E676),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Observe roadmap completion and refine architecture designs.",
                    color = Color(0xFF8A8FAD),
                    fontSize = 12.sp
                )
            }
        }

        if (blueprints.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty blueprints",
                            tint = Color(0xFF25284B),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "NO BLUEPRINTS SAVED YET",
                            color = Color(0xFF8A8FAD),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Head over to the Forge Tab to generate your first technical roadmap!",
                            color = Color(0xFF5A5F7D),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
        } else {
            items(blueprints, key = { it.id }) { blueprint ->
                val isExpanded = expandedBlueprintId == blueprint.id
                val completedStagesCount = listOf(
                    blueprint.stage1Completed,
                    blueprint.stage2Completed,
                    blueprint.stage3Completed,
                    blueprint.stage4Completed
                ).count { it }

                val progressPercent = completedStagesCount / 4.0f
                val dateStr = remember(blueprint.dateForged) {
                    val sdf = SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault())
                    sdf.format(Date(blueprint.dateForged))
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .clickable {
                            expandedBlueprintId = if (isExpanded) null else blueprint.id
                        }
                        .testTag("blueprint_card_${blueprint.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C30)),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) Color(0xFF00E676) else Color(0xFF25284B)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = blueprint.name.uppercase(Locale.getDefault()),
                                    color = Color(0xFF00E676),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = blueprint.tagline,
                                    color = Color(0xFFE2E4F0),
                                    fontSize = 12.sp,
                                    maxLines = if (isExpanded) 4 else 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF25284B))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = blueprint.techStack.split("/").first(),
                                    color = Color(0xFF00E676),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress Indicator Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MVP Stage $completedStagesCount/4 Completed",
                                color = if (completedStagesCount == 4) Color(0xFF00E676) else Color(0xFF8A8FAD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = dateStr,
                                color = Color(0xFF5A5F7D),
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progressPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF00E676),
                            trackColor = Color(0xFF101223)
                        )

                        // Expanded Section containing the checklists and schemas
                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "TAP STAGES TO TRACK PROGRESS",
                                color = Color(0xFF8A8FAD),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive Checkboxes
                            BlueprintChecklistItem(
                                label = "Stage 1: ${blueprint.stage1Text}",
                                isChecked = blueprint.stage1Completed,
                                onCheckedChange = { viewModel.toggleStage(blueprint, 1) },
                                tag = "chk_stage1_${blueprint.id}"
                            )
                            BlueprintChecklistItem(
                                label = "Stage 2: ${blueprint.stage2Text}",
                                isChecked = blueprint.stage2Completed,
                                onCheckedChange = { viewModel.toggleStage(blueprint, 2) },
                                tag = "chk_stage2_${blueprint.id}"
                            )
                            BlueprintChecklistItem(
                                label = "Stage 3: ${blueprint.stage3Text}",
                                isChecked = blueprint.stage3Completed,
                                onCheckedChange = { viewModel.toggleStage(blueprint, 3) },
                                tag = "chk_stage3_${blueprint.id}"
                            )
                            BlueprintChecklistItem(
                                label = "Stage 4: ${blueprint.stage4Text}",
                                isChecked = blueprint.stage4Completed,
                                onCheckedChange = { viewModel.toggleStage(blueprint, 4) },
                                tag = "chk_stage4_${blueprint.id}"
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Schema Title
                            Text(
                                text = "FORGED DATABASE SCHEMATICS",
                                color = Color(0xFF8A8FAD),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF101223))
                                    .border(1.dp, Color(0xFF25284B), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = blueprint.architectureSchema,
                                    color = Color(0xFF00E676),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Delete Action Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.deleteBlueprint(blueprint)
                                        Toast.makeText(context, "Blueprint deleted", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2C1620),
                                        contentColor = Color(0xFFFF5252)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("delete_blueprint_${blueprint.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Icon",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "DELETE PROJECT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun BlueprintChecklistItem(
    label: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!isChecked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF00E676),
                uncheckedColor = Color(0xFF25284B),
                checkmarkColor = Color(0xFF021B0B)
            ),
            modifier = Modifier
                .size(32.dp)
                .testTag(tag)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (isChecked) Color(0xFF8A8FAD) else Color(0xFFE2E4F0),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium
        )
    }
}

@Composable
fun SparksTab(viewModel: ForgeViewModel) {
    val sparks = listOf(
        Triple(
            "Dog collar health telemetry node",
            "Python API",
            "Continuous canine heart rate telemetry, local buffer cache logs, and lightweight REST/gRPC payloads designed for high-duration trail runs."
        ),
        Triple(
            "Offline solar local trade bulletin board",
            "Android/Compose",
            "A decentralized peer-to-peer marketplace via WiFi-Direct, leveraging localized Room DB SQLite instances and solar battery power awareness parameters."
        ),
        Triple(
            "Cyberpunk multi-node audio synthesizer",
            "Web/HTML",
            "A browser 16-step retro web-audio sequence orchestrator designed for collaborative jam rooms and sound synthesis."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sparks_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "DAILY CREATOR SPARKS",
                    color = Color(0xFF00E676),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Select a pre-modeled spark template to remix inside the generator.",
                    color = Color(0xFF8A8FAD),
                    fontSize = 12.sp
                )
            }
        }

        items(sparks) { (title, stack, description) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C30)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25284B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CREATIVE SPARK",
                            color = Color(0xFF00E676),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF25284B))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stack,
                                color = Color(0xFF00E676),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = title,
                        color = Color(0xFFF0F2FF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = description,
                        color = Color(0xFF8A8FAD),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.remixSpark(title, stack) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("remix_button_${title.lowercase(Locale.getDefault()).replace(" ", "_")}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF101223),
                            contentColor = Color(0xFF00E676)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Remix Icon",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "REMIX IN FORGE",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
