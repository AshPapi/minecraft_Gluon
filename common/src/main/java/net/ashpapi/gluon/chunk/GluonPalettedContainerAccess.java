package net.ashpapi.gluon.chunk;

import net.ashpapi.gluon.mixin.chunk.PalettedContainerDataAccessor;
import org.jspecify.annotations.Nullable;

public interface GluonPalettedContainerAccess<T> {
    @Nullable PalettedContainerDataAccessor<T> gluon$getDataAccessor();
}
