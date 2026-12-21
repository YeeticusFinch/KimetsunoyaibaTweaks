package com.lerdorf.kimetsunoyaibamultiplayer.blocks;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.FamiliarCageBlockEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.util.FamiliarEntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;

public class FamiliarCageBlock extends BaseEntityBlock {
    public FamiliarCageBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // BaseEntityBlock defaults to an invisible render shape. This block
        // has a normal cage model in addition to its block entity renderer.
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof FamiliarCageBlockEntity cage)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (cage.isOccupied() && cage.isOwnedBy(player)) {
            Entity familiar = cage.release(level);
            if (familiar != null) {
                BlockPos safe = FamiliarEntityHelper.findNearestSafeTeleportPosition(level, pos);
                if (safe == null) {
                    cage.setFamiliarTag(null);
                    return InteractionResult.CONSUME;
                }
                familiar.moveTo(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D,
                    familiar.getYRot(), familiar.getXRot());
                level.addFreshEntity(familiar);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.5F);
                return InteractionResult.CONSUME;
            }
        }

        List<TamableAnimal> familiars = level.getEntitiesOfClass(TamableAnimal.class,
            player.getBoundingBox().inflate(16.0D),
            familiar -> familiar.isAlive() && FamiliarEntityHelper.isOwnedQuestFamiliar(familiar)
                && player.getUUID().equals(familiar.getOwnerUUID()));
        Entity nearest = familiars.stream()
            .min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (nearest != null && cage.capture(nearest, player)) {
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof FamiliarCageBlockEntity cage
            && stack.hasTag() && stack.getTag().contains("FamiliarEntity")) {
            cage.setFamiliarTag(stack.getTag().getCompound("FamiliarEntity"));
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FamiliarCageBlockEntity(pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(
            net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof FamiliarCageBlockEntity cage && cage.isOccupied()) {
            ItemStack stack = new ItemStack(ModItems.FAMILIAR_CAGE.get());
            stack.getOrCreateTag().put("FamiliarEntity", cage.getFamiliarTag());
            return List.of(stack);
        }
        return List.of(new ItemStack(ModItems.FAMILIAR_CAGE.get()));
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                    BlockEntityType<T> type) {
        return null;
    }
}
