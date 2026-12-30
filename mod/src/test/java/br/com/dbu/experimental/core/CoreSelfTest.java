package br.com.dbu.experimental.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;

public final class CoreSelfTest {
    private static int checks;
    private static void expect(boolean value,String message) {
        checks++;
        if(!value) throw new AssertionError("FAIL ["+checks+"]: "+message);
    }
    /** Construções do céu: cabem no mundo, são sempre iguais e dá para andar da chegada até dentro do salão. */
    private static void skyBuilds() {
        expect(br.com.dbu.experimental.core.world.SkyBuild.find("nada")==null,"unknown structure rejected");
        for (String id : new String[]{"mirante","alem"}) {
            var plan=br.com.dbu.experimental.core.world.SkyBuild.find(id);
            var b=plan.blocks();
            expect(b.size()>5000 && b.size()<60000,"structure size "+id+" "+b.size());
            expect(b.equals(br.com.dbu.experimental.core.world.SkyBuild.find(id).blocks()),"structure is deterministic "+id);
            expect(b.keySet().stream().allMatch(q -> Math.abs(q.x())<=60 && Math.abs(q.z())<=80 && q.y()>=-20 && q.y()<=40),"structure bounds "+id);
            var at=plan.arrival();
            var queue=new java.util.ArrayDeque<br.com.dbu.experimental.core.world.SkyBuild.Spot>();
            var seen=new java.util.HashSet<br.com.dbu.experimental.core.world.SkyBuild.Spot>();
            expect(stands(b,at.x(),at.y(),at.z()),"arrival stands on the floor "+id);
            queue.add(at); seen.add(at);
            while (!queue.isEmpty()) {
                var q=queue.poll();
                for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                    var n=new br.com.dbu.experimental.core.world.SkyBuild.Spot(q.x()+d[0],q.y(),q.z()+d[1]);
                    if (stands(b,n.x(),n.y(),n.z()) && seen.add(n)) queue.add(n);
                }
            }
            int hall=id.equals("mirante")?-13:-18;
            expect(seen.contains(new br.com.dbu.experimental.core.world.SkyBuild.Spot(0,1,hall)),"main hall reachable on foot "+id);
        }
    }
    private static boolean stands(java.util.Map<br.com.dbu.experimental.core.world.SkyBuild.Spot,Character> b,int x,int y,int z) {
        return b.containsKey(new br.com.dbu.experimental.core.world.SkyBuild.Spot(x,y-1,z)) && !b.containsKey(new br.com.dbu.experimental.core.world.SkyBuild.Spot(x,y,z)) && !b.containsKey(new br.com.dbu.experimental.core.world.SkyBuild.Spot(x,y+1,z));
    }

    public static void main(String[] args) throws Exception {
        skyBuilds();
        expect(RaceId.PLAYABLE.equals(java.util.List.of(RaceId.SAIYAJIN,RaceId.HIBRIDO,RaceId.HUMANO,RaceId.NAMEKUSEIJIN)) && RaceId.values().length==7,"4 playable races, retired ones still load");
        expect(RaceId.parse("ARCOSIANO").orElseThrow()==RaceId.CLA_FREEZA,"race label alias");
        expect(RaceId.CLA_FREEZA.id().equals("cla_freeza"),"stable technical ID");
        expect(RaceId.parse("arcosiano7").isEmpty(),"unknown race rejected");
        expect(RaceId.parse(null).isEmpty(),"null rejected");
        expect(RaceId.parse("saIyAjIn").orElseThrow()==RaceId.SAIYAJIN,"case-insensitive input");

        PlayerProfile p=new PlayerProfile(RaceId.SAIYAJIN);
        expect(!p.finishExplore(15,0,0,"demo:world"),"explore requires mission");
        expect(p.startMission(0,0,0,"demo:world"),"start mission");
        expect(!p.startMission(0,0,0,"demo:world"),"mission idempotent start");
        expect(!p.finishExplore(11.9,0,0,"demo:world"),"explore distance threshold");
        expect(!p.finishExplore(15,0,0,"wrong:dimension"),"explore dimension check");
        expect(p.finishExplore(12,0,0,"demo:world"),"explore completes");
        expect(p.stage()==MissionStage.TRAIN,"training stage");
        expect(p.physicalTraining(0),"physical reward first");
        expect(!p.physicalTraining(0),"physical cooldown same tick");
        expect(p.tp()==24,"physical TP once");
        expect(p.stage()==MissionStage.TRAIN,"need mental training as well");
        MentalTrainingService svc=new MentalTrainingService();
        UUID user=UUID.randomUUID(), other=UUID.randomUUID();
        expect(svc.start(user,p,0).success(),"mental start");
        expect(p.ki()==90,"mental Ki cost");
        expect(!svc.start(user,p,0).success(),"mental can't restart");
        expect(!svc.act(user,MentalTrainingService.Action.ATACAR,p,12).success(),"wrong move rejected");
        expect(!svc.act(user,MentalTrainingService.Action.RESPIRAR,p,11).success(),"step cannot spam");
        expect(svc.act(user,MentalTrainingService.Action.RESPIRAR,p,12).success(),"breathing step");
        expect(svc.act(user,MentalTrainingService.Action.VISUALIZAR,p,24).success(),"visualizing step");
        expect(svc.act(user,MentalTrainingService.Action.DEFENDER,p,36).success(),"defense step");
        expect(svc.act(user,MentalTrainingService.Action.ATACAR,p,48).completed(),"mental complete");
        expect(p.tp()==84 && p.mentalMastery()==1,"mental reward once");
        expect(p.stage()==MissionStage.FIGHT,"fight unlock");
        expect(!svc.act(user,MentalTrainingService.Action.ATACAR,p,60).success(),"no duplicate mental TP");
        expect(!svc.start(user,p,49).success(),"mental cooldown after completion");
        expect(p.completeMission(),"fight reward success");
        expect(p.stage()==MissionStage.COMPLETED,"mission complete");
        expect(p.tp()==264,"mission TP exactly once");
        expect(!p.completeMission(),"mission reward idempotence");
        expect(p.tp()==264,"TP unchanged after duplicate claim");
        expect(!svc.isActive(other),"players isolated");
        expect(p.chargeKi(0),"Ki recharge");
        expect(p.ki()==100,"Ki cap");
        expect(!p.chargeKi(1),"Ki charge cooldown or full");

        Path dir=Files.createTempDirectory("dbu-lab-test-");
        Path save=dir.resolve("profile.properties");
        PropertyProfileStore.save(save,p);
        PlayerProfile loaded=PropertyProfileStore.load(save);
        expect(loaded.race()==RaceId.SAIYAJIN,"save race roundtrip");
        expect(loaded.tp()==264 && loaded.ki()==100,"save stats roundtrip");
        expect(loaded.stage()==MissionStage.COMPLETED && loaded.missionRewarded(),"save mission roundtrip");
        expect(!loaded.completeMission(),"no duplicate after reload");
        Properties bad = new Properties();
        try (var in=Files.newInputStream(save)) {bad.load(in);}
        bad.setProperty("version","99");
        try (var out=Files.newOutputStream(save)) {bad.store(out,"future save");}
        byte[] before=Files.readAllBytes(save);
        boolean protectedFuture=false;
        try {PropertyProfileStore.load(save);} catch(java.io.IOException ex){protectedFuture=true;}
        expect(protectedFuture,"future version is not loaded as v1");
        expect(java.util.Arrays.equals(before,Files.readAllBytes(save)),"future data not overwritten");

        PlayerProfile q=new PlayerProfile(RaceId.HUMANO);
        UUID person=UUID.randomUUID();
        expect(svc.start(person,q,1000).success(),"second player mental start");
        expect(svc.cancel(person),"interrupt mental");
        expect(!svc.act(person,MentalTrainingService.Action.RESPIRAR,q,1012).success(),"canceled no reward");
        expect(q.tp()==0,"interrupted exercise no TP");
        expect(q.mentalMastery()==0,"interrupted no mastery");
        expect(RaceId.CLA_FREEZA.tpPercent()>RaceId.SAIYAJIN.tpPercent(),"arcosiano earns more TP than saiyajin");
        PlayerProfile arc=new PlayerProfile(RaceId.CLA_FREEZA);
        PhysicalTrainingService gym=new PhysicalTrainingService();
        UUID a=UUID.randomUUID();
        expect(gym.effort(a,arc,0)==PhysicalTrainingService.Result.NONE,"effort without session");
        expect(gym.start(a,arc,0),"physical session start");
        expect(!gym.start(a,arc,1),"physical session not restarted");
        expect(gym.effort(a,arc,1)==PhysicalTrainingService.Result.NONE,"effort spam ignored");
        for(int i=1;i<12;i++) expect(gym.effort(a,arc,i*5L)==PhysicalTrainingService.Result.PROGRESS,"effort "+i);
        expect(arc.tp()==0,"no TP before the end");
        expect(gym.effort(a,arc,60)==PhysicalTrainingService.Result.COMPLETED,"physical session completes");
        expect(arc.tp()==30,"arcosiano physical TP 150%");
        expect(!gym.start(a,arc,61),"physical cooldown blocks session");
        expect(gym.start(a,arc,400),"physical session after cooldown");
        expect(gym.effort(a,arc,400+901)==PhysicalTrainingService.Result.EXPIRED,"physical session expires");
        expect(arc.tp()==30,"expired session pays nothing");
        PlayerProfile hard=new PlayerProfile(RaceId.HUMANO);
        var extreme=new br.com.dbu.experimental.core.custom.TrainingConfig(br.com.dbu.experimental.core.custom.TrainingFocus.BALANCED,br.com.dbu.experimental.core.custom.TrainingIntensity.EXTREME);
        var fx=extreme.effect(br.com.dbu.experimental.core.custom.TrainingActivity.PHYSICAL);
        expect(gym.start(a,hard,1000,fx),"extreme session");
        for(int i=1;i<12;i++) gym.effort(a,hard,1000+i*5L,99);
        expect(gym.effort(a,hard,1060,99)==PhysicalTrainingService.Result.COMPLETED && hard.tp()==34,"extreme pays 170%");
        expect(!hard.physicalTrainingReady(1060+449) && hard.physicalTrainingReady(1060+450),"extreme waits 150%");
        expect(gym.start(a,hard,2000,fx),"second extreme session");
        for(int i=1;i<12;i++) gym.effort(a,hard,2000+i*5L,0);
        expect(gym.effort(a,hard,2060,0)==PhysicalTrainingService.Result.FAILED && hard.tp()==34 && !hard.physicalTrainingReady(2100),"failure pays wait, no TP");
        PlayerProfile other2=hard.withRace(RaceId.MAJIN,30);
        expect(other2.race()==RaceId.MAJIN && other2.tp()==4 && other2.lastPhysicalRewardTick()==hard.lastPhysicalRewardTick(),"race change keeps the rest");
        System.out.println("PASS: "+checks+" verificações do núcleo Java 17 (simulação sem Forge)");
    }
}
