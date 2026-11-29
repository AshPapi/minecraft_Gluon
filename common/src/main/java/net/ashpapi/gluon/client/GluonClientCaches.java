package net.ashpapi.gluon.client;

import com.google.common.cache.LoadingCache;
import java.util.concurrent.atomic.AtomicInteger;
import net.ashpapi.gluon.mixin.core.DataComponentsAccessor;
import net.ashpapi.gluon.mixin.core.EncoderCacheAccessor;
import net.minecraft.util.EncoderCache;

public final class GluonClientCaches {

    private static final AtomicInteger EPOCH = new AtomicInteger(1);

    private GluonClientCaches() {}

    public static int epoch() {
        return EPOCH.get();
    }

    public static void invalidateAll() {
        EPOCH.incrementAndGet();
    }

    public static byte packPairFlags(boolean bit0, boolean bit1) {
        int v = bit0 ? 1 : 0;
        if (bit1) {
            v |= 2;
        }
        return (byte) v;
    }

    public static void invalidateEncoderCache() {
        EncoderCache encoderCache = DataComponentsAccessor.gluon$getEncoderCache();
        if (encoderCache != null) {
            LoadingCache<?, ?> cache = ((EncoderCacheAccessor) encoderCache).gluon$getCache();
            if (cache != null) {
                cache.invalidateAll();
            }
        }
    }
}
