package com.op.minerhelper;

import com.google.gson.*;
import net.minecraft.core.BlockPos;

import java.nio.file.*;
import java.util.*;

public class Config {
    public static final LinkedHashSet<BlockPos> savedTargets = new LinkedHashSet<>();
    public static final LinkedHashSet<BlockPos> TARGETS = new LinkedHashSet<>();

    public static boolean miningEnabled = false;
    public static boolean renderTargets = true;
    public static boolean autoLook      = true;
    public static boolean autoWalk      = true;
    public static int     breakCooldown = 4;
    public static double  breakReach    = 4.3;
    public static int     pathMaxNodes  = 4000;
    public static int     pathRecalcTicks = 20;

    public static boolean minaEnabled     = true;
    public static int     minaIntervalSec = 30;
    public static int     minaTicksLeft   = 30 * 20;
    public static String  minaCommand     = "/mina resetar";

    public static List<BlockPos> currentPath = new ArrayList<>();
    public static int pathIndex = 0;
    public static int pathAge   = 0;
    public static BlockPos currentTarget = null;

    private static final Path CFG = Paths.get("config", "minerhelper.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void addSaved(BlockPos p) {
        if (savedTargets.remove(p)) {
            TARGETS.remove(p);
        } else {
            savedTargets.add(p);
            TARGETS.add(p);
        }
        save();
    }

    public static void clearAll() {
        savedTargets.clear();
        TARGETS.clear();
        currentPath.clear();
        pathIndex = 0;
        currentTarget = null;
        save();
    }

    public static void restoreTargets() {
        TARGETS.clear();
        TARGETS.addAll(savedTargets);
        currentPath.clear();
        pathIndex = 0;
        currentTarget = null;
        pathAge = 0;
    }

    public static void load() {
        try {
            if (!Files.exists(CFG)) return;
            String s = Files.readString(CFG);
            JsonObject o = JsonParser.parseString(s).getAsJsonObject();

            autoLook      = !o.has("autoLook")      || o.get("autoLook").getAsBoolean();
            autoWalk      = !o.has("autoWalk")      || o.get("autoWalk").getAsBoolean();
            renderTargets = !o.has("renderTargets") || o.get("renderTargets").getAsBoolean();
            breakCooldown = o.has("breakCooldown") ? o.get("breakCooldown").getAsInt() : 4;
            breakReach    = o.has("breakReach")    ? o.get("breakReach").getAsDouble() : 4.3;
            minaEnabled     = !o.has("minaEnabled") || o.get("minaEnabled").getAsBoolean();
            minaIntervalSec = o.has("minaIntervalSec") ? o.get("minaIntervalSec").getAsInt() : 30;
            minaCommand     = o.has("minaCommand") ? o.get("minaCommand").getAsString() : "/mina resetar";
            minaTicksLeft   = minaIntervalSec * 20;

            savedTargets.clear();
            if (o.has("savedTargets")) {
                for (JsonElement e : o.getAsJsonArray("savedTargets")) {
                    JsonArray a = e.getAsJsonArray();
                    savedTargets.add(new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()));
                }
            }
            restoreTargets();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("autoLook", autoLook);
            o.addProperty("autoWalk", autoWalk);
            o.addProperty("renderTargets", renderTargets);
            o.addProperty("breakCooldown", breakCooldown);
            o.addProperty("breakReach", breakReach);
            o.addProperty("minaEnabled", minaEnabled);
            o.addProperty("minaIntervalSec", minaIntervalSec);
            o.addProperty("minaCommand", minaCommand);

            JsonArray arr = new JsonArray();
            for (BlockPos p : savedTargets) {
                JsonArray a = new JsonArray();
                a.add(p.getX()); a.add(p.getY()); a.add(p.getZ());
                arr.add(a);
            }
            o.add("savedTargets", arr);

            Files.createDirectories(CFG.getParent());
            Files.writeString(CFG, GSON.toJson(o));
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
