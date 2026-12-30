package dev.wildercord.aura.world;

import dev.wildercord.aura.world.FighterRig.Pose;
import dev.wildercord.aura.world.RoadForm.Kind;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.FencingPass.Motion.mix;
import static dev.wildercord.aura.world.FighterRig.RAD;
import static dev.wildercord.aura.world.GuardPose.READY;

/** A checked stroke leaves the attacking track at the first meeting,
 * even if the defender crossed it between two server frames. Only the
 * contact time and the kind of stop travel with the action. */
public final class RoadRecovery {
    enum Stop { CUT, PLATE, BLOCK, CHECK }
    private static final int MASK=8191,INTERRUPTED=1<<15,RIGHT=1<<14,HIGH=1<<13;
    private static final Stop[] STOPS=Stop.values();
    static int encode(int tick,double fraction,Stop kind){
        int clock=(int)Math.floor((tick-1+Math.clamp(fraction,0,1))*128);
        if(clock<0 || clock>=MASK)return 0;
        return (kind.ordinal()<<13)|(clock+1);
    }
    static float time(int signal){return ((signal&MASK)-1)/128F;}
    static Stop kind(int signal){return interrupted(signal)?Stop.CHECK:STOPS[signal>>>13&3];}

    /** The last bit distinguishes an incoming blow from the actor's own
     * weapon touching something. Reuse the two surface bits for the side
     * and height of the wound. An already released cut can still trade. */
    static int interrupt(RoadForm move,int age,double fraction,Vec3 local){
        if(age<=0 || age>=move.launch || move.cut==RoadForm.Cut.WAVE
                || move.actor.kind()==Kind.TEACHER || !Double.isFinite(local.lengthSqr()+fraction))return 0;
        int stamp=encode(age,fraction,Stop.CUT);
        if(stamp==0)return 0;
        return INTERRUPTED | (local.x>=0?RIGHT:0) | (local.y>=16?HIGH:0) | stamp;
    }
    static boolean interrupted(int signal){return (signal&INTERRUPTED)!=0;}
    static float end(RoadForm move,int signal){
        if(!interrupted(signal))return move.length;
        return Math.min(move.length,time(signal)+(move.actor.kind()==Kind.CROWN?14:12));
    }

    final RoadForm form;
    final int signal;
    private final float at,pause,draw,finish;
    private final Pose contact;
    private final GuardPose held,fold,rest;
    private final Foot first,second;

    public float time(){return at;}

    RoadRecovery(RoadForm form,int signal){
        this(form,signal,false);
    }

    RoadRecovery(RoadForm form,int signal,boolean heldGuard){
        this.form=form;
        this.signal=signal;
        at=time(signal);
        finish=end(form,signal);
        contact=form.frame(at,true);
        held=held(form,at,contact);
        var ready=form.frame(form.length,true);
        rest=held(form,form.length,ready);
        var stop=kind(signal);
        boolean heavy=form.actor.kind()==Kind.CROWN;
        // A blade skids off a hard guard earlier and opens the shoulder
        // further. A cut gathers its weight before being drawn free.
        pause=heldGuard?LessonGuard.HOLD:(heavy?.42F:.17F)+switch(stop){
            case CUT -> .86F;
            case PLATE -> .62F;
            case BLOCK -> .34F;
            case CHECK -> .44F;
        };
        draw=Math.min((finish-at-pause)*.59F,(heavy?5.4F:3.65F)+(stop==Stop.BLOCK?-.5F:.38F));
        fold=interrupted(signal)?reel(held,signal,heavy):withdraw(form,held,stop);
        var right=foot(contact,ready,1);
        var left=foot(contact,ready,-1);
        if(right.y>=left.y){first=right;second=left;}
        else{first=left;second=right;}
    }

    /** Preserve the actual pitch after floor clearance and the actual
     * pelvis after the stance solver. Feet are placed separately below. */
    private static GuardPose held(RoadForm form,float time,Pose p){
        var m=form.sample(time);
        var a=m.start(true).pose();
        var b=m.end(true).pose();
        float f=m.amount();
        var blade=p.weapon().getNormalizedRotation(new Quaternionf()).getEulerAnglesYXZ(new Vector3f()).div(RAD);
        return READY.body(mix(a.lean(),b.lean(),f),mix(a.turn(),b.turn(),f),mix(a.bank(),b.bank(),f),p.lift(),0,0)
            .lead(mix(a.x(),b.x(),f),mix(a.y(),b.y(),f),mix(a.z(),b.z(),f),-blade.y,blade.x,blade.z)
            .free(mix(a.offX(),b.offX(),f),mix(a.offY(),b.offY(),f),mix(a.offZ(),b.offZ(),f));
    }

