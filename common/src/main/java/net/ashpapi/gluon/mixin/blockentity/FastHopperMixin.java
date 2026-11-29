package net.ashpapi.gluon.mixin.blockentity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.ref.WeakReference;
import java.util.List;
import net.ashpapi.gluon.access.GluonEpochContainer;
import net.ashpapi.gluon.access.GluonLevelBlockEpoch;
import net.ashpapi.gluon.core.GluonHopperClassCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.ashpapi.gluon.access.GluonHopperObservationAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HopperBlockEntity.class, priority = 1500)
public abstract class FastHopperMixin extends RandomizableContainerBlockEntity implements Hopper, GluonHopperObservationAccess {

    @Unique
    private static final byte GLUON$MODE_NONE = 0;

    @Unique
    private static final byte GLUON$MODE_CONTAINER = 1;

    @Unique
    private static final byte GLUON$MODE_NO_BLOCK_INV = 2;

    @Unique
    private static final byte GLUON$MODE_COMPOSTER = 3;

    @Shadow
    private Direction facing;

    @Shadow
    private int cooldownTime;

    @Shadow
    private long tickedGameTime;

    @Shadow
    private static @Nullable Container getEntityContainer(Level level, double x, double y, double z) {
        return null;
    }

    @Shadow
    public static List<ItemEntity> getItemsAtAndAbove(Level level, Hopper hopper) {
        throw new AssertionError();
    }

    @Shadow
    public static boolean addItem(Container container, ItemEntity itemEntity) {
        return false;
    }

    protected FastHopperMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Unique
    private @Nullable AABB gluon$cachedSuckAabb;

    @Unique
    private double gluon$cachedX = Double.NaN;

    @Unique
    private double gluon$cachedY = Double.NaN;

    @Unique
    private double gluon$cachedZ = Double.NaN;

    @Unique
    private byte gluon$pushMode;

    @Unique
    private @Nullable WeakReference<BaseContainerBlockEntity> gluon$pushPrimary;

    @Unique
    private @Nullable WeakReference<BaseContainerBlockEntity> gluon$pushSecondary;

    @Unique
    private @Nullable Direction gluon$lastPushDir;

    @Unique
    private long gluon$lastPushPosLong = Long.MIN_VALUE;

    @Unique
    private long gluon$lastPushSelfEpoch;

    @Unique
    private long gluon$lastPushOtherEpoch;

    @Unique
    private long gluon$lastPushBlockEpoch;

    @Unique
    private long gluon$lastPushOtherBlockPosLong = Long.MIN_VALUE;

    @Unique
    private long gluon$lastPushOtherBlockEpoch;

    @Unique
    private byte gluon$pullMode;

    @Unique
    private @Nullable WeakReference<BaseContainerBlockEntity> gluon$pullPrimary;

    @Unique
    private @Nullable WeakReference<BaseContainerBlockEntity> gluon$pullSecondary;

    @Unique
    private boolean gluon$pullReplaySetChanged1;

    @Unique
    private boolean gluon$pullReplaySetChanged2;

    @Unique
    private boolean gluon$lastPullFullBlock;

    @Unique
    private long gluon$lastPullPosLong = Long.MIN_VALUE;

    @Unique
    private long gluon$lastPullSelfEpoch;

    @Unique
    private long gluon$lastPullOtherEpoch;

    @Unique
    private long gluon$lastPullBlockEpoch;

    @Unique
    private long gluon$lastPullOtherBlockPosLong = Long.MIN_VALUE;

    @Unique
    private long gluon$lastPullOtherBlockEpoch;

    @Unique
    private transient boolean gluon$observedPushCaptured;

    @Unique
    private transient @Nullable Container gluon$observedPushContainer;

    @Unique
    private transient boolean gluon$observedPushEmpty;

    @Unique
    private transient @Nullable BlockPos gluon$observedPushPos;

    @Unique
    private transient boolean gluon$observedPullCaptured;

    @Unique
    private transient @Nullable Container gluon$observedPullContainer;

    @Unique
    private transient boolean gluon$observedPullEmpty;

    @Unique
    private transient @Nullable BlockState gluon$observedPullState;

