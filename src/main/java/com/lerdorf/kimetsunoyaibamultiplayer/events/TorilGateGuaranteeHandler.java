package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks;
import com.lerdorf.kimetsunoyaibamultiplayer.config.CustomProgressionConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID)
public class TorilGateGuaranteeHandler {
    private static final String CONSOLE_PREFIX = "[KnY-MP TorilGateGuarantee] ";
    private static final String SAVE_DATA_NAME = "kny_toril_gate_guarantee";

    private static final int GUARANTEE_HARD_MIN_RADIUS_BLOCKS = 300;
    private static final int GUARANTEE_MIN_RADIUS_BLOCKS = 800;
    private static final int GUARANTEE_MAX_RADIUS_BLOCKS = 1600;
    private static final int GUARANTEE_HARD_MAX_RADIUS_BLOCKS = 6000;
    private static final int MAX_SITE_ATTEMPTS = 180;
    private static final int EXPANSION_ATTEMPTS_PER_ROUND = 120;
    private static final int EXPANSION_ROUNDS = 6;
    private static final int EXPAND_MIN_STEP = 150;
    private static final int EXPAND_MAX_STEP = 250;
    private static final int SEARCH_ATTEMPTS_PER_TICK = 1;
    private static final int MARKER_SCAN_XZ_RADIUS = 24;
    private static final int MARKER_SCAN_Y_RADIUS = 12;
    private static final long ESTABLISHED_WORLD_SKIP_GAME_TIME = 200L;

    private static final ResourceLocation TORIL_GATE_STRUCTURE_ID = new ResourceLocation(
        KimetsunoyaibaMultiplayer.MODID, "toril_gate"
    );
    private static SearchJob activeJob;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        Log.info(CONSOLE_PREFIX + "ServerStartedEvent fired for overworld guarantee check.");

        if (!CustomProgressionConfig.guaranteeTorilGateNearOrigin.get()) {
            Log.info(CONSOLE_PREFIX + "Disabled by config.");
            return;
        }

