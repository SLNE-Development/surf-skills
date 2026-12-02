package dev.slne.surf.skill.core.paper.level.explanation

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.paper.experience.SkillExperience

interface ExplanationLoreBuilder {
    fun LoreBuilder.buildExplanation(
        experience: SkillExperience,
        level: Int,
        amountOfBars: Int,
        language: String
    )

    fun LoreBuilder.appendExperienceLine(
        current: Int,
        max: Int,
        language: String
    ) {
        +SurfTranslationsApi.translate(
            language,
            "skills.level.experience",
            "current" to current,
            "max" to max
        )
    }

    fun LoreBuilder.appendProgressBar(
        barsFilled: Int,
        percent: Int,
        amountOfBars: Int
    ) {
        line {
            for (i in 1..amountOfBars) {
                when {
                    i <= barsFilled -> success("|")
                    else -> error("|")
                }
            }
            appendSpace()
            spacer("($percent%)")
        }
    }

    companion object {
        const val AMOUNT_OF_BARS = 50
    }
}