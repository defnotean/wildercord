package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.BladeSweep;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.GuardPose;
import dev.wildercord.aura.world.SwordMesh;
import dev.wildercord.aura.world.FencingPass.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static dev.wildercord.aura.world.GuardPose.*;
import static java.lang.Math.*;

/** The two counterweighted suits at the old boat school. Coordinates in
 * sixteenths from the brass print under the guest. Both the instructor's
 * feet and the edge in the server sweep come from the same keys.
 * A contact is a torn ribbon. The practice floor never deals damage. */
public enum RailLesson {
    BOOM("Under the boom",Cut.DUCK,-1,1.105F,READY.body(-8,-11,0,-1,3,0).lead(2,0,-6,36,45,41),
        WIDE.body(1,-56,-5,-1,-4,1).lead(4,4,2,124,4,89).free(2,1,-8),
        READY.body(0,-41,0,-.6F,2,1).lead(4,4,-5,60,0,90).free(-1,1,-7),
        READY.body(-2,14,0,-1,4,0).lead(-3,4,-7,-6,0,90).free(-3,-1,3),
        READY.body(-3,56,0,-1,4,0).lead(-5,4,-6,-72,0,90).free(-3,-2,6),
        FOLLOW.body(-5,68,9,-2,5,0).lead(-7,2,-3,-117,-14,61), 29),
    CHAIN("Over the chain",Cut.JUMP,-1,1.105F,DRAW.body(-11,24,6,-4,-2,1).lead(-6,0,-4,-35,24,-23),
        LEFT.body(-24,67,9,-4,-6,2).lead(-6,-5,-4,-111,-13,-81).free(0,1,6),
        LEFT.body(-21,41,-8,-5,1,1).lead(-6,-6,-2,-69,-9,-89).free(-3,-2,4),
        DOWN.body(-22,6,-8,-5,5,0).lead(-4,-6,-5,-3,-9,-89).free(-3,5,-1),
        DRAW.body(-24,-37,-9,-5,6,0).lead(2,-6,-4,59,-8,-89).free(2,5,-5),
        PAST.body(-17,-69,-12,-4,3,2).lead(7,-3,1,124,7,-78), 31),
    GUNWALE("Under the gunwale",Cut.DUCK,-1,1.105F,ROOF.body(10,26,13,-2,4,2).lead(-3,3,-4,-57,49,-41),
        LEFT.body(4,56,-6,-2,-6,0).lead(-7,5,-1,-126,9,-81).free(-3,2,2),
        LEFT.body(2,47,0,-1,2,1).lead(-6,4,-3,-69,0,-90).free(-2,3,3),
        READY.body(1,6,0,-1,4,0).lead(-5,4,-6,-2,0,-90).free(2,0,2),
        READY.body(-2,-43,0,-1,5,0).lead(-1,4,-7,60,0,-90).free(3,2,-4),
        PAST.body(-6,-62,1,-1,4,1).lead(7,-3,1,117,-21,-78), 35),
    HAWSER("Break the hawser",Cut.JUMP,-1,1.105F,COVER.body(-4,-28,-7,-2,1,0).lead(4,4,-3,78,26,65),
        DRAW.body(-30,-62,-6,-5,-5,1).lead(7,-6,-1,113,-5,76).free(5,4,-2),
        DRAW.body(-24,-44,-7,-5,2,2).lead(1,-6,-4,68,-8,88).free(4,1,-6),
        DOWN.body(-21,-4,-8,-5,6,0).lead(-6,-6,-5,3,-9,89).free(2,6,-4),
        DOWN.body(-21,43,-8,-4,6,0).lead(-7,-6,-3,-66,-11,89).free(-5,3,6),
        FOLLOW.body(-15,67,8,-3,3,1).lead(-7,-2,2,-133,10,61), 27),
    KEEL("Clear the keel",Cut.CHOP,1,1.175F,COIL.body(-7,-4,7,-2,-3,0).lead(-4,2,-4,-11,47,-26),
        HIGH.body(7,-21,8,-2,-6,0).lead(-4,6,-1,9,137,1).free(4,5,-3),
        HIGH.body(10,-9,1,-2,1,1).lead(-6,6,-1,0,79,0).free(5,5,-2),
        DROP.body(-17,2,0,-2,5,0).lead(-6,0,-6,0,2,0).free(6,1,-7),
        DOWN.body(-34,4,2,-4,6,0).lead(-6,-4,-5,-1,-35,1).free(5,-3,-6),
        DOWN.body(-41,12,3,-5,7,0).lead(-5,-5,-5,5,-41,3).free(6,-4,-5), 32),
    NEEDLE("Pass the needle",Cut.STAB,1,1.175F,READY.body(-12,9,14,-2,3,1).lead(-4,-3,-6,4,31,18),
        COIL.body(-15,-43,-11,-4,-7,0).lead(0,-4,3,-21,7,28).free(3,3,-7),
        COIL.body(-13,-23,-5,-3,3,3).lead(-3,-5,1,-8,1,7).free(-2,1,-7),
        LUNGE.body(-22,0,0,-3,6,0).lead(-6,-3,-6,0,2,0).free(-4,-1,6),
        LUNGE.body(-28,8,1,-3,7,0).lead(-6,-3,1,1,2,0).free(-4,-4,7),
        FOLLOW.body(-22,21,7,-4,5,1).lead(-5,-4,-4,-11,-13,37), 28),
    MAUL("Out of the socket",Cut.CHOP,1,1.175F,COVER.body(-19,-25,-1,-4,-5,1),
        ROOF.body(-3,23,5,-2,6,1).lead(-6,4,-1,-64,84,-5).free(4,5,-3),
        HIGH.body(4,6,1,2,6,2).lead(-6,6,-1,0,76,0).free(4,4,-3),
        DROP.body(-20,-4,-1,-3,6,0).lead(-6,-1,-6,0,4,0).free(4,-1,-7),
        DOWN.body(-36,-6,1,-4,7,0).lead(-6,-5,-4,0,-45,0).free(5,-4,-6),
        DOWN.body(-40,-7,6,-6,7,0).lead(-5,-5,-6,-4,-51,0).free(5,-5,-4), 34),
    LEVER("Slip the lever",Cut.RISE_UP,1,1.175F,SLIP.body(-2,-16,-7,-2,5,1).lead(1,-3,-5,9,42,1),
        KNEEL.body(-31,-48,-7,-6,-4,2).lead(-1,-1,-1,25,-17,3).free(2,-6,-7),
        DOWN.body(-31,-8,-5,-5,3,1).lead(-6,-3,-4,-1,-32,2).free(4,-4,-6),
        LUNGE.body(-21,0,2,-3,6,0).lead(-6,-4,-6,0,11,1).free(5,-5,-5),
        RISE.body(8,-8,6,-1,4,1).lead(-6,4,-4,0,81,2).free(5,3,-4),
        HIGH.body(15,-46,8,-2,1,1).lead(-6,6,1,53,126,4).free(4,4,0), 31);

