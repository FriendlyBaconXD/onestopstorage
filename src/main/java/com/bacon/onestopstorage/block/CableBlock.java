package com.bacon.onestopstorage.block;

import com.bacon.onestopstorage.network.NetworkPart;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

public class CableBlock extends Block implements NetworkPart {
    public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);

    public CableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
