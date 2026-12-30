package dev.wildercord.folk;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RelicBook.Family;
import static dev.wildercord.folk.RelicBook.Family.*;

/** Input and timing at the quiet sanctums. Coordinates are measured
 * back from a real pylon towards the inside of the room. */
final class RelicStudy {
    enum Cue { WAIT, BREATHE, ANSWER, STEP, REST, TOUCH, WRONG, LOST, DONE }
    final Family family;
    final boolean reverse;
    final BlockPos center;
    final int start;
    final long began;
    private int step,settled;
    private long cue;
    private boolean breath;
    private Vec3 last;
    private long prior;
    private static final int[] NEXT={1,3,0,2};
    private static final int[] PAIR={24,30,49,29},KETTLE={38,24,58};
    private static final double[][] TOE={{0,3},{-1.5,2.9},{-1.6,1.5},{0,1.8},{1.38,2.75}};
    private static final double[][] HEM={{0,3},{1.56,3.1},{1.55,1.8},{-.12,1.4},{-1.68,2},{-.15,3.2}};

    RelicStudy(Family family,boolean reverse,BlockPos center,int corner,Vec3 at,long now){
        this.family=family;
        this.reverse=reverse;
        this.center=center.immutable();
        start=corner;last=at;began=prior=now;
        if(family==HANA)cue=now+rhythm()[0];
    }
    int step(){return step;}
    boolean breath(){return breath;}
    long cue(){return cue;}
    private int[] rhythm(){return reverse?PAIR:KETTLE;}
    int length(){
        return switch(family){
            case HANA->rhythm().length;
            case NIKO->(reverse?HEM:TOE).length;
            case MARA->4;
        };
    }
    static int corner(BlockPos center,BlockPos block){
        int dx=block.getX()-center.getX(),dz=block.getZ()-center.getZ();
        return Math.abs(dx)==12 && Math.abs(dz)==12 && block.getY()==center.getY()+1?
            (dx>0?1:0)+(dz>0?2:0):-1;
    }
    static BlockPos post(BlockPos center,int index){
        return center.offset((index&1)==0?-12:12,1,(index&2)==0?-12:12);
    }
    int destination(){
        if(family!=MARA)return start;
        if(reverse)return step%2==0?-1:step==1?3-start:start;
        int at=start;
        for(int n=0;n<=step;n++)at=NEXT[at];
        return at;
    }
    BlockPos pillar(){return post(center,start);}
    Vec3 target(){
        if(family==MARA){
            int corner=destination();
            return corner<0?Vec3.atBottomCenterOf(center):Vec3.atCenterOf(post(center,corner));
        }
        if(family==HANA)return Vec3.atCenterOf(pillar());
        var foot=Vec3.atBottomCenterOf(pillar().below());
        var in=Vec3.atBottomCenterOf(center).subtract(foot).normalize();
        var right=new Vec3(in.z,0,-in.x);
        var mark=(reverse?HEM:TOE)[Math.min(step,length()-1)];
        return foot.add(in.scale(mark[1])).add(right.scale(mark[0]));
    }
    boolean local(Vec3 at){
        var c=Vec3.atBottomCenterOf(center);
        return at.subtract(c).horizontalDistanceSqr()<=20.5*20.5 && Math.abs(at.y-c.y)<=2.2
            && (family==MARA || at.distanceToSqr(Vec3.atBottomCenterOf(pillar().below()))<=5.4*5.4);
    }
    private Cue next(){
        settled=0;
        if(++step==length())return Cue.DONE;
        if(family==MARA)return destination()<0?Cue.REST:Cue.TOUCH;
        return family==NIKO?Cue.STEP:Cue.ANSWER;
    }
    Cue touch(BlockPos block){
        if(family!=MARA || step>=length())return Cue.WAIT;
        int corner=corner(center,block);
        if(corner<0 || corner!=destination())return Cue.WRONG;
        return next();
    }
    private Cue bellows(long time,boolean down){
        // Keep the weight on the vent until the echo, then stand
        // and settle back. Early and missed replies lose this attempt.
        if(time<cue)return down?Cue.WAIT:Cue.LOST;
        if(time-cue>34)return Cue.LOST;
        if(!down){
            breath=true;
            if(settled<6)settled++;
        }else if(breath){
            if(settled<3)return Cue.LOST;
            breath=false;
            var result=next();
            if(result!=Cue.DONE)cue=time+rhythm()[step];
            return result;
        }
        return time==cue?Cue.BREATHE:Cue.WAIT;
    }
    boolean reachable(Vec3 position,long now){
        return step<length() && now>=prior && now-prior<=3 && now-began<=limit()
            && local(position) && position.distanceToSqr(last)<=2.4*2.4;
    }
    Cue sample(Vec3 position,boolean down,boolean grounded,long now){
        if(!reachable(position,now))return Cue.LOST;
        if(now==prior)return Cue.WAIT;
        double travel=position.distanceToSqr(last);
        last=position;
        prior=now;
        if(family==HANA)return grounded && travel<.09?bellows(now,down):Cue.LOST;
        if(family==MARA && destination()>=0)return Cue.WAIT;
        // Stay on the step for a moment. Passing at a run is not a
        // planted foot. At the cradle the whole body bows over the roll.
        double radius=family==NIKO?.73:1.45;
        if(grounded && travel<.042 && position.distanceToSqr(target())<=radius*radius
                && (family==NIKO || down))settled++;
        else settled=0;
        return settled>=(family==NIKO?6:15)?next():Cue.WAIT;
    }
    int limit(){return switch(family){case HANA->360;case NIKO->1100;case MARA->2400;};}
}
