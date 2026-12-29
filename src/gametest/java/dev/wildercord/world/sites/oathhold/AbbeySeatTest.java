package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.CrewWalkTest;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The new refectory has a real step up to its long table. A reader
 * should use it in each direction and leave an occupied seat alone. */
public final class AbbeySeatTest extends CrewWalkTest {
    private OathholdCitizen person;
    private MarketPath.Spot seat;
    private int wing;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?46:9;}
    private String report(){
        var day=person.day();
        var w=day.market;
        return person.neighbourName()+" "+person.position()+" "+day.goal()+" road "+day.road()+
            " step "+day.feet.index()+" at "+level.getOverworldClockTime()+" "+person.activity()+
            " cue "+LaneTrip.act(person.walkAbout())+" bench "+seat+
            " visit "+(w==null?"-":w.venue()+" "+w.held()+" returning "+w.headingHome());
    }
    private void until(int limit,String reason,BooleanSupplier ready){
        for(int i=0;i<limit;i+=3){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(ready.getAsBoolean(),reason+" "+report()));
    }
    private void reserve(){
        var p=user();
        var at=Vec3.atBottomCenterOf(seat.stop());
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        p.teleportTo(level,at.x,at.y,at.z,Set.of(),seat.toward().getOpposite().toYRot(),41,false);
    }
    private void sit(){
        var p=user();
        var target=seat.seat();
        var hit=new BlockHitResult(seat.here(),seat.toward(),target,false);
        check(UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit)==InteractionResult.SUCCESS,
            "player seat "+p.position()+" "+level.getBlockState(target)+" "+report());
        check(p.getVehicle() instanceof StreetSeat && !seat.free(person),"unreserved "+report());
    }
    private void make(){
        var job=wing>0?BAKER_COOK:ALCHEMIST_HERBALIST;
        var start=BlockPos.containing(pos(55*wing,1,-642));
        person=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        person.setUUID(new UUID(388,wing>0?1:8));
        person.configure(job,55*wing,1,-642,start,5);
        person.snapTo(start.getX()+.5,start.getY(),start.getZ()+.5,0,0);
        person.finalizeSpawn(level,level.getCurrentDifficultyAt(start),EntitySpawnReason.STRUCTURE,null);
        check(person.ordinary() && level.addFreshEntity(person),"missing reader "+start);
    }
    private void inspect(){
        var w=person.day().market;
        var stop=w.venue();
        var here=stop.place();
        check(here.seated() && here.seat().getY()==171 && stop.kind()==MarketHours.Stop.BENCH,report());
        check(wing>0?seat.equals(here):!seat.seat().equals(here.seat()) &&
            user().getVehicle() instanceof StreetSeat && !seat.free(person),"wrong seat "+report());
        check(person.onGround() && !person.isPassenger() && person.position().distanceToSqr(here.here())<.14 &&
            LaneTrip.act(person.walkAbout())==LaneTrip.Act.READ,report());
        boolean stair=false;
        for(int n=0;n<=stop.path().last();n++)stair|=stop.path().stair(n);
        check(stair,"did not use stair "+report());
        System.out.println("REFECTORY rested "+report());
    }
    private void wing(int side){
        wing=side;
        int cx=55*wing;
        String name=side>0?"kitchen":"herbs";
        server(()->user().setGameMode(GameType.SPECTATOR));
        place(name,cx-17,-659,cx+17,-621,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(side>0?9190:11165);
        view("aisle",cx+.53,2.63,-637,cx+.5,2,-642);
        loaded(cx,1,-642);
        server(this::make);
        client.waitTicks(21);
        server(()->{
            var clock=person.day().hours();
            seat=MarketPath.nearby(person,person.workplace(),clock.salt(level.getOverworldClockTime()));
            check(seat!=null && seat.seat().getY()==171 && person.day().road()==0,report());
            if(side<0)reserve();
        });
        if(side<0){
            until(53,"visitor landing",()->user().onGround());
            server(this::sit);
        }
        world.getServer().runCommand("gamerule advance_time true");
        until(217,"didn't set out",()->person.day().road()==6);
        until(198,"failed ascent",()->person.day().market!=null && person.day().market.held()>=32);
        server(this::inspect);
        if(side>0){
            int sign=world.getServer().computeOnServer(s->Integer.signum(person.blockPosition().getX()-cx));
            view("reader",cx+.5+sign*3,3.57,-640,cx+.5+sign*2,3.33,-644);
        }else{
            picture("abbey_same_table");
            server(()->{
                user().stopRiding();
                user().setGameMode(GameType.SPECTATOR);
            });
        }
        until(617,"didn't return",()->person.day().market==null &&
            person.position().distanceToSqr(Vec3.atBottomCenterOf(person.workplace()))<.16);
        server(()->{
            check(person.walkAbout()==0 && person.getY()<170.2,"did not descend "+report());
            System.out.println("REFECTORY returned "+report());
        });
        world.getServer().runCommand("gamerule advance_time false");
    }
    @Override protected void record(){
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        try{wing(1);wing(-1);}
        finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    @Override protected void afterClose(TestWorldSave save){}
}
