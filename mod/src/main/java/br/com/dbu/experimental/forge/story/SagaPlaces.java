package br.com.dbu.experimental.forge.story;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Cenário temporário dos objetivos MARCAS, feito só de BlockDisplay: nenhum bloco do mundo é posto ou quebrado e nada tem
 * colisão. Quem chama põe no mundo, tira do mundo e barra na entrada o que não estiver mais em uso.
 */
public final class SagaPlaces {
    private static final String SCENERY = "dbu_saga_scenery";
    private SagaPlaces() {}

    /** Entidades marcadas, ainda fora do mundo. at é o chão no ponto de luz; step começa em 0. Vazio para objetivo sem cenário. */
    public static List<Entity> build(ServerLevel level, Vec3 at, String objective, int step, UUID owner) {
        Scene s = new Scene(level, at, owner.toString());
        int n = Math.max(0, step);
        switch (objective) {
            case "medir_poco" -> well(s);
            case "comparar_marcas" -> terraces(s, n);
            case "soltar_ancoras" -> anchor(s, n);
            case "retirar_moradores" -> stranded(s, n);
            case "vencer_salas" -> hall(s, n);
            case "ler_livro" -> book(s);
            case "subir_raizes" -> roots(s, n);
            case "reunir_vale" -> neighbour(s, n);
            case "seguir_marcas" -> trail(s, n);
            case "subir_muro" -> wall(s, n);
            default -> {}
        }
        return s.out;
    }

    public static boolean isScenery(Entity e) { return e.getPersistentData().contains(SCENERY); }
    /** UUID do dono em texto; vazio para o que não é cenário. */
    public static String owner(Entity e) { return e.getPersistentData().getString(SCENERY); }

    // ---- cenários (x e z em volta do ponto, y a partir do chão) ----

    private static void well(Scene s) {
        s.box(Blocks.STONE_BRICKS, 0, 0, -0.9, 2.1, 0.8, 0.3);
        s.box(Blocks.MOSSY_STONE_BRICKS, 0, 0, 0.9, 2.1, 0.8, 0.3);
        s.box(Blocks.STONE_BRICKS, -0.9, 0, 0, 0.3, 0.8, 1.5);
        s.box(Blocks.CRACKED_STONE_BRICKS, 0.9, 0, 0, 0.3, 0.8, 1.5);
        // O poço está baixo: a água fica perto do fundo.
        s.box(Blocks.LIGHT_BLUE_STAINED_GLASS, 0, 0.05, 0, 1.5, 0.15, 1.5);
        s.box(Blocks.SPRUCE_LOG, -0.95, 0.8, 0, 0.18, 1.5, 0.18);
        s.box(Blocks.SPRUCE_LOG, 0.95, 0.8, 0, 0.18, 1.5, 0.18);
        s.box(Blocks.SPRUCE_PLANKS, 0, 2.3, 0, 2.3, 0.14, 0.3);
        s.box(Blocks.CHAIN, 0.3, 1.3, 0, 0.5, 1.0, 0.5);
        s.box(Blocks.BARREL, 0.3, 0.95, 0, 0.35, 0.35, 0.35);
        // A vara do Batedor, encostada na borda.
        s.box(Blocks.STRIPPED_BIRCH_LOG, -0.4, 0, 1.12, 0.1, 2.0, 0.1);
        s.glow(Blocks.RED_WOOL, -0.4, 1.2, 1.12, 0.16, 0.1, 0.16, 0xFF4030);
    }

    private static void terraces(Scene s, int step) {
        s.box(Blocks.COARSE_DIRT, 0, 0, -1.0, 3.2, 0.35, 1.0);
        s.box(Blocks.COARSE_DIRT, 0, 0.35, -1.3, 2.6, 0.35, 0.6);
        s.box(Blocks.POLISHED_ANDESITE, 0, 0.7, -1.4, 0.7, 2.0, 0.3);
        for (int i = 0; i < 5; i++) s.box(Blocks.POLISHED_DEEPSLATE, 0, 0.95 + i * 0.35, -1.23, i % 2 == 0 ? 0.55 : 0.35, 0.06, 0.06);
        // Cada terraço guarda uma medida mais baixa que a anterior.
        double mark = 2.35 - Math.min(step, 2) * 0.55;
        s.glow(Blocks.SEA_LANTERN, 0, mark, -1.21, 0.8, 0.1, 0.08, 0x60D0FF);
        for (int i = 0; i <= Math.min(step, 2); i++) s.box(Blocks.SMOOTH_STONE, -1.2 + i * 0.35, 0.35, -0.7, 0.22, 0.3, 0.22);
    }

