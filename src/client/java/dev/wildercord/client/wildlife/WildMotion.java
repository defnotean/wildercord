package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.compat.RenderCompat;
import org.joml.Quaternionf;
import java.util.function.BiPredicate;

import static java.lang.Math.*;

/** Per-render snapshot. Never retain a reusable entity render state in
 * deferred geometry, even when several animals share one renderer. */
final class WildMotion implements BiPredicate<String,PoseStack> {
    private final WildFigure.Subject subject;
    private final double t,walk,speed,look,pitch,blink;
    private final boolean baby,far;
    private final double graze,bow,watch,run;
    private final boolean shed;
    private final double alert,air,rise,sneeze,hide;
    private final int variant;
    private final double phase,strength,sit;
    private final Leg[] legs;

    WildMotion(WildFigure.Subject subject,WildlifeRenderState state) {
        this.subject=subject;
        baby=state.isBaby;
        far=state.distanceToCameraSq>24*24;
        t=state.ageInTicks+state.seed;
        walk=state.walkAnimationPos;
        speed=unit(state.walkAnimationSpeed);
        look=-toRadians(clamp(state.yRot,-65,65));
        pitch=-toRadians(clamp(state.xRot,-43,43));
        double beat=t%(67+state.seed*.51);
        blink=far?0:unit((2.36-abs(beat-7))*.81);
        shed=state.shed;
        air=unit(state.air);
        rise=clamp(state.rise,-1,1);
        alert=unit(state.alert)*(1-air);
        sneeze=unit(state.sneeze);
        hide=unit(state.hide);
        variant=state.variant;
        phase=state.flapPhase;
        strength=unit(state.flapStrength);
        sit=unit(state.sit);
        graze=unit(state.graze);
        watch=unit(state.watch)*(1-graze);
        bow=unit(state.bow)*(1-graze)*(1-watch);
        run=unit((speed-.55)*2.5);
        legs=subject==WildFigure.Subject.STAG
            ?new Leg[]{leg(false,false),leg(false,true),leg(true,false),leg(true,true)}
            :new Leg[0];
    }

    private static double unit(double n) {
        return clamp(n,0,1);
    }

    private static void turn(PoseStack stack,double x,double y,double z) {
        if(x!=0 || y!=0 || z!=0) {
            RenderCompat.rotate(stack,new Quaternionf().rotationZYX((float)z,(float)y,(float)x));
        }
    }

    private static void grow(PoseStack stack,double size) {
        stack.scale((float)size,(float)size,(float)size);
    }

    @Override public boolean test(String bone,PoseStack stack) {
        if(far && bone.startsWith("fine_"))return false;
        if(bone.startsWith("eye_")){
            if(blink>.916)return false;
            if(blink>0)stack.scale(1,(float)(1-.97*blink),1);
            return true;
        }
        if(bone.startsWith("closed_"))return blink>.69;
        return switch(subject){
            case STAG->stag(bone,stack);
            case HARE->hare(bone,stack);
            case HEDGE->hedge(bone,stack);
            case MOTH->moth(bone,stack);
            case FOX->fox(bone,stack);
            case MOSS->tortoise(bone,stack);
        };
    }

    /** Withers and hips move over planted feet. The sign of the knee
     * bend changes behind, where the high hock points backwards. */
    record Leg(double lift,double thigh,double knee,double foot) {
        static Leg solve(boolean rear,double span,double raised,double lift,double roll) {
            double h=rear?14.29:13.34;
            double k=rear?7.48:7.06;
            double a=hypot(h-k,1.13),b=hypot(k-1.77,1.13);
            // Follow the weight on the support diagonal. Lower the
            // shoulder if a taut leg would otherwise pull a toe up.
            double maxY=sqrt(max(0,(a+b-.012)*(a+b-.012)-span*span));
            double y=min(maxY,h-1.77-raised+lift);
            double length=hypot(y,span);
            double axis=atan2(-span,y);
            double sign=rear?-1:1;
            double upper=axis+sign*acos(clamp((a*a+length*length-b*b)/(2*a*length),-1,1));
            double lower=axis-sign*acos(clamp((b*b+length*length-a*a)/(2*b*length),-1,1));
            double first=upper-sign*atan2(1.13,h-k);
            double second=lower+sign*atan2(1.13,k-1.77);
            return new Leg(y+raised+1.77-h,first,second-first,roll-second);
        }
    }

