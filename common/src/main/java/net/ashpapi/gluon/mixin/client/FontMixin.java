package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.ashpapi.gluon.client.GluonEmptyPreparedText;
import net.ashpapi.gluon.client.GluonFontSequenceKey;
import net.ashpapi.gluon.client.GluonSignRenderCache;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Font.class, priority = 1500)
public abstract class FontMixin {

    @Unique
    private static final int GLUON$WIDTH_CACHE_SIZE = 512;

    @Unique
    private static final int GLUON$WIDTH_CACHE_MASK = GLUON$WIDTH_CACHE_SIZE - 1;

    @Unique
    private static final int GLUON$PREP_STR_SIZE = 256;

    @Unique
    private static final int GLUON$PREP_STR_MASK = GLUON$PREP_STR_SIZE - 1;

    @Unique
    private static final int GLUON$PREP_SEQ_SIZE = 256;

    @Unique
    private static final int GLUON$PREP_SEQ_MASK = GLUON$PREP_SEQ_SIZE - 1;

    @Unique
    private static final int GLUON$PREP_OUTLINE_SIZE = 128;

    @Unique
    private static final int GLUON$PREP_OUTLINE_MASK = GLUON$PREP_OUTLINE_SIZE - 1;

    @Unique
    private static final Font.PreparedText GLUON$EMPTY_PREPARED = GluonEmptyPreparedText.INSTANCE;

    @Unique
    private final String[] gluon$widthKeys = new String[GLUON$WIDTH_CACHE_SIZE];

    @Unique
    private final int[] gluon$widthVals = new int[GLUON$WIDTH_CACHE_SIZE];

    @Unique
    private int gluon$widthEpoch = -1;

    @Unique
    private final String[] gluon$prepStrKeys = new String[GLUON$PREP_STR_SIZE];

    @Unique
    private final float[] gluon$prepStrX = new float[GLUON$PREP_STR_SIZE];

    @Unique
    private final float[] gluon$prepStrY = new float[GLUON$PREP_STR_SIZE];

    @Unique
    private final int[] gluon$prepStrColor = new int[GLUON$PREP_STR_SIZE];

    @Unique
    private final byte[] gluon$prepStrFlags = new byte[GLUON$PREP_STR_SIZE];

    @Unique
    private final int[] gluon$prepStrBg = new int[GLUON$PREP_STR_SIZE];

    @Unique
    private final Font.PreparedText[] gluon$prepStrVals = new Font.PreparedText[GLUON$PREP_STR_SIZE];

    @Unique
    private int gluon$prepStrEpoch = -1;

