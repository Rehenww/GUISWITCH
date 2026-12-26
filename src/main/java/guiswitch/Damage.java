package guiswitch;

import net.minecraft.*;

import java.util.*;

/**
 * Indikator damage: jenis serangan yang diterima (warna tepi layar, arah penyerang, angka) dan damage
 * yang diberikan ke mob beserta sisa darahnya.
 */
final class Damage {
    enum Kind {
        MELEE("Melee", 0xFF4A4A), PROJECTILE("Projectile", 0xFFC24A), EXPLOSION("Explosion", 0xFF8A2A),
        FIRE("Fire", 0xFF6A1F), LAVA("Lava", 0xFF4A00), FALL("Fall", 0xD8C8A0), DROWN("Drowning", 0x3FA9FF),
        MAGIC("Magic", 0xB86BFF), WITHER("Wither", 0x8A8A9A), FREEZE("Freezing", 0x9FE8FF),
        STARVE("Starving", 0xC9963A), OTHER("Damage", 0xFF5A6A);

        final String label;
        final int color;

        Kind(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    /** Nama sumber damage bawaan Minecraft menjadi jenis tampilan. */
    static Kind kind(String name) {
        if (name == null) return Kind.OTHER;
        switch (name) {
            case "mob": case "player": case "sting": case "mob_attack": return Kind.MELEE;
            case "arrow": case "trident": case "thrown": case "mobProjectile": case "spit": case "fireball":
            case "unattributedFireball": case "witherSkull": case "wind_charge": case "fireworks": return Kind.PROJECTILE;
            case "explosion": case "explosion.player": case "badRespawnPoint": return Kind.EXPLOSION;
            case "inFire": case "onFire": case "campfire": case "hotFloor": return Kind.FIRE;
            case "lava": return Kind.LAVA;
            case "fall": case "stalagmite": case "flyIntoWall": return Kind.FALL;
            case "drown": return Kind.DROWN;
            case "magic": case "indirectMagic": case "dragonBreath": case "sonic_boom": case "thorns": return Kind.MAGIC;
            case "wither": return Kind.WITHER;
            case "freeze": return Kind.FREEZE;
            case "starve": return Kind.STARVE;
            default: return Kind.OTHER;
        }
    }

    private static final class Hit {
        Kind kind;
        float amount;
        double sx, sz;
        boolean directed;
        long at;
    }

    private static final class Dealt {
        String text;
        int color;
        long at;
        int side;
    }

    private final GuiSwitch mod;
    private final ArrayDeque<Hit> taken = new ArrayDeque<>();
    private final ArrayDeque<Dealt> given = new ArrayDeque<>();
    private Object world;
    private float health = -1, victimHealth;
    private class_1309 victim;
    private long swungAt, victimAt;
    private String weapon = "Fist";
    private boolean swinging, noSource;
    private boolean failed;
    private int side;

    Damage(GuiSwitch mod) {
        this.mod = mod;
    }

    Kind lastKind() {
        Hit h = taken.peekLast();
        return h == null ? null : h.kind;
    }

    int dealtCount() {
        return given.size();
    }

    void tick(class_310 mc) {
        if (failed || !mod.on("damage.on")) return;
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            health = -1;
            victim = null;
            return;
        }
        if (world != mc.field_1687) {
            world = mc.field_1687;
            health = -1;
            victim = null;
        }
        try {
            long ms = System.currentTimeMillis();
            float now = p.method_6032();
            if (health > 0 && now < health - 0.05f) take(p, health - now, ms);
            health = now;
            if (mod.on("damage.dealt")) watch(mc, p, ms);
        } catch (LinkageError | RuntimeException e) {
            failed = true;
            System.err.println("[GuiSwitch] Damage indicator disabled: " + e);
        }
    }