    private Leg leg(boolean rear,boolean right) {
        double phase=walk*.6662+((rear!=right)?PI:0);
        double leap=walk*.5+(right?.25:0)+(rear?1.9:0);
        double carry=unit(sin(phase));
        double bound=unit(sin(leap));
        double ahead=(1-run)*cos(phase)*3.41*speed+run*cos(leap)*4.83;
        double rise=(1-run)*carry*carry*1.36*speed+run*bound*3.62;
        double roll=(rear?.39:-.27)*rise/3.62;
        return Leg.solve(rear,ahead,rise,run*.61*abs(sin(leap)),roll);
    }

    private boolean stag(String bone,PoseStack stack) {
        if(bone.startsWith("fore_") || bone.startsWith("rear_")){
            int i=(bone.startsWith("rear_")?2:0)+(bone.contains("_right")?1:0);
            Leg stride=legs[i];
            if(bone.endsWith("_shin")) turn(stack,stride.knee,0,0);
            else if(bone.endsWith("_hoof")) turn(stack,stride.foot,0,0);
            else {
                stack.translate(0,stride.lift,0);
                turn(stack,stride.thigh,0,0);
            }
            return true;
        }
        double focus=(1-graze)*(1-bow);
        switch(bone){
            case "body"->{
                stack.translate(0,-.063+run*abs(sin(walk*.5))*.79+.096*sin(t*.08),0);
                turn(stack,.077*run*sin(walk*.5+.6),0,.019*speed*sin(walk*.6662));
            }
            case "neck"->turn(stack,-.014*sin(t*.08)-graze*(baby?1.79:1.96)+watch*.191
                -bow*.98-run*.316,look*.42*focus,0);
            case "head"->{
                turn(stack,graze*.67-watch*.14+bow*.31+run*.21+pitch*.43*focus,
                     look*.53*focus+.024*sin(t*.041),
                     .038*graze*sin(t*.91)+.133*bow*sin(t*.53));
                if(baby)grow(stack,1.16);
            }
            case "jaw"->turn(stack,-.02-graze*(.053+.047*sin(t*.91)),0,0);
            case "ear_left","ear_right"->{
                int s=bone.endsWith("left")?1:-1;
                double flick=unit(sin(t*.071+s*1.19)*9-8);
                turn(stack,watch*.34-run*.49-.39*flick,s*(.13+.33*watch-.47*run),s*(.2*watch-.1*run));
            }
            case "tail"->turn(stack,-run*.9-.54*watch+.096*sin(t*.16),.081*sin(t*.097),0);
            case "horn_left","horn_right"->{
                if(shed && bone.endsWith("left"))return false;
                if(baby)grow(stack,.48);
            }
            default->{}
        }
        return true;
    }

    private boolean hare(String bone,PoseStack stack) {
        double lift=.47*alert;
        double stretch=air*(.97+.24*rise);
        switch(bone) {
            case "body"->turn(stack,lift,0,0);
            case "head"->{
                turn(stack,-lift*.87+.44*pitch+.083*air*rise,
                     .88*look,.054*sin(t*.079+.44));
                if(baby)grow(stack,1.24);
            }
            case "muzzle"->stack.translate(0,.121*sin(t*2.13)*unit(sin(t*.17)*3-1.44),0);
            case "ear_left","ear_right"->{
                int side=bone.endsWith("left")?1:-1;
                double twitch=unit(sin(t*.078+side*1.11)*5-4);
                turn(stack,-.84*alert+.33*air+.111*speed-.094*side-.16*twitch,
                    side*(.087+.11*sin(.057*t+side)-.17*twitch),-side*(.11+.14*alert));
            }
            case "tail"->turn(stack,-.33*air+.082*sin(t*.31),0,0);
            case "haunch_left","haunch_right"->{
                stack.translate(0,air*.33,-alert*.69);
                turn(stack,-stretch*1.17,0,0);
            }
            case "heel_left","heel_right"->turn(stack,.29*stretch,0,0);
            case "fore_left","fore_right"->{
                double side=bone.endsWith("left")?1:-1;
                turn(stack,-lift*.43+.69*alert+air*(.63-.33*rise)+.031*speed,
                    side*.164*alert,side*.079*air);
            }
            case "paw_left","paw_right"->turn(stack,-1.33*alert-.76*air,0,0);
            default->{}
        }
        return true;
    }

