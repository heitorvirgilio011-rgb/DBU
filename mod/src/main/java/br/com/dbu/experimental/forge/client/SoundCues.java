package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.forge.DbuExperimentalMod;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Somente cliente. Sons que o servidor não toca: Ki baixo e técnica pronta de novo. Lê ClientState e não altera nada dele. Cada som toca só na hora que o estado cruza a linha, nunca a cada tick. */
public final class SoundCues {
    /** Abaixo disso o Ki está baixo; o aviso toca só quando cruza a linha para baixo. */
    static final int LOW_KI = 20;
    private static int lastKi = -1;
    private static String lastSelected = "";
    private static int lastCooldown = -1;
    private SoundCues() {}

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            // Fora de um personagem ou depois de sair, esquece o que viu: a próxima entrada não dispara aviso velho.
            if (mc.player == null || mc.level == null || !ClientState.own.created()) { lastKi = -1; lastSelected = ""; lastCooldown = -1; return; }
            if (mc.isPaused()) return;

            int ki = ClientState.own.ki();
            if (lastKi >= LOW_KI && ki < LOW_KI) play(mc, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 0.6f);
            lastKi = ki;

            // Recarga da técnica escolhida chegou a zero. Troca de técnica não conta: só vale com a mesma técnica selecionada.
            String selected = ClientState.fight.selected();
            int cooldown = ClientState.fight.cooldown();
            if (!selected.isEmpty() && selected.equals(lastSelected) && lastCooldown > 0 && cooldown == 0) play(mc, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.5f);
            lastSelected = selected;
            lastCooldown = cooldown;
        }

        /** Toca só para este jogador, no cliente. */
        private static void play(Minecraft mc, SoundEvent sound, float volume, float pitch) {
            mc.player.playSound(sound, volume, pitch);
        }
    }
}