    private void take(class_746 p, float amount, long ms) {
        Hit h = new Hit();
        h.amount = amount;
        h.at = ms;
        h.kind = null;
        if (!noSource) {
            try {
                class_1282 source = p.method_6081();
                if (source != null) {
                    h.kind = kind(source.method_5525());
                    class_1297 attacker = source.method_5529();
                    if (attacker != null && (Object) attacker != p) {
                        h.sx = attacker.method_23317();
                        h.sz = attacker.method_23321();
                        h.directed = true;
                    }
                }
            } catch (LinkageError e) {
                noSource = true;
            }
        }
        // cadangan kalau sumbernya tidak diketahui
        if (h.kind == null) {
            try {
                h.kind = p.method_5771() ? Kind.LAVA : p.method_5809() ? Kind.FIRE : p.method_5669() <= 0 ? Kind.DROWN : Kind.OTHER;
            } catch (LinkageError e) {
                h.kind = Kind.OTHER;
            }
        }
        taken.addLast(h);
        while (taken.size() > 6) taken.removeFirst();
    }

    /** Mengingat mob yang dipukul dan memantau darahnya. */
    private void watch(class_310 mc, class_746 p, long ms) {
        boolean attack = mc.field_1690.field_1886.method_1434();
        if (attack && !swinging && mc.field_1692 instanceof class_1309) {
            class_1309 target = (class_1309) mc.field_1692;
            if (victim != target) {
                victim = target;
                victimHealth = target.method_6032();
            }
            swungAt = victimAt = ms;
            class_1799 held = p.method_6047();
            weapon = held == null || held.method_7960() ? "Fist" : held.method_7964().getString();
        }
        swinging = attack;
        if (victim == null) return;
        float now = victim.method_6032();
        if (now < victimHealth - 0.05f) {
            Dealt d = new Dealt();
            boolean mine = ms - swungAt < 700;
            d.text = String.format(Locale.ROOT, "%.1f  %s", victimHealth - now, mine ? weapon : "Damage");
            d.color = now <= 0 ? 0xFFFF5A5A : mine ? 0xFFFFE27A : 0xFFFFA94D;
            d.at = victimAt = ms;
            d.side = side++ % 2 == 0 ? 1 : -1;
            given.addLast(d);
            while (given.size() > 5) given.removeFirst();
        }
        victimHealth = now;
        if (ms - victimAt > 4000) victim = null;
    }