    private boolean hedge(String bone,PoseStack stack) {
        double open=1-hide;
        if(bone.startsWith("trinket_"))return !baby && bone.charAt(8)-'0'==variant;
        double waddling=speed*open;
        double snuffle=unit(sin(t*.047)*4-1.7)*(1-speed)*open;
        double phase=walk*1.41;
        if(bone.startsWith("fore_") || bone.startsWith("hind_")){
            boolean first=bone.startsWith("hind_")==bone.endsWith("left");
            double leg=phase+(first?0:PI);
            stack.translate(0,1.16*hide+.38*waddling*unit(sin(leg)),.97*waddling*cos(leg));
            turn(stack,-.14*waddling*cos(leg),0,0);
            stack.scale(1,(float)(1-hide*.61),1);
            return hide<.9;
        }
        switch(bone) {
            case "body"->{
                stack.translate(0,-.81*hide+.19*waddling*abs(sin(phase)),0);
                turn(stack,-.041*hide,0,.064*sin(phase)*waddling+.023*hide*sin(t*.9));
            }
            case "mantle"->{
                stack.translate(0,.07*hide,-1.34*hide);
                stack.scale((float)(1+hide*.14),(float)(1+hide*.122),(float)(1-hide*.07));
            }
            case "head"->{
                double twitch=sneeze>.7?.41*(1-sneeze)/.3:-.38*sneeze/.7;
                double tuck=unit((hide-.39)/.61);
                stack.translate(0,hide*.26,1.39*hide+tuck*tuck*2.41);
                turn(stack,(pitch*.49*(1-snuffle)+twitch-.36*snuffle+.079*sin(t*.79)*snuffle)*open
                    -.27*hide-.87*tuck*tuck,look*open*.68,0);
                grow(stack,(baby?1.21:1)*(1-hide*.41));
            }
            case "snout"->{
                double peek=unit(1-abs(hide-.55)*4);
                turn(stack,.057*sin(t*2.43)*max(snuffle,.21)+.097*peek*sin(t*3.1),.067*snuffle*sin(t*1.68),0);
            }
            case "ear_left","ear_right"->turn(stack,.39*unit(sin(t*.06)*5-4)-.45*hide,0,0);
            default->{}
        }
        return true;
    }

    private boolean moth(String bone,PoseStack stack) {
        int side=bone.endsWith("left")?1:-1;
        double beat=sin(phase);
        switch(bone) {
            case "body"->{
                stack.translate(0,.63*beat*strength,0);
                turn(stack,.121-.061*sin(phase+.81)*strength,0,0);
            }
            case "head"->turn(stack,0,.49*look,0);
            case "abdomen"->turn(stack,.19-.11*sin(phase+1.59),0,0);
            case "feeler_left","feeler_right"->turn(stack,.069*cos(phase+.21),
                side*.087*sin(t*.21+side),0);
            case "fore_left","fore_right"->{
                double fore=.21+beat*.93*strength+(1-strength)*(.51+sin(phase*.5)*.07);
                turn(stack,0,side*beat*.119*strength,side*fore);
            }
            case "hind_left","hind_right"->{
                double trail=.081+sin(phase-.16)*.92*strength+(1-strength)*.46;
                turn(stack,0,side*beat*.067*strength,side*trail);
            }
            default->{}
        }
        return true;
    }

