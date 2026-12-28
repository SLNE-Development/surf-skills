package dev.slne.surf.skill.api.paper

import dev.slne.surf.skill.api.common.InternalSkillApi
import dev.slne.surf.skill.api.common.curve.ExperienceCurve
import dev.slne.surf.skill.api.paper.experience.SkillExperience
import dev.slne.surf.skill.api.paper.level.SkillLevel
import it.unimi.dsi.fastutil.objects.ObjectList
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
import org.jetbrains.annotations.Unmodifiable
import java.util.*

interface Skill : ComponentLike {
    val name: String
    val niceName: String
    val material: ItemType

    val experienceCurve: ExperienceCurve
    val baseExperience: Int
    val maxExperience: Int
    val maxLevel: Int
    val active: Boolean

    /** The skill's name rendered in [language] (`de`, `en`). */
    fun displayName(language: String): Component

    /** The title of the skill's level menu rendered in [language]. */
    fun menuTitle(language: String): Component

    fun getLevels(): ObjectList<SkillLevel>
    fun displayItemStack(progress: SkillExperience, language: String): ItemStack

    suspend fun awardLevelUpRewards(uuid: UUID, level: Int)

    @InternalSkillApi
    val listeners: @Unmodifiable ObjectList<Listener>

    @InternalSkillApi
    fun registerListeners()

    companion object {
        const val BASE_EXPERIENCE = 100
        const val MAX_SKILL_LEVEL = 50
        const val MAX_EXPERIENCE = 5_000_000
    }
}
