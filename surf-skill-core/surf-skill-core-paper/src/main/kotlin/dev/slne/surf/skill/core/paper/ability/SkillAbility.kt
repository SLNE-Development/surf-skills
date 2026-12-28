package dev.slne.surf.skill.core.paper.ability

import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.paper.Skill
import net.kyori.adventure.text.Component

/**
 * Describes a skill ability and its scaling behavior for display purposes.
 *
 * @param key the ability's translation key prefix; its texts are `<key>.name` and, if
 *   [hasDescription], `<key>.description` (namespace `skills`)
 * @param hasDescription whether the ability has a description text
 * @param minLevel the minimum skill level at which this ability activates
 * @param maxValue the maximum effect value at max level
 * @param maxLevel the maximum skill level (default 50)
 * @param valueFormatter formats the calculated ability value into a human-readable string
 */
data class SkillAbility(
    val key: String,
    val hasDescription: Boolean = true,
    val minLevel: Int,
    val maxValue: Double,
    val maxLevel: Int = Skill.MAX_SKILL_LEVEL,
    val valueFormatter: (Double) -> String
) {
    /** The ability's name rendered in [language]. */
    fun displayName(language: String): Component =
        SurfTranslationsApi.translate(language, "$key.name")

    /** The ability's description rendered in [language], or `null` if it has none. */
    fun description(language: String): Component? =
        if (hasDescription) SurfTranslationsApi.translate(language, "$key.description") else null

    /**
     * Calculates the ability value at a given level using linear interpolation.
     * Mirrors [AbilityUtil.calculateScaledValue].
     */
    fun getValueAtLevel(level: Int): Double {
        if (level < minLevel) return 0.0
        val effectiveLevel = (level + 1).coerceAtMost(maxLevel + 1)
        return maxValue * (effectiveLevel - minLevel).toDouble() / (maxLevel + 1 - minLevel)
    }

    fun getFormattedValue(level: Int): String {
        return valueFormatter(getValueAtLevel(level))
    }

    fun isActiveAtLevel(level: Int): Boolean {
        return level >= minLevel
    }

    companion object {
        fun percentageFormatter(decimals: Int = 2): (Double) -> String = { value ->
            "%.${decimals}f%%".format(value * 100)
        }

        fun secondsFormatter(decimals: Int = 1): (Double) -> String = { value ->
            "%.${decimals}fs".format(value)
        }
    }
}
