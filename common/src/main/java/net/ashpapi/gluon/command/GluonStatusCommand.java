package net.ashpapi.gluon.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.ashpapi.gluon.GluonMod;
import net.ashpapi.gluon.config.GluonConfig;
import net.ashpapi.gluon.mixin.GluonMixinPlugin;
import net.ashpapi.gluon.server.GluonMsptController;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class GluonStatusCommand {

    private static volatile @Nullable Supplier<String> clientEbeProvider;
    private static volatile @Nullable Supplier<String> clientOcclusionProvider;

    private GluonStatusCommand() {}

    public static void registerClientStatusProvider(
            Supplier<String> ebeProvider,
            Supplier<String> occlusionProvider
    ) {
        clientEbeProvider = ebeProvider;
        clientOcclusionProvider = occlusionProvider;
    }

    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("gluon")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("status").executes(ctx -> {
                            ctx.getSource().sendSuccess(GluonStatusCommand::buildServerStatusComponent, false);
                            return 1;
                        }))
                        .then(Commands.literal("redstone")
                                .executes(ctx -> setRedstoneRuntime(ctx.getSource(), !GluonConfig.rawAlternateCurrentRuntime()))
                                .then(Commands.literal("on").executes(ctx -> setRedstoneRuntime(ctx.getSource(), true)))
                                .then(Commands.literal("off").executes(ctx -> setRedstoneRuntime(ctx.getSource(), false)))
                        )
        );
    }

    private static int setRedstoneRuntime(CommandSourceStack source, boolean enabled) {
        GluonConfig.setAlternateCurrentRuntime(enabled);
        String mode = enabled ? "Wavefront (Alternate Current)" : "Vanilla DefaultRedstoneWireEvaluator";
        source.sendSuccess(
                () -> Component.literal("[" + GluonMod.MOD_NAME + "] Redstone solver: " + mode),
                true
        );
        return 1;
    }

    public static void registerClient(CommandDispatcher<CommandSourceStack> dispatcher) {
        registerClientGeneric(dispatcher, (src, msg) -> src.sendSuccess(() -> msg, false));
    }

    public static <S> void registerClientGeneric(
            CommandDispatcher<S> dispatcher,
            BiConsumer<S, Component> feedbackSender
    ) {
        dispatcher.register(
                LiteralArgumentBuilder.<S>literal("gluon")
                        .then(LiteralArgumentBuilder.<S>literal("client").executes(ctx -> {
                            feedbackSender.accept(ctx.getSource(), buildClientStatusComponent());
                            return 1;
                        }))
        );
    }

    public static Component buildServerStatusComponent() {
        int active = GluonMixinPlugin.getActiveMixinCount();
        int disabled = GluonMixinPlugin.getDisabledMixinCount();
        List<String> reasons = GluonMixinPlugin.getDisableReasons();
        String reasonStr = reasons.isEmpty() ? "none" : String.join(", ", reasons);

        double mspt = GluonMsptController.getAverageMspt();
        double target = GluonConfig.msptTarget();
        int aiInterval = GluonMsptController.getAiThrottleInterval();
        String acState = GluonConfig.rawAlternateCurrentRuntime() ? "on" : "off";

        String msg = String.format(
                Locale.ROOT,
                "[%s v%s Server] Mixins: active=%d, disabled=%d | Yield/Off: %s | MSPT: %.2f ms (target %.1f, AI=%dt) | AC: %s",
                GluonMod.MOD_NAME,
                GluonMod.MOD_VERSION,
                active,
                disabled,
                reasonStr,
                mspt,
                target,
                aiInterval,
                acState
        );
        return Component.literal(msg);
    }

    public static Component buildClientStatusComponent() {
        int active = GluonMixinPlugin.getActiveMixinCount();
        int disabled = GluonMixinPlugin.getDisabledMixinCount();
        List<String> reasons = GluonMixinPlugin.getDisableReasons();
        String reasonStr = reasons.isEmpty() ? "none" : String.join(", ", reasons);

        Supplier<String> ebeSup = clientEbeProvider;
        String ebeStatus = ebeSup != null ? ebeSup.get() : "server-only";

        Supplier<String> occSup = clientOcclusionProvider;
        String occStatus = occSup != null ? occSup.get() : "server-only";

        String msg = String.format(
                Locale.ROOT,
                "[%s v%s Client] Mixins: active=%d, disabled=%d | Yield/Off: %s | EBE: %s | Occlusion: %s | ParticleLOD: %.0fb",
                GluonMod.MOD_NAME,
                GluonMod.MOD_VERSION,
                active,
                disabled,
                reasonStr,
                ebeStatus,
                occStatus,
                GluonConfig.particleLodDistance()
        );
        return Component.literal(msg);
    }
}
