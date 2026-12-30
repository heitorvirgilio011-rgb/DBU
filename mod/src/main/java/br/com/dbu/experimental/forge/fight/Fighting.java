package br.com.dbu.experimental.forge.fight;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.combat.*;
import br.com.dbu.experimental.core.custom.AuraConfig;
import br.com.dbu.experimental.core.custom.StoryPace;
import br.com.dbu.experimental.core.form.*;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.core.progression.AttributeLevels;
import br.com.dbu.experimental.core.progression.FighterClass;
import br.com.dbu.experimental.forge.AttributeStore;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.ServerConfig;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.*;

/** Liga as regras de luta de core/combat ao servidor. Sem arma na mão vale a luta do mod; com arma, a do Minecraft. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
public final class Fighting {
    public static final String FLIGHT = "voo";
    /** Preço em TP, na ordem mostrada na tela. Experimental. */
    public static final Map<String, Long> PRICES;
    static {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put(TechniqueCatalog.FAGULHA_ERRANTE.id(), 0L);
        m.put(TechniqueCatalog.LANCA_DA_MARE_ALTA.id(), 150L);
        m.put(TechniqueCatalog.KAMEHAMEHA.id(), 180L); // o que um Saiyajin ganha na primeira missão
        m.put(TechniqueCatalog.DOBRE_DO_SINO_FUNDO.id(), 300L);
        m.put(TechniqueCatalog.SEMENTE_DO_MEIO_DIA.id(), 450L);
        m.put(TechniqueCatalog.TAIYOKEN.id(), 200L);
        m.put(TechniqueCatalog.GALICK_HO.id(), 250L);
        m.put(TechniqueCatalog.KIENZAN.id(), 350L);
        m.put(TechniqueCatalog.GENKI_DAMA.id(), 900L);
        m.put(FLIGHT, 600L);
        PRICES = Collections.unmodifiableMap(m);
    }
    /** TP que esta raça paga: as técnicas que combinam com ela saem mais baratas. null quando o id não existe. */
    public static Long price(String id, RaceId race) {
        Long full = PRICES.get(id);
        boolean close = full != null && TechniqueCatalog.find(id).filter(TechniqueCatalog.affinity(race)::contains).isPresent();
        return close ? Long.valueOf(Math.round(full * (1 - ExperimentalNumbers.AFFINITY_DISCOUNT))) : full;
    }
    private static final String KEY = "dbu2_fight_v1";
    private static final int SAVE_TICKS = 20;

    private static final class Session {
        final CombatState combat = new CombatState();
        TechniqueCaster caster = new TechniqueCaster(combat);
        FlightState flight = new FlightState();
        FormMachine form = new FormMachine();
        AttributeLevels attributes = new AttributeLevels();
        StaminaState stamina = new StaminaState(AttributeLevels.BASE_STAMINA);
        String selectedForm = "", shownForm = "";
        final Set<String> scenes = new HashSet<>();
        long lastHitAt = -1000, sceneUntil, steadyAt = -1;
        boolean canFly, locked;
        String selected = TechniqueCatalog.FAGULHA_ERRANTE.id();
        final PowerRelease release = new PowerRelease();
        TechniqueMastery mastery = new TechniqueMastery();
        /** Técnicas disparadas que ainda não renderam domínio: um ponto por disparo, não por alvo ou pulso. */
        final Set<String> fresh = new HashSet<>();
        /** Alvo que o jogador está sentindo, ou -1, e o último poder enviado. */
        int sensed = -1, sensedPower;
        long hoverAt = -1;
        /** Só para a pose: até quando mostrar a mão estendida depois do tiro e o corpo concentrando Ki. */
        long releasedUntil, gatherUntil;
        DbuNet.Pose shownPose;
        Vec3 lastPos = Vec3.ZERO;
        DbuNet.Fight sent;
        /** Cor das partículas, relida de tempos em tempos: ler o save a cada uma é caro. */
        AuraConfig aura;
        long auraAt;
    }
    /** Efeito que anda sozinho no mundo depois de solto. */
    private static final class Effect {
        final ServerPlayer owner; final ServerLevel level; final TechniqueDefinition technique;
        Vec3 pos; final Vec3 step; int ticks; final int id = ++lastEffect;
        /** Quem o disco já cortou. */
        final Set<Integer> cut = new HashSet<>();
        Effect(ServerPlayer o, TechniqueDefinition t, Vec3 pos, Vec3 step, int ticks) { owner = o; level = o.serverLevel(); technique = t; this.pos = pos; this.step = step; this.ticks = ticks; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final List<Effect> EFFECTS = new ArrayList<>();
    private static int lastEffect;
    /** Mostra o modelo do efeito que acabou de nascer. */
    private static void spawn(Effect f, DbuNet.KiShape shape) { EFFECTS.add(f); DbuNet.broadcastKi(f.owner, f.id, shape, f.pos, f.step, f.ticks); }
    private static void burst(Effect f, Vec3 at, double size) { DbuNet.broadcastKi(f.owner, f.id, DbuNet.KiShape.ESTOURO, at, new Vec3(size, 0, 0), 10); }
    /** Dano de técnica em andamento; o evento de dano não traz essa informação. */
    private static boolean techniqueHit;
    private Fighting() {}

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    /** Lê e grava o perfil a cada gasto: não existe segunda cópia do Ki para sair de sincronia. */
    private static KiPool ki(ServerPlayer p) {
        return new KiPool() {
            @Override public int ki() { PlayerProfile s = ProfileStore.read(p).profile(); return s == null ? 0 : s.ki(); }
            @Override public boolean consume(int amount) {
                PlayerProfile s = ProfileStore.read(p).profile();
                if (s == null || !s.consumeKi(amount)) return false;
                ProfileStore.write(p, s);
                return true;
            }
        };
    }

    private static Session session(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        if (s != null) return s;
        PlayerProfile profile = ProfileStore.read(p).profile();
        if (profile == null) return null;
        s = load(p);
        s.lastPos = p.position();
        SESSIONS.put(p.getUUID(), s);
        fit(p, s.attributes);
        return s;
    }

    private static Session load(ServerPlayer p) {
        Session s = new Session();
        AttributeLevels attributes = AttributeStore.read(p);
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.contains(KEY)) {
            try {
                if (!persisted.contains(KEY, Tag.TAG_COMPOUND)) throw new IllegalArgumentException("tipo");
                CompoundTag t = persisted.getCompound(KEY);
                if (t.getInt("version") != 1) throw new IllegalArgumentException("versao");
                Set<String> learned = new HashSet<>();
                for (String id : t.getString("learned").split(",")) if (!id.isEmpty()) learned.add(id);
                Map<String, Long> wait = new HashMap<>();
                CompoundTag w = t.getCompound("cooldowns");
                for (String id : w.getAllKeys()) wait.put(id, w.getLong(id));
                s.caster = TechniqueCaster.restore(s.combat, new TechniqueCaster.Saved(learned, wait), now(p));
                Map<String, Integer> mastery = new HashMap<>();
                CompoundTag forms = t.getCompound("forms");
                for (String id : forms.getAllKeys()) mastery.put(id, forms.getInt(id));
                s.form = FormMachine.restore(new FormMachine.Saved(mastery, t.getDouble("strain"), t.getLong("exhaustion")), now(p));
                if (mastery.containsKey(t.getString("selectedForm"))) s.selectedForm = t.getString("selectedForm");
                for (String id : t.getString("scenes").split(",")) if (!id.isEmpty()) s.scenes.add(id);
                // Save anterior ao domínio entra zerado.
                Map<String, Integer> practice = new HashMap<>();
                CompoundTag kept = t.getCompound("mastery");
                for (String id : kept.getAllKeys()) practice.put(id, kept.getInt(id));
                s.mastery = TechniqueMastery.restore(practice);
                s.canFly = t.getBoolean("canFly");
                // Save anterior à stamina entra descansado.
                int max = attributes == null ? AttributeLevels.BASE_STAMINA : attributes.maxStamina();
                s.stamina = t.contains("stamina") ? StaminaState.restore(t.getDouble("stamina"), max) : new StaminaState(max);
                s.flight = FlightState.restore(t.getBoolean("landing"));
                if (s.caster.knows(t.getString("selected"))) s.selected = t.getString("selected");
            } catch (IllegalArgumentException ex) {
                s = new Session();
                s.locked = true; // preserva o dado original
            }
        }
        s.caster.learn(TechniqueCatalog.FAGULHA_ERRANTE.id());
        if (attributes != null) s.attributes = attributes;
        s.stamina.limit(s.attributes.maxStamina());
        return s;
    }

    private static void save(ServerPlayer p, Session s) {
        if (s.locked) return;
        TechniqueCaster.Saved v = s.caster.save(now(p));
        CompoundTag t = new CompoundTag(), wait = new CompoundTag();
        v.cooldownRemaining().forEach(wait::putLong);
        t.putInt("version", 1);
        t.putString("learned", String.join(",", v.learned()));
        t.put("cooldowns", wait);
        CompoundTag practice = new CompoundTag();
        s.mastery.save().forEach(practice::putInt);
        t.put("mastery", practice);
        t.putString("selected", s.selected);
        t.putBoolean("canFly", s.canFly);
        s.stamina.tick(now(p));
        t.putDouble("stamina", s.stamina.value());
        t.putBoolean("landing", s.flight.saveLanding());
        FormMachine.Saved f = s.form.save(now(p));
        CompoundTag forms = new CompoundTag();
        f.masteryByUnlockedForm().forEach(forms::putInt);
        t.put("forms", forms);
        t.putDouble("strain", f.strain());
        t.putLong("exhaustion", f.exhaustionRemaining());
        t.putString("selectedForm", s.selectedForm);
        t.putString("scenes", String.join(",", s.scenes));
        CompoundTag root = p.getPersistentData();
        if (root.contains(Player.PERSISTED_NBT_TAG) && !root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) return;
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, t);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    // ---- pedidos do jogador ----

    public static void act(ServerPlayer p, DbuNet.Action a) {
        if (a.act() == DbuNet.Act.STORY) { Saga.act(p, (int) a.x(), a.id()); return; }
        Session s = session(p);
        if (s == null || !p.isAlive() || p.isSpectator()) return;
        long now = now(p);
        if (now < s.sceneUntil && a.act() != DbuNet.Act.SCENE_END) return;
        // Não mexem no estado da luta: quem grava e avisa é o próprio pedido.
        if (a.act() == DbuNet.Act.CHARGE) { DbuExperimentalMod.charge(p); return; }
        if (a.act() == DbuNet.Act.MASTER) { DbuExperimentalMod.callMaster(p); return; }
        ActionResult r = switch (a.act()) {
            case GUARD_ON -> s.combat.raiseGuard(now);
            case GUARD_OFF -> { s.combat.lowerGuard(now); yield ActionResult.OK; }
            case DODGE -> dodge(p, s, now, a.x(), a.z());
            case CAST_BEGIN -> s.caster.begin(s.selected, now, ki(p));
            case CAST_END -> cast(p, s, now);
            case NEXT_TECHNIQUE -> { next(s); save(p, s); yield ActionResult.OK; }
            case FORM -> form(p, s, now);
            case SCENE_END -> { s.sceneUntil = 0; yield ActionResult.OK; }
            case SELECT -> { if (s.form.state(a.id(), now) != FormState.BLOQUEADA && fits(p, a.id())) chooseForm(p, s, a.id()); if (s.caster.knows(a.id())) { s.selected = a.id(); save(p, s); } yield ActionResult.OK; }
            case LEARN -> learn(p, s, a.id());
            case FLIGHT -> flight(p, s, now);
            case ATTRIBUTE -> attribute(p, s, a.id(), a.x(), a.z());
            case CLASS -> fighterClass(p, s, a.id(), a.x());
            case RELEASE -> { s.release.hold(a.x()); yield ActionResult.OK; }
            case SENSE -> { sense(p, s, a.id()); yield ActionResult.OK; }
            case STORY, CHARGE, MASTER -> ActionResult.OK; // atendidos acima, sem mexer na luta
        };
        // As mãos ficam no feixe: qualquer outra ação que deu certo o encerra. O Ki já gasto não volta.
        if (r.ok() && switch (a.act()) { case GUARD_ON, DODGE, CAST_BEGIN, FORM -> true; default -> false; }) stopBeam(p);
        // Recarga e voo valem no mesmo instante em que o Ki foi cobrado: queda do servidor não devolve nada.
        save(p, s);
        tell(p, r);
        sync(p, s, true);
        showPose(p, s, now);
    }

    // ---- pose do corpo ----

    /** Quanto a pose de concentrar dura depois do último pedido; cobre o intervalo de repetição da tecla. */
    private static final int GATHER_TICKS = 16, RELEASE_TICKS = 8;

    /** O jogador está segurando a tecla de carregar Ki. Só visual: quem dá o Ki é o perfil. */
    public static void gather(ServerPlayer p) {
        Session s = session(p);
        if (s == null || !p.isAlive()) return;
        s.gatherUntil = now(p) + GATHER_TICKS;
        showPose(p, s, now(p));
    }
    /** O que quem está por perto deve ver agora. */
    public static DbuNet.Pose pose(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null) return new DbuNet.Pose(p.getUUID(), BodyPose.NORMAL, false);
        long now = now(p);
        BodyPose body = BodyPose.of(firing(p), s.combat.isCharging(), TechniqueCatalog.find(shownTechnique(s)).orElse(TechniqueCatalog.FAGULHA_ERRANTE), s.combat.isGuarding(), now < s.releasedUntil, now < s.gatherUntil);
        return new DbuNet.Pose(p.getUUID(), body, s.flight.phase() == FlightState.Phase.VOANDO);
    }
    /** A técnica que o corpo está preparando: trocar no meio da carga não muda o que vai sair. */
    private static String shownTechnique(Session s) { TechniqueDefinition c = s.caster.charging(); return c == null ? s.selected : c.id(); }
    /** Só avisa quando muda. */
    private static void showPose(ServerPlayer p, Session s, long now) {
        DbuNet.Pose pose = pose(p);
        if (pose.equals(s.shownPose) || s.shownPose == null && pose.body() == BodyPose.NORMAL && !pose.flying()) return;
        s.shownPose = pose;
        DbuNet.broadcastPose(p, pose);
    }

    private static void tell(ServerPlayer p, ActionResult r) {
        Component text = switch (r) {
            case KI_INSUFICIENTE -> Component.literal("Ki insuficiente. Segure ").append(Component.keybind("key.dbuexperimental.charge")).append(" para carregar.");
            case CARGA_CANCELADA -> Component.literal("Segure por mais tempo antes de soltar.");
            case CARGA_INTERROMPIDA -> Component.literal("Sua carga foi interrompida.");
            case CARGA_EXPIRADA -> Component.literal("Você segurou por tempo demais.");
            case GUARDA_QUEBRADA -> Component.literal("Sua defesa está quebrada!");
            case BLOQUEADA -> Component.literal("Aprenda primeiro na tela de técnicas (").append(Component.keybind("key.dbuexperimental.skills")).append(").");
            case DISPARO_RECUSADO -> Component.literal("Mire em um ponto válido.");
            case NAO_PERMITIDO -> Component.literal("Não dá para fazer isso agora.");
            case ATORDOADO -> Component.literal("Você está atordoado.");
            case EXAUSTO -> Component.literal("Seu corpo ainda está exausto.");
            case STAMINA_INSUFICIENTE -> Component.literal("Sem fôlego. Descanse um instante.");
            default -> null;
        };
        if (text != null) p.displayClientMessage(text, true);
    }

    private static ActionResult dodge(ServerPlayer p, Session s, long now, float x, float z) {
        double len = Math.sqrt(x * (double) x + z * (double) z);
        if (!Double.isFinite(len) || len < 1e-3) return ActionResult.DADOS_INVALIDOS;
        if (!s.stamina.has(now, ExperimentalNumbers.DODGE_STAMINA)) return ActionResult.STAMINA_INSUFICIENTE;
        ActionResult r = s.combat.dodge(now, ki(p));
        if (!r.ok()) return r;
        s.stamina.spend(now, ExperimentalNumbers.DODGE_STAMINA);
        p.setDeltaMovement(x / len * 0.95, p.onGround() ? 0.22 : 0.05, z / len * 0.95);
        p.hurtMarked = true;
        p.serverLevel().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.2, p.getZ(), 8, 0.25, 0.05, 0.25, 0.02);
        sound(p.serverLevel(), p.position(), SoundEvents.PHANTOM_FLAP, 0.6f, 1.7f);
        return r;
    }

    private static void next(Session s) {
        List<String> known = TechniqueCatalog.all().stream().map(TechniqueDefinition::id).filter(s.caster::knows).toList();
        s.selected = known.get((known.indexOf(s.selected) + 1) % known.size());
    }

    public static AttributeLevels attributes(ServerPlayer p) { Session s = session(p); return s == null ? new AttributeLevels() : s.attributes; }
    public static double stamina(ServerPlayer p) { Session s = session(p); return s == null ? 0 : s.stamina.value(); }

    private static final UUID HEALTH = UUID.fromString("b3f0c1de-52a7-4c0e-9d35-7a1e4f6620c8");

    /** Grava TP e atributos juntos. O que cresceu entra cheio: subir Vida ou Ki não deixa a barra mais vazia. */
    private static void keep(ServerPlayer p, Session s, AttributeLevels a, PlayerProfile profile) {
        double grown = a.bonusHealth() - s.attributes.bonusHealth();
        ProfileStore.write(p, profile);
        AttributeStore.write(p, a);
        s.attributes = a;
        s.stamina.limit(a.maxStamina());
        fit(p, a);
        if (grown > 0) p.setHealth((float) (p.getHealth() + grown));
    }
    /** Põe a vida máxima no corpo e corta o que passar dela ou do Ki máximo. Repetir não soma de novo. */
    private static void fit(ServerPlayer p, AttributeLevels a) {
        AttributeInstance max = p.getAttribute(Attributes.MAX_HEALTH);
        AttributeModifier old = max.getModifier(HEALTH);
        if (old == null ? a.bonusHealth() != 0 : old.getAmount() != a.bonusHealth()) {
            max.removeModifier(HEALTH);
            // Permanente: vai no arquivo do jogador e é lido antes da vida, que senão voltaria cortada em 20.
            if (a.bonusHealth() != 0) max.addPermanentModifier(new AttributeModifier(HEALTH, "dbu vida", a.bonusHealth(), AttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        PlayerProfile profile = ProfileStore.read(p).profile();
        if (profile != null && profile.ki() > a.maxKi() && profile.consumeKi(profile.ki() - a.maxKi())) ProfileStore.write(p, profile);
    }
    /** O corpo novo nasce com a vida do Minecraft: recebe a do lutador, cheia se morreu e igual se só voltou do Fim. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOW)
    public static void onClone(PlayerEvent.Clone e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || ProfileStore.read(p).profile() == null) return;
        AttributeLevels a = AttributeStore.read(p);
        if (a == null) return;
        fit(p, a);
        p.setHealth(e.isWasDeath() ? p.getMaxHealth() : e.getOriginal().getHealth());
    }

    private static ActionResult fighterClass(ServerPlayer p, Session s, String id, float seenPrice) {
        FighterClass wanted = FighterClass.find(id).orElse(null);
        PlayerProfile profile = ProfileStore.read(p).profile();
        AttributeLevels a = AttributeStore.read(p);
        if (profile == null || wanted == null) return ActionResult.DADOS_INVALIDOS;
        if (a == null) { DbuExperimentalMod.say(p, "Atributos protegidos: dado inválido ou de versão futura. Nada foi cobrado."); return ActionResult.OK; }
        if (busy(p)) { DbuExperimentalMod.say(p, "Termine a luta e volte ao normal antes de escolher a classe."); return ActionResult.OK; }
        int before = a.maxKi();
        switch (a.choose(wanted, seenPrice, profile)) {
            case OK -> {
                // Só a primeira escolha enche o que cresceu: trocar de um lado para o outro não pode virar Ki ou cura.
                boolean first = s.attributes.fighterClass() == FighterClass.NENHUMA;
                float health = p.getHealth();
                if (first && a.maxKi() > before) profile.gainKi(a.maxKi() - before, a.maxKi());
                keep(p, s, a, profile);
                if (!first) p.setHealth(Math.min(health, p.getMaxHealth()));
                sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.7f, 0.9f);
                DbuExperimentalMod.say(p, "Sua classe agora é " + wanted.display() + ".");
            }
            case TP_INSUFICIENTE -> DbuExperimentalMod.say(p, "Trocar de classe custa " + FighterClass.price(a.fighterClass()) + " TP.");
            case NIVEL_MAXIMO, PEDIDO_ANTIGO -> { }
            case DADOS_INVALIDOS -> { return ActionResult.DADOS_INVALIDOS; }
        }
        return ActionResult.OK;
    }

    /** O TP e o nível ficam nos dados do mesmo jogador e vão juntos para o disco. */
    private static ActionResult attribute(ServerPlayer p, Session s, String id, float seenLevel, float count) {
        PlayerProfile profile = ProfileStore.read(p).profile();
        AttributeLevels a = AttributeStore.read(p);
        if (profile == null) return ActionResult.DADOS_INVALIDOS;
        if (a == null) { DbuExperimentalMod.say(p, "Atributos protegidos: dado inválido ou de versão futura. Nada foi cobrado."); return ActionResult.OK; }
        switch (a.buy(Attribute.find(id).orElse(null), seenLevel, count == 0 ? 1 : count, profile)) {
            case OK -> {
                if (a.maxKi() > s.attributes.maxKi()) profile.gainKi(a.maxKi() - s.attributes.maxKi(), a.maxKi());
                keep(p, s, a, profile);
                sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.5f, 1.5f);
            }
            case TP_INSUFICIENTE -> DbuExperimentalMod.say(p, "TP insuficiente para esse atributo.");
            case NIVEL_MAXIMO -> DbuExperimentalMod.say(p, "Esse atributo já está no máximo.");
            case PEDIDO_ANTIGO -> { }
            case DADOS_INVALIDOS -> { return ActionResult.DADOS_INVALIDOS; }
        }
        return ActionResult.OK;
    }

    private static ActionResult learn(ServerPlayer p, Session s, String id) {
        if (FormCatalog.find(id).isPresent() && !ServerConfig.FORMS.get()) return ActionResult.NAO_PERMITIDO;
        if (FormCatalog.find(id).isPresent() && !s.locked) {
            PlayerProfile own = ProfileStore.read(p).profile();
            if (!s.form.unlock(id, own)) {
                FormDefinition wanted = FormCatalog.find(id).get();
                String missing = s.form.state(id, now(p)) != FormState.BLOQUEADA ? "" : wanted.missing(own.race(), own.mentalMastery(), own.tp(), own.missionRewarded(), s.form.mastery(wanted.previous()));
                if (!missing.isEmpty()) DbuExperimentalMod.say(p, "Para despertar, falta: " + missing + ".");
                return ActionResult.OK;
            }
            // Despertar transformado não troca a forma em uso: ela só muda depois de voltar ao normal.
            if (s.form.current().isEmpty()) s.selectedForm = id;
            save(p, s);
            sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.7f, 0.8f);
            return ActionResult.OK;
        }
        if (!PRICES.containsKey(id) || s.locked) return ActionResult.DADOS_INVALIDOS;
        if (id.equals(FLIGHT) ? s.canFly : s.caster.knows(id)) return ActionResult.JA_ATIVO;
        PlayerProfile profile = ProfileStore.read(p).profile();
        if (profile.stage() != MissionStage.COMPLETED) { DbuExperimentalMod.say(p, "Conclua O Caminho do Guerreiro antes de aprender novas técnicas."); return ActionResult.OK; }
        long price = price(id, profile.race());
        if (!profile.spendTp(price)) { DbuExperimentalMod.say(p, "Faltam " + (price - profile.tp()) + " TP."); return ActionResult.OK; }
        if (id.equals(FLIGHT)) s.canFly = true; else { s.caster.learn(id); s.selected = id; }
        ProfileStore.write(p, profile);
        save(p, s);
        sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.7f, 1.2f);
        return ActionResult.OK;
    }

    // ---- formas ----

    private static final UUID SPEED = UUID.fromString("6f0f6b0e-6a86-4c57-9d6c-3f1d0a7b52c1");

    /** Id da forma ativa, ou vazio. */
    public static String activeForm(ServerPlayer p) { Session s = SESSIONS.get(p.getUUID()); return s == null ? "" : s.shownForm; }
    /** Em luta recente, transformado ou com as mãos ocupadas. */
    public static boolean busy(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        return s != null && (now(p) - s.lastHitAt < 200 || !s.shownForm.isEmpty() || handsBusy(p));
    }
    /** Não pode atacar agora: defendendo, carregando, atordoado, de guarda quebrada ou em cena. */
    public static boolean handsBusy(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        return s != null && (s.combat.handsBusy(now(p)) || now(p) < s.sceneUntil);
    }

    /** Trocar com uma forma ligada deixaria o bônus dela sem dono: primeiro volta ao normal. */
    private static void chooseForm(ServerPlayer p, Session s, String id) {
        if (id.equals(s.selectedForm)) return;
        if (!s.form.current().isEmpty()) {
            p.displayClientMessage(Component.literal("Volte ao normal antes de trocar de forma."), true);
            return;
        }
        s.selectedForm = id;
        save(p, s);
    }

    /** A forma de outra raça continua guardada com o domínio, mas só volta a valer se a raça voltar. */
    private static boolean fits(ServerPlayer p, String id) {
        PlayerProfile own = ProfileStore.read(p).profile();
        return own != null && FormCatalog.find(id).filter(f -> f.fits(own.race())).isPresent();
    }

    private static ActionResult form(ServerPlayer p, Session s, long now) {
        if (!s.form.current().isEmpty()) return s.form.end(now);
        if (!ServerConfig.FORMS.get()) return ActionResult.NAO_PERMITIDO;
        if (s.selectedForm.isEmpty() || !fits(p, s.selectedForm)) return ActionResult.BLOQUEADA;
        if (s.combat.isStunned(now)) return ActionResult.ATORDOADO;
        ActionResult r = s.form.activate(s.selectedForm, now, ki(p));
        if (!r.ok()) return r;
        DbuNet.broadcastAura(p);
        sound(p.serverLevel(), p.position(), SoundEvents.BEACON_ACTIVATE, 0.8f, 0.7f);
        scene(p, s, "despertar_" + s.selectedForm, 130);
        return r;
    }
    /** Cada cena passa uma vez. Durante ela o jogador não age nem sofre dano; o limite de tempo é do servidor. */
    private static void scene(ServerPlayer p, Session s, String id, int ticks) {
        if (!s.scenes.add(id)) return;
        save(p, s);
        if (CustomStore.read(p, ProfileStore.read(p).profile()).story().pace() == StoryPace.SKIP) return;
        s.sceneUntil = now(p) + ticks;
        // Soltar a tecla durante a cena seria recusado e a defesa ou a carga ficariam presas.
        s.combat.lowerGuard(now(p));
        s.caster.cancel();
        s.release.hold(0);
        DbuNet.sendScene(p, id);
    }
    private static void tickForm(ServerPlayer p, Session s, long now) {
        if (!ServerConfig.FORMS.get()) s.form.end(now);
        String before = s.form.current();
        boolean wasActive = s.form.active();
        s.form.tick(now, ki(p), now - s.lastHitAt < 200);
        if (!before.isEmpty() && s.form.current().isEmpty())
            p.displayClientMessage(Component.literal(wasActive ? "Seu corpo não aguentou a forma. Descanse " + seconds(s.form.exhaustionRemaining(now)) + " s."
                : "Faltou Ki para completar a transformação."), true);
        String shown = s.form.active() ? s.form.current() : "";
        // A aura fica acesa enquanto a forma durar; cada aviso vale 60 ticks no cliente.
        if (!shown.isEmpty() && now % 20 == 0) DbuNet.broadcastAura(p);
        double speed = s.form.modifiers(now).speed() - 1;
        AttributeInstance attribute = p.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier old = attribute.getModifier(SPEED);
        if (old == null ? speed != 0 : old.getAmount() != speed) {
            attribute.removeModifier(SPEED);
            if (speed != 0) attribute.addTransientModifier(new AttributeModifier(SPEED, "dbu form", speed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if (shown.equals(s.shownForm)) return;
        s.shownForm = shown;
        DbuNet.broadcastForm(p, shown);
        if (!shown.isEmpty()) {
            sound(p.serverLevel(), p.position(), SoundEvents.TOTEM_USE, 0.5f, 0.6f);
            ring(p, p.position(), 2.5, 40);
        }
    }

    // ---- técnicas ----

    private static ActionResult cast(ServerPlayer p, Session s, long now) {
        ActionResult r = s.caster.release(now, ki(p), t -> { s.fresh.add(t.id()); return launch(p, t); }, t -> s.mastery.cooldownMultiplier(t.id()));
        if (r.ok()) { DbuNet.broadcastAura(p); s.releasedUntil = now + RELEASE_TICKS; }
        return r == ActionResult.NAO_ATIVO ? ActionResult.OK : r;
    }

    private static boolean launch(ServerPlayer p, TechniqueDefinition t) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        ServerLevel level = p.serverLevel();
        switch (t.shape()) {
            case PROJETIL -> {
                // Nasce nos olhos: começando à frente, pularia uma parede colada no jogador.
                spawn(new Effect(p, t, eye, look.scale(1.5), (int) Math.ceil(t.range() / 1.5)), DbuNet.KiShape.BOLA);
                sound(level, eye, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.5f, 1.8f);
            }
            case FEIXE -> {
                Vec3 end = level.clip(new ClipContext(eye, eye.add(look.scale(t.range())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                DbuNet.broadcastKi(p, ++lastEffect, DbuNet.KiShape.LANCA, eye, end, 12);
                for (LivingEntity e : targets(p, new AABB(eye, end).inflate(1)))
                    if (e.getBoundingBox().inflate(0.45).clip(eye, end).isPresent() && p.hasLineOfSight(e)) hit(p, e, t, t.damage(), false);
                sound(level, eye, SoundEvents.TRIDENT_THUNDER, 0.35f, 1.6f);
            }
            case FEIXE_CONTINUO -> {
                int ticks = ExperimentalNumbers.KAMEHAMEHA_PULSES * ExperimentalNumbers.KAMEHAMEHA_PULSE_TICKS;
                EFFECTS.add(new Effect(p, t, eye, Vec3.ZERO, ticks));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 3, false, false));
                sound(level, eye, SoundEvents.TRIDENT_THUNDER, 0.6f, 0.8f);
                sound(level, eye, SoundEvents.BEACON_POWER_SELECT, 1f, 0.7f);
            }
            case ONDA -> {
                for (LivingEntity e : targets(p, p.getBoundingBox().inflate(t.range()))) {
                    if (e.distanceTo(p) > t.range() || !p.hasLineOfSight(e)) continue;
                    if (hit(p, e, t, t.damage(), false)) e.knockback(1.3, p.getX() - e.getX(), p.getZ() - e.getZ());
                }
                DbuNet.broadcastKi(p, ++lastEffect, DbuNet.KiShape.ONDA, p.position(), new Vec3(t.range(), 0, 0), 16);
                sound(level, p.position(), SoundEvents.BELL_BLOCK, 1.2f, 0.5f);
            }
            case SEMENTE -> {
                BlockHitResult ground = level.clip(new ClipContext(eye, eye.add(look.scale(t.range())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                if (ground.getType() != HitResult.Type.BLOCK) return false;
                // A semente não anda: o passo guarda para que lado fica a face onde ela foi plantada.
                Vec3 face = new Vec3(ground.getDirection().getStepX(), ground.getDirection().getStepY(), ground.getDirection().getStepZ());
                spawn(new Effect(p, t, ground.getLocation(), face, ExperimentalNumbers.SEMENTE_FUSE_TICKS), DbuNet.KiShape.SEMENTE);
                sound(level, ground.getLocation(), SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 0.8f);
            }
            case DISCO -> {
                spawn(new Effect(p, t, eye, look.scale(ExperimentalNumbers.KIENZAN_SPEED), (int) Math.ceil(t.range() / ExperimentalNumbers.KIENZAN_SPEED)), DbuNet.KiShape.DISCO);
                sound(level, eye, SoundEvents.TRIDENT_THROW, 1f, 1.5f);
            }
            case CLARAO -> {
                for (LivingEntity e : targets(p, p.getBoundingBox().inflate(t.range()))) {
                    if (e.distanceTo(p) > t.range() || !p.hasLineOfSight(e) || !frontal(e, p.position()) || !hit(p, e, t, t.damage(), false)) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ExperimentalNumbers.TAIYOKEN_BLIND_TICKS, 0, false, false));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ExperimentalNumbers.TAIYOKEN_BLIND_TICKS, 2, false, false));
                    // Criatura não enxerga pela tela: cega, ela perde o alvo.
                    if (e instanceof Mob m) { m.setTarget(null); m.setLastHurtByMob(null); m.getNavigation().stop(); }
                }
                DbuNet.broadcastKi(p, ++lastEffect, DbuNet.KiShape.CLARAO, eye, new Vec3(t.range(), 0, 0), 14);
                sound(level, eye, SoundEvents.FIREWORK_ROCKET_BLAST, 1.2f, 1.6f);
            }
            case ESFERA -> {
                // Nasce acima da cabeça; com teto baixo, nasce onde couber. Vai para o ponto que o jogador mira.
                Vec3 top = level.clip(new ClipContext(eye, eye.add(0, GENKI_HEIGHT, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                Vec3 aim = level.clip(new ClipContext(eye, eye.add(look.scale(t.range())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                Vec3 way = aim.subtract(top);
                if (way.lengthSqr() < 1e-4) way = look;
                spawn(new Effect(p, t, top, way.normalize().scale(ExperimentalNumbers.GENKI_SPEED), (int) Math.ceil(t.range() / ExperimentalNumbers.GENKI_SPEED)), DbuNet.KiShape.ESFERA);
                sound(level, top, SoundEvents.BEACON_POWER_SELECT, 1.4f, 0.5f);
            }
        }
        return true;
    }

    /** Altura do centro da Genki Dama acima dos olhos; o cliente desenha a carga no mesmo lugar. */
    public static final double GENKI_HEIGHT = 2.8;

    private static List<LivingEntity> targets(ServerPlayer p, AABB box) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, box, e -> e != p && e.isAlive() && !e.isInvulnerable() && !e.isSpectator()
            && !(e instanceof TamableAnimal pet && pet.isOwnedBy(p)) && !(e instanceof Player other && !p.canHarmPlayer(other)));
    }

    /** base é o dano deste acerto: o total da técnica ou só um pulso dela. */
    private static boolean hit(ServerPlayer p, LivingEntity e, TechniqueDefinition t, double base, boolean left) {
        boolean guard = e instanceof ServerPlayer o && SESSIONS.containsKey(o.getUUID()) && SESSIONS.get(o.getUUID()).combat.isGuarding() && frontal(o, p.position());
        Session s = SESSIONS.get(p.getUUID());
        double skill = s == null ? 1 : s.attributes.techniqueMultiplier() * s.mastery.damageMultiplier(t.id());
        double damage = DamageFormula.finalDamage(base * t.damageAgainst(new TargetContext(guard, !e.onGround(), left)) / t.damage(), dealt(p) * skill, 1);
        if (damage <= 0) return false;
        e.invulnerableTime = 0;
        if (s != null) s.lastHitAt = now(p);
        boolean landed;
        techniqueHit = true;
        try { landed = e.hurt(p.damageSources().playerAttack(p), (float) damage); } finally { techniqueHit = false; }
        if (landed && s != null && !(e instanceof ArmorStand) && s.fresh.remove(t.id()) && s.mastery.gain(t.id())) {
            p.displayClientMessage(Component.literal(t.displayName() + ": domínio " + s.mastery.level(t.id())), true);
            sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.5f, 1.4f);
        }
        return landed;
    }

    // ---- liberação de poder e sentir Ki ----

    private static final double SENSE_RANGE = 48;

    public static int release(ServerPlayer p) { Session s = session(p); return s == null ? ExperimentalNumbers.RELEASE_NORMAL : s.release.percent(); }
    public static int mastery(ServerPlayer p, String technique) { Session s = session(p); return s == null ? 0 : s.mastery.points(technique); }
    /** Último poder lido do alvo travado: 0 = nenhum alvo, negativo = escondido. */
    public static int sensed(ServerPlayer p) { Session s = SESSIONS.get(p.getUUID()); return s == null || s.sensed < 0 ? 0 : s.sensedPower; }

    /** Poder de quem luta; negativo quando esconde a presença. */
    private static int power(LivingEntity e) {
        Session s = e instanceof ServerPlayer p ? SESSIONS.get(p.getUUID()) : null;
        if (s != null) return s.release.concealed() ? -1 : ownPower((ServerPlayer) e, s);
        AttributeInstance attack = e.getAttribute(Attributes.ATTACK_DAMAGE);
        return PowerLevel.creature(e.getMaxHealth(), attack == null ? 0 : attack.getValue());
    }
    private static int ownPower(ServerPlayer p, Session s) {
        return PowerLevel.player(p.getMaxHealth(), s.attributes.strikeMultiplier(), s.attributes.techniqueMultiplier(), s.attributes.takenMultiplier() * s.form.modifiers(now(p)).damageTaken(), dealt(p));
    }

    private static boolean sensible(ServerPlayer p, Entity e) {
        return e instanceof LivingEntity foe && e != p && foe.isAlive() && !e.isSpectator() && !e.isInvisibleTo(p) && e.distanceTo(p) <= SENSE_RANGE;
    }
    private static void sense(ServerPlayer p, Session s, String id) {
        s.sensed = -1;
        if (!id.matches("[0-9]{1,9}")) return;
        Entity e = p.serverLevel().getEntity(Integer.parseInt(id));
        // Só começa com o alvo à vista: o pedido não serve para vasculhar atrás de paredes.
        if (!sensible(p, e) || !sees(p.serverLevel(), p.getEyePosition(), p, e)) return;
        s.sensed = e.getId();
        s.sensedPower = power((LivingEntity) e);
        DbuNet.sendSense(p, new DbuNet.Sense(s.sensed, s.sensedPower));
    }
    private static void tickSense(ServerPlayer p, Session s) {
        if (s.sensed < 0) return;
        Entity e = p.serverLevel().getEntity(s.sensed);
        if (!sensible(p, e)) { s.sensed = -1; return; }
        int power = power((LivingEntity) e);
        if (power == s.sensedPower) return;
        s.sensedPower = power;
        DbuNet.sendSense(p, new DbuNet.Sense(s.sensed, power));
    }
    private static void tickRelease(ServerPlayer p, Session s, long now) {
        int before = s.release.percent();
        if (s.release.tick(now, ki(p), !s.combat.handsBusy(now) && now >= s.sceneUntil))
            p.displayClientMessage(Component.literal("Seu Ki acabou: o poder voltou ao normal."), true);
        int percent = s.release.percent();
        if (percent > before) s.gatherUntil = now + 4;
        if (percent == ExperimentalNumbers.RELEASE_MAX && before < percent) {
            ring(p, p.position(), 2.5, 40);
            sound(p.serverLevel(), p.position(), SoundEvents.BEACON_ACTIVATE, 0.7f, 1.3f);
        }
        if (now % 20 == 0 && (percent >= 75 || percent > before)) DbuNet.broadcastAura(p);
    }

    private static double dealt(ServerPlayer p) { Session s = SESSIONS.get(p.getUUID()); return s == null ? 1 : s.form.modifiers(now(p)).damageDealt() * s.release.damageMultiplier(); }

    private static boolean firing(ServerPlayer p) {
        for (Effect f : EFFECTS) if (f.owner == p && f.technique.shape() == TechniqueShape.FEIXE_CONTINUO) return true;
        return false;
    }
    private static void stopBeam(ServerPlayer p) {
        if (EFFECTS.removeIf(f -> f.owner == p && f.technique.shape() == TechniqueShape.FEIXE_CONTINUO)) {
            // A lentidão de quem segurava o feixe (nível 3, de launch) sai junto.
            MobEffectInstance slow = p.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (slow != null && slow.getAmplifier() == 3) p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            DbuNet.broadcastBeam(p, 0, false);
        }
    }

    /** Um pulso: sai dos olhos para onde o jogador olha agora e para na primeira parede. */
    private static void beamPulse(Effect f) {
        ServerPlayer p = f.owner;
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        Vec3 end = f.level.clip(new ClipContext(eye, eye.add(look.scale(f.technique.range())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        double length = end.distanceTo(eye), wide = ExperimentalNumbers.KAMEHAMEHA_HALF_WIDTH;
        DbuNet.broadcastBeam(p, length, violet(f.technique));
        f.level.sendParticles(violet(f.technique) ? VIOLET_GLOW : BEAM_GLOW, end.x, end.y, end.z, 14, 0.5, 0.5, 0.5, 0);
        // Largo, mas sem atravessar parede: além da linha, o alvo precisa estar à vista.
        for (LivingEntity e : targets(p, new AABB(eye, end).inflate(wide + 1)))
            if (e.getBoundingBox().inflate(wide).clip(eye, end).isPresent() && p.hasLineOfSight(e))
                hit(p, e, f.technique, f.technique.damage() / ExperimentalNumbers.KAMEHAMEHA_PULSES, false);
    }

    private static void tickEffects() {
        // Cópia: acertar um alvo pode soltar outro efeito.
        for (Effect f : List.copyOf(EFFECTS)) {
            if (f.owner.isRemoved() || f.owner.serverLevel() != f.level) { EFFECTS.remove(f); continue; }
            if (!EFFECTS.contains(f)) continue; // um acerto anterior deste tick encerrou o feixe
            if (f.technique.shape() == TechniqueShape.FEIXE_CONTINUO) {
                if (!f.owner.isAlive()) { EFFECTS.remove(f); continue; }
                if (f.ticks % ExperimentalNumbers.KAMEHAMEHA_PULSE_TICKS == 0) beamPulse(f);
                if (--f.ticks <= 0) EFFECTS.remove(f);
                continue;
            }
            if (f.technique.shape() == TechniqueShape.SEMENTE) {
                double r = ExperimentalNumbers.SEMENTE_BURST_RADIUS;
                if (--f.ticks > 0) continue;
                EFFECTS.remove(f);
                for (LivingEntity e : targets(f.owner, new AABB(f.pos, f.pos).inflate(r)))
                    if (e.position().distanceTo(f.pos) <= r && sees(f.level, f.pos.add(f.step.scale(0.5)), f.owner, e)) hit(f.owner, e, f.technique, f.technique.damage(), false);
                f.level.sendParticles(dust(f.owner, true, 2f), f.pos.x, f.pos.y + 0.8, f.pos.z, 24, r / 2, 0.8, r / 2, 0);
                burst(f, f.pos, r);
                sound(f.level, f.pos, SoundEvents.GENERIC_EXPLODE, 0.6f, 1.6f);
                continue;
            }
            Vec3 to = f.pos.add(f.step);
            BlockHitResult wall = f.level.clip(new ClipContext(f.pos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, f.owner));
            boolean blocked = wall.getType() == HitResult.Type.BLOCK;
            Vec3 end = blocked ? wall.getLocation() : to, from = f.pos;
            if (f.technique.shape() == TechniqueShape.DISCO) {
                double wide = ExperimentalNumbers.KIENZAN_RADIUS;
                // Largo e fino: a folga é só para os lados.
                for (LivingEntity e : targets(f.owner, new AABB(from, end).inflate(wide + 0.5)))
                    if (!f.cut.contains(e.getId()) && (e.getBoundingBox().inflate(wide, 0.1, wide).contains(from) || e.getBoundingBox().inflate(wide, 0.1, wide).clip(from, end).isPresent()) && sees(f.level, from, f.owner, e)) {
                        f.cut.add(e.getId());
                        hit(f.owner, e, f.technique, f.technique.damage(), false);
                        f.level.sendParticles(ParticleTypes.SWEEP_ATTACK, e.getX(), e.getY(0.6), e.getZ(), 1, 0, 0, 0, 0);
                    }
                f.pos = end;
                if (blocked || --f.ticks <= 0) { EFFECTS.remove(f); burst(f, end, blocked ? 0.7 : 0.35); }
                continue;
            }
            if (f.technique.shape() == TechniqueShape.ESFERA) {
                double wide = ExperimentalNumbers.GENKI_RADIUS, r = ExperimentalNumbers.GENKI_BURST_RADIUS;
                f.pos = end;
                boolean touched = targets(f.owner, new AABB(from, end).inflate(wide + 0.5)).stream()
                    .anyMatch(e -> (e.getBoundingBox().inflate(wide).contains(from) || e.getBoundingBox().inflate(wide).clip(from, end).isPresent()) && sees(f.level, from, f.owner, e));
                if (!touched && !blocked && --f.ticks > 0) continue;
                EFFECTS.remove(f);
                // Um pouco para trás da parede, para ela não tapar a explosão inteira.
                Vec3 heart = blocked ? end.subtract(f.step.normalize().scale(0.5)) : end;
                for (LivingEntity e : targets(f.owner, new AABB(heart, heart).inflate(r)))
                    if (e.getBoundingBox().getCenter().distanceTo(heart) <= r + 0.5 && sees(f.level, heart, f.owner, e)) hit(f.owner, e, f.technique, f.technique.damage(), false);
                f.level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, heart.x, heart.y, heart.z, 1, 0, 0, 0, 0);
                burst(f, heart, r);
                sound(f.level, heart, SoundEvents.GENERIC_EXPLODE, 2f, 0.6f);
                continue;
            }
            LivingEntity first = targets(f.owner, new AABB(from, end).inflate(1)).stream()
                .filter(e -> e.getBoundingBox().inflate(0.3).contains(from) || e.getBoundingBox().inflate(0.3).clip(from, end).isPresent())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
            f.pos = end;
            if (first != null) hit(f.owner, first, f.technique, f.technique.damage(), false);
            if (first != null || blocked || --f.ticks <= 0) {
                EFFECTS.remove(f);
                burst(f, first == null ? end : first.getBoundingBox().inflate(0.3).clip(from, end).orElse(from), first != null || blocked ? 0.9 : 0.35);
            }
        }
    }

    private static final ParticleOptions BEAM_GLOW = new DustParticleOptions(new Vector3f(0.25f, 0.68f, 1f), 1f), VIOLET_GLOW = new DustParticleOptions(new Vector3f(0.72f, 0.3f, 1f), 1f);
    private static boolean violet(TechniqueDefinition t) { return t == TechniqueCatalog.GALICK_HO; }

    private static ParticleOptions dust(ServerPlayer p, boolean primary, float size) {
        Session session = SESSIONS.get(p.getUUID());
        AuraConfig a = session == null ? null : session.aura;
        if (a == null || now(p) - session.auraAt >= 20) {
            PlayerProfile s = ProfileStore.read(p).profile();
            a = s == null ? AuraConfig.DEFAULT : CustomStore.read(p, s).aura();
            if (session != null) { session.aura = a; session.auraAt = now(p); }
        }
        int c = (primary ? a.primary() : a.secondary()).value();
        return new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), size);
    }
    private static void ring(ServerPlayer p, Vec3 c, double r, int points) {
        ParticleOptions dust = dust(p, true, 1.2f);
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            p.serverLevel().sendParticles(dust, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }
    private static void sound(ServerLevel l, Vec3 at, SoundEvent s, float volume, float pitch) {
        l.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch);
    }

    // ---- voo ----

    private static ActionResult flight(ServerPlayer p, Session s, long now) {
        if (s.flight.phase() == FlightState.Phase.VOANDO) return s.flight.stop();
        if (!s.canFly) return ActionResult.BLOQUEADA;
        boolean allowed = !external(p) && !p.isPassenger() && !p.isInWater() && s.form.modifiers(now).canFly();
        ActionResult r = s.flight.takeOff(now, ki(p), allowed);
        if (!r.ok()) return r;
        // No chão o cliente desliga o voo sozinho; por isso primeiro sobe, depois paira.
        s.hoverAt = now + 6;
        p.setDeltaMovement(p.getDeltaMovement().x, 0.55, p.getDeltaMovement().z);
        p.hurtMarked = true;
        DbuNet.broadcastAura(p);
        return r;
    }
    private static boolean external(ServerPlayer p) { return p.isCreative() || p.isSpectator() || p.isFallFlying(); }

    private static void tickFlight(ServerPlayer p, Session s, long now) {
        FlightState.Phase before = s.flight.phase();
        Vec3 moved = p.position().subtract(s.lastPos);
        s.lastPos = p.position();
        if (before == FlightState.Phase.NO_CHAO) return;
        // Voo encerrado antes de pairar: sem isto o pouso nunca toca o chão.
        if (before != FlightState.Phase.VOANDO) s.hoverAt = -1;
        else {
            if (s.hoverAt >= 0 && now >= s.hoverAt) { s.hoverAt = -1; wings(p, true); }
            else if (s.hoverAt < 0 && !p.getAbilities().flying) s.flight.stop();
        }
        // Água também encerra o pouso; montar em barco ou cavalo encerra o voo.
        FlightState.Phase after = s.flight.tick(now, ki(p), FlightState.Pace.forSpeed(moved.horizontalDistance()), (p.onGround() || p.isInWater()) && s.hoverAt < 0, !p.isInWater() && !p.isPassenger() && s.form.modifiers(now).canFly(), external(p));
        if (after != FlightState.Phase.VOANDO && p.getAbilities().mayfly) wings(p, false);
        if (after == FlightState.Phase.POUSO_SEGURO) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, false, false));
        else if (after == FlightState.Phase.VOANDO && now % 20 == 0 && moved.horizontalDistance() > ExperimentalNumbers.CRUISE_SPEED) DbuNet.broadcastAura(p);
        if (after == FlightState.Phase.VOANDO && now % 4 == 0)
            p.serverLevel().sendParticles(dust(p, now % 8 == 0, 0.9f), p.getX(), p.getY(), p.getZ(), 2, 0.15, 0.05, 0.15, 0);
    }
    private static void wings(ServerPlayer p, boolean on) {
        if (external(p) && !on && !p.isFallFlying()) return;
        p.getAbilities().mayfly = on; p.getAbilities().flying = on;
        p.onUpdateAbilities();
    }

    // ---- eventos ----

    private static boolean frontal(LivingEntity defender, Vec3 from) {
        Vec3 d = from.subtract(defender.position()).multiply(1, 0, 1);
        return d.lengthSqr() < 1e-4 || d.normalize().dot(Vec3.directionFromRotation(0, defender.getYRot())) > 0.25;
    }

    /** Linha livre até os olhos, o meio ou os pés: alvo meio coberto ou grande ainda vale. */
    private static boolean sees(ServerLevel level, Vec3 from, Entity viewer, Entity target) {
        for (Vec3 to : new Vec3[] {target.getEyePosition(), target.getBoundingBox().getCenter(), target.position().add(0, 0.1, 0)})
            if (level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer)).getType() == HitResult.Type.MISS) return true;
        return false;
    }

    /** Comida ou bloco na mão não atrapalha os socos; espada e machado seguem o Minecraft. */
    private static boolean armed(ServerPlayer p) {
        return p.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onPunch(AttackEntityEvent e) {
        if (e.getEntity() instanceof ServerPlayer o && firing(o)) { e.setCanceled(true); return; }
        // Em cena o jogador não age; o cliente ainda lê o clique.
        if (e.getEntity() instanceof ServerPlayer c && SESSIONS.containsKey(c.getUUID()) && now(c) < SESSIONS.get(c.getUUID()).sceneUntil) { e.setCanceled(true); return; }
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        // O servidor confere sozinho: o cliente não bate morto, de espectador nem através de parede.
        if (!p.isAlive() || p.isSpectator() || e.getTarget() instanceof LivingEntity seen && !sees(p.serverLevel(), p.getEyePosition(), p, seen)) { e.setCanceled(true); return; }
        if (armed(p)) { if (handsBusy(p)) e.setCanceled(true); return; }
        if (!(e.getTarget() instanceof LivingEntity target)) return;
        if (!target.isAlive() || target.isInvulnerable() || target instanceof Player other && !p.canHarmPlayer(other)) return;
        Session s = session(p);
        if (s == null) return;
        e.setCanceled(true);
        CombatState.Strike strike = s.combat.strike(now(p), true);
        if (!strike.result().ok()) return;
        s.lastHitAt = now(p);
        target.invulnerableTime = 0;
        double power = s.attributes.strikeMultiplier() * (s.stamina.spend(now(p), ExperimentalNumbers.STRIKE_STAMINA) ? 1 : ExperimentalNumbers.TIRED_DAMAGE_MULTIPLIER);
        if (!target.hurt(p.damageSources().playerAttack(p), (float) DamageFormula.finalDamage(strike.damage(), dealt(p) * power, 1))) return;
        DbuNet.broadcastBlow(p, strike.step());
        target.knockback(strike.knockback(), p.getX() - target.getX(), p.getZ() - target.getZ());
        if (strike.finisher() && !steady(target)) {
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.25, 0));
            target.hurtMarked = true;
            p.serverLevel().sendParticles(dust(p, true, 1.6f), target.getX(), target.getY(0.6), target.getZ(), 24, 0.35, 0.35, 0.35, 0);
        }
        p.serverLevel().sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 4 + strike.step() * 2, 0.2, 0.2, 0.2, 0.2);
        sound(p.serverLevel(), target.position(), strike.finisher() ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_STRONG, 0.9f, 0.9f + strike.step() * 0.1f);
    }

    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getSource().getEntity() != null && SESSIONS.containsKey(p.getUUID())
            && (SESSIONS.get(p.getUUID()).combat.isProtected(now(p)) || now(p) < SESSIONS.get(p.getUUID()).sceneUntil)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Session s = session(p);
        Entity attacker = e.getSource().getEntity();
        if (s == null || attacker == null) return;
        HitKind kind = techniqueHit || e.getSource().getDirectEntity() != attacker ? HitKind.TECNICA : HitKind.GOLPE;
        CombatState.Hit h = s.combat.receive(now(p), e.getAmount() * s.form.modifiers(now(p)).damageTaken() * s.attributes.takenMultiplier(), kind, frontal(p, attacker.position()));
        if (h.perfect()) s.steadyAt = now(p);
        if (h.perfect()) sound(p.serverLevel(), p.position(), SoundEvents.ANVIL_LAND, 0.4f, 1.9f);
        else if (h.guardBroken()) { sound(p.serverLevel(), p.position(), SoundEvents.SHIELD_BREAK, 1f, 0.8f); tell(p, ActionResult.GUARDA_QUEBRADA); }
        else if (h.blocked()) sound(p.serverLevel(), p.position(), SoundEvents.SHIELD_BLOCK, 0.7f, 1.2f);
        if (h.attackerStaggerTicks() > 0 && attacker instanceof LivingEntity foe) {
            Session other = foe instanceof ServerPlayer o ? SESSIONS.get(o.getUUID()) : null;
            if (other != null) other.combat.stagger(now(p));
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) h.attackerStaggerTicks(), 5, false, false));
            foe.knockback(0.8, p.getX() - foe.getX(), p.getZ() - foe.getZ());
            foe.hurtMarked = true; // jogador só recebe o empurrão se o servidor mandar a velocidade
        }
        s.lastHitAt = now(p);
        if (h.damage() >= 4 && s.form.interruptActivation()) p.displayClientMessage(Component.literal("O golpe interrompeu sua transformação."), true);
        if (h.damage() <= 0) e.setCanceled(true); else e.setAmount((float) h.damage());
        sync(p, s, true);
    }

    /** Quem acabou de fazer a defesa perfeita fica no lugar, ao alcance do contra-ataque. */
    private static boolean steady(LivingEntity e) {
        return e instanceof ServerPlayer p && SESSIONS.containsKey(p.getUUID()) && SESSIONS.get(p.getUUID()).steadyAt == now(p);
    }
    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent e) { if (steady(e.getEntity())) e.setCanceled(true); }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && SESSIONS.containsKey(p.getUUID()) && SESSIONS.get(p.getUUID()).flight.preventsFallDamage()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p) tick(p);
    }
    /** Público para o teste de servidor: jogador de teste não recebe o evento. */
    public static void tick(ServerPlayer p) {
        Session s = session(p);
        if (s == null || !p.isAlive()) return;
        long now = now(p);
        ActionResult r = s.caster.tick(now);
        if (r == ActionResult.CARGA_INTERROMPIDA || r == ActionResult.CARGA_EXPIRADA) tell(p, r);
        // A aura acende na carga das técnicas demoradas; a fagulha sai rápido demais para isso.
        if (r.ok() && now % 20 == 0 && TechniqueCatalog.find(shownTechnique(s)).filter(t -> t.chargeTicks() >= 20).isPresent()) DbuNet.broadcastAura(p);
        if (r.ok() && now % 2 == 0) {
            TechniqueDefinition t = s.caster.charging();
            // O cliente prende o ki no corpo; to.x diz onde (0 mão, 1 cintura, 2 disco no alto, 3 rosto, 4 sobre a cabeça) e to.y = 1 pede roxo.
            if (t != null) DbuNet.broadcastKi(p, 0, DbuNet.KiShape.CARGA, Vec3.ZERO, new Vec3(switch (t.shape()) { case FEIXE_CONTINUO -> 1; case DISCO -> 2; case CLARAO -> 3; case ESFERA -> 4; default -> 0; }, violet(t) ? 1 : 0, 0), t.chargeTicks());
        }
        if (s.combat.isGuarding() && now % 4 == 0) {
            Vec3 front = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(0.7));
            p.serverLevel().sendParticles(dust(p, false, 0.8f), front.x, front.y + 1.1, front.z, 3, 0.25, 0.35, 0.25, 0);
        }
        s.stamina.tick(now);
        tickRelease(p, s, now);
        if (now % 10 == 0) tickSense(p, s);
        tickForm(p, s, now);
        tickFlight(p, s, now);
        // Tensão, domínio e pouso mudam sozinhos; o servidor pode parar sem evento de saída.
        if (now % SAVE_TICKS == 0) save(p, s);
        if (now % 5 == 0) sync(p, s, false);
        showPose(p, s, now);
    }

    private static int seconds(long ticks) { return (int) ((ticks + 19) / 20); }

    private static void sync(ServerPlayer p, Session s, boolean force) {
        PlayerProfile profile = ProfileStore.read(p).profile();
        List<String> learned = new ArrayList<>(PRICES.keySet());
        learned.removeIf(id -> id.equals(FLIGHT) ? !s.canFly : !s.caster.knows(id));
        String form = profile != null && FormCatalog.find(s.selectedForm).filter(d -> d.fits(profile.race())).isPresent() ? s.selectedForm : "";
        if (profile != null) for (FormDefinition d : FormCatalog.options(profile.race())) if (s.form.state(d.id(), now(p)) != FormState.BLOQUEADA) learned.add(d.id());
        DbuNet.Fight f = new DbuNet.Fight(s.selected, (int) s.caster.cooldownRemaining(s.selected, now(p)), (int) Math.ceil(s.combat.fatigue()),
            s.combat.isGuarding(), s.flight.phase() == FlightState.Phase.VOANDO, learned,
            form, s.form.state(form, now(p)).name(), (int) Math.ceil(s.form.strain()),
            (int) s.stamina.value(), s.stamina.max(), Arrays.stream(Attribute.values()).map(s.attributes::level).toList(),
            s.release.percent(), ownPower(p, s), TechniqueCatalog.all().stream().map(t -> s.mastery.points(t.id())).toList(),
            FormCatalog.all().stream().map(d -> s.form.mastery(d.id())).toList(), seconds(s.form.exhaustionRemaining(now(p))), profile == null ? 0 : profile.mentalMastery(),
            s.attributes.maxKi(), s.attributes.fighterClass().id());
        if (!force && f.equals(s.sent)) return;
        s.sent = f;
        DbuNet.sendFight(p, f);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) { if (e.phase == TickEvent.Phase.END) tickEffects(); }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) end(p, true);
    }
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { if (e.getEntity() instanceof ServerPlayer p) end(p, false); }
    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        Session s = SESSIONS.get(e.getEntity().getUUID());
        if (s == null || !(e.getEntity() instanceof ServerPlayer p)) return;
        s.caster.cancel(); s.flight.stop(); s.form.end(now(p)); s.lastPos = p.position();
    }
    /** Grava e esquece; a sessão nova nasce do save na próxima ação. */
    private static void end(ServerPlayer p, boolean died) {
        stopBeam(p);
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null) return;
        s.caster.cancel();
        s.form.end(now(p));
        p.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED);
        if (!s.shownForm.isEmpty()) DbuNet.broadcastForm(p, "");
        DbuNet.broadcastPose(p, new DbuNet.Pose(p.getUUID(), BodyPose.NORMAL, false));
        if (died) s.flight.reset();
        if (p.getAbilities().mayfly && !external(p)) wings(p, false);
        save(p, s);
    }
    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) { SESSIONS.clear(); EFFECTS.clear(); }
}
