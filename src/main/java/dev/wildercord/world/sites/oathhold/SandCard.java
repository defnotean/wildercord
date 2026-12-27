package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.SectSparring;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Three calls overlap. There is no world clock reset at dawn. Every
 * red meets every blue in a turn of the draw. A long holds the same
 * exchange on both clients, including observers who arrive late. */
public record SandCard(SandFighter red,SandFighter blue,int lane,int score,int code,long start,FencingPass pass){
    public static final int INTERVAL=284, SPAN=INTERVAL*3;
    public static final int LEAD=1, WAIT=-1;
    // Fold the line of eight into a loop. Moving one place around it
    // changes the next wait by at most two calls, including the seam.
    private static final int[] ORDER={0,7,1,6,2,5,3,4};
    private static int drawIndex(long call){return ORDER[floorMod(call,8)];}
    public static SandFighter red(long call){return SandFighter.ALL.get(2*drawIndex(call));}
    public static SandFighter blue(long call){return SandFighter.ALL.get(2*floorMod(drawIndex(call)+floorDiv(call,8),8)+1);}
    public static int lane(long call){return floorMod(call,3);}
    public static int row(int lane){return lane==0?0:lane==1?-15:15;}
    public static long when(long now,SandFighter who){
        long latest=floorDiv(now,INTERVAL);
        for(long q=latest-2;q<=latest;q++){
            if((who.side()==0?red(q):blue(q))==who)return q;
        }
        return Long.MIN_VALUE;
    }
    public static long next(long now,SandFighter who){
        long first=floorDiv(now,INTERVAL)+1;
        for(long q=first;q<first+10;q++)if(red(q)==who || blue(q)==who)return q;
        throw new IllegalStateException(who.name);
    }
    public static BlockPos mark(BlockPos centre,int lane,int side){
        return centre.offset(side==0?-1:2,1,row(lane));
    }
    public SandFighter side(int seat){return seat==0?red:blue;}
    public int points(int seat){return score>>(2*seat)&3;}
    public int after(){return score+(1<<(pass.winner()*2));}
    public boolean finalTouch(){return points(pass.winner())==1;}
    public int bearingCode(int seat){return code|((seat==0?3:1)<<23);}
    public float bearing(int seat){return SectSparring.bearing(bearingCode(seat));}
    public Vec3 place(BlockPos centre,int seat,FencingPass.Motion m){
        boolean lead=seat==pass.leader();
        return SectSparring.world(mark(centre,lane,seat),bearingCode(seat),m.x(lead),0,m.z(lead));
    }

    /** A second may ask for the opening or a counter. Opposing
     * requests of equal weight leave the initiative with the draw. */
    public static SandCard draw(long call,int score,long start,int wishA,int wishB,int boostA,int boostB){
        SandFighter red=red(call),blue=blue(call);
        int salt=(int)(call*53+floorDiv(call,8)*31+41);
        int round=(score&3)+(score>>2);
        int a=red.skill+boostA,b=blue.skill+boostB;
        int test=FencingPass.deal(red.ordinal(),round,salt,0,a,b);
        boolean lead=wishA==wishB?(test&16)!=0:wishA>wishB;
        var opener=lead?red:blue;
        int bits=FencingPass.deal(opener.ordinal(),round,salt,0,a,b);
        int code=lead?(bits|16):(bits&~16);
        // Power changes the odds. Pace follows the two fighters, even
        // if a coach leaves before the score is announced.
        return make(red,blue,lane(call),score,code,start);
    }
    public int firstBind(){
        for(var beat:pass.beats())if(beat.cue()==FencingPass.Cue.CROSS)return beat.tick();
        throw new IllegalStateException("An exhibition needs a crossing");
    }
    /** Both decisions have the same opening, motion and contact times.
     * An early signal changes only the last exchange. */
    public SandCard signal(boolean west,boolean east){
        if(west==east || west==(pass.winner()==0))return this;
        return make(red,blue,lane,score,code^32,start);
    }
    private static SandCard make(SandFighter red,SandFighter blue,int lane,int score,int code,long start){
        code=(code&(127|3<<21))|(red.skill<<7)|(blue.skill<<14);
        int first=(code&16)!=0?red.ordinal():blue.ordinal();
        int other=(code&16)!=0?blue.ordinal():red.ordinal();
        return new SandCard(red,blue,lane,score,code,start,new FencingPass(first,other,0,code));
    }

    // High bit separates the sand from the positive approach-street
    // signal. The low nibble also works while waiting on the rail.
    public static long rail(SandFighter fighter){return Long.MIN_VALUE|fighter.ordinal();}
    public static SandFighter fighter(long value){return value>=0 || (value>>7&3)==3?null:SandFighter.named((int)(value&15));}
    public long pack(int seat){
        return rail(side(seat))|((long)side(1-seat).ordinal()>>1)<<4|(long)lane<<7|(long)score<<9
            |(long)(code&127)<<13|(long)(code>>21&3)<<20|start<<22;
    }
    public static SandCard read(long value){
        if(value>=0)return null;
        long start=(value&Long.MAX_VALUE)>>>22;
        int lane=(int)(value>>7&3);
        if(start==0 || lane==3)return null;
        var a=fighter(value);
        var b=SandFighter.named((int)(value>>3&14)|(1-a.side()));
        int bits=(int)(value>>13&127)|(int)(value>>20&3)<<21;
        return make(a.side()==0?a:b,a.side()==1?a:b,lane,(int)(value>>9&15),bits,start);
    }
}
