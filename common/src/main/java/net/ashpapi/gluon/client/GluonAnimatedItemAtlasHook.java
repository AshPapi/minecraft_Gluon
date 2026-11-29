package net.ashpapi.gluon.client;

import net.minecraft.client.gui.render.GuiItemAtlas;
import org.jspecify.annotations.Nullable;

public interface GluonAnimatedItemAtlasHook {

    void gluon$setAnimatedDelegate(@Nullable GuiItemAtlas delegate);

    void gluon$markAsAnimatedAtlas(boolean needsClearThisFrame);
}
