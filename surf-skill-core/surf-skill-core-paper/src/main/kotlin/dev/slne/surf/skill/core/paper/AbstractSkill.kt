package dev.slne.surf.skill.core.paper

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.core.messages.adventure.sendText
import dev.slne.surf.api.core.util.freeze
import dev.slne.surf.api.core.util.mutableObjectListOf
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.api.paper.extensions.server
import dev.slne.surf.api.paper.util.BukkitSound
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.common.InternalSkillApi
import dev.slne.surf.skill.api.common.curve.ExperienceCurve
import dev.slne.surf.skill.api.common.curve.curves.StaticExperienceCurve
import dev.slne.surf.skill.api.paper.Skill
import dev.slne.surf.skill.api.paper.SkillInstance
import dev.slne.surf.skill.api.paper.experience.SkillExperience
import dev.slne.surf.skill.api.paper.level.SkillLevel
import dev.slne.surf.skill.core.paper.ability.SkillAbility
import dev.slne.surf.skill.core.paper.level.EmptySkillLevel
import dev.slne.surf.skill.core.paper.settings.SettingsHook
import dev.slne.surf.skill.core.paper.settings.hasSettingsApi
import it.unimi.dsi.fastutil.objects.ObjectList
import kotlinx.coroutines.withContext
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemType
import java.util.*

/**
 * Base of every skill. Its texts are the keys `skills.skill.<name>.name`, `.menu-title` and
 * `.lore-1` … `.lore-<loreLines>` (namespace `skills`).
 */
