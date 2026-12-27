package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.forge.DbuExperimentalMod;
import com.mojang.logging.LogUtils;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Só no servidor de teste: registra todo dano e sua origem, para um intruso não passar por defeito do mod. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
public final class TestWatch {
    private TestWatch() {}
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity().getServer() instanceof GameTestServer)) return;
        LogUtils.getLogger().info("DBU_FERIU {} por {} de {} valor {} em {}", e.getEntity().getName().getString(), e.getSource().getMsgId(), e.getSource().getEntity(), e.getAmount(), e.getEntity().blockPosition());
    }
}
