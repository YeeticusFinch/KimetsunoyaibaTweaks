package com.lerdorf.kimetsunoyaibamultiplayer.blocks;

/**
 * A full Red Fascia block. It keeps the same orientation and thin collision
 * shape as the regular fascia, but its blockstate always uses the full
 * texture model.
 */
public class RedFasciaFullBlock extends RedFasciaBlock {
    public RedFasciaFullBlock(Properties properties) {
        super(properties);
    }
}
