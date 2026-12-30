package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.HashSet;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.CITY_WATCHMAN;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A real night-shift guard, including a closure on the way out. Save
 * halfway back. No scripted steps, teleports of the guard or task overrides. */
public final class ShutterRoundTest extends CrewWalkTest {
    private static final UUID GUARD=new UUID(652,17);
    private OathholdCitizen guard;
    private NightRound round;
    private Vec3 previous;
    private int today,outbound;
    private final HashSet<BlockPos> passed=new HashSet<>();
    private double distance;
    private BlockPos barrier;
    private int still;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 65;}
    @Override protected int delay(boolean first){return first?36:7;}

    private void arrive(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var post=BlockPos.containing(pos(-62,1,658));
        guard=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        guard.setUUID(GUARD);
        guard.configure(CITY_WATCHMAN,-62,1,658,post,6);
        guard.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        guard.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(guard.ordinary(),"assigned to another shift");
        round=NightRound.forPost(guard.day().home());
        check(round!=null,"no crossing");
        var clock=CityHours.make(guard.day().home(),GUARD,Life.trait(guard,PATIENCE),Life.trait(guard,DISCIPLINE),
            Life.trait(guard,SOCIABILITY),guard.engaged(),false);
        today=clock.dawn()+(clock.weekDay()+1)%7*24000;
        var shift=round.hours(clock,today);
        outbound=today+shift.check();
        previous=guard.position();
        System.out.println("SHUTTER assigned "+guard.neighbourName()+" "+shift+" curfew "+outbound);
    }
    private String report(){
        var d=guard.day();
        return guard.position()+" "+d.goal()+" "+guard.activity()+" road "+d.road()+" step "+d.feet.index()
            +" "+d.pause()+" elapsed "+(level.getOverworldClockTime()-outbound)+" distance "+distance;
    }

    private void until(int limit,String why,BooleanSupplier condition){
        for(int tick=0;tick<limit;tick+=2){
            if(world.getServer().computeOnServer(s->{
                var p=guard.position();
                if(previous!=null){
                    double gap=p.distanceTo(previous);
                    check(gap<1.8,"skipped paving "+report());
                    distance+=gap;
                    if(gap<.02 && p.distanceToSqr(Vec3.atBottomCenterOf(barrier))<4)still+=2;
                }
                previous=p;
                passed.add(guard.blockPosition());
                return condition.getAsBoolean();
            }))return;
            client.waitTicks(2);
        }
        server(()->check(condition.getAsBoolean(),why+" "+report()));
    }
    private void watchAgain(){server(()->previous=guard.position());}

    @Override protected void record(){
        place("shutters",-77,613,-22,674,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(17800);
        view("post",-59.3,2.47,654.1,-61.5,2,658.5);
        loaded(-62,0,658);
        server(this::arrive);
        time(outbound-72);
        server(()->{
            check(level.addFreshEntity(guard),"watch missing");
            barrier=CivicRoads.at(new BlockPos(0,169,0),round.path.step(19));
            check(level.isEmptyBlock(barrier) && level.isEmptyBlock(barrier.above()),"fixture wall "+barrier);
            level.setBlockAndUpdate(barrier,Blocks.OAK_PLANKS.defaultBlockState());
            level.setBlockAndUpdate(barrier.above(),Blocks.OAK_PLANKS.defaultBlockState());
        });
        world.getServer().runCommand("gamerule advance_time true");
        try{
            until(174,"post",()->guard.day().road()==NightRound.ROAD && guard.day().feet.index()>2);
            server(()->{
                check(guard.activity()==LANTERN,report());
                System.out.println("SHUTTER left "+report());
            });
            picture("shutter_left");
            watchAgain();
            until(230,"no closure",()->still>=12);
            server(()->{
                check(guard.position().x<barrier.getX(),"crossed wall "+report());
                level.setBlockAndUpdate(barrier.above(),Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(barrier,Blocks.AIR.defaultBlockState());
                System.out.println("SHUTTER waited "+report());
            });
            until(451,"no inspection",()->guard.activity()==LANTERN &&
                guard.position().distanceToSqr(pos(-40,1,633))<.046);
            server(()->System.out.println("SHUTTER checked "+report()));
            view("crossing",-42.44,2.54,629.62,-40,2.15,633);
            float start=world.getServer().computeOnServer(s->guard.getYHeadRot());
            client.waitTicks(34);
            picture("shutter_look");
            server(()->{
                check(passed.size()>38 && Math.abs(net.minecraft.util.Mth.wrapDegrees(guard.getYHeadRot()-start))>12,
                    "did not inspect both streets "+report());
                check(guard.day().roundWords().contains("drum"),guard.day().roundWords());
            });
            watchAgain();
            until(532,"no return",()->guard.day().goal()==WATCH && guard.day().road()==NightRound.ROAD &&
                guard.day().feet.index()<=round.path.last()-13 && guard.day().feet.index()>=18);
        }finally{world.getServer().runCommand("gamerule advance_time false");}
        server(()->{
            previous=guard.position();
            check(guard.day().road()==NightRound.ROAD,report());
            System.out.println("SHUTTER midway "+report());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            world=opened;
            var engine=opened.getServer();
            engine.waitFor(s->s.overworld().getEntity(GUARD)!=null,365);
            engine.runOnServer(s->{
                level=s.overworld();guard=(OathholdCitizen)level.getEntity(GUARD);
                check(guard!=null,"missing guard");
                check(guard.day().road()==NightRound.ROAD && guard.position().distanceToSqr(previous)<49,report());
                previous=guard.position();
                System.out.println("SHUTTER resume "+report());
            });
            // Pause civil time so the next shift cannot hide a failed return.
            until(550,"lost post",()->guard.day().road()==0 && PostNews.atPost(guard));
            // AfterWork takes seven ticks to settle after walking. Check
            // the change of pose separately from the physical arrival.
            until(12,"lantern still out at post",()->guard.activity()==WATCH);
            server(()->{
                check(distance>73 && guard.guardCue()==0 && guard.activity()==WATCH && PostNews.atPost(guard),report());
                System.out.println("SHUTTER complete "+report());
            });
            client.waitTicks(12);
            view("relieved",-59.3,2.47,654.1,-61.5,2,658.5);
        }
    }
}
