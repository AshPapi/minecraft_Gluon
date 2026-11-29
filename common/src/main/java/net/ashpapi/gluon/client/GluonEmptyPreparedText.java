package net.ashpapi.gluon.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jspecify.annotations.Nullable;

public final class GluonEmptyPreparedText implements Font.PreparedText {

    public static final Font.PreparedText INSTANCE = new GluonEmptyPreparedText();

    private GluonEmptyPreparedText() {
    }

    @Override
    public void visit(Font.GlyphVisitor visitor) {
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return null;
    }
}
