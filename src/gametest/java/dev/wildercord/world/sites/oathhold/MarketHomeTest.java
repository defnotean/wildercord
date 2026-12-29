package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.TOWNSFOLK;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.loaves;

/** Una's address in the market. In this disposable city a tile is
 * missing on the final branch to the counter. No inventory, activity,
 * fatigue, reservation or path state is set by the test. The clock
 * advances to bedtime only after the person has really walked back. */
public final class MarketHomeTest extends CrewWalkTest {
    private OathholdCitizen person;
    private CivicRoads.Home house;
    private BlockPos base,missing;
    private BlockState paving;
    private Vec3 last;
    private int attempts,homeSteps;
    private double biggest,walked;
    private boolean restored,crossed,ate,washed,served,missed,abandoned;
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?52:7;}
    @Override protected int fieldOfView(){return 67;}

    private void settle(){
        house=CivicRoads.find(-28,1,641,TOWNSFOLK);
        check(house!=null && house.furnished() && house.sleep.last()==135 && house.dinner.last()==15,"market address");
        var post=BlockPos.containing(pos(-28,1,641));
        base=house.origin(post);
        var bed=house.bed(post);
        check(bed.equals(BlockPos.containing(pos(-113,6,658))) && level.getBlockState(bed).getBlock() instanceof BedBlock,
            "upstairs bed "+bed+" "+level.getBlockState(bed));
        missing=CivicRoads.at(base,house.dinner.step(14)).below();
        check(missing.equals(BlockPos.containing(pos(-36,0,647))),"wrong fork "+missing);
        for(int i=0;i<=house.sleep.last();i++)
            check(!CivicRoads.at(base,house.sleep.step(i)).below().equals(missing),"home shares broken tile");
        paving=level.getBlockState(missing);
        check(paving.isCollisionShapeFullBlock(level,missing),"market paving "+paving);
        level.setBlock(missing,Blocks.AIR.defaultBlockState(),2);
        person=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        person.setUUID(new UUID(73,1));
        person.configure(TOWNSFOLK,-28,1,641,post,4);
        person.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        person.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(person.ordinary() && level.addFreshEntity(person) && loaves(person.getInventory())==0,"market resident");
        System.out.println("RETURN "+person.neighbourName()+" post "+post+" bed "+bed+" hole "+missing);
    }
    private boolean at(int point){
        return person.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(base,point)))<.47;
    }
    private String report(){
        var day=person.day();
        return person.position()+" "+person.activity()+" plan "+day.goal()+" road "+day.road()+" index "+
            day.feet.index()+" stuck "+day.feet.stuck()+" delay "+day.pause()+" time "+level.getOverworldClockTime();
    }
    private void observe(){
        if(person.isSleeping()){last=null;return;}
        var day=person.day();
        if(last!=null){
            double step=last.distanceTo(person.position());
            biggest=Math.max(biggest,step);
            if(!restored && day.road()==1)walked+=step;
        }
        last=person.position();
        if(!restored){
            if(day.pause().misses()>attempts){
                attempts=day.pause().misses();
                System.out.println("RETURN blocked "+report());
            }
            if(day.pause().turnBack(3))abandoned=true;
            if(at(house.dinner.end()) || loaves(person.getInventory())!=0 || person.activity()==DINNER)missed=true;
            if(person.blockPosition().below().equals(missing))crossed=true;
            if(day.road()==1)homeSteps=Math.max(homeSteps,day.feet.index());
        }else{
            if(at(house.wash.end()) && person.activity()==WASH)washed=true;
            if(at(house.dinner.end()) && loaves(person.getInventory())==1)served=true;
            if(served && at(house.dinner.end()) && loaves(person.getInventory())==0)ate=true;
        }
    }
    private void until(int limit,String reason,BooleanSupplier test){
        for(int i=0;i<limit;i+=5){
            if(world.getServer().computeOnServer(s->test.getAsBoolean()))return;
            client.waitTicks(5);
        }
        server(()->check(test.getAsBoolean(),reason+" "+report()));
    }
    @Override protected void record(){
        place("market_return",-129,616,-10,687,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(6677);
        view("lane",-31.21,2.93,646.51,-34.92,1.74,647);
        loaded(-28,0,641);
        server(this::settle);
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var trial=active.get();
            if(trial!=null && trial.level.getServer()==s)trial.observe();
        });
        try{
            until(253,"no first attempt",()->attempts>=1);
            view("broken",-34.8,2.81,644.46,-35.57,1.85,647);
            until(655,"no return",()->abandoned && person.day().road()==0 && at(house.post));
            server(()->{
                var day=person.day();
                long t=level.getGameTime();
                check(attempts==3 && !missed && !crossed && !day.queue.serving() && !day.queue.waiting(),"false service "+report());
                check(day.pause().waitHere(0,3,t) && !day.pause().waitHere(0,1,t),"blocked every walk");
                System.out.println("RETURN empty handed "+report());
            });
            view("post",-28.9,2.7,643.8,-28,2.04,641);
            time(19180);
            until(155,"night cancelled",()->person.day().road()==1 && person.day().feet.index()>4);
            until(534,"stopped before crossing",()->person.day().feet.index()>36);
            view("road",-69,3.47,662,-64,2,665);
            until(621,"lost on market road",()->person.day().feet.index()>91);
            view("house",-103.7,5.6,665.4,-108,4.2,659);
            until(612,"no real bed",person::isSleeping);
            server(()->{
                var pillow=house.bed(person.workplace());
                check(person.getSleepingPos().orElseThrow().equals(pillow) &&
                    level.getBlockState(pillow).getValue(BedBlock.OCCUPIED),"missing pillow");
                check(level.getBlockState(missing).isAir() && homeSteps>=134 && walked>123 && biggest<1.86,
                    "did not walk home "+walked+" step "+biggest+" index "+homeSteps);
                System.out.println("RETURN asleep walked "+walked+" step "+biggest+" "+report());
            });
            view("asleep",-111.78,7.42,656.49,-113,6.71,658);
            server(()->{
                level.setBlock(missing,paving,2);
                restored=true;
            });
            int wake=world.getServer().computeOnServer(s->person.day().hours().dawn());
            time(24000+wake-33);
            world.getServer().runCommand("gamerule advance_time true");
            until(1013,"did not come downstairs",()->!person.isSleeping() && person.day().road()==1 && person.day().feet.index()<64);
            view("returning",-65.53,3.11,661.59,-68,2.02,665);
            until(986,"missed the wash",()->washed);
            view("morning",-20.33,2.74,642.58,-18,2.08,641);
            until(530,"did not retry after repair",()->served);
            view("reopened",-34.66,2.67,644.75,-37,2.01,647);
            until(470,"no breakfast or no duty",()->ate && at(house.post) && person.day().goal()==DUTY && person.day().road()==0);
            server(()->{
                check(!level.getBlockState(house.bed(person.workplace())).getValue(BedBlock.OCCUPIED),"bed not released");
                check(biggest<1.86 && !person.day().queue.serving(),"morning motion "+biggest);
                System.out.println("RETURN washed, served, back on duty "+report());
            });
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
