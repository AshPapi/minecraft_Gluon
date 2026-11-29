package net.ashpapi.gluon.neoforge.platform;

import java.io.DataInput;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.EnumSet;
import net.ashpapi.gluon.neoforge.mixin.chunk.NeoForgeTicketStorageAccessor;
import net.ashpapi.gluon.neoforge.mixin.crafting.IngredientAccessor;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.config.NeoForgeSyncedConfig;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

public final class NeoForgeRuntimeHooks implements GluonRuntimeHooks {

    private static final ClassValue<Boolean> DEFAULT_IS_LADDER_BLOCK = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                Method m = type.getMethod(
                        "isLadder",
                        BlockState.class,
                        LevelReader.class,
                        BlockPos.class,
                        LivingEntity.class
                );
                return m.getDeclaringClass() == IBlockExtension.class;
            } catch (Throwable ignored) {
                return Boolean.FALSE;
            }
        }
    };

    private static final ClassValue<Boolean> DEFAULT_PATH_TYPE_CACHE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (!type.getName().startsWith("net.minecraft.")) {
                return Boolean.FALSE;
            }
            try {
                Class<?> declaring = type.getMethod(
                        "getBlockPathType",
                        BlockState.class,
                        BlockGetter.class,
                        BlockPos.class,
                        Mob.class
                ).getDeclaringClass();
                return declaring == IBlockExtension.class;
            } catch (Throwable ignored) {
                return Boolean.FALSE;
            }
        }
    };

    private static final ClassValue<Boolean> DEFAULT_ADJACENT_PATH_TYPE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (!type.getName().startsWith("net.minecraft.")) {
                return Boolean.FALSE;
            }
            try {
                Class<?> declaring = type.getMethod(
                        "getAdjacentBlockPathType",
                        BlockState.class,
                        BlockGetter.class,
                        BlockPos.class,
                        Mob.class,
                        PathType.class
                ).getDeclaringClass();
                return declaring == IBlockExtension.class;
            } catch (Throwable ignored) {
                return Boolean.FALSE;
            }
        }
    };

    @Override
    public Collection<? extends Entity> getLevelParts(Level level) {
        return level.dragonParts();
    }

    @Override
    public @Nullable Entity getPartParent(Entity part) {
        return part instanceof PartEntity<?> partEntity ? partEntity.getParent() : null;
    }

    @Override
    public boolean isMultipartEntity(Entity entity) {
        return entity.isMultipartEntity();
    }

    @Override
    public Entity @Nullable [] getMultipartParts(Entity entity) {
        return entity.getParts();
    }

    @Override
    public boolean hasPartEntityCollision(Level level, @Nullable Entity entity, AABB searchBox) {
        Collection<? extends PartEntity<?>> parts = level.dragonParts();
        if (!parts.isEmpty()) {
            for (PartEntity<?> part : parts) {
                if (part == entity || (entity != null && part.getParent() == entity)) {
                    continue;
                }
                if (!searchBox.intersects(part.getBoundingBox())) {
                    continue;
                }
                boolean matches = entity == null
                        ? EntitySelector.CAN_BE_COLLIDED_WITH.test(part)
                        : (EntitySelector.NO_SPECTATORS.test(part) && entity.canCollideWith(part));
                if (matches) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean isDefaultLadderBlock(Class<?> blockClass) {
        return DEFAULT_IS_LADDER_BLOCK.get(blockClass);
    }

    @Override
    public boolean isFullBoundingBoxLadders() {
        return NeoForgeSyncedConfig.INSTANCE.fullBoundingBoxLadders.get();
    }

    @Override
    public boolean hasDefaultBlockPathType(Class<?> blockClass) {
        return DEFAULT_PATH_TYPE_CACHE.get(blockClass);
    }

    @Override
    public boolean hasDefaultAdjacentPathType(Block block) {
        return block != null && DEFAULT_ADJACENT_PATH_TYPE.get(block.getClass());
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return state.getBlockPathType(level, pos, mob);
    }

    @Override
    public @Nullable PathType getAdjacentBlockPathType(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            PathType originalType
    ) {
        return state.getAdjacentBlockPathType(level, pos, mob, originalType);
    }

    @Override
    public @Nullable PathType getFluidBlockPathType(
            FluidState fluid,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            boolean canWalkOnFluids
    ) {
        return fluid.getBlockPathType(level, pos, mob, canWalkOnFluids);
    }

    @Override
    public @Nullable PathType getAdjacentFluidPathType(
            FluidState fluid,
            BlockGetter level,
            BlockPos pos,
            @Nullable Mob mob,
            PathType originalType
    ) {
        return fluid.getAdjacentBlockPathType(level, pos, mob, originalType);
    }

    @Override
    public @Nullable LevelChunk getCurrentlyLoadingChunk(ChunkHolder holder) {
        return holder.currentlyLoading;
    }

    @Override
    public boolean isForceNaturalSpawningTicket(TicketType type) {
        return type.forceNaturalSpawning();
    }

    @Override
    public void onForcedNaturalSpawningTicketsRemoved(TicketStorage storage) {
        ((NeoForgeTicketStorageAccessor) storage).gluon$updateForcedNaturalSpawning();
    }

    @Override
    public boolean isCustomIngredient(Ingredient ingredient) {
        return ((IngredientAccessor) (Object) ingredient).gluon$getCustomIngredient() != null;
    }

    @Override
    public boolean assignCraftingPlayerIfAbsent(Player player) {
        if (CommonHooks.getCraftingPlayer() == null) {
            CommonHooks.setCraftingPlayer(player);
            return true;
        }
        return false;
    }

    @Override
    public void clearCraftingPlayer() {
        CommonHooks.setCraftingPlayer(null);
    }

    @Override
    public float getXpRepairRatio(ItemStack stack) {
        return stack.getXpRepairRatio();
    }

    @Override
    public boolean isPickupXpCanceled(Player player, ExperienceOrb orb) {
        return NeoForge.EVENT_BUS.post(new PlayerXpEvent.PickupXp(player, orb)).isCanceled();
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isBossEntityType(EntityType<?> type) {
        return type.builtInRegistryHolder().is(Tags.EntityTypes.BOSSES);
    }

    @Override
    public boolean checkMobDespawn(Mob mob) {
        return EventHooks.checkMobDespawn(mob);
    }

    @Override
    public boolean isSlimeBlock(BlockState state) {
        return state.isSlimeBlock();
    }

    @Override
    public boolean isEmptyBlockState(BlockState state) {
        return state.isEmpty();
    }

    @Override
    public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
        return state.shouldCheckWeakPower(level, pos, side);
    }

    @Override
    public boolean hasNeighborNotifyEvent() {
        return true;
    }

    @Override
    public @Nullable EnumSet<Direction> onNeighborNotify(
            Level level,
            BlockPos pos,
            BlockState state,
            EnumSet<Direction> notifiedSides,
            boolean forceRedstoneUpdate
    ) {
        BlockEvent.NeighborNotifyEvent event = EventHooks.onNeighborNotify(
                level,
                pos,
                state,
                notifiedSides,
                forceRedstoneUpdate
        );
        if (event.isCanceled()) {
            return null;
        }
        return event.getNotifiedSides();
    }

    @Override
    public void activateDeactivatedForcedTickets(ServerLevel level, TicketStorage ticketStorage) {
        ForcedChunkManager.activateAllDeactivatedTickets(level, ticketStorage);
    }

    @Override
    public byte readNamedTagType(DataInput input, NbtAccounter accounter) throws IOException {
        accounter.accountBytes(2L);
        return input.readByte();
    }

    @Override
    public String readCompoundTagKey(DataInput input, NbtAccounter accounter) throws IOException {
        String key = accounter.readUTF(input.readUTF());
        accounter.accountBytes(4L);
        return key;
    }
}
