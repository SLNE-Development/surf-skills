package dev.slne.surf.skill.core.paper.level.explanation

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.skill.api.paper.experience.SkillExperience

object GlobalXPWithPerLevelBarLoreBuilder : ExplanationLoreBuilder {
    override fun LoreBuilder.buildExplanation(
        experience: SkillExperience,
        level: Int,
        amountOfBars: Int,
        language: String
    ) {
        val skill = experience.skill
        val currentLevel = experience.currentLevel

        val xpForPreviousLevels = if (level > 1) {
            skill.experienceCurve.getTotalExperienceForLevel(level - 1)
        } else {
            0
        }
        val currentLevelXp = skill.experienceCurve.getExperienceForLevel(level)

        val xpIntoLevel = when {
            currentLevel > level -> currentLevelXp
            currentLevel == level -> (experience.currentExperience - xpForPreviousLevels).coerceAtLeast(
                0
            )

            else -> 0
        }

        appendExperienceLine(xpIntoLevel, currentLevelXp, language)

        appendProgressBar(
            (xpIntoLevel.toDouble() / currentLevelXp.toDouble() * amountOfBars).toInt()
                .coerceIn(0, amountOfBars),
            (xpIntoLevel.toDouble() / currentLevelXp * 100).toInt(),
            amountOfBars
        )
    }
}