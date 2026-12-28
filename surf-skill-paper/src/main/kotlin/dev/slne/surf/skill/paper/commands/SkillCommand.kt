package dev.slne.surf.skill.paper.commands

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.arguments.AsyncPlayerProfileArgument
import dev.jorel.commandapi.kotlindsl.*
import dev.slne.surf.api.paper.command.executors.anyExecutorSuspend
import dev.slne.surf.api.paper.command.executors.playerExecutorSuspend
import dev.slne.surf.api.paper.command.util.awaitAsyncPlayerProfile
import dev.slne.surf.api.paper.command.util.idOrThrow
import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.skill.api.paper.Skill
import dev.slne.surf.skill.api.paper.player.SkillPlayerManager
import dev.slne.surf.skill.paper.commands.argument.skillArgument
import dev.slne.surf.skill.paper.menu.skillsView
import dev.slne.surf.skill.paper.plugin
import dev.slne.surf.skill.paper.utils.SkillPermissionRegistry
import kotlinx.coroutines.withContext
import net.kyori.adventure.audience.Audience
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer

fun skillCommand() = commandTree("skill") {
    withPermission(SkillPermissionRegistry.COMMAND_SKILL)

    playerExecutor { player, _ ->
        plugin.launch {
            val skillPlayer = SkillPlayerManager.fetchOrCreatePlayer(player.uniqueId)

            withContext(plugin.entityDispatcher(player)) {
                skillsView.open(
                    player, mapOf(
                        "skill_progress" to skillPlayer.experiences,
                        "player_uuid" to player.uniqueId
                    )
                )
            }
        }
    }

    argument(AsyncPlayerProfileArgument("target")) {
        withPermission(SkillPermissionRegistry.COMMAND_SKILL_OTHER)
        playerExecutorSuspend { player, arguments ->
            val target =
                Bukkit.getOfflinePlayer(arguments.awaitAsyncPlayerProfile("target").idOrThrow())

            if (!target.hasPlayedBefore()) {
                SurfTranslationsApi.sendTranslated(player, "skills.command.never-played")
                return@playerExecutorSuspend
            }

            val skillPlayer = SkillPlayerManager.fetchOrCreatePlayer(target.uniqueId)

            withContext(plugin.entityDispatcher(player)) {
                skillsView.open(
                    player, mapOf(
                        "skill_progress" to skillPlayer.experiences,
                        "player_uuid" to target.uniqueId
                    )
                )
            }
        }
    }

    literalArgument("#admin") {
        withPermission(SkillPermissionRegistry.COMMAND_SKILL_ADMIN)
        argument(AsyncPlayerProfileArgument("target")) {
            skillArgument("skill") {
                literalArgument("setLevel") {
                    integerArgument("level") {
                        anyExecutorSuspend { sender, arguments ->
                            val target = Bukkit.getOfflinePlayer(
                                arguments.awaitAsyncPlayerProfile("target").idOrThrow()
                            )
                            val skill: Skill by arguments
                            val level: Int by arguments

                            if (!target.hasPlayedBefore()) {
                                SurfTranslationsApi.sendTranslated(sender, "skills.command.never-played")
                                return@anyExecutorSuspend
                            }

                            val skillPlayer =
                                SkillPlayerManager.fetchOrCreatePlayer(target.uniqueId)

                            skillPlayer.incrementExperience(
                                skill::class,
                                skill.experienceCurve.getTotalExperienceForLevel(level) - skillPlayer.experiences.filter { it.skill == skill }
                                    .sumOf { it.currentExperience })

                            sendLevelSet(sender, skill, target, level)
                        }
                    }
                }

                literalArgument("setBeforeLevel") {
                    integerArgument("level") {
                        anyExecutorSuspend { sender, arguments ->
                            val target = Bukkit.getOfflinePlayer(
                                arguments.awaitAsyncPlayerProfile("target").idOrThrow()
                            )
                            val skill: Skill by arguments
                            val level: Int by arguments

                            if (!target.hasPlayedBefore()) {
                                SurfTranslationsApi.sendTranslated(sender, "skills.command.never-played")
                                return@anyExecutorSuspend
                            }

                            val skillPlayer =
                                SkillPlayerManager.fetchOrCreatePlayer(target.uniqueId)

                            skillPlayer.incrementExperience(
                                skill::class,
                                skill.experienceCurve.getTotalExperienceForLevel(level) - 1 - skillPlayer.experiences.filter { it.skill == skill }
                                    .sumOf { it.currentExperience })

                            sendLevelSet(sender, skill, target, level - 1)
                        }
                    }
                }

                literalArgument("setExperience") {
                    integerArgument("experience") {
                        anyExecutorSuspend { sender, arguments ->
                            val target = Bukkit.getOfflinePlayer(
                                arguments.awaitAsyncPlayerProfile("target").idOrThrow()
                            )
                            val skill: Skill by arguments
                            val experience: Int by arguments

                            if (!target.hasPlayedBefore()) {
                                SurfTranslationsApi.sendTranslated(sender, "skills.command.never-played")
                                return@anyExecutorSuspend
                            }

                            val skillPlayer =
                                SkillPlayerManager.fetchOrCreatePlayer(target.uniqueId)

                            skillPlayer.incrementExperience(
                                skill::class,
                                experience - skillPlayer.experiences.filter { it.skill == skill }
                                    .sumOf { it.currentExperience })

                            val language = SurfTranslationsApi.language(sender)
                            SurfTranslationsApi.sendTranslated(
                                sender,
                                language,
                                "skills.command.experience-set",
                                "skill" to skill.displayName(language),
                                "player" to target.nameOrUuid(),
                                "experience" to experience
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sendLevelSet(sender: Audience, skill: Skill, target: OfflinePlayer, level: Int) {
    val language = SurfTranslationsApi.language(sender)
    SurfTranslationsApi.sendTranslated(
        sender,
        language,
        "skills.command.level-set",
        "skill" to skill.displayName(language),
        "player" to target.nameOrUuid(),
        "level" to level
    )
}

private fun OfflinePlayer.nameOrUuid() =name ?: uniqueId.toString()
