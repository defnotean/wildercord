package dev.wildercord.aura.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static dev.wildercord.aura.world.GuardPose.*;
import static dev.wildercord.aura.world.FencingPass.*;

/** Shared timing for travellers, fallen knights and mage hunters. The
 * wind-up, first dangerous moment, exit and recovery are distinct beats.
 * The actor's feet move in sixteenths of a block. Root motion is applied
 * once on the server, never a second time inside the skeleton. */
public final class RoadForm {
    public enum Kind {TEACHER,CROWN,HUNTER}
    public enum Cut {SCYTHE, ANSWER, PIERCE, HEW, ASCEND, SWITCH, HEAD, BAIT, SNARE, BELL, RUSH, RIPOSTE, WAVE}
    public record Figure(Kind kind,int school,int grade,int seat){
        public Figure(Kind kind,int school){this(kind,school,-1,-1);}
        public boolean practice(){return grade>=0;}
        public String rig(){
            return switch(kind){
                case TEACHER -> "traveller_"+method();
                case CROWN -> "fallen_crown";
                case HUNTER -> "null_warden";
            };
        }
        public String method(){return MastersRules.schoolId(school);}
        public float scale(){
            if(practice())return SectCast.at(seat).height;
            return switch(kind){case TEACHER -> 1;case CROWN -> 1.085F;case HUNTER -> 1.015F;};}
        public SwordMesh weapon(){
            if(practice())return SwordMesh.practice(school,grade);
            return SwordMesh.road(switch(kind){
                case HUNTER -> "hunter";
                case CROWN -> "fallen/"+method();
                case TEACHER -> "teacher/"+method();
            });
        }
        public GuardPose waiting(){
            return switch(kind){
                case TEACHER -> {
                    var family=FencingSchool.of(school);
                    var ready=family.rest(practice()?12+seat%4:0);
                    if(practice())yield LessonTouch.waiting(this,ready);
                    // A traveller must be able to return to guard in a
                    // narrow alley with the opponent still at arm's length.
                    yield switch(family){
                        case EMBER -> ready.lead(1,-5,-5,25,42,18);
                        case STONE -> ready.lead(0,-3,-4,4,78,10);
                        case RIME -> twist(ready,33).lead(1,-3,-6,19,7,-23);
                        case THUNDER -> ready.lead(1,-5,1,25,5,77);
                        case HOLLOW -> twist(ready,69).lead(-8,-1,0,-96,15,62);
                        case HOURGLASS -> twist(ready,15).lead(-2,-6,-1,9,45,-13);
                        case TIDE -> ready.body(8,46,1,ready.lift(),ready.step(),0).lead(-8,-1,-1,-105,14,79);
                        case IRON -> ready.lead(4,1,-3,60,64,8);
                        case DUNE -> ready.lead(7,-4,-2,98,8,87);
                        case ECHO -> twist(ready,6).lead(-3,0,-5,-98,73,12);
                        case DAWN -> ready.lead(1,-4,-7,11,52,9);
                        case VENOM -> ready.lead(2,-2,-5,22,1,-59);
                        default -> ready;
                    };
                }
                case CROWN -> READY.body(-13,5,-9,-1,4,0).lead(-1,-6,1,17,-17,9).free(3,-5,-4);
                case HUNTER -> DRAW.body(-15,-27,7,-2,-3,0).lead(4,-5,2,79,-23,14).free(3,-1,-7);
            };
        }
        private static GuardPose twist(GuardPose p,float turn){
            return p.body(p.lean(),turn,p.bank(),p.lift(),p.step(),p.raised());
        }
        public GuardPose guard(){
            if(kind==Kind.CROWN)return ROOF.body(-9,-11,12,-4,-5,0).lead(-1,1,-6,-63,27,9);
            var a=FencingSchool.of(school).answer;
            return a==SLIP||a==DUCK?COVER:a;
        }
        public Cut decide(int index,boolean far,boolean parried,boolean blocked){
            if(kind==Kind.HUNTER)return blocked?Cut.HEAD:far?Cut.RUSH:switch(index%4){
                case 0 -> Cut.SNARE;case 1 -> Cut.HEAD;case 2 -> Cut.BELL;default -> Cut.SCYTHE;
            };
            if(parried)return Cut.RIPOSTE;
            if(kind==Kind.CROWN)return blocked?Cut.BELL:far?Cut.HEW:switch(index%5){
                case 0 -> Cut.HEAD;case 1 -> Cut.SCYTHE;case 2 -> Cut.BELL;
                case 3 -> Cut.ANSWER;default -> Cut.BAIT;
            };
            var book=FencingSchool.of(school);
            if(blocked)return switch(book){case STONE,IRON,THUNDER -> Cut.HEAD; default -> Cut.SWITCH;};
            if(far && (index&1)==1)return switch(book){
                case GALE,STARLIT,DAWN -> Cut.HEW;
                case STONE,HOURGLASS -> Cut.BAIT;
                case TIDE,CRIMSON -> Cut.ASCEND;
                default -> Cut.PIERCE;
            };
            return switch(book){
                case EMBER -> sequence(index,Cut.SCYTHE,Cut.HEW,Cut.ASCEND,Cut.ANSWER);
                case GALE -> sequence(index,Cut.ASCEND,Cut.SWITCH,Cut.SCYTHE,Cut.RUSH);
                case STONE -> sequence(index,Cut.BELL,Cut.HEW,Cut.HEAD,Cut.BAIT);
                case RIME -> sequence(index,Cut.PIERCE,Cut.ANSWER,Cut.BAIT,Cut.HEW);
                case THUNDER -> sequence(index,Cut.SWITCH,Cut.PIERCE,Cut.HEW,Cut.RUSH);
                case VERDANT -> sequence(index,Cut.BAIT,Cut.ASCEND,Cut.ANSWER,Cut.PIERCE);
                case HOLLOW -> sequence(index,Cut.ANSWER,Cut.SWITCH,Cut.PIERCE,Cut.SCYTHE);
                case STARLIT -> sequence(index,Cut.HEW,Cut.BAIT,Cut.ASCEND,Cut.PIERCE);
                case HOURGLASS -> sequence(index,Cut.BAIT,Cut.PIERCE,Cut.SWITCH,Cut.ANSWER);
                case CRIMSON -> sequence(index,Cut.RUSH,Cut.ASCEND,Cut.SWITCH,Cut.HEAD);
                case TIDE -> sequence(index,Cut.ANSWER,Cut.SCYTHE,Cut.ASCEND,Cut.BELL);
                case IRON -> sequence(index,Cut.HEAD,Cut.ANSWER,Cut.BELL,Cut.SCYTHE);
                case DUNE -> sequence(index,Cut.SCYTHE,Cut.SWITCH,Cut.RUSH,Cut.BAIT);
                case ECHO -> sequence(index,Cut.ANSWER,Cut.BAIT,Cut.SCYTHE,Cut.SWITCH);
                case DAWN -> sequence(index,Cut.ASCEND,Cut.HEAD,Cut.PIERCE,Cut.HEW);
                case VENOM -> sequence(index,Cut.SWITCH,Cut.RUSH,Cut.BAIT,Cut.PIERCE);
            };
        }
    }

