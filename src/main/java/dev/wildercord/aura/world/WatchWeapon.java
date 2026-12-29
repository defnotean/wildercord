package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static java.lang.Math.*;

/**
 * One two-handed drill shared by the constable and the renderer. The
 * shaft runs along grip_right's Y axis. The leading hand slides on it.
 * Each end of the reach is clamped at the shoulder before solving the
 * weapon direction, so a shortened grip shortens the actual stroke.
 */
public final class WatchWeapon {
    private WatchWeapon(){}
    private static final float DEG=(float)PI/180;
    public enum Action {
        NONE(0,0,0), SET(9,0,0), WALK(24,0,0), POST(16,0,0),
        THRUST(32,12,18), SWING(38,15,23), DRIVE(27,9,15),
        CHECK(18,0,0), STUMBLE(20,0,0), SIGNAL(22,0,0), YIELD(26,0,0), STAND(12,0,0);
        public final int duration,first,last;
        Action(int total,int first,int last){duration=total;this.first=first;this.last=last;}
        public boolean strike(){return first>0;}
        public boolean active(float time){return strike() && time>first && time<=last;}
        private static final Action[] ALL=values();
        public static Action of(long cue){int code=(int)(cue&15);return code<ALL.length?ALL[code]:NONE;}
        public long send(long now,float bearing){
            return this==NONE?0:now<<20 | (long)(round(bearing*(65536F/360))&65535)<<4 |ordinal();
        }
        public static float bearing(long cue){return (short)(cue>>>4)*(360F/65536);}
        public static long start(long cue){return cue>>>20;}
    }

    private record Form(float yaw,float lean,float roll,float lift,
                        float x,float y,float z,float a,float b,float c,float edge) {
        Form toward(Form end,float amount){
            float t=clamp(amount,0,1);
            t=t*t*(3-2*t);
            return new Form(yaw+(end.yaw-yaw)*t,lean+(end.lean-lean)*t,roll+(end.roll-roll)*t,
                lift+(end.lift-lift)*t,x+(end.x-x)*t,y+(end.y-y)*t,z+(end.z-z)*t,
                a+(end.a-a)*t,b+(end.b-b)*t,c+(end.c-c)*t,edge+(end.edge-edge)*t);
        }
    }
    private static final Form READY=new Form(-16,-6,1,-1.01F, 4,15,-3, -4,19,-8,4);
    private static final Form BRACE=new Form(-5,-9,-2,-1.83F, 5,15,-5, -4,21,-6,15);
    private static final Form LOW=new Form(-32,-3,1,-1.46F, 3,16,1, -2,17,-7,5);
    private static final Form POINT=new Form(-41,-12,3,-2.15F, .66F,16,-3, -.15F,16.85F,-11.3F,7);
    private static final Form INSIDE=new Form(-1,1,-2,-1.24F, 5,16,-2, -5,17,-2,4);
    private static final Form SHOVE=new Form(-3,-15,-3,-1.82F, 5,16,-10, -5,17,-10,4);
    private static final Form RAISE=new Form(-31,4,-8,-1.61F, 3,15,2, -4,20,-6,-46);
    private static final Form FALL=new Form(-37,-14,1,-2.31F, 1,18,-2, -1,15,-10,-49);
    private static final Form WIDE=new Form(-29,-15,6,-1.93F, 4,18,-4, 1,15,-10,-36);
    private static final Form RECOVER=new Form(-3,9,-6,-1.71F, 5,14,-2, -4,17,-5,13);
    private static final Form UPRIGHT=new Form(-7,1,-1,-.31F, 8,15,-5, -6,14,-2,2);
    private static final Form BREATHE=new Form(-17,-8,2,-1.21F, 4,14,-3, -4,18,-8,5);

