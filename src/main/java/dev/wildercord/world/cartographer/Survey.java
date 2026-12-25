package dev.wildercord.world.cartographer;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.START;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.world.cartographer.CartographerRules.*;

/** The astrolabe plots world bearings, so the meridians stay fixed to the
 * pedestal even when the telescope turns. Local across is negative world X. */
public final class Survey {
    private Survey() {}

    private static final EncounterPattern[][] ANIMATIONS=new EncounterPattern[2][4];
    static {
        for(int phase=0;phase<2;phase++)for(int id=1;id<=3;id++)
            ANIMATIONS[phase][id]=trace(id,phase!=0,0,0,0,false);
    }

    public static EncounterPattern animation(int id,boolean second) {
        return ANIMATIONS[second?1:0][id];
    }

    static StrikeField.Builder needles(double angle) {
        return draw().circle(0,0,.84).spokes(0,0,3,angle,0,SWEEP_REACH,.82);
    }

    static StrikeField.Builder gridField(boolean across) {
        var shape=draw();
        for(int sign:new int[]{1,-1}) {
            for(double edge:new double[]{SAFE_HALF_WIDTH,6.62,11.48}) {
                double half=Math.min(1.39,(ARENA-edge)/2);
                double v=sign*(edge+half);
                if(across)shape.line(-ARENA,v,ARENA,v,half);
                else shape.line(v,-ARENA,v,ARENA,half);
            }
        }
        return shape;
    }

    public static EncounterPattern trace(int id,boolean second,float yaw,float worldX,float z,boolean across) {
        int lead=tell(id),rest=recovery(id);
        double angle=-Math.toDegrees(yaw),x=-worldX;
        switch(id) {
            case SWEEP -> {
                var first=beat(lead,START,needles(angle),.94,RIGHT).play("m1",Omen.CRYSTAL);
                var split=beat(17,START,draw().high().spokes(0,0,3,angle+60,1.31,11.72,1.27),.71,LEFT)
                    .play("m4",Omen.STAR);
                if(!second)return action("three_bearings",rest,first,split);
                return action("true_north",rest,first,split,
                    beat(15,START,draw().floor().ring(0,0,5.9,9.9).spokes(0,0,3,angle+30,.67,5.9,.77),
                        .63,LAUNCH).play("m3",Omen.GILT));
            }
            case PLUMB -> {
                var plumb=beat(lead,START,draw().circle(x,z,PLUMB_RADIUS),1,DRAW).play("m2",Omen.GILT);
                var mirror=beat(21,START,draw().ring(x,z,2.38,4.88).high().spokes(x,z,4,45,4.76,8,.81),
                    .76,REPEL).play("m5",Omen.CRYSTAL);
                if(!second)return action("glass_plumb",rest,plumb,mirror);
                return action("antipodes",rest,plumb,mirror,
                    beat(18,START,draw().circle(-x,-z,2.77).circle(x,z,2.21),.65,LAUNCH).play("m6",Omen.STAR));
            }
            case GRID -> {
                var first=beat(lead,START,gridField(across),.88,NONE).play("m3",Omen.CRYSTAL);
                var secondPass=beat(23,START,gridField(!across),.77,NONE).play("m6",Omen.RIFT);
                if(!second)return action("faulted_atlas",rest,first,secondPass);
                return action("midnight_atlas",rest,first,secondPass,
                    beat(17,START,draw().high().spokes(0,0,8,0,0,14,1.37),.63,DROP).play("m1",Omen.STAR));
            }
            default -> throw new IllegalArgumentException("Survey "+id);
        }
    }
}