    private static Cut sequence(int index,Cut a,Cut b,Cut c,Cut d){
        return switch(index&3){case 0 -> a;case 1 -> b;case 2 -> c;default -> d;};
    }

    public static int school(String name){
        for(int i=0;i<MastersRules.SCHOOLS;i++)if(MastersRules.schoolId(i).equals(name))return i;
        return 0;
    }

    private final List<Beat> track=new ArrayList<>();
    public final Figure actor;
    public final Cut cut;
    public final int launch,contact,finish,length;
    public final float brace;
    private final float room;
    private final SwordMesh steel;

    private static final GuardPose TURN=READY.body(-18,28,12,-3,-4,0).lead(-5,-4,-3,-65,-9,91);
    private static final GuardPose SINK=READY.body(-27,-16,-16,-4,-4,0).lead(3,-5,1,74,-32,-32);
    // Pull the free elbow back beside the ribs as the chop descends.
    // Sending it out in front would fold the forearm through its hinge.
    private static final GuardPose CHOP=READY.body(-21,29,-2,-3,5,0).lead(-3,-4,-7,-1,-9,0).free(2,-4,3);
    private static final GuardPose DRIVE=READY.body(-18,42,2,-3,6,0).lead(-4,-1,-8,-1,1,27);
    private static final GuardPose HILT=READY.body(-2,2,1,-2,-4,0).lead(-5,4,-5,-10,117,0).free(5,2,-5);
    private static final GuardPose CROSSING=READY.body(-14,18,-6,-2.5F,5,0).lead(-4,-3,-6,1,0,82);
    private static final GuardPose FLICK=READY.body(-16,16,-13,-2,5,0).lead(-3,-5,-7,0,10,14);
    private static final GuardPose LOW=READY.body(-22,48,-6,-3,3,0).lead(-6,-4,-1,-92,-17,74);
    private static final GuardPose LIFT=READY.body(3,37,19,-1,3,1).lead(-5,2,-5,-41,51,43);
    private static final GuardPose CATCH=READY.body(-12,38,9,-3,5,0).lead(-6,-2,-6,-40,53,-29);
    private static final GuardPose AXE=READY.body(-22,-45,-16,-3,5,0).lead(5,1,2,115,39,69);
    private static final GuardPose BENT=READY.body(-34,-7,12,-5,-3,0).lead(3,-2,3,43,22,33).free(-4,-1,-7);

