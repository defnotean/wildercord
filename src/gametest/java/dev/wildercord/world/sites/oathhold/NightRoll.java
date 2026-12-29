package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import static java.lang.Math.*;

/** Observe existing residents. No actor is spawned, assigned a role,
 * given food, steered, put to bed, or repositioned by this observer. */
public final class NightRoll {
    public record Watch(BlockPos post,BlockPos bed,int length,boolean door,boolean extra){}
    private final Map<UUID,Watch> guests=new LinkedHashMap<>();
    private final Map<UUID,Vec3> last=new HashMap<>();
    private final Map<UUID,Double> travel=new HashMap<>();
    private final Set<UUID> settled=new HashSet<>(), returned=new HashSet<>();
    private final Set<BlockPos> seen=new HashSet<>();
    private int doors,upstairs;
    public int total(){return guests.size();}
    public int asleep(){return settled.size();}
    public int back(){return returned.size();}
    public int doors(){return doors;}
    public NightRoll(ServerLevel l,BlockPos origin,int x,int z,int half,int t){
        for(var a:l.getEntitiesOfClass(OathholdCitizen.class,new AABB(origin.offset(x,8,z)).inflate(half,19,half))){
            var h=a.day().home();
            var hours=a.day().hours();
            if(h==null || hours==null || !hours.sleeping(t))continue;
            var p=a.workplace();
            var pillow=h.bed(p);
            if(abs(p.getX()-x-origin.getX())>=half || abs(p.getZ()-z-origin.getZ())>=half ||
                abs(pillow.getX()-x-origin.getX())>=half || abs(pillow.getZ()-z-origin.getZ())>=half ||
                h.sleep.last()>=69)continue;
            if(!seen.add(pillow))throw new AssertionError("duplicate room "+pillow);
            boolean door=false;
            for(int i=0;i<=h.sleep.last();i++)door|=h.sleep.door(i);
            guests.put(a.getUUID(),new Watch(p,pillow,h.sleep.last(),door,h.furnished()));
            System.out.println("LIGHTS IN "+a.neighbourName()+" "+p.toShortString()+" bed "+pillow.toShortString()+
                " steps "+h.sleep.last()+" additional "+h.furnished()+" dawn "+hours.dawn()+" return "+hours.opening());
        }
    }
    // Sample every server tick. A worker with a free morning can pass
    // through the shop for exactly one tick en route to a friend's door.
    // Require an observed physical return, whether or not they stay.
    public void countReturns(ServerLevel level){
        if(returned.size()==guests.size())return;
        for(var e:guests.entrySet()){
            var key=e.getKey();
            if(!settled.contains(key) || returned.contains(key)
                    || !(level.getEntity(key) instanceof OathholdCitizen actor)
                    || actor.isSleeping() || actor.day().road()!=0)continue;
            var post=e.getValue().post();
            if(actor.position().distanceToSqr(Vec3.atBottomCenterOf(post))>1.01)continue;
            returned.add(key);
            var h=actor.day().hours();
            System.out.println("LIGHTS RETURN "+actor.neighbourName()+" "+post.toShortString()+
                " at "+actor.position()+" after "+level.getGameTime()+" now "+actor.day().goal()+
                " free "+h.free(level.getOverworldClockTime()));
        }
    }
    public BlockPos pillow(){
        return guests.entrySet().stream().filter(e->settled.contains(e.getKey()) && e.getValue().extra())
            .min(Comparator.comparingInt(e->e.getValue().bed().getY())).map(e->e.getValue().bed()).orElse(null);
    }
    public void update(ServerLevel l,String stamp,boolean log,boolean day){
        int sleep=0,stairs=0,moving=0,rest=0;
        Set<BlockPos> occupied=new HashSet<>();
        for(var e:guests.entrySet()){
            UUID key=e.getKey();
            if(!(l.getEntity(key) instanceof OathholdCitizen a))throw new AssertionError("lost resident "+key);
            var guest=e.getValue();
            var before=last.put(key,a.position());
            if(before!=null)travel.merge(key,before.distanceTo(a.position()),Double::sum);
            if(a.isSleeping()){
                if(!a.getSleepingPos().orElseThrow().equals(guest.bed()) || !occupied.add(guest.bed()) ||
                        !l.getBlockState(guest.bed()).getValue(BedBlock.OCCUPIED))
                    throw new AssertionError("invalid bed for "+a.neighbourName());
                if(settled.add(key)){
                    if(guest.door())doors++;
                    if(guest.bed().getY()>guest.post().getY())upstairs++;
                    if(travel.getOrDefault(key,0.)<guest.length()*.38)
                        throw new AssertionError("missed trip "+a.neighbourName());
                }
                sleep++;continue;
            }
            if(a.getY()>guest.post().getY()+.2)stairs++;
            if(a.getNavigation().isDone() && a.day().feet.index()==0)rest++;else moving++;
            if(log && (!day || !returned.contains(key))){
                var f=a.day();int i=f.feet.index();
                var route=switch(f.road()){
                    case 2->f.home().wash;case 3->f.home().dinner;
                    case 4->f.home().leisure;case 5->f.home().visit;default->f.home().sleep;
                };
                int j=clamp(i+(day?-1:1),0,route.last());
                var q=CivicRoads.at(f.home().origin(a.workplace()),route.step(j));
                System.out.println("LIGHTS AT "+stamp+" "+a.neighbourName()+" ["+guest.post().toShortString()+"] "+
                    a.position()+" next "+q.toShortString()+" "+l.getBlockState(q.below()).getBlock()+
                    " "+l.getBlockState(q).getBlock()+" "+a.activity()+" planned "+f.goal()+" on "+f.road()+" at "+
                    i+"/"+route.last()+" stalled "+f.feet.stuck()+" appetite "+f.hunger()+" tired "+f.fatigue());
            }
        }
        System.out.println("LIGHTS "+stamp+" t "+l.getGameTime()+" sample "+total()+" moving "+moving+" above "+stairs+
            " in "+sleep+" through "+doors+" higher "+upstairs+" up "+returned.size()+" rest "+rest);
    }
}
