package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.scoring.CreatorScoreEngine
import com.example.ui.viewmodel.MainViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// Global premium colors
private val IndigoGradient = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))
private val SlateCanvas = Color(0xFF0A0A0A)
private val CardSurface = Color(0xFF141414)
private val SecondarySurface = Color(0xFF1D1D1F)

@Composable
fun OnboardingWizard(viewModel: MainViewModel) {
    val step by viewModel.onboardingStep.collectAsState()
    var workspaceInput by remember { mutableStateOf("Ritwik's Hub") }
    var selectedPlatform by remember { mutableStateOf("YOUTUBE") }
    var handleInput by remember { mutableStateOf("mrbeast") }

    val progress by animateFloatAsState(targetValue = step / 4f, animationSpec = spring())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header progress indicator
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "RANK AI CONFIGURATION",
                    color = Color(0xFF6366F1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(4.dp)
                        .clip(CircleShape),
                    color = Color(0xFF8B5CF6),
                    trackColor = Color(0x33FFFFFF)
                )
            }

            // Steps content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                when (step) {
                    1 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(
                                "Define Your Workspace",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Manage team analytics, schedule brand audits and track creator portfolios under a central hub.",
                                fontSize = 14.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            OutlinedTextField(
                                value = workspaceInput,
                                onValueChange = { workspaceInput = it },
                                label = { Text("Workspace Name") },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = CardSurface,
                                    unfocusedContainerColor = CardSurface
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    2 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(
                                "Analyze First Creator",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Begin the platform experience by pulling metric highlights for a handle.",
                                fontSize = 14.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            // Platform selector Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("YOUTUBE", "INSTAGRAM", "TIKTOK").forEach { platform ->
                                    val isSelected = selectedPlatform == platform
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) Color(0xFF6366F1) else CardSurface)
                                            .clickable { selectedPlatform = platform }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            platform,
                                            color = if (isSelected) Color.White else Color.Gray,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            OutlinedTextField(
                                value = handleInput,
                                onValueChange = { handleInput = it },
                                label = { Text("Creator Handle / Channel ID") },
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = CardSurface,
                                    unfocusedContainerColor = CardSurface
                                ),
                                shape = RoundedCornerShape(12.dp),
                                prefix = { Text("@ ") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    3 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(
                                "Advanced AI Mechanics",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Every profile we auditing automatically generates complete viral insights, pricing guidelines and safety ratings.",
                                fontSize = 14.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            listOf(
                                Triple(Icons.Default.Calculate, "Sponsorship Estimator", "Predict CPM bounds and pricing multipliers dynamically."),
                                Triple(Icons.Default.TrendingUp, "Viral Path Modeling", "Determine hook rates, caption lengths and structural metrics."),
                                Triple(Icons.Default.HealthAndSafety, "Brand Safety Scanner", "Flags scandals or competitor controversies instantly.")
                            ).forEach { (icon, title, desc) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(CardSurface, RoundedCornerShape(16.dp))
                                        .padding(16.dp)
                                ) {
                                    Icon(icon, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(desc, color = Color.LightGray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(
                                "Platform Ready",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Step in to analyze over 100K+ influencers and generate public scorecard links instantly.",
                                fontSize = 14.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(96.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    TextButton(onClick = { viewModel.onboardingStep.value -= 1 }) {
                        Text("BACK", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Button(
                    onClick = {
                        if (step == 1) {
                            viewModel.userWorkspaceName.value = workspaceInput
                            viewModel.onboardingStep.value = 2
                        } else if (step == 2) {
                            viewModel.runCreatorAnalysis(handleInput, selectedPlatform)
                            viewModel.onboardingStep.value = 3
                        } else if (step == 3) {
                            viewModel.onboardingStep.value = 4
                        } else {
                            viewModel.currentScreen.value = "dashboard"
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text(
                        text = if (step == 4) "LAUNCH WORKSPACE" else "CONTINUE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val profileList by viewModel.allCreators.collectAsState()
    val watchCreators by viewModel.watchedCreators.collectAsState()
    val activityList by viewModel.activityFeed.collectAsState()
    val analysesUsed by viewModel.workspaceAnalysesUsed.collectAsState()
    val searchVal by viewModel.searchQuery.collectAsState()
    val loadingAnalysis by viewModel.analysisLoading.collectAsState()
    val analysisError by viewModel.analysisError.collectAsState()

    var customHandle by remember { mutableStateOf("") }
    var customPlat by remember { mutableStateOf("YOUTUBE") }
    var notificationMenuOpen by remember { mutableStateOf(false) }
    val notifications by viewModel.notifications.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.userWorkspaceName.value.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color(0xFF6366F1),
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Creator Workspace",
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                }

                // Notification Bell
                Box {
                    IconButton(onClick = { notificationMenuOpen = !notificationMenuOpen }) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        if (notifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                    
                    if (notificationMenuOpen) {
                        DropdownMenu(
                            expanded = notificationMenuOpen,
                            onDismissRequest = { notificationMenuOpen = false },
                            modifier = Modifier.background(CardSurface)
                        ) {
                            if (notifications.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No alerts active", color = Color.Gray) },
                                    onClick = {}
                                )
                            }
                            notifications.forEach { notif ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(notif.title, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text(notif.description, color = Color.LightGray, fontSize = 11.sp)
                                        }
                                    },
                                    onClick = { notificationMenuOpen = false }
                                )
                            }
                            if (notifications.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Clear All", color = Color(0xFF6366F1)) },
                                    onClick = {
                                        viewModel.clearNotifications()
                                        notificationMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Tracker & Live Analyser Input Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0x14FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Live Audit Engine",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Pull creator platform details and build verified quality scores.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("YOUTUBE", "INSTAGRAM", "TIKTOK").forEach { plat ->
                            val active = customPlat == plat
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) Color(0xFF6366F1) else Color(0x14FFFFFF))
                                    .clickable { customPlat = plat }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    plat,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Color.Gray
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = customHandle,
                        onValueChange = { customHandle = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter creator handle, e.g. mrbeast") },
                        prefix = { Text("@ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = SecondarySurface,
                            unfocusedContainerColor = SecondarySurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (analysisError != null) {
                        Text(analysisError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Button(
                        onClick = {
                            if (customHandle.isNotBlank()) {
                                viewModel.runCreatorAnalysis(customHandle, customPlat)
                                customHandle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !loadingAnalysis
                    ) {
                        if (loadingAnalysis) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN AUDIT INTEGRATION", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Workspace limits gauge
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Workspace Limits (PRO Tier)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("$analysesUsed / 100 Analyses", color = Color.LightGray, fontSize = 12.sp)
                    }
                    val limitPercentage = analysesUsed / 100f
                    LinearProgressIndicator(
                        progress = { limitPercentage },
                        color = Color(0xFF6366F1),
                        trackColor = Color(0x14FFFFFF),
                        modifier = Modifier
                            .width(100.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Carousel Watchlisted Creators
        if (watchCreators.isNotEmpty()) {
            item {
                Column {
                    Text(
                        "WATCHED CREATORS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(watchCreators) { profile ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardSurface)
                                    .clickable { viewModel.loadCreatorDetails(profile.id) }
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = profile.avatarUrl,
                                    contentDescription = profile.displayName,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(profile.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("@${profile.handle}", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Primary Audited List
        item {
            Text(
                "PREVIOUS AUDITED PROFILES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
        }

        if (profileList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No verified analyses found", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Search for an influencer above to create your first report.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(profileList) { creator ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .clickable { viewModel.loadCreatorDetails(creator.id) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = creator.avatarUrl,
                        contentDescription = creator.displayName,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(creator.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                            if (creator.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(14.dp))
                            }
                        }
                        Text("@${creator.handle} | ${creator.platform}", color = Color.LightGray, fontSize = 12.sp)
                    }
                    
                    // Display general performance estimation
                    val gradeValue = CreatorScoreEngine.getGrade(creator.followerCount.toInt() % 25 + 75)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x336366F1))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            gradeValue,
                            color = Color(0xFF8B5CF6),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Workspace Activity Log Feed
        item {
            Text(
                "RECENT WORKSPACE ACTIVITIES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
        }

        items(activityList) { log ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "${log.actor} ${log.action} ",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    Text(
                        log.target,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Text("Just Now", color = Color.DarkGray, fontSize = 10.sp)
            }
        }

        // Just empty space at the bottom for scroll comfort
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