    public RoadForm(Figure actor,Cut cut,int level,boolean close,int wave){
        this.actor=actor;
        this.cut=cut;
        this.steel=actor.weapon();
        boolean crown=actor.kind==Kind.CROWN;
        boolean hook=actor.kind==Kind.HUNTER;
        var rest=actor.waiting();
        var family=FencingSchool.of(actor.school);
        boolean heavy=crown || cut==Cut.HEAD || cut==Cut.BELL;
        int base=crown?14:hook?11:(actor.practice()?20:13)-Math.clamp(level,1,5);
        int extra=switch(cut){
            case BAIT -> 8;
            case HEAD,BELL -> 4;
            case SWITCH,SNARE -> 3;
            case RIPOSTE -> -2;
            default -> 0;
        };
        // Even a fifth-level partner leaves a readable wind-up on their riposte.
        int wind=cut==Cut.WAVE?Math.max(4,wave):Math.max(actor.practice()?14:7,base+extra);
        int reach=heavy?4:3;
        launch=wind;
        contact=wind+reach;
        finish=contact+(heavy?4:3);
        length=finish+(heavy?12:cut==Cut.BAIT||cut==Cut.PIERCE?9:7);
        room=cut==Cut.WAVE || actor.practice()?0:close?(hook?-1.55F:-.42F):1;
        brace=hook?0:crown||heavy?1:cut==Cut.HEW?.62F:0;
        GuardPose load,hit,end;
        GuardPose read=rest;
        float slide=0,push=6,bank=1;
        switch(cut){
            case SCYTHE -> {
                load=hook?AXE:WIDE;hit=CROSSING;end=LOW;bank=4;slide=-3;
                if(!hook)read=rest.lead(3,-4,-1,51,-13,16);
            }
            case ANSWER -> {
                load=LEFT;hit=CROSSING.lead(-5,-3,-6,-5,3,-78);end=PAST;bank=-4;slide=3;
                if(!crown && family==FencingSchool.IRON)read=rest.lead(-2,3,-7,45,46,18);
            }
            case PIERCE -> {
                // The rear hand passes low by the hip before opening
                // behind the long thrust. The sword shoulder leads.
                load=COIL;hit=DRIVE.free(2,-6,2);end=LUNGE;push=10;
                read=DEFLECT.lead(-3,-5,-6,-13,5,72);bank=-2;
            }
            case HEW -> {
                load=crown?HILT:FLOAT;hit=CHOP;end=DOWN;push=9;
                // Keep a raised hilt in front of the shoulder. A direct
                // path from behind it would fold through the socket.
                read=BENT.lead(3,-3,-4,43,22,33);
                if(!crown)read=read.free(1,-5,-1);
            }
            case ASCEND -> {
                load=SINK;hit=FLICK;end=LIFT;push=8;slide=-2;bank=5;
                if(actor.kind==Kind.TEACHER && !actor.practice() && family==FencingSchool.TIDE)
                    read=READY.lead(-3,-4,-5,-45,29,52);
            }
            case SWITCH -> {load=TURN;hit=CROSSING.lead(-2,-4,-5,4,-3,-66);end=PAST;bank=-7;slide=1;read=SLIP.lead(4,-4,-3,97,-17,61);}
            case HEAD -> {load=HILT;hit=CHOP;end=DOWN;push=5;read=BRACE;bank=0;}
            case BAIT -> {
                load=COIL;hit=DRIVE;end=FLICK;push=8;bank=3;
                read=HIGH.lead(0,3,-7,67,112,6);
            }
            case SNARE -> {load=AXE;hit=CHOP.lead(-3,-2,-6,0,7,26);end=LOW;push=7;slide=-4;bank=3;read=CHECK;}
            case BELL -> {
                load=LEFT;hit=FLICK;end=HIGH;push=7;bank=-2;
                read=actor.kind==Kind.TEACHER?KNEEL.lead(-2,-1,-6,-60,33,-9):KNEEL;
            }
            case RUSH -> {
                load=hook?AXE:SINK;hit=hook?CHOP:FLICK;end=hook?DOWN:LIFT;push=11;
                // A raised wrist clears the long quillons on the way into the low guard.
                read=actor.practice()?CROUCH.lead(5,-2,-3,56,41,43):CROUCH;
                slide=-1;bank=6;
            }
            case RIPOSTE -> {load=CATCH;hit=DRIVE;end=PAST;push=8;read=actor.guard();bank=-4;}
            case WAVE -> {load=crown?HILT:family.prepare;hit=CROSSING;end=crown?DOWN:family.follow;}
            default -> throw new AssertionError(cut);
        }
        beat(0,cut==Cut.RIPOSTE?read:rest,0,0,Cue.STEP);
        if(cut==Cut.BAIT){
            beat(5,read,1,2,Cue.STEP);
            // Keep the off hand forward through the false release.
            var feint=SWING.body(-17,41,-11,-2.9F,2,0).lead(-5,-4,-6,-22,4,77).free(-2,-4,-5);
            beat(8,feint,1,-3,Cue.STEP);
            beat(wind-4,load,bank,1,Cue.STEP);
        }else if(wind>5){
            if(cut!=Cut.RIPOSTE || crown)beat(wind/3,read,bank*.44F,1,Cue.STEP);
            beat(wind-3,load,bank,2,Cue.STEP);
        }
        beat(wind,load,bank,2,Cue.STEP);
        beat(contact,hit,slide,-push,Cue.CUT);
        beat(finish,end,slide-1,-push-1,Cue.MISS);
        beat(finish+(length-finish)/3,unwind(family,end),slide-1,-push-1,Cue.STEP);
        beat(length,rest,slide-1,-push*.42F,Cue.RETURN);
    }

