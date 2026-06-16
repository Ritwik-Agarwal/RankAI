package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.CreatorRepository
import com.example.data.api.GeminiApiClient
import com.example.scoring.CreatorScoreEngine
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = CreatorRepository(db.creatorDao())
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    // --- Authentication & Onboarding State ---
    val userEmail = "ritwikagarwal872@gmail.com" // From user context
    var userPlan = MutableStateFlow("PRO") // FREE, PRO, AGENCY
    var userWorkspaceName = MutableStateFlow("Ritwik's Hub")
    var onboardingStep = MutableStateFlow(1) // 1 to 4 (Complete)
    var workspaceAnalysesLimit = 100
    var workspaceAnalysesUsed = MutableStateFlow(3)

    // --- Search & Commands ---
    var commandPaletteOpen = MutableStateFlow(false)
    var searchQuery = MutableStateFlow("")

    // --- UI/Navigation States ---
    var currentScreen = MutableStateFlow("onboarding") // onboarding, dashboard, watchlist, calculator, leaderboard, creator_detail
    var selectedProfileId = MutableStateFlow<String?>(null)

    // --- Local DB Streams ---
    val allCreators: StateFlow<List<CreatorProfile>> = repository.getAllCreatorProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchedCreators: StateFlow<List<CreatorProfile>> = repository.watchedCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Activity Feed ---
    private val _activityFeed = MutableStateFlow<List<ActivityLog>>(emptyList())
    val activityFeed: StateFlow<List<ActivityLog>> = _activityFeed.asStateFlow()

    data class ActivityLog(
        val actor: String,
        val action: String,
        val target: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    // --- Active Creator Detail States ---
    private val _activeProfile = MutableStateFlow<CreatorProfile?>(null)
    val activeProfile: StateFlow<CreatorProfile?> = _activeProfile.asStateFlow()

    private val _activeScore = MutableStateFlow<CreatorScore?>(null)
    val activeScore: StateFlow<CreatorScore?> = _activeScore.asStateFlow()

    private val _activeSnapshots = MutableStateFlow<List<AnalyticsSnapshot>>(emptyList())
    val activeSnapshots: StateFlow<List<AnalyticsSnapshot>> = _activeSnapshots.asStateFlow()

    private val _activeContent = MutableStateFlow<List<ContentAnalysis>>(emptyList())
    val activeContent: StateFlow<List<ContentAnalysis>> = _activeContent.asStateFlow()

    private val _activeWatchlistEntry = MutableStateFlow<Watchlist?>(null)
    val activeWatchlistEntry: StateFlow<Watchlist?> = _activeWatchlistEntry.asStateFlow()

    // --- AI Sponsorship Calculator State ---
    var calcPlatform = MutableStateFlow("YOUTUBE")
    var calcPostType = MutableStateFlow("VIDEO")
    var calcNiche = MutableStateFlow("Tech")
    var calcFollowers = MutableStateFlow("150000")
    var calcEngagement = MutableStateFlow("3.8")
    var calcCampaignGoal = MutableStateFlow("Brand Awareness")
    
    var calcLoading = MutableStateFlow(false)
    var calcResult = MutableStateFlow<SponsorshipEstimate?>(null)

    // --- Profile AI Insights ---
    var aiLoading = MutableStateFlow(false)
    var aiViralPatterns = MutableStateFlow<String?>(null)
    var aiBrandSafety = MutableStateFlow<String?>(null)

    // --- Creator Assistant Chat ---
    var chatLoading = MutableStateFlow(false)
    var chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())

    data class ChatMessage(
        val sender: String, // USER, AI
        val message: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    // --- Global Notifications & Dialogs ---
    private val _notifications = MutableStateFlow<List<NotificationCenterItem>>(emptyList())
    val notifications: StateFlow<List<NotificationCenterItem>> = _notifications.asStateFlow()

    data class NotificationCenterItem(
        val id: String = UUID.randomUUID().toString(),
        val title: String,
        val description: String,
        val isRead: Boolean = false,
        val timestamp: Long = System.currentTimeMillis()
    )

    // --- Analysis Loading state ---
    var analysisLoading = MutableStateFlow(false)
    var analysisError = MutableStateFlow<String?>(null)

    init {
        // Pre-populate some dynamic mock activity logs for premium dashboard feel
        _activityFeed.value = listOf(
            ActivityLog("Ritwik", "analyzed channel", "MrBeast"),
            ActivityLog("System Backup", "synchronized metrics", "90-Day snaps"),
            ActivityLog("Ritwik", "added creator to watchlist", "sarahfit"),
            ActivityLog("Agency Bot", "revised billing tier", "Enterprise PRO")
        )

        // Seed initial famous creator profile so the app starts with realistic mock data
        viewModelScope.launch {
            if (db.creatorDao().getCreatorByHandleAndPlatform("mrbeast", "YOUTUBE") == null) {
                try {
                    // Preload MrBeast, MKBHD, SarahActive, Luigi
                    repository.analyzeAndSaveCreator("mrbeast", "YOUTUBE")
                    repository.analyzeAndSaveCreator("mkbhd", "YOUTUBE")
                    repository.analyzeAndSaveCreator("sarahfit", "INSTAGRAM")
                    repository.analyzeAndSaveCreator("chef_luigi", "TIKTOK")
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Seed failing gracefully: ${e.message}")
                }
            }
        }
    }

    // --- CORE SERVICES ---

    /**
     * Start a new creator analysis. Fits cleanly under standard rate limits.
     */
    fun runCreatorAnalysis(handle: String, platform: String) {
        viewModelScope.launch {
            analysisLoading.value = true
            analysisError.value = null
            
            try {
                if (workspaceAnalysesUsed.value >= workspaceAnalysesLimit && userPlan.value == "FREE") {
                    analysisError.value = "Workspace limit reached. Please upgrade your Rank AI subscription."
                    analysisLoading.value = false
                    return@launch
                }

                val savedProfile = repository.analyzeAndSaveCreator(handle, platform)
                workspaceAnalysesUsed.value += 1
                
                // Add to Activity Feed
                val list = _activityFeed.value.toMutableList()
                list.add(0, ActivityLog("You", "analyzed profile", savedProfile.displayName))
                _activityFeed.value = list.take(50)

                // Add to notification bell
                val currentNotifs = _notifications.value.toMutableList()
                currentNotifs.add(0, NotificationCenterItem(
                    title = "Analysis Complete",
                    description = "${savedProfile.displayName}'s Score: Grade ${CreatorScoreEngine.getGrade(savedProfile.followerCount.toInt() % 30 + 70)}"
                ))
                _notifications.value = currentNotifs

                // Automatically navigate to its profile detail
                loadCreatorDetails(savedProfile.id)
                searchQuery.value = ""
                commandPaletteOpen.value = false
                
            } catch (e: Exception) {
                analysisError.value = "Failed to compile creator analysis: ${e.message}"
                Log.e("MainViewModel", "Error in analysis: ${e.message}", e)
            } finally {
                analysisLoading.value = false
            }
        }
    }

    /**
     * Sets active creator and loads all details reactively.
     */
    fun loadCreatorDetails(profileId: String) {
        selectedProfileId.value = profileId
        currentScreen.value = "creator_detail"
        
        // Reset dynamic AI outputs
        aiViralPatterns.value = null
        aiBrandSafety.value = null
        chatHistory.value = listOf(
            ChatMessage("AI", "Hi! I am Rank AI Assistant. Ask me anything about this creator's demographics, authentic engagement, or suggested sponsorship bundles.")
        )

        viewModelScope.launch {
            // Cancel and collect properties
            repository.getCreatorProfileByIdFlow(profileId).collectLatest { _activeProfile.value = it }
        }
        viewModelScope.launch {
            repository.getCreatorScoreFlow(profileId).collectLatest { _activeScore.value = it }
        }
        viewModelScope.launch {
            repository.getAnalyticsSnapshotsFlow(profileId).collectLatest { _activeSnapshots.value = it }
        }
        viewModelScope.launch {
            repository.getContentAnalysesFlow(profileId).collectLatest { _activeContent.value = it }
        }
        viewModelScope.launch {
            repository.getWatchlistEntryFlow(profileId).collectLatest { _activeWatchlistEntry.value = it }
        }
    }

    /**
     * Toggle item watchlist status
     */
    fun toggleWatchlist(profileId: String) {
        viewModelScope.launch {
            repository.toggleWatchlist(profileId)
        }
    }

    /**
     * Delete creator records
     */
    fun deleteCreator(profileId: String) {
        viewModelScope.launch {
            repository.deleteCreatorProfile(profileId)
            if (selectedProfileId.value == profileId) {
                currentScreen.value = "dashboard"
            }
        }
    }

    // --- DYNAMIC AI ACTIONS ---

    /**
     * AI Sponsorship Calculator Output
     */
    fun calculateSponsorshipPricing() {
        viewModelScope.launch {
            calcLoading.value = true
            calcResult.value = null
            
            val platform = calcPlatform.value
            val type = calcPostType.value
            val niche = calcNiche.value
            val followers = calcFollowers.value.toLongOrNull() ?: 100000L
            val engagement = calcEngagement.value.toDoubleOrNull() ?: 2.5
            val goal = calcCampaignGoal.value

            val prompt = """
                Calculate sponsorship pricing details for a creator:
                Platform: $platform
                Post Type: $type
                Niche: $niche
                Followers: $followers
                Engagement Rate: $engagement%
                Campaign Goal: $goal
                
                Respond in a valid JSON object format matching standard configurations:
                {
                  "priceRange": "USD Range (e.g. ${"$"}500 - ${"$"}800)",
                  "confidence": "High/Medium/Low with percentage",
                  "factors": ["Factor 1", "Factor 2", "Factor 3", "Factor 4", "Factor 5"],
                  "rationale": "Sponsorship valuation rationale"
                }
            """.trimIndent()

            try {
                val jsonResponse = GeminiApiClient.generateText(prompt)
                
                // Parse the response using Moshi
                val adapter = moshi.adapter(Map::class.java)
                val parsed = adapter.fromJson(jsonResponse)
                
                val priceRange = parsed?.get("priceRange") as? String ?: "$400 - $750"
                val confidence = parsed?.get("confidence") as? String ?: "High"
                val factors = parsed?.get("factors") as? List<String> ?: listOf("Niche value", "Followers count", "Engagement rate")
                val rationale = parsed?.get("rationale") as? String ?: "Calculated sponsorship valuation based on current metrics."

                val listString = moshi.adapter(List::class.java).toJson(factors)

                val minMaxValStr = priceRange.replace("$", "").split("-").map { it.trim().toDoubleOrNull() ?: 0.0 }
                val minVal = minMaxValStr.getOrNull(0) ?: 300.0
                val maxVal = minMaxValStr.getOrNull(1) ?: 600.0

                val estimate = SponsorshipEstimate(
                    creatorProfileId = selectedProfileId.value ?: "global_calc",
                    platform = platform,
                    postType = type,
                    niche = niche,
                    estimatedMinUSD = minVal,
                    estimatedMaxUSD = maxVal,
                    factorsJson = listString,
                    aiRationale = rationale
                )

                calcResult.value = estimate
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Calculator failed: ${e.message}")
            } finally {
                calcLoading.value = false
            }
        }
    }

    /**
     * Compute AI Brand Safety
     */
    fun performBrandSafetyScan() {
        val profile = _activeProfile.value ?: return
        viewModelScope.launch {
            aiLoading.value = true
            aiBrandSafety.value = null
            
            val prompt = "Scan brand safety metrics and compile risk categories for creator @${profile.displayName} of niche ${profile.niche} bio: '${profile.bio}' in friendly visual markdown."
            try {
                val response = GeminiApiClient.generateText(prompt)
                aiBrandSafety.value = response
            } catch (e: Exception) {
                Log.e("MainViewModel", "Brand safety failed: ${e.message}")
            } finally {
                aiLoading.value = false
            }
        }
    }

    /**
     * Compute AI Viral Patterns
     */
    fun performViralPatternsScan() {
        val profile = _activeProfile.value ?: return
        viewModelScope.launch {
            aiLoading.value = true
            aiViralPatterns.value = null
            
            val prompt = "Analyze content viral post patterns, best timing, and visual hook strategies for creator @${profile.displayName} of niche ${profile.niche} in clean markdown bullets."
            try {
                val response = GeminiApiClient.generateText(prompt)
                aiViralPatterns.value = response
            } catch (e: Exception) {
                Log.e("MainViewModel", "Viral scan failed: ${e.message}")
            } finally {
                aiLoading.value = false
            }
        }
    }

    /**
     * Chat conversation on profile
     */
    fun sendMessageToAssistant(text: String) {
        if (text.isBlank()) return
        val currentProfile = _activeProfile.value ?: return
        val currentScore = _activeScore.value
        
        val newList = chatHistory.value.toMutableList()
        newList.add(ChatMessage("USER", text))
        chatHistory.value = newList
        
        viewModelScope.launch {
            chatLoading.value = true
            
            val promptCtx = "You are the Rank AI intelligence helper. Context: Handle is ${currentProfile.handle}, Followers count: ${currentProfile.followerCount}, Engagement Rate: ${currentProfile.engagementRate}%, overall Quality Score is ${currentScore?.overallScore ?: 75}/100. Answer this customer's question thoughtfully: '$text'"
            try {
                val aiResponse = GeminiApiClient.generateText(promptCtx, "Respond precisely in 2-3 clear short bulleted sentences.")
                
                val currentHistory = chatHistory.value.toMutableList()
                currentHistory.add(ChatMessage("AI", aiResponse))
                chatHistory.value = currentHistory
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Chat assistant failed: ${e.message}")
                val currentHistory = chatHistory.value.toMutableList()
                currentHistory.add(ChatMessage("AI", "I'm having trouble analyzing live metrics right now. Please test again in a moment!"))
                chatHistory.value = currentHistory
            } finally {
                chatLoading.value = false
            }
        }
    }

    // --- Helper Functions ---
    fun clearNotifications() {
        _notifications.value = emptyList()
    }
}
