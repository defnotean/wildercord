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

    private boolean clearView(SectMember actor,Vec3 eye,Vec3 target,double margin){
        // Check both shoulders and the face against scenery. A clear ray
        // through the centre can still leave a doorway across half a body.
        if(!level.getBlockState(BlockPos.containing(eye)).isAir())return false;
        var ray=target.subtract(eye);
        var side=new Vec3(-ray.z,0,ray.x).normalize().scale(margin);
        // Reject posts close to the lens and foliage that has no collision
        // shape. A ray from a single point missed both of these in the garden.
        if(margin>.41){
            var normal=side.normalize();
            for(double t=.02;t<.915;t+=.084){
                var centre=eye.lerp(target,t);
                double w=.24+.42*t;
                for(int i=-1;i<=1;i++){
                    var here=centre.add(normal.scale(w*i));
                    for(int y=-1;y<=1;y++){
                        var cell=BlockPos.containing(here.add(0,y*.527,0));
                        if(!level.getBlockState(cell).isAir())return false;
                    }
                }
            }
        }
        var top=target.add(0,.64,0);
        for(var p:new Vec3[]{top,top.add(side),top.subtract(side),target,target.add(side),target.subtract(side),
                target.add(0,-.71,0)}){
            var clip=new ClipContext(eye,p,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor);
            if(level.clip(clip).getType()!=HitResult.Type.MISS)return false;
        }
        // The other participant's hair, sleeve or weapon can reach
        // further than their own collision box. Leave them room.
        for(var m:pupils.values()){
            if(m==actor || !m.isAlive() || m.position().distanceToSqr(target)>64)continue;
            var box=m.getBoundingBox().inflate(.53,.41,.53);
            if(box.contains(eye) || box.clip(eye,top).isPresent() || box.clip(eye,target).isPresent())return false;
        }
        return true;
    }

    /** Walk the observer around a pillar before placing the camera.
     * Do not drag a character to a clear patch for a close-up. */
    private void observe(SectMember m,String name){
        server(()->{
            var eye=level.getServer().getPlayerList().getPlayers().getFirst();
            var target=m.position().add(0,1.026,0);
            Vec3 camera=target.add(0,.58,3.56);
            boolean clear=false;
            boolean nap=m.duty()==SectDuty.SNOOZE;
            double[] angles=nap?new double[]{-76,72,-91,91,-55,53,114,-121,151,-157,180,32,0}:
                new double[]{14,-21,34,-37,62,-61,91,-91,118,-118,153,-153,180};
            choose:
            for(double margin:new double[]{.65,.44,.29})for(double spread:new double[]{0,1}){
                for(double angle:angles){
                    if((spread==0)!=(Math.abs(angle)<=91))continue;
                    double rad=Math.toRadians(m.getYRot()+angle);
                    for(double reach:new double[]{4.39,3.59,3.09,2.56}){
                        var here=target.add(-Math.sin(rad)*reach,nap?.347:.598,Math.cos(rad)*reach);
                        if(!clearView(m,here,target,margin))continue;
                        camera=here;
                        clear=true;
                        break choose;
                    }
                }
            }
            check(clear,"no clear view of "+name);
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
        var calls=new java.util.concurrent.ConcurrentHashMap<String,Integer>();
        net.minecraft.client.sounds.SoundEventListener listener=(clip,set,volume)->{
            String id=clip.getIdentifier().toString();
            if(id.startsWith("wildercord:yard_"))calls.merge(id,1,Integer::sum);
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(listener));
        try(var camera=new StreetSoundRoll(client)){
            film=camera;
            for(var who:SectCast.ROLL){
                var m=pupils.get(who);
                observe(m,who.rig());
                int n=switch(who){
                    case NOVICE,SPRINTER,HERBALIST -> DiscipleForm.of(who).period(1)+12;
                    case INNER,INSTRUCTOR,GARDENER -> 96;
                    default -> 38;
                };
                roll(n,who.rig());
            }
            check(seen.size()==SectCast.ROLL.size(),"client only tracked "+seen.size());
            System.out.println("CLASS audible practice "+calls);
            int air=calls.entrySet().stream().filter(e->e.getKey().matches("wildercord:yard_(swing|cut|rise|thrust)"))
                .mapToInt(e->e.getValue()).sum();
            check(air>=3,"only "+air+" audible strokes");
            view("west",-33.42,2.62,4.23,-28,2.13,1.79);
            var origin=new EnumMap<SectCast,Vec3>(SectCast.class);
            server(()->pupils.forEach((who,m)->origin.put(who,m.position())));
            time(6310);
            roll(118,"leaving");
            observe(pupils.get(SectCast.RUNNER),"step");
            roll(69,"west");
            observe(pupils.get(SectCast.INSTRUCTOR),"correction");
            roll(71,"team");
            observe(pupils.get(SectCast.SWEEPER),"drop");
            roll(68,"delivery");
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
        }finally{
            client.runOnClient(mc->mc.getSoundManager().removeListener(listener));
        }
    }
}