    /** After a full follow-through, bring the hand around the shoulder
     * instead of folding the elbow directly through it. */
    private GuardPose unwind(FencingSchool family,GuardPose end){
        if(actor.kind==Kind.HUNTER && (cut==Cut.HEAD || cut==Cut.RUSH))return end.free(-5,2,1);
        if(actor.kind!=Kind.TEACHER)return end;
        return switch(cut){
            case HEAD,HEW,PIERCE -> end.free(-5,2,1);
            case BELL -> family==FencingSchool.TIDE?
                end.lead(-3,2,-6,end.bearing(),end.incline(),end.edge()).free(-2,-2,-4):end;
            case RUSH,ASCEND -> family==FencingSchool.GALE?
                end.lead(1,2,-5,end.bearing(),end.incline(),end.edge()):end;
            case SCYTHE -> family==FencingSchool.GALE?
                end.lead(-1,-4,-6,end.bearing(),end.incline(),end.edge()):end;
            default -> end;
        };
    }

    private void beat(int tick,GuardPose g,float x,float z,Cue cue){
        track.add(beatAt(tick,g,x*room,z*room,cue));
    }

    private static Beat beatAt(int tick,GuardPose g,float x,float z,Cue cue){
        return new Beat(tick,new Side(g,x,z),new Side(g,-x,48-z),cue,null);
    }