    /** A high impact rolls the struck shoulder back. Below the ribs the
     * knees flex and the torso folds. Keep the loaded weapon on its own
     * side instead of dragging the edge through the missing attack. */
    private static GuardPose reel(GuardPose held,int signal,boolean heavy){
        float side=(signal&RIGHT)!=0?1:-1;
        boolean high=(signal&HIGH)!=0;
        float twist=side*(heavy?18:26);
        return held.body(high?9:-28,held.turn()*.42F-twist,side*(high?11:6),
                high?-3:-4,0,0)
            .lead(held.x()*.46F+(heavy?-1:1),held.y()*.43F-2,held.z()*.5F-1,
                held.bearing()*.73F,held.incline()*.47F+19,held.edge()*.75F)
            .free(held.offX()*.38F+2,-4,-3);
    }

    private static GuardPose withdraw(RoadForm form,GuardPose held,Stop stop){
        // Take the edge out on the side it arrived from. The plated
        // swordsman sinks back, the hunter folds the axe
        // outside the elbow, the teacher returns through a short guard.
        float side=switch(form.cut){
            case ANSWER,SWITCH,BELL,RIPOSTE -> -1;
            default -> 1;
        };
        // A visitor remains in front after a soft point. Lift the edge
        // away on the side it came from, just behind the vertical.
        if(form.actor.practice() && stop==Stop.CHECK){
            return READY.body(-4,held.turn()*.51F,held.bank()*.4F,-2.2F,0,0)
                .lead(0,-4,-2,side*56,101,side*51).free(-4,-3,-4);
        }
        float recoil=stop==Stop.BLOCK?1:stop==Stop.PLATE?.65F:.26F;
        return switch(form.actor.kind()){
            case CROWN -> READY.body(-12+recoil*11,held.turn()*.46F-9*side,6*side,-3.5F,0,0)
                .lead(-2,-4+recoil,side<0?4:0,side*57,95+recoil*8,side*54)
                .free(5,-3,0);
            case HUNTER -> {
                var hook=switch(form.cut){
                    case HEAD -> READY.body(-10+recoil*7,-19,-6,-3,0,0).lead(1,-4,-2,65,99,46);
                    case ANSWER,SWITCH,BELL,RIPOSTE -> READY.body(-21+recoil*11,22,6,-3,0,0).lead(-4,-3,2,-58,104,-48);
                    default -> READY.body(-19+recoil*11,-27,-9,-3.4F,0,0)
                        .lead(3,-3+recoil*2,-3.2F,78+recoil*19,18+recoil*16,39);
                };
                yield hook.free(-4,-2,-5);
            }
            case TEACHER -> {
                float elbow=side<0 || form.cut==RoadForm.Cut.SCYTHE?2:0;
                // The low cross-body cut needs a half pixel of extra
                // draw to clear the opponent's shoulder on a hard stop.
                float draw=form.cut==RoadForm.Cut.ANSWER?2.5F:side<0?2:-2;
                yield READY.body(-7+recoil*13,held.turn()*.4F-14*side,-6*side,-2.2F,0,0)
                    .lead(elbow,(side<0?-5:-4)+recoil,draw,side*56,97+recoil*8,side*51)
                    .free(1,-4,1);
            }
        };
    }

    record Print(int sign,float x,float y,float z,float pitch){
        // Let the hip yield before a straight supporting leg is forced
        // to slide across the ground to reach its ankle.
        float highestHip(){
            float lateral=x-2.07F*sign;
            return y+(float)Math.sqrt(Math.max(0,10.07F*10.07F-lateral*lateral-z*z))-11.7F;
        }
        void plant(Pose p){
            FighterRig.plant(p.joints(),p.lift(),sign,x,y,z,pitch);
        }
    }
    private record Foot(int sign,float x,float y,float z,float pitch,Vector3f to,float end){
        Print step(float travel,float fall){
            float f=ease(travel);
            // A raised knee is already on its way down. Lifting it a
            // second time can flip the knee through its bending plane.
            float arc=Math.min(1.64F,.25F*(float)Math.hypot(x-to.x,z-to.z));
            float up=4*f*(1-f)*Math.max(-2F,arc-.31F*Math.max(0,y-fall-to.y));
            return new Print(sign,mix(x,to.x,f),mix(y-fall,to.y,f)+up,mix(z,to.z,f),mix(Math.max(0,pitch-6*fall),end,f)+up*7);
        }
    }

