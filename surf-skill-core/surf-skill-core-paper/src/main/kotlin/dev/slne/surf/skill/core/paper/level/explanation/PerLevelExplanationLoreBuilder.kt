package dev.slne.surf.skill.core.paper.level.explanation

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.skill.api.paper.experience.SkillExperience

object PerLevelExplanationLoreBuilder : ExplanationLoreBuilder {
    override fun LoreBuilder.buildExplanation(
        experience: SkillExperience,
        level: Int,
        amountOfBars: Int,
        language: String
    ) {
        val skill = experience.skill
        val currentLevel = experience.currentLevel

        val currentLevelXp = skill.experienceCurve.getExperienceForLevel(level)
        val totalXpForPreviousLevel =
            if (level > 1) skill.experienceCurve.getTotalExperienceForLevel(level - 1) else 0

        val xpIntoLevel = when {
            currentLevel > level -> currentLevelXp
            currentLevel == level -> (experience.currentExperience - totalXpForPreviousLevel).coerceAtLeast(
                0
            )

            else -> 0L
        }

        val percent =
            (xpIntoLevel.toDouble() / currentLevelXp.toDouble() * 100.0).coerceIn(0.0, 100.0)

        appendExperienceLine(xpIntoLevel.toInt(), currentLevelXp, language)

        appendProgressBar(
            (percent / 100.0 * amountOfBars).toInt().coerceIn(0, amountOfBars),
            percent.toInt(),
            amountOfBars
        )
    }
}