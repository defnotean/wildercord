package dev.wildercord.aura.world;

import dev.wildercord.aura.BreathingMethods;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Screen test of all travelling coats followed by live AI-driven attacks.
 * The first two targets are golems. The last duel uses the local player. */
public final class RoadFighterTest extends BuildingGallery {
    @Override protected int fieldOfView(){return 43;}
    @Override protected int delay(boolean initial){return initial?43:9;}

    private PathfinderMob fighter;
    private IronGolem dummy;
    private RoadCombat road;
    private long previous;
    private boolean touched;
    private float hp;
    private int seen;

    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void put(PathfinderMob mob,double x,double z,float yaw){
        var foot=pos(x,0,z);
        mob.snapTo(foot.x,foot.y,foot.z,yaw,0);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        check(level.addFreshEntity(mob),"spawn "+mob);
    }

    private void teacher(int id,boolean drawn){
        var d=AuraWorld.DUELIST.create(level,EntitySpawnReason.EVENT);
        d.setMethod(BreathingMethods.byId(MastersRules.schoolId(id)).orElseThrow());
        d.holdPose(drawn?AuraFighter.DRAWN:0);
        put(d,0,-2,19);
        fighter=d;
        road=d.crossing();
    }

    private void gallery(){
        for(int i=0;i<16;i++){
            int id=i;
            server(()->teacher(id,true));
            var pose=new RoadForm.Figure(RoadForm.Kind.TEACHER,id).waiting();
            boolean high=pose.incline()>36;
            view("coat_"+MastersRules.schoolId(id),.34,high?2.36:1.63,high?3.97:2.26,0,high?2.12:1.36,-2);
            if(i==0){
                server(()->((Duelist)fighter).holdPose(0));
                view("travelling",3.21,1.71,.12,0,1.1,-2);
                server(()->((Duelist)fighter).holdPose(AuraFighter.SIT));
                view("rest",-1.82,1.16,.56,0,.83,-2);
            }
            server(()->fighter.discard());
        }
    }