    private static Vector3f ankle(Pose pose,int sign,Vector3f angles){
        var joints=pose.joints();
        String name=sign==1?"right":"left";
        var thigh=joints.get("leg_"+name);
        var shin=new Quaternionf(thigh).mul(joints.get("shin_"+name));
        new Quaternionf(shin).mul(joints.get("foot_"+name)).getEulerAnglesYXZ(angles);
        return new Vector3f(0,-5.79F,0).rotate(thigh).add(new Vector3f(0,-4.29F,0).rotate(shin))
            .add(2.07F*sign,11.7F+pose.lift(),0);
    }

    static Print footprint(Pose p,int sign){
        var angles=new Vector3f();
        var at=ankle(p,sign,angles);
        return new Print(sign,at.x,at.y,at.z,-angles.x/RAD);
    }

    private static Foot foot(Pose start,Pose stop,int sign){
        var ang=new Vector3f();
        var src=ankle(start,sign,ang);
        float pitch=-ang.x/RAD;
        var dest=ankle(stop,sign,ang);
        return new Foot(sign,src.x,src.y,src.z,pitch,dest,-ang.x/RAD);
    }

    private static float ease(float t){
        float x=Math.clamp(t,0,1);
        return x*x*(3-2*x);
    }

    private static GuardPose lower(GuardPose p,float amount){
        return amount<0?p.body(p.lean(),p.turn(),p.bank(),p.lift()+amount,0,0):p;
    }

    private GuardPose turnover(){
        // Move the steel around the outer shoulder. Turning the wrist
        // in place would thread the blade through a close opponent.
        if(form.actor.kind()==Kind.CROWN)return fold.lead(1,-3,2,98,50,-fold.edge());
        if(form.actor.kind()==Kind.TEACHER && !form.actor.practice() && fold.bearing()<0)
            return fold.lead(5,-5,0,101,51,-fold.edge());
        return fold.lead(fold.x(),fold.y(),fold.z(),-fold.bearing(),fold.incline(),-fold.edge());
    }

    public Pose frame(float time){
        if(time<at)return form.frame(time,true);
        if(time>=finish)return form.frame(form.length,true);
        if(time<=at+pause)return contact;
        float age=time-at-pause;
        float progress=age/(finish-at-pause);
        boolean folding=age<draw;
        float f=ease(folding?age/draw:(age-draw)/(finish-at-pause-draw));
        // Land the free foot first. Only then may the planted leg leave
        // its original print. A held hit never resumes the missed lunge.
        // A checked leap lands vertically before the other step.
        float fall=Math.max(0,second.y-1.62F)*ease(age/3.8F);
        var a=first.step(progress/.46F,fall);
        var b=second.step((progress-.54F)/.46F,fall);
        var from=folding?held:fold;
        var to=folding?fold:rest;
        // When changing sides, roll the hilt with the point still up.
        // A diagonal return would cut back across the other fighter.
        if(!folding && !interrupted(signal)
                && Math.signum(fold.bearing())!=Math.signum(rest.bearing())){
            var turn=turnover();
            float q=(age-draw)/(finish-at-pause-draw);
            if(q<.38F){to=turn;f=ease(q/.38F);}
            else{from=turn;f=ease((q-.38F)/.62F);}
        }
        float sink=Math.min(a.highestHip(),b.highestHip())-mix(from.lift(),to.lift(),f);
        var m=RoadForm.rest(lower(from,sink),lower(to,sink),f);
        // A wounded knight lets the rear hand come off the grip as
        // the shoulder gives. Do not chase the wrap through the recoil.
        float support=form.support(time);
        if(interrupted(signal))support*=1-ease(age/3);
        var pose=FighterRig.pose(m,true,form.actor.scale(),form.actor.weapon(),true,support);
        a.plant(pose);
        b.plant(pose);
        if(folding)for(var entry:pose.joints().entrySet()){
            var key=entry.getKey();
            if(key.startsWith("leg_") || key.startsWith("shin_") || key.startsWith("foot_")
                    || key.startsWith("arm_") || key.startsWith("fore_") || key.equals("body"))continue;
            entry.setValue(new Quaternionf(contact.joints().get(key)).slerp(entry.getValue(),ease(age/2)));
        }
        return pose;
    }
}
