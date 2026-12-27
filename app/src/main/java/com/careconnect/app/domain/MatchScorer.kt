package com.careconnect.app.domain

/**
 * Weighted compatibility scorer per CareConnect report §6.1.
 * Weights: interests 30%, purpose 25%, conversation/personality 15%,
 * availability 15%, language 10%, age preference fit 5%.
 */
object MatchScorer {
    const val W_INTERESTS = 0.30
    const val W_PURPOSE = 0.25
    const val W_STYLE_PERSONALITY = 0.15
    const val W_AVAILABILITY = 0.15
    const val W_LANGUAGE = 0.10
    const val W_AGE_FIT = 0.05

    fun rankMatches(
        me: UserProfile,
        myPrefs: MatchPreferences,
        candidates: List<UserProfile>,
        allPrefs: Map<String, MatchPreferences>,
        blocks: List<BlockRecord>,
        friendMode: Boolean = false
    ): List<MatchResult> {
        if (me.status != AccountStatus.ACTIVE || !me.verified) return emptyList()

        val blockedIds = blocks.flatMap {
            when {
                it.blockerId == me.id -> listOf(it.blockedId)
                it.blockedId == me.id -> listOf(it.blockerId)
                else -> emptyList()
            }
        }.toSet()

        return candidates
            .asSequence()
            .filter { candidate ->
                candidate.id != me.id &&
                    candidate.category != UserCategory.ADMIN &&
                    candidate.status == AccountStatus.ACTIVE &&
                    candidate.verified &&
                    candidate.age >= Validators.MIN_ADULT_AGE &&
                    candidate.id !in blockedIds &&
                    (!friendMode || candidate.privacy.allowFriendSuggestions)
            }
            .mapNotNull { candidate ->
                val theirPrefs = allPrefs[candidate.id] ?: return@mapNotNull null
                scorePair(me, myPrefs, candidate, theirPrefs, friendMode)
            }
            .sortedByDescending { it.score }
            .toList()
    }

    fun scorePair(
        me: UserProfile,
        myPrefs: MatchPreferences,
        other: UserProfile,
        otherPrefs: MatchPreferences,
        friendMode: Boolean = false
    ): MatchResult {
        val sharedInterests = myPrefs.interests.intersect(otherPrefs.interests)
        val interestScore = overlapRatio(myPrefs.interests, otherPrefs.interests)

        val sharedPurposes = myPrefs.purposes.intersect(otherPrefs.purposes)
        val purposeScore = if (friendMode && otherPrefs.purposes.contains("Friendship")) {
            maxOf(overlapRatio(myPrefs.purposes, otherPrefs.purposes), 0.8)
        } else {
            overlapRatio(myPrefs.purposes, otherPrefs.purposes)
        }

        val traitScore = overlapRatio(myPrefs.personalityTraits, otherPrefs.personalityTraits)
        val styleScore = if (myPrefs.conversationStyle.equals(otherPrefs.conversationStyle, ignoreCase = true) ||
            myPrefs.conversationStyle.contains("Text & Voice", ignoreCase = true) ||
            otherPrefs.conversationStyle.contains("Text & Voice", ignoreCase = true)
        ) 1.0 else 0.3
        val stylePersonalityScore = (traitScore + styleScore) / 2.0

        val sharedAvailability = myPrefs.availability.intersect(otherPrefs.availability)
        val availabilityScore = overlapRatio(myPrefs.availability, otherPrefs.availability)

        val sharedLanguages = myPrefs.languages.ifEmpty { me.languages }
            .intersect(otherPrefs.languages.ifEmpty { other.languages })
        val languageScore = overlapRatio(
            myPrefs.languages.ifEmpty { me.languages },
            otherPrefs.languages.ifEmpty { other.languages }
        )

        val iFitThem = other.age in myPrefs.ageRangeMin..myPrefs.ageRangeMax
        val theyFitMe = me.age in otherPrefs.ageRangeMin..otherPrefs.ageRangeMax
        val ageFitScore = when {
            iFitThem && theyFitMe -> 1.0
            iFitThem || theyFitMe -> 0.5
            else -> 0.0
        }

        val total = (interestScore * W_INTERESTS) +
            (purposeScore * W_PURPOSE) +
            (stylePersonalityScore * W_STYLE_PERSONALITY) +
            (availabilityScore * W_AVAILABILITY) +
            (languageScore * W_LANGUAGE) +
            (ageFitScore * W_AGE_FIT)

        val reasons = buildList {
            if (sharedInterests.isNotEmpty()) {
                val top = sharedInterests.take(2).joinToString(" and ") { it.lowercase() }
                add("You both enjoy $top.")
            }
            if (sharedPurposes.isNotEmpty()) {
                add("Shared goal: ${sharedPurposes.take(2).joinToString(", ") { it.lowercase() }}.")
            }
            if (sharedAvailability.isNotEmpty()) {
                add("Available together: ${sharedAvailability.take(2).joinToString(", ") { it.lowercase() }}.")
            }
            if (sharedLanguages.isNotEmpty()) {
                add("Common language: ${sharedLanguages.first()}.")
            }
            if (isEmpty()) {
                add("Verified community member open to a new connection.")
            }
        }

        return MatchResult(
            user = other,
            preferences = otherPrefs,
            score = total.coerceIn(0.0, 1.0),
            reasons = reasons,
            sharedInterests = sharedInterests
        )
    }

    private fun overlapRatio(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val denom = minOf(a.size, b.size)
        return a.intersect(b).size.toDouble() / denom.toDouble()
    }
}
