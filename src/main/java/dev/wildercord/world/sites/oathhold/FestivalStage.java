package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static java.lang.Math.*;

/** Cues come from the steps themselves. A pause for conversation
 * costs the player neither a serve nor a perfect round. */
public final class FestivalStage {
    private FestivalStage(){}
    private static final int[] DRUMS={69,119,164,208,266,332};
    private static final int[] FEET={0,-2,2,0,2,-2};
    public static final int EARLY=8,LATE=6;
    public static final int GAME=1,LION=2,STAR=4,MOON=8,TOLD=16;
    public static int rounds(boolean west){return west?6:8;}
    public static int needed(boolean west){return west?4:5;}
    public static int prizes(int flags,boolean west,int points){
        if(points<needed(west))return flags;
        return flags | (west?LION:GAME) | (points>=rounds(west)?(west?MOON:STAR):0);
    }
    public static boolean complete(int flags){return (flags&(GAME|LION))==(GAME|LION);}
    public static boolean gold(int flags){return (flags&(STAR|MOON))==(STAR|MOON);}
    public record Cue(long time,int row,int index){
        public boolean inTime(long now){return time-EARLY<=now && now<=time+LATE;}
        public String place(boolean west){return row==0?"Middle":(row<0)==west?"Left":"Right";}
    }
    public static Cue next(boolean west,long from){
        if(west){
            long t=floorDiv(from,SunTroupe.LOOP)*SunTroupe.LOOP;
            for(int j=0;j<DRUMS.length;j++)if(t+DRUMS[j]>=from)return new Cue(t+DRUMS[j],FEET[j],j);
            return new Cue(t+SunTroupe.LOOP+DRUMS[0],FEET[0],0);
        }
        long n=floorDiv(from,FeatherPass.TURN);
        int r=(int)(n&7);
        if(n*FeatherPass.TURN+FeatherPass.touch(r)<from){
            n++;r=(r+1)&7;
        }
        return new Cue(n*FeatherPass.TURN+FeatherPass.touch(r),FeatherPass.row(r),r);
    }
    public static BlockPos copper(boolean west,int row){return new BlockPos(west?-44:44,1,268+row);}
    public static int lane(BlockPos local){
        int z=local.getZ()-268;
        if(local.getY()!=1 || abs(local.getX())!=44 || abs(z)>2 || z%2!=0)return 0;
        return local.getX()<0?-1:1;
    }
    public static int actor(boolean west,int k){return (west?7:1)+k;}
}
