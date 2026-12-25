package dev.wildercord.aura.world;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.MojitoRules.*;

/** Visual responses of Mojito's grove. Receive real animation cues and
 * trajectories. Never choose a target, deal damage, consume AI randomness,
 * or replace the player's blocks. */
final class MojitoWake {
    private MojitoWake(){}
    private static final int MINT=0x7cffb2;
    private static final int GOLD=0xffcf60;
    private static final StrikeField.Height LOW=StrikeField.Height.FLOOR;
    private static final StrikeField.Height FULL=StrikeField.Height.FULL;

    static void brace(ServerLevel level,int move,Vec3 start,Vec3 forward,int tell){
        switch(move){
            case SWEEP -> Omen.MOWN.fan(level,start,forward,0,SWEEP_REACH,102,LOW,MINT,tell,false);
            case CHASE -> Omen.TAILSPIN.field(level,start,0,CHASE_REACH,FULL,MINT,tell,false);
            case SHAKE -> Omen.COLLAR.field(level,start,0,SHAKE_RADIUS,FULL,MINT,tell,false);
            case HOWL -> Omen.BAY.field(level,start,.72,2.55,LOW,MINT,tell,false);
            case ZOOMIES -> Omen.SCENT.field(level,start,0,2.13,FULL,MINT,tell,false);
            case BOLTS -> {
                Vec3 across=new Vec3(-forward.z,0,forward.x).scale(2.19);
                for(int s:new int[]{-1,1})Omen.FLANK.field(level,start.add(across.scale(s)),0,1.38,
                    StrikeField.Height.HIGH,MINT,tell,false);
            }
            default -> {}
        }
    }

    static void chop(ServerLevel level,Vec3 start,Vec3 heading,int ticks){
        Omen.ROOTCUT.path(level,start.add(heading.scale(.5)),start.add(heading.scale(CHOP_LENGTH)),
            CHOP_WIDTH,FULL,MINT,Math.min(4,ticks+1),false);
    }

    static void split(ServerLevel level,Vec3 start,Vec3 heading,boolean impact){
        Omen.ROOTCUT.path(level,start.add(heading.scale(CHOP_LENGTH-.5)),start.add(heading.scale(CRACK_LENGTH)),
            CRACK_WIDTH,FULL,GOLD,impact?6:CHOP_CRACK,impact);
    }

    static void rush(ServerLevel level,Vec3 start,Vec3 heading,boolean sword){
        double height=sword?FETCH_HEIGHT:.92;
        double length=sword?2.5+FETCH_RANGE+FETCH_THROW:DASH_TICKS*DASH_SPEED;
        Vec3 from=start.add(0,height,0);
        Vec3 end=from.add(heading.scale(length));
        var hit=level.clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,
            net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if(hit.getType()!=HitResult.Type.MISS)end=hit.getLocation();
        if(end.distanceToSqr(from)<.25)return;
        (sword?Omen.RETRIEVE:Omen.SCENT).path(level,start,end.add(0,-height,0),
            sword?SWORD_RADIUS:2.4,FULL,MINT,4,false);
    }

    static void spin(ServerLevel level,Vec3 middle){
        Omen.TAILSPIN.field(level,middle,0,CHASE_REACH,FULL,MINT,5,false);
    }

    static void shake(ServerLevel level,Vec3 start){
        Omen.COLLAR.field(level,start,0,SHAKE_RADIUS,FULL,MINT,7,true);
    }

    static void paw(ServerLevel level,Vec3 landing,int life,boolean impact){
        Omen.PAWFALL.field(level,landing,0,POUNCE_RADIUS,FULL,MINT,life,impact);
    }

    static void clod(ServerLevel level,Vec3 landing,boolean impact){
        Omen.CLOD.field(level,landing,0,DIG_RADIUS,FULL,GOLD,impact?6:DIG_FLIGHT,impact);
    }

    static void wave(ServerLevel level,Vec3 at,double r0,double r1){
        Omen.BAY.field(level,at,Math.max(0,r0-.5),r1+.5,LOW,MINT,3,true);
    }

    static void track(ServerLevel level,Vec3 at){
        Omen.SCENT.field(level,at,0,TRAIL_RADIUS,LOW,MINT,TRAIL_TICKS,false);
    }
}
