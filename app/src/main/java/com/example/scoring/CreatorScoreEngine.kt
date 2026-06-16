package com.example.scoring

import com.example.data.model.CreatorProfile
import com.example.data.model.CreatorScore
import com.example.data.model.ScoreBreakdown
import com.example.data.model.BenchmarkComparison
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CreatorScoreEngine {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val breakdownAdapter = moshi.adapter(ScoreBreakdown::class.java)
    private val benchmarkAdapter = moshi.adapter(BenchmarkComparison::class.java)

    /**
     * Entrypoint to calculate creator profile scores based on profile analytics.
     * Pure logic, with no database queries for perfect testability.
     */
    fun calculateScore(
        profile: CreatorProfile,
        avgLikes: Double,
        avgComments: Double,
        avgViews: Double
    ): CreatorScore {
        val followers = profile.followerCount

        // 1. Engagement Score (25%) - Compares actual engagement rate against the tier benchmark
        val engagementRate = profile.engagementRate
        val tier = getCreatorTier(followers)
        val (benchmarkScore, benchmarkPercentile, tierAvgRate) = getEngagementBenchmark(tier, engagementRate)

        // 2. Authenticity Score (25%) - Based on follower/following ratio and comment ratio
        val followRatio = if (profile.followingCount > 0) followers.toDouble() / profile.followingCount else 100.0
        val ratioScore = when {
            followRatio > 20.0 -> 95
            followRatio > 10.0 -> 85
            followRatio > 5.0 -> 75
            followRatio > 1.0 -> 60
            else -> 40
        }
        val commentToLikeRatio = if (avgLikes > 0) avgComments / avgLikes else 0.05
        val commentConsistencyScore = when {
            commentToLikeRatio in 0.03..0.15 -> 95
            commentToLikeRatio in 0.01..0.03 || commentToLikeRatio in 0.15..0.25 -> 75
            else -> 45
        }
        val authenticityScore = ((ratioScore + commentConsistencyScore) / 2).coerceIn(10, 100)

        // 3. Growth Score (20%) - Simulates velocity based on profile metrics
        val isVerifiedBonus = if (profile.isVerified) 10 else 0
        val growthFactor = (engagementRate * 5 + isVerifiedBonus).coerceIn(10.0, 100.0)
        val growthScore = growthFactor.toInt()

        // 4. Content Quality Score (15%) - Posting and average view performance
        val postFrequencyScore = when {
            profile.postCount > 100 -> 95
            profile.postCount > 30 -> 80
            profile.postCount > 10 -> 60
            else -> 45
        }
        val viewToFollowerRatio = if (followers > 0) avgViews / followers else 0.1
        val viewPerformanceScore = when {
            viewToFollowerRatio > 0.5 -> 95
            viewToFollowerRatio > 0.2 -> 80
            viewToFollowerRatio > 0.05 -> 65
            else -> 50
        }
        val contentQualityScore = ((postFrequencyScore + viewPerformanceScore) / 2).coerceIn(10, 100)

        // 5. Brand Safety Score (15%) - Determined by red-flag keyword check simulated from bio/niche
        val safetyRiskWords = listOf("scandal", "drama", "controversy", "cancel", "exposed", "fight", "diss")
        val containsSwear = safetyRiskWords.any { profile.bio.lowercase().contains(it) }
        val categoryNicheRisk = when (profile.niche.lowercase()) {
            "gossip", "drama" -> 40
            "gaming" -> 85 // high exposure but relatively safe
            "tech", "fitness", "food", "travel", "fashion" -> 98 // very brand friendly
            else -> 90
        }
        val brandSafetyScore = if (containsSwear) (categoryNicheRisk - 30).coerceAtLeast(10) else categoryNicheRisk

        // Fake Follower Percentage simulated by anomaly detection:
        // Huge follow ratios or extremely low engagement indicates higher fake bots.
        val fakePercent = when {
            followers > 100000 && engagementRate < 0.2 -> 25.5
            followers > 10000 && engagementRate < 0.4 -> 18.2
            followRatio < 0.5 -> 30.0
            else -> (4.0 + (10.0 - engagementRate.coerceIn(0.1, 10.0)) * 1.5).coerceIn(1.5, 30.0)
        }

        // Weighted Average overall score:
        // Engagement 25%, Authenticity 25%, Growth 20%, Content 15%, safety 15%
        val overallScoreValue = (
            (benchmarkScore * 0.25) +
            (authenticityScore * 0.25) +
            (growthScore * 0.20) +
            (contentQualityScore * 0.15) +
            (brandSafetyScore * 0.15)
        ).toInt().coerceIn(10, 100)

        // Build Json serializations
        val breakdown = ScoreBreakdown(
            engagementFactor = "Engagement rate of ${String.format("%.2f", engagementRate)}% sits in the ${benchmarkPercentile}th percentile for $tier creators.",
            contentConsistency = "Follower ratio of ${String.format("%.1f", followRatio)}:1 with healthy comments-to-likes interaction indicators.",
            growthTrajectory = "Growth velocity shows healthy organic expansion metrics with simulated stability.",
            visualIdentity = "High-weight content indices matching regular schedule posting profiles."
        )

        val benchmark = BenchmarkComparison(
            message = "Your engagement rate (${String.format("%.2f", engagementRate)}%) is better than $benchmarkPercentile% of $tier creators in ${profile.niche}.",
            percentile = benchmarkPercentile,
            tierAverageRate = tierAvgRate
        )

        val breakdownStr = breakdownAdapter.toJson(breakdown)
        val benchmarkStr = benchmarkAdapter.toJson(benchmark)

        return CreatorScore(
            creatorProfileId = profile.id,
            overallScore = overallScoreValue,
            authenticityScore = authenticityScore,
            engagementScore = benchmarkScore,
            growthScore = growthScore,
            contentQualityScore = contentQualityScore,
            brandSafetyScore = brandSafetyScore,
            audienceQualityScore = (100 - fakePercent.toInt()).coerceIn(10, 100),
            fakeFollowerPercentage = fakePercent,
            scoreBreakdownJson = breakdownStr,
            benchmarkComparisonJson = benchmarkStr
        )
    }

    enum class CreatorTier {
        NANO, MICRO, MACRO, MEGA
    }

    private fun getCreatorTier(followers: Long): CreatorTier {
        return when {
            followers < 10000 -> CreatorTier.NANO
            followers < 100000 -> CreatorTier.MICRO
            followers < 1000000 -> CreatorTier.MACRO
            else -> CreatorTier.MEGA
        }
    }

    private fun getEngagementBenchmark(tier: CreatorTier, rate: Double): Triple<Int, Int, Double> {
        return when (tier) {
            CreatorTier.NANO -> {
                val score = when {
                    rate >= 5.0 -> 95
                    rate >= 3.0 -> 80
                    rate >= 1.5 -> 60
                    else -> 40
                }
                val percentile = when {
                    rate >= 5.0 -> 88
                    rate >= 3.0 -> 72
                    rate >= 1.5 -> 48
                    else -> 22
                }
                Triple(score, percentile, 3.2)
            }
            CreatorTier.MICRO -> {
                val score = when {
                    rate >= 3.0 -> 95
                    rate >= 2.0 -> 80
                    rate >= 1.0 -> 60
                    else -> 40
                }
                val percentile = when {
                    rate >= 3.0 -> 90
                    rate >= 2.0 -> 75
                    rate >= 1.0 -> 51
                    else -> 20
                }
                Triple(score, percentile, 2.1)
            }
            CreatorTier.MACRO -> {
                val score = when {
                    rate >= 1.5 -> 95
                    rate >= 1.0 -> 80
                    rate >= 0.5 -> 60
                    else -> 40
                }
                val percentile = when {
                    rate >= 1.5 -> 92
                    rate >= 1.0 -> 78
                    rate >= 0.5 -> 55
                    else -> 18
                }
                Triple(score, percentile, 1.1)
            }
            CreatorTier.MEGA -> {
                val score = when {
                    rate >= 0.5 -> 95
                    rate >= 0.3 -> 80
                    rate >= 0.1 -> 60
                    else -> 40
                }
                val percentile = when {
                    rate >= 0.5 -> 94
                    rate >= 0.3 -> 81
                    rate >= 0.1 -> 58
                    else -> 15
                }
                Triple(score, percentile, 0.45)
            }
        }
    }

    fun getGrade(score: Int): String {
        return when {
            score >= 95 -> "A+"
            score >= 90 -> "A"
            score >= 85 -> "B+"
            score >= 80 -> "B"
            score >= 70 -> "C+"
            score >= 60 -> "C"
            score >= 50 -> "D"
            else -> "F"
        }
    }
}
