@file:Suppress("UnstableApiUsage")

package dev.slne.surf.skill.core.paper.skills.woodcutting

import com.google.auto.service.AutoService
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.api.core.util.toObjectList
import dev.slne.surf.skill.api.paper.level.SkillLevel
import dev.slne.surf.skill.api.paper.level.reward.rewards.LevelItemRewards
import dev.slne.surf.skill.api.paper.level.reward.rewards.LumberjackUpgradeLevelReward
import dev.slne.surf.skill.api.paper.skills.WoodcuttingSkill
import dev.slne.surf.skill.core.paper.AbstractSkill
import dev.slne.surf.skill.core.paper.ability.SkillAbility
import dev.slne.surf.skill.core.paper.level.skillLevel
import dev.slne.surf.skill.core.paper.skills.rewards.enchantedBook
import dev.slne.surf.skill.core.paper.skills.rewards.potionReward
import dev.slne.surf.skill.core.paper.skills.rewards.rewardItem
import dev.slne.surf.skill.core.paper.skills.rewards.surfEnchantment
import dev.slne.surf.skill.core.paper.skills.woodcutting.listeners.WoodcuttingAbilityListener
import dev.slne.surf.skill.core.paper.skills.woodcutting.listeners.WoodcuttingSkillListener
import it.unimi.dsi.fastutil.objects.ObjectList
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemType
import org.bukkit.potion.PotionEffectType

@AutoService(WoodcuttingSkill::class)
class WoodcuttingSkillImpl : AbstractSkill(
    name = "woodcutting",
    material = ItemType.COPPER_AXE,
    loreLines = 2,
    listeners = objectListOf(WoodcuttingAbilityListener, WoodcuttingSkillListener),
    abilities = objectListOf(
        SkillAbility(
            key = "skills.ability.craftsmanship",
            minLevel = 1,
            maxValue = 0.50,
            valueFormatter = SkillAbility.percentageFormatter()
        ),
        SkillAbility(
            key = "skills.ability.forests-gift",
            minLevel = 11,
            maxValue = 0.20,
            valueFormatter = SkillAbility.percentageFormatter()
        ),
        SkillAbility(
            key = "skills.ability.master-lumberjack",
            minLevel = 21,
            maxValue = 15.0,
            valueFormatter = SkillAbility.secondsFormatter()
        )
    ),
), WoodcuttingSkill {
    override fun getExtraLevels(): ObjectList<SkillLevel> = buildList {
        add(
            skillLevel(
                skill = this@WoodcuttingSkillImpl,
                level = 10,
                rewards = {
                    add(LevelItemRewards(objectListOf(rewardItem(ItemType.IRON_BLOCK, 16))))
                }
            )
        )

        add(
            skillLevel(
                skill = this@WoodcuttingSkillImpl,
                level = 20,
                rewards = {
                    add(LevelItemRewards(objectListOf(potionReward(
                        name = "Haste Potion",
                        color = 16701501,
                        effectType = PotionEffectType.HASTE,
                        amplifier = 9,
                        duration = 24000
                    ))))
                }
            )
        )

        for (level in 21..50) {
            add(
                skillLevel(
                    skill = this@WoodcuttingSkillImpl,
                    level = level,
                    rewards = {
                        add(
                            LumberjackUpgradeLevelReward(
                                WoodcuttingAbilityListener.getLumberjackCooldownReduction(
                                    level
                                )
                            )
                        )

                        when (level) {
                            30 -> add(LevelItemRewards(objectListOf(enchantedBook(
                                enchantment = surfEnchantment("soulbound"),
                                level = 1
                            ))))
                            40 -> add(LevelItemRewards(objectListOf(enchantedBook(
                                enchantment = Enchantment.EFFICIENCY,
                                level = 6,
                                special = true
                            ))))
                            50 -> add(LevelItemRewards(objectListOf(enchantedBook(
                                enchantment = Enchantment.EFFICIENCY,
                                level = 7,
                                special = true
                            ))))
                        }
                    }
                ))
        }
    }.toObjectList()
}