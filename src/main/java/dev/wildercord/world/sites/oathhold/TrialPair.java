package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectSparring;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** The local second and the guest take turns demonstrating a lesson.
 * Both mats are three blocks between marks. The wide side of the mat
 * follows the street. The server calls the touch at the actual crossing. */
public record TrialPair(int school,int code,FencingPass pass){
    private static final SectCast[] PUPILS={SectCast.INNER,SectCast.INTERMEDIATE,SectCast.SENTINEL,SectCast.RINGER};
    private static final int[] HOUSES={MastersRules.EMBER,MastersRules.RIME,MastersRules.GALE,MastersRules.THUNDER};
    private static final String[] PLAYERS={"Yun Redcap","Ash the Reader","Miro West","Lark Underbell"};
    private static final int PRACTICE=12;
    private static final TrialPair[][] EVENTS=new TrialPair[2][PRACTICE];
    static{
        for(var r:GamesRoad.values())for(int i=0;i<PRACTICE;i++){
            int first=i&1;
            int school=house(r,first);
            int code=FencingPass.deal(school,i/2,19+r.ordinal(),0,86,82);
            code=first==0?(code|16):(code&~16);
            EVENTS[r.ordinal()][i]=new TrialPair(school,code,new FencingPass(school,house(r,first^1),0,code));
        }
    }
    public static TrialPair of(GamesRoad r,int round){return EVENTS[r.ordinal()][Math.floorMod(round,PRACTICE)];}
    public static SectCast pupil(GamesRoad r,int seat){return PUPILS[r.ordinal()*2+seat];}
    public static int house(GamesRoad r,int seat){return HOUSES[r.ordinal()*2+seat];}
    public static String name(GamesRoad r,int seat){return PLAYERS[r.ordinal()*2+seat];}
    public int bearingCode(int seat){return code|((seat==0?3:1)<<23);}
    public float bearing(int seat){return SectSparring.bearing(bearingCode(seat));}
    public static BlockPos floor(BlockPos origin,GamesRoad r){return origin.offset(r.x(GamesRoad.STAGE),1,r.z(-7));}
    public static BlockPos mark(BlockPos floor,int seat){return floor.offset(seat==0?-1:2,1,0);}
    public Vec3 place(BlockPos start,int seat,FencingPass.Motion step){
        boolean lead=seat==pass.leader();
        return SectSparring.world(start,bearingCode(seat),step.x(lead),0,step.z(lead));
    }
    public boolean call(int tick){
        if(tick<0 || tick>pass.duration())return false;
        // A little allowance for a listener reacting over the network.
        for(int i=-10;i<=2;i++){
            var beat=pass.cue(tick+i);
            if(beat!=null && beat.cue()==FencingPass.Cue.CROSS)return true;
        }
        return false;
    }
    public static long pack(int office,int round,long start){
        return (office+1L)|(long)Math.floorMod(round,PRACTICE)<<6|start<<10;
    }
    public static int officer(long signal){return (int)(signal&63)-1;}
    public static int round(long signal){return (int)(signal>>6&15);}
    public static long start(long signal){return signal>>>10;}
}