    void draw(class_332 ctx, class_310 mc) {
        if (failed || !mod.on("damage.on")) return;
        long ms = System.currentTimeMillis();
        while (!taken.isEmpty() && ms - taken.peekFirst().at > 1200) taken.removeFirst();
        while (!given.isEmpty() && ms - given.peekFirst().at > 1000) given.removeFirst();
        if (taken.isEmpty() && given.isEmpty() && victim == null) return;
        class_327 font = mc.field_1772;
        int sw = ctx.method_51421(), sh = ctx.method_51443(), cx = sw / 2, cy = sh / 2;
        class_746 p = mc.field_1724;
        int stack = 0;
        for (Iterator<Hit> it = taken.descendingIterator(); it.hasNext(); stack++) {
            Hit h = it.next();
            float t = (ms - h.at) / 1200f, fade = 1 - t * t;
            if (stack == 0 && mod.on("damage.screen") && ms - h.at < 700) edges(ctx, h, (ms - h.at) / 700f, sw, sh);
            if (h.directed && mod.on("damage.direction")) {
                // yaw 0 menghadap selatan (+Z); 0 di layar = depan
                double angle = Math.toDegrees(Math.atan2(-(h.sx - p.method_23317()), h.sz - p.method_23321()));
                double rel = Math.toRadians(angle - p.method_36454());
                for (int i = -5; i <= 5; i++) {
                    double r = rel + i * 0.07;
                    int len = 6 - Math.abs(i);
                    for (int k = 0; k < len; k += 2) {
                        int x = cx + (int) Math.round(Math.sin(r) * (38 + k)), y = cy - (int) Math.round(Math.cos(r) * (38 + k));
                        ctx.method_25294(x - 1, y - 1, x + 2, y + 2, Ui.alpha(0xFF000000 | h.kind.color, fade));
                    }
                }
            }
            if (mod.on("damage.numbers") && stack < 3) {
                String s = String.format(Locale.ROOT, "-%.1f %s", h.amount, h.kind.label);
                int y = cy + 48 + stack * 11 - Math.round(t * 8);
                ctx.method_27535(font, class_2561.method_43470(s), cx - font.method_1727(s) / 2, y,
                        Ui.alpha(0xFF000000 | h.kind.color, Math.max(0.1f, fade)));
            }
        }
        if (!mod.on("damage.dealt")) return;
        for (Dealt d : given) {
            float t = (ms - d.at) / 1000f;
            int x = cx + d.side * (16 + Math.round(t * 14)), y = cy - 8 - Math.round(Ui.easeOut(t) * 26);
            if (d.side < 0) x -= font.method_1727(d.text);
            ctx.method_27535(font, class_2561.method_43470(d.text), x, y, Ui.alpha(d.color, Math.max(0.1f, 1 - t * t)));
        }
        if (victim != null) {
            float max = Math.max(1, victim.method_6063()), now = Math.max(0, victimHealth);
            String label = victim.method_5477().getString() + "  " + String.format(Locale.ROOT, "%.1f / %.0f", now, max);
            int w = Math.max(90, font.method_1727(label) + 12), x = cx - w / 2, y = cy + 14;
            GuiSwitch.box(ctx, x, y, w, 21, 4, 1);
            ctx.method_27535(font, class_2561.method_43470(label), cx - font.method_1727(label) / 2, y + 4, GuiSwitch.WHITE);
            float part = Math.min(1, now / max);
            ctx.method_25294(x + 5, y + 15, x + w - 5, y + 17, 0x50FFFFFF);
            ctx.method_25294(x + 5, y + 15, x + 5 + Math.round((w - 10) * part), y + 17,
                    part > 0.5f ? 0xFF6EE787 : part > 0.25f ? 0xFFFFC857 : 0xFFFF5A5A);
        }
    }

    /** Pantulan visual di tepi layar; bentuknya berbeda per jenis. */
    private void edges(class_332 ctx, Hit h, float t, int sw, int sh) {
        float power = (1 - t) * Math.min(1, 0.45f + h.amount / 12f);
        int depth = h.kind == Kind.EXPLOSION ? 46 : 30;
        for (int i = 0; i < depth; i += 3) {
            float strength = power * (1 - (float) i / depth);
            int c = Ui.alpha(0x90000000 | h.kind.color, strength);
            boolean sides = h.kind != Kind.FALL && h.kind != Kind.FIRE && h.kind != Kind.LAVA && h.kind != Kind.DROWN;
            // jatuh, api, lava: dari bawah; tenggelam: dari atas; lainnya: sekeliling
            if (h.kind != Kind.DROWN) ctx.method_25294(0, sh - i - 3, sw, sh - i, c);
            if (sides || h.kind == Kind.DROWN) ctx.method_25294(0, i, sw, i + 3, c);
            if (sides) {
                ctx.method_25294(i, depth, i + 3, sh - depth, c);
                ctx.method_25294(sw - i - 3, depth, sw - i, sh - depth, c);
            }
        }
        if (h.kind == Kind.EXPLOSION && t < 0.25f) ctx.method_25294(0, 0, sw, sh, Ui.alpha(0x50FFFFFF, 1 - t * 4));
        if (h.kind == Kind.FIRE || h.kind == Kind.LAVA) { // lidah api
            long beat = System.currentTimeMillis() / 60;
            for (int x = 0; x < sw; x += 12) {
                int tall = 8 + (int) Math.floorMod(x * 31L + beat * 17, 26L);
                ctx.method_25294(x + 2, sh - tall, x + 9, sh, Ui.alpha(0x80000000 | h.kind.color, power));
            }
        }
    }
}
