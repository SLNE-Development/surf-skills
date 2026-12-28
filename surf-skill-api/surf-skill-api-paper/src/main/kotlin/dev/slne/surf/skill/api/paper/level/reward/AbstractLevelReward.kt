package dev.slne.surf.skill.api.paper.level.reward

import dev.slne.surf.api.paper.builder.LoreBuilder
import net.kyori.adventure.text.Component

abstract class AbstractLevelReward(
    private val displayName: (language: String) -> Component,
    private val description: LoreBuilder.(language: String) -> Unit
) : LevelReward {
    override fun displayName(language: String) = displayName.invoke(language)

    override fun describe(lore: LoreBuilder, language: String) = lore.description(language)
}
