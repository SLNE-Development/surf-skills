package dev.slne.surf.skill.api.paper.level.reward.rewards

import dev.slne.surf.api.paper.util.namespacedKey
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.paper.level.reward.AbstractLevelReward
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType

private val reductionKey = namespacedKey("lumberjack_cooldown_reduction")

class LumberjackUpgradeLevelReward(val reduction: Double) : AbstractLevelReward(
    displayName = { language ->
        SurfTranslationsApi.translate(language, "skills.reward.lumberjack.name")
    },
    description = { language ->
        +SurfTranslationsApi.translate(
            language,
            "skills.reward.lumberjack.description",
            "seconds" to reduction
        )
    }
) {
    override suspend fun grant(player: Player) {
        player.persistentDataContainer.set(reductionKey, PersistentDataType.DOUBLE, reduction)
    }
}