    private static void anchor(Scene s, int step) {
        s.box(Blocks.POLISHED_BLACKSTONE, 0, 0.15, 0, 0.26, 2.0, 0.26);
        s.box(Blocks.SPRUCE_LOG, 0, 1.75, 0, 1.3, 0.16, 0.16);
        s.box(Blocks.IRON_BLOCK, -0.2, 2.15, 0, 0.1, 0.4, 0.1);
        s.box(Blocks.IRON_BLOCK, 0.2, 2.15, 0, 0.1, 0.4, 0.1);
        s.box(Blocks.IRON_BLOCK, 0, 2.55, 0, 0.5, 0.1, 0.1);
        s.tilted(Blocks.POLISHED_BLACKSTONE, -0.45, 0.35, 0, 1.0, 0.24, 0.24, new Quaternionf().rotationZ(-0.45f));
        s.tilted(Blocks.POLISHED_BLACKSTONE, 0.45, 0.35, 0, 1.0, 0.24, 0.24, new Quaternionf().rotationZ(0.45f));
        s.tilted(Blocks.IRON_BLOCK, -0.9, 0.65, 0, 0.34, 0.34, 0.2, new Quaternionf().rotationZ(0.78f));
        s.tilted(Blocks.IRON_BLOCK, 0.9, 0.65, 0, 0.34, 0.34, 0.2, new Quaternionf().rotationZ(0.78f));
        // A corrente sai para o lado da comporta, cada âncora para um lado.
        double side = step % 2 == 0 ? 1 : -1;
        for (int i = 0; i < 4; i++) s.tilted(Blocks.CHAIN, side * (0.4 + i * 0.55), 2.3 - i * 0.6, 0, 0.6, 0.85, 0.6, new Quaternionf().rotationZ((float) (side * 0.75)));
        s.glow(Blocks.GOLD_BLOCK, 0, 1.15, 0, 0.36, 0.2, 0.36, 0xFFC030);
    }

    private static void stranded(Scene s, int step) {
        Block[] clothes = {Blocks.GREEN_WOOL, Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.PURPLE_WOOL, Blocks.ORANGE_WOOL};
        s.box(Blocks.LIGHT_BLUE_STAINED_GLASS, 0, 0.02, 0, 2.8, 0.1, 2.8);
        s.box(Blocks.OAK_PLANKS, 0, 0.1, 0, 1.0, 0.35, 0.8);
        s.person(0, 0.45, 0, clothes[step % clothes.length]);
        s.box(Blocks.BARREL, 0.95, 0.1, -0.5, 0.45, 0.45, 0.45);
        s.glow(Blocks.LANTERN, -0.9, 0.1, 0.5, 0.7, 0.7, 0.7, 0xFFC860);
    }