    public enum Cut{
        DUCK("Duck","Bend your knees before the edge reaches your collar."),
        JUMP("Jump","Jump when the brass weight drops."),
        CHOP("Step aside","A long axe stroke. Step aside and stay there until the return."),
        STAB("Step aside","Watch the forward shoulder. Slip away before it uncoils."),
        RISE_UP("Step aside","The blade comes up from the ground. Take one long step sideways.");
        public final String call,help;
        Cut(String call,String help){this.call=call;this.help=help;}
    }

    public static final int X=-537,Z=53,LENGTH=64;
    public final String name;
    public final Cut action;
    public final int side,hit;
    public final float height;
    public final SwordMesh sword;
    private final List<Beat> keys;
    private final BladeSweep[] arc=new BladeSweep[11];

    RailLesson(String name,Cut action,int side,float height,GuardPose set,GuardPose load,GuardPose open,
               GuardPose cut,GuardPose out,GuardPose spent,int hit){
        this.name=name;
        this.action=action;
        this.side=side;
        this.height=height;
        this.hit=hit;
        this.sword=SwordMesh.SCHOOL.get(side<0?"rime":"iron");
        var wait=side<0?SALUTE:BRACE;
        int wing=side<0?1:-1;
        int hip=wing*(load.raised()>0?4:-3);
        boolean feint=hit>33;
        var dip=side<0?CROUCH.lead(-5,-4,-5,-64,0,-71):DRAW.lead(1,-3,-2,-38,31,-4);
        int range=side<0?43:53;
        boolean thrust=action==Cut.STAB;
        boolean rising=action==Cut.RISE_UP;
        keys=List.of(
            key(0,wait,0,65,Cue.STEP),
            key(9,set,hip,59,Cue.STEP),
            key(feint?hit-17:11,feint?dip:set,feint?wing*5:hip,feint?53:59,Cue.STEP),
            key(hit-11,load,6*wing,64,Cue.STEP),
            key(hit-6,load,5*wing,63,Cue.CHECK),
            key(hit-3,open,1,range+(rising?19:thrust?12:5),Cue.STEP),
            key(hit,cut,0,range,Cue.CUT),
            key(hit+3,out,0,side<0?range-1:rising?range:64,Cue.CUT),
            key(hit+8,spent,-3*wing,side<0?range-1:81,Cue.MISS),
            key(hit+16,set,-5*wing,side<0?53:71,Cue.RETURN),
            key(61,wait,0,65,Cue.STEP),
            key(LENGTH,wait,0,65,Cue.STEP));
        for(int i=0;i<arc.length;i++){
            var samples=new ArrayList<Matrix4f>(9);
            for(int k=0;k<=8;k++)samples.add(weapon(hit-4+i+k/8F));
            arc[i]=new BladeSweep(sword,samples,height);
        }
    }
    private static Beat key(int t,GuardPose g,float x,float z,Cue cue){
        return new Beat(t,new Side(g,x,z),new Side(READY,-x,0),cue,null);
    }
    public static BlockPos print(BlockPos home,int side){return home.offset(X,0,Z*side);}
    /** The counterweights run continuously. A new visitor joins the
     * next complete stroke. Spectators and students see the same suit. */
    public record Frame(RailLesson form,int age){
        public int until(){return form.hit-age;}
    }
    public static Frame frame(int side,long now){
        long t=now+(side<0?0:37);
        return new Frame(act(side,(int)floorDiv(t,LENGTH)),floorMod(t,LENGTH));
    }
    static long first(int side,long now){
        int age=frame(side,now).age;
        return now-age+(age<=3?0:LENGTH);
    }
    public static RailLesson act(int side,int pass){
        return switch(floorMod(pass,4)){
            case 0 -> side<0?BOOM:KEEL;
            case 1 -> side<0?CHAIN:NEEDLE;
            case 2 -> side<0?GUNWALE:MAUL;
            default -> side<0?HAWSER:LEVER;
        };
    }
    public Motion sample(float age){
        float t=Math.clamp(age,0,LENGTH);
        int i=1;
        while(i+1<keys.size() && keys.get(i).tick()<=t)i++;
        var a=keys.get(i-1);var b=keys.get(i);
        float u=(t-a.tick())/(b.tick()-a.tick());
        float f=b.cue()==Cue.CUT?u:a.cue()==Cue.CUT?1-(1-u)*(1-u):u*u*(3-2*u);
        return new Motion(a,b,f,t);
    }
    public FighterRig.Pose pose(Motion m,boolean body){
        return FighterRig.pose(m,true,height,sword,body,side>0 && action!=Cut.STAB?.93F:0);
    }
    public Matrix4f weapon(float age){
        var m=sample(age);
        var grip=pose(m,false).weapon();
        return new Matrix4f().scaling(side/16F,1/16F,side/16F).translate(m.x(true),0,m.z(true))
            .scale(height).mul(grip);
    }
    public boolean live(int age){return age>=hit-3 && age<=hit+7;}
    public boolean touched(int age,Vec3 mark,AABB body){return live(age) && arc[age-hit+3].hits(mark,body);}
}
