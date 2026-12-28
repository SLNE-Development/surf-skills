package dev.slne.surf.skill.api.paper.level.reward

import dev.slne.surf.api.paper.builder.LoreBuilder
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

interface LevelReward {
    /** The reward's name rendered in [language] (`de`, `en`). */
    fun displayName(language: String): Component

    /** Appends the reward's description in [language] to [lore]. */
    fun describe(lore: LoreBuilder, language: String)

    suspend fun grant(player: Player)
}