    @Unique
    private transient @Nullable BlockPos gluon$observedPullPos;

    @Override
    public void gluon$recordObservedPush(@Nullable Container container, boolean empty, BlockPos pos) {
        this.gluon$observedPushCaptured = true;
        this.gluon$observedPushContainer = container;
        this.gluon$observedPushEmpty = empty;
        this.gluon$observedPushPos = pos;
    }

    @Override
    public void gluon$recordObservedPull(@Nullable Container container, boolean empty, BlockPos pos, BlockState state) {
        this.gluon$observedPullCaptured = true;
        this.gluon$observedPullContainer = container;
        this.gluon$observedPullEmpty = empty;
        this.gluon$observedPullPos = pos;
        this.gluon$observedPullState = state;
    }

    @WrapMethod(method = "pushItemsTick")
    private static void gluon$fastPushItemsTick(
            Level level,
            BlockPos pos,
            BlockState state,
            HopperBlockEntity hopper,
            Operation<Void> original
    ) {
        FastHopperMixin self = (FastHopperMixin) (Object) hopper;
        if (!state.getValueOrElse(HopperBlock.ENABLED, Boolean.TRUE)) {
            if (self.cooldownTime > 0) {
                self.cooldownTime--;
            } else {
                self.cooldownTime = 0;
            }
            self.tickedGameTime = level.getGameTime();
            return;
        }
        if (self.cooldownTime > 1) {
            self.cooldownTime--;
            self.tickedGameTime = level.getGameTime();
            return;
        }
        original.call(level, pos, state, hopper);
    }

    @WrapMethod(method = "getItemsAtAndAbove")
    private static List<ItemEntity> gluon$fastGetItemsAtAndAbove(
            Level level,
            Hopper hopper,
            Operation<List<ItemEntity>> original
    ) {
        if (hopper instanceof HopperBlockEntity hbe) {
            FastHopperMixin accessor = (FastHopperMixin) (Object) hbe;
            double hx = hopper.getLevelX();
            double hy = hopper.getLevelY();
            double hz = hopper.getLevelZ();
            AABB box = accessor.gluon$cachedSuckAabb;
            if (box == null || hx != accessor.gluon$cachedX || hy != accessor.gluon$cachedY || hz != accessor.gluon$cachedZ) {
                box = hopper.getSuckAabb().move(hx - 0.5, hy - 0.5, hz - 0.5);
                accessor.gluon$cachedSuckAabb = box;
                accessor.gluon$cachedX = hx;
                accessor.gluon$cachedY = hy;
                accessor.gluon$cachedZ = hz;
            }
            return level.getEntitiesOfClass(ItemEntity.class, box, EntitySelector.ENTITY_STILL_ALIVE);
        }
        return original.call(level, hopper);
    }

