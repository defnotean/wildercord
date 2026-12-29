package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Only the last stretch the pair actually rode. The scratch recording
 * belongs to the current ride. It never follows a rider between mounts,
 * and neither a failed outing nor an interrupted one erases an old route. */
record Bridleway(UUID keeper,GlobalPos start,List<Long> waypoints,int lessons,long last) {
    static final int LIMIT=18;
    static final Codec<Bridleway> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("keeper").forGetter(Bridleway::keeper),
        GlobalPos.CODEC.fieldOf("from").forGetter(Bridleway::start),
        Codec.LONG.listOf(3,LIMIT-1).fieldOf("steps").forGetter(Bridleway::waypoints),
        Codec.intRange(0,7).optionalFieldOf("walks",0).forGetter(Bridleway::lessons),
        Codec.LONG.optionalFieldOf("last",-1L).forGetter(Bridleway::last)
    ).apply(i,Bridleway::new));
    Bridleway{waypoints=List.copyOf(waypoints);}
    int size(){return waypoints.size()+1;}
    BlockPos at(int index){return index==0?start.pos():BlockPos.of(waypoints.get(index-1));}
    static boolean link(BlockPos a,BlockPos b){
        double d=a.distSqr(b);
        return a.getY()==b.getY() && d>0 && d<=64;
    }
    boolean fits(UUID rider,ResourceKey<Level> here){
        if(!keeper.equals(rider) || keeper.equals(LifeHistory.NONE) || !start.dimension().equals(here)
                || size()<4 || size()>LIMIT || at(0).distSqr(at(size()-1))<100)return false;
        for(int i=1;i<size();i++)if(!link(at(i-1),at(i)))return false;
        return true;
    }
    /** Both ends can be recognised. A nearby point in the middle is
     * deliberately insufficient, even at a bend in the track. */
    int direction(UUID rider,ResourceKey<Level> here,Vec3 mount){
        if(!fits(rider,here))return 0;
        if(mount.distanceToSqr(Vec3.atBottomCenterOf(at(0)))<=9)return 1;
        return mount.distanceToSqr(Vec3.atBottomCenterOf(at(size()-1)))<=9?-1:0;
    }
    boolean canLearn(long now){return last<0 || now>=last && now-last>=407;}
    Bridleway walked(long now){
        return canLearn(now)?new Bridleway(keeper,start,waypoints,Math.min(7,lessons+1),now):this;
    }
    static int capacity(int intelligence,int rides){
        return Math.clamp(10+intelligence/15+Math.min(4,rides),10,LIMIT);
    }
    static final class Ride {
        private final List<BlockPos> points=new ArrayList<>(LIMIT);
        private final ResourceKey<Level> world;
        private long seen=-1;
        Ride(ResourceKey<Level> world){this.world=world;}
        BlockPos previous(){return points.isEmpty()?null:points.getLast();}
        void breakHere(){points.clear();}
        /** Called on the existing eight-tick rider sample and once on
         * dismount. Close samples coalesce. A lost interval, water, a
         * change in elevation or a jump in position starts a new trail. */
        void see(ResourceKey<Level> here,BlockPos at,long now,boolean ground,boolean clear,boolean done){
            if(!ground || !world.equals(here)){breakHere();return;}
            var before=previous();
            if(before!=null && (!clear || now<seen || now-seen>10 ||
                    !before.equals(at) && !link(before,at)))breakHere();
            seen=now;
            before=previous();
            if(before!=null && (before.equals(at) || !done && before.distSqr(at)<4))return;
            if(points.size()==LIMIT)points.removeFirst();
            points.add(at.immutable());
        }
        Bridleway finish(UUID rider,int capacity,Bridleway old){
            if(points.size()<4 || capacity<4)return null;
            int first=Math.max(0,points.size()-capacity);
            var start=GlobalPos.of(world,points.get(first));
            var rest=points.subList(first+1,points.size()).stream().map(BlockPos::asLong).toList();
            boolean same=old!=null && old.keeper.equals(rider);
            var route=new Bridleway(rider,start,rest,same?old.lessons:0,same?old.last:-1);
            return route.fits(rider,world)?route:null;
        }
    }
}
