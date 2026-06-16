package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.scoring.CreatorScoreEngine
import com.example.ui.viewmodel.MainViewModel

private val IndigoGradient = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))
private val SlateCanvas = Color(0xFF0A0A0A)
private val CardSurface = Color(0xFF141414)
private val SecondarySurface = Color(0xFF1D1D1F)

@Composable
fun CreatorProfileScreen(viewModel: MainViewModel) {
    val profile by viewModel.activeProfile.collectAsState()
    val score by viewModel.activeScore.collectAsState()
    val snaps by viewModel.activeSnapshots.collectAsState()
    val contentList by viewModel.activeContent.collectAsState()
    val watchlistEntry by viewModel.activeWatchlistEntry.collectAsState()

    val aiLoading by viewModel.aiLoading.collectAsState()
    val aiViralPatterns by viewModel.aiViralPatterns.collectAsState()
    val aiBrandSafety by viewModel.aiBrandSafety.collectAsState()

    val chatLoading by viewModel.chatLoading.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()

    var activeTab by remember { mutableStateOf("OVERVIEW") } // OVERVIEW, INSIGHTS, CHAT, CONTENT
    var chatInput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize().background(SlateCanvas), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF6366F1))
        }
        return
    }

    val currentProfile = profile!!

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Back toolbar navigation + quick actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.currentScreen.value = "dashboard" }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Watchlist Toggle
                    IconButton(
                        onClick = { viewModel.toggleWatchlist(currentProfile.id) }
                    ) {
                        val isWatched = watchlistEntry != null
                        Icon(
                            imageVector = if (isWatched) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Watchlist",
                            tint = if (isWatched) Color(0xFF6366F1) else Color.White
                        )
                    }

                    // Shell command for report URL link copy (Viral share reports at /r/[handle])
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString("https://rank-ai.com/r/${currentProfile.handle}"))
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }

                    // Delete Profile entry
                    IconButton(onClick = { viewModel.deleteCreator(currentProfile.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }

        // Profile Avatar, Header card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = currentProfile.avatarUrl,
                    contentDescription = currentProfile.displayName,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            currentProfile.displayName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentProfile.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF6366F1), modifier = Modifier.size(18.dp))
                        }
                    }
                    Text("@${currentProfile.handle} | ${currentProfile.platform}", color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        currentProfile.bio,
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Numerical General Stats Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    Pair("FOLLOWERS", shortenCount(currentProfile.followerCount)),
                    Pair("ENGAGEMENT", "${currentProfile.engagementRate}%"),
                    Pair("POSTS", currentProfile.postCount.toString())
                ).forEach { (label, value) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // TAB MAPPING SELECTIONS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("OVERVIEW", "INSIGHTS", "CHAT", "CONTENT").forEach { tab ->
                    val active = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) Color(0xFF6366F1) else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tab,
                            color = if (active) Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // CONDITIONAL TAB CONTENT RENDERING
        when (activeTab) {
            "OVERVIEW" -> {
                // Large Overall Score Speedometer Canvas + Subscores
                if (score != null) {
                    val currentScore = score!!
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("OVERALL AI QUALITY SCORE", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                // Beautiful Circular Custom Canvas
                                Box(
                                    modifier = Modifier.size(160.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val animatedProgress by animateFloatAsState(
                                        targetValue = currentScore.overallScore / 100f,
                                        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
                                    )
                                    
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        // Background gray track
                                        drawArc(
                                            color = Color(0x14FFFFFF),
                                            startAngle = 135f,
                                            sweepAngle = 270f,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        // Gradient active track
                                        drawArc(
                                            brush = IndigoGradient,
                                            startAngle = 135f,
                                            sweepAngle = 270f * animatedProgress,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = currentScore.overallScore.toString(),
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "GRADE ${CreatorScoreEngine.getGrade(currentScore.overallScore)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF8B5CF6)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                // Simulated benchmarks brief
                                Text(
                                    "Better than 92% of lifestyle and entertainment micro-influencers.",
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Breakdown horizontal progress bars
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("SCORE BREAKDOWN INDEX", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                
                                val scoreItems = listOf(
                                    Triple("Engagement Score", currentScore.engagementScore, Color(0xFF10B981)),
                                    Triple("Authenticity Metric", currentScore.authenticityScore, Color(0xFF6366F1)),
                                    Triple("Growth Velocity", currentScore.growthScore, Color(0xFFF59E0B)),
                                    Triple("Brand Safety Index", currentScore.brandSafetyScore, Color(0xFF10B981)),
                                    Triple("Audience Legitimacy", currentScore.audienceQualityScore, Color(0xFFEF4444))
                                )

                                scoreItems.forEach { (label, value, color) ->
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(label, color = Color.LightGray, fontSize = 12.sp)
                                            Text("${value}/100", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        val percentage = value / 100f
                                        LinearProgressIndicator(
                                            progress = { percentage },
                                            color = color,
                                            trackColor = Color(0x14FFFFFF),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        "Flagged Fake Followers: ${String.format("%.2f", currentScore.fakeFollowerPercentage)}%",
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Historical metrics subscriber trend line (Custom Canvas drawing replacing Recharts!)
                    if (snaps.isNotEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text("90-DAY METRICS TRACKS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Follower growth and stability timeline", color = Color.Gray, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(24.dp))
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .padding(horizontal = 8.dp)
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val maxValFl = snaps.maxOf { it.followerCount }.toFloat()
                                            val minValFl = snaps.minOf { it.followerCount }.toFloat()
                                            val delta = if (maxValFl - minValFl == 0f) 1f else maxValFl - minValFl
                                            
                                            val points = snaps.mapIndexed { idx, snap ->
                                                val x = (idx.toFloat() / (snaps.size - 1)) * size.width
                                                val y = size.height - ((snap.followerCount.toFloat() - minValFl) / delta) * size.height
                                                Offset(x, y)
                                            }

                                            // Draw baseline guidelines
                                            drawLine(
                                                color = Color(0x14FFFFFF),
                                                start = Offset(0f, size.height / 2),
                                                end = Offset(size.width, size.height / 2),
                                                strokeWidth = 1.dp.toPx()
                                            )
                                            drawLine(
                                                color = Color(0x14FFFFFF),
                                                start = Offset(0f, size.height),
                                                end = Offset(size.width, size.height),
                                                strokeWidth = 1.dp.toPx()
                                            )

                                            // Draw metric line
                                            for (i in 0 until points.size - 1) {
                                                drawLine(
                                                    brush = IndigoGradient,
                                                    start = points[i],
                                                    end = points[i + 1],
                                                    strokeWidth = 3.dp.toPx(),
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("90 days ago", color = Color.Gray, fontSize = 10.sp)
                                        Text("Today", color = Color.Gray, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "INSIGHTS" -> {
                // Viral scanners and safety rating toggles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        
                        // Sponsorship Estimates Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardSurface, RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Estimated Deal Pricing", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF10B981)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                        Text("CONFIDENCE: HIGH", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = when {
                                        currentProfile.followerCount > 1000000 -> "$12,500 - $18,400"
                                        currentProfile.followerCount > 100000 -> "$1,800 - $3,200"
                                        else -> "$350 - $650"
                                    },
                                    color = Color(0xFF6366F1),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text("Suggested CPM ranges for 30s integration deals", color = Color.Gray, fontSize = 11.sp)
                            }
                        }

                        // Call Action buttons for Live Gemini analytics
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { viewModel.performViralPatternsScan() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("VIRAL SCAN", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.performBrandSafetyScan() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.HealthAndSafety, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SAFETY SCAN", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Loader
                        if (aiLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF6366F1))
                            }
                        }

                        // Render scanner outputs
                        if (aiViralPatterns != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardSurface, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Text("AI VIRAL CONTENT STRATEGIES", color = Color(0xFF8B5CF6), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(aiViralPatterns!!, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }

                        if (aiBrandSafety != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardSurface, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Text("AI BRAND SAFETY RESULTS", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(aiBrandSafety!!, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }

            "CHAT" -> {
                // Real live AI chat log interface
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("AI CREATOR ASSISTANT CHAT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // History boxes
                            Column(
                                modifier = Modifier
                                    .height(260.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                chatHistory.forEach { chatMsg ->
                                    val isUser = chatMsg.sender == "USER"
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(
                                                    topStart = 12.dp,
                                                    topEnd = 12.dp,
                                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                                ))
                                                .background(if (isUser) Color(0xFF6366F1) else SecondarySurface)
                                                .padding(12.dp)
                                                .widthIn(max = 240.dp)
                                        ) {
                                            Text(
                                                chatMsg.message,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                                if (chatLoading) {
                                    CircularProgressIndicator(color = Color(0xFF6366F1), modifier = Modifier.size(16.dp))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Input line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text("Ask about demographics or deals...") },
                                    modifier = Modifier.weight(1f),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = SecondarySurface,
                                        unfocusedContainerColor = SecondarySurface
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                IconButton(
                                    onClick = {
                                        if (chatInput.isNotBlank()) {
                                            viewModel.sendMessageToAssistant(chatInput)
                                            chatInput = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF6366F1))
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            "CONTENT" -> {
                // List of platform analyzed posts (ContentAnalysis)
                if (contentList.isEmpty()) {
                    item {
                        Text("No platform posts available.", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    items(contentList) { content ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardSurface, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SecondarySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (content.type == "VIDEO" || content.type == "REEL") Icons.Default.PlayArrow else Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Color.LightGray
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    content.caption.ifBlank { "Amazing video / reel update" },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Likes: ${shortenCount(content.likes)} | Comments: ${shortenCount(content.comments)} | Views: ${shortenCount(content.views)}",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                            if (content.isSponsored) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x33F59E0B))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("PAID", color = Color(0xFFF59E0B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

private fun shortenCount(count: Long): String {
    return when {
        count >= 1_000_000 -> "${String.format("%.1f", count / 1_000_000f)}M"
        count >= 1_000 -> "${String.format("%.1f", count / 1_000f)}K"
        else -> count.toString()
    }
}