    @WrapMethod(method = "ejectItems")
    private static boolean gluon$epochEjectItems(
            Level level,
            BlockPos pos,
            HopperBlockEntity hopper,
            Operation<Boolean> original
    ) {
        FastHopperMixin self = (FastHopperMixin) (Object) hopper;
        Direction dir = self.facing;
        int tx = pos.getX() + dir.getStepX();
        int ty = pos.getY() + dir.getStepY();
        int tz = pos.getZ() + dir.getStepZ();
        long targetLong = BlockPos.asLong(tx, ty, tz);
        GluonLevelBlockEpoch blockEpochBus = (GluonLevelBlockEpoch) level;
        long curBlockEpoch = blockEpochBus.gluon$getBlockEpoch(targetLong);

        byte mode = self.gluon$pushMode;
        if (mode != GLUON$MODE_NONE && self.gluon$lastPushPosLong == targetLong && curBlockEpoch == self.gluon$lastPushBlockEpoch) {
            if (mode == GLUON$MODE_CONTAINER) {
                BaseContainerBlockEntity be1 = self.gluon$pushPrimary != null ? self.gluon$pushPrimary.get() : null;
                BaseContainerBlockEntity be2 = self.gluon$pushSecondary != null ? self.gluon$pushSecondary.get() : null;
                boolean expectedDouble = self.gluon$pushSecondary != null;
                if (be1 != null
                        && (!expectedDouble || be2 != null)
                        && (self.gluon$lastPushOtherBlockPosLong == Long.MIN_VALUE
                            || blockEpochBus.gluon$getBlockEpoch(self.gluon$lastPushOtherBlockPosLong) == self.gluon$lastPushOtherBlockEpoch)
                        && gluon$areValidCachedHalves(be1, be2, level, targetLong)) {
                    long selfEpoch = ((GluonEpochContainer) hopper).gluon$getChangeEpoch();
                    long otherEpoch = gluon$computeTargetEpoch(be1, be2);
                    if (otherEpoch >= 0L && selfEpoch == self.gluon$lastPushSelfEpoch && otherEpoch == self.gluon$lastPushOtherEpoch) {
                        return false;
                    }
                }
            } else if (mode == GLUON$MODE_COMPOSTER) {
                long selfEpoch = ((GluonEpochContainer) hopper).gluon$getChangeEpoch();
                if (selfEpoch == self.gluon$lastPushSelfEpoch) {
                    return false;
                }
            } else if (mode == GLUON$MODE_NO_BLOCK_INV && dir == self.gluon$lastPushDir) {
                if (getEntityContainer(level, tx + 0.5, ty + 0.5, tz + 0.5) == null) {
                    return false;
                }
            }
        }

        self.gluon$observedPushCaptured = false;
        self.gluon$observedPushContainer = null;
        self.gluon$observedPushEmpty = false;
        self.gluon$observedPushPos = null;
        boolean moved = original.call(level, pos, hopper);
        boolean captured = self.gluon$observedPushCaptured;
        Container observed = self.gluon$observedPushContainer;
        boolean observedEmpty = self.gluon$observedPushEmpty;
        BlockPos observedPos = self.gluon$observedPushPos;
        self.gluon$observedPushCaptured = false;
        self.gluon$observedPushContainer = null;
        self.gluon$observedPushEmpty = false;
        self.gluon$observedPushPos = null;

        if (!moved && captured) {
            if (observed != null && gluon$recordContainerCache(self, true, hopper, level, targetLong, curBlockEpoch, blockEpochBus, observed)) {
                return false;
            }
            if (observedPos != null) {
                BlockState targetState = level.getBlockState(observedPos);
                if (targetState.getBlock() instanceof ComposterBlock) {
                    self.gluon$clearPushRefs();
                    self.gluon$pushMode = GLUON$MODE_COMPOSTER;
                    self.gluon$lastPushPosLong = targetLong;
                    self.gluon$lastPushBlockEpoch = curBlockEpoch;
                    self.gluon$lastPushSelfEpoch = ((GluonEpochContainer) hopper).gluon$getChangeEpoch();
                    return false;
                }
                if (observedEmpty
                        && !targetState.hasBlockEntity()
                        && !(targetState.getBlock() instanceof WorldlyContainerHolder)) {
                    self.gluon$clearPushRefs();
                    self.gluon$pushMode = GLUON$MODE_NO_BLOCK_INV;
                    self.gluon$lastPushDir = dir;
                    self.gluon$lastPushPosLong = targetLong;
                    self.gluon$lastPushBlockEpoch = curBlockEpoch;
                    return false;
                }
            }
        }

        self.gluon$clearPushRefs();
        self.gluon$pushMode = GLUON$MODE_NONE;
        return moved;
    }

