package dev.slne.surf.skill.paper.menu.settings

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.header
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.mutableState
import dev.slne.surf.api.paper.inventory.framework.view.state.set
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.core.paper.settings.SettingsHook
import dev.slne.surf.skill.paper.plugin
import org.bukkit.Material
import org.bukkit.entity.Player

/**
 * The four toggles of the menu; the texts are `skills.settings.<key>.name`, `.enabled` and
 * `.disabled`.
 */
private const val GAIN_XP_SOUND = "gain-xp-sound"
private const val GAIN_XP_MESSAGES = "gain-xp-messages"
private const val LEVEL_UP_SOUND = "level-up-sound"
private const val LEVEL_UP_MESSAGES = "level-up-messages"

val skillSettingsView: AbstractSurfView = surfView("Einstellungen") {
    val aState = mutableState(false)
    val bState = mutableState(false)
    val cState = mutableState(false)
    val dState = mutableState(false)

    val aInitialState = mutableState(false)
    val bInitialState = mutableState(false)
    val cInitialState = mutableState(false)
    val dInitialState = mutableState(false)

    settings {
        rows(3)
        cancelAllInteractions()
    }

    containerDefaults {
        blockRow(1)
        blockRow(2, exemptColumns = intArrayOf(1, 3, 5, 7))
        blockRow(3)
    }

    onInit {
        layout(
            "         ",
            " A D B C ",
            "         "
        )
    }

    onOpen {
        modifyContainer {
            header(SurfTranslationsApi.translate(player, "skills.settings.title"))
        }
    }

    onFirstRender {
        val language = SurfTranslationsApi.language(player)

        aInitialState[this] = SettingsHook.hasGainXpSoundEnabled(this.player.uniqueId)
        bInitialState[this] = SettingsHook.hasLevelUpSoundsEnabled(this.player.uniqueId)
        cInitialState[this] = SettingsHook.hasLevelUpMessagesEnabled(this.player.uniqueId)
        dInitialState[this] = SettingsHook.hasGainXpMessagesEnabled(this.player.uniqueId)

        aState[this] = aInitialState[this]
        bState[this] = bInitialState[this]
        cState[this] = cInitialState[this]
        dState[this] = dInitialState[this]

        layoutSlot('A').renderWith { settingItem(GAIN_XP_SOUND, aState[this], language) }
            .onClick { click ->
                aState[click] = !aState[click]
                update()

                sendToggled(this.player, GAIN_XP_SOUND, aState[click])
            }

        layoutSlot('B').renderWith { settingItem(LEVEL_UP_SOUND, bState[this], language) }
            .onClick { click ->
                bState[click] = !bState[click]
                update()

                sendToggled(this.player, LEVEL_UP_SOUND, bState[click])
            }

        layoutSlot('C').renderWith { settingItem(LEVEL_UP_MESSAGES, cState[this], language) }
            .onClick { click ->
                cState[click] = !cState[click]
                update()

                sendToggled(this.player, LEVEL_UP_MESSAGES, cState[click])
            }

        layoutSlot('D').renderWith { settingItem(GAIN_XP_MESSAGES, dState[this], language) }
            .onClick { click ->
                dState[click] = !dState[click]
                update()

                sendToggled(this.player, GAIN_XP_MESSAGES, dState[click])
            }
    }

    onClose {
        val playerUuid = this.player.uniqueId

        val aState = aState[this]
        val bState = bState[this]
        val cState = cState[this]
        val dState = dState[this]

        val aInitialState = aInitialState[this]
        val bInitialState = bInitialState[this]
        val cInitialState = cInitialState[this]
        val dInitialState = dInitialState[this]

        plugin.launch {
            if (aState != aInitialState) {
                SettingsHook.setGainXpSoundEnabled(playerUuid, aState)
            }

            if (bState != bInitialState) {
                SettingsHook.setLevelUpSoundsEnabled(playerUuid, bState)
            }

            if (cState != cInitialState) {
                SettingsHook.setLevelUpMessagesEnabled(playerUuid, cState)
            }

            if (dState != dInitialState) {
                SettingsHook.setGainXpMessagesEnabled(playerUuid, dState)
            }
        }
    }
}

private fun sendToggled(player: Player, setting: String, enabled: Boolean) =
    SurfTranslationsApi.sendTranslated(
        player,
        "skills.settings.$setting.${if (enabled) "enabled" else "disabled"}"
    )

private fun settingItem(setting: String, enabled: Boolean, language: String) =
    buildItem(if (enabled) Material.LIME_CANDLE else Material.RED_CANDLE) {
        displayName(SurfTranslationsApi.translate(language, "skills.settings.$setting.name"))

        buildLore {
            emptyLine()
            +SurfTranslationsApi.translate(
                language,
                if (enabled) "skills.settings.state-enabled" else "skills.settings.state-disabled"
            )
        }
    }
