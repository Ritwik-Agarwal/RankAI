package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatorDao {

    // --- Creator Profile Queries ---
    @Query("SELECT * FROM creator_profiles ORDER BY lastAnalyzedAt DESC")
    fun getAllCreatorProfilesFlow(): Flow<List<CreatorProfile>>

    @Query("SELECT * FROM creator_profiles WHERE id = :id LIMIT 1")
    fun getCreatorProfileByIdFlow(id: String): Flow<CreatorProfile?>

    @Query("SELECT * FROM creator_profiles WHERE id = :id LIMIT 1")
    suspend fun getCreatorProfileById(id: String): CreatorProfile?

    @Query("SELECT * FROM creator_profiles WHERE handle = :handle AND platform = :platform LIMIT 1")
    suspend fun getCreatorByHandleAndPlatform(handle: String, platform: String): CreatorProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreatorProfile(profile: CreatorProfile)

    @Query("DELETE FROM creator_profiles WHERE id = :id")
    suspend fun deleteCreatorProfile(id: String)

    // --- Creator Score Queries ---
    @Query("SELECT * FROM creator_scores WHERE creatorProfileId = :profileId LIMIT 1")
    fun getCreatorScoreFlow(profileId: String): Flow<CreatorScore?>

    @Query("SELECT * FROM creator_scores WHERE creatorProfileId = :profileId LIMIT 1")
    suspend fun getCreatorScore(profileId: String): CreatorScore?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreatorScore(score: CreatorScore)

    // --- Analytics Snapshot Queries ---
    @Query("SELECT * FROM analytics_snapshots WHERE creatorProfileId = :profileId ORDER BY date ASC")
    fun getAnalyticsSnapshotsFlow(profileId: String): Flow<List<AnalyticsSnapshot>>

    @Query("SELECT * FROM analytics_snapshots WHERE creatorProfileId = :profileId ORDER BY date ASC")
    suspend fun getAnalyticsSnapshots(profileId: String): List<AnalyticsSnapshot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalyticsSnapshots(snapshots: List<AnalyticsSnapshot>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalyticsSnapshot(snapshot: AnalyticsSnapshot)

    // --- Content Analysis Queries ---
    @Query("SELECT * FROM content_analyses WHERE creatorProfileId = :profileId ORDER BY publishedAt DESC")
    fun getContentAnalysesFlow(profileId: String): Flow<List<ContentAnalysis>>

    @Query("SELECT * FROM content_analyses WHERE creatorProfileId = :profileId ORDER BY publishedAt DESC")
    suspend fun getContentAnalyses(profileId: String): List<ContentAnalysis>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentAnalyses(analyses: List<ContentAnalysis>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentAnalysis(analysis: ContentAnalysis)

    // --- Sponsorship Estimate Queries ---
    @Query("SELECT * FROM sponsorship_estimates WHERE creatorProfileId = :profileId ORDER BY createdAt DESC")
    fun getSponsorshipEstimatesFlow(profileId: String): Flow<List<SponsorshipEstimate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSponsorshipEstimate(estimate: SponsorshipEstimate)

    // --- Watchlist Queries ---
    @Query("SELECT * FROM watchlists WHERE creatorProfileId = :profileId LIMIT 1")
    suspend fun getWatchlistEntry(profileId: String): Watchlist?

    @Query("SELECT * FROM watchlists WHERE creatorProfileId = :profileId LIMIT 1")
    fun getWatchlistEntryFlow(profileId: String): Flow<Watchlist?>

    @Query("SELECT * FROM creator_profiles INNER JOIN watchlists ON creator_profiles.id = watchlists.creatorProfileId")
    fun getWatchedCreatorsFlow(): Flow<List<CreatorProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlistEntry(watchlist: Watchlist)

    @Query("DELETE FROM watchlists WHERE creatorProfileId = :profileId")
    suspend fun deleteWatchlistEntry(profileId: String)

    // --- Transactions ---
    @Transaction
    suspend fun saveFullCreatorDetails(
        profile: CreatorProfile,
        score: CreatorScore,
        snapshots: List<AnalyticsSnapshot>,
        analyses: List<ContentAnalysis>
    ) {
        insertCreatorProfile(profile)
        insertCreatorScore(score)
        insertAnalyticsSnapshots(snapshots)
        insertContentAnalyses(analyses)
    }
}