    @WrapMethod(method = "suckInItems")
    private static boolean gluon$epochSuckInItems(
            Level level,
            Hopper hopper,
            Operation<Boolean> original
    ) {
        if (!(hopper instanceof HopperBlockEntity hbe)) {
            return original.call(level, hopper);
        }
        FastHopperMixin self = (FastHopperMixin) (Object) hbe;
        double hx = hopper.getLevelX();
        double hy = hopper.getLevelY() + 1.0;
        double hz = hopper.getLevelZ();
        long aboveLong = BlockPos.asLong(Mth.floor(hx), Mth.floor(hy), Mth.floor(hz));
        GluonLevelBlockEpoch blockEpochBus = (GluonLevelBlockEpoch) level;
        long curBlockEpoch = blockEpochBus.gluon$getBlockEpoch(aboveLong);

        byte mode = self.gluon$pullMode;
        if (mode != GLUON$MODE_NONE && self.gluon$lastPullPosLong == aboveLong && curBlockEpoch == self.gluon$lastPullBlockEpoch) {
            if (mode == GLUON$MODE_CONTAINER) {
                BaseContainerBlockEntity be1 = self.gluon$pullPrimary != null ? self.gluon$pullPrimary.get() : null;
                BaseContainerBlockEntity be2 = self.gluon$pullSecondary != null ? self.gluon$pullSecondary.get() : null;
                boolean expectedDouble = self.gluon$pullSecondary != null;
                if (be1 != null
                        && (!expectedDouble || be2 != null)
                        && (self.gluon$lastPullOtherBlockPosLong == Long.MIN_VALUE
                            || blockEpochBus.gluon$getBlockEpoch(self.gluon$lastPullOtherBlockPosLong) == self.gluon$lastPullOtherBlockEpoch)
                        && gluon$areValidCachedHalves(be1, be2, level, aboveLong)) {
                    long selfEpoch = ((GluonEpochContainer) hbe).gluon$getChangeEpoch();
                    long otherEpoch = gluon$computeTargetEpoch(be1, be2);
                    if (otherEpoch >= 0L && selfEpoch == self.gluon$lastPullSelfEpoch && otherEpoch == self.gluon$lastPullOtherEpoch) {
                        if (self.gluon$pullReplaySetChanged1) {
                            be1.setChanged();
                        }
                        if (self.gluon$pullReplaySetChanged2 && be2 != null) {
                            be2.setChanged();
                        }
                        if (self.gluon$pullReplaySetChanged1 || self.gluon$pullReplaySetChanged2) {
                            self.gluon$lastPullOtherEpoch = gluon$computeTargetEpoch(be1, be2);
                        }
                        return false;
                    }
                }
            } else if (mode == GLUON$MODE_COMPOSTER) {
                long selfEpoch = ((GluonEpochContainer) hbe).gluon$getChangeEpoch();
                if (selfEpoch == self.gluon$lastPullSelfEpoch) {
                    return false;
                }
            } else if (mode == GLUON$MODE_NO_BLOCK_INV) {
                if (getEntityContainer(level, hx, hy, hz) == null) {
                    if (self.gluon$lastPullFullBlock) {
                        return false;
                    }
                    List<ItemEntity> items = getItemsAtAndAbove(level, hopper);
                    for (int i = 0, len = items.size(); i < len; i++) {
                        if (addItem(hopper, items.get(i))) {
                            return true;
                        }
                    }
                    return false;
                }
            }
        }

        self.gluon$observedPullCaptured = false;
        self.gluon$observedPullContainer = null;
        self.gluon$observedPullEmpty = false;
        self.gluon$observedPullState = null;
        self.gluon$observedPullPos = null;
        boolean pulled = original.call(level, hopper);
        boolean captured = self.gluon$observedPullCaptured;
        Container observed = self.gluon$observedPullContainer;
        boolean observedEmpty = self.gluon$observedPullEmpty;
        BlockState observedState = self.gluon$observedPullState;
        BlockPos observedPos = self.gluon$observedPullPos;
        self.gluon$observedPullCaptured = false;
        self.gluon$observedPullContainer = null;
        self.gluon$observedPullEmpty = false;
        self.gluon$observedPullState = null;
        self.gluon$observedPullPos = null;

        if (!pulled && captured) {
            if (observed != null && gluon$recordContainerCache(self, false, hbe, level, aboveLong, curBlockEpoch, blockEpochBus, observed)) {
                return false;
            }
            if (observedState != null && observedPos != null) {
                if (observedState.getBlock() instanceof ComposterBlock) {
                    self.gluon$clearPullRefs();
                    self.gluon$pullMode = GLUON$MODE_COMPOSTER;
                    self.gluon$lastPullPosLong = aboveLong;
                    self.gluon$lastPullBlockEpoch = curBlockEpoch;
                    self.gluon$lastPullSelfEpoch = ((GluonEpochContainer) hbe).gluon$getChangeEpoch();
                    return false;
                }
                if (observedEmpty
                        && !observedState.hasBlockEntity()
                        && !(observedState.getBlock() instanceof WorldlyContainerHolder)) {
                    self.gluon$clearPullRefs();
                    self.gluon$pullMode = GLUON$MODE_NO_BLOCK_INV;
                    self.gluon$lastPullFullBlock = observedState.isCollisionShapeFullBlock(level, observedPos);
                    self.gluon$lastPullPosLong = aboveLong;
                    self.gluon$lastPullBlockEpoch = curBlockEpoch;
                    return false;
                }
            }
        }

        self.gluon$clearPullRefs();
        self.gluon$pullMode = GLUON$MODE_NONE;
        return pulled;
    }

    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private void gluon$onHopperSetItem(int slot, ItemStack stack, CallbackInfo ci) {
        ((GluonEpochContainer) this).gluon$incrementEpoch();
    }

