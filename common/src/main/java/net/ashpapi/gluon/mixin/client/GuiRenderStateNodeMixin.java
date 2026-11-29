package net.ashpapi.gluon.mixin.client;

import java.util.Arrays;
import java.util.List;
import net.ashpapi.gluon.access.GluonGuiNodeBounds;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.state.gui.ScreenArea;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node", priority = 1500)
public abstract class GuiRenderStateNodeMixin implements GluonGuiNodeBounds {

    @Unique
    private static final int GLUON$SOA_THRESHOLD = 16;

    @Shadow
    public @Nullable List<GuiElementRenderState> elementStates;

    @Shadow
    public @Nullable List<GuiItemRenderState> itemStates;

    @Shadow
    public @Nullable List<GuiTextRenderState> textStates;

    @Shadow
    public @Nullable List<PictureInPictureRenderState> picturesInPictureStates;

    @Unique
    private byte gluon$poisonedMask;

    @Unique
    private int gluon$tracked0;
    @Unique
    private int gluon$minX0 = Integer.MAX_VALUE;
    @Unique
    private int gluon$minY0 = Integer.MAX_VALUE;
    @Unique
    private int gluon$maxX0 = Integer.MIN_VALUE;
    @Unique
    private int gluon$maxY0 = Integer.MIN_VALUE;
    @Unique
    private long gluon$tileMask0;
    @Unique
    private int @Nullable [] gluon$soaCoords0;
    @Unique
    private long @Nullable [] gluon$batchMasks0;
    @Unique
    private int gluon$soaCount0;

    @Unique
    private int gluon$tracked1;
    @Unique
    private int gluon$minX1 = Integer.MAX_VALUE;
    @Unique
    private int gluon$minY1 = Integer.MAX_VALUE;
    @Unique
    private int gluon$maxX1 = Integer.MIN_VALUE;
    @Unique
    private int gluon$maxY1 = Integer.MIN_VALUE;
    @Unique
    private long gluon$tileMask1;
    @Unique
    private int @Nullable [] gluon$soaCoords1;
    @Unique
    private long @Nullable [] gluon$batchMasks1;
    @Unique
    private int gluon$soaCount1;

    @Unique
    private int gluon$tracked2;
    @Unique
    private int gluon$minX2 = Integer.MAX_VALUE;
    @Unique
    private int gluon$minY2 = Integer.MAX_VALUE;
    @Unique
    private int gluon$maxX2 = Integer.MIN_VALUE;
    @Unique
    private int gluon$maxY2 = Integer.MIN_VALUE;
    @Unique
    private long gluon$tileMask2;
    @Unique
    private int @Nullable [] gluon$soaCoords2;
    @Unique
    private long @Nullable [] gluon$batchMasks2;
    @Unique
    private int gluon$soaCount2;

    @Unique
    private int gluon$tracked3;
    @Unique
    private int gluon$minX3 = Integer.MAX_VALUE;
    @Unique
    private int gluon$minY3 = Integer.MAX_VALUE;
    @Unique
    private int gluon$maxX3 = Integer.MIN_VALUE;
    @Unique
    private int gluon$maxY3 = Integer.MIN_VALUE;
    @Unique
    private long gluon$tileMask3;
    @Unique
    private int @Nullable [] gluon$soaCoords3;
    @Unique
    private long @Nullable [] gluon$batchMasks3;
    @Unique
    private int gluon$soaCount3;

    @Unique
    private static int @Nullable [] gluon$appendSoaCoord(int @Nullable [] coords, int idx, int l, int t, int r, int b) {
        int base = idx << 2;
        if (coords == null) {
            coords = new int[128];
        } else if (base + 4 > coords.length) {
            coords = Arrays.copyOf(coords, coords.length << 1);
        }
        coords[base] = l;
        coords[base + 1] = t;
        coords[base + 2] = r;
        coords[base + 3] = b;
        return coords;
    }