    private boolean fox(String bone,PoseStack stack) {
        double trot=speed*(1-sit);
        double sway=sin(t*.091);
        double stride=walk*.69;
        if(bone.startsWith("fore_") || bone.startsWith("rear_")
            || bone.startsWith("paw_") || bone.startsWith("heel_")) {
            boolean rear=bone.startsWith("rear_") || bone.startsWith("heel_");
            boolean right=bone.endsWith("right");
            double beat=stride+((rear==right)?0:PI);
            double angle=.54*cos(beat)*trot+(rear?1.159* sit:0);
            double length=rear?1:1+.241*sit;
            if(bone.startsWith("paw_") || bone.startsWith("heel_")) {
                if(!rear)stack.scale(1,(float)(1/length),1);
                turn(stack,-angle,0,0);
            } else {
                // The folded hock describes an arc. Solve the height
                // with that arc, so the pads stay on the ground.
                double lift=.98*trot*pow(max(0,sin(beat)),2);
                double y=5*length*cos(angle)-5+lift;
                stack.translate(rear?sit*(right?-.38:.38):0,y,(rear?.71:.47)*sit);
                turn(stack,angle,0,0);
                if(!rear)stack.scale(1,(float)length,1);
            }
            return true;
        }
        switch(bone) {
            case "body"->{
                stack.translate(0,-1.04*sit+.116*trot*sin(stride*2),1.16*sit);
                turn(stack,.62*sit,0,trot*.047*sin(stride));
            }
            case "head"->{
                stack.translate(0,sit*1.87+.064*sin(.13*t),sit*1.47);
                turn(stack,.62*pitch,.86*look,.046*sin(.089*t+.7)+.054*sit);
                if(baby)grow(stack,1.22);
            }
            case "jaw"->turn(stack,-trot*(.082+.064*sin(.39*t)),0,0);
            case "ear_left","ear_right"->{
                double side=bone.endsWith("left")?1:-1;
                double flick=unit(sin(.091*t+.87*side)*5-4);
                turn(stack,.379*trot+.093*sin(t*.086+side)-.081*side,
                     side*(.33*flick-.17),side*(.08*sit-.19*flick-.11));
            }
            case "tail"->{
                stack.translate(0,-4.37*sit,.47*sit);
                turn(stack,.16*trot,.134*sway*(1-sit)-1.885*sit,0);
            }
            case "brush"->turn(stack,.065*sin(.126*t),.12*sin(t*.091-.7)+.349*sit,0);
            case "ember"->{
                turn(stack,.094*sin(.216*t)-.19*sit,.173*sin(t*.091-1.4)+1.22*sit,
                     .083*cos(t*.28));
                stack.scale(1.09F,(float)(1.09+.048*sin(t*.31)),1.08F);
            }
            default->{}
        }
        return true;
    }

    private static void shell(PoseStack stack,double hide,double walk,double speed,double t) {
        double step=speed*(1-hide);
        stack.translate(0,-5.25*hide+(1-hide)*(.103*sin(t*.063)+.31*step*abs(sin(walk*.5))),0);
        turn(stack,.019*step*cos(walk),0,.035*step*sin(walk*.5));
    }

    /** Identical shell transform for each of the three real block plants. */
    static void crown(PoseStack stack,WildlifeRenderState state) {
        WildFigure.frame(stack);
        stack.translate(0,11,0);
        shell(stack,unit(state.hide),state.walkAnimationPos,unit(state.walkAnimationSpeed),state.ageInTicks+state.seed);
        stack.translate(0,6.03,0);
        stack.scale(-16,-16,16);
    }

    private boolean tortoise(String bone,PoseStack stack) {
        double walkBeat=.5*walk;
        double step=speed*(1-hide);
        double breath=sin(t*.063);
        switch(bone) {
            case "shell"->shell(stack,hide,walk,speed,t);
            case "moss"->{return !baby;}
            case "fine_hangers"->{
                stack.scale(1,(float)(1-.13*hide),1);
                turn(stack,.027*step*sin(walkBeat-.52),0,.014*sin(t*.061));
            }
            case "neck"->{
                if(hide>.94)return false;
                stack.translate(0,-4.05*hide,6.4*hide);
                grow(stack,1-.68*hide);
                turn(stack,.041*breath+.108*pitch+.039*step*cos(walkBeat),.22*look,.016*breath);
            }
            case "head"->{
                if(baby)grow(stack,1.16);
                turn(stack,.49*pitch+.021*sin(.094*t),.48*look,.026*sin(.071*t));
            }
            case "jaw"->turn(stack,-.065*max(0,sin(.104*t)),0,0);
            case "tail"->{
                if(hide>.85)return false;
                stack.translate(0,-3.4*hide,-3.51*hide);
                turn(stack,0,.114*sin(t*.085)+.22*step*sin(walkBeat),0);
            }
            default->{
                if(bone.startsWith("fore_") || bone.startsWith("rear_")) {
                    if(hide>.96)return false;
                    boolean rear=bone.startsWith("rear_");
                    boolean left=bone.endsWith("_left");
                    double cycle=walkBeat+(rear?.67*PI:0)+(left?PI:0);
                    double lift=max(0,sin(cycle))*1.14*step;
                    stack.translate((left?-3:3)*hide,lift-3.08*hide,
                        1.93*step*cos(cycle)+(rear?-4.4:4.4)*hide);
                    grow(stack,1-.66*hide);
                    turn(stack,-.11*lift,0,0);
                }
            }
        }
        return true;
    }
}
