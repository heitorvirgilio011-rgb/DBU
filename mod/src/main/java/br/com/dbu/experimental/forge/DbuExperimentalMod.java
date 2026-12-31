package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.*;
import br.com.dbu.experimental.core.custom.RaceChangeRules;
import br.com.dbu.experimental.core.custom.TrainingActivity;
import br.com.dbu.experimental.core.custom.TrainingEffect;
import br.com.dbu.experimental.forge.client.ClientConfig;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Experimento autoral: Forge 1.20.1, comandos server-side, sem assets nem GUI. */
@Mod(DbuExperimentalMod.MODID)
public final class DbuExperimentalMod {
    public static final String MODID = "dbuexperimental";
    public static final String BOSS_OWNER = "dbu_exp_quest_owner";
    public static final String MASTER_TAG = "dbu_exp_master";
    /** Mestre chamado pela tela de Missões: um por jogador, some quando ele sai. O do comando de operador não tem esta marca. */
    private static final String CALLED_BY = "dbu_exp_master_of";
    private static final Map<UUID, UUID> CALLED = new HashMap<>();
    private static final Map<UUID, Long> BOSS_COOLDOWN = new HashMap<>();
    private static final Map<UUID, UUID> ACTIVE_BOSS = new HashMap<>();
    private static final Map<UUID, Long> BLAST_READY = new HashMap<>();
    private static final String RACE_KEY = "dbu2_race_v1";
    private static final Map<UUID, RaceChangeRules.State> RACE = new HashMap<>();
    private static final PhysicalTrainingService PHYSICAL = new PhysicalTrainingService();
    private static final MentalTrainingService MENTAL = new MentalTrainingService();
    private static final CombatRewards REWARDS = new CombatRewards();
    private static final Map<UUID, ConcentrationOrigin> ORIGINS = new HashMap<>();
    private record ConcentrationOrigin(double x,double y,double z,String dimension) {}

