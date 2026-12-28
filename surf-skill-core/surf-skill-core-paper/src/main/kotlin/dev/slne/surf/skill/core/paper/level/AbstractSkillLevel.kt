package dev.slne.surf.skill.core.paper.level

import dev.slne.surf.api.core.util.freeze
import dev.slne.surf.api.core.util.mutableObjectListOf
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.api.core.util.toObjectList
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.paper.Skill
import dev.slne.surf.skill.api.paper.experience.SkillExperience
import dev.slne.surf.skill.api.paper.level.SkillLevel
import dev.slne.surf.skill.api.paper.level.reward.LevelReward
import dev.slne.surf.skill.core.paper.AbstractSkill
import dev.slne.surf.skill.core.paper.level.explanation.ExplanationLoreBuilder
import dev.slne.surf.skill.core.paper.level.explanation.PerLevelExplanationLoreBuilder
import dev.slne.surf.skill.core.paper.levelUpValue
import it.unimi.dsi.fastutil.objects.ObjectList
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

fun skillLevel(
    skill: Skill,
    level: Int,
    rewards: ObjectList<LevelReward>.() -> Unit = {},
    description: (LoreBuilder.(language: String) -> Unit)? = null,
) = object : AbstractSkillLevel(
    skill = skill,
    level = level,
    description = description,
) {
    override fun buildRewards(): ObjectList<LevelReward> {
        return mutableObjectListOf<LevelReward>().apply(rewards)
    }
}

open class AbstractSkillLevel(
    override val skill: Skill,
    override val level: Int,
    override val description: (LoreBuilder.(language: String) -> Unit)? = null,
) : SkillLevel {
    private val _rewards = buildRewards()
    override val rewards get() = _rewards.freeze()

    override fun buildLore(experience: SkillExperience, language: String): ObjectList<Component> {
        return LoreBuilder().apply {
            emptyLine()
            buildDescriptionLore(language)
            buildLevelExplanationLore(experience, language)
            buildRewardLore(language)
            emptyLine()
            buildAbilityLore(language)
        }.build().toObjectList()
    }

    private fun LoreBuilder.buildLevelExplanationLore(
        experience: SkillExperience,
        language: String
    ) {
        PerLevelExplanationLoreBuilder.run {
            buildExplanation(
                experience = experience,
                level = level,
                amountOfBars = ExplanationLoreBuilder.AMOUNT_OF_BARS,
                language = language
            )
        }
    }

    private fun LoreBuilder.buildDescriptionLore(language: String) {
        val description = description ?: return
        description(language)
        emptyLine()
    }

    private fun LoreBuilder.buildRewardLore(language: String) {
        if (rewards.isEmpty()) {
            return
        }

        +SurfTranslationsApi.translate(language, "skills.level.rewards")
        emptyLine()

        rewards.forEach { reward ->
            line {
                spacer("- ")
                append(reward.displayName(language))
            }

            emptyLine()

            reward.describe(this, language)
        }
    }

    private fun LoreBuilder.buildAbilityLore(language: String) {
        val skill = skill as? AbstractSkill ?: return
        val activeAbilities = skill.abilities.filter { it.isActiveAtLevel(level) }

        if (activeAbilities.isEmpty()) {
            return
        }

        +SurfTranslationsApi.translate(language, "skills.level.abilities")
        emptyLine()

        activeAbilities.forEach { ability ->
            line {
                spacer("- ")
                append(ability.levelUpValue(level, language))
            }
        }
    }

    open fun buildRewards(): ObjectList<LevelReward> {
        return objectListOf()
    }

    override suspend fun grantRewards(player: Player) {
        rewards.forEach { it.grant(player) }
    }
}
