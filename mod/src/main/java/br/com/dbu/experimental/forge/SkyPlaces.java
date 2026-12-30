package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.world.SkyBuild;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/** Põe no mundo, com blocos de verdade, as construções de SkyBuild. Só em área vazia do céu: nunca troca um bloco que já existe. */
public final class SkyPlaces {
    public static final int FLOOR = 220;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private SkyPlaces() {}

    static BlockState material(char c) {
        return switch (c) {
            case 'W' -> Blocks.WHITE_CONCRETE.defaultBlockState();
            case 'A' -> Blocks.YELLOW_CONCRETE.defaultBlockState();
            case 'V' -> Blocks.RED_CONCRETE.defaultBlockState();
            case 'C' -> Blocks.CYAN_CONCRETE.defaultBlockState();
            case 'P' -> Blocks.PINK_CONCRETE.defaultBlockState();
            case 'G' -> Blocks.GREEN_CONCRETE.defaultBlockState();
            case 'N' -> Blocks.YELLOW_WOOL.defaultBlockState();
            case 'Q' -> Blocks.QUARTZ_PILLAR.defaultBlockState();
            case 'L' -> Blocks.SEA_LANTERN.defaultBlockState();
            case 'T' -> Blocks.SPRUCE_LOG.defaultBlockState();
            case 'F' -> Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            case 'D' -> Blocks.DIRT.defaultBlockState();
            case 'B' -> Blocks.STONE_BRICKS.defaultBlockState();
            default -> throw new IllegalArgumentException("material " + c);
        };
    }
    private static BlockPos at(BlockPos center, SkyBuild.Spot s) { return center.offset(s.x(), s.y(), s.z()); }

    /** Constrói em volta do jogador e o leva até lá. Devolve a mensagem para ele. */
    public static String build(ServerPlayer p, String id) {
        SkyBuild.Plan plan = SkyBuild.find(id);
        if (plan == null) return "Estruturas: mirante, alem.";
        ServerLevel level = p.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return "As construções do céu só ficam no mundo principal.";
        BlockPos center = new BlockPos(p.getBlockX(), FLOOR, p.getBlockZ());
        for (SkyBuild.Spot s : plan.blocks().keySet()) {
            BlockPos pos = at(center, s);
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) return "Não cabe aqui: fica fora do limite do mundo.";
            if (!level.isEmptyBlock(pos)) return "Já existe algo no céu deste lugar. Ande uns 150 blocos e tente de novo.";
        }
        for (Map.Entry<SkyBuild.Spot, Character> e : plan.blocks().entrySet()) level.setBlock(at(center, e.getKey()), material(e.getValue()), QUIET);
        BlockPos to = at(center, plan.arrival());
        p.teleportTo(level, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 180, 0);
        p.fallDistance = 0;
        return plan.label() + " pronto. Cuidado com a borda: a queda é alta.";
    }
}
