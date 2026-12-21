package com.lerdorf.kimetsunoyaibamultiplayer.quest;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.SwampDemonArt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuestGroupRegistry {
    private static final Map<String, QuestGroupDefinition> GROUPS = new LinkedHashMap<>();
    private static final ResourceLocation VILLAGE_SWAMP = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "village_swamp");
    private static final ResourceLocation HOUSE_TAMAYO =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "tamayo_house");
    private static final ResourceLocation SWAMP_DEMON_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "swamp_demon");
    private static final ResourceLocation SWAMP_DOMAIN_DIM = ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "swamp_domain");

    static {
        register(new QuestGroupDefinition(
            "cruel",
            "Cruel",
            "The demon slayer main story arc. These are your missions.",
            Set.of(PlayerRole.DEMON_SLAYER, PlayerRole.DEMON_SLAYER_IN_TRAINING),
                List.of(
                new QuestStageDefinition(
                    "kidnappers_bog",
                    "Mission No.1 - Kidnapper's Bog",
                    "Investigate the kidnappings in Northwest Town.",
                    List.of(
                        // Step 1: Travel to swamp village structure
                        QuestStepDefinition.builder(
                                "enter_village_swamp",
                                "Reach Kidnapper's Bog",
                                "Enter the swamp village structure.",
                                QuestStepType.ENTER_STRUCTURE
                            )
                            .targetId(VILLAGE_SWAMP)
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§7You've received word of disappearances near a swamp village."));
                                player.sendSystemMessage(Component.literal("§7Find the village and investigate."));
                                QuestScenarioActions.storeCurrentStructureCenter(player, context);
                            })
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestStructure(player.serverLevel(), player.blockPosition(), VILLAGE_SWAMP))
                            .build(),

                        // Step 2: Talk to Kazumi (with delayed dialog, standing still, then walking)
                        QuestStepDefinition.builder(
                                "talk_to_kazumi",
                                "Find Kazumi",
                                "Find and speak with Kazumi inside the village.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("kazumi")
                            .onStart((player, context) -> {
                                QuestScenarioActions.ensureKazumiSpawned(player, context);
                                player.sendSystemMessage(Component.literal("§7A distraught villager is looking for a Demon Slayer."));
                            })
                            .onTick((player, context) -> {
                                // Check if player is near Kazumi and has interacted
                                if (!player.getPersistentData().getBoolean("KnYKazumiDialogStarted")) {
                                    // Wait for player to get near Kazumi to trigger dialog
                                    BlockPos kazumiPos = QuestScenarioActions.findNearestQuestEntity(player, "kazumi", 10.0D);
                                    if (kazumiPos != null && player.blockPosition().distSqr(kazumiPos) < 64.0D) {
                                        player.getPersistentData().putBoolean("KnYKazumiDialogStarted", true);
                                        QuestScenarioActions.makeKazumiLookAtPlayer(player);
                                        QuestScenarioActions.sendDelayedMessages(player, List.of(
                                            Component.literal("§6[Kazumi] §fY-you're a Demon Slayer... right?"),
                                            Component.literal("§6[Kazumi] §fPlease... you have to help me!"),
                                            Component.literal("§6[Kazumi] §fMy fiancée, Satoko... she disappeared last night... right before my eyes!"),
                                            Component.literal("§6[Kazumi] §fI'll take you to where it happened... maybe you can find something I missed.")
                                        ), 60); // 3 seconds between each message
                                    }
                                } else if (player.getPersistentData().getBoolean("KnYKazumiDialogStarted")
                                    && !player.getPersistentData().getBoolean("KnYKazumiWalking")) {
                                    // After dialog finishes (give time for last message), make Kazumi walk
                                    long dialogStartTick = player.getPersistentData().getLong("KnYKazumiDialogStartTick");
                                    long currentTick = player.level().getGameTime();
                                    // 4 messages * 60 ticks delay + initial = ~240 ticks (12 seconds) for all dialog
                                    if (currentTick >= dialogStartTick + 280L) {
                                        player.getPersistentData().putBoolean("KnYKazumiWalking", true);
                                        QuestScenarioActions.makeKazumiWalkToRandomSpot(player, context);
                                    }
                                }
                                
                                // Continuously update Kazumi's pathfinding
                                if (player.getPersistentData().getBoolean("KnYKazumiWalking")) {
                                    QuestScenarioActions.tickKazumiPathing(player, context);
                                }
                            })
                            .customCheck((player, context) -> {
                                // Complete when player is within 10 blocks of Kazumi's target spot
                                return player.getPersistentData().getBoolean("KnYKazumiWalking")
                                    && QuestScenarioActions.isKazumiNearTarget(player, 10.0D);
                            })
                            .onComplete((player, context) -> {
                                QuestScenarioActions.sendDelayedMessages(player, List.of(
                                    Component.literal("§6[Kazumi] §fThis is where she was taken..."),
                                    Component.literal("§6[Kazumi] §fPlease... bring her back...")
                                ), 50);
                                // Clean up tracking flags
                                player.getPersistentData().remove("KnYKazumiDialogStarted");
                                player.getPersistentData().remove("KnYKazumiWalking");
                                player.getPersistentData().remove("KnYKazumiDialogStartTick");
                            })
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestQuestEntity(player, "kazumi", 400.0D))
                            .build(),

                        // Step 3: Wait for night
                        QuestStepDefinition.builder(
                                "wait_for_night",
                                "Wait for Nightfall",
                                "Remain in the area until night arrives.",
                                QuestStepType.WAIT_FOR_NIGHT
                            )
                            .onStart((player, context) -> {
                                QuestScenarioActions.markKidnappersBogActive(player, context);
                                player.sendSystemMessage(Component.literal("§7The village grows tense. Wait until nightfall."));
                            })
                            .build(),

                        // Step 4: Encounter the Swamp Demon (spawns in village, dialog, then enters swamp domain to find bow)
                        QuestStepDefinition.builder(
                                "encounter_swamp_demon",
                                "Confront the Swamp Demon",
                                "Face the demon Numa in the swamp village and enter the swamp domain.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("swamp_demon_kidnappers_bog")
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§7A dark presence stirs. The swamp demon reveals itself."));
                                // Spawn encounter dialogue with delays
                                QuestScenarioActions.sendDelayedMessages(player, List.of(
                                    Component.literal("§c[Numa] §fHeh... another one has come to be devoured..."),
                                    Component.literal("§c[Numa] §fYou Demon Slayers are always so predictable...")
                                ), 60);
                                // Spawn the swamp demon near the player
                                QuestScenarioActions.spawnSwampDemonEncounter(player, context);
                            })
                            .onTick((player, context) -> {
                                // Check if player has entered the swamp domain (the swamp demon will send them there)
                                if (player.level().dimension().equals(SwampDemonArt.SWAMP_DOMAIN_LEVEL)) {
                                    player.getPersistentData().putBoolean("KnYEnteredSwampDomain", true);
                                }
                            })
                            .customCheck((player, context) -> {
                                // Complete when player enters the swamp domain
                                return player.getPersistentData().getBoolean("KnYEnteredSwampDomain");
                            })
                            .onComplete((player, context) -> {
                                // Dialog when entering the swamp domain
                                QuestScenarioActions.sendSwampDomainDialogue(player);
                            })
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestQuestEntity(player, "swamp_demon_kidnappers_bog", 256.0D))
                            .build(),

                        // Step 5: Kill the Swamp Demon wearing Satoko's bow in the swamp domain
                        QuestStepDefinition.builder(
                                "kill_swamp_demon",
                                "Retrieve Satoko's Bow",
                                "Kill the swamp demon clone wearing Satoko's bow in the swamp domain.",
                                QuestStepType.KILL_ENTITY
                            )
                            .targetKey("swamp_demon_kidnappers_bog_satoko")
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§cOne of the clones wears Satoko's bow! Kill it!"));
                            })
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestQuestEntity(player, "swamp_demon_kidnappers_bog_satoko", 256.0D))
                            .build(),

                        // Step 6: Return to Kazumi with Satoko's Bow
                        QuestStepDefinition.builder(
                                "return_to_kazumi",
                                "Return to Kazumi",
                                "Bring Satoko's bow back to Kazumi.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("kazumi")
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§7The swamp domain fades. Return to Kazumi with what you found."));
                                QuestScenarioActions.removeKidnappersBogSwampDemonResistanceNear(player, 256.0D);
                                // Ensure Kazumi is respawned for return
                                QuestScenarioActions.ensureKazumiSpawned(player, context);
                            })
                            .onTick((player, context) -> {
                                // Check if player is near Kazumi
                                BlockPos kazumiPos = QuestScenarioActions.findNearestQuestEntity(player, "kazumi", 10.0D);
                                if (kazumiPos != null && player.blockPosition().distSqr(kazumiPos) < 100.0D) {
                                    if (!player.getPersistentData().getBoolean("KnYKazumiReturnDialogStarted")) {
                                        player.getPersistentData().putBoolean("KnYKazumiReturnDialogStarted", true);
                                        QuestScenarioActions.sendDelayedMessages(player, List.of(
                                            Component.literal("§6[Kazumi] §fYou're back...! Did you find her?!")
                                        ), 40);
                                    }
                                }
                            })
                            .customCheck((player, context) -> {
                                // Complete when player has bow, dialog started, and is near Kazumi
                                if (!QuestScenarioActions.hasSatokosBow(player, context)) return false;
                                if (!player.getPersistentData().getBoolean("KnYKazumiReturnDialogStarted")) return false;
                                if (QuestScenarioActions.isKidnappersBogMainSwampDemonAliveNear(player, player, 512.0D)) return false;
                                BlockPos kazumiPos = QuestScenarioActions.findNearestQuestEntity(player, "kazumi", 10.0D);
                                return kazumiPos != null && player.blockPosition().distSqr(kazumiPos) < 100.0D;
                            })
                            .onComplete((player, context) -> {
                                QuestScenarioActions.giveSatokosBowToKazumi(player, context);
                                player.getPersistentData().remove("KnYKazumiReturnDialogStarted");
                            })
                            .markerResolver((player, context) -> {
                                // Check if player is back in overworld first, then find Kazumi
                                BlockPos kazumiPos = QuestScenarioActions.findNearestQuestEntity(player, "kazumi", 400.0D);
                                if (kazumiPos != null) {
                                    return kazumiPos;
                                }
                                // Otherwise point to structure center
                                return QuestScenarioActions.getStoredStructureCenter(player);
                            })
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(50)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "yen"), 10)
                ),
                new QuestStageDefinition(
                    "asakusa",
                    "Mission No.2 - Asakusa",
                    "Visit Tamayo's House and defend Tamayo and Yushiro from Muzan's assassins.",
                    List.of(
                        QuestStepDefinition.builder(
                                "enter_tamayo_house",
                                "Travel to Tamayo's House",
                                "Find the demon doctor Tamayo at her hidden house.",
                                QuestStepType.CUSTOM
                            )
                            .targetId(HOUSE_TAMAYO)
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§6[Kasugai Crow] §fYour Kasugai Crow has received new orders."));
                                player.sendSystemMessage(Component.literal("§6[Kasugai Crow] §fA demon doctor named Tamayo wishes to speak with Demon Slayers."));
                            })
                            .onComplete(QuestScenarioActions::storeTamayoHouseContext)
                            .customCheck(QuestScenarioActions::hasReachedTamayoEntrance)
                            .markerResolver((player, context) ->
                                QuestScenarioActions.resolveTamayoTravelMarker(player, context))
                            .build(),

                        QuestStepDefinition.builder(
                                "meet_tamayo_and_yushiro",
                                "Speak with Tamayo",
                                "Meet Tamayo and Yushiro in the living room of Tamayo's House.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> {
                                QuestScenarioActions.storeTamayoHouseContext(player, context);
                                QuestScenarioActions.resetTamayoReceptionDialogue(player);
                                QuestScenarioActions.ensureTamayoAndYushiroAtReception(player, context);
                            })
                            .onTick(QuestScenarioActions::ensureTamayoAndYushiroAtReception)
                            .customCheck(QuestScenarioActions::isTamayoReceptionReady)
                            .onComplete(QuestScenarioActions::sendTamayoReceptionDialogue)
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findTamayoHouseMarker(player, "living_room"))
                            .build(),

                        QuestStepDefinition.builder(
                                "visit_tamayo_basement",
                                "Visit Tamayo's Basement",
                                "Follow Tamayo and Yushiro to the basement laboratory.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> {
                                QuestScenarioActions.storeTamayoHouseContext(player, context);
                                QuestScenarioActions.beginTamayoBasementVisit(player, context);
                            })
                            .onTick(QuestScenarioActions::tickTamayoBasementBriefing)
                            .customCheck(QuestScenarioActions::isTamayoBasementReady)
                            .markerResolver((player, context) ->
                                QuestScenarioActions.tamayoBasementMarker(player))
                            .build(),

                        QuestStepDefinition.builder(
                                "learn_demon_medicine",
                                "Learn About Demon Medicine",
                                "Listen to Tamayo explain her research into demon blood.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(QuestScenarioActions::startTamayoMedicineDialogue)
                            .onTick((player, context) -> {
                                QuestScenarioActions.tickTamayoBasementBriefing(player, context);
                                QuestScenarioActions.startTamayoMedicineDialogue(player, context);
                            })
                            .customCheck(QuestScenarioActions::isTamayoMedicineDialogueComplete)
                            .onComplete(QuestScenarioActions::completeTamayoMedicineDialogue)
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findTamayoHouseMarker(player, "basement"))
                            .build(),

                        QuestStepDefinition.builder(
                                "return_to_tamayo_house_entrance",
                                "Return Upstairs",
                                "Return with Tamayo and Yushiro before the intruders arrive.",
                                QuestStepType.CUSTOM
                            )
                            .requiredTimeOfDay(false)
                            .onStart(QuestScenarioActions::tickTamayoReturnToReception)
                            .onTick(QuestScenarioActions::tickTamayoReturnToReception)
                            .customCheck(QuestScenarioActions::isTamayoReturnReady)
                            .markerResolver((player, context) ->
                                QuestScenarioActions.tamayoReturnMarker(player))
                            .build(),

                        QuestStepDefinition.builder(
                                "defeat_susamaru_and_yahaba",
                                "Defend Tamayo and Yushiro",
                                "Defeat Susamaru and Yahaba before Tamayo is slain.",
                                QuestStepType.CUSTOM
                            )
                            .requiredTimeOfDay(false)
                            .onStart(QuestScenarioActions::startSusamaruYahabaAttack)
                            .onTick(QuestScenarioActions::tickSusamaruYahabaAttack)
                            .customCheck(QuestScenarioActions::areSusamaruAndYahabaDefeated)
                            .onComplete(QuestScenarioActions::sendTamayoHouseVictoryDialogue)
                            .markerResolver(QuestScenarioActions::findNearestTamayoHouseEnemy)
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(75)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "yen"), 20)
                ),
                new QuestStageDefinition(
                    "tsuzumi_mansion",
                    "Mission No.3 - Tsuzumi Mansion",
                    "Enter the rotating mansion, defeat the demons in every room, and defeat Kyogai.",
                    List.of(
                        QuestStepDefinition.builder(
                                "meet_zenitsu",
                                "Meet Zenitsu",
                                "Find Zenitsu crying outside the Tsuzumi Mansion.",
                                QuestStepType.CUSTOM
                            )
                             .targetId(ResourceLocation.fromNamespaceAndPath(
                                 KimetsunoyaibaMultiplayer.MODID, "tsuzumi_mansion"))
                             .targetKey(TsuzumiMansionScenario.ZENITSU_TAG)
                            .onStart(TsuzumiMansionScenario::startStage)
                            .onTick(TsuzumiMansionScenario::tickApproachMansion)
                            .customCheck(TsuzumiMansionScenario::hasMetZenitsu)
                            .markerResolver(TsuzumiMansionScenario::resolveZenitsuMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "meet_tsuzumi_children",
                                "Meet the Children",
                                "Meet Teruko and Shoichi outside the mansion and learn what happened to Kiyoshi.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::startChildrenScene)
                            .onTick(TsuzumiMansionScenario::tickChildrenScene)
                            .customCheck(TsuzumiMansionScenario::hasReachedOutside)
                            .markerResolver(TsuzumiMansionScenario::resolveOutsideMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "find_tsuzumi_demon",
                                "Find the Demon",
                                "Follow the mansion's shifting halls to find the demon.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::startFindDemon)
                            .onTick(TsuzumiMansionScenario::tickFindDemon)
                            .customCheck(TsuzumiMansionScenario::hasReachedKyogaiRoom)
                            .markerResolver(TsuzumiMansionScenario::resolveFindDemonMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "kyogai_first_encounter",
                                "Confront Kyogai",
                                "Confront Kyogai and survive the first battle.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::startKyogaiEncounter)
                            .onTick(TsuzumiMansionScenario::tickKyogaiEncounter)
                            .customCheck(TsuzumiMansionScenario::hasKyogaiReachedPhaseTwo)
                            .markerResolver(TsuzumiMansionScenario::resolveKyogaiMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rescue_kiyoshi",
                                "Rescue Kiyoshi",
                                "Find Kiyoshi and Teruko after Kyogai changes the mansion.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::startKiyoshiScene)
                            .onTick(TsuzumiMansionScenario::tickKiyoshiScene)
                            .customCheck(TsuzumiMansionScenario::hasFinishedKiyoshiScene)
                            .markerResolver(TsuzumiMansionScenario::resolveKiyoshiMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "return_to_kyogai",
                                "Return to Kyogai",
                                "Navigate through the upper halls and return to Kyogai.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::startReturnToKyogai)
                            .onTick(TsuzumiMansionScenario::tickReturnToKyogai)
                            .customCheck(TsuzumiMansionScenario::hasReturnedToKyogai)
                            .markerResolver(TsuzumiMansionScenario::resolveReturnToKyogaiMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "defeat_kyogai",
                                "Defeat Kyogai",
                                "Find Kyogai inside the mansion and defeat him.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(TsuzumiMansionScenario::spawnKyogai)
                            .onTick(TsuzumiMansionScenario::tickKyogaiCombat)
                            .customCheck(TsuzumiMansionScenario::isKyogaiDefeated)
                            .markerResolver(TsuzumiMansionScenario::resolveKyogaiMarker)
                            .build(),
                         QuestStepDefinition.builder(
                                 "escape_tsuzumi_mansion",
                                "Rescue the Children",
                                "Leave the mansion with the children and meet Zenitsu and Inosuke outside.",
                                QuestStepType.CUSTOM
                            )
                             .onStart(TsuzumiMansionScenario::startEscape)
                             .onTick(TsuzumiMansionScenario::tickEscape)
                             .onComplete(TsuzumiMansionScenario::finishEscape)
                             .customCheck(TsuzumiMansionScenario::hasReachedOutside)
                            .markerResolver(TsuzumiMansionScenario::resolveEscapeMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "travel_to_wisteria_house",
                                "Travel to the Wisteria House",
                                "Travel with Zenitsu and Inosuke to the nearest Wisteria House.",
                                QuestStepType.CUSTOM
                            )
                             .targetId(ResourceLocation.fromNamespaceAndPath(
                                  KimetsunoyaibaMultiplayer.MODID, "wisteria_house"))
                             .onStart(TsuzumiMansionScenario::startWisteriaHouse)
                             .onTick(TsuzumiMansionScenario::tickWisteriaHouse)
                             .customCheck(TsuzumiMansionScenario::hasReachedWisteriaEntrance)
                             .markerResolver(TsuzumiMansionScenario::resolveWisteriaHouseMarker)
                             .build()
                    ),
                     new QuestRewardDefinition().experiencePoints(100)
                 ),
                  new QuestStageDefinition(
                      "mount_natagumo",
                      "Mission No.4 - Mount Natagumo",
                      "Travel to Mount Natagumo and investigate the demon slayer crisis.",
                      List.of(
                          QuestStepDefinition.builder(
                                  "meet_tanjiro_at_wisteria_house",
                                  "Meet Tanjiro",
                                  "Talk to Tanjiro outside the nearest Wisteria House.",
                                  QuestStepType.CUSTOM
                              )
                              .targetKey("KnYNatagumoTanjiro")
                              .onStart(MountNatagumoScenario::startOpening)
                              .onTick(MountNatagumoScenario::tickOpening)
                              .customCheck(MountNatagumoScenario::hasFinishedOpening)
                              .markerResolver(MountNatagumoScenario::resolveTanjiro)
                              .build(),
                           QuestStepDefinition.builder(
                                   "meet_murata",
                                   "Meet Murata",
                                   "Reach the edge of Mount Natagumo and listen to Murata's warning.",
                                   QuestStepType.CUSTOM
                               )
                               .onStart(MountNatagumoScenario::startMurata)
                               .onTick(MountNatagumoScenario::tickMurata)
                               .customCheck(MountNatagumoScenario::hasFinishedMurata)
                               .onComplete(MountNatagumoScenario::finishMurata)
                               .markerResolver(MountNatagumoScenario::resolveMurata)
                               .build(),
                           QuestStepDefinition.builder(
                                   "reach_headless_puppet_ring",
                                   "Enter the Headless Puppet Ring",
                                   "Navigate to the nearest point within Mount Natagumo's Headless Puppet Ring.",
                                   QuestStepType.CUSTOM
                               )
                               .onStart(MountNatagumoScenario::startHeadlessPuppetEncounter)
                               .onTick(MountNatagumoScenario::tickHeadlessPuppetEncounter)
                                   .customCheck(MountNatagumoScenario::hasDefeatedHeadlessPuppet)
                                   .markerResolver(MountNatagumoScenario::resolveHeadlessBoss)
                               .build(),
                           QuestStepDefinition.builder(
                                   "fight_spider_demon_mother",
                                   "Defeat Spider Demon Mother",
                                   "Enter the Mother Ring and defeat Spider Demon Mother.",
                                   QuestStepType.CUSTOM
                               )
                               .onStart(MountNatagumoScenario::startMotherEncounter)
                               .onTick(MountNatagumoScenario::tickMotherEncounter)
                               .customCheck(MountNatagumoScenario::hasDefeatedMother)
                               .markerResolver(MountNatagumoScenario::resolveMother)
                                .build(),
                            QuestStepDefinition.builder(
                                    "choose_boss_minion_path",
                                    "Climb Mount Natagumo",
                                    "Choose a path through the Boss Minions Ring and defeat at least one Rui family member.",
                                    QuestStepType.CUSTOM
                                )
                                .onStart(MountNatagumoScenario::startBossMinionPath)
                                 .onTick(MountNatagumoScenario::tickBossMinionPath)
                                 .customCheck(MountNatagumoScenario::hasDefeatedBossMinion)
                                 .markerResolver(MountNatagumoScenario::resolveBossMinionPath)
                                 .build(),
                             QuestStepDefinition.builder(
                                     "rui_summit_encounter",
                                     "Confront Rui",
                                     "Reach the summit and confront Rui.",
                                     QuestStepType.CUSTOM
                                 )
                                 .onStart(MountNatagumoScenario::startRuiSummitEncounter)
                                 .onTick(MountNatagumoScenario::tickRuiSummitEncounter)
                                 .customCheck(MountNatagumoScenario::hasFinishedRuiSummitDialogue)
                                 .onComplete(MountNatagumoScenario::releaseRui)
                                 .markerResolver(MountNatagumoScenario::resolveRui)
                                 .build(),
                             QuestStepDefinition.builder(
                                     "fight_rui",
                                     "Defeat Rui",
                                     "Defeat Rui at the summit of Mount Natagumo.",
                                     QuestStepType.CUSTOM
                                 )
                                 .onTick(MountNatagumoScenario::tickRuiFight)
                                  .customCheck(MountNatagumoScenario::hasFinishedRuiOutcome)
                                 .onComplete(MountNatagumoScenario::finishRuiOutcome)
                                 .markerResolver(MountNatagumoScenario::resolveRui)
                                 .build()
                       ),
                      new QuestRewardDefinition()
                  ),
                  new QuestStageDefinition(
                      "mugen_train",
                      "Mission No.5 - Mugen Train",
                      "Mugen Train is currently under development and will be released in the Season 2 update.",
                      List.of(
                          QuestStepDefinition.builder(
                                  "mugen_train_wip",
                                  "Mission No.5 - Mugen Train",
                                  "This mission is a work-in-progress placeholder and is not yet available.",
                                  QuestStepType.CUSTOM
                              )
                              .onStart((player, context) ->
                                  player.sendSystemMessage(Component.literal(
                                      "§eMission No.5 - Mugen Train is currently a WIP placeholder.")))
                              .customCheck((player, context) -> false)
                              .build()
                      ),
                      new QuestRewardDefinition()
                  )
              )
        ));

        register(new QuestGroupDefinition(
            "permanence",
            "Permanence",
            "The demon main story arc.",
            Set.of(PlayerRole.DEMON),
            List.of(
                new QuestStageDefinition(
                    "first_taste_of_blood",
                    "Stage No.1 - First Taste of Blood",
                    "Kill and devour humans to take your first steps as a demon.",
                    List.of(
                        QuestStepDefinition.builder(
                                "eat_human_flesh",
                                "First Taste of Blood",
                                "Kill 10 humans and eat 10 human flesh items in any order.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> player.sendSystemMessage(
                                Component.literal("§cStage No.1 - First Taste of Blood: §fKill 10 humans and eat 10 human flesh items.")))
                            .customCheck((player, context) ->
                                QuestProgressionManager.getPermanenceFirstTasteKillProgress(player) >= 10
                                    && QuestProgressionManager.getPermanenceFirstTasteEatenProgress(player) >= 10)
                            .onComplete((player, context) -> {
                                QuestProgressionManager.markPermanenceFirstTasteCompleted(player);
                                player.sendSystemMessage(Component.literal("§6Stage Complete: §fFirst Taste of Blood"));
                            })
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestVanillaVillage(player.serverLevel(), player.blockPosition()))
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(25)
                ),
                new QuestStageDefinition(
                    "hunger_unending",
                    "Stage No.2 - Hunger Unending",
                    "Find hunting grounds at night and continue feeding without drawing the Corps' attention.",
                    List.of(
                        QuestStepDefinition.builder(
                                "travel_to_village_at_night",
                                "Travel to a Village at Night",
                                "Find nearby hunting grounds after night falls.",
                                QuestStepType.CUSTOM
                            )
                            .requiredTimeOfDay(false)
                            .onStart((player, context) -> {
                                player.sendSystemMessage(Component.literal("§cStage No.2 - Hunger Unending: §fFind a village under cover of night."));
                                player.sendSystemMessage(Component.literal("§7Stay unseen and feed before demon slayers are drawn to your trail."));
                            })
                            .customCheck((player, context) -> QuestScenarioActions.isNearVanillaVillage(player, 64.0D))
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestVanillaVillage(player.serverLevel(), player.blockPosition()))
                            .build(),
                        QuestStepDefinition.builder(
                                "feed_without_detection",
                                "Feed Without Detection",
                                "Kill and eat 10 villagers in their sleep without being detected.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> player.sendSystemMessage(
                                Component.literal("§7The village sleeps. Kill 10 sleeping humans and eat 10 human flesh items.")))
                            .customCheck((player, context) ->
                                QuestProgressionManager.getPermanenceHungerUnendingSleepKillProgress(player) >= 10
                                    && QuestProgressionManager.getPermanenceHungerUnendingEatenProgress(player) >= 10)
                            .onComplete((player, context) ->
                                player.sendSystemMessage(Component.literal("§6Stage Complete: §fHunger Unending")))
                            .markerResolver((player, context) ->
                                QuestScenarioActions.findNearestVanillaVillage(player.serverLevel(), player.blockPosition()))
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(50)
                ),
                new QuestStageDefinition(
                    "slayers_blood",
                    "Stage No.3 - Slayer's Blood",
                    "Learn what makes demon slayers dangerous, then break one.",
                    List.of(
                        QuestStepDefinition.builder(
                                "travel_to_lower_moon_den",
                                "Find a Lower Moon's Den",
                                "Travel to a deep dungeon where a lower moon demon is hiding.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> {
                                QuestScenarioActions.ensureOrochiCompanion(player);
                                player.sendSystemMessage(Component.literal("§6[Orochi] §fThe strength you have shown has drawn the attention of a powerful demon."));
                                player.sendSystemMessage(Component.literal("§cStage No.3 - Slayer's Blood: §fRumors speak of a powerful demon dwelling deep beneath the earth..."));
                            })
                            .onTick((player, context) -> {
                                if (QuestScenarioActions.isInSlayersBloodDungeonCave(player, context)) {
                                    QuestScenarioActions.ensureKamanueSpawned(player, context);
                                }
                            })
                            .customCheck(QuestScenarioActions::isInSlayersBloodDungeonCave)
                            .onComplete((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                player.sendSystemMessage(Component.literal("§7A presence waits in the dark. Find Kamanue."));
                            })
                                 .markerResolver((player, context) -> QuestScenarioActions.resolveSlayersBloodDungeonMarker(player))
                            .build(),
                        QuestStepDefinition.builder(
                                "talk_to_kamanue",
                                "Find Kamanue",
                                "Find Kamanue in the dungeon caves and speak with him.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("kamanue")
                            .onStart((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                player.sendSystemMessage(Component.literal("§7Find Kamanue and speak with him."));
                            })
                            .onTick((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                QuestScenarioActions.tickKamanueNeutrality(player, context);
                            })
                            .customCheck(QuestScenarioActions::isKamanueDialogueComplete)
                            .onComplete(QuestScenarioActions::completeKamanueDialogue)
                            .markerResolver((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                return QuestScenarioActions.findKamanuePosition(player);
                            })
                            .build(),
                        QuestStepDefinition.builder(
                                "terrorize_village",
                                "Terrorize a Village",
                                "Attack villagers until demon slayers arrive.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("slayers_blood_slayer")
                            .onStart((player, context) -> player.sendSystemMessage(
                                Component.literal("§7The village is gripped by fear...")))
                            .onTick(QuestProgressionManager::tickPermanenceSlayersBloodVillageAmbush)
                            .customCheck(QuestProgressionManager::isPermanenceSlayersBloodCaptiveReady)
                            .onComplete((player, context) -> player.sendSystemMessage(
                                Component.literal("§aQuest Updated: §fReturn the Demon Slayer's remains to Kamanue.")))
                            .markerResolver((player, context) -> QuestProgressionManager.resolveSlayersBloodVillageMarker(player))
                            .build(),
                        QuestStepDefinition.builder(
                                "bring_captive_to_kamanue",
                                "Return the Remains to Kamanue",
                                "Bring the Demon Slayer's flesh back to Kamanue.",
                                QuestStepType.CUSTOM
                            )
                            .onStart((player, context) -> QuestScenarioActions.ensureKamanueSpawned(player, context))
                            .onTick((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                QuestProgressionManager.tickPermanenceSlayersBloodVillageAmbush(player, context);
                                QuestProgressionManager.tickPermanenceSlayersBloodCaptiveReturn(player, context);
                            })
                            .customCheck(QuestProgressionManager::isPermanenceSlayersBloodCaptiveDelivered)
                            .onComplete((player, context) -> player.sendSystemMessage(
                                Component.literal("§aQuest Updated: §fSpeak with Kamanue.")))
                            .markerResolver((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                return QuestScenarioActions.findKamanuePosition(player);
                            })
                            .build(),
                        QuestStepDefinition.builder(
                                "study_slayer_breathing",
                                "Speak with Kamanue",
                                "Give Kamanue the Demon Slayer's flesh.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("kamanue")
                            .onStart((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                player.sendSystemMessage(Component.literal("§7Speak with Kamanue while carrying the Demon Slayer's flesh."));
                            })
                            .onTick((player, context) -> {
                                QuestScenarioActions.ensureKamanueSpawned(player, context);
                                QuestScenarioActions.tickKamanueNeutrality(player, context);
                            })
                            .customCheck(QuestProgressionManager::isPermanenceSlayersBloodStudyComplete)
                            .onComplete((player, context) -> player.sendSystemMessage(
                                Component.literal("§aQuest Updated: §fDefeat the Demon Slayer.")))
                            .markerResolver((player, context) -> QuestScenarioActions.findKamanuePosition(player))
                            .build(),
                        QuestStepDefinition.builder(
                                "kill_studied_slayer",
                                "Defeat the Demonized Demon Slayer",
                                "Kill the resurrected Demon Slayer.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(QuestProgressionManager::tickPermanenceSlayersBloodFinalFight)
                            .customCheck(QuestProgressionManager::isPermanenceSlayersBloodFinalSlayerKilled)
                            .onComplete(QuestScenarioActions::despawnKamanueWithMugenDoor)
                            .markerResolver((player, context) ->
                                QuestProgressionManager.findPermanenceSlayersBloodFinalSlayer(player))
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(200)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "blood_of_muzan"), 3)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "cushion_red"), 1)
                ),
                new QuestStageDefinition(
                    "spider_family",
                    "Stage No.4 - The Spider Family",
                    "A spider familiar begs you to rescue a demon child from demon slayers, and bring her home to Mount Natagumo.",
                    List.of(
                        QuestStepDefinition.builder(
                                "find_demon_child",
                                "Find the Demon Child",
                                "A spider familiar will find you. Find Ryoko, the demon child surrounded by demon slayers.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startFindDemonChild)
                            .customCheck((player, context) ->
                                !SpiderFamilyScenario.hasRyokoDied(player, context))
                            .markerResolver(SpiderFamilyScenario::resolveRyokoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "protect_ryoko",
                                "Protect Ryoko",
                                "Kill the demon slayers before they kill the demon child. If Ryoko dies, the quest fails.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickProtectRyoko)
                            .customCheck(SpiderFamilyScenario::areAllCaptorsDead)
                            .build(),
                        QuestStepDefinition.builder(
                                "talk_to_ryoko",
                                "Talk to Ryoko",
                                "Speak with the demon child you saved.",
                                QuestStepType.CUSTOM
                            )
                            .targetKey("spider_family_ryoko")
                            .onTick(SpiderFamilyScenario::tickEscortRyoko)
                            .customCheck(SpiderFamilyScenario::hasTalkedToRyoko)
                            .markerResolver(SpiderFamilyScenario::resolveRyokoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "escort_ryoko",
                                "Take Ryoko to Mount Natagumo",
                                "Bring Ryoko home to her mother on Mount Natagumo. If she dies, the quest fails.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickEscortRyoko)
                            .customCheck(SpiderFamilyScenario::hasEscortedRyokoToNatagumo)
                            .markerResolver(SpiderFamilyScenario::resolveNatagumoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "talk_to_mother",
                                "Talk to Ryoko's Mother",
                                "Bring Ryoko to her worried mother.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startTalkToMother)
                            .onTick(SpiderFamilyScenario::tickMotherReunion)
                            .customCheck(SpiderFamilyScenario::hasMotherReunionFinished)
                            .markerResolver((player, context) -> {
                                Entity mother = SpiderFamilyScenario.findQuestEntityByUuid(player,
                                    SpiderFamilyScenario.MOTHER_UUID_KEY);
                                return mother == null ? null : mother.blockPosition();
                            })
                            .build(),
                        QuestStepDefinition.builder(
                                "join_spider_family",
                                "Join the Spider Family",
                                "Meet the Spider Family at their home and accept Rui's offer of Spider Demon Blood.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::ensureFamilyGathered)
                            .onTick(SpiderFamilyScenario::tickJoinFamily)
                            .customCheck(SpiderFamilyScenario::hasJoinedFamily)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(400)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "blood_of_muzan"), 1)
                ),
                new QuestStageDefinition(
                    "demonweb_prince",
                    "Stage No.5 - Demonweb Prince",
                    "The Spider Family's trust is broken. Choose a side: Daughter or Rui.",
                    List.of(
                        // Step 1: Witness Daughter's punishment
                        QuestStepDefinition.builder(
                                "witness_punishment",
                                "Witness Daughter's Punishment",
                                "The family has gathered in the courtyard. Rui will dispense punishment.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startPunishment)
                            .onTick(SpiderFamilyScenario::tickPunishment)
                            .customCheck(SpiderFamilyScenario::hasWitnessedPunishment)
                            .markerResolver(SpiderFamilyScenario::resolveNatagumoMarker)
                            .build(),
                        // Step 2: Talk to Daughter
                        QuestStepDefinition.builder(
                                "talk_to_daughter",
                                "Talk to Daughter",
                                "Daughter wants to speak with you in private.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickTalkToDaughter)
                            .customCheck(SpiderFamilyScenario::hasTalkedToDaughterAfterPunishment)
                            .markerResolver(SpiderFamilyScenario::resolveRyokoMarker)
                            .build(),
                        // Step 3: Talk to Rui + path choice (strike one of them)
                        QuestStepDefinition.builder(
                                "choose_path",
                                "Choose a Path",
                                "Rui demands Daughter's death. Strike Rui to side with Daughter, or strike Daughter to prove loyalty to Rui.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickTalkToRuiChoice)
                            .customCheck(SpiderFamilyScenario::isPathChosen)
                            .onComplete(SpiderFamilyScenario::lockInPath)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build(),

                        // ==================== Daughter path ====================
                        QuestStepDefinition.builder(
                                "dp_terrorize_village",
                                "Terrorize a Village",
                                "Wearing your spider demon transformation, attack a village until demon slayers arrive, then destroy them.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startTerrorizeVillage)
                            .onTick(SpiderFamilyScenario::tickTerrorizeVillage)
                            .customCheck(SpiderFamilyScenario::isTerrorizeVillageComplete)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_return_natagumo",
                                "Return to Mount Natagumo",
                                "Head back to Mount Natagumo... but something is being said about you.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickReturnOverhear)
                            .customCheck(SpiderFamilyScenario::hasOverheardConversation)
                            .markerResolver(SpiderFamilyScenario::resolveNatagumoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_survive_wrath",
                                "Survive Rui's Wrath",
                                "Run! Find Mother and beg for her aid while demon slayers descend on the mountain.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickSurviveWrath)
                            .customCheck(SpiderFamilyScenario::hasSurvivedWrathReachedMother)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_gather_allies",
                                "Gather Allies",
                                "Plead your case to Mother.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickMotherAlliesDialogue)
                            .customCheck(SpiderFamilyScenario::hasAlliesDialogueDone)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_circus_of_horrors",
                                "Circus of Horrors",
                                "Destroy all 10 demon slayer puppets descending upon you.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startCircusOfHorrors)
                            .onTick(SpiderFamilyScenario::tickCircusOfHorrors)
                            .customCheck(SpiderFamilyScenario::isCircusComplete)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_confront_daughter",
                                "Confront Daughter",
                                "Daughter wants to flee now that Mother is dead. Shinobu has other plans...",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startConfrontDaughterDPath)
                            .customCheck((player, context) -> true)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_finish_started",
                                "Finish What You Started",
                                "Lure Giyu to Rui. Run from Giyu and find Rui - Giyu will do the rest.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickFinishWhatYouStartedDPath)
                            .customCheck(SpiderFamilyScenario::isRuiDead)
                            .build(),
                        QuestStepDefinition.builder(
                                "dp_flee",
                                "Flee Mount Natagumo",
                                "Escape the Mount Natagumo biome without dying.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickFleeMountNatagumo)
                            .customCheck(SpiderFamilyScenario::hasFledMountNatagumo)
                            .build(),

                        // ==================== Rui path ====================
                        QuestStepDefinition.builder(
                                "rp_confront_daughter",
                                "Confront Daughter",
                                "Find Daughter. She has been fully healed... and she knows what you did.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startConfrontDaughterRPath)
                            .onTick(SpiderFamilyScenario::tickConfrontDaughterRPath)
                            .customCheck(SpiderFamilyScenario::hasFatherBeenDefeated)
                            .markerResolver(SpiderFamilyScenario::resolveRyokoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_find_daughter_village",
                                "Find Daughter at the Village",
                                "Follow the trail to the nearest village, where the villagers hang in cocoons.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startFindDaughterAtVillage)
                            .onTick(SpiderFamilyScenario::tickVillageScene)
                            .customCheck(SpiderFamilyScenario::hasVillageScenePlayed)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_defeat_slayers",
                                "Defeat the Demon Slayers",
                                "Fight off the ambush!",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickDefeatVillageSlayers)
                            .customCheck(SpiderFamilyScenario::areVillageSlayersDefeated)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_warn_family",
                                "Warn the Spider Family",
                                "Race back to Mount Natagumo and warn Mother of the coming attack.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickWarnFamily)
                            .customCheck(SpiderFamilyScenario::hasWarnedFamily)
                            .markerResolver(SpiderFamilyScenario::resolveNatagumoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_army_of_puppets",
                                "Build the Army of Puppets",
                                "Lure 15 demon slayers within 5 blocks of the hidden Spider Manifestations.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startArmyOfPuppets)
                            .onTick(SpiderFamilyScenario::tickArmyOfPuppets)
                            .customCheck(SpiderFamilyScenario::isArmyComplete)
                            .onComplete(SpiderFamilyScenario::completeArmyOfPuppets)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_rui_arrives",
                                "Report to Rui",
                                "Rui has arrived. Await his orders.",
                                QuestStepType.CUSTOM
                            )
                            .customCheck(SpiderFamilyScenario::hasArmyRuiArrived)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_finish_started",
                                "Finish What You Started",
                                "Kill Daughter. She is guarded by Zenitsu and demon slayers - this is a boss battle.",
                                QuestStepType.CUSTOM
                            )
                            .onStart(SpiderFamilyScenario::startBossDaughter)
                            .customCheck(SpiderFamilyScenario::isBossDaughterDead)
                            .markerResolver(SpiderFamilyScenario::resolveRyokoMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_report_back",
                                "Report Back to Rui",
                                "Return to Rui... if you can evade Zenitsu.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickReportBackToRui)
                            .customCheck(SpiderFamilyScenario::hasReportedBackToRui)
                            .markerResolver(SpiderFamilyScenario::resolveFamilyMarker)
                            .build(),
                        QuestStepDefinition.builder(
                                "rp_flee",
                                "Flee Mount Natagumo",
                                "Escape the Mount Natagumo biome without dying.",
                                QuestStepType.CUSTOM
                            )
                            .onTick(SpiderFamilyScenario::tickFleeMountNatagumo)
                            .customCheck(SpiderFamilyScenario::hasFledMountNatagumo)
                            .build()
                    ),
                    new QuestRewardDefinition()
                        .experiencePoints(800)
                        .item(ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "blood_of_muzan"), 4)
                )
            )
        ));

        register(new QuestGroupDefinition(
            "veil",
            "Veil",
            "The Kakushi main story arc.",
            Set.of(PlayerRole.KAKUSHI),
            List.of()
        ));

        register(new QuestGroupDefinition(
            "temper",
            "Temper",
            "The swordsmith main story arc.",
            Set.of(PlayerRole.SWORDSMITH),
            List.of()
        ));
    }

    private QuestGroupRegistry() {
    }

    private static void register(QuestGroupDefinition group) {
        GROUPS.put(group.id(), group);
    }

    public static QuestGroupDefinition get(String id) {
        return GROUPS.get(id);
    }

    public static List<QuestGroupDefinition> getAvailableGroups(PlayerRole role) {
        return GROUPS.values().stream()
            .filter(group -> group.isAvailableFor(role))
            .toList();
    }

    public static QuestGroupDefinition getInitialActiveGroup(PlayerRole role) {
        return switch (role) {
            case DEMON_SLAYER, DEMON_SLAYER_IN_TRAINING -> get("cruel");
            case DEMON -> get("permanence");
            default -> null;
        };
    }
}
