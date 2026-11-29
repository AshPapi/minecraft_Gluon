package net.ashpapi.gluon.client;

import org.joml.Vector3f;

public final class GluonVertexScratch {

    public static final ThreadLocal<Vector3f> NORMAL = ThreadLocal.withInitial(Vector3f::new);

    private GluonVertexScratch() {
    }
}
