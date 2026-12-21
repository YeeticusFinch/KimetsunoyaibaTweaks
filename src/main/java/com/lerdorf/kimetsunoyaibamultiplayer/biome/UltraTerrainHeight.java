package com.lerdorf.kimetsunoyaibamultiplayer.biome;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.world.level.levelgen.RandomState;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Optional bridge to UltraTerraForged's native terrain-height lookup.
 *
 * <p>Ultra owns the terrain graph and already computes a stable per-column
 * height for structure and noise generation. Using that value as Natagumo's
 * baseline avoids repeatedly walking Ultra's complete density graph.</p>
 */
final class UltraTerrainHeight {
    private static final Access ACCESS = Access.load();

    private final Object lookup;
    private final Object cell;
    private final int worldHeight;
    private final Long2DoubleOpenHashMap heights = new Long2DoubleOpenHashMap(64);
    private volatile boolean failed;

    private UltraTerrainHeight(Object lookup, Object cell, int worldHeight) {
        this.lookup = lookup;
        this.cell = cell;
        this.worldHeight = worldHeight;
        this.heights.defaultReturnValue(Double.NaN);
    }

    static UltraTerrainHeight create(RandomState state) {
        if (ACCESS == null) {
            return null;
        }

        try {
            Object context = ACCESS.generatorContext.invoke(state);
            if (context == null) {
                return null;
            }
            Object lookup = ACCESS.lookup.get(context);
            Object levels = ACCESS.levels.get(context);
            int worldHeight = ACCESS.worldHeight.getInt(levels);
            Object cell = ACCESS.cellConstructor.newInstance();
            return lookup == null ? null : new UltraTerrainHeight(lookup, cell, worldHeight);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    /** Returns Ultra's native surface height, with a safe baseline on failure. */
    double get(int blockX, int blockZ) {
        if (failed) {
            return 60.0;
        }

        /*
         * The Natagumo density wrapper asks for one baseline per block
         * column. Ultra's heightmap is smooth at this scale, so one sample
         * per 8x8 area is sufficient and avoids evaluating Ultra's complete
         * 2D height graph 256 times for every 16x16 chunk.
         */
        int sampleX = Math.floorDiv(blockX, 8) * 8;
        int sampleZ = Math.floorDiv(blockZ, 8) * 8;
        long key = ((long) sampleX << 32) ^ (sampleZ & 0xFFFFFFFFL);
        double cached = heights.get(key);
        if (!Double.isNaN(cached)) {
            return cached;
        }

        try {
            /*
             * Do not use applyAsGenerated here. That path is intentionally
             * allowed to load/generate an Ultra tile and is used by structure
             * placement. This method is called from inside NoiseChunk density
             * evaluation, so loading a tile here can recursively enter world
             * generation and stall the integrated server.
             *
             * apply() uses an already cached tile when available and otherwise
             * evaluates Ultra's heightmap directly without loading a tile.
             */
            ACCESS.apply.invoke(lookup, cell, sampleX, sampleZ);
            double height = ACCESS.height.getFloat(cell) * worldHeight;
            if (heights.size() >= 4096) {
                heights.clear();
            }
            heights.put(key, height);
            return height;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            /*
             * Avoid falling back to a full vertical density scan for every
             * column if a particular Ultra build changes its lookup API.
             * The conservative baseline still lets the Natagumo profile
             * produce its requested mountain while keeping world startup
             * bounded.
             */
            failed = true;
            return 60.0;
        }
    }

    private static final class Access {
        private final Method generatorContext;
        private final Field lookup;
        private final Field levels;
        private final Field worldHeight;
        private final Constructor<?> cellConstructor;
        private final Method apply;
        private final Field height;

        private Access(Method generatorContext, Field lookup, Field levels, Field worldHeight,
                       Constructor<?> cellConstructor,
                       Method apply, Field height) {
            this.generatorContext = generatorContext;
            this.lookup = lookup;
            this.levels = levels;
            this.worldHeight = worldHeight;
            this.cellConstructor = cellConstructor;
            this.apply = apply;
            this.height = height;
        }

        private static Access load() {
            try {
                ClassLoader loader = UltraTerrainHeight.class.getClassLoader();
                Class<?> randomStateType = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.UTFRandomState",
                    false, loader);
                Class<?> cellType = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.cell.Cell",
                    false, loader);
                Class<?> lookupType = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.heightmap.WorldLookup",
                    false, loader);

                Method generatorContext = randomStateType.getMethod("generatorContext");
                Field lookup = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.GeneratorContext",
                    false, loader).getField("lookup");
                Field levels = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.GeneratorContext",
                    false, loader).getField("levels");
                Field worldHeight = Class.forName(
                    "com.pandaismyname1.ultraterraforged.world.worldgen.heightmap.Levels",
                    false, loader).getField("worldHeight");
                Constructor<?> cellConstructor = cellType.getConstructor();
                Method apply = lookupType.getMethod(
                    "apply", cellType, int.class, int.class);
                Field height = cellType.getField("height");
                return new Access(generatorContext, lookup, levels, worldHeight,
                    cellConstructor, apply, height);
            } catch (ReflectiveOperationException | LinkageError ignored) {
                return null;
            }
        }
    }
}
