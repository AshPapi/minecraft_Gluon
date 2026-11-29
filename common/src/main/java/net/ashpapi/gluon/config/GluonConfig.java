package net.ashpapi.gluon.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import net.ashpapi.gluon.platform.GluonPlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GluonConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("Gluon/Config");
    private static final String FILE_NAME = "gluon.json";
    private static final String LEGACY_FILE_NAME = "gluon.properties";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final String DEFAULT_ENTITY_CULL_WHITELIST =
            "botania:mana_burst,drg_flares:drg_flares,quark:soul_bead";
    private static final String DEFAULT_BLOCK_ENTITY_CULL_WHITELIST =
            "minecraft:beacon,create:rope_pulley,create:hose_pulley,botania:magic_missile,botania:flame_ring,botania:falling_star,betterend:eternal_pedestal";

    private static volatile boolean loaded = false;

    private static volatile boolean entityCulling = true;
    private static volatile boolean particleCulling = true;
    private static volatile boolean renderNametagsThroughWalls = true;
    private static volatile boolean clientTickCulling = true;
    private static volatile boolean solidLeaves = false;
    private static volatile boolean f3DebugInfo = true;
    private static volatile boolean ebe = true;
    private static volatile boolean ebeSodiumAdapter = true;
    private static volatile boolean ebeVitrailAdapter = true;
    private static volatile boolean moreCulling = true;
    private static volatile boolean blockStateCulling = true;
    private static volatile LeavesCullingMode leavesCullingMode = LeavesCullingMode.DEPTH;
    private static volatile int leavesCullingDepth = 2;
    private static volatile boolean includeMangroveRoots = false;
    private static volatile boolean endGatewayCulling = false;
    private static volatile boolean cullModdedBlocksByDefault = true;
    private static volatile boolean guiBatching = true;
    private static volatile boolean fontAtlasResizing = true;
    private static volatile boolean mapAtlas = true;
    private static volatile boolean skipTextTranslucencySorting = true;
    private static volatile boolean badOptimizations = true;
    private static volatile boolean alternateCurrent = true;
    private static volatile boolean alternateCurrentRuntime = true;
    private static volatile boolean lithiumDeep = true;
    private static volatile boolean noisiumC2me = true;
    private static volatile boolean fastFurnace = true;
    private static volatile boolean fastWorkbench = true;
    private static volatile boolean clumps = true;
    private static volatile boolean serverCoreMspt = true;
    private static volatile boolean ferriteCore = true;
    private static volatile boolean modernFix = true;
    private static volatile boolean krypton = true;
    private static volatile boolean fastMap = true;
    private static volatile int networkCompressionLevel = 4;

    private static volatile double msptTarget = 45.0;
    private static volatile double particleLodDistance = 30.0;
    private static volatile double particleLodDistanceSqr = 900.0;
    private static volatile double tickCullingMinDistance = 16.0;
    private static volatile double itemFrameLodRange = 16.0;
    private static volatile double itemFrameLodRangeSqr = 256.0;
    private static volatile double itemFrame3FaceRange = 4.0;
    private static volatile double itemFrame3FaceRangeSqr = 16.0;

    private static volatile String entityCullWhitelistRaw = DEFAULT_ENTITY_CULL_WHITELIST;
    private static volatile String blockEntityCullWhitelistRaw = DEFAULT_BLOCK_ENTITY_CULL_WHITELIST;
    private static volatile String tickCullWhitelistRaw = "";
    private static volatile String blockCullBlacklistRaw = "";

    private static volatile Set<String> entityCullWhitelistSet = parseIdSet(DEFAULT_ENTITY_CULL_WHITELIST);
    private static volatile Set<String> blockEntityCullWhitelistSet = parseIdSet(DEFAULT_BLOCK_ENTITY_CULL_WHITELIST);
    private static volatile Set<String> tickCullWhitelistSet = Collections.emptySet();
    private static volatile Set<String> blockCullBlacklistSet = Collections.emptySet();

    private GluonConfig() {}

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (GluonConfig.class) {
            if (loaded) {
                return;
            }
            loadInternal();
            loaded = true;
        }
    }

    private static Path resolveConfigDir() {
        try {
            Path dir = GluonPlatform.INSTANCE.getConfigDir();
            if (dir != null) {
                return dir;
            }
        } catch (Throwable ignored) {
        }
        return Path.of("config");
    }

    private static void loadInternal() {
        Path dir = resolveConfigDir();
        Path jsonPath = dir.resolve(FILE_NAME);
        JsonObject root = new JsonObject();
        boolean jsonExisted = Files.isRegularFile(jsonPath);
        boolean needsWrite = !jsonExisted;

        if (jsonExisted) {
            try (Reader reader = Files.newBufferedReader(jsonPath, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) {
                    root = parsed.getAsJsonObject();
                } else {
                    needsWrite = true;
                }
            } catch (Throwable t) {
                LOGGER.warn("Failed to read {}; using defaults.", jsonPath, t);
                root = new JsonObject();
                needsWrite = true;
            }
        } else {
            Path legacyPath = dir.resolve(LEGACY_FILE_NAME);
            if (Files.isRegularFile(legacyPath)) {
                Properties props = new Properties();
                try (Reader reader = Files.newBufferedReader(legacyPath, StandardCharsets.UTF_8)) {
                    props.load(reader);
                    for (String name : props.stringPropertyNames()) {
                        root.addProperty(name, props.getProperty(name));
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        boolean[] modified = new boolean[]{needsWrite};
        entityCulling = readBool(root, "entityCulling", true, modified);
        particleCulling = readBool(root, "particleCulling", true, modified);
        renderNametagsThroughWalls = readBool(root, "renderNametagsThroughWalls", true, modified);
        clientTickCulling = readBool(root, "clientTickCulling", true, modified);
        solidLeaves = readBool(root, "solidLeaves", false, modified);
        f3DebugInfo = readBool(root, "f3DebugInfo", true, modified);
        ebe = readBool(root, "ebe", true, modified);
        ebeSodiumAdapter = readBool(root, "ebeSodiumAdapter", true, modified);
        ebeVitrailAdapter = readBool(root, "ebeVitrailAdapter", true, modified);
        moreCulling = readBool(root, "moreCulling", true, modified);
        blockStateCulling = readBool(root, "blockStateCulling", true, modified);
        leavesCullingMode = readLeavesMode(root, "leavesCullingMode", LeavesCullingMode.DEPTH, modified);
        leavesCullingDepth = readInt(root, "leavesCullingDepth", 2, 1, 4, modified);
        includeMangroveRoots = readBool(root, "includeMangroveRoots", false, modified);
        endGatewayCulling = readBool(root, "endGatewayCulling", false, modified);
        cullModdedBlocksByDefault = readBool(root, "cullModdedBlocksByDefault", true, modified);
        guiBatching = readBool(root, "guiBatching", true, modified);
        fontAtlasResizing = readBool(root, "fontAtlasResizing", true, modified);
        mapAtlas = readBool(root, "mapAtlas", true, modified);
        skipTextTranslucencySorting = readBool(root, "skipTextTranslucencySorting", true, modified);
        badOptimizations = readBool(root, "badOptimizations", true, modified);
        alternateCurrent = readBool(root, "alternateCurrent", true, modified);
        alternateCurrentRuntime = alternateCurrent;
        lithiumDeep = readBool(root, "lithiumDeep", true, modified);
        noisiumC2me = readBool(root, "noisiumC2me", true, modified);
        fastFurnace = readBool(root, "fastFurnace", true, modified);
        fastWorkbench = readBool(root, "fastWorkbench", true, modified);
        clumps = readBool(root, "clumps", true, modified);
        serverCoreMspt = readBool(root, "serverCoreMspt", true, modified);
        ferriteCore = readBool(root, "ferriteCore", true, modified);
        modernFix = readBool(root, "modernFix", true, modified);
        krypton = readBool(root, "krypton", true, modified);
        fastMap = readBool(root, "fastMap", true, modified);
        networkCompressionLevel = readInt(root, "networkCompressionLevel", 4, -1, 9, modified);

        msptTarget = readDouble(root, "msptTarget", 45.0, 10.0, 100.0, modified);
        particleLodDistance = readDouble(root, "particleLodDistance", 30.0, 12.0, 128.0, modified);
        particleLodDistanceSqr = particleLodDistance * particleLodDistance;
        tickCullingMinDistance = readDouble(root, "tickCullingMinDistance", 16.0, 4.0, 128.0, modified);
        itemFrameLodRange = readDouble(root, "itemFrameLodRange", 16.0, 4.0, 128.0, modified);
        itemFrameLodRangeSqr = itemFrameLodRange * itemFrameLodRange;
        itemFrame3FaceRange = readDouble(root, "itemFrame3FaceRange", 4.0, 1.0, 64.0, modified);
        itemFrame3FaceRangeSqr = itemFrame3FaceRange * itemFrame3FaceRange;

        entityCullWhitelistRaw = readString(root, "entityCullWhitelist", DEFAULT_ENTITY_CULL_WHITELIST, modified);
        blockEntityCullWhitelistRaw = readString(root, "blockEntityCullWhitelist", DEFAULT_BLOCK_ENTITY_CULL_WHITELIST, modified);
        tickCullWhitelistRaw = readString(root, "tickCullWhitelist", "", modified);
        blockCullBlacklistRaw = readString(root, "blockCullBlacklist", "", modified);

        entityCullWhitelistSet = parseIdSet(entityCullWhitelistRaw);
        blockEntityCullWhitelistSet = parseIdSet(blockEntityCullWhitelistRaw);
        tickCullWhitelistSet = parseIdSet(tickCullWhitelistRaw);
        blockCullBlacklistSet = parseValidatedIdSet(blockCullBlacklistRaw);

        if (modified[0]) {
            writeConfig(jsonPath);
        }
    }

    private static boolean readBool(JsonObject obj, String key, boolean def, boolean[] modified) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            modified[0] = true;
            return def;
        }
        if (el.getAsJsonPrimitive().isBoolean()) {
            return el.getAsBoolean();
        }
        String trimmed = el.getAsString().trim();
        if ("true".equalsIgnoreCase(trimmed)) {
            modified[0] = true;
            return true;
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            modified[0] = true;
            return false;
        }
        LOGGER.warn("Invalid boolean for '{}'; falling back to default {}.", key, def);
        modified[0] = true;
        return def;
    }

    private static double readDouble(JsonObject obj, String key, double def, double min, double max, boolean[] modified) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            modified[0] = true;
            return def;
        }
        try {
            double val = el.getAsJsonPrimitive().isNumber() ? el.getAsDouble() : Double.parseDouble(el.getAsString().trim());
            if (!el.getAsJsonPrimitive().isNumber()) {
                modified[0] = true;
            }
            if (Double.isNaN(val) || Double.isInfinite(val) || val < min || val > max) {
                LOGGER.warn("Out-of-range value for '{}' ({}, expected {}..{}); falling back to {}.", key, val, min, max, def);
                modified[0] = true;
                return def;
            }
            return val;
        } catch (NumberFormatException ignored) {
            LOGGER.warn("Invalid number for '{}'; falling back to {}.", key, def);
            modified[0] = true;
            return def;
        }
    }

    private static int readInt(JsonObject obj, String key, int def, int min, int max, boolean[] modified) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            modified[0] = true;
            return def;
        }
        try {
            int val = el.getAsJsonPrimitive().isNumber() ? el.getAsInt() : Integer.parseInt(el.getAsString().trim());
            if (!el.getAsJsonPrimitive().isNumber()) {
                modified[0] = true;
            }
            if (val < min || val > max) {
                LOGGER.warn("Out-of-range value for '{}' ({}, expected {}..{}); falling back to {}.", key, val, min, max, def);
                modified[0] = true;
                return def;
            }
            return val;
        } catch (NumberFormatException ignored) {
            LOGGER.warn("Invalid integer for '{}'; falling back to {}.", key, def);
            modified[0] = true;
            return def;
        }
    }

    private static LeavesCullingMode readLeavesMode(JsonObject obj, String key, LeavesCullingMode def, boolean[] modified) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            modified[0] = true;
            return def;
        }
        String raw = el.getAsString();
        LeavesCullingMode parsed = LeavesCullingMode.fromString(raw, def);
        if (parsed == null) {
            LOGGER.warn("Invalid leavesCullingMode '{}' ('{}'); falling back to {}.", key, raw, def);
            modified[0] = true;
            return def;
        }
        return parsed;
    }

    private static String readString(JsonObject obj, String key, String def, boolean[] modified) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            modified[0] = true;
            return def;
        }
        return el.getAsString().trim();
    }

    private static Set<String> parseIdSet(String csv) {
        if (csv == null || csv.isBlank()) {
            return Collections.emptySet();
        }
        String[] parts = csv.split(",");
        Set<String> set = new HashSet<>(parts.length * 2);
        for (String part : parts) {
            String token = part.trim().toLowerCase(Locale.ROOT);
            if (!token.isEmpty()) {
                if (token.indexOf(':') < 0) {
                    token = "minecraft:" + token;
                }
                set.add(token);
            }
        }
        return set.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(set);
    }

    private static Set<String> parseValidatedIdSet(String csv) {
        if (csv == null || csv.isBlank()) {
            return Collections.emptySet();
        }
        String[] parts = csv.split(",");
        Set<String> set = new HashSet<>(parts.length * 2);
        for (String part : parts) {
            String token = part.trim().toLowerCase(Locale.ROOT);
            if (token.isEmpty()) {
                continue;
            }
            if (token.indexOf(':') < 0) {
                token = "minecraft:" + token;
            }
            if (isValidResourceId(token)) {
                set.add(token);
            } else {
                LOGGER.warn("Ignoring malformed block identifier '{}' in blockCullBlacklist.", part.trim());
            }
        }
        return set.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(set);
    }

    private static boolean isValidResourceId(String id) {
        int colon = id.indexOf(':');
        if (colon <= 0 || colon >= id.length() - 1 || id.indexOf(':', colon + 1) >= 0) {
            return false;
        }
        for (int i = 0; i < colon; i++) {
            char c = id.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.')) {
                return false;
            }
        }
        for (int i = colon + 1, n = id.length(); i < n; i++) {
            char c = id.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.' || c == '/')) {
                return false;
            }
        }
        return true;
    }

    private static void writeConfig(Path path) {
        JsonObject out = new JsonObject();
        out.addProperty("entityCulling", entityCulling);
        out.addProperty("particleCulling", particleCulling);
        out.addProperty("renderNametagsThroughWalls", renderNametagsThroughWalls);
        out.addProperty("clientTickCulling", clientTickCulling);
        out.addProperty("solidLeaves", solidLeaves);
        out.addProperty("f3DebugInfo", f3DebugInfo);
        out.addProperty("ebe", ebe);
        out.addProperty("ebeSodiumAdapter", ebeSodiumAdapter);
        out.addProperty("ebeVitrailAdapter", ebeVitrailAdapter);
        out.addProperty("moreCulling", moreCulling);
        out.addProperty("blockStateCulling", blockStateCulling);
        out.addProperty("leavesCullingMode", leavesCullingMode.name());
        out.addProperty("leavesCullingDepth", leavesCullingDepth);
        out.addProperty("includeMangroveRoots", includeMangroveRoots);
        out.addProperty("endGatewayCulling", endGatewayCulling);
        out.addProperty("cullModdedBlocksByDefault", cullModdedBlocksByDefault);
        out.addProperty("guiBatching", guiBatching);
        out.addProperty("fontAtlasResizing", fontAtlasResizing);
        out.addProperty("mapAtlas", mapAtlas);
        out.addProperty("skipTextTranslucencySorting", skipTextTranslucencySorting);
        out.addProperty("badOptimizations", badOptimizations);
        out.addProperty("alternateCurrent", alternateCurrent);
        out.addProperty("lithiumDeep", lithiumDeep);
        out.addProperty("noisiumC2me", noisiumC2me);
        out.addProperty("fastFurnace", fastFurnace);
        out.addProperty("fastWorkbench", fastWorkbench);
        out.addProperty("clumps", clumps);
        out.addProperty("serverCoreMspt", serverCoreMspt);
        out.addProperty("ferriteCore", ferriteCore);
        out.addProperty("modernFix", modernFix);
        out.addProperty("krypton", krypton);
        out.addProperty("fastMap", fastMap);
        out.addProperty("networkCompressionLevel", networkCompressionLevel);
        out.addProperty("msptTarget", msptTarget);
        out.addProperty("particleLodDistance", particleLodDistance);
        out.addProperty("tickCullingMinDistance", tickCullingMinDistance);
        out.addProperty("itemFrameLodRange", itemFrameLodRange);
        out.addProperty("itemFrame3FaceRange", itemFrame3FaceRange);
        out.addProperty("entityCullWhitelist", entityCullWhitelistRaw);
        out.addProperty("blockEntityCullWhitelist", blockEntityCullWhitelistRaw);
        out.addProperty("tickCullWhitelist", tickCullWhitelistRaw);
        out.addProperty("blockCullBlacklist", blockCullBlacklistRaw);

        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, GSON.toJson(out) + '\n', StandardCharsets.UTF_8);
        } catch (IOException t) {
            LOGGER.warn("Unable to write config file {}.", path, t);
        }
    }

    public static boolean entityCulling() { ensureLoaded(); return entityCulling; }
    public static boolean particleCulling() { ensureLoaded(); return particleCulling; }
    public static boolean renderNametagsThroughWalls() { ensureLoaded(); return renderNametagsThroughWalls; }
    public static boolean clientTickCulling() { ensureLoaded(); return clientTickCulling; }
    public static boolean solidLeaves() { ensureLoaded(); return solidLeaves; }
    public static boolean f3DebugInfo() { ensureLoaded(); return f3DebugInfo; }
    public static boolean ebe() { ensureLoaded(); return ebe; }
    public static boolean ebeSodiumAdapter() { ensureLoaded(); return ebeSodiumAdapter; }
    public static boolean ebeVitrailAdapter() { ensureLoaded(); return ebeVitrailAdapter; }
    public static boolean moreCulling() { ensureLoaded(); return moreCulling; }
    public static boolean guiBatching() { ensureLoaded(); return guiBatching; }
    public static boolean badOptimizations() { ensureLoaded(); return badOptimizations; }
    public static boolean alternateCurrent() { ensureLoaded(); return alternateCurrent; }
    public static boolean lithiumDeep() { ensureLoaded(); return lithiumDeep; }
    public static boolean noisiumC2me() { ensureLoaded(); return noisiumC2me; }
    public static boolean fastFurnace() { ensureLoaded(); return fastFurnace; }
    public static boolean clumps() { ensureLoaded(); return clumps; }
    public static boolean serverCoreMspt() { ensureLoaded(); return serverCoreMspt; }
    public static boolean ferriteCore() { ensureLoaded(); return ferriteCore; }
    public static boolean modernFix() { ensureLoaded(); return modernFix; }
    public static boolean krypton() { ensureLoaded(); return krypton; }
    public static double msptTarget() { ensureLoaded(); return msptTarget; }
    public static double particleLodDistance() { ensureLoaded(); return particleLodDistance; }
    public static double particleLodDistanceSqr() { ensureLoaded(); return particleLodDistanceSqr; }
    public static double tickCullingMinDistance() { ensureLoaded(); return tickCullingMinDistance; }
    public static Set<String> entityCullWhitelistSet() { ensureLoaded(); return entityCullWhitelistSet; }
    public static Set<String> blockEntityCullWhitelistSet() { ensureLoaded(); return blockEntityCullWhitelistSet; }
    public static Set<String> tickCullWhitelistSet() { ensureLoaded(); return tickCullWhitelistSet; }
    public static Set<String> blockCullBlacklistSet() { ensureLoaded(); return blockCullBlacklistSet; }
    public static boolean blockStateCulling() { ensureLoaded(); return blockStateCulling; }
    public static LeavesCullingMode leavesCullingMode() { ensureLoaded(); return leavesCullingMode; }
    public static int leavesCullingDepth() { ensureLoaded(); return leavesCullingDepth; }
    public static boolean includeMangroveRoots() { ensureLoaded(); return includeMangroveRoots; }
    public static boolean endGatewayCulling() { ensureLoaded(); return endGatewayCulling; }
    public static boolean cullModdedBlocksByDefault() { ensureLoaded(); return cullModdedBlocksByDefault; }
    public static double itemFrameLodRangeSqr() { ensureLoaded(); return itemFrameLodRangeSqr; }
    public static double itemFrame3FaceRangeSqr() { ensureLoaded(); return itemFrame3FaceRangeSqr; }

    public static boolean rawSolidLeaves() { return solidLeaves; }
    public static boolean rawBlockStateCulling() { return blockStateCulling; }
    public static LeavesCullingMode rawLeavesCullingMode() { return leavesCullingMode; }
    public static int rawLeavesCullingDepth() { return leavesCullingDepth; }
    public static boolean rawIncludeMangroveRoots() { return includeMangroveRoots; }
    public static boolean rawEndGatewayCulling() { return endGatewayCulling; }
    public static double rawItemFrameLodRangeSqr() { return itemFrameLodRangeSqr; }
    public static double rawItemFrame3FaceRangeSqr() { return itemFrame3FaceRangeSqr; }

    public static boolean fontAtlasResizing() { ensureLoaded(); return fontAtlasResizing; }
    public static boolean rawFontAtlasResizing() { return fontAtlasResizing; }
    public static boolean mapAtlas() { ensureLoaded(); return mapAtlas; }
    public static boolean rawMapAtlas() { return mapAtlas; }
    public static boolean skipTextTranslucencySorting() { ensureLoaded(); return skipTextTranslucencySorting; }
    public static boolean rawAlternateCurrentRuntime() { return alternateCurrentRuntime; }
    public static void setAlternateCurrentRuntime(boolean enabled) { alternateCurrentRuntime = enabled; }
    public static boolean fastWorkbench() { ensureLoaded(); return fastWorkbench; }
    public static boolean fastMap() { ensureLoaded(); return fastMap; }
    public static int networkCompressionLevel() { ensureLoaded(); return networkCompressionLevel; }
    public static int rawNetworkCompressionLevel() { return networkCompressionLevel; }
    public static double rawMsptTarget() { return msptTarget; }

    public static List<String> getDisabledGroups() {
        ensureLoaded();
        List<String> list = new ArrayList<>();
        if (!entityCulling) list.add("entityCulling");
        if (!particleCulling) list.add("particleCulling");
        if (!clientTickCulling) list.add("clientTickCulling");
        if (!ebe) list.add("ebe");
        if (!ebeSodiumAdapter) list.add("ebeSodiumAdapter");
        if (!ebeVitrailAdapter) list.add("ebeVitrailAdapter");
        if (!moreCulling) list.add("moreCulling");
        if (!guiBatching) list.add("guiBatching");
        if (!fontAtlasResizing) list.add("fontAtlasResizing");
        if (!mapAtlas) list.add("mapAtlas");
        if (!skipTextTranslucencySorting) list.add("skipTextTranslucencySorting");
        if (!badOptimizations) list.add("badOptimizations");
        if (!alternateCurrent) list.add("alternateCurrent");
        if (!lithiumDeep) list.add("lithiumDeep");
        if (!noisiumC2me) list.add("noisiumC2me");
        if (!fastFurnace) list.add("fastFurnace");
        if (!fastWorkbench) list.add("fastWorkbench");
        if (!clumps) list.add("clumps");
        if (!serverCoreMspt) list.add("serverCoreMspt");
        if (!ferriteCore) list.add("ferriteCore");
        if (!modernFix) list.add("modernFix");
        if (!krypton) list.add("krypton");
        if (!fastMap) list.add("fastMap");
        return Collections.unmodifiableList(list);
    }
}
