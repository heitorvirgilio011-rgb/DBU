package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.CharacterScreen;
import br.com.dbu.experimental.forge.client.LockOn;
import br.com.dbu.experimental.forge.client.SkillsScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Somente cliente. V personagem, B missões, botão do meio troca o tiro de Ki; tudo remapeável em Controles. */
public final class ClientHooks {
    public static final KeyMapping MENU = new KeyMapping("key.dbuexperimental.character", InputConstants.KEY_V, "key.categories.dbuexperimental");
    public static final KeyMapping BLAST = new KeyMapping("key.dbuexperimental.blast", InputConstants.KEY_R, "key.categories.dbuexperimental");
    public static final KeyMapping CHARGE = new KeyMapping("key.dbuexperimental.charge", InputConstants.KEY_G, "key.categories.dbuexperimental");
    public static final KeyMapping GUARD = new KeyMapping("key.dbuexperimental.block", InputConstants.KEY_Z, "key.categories.dbuexperimental");
    public static final KeyMapping DODGE = new KeyMapping("key.dbuexperimental.dodge", InputConstants.KEY_C, "key.categories.dbuexperimental");
    public static final KeyMapping NEXT = new KeyMapping("key.dbuexperimental.next_shot", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_MIDDLE, "key.categories.dbuexperimental");
    public static final KeyMapping FLIGHT = new KeyMapping("key.dbuexperimental.flight", InputConstants.KEY_H, "key.categories.dbuexperimental");
    public static final KeyMapping SKILLS = new KeyMapping("key.dbuexperimental.skills", InputConstants.KEY_J, "key.categories.dbuexperimental");
    public static final KeyMapping FORM = new KeyMapping("key.dbuexperimental.form", InputConstants.KEY_X, "key.categories.dbuexperimental");
    public static final KeyMapping MISSIONS = new KeyMapping("key.dbuexperimental.missions", InputConstants.KEY_B, "key.categories.dbuexperimental");
    public static final KeyMapping LOCK = new KeyMapping("key.dbuexperimental.lock", InputConstants.KEY_LALT, "key.categories.dbuexperimental");
    public static final KeyMapping RAISE = new KeyMapping("key.dbuexperimental.release_up", InputConstants.KEY_K, "key.categories.dbuexperimental");
    public static final KeyMapping LOWER = new KeyMapping("key.dbuexperimental.release_down", InputConstants.KEY_N, "key.categories.dbuexperimental");
    private static int releasing;
    /** Ticks segurando a tecla de Ki. */
    private static int charging;
    private static final int CHARGE_EVERY = 5;
    private static boolean guarding, casting, formHeld, flightHeld, lockHeld;
    private ClientHooks() {}

    /** A repetição do teclado gera cliques com a tecla segurada; liga e desliga só vale no primeiro aperto. */
    private static boolean pressed(KeyMapping key, boolean held) {
        boolean clicked = false;
        while (key.consumeClick()) clicked = true;
        return clicked && !held;
    }

    /** Por pacote próprio: um comando por repetição da tecla fazia o Minecraft expulsar por spam quem não é operador. */
    private static void charge(Minecraft mc) {
        boolean tapped = false;
        while (CHARGE.consumeClick()) tapped = true;
        if (mc.screen != null || !tapped && !CHARGE.isDown()) { charging = 0; return; }
        if (!ClientState.own.created()) { if (tapped) mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Crie seu personagem primeiro: ").append(MENU.getTranslatedKeyMessage()), true); return; }
        if (charging++ % CHARGE_EVERY == 0) DbuNet.sendAct(DbuNet.Act.CHARGE);
        if (!CHARGE.isDown()) charging = 0;
    }

    /** Sem direção apertada, a esquiva vai para trás. */
    private static void dodge(Minecraft mc) {
        float f = mc.player.input.forwardImpulse, l = mc.player.input.leftImpulse;
        if (f == 0 && l == 0) f = -1;
        double yaw = Math.toRadians(mc.player.getYRot());
        DbuNet.sendAct(DbuNet.Act.DODGE, "", (float) (l * Math.cos(yaw) - f * Math.sin(yaw)), (float) (l * Math.sin(yaw) + f * Math.cos(yaw)));
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) { event.register(MENU); event.register(BLAST); event.register(CHARGE);
            event.register(GUARD); event.register(DODGE); event.register(NEXT); event.register(FLIGHT); event.register(SKILLS); event.register(FORM); event.register(MISSIONS);
            event.register(LOCK); event.register(RAISE); event.register(LOWER); }
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        /** O botão do meio também escolhe bloco no Minecraft. Na sobrevivência, com personagem, ele só troca o tiro. */
        @SubscribeEvent public static void pick(InputEvent.InteractionKeyMappingTriggered event) {
            Minecraft mc = Minecraft.getInstance();
            if (event.isPickBlock() && mc.player != null && !mc.player.isCreative() && ClientState.own.created() && NEXT.same(mc.options.keyPickItem)) event.setCanceled(true);
        }
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) { guarding = casting = false; releasing = charging = 0; return; }
            // Segurar e soltar: o servidor mede o tempo de carga e da defesa.
            boolean guard = mc.screen == null && GUARD.isDown(), cast = mc.screen == null && BLAST.isDown();
            if (guard != guarding) { guarding = guard; DbuNet.sendAct(guard ? DbuNet.Act.GUARD_ON : DbuNet.Act.GUARD_OFF); }
            if (cast != casting) { casting = cast; DbuNet.sendAct(cast ? DbuNet.Act.CAST_BEGIN : DbuNet.Act.CAST_END); }
            int side = mc.screen != null ? 0 : RAISE.isDown() ? 1 : LOWER.isDown() ? -1 : 0;
            if (side != releasing) { releasing = side; DbuNet.sendAct(DbuNet.Act.RELEASE, "", side, 0); }
            if (pressed(LOCK, lockHeld) && mc.screen == null && ClientState.own.created()) LockOn.toggle(mc);
            lockHeld = LOCK.isDown();
            while (DODGE.consumeClick()) if (mc.screen == null) dodge(mc);
            while (NEXT.consumeClick()) if (mc.screen == null) DbuNet.sendAct(DbuNet.Act.NEXT_TECHNIQUE);
            while (MISSIONS.consumeClick()) if (mc.screen == null) mc.setScreen(ClientState.own.created() ? br.com.dbu.experimental.forge.client.Ui.missions() : new DbuMenuScreen());
            if (pressed(FORM, formHeld) && mc.screen == null) DbuNet.sendAct(DbuNet.Act.FORM);
            if (pressed(FLIGHT, flightHeld) && mc.screen == null) DbuNet.sendAct(DbuNet.Act.FLIGHT);
            formHeld = FORM.isDown();
            flightHeld = FLIGHT.isDown();
            while (SKILLS.consumeClick()) if (mc.screen == null && ClientState.own.created()) mc.setScreen(new SkillsScreen());
            charge(mc);
            while (MENU.consumeClick()) if (mc.screen == null && mc.player != null) mc.setScreen(ClientState.own.created() ? new CharacterScreen() : new DbuMenuScreen());
        }
    }
}
