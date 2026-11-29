package net.ashpapi.gluon.client;

import java.util.concurrent.ConcurrentHashMap;
import net.ashpapi.gluon.client.platform.GluonClientHooks;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class GluonQuadCanonicalizer {

    private static final int MAX_VEC_ENTRIES = 131072;
    private static final int MAX_META_ENTRIES = 65536;
    private static final int MAX_QUAD_ENTRIES = 262144;

    private static final ConcurrentHashMap<Vector3fc, Vector3fc> VEC_POOL = new ConcurrentHashMap<>(4096);
    private static final ConcurrentHashMap<BakedQuad.MaterialInfo, BakedQuad.MaterialInfo> MATERIAL_POOL = new ConcurrentHashMap<>(2048);
    private static final ConcurrentHashMap<BakedQuad, BakedQuad> QUAD_POOL = new ConcurrentHashMap<>(8192);

    private GluonQuadCanonicalizer() {}

    public static BakedQuad canonicalize(BakedQuad quad) {
        if (quad == null) {
            return null;
        }
        BakedQuad existing = QUAD_POOL.get(quad);
        if (existing != null) {
            return existing;
        }

        Vector3fc p0 = internVec(quad.position0());
        Vector3fc p1 = internVec(quad.position1());
        Vector3fc p2 = internVec(quad.position2());
        Vector3fc p3 = internVec(quad.position3());
        BakedQuad.MaterialInfo mat = internMaterial(quad.materialInfo());

        BakedQuad target = GluonClientHooks.INSTANCE.rebuildCanonicalQuad(quad, p0, p1, p2, p3, mat);

        if (QUAD_POOL.size() < MAX_QUAD_ENTRIES) {
            BakedQuad raced = QUAD_POOL.putIfAbsent(target, target);
            if (raced != null) {
                return raced;
            }
        }
        return target;
    }

    private static Vector3fc internVec(Vector3fc vec) {
        if (vec == null) {
            return null;
        }
        Vector3fc existing = VEC_POOL.get(vec);
        if (existing != null) {
            return existing;
        }
        if (VEC_POOL.size() < MAX_VEC_ENTRIES) {
            Vector3fc copy = new Vector3f(vec.x(), vec.y(), vec.z());
            Vector3fc raced = VEC_POOL.putIfAbsent(copy, copy);
            return raced != null ? raced : copy;
        }
        return vec;
    }

    private static BakedQuad.MaterialInfo internMaterial(BakedQuad.MaterialInfo info) {
        if (info == null) {
            return null;
        }
        BakedQuad.MaterialInfo existing = MATERIAL_POOL.get(info);
        if (existing != null) {
            return existing;
        }
        if (MATERIAL_POOL.size() < MAX_META_ENTRIES) {
            BakedQuad.MaterialInfo raced = MATERIAL_POOL.putIfAbsent(info, info);
            return raced != null ? raced : info;
        }
        return info;
    }

    public static void clear() {
        VEC_POOL.clear();
        MATERIAL_POOL.clear();
        QUAD_POOL.clear();
        GluonClientHooks.INSTANCE.clearExtraQuadPools();
    }
}
