package com.lerdorf.kimetsunoyaibamultiplayer.worldgen;

/**
 * Kept as a source-compatible marker for older integrations.
 *
 * <p>Tsuzumi Mansion uses data-driven structure terrain adaptation. It must
 * not be decorated from chunk-load events: structure lookups and block edits
 * there can synchronously request neighboring chunks and stall custom terrain
 * generators.</p>
 */
@Deprecated
public final class TsuzumiMansionWorldgenHandler {
    private TsuzumiMansionWorldgenHandler() {
    }
}
