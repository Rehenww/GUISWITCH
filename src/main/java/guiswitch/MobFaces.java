package guiswitch;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_742;
import net.minecraft.class_7923;

/**
 * Kepala mob di peta, dipotong dari tekstur entity milik game (jadi ikut resource pack, termasuk
 * yang HD). Satu baris: id|tekstur|lebar,tinggi|lapisan... ; lapisan = u,v,w,h@x,y[=tekstur lain].
 * Baris berawalan "!" dipakai di versi yang tata letak teksturnya baru.
 */
final class MobFaces {
    private static final String[] TABLE = {
        "zombie|zombie/zombie|64,64|8,8,8,8@0,0",
        "husk|zombie/husk|64,64|8,8,8,8@0,0",
        "drowned|zombie/drowned|64,64|8,8,8,8@0,0",
        "zombie_villager|zombie_villager/zombie_villager|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "creeper|creeper/creeper|64,32|8,8,8,8@0,0",
        "skeleton|skeleton/skeleton|64,32|8,8,8,8@0,0",
        "stray|skeleton/stray|64,32|8,8,8,8@0,0",
        "wither_skeleton|skeleton/wither_skeleton|64,32|8,8,8,8@0,0",
        "bogged|skeleton/bogged|64,32|8,8,8,8@0,0",
        "!parched|skeleton/parched|64,64|8,8,8,8@0,0",
        "spider|spider/spider|64,32|40,12,8,8@0,0 40,12,8,8@0,0=spider_eyes",
        "cave_spider|spider/cave_spider|64,32|40,12,8,8@0,0 40,12,8,8@0,0=spider_eyes",
        "enderman|enderman/enderman|64,32|8,8,8,8@0,0 8,8,8,8@0,0=enderman/enderman_eyes",
        "villager|villager/villager|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "wandering_trader|wandering_trader|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "witch|witch|64,128|8,8,8,10@0,0 26,2,2,4@3,7",
        "pillager|illager/pillager|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "vindicator|illager/vindicator|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "evoker|illager/evoker|64,64|8,8,8,10@0,0 26,2,2,4@3,7",
        "pig|pig/pig|64,32|8,8,8,8@0,0 17,17,4,3@2,4",
        "!pig|pig/temperate_pig|64,64|8,8,8,8@0,0 17,17,4,3@2,4",
        "cow|cow/cow|64,32|6,6,8,8@0,0",
        "!cow|cow/temperate_cow|64,64|6,6,8,8@0,0 2,34,6,3@1,5",
        "mooshroom|cow/red_mooshroom|64,32|6,6,8,8@0,0",
        "!mooshroom|cow/red_mooshroom|64,64|6,6,8,8@0,0 2,34,6,3@1,5",
        "sheep|sheep/sheep|64,32|8,8,6,6@0,0",
        "chicken|chicken|64,32|3,3,4,6@0,0 16,2,4,2@0,2",
        "!chicken|chicken/temperate_chicken|64,32|3,3,4,6@0,0 16,2,4,2@0,2",
        "wolf|wolf/wolf|64,32|4,4,6,6@0,2 4,14,3,3@1.5,5 17,15,2,2@0,0 17,15,2,2@4,0",
        "cat|cat/tabby|64,32|5,5,5,4@0,1 2,26,3,2@1,3 2,12,1,1@0,0 8,12,1,1@4,0",
        "fox|fox/fox|48,32|7,11,8,6@0,2 9,21,4,2@2,6 9,2,2,2@0,0 16,2,2,2@6,0",
        "rabbit|rabbit/brown|64,32|53,1,2,5@0,0 59,1,2,5@3,0 37,5,5,4@0,5 33,10,1,1@2,7",
        "panda|panda/panda|64,64|9,15,13,10@0,0",
        "polar_bear|bear/polarbear|128,64|7,7,7,7@0,0",
        "iron_golem|iron_golem/iron_golem|128,128|8,8,8,10@0,0 26,2,2,4@3,7",
        "slime|slime/slime|64,32|8,8,8,8@0,0 34,2,2,2@1,2 34,6,2,2@5,2 34,10,1,1@4,5",
        "blaze|blaze|64,32|8,8,8,8@0,0",
        "ghast|ghast/ghast|64,32|16,16,16,16@0,0",
        "phantom|phantom|64,64|5,5,7,3@0,0 5,5,7,3@0,0=phantom_eyes",
        "piglin|piglin/piglin|64,64|8,8,10,8@0,0 32,2,4,4@3,4",
        "piglin_brute|piglin/piglin_brute|64,64|8,8,10,8@0,0 32,2,4,4@3,4",
        "zombified_piglin|piglin/zombified_piglin|64,64|8,8,10,8@0,0 32,2,4,4@3,4",
        "warden|warden/warden|128,128|10,42,16,16@0,0",
        "bee|bee/bee|64,64|10,10,7,7@0,0",
        "squid|squid/squid|64,32|12,12,12,16@0,0",
        "glow_squid|squid/glow_squid|64,32|12,12,12,16@0,0",
        "guardian|guardian|64,64|16,16,12,12@0,0",
        "creaking|creaking/creaking|64,64|6,6,6,10@0,0",
        "horse|horse/horse_brown|64,64|7,20,6,5@0,2 5,30,4,5@1,6 20,17,2,3@0,0 20,17,2,3@4,0",
        "donkey|horse/donkey|64,64|7,20,6,5@0,2 5,30,4,5@1,6 20,17,2,3@0,0 20,17,2,3@4,0",
        "mule|horse/mule|64,64|7,20,6,5@0,2 5,30,4,5@1,6 20,17,2,3@0,0 20,17,2,3@4,0",
        "llama|llama/creamy|128,64|6,20,8,9@0,0 9,9,4,4@2,5",
        "trader_llama|llama/creamy|128,64|6,20,8,9@0,0 9,9,4,4@2,5",
        "wither|wither/wither|64,64|8,8,8,8@0,0",
        "snow_golem|snow_golem|64,64|8,8,8,8@0,0",
        "allay|allay/allay|32,32|5,5,5,5@0,0",
    };
    private static final Map<String, Face> FACES = new HashMap<>();

