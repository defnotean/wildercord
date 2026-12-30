package dev.wildercord.aura.world;

import dev.wildercord.aura.world.RoadForm.Figure;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.FighterRig.RAD;

/** One travelling step between two planted boots. Keep attacks, guards
 * at contact and lessons on their own clocks. All distances are model pixels. */
public final class RoadStride {
    private RoadStride(){}

    // Half-step, toe lift, shoulder turn, weight transfer, forward lean
    // and breathing. Long carried steel and a short hook do not balance alike.
    private enum Style {
        EMBER(4.3F,2.1F,3.7F,2,1.8F,.125F),
        GALE(4.9F,2.8F,4.8F,2.6F,2.8F,.147F),
        STONE(3.5F,1.5F,2.2F,1.2F,1,.088F),
        RIME(4.6F,1.6F,1.7F,1.1F,.7F,.099F),
        THUNDER(4.5F,2.3F,3.2F,1.4F,2.6F,.139F),
        VERDANT(4.1F,2.4F,4,2.1F,1.7F,.108F),
        HOLLOW(3.8F,1.7F,2.6F,1.8F,1.1F,.094F),
        STARLIT(4.7F,2.6F,3.5F,2.3F,1.6F,.116F),
        HOURGLASS(3.7F,1.8F,2.3F,1.3F,.9F,.101F),
        CRIMSON(4.4F,2.7F,4.2F,2.7F,2.7F,.143F),
        TIDE(4.2F,2.2F,4.4F,3,1.9F,.091F),
        IRON(3.6F,1.4F,1.9F,1,.8F,.084F),
        DUNE(4.8F,2.5F,4.5F,2.8F,2.4F,.132F),
        ECHO(3.9F,1.9F,2.5F,1.5F,.6F,.111F),
        DAWN(4.35F,2.2F,3,1.7F,1.2F,.129F),
        VENOM(4.05F,1.65F,2.7F,1.9F,2.3F,.119F),
        CROWN(3.85F,1.35F,2,1.1F,1.6F,.083F),
        HUNTER(4.65F,2.45F,4.6F,2.7F,2.9F,.136F);

        final float half,toe,twist,sway,lean,breath;
        Style(float half,float toe,float twist,float sway,float lean,float breath){
            this.half=half;
            this.toe=toe;
            this.twist=twist;
            this.sway=sway;
            this.lean=lean;
            this.breath=breath;
        }
    }

    private static final Style[] SCHOOLS=new Style[FencingSchool.values().length];
    static {
        for(var art:FencingSchool.values())SCHOOLS[art.ordinal()]=Style.valueOf(art.name());
    }

    private static Style style(Figure who){
        return switch(who.kind()){
            case TEACHER -> SCHOOLS[FencingSchool.of(who.school()).ordinal()];
            case CROWN -> Style.CROWN;
            case HUNTER -> Style.HUNTER;
        };
    }

    private static float ease(float f){
        return f*f*(3-2*f);
    }

    /** Direction in the local horizontal plane. Use the rendered
     * body's heading, so backsteps and sideways steps plant the right boot. */
    public record Heading(float x,float z,float weight){
        public static final Heading FORWARD=new Heading(0,-1,1);

        public static Heading from(double dx,double dz,float yaw){
            double distance=Math.hypot(dx,dz);
            if(!(distance>1.e-5))return FORWARD;
            double a=(yaw-180)*RAD;
            double c=Math.cos(a),s=Math.sin(a);
            return new Heading((float)((dx*c+dz*s)/distance),(float)((dz*c-dx*s)/distance),1);
        }
    }

    /** The animation clock coasts for several ticks after the body
     * stops. Hold the last bearing while the guard settles. Change lead
     * over several footfalls on a reversal, once per actor tick even
     * when several cameras draw the same actor. */
    public static final class Trail {
        private int last=Integer.MIN_VALUE;
        private Heading from,to;

        public Heading sample(int tick,float partial,double dx,double dz,float yaw){
            if(last!=tick){
                boolean moving=dx*dx+dz*dz>1.e-8;
                if(to==null || last!=tick-1){
                    to=moving?Heading.from(dx,dz,yaw):new Heading(0,-1,0);
                    from=to;
                }else{
                    from=to;
                    var aim=moving?Heading.from(dx,dz,yaw):from;
                    float x=aim.x-from.x,z=aim.z-from.z;
                    float rate=from.weight==0?1:.65F/(float)Math.max(.65,Math.hypot(x,z));
                    float weight=Math.clamp(from.weight+(moving?1/3F:-.25F),0,1);
                    to=new Heading(from.x+x*rate,from.z+z*rate,weight);
                }
                last=tick;
            }
            float t=Math.clamp(partial,0,1);
            return new Heading(from.x+(to.x-from.x)*t,from.z+(to.z-from.z)*t,
                from.weight+(to.weight-from.weight)*t);
        }
    }