    private void enemy(boolean hook){
        if(hook){
            var hunter=MonsterContent.MAGE_HUNTER.create(level,EntitySpawnReason.EVENT);
            hunter.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_AXE));
            fighter=hunter;
            road=hunter.crossing();
        }else{
            var knight=AuraWorld.FALLEN_KNIGHT.create(level,EntitySpawnReason.EVENT);
            knight.setRank(3);
            knight.setMethod(BreathingMethods.GALE);
            knight.holdPose(AuraFighter.DRAWN);
            fighter=knight;
            road=knight.crossing();
        }
        put(fighter,-1.39,-1.92,-90);
        dummy=EntityTypes.IRON_GOLEM.create(level,EntitySpawnReason.EVENT);
        put(dummy,1.24,-1.92,90);
        hp=dummy.getHealth();
    }

    private void recordEnemy(String name,boolean hook,boolean dodge){
        server(()->enemy(hook));
        if(!dodge)view(name,1.99,1.52,1.04,-1.3,1.27,-1.92);
        view(name+"_ready",-1.19,1.92,4.55,0,1.67,-1.93);
        freeze(true);
        try{
            server(()->{
                fighter.setNoAi(false);
                fighter.setTarget(dummy);
                if(!hook)((FallenKnight)fighter).nextSlashAt=Long.MAX_VALUE;
            });
            boolean started=false;
            seen=0;
            touched=false;
            for(int i=0;i<130;i++){
                long tick=next();
                int t=world.getServer().computeOnServer(s->road.busy()?(int)(tick-road.start()):-1);
                if(t<0){if(started)break;continue;}
                started=true;
                int n=seen++;
                server(()->{
                    var form=road.current();
                    if(n==0){
                        check(t==0,"missing beginning "+t);
                        System.out.println("ROAD OPEN "+name+" "+form.cut+" "+form.launch+" "+form.contact+" "+form.finish);
                    }
                    if(dodge && t==form.launch-2){
                        var p=dummy.position();
                        dummy.snapTo(p.x,p.y,p.z+4,90,0);
                    }
                    if(dummy.getHealth()<hp){
                        check(!dodge && !touched && form.dangerous(t) && road.struck(),"invalid hit "+name+" "+t);
                        System.out.println("ROAD HIT "+name+" "+t+" "+(hp-dummy.getHealth()));
                        touched=true;
                        hp=dummy.getHealth();
                    }
                    if(t==form.length && dodge)check(!road.struck(),"dodge reached by steel");
                });
                if(!dodge)photo(name,tick,t);
                if(world.getServer().computeOnServer(s->t==road.current().length))break;
            }
            check(started && seen>15 && touched!=dodge,"no actual exchange "+name+" frames "+seen+" struck "+touched);
            System.out.println("ROAD DONE "+name+" "+seen+" "+touched);
            server(()->{
                fighter.discard();
                dummy.discard();
            });
        }finally{freeze(false);}
        client.waitTicks(4);
    }

    private void live(){
        server(()->{
            teacher(0,false);
            var d=(Duelist)fighter;
            d.setNoAi(false);
            var p=player();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            var feet=pos(0,0,.65);
            p.teleportTo(level,feet.x,feet.y,feet.z,Set.<Relative>of(),180,7,false);
            hp=p.getHealth();
            DuelistDuels.use(p,d);
            DuelistDuels.use(p,d);
            check(d.inDuel(),"challenge rejected");
        });
        client.waitTicks(24);
        server(()->check(!road.busy() && player().getHealth()==hp,"countdown hit"));
        freeze(true);
        try{
            touched=false;
            seen=0;
            for(int i=0;i<164;i++){
                long tick=next();
                int t=world.getServer().computeOnServer(s->road.busy()?(int)(tick-road.start()):-1);
                if(t<0){if(seen>0)break;continue;}
                seen++;
                server(()->{
                    check(DuelistDuels.fighting((Duelist)fighter),"uninvited attack");
                    if(player().getHealth()<hp){
                        check(!touched && road.struck() && road.current().dangerous(t),"early or repeated damage");
                        System.out.println("ROAD PLAYER "+road.current().cut+" "+t+" "+(hp-player().getHealth()));
                        hp=player().getHealth();
                        touched=true;
                    }
                });
                photo("player",tick,t);
                if(world.getServer().computeOnServer(s->t==road.current().length))break;
            }
            check(seen>=15 && touched,"no duel damage "+seen);
            server(()->{
                var p=player();
                var d=(Duelist)fighter;
                d.hurtServer(level,p.damageSources().playerAttack(p),500);
                check(d.isAlive() && !road.busy(),"did not yield");
            });
        }finally{freeze(false);}
        client.waitTicks(15);
        server(()->check(((Duelist)fighter).state(AuraFighter.YIELD) && !((Duelist)fighter).state(AuraFighter.BOW),"kneel"));
        client.takeScreenshot(TestScreenshotOptions.of("road_yield").disableCounterPrefix());
        client.waitTicks(22);
        server(()->check(!((Duelist)fighter).state(AuraFighter.YIELD) && ((Duelist)fighter).state(AuraFighter.BOW),"bow"));
        client.takeScreenshot(TestScreenshotOptions.of("road_bow").disableCounterPrefix());
        client.waitTicks(66);
        server(()->check(!DuelistDuels.inDuel(player()) && player().isAlive(),"duel failed to resolve"));
    }

    private void freeze(boolean frozen){
        server(()->level.getServer().tickRateManager().setFrozen(frozen));
        client.waitTicks(4);
    }

    private void photo(String name,long tick,int t){
        server(()->player().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of())));
        client.waitFor(mc->mc.level.getGameTime()==tick,15);
        client.takeScreenshot(TestScreenshotOptions.of("road_"+name+"_"+String.format(Locale.ROOT,"%03d",t)).disableCounterPrefix());
    }

    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }

    @Override protected void record(){
        square("road",17);
        gallery();
        recordEnemy("crown",false,false);
        recordEnemy("sidestep",false,true);
        recordEnemy("hook",true,false);
        recordEnemy("escape",true,true);
        live();
    }
}