    private static final class Face {
        final float[][] layers;
        final class_2960[] textures;
        final int texW, texH;
        float width, height;

        Face(String[] part) {
            String[] size = part[2].split(",");
            texW = Integer.parseInt(size[0]);
            texH = Integer.parseInt(size[1]);
            String[] list = part[3].split(" ");
            layers = new float[list.length][];
            textures = new class_2960[list.length];
            for (int i = 0; i < list.length; i++) {
                String[] other = list[i].split("=");
                String[] n = other[0].split("[,@]");
                layers[i] = new float[6];
                for (int k = 0; k < 6; k++) layers[i][k] = Float.parseFloat(n[k]);
                textures[i] = texture(other.length > 1 ? other[1] : part[1]);
                width = Math.max(width, layers[i][4] + layers[i][2]);
                height = Math.max(height, layers[i][5] + layers[i][3]);
            }
        }
    }

    static {
        for (String line : TABLE) {
            boolean newer = line.startsWith("!");
            if (newer && !Compat.NEW_MOB_LAYOUT) continue;
            String[] part = (newer ? line.substring(1) : line).split("\\|");
            FACES.put(part[0], new Face(part));
        }
    }

    private static class_2960 texture(String name) {
        return class_2960.method_60656("textures/entity/" + name + ".png");
    }

    /** True kalau mob ini punya gambar kepala. */
    static boolean has(class_1297 e) {
        return e instanceof class_742 || FACES.containsKey(id(e));
    }

    private static String id(class_1297 e) {
        return class_7923.field_41177.method_10221(e.method_5864()).method_12832();
    }

    /** Kepala berbingkai, sisi terpanjang {@code size} piksel GUI, berpusat di (cx, cy). */
    static void draw(class_332 ctx, class_1297 e, int cx, int cy, int size, int frame) {
        Face face = e instanceof class_1657 ? null : FACES.get(id(e));
        float fw = face == null ? 8 : face.width, fh = face == null ? 8 : face.height;
        float k = size / Math.max(fw, fh);
        int w = Math.round(fw * k), h = Math.round(fh * k);
        Ui.smooth(ctx, cx - w / 2 - 2, cy - h / 2 - 2, w + 4, h + 4, 3, frame);
        // alas gelap: bagian tekstur yang tembus pandang tidak ikut berwarna bingkai
        ctx.method_25294(cx - w / 2, cy - h / 2, cx - w / 2 + w, cy - h / 2 + h, 0xFF12141C);
        Compat.push(ctx);
        Compat.translate(ctx, cx - w / 2, cy - h / 2);
        Compat.scale(ctx, k, k);
        if (face == null) {
            class_2960 skin = Compat.skin((class_742) e);
            Compat.part(ctx, skin, 0, 0, 8, 8, 8, 8, 64, 64);
            Compat.part(ctx, skin, 0, 0, 40, 8, 8, 8, 64, 64);
        } else {
            for (int i = 0; i < face.layers.length; i++) {
                float[] l = face.layers[i];
                Compat.push(ctx);
                Compat.translate(ctx, l[4], l[5]);
                Compat.part(ctx, face.textures[i], 0, 0, (int) l[0], (int) l[1], (int) l[2], (int) l[3],
                        face.texW, face.texH);
                Compat.pop(ctx);
            }
        }
        Compat.pop(ctx);
    }
}
