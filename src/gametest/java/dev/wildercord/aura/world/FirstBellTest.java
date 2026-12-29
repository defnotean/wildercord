package dev.wildercord.aura.world;

import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Follow a real roll call. Only the observer and the hour change.
 * The court places all twenty-one people and their own timetables decide
 * who drills, who slips off to work and when a seat is actually occupied. */
public final class FirstBellTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> pupils=new EnumMap<>(SectCast.class);
    private final Set<Integer> seen=new HashSet<>();
    private int frame;
    private StreetSoundRoll film;

    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 53;}
    @Override protected int delay(boolean first){return first?80:10;}

    @Override protected void verify(){
        var area=new AABB(pos(-112,-2,-44),pos(112,15,44));
        for(var m:level.getEntitiesOfClass(SectMember.class,area)){
            check(pupils.put(m.person(),m)==null,"double seat "+m.person());
            check(m.resident() && m.person().rank==m.rank(),"lost resident "+m.person());
        }
        check(pupils.size()==SectCast.ROLL.size(),"roll "+pupils.size());
    }

    /** Walk the observer around a pillar before placing the camera.
     * Do not drag a character to a clear patch for a close-up. */
    private void observe(SectMember m,String name){
        server(()->{
            var eye=level.getServer().getPlayerList().getPlayers().getFirst();
            var target=m.position().add(0,1.026,0);
            Vec3 camera=target.add(0,.58,3.56);
            boolean clear=false;
            for(double angle:new double[]{14,-21,34,-37,62,-61,91,-118,153,180}){
                double rad=Math.toRadians(m.getYRot()+angle);
                double reach=4.39;
                var here=target.add(-Math.sin(rad)*reach,.598,Math.cos(rad)*reach);
                var hit=level.clip(new ClipContext(here,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,eye));
                if(hit.getType()!=HitResult.Type.MISS || !level.getBlockState(BlockPos.containing(here)).isAir())continue;
                camera=here;
                clear=true;
                break;
            }
            var look=target.subtract(camera);
            float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
            eye.teleportTo(level,camera.x,camera.y-eye.getEyeHeight(),camera.z,Set.of(),yaw,pitch,false);
            System.out.println("CLASS view "+name+" "+m.person().nameIn(m.campus())+" "+m.duty()+" "+
                m.position()+" at "+camera+" unobstructed "+clear);
        });
        client.waitTicks(9);
        client.runOnClient(mc->{
            mc.gui.toastManager().clear();
            if(mc.level.getEntity(m.getId()) instanceof SectMember watch){
                if(watch.person()==m.person() && watch.distanceToSqr(mc.player)<81)seen.add(watch.getId());
            }
        });
        photo(name);
    }

    private void photo(String name){
        client.takeScreenshot(TestScreenshotOptions.of("morning_"+name).disableCounterPrefix());
    }

    private void roll(int ticks,String part){
        for(int f=0;f<ticks;f++){
            String id=String.format(Locale.ROOT,"pupil_%04d",frame++);
            if(film.enabled()){
                client.runOnClient(mc->film.render(mc,id,part+" "+mc.level.getGameTime()));
                film.throttle();
            }else if(f==ticks/2)photo(id);
            client.waitTicks(1);
        }
    }

    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->{
            var list=level.getServer().getPlayerList();
            list.setViewDistance(distance());
            list.setSimulationDistance(distance());
        });
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("morning",SchoolCourtPiece.campus(upper,-6),-6);
        time(2140);
        view("south",-31,2.62,-.31,-24,2.11,2);
        server(()->check(pupils.values().stream().filter(m->m.duty()==SectDuty.DRILL).count()>=8,"no morning drill"));
        try(var camera=new StreetSoundRoll(client)){
            film=camera;
            for(var who:SectCast.ROLL){
                var m=pupils.get(who);
                observe(m,who.rig());
                roll(who==SectCast.NOVICE || who==SectCast.INNER || who==SectCast.INSTRUCTOR?100:32,who.rig());
            }
            check(seen.size()==SectCast.ROLL.size(),"client only tracked "+seen.size());
            view("west",-33.42,2.62,4.23,-28,2.13,1.79);
            var origin=new EnumMap<SectCast,Vec3>(SectCast.class);
            server(()->pupils.forEach((who,m)->origin.put(who,m.position())));
            time(6310);
            roll(118,"leaving");
            view("stairs",-42,2.62,8,-36,2.14,8);
            roll(88,"west");
            client.waitTicks(120);
            server(()->{
                int moved=0;
                for(var entry:pupils.entrySet()){
                    var who=entry.getKey();
                    var actor=entry.getValue();
                    check(actor.isAlive() && !actor.isRemoved(),"lost student "+who);
                    var from=origin.get(who);
                    double d=actor.position().distanceTo(from);
                    if(d>=5)moved++;
                    System.out.println("CLASS crossing "+who+" "+from+" "+actor.position()+" "+
                        actor.duty()+" "+actor.destination()+" "+d);
                }
                check(moved>=12,"only "+moved+" changing rooms");
            });
            for(var who:new SectCast[]{SectCast.COPYIST,SectCast.WANDERER,SectCast.ARCHIVIST}){
                observe(pupils.get(who),who.rig()+"_desk");
                roll(39,who.rig()+"_desk");
            }
            System.out.println("CLASS checked "+seen.size()+" people in "+frame+" frames");
        }
    }
}
