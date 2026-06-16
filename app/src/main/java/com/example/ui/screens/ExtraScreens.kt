package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private val IndigoGradient = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))
private val SlateCanvas = Color(0xFF0A0A0A)
private val CardSurface = Color(0xFF141414)
private val SecondarySurface = Color(0xFF1D1D1F)

@Composable
fun SponsorshipCalculatorScreen(viewModel: MainViewModel) {
    val platform by viewModel.calcPlatform.collectAsState()
    val type by viewModel.calcPostType.collectAsState()
    val niche by viewModel.calcNiche.collectAsState()
    val followers by viewModel.calcFollowers.collectAsState()
    val engagement by viewModel.calcEngagement.collectAsState()
    val goal by viewModel.calcCampaignGoal.collectAsState()

    val loading by viewModel.calcLoading.collectAsState()
    val result by viewModel.calcResult.collectAsState()
    val moshi = remember { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                Text(
                    text = "DEAL ESTIMATES",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color(0xFF6366F1),
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Sponsorship Calculator",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }
        }

        // Calculator Forms
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0x14FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Campaign Baseline Inputs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    // Platform input
                    Column {
                        Text("Platform Preference", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("YOUTUBE", "INSTAGRAM", "TIKTOK").forEach { plat ->
                                val active = platform == plat
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF6366F1) else SecondarySurface)
                                        .clickable { viewModel.calcPlatform.value = plat }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(plat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray)
                                }
                            }
                        }
                    }

                    // Post types
                    Column {
                        Text("Post integration Type", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("VIDEO", "REEL", "IMAGE", "STORY").forEach { pt ->
                                val active = type == pt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF6366F1) else SecondarySurface)
                                        .clickable { viewModel.calcPostType.value = pt }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(pt, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray)
                                }
                            }
                        }
                    }

                    // Niche dropdown / select
                    Column {
                        Text("Category Niche", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Tech", "Fitness", "Food", "Travel").forEach { n ->
                                val active = niche == n
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF6366F1) else SecondarySurface)
                                        .clickable { viewModel.calcNiche.value = n }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(n, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray)
                                }
                            }
                        }
                    }

                    // Followers
                    OutlinedTextField(
                        value = followers,
                        onValueChange = { viewModel.calcFollowers.value = it },
                        label = { Text("Followers count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = SecondarySurface,
                            unfocusedContainerColor = SecondarySurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Engagement
                    OutlinedTextField(
                        value = engagement,
                        onValueChange = { viewModel.calcEngagement.value = it },
                        label = { Text("Engagement Rate (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = SecondarySurface,
                            unfocusedContainerColor = SecondarySurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Target campaign goals
                    Column {
                        Text("Campaign Target Goal", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Brand Awareness", "Direct Conversions").forEach { g ->
                                val active = goal == g
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF6366F1) else SecondarySurface)
                                        .clickable { viewModel.calcCampaignGoal.value = g }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(g, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.calculateSponsorshipPricing() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("COMPUTE DEAL MULTIPLIERS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Output Result card
        if (result != null) {
            val rVal = result!!
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0x3310B981)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("AI PREDICTION SUITE", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ESTIMATED VALUE RANGE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF10B981)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                Text("CONFIDENCE: HIGH", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "$${shortenDouble(rVal.estimatedMinUSD)} - $${shortenDouble(rVal.estimatedMaxUSD)} USD",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("AI PRICING RATIONALE", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            rVal.aiRationale,
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        Text("KEY MULTIPLIER FACTORS", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Try to parse factors list
                        val factorsList = try {
                            val adapter = moshi.adapter(List::class.java)
                            adapter.fromJson(rVal.factorsJson) as? List<String> ?: emptyList()
                        } catch (e: Exception) {
                            emptyList()
                        }

                        factorsList.forEach { f ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("•", color = Color(0xFF6366F1), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(end = 8.dp))
                                Text(f, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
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

@Composable
fun WatchlistScreen(viewModel: MainViewModel) {
    val watchList by viewModel.watchedCreators.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                Text(
                    text = "ACTIVE PORTFOLIO",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color(0xFF6366F1),
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Your Watchlist Workspace",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }
        }

        if (watchList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp)
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Watchlist empty", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Tag bookmarks on creator profiles to monitor alerts.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(watchList) { profile ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .clickable { viewModel.loadCreatorDetails(profile.id) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = profile.displayName,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("@${profile.handle} | ${profile.platform}", color = Color.Gray, fontSize = 12.sp)
                    }
                    IconButton(onClick = { viewModel.toggleWatchlist(profile.id) }) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = Color(0xFF6366F1))
                    }
                }
            }

            // Real-time alerts log center
            item {
                Text(
                    "LOGGED CAMPAIGN ALERTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            items(watchList.take(2)) { profile ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSurface, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Followers Spike Highlight", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${profile.displayName} grew past standard micro bounds in last 24h.", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun LeaderboardScreen(viewModel: MainViewModel) {
    val allList by viewModel.allCreators.collectAsState()
    var selectedNiche by remember { mutableStateOf("All") }

    val filteredList = if (selectedNiche == "All") {
        allList
    } else {
        allList.filter { it.niche.equals(selectedNiche, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateCanvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                Text(
                    text = "VIRAL RANKINGS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color(0xFF6366F1),
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Weekly Quality Leaders",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }
        }

        // Niche filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Tech", "Fitness", "Food", "Travel", "Gaming").forEach { n ->
                    val active = selectedNiche == n
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) Color(0xFF6366F1) else CardSurface)
                            .clickable { selectedNiche = n }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(n, color = if (active) Color.White else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (filteredList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp)
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No ranking entries found under $selectedNiche", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            items(filteredList.sortedByDescending { it.followerCount }) { profile ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSurface, RoundedCornerShape(16.dp))
                        .clickable { viewModel.loadCreatorDetails(profile.id) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = profile.displayName,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("@${profile.handle} • ${profile.niche}", color = Color.Gray, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = shortenCount(profile.followerCount),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "ER: ${profile.engagementRate}%",
                            color = Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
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

private fun shortenDouble(num: Double): String {
    return String.format("%.0f", num)
}