@OptIn(InternalSkillApi::class)
abstract class AbstractSkill(
    override val name: String,
    override val niceName: String = name,
    override val material: ItemType,
    private val loreLines: Int = 0,
    override val baseExperience: Int = Skill.BASE_EXPERIENCE,
    override val maxLevel: Int = Skill.MAX_SKILL_LEVEL,
    override val maxExperience: Int = Skill.MAX_EXPERIENCE,
    override val active: Boolean = true,
    override val experienceCurve: ExperienceCurve = StaticExperienceCurve(),
    listeners: ObjectList<Listener> = objectListOf(),
    val abilities: ObjectList<SkillAbility> = objectListOf()
) : Skill {
    private val _listeners = mutableObjectListOf<Listener>(listeners)
    override val listeners get() = _listeners.freeze()

    private val textKey = "skills.skill.$name"

    override fun displayName(language: String): Component =
        SurfTranslationsApi.translate(language, "$textKey.name")

    override fun menuTitle(language: String): Component =
        SurfTranslationsApi.translate(language, "$textKey.menu-title")

    open fun getExtraLevels(): ObjectList<SkillLevel> {
        return objectListOf()
    }

    override suspend fun awardLevelUpRewards(uuid: UUID, level: Int) {
        val player = server.getPlayer(uuid) ?: return
        val levelRewards = getLevels().firstOrNull { it.level == level }?.rewards ?: objectListOf()

        val activeAbilities = abilities.filter { it.isActiveAtLevel(level) }

        if (hasSettingsApi() && SettingsHook.hasLevelUpMessagesEnabled(uuid)) {
            val language = SurfTranslationsApi.language(player)
            fun text(key: String, vararg placeholders: Pair<String, Any?>) =
                SurfTranslationsApi.translate(language, key, *placeholders)

            player.sendText {
                appendInfoPrefix()
                append(text("skills.levelup.banner"))

                appendNewInfoPrefixedLine()

                appendNewInfoPrefixedLine()
                append(
                    text(
                        "skills.levelup.reached",
                        "level" to level,
                        "skill" to this@AbstractSkill.displayName(language)
                    )
                )

                if (activeAbilities.isNotEmpty()) {
                    appendNewInfoPrefixedLine()
                    appendNewInfoPrefixedLine()
                    append(text("skills.levelup.abilities"))

                    activeAbilities.forEach { ability ->
                        appendNewInfoPrefixedLine()
                        info("  - ")
                        append(ability.levelUpValue(level, language))
                    }
                }

                if (levelRewards.isNotEmpty()) {
                    appendNewInfoPrefixedLine()
                    appendNewInfoPrefixedLine()
                    append(text("skills.levelup.rewards"))

                    levelRewards.forEach { reward ->
                        appendNewInfoPrefixedLine()
                        info("  - ")
                        append(reward.displayName(language))

                        val descriptionLines =
                            LoreBuilder().apply { reward.describe(this, language) }.build()
                        descriptionLines.forEach { descriptionLine ->
                            appendNewInfoPrefixedLine()
                            spacer("  ")
                            append(descriptionLine)
                        }
                    }
                }

                appendNewInfoPrefixedLine()

                appendNewInfoPrefixedLine()
                append(text("skills.levelup.banner"))
            }
        }

        if (hasSettingsApi() && SettingsHook.hasLevelUpSoundsEnabled(uuid)) {
            player.playSound(true) {
                type(BukkitSound.ENTITY_PLAYER_LEVELUP)
                source(Sound.Source.AMBIENT)
                volume(.5f)
                pitch(.25f)
            }

            player.playSound(true) {
                type(BukkitSound.ENTITY_FIREWORK_ROCKET_BLAST)
                source(Sound.Source.AMBIENT)
                volume(.5f)
            }

            player.playSound(true) {
                type(BukkitSound.ENTITY_FIREWORK_ROCKET_TWINKLE)
                source(Sound.Source.AMBIENT)
                volume(.5f)
            }
        }

        if (levelRewards.isEmpty()) {
            return
        }

        withContext(SkillInstance.entityDispatcher(player)) {
            levelRewards.forEach { it.grant(player) }
        }
    }

    override fun getLevels(): ObjectList<SkillLevel> {
        val levels = mutableObjectListOf<SkillLevel>()
        val extra = getExtraLevels()

        for (level in 1..maxLevel) {
            val skillLevel = extra.firstOrNull { it.level == level } ?: EmptySkillLevel(
                skill = this,
                level = level
            )

            levels.add(skillLevel)
        }

        return levels
    }

    override fun displayItemStack(progress: SkillExperience, language: String) = buildItem(material) {
        fun text(key: String, vararg placeholders: Pair<String, Any?>) =
            SurfTranslationsApi.translate(language, key, *placeholders)

        displayName(this@AbstractSkill.displayName(language))

        val experience = progress.currentExperience
        val currentLevel = experienceCurve.getLevelForExperience(experience)

        buildLore {
            for (index in 1..loreLines) {
                +text("$textKey.lore-$index")
            }
            emptyLine()

            +text("skills.item.level", "level" to currentLevel - 1)

            if (abilities.isNotEmpty()) {
                emptyLine()
                +text("skills.item.abilities")

                abilities.forEach { ability ->
                    val isUnlocked = ability.isActiveAtLevel(currentLevel - 1)
                    emptyLine()
                    +text(
                        if (isUnlocked) "skills.item.ability-unlocked" else "skills.item.ability-locked",
                        "ability" to ability.displayName(language),
                        "level" to ability.minLevel
                    )

                    val description = ability.description(language)
                    if (description != null) {
                        line {
                            spacer("  ")
                            append(description)
                        }
                    }
                    if (isUnlocked) {
                        +text(
                            "skills.item.ability-current",
                            "value" to ability.getFormattedValue(currentLevel - 1)
                        )
                    }
                }
            }

            if (!active) {
                emptyLine()
                +text("skills.item.unavailable")
            }
        }
    }

    override fun registerListeners() {
        _listeners.forEach { it.register() }
    }

    /** German, for audiences without a language (console, logs). */
    override fun asComponent() = displayName("de")
}

/**
 * The ability's name and its value at [level] in [language]: the new value marked as new if the
 * ability unlocks at [level], else the change from the previous level.
 */
fun SkillAbility.levelUpValue(level: Int, language: String): Component {
    val newValue = getFormattedValue(level)

    return if (!isActiveAtLevel(level - 1)) {
        SurfTranslationsApi.translate(
            language,
            "skills.ability.value-new",
            "ability" to displayName(language),
            "value" to newValue
        )
    } else {
        SurfTranslationsApi.translate(
            language,
            "skills.ability.value-upgraded",
            "ability" to displayName(language),
            "old" to getFormattedValue(level - 1),
            "new" to newValue
        )
    }
}