    public static Motion rest(GuardPose a,GuardPose b,float t){
        return new Motion(beatAt(0,a,0,0,Cue.STEP),beatAt(1,b,0,0,Cue.STEP),t,t);
    }

    public Motion sample(float time){
        float t=Math.clamp(time,0,length);
        int i=1;
        while(i+1<track.size() && track.get(i).tick()<=t)i++;
        Beat a=track.get(i-1),b=track.get(i);
        float u=(t-a.tick())/(b.tick()-a.tick());
        float f=b.cue()==Cue.CUT?u*u*(1.21F-.21F*u):
            a.cue()==Cue.CUT?1-(1-u)*(1-u):u*u*(3-2*u);
        return new Motion(a,b,f,t);
    }

    /** Take the hilt after the loading shoulder settles. During a heavy
     * preparation the handle can briefly sweep past the free hand. That
     * passing proximity is not an invitation to grab it and let go. */
    float support(float time){
        if(brace==0 || actor.kind!=Kind.TEACHER)return brace;
        float f=Math.clamp(Math.min((time-launch+3)/3,(finish+2-time)/2),0,1);
        return brace*f*f*(3-2*f);
    }

    public FighterRig.Pose frame(float time,boolean body){
        return FighterRig.pose(sample(time),true,actor.scale(),steel,body,support(time));
    }

    public Matrix4f relative(float time,Motion basis){
        var step=sample(time);
        return FighterRig.pose(step,true,actor.scale(),steel,false).weapon()
            .translateLocal((step.x(true)-basis.x(true))/actor.scale(),0,(step.z(true)-basis.z(true))/actor.scale());
    }

    /** Use real displacement, allowing for a wall stopping a lunge,
     * so there is no sweep through the back side of a block. */
    public BladeSweep sweep(int tick,float yaw,double dx,double dz){
        // The lesson and planning callers place this at the final foot.
        return sweep(tick,yaw,new Vec3(-dx,0,-dz),Vec3.ZERO);
    }

    /** A live attack shares the actor's starting foot with WeaponPath. */
    BladeSweep stride(int tick,float yaw,Vec3 displacement){
        return sweep(tick,yaw,Vec3.ZERO,displacement);
    }

    private BladeSweep sweep(int tick,float yaw,Vec3 before,Vec3 after){
        float scale=actor.scale()/16;
        float angle=(180-yaw)*FighterRig.RAD;
        List<Matrix4f> samples=new ArrayList<>(9);
        for(int i=0;i<=8;i++){
            float mix=i/8F;
            var tilt=frame(tick-1+mix,false).weapon();
            var root=before.lerp(after,mix);
            samples.add(new Matrix4f().translation((float)root.x,(float)root.y,(float)root.z)
                .rotateY(angle).scale(scale).mul(tilt));
        }
        return new BladeSweep(steel,samples,actor.scale());
    }

    public boolean dangerous(int tick){return cut!=Cut.WAVE && tick>launch && tick<=finish;}
}