    public DbuExperimentalMod() { DbuNet.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Events {
        @SubscribeEvent
        public static void registerCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("dbu")
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                .then(Commands.literal("ajuda").executes(c -> help(c.getSource().getPlayerOrException())))
                .then(Commands.literal("criar")
                    .then(Commands.argument("raca",StringArgumentType.word())
                        .executes(c -> create(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"raca")))))
                .then(Commands.literal("raca")
                    .then(Commands.literal("trocar").then(Commands.argument("raca",StringArgumentType.word())
                        .executes(c -> race(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"raca"),false))))
                    .then(Commands.literal("confirmar").then(Commands.argument("raca",StringArgumentType.word())
                        .executes(c -> race(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"raca"),true)))))
                .then(Commands.literal("tp").requires(s -> s.hasPermission(2))
                    .then(Commands.argument("quantia",IntegerArgumentType.integer(1,100000)).executes(c -> giveTp(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"quantia")))))
                .then(Commands.literal("mestre").requires(s -> s.hasPermission(2)).executes(c -> spawnMaster(c.getSource().getPlayerOrException())))
                .then(Commands.literal("estrutura").requires(s -> s.hasPermission(2))
                    .then(Commands.argument("nome",StringArgumentType.word()).suggests((c,b) -> b.suggest("mirante").suggest("alem").buildFuture())
                        .executes(c -> {ServerPlayer p=c.getSource().getPlayerOrException();say(p,SkyPlaces.build(p,StringArgumentType.getString(c,"nome")));return 1;})))
                .then(Commands.literal("rajada").executes(c -> blast(c.getSource().getPlayerOrException())))
                .then(Commands.literal("perfil").executes(c -> profile(c.getSource().getPlayerOrException())))
                .then(Commands.literal("treinar").executes(c -> physical(c.getSource().getPlayerOrException())))
                .then(Commands.literal("ki").then(Commands.literal("carregar")
                    .executes(c -> charge(c.getSource().getPlayerOrException()))))
                .then(Commands.literal("mental")
                    .then(Commands.literal("iniciar").executes(c -> mentalStart(c.getSource().getPlayerOrException())))
                    .then(Commands.literal("respirar").executes(c -> mentalAct(c.getSource().getPlayerOrException(),MentalTrainingService.Action.RESPIRAR)))
                    .then(Commands.literal("visualizar").executes(c -> mentalAct(c.getSource().getPlayerOrException(),MentalTrainingService.Action.VISUALIZAR)))
                    .then(Commands.literal("defender").executes(c -> mentalAct(c.getSource().getPlayerOrException(),MentalTrainingService.Action.DEFENDER)))
                    .then(Commands.literal("atacar").executes(c -> mentalAct(c.getSource().getPlayerOrException(),MentalTrainingService.Action.ATACAR)))
                    .then(Commands.literal("cancelar").executes(c -> mentalCancel(c.getSource().getPlayerOrException()))))
                .then(Commands.literal("missao")
                    .then(Commands.literal("iniciar").executes(c -> missionStart(c.getSource().getPlayerOrException())))
                    .then(Commands.literal("explorar").executes(c -> missionExplore(c.getSource().getPlayerOrException())))
                    .then(Commands.literal("status").executes(c -> missionStatus(c.getSource().getPlayerOrException())))
                    .then(Commands.literal("seguir").executes(c -> missionSkip(c.getSource().getPlayerOrException())))
                    .then(Commands.literal("batedor").executes(c -> missionBoss(c.getSource().getPlayerOrException())))));
        }

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || !(event.player instanceof ServerPlayer p)) return;
            if (!MENTAL.isActive(p.getUUID())) return;
            ConcentrationOrigin o = ORIGINS.get(p.getUUID());
            if (o == null) { MENTAL.cancel(p.getUUID()); return; }
            double dx=p.getX()-o.x, dy=p.getY()-o.y, dz=p.getZ()-o.z;
            if (!p.isAlive() || !p.level().dimension().location().toString().equals(o.dimension) || dx*dx+dy*dy+dz*dz>2.25) {
                MENTAL.cancel(p.getUUID()); ORIGINS.remove(p.getUUID());
                say(p,"Treinamento mental interrompido: movimento, dimensão ou morte.");
                DbuNet.sendState(p);
            }
        }

        @SubscribeEvent
        public static void onHurt(LivingHurtEvent event) {
            if (event.getEntity() instanceof ServerPlayer p && MENTAL.cancel(p.getUUID())) {
                ORIGINS.remove(p.getUUID());
                say(p,"Treinamento mental interrompido por dano.");
                DbuNet.sendState(p);
            }
        }

        @SubscribeEvent
        public static void onJump(LivingEvent.LivingJumpEvent event) {
            if (event.getEntity() instanceof ServerPlayer p) physicalEffort(p);
        }

        @SubscribeEvent
        public static void onAttack(AttackEntityEvent event) {
            // Só golpe em alvo de verdade: o Mestre, cadáver ou alvo atrás da parede não contam.
            if (event.getEntity() instanceof ServerPlayer p && event.getTarget() instanceof LivingEntity target
                    && target.isAlive() && !target.isInvulnerable() && p.hasLineOfSight(target)) physicalEffort(p);
        }

        /**
         * Só o último Batedor chamado por cada dono volta ao mundo; os antigos guardados no save são barrados.
         * Depois de reiniciar o servidor nenhum volta, e o dono chama outro.
         */
        @SubscribeEvent
        public static void onJoin(EntityJoinLevelEvent event) {
            Entity e = event.getEntity();
            if (event.getLevel().isClientSide()) return;
            if (e.getPersistentData().contains(CALLED_BY)) {
                if (!e.getUUID().equals(CALLED.get(uuid(e.getPersistentData().getString(CALLED_BY))))) event.setCanceled(true);
                return;
            }
            if (!e.getPersistentData().contains(BOSS_OWNER)) return;
            UUID owner;
            try { owner = UUID.fromString(e.getPersistentData().getString(BOSS_OWNER)); }
            catch (IllegalArgumentException ex) { return; } // zumbi de cenário posto por comando (foto de teste)
            if (!e.getUUID().equals(ACTIVE_BOSS.get(owner))) event.setCanceled(true);
        }

        /** O Batedor não vira Afogado: a conversão perderia o vínculo com a missão. */
        @SubscribeEvent
        public static void onConversion(LivingConversionEvent.Pre event) {
            if (event.getEntity().getPersistentData().contains(BOSS_OWNER)) event.setCanceled(true);
        }

        /** No mundo local, trocar de mundo não reinicia o Java; nada pode sobrar do mundo anterior. */
        @SubscribeEvent
        public static void onServerStopped(ServerStoppedEvent event) {
            BOSS_COOLDOWN.clear(); ACTIVE_BOSS.clear(); CALLED.clear(); BLAST_READY.clear();
            RACE.clear(); ORIGINS.clear(); MENTAL.clear(); PHYSICAL.clear(); REWARDS.clear();
        }

        @SubscribeEvent
        public static void onExploreTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || p.tickCount % 20 != 0 || away(p)) return;
            ProfileStore.ReadResult r = ProfileStore.read(p);
            if (r.state() != ProfileStore.State.VALID || r.profile().stage() != MissionStage.EXPLORE) return;
            PlayerProfile s = r.profile();
            if (s.finishExplore(p.getX(), p.getY(), p.getZ(), p.level().dimension().location().toString())) {
                ProfileStore.write(p, s);
                say(p, "Exploração concluída! Volte ao Mestre para treinar.");
            }
        }

        @SubscribeEvent
        public static void onMasterTalk(PlayerInteractEvent.EntityInteract event) {
            if (event.getHand() != InteractionHand.MAIN_HAND || !event.getTarget().getPersistentData().getBoolean(MASTER_TAG)) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getEntity() instanceof ServerPlayer p) masterTalk(p, event.getTarget());
        }

        @SubscribeEvent
        public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            MENTAL.cancel(event.getEntity().getUUID()); ORIGINS.remove(event.getEntity().getUUID());
            PHYSICAL.cancel(event.getEntity().getUUID()); RACE.remove(event.getEntity().getUUID());
            if (event.getEntity() instanceof ServerPlayer p) dismissMaster(p);
        }

        @SubscribeEvent
        public static void onClone(PlayerEvent.Clone event) {
            // Dados de Forge em PERSISTED_NBT_TAG são preservados na morte.
            CompoundTag original = event.getOriginal().getPersistentData();
            if (original.contains(Player.PERSISTED_NBT_TAG,Tag.TAG_COMPOUND)) {
                event.getEntity().getPersistentData().put(Player.PERSISTED_NBT_TAG,
                    original.getCompound(Player.PERSISTED_NBT_TAG).copy());
            }
            MENTAL.cancel(event.getOriginal().getUUID());
            ORIGINS.remove(event.getOriginal().getUUID());
        }

        /** Inimigo derrotado rende TP. Gerador de monstros e o Batedor da missão ficam de fora. */
        @SubscribeEvent
        public static void onEnemyDefeated(LivingDeathEvent event) {
            if (!(event.getEntity() instanceof Mob mob) || !(mob instanceof Enemy) || mob.level().isClientSide) return;
            if (mob.getPersistentData().contains(BOSS_OWNER) || Saga.isBoss(mob) || mob.getSpawnType() == MobSpawnType.SPAWNER) return;
            Entity source = event.getSource().getEntity();
            if (!((source instanceof ServerPlayer ? source : mob.getKillCredit()) instanceof ServerPlayer killer)) return;
            ProfileStore.ReadResult r = ProfileStore.read(killer);
            if (r.state() != ProfileStore.State.VALID) return;
            long base = REWARDS.award(killer.getUUID(), mob.getMaxHealth(), time(killer));
            if (base > 0 && r.profile().earnCombatTp(base) > 0) ProfileStore.write(killer, r.profile());
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            if (!(event.getEntity() instanceof Zombie zombie)) return;
            if (!zombie.getPersistentData().contains(BOSS_OWNER)) return;
            Entity source = event.getSource().getEntity();
            // Fogo, queda etc. contam para quem estava lutando com ele.
            if (!((source instanceof ServerPlayer ? source : zombie.getKillCredit()) instanceof ServerPlayer killer)) return;
            if (!killer.getUUID().toString().equals(zombie.getPersistentData().getString(BOSS_OWNER))) return;
            ProfileStore.ReadResult result = ProfileStore.read(killer);
            if (result.state()!=ProfileStore.State.VALID) return;
            if (result.profile().completeMission()) {
                ProfileStore.write(killer,result.profile());
                say(killer,"MISSÃO CONCLUÍDA: O Caminho do Guerreiro! +"+result.profile().race().scaleTp(GameRules.QUEST_REWARD_TP)+" TP. Recompensa única.");
            }
        }
    }

    public static void say(ServerPlayer player,String message) {
        player.sendSystemMessage(Component.literal("[DBU] " + message));
    }
    private static int help(ServerPlayer p) {
        say(p,"/dbu criar <saiyajin|hibrido|humano|namekuseijin>");
        say(p,"/dbu perfil | /dbu treinar | /dbu ki carregar | /dbu rajada | /dbu mestre (op). Teclas: V personagem, B missões, J técnicas, R técnica, botão do meio trocar técnica, Z defender, C esquivar, H voar, G carregar Ki, K e N subir e baixar o poder, Alt esquerdo travar a mira");
        say(p,"/dbu estrutura <mirante|alem> (op): constrói no céu, acima de você, e leva até lá");
        say(p,"/dbu mental iniciar, respirar, visualizar, defender, atacar, cancelar");
        say(p,"/dbu missao iniciar, explorar, seguir, status, batedor  (V personagem, B missões)");
        return 1;
    }
    private static int create(ServerPlayer p,String input) {
        ProfileStore.ReadResult loaded = ProfileStore.read(p);
        if (loaded.state()==ProfileStore.State.PROTECTED) {say(p,"Dados inválidos ou futuros detectados. Preservados; criação bloqueada.");return 0;}
        if (loaded.state()==ProfileStore.State.VALID) {say(p,"Personagem já criado: "+loaded.profile().race().display());return 0;}
        RaceId race=RaceId.parse(input).filter(RaceId::playable).orElse(null);
        if (race==null) {say(p,"Raça inválida. Use /dbu ajuda");return 0;}
        PlayerProfile profile=new PlayerProfile(race);
        ProfileStore.write(p,profile);
        DbuNet.sendAll(p);
        say(p,"Personagem criado: "+race.display()+". Aperte V para escolher sua classe e B para chamar o Mestre e começar a história.");
        return 1;
    }
    private static PlayerProfile requireProfile(ServerPlayer p) {
        ProfileStore.ReadResult r = ProfileStore.read(p);
        if (r.state()!=ProfileStore.State.VALID) {
            say(p,r.state()==ProfileStore.State.ABSENT?"Crie seu personagem: /dbu criar saiyajin":"Perfil inválido/futuro: escrita bloqueada, dados preservados.");
            return null;
        }
        return r.profile();
    }
    /** Só para operador: facilita testar técnicas e formas. */
    private static int giveTp(ServerPlayer p,int amount) {
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        s.grantStoryTp(amount);
        ProfileStore.write(p,s);
        say(p,"TP agora: "+s.tp());
        return 1;
    }
    /** O que a tela de treino mostra. */
    public static DbuNet.Training training(ServerPlayer p,PlayerProfile s) {
        long now=time(p);
        return new DbuNet.Training(PHYSICAL.isActive(p.getUUID())?PHYSICAL.progress(p.getUUID()):-1,MENTAL.step(p.getUUID()),(int)s.physicalWait(now),(int)s.mentalWait(now));
    }
    private static long time(ServerPlayer p) {return p.serverLevel().getGameTime();}
    /** Morto ou espectador não age nem avança a missão. */
    private static boolean away(ServerPlayer p) {return !p.isAlive()||p.isSpectator();}
    private static int profile(ServerPlayer p) {
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        say(p,"Raça: "+s.race().display()+" ["+s.race().id()+"] | TP: "+s.tp()+" | Ki: "+s.ki()+"/"+Fighting.attributes(p).maxKi()+" | Classe: "+Fighting.attributes(p).fighterClass().display()+" | Mente: "+s.mentalMastery()+" | Missão: "+s.stage());
        return 1;
    }
    private static int physical(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        return startPhysical(p,s)?1:0;
    }
    private static TrainingEffect effect(ServerPlayer p,PlayerProfile s,TrainingActivity a) {
        return CustomStore.read(p,s).training().effect(a);
    }
    /** Etapa 1 (confirm=false) pede; etapa 2 confirma. As duas repetem todas as verificações. */
    private static int race(ServerPlayer p,String input,boolean confirm) {
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        CompoundTag data=p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (data.contains(RACE_KEY)&&(!data.contains(RACE_KEY,Tag.TAG_LONG)||data.getLong(RACE_KEY)<0)) {say(p,"Dado de troca de raça inválido. A troca está bloqueada para não perder nada.");return 0;}
        RaceChangeRules.State state=RACE.getOrDefault(p.getUUID(),RaceChangeRules.State.restored(data.contains(RACE_KEY)?data.getLong(RACE_KEY):-1L));
        boolean busy=MENTAL.isActive(p.getUUID())||PHYSICAL.isActive(p.getUUID())||Fighting.busy(p)||s.stage()==MissionStage.FIGHT;
        RaceChangeRules.Context c=new RaceChangeRules.Context(s.race(),s.tp(),busy,time(p));
        RaceId target=RaceId.parse(input).filter(RaceId::playable).orElse(null);
        RaceChangeRules.Result r=confirm?RaceChangeRules.confirm(c,state,target):RaceChangeRules.request(c,state,target);
        RACE.put(p.getUUID(),r.state());
        if (r.approved()) {
            ProfileStore.write(p,s.withRace(r.newRace(),r.tpCost()));
            CompoundTag persisted=p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            persisted.putLong(RACE_KEY,r.state().lastChangeTick());
            DbuNet.sendAll(p);
        }
        say(p,r.message());
        return r.approved()||r.status()==RaceChangeRules.Status.AWAITING_CONFIRMATION?1:0;
    }
    private static boolean startPhysical(ServerPlayer p,PlayerProfile s) {
        if (!PHYSICAL.start(p.getUUID(),s,time(p),effect(p,s,TrainingActivity.PHYSICAL))) {
            say(p,PHYSICAL.isActive(p.getUUID())
                ?"Treino em andamento: "+PHYSICAL.progress(p.getUUID())+"/"+GameRules.PHYSICAL_EFFORT_NEEDED+"."
                :"Treinamento físico em recarga.");
            return false;
        }
        say(p,"Treino físico: pule ou golpeie "+GameRules.PHYSICAL_EFFORT_NEEDED+" vezes em 45 segundos.");
        DbuNet.sendState(p);
        return true;
    }
    private static void physicalEffort(ServerPlayer p) {
        if (away(p) || !PHYSICAL.isActive(p.getUUID())) return;
        ProfileStore.ReadResult r=ProfileStore.read(p);
        if (r.state()!=ProfileStore.State.VALID) {PHYSICAL.cancel(p.getUUID());return;}
        PlayerProfile s=r.profile();
        long before=s.tp();
        switch (PHYSICAL.effort(p.getUUID(),s,time(p),p.getRandom().nextInt(100))) {
            case PROGRESS -> DbuNet.sendState(p); // a barra do treino fica no HUD
            case COMPLETED -> {
                ProfileStore.write(p,s);
                say(p,"Treinamento físico concluído: +"+(s.tp()-before)+" TP."
                    +(s.stage()==MissionStage.TRAIN?" Volte ao Mestre e toque nele para seguir.":""));
            }
            case FAILED -> {
                ProfileStore.write(p,s);
                say(p,"Você passou do limite e o treino não rendeu. Descanse e tente de novo.");
            }
            case EXPIRED -> { say(p,"O tempo do treino acabou. Tente de novo."); DbuNet.sendState(p); }
            case NONE -> { }
        }
    }
    public static int charge(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        int max=Fighting.attributes(p).maxKi();
        if (s.ki()<max) Fighting.gather(p);
        if (!s.chargeKi(time(p),max)) {p.displayClientMessage(Component.literal(s.ki()>=max?"Ki cheio.":"Concentrando..."),true);return 0;}
        ProfileStore.write(p,s);
        DbuNet.broadcastAura(p);
        p.displayClientMessage(Component.literal("Ki "+s.ki()+"/"+max),true);
        return 1;
    }
    private static int mentalStart(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        MentalTrainingService.Outcome result=MENTAL.start(p.getUUID(),s,time(p),effect(p,s,TrainingActivity.MENTAL));
        if (result.success()) {
            ORIGINS.put(p.getUUID(),new ConcentrationOrigin(p.getX(),p.getY(),p.getZ(),p.level().dimension().location().toString()));
            ProfileStore.write(p,s);
        }
        say(p,result.message());
        return result.success()?1:0;
    }
    private static int mentalAct(ServerPlayer p,MentalTrainingService.Action action) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        MentalTrainingService.Outcome r=MENTAL.act(p.getUUID(),action,s,time(p),p.getRandom().nextInt(100));
        if (r.completed()) {ProfileStore.write(p,s); ORIGINS.remove(p.getUUID());}
        DbuNet.sendState(p);
        say(p,r.message());
        return r.success()?1:0;
    }
    private static int mentalCancel(ServerPlayer p) {
        ORIGINS.remove(p.getUUID());
        boolean ok=MENTAL.cancel(p.getUUID()); say(p,ok?"Treino mental cancelado.":"Nenhuma sessão mental ativa."); DbuNet.sendState(p);
        return ok?1:0;
    }
    private static int missionStart(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);
        if (s==null) return 0;
        if (!s.startMission(p.getX(),p.getY(),p.getZ(),p.level().dimension().location().toString())) {say(p,"Missão já iniciada ou concluída.");return 0;}
        ProfileStore.write(p,s);say(p,"O Caminho do Guerreiro: afaste-se 12 blocos da origem e use /dbu missao explorar.");return 1;
    }
    private static int missionExplore(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p); if(s==null)return 0;
        if (!s.finishExplore(p.getX(),p.getY(),p.getZ(),p.level().dimension().location().toString())) {say(p,"Vá para pelo menos 12 blocos da origem na mesma dimensão.");return 0;}
        ProfileStore.write(p,s);say(p,"Exploração concluída! Faça /dbu treinar e depois /dbu missao seguir (treino mental é opcional).");return 1;
    }
    private static int missionStatus(ServerPlayer p) {
        PlayerProfile s=requireProfile(p);if(s==null)return 0;
        say(p,"Missão: "+s.stage()+" | Treino físico: "+s.didPhysical()+" | Mental: "+(s.didMental()?"feito":s.mentalSkipped()?"adiado":"opcional")+" | Recompensa entregue: "+s.missionRewarded());return 1;
    }
    private static int missionSkip(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);if(s==null)return 0;
        if (!s.skipMentalRoute()) {say(p,"Disponível após explorar e fazer /dbu treinar. O treino mental é opcional e está adiado.");return 0;}
        ProfileStore.write(p,s);say(p,"Rota básica: use /dbu missao batedor e derrote o inimigo.");return 1;
    }
    private static UUID uuid(String s) { try { return UUID.fromString(s); } catch (IllegalArgumentException ex) { return null; } }
    private static void dismissMaster(ServerPlayer p) {
        UUID id = CALLED.remove(p.getUUID());
        if (id != null) for (ServerLevel level : p.server.getAllLevels()) { Entity old = level.getEntity(id); if (old != null) old.discard(); }
    }
    /** Botão da tela de Missões. Sem ele, num mundo sem trapaças, a história não teria como começar. */
    public static void callMaster(ServerPlayer p) {
        if (away(p)) return;
        PlayerProfile s = requireProfile(p);
        if (s == null) return;
        if (s.stage() == MissionStage.COMPLETED) {say(p,"Você já concluiu O Caminho do Guerreiro.");return;}
        UUID id = CALLED.get(p.getUUID());
        Entity now = id == null ? null : p.serverLevel().getEntity(id);
        if (now != null && !now.isRemoved() && now.distanceTo(p) <= 8) {say(p,"O Mestre já está ao seu lado. Clique nele com o botão direito.");return;}
        dismissMaster(p);
        Villager m = master(p);
        if (m == null) {say(p,"Falha ao criar o Mestre.");return;}
        m.getPersistentData().putString(CALLED_BY, p.getUUID().toString());
        Vec3 at = Saga.beside(p, m, 0);
        float yaw = (float) Math.toDegrees(Math.atan2(at.x - p.getX(), p.getZ() - at.z));
        m.moveTo(at.x, at.y, at.z, yaw, 0.0f);
        m.setYBodyRot(yaw); m.setYHeadRot(yaw);
        CALLED.put(p.getUUID(), m.getUUID()); // antes de entrar no mundo: onJoin confere este registro
        if (!p.serverLevel().addFreshEntity(m)) {CALLED.remove(p.getUUID());say(p,"Falha ao gerar o Mestre.");return;}
        say(p,"O Mestre chegou. Clique nele com o botão direito para falar.");
    }
    private static int spawnMaster(ServerPlayer p) {
        Villager m = master(p);
        if (m == null) {say(p,"Falha ao criar o Mestre.");return 0;}
        // Nasce a leste do jogador, olhando para ele; sem IA, o corpo não gira sozinho.
        m.moveTo(p.getX() + 2.0, p.getY(), p.getZ(), 90.0f, 0.0f);
        m.setYBodyRot(90.0f); m.setYHeadRot(90.0f);
        if (!p.serverLevel().addFreshEntity(m)) {say(p,"Falha ao gerar o Mestre.");return 0;}
        say(p,"Mestre criado. Clique com o botão direito nele para falar.");
        return 1;
    }
    private static Villager master(ServerPlayer p) {
        Villager m = EntityType.VILLAGER.create(p.serverLevel());
        if (m == null) return null;
        m.setCustomName(Component.literal("Mestre do Vale"));
        m.setCustomNameVisible(true);
        m.setNoAi(true);
        m.setSilent(true);
        m.setInvulnerable(true);
        m.setPersistenceRequired();
        m.getPersistentData().putBoolean(MASTER_TAG, true);
        return m;
    }
    private static void masterTalk(ServerPlayer p, Entity master) {
        if (away(p)) return;
        ProfileStore.ReadResult r = ProfileStore.read(p);
        if (r.state() == ProfileStore.State.ABSENT) {say(p,"Mestre: Primeiro escolha sua raça. Aperte V.");return;}
        if (r.state() != ProfileStore.State.VALID) {say(p,"Perfil protegido: dados preservados. Nada foi alterado.");return;}
        PlayerProfile s = r.profile();
        String dim = p.level().dimension().location().toString();
        switch (s.stage()) {
            case NOT_STARTED -> {
                s.startMission(master.getX(), master.getY(), master.getZ(), dim);
                ProfileStore.write(p, s);
                say(p,"Mestre: Afaste-se 12 blocos e observe o mundo. Eu espero aqui.");
            }
            case EXPLORE -> say(p,"Mestre: Você ainda não se afastou 12 blocos de mim. Explore mais.");
            case TRAIN -> {
                if (s.didPhysical()) {
                    if (s.skipMentalRoute()) {
                        ProfileStore.write(p, s);
                        say(p,"Mestre: Você provou seu esforço. Toque em mim de novo para enfrentar o Batedor.");
                    }
                } else {
                    startPhysical(p, s);
                }
            }
            case FIGHT -> {
                missionBoss(p);
            }
            case COMPLETED -> Saga.master(p);
        }
    }
    private static int blast(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s = requireProfile(p);
        if (s == null) return 0;
        if (Fighting.handsBusy(p)) {say(p,"Agora não: suas mãos estão ocupadas.");return 0;}
        if (s.ki() < GameRules.BLAST_KI) {say(p,"Ki insuficiente (20). Use /dbu ki carregar.");return 0;}
        long now = time(p);
        if (now < BLAST_READY.getOrDefault(p.getUUID(), 0L)) return 0;
        LivingEntity target = null;
        double best = 0.9;
        Vec3 look = p.getLookAngle();
        // TX231: mesmas salvaguardas do combate: espectador e jogador protegido por PvP nao viram alvo.
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8.0),
                x -> x != p && x.isAlive() && !x.isInvulnerable() && !x.isSpectator()
                        && !(x instanceof Player other && !p.canHarmPlayer(other))
                        && p.hasLineOfSight(x))) {
            Vec3 d = e.getEyePosition().subtract(p.getEyePosition());
            double dot = d.normalize().dot(look);
            if (d.length() <= 8.0 && dot > best) {best = dot; target = e;}
        }
        if (target == null) {say(p,"Nenhum alvo à frente (até 8 blocos).");return 0;}
        // TX231: a recarga só começa quando o dano entra; hurt recusado não pode travar o jogador.
        if (!target.hurt(p.damageSources().playerAttack(p), 4.0f)) return 0;
        BLAST_READY.put(p.getUUID(), now + GameRules.BLAST_COOLDOWN_TICKS);
        // hurt() pode concluir a missão e gravar o perfil: relê antes de cobrar o Ki.
        s = requireProfile(p);
        if (s == null || !s.consumeKi(GameRules.BLAST_KI)) return 0;
        ProfileStore.write(p, s);
        DbuNet.broadcastAura(p);
        say(p,"Rajada de Ki! Ki restante: " + s.ki());
        return 1;
    }
    private static int missionBoss(ServerPlayer p) {
        if (away(p)) return 0;
        PlayerProfile s=requireProfile(p);if(s==null)return 0;
        if (s.stage()!=MissionStage.FIGHT) {say(p,"Conclua exploração e treinamentos antes de enfrentar o batedor.");return 0;}
        if (p.serverLevel().getDifficulty()==Difficulty.PEACEFUL) {say(p,"O Batedor não aparece no modo Pacífico. Mude a dificuldade.");return 0;}
        UUID activeId=ACTIVE_BOSS.get(p.getUUID());
        Entity active=activeId==null?null:p.serverLevel().getEntity(activeId);
        Long last=BOSS_COOLDOWN.get(p.getUUID());
        if ((active!=null&&active.isAlive())||(last!=null&&time(p)-last<600)) {say(p,"O Batedor já foi chamado. Derrote-o ou aguarde 30 segundos.");return 0;}
        Zombie boss=EntityType.ZOMBIE.create(p.serverLevel());
        if (boss==null) {say(p,"Falha ao criar inimigo.");return 0;}
        boss.setCustomName(Component.literal("Batedor do Vale"));
        boss.setCustomNameVisible(true);
        boss.getPersistentData().putString(BOSS_OWNER,p.getUUID().toString());
        boss.setPersistenceRequired();
        boss.setSilent(true); // é gente: o som de golpe vem de Saga.onHurt
        ItemStack helmet=new ItemStack(Items.IRON_HELMET);
        helmet.getOrCreateTag().putBoolean("Unbreakable",true); // protege do sol sem gastar
        boss.setItemSlot(EquipmentSlot.HEAD,helmet);
        boss.setDropChance(EquipmentSlot.HEAD,0.0f);
        // Em lugar livre e com chão: dentro da parede ele sufocava e a missão não contava.
        Vec3 at=Saga.beside(p,boss,0);
        boss.moveTo(at.x,at.y,at.z,p.getYRot()+180,0.0f);
        // O anterior pode estar carregado em outra dimensão.
        if (activeId!=null) for (ServerLevel level : p.server.getAllLevels()) { Entity old=level.getEntity(activeId); if (old!=null) old.discard(); }
        ACTIVE_BOSS.put(p.getUUID(),boss.getUUID()); // antes de entrar no mundo: onJoin confere este registro
        if (!p.serverLevel().addFreshEntity(boss)) {ACTIVE_BOSS.remove(p.getUUID());say(p,"Falha ao gerar inimigo.");return 0;}
        BOSS_COOLDOWN.put(p.getUUID(),time(p));
        say(p,"Batedor apareceu perto de você. Derrote-o para concluir a missão (apenas dono recebe TP).");
        return 1;
    }
}
