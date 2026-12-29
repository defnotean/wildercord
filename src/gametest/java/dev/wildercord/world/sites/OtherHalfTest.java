package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WatchLights.*;

/** Move the camera between production clips. The residential wing
 * keeps its own people on both floors. The boat is an ordinary oak
 * boat and only the test supplies the held navigation instruments.
 */
public final class OtherHalfTest extends CrewWalkTest {
    private static final BlockPos BASE=new BlockPos(0,169,0);
    private static final AABB ROOM=new AABB(-168,184,-179,-95,200,-114);
    private final Map<Integer,UUID> ids=new HashMap<>();
    private final Map<Integer,Vec3> start=new HashMap<>();
    private final Set<Integer> seenMoving=new HashSet<>();
    private void motion(){
        for(var a:ids.keySet())if(start.get(a).distanceToSqr(resident(a).position())>.64)seenMoving.add(a);
    }
    private int initial;
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 64;}

    private OathholdCitizen resident(int i){
        var a=level.getEntity(ids.get(i));
        if(!(a instanceof OathholdCitizen who))throw new AssertionError("absent "+i);
        return who;
    }
    private void find(){
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,ROOM,c->c.rail()!=null)){
            int i=a.rail().id();
            check(ids.put(i,a.getUUID())==null,"duplicate "+i);
            var place=a.rail().post();
            check(a.workplace().equals(BASE.offset(place.lx(),place.ly(),place.lz())),"home "+i+" "+a.workplace());
            check(a.getName().getString().equals(a.rail().name()),"wrong name "+i);
            start.put(i,a.position());
        }
        check(ids.size()==18,"lodgers "+ids.keySet());
        initial=user().totalExperience;
    }
    private void sleep(int tick){
        time(tick);
        client.waitTicks(114);
        server(()->{
            motion();
            int sleep=0;
            for(var f:RailWatch.ALL){
                var a=resident(f.id());
                check(a.isAlive() && a.getHealth()==a.getMaxHealth(),"injury "+a.getName());
                boolean expected=f.asleep(level.getOverworldClockTime());
                if(expected!=a.isSleeping()){
                    var pillow=f.pillow(a.workplace());
                    System.out.println("RAIL "+pillow+" "+level.getBlockState(pillow)+" foot "+level.getBlockState(pillow.south()));
                    throw new AssertionError(f.name()+" at "+a.position()+" sleeping "+a.isSleeping()+" wanted "+expected+" at "+tick);
                }
                if(!expected)continue;
                var bed=f.pillow(a.workplace());
                check(bed.equals(a.getSleepingPos().orElse(null)) && level.getBlockState(bed).getValue(BedBlock.OCCUPIED),
                    "missing sleeper "+f.name());
                sleep++;
            }
            check(sleep==6,"awake "+sleep);
            System.out.println("RAIL occupied six distinct pillows at "+tick);
        });
    }

    private void borrow(){
        time(14400);
        server(()->{
            var watch=resident(1);
            var bed=watch.rail().pillow(watch.workplace());
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,bed.getX()+1.5,bed.getY(),bed.getZ()+.5,Set.of(),90,34,false);
            p.setDeltaMovement(Vec3.ZERO);
            check(p.startSleeping(bed),"guest could not borrow Fia's bed");
            level.updateSleepingPlayerList();
        });
        client.waitFor(mc->mc.player.isSleeping(),61);
        client.waitTicks(34);
        server(()->{
            check(!resident(1).isSleeping() && user().isSleeping(),"sleeping guest displaced");
            user().stopSleepInBed(true,true);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void talk(int id){
        var a=RailWatch.get(id);
        meet(a.name(),"rail_hello_"+id,c->c.rail()==a);
        pick(0);picture("rail_story_"+id);
        pick(1);picture("rail_partner_"+id);
        leave();
        server(()->check(met(WatchLights.record(user()),id) && FolkTalk.book(user()).find("rail/"+id)==2,"missed "+a.name()));
    }
    private void lodge(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        time(11720);
        street("rail",-176,-192,-81,-97);
        view("entrance",-131.79,18.77,-112,-132,23,-142);
        loaded(-136,22,-170);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,180);
        view("table",-132,19.12,-122,-127,18.51,-141);
        view("short_settings",-137,18.62,-127,-141,18.1,-136);
        view("arches",-132,22,-144,-132,23.01,-172);
        view("bunks",-132.61,18.65,-159.57,-147,20,-171);
        server(this::find);
        view("orange",-138,19.42,-161.56,-136,19.61,-170);
        view("rail",-109,19.17,-160,-109,19.18,-170);
        view("notches",-113,18.61,-166.61,-112,18.74,-170);
        view("above",-138,28.52,-164,-156,27.46,-169.86);
        view("shift",-153,18.94,-163,-144,18.74,-168);
        view("sightline",-165.4,19.74,-168.1,-136,19.32,-168);
        server(this::motion);
        borrow();
        sleep(17381);
        view("night",-133,19.01,-163.56,-149,19.44,-170);
        view("pillow",-158.76,18.38,-170.45,-160,17.48,-172.276);
        view("pillow_above",-134.82,27.36,-170.43,-136,26.57,-172.32);
        view("nightwatch",-137,27.81,-163,-150,27.7,-169.56);
        sleep(5280);
        view("daywatch",-145,19.31,-163,-152,19.44,-171);
        view("day_pillow",-153.21,18.41,-170.53,-152,17.58,-172.71);
        time(11890);
        client.waitTicks(67);
        server(this::motion);
        // Two people at the same bunk number remember the rescue differently.
        talk(4);talk(10);talk(1);talk(8);talk(3);talk(11);talk(6);
        server(()->{
            motion();
            for(int id=1;id<=18;id++){
                check(seenMoving.contains(id),"never moved "+id);
                var mob=resident(id);
                check(!mob.isSleeping() && mob.getHealth()==mob.getMaxHealth(),"changeover "+id);
            }
            check(lit(WatchLights.record(user()))==0,"early credit");
            System.out.println("RAIL guest kept a bunk, sleepers exchanged watches, seven answers");
        });
    }

    private void readLog(int i){
        var desk=logAt(BASE,i);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            int side=desk.getX()<0?-1:1;
            p.teleportTo(level,desk.getX()+.5+1.16*side,desk.getY()+.12,desk.getZ()+.5,Set.of(),90*side,38,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var hit=new BlockHitResult(Vec3.atCenterOf(desk),Direction.UP,desk,false);
            var callback=UseBlockCallback.EVENT.invoker();
            check(callback.interact(p,level,InteractionHand.MAIN_HAND,hit)==InteractionResult.PASS,"lecture intercepted "+i);
            check(read(WatchLights.record(p),i),"unread "+i+" "+desk+" "+level.getBlockState(desk));
            callback.interact(p,level,InteractionHand.MAIN_HAND,hit);
            check(p.totalExperience==initial+45*(i+1)+(i==5?210:0),"payment at "+i+" got "+p.totalExperience);
            if(i==3)level.getBlockState(desk).useWithoutItem(level,p,hit);
        });
        if(i==3){
            client.waitFor(mc->mc.gui.screen()!=null,55);
            picture("rail_log");
            client.getInput().pressKey(InputConstants.KEY_ESCAPE);
            client.waitTicks(2);
            client.getInput().releaseKey(InputConstants.KEY_ESCAPE);
            client.waitFor(mc->mc.gui.screen()==null,50);
        }
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    private void canal(){
        place("lights",-48,-16,47,159,c->{
            c.fill(-9,-4,-9,9,-4,149,OathholdCanvas.STONE_BRICKS);
            c.fill(-9,-3,-9,9,-1,149,OathholdCanvas.WATER);
            c.clear(-9,0,-9,9,9,149);
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(13591);
        view("sails",.25,6.94,-4,1,3.8,40);
        for(int i=0;i<6;i++){
            var desk=logAt(BASE,i);
            int x=desk.getX(),z=desk.getZ();
            view("boat_"+i,1,3.5,z-8,x,2,z);
            loaded(x,1,z);
            readLog(i);
        }
        server(()->check(lit(WatchLights.record(user()))==63,"six matched logs"));
        view("surface",0,2.86,50,0,1.49,28);
        server(()->{
            var p=user();
            var boat=EntityTypes.OAK_BOAT.create(level,EntitySpawnReason.COMMAND);
            check(boat!=null,"oak boat");
            boat.snapTo(new Vec3(.5,169,48.5),180,0);
            level.addFreshEntity(boat);
            p.teleportTo(level,.5,170,48.5,Set.of(),180,13,false);
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CLOCK));
            check(p.startRiding(boat,true,true),"take the oars");
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof AbstractBoat && wake(mc.player)==63 && BASE.equals(lead(mc.player)),142);
        client.runOnClient(mc->{
            mc.player.setYRot(180);
            mc.player.setXRot(8);
        });
        client.waitTicks(13);
        picture("watch_finch");
        var saved=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->{
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.player.setXRot(34);
            });
            client.waitTicks(9);
            picture("watch_six");
            client.getInput().holdKeyFor(o->o.keyUp,27);
            picture("watch_wake");
            server(()->user().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY));
            client.waitFor(mc->lead(mc.player)==null && wake(mc.player)==63,57);
            client.runOnClient(mc->{
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.player.setXRot(-27);
            });
            client.waitTicks(6);
            picture("watch_under");
            var here=BASE.offset(23,0,11);
            server(()->{
                var p=user();
                check(p.getVehicle()!=null && p.getZ()<47.8,"did not row "+p.position());
                p.setLastDeathLocation(Optional.of(GlobalPos.of(level.dimension(),here)));
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.RECOVERY_COMPASS));
            });
            client.waitFor(mc->here.equals(lead(mc.player)),53);
            client.waitTicks(39);
            var arrived=client.computeOnClient(mc->mc.player.getVehicle().blockPosition());
            server(()->user().setLastDeathLocation(Optional.of(GlobalPos.of(level.dimension(),arrived))));
            client.waitFor(mc->arrived.equals(lead(mc.player)),54);
            client.runOnClient(mc->mc.player.setXRot(-37));
            client.waitTicks(4);
            picture("watch_home");
            server(()->user().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY));
            client.waitFor(mc->lead(mc.player)==null,57);
            server(()->{
                user().stopRiding();
                user().setGameMode(GameType.SPECTATOR);
            });
            client.waitFor(mc->wake(mc.player)==0,68);
        }finally{client.runOnClient(mc->mc.options.setCameraType(saved));}
        System.out.println("RAIL six readings twice, 480 XP once, all six at the oars, clock and recovery bearings");
    }
    @Override protected void record(){
        place("invoice",111,37,161,89,OathholdInnerCore::build);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(11903);
        view("hall",136,2.62,57,136,25,79.22);
        loaded(136,34,79);
        client.waitFor(mc->Playbill.watching(mc.player)!=null && lit(WatchLights.record(mc.player))==0,180);
        view("unlit",136,2.62,57,136,25,79.22);
        lodge();canal();
        time(11903);
        view("return_guild",136,2.62,57,136,25,79.22);
        loaded(136,34,79);
        client.waitFor(mc->Playbill.watching(mc.player)!=null && lit(WatchLights.record(mc.player))==63,180);
        view("invoice_lit",136,2.62,57,136,25,79.22);
        view("return",-132,19.21,-162,-139,20.17,-170);
        loaded(-136,22,-170);
        client.waitTicks(32);
        view("all_lit",-133,19.61,-164.07,-145,21,-170);
        view("pennants",-136,20.91,-165,-136,22.29,-170);
        talk(10);
        server(()->check(user().totalExperience==initial+480,"duplicate grant"));
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && lit(WatchLights.record(mc.player))==63,310);
            again.getServer().waitFor(s->s.overworld().getEntity(ids.get(10)) instanceof OathholdCitizen,185);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(p.totalExperience==initial+480 && met(WatchLights.record(p),10),"lost accounts");
                check(p.level().getEntity(ids.get(10)) instanceof OathholdCitizen a && a.rail()==RailWatch.get(10),
                    "missing keeper on reload");
                check(wake(p)==0 && lead(p)==null,"orphaned lights");
            });
            System.out.println("RAIL loaded both accounts and Pavel's saved job");
        }
    }
}
