package net.ashpapi.gluon.access;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.level.block.entity.SignText;
import org.jspecify.annotations.Nullable;

public interface GluonSignTextCache {

    FormattedText.ContentConsumer<Boolean> GLUON$NON_EMPTY_VISITOR =
            content -> content.isEmpty() ? Optional.empty() : Optional.of(Boolean.TRUE);

    default boolean gluon$hasVisibleMessage(boolean filtered) {
        return gluon$computeVisibleMessage((SignText) this, filtered);
    }

    default @Nullable Object gluon$getClientRenderCache() {
        return null;
    }

    default void gluon$setClientRenderCache(@Nullable Object cache) {
    }

    static boolean gluon$computeVisibleMessage(SignText signText, boolean filtered) {
        List<Component> messages = signText.getMessages(filtered);
        for (int i = 0, n = messages.size(); i < n; i++) {
            Component line = messages.get(i);
            if (line != null && line != CommonComponents.EMPTY && line.visit(GLUON$NON_EMPTY_VISITOR).isPresent()) {
                return true;
            }
        }
        return false;
    }
}