    private static void hall(Scene s, int step) {
        s.box(Blocks.POLISHED_DEEPSLATE, 0, 0, 0, 3.6, 0.08, 3.6);
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) s.box(Blocks.STONE_BRICKS, x * 1.65, 0, z * 1.65, 0.3, 3.2, 0.3);
        for (int i = -1; i <= 1; i += 2) {
            s.box(Blocks.SPRUCE_LOG, 0, 3.2, i * 1.65, 3.6, 0.22, 0.3);
            s.box(Blocks.SPRUCE_LOG, i * 1.65, 3.2, 0, 0.3, 0.22, 3.0);
        }
        // O peso cresce de uma sala para a outra e fica cada vez mais baixo, sempre acima da cabeça.
        double size = 0.6 + Math.min(step, 2) * 0.4, y = 2.55 - Math.min(step, 2) * 0.2;
        s.box(Blocks.SPRUCE_LOG, 0, 3.2, 0, 3.0, 0.18, 0.18);
        s.box(Blocks.CHAIN, 0, y, 0, 0.8, 3.2 - y, 0.8);
        s.glow(Blocks.IRON_BLOCK, 0, y - size * 0.6, 0, size, size * 0.6, size, 0xB0B8C0);
    }

    private static void book(Scene s) {
        for (int i = -1; i <= 1; i++) s.box(Blocks.BOOKSHELF, i * 0.85, 0, -1.3, 0.8, i == 0 ? 2.0 : 1.5, 0.45);
        s.box(Blocks.SPRUCE_PLANKS, 0, 0, 0, 0.35, 0.85, 0.35);
        s.box(Blocks.SPRUCE_PLANKS, 0, 0.85, 0, 1.0, 0.1, 0.7);
        s.tilted(Blocks.BROWN_WOOL, -0.25, 1.02, 0, 0.52, 0.07, 0.62, new Quaternionf().rotationZ(-0.2f));
        s.tilted(Blocks.BROWN_WOOL, 0.25, 1.02, 0, 0.52, 0.07, 0.62, new Quaternionf().rotationZ(0.2f));
        s.tilted(Blocks.WHITE_CONCRETE, -0.23, 1.08, 0, 0.45, 0.06, 0.54, new Quaternionf().rotationZ(-0.2f));
        s.tilted(Blocks.WHITE_CONCRETE, 0.23, 1.08, 0, 0.45, 0.06, 0.54, new Quaternionf().rotationZ(0.2f));
        s.glow(Blocks.SEA_LANTERN, 0, 1.55, 0, 0.14, 0.14, 0.14, 0xFFE090);
    }

    private static void roots(Scene s, int step) {
        // Raízes que crescem para o céu; no segundo ponto elas já chegam à clareira suspensa.
        double high = 3.0 + Math.min(step, 1) * 1.4;
        s.tilted(Blocks.STRIPPED_MANGROVE_LOG, -1.3, high / 2, -0.6, 0.35, high, 0.35, new Quaternionf().rotationZ(-0.22f));
        s.tilted(Blocks.STRIPPED_MANGROVE_LOG, 1.3, high / 2, -0.3, 0.3, high, 0.3, new Quaternionf().rotationZ(0.2f));
        s.tilted(Blocks.STRIPPED_MANGROVE_LOG, 0.2, high / 2, -1.4, 0.4, high, 0.4, new Quaternionf().rotationX(0.2f));
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * (0.9 + i * 0.3);
            s.box(Blocks.MANGROVE_ROOTS, Math.cos(a) * 1.3, 0.2 + i * high / 6, Math.sin(a) * 1.3, 0.7, 0.25, 0.7);
        }
        s.box(Blocks.MOSS_BLOCK, 0, high, -0.6, 2.4, 0.2, 1.8);
        s.box(Blocks.AZALEA_LEAVES, -0.8, high + 0.2, -0.9, 0.8, 0.6, 0.8);
        s.glow(Blocks.SHROOMLIGHT, 0.5, high + 0.2, -0.6, 0.3, 0.3, 0.3, 0x90FF80);
    }

    private static void neighbour(Scene s, int step) {
        Block[] clothes = {Blocks.BROWN_WOOL, Blocks.CYAN_WOOL, Blocks.RED_WOOL, Blocks.LIME_WOOL};
        s.person(-0.8, 0, -0.4, clothes[step % clothes.length]);
        s.box(Blocks.CAMPFIRE, 0.4, 0, 0, 0.8, 0.8, 0.8);
        s.box(Blocks.SPRUCE_LOG, 0.4, 0, -1.0, 1.2, 0.35, 0.35);
        s.box(Blocks.SPRUCE_LOG, 1.5, 0, 0.1, 0.35, 0.35, 1.2);
        s.box(Blocks.SPRUCE_LOG, -1.5, 0, 0.3, 0.16, 1.8, 0.16);
        s.glow(Blocks.LANTERN, -1.5, 1.8, 0.3, 0.6, 0.6, 0.6, 0xFFC860);
    }

    private static void trail(Scene s, int step) {
        s.box(Blocks.STRIPPED_SPRUCE_LOG, 0, 0, -0.6, 0.16, 1.9, 0.16);
        s.tilted(Blocks.RED_WOOL, 0.36, 1.65, -0.6, 0.6, 0.38, 0.05, new Quaternionf().rotationZ(-0.12f));
        // Um talho por marca já seguida, contando esta.
        for (int i = 0; i <= Math.min(step, 4); i++) s.glow(Blocks.WHITE_CONCRETE, 0, 0.45 + i * 0.2, -0.5, 0.26, 0.06, 0.05, 0xFFFFFF);
        for (int i = 0; i < 6; i++) s.box(Blocks.COARSE_DIRT, i % 2 == 0 ? -0.18 : 0.18, 0.01, -0.1 + i * 0.4, 0.18, 0.02, 0.28);
        s.box(Blocks.STONE, -0.5, 0, -0.8, 0.5, 0.3, 0.4);
    }

    private static void wall(Scene s, int step) {
        int n = Math.min(step, 2);
        for (int i = -2; i <= 2; i++) s.box(i % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS, i * 0.9, 0, -1.8, 0.9, 3.4 + (i & 1) * 0.35 + n * 0.5, 0.6);
        for (int i = 0; i < 4; i++) s.box(Blocks.SMOOTH_STONE, -1.5 + i * 0.95, 0.5 + i * 0.6 + n * 0.3, -1.35, 0.7, 0.15, 0.35);
        // O nível da maré muda a cada trecho do muro.
        double level = 0.9 + n * 0.9;
        s.glow(Blocks.LIGHT_BLUE_STAINED_GLASS, 0, level, -1.47, 4.5, 0.12, 0.08, 0x40C0FF);
        s.box(Blocks.POLISHED_DEEPSLATE, 1.9, 0, -1.4, 0.18, 2.8, 0.18);
    }

    // ---- montagem ----

    /** Os setters de Display são privados: cada peça nasce carregando o próprio NBT. */
    private static final class Scene {
        private final ServerLevel level;
        private final Vec3 at;
        private final String owner;
        private final List<Entity> out = new ArrayList<>();
        Scene(ServerLevel level, Vec3 at, String owner) { this.level = level; this.at = at; this.owner = owner; }

        /** Caixa em pé: x e z no centro, y na base. */
        void box(Block block, double x, double y, double z, double sx, double sy, double sz) {
            tilted(block, x, y + sy / 2, z, sx, sy, sz, new Quaternionf());
        }
        /** Caixa acesa e com contorno, para o que o jogador precisa notar. */
        void glow(Block block, double x, double y, double z, double sx, double sy, double sz, int color) {
            add(block, x, y + sy / 2, z, sx, sy, sz, new Quaternionf(), color);
        }
        /** Caixa girada em torno do próprio centro (x, y, z). */
        void tilted(Block block, double x, double y, double z, double sx, double sy, double sz, Quaternionf turn) {
            add(block, x, y, z, sx, sy, sz, turn, null);
        }
        /** Boneco simples virado para +z; y é onde ficam os pés. */
        void person(double x, double y, double z, Block cloth) {
            box(Blocks.BROWN_TERRACOTTA, x - 0.11, y, z, 0.18, 0.6, 0.2);
            box(Blocks.BROWN_TERRACOTTA, x + 0.11, y, z, 0.18, 0.6, 0.2);
            box(cloth, x, y + 0.6, z, 0.48, 0.65, 0.28);
            box(cloth, x - 0.32, y + 0.62, z, 0.14, 0.62, 0.18);
            // Um braço erguido, chamando.
            tilted(cloth, x + 0.42, y + 1.35, z, 0.14, 0.62, 0.18, new Quaternionf().rotationZ(-0.6f));
            box(Blocks.WHITE_TERRACOTTA, x, y + 1.25, z, 0.38, 0.38, 0.38);
            box(Blocks.BLACK_CONCRETE, x - 0.08, y + 1.42, z + 0.19, 0.06, 0.06, 0.02);
            box(Blocks.BLACK_CONCRETE, x + 0.08, y + 1.42, z + 0.19, 0.06, 0.06, 0.02);
            box(Blocks.HAY_BLOCK, x, y + 1.63, z, 0.55, 0.1, 0.55);
        }
        private void add(Block block, double x, double y, double z, double sx, double sy, double sz, Quaternionf turn, Integer color) {
            Entity e = EntityType.BLOCK_DISPLAY.create(level);
            if (e == null) return;
            Vector3f size = new Vector3f((float) sx, (float) sy, (float) sz);
            // O modelo do bloco vai de 0 a 1: recua meia caixa já girada para o centro cair em (x, y, z).
            Vector3f half = turn.transform(new Vector3f(size).mul(0.5f));
            CompoundTag move = new CompoundTag();
            move.put("translation", floats((float) x - half.x, (float) y - half.y, (float) z - half.z));
            move.put("left_rotation", floats(turn.x, turn.y, turn.z, turn.w));
            move.put("scale", floats(size.x, size.y, size.z));
            move.put("right_rotation", floats(0, 0, 0, 1));
            CompoundTag t = new CompoundTag();
            t.put("block_state", NbtUtils.writeBlockState(block.defaultBlockState()));
            t.put("transformation", move);
            if (color != null) {
                t.putBoolean("Glowing", true);
                t.putInt("glow_color_override", color);
                CompoundTag light = new CompoundTag();
                light.putInt("block", 15); light.putInt("sky", 15);
                t.put("brightness", light);
            }
            e.load(t);
            // Depois do load, que sem "Pos" deixaria a peça em 0 0 0.
            e.moveTo(at.x, at.y, at.z, 0, 0);
            e.getPersistentData().putString(SCENERY, owner);
            out.add(e);
        }
        private static ListTag floats(float... values) {
            ListTag list = new ListTag();
            for (float v : values) list.add(FloatTag.valueOf(v));
            return list;
        }
    }
}
