@file:Suppress("UnstableApiUsage")

package dev.slne.surf.skill.core.paper.skills.alchemy

import com.google.auto.service.AutoService
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.skill.api.paper.skills.AlchemySkill
import dev.slne.surf.skill.core.paper.AbstractSkill
import dev.slne.surf.skill.core.paper.skills.alchemy.listeners.AlchemyAbilityListener
import dev.slne.surf.skill.core.paper.skills.alchemy.listeners.AlchemyListener
import org.bukkit.inventory.ItemType

@AutoService(AlchemySkill::class)
class AlchemySkillImpl : AbstractSkill(
    name = "alchemy",
    niceName = "Unbekannt",
    material = ItemType.BREWING_STAND,
    listeners = objectListOf(AlchemyListener, AlchemyAbilityListener),
    abilities = objectListOf(),
    active = false
), AlchemySkill