        ServerLevel overworld = event.getServer().getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }

        long existingGameTime = overworld.getGameTime();
        if (existingGameTime > ESTABLISHED_WORLD_SKIP_GAME_TIME) {
            Log.warn(CONSOLE_PREFIX + "Skipping near-origin Toril Gate guarantee for established world (gameTime={}).",
                existingGameTime);
            return;
        }

        GuaranteeState state = GuaranteeState.get(overworld);
        boolean guaranteedStateValid = hasValidGuaranteedGateInBand(overworld);
        /*
         * Do not call findNearestMapStructure here. Locate performs a
         * synchronous structure/reference scan and may generate many chunks
         * while the server is still starting. A persisted guaranteed marker is
         * sufficient for the one-time guarantee; naturally generated gates are
         * still discoverable by the normal locate command after startup.
         */
        boolean satisfied = guaranteedStateValid;

        if (satisfied) {
            if (!state.completed) {
                state.completed = true;
                state.setDirty();
            }
            Log.info(CONSOLE_PREFIX + "Already satisfied by persisted guaranteed gate.");
            return;
        }

        if (state.completed) {
            Log.warn(CONSOLE_PREFIX + "State was marked completed but no valid gate found in 300-6000 range. Re-generating.");
            state.completed = false;
            state.setDirty();
        }

        activeJob = new SearchJob(overworld, state);
        Log.info(CONSOLE_PREFIX + "Scheduled non-blocking guarantee search.");
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || activeJob == null) {
            return;
        }

        MinecraftServer server = event.getServer();
        if (server == null || activeJob.level.getServer() != server) {
            activeJob = null;
            return;
        }

        try {
            activeJob.tick();
            if (activeJob.finished) {
                activeJob = null;
            }
        } catch (Exception e) {
            Log.warn(CONSOLE_PREFIX + "Error during tick search: {}", e.getMessage());
            Log.error("Error during toril gate guarantee tick search: {}", e.getMessage());
            activeJob = null;
        }
    }

    private static void applyGuaranteePlacement(ServerLevel level, GuaranteeState state, BlockPos placementPos) {
        boolean placed = placeTorilGate(level, placementPos);
        if (!placed) {
            Log.error("Failed to place guaranteed toril gate at {}", placementPos);
            Log.warn(CONSOLE_PREFIX + "Structure placement failed at {} ~ {}", placementPos.getX(), placementPos.getZ());
            return;
        }

        state.completed = true;
        // Marker lookup is deliberately lazy. Scanning every column around a
        // freshly placed structure would synchronously load terrain chunks.
        state.setGuaranteedGatePos(placementPos);
        state.setDirty();
        Log.info("Placed guaranteed toril gate near origin at {} ~ {}", placementPos.getX(), placementPos.getZ());
        Log.info(CONSOLE_PREFIX + "Placed guaranteed toril gate at {} ~ {}", placementPos.getX(), placementPos.getZ());
    }

    public static BlockPos getGuaranteedGateMarker(ServerLevel level) {
        GuaranteeState state = GuaranteeState.get(level);
        BlockPos stored = state.getGuaranteedGatePos();
        if (stored == null) {
            return null;
        }

        if (level.getBlockState(stored).is(ModBlocks.TORIL_GATE_MARKER.get())) {
            return stored;
        }

        BlockPos nearby = findGateMarkerNearby(level, stored);
        if (nearby != null) {
            state.setGuaranteedGatePos(nearby);
            state.setDirty();
            return nearby;
        }

        return null;
    }

    private static boolean hasValidGuaranteedGateInBand(ServerLevel level) {
        /*
         * Do not scan a 49x49 column area while the server is starting. The
         * saved position is the structure placement position, which is enough
         * to decide whether this one-time guarantee has already run. Marker
         * resolution remains lazy for callers that actually need the marker.
         */
        BlockPos placement = GuaranteeState.get(level).getGuaranteedGatePos();
        if (placement == null) {
            return false;
        }

        double distance = Math.sqrt(placement.getX() * placement.getX() + placement.getZ() * placement.getZ());
        return isWithinAllowedGuaranteeRange(distance);
    }

    private static boolean isWithinAllowedGuaranteeRange(double distance) {
        return distance >= GUARANTEE_HARD_MIN_RADIUS_BLOCKS && distance <= GUARANTEE_HARD_MAX_RADIUS_BLOCKS;
    }

    private static BlockPos tryFindNonOceanSite(ServerLevel level, int minRadiusBlocks, int maxRadiusBlocks, int attempts) {
        /*
         * Use the structure set's own random-spread grid instead of arbitrary
         * block coordinates. This keeps the guaranteed gate consistent with
         * normal structure references and lets custom biome sources decide
         * whether a candidate is land without generating its chunk.
         */
        RandomSpreadStructurePlacement placement = new RandomSpreadStructurePlacement(
            50, 25, RandomSpreadType.LINEAR, 948572613);
        BiomeSource biomeSource = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        RandomSource random = level.random;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int minRegion = Math.floorDiv(-maxRadiusBlocks, 16 * placement.spacing()) - 2;
        int maxRegion = Math.floorDiv(maxRadiusBlocks, 16 * placement.spacing()) + 2;

        for (int i = 0; i < attempts; i++) {
            int regionX = minRegion + random.nextInt(Math.max(1, maxRegion - minRegion + 1));
            int regionZ = minRegion + random.nextInt(Math.max(1, maxRegion - minRegion + 1));
            ChunkPos candidate = placement.getPotentialStructureChunk(
                level.getSeed(),
                regionX * placement.spacing(),
                regionZ * placement.spacing()
            );
            int x = candidate.getMiddleBlockX();
            int z = candidate.getMiddleBlockZ();
            double distance = Math.hypot(x, z);
            if (distance < minRadiusBlocks || distance > maxRadiusBlocks) {
                continue;
            }

            Holder<Biome> biome = biomeSource.getNoiseBiome(
                QuartPos.fromBlock(x), 16, QuartPos.fromBlock(z), sampler);
            if (biome.is(BiomeTags.IS_OCEAN)) {
                continue;
            }

            /*
             * Only a biome-approved candidate reaches this height query, and
             * the search performs at most one such query per server tick.
             * Unlike the old startup loop, rejected biome candidates never
             * synchronously generate terrain chunks.
             */
            int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            if (topY < minY || topY > maxY) {
                continue;
            }
            BlockPos groundPos = new BlockPos(x, topY, z);
            if (!level.getFluidState(groundPos).isEmpty()) {
                continue;
            }
            return groundPos.above();
        }
        return null;
    }

    private static boolean placeTorilGate(ServerLevel level, BlockPos pos) {
        CommandSourceStack source = level.getServer()
            .createCommandSourceStack()
            .withPermission(4)
            .withSuppressedOutput();

        String cmd = "place structure " + TORIL_GATE_STRUCTURE_ID + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        int result = level.getServer().getCommands().performPrefixedCommand(source, cmd);
        return result > 0;
    }

    private static BlockPos findGateMarkerNearby(ServerLevel level, BlockPos center) {
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;

        for (int dx = -MARKER_SCAN_XZ_RADIUS; dx <= MARKER_SCAN_XZ_RADIUS; dx++) {
            for (int dz = -MARKER_SCAN_XZ_RADIUS; dz <= MARKER_SCAN_XZ_RADIUS; dz++) {
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                ChunkAccess chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
                if (chunk == null) {
                    continue;
                }
                int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);

                int startY = Math.max(minY, surfaceY - MARKER_SCAN_Y_RADIUS);
                int endY = Math.min(maxY, surfaceY + MARKER_SCAN_Y_RADIUS);
                for (int y = startY; y <= endY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (chunk.getBlockState(pos).is(ModBlocks.TORIL_GATE_MARKER.get())) {
                        return pos;
                    }
                }
            }
        }

        return null;
    }

    private static class GuaranteeState extends SavedData {
        private static final String COMPLETED_KEY = "completed";
        private static final String GUARANTEED_PLACED_KEY = "guaranteed_placed";
        private static final String GUARANTEED_X_KEY = "guaranteed_x";
        private static final String GUARANTEED_Y_KEY = "guaranteed_y";
        private static final String GUARANTEED_Z_KEY = "guaranteed_z";

        private boolean completed;
        private boolean guaranteedPlaced;
        private int guaranteedX;
        private int guaranteedY;
        private int guaranteedZ;

        static GuaranteeState get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(
                GuaranteeState::load,
                GuaranteeState::new,
                SAVE_DATA_NAME
            );
        }

        static GuaranteeState load(CompoundTag tag) {
            GuaranteeState state = new GuaranteeState();
            state.completed = tag.getBoolean(COMPLETED_KEY);
            state.guaranteedPlaced = tag.getBoolean(GUARANTEED_PLACED_KEY);
            if (state.guaranteedPlaced) {
                state.guaranteedX = tag.getInt(GUARANTEED_X_KEY);
                state.guaranteedY = tag.getInt(GUARANTEED_Y_KEY);
                state.guaranteedZ = tag.getInt(GUARANTEED_Z_KEY);
            }
            return state;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean(COMPLETED_KEY, completed);
            tag.putBoolean(GUARANTEED_PLACED_KEY, guaranteedPlaced);
            if (guaranteedPlaced) {
                tag.putInt(GUARANTEED_X_KEY, guaranteedX);
                tag.putInt(GUARANTEED_Y_KEY, guaranteedY);
                tag.putInt(GUARANTEED_Z_KEY, guaranteedZ);
            }
            return tag;
        }

        BlockPos getGuaranteedGatePos() {
            if (!guaranteedPlaced) {
                return null;
            }
            return new BlockPos(guaranteedX, guaranteedY, guaranteedZ);
        }

        void setGuaranteedGatePos(BlockPos pos) {
            this.guaranteedPlaced = true;
            this.guaranteedX = pos.getX();
            this.guaranteedY = pos.getY();
            this.guaranteedZ = pos.getZ();
        }
    }

    private static class SearchJob {
        private final ServerLevel level;
        private final GuaranteeState state;
        private final int maxRounds;
        private int round;
        private int attemptsRemainingInRound;
        private int currentMinRadius;
        private int currentMaxRadius;
        private boolean finished;

        private SearchJob(ServerLevel level, GuaranteeState state) {
            this.level = level;
            this.state = state;
            this.maxRounds = computeMaxRounds();
            this.round = 0;
            applyRoundSettings();
        }

        private void tick() {
            if (finished) {
                return;
            }

            for (int i = 0; i < SEARCH_ATTEMPTS_PER_TICK; i++) {
                BlockPos placementPos = tryFindNonOceanSite(level, currentMinRadius, currentMaxRadius, 1);
                if (placementPos != null) {
                    Log.info(CONSOLE_PREFIX + "Found placement site in band {}-{} blocks.", currentMinRadius, currentMaxRadius);
                    applyGuaranteePlacement(level, state, placementPos);
                    finished = true;
                    return;
                }

                attemptsRemainingInRound--;
                if (attemptsRemainingInRound > 0) {
                    continue;
                }

                round++;
                if (round > maxRounds) {
                    Log.warn(CONSOLE_PREFIX + "Failed to find non-ocean placement site after expansion up to {} blocks.",
                        GUARANTEE_HARD_MAX_RADIUS_BLOCKS);
                    Log.warn("Failed to find non-ocean placement site after expansion up to {} blocks",
                        GUARANTEE_HARD_MAX_RADIUS_BLOCKS);
                    finished = true;
                    return;
                }

                applyRoundSettings();
                Log.info(CONSOLE_PREFIX + "Expansion round {}: trying band {}-{} blocks.",
                    round, currentMinRadius, currentMaxRadius);
            }
        }

        private void applyRoundSettings() {
            if (round == 0) {
                currentMinRadius = GUARANTEE_MIN_RADIUS_BLOCKS;
                currentMaxRadius = GUARANTEE_MAX_RADIUS_BLOCKS;
                attemptsRemainingInRound = MAX_SITE_ATTEMPTS;
                return;
            }

            currentMinRadius = Math.max(GUARANTEE_HARD_MIN_RADIUS_BLOCKS,
                GUARANTEE_MIN_RADIUS_BLOCKS - (round * EXPAND_MIN_STEP));
            currentMaxRadius = Math.min(GUARANTEE_HARD_MAX_RADIUS_BLOCKS,
                GUARANTEE_MAX_RADIUS_BLOCKS + (round * EXPAND_MAX_STEP));
            attemptsRemainingInRound = EXPANSION_ATTEMPTS_PER_ROUND;
        }

        private int computeMaxRounds() {
            int roundsToMin = (int) Math.ceil((GUARANTEE_MIN_RADIUS_BLOCKS - GUARANTEE_HARD_MIN_RADIUS_BLOCKS) / (double) EXPAND_MIN_STEP);
            int roundsToMax = (int) Math.ceil((GUARANTEE_HARD_MAX_RADIUS_BLOCKS - GUARANTEE_MAX_RADIUS_BLOCKS) / (double) EXPAND_MAX_STEP);
            return Math.max(EXPANSION_ROUNDS, Math.max(roundsToMin, roundsToMax));
        }
    }
}
