package net.ashpapi.gluon.client.culling;

import net.minecraft.client.resources.model.geometry.ItemQuads;

public interface GluonCullableItemQuads {

    default ItemQuads gluon$getFiltered(int dirMask6) {
        return (ItemQuads) (Object) this;
    }
}
