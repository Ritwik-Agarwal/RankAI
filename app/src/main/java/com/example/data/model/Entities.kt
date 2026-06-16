package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "creator_profiles")
data class CreatorProfile(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val handle: String,
    val platform: String, // YOUTUBE, INSTAGRAM, TIKTOK
    val displayName: String,
    val bio: String,
    val avatarUrl: String,
    val followerCount: Long,
    val followingCount: Long,
    val postCount: Int,
    val engagementRate: Double,
    val country: String,
    val niche: String, // Tech, Fashion, Gaming, Fitness, Food, Travel
    val language: String,
    val isVerified: Boolean = false,
    val isPublic: Boolean = true,
    val lastAnalyzedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_scores")
data class CreatorScore(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val creatorProfileId: String,
    val overallScore: Int,
    val authenticityScore: Int,
    val engagementScore: Int,
    val growthScore: Int,
    val contentQualityScore: Int,
    val brandSafetyScore: Int,
    val audienceQualityScore: Int,
    val fakeFollowerPercentage: Double,
    val scoreBreakdownJson: String, // Moshi converted breakdown
    val benchmarkComparisonJson: String, // Moshi converted benchmark
    val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "analytics_snapshots")
data class AnalyticsSnapshot(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val creatorProfileId: String,
    val date: String, // YYYY-MM-DD
    val followerCount: Long,
    val followingCount: Long,
    val postCount: Int,
    val avgLikes: Double,
    val avgComments: Double,
    val avgViews: Double,
    val engagementRate: Double,
    val estimatedReach: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_analyses")
data class ContentAnalysis(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val creatorProfileId: String,
    val platformPostId: String,
    val platform: String,
    val url: String,
    val type: String, // IMAGE, VIDEO, REEL, STORY, SHORT
    val caption: String,
    val publishedAt: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val views: Long,
    val engagementRate: Double,
    val viralScore: Int, // 0-100
    val sentiment: String, // POSITIVE, NEUTRAL, NEGATIVE
    val topicsJson: String, // JSON array of topics
    val hashtagsJson: String, // JSON array of hashtags
    val isSponsored: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sponsorship_estimates")
data class SponsorshipEstimate(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val creatorProfileId: String,
    val platform: String,
    val postType: String,
    val niche: String,
    val estimatedMinUSD: Double,
    val estimatedMaxUSD: Double,
    val currency: String = "USD",
    val factorsJson: String, // JSON list of pricing factors
    val aiRationale: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watchlists")
data class Watchlist(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val creatorProfileId: String,
    val alertsEnabled: Boolean = true,
    val notifyFollowerChange: Boolean = true,
    val notifyEngagementChange: Boolean = true,
    val notifyViralPost: Boolean = true,
    val lastNotifiedAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class ScoreBreakdown(
    val engagementFactor: String,
    val contentConsistency: String,
    val growthTrajectory: String,
    val visualIdentity: String
)

data class BenchmarkComparison(
    val message: String,
    val percentile: Int,
    val tierAverageRate: Double
)
