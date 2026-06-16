package com.example.data.repository

import com.example.data.dao.CreatorDao
import com.example.data.model.*
import com.example.data.api.CreatorApiClient
import com.example.scoring.CreatorScoreEngine
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CreatorRepository(private val creatorDao: CreatorDao) {

    // --- Flows ---
    val watchedCreators: Flow<List<CreatorProfile>> = creatorDao.getWatchedCreatorsFlow()
    fun getAllCreatorProfilesFlow(): Flow<List<CreatorProfile>> = creatorDao.getAllCreatorProfilesFlow()

    fun getCreatorProfileByIdFlow(id: String): Flow<CreatorProfile?> = creatorDao.getCreatorProfileByIdFlow(id)

    fun getCreatorScoreFlow(profileId: String): Flow<CreatorScore?> = creatorDao.getCreatorScoreFlow(profileId)

    fun getContentAnalysesFlow(profileId: String): Flow<List<ContentAnalysis>> = creatorDao.getContentAnalysesFlow(profileId)

    fun getAnalyticsSnapshotsFlow(profileId: String): Flow<List<AnalyticsSnapshot>> = creatorDao.getAnalyticsSnapshotsFlow(profileId)

    fun getSponsorshipEstimatesFlow(profileId: String): Flow<List<SponsorshipEstimate>> = creatorDao.getSponsorshipEstimatesFlow(profileId)

    fun getWatchlistEntryFlow(profileId: String): Flow<Watchlist?> = creatorDao.getWatchlistEntryFlow(profileId)

    // --- Direct Suspend Database Operations ---
    suspend fun getCreatorProfileById(id: String): CreatorProfile? = creatorDao.getCreatorProfileById(id)

    suspend fun getCreatorScore(profileId: String): CreatorScore? = creatorDao.getCreatorScore(profileId)

    suspend fun insertSponsorshipEstimate(estimate: SponsorshipEstimate) = creatorDao.insertSponsorshipEstimate(estimate)

    suspend fun getWatchlistEntry(profileId: String): Watchlist? = creatorDao.getWatchlistEntry(profileId)

    suspend fun deleteCreatorProfile(profileId: String) = creatorDao.deleteCreatorProfile(profileId)

    suspend fun addToWatchlist(profileId: String) {
        val entry = Watchlist(
            creatorProfileId = profileId,
            alertsEnabled = true,
            notifyFollowerChange = true,
            notifyEngagementChange = true,
            notifyViralPost = true,
            createdAt = System.currentTimeMillis()
        )
        creatorDao.insertWatchlistEntry(entry)
    }

    suspend fun toggleWatchlist(profileId: String) {
        val entry = creatorDao.getWatchlistEntry(profileId)
        if (entry != null) {
            creatorDao.deleteWatchlistEntry(profileId)
        } else {
            addToWatchlist(profileId)
        }
    }

    suspend fun removeFromWatchlist(profileId: String) = creatorDao.deleteWatchlistEntry(profileId)

    // --- Remote Platform Service + Scoring Integration ---
    suspend fun analyzeAndSaveCreator(handle: String, platform: String): CreatorProfile {
        // Step 1: Fetch details from API or high-fidelity simulation
        val (profile, snapshots, analyses) = CreatorApiClient.fetchCreatorData(handle, platform)
        
        // Check if there is an existing creator profile with this handle and platform in local DB
        val existing = creatorDao.getCreatorByHandleAndPlatform(profile.handle, profile.platform)
        
        // Build correct profile reference keeping its original ID if it already exists
        val finalProfile = if (existing != null) {
            profile.copy(id = existing.id, lastAnalyzedAt = System.currentTimeMillis())
        } else {
            profile
        }

        // Step 2: Calculate overall quality and authenticity scores
        val avgLikes = if (analyses.isNotEmpty()) analyses.map { it.likes }.average() else 1000.0
        val avgComments = if (analyses.isNotEmpty()) analyses.map { it.comments }.average() else 100.0
        val avgViews = if (analyses.isNotEmpty()) analyses.map { it.views }.average() else 5000.0
        
        val creatorScore = CreatorScoreEngine.calculateScore(
            profile = finalProfile,
            avgLikes = avgLikes,
            avgComments = avgComments,
            avgViews = avgViews
        )

        // Step 3: Map snap/post details with the correct ID
        val finalSnapshots = snapshots.map { it.copy(creatorProfileId = finalProfile.id) }
        val finalAnalyses = analyses.map { it.copy(creatorProfileId = finalProfile.id) }

        // Save to Database within single transaction
        creatorDao.saveFullCreatorDetails(
            profile = finalProfile,
            score = creatorScore,
            snapshots = finalSnapshots,
            analyses = finalAnalyses
        )

        return finalProfile
    }
}
