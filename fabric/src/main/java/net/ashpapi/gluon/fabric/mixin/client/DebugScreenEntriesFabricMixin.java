package net.ashpapi.gluon.fabric.mixin.client;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.ashpapi.gluon.client.GluonClient;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DebugScreenEntries.class, priority = 1500)
public abstract class DebugScreenEntriesFabricMixin {

    @Shadow
    @Final
    @Mutable
    public static Map<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> PROFILES;

    @Shadow
    private static Identifier register(Identifier id, DebugScreenEntry entry) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void gluon$registerGluonDebugEntry(CallbackInfo ci) {
        register(GluonClient.GLUON_ENTRY_ID, GluonClient.GLUON_DEBUG_ENTRY);
        EnumMap<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> copied =
                new EnumMap<>(DebugScreenProfile.class);
        if (PROFILES != null) {
            for (Map.Entry<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> entry : PROFILES.entrySet()) {
                copied.put(entry.getKey(), new LinkedHashMap<>(entry.getValue()));
            }
        }
        copied.computeIfAbsent(DebugScreenProfile.DEFAULT, k -> new LinkedHashMap<>())
                .putIfAbsent(GluonClient.GLUON_ENTRY_ID, DebugScreenEntryStatus.IN_OVERLAY);
        copied.computeIfAbsent(DebugScreenProfile.PERFORMANCE, k -> new LinkedHashMap<>())
                .putIfAbsent(GluonClient.GLUON_ENTRY_ID, DebugScreenEntryStatus.IN_OVERLAY);

        EnumMap<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> frozen =
                new EnumMap<>(DebugScreenProfile.class);
        for (Map.Entry<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> entry : copied.entrySet()) {
            frozen.put(entry.getKey(), Collections.unmodifiableMap(entry.getValue()));
        }
        PROFILES = Collections.unmodifiableMap(frozen);
    }
}