    @Inject(method = "removeItem(II)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void gluon$onHopperRemoveItem(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        ((GluonEpochContainer) this).gluon$incrementEpoch();
    }

    @Inject(method = "setItems", at = @At("RETURN"))
    private void gluon$onHopperSetItems(NonNullList<ItemStack> items, CallbackInfo ci) {
        ((GluonEpochContainer) this).gluon$incrementEpoch();
    }

    @Unique
    private void gluon$clearPushRefs() {
        this.gluon$pushPrimary = null;
        this.gluon$pushSecondary = null;
        this.gluon$lastPushDir = null;
        this.gluon$lastPushOtherBlockPosLong = Long.MIN_VALUE;
    }

    @Unique
    private void gluon$clearPullRefs() {
        this.gluon$pullPrimary = null;
        this.gluon$pullSecondary = null;
        this.gluon$pullReplaySetChanged1 = false;
        this.gluon$pullReplaySetChanged2 = false;
        this.gluon$lastPullOtherBlockPosLong = Long.MIN_VALUE;
    }

    @Unique
    private static boolean gluon$recordContainerCache(
            FastHopperMixin self,
            boolean isPush,
            HopperBlockEntity hopper,
            Level level,
            long targetLong,
            long curBlockEpoch,
            GluonLevelBlockEpoch blockEpochBus,
            Container observed
    ) {
        BaseContainerBlockEntity be1 = null;
        BaseContainerBlockEntity be2 = null;
        if (observed instanceof BaseContainerBlockEntity singleBe) {
            be1 = singleBe;
        } else if (observed instanceof CompoundContainer cc) {
            CompoundContainerAccessor acc = (CompoundContainerAccessor) cc;
            if (acc.gluon$getContainer1() instanceof BaseContainerBlockEntity c1
                    && acc.gluon$getContainer2() instanceof BaseContainerBlockEntity c2) {
                be1 = c1;
                be2 = c2;
            }
        }
        if (be1 == null || !gluon$areValidCachedHalves(be1, be2, level, targetLong)) {
            return false;
        }
        long otherEpoch = gluon$computeTargetEpoch(be1, be2);
        if (otherEpoch < 0L) {
            return false;
        }
        long secondaryPos = Long.MIN_VALUE;
        if (be2 != null) {
            long p1 = be1.getBlockPos().asLong();
            long p2 = be2.getBlockPos().asLong();
            secondaryPos = (p1 == targetLong) ? p2 : p1;
        }

        if (isPush) {
            self.gluon$pushPrimary = gluon$reuseOrWrap(self.gluon$pushPrimary, be1);
            self.gluon$pushSecondary = gluon$reuseOrWrap(self.gluon$pushSecondary, be2);
            self.gluon$pushMode = GLUON$MODE_CONTAINER;
            self.gluon$lastPushPosLong = targetLong;
            self.gluon$lastPushSelfEpoch = ((GluonEpochContainer) hopper).gluon$getChangeEpoch();
            self.gluon$lastPushOtherEpoch = otherEpoch;
            self.gluon$lastPushBlockEpoch = curBlockEpoch;
            self.gluon$lastPushOtherBlockPosLong = secondaryPos;
            self.gluon$lastPushOtherBlockEpoch = secondaryPos != Long.MIN_VALUE ? blockEpochBus.gluon$getBlockEpoch(secondaryPos) : 0L;
        } else {
            self.gluon$pullPrimary = gluon$reuseOrWrap(self.gluon$pullPrimary, be1);
            self.gluon$pullSecondary = gluon$reuseOrWrap(self.gluon$pullSecondary, be2);
            self.gluon$pullReplaySetChanged1 = gluon$hasSingleCountItem(be1);
            self.gluon$pullReplaySetChanged2 = be2 != null && gluon$hasSingleCountItem(be2);
            self.gluon$pullMode = GLUON$MODE_CONTAINER;
            self.gluon$lastPullPosLong = aboveLongOrTarget(targetLong);
            self.gluon$lastPullSelfEpoch = ((GluonEpochContainer) hopper).gluon$getChangeEpoch();
            self.gluon$lastPullOtherEpoch = otherEpoch;
            self.gluon$lastPullBlockEpoch = curBlockEpoch;
            self.gluon$lastPullOtherBlockPosLong = secondaryPos;
            self.gluon$lastPullOtherBlockEpoch = secondaryPos != Long.MIN_VALUE ? blockEpochBus.gluon$getBlockEpoch(secondaryPos) : 0L;
        }
        return true;
    }

