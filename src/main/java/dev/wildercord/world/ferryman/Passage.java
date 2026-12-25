package dev.wildercord.world.ferryman;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.START;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.world.ferryman.FerrymanRules.*;

/** Threats stay moored to the old crossing. The anchor and the returning
 * chain use the same two positions, even after the first passenger leaves. */
public final class Passage {
    private Passage() {}

    private static final EncounterPattern[][] ANIMATIONS=new EncounterPattern[2][4];
    static {
        for(int phase=0;phase<2;phase++)for(int id=1;id<=3;id++)
            ANIMATIONS[phase][id]=trace(id,phase!=0,0,0,0,0,0,false,false);
    }

    public static EncounterPattern animation(int id,boolean second) {
        return ANIMATIONS[second?1:0][id];
    }

    private static StrikeField.Builder shore(boolean across,double from,double end) {
        var shape=draw();
        double half=(end-from)*.5;
        for(int sign:new int[]{1,-1}) {
            double v=sign*(from+half);
            if(across)shape.line(-ARENA,v,ARENA,v,half);
            else shape.line(v,-ARENA,v,ARENA,half);
        }
        return shape;
    }

    private static void haul(StrikeField.Builder shape,double x,double z) {
        if(x*x+z*z>1)shape.line(0,0,x,z,.87);
        else shape.circle(0,0,1.21);
        shape.ring(x,z,2.41,4.29);
    }

    public static EncounterPattern trace(int id,boolean second,float yaw,float worldX,float z,
                                         float worldX2,float z2,boolean paired,boolean across) {
        int lead=tell(id),rest=recovery(id);
        double angle=-Math.toDegrees(yaw),x=-worldX,x2=-worldX2;
        switch(id) {
            case SWEEP -> {
                var row=beat(lead,START,draw().fan(0,0,angle,0,SWEEP_REACH,Math.toDegrees(SWEEP_HALF_ANGLE)),1,REPEL)
                    .play("m1",Omen.SURGE);
                var back=beat(18,START,draw().floor().fan(0,0,angle+180,1.31,8.23,108)
                    .fan(0,0,angle,6.68,10.22,72),.66,DRAW).play("m4",Omen.TIDE);
                if(!second)return action("backstroke",rest,row,back);
                return action("low_water",rest,row,back,
                    beat(14,START,draw().floor().ring(0,0,2.32,5.8),.55,LAUNCH).play("m6",Omen.BREACH));
            }
            case ANCHOR -> {
                var spots=draw().circle(x,z,ANCHOR_RADIUS);
                var chain=draw().floor();haul(chain,x,z);
                if(paired) {
                    spots.circle(x2,z2,ANCHOR_RADIUS);
                    haul(chain,x2,z2);
                }
                var sink=beat(lead,START,spots,1,DRAW).play("m2",Omen.CHAIN);
                var drag=beat(22,START,chain,.7,DRAW).play("m5",Omen.NET);
                if(!second)return action("drop_anchor",rest,sink,drag);
                var lift=draw().circle(x,z,1.68);
                if(paired)lift.circle(x2,z2,1.68);
                return action("sunken_fare",rest,sink,drag,
                    beat(16,START,lift,.61,LAUNCH).play("m3",Omen.BREACH));
            }
            case WAKE -> {
                // An exposed crossing is safe for the first flood. It
                // becomes a low crest only after the banks have drained.
                var flood=beat(lead,START,shore(across,SAFE_HALF_WIDTH+.00001,ARENA),.9,DRAW)
                    .play("m3",Omen.TIDE);
                var crest=draw().floor();
                if(across)crest.line(-ARENA,0,ARENA,0,2.57);
                else crest.line(0,-ARENA,0,ARENA,2.57);
                var foam=beat(23,START,crest,.72,LAUNCH).play("m6",Omen.BREACH);
                if(!second)return action("washed_crossing",rest,flood,foam);
                return action("ebb_tide",rest,flood,foam,
                    beat(19,START,shore(across,4.7,9.67),.57,DRAW).play("m4",Omen.MAELSTROM));
            }
            default -> throw new IllegalArgumentException("Ferry "+id);
        }
    }
}
