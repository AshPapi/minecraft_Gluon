package net.ashpapi.gluon.fabric.platform;

import java.io.DataInput;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import net.ashpapi.gluon.pathfinding.GluonPathTypeHelper;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.fabricmc.fabric.api.registry.LandPathTypeRegistry;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public final class FabricRuntimeHooks implements GluonRuntimeHooks {

    @Override
    public Collection<? extends Entity> getLevelParts(Level level) {
        Collection<EnderDragonPart> parts = level.dragonParts();
        return parts != null ? parts : Collections.emptyList();
    }

    @Override
    public @Nullable Entity getPartParent(Entity part) {
        return part instanceof EnderDragonPart dp ? dp.parentMob : null;
    }

    @Override
    public boolean isMultipartEntity(Entity entity) {
        return entity instanceof EnderDragon;
    }

    @Override
    public Entity @Nullable [] getMultipartParts(Entity entity) {
        return entity instanceof EnderDragon d ? d.getSubEntities() : null;
    }

    @Override
    public boolean hasPartEntityCollision(Level level, @Nullable Entity entity, AABB searchBox) {
        Collection<? extends Entity> parts = getLevelParts(level);
        if (parts.isEmpty()) {
            return false;
        }
        for (Entity part : parts) {
            if (part == null || part == entity || (entity != null && getPartParent(part) == entity)) {
                continue;
            }
            if (!searchBox.intersects(part.getBoundingBox())) {
                continue;
            }
            if (entity == null) {
                if (EntitySelector.CAN_BE_COLLIDED_WITH.test(part)) {
                    return true;
                }
            } else if (EntitySelector.NO_SPECTATORS.test(part) && entity.canCollideWith(part)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isDefaultLadderBlock(Class<?> blockClass) {
        return Block.class.isAssignableFrom(blockClass);
    }

    @Override
    public boolean isFullBoundingBoxLadders() {
        return false;
    }

    @Override
    public boolean hasDefaultBlockPathType(Class<?> blockClass) {
        return true;
    }

    @Override
    public boolean hasDefaultAdjacentPathType(Block block) {
        return LandPathTypeRegistry.getPathTypeProvider(block) == null;
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return LandPathTypeRegistry.getPathType(state, level, pos, false);
    }

    @Override
    public @Nullable PathType getAdjacentBlockPathType(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            PathType originalType
    ) {
        if (LandPathTypeRegistry.getPathTypeProvider(state.getBlock()) == null) {
            return null;
        }
        PathType neighborType = LandPathTypeRegistry.getPathType(state, level, pos, true);
        if (neighborType == null) {
            return null;
        }
        if (neighborType == PathType.DAMAGING_IN_NEIGHBOR
                || neighborType == PathType.FIRE_IN_NEIGHBOR
                || neighborType == PathType.WATER_BORDER
                || neighborType == PathType.DAMAGE_CAUTIOUS) {
            return neighborType;
        }
        return GluonPathTypeHelper.mapSelfToNeighborHazard(neighborType);
    }

    @Override
    public @Nullable PathType getFluidBlockPathType(
            FluidState fluid,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            boolean canWalkOnFluids
    ) {
        return null;
    }

    @Override
    public @Nullable PathType getAdjacentFluidPathType(
            FluidState fluid,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            PathType originalType
    ) {
        return null;
    }

    @Override
    public @Nullable LevelChunk getCurrentlyLoadingChunk(ChunkHolder holder) {
        return null;
    }

    @Override
    public boolean isForceNaturalSpawningTicket(TicketType type) {
        return false;
    }

    @Override
    public void onForcedNaturalSpawningTicketsRemoved(TicketStorage storage) {
    }

    @Override
    public boolean isCustomIngredient(Ingredient ingredient) {
        return ((FabricIngredient) (Object) ingredient).getCustomIngredient() != null;
    }

    @Override
    public boolean assignCraftingPlayerIfAbsent(Player player) {
        return false;
    }

    @Override
    public void clearCraftingPlayer() {
    }

    @Override
    public float getXpRepairRatio(ItemStack stack) {
        return 1.0F;
    }

    @Override
    public boolean isPickupXpCanceled(Player player, ExperienceOrb orb) {
        return false;
    }

    @Override
    public boolean isBossEntityType(EntityType<?> type) {
        return type.builtInRegistryHolder().is(ConventionalEntityTypeTags.BOSSES);
    }

    @Override
    public boolean checkMobDespawn(Mob mob) {
        return false;
    }

    @Override
    public boolean isSlimeBlock(BlockState state) {
        return state.is(Blocks.SLIME_BLOCK);
    }

    @Override
    public boolean isEmptyBlockState(BlockState state) {
        return state.isAir();
    }

    @Override
    public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
        return state.isRedstoneConductor(level, pos);
    }

    @Override
    public boolean hasNeighborNotifyEvent() {
        return false;
    }

    @Override
    public @Nullable EnumSet<Direction> onNeighborNotify(
            Level level,
            BlockPos pos,
            BlockState state,
            EnumSet<Direction> notifiedSides,
            boolean forceRedstoneUpdate
    ) {
        return null;
    }

    @Override
    public void activateDeactivatedForcedTickets(ServerLevel level, TicketStorage ticketStorage) {
    }

    @Override
    public byte readNamedTagType(DataInput input, NbtAccounter accounter) throws IOException {
        return input.readByte();
    }

    @Override
    public String readCompoundTagKey(DataInput input, NbtAccounter accounter) throws IOException {
        String key = input.readUTF();
        accounter.accountBytes(28L);
        accounter.accountBytes(2L, key.length());
        return key;
    }
}