    private record Boot(int side,float x,float y,float z,float pitch){
        float limit(){
            float dx=x-2.07F*side;
            return FighterRig.hip(y,dx*dx+z*z);
        }

        void plant(FighterRig.Pose pose,float blend){
            if(blend==0){
                FighterRig.plant(pose.joints(),pose.lift(),side,x,y,z,pitch);
                return;
            }
            var to=RoadRecovery.footprint(pose,side);
            FighterRig.plant(pose.joints(),pose.lift(),side,
                x+(to.x()-x)*blend,y+(to.y()-y)*blend,z+(to.z()-z)*blend,
                pitch+(to.pitch()-pitch)*blend);
        }
    }

    public static final class Step {
        private final GuardPose ready;
        private final Boot support,moving;

        private Step(GuardPose ready,Boot support,Boot moving){
            this.ready=ready;
            this.support=support;
            this.moving=moving;
        }

        public GuardPose ready(){return ready;}

        public void plant(FighterRig.Pose pose,float blend){
            if(blend>=1)return;
            support.plant(pose,blend);
            moving.plant(pose,blend);
        }
    }

    private static Boot boot(int side,float span,float forward,float travel,float height,Heading dir){
        return new Boot(side,side*span+dir.x*travel,1.62F+height,
            -side*forward+dir.z*travel,height*6);
    }

    public static Step step(Figure who,GuardPose guard,boolean drawn,Heading dir,
                            float age,float position,float speed,float scale){
        var g=style(who);
        float breath=(float)Math.sin(age*g.breath);
        float run=ease(Math.min(dir.weight,Math.clamp(speed/.32F,0,1)));
        float stance=guard.step()*(1-run);
        float lift=guard.lift()+breath*.32F;
        float swing=0;
        Boot support,moving;
        if(run==0){
            float width=FighterRig.span(guard.lift());
            support=boot(1,width,stance,0,0,dir);
            moving=boot(-1,width,stance,0,0,dir);
        }else{
            // Vanilla smooths speed by .4 before accumulating the walk
            // position. Adding the lag recovers the travelled distance at
            // ordinary speeds, including the interpolation between ticks.
            float travel=4*(position+1.5F*speed)/Math.max(.1F,scale);
            float phase=travel/(g.half*2);
            int whole=(int)Math.floor(phase);
            int side=(whole&1)==0?1:-1;
            float u=phase-whole;
            float arc=4*u*(1-u);
            float width=Math.max(FighterRig.span(guard.lift()),(g.half+1)*Math.abs(dir.x)*run);
            float extent=run*g.half;
            // The supporting boot spends the whole step cancelling root
            // travel. The other passes it and lands with zero world speed.
            float planted=extent*(1-2*u);
            float pass=extent*(4*ease(u)-1-2*u);
            support=boot(side,width,stance,planted,0,dir);
            moving=boot(-side,width,stance,pass,g.toe*arc*arc*run,dir);
            swing=side*(float)Math.cos(Math.PI*u)*run;
            lift+=arc*arc*run*.38F;
        }
        lift=Math.min(lift,Math.min(support.limit(),moving.limit()));
        var rest=guard.body(guard.lean()+breath*1.3F-run*g.lean,guard.turn()+swing*g.twist,
            guard.bank()+swing*g.sway,lift,stance,0);
        if(drawn){
            // Wide quillons need room to pass the front of the coat.
            float outward=switch(g){
                case EMBER,STONE,RIME,THUNDER,HOURGLASS,ECHO,DAWN,VENOM,HUNTER -> 1.25F;
                default -> 0;
            };
            float move=Math.max(Math.abs(breath),run);
            rest=carry(guard,rest,outward*move,g==Style.TIDE?.44F*move:0);
        }
        else rest=rest.lead(guard.x(),guard.y()+breath*.4F,guard.z()+swing*4.9F,
            guard.bearing()-swing*5,guard.incline()+breath*3,guard.edge());
        return new Step(rest.free(guard.offX(),guard.offY(),guard.offZ()-swing*(drawn?1.95F:4.71F)),support,moving);
    }

    private static Quaternionf shoulders(GuardPose p){
        return new Quaternionf().rotationYXZ(p.turn()*RAD,p.lean()*RAD,p.bank()*RAD);
    }

    /** Move the wrist with its shoulder. A free arm swing on a drawn
     * weapon would pull the crossguard through the wearer's own coat. */
    private static GuardPose carry(GuardPose a,GuardPose b,float width,float draw){
        var change=shoulders(b).mul(shoulders(a).conjugate());
        var hand=change.transform(new Vector3f(a.x(),a.y(),a.z()));
        var blade=change.rotateYXZ(-a.bearing()*RAD,a.incline()*RAD,a.edge()*RAD)
            .getEulerAnglesYXZ(new Vector3f()).div(RAD);
        return b.lead(hand.x+width,hand.y,hand.z+draw,-blade.y,blade.x,blade.z);
    }
}