    @Unique
    private static long @Nullable [] gluon$appendBatchMask(long @Nullable [] masks, int idx, long tileMask) {
        int batch = idx >>> 4;
        if (masks == null) {
            masks = new long[4];
        } else if (batch >= masks.length) {
            masks = Arrays.copyOf(masks, masks.length << 1);
        }
        masks[batch] |= tileMask;
        return masks;
    }

    @Unique
    private void gluon$backfillSoa(int kind, @Nullable List<? extends ScreenArea> list, int countBeforeNew) {
        if (list == null) {
            return;
        }
        int limit = Math.min(countBeforeNew, list.size());
        for (int i = 0; i < limit; i++) {
            ScreenArea area = list.get(i);
            if (area == null) {
                continue;
            }
            ScreenRectangle rect = area.bounds();
            if (rect == null) {
                continue;
            }
            int l = rect.left();
            int t = rect.top();
            int r = rect.right();
            int b = rect.bottom();
            if (l >= r || t >= b) {
                continue;
            }
            long m = GluonGuiNodeBounds.gluon$computeTileMask(l, t, r, b);
            gluon$pushValidSoa(kind, l, t, r, b, m);
        }
    }

    @Unique
    private void gluon$pushValidSoa(int kind, int l, int t, int r, int b, long m) {
        switch (kind) {
            case GLUON$CONTOUR_ELEMENTS -> {
                int idx = this.gluon$soaCount0++;
                this.gluon$soaCoords0 = gluon$appendSoaCoord(this.gluon$soaCoords0, idx, l, t, r, b);
                this.gluon$batchMasks0 = gluon$appendBatchMask(this.gluon$batchMasks0, idx, m);
            }
            case GLUON$CONTOUR_ITEMS -> {
                int idx = this.gluon$soaCount1++;
                this.gluon$soaCoords1 = gluon$appendSoaCoord(this.gluon$soaCoords1, idx, l, t, r, b);
                this.gluon$batchMasks1 = gluon$appendBatchMask(this.gluon$batchMasks1, idx, m);
            }
            case GLUON$CONTOUR_TEXTS -> {
                int idx = this.gluon$soaCount2++;
                this.gluon$soaCoords2 = gluon$appendSoaCoord(this.gluon$soaCoords2, idx, l, t, r, b);
                this.gluon$batchMasks2 = gluon$appendBatchMask(this.gluon$batchMasks2, idx, m);
            }
            default -> {
                int idx = this.gluon$soaCount3++;
                this.gluon$soaCoords3 = gluon$appendSoaCoord(this.gluon$soaCoords3, idx, l, t, r, b);
                this.gluon$batchMasks3 = gluon$appendBatchMask(this.gluon$batchMasks3, idx, m);
            }
        }
    }

