package com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;

/** One NBT tile. Its terrain adaptation is supplied by the shared foundation piece. */
public final class LargeTiledTemplatePiece extends TemplateStructurePiece implements PieceBeardifierModifier {
    private final BoundingBox beardifierBox;

    public LargeTiledTemplatePiece(StructureTemplateManager manager, ResourceLocation template,
                                   BlockPos position, Rotation rotation, BlockPos pivot,
                                   BoundingBox beardifierBox) {
        super(LargeTiledWorldgen.LARGE_TILED_TEMPLATE_PIECE.get(), 0, manager, template,
            template.toString(), new StructurePlaceSettings()
                .setMirror(Mirror.NONE)
                .setRotation(rotation)
                .setRotationPivot(pivot), position);
        this.beardifierBox = beardifierBox;
    }

    private LargeTiledTemplatePiece(CompoundTag tag, StructureTemplateManager manager) {
        super(LargeTiledWorldgen.LARGE_TILED_TEMPLATE_PIECE.get(), tag, manager,
            ignored -> new StructurePlaceSettings());
        this.placeSettings = settingsFromTag(tag);
        this.boundingBox = template().getBoundingBox(placeSettings(), templatePosition());
        this.beardifierBox = new BoundingBox(
            tag.getInt("BeardMinX"), tag.getInt("BeardMinY"), tag.getInt("BeardMinZ"),
            tag.getInt("BeardMaxX"), tag.getInt("BeardMaxY"), tag.getInt("BeardMaxZ"));
    }

    public static LargeTiledTemplatePiece load(StructureTemplateManager manager, CompoundTag tag) {
        return new LargeTiledTemplatePiece(tag, manager);
    }

    private static StructurePlaceSettings settingsFromTag(CompoundTag tag) {
        Rotation rotation = tag.contains("Rot") ? Rotation.valueOf(tag.getString("Rot")) : Rotation.NONE;
        Mirror mirror = tag.contains("Mi") ? Mirror.valueOf(tag.getString("Mi")) : Mirror.NONE;
        BlockPos pivot = new BlockPos(tag.getInt("PivotX"), tag.getInt("PivotY"), tag.getInt("PivotZ"));
        return new StructurePlaceSettings().setMirror(mirror).setRotation(rotation).setRotationPivot(pivot);
    }

    @Override
    protected void handleDataMarker(String marker, BlockPos pos, net.minecraft.world.level.ServerLevelAccessor level,
                                    net.minecraft.util.RandomSource random, BoundingBox bounds) {
        // HQ tiles currently contain no structure markers.
    }

    @Override
    protected void addAdditionalSaveData(
        net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context,
        CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Rot", placeSettings().getRotation().name());
        tag.putString("Mi", placeSettings().getMirror().name());
        BlockPos pivot = placeSettings().getRotationPivot();
        tag.putInt("PivotX", pivot.getX());
        tag.putInt("PivotY", pivot.getY());
        tag.putInt("PivotZ", pivot.getZ());
        tag.putInt("BeardMinX", beardifierBox.minX());
        tag.putInt("BeardMinY", beardifierBox.minY());
        tag.putInt("BeardMinZ", beardifierBox.minZ());
        tag.putInt("BeardMaxX", beardifierBox.maxX());
        tag.putInt("BeardMaxY", beardifierBox.maxY());
        tag.putInt("BeardMaxZ", beardifierBox.maxZ());
    }

    @Override
    public BoundingBox getBeardifierBox() {
        return beardifierBox;
    }

    @Override
    public TerrainAdjustment getTerrainAdjustment() {
        return TerrainAdjustment.NONE;
    }

    @Override
    public int getGroundLevelDelta() {
        return 0;
    }
}