    @Unique
    private static long aboveLongOrTarget(long posLong) {
        return posLong;
    }

    @Unique
    private static boolean gluon$hasSingleCountItem(BaseContainerBlockEntity be) {
        for (int i = 0, n = be.getContainerSize(); i < n; i++) {
            ItemStack stack = be.getItem(i);
            if (!stack.isEmpty() && stack.getCount() == 1) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static long gluon$computeTargetEpoch(BaseContainerBlockEntity be1, @Nullable BaseContainerBlockEntity be2) {
        long e1 = ((GluonEpochContainer) be1).gluon$getChangeEpoch();
        if (be2 == null) {
            return e1;
        }
        long e2 = ((GluonEpochContainer) be2).gluon$getChangeEpoch();
        return (e1 * 31L + e2 * 1315423911L) & Long.MAX_VALUE;
    }

    @Unique
    private static boolean gluon$areValidCachedHalves(
            BaseContainerBlockEntity be1,
            @Nullable BaseContainerBlockEntity be2,
            Level level,
            long posLong
    ) {
        if (!(be1 instanceof GluonEpochContainer) || !GluonHopperClassCache.isVanillaEpochContainer(be1.getClass())) {
            return false;
        }
        if (be1.isRemoved() || be1.getLevel() != level) {
            return false;
        }
        if (be2 == null) {
            if (be1.getBlockPos().asLong() != posLong) {
                return false;
            }
            if (be1 instanceof ChestBlockEntity) {
                return be1.getBlockState().getValueOrElse(ChestBlock.TYPE, ChestType.SINGLE) == ChestType.SINGLE;
            }
            return true;
        }
        if (!(be2 instanceof GluonEpochContainer) || !GluonHopperClassCache.isVanillaEpochContainer(be2.getClass())) {
            return false;
        }
        if (be2.isRemoved() || be2.getLevel() != level) {
            return false;
        }
        if (be1.getBlockPos().asLong() != posLong && be2.getBlockPos().asLong() != posLong) {
            return false;
        }
        ChestType t1 = be1.getBlockState().getValueOrElse(ChestBlock.TYPE, ChestType.LEFT);
        ChestType t2 = be2.getBlockState().getValueOrElse(ChestBlock.TYPE, ChestType.LEFT);
        return t1 != ChestType.SINGLE && t2 != ChestType.SINGLE;
    }

    @Unique
    private static @Nullable WeakReference<BaseContainerBlockEntity> gluon$reuseOrWrap(
            @Nullable WeakReference<BaseContainerBlockEntity> prev,
            @Nullable BaseContainerBlockEntity target
    ) {
        if (target == null) {
            return null;
        }
        if (prev != null && prev.get() == target) {
            return prev;
        }
        return new WeakReference<>(target);
    }
}