    @Unique
    private void gluon$recordArea(int kind, @Nullable List<? extends ScreenArea> existingList, @Nullable ScreenArea area) {
        int bit = 1 << kind;
        if ((this.gluon$poisonedMask & bit) != 0) {
            return;
        }
        int prevSize = existingList == null ? 0 : existingList.size();
        int tracked = switch (kind) {
            case GLUON$CONTOUR_ELEMENTS -> this.gluon$tracked0;
            case GLUON$CONTOUR_ITEMS -> this.gluon$tracked1;
            case GLUON$CONTOUR_TEXTS -> this.gluon$tracked2;
            default -> this.gluon$tracked3;
        };
        if (prevSize != tracked) {
            this.gluon$poisonedMask |= (byte) bit;
            return;
        }
        int newTracked = tracked + 1;
        switch (kind) {
            case GLUON$CONTOUR_ELEMENTS -> this.gluon$tracked0 = newTracked;
            case GLUON$CONTOUR_ITEMS -> this.gluon$tracked1 = newTracked;
            case GLUON$CONTOUR_TEXTS -> this.gluon$tracked2 = newTracked;
            default -> this.gluon$tracked3 = newTracked;
        }
        if (newTracked == GLUON$SOA_THRESHOLD + 1) {
            gluon$backfillSoa(kind, existingList, tracked);
        }
        if (area == null) {
            return;
        }
        ScreenRectangle rect = area.bounds();
        if (rect == null) {
            return;
        }
        int left = rect.left();
        int top = rect.top();
        int right = rect.right();
        int bottom = rect.bottom();
        if (left >= right || top >= bottom) {
            return;
        }
        long mask = GluonGuiNodeBounds.gluon$computeTileMask(left, top, right, bottom);
        switch (kind) {
            case GLUON$CONTOUR_ELEMENTS -> {
                if (this.gluon$tileMask0 == 0L) {
                    this.gluon$minX0 = left;
                    this.gluon$minY0 = top;
                    this.gluon$maxX0 = right;
                    this.gluon$maxY0 = bottom;
                } else {
                    if (left < this.gluon$minX0) this.gluon$minX0 = left;
                    if (top < this.gluon$minY0) this.gluon$minY0 = top;
                    if (right > this.gluon$maxX0) this.gluon$maxX0 = right;
                    if (bottom > this.gluon$maxY0) this.gluon$maxY0 = bottom;
                }
                this.gluon$tileMask0 |= mask;
            }
            case GLUON$CONTOUR_ITEMS -> {
                if (this.gluon$tileMask1 == 0L) {
                    this.gluon$minX1 = left;
                    this.gluon$minY1 = top;
                    this.gluon$maxX1 = right;
                    this.gluon$maxY1 = bottom;
                } else {
                    if (left < this.gluon$minX1) this.gluon$minX1 = left;
                    if (top < this.gluon$minY1) this.gluon$minY1 = top;
                    if (right > this.gluon$maxX1) this.gluon$maxX1 = right;
                    if (bottom > this.gluon$maxY1) this.gluon$maxY1 = bottom;
                }
                this.gluon$tileMask1 |= mask;
            }
            case GLUON$CONTOUR_TEXTS -> {
                if (this.gluon$tileMask2 == 0L) {
                    this.gluon$minX2 = left;
                    this.gluon$minY2 = top;
                    this.gluon$maxX2 = right;
                    this.gluon$maxY2 = bottom;
                } else {
                    if (left < this.gluon$minX2) this.gluon$minX2 = left;
                    if (top < this.gluon$minY2) this.gluon$minY2 = top;
                    if (right > this.gluon$maxX2) this.gluon$maxX2 = right;
                    if (bottom > this.gluon$maxY2) this.gluon$maxY2 = bottom;
                }
                this.gluon$tileMask2 |= mask;
            }
            default -> {
                if (this.gluon$tileMask3 == 0L) {
                    this.gluon$minX3 = left;
                    this.gluon$minY3 = top;
                    this.gluon$maxX3 = right;
                    this.gluon$maxY3 = bottom;
                } else {
                    if (left < this.gluon$minX3) this.gluon$minX3 = left;
                    if (top < this.gluon$minY3) this.gluon$minY3 = top;
                    if (right > this.gluon$maxX3) this.gluon$maxX3 = right;
                    if (bottom > this.gluon$maxY3) this.gluon$maxY3 = bottom;
                }
                this.gluon$tileMask3 |= mask;
            }
        }
        if (newTracked > GLUON$SOA_THRESHOLD) {
            gluon$pushValidSoa(kind, left, top, right, bottom, mask);
        }
    }

    @Inject(method = "addGuiElement", at = @At("HEAD"))
    private void gluon$onAddGuiElement(GuiElementRenderState state, CallbackInfo ci) {
        gluon$recordArea(GLUON$CONTOUR_ELEMENTS, this.elementStates, state);
    }

    @Inject(method = "addItem", at = @At("HEAD"))
    private void gluon$onAddItem(GuiItemRenderState state, CallbackInfo ci) {
        gluon$recordArea(GLUON$CONTOUR_ITEMS, this.itemStates, state);
    }

    @Inject(method = "addText", at = @At("HEAD"))
    private void gluon$onAddText(GuiTextRenderState state, CallbackInfo ci) {
        gluon$recordArea(GLUON$CONTOUR_TEXTS, this.textStates, state);
    }