    private static Form act(Action move,float time){
        float t=clamp(time,0,move.duration);
        return switch(move){
            case SET->UPRIGHT.toward(READY,t/8);
            case STAND->READY.toward(UPRIGHT,(t-2)/10);
            case POST->t<5?READY.toward(BRACE,t/5):BRACE.toward(READY,(t-11)/5);
            case THRUST->t<12?READY.toward(LOW,t/9):
                t<18?LOW.toward(POINT,(t-12)/4.75F):POINT.toward(READY,(t-19)/12);
            case SWING->t<15?READY.toward(RAISE,t/13):
                t<20?RAISE.toward(FALL,(t-15)/5):t<23?FALL.toward(WIDE,(t-20)/3):
                WIDE.toward(READY,(t-24)/13);
            case DRIVE->t<9?READY.toward(INSIDE,t/7):
                t<15?INSIDE.toward(SHOVE,(t-9)/5):SHOVE.toward(READY,(t-16)/10);
            case CHECK->t<4?BRACE.toward(RECOVER,t/4):RECOVER.toward(READY,(t-6)/11);
            case STUMBLE->t<5?READY.toward(RECOVER,t/5):RECOVER.toward(READY,(t-9)/10);
            case YIELD->READY.toward(BREATHE,(float)(.5-.5*cos(2*PI*t/26)));
            case SIGNAL->t<6?READY.toward(LOW,t/6):LOW.toward(READY,(t-16)/6);
            default->READY.toward(BREATHE,(float)(.5-.5*cos(2*PI*t/24)));
        };
    }
    public record Pose(Map<String,Quaternionf> body,float lift,Vector3f dominant,
                       Vector3f lead,Quaternionf rotation,float gap) {
        public Matrix4f world(float yaw,float scale){
            return new Matrix4f().rotateY((180-yaw)*DEG).scale(scale/16)
                .translate(dominant).rotate(rotation);
        }
    }
    static final float SHOULDER=5.31F;
    private static Vector3f fit(Quaternionf spine,float lift,int side,Vector3f palm){
        var shoulder=FencerFit.shoulder(spine,lift,side,SHOULDER);
        var a=palm.sub(shoulder);
        return a.mul(clamp(a.length(),1.47F,9.877F)/max(.0001F,a.length())).add(shoulder);
    }
    public static Pose pose(Action move,float time,boolean render){
        Form f=act(move,time);
        boolean step=move==Action.WALK || move==Action.YIELD;
        float phase=step?(float)sin(time*4*PI/move.duration):0;
        float push=move.strike()?clamp((time-move.first+4)/5F,0,1)*
            clamp((move.duration-1-time)/7F,0,1):0;
        float lift=f.lift-.31F*abs(phase);
        var spine=new Quaternionf().rotationYXZ(f.yaw*DEG,f.lean*DEG,(f.roll+phase*2)*DEG);
        var r=fit(spine,lift,1,new Vector3f(f.x,f.y,f.z));
        var l=fit(spine,lift,-1,new Vector3f(f.a,f.b,f.c));
        // The shaft is 1.12 pixels forward of the grip socket on both
        // fists. Solve the line between hands, then turn the edge.
        Vector3f axis=new Vector3f(l).sub(r);
        float gap=axis.length();
        var turn=new Quaternionf().rotationTo(0,1,0,axis.x,axis.y,axis.z).rotateY(f.edge*DEG);
        if(!render)return new Pose(Map.of(),lift,r,l,turn,gap);
        Map<String,Quaternionf> out=new HashMap<>(20);
        out.put("body",spine);
        out.put("head",new Quaternionf(spine).conjugate().rotateY((move==Action.SIGNAL?24:0)*DEG)
            .rotateX((f.lean*.2F-4)*DEG));
        out.put("cape",new Quaternionf().rotateX((-8-push*17+phase*6)*DEG));
        out.put("crest",new Quaternionf().rotationZYX((-f.roll-phase*7)*DEG,0,-f.lean*.73F*DEG));
        out.put("hem",new Quaternionf().rotateX((-4-push*8)*DEG).rotateY(-f.yaw*DEG*.43F));
        var fore=FencerFit.reachAndOrient(out,spine,lift,1,r,SHOULDER);
        out.put("grip_right",new Quaternionf(fore).conjugate().mul(turn));
        FencerFit.reach(out,spine,lift,-1,l,SHOULDER);
        if(move==Action.SIGNAL && time>3 && time<20){
            float wave=clamp((time-3)*.2F,0,1)*clamp((20-time)*.2F,0,1);
            FencerFit.reach(out,spine,lift,-1,new Vector3f(l).lerp(new Vector3f(-9,27,-7),wave),SHOULDER);
        }
        for(int side:new int[]{1,-1}){
            float stride=phase*side*(move==Action.YIELD?-1:1);
            float slope=max(0,(float)cos(time*4*PI/move.duration)*side)*1.823F;
            float high=step?slope:0;
            float z=step?stride*3.54F:side*(1.553F+push*1.031F);
            FencerFit.plant(out,lift,side,2.07F,side*(3.242F+.42F*push),high,z,high*14);
        }
        return new Pose(out,lift,r,l,turn,gap);
    }

    private static final class Head {
        static final OathSteel.Mesh IRON=read();
        static OathSteel.Mesh read(){
            var geo=OathSteel.resource("models/entity/folk/city_watchman.geo.json")
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            for(var node:geo.getAsJsonArray("bones")){
                var part=node.getAsJsonObject();
                if(!part.get("name").getAsString().equals("grip_right"))continue;
                // Pennants have a cloth dye. Strike with the haft, its
                // ferrules, blade and beak, never with fluttering cloth.
                var cubes=part.getAsJsonArray("cubes");
                cubes.asList().removeIf(cube->cube.getAsJsonObject().getAsJsonObject("uv").entrySet()
                    .stream().anyMatch(e->e.getValue().getAsJsonObject().has("wildercord_dye")));
                return OathSteel.mesh(part,OathSteel.vec(part.get("pivot")),List.of("grip_right"));
            }
            throw new IllegalStateException("No halberd");
        }
    }
    public static BladeSweep pass(Action action,int age,int style,float yaw,Vec3 step){
        if(!action.active(age))throw new IllegalArgumentException("Outside a stroke");
        float scale=CityDress.height(Archetype.CITY_WATCHMAN,style);
        var positions=new ArrayList<Matrix4f>(10);
        for(int i=0;i<=9;i++){
            float u=i/9F;
            positions.add(pose(action,age-1+u,false).world(yaw,scale)
                .translateLocal((float)step.x*u,(float)step.y*u,(float)step.z*u));
        }
        return new BladeSweep(Head.IRON.vertices(),Head.IRON.quads(),positions,4);
    }
}
