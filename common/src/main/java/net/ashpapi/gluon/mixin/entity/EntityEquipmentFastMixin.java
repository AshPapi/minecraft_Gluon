package net.ashpapi.gluon.mixin.entity;

import java.util.EnumMap;
import net.ashpapi.gluon.ai.GluonEquipmentTracker;
import net.ashpapi.gluon.core.GluonEnumCache;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityEquipment.class, priority = 1500)
public abstract class EntityEquipmentFastMixin implements GluonEquipmentTracker {

    @Shadow
    @Final
    private EnumMap<EquipmentSlot, ItemStack> items;

    @Unique
    private boolean gluon$trackable;

    @Unique
    private boolean gluon$dirtySync = true;

    @Unique
    private int gluon$nonEmptyMask;

    @Unique
    private int gluon$tickableEnchantMask;

    @Unique
    private ItemEnchantments @Nullable [] gluon$seenEnchantments;

    @Inject(method = "<init>(Ljava/util/EnumMap;)V", at = @At("RETURN"))
    private void gluon$initTracking(EnumMap<EquipmentSlot, ItemStack> map, CallbackInfo ci) {
        boolean exact = ((Object) this).getClass() == EntityEquipment.class;
        this.gluon$trackable = exact;
        this.gluon$dirtySync = true;
        if (exact) {
            this.gluon$recomputeAllSlots();
        }
    }