    @Inject(method = "addPicturesInPictureState", at = @At("HEAD"))
    private void gluon$onAddPip(PictureInPictureRenderState state, CallbackInfo ci) {
        gluon$recordArea(GLUON$CONTOUR_PIP, this.picturesInPictureStates, state);
    }

    @Unique
    private static int gluon$scanSoa(
            int @Nullable [] coords,
            long @Nullable [] batchMasks,
            int validCount,
            int left,
            int top,
            int right,
            int bottom,
            long qMask
    ) {
        if (coords == null || batchMasks == null || validCount <= 0) {
            return 0;
        }
        int lastBatch = (validCount - 1) >>> 4;
        for (int b = lastBatch; b >= 0; b--) {
            if ((batchMasks[b] & qMask) == 0L) {
                continue;
            }
            int start = b << 4;
            int end = Math.min(validCount, start + 16);
            for (int i = end - 1; i >= start; i--) {
                int base = i << 2;
                if (coords[base] < right
                        && coords[base + 2] > left
                        && coords[base + 1] < bottom
                        && coords[base + 3] > top) {
                    return 1;
                }
            }
        }
        return 0;
    }

    @Override
    public int gluon$checkIntersection(int kind, int actualListSize, int left, int top, int right, int bottom) {
        if ((this.gluon$poisonedMask & (1 << kind)) != 0) {
            return -1;
        }
        int tracked;
        int minX;
        int minY;
        int maxX;
        int maxY;
        long tileMask;
        int @Nullable [] coords;
        long @Nullable [] batchMasks;
        int soaCount;
        switch (kind) {
            case GLUON$CONTOUR_ELEMENTS -> {
                tracked = this.gluon$tracked0;
                minX = this.gluon$minX0;
                minY = this.gluon$minY0;
                maxX = this.gluon$maxX0;
                maxY = this.gluon$maxY0;
                tileMask = this.gluon$tileMask0;
                coords = this.gluon$soaCoords0;
                batchMasks = this.gluon$batchMasks0;
                soaCount = this.gluon$soaCount0;
            }
            case GLUON$CONTOUR_ITEMS -> {
                tracked = this.gluon$tracked1;
                minX = this.gluon$minX1;
                minY = this.gluon$minY1;
                maxX = this.gluon$maxX1;
                maxY = this.gluon$maxY1;
                tileMask = this.gluon$tileMask1;
                coords = this.gluon$soaCoords1;
                batchMasks = this.gluon$batchMasks1;
                soaCount = this.gluon$soaCount1;
            }
            case GLUON$CONTOUR_TEXTS -> {
                tracked = this.gluon$tracked2;
                minX = this.gluon$minX2;
                minY = this.gluon$minY2;
                maxX = this.gluon$maxX2;
                maxY = this.gluon$maxY2;
                tileMask = this.gluon$tileMask2;
                coords = this.gluon$soaCoords2;
                batchMasks = this.gluon$batchMasks2;
                soaCount = this.gluon$soaCount2;
            }
            default -> {
                tracked = this.gluon$tracked3;
                minX = this.gluon$minX3;
                minY = this.gluon$minY3;
                maxX = this.gluon$maxX3;
                maxY = this.gluon$maxY3;
                tileMask = this.gluon$tileMask3;
                coords = this.gluon$soaCoords3;
                batchMasks = this.gluon$batchMasks3;
                soaCount = this.gluon$soaCount3;
            }
        }
        if (tracked != actualListSize) {
            return -1;
        }
        if (tileMask == 0L) {
            return 0;
        }
        if (left >= maxX || right <= minX || top >= maxY || bottom <= minY) {
            return 0;
        }
        long qMask = GluonGuiNodeBounds.gluon$computeTileMask(left, top, right, bottom);
        if ((tileMask & qMask) == 0L) {
            return 0;
        }
        if (tracked > GLUON$SOA_THRESHOLD) {
            return gluon$scanSoa(coords, batchMasks, soaCount, left, top, right, bottom, qMask);
        }
        return -1;
    }
}