    @Unique
    private final GluonFontSequenceKey[] gluon$prepSeqKeys = new GluonFontSequenceKey[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final float[] gluon$prepSeqX = new float[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final float[] gluon$prepSeqY = new float[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final int[] gluon$prepSeqColor = new int[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final byte[] gluon$prepSeqFlags = new byte[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final int[] gluon$prepSeqBg = new int[GLUON$PREP_SEQ_SIZE];

    @Unique
    private final Font.PreparedText[] gluon$prepSeqVals = new Font.PreparedText[GLUON$PREP_SEQ_SIZE];

    @Unique
    private int gluon$prepSeqEpoch = -1;

    @Unique
    private final GluonFontSequenceKey[] gluon$outlineKeys = new GluonFontSequenceKey[GLUON$PREP_OUTLINE_SIZE];

    @Unique
    private final float[] gluon$outlineX = new float[GLUON$PREP_OUTLINE_SIZE];

    @Unique
    private final float[] gluon$outlineY = new float[GLUON$PREP_OUTLINE_SIZE];

    @Unique
    private final int[] gluon$outlineColor = new int[GLUON$PREP_OUTLINE_SIZE];

    @Unique
    private final Font.PreparedText[] gluon$outlineVals = new Font.PreparedText[GLUON$PREP_OUTLINE_SIZE];

    @Unique
    private int gluon$outlineEpoch = -1;

    @Unique
    private final GluonFontSequenceKey.Probe gluon$seqProbe = new GluonFontSequenceKey.Probe();

    @Unique
    private static boolean gluon$containsObfuscatedCode(String s) {
        int len = s.length();
        for (int i = 0; i < len - 1; i++) {
            if (s.charAt(i) == '\u00A7') {
                char next = s.charAt(i + 1);
                if (next == 'k' || next == 'K') {
                    return true;
                }
            }
        }
        return false;
    }

    @WrapMethod(method = "width(Ljava/lang/String;)I")
    private int gluon$fastCachedStringWidth(String str, Operation<Integer> original) {
        if (str == null || str.isEmpty()) {
            return 0;
        }
        if (str.length() > 128 || !RenderSystem.isOnRenderThread()) {
            return original.call(str);
        }
        int epoch = GluonClientCaches.epoch();
        if (this.gluon$widthEpoch != epoch) {
            Arrays.fill(this.gluon$widthKeys, null);
            this.gluon$widthEpoch = epoch;
        }
        int h = str.hashCode();
        int slot = (h ^ (h >>> 16)) & GLUON$WIDTH_CACHE_MASK;
        String cachedKey = this.gluon$widthKeys[slot];
        if (cachedKey != null && cachedKey.equals(str)) {
            return this.gluon$widthVals[slot];
        }
        int computed = original.call(str);
        this.gluon$widthKeys[slot] = str;
        this.gluon$widthVals[slot] = computed;
        return computed;
    }

    @WrapMethod(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;")
    private Font.PreparedText gluon$cachedPreparedStringText(
            String text,
            float x,
            float y,
            int color,
            boolean dropShadow,
            int backgroundColor,
            Operation<Font.PreparedText> original
    ) {
        if (text == null || text.isEmpty()) {
            if ((backgroundColor & 0xFF000000) == 0) {
                return GLUON$EMPTY_PREPARED;
            }
            return original.call(text, x, y, color, dropShadow, backgroundColor);
        }
        if (text.length() > 128 || gluon$containsObfuscatedCode(text) || !RenderSystem.isOnRenderThread()) {
            return original.call(text, x, y, color, dropShadow, backgroundColor);
        }
        int epoch = GluonClientCaches.epoch();
        if (this.gluon$prepStrEpoch != epoch) {
            Arrays.fill(this.gluon$prepStrKeys, null);
            Arrays.fill(this.gluon$prepStrVals, null);
            this.gluon$prepStrEpoch = epoch;
        }
        boolean bidi = ((Font) (Object) this).isBidirectional();
        byte flags = GluonClientCaches.packPairFlags(dropShadow, bidi);
        int h = text.hashCode();
        h = 31 * h + Float.floatToRawIntBits(x);
        h = 31 * h + Float.floatToRawIntBits(y);
        h = 31 * h + color;
        h = 31 * h + flags;
        h = 31 * h + backgroundColor;
        int slot = (h ^ (h >>> 16)) & GLUON$PREP_STR_MASK;
        String cachedKey = this.gluon$prepStrKeys[slot];
        if (cachedKey != null
                && cachedKey.equals(text)
                && this.gluon$prepStrX[slot] == x
                && this.gluon$prepStrY[slot] == y
                && this.gluon$prepStrColor[slot] == color
                && this.gluon$prepStrFlags[slot] == flags
                && this.gluon$prepStrBg[slot] == backgroundColor) {
            Font.PreparedText cachedVal = this.gluon$prepStrVals[slot];
            if (cachedVal != null) {
                return cachedVal;
            }
        }
        Font.PreparedText built = original.call(text, x, y, color, dropShadow, backgroundColor);
        if (built != null) {
            this.gluon$prepStrKeys[slot] = text;
            this.gluon$prepStrX[slot] = x;
            this.gluon$prepStrY[slot] = y;
            this.gluon$prepStrColor[slot] = color;
            this.gluon$prepStrFlags[slot] = flags;
            this.gluon$prepStrBg[slot] = backgroundColor;
            this.gluon$prepStrVals[slot] = built;
        }
        return built;
    }

    @WrapMethod(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;")
    private Font.PreparedText gluon$cachedPreparedSequenceText(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean dropShadow,
            boolean includeEmpty,
            int backgroundColor,
            Operation<Font.PreparedText> original
    ) {
        if (text == null || text == FormattedCharSequence.EMPTY) {
            if ((backgroundColor & 0xFF000000) == 0) {
                return GLUON$EMPTY_PREPARED;
            }
            return original.call(text, x, y, color, dropShadow, includeEmpty, backgroundColor);
        }
        if (!RenderSystem.isOnRenderThread()) {
            return original.call(text, x, y, color, dropShadow, includeEmpty, backgroundColor);
        }
        if (text instanceof GluonSignRenderCache.PreparedLine signLine) {
            if (signLine.isKnownEmpty() && (backgroundColor & 0xFF000000) == 0) {
                return GLUON$EMPTY_PREPARED;
            }
            return signLine.getOrPrepareMain((Font) (Object) this, x, y, color, dropShadow, includeEmpty, backgroundColor, original);
        }
        GluonFontSequenceKey.Probe probe = this.gluon$seqProbe;
        probe.reset();
        try {
            text.accept(probe);
            if (probe.isRejected()) {
                return original.call(text, x, y, color, dropShadow, includeEmpty, backgroundColor);
            }
            if (probe.length() == 0 && (backgroundColor & 0xFF000000) == 0) {
                return GLUON$EMPTY_PREPARED;
            }
            int epoch = GluonClientCaches.epoch();
            if (this.gluon$prepSeqEpoch != epoch) {
                Arrays.fill(this.gluon$prepSeqKeys, null);
                Arrays.fill(this.gluon$prepSeqVals, null);
                this.gluon$prepSeqEpoch = epoch;
            }
            byte flags = GluonClientCaches.packPairFlags(dropShadow, includeEmpty);
            int h = probe.hash();
            h = 31 * h + Float.floatToRawIntBits(x);
            h = 31 * h + Float.floatToRawIntBits(y);
            h = 31 * h + color;
            h = 31 * h + flags;
            h = 31 * h + backgroundColor;
            int slot = (h ^ (h >>> 16)) & GLUON$PREP_SEQ_MASK;
            GluonFontSequenceKey cachedKey = this.gluon$prepSeqKeys[slot];
            if (cachedKey != null
                    && this.gluon$prepSeqX[slot] == x
                    && this.gluon$prepSeqY[slot] == y
                    && this.gluon$prepSeqColor[slot] == color
                    && this.gluon$prepSeqFlags[slot] == flags
                    && this.gluon$prepSeqBg[slot] == backgroundColor
                    && cachedKey.matches(probe)) {
                Font.PreparedText cachedVal = this.gluon$prepSeqVals[slot];
                if (cachedVal != null) {
                    return cachedVal;
                }
            }
            GluonFontSequenceKey newKey = GluonFontSequenceKey.copyFrom(probe);
            Font.PreparedText built = original.call(text, x, y, color, dropShadow, includeEmpty, backgroundColor);
            if (built != null) {
                this.gluon$prepSeqKeys[slot] = newKey;
                this.gluon$prepSeqX[slot] = x;
                this.gluon$prepSeqY[slot] = y;
                this.gluon$prepSeqColor[slot] = color;
                this.gluon$prepSeqFlags[slot] = flags;
                this.gluon$prepSeqBg[slot] = backgroundColor;
                this.gluon$prepSeqVals[slot] = built;
            }
            return built;
        } finally {
            probe.clearReferences();
        }
    }

    @WrapMethod(method = "prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;")
    private Font.PreparedText gluon$cachedPreparedOutlineText(
            FormattedCharSequence text,
            float x,
            float y,
            int outlineColor,
            Operation<Font.PreparedText> original
    ) {
        if (text == null || text == FormattedCharSequence.EMPTY) {
            return GLUON$EMPTY_PREPARED;
        }
        if (!RenderSystem.isOnRenderThread()) {
            return original.call(text, x, y, outlineColor);
        }
        if (text instanceof GluonSignRenderCache.PreparedLine signLine) {
            if (signLine.isKnownEmpty()) {
                return GLUON$EMPTY_PREPARED;
            }
            return signLine.getOrPrepareOutline((Font) (Object) this, x, y, outlineColor, original);
        }
        GluonFontSequenceKey.Probe probe = this.gluon$seqProbe;
        probe.reset();
        try {
            text.accept(probe);
            if (probe.isRejected()) {
                return original.call(text, x, y, outlineColor);
            }
            if (probe.length() == 0) {
                return GLUON$EMPTY_PREPARED;
            }
            int epoch = GluonClientCaches.epoch();
            if (this.gluon$outlineEpoch != epoch) {
                Arrays.fill(this.gluon$outlineKeys, null);
                Arrays.fill(this.gluon$outlineVals, null);
                this.gluon$outlineEpoch = epoch;
            }
            int h = probe.hash();
            h = 31 * h + Float.floatToRawIntBits(x);
            h = 31 * h + Float.floatToRawIntBits(y);
            h = 31 * h + outlineColor;
            int slot = (h ^ (h >>> 16)) & GLUON$PREP_OUTLINE_MASK;
            GluonFontSequenceKey cachedKey = this.gluon$outlineKeys[slot];
            if (cachedKey != null
                    && this.gluon$outlineX[slot] == x
                    && this.gluon$outlineY[slot] == y
                    && this.gluon$outlineColor[slot] == outlineColor
                    && cachedKey.matches(probe)) {
                Font.PreparedText cachedVal = this.gluon$outlineVals[slot];
                if (cachedVal != null) {
                    return cachedVal;
                }
            }
            GluonFontSequenceKey newKey = GluonFontSequenceKey.copyFrom(probe);
            Font.PreparedText built = original.call(text, x, y, outlineColor);
            if (built != null) {
                this.gluon$outlineKeys[slot] = newKey;
                this.gluon$outlineX[slot] = x;
                this.gluon$outlineY[slot] = y;
                this.gluon$outlineColor[slot] = outlineColor;
                this.gluon$outlineVals[slot] = built;
            }
            return built;
        } finally {
            probe.clearReferences();
        }
    }
}