    @Unique
    private void gluon$recomputeAllSlots() {
        int nonEmpty = 0;
        int tickable = 0;
        ItemEnchantments[] seen = this.gluon$seenEnchantments;
        for (int i = 0, len = GluonEnumCache.EQUIPMENT_SLOTS.length; i < len; i++) {
            EquipmentSlot slot = GluonEnumCache.EQUIPMENT_SLOTS[i];
            ItemStack stack = this.items.getOrDefault(slot, ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                int bit = 1 << i;
                nonEmpty |= bit;
                ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                if (!ench.isEmpty()) {
                    if (seen == null) {
                        seen = new ItemEnchantments[GluonEnumCache.EQUIPMENT_SLOTS.length];
                        this.gluon$seenEnchantments = seen;
                    }
                    seen[i] = ench;
                    if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.TICK)) {
                        tickable |= bit;
                    }
                } else if (seen != null) {
                    seen[i] = ItemEnchantments.EMPTY;
                }
            } else if (seen != null) {
                seen[i] = null;
            }
        }
        this.gluon$nonEmptyMask = nonEmpty;
        this.gluon$tickableEnchantMask = tickable;
    }

    @Unique
    private void gluon$updateSlot(EquipmentSlot slot, ItemStack stack) {
        int idx = slot.ordinal();
        int bit = 1 << idx;
        ItemEnchantments[] seen = this.gluon$seenEnchantments;
        if (stack == null || stack.isEmpty()) {
            this.gluon$nonEmptyMask &= ~bit;
            this.gluon$tickableEnchantMask &= ~bit;
            if (seen != null) {
                seen[idx] = null;
            }
        } else {
            this.gluon$nonEmptyMask |= bit;
            ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (!ench.isEmpty()) {
                if (seen == null) {
                    seen = new ItemEnchantments[GluonEnumCache.EQUIPMENT_SLOTS.length];
                    this.gluon$seenEnchantments = seen;
                }
                seen[idx] = ench;
                if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.TICK)) {
                    this.gluon$tickableEnchantMask |= bit;
                } else {
                    this.gluon$tickableEnchantMask &= ~bit;
                }
            } else {
                this.gluon$tickableEnchantMask &= ~bit;
                if (seen != null) {
                    seen[idx] = ItemEnchantments.EMPTY;
                }
            }
        }
        this.gluon$dirtySync = true;
    }

    @Inject(method = "set", at = @At("RETURN"))
    private void gluon$onSet(EquipmentSlot slot, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (this.gluon$trackable) {
            this.gluon$updateSlot(slot, stack);
        }
    }

    @Inject(method = "setAll", at = @At("RETURN"))
    private void gluon$onSetAll(EntityEquipment other, CallbackInfo ci) {
        if (this.gluon$trackable) {
            this.gluon$dirtySync = true;
            this.gluon$recomputeAllSlots();
        }
    }

    @Inject(method = "clear", at = @At("RETURN"))
    private void gluon$onClear(CallbackInfo ci) {
        if (this.gluon$trackable) {
            if (this.gluon$nonEmptyMask != 0) {
                this.gluon$dirtySync = true;
            }
            this.gluon$nonEmptyMask = 0;
            this.gluon$tickableEnchantMask = 0;
            ItemEnchantments[] seen = this.gluon$seenEnchantments;
            if (seen != null) {
                for (int i = 0; i < seen.length; i++) {
                    seen[i] = null;
                }
            }
        }
    }

    @Inject(method = "isEmpty", at = @At("HEAD"), cancellable = true)
    private void gluon$fastIsEmpty(CallbackInfoReturnable<Boolean> cir) {
        if (!this.gluon$trackable) {
            return;
        }
        int mask = this.gluon$nonEmptyMask;
        if (mask == 0) {
            cir.setReturnValue(true);
            return;
        }
        int m = mask;
        int liveMask = 0;
        while (m != 0) {
            int idx = Integer.numberOfTrailingZeros(m);
            int bit = 1 << idx;
            m &= m - 1;
            ItemStack stack = this.items.getOrDefault(GluonEnumCache.EQUIPMENT_SLOTS[idx], ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                liveMask |= bit;
            } else {
                this.gluon$tickableEnchantMask &= ~bit;
                this.gluon$dirtySync = true;
            }
        }
        this.gluon$nonEmptyMask = liveMask;
        cir.setReturnValue(liveMask == 0);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void gluon$fastTick(Entity entity, CallbackInfo ci) {
        if (!this.gluon$trackable) {
            return;
        }
        ci.cancel();
        int m = this.gluon$nonEmptyMask;
        if (m == 0) {
            return;
        }
        var level = entity.level();
        while (m != 0) {
            int idx = Integer.numberOfTrailingZeros(m);
            int bit = 1 << idx;
            m &= m - 1;
            EquipmentSlot slot = GluonEnumCache.EQUIPMENT_SLOTS[idx];
            ItemStack stack = this.items.getOrDefault(slot, ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                stack.inventoryTick(level, entity, slot);
                if (stack.isEmpty()) {
                    this.gluon$nonEmptyMask &= ~bit;
                    this.gluon$tickableEnchantMask &= ~bit;
                    this.gluon$dirtySync = true;
                }
            } else {
                this.gluon$nonEmptyMask &= ~bit;
                this.gluon$tickableEnchantMask &= ~bit;
                this.gluon$dirtySync = true;
            }
        }
    }

    @Override
    public boolean gluon$isTrackable() {
        return this.gluon$trackable;
    }

    @Override
    public boolean gluon$isDirtySync() {
        return this.gluon$dirtySync;
    }

    @Override
    public void gluon$clearDirtySync() {
        this.gluon$dirtySync = false;
    }

    @Override
    public void gluon$refreshNonEmptyMask() {
        if (this.gluon$trackable) {
            this.gluon$recomputeAllSlots();
        }
    }

    @Override
    public int gluon$getNonEmptyMask() {
        return this.gluon$nonEmptyMask;
    }

    @Override
    public boolean gluon$hasTickableEnchantments() {
        int m = this.gluon$nonEmptyMask;
        if (m == 0) {
            return false;
        }
        ItemEnchantments[] seen = this.gluon$seenEnchantments;
        while (m != 0) {
            int idx = Integer.numberOfTrailingZeros(m);
            int bit = 1 << idx;
            m &= m - 1;
            ItemStack stack = this.items.getOrDefault(GluonEnumCache.EQUIPMENT_SLOTS[idx], ItemStack.EMPTY);
            if (stack.isEmpty()) {
                this.gluon$nonEmptyMask &= ~bit;
                this.gluon$tickableEnchantMask &= ~bit;
                this.gluon$dirtySync = true;
                continue;
            }
            ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (ench.isEmpty()) {
                this.gluon$tickableEnchantMask &= ~bit;
                if (seen != null) {
                    seen[idx] = ItemEnchantments.EMPTY;
                }
            } else {
                ItemEnchantments prev = seen != null ? seen[idx] : null;
                if (ench != prev) {
                    if (seen == null) {
                        seen = new ItemEnchantments[GluonEnumCache.EQUIPMENT_SLOTS.length];
                        this.gluon$seenEnchantments = seen;
                    }
                    seen[idx] = ench;
                    if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.TICK)) {
                        this.gluon$tickableEnchantMask |= bit;
                    } else {
                        this.gluon$tickableEnchantMask &= ~bit;
                    }
                }
            }
        }
        return this.gluon$tickableEnchantMask != 0;
    }
}
