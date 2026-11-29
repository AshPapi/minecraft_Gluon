package net.ashpapi.gluon.platform;

import java.io.DataInput;
import java.io.IOException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.ServiceLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public interface GluonRuntimeHooks {

    GluonRuntimeHooks INSTANCE = ServiceLoader.load(GluonRuntimeHooks.class, GluonRuntimeHooks.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No GluonRuntimeHooks implementation found"));

    Collection<? extends Entity> getLevelParts(Level level);

    @Nullable Entity getPartParent(Entity part);

    boolean isMultipartEntity(Entity entity);

    Entity @Nullable [] getMultipartParts(Entity entity);

    boolean hasPartEntityCollision(Level level, @Nullable Entity entity, AABB searchBox);

    boolean isDefaultLadderBlock(Class<?> blockClass);

    boolean isFullBoundingBoxLadders();

    boolean hasDefaultBlockPathType(Class<?> blockClass);

    boolean hasDefaultAdjacentPathType(Block block);

    @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob);

    @Nullable PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType);

    @Nullable PathType getFluidBlockPathType(FluidState fluid, BlockGetter level, BlockPos pos, @Nullable Mob mob, boolean canWalkOnFluids);

    @Nullable PathType getAdjacentFluidPathType(FluidState fluid, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType);

    @Nullable LevelChunk getCurrentlyLoadingChunk(ChunkHolder holder);

    boolean isForceNaturalSpawningTicket(TicketType type);

    void onForcedNaturalSpawningTicketsRemoved(TicketStorage storage);

    boolean isCustomIngredient(Ingredient ingredient);

    boolean assignCraftingPlayerIfAbsent(Player player);

    void clearCraftingPlayer();

    float getXpRepairRatio(ItemStack stack);

    boolean isPickupXpCanceled(Player player, ExperienceOrb orb);

    boolean isBossEntityType(EntityType<?> type);

    boolean checkMobDespawn(Mob mob);

    boolean isSlimeBlock(BlockState state);

    boolean isEmptyBlockState(BlockState state);

    boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side);

    boolean hasNeighborNotifyEvent();

    @Nullable EnumSet<Direction> onNeighborNotify(Level level, BlockPos pos, BlockState state, EnumSet<Direction> notifiedSides, boolean forceRedstoneUpdate);

    void activateDeactivatedForcedTickets(ServerLevel level, TicketStorage ticketStorage);

    byte readNamedTagType(DataInput input, NbtAccounter accounter) throws IOException;

    String readCompoundTagKey(DataInput input, NbtAccounter accounter) throws IOException;
}
