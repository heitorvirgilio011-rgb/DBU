package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.forge.DbuExperimentalMod;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * TX224: o GameTestServer do Forge cria um mundo normal (seed 0) e posiciona os lotes em y=-60.
 * O template "empty" precisa conter ar explicito sobre o piso de pedra; sem isso, terreno natural
 * (cascalho/pedra) invade a camara e causa dano de sufocamento e falhas de linha de visao
 * (era o caso de soconaoatravessaparede e defesasegurapartedofeixe).
 */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class ChamberGameTests {
    private ChamberGameTests() {}

    @GameTest(template = "empty")
    public static void camaraDoTemplateFicaLivre(GameTestHelper h) {
        // Coordenadas relativas ao helper: o piso de pedra fica em y=1; o corpo dos entidades usa y=2 e a cabeca y=3.
        h.assertTrue(h.getBlockState(new BlockPos(4, 1, 4)).is(Blocks.STONE), "piso de pedra do template");
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                for (int y = 2; y <= 4; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    h.assertTrue(h.getBlockState(pos).isAir(),
                        "terreno invadiu a camara do teste em " + pos + " (regenere empty.nbt com ar no volume)");
                }
            }
        }
        h.succeed();
    }
}
