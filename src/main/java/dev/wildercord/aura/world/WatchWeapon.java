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
 * The same drill drives a watchman and their collision mesh. The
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
        public long send(long now,float bearing){return send(now,bearing,false);}
        // This transient cue holds the action (4), bearing (16), start
        // tick (36), interrupted pose (7) and rank at the draw (1).
        // Carry the actual interrupted stroke into the recoil. Even a
        // late observer needs only the current cue.
        private static final long CLOCK=(1L<<36)-1;
        public long send(long now,float bearing,boolean veteran){return send(now,bearing,veteran,0);}
        public long send(long now,float bearing,boolean veteran,long previous){
            if(this==NONE)return 0;
            long cue=(veteran?Long.MIN_VALUE:0) | (now&CLOCK)<<20
                | (long)(round(bearing*(65536F/360))&65535)<<4 | ordinal();
            Action old=of(previous);
            if((this==CHECK || this==STUMBLE) && (old.strike() || old==POST)){
                int tick=age(now,previous)-(this==CHECK?old.first:0);
                cue|=((long)old.ordinal()<<60) | ((long)clamp(tick,0,15)<<56);
            }
            return cue;
        }
        public static float bearing(long cue){return (short)(cue>>>4)*(360F/65536);}
        public static long start(long cue){return (cue>>>20)&CLOCK;}
        public static int age(long now,long cue){return (int)(now-start(cue));}
        public static boolean veteran(long cue){return cue<0;}
    }

    private record Form(float yaw,float lean,float roll,float lift,
                        float x,float y,float z,float a,float b,float c,float edge) {
        Form toward(Form end,float amount){
            float t=blend(amount);
            return new Form(yaw+(end.yaw-yaw)*t,lean+(end.lean-lean)*t,roll+(end.roll-roll)*t,
                lift+(end.lift-lift)*t,x+(end.x-x)*t,y+(end.y-y)*t,z+(end.z-z)*t,
                a+(end.a-a)*t,b+(end.b-b)*t,c+(end.c-c)*t,edge+(end.edge-edge)*t);
        }
    }
    private static final Form READY=new Form(-16,-6,1,-1.01F, 4.11F,15,-3.48F, -4,19,-8,4);
    private static final Form BRACE=new Form(-5,-9,-2,-1.83F, 5,15,-5, -4,21,-6,15);
    // Keep the rear glove outboard. The butt must slide past the
    // breastplate while the point comes across the centre line.
    private static final Form LOW=new Form(-32,-3,1,-1.46F, 7.18F,16,-.37F, 2.16F,17.2F,-7.92F,5);
    private static final Form POINT=new Form(-41,-12,3,-2.15F, 6.17F,16.5F,-3.9F, 3.58F,16.85F,-11.47F,7);
    private static final Form INSIDE=new Form(-1,1,-2,-1.24F, 5,16,-4.04F, -5,17,-4.44F,4);
    private static final Form SHOVE=new Form(-3,-15,-3,-1.82F, 5,16,-10, -5,17,-10,4);
    private static final Form RAISE=new Form(-31,4,-8,-1.61F, 8.1F,15,-.9F, -.6F,20,-8.4F,-46);
    private static final Form FALL=new Form(-37,-14,1,-2.31F, 7.2F,18,-4.91F, 3.7F,15,-11.5F,-49);
    private static final Form WIDE=new Form(-29,-15,6,-1.93F, 7.35F,18,-6.17F, 4.15F,15,-10.8F,-36);
    private static final Form RECOVER=new Form(-3,9,-6,-1.71F, 5,14,-3.44F, -4,17,-6.29F,13);
    // Start with the butt planted beside the right boot, the other
    // glove on the belt, as it is in the watchman's street animation.
    private static final Form UPRIGHT=new Form(-10,-1,-1,-.5808F, 10.55F,21.847F,-.93F, -4.788F,17.64F,-5.03F,2);
    // Same distance as POST_GRIP in folk_street_motion.py. On the draw
    // the lower hand slides down before the second glove bears weight.
    private static final float HIGH_GRIP=5.721F;
    private static final Form DRAW=new Form(-22,-6,-4,-.91F, 8.31F,18.95F,-4.3F, -5.31F,20.9F,-6.1F,12);
    private static final Form SETTLE=new Form(-31,-4,-5,-1.73F, 4.9F,16.9F,-2.93F, -3,20.71F,-9.8F,11);
    private static final Form PLANT=new Form(-19,-12,3,-2.4F, 4.22F,17.64F,-4, -3.12F,21.26F,-8.41F,-16);
    private static final Form POISE=new Form(-34,-6,-5,-1.84F, 4.77F,17.57F,-2.89F, -2.84F,20.21F,-9.81F,13);
    private static final Form ROLL=new Form(-42,-1,5,-2.01F, 7.61F,16.03F,-.34F, .8F,20.92F,-7.68F,-18);
    private static final Form SHORT=new Form(-11,-7,1,-2.13F, 4.25F,17,-4.78F, -4.4F,18.1F,-5.39F,-4);
    private static final Form STAGGER=new Form(7,14,-11,-1.85F, 5.41F,13.6F,-3.98F, -6.82F,16.8F,-6.62F,35);
    private static final Form BREATHE=new Form(-17,-8,2,-1.21F, 4,14,-3.41F, -4,18,-8,5);

    private static float blend(float x){
        float t=clamp(x,0,1);
        return t*t*(3-2*t);
    }
    private static float load(Action move,float t,boolean trained){
        return switch(move){
            case SET->clamp(t/(trained?6.62F:8.46F),0,1);
            case STAND->clamp((11.7F-t)/10.3F,0,1);
            default->1;
        };
    }
    static boolean twoHands(Action move,float time,boolean trained){
        return load(move,time,trained)>=.86F && (move!=Action.SIGNAL || time<=3 || time>=20);
    }
    private static Form act(Action move,float time,boolean trained){
        float t=clamp(time,0,move.duration);
        if(move==Action.SET || move==Action.STAND){
            float q=load(move,t,trained);
            return q<.43F?UPRIGHT.toward(DRAW,q/.43F):DRAW.toward(trained?SETTLE:READY,(q-.43F)/.57F);
        }
        if(move.strike() && t>=move.first && t<=move.last){
            return switch(move){
                case THRUST->LOW.toward(POINT,(t-12)/4.75F);
                case SWING->t<20?RAISE.toward(FALL,(t-15)/5):FALL.toward(WIDE,(t-20)/3);
                case DRIVE->INSIDE.toward(SHOVE,(t-9)/5);
                default->throw new IllegalStateException("Missing stroke "+move);
            };
        }
        // The veteran starts lower and presents the edge sooner. Both
        // ranks arrive on the same contact arc, then recover differently.
        if(trained)return switch(move){
            case POST->t<4?SETTLE.toward(PLANT,t/4):PLANT.toward(SETTLE,(t-11)/5);
            case THRUST->t<7?SETTLE.toward(ROLL,t/7):t<12?ROLL.toward(LOW,(t-7)/5):
                POINT.toward(SETTLE,(t-19)/8);
            case SWING->t<9?SETTLE.toward(ROLL,t/8):t<15?ROLL.toward(RAISE,(t-9)/6):
                WIDE.toward(SETTLE,(t-24)/9);
            case DRIVE->t<6?SETTLE.toward(SHORT,t/6):t<9?SHORT.toward(INSIDE,(t-6)/3):
                SHOVE.toward(SETTLE,(t-16)/7);
            case CHECK->t<4?PLANT.toward(ROLL,t/4):ROLL.toward(SETTLE,(t-5)/8);
            case STUMBLE->t<4?SETTLE.toward(RECOVER,t/4):RECOVER.toward(SETTLE,(t-5)/11);
            case YIELD->SETTLE.toward(PLANT,(float)(.5-.5*cos(2*PI*t/26)));
            case SIGNAL->t<5?SETTLE.toward(SHORT,t/5):SHORT.toward(SETTLE,(t-16)/6);
            default->SETTLE.toward(POISE,(float)(.5-.5*cos(2*PI*t/24)));
        };
        return switch(move){
            case POST->t<5?READY.toward(BRACE,t/5):BRACE.toward(READY,(t-11)/5);
            case THRUST->t<12?READY.toward(LOW,t/9):POINT.toward(READY,(t-19)/12);
            case SWING->t<15?READY.toward(RAISE,t/13):WIDE.toward(READY,(t-24)/13);
            case DRIVE->t<9?READY.toward(INSIDE,t/7):SHOVE.toward(READY,(t-16)/10);
            case CHECK->t<4?BRACE.toward(RECOVER,t/4):RECOVER.toward(READY,(t-6)/11);
            case STUMBLE->t<5?READY.toward(STAGGER,t/4):STAGGER.toward(READY,(t-9)/10);
            case YIELD->READY.toward(BREATHE,(float)(.5-.5*cos(2*PI*t/26)));
            case SIGNAL->t<6?READY.toward(LOW,t/6):LOW.toward(READY,(t-16)/6);
            default->READY.toward(BREATHE,(float)(.5-.5*cos(2*PI*t/24)));
        };
    }
    public record Pose(Map<String,Quaternionf> body,float lift,Vector3f dominant,
                       Vector3f lead,Quaternionf rotation,float gap,float slide) {
        public Matrix4f world(float yaw,float scale){
            return new Matrix4f().rotateY((180-yaw)*DEG).scale(scale/16)
                .translate(dominant).rotate(rotation).translate(0,-slide,0);
        }
    }
    static final float SHOULDER=5.31F;
    private static Vector3f fit(Quaternionf spine,float lift,int side,Vector3f palm){
        var shoulder=FencerFit.shoulder(spine,lift,side,SHOULDER);
        var a=palm.sub(shoulder);
        return a.mul(clamp(a.length(),1.47F,9.877F)/max(.0001F,a.length())).add(shoulder);
    }
    public static Pose pose(Action move,float time,boolean render){
        return pose(move,time,render,false,1);
    }
    public static Pose fromCue(long cue,float time,float travel){
        var action=Action.of(cue);
        boolean veteran=Action.veteran(cue);
        Form f=act(action,time,veteran);
        float push=extension(action,time);
        Action prior=Action.of(cue>>>60&7);
        if(prior!=Action.NONE && time<4){
            int tick=(int)(cue>>>56&15)+(action==Action.CHECK?prior.first:0);
            f=act(prior,tick,veteran).toward(act(action,4,veteran),time/4);
            push=extension(prior,tick)*(1-blend(time/4));
        }
        return pose(action,time,true,veteran,travel,f,push);
    }
    private static float extension(Action move,float time){
        return move.strike()?clamp((time-move.first+4)/5F,0,1)*clamp((move.duration-1-time)/7F,0,1):0;
    }
    static Pose pose(Action move,float time,boolean render,boolean veteran,float travel){
        return pose(move,time,render,veteran,travel,act(move,time,veteran),extension(move,time));
    }
    private static Pose pose(Action move,float time,boolean render,boolean veteran,float travel,Form f,float push){
        boolean step=move==Action.WALK || move==Action.YIELD;
        float gait=step?(float)(time*4*PI/move.duration):0;
        float strideWeight=step?clamp(travel,0,1):0;
        float phase=(float)sin(gait)*strideWeight;
        float lift=f.lift-(veteran?.19F:.31F)*abs(phase);
        var spine=new Quaternionf().rotationYXZ(f.yaw*DEG,f.lean*DEG,(f.roll+phase*2)*DEG);
        var r=fit(spine,lift,1,new Vector3f(f.x,f.y,f.z));
        var l=fit(spine,lift,-1,new Vector3f(f.a,f.b,f.c));
        // The shaft is 1.12 pixels forward of the grip socket on both
        // fists. Solve the line between hands, then turn the edge.
        Vector3f axis=new Vector3f(l).sub(r);
        float gap=axis.length();
        var turn=new Quaternionf().rotationTo(0,1,0,axis.x,axis.y,axis.z).rotateY(f.edge*DEG);
        float weight=load(move,time,veteran);
        if(weight<.86F){
            // Tip the head out in front before accepting its weight on
            // the left palm. A direct turn cuts through the visor.
            var vertical=new Quaternionf().rotationZYX(.8F*DEG,6*DEG,0);
            var tipped=new Quaternionf().rotationTo(0,1,0,-.287F,.79F,-.537F);
            turn=weight<.42F?vertical.slerp(tipped,blend(weight/.42F)):
                tipped.slerp(turn,blend((weight-.42F)/.44F));
        }
        float slide=HIGH_GRIP*(1-blend(weight/.398F));
        if(!render)return new Pose(Map.of(),lift,r,l,turn,gap,slide);
        Map<String,Quaternionf> out=new HashMap<>(20);
        out.put("body",spine);
        float recoil=move==Action.CHECK || move==Action.STUMBLE?
            blend(time/3)*blend((move.duration-time)/12):0;
        float glance=switch(move){
            case SIGNAL->(veteran?19:36)*blend(time/5)*blend((20-time)/5);
            case YIELD->(veteran?-41:-24)*blend(time/7)*blend((26-time)/6);
            case STUMBLE->(veteran?-8:18)*recoil;
            default->0;
        };
        float chin=f.lean*.2F-(veteran?7:4)+recoil*(veteran?7:19);
        var focus=new Quaternionf(spine).conjugate().rotateY(glance*DEG).rotateX(chin*DEG);
        if(weight<1)focus.slerp(new Quaternionf().rotationZYX(-2*DEG,29*DEG,12*DEG),1-weight);
        out.put("head",focus);
        out.put("cape",new Quaternionf().rotateX((-8-push*17+phase*6+recoil*8)*DEG));
        out.put("crest",new Quaternionf().rotationZYX((-f.roll-phase*7-3*recoil)*DEG,-glance*.24F*DEG,
            (-f.lean*.73F-12*recoil)*DEG));
        out.put("hem",new Quaternionf().rotateX((-4-push*8)*DEG).rotateY(-f.yaw*DEG*.43F));
        var fore=FencerFit.reachAndOrient(out,spine,lift,1,r,SHOULDER);
        out.put("grip_right",new Quaternionf(fore).conjugate().mul(turn));
        FencerFit.reach(out,spine,lift,-1,l,SHOULDER);
        if(move==Action.SIGNAL && !twoHands(move,time,veteran)){
            float wave=clamp((time-3)*.2F,0,1)*clamp((20-time)*.2F,0,1);
            var raised=veteran?new Vector3f(-11.27F,23.14F,-4.87F):new Vector3f(-9,27,-7);
            FencerFit.reach(out,spine,lift,-1,new Vector3f(l).lerp(raised,wave),SHOULDER);
        }
        for(int side:new int[]{1,-1}){
            float split=1.553F+(veteran?.94F:0);
            float high=0,z=side*(split+push*(veteran?.631F:1.031F));
            if(step){
                float rocking=max(0,(float)sin(gait)*side*(move==Action.YIELD?-1:1));
                high=rocking*strideWeight*(veteran?1.17F:1.823F);
                z=side*split*(1+strideWeight*((float)cos(gait)*(veteran?1.19F:2.04F)-1));
            }
            float width=(veteran?3.647F:3.242F)+.42F*push;
            if(weight<1){
                // Reverse the actual idle stance one foot at a time.
                // The left foot takes the lead before the right retreats.
                float transfer=blend((weight-(side<0?0:.47F))/.53F);
                high=3.64F*transfer*(1-transfer);
                z=-side*.602F*(1-transfer)+z*transfer;
                width=5.877F*(1-transfer)+width*transfer;
            }
            FencerFit.plant(out,lift,side,2.07F,side*width,high,z,high*14);
        }
        return new Pose(out,lift,r,l,turn,gap,slide);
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
