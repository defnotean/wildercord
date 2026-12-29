package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.TOWNSFOLK;
import static java.lang.Math.*;

/** Quinn's own upstairs bed, pump and kitchen in a real district clip.
 * One deterministic resident, no other traffic. After the night's rest
 * the clock runs continuously. Only the spectator changes position. */
public final class MorningRoundTest extends CrewWalkTest {
    private OathholdCitizen quinn;
    private CivicRoads.Home home;
    private CityHours.Rhythm hours;
    private BlockPos base;
    private UUID id;
    private int oldRoad,loaves,appetite=100,opened=-1;
    private boolean dressed,joined,washed,gotBread,ate,retraced;
    private Vec3 previous;
    private double distance,largest;
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 62;}
    @Override protected int delay(boolean initial){return initial?45:8;}

    private void settle(){
        int x=643,z=-943;
        home=CivicRoads.find(x,1,z,TOWNSFOLK);
        check(home!=null && home.sleep.last()==82 && home.wash.last()==46,"Quinn's address");
        for(int k=1;k<=2048;k++){
            id=new UUID(14117,71L*k);
            hours=CityHours.make(home,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
                Temperament.innate(id,SOCIABILITY),false,false);
            int wake=hours.dawn();
            if(wake>=390 && wake<910 && !hours.free(wake) && !hours.free(wake+24000))break;
        }
        check(hours.sleeping(21800) && hours.commute().basinTurn()==42,"upstairs night");
        var post=BlockPos.containing(pos(x,1,z));
        base=home.origin(post);
        quinn=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        quinn.setUUID(id);
        quinn.configure(TOWNSFOLK,x,1,z,post,4);
        quinn.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        quinn.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(quinn.ordinary() && level.addFreshEntity(quinn),"ordinary resident");
        check(TwoLoaves.loaves(quinn.getInventory())==0,"unexpected food");
        System.out.println("MORNING "+quinn.neighbourName()+" "+id+" route "+hours.commute()+
            " dawn "+hours.dawn()+" post "+post.toShortString()+" pillow "+home.bed(post).toShortString());
    }

    private boolean near(int point){
        return quinn.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(base,point)))<.47;
    }
    private String report(){
        var a=quinn.day();
        return " t "+level.getOverworldClockTime()+" at "+quinn.position()+" "+quinn.activity()+" plan "+
            a.goal()+" road "+a.road()+" index "+a.feet.index()+" stalled "+a.feet.stuck()+
            " hunger "+a.hunger()+" bread "+TwoLoaves.loaves(quinn.getInventory());
    }
    private void observe(){
        if(quinn.isSleeping())return;
        var a=quinn.day();
        var here=quinn.position();
        int road=a.road();
        if(previous!=null){
            double step=previous.distanceTo(here);
            distance+=step;
            largest=max(largest,step);
        }
        if(!washed && road==0 && near(home.post))retraced=true;
        if(road==1 && quinn.activity()==DRESS && near(home.sleep.end()))dressed=true;
        if(oldRoad==1 && road==2 && near(home.sleep.step(hours.commute().basinTurn())))joined=true;
        if(road==2 && quinn.activity()==WASH && near(home.wash.end()))washed=true;
        int now=TwoLoaves.loaves(quinn.getInventory());
        if(road==3 && near(home.dinner.end())){
            if(now==1 && loaves==0){gotBread=true;appetite=a.hunger();}
            if(loaves==1 && now==0 && a.hunger()<appetite)ate=true;
        }
        if(road==0 && near(home.post) && ate && a.goal()==DUTY && opened<0)
            opened=hours.phase(level.getOverworldClockTime());
        if(road!=oldRoad || now!=loaves)System.out.println("MORNING change"+report());
        oldRoad=road;previous=here;loaves=now;
    }
    private void until(String stage,BooleanSupplier ready,int ticks){
        for(int i=0;i<ticks;i+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),stage+report()));
    }
    private void portrait(String name){
        var shot=world.getServer().computeOnServer(s->{
            var at=quinn.position().add(0,quinn.isSleeping()?.21:1,0);
            for(double d:new double[]{2.72,2.16,1.66,1.24})
                for(int j:new int[]{1,-1,2,-2,0,3,-3,4,-4,5,-5,6,-6,7,-7,8}){
                    double a=toRadians(quinn.getYRot()+22.5*j);
                    var from=at.add(-d*sin(a),quinn.isSleeping()?.73:.46,d*cos(a));
                    if(!level.getBlockState(BlockPos.containing(from)).isAir())continue;
                    var clip=level.clip(new ClipContext(from,at,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,user()));
                    if(clip.getType()!=HitResult.Type.MISS)continue;
                    return new Vec3[]{from.subtract(pos(0,0,0)),at.subtract(pos(0,0,0))};
                }
            throw new AssertionError("No sightline for "+name+report());
        });
        var a=shot[0];var b=shot[1];
        view(name,a.x,a.y,a.z,b.x,b.y,b.z);
    }
    @Override protected void record(){
        place("commute",598,-969,666,-881,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(21800);
        view("street",644.15,2.62,-938.4,643.7,2.09,-943);
        loaded(643,0,-943);
        server(this::settle);
        until("never reached bed",()->quinn.isSleeping(),1200);
        server(()->{
            var pillow=home.bed(quinn.workplace());
            check(quinn.getSleepingPos().orElseThrow().equals(pillow)
                && level.getBlockState(pillow).getValue(BedBlock.OCCUPIED),"reserved pillow");
            check(hours.equals(quinn.day().hours()),"calendar mismatch");
        });
        portrait("night");
        time(24000+hours.dawn()-36);
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var trial=active.get();
            if(trial!=null && trial.level.getServer()==server)trial.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until("dressing",()->dressed,224);
            portrait("dressing");
            until("turning to the pump",()->joined,900);
            until("washing",()->washed,134);
            portrait("pump");
            until("collecting breakfast",()->gotBread,1020);
            portrait("breakfast");
            until("eating",()->ate,135);
            until("opening",()->opened>=0,518);
            server(()->{
                check(quinn.getUUID().equals(id) && !retraced,"backtracked before washing");
                int planned=home.sleep.last()+2*(home.wash.last()+home.dinner.last()-hours.commute().basinTurn());
                check(largest<1.85 && abs(distance-planned)<14,"discontinuous path "+distance+" "+largest);
                check(opened<=hours.commute().open()+32,"late opening "+opened);
                System.out.println("MORNING open "+opened+" expected "+hours.commute().open()+
                    " walked "+distance+" planned "+planned+" largest step "+largest+report());
            });
            portrait("open");
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reloaded=save.open()){
            client.waitTicks(65);
            reloaded.getServer().runOnServer(s->{
                var street=s.overworld();
                var next=(OathholdCitizen)street.getEntity(id);
                check(next!=null && next.day().home()==home && hours.equals(next.day().hours()),"saved commute");
                check(next.day().road()==0 && !next.isSleeping() && next.day().hunger()<appetite
                    && TwoLoaves.loaves(next.getInventory())==0,"saved breakfast");
                var pillow=home.bed(next.workplace());
                check(!street.getBlockState(pillow).getValue(BedBlock.OCCUPIED),"pillow still occupied");
            });
        }
    }
}
