package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.CourtGuest;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.HearingTurn.*;
import static java.lang.Math.*;

/** The model sits on its tray. The opposite hands hold the corners of
 * the petition silk. The usher judges both from the actual viewing mark. */
final class HearingHands {
    private HearingHands(){}
    private static final int MILK=0xffebbf,SILVER=0xb3d6e3,POOL=0x74e8dc;
    private static final int[] SIDES={-1,1};
    static boolean live(LampHands h){
        return h.f() instanceof CourtGuest f && !h.portrait() && (f.usher() || f.hearing()!=null)
            && action(h.settlement())!=0;
    }
    static double work(CourtGuest f,int p){
        double weight=weight(p);
        return switch(action(p)){
            case SPEAK->.52+.31*weight;
            case TRY->.36+lift(p)*(f.usher()?.48:.63);
            case WAIT->.37;
            default->.19+.16*weight;
        };
    }
    static double bow(CourtGuest f,int p){
        double k=weight(p);
        return switch(action(p)){
            case SPEAK->-.056*k;
            case LISTEN->.056*k*(1+sin(age(p)*.146+f.id()));
            case TRY->lift(p)*(f.usher()?.114:far(p)?-.086:.116);
            default->.027*k;
        };
    }
    static Quaternionf spine(LampHands h,CourtGuest role){
        int p=h.settlement();
        double k=lift(p),side=role.side();
        double lean=role.usher()?.076:role.drill()?-.042:.049;
        var turn=new Quaternionf().rotationYXZ((float)(side*(lean*(.7+.27*h.breath())+.096*k)),
            (float)(-.043-.311*h.bow()-.039*h.work()),(float)(-side*lean*k));
        return h.acting()==null?turn:h.acting().spine(turn);
    }
    static double gaze(int p){
        if(action(p)==TRY)return far(p)?.05:-.208*lift(p);
        return action(p)==LISTEN?.042:-.051;
    }
    static Vector3f hand(LampHands h,CourtGuest f,int side,boolean lead){
        int p=h.settlement();
        double work=h.work(),gesture=lift(p);
        double speech=action(p)==SPEAK?weight(p):0;
        double cue=speech*(h.acting()==null?.27*sin(h.t()*.15):h.acting().cue());
        double breathe=h.breath()*.139;
        double x,y,z;
        if(f.usher()){
            // A small salute on the supporting hand, no released staff.
            x=side*(lead?5.51:1.89)+f.side()*.325*gesture;
            y=(lead?20.97:15.19)+.53*cue+breathe-(lead?.71:.49)*gesture;
            z=(lead?-5.672:-4.586)-.599*gesture;
        }else if(f.drill()){
            double wave=gesture*sin(age(p)*.274);
            double up=gesture*(far(p)?1.86:-.51);
            x=side*(3.965+1.221*work+.363*gesture);
            y=18.858+1.875*work+breathe+.65*cue+up+side*wave*(far(p)?.98:.34);
            z=-6.601-.91*work-.62*gesture;
        }else{
            // Both hands support the same rigid tray. Level the boat,
            // lift the tray lip to the latch or turn it toward the lamp.
            double tilt=switch(f.hearing()){
                case FALLS->-.576*gesture;
                case QUARRY->.397*gesture;
                case KILN,PASS->.187*gesture;
                default->.049*gesture;
            };
            x=side*4.052;
            y=16.672+breathe+1.836*work+.43*cue+side*tilt;
            z=-6.224-.72*work-.61*gesture;
        }
        return new Vector3f((float)x,(float)(y+h.lift()),(float)z);
    }
    static StreetFace expression(LampHands h,int palette){
        int p=h.settlement();
        var who=(CourtGuest)h.f();
        double test=lift(p),sway=sin(h.t()*.075+who.id());
        boolean known=ribbon(p)>0;
        double relief=known?.428+.133*sway:who.usher()?.157:.045;
        double worry=known?.06:who.usher()?.084:who.drill()?.31:.192;
        return new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,relief,worry,.03,.048,
            .093*sway,far(p)?.037:-.36*test,sin(age(p)*.151)*weight(p)*.066,known?.79:.36);
    }

    static void tray(FairPaint d,CourtGuest who,int p,int detail){
        double tilt=lift(p);
        int ribbon=ribbon(p);
        if(action(p)!=TRY && ribbon==0)return;
        int colour=who.colour();
        // Each fitting is part of the original model on the tray.
        switch(who.hearing()){
            case KILN->{
                d.push(-.178,.659,-1.923).yaw(-.16+.357*tilt);
                rod(d,RUSSET,.51,-2.841,0,0,2.443,0,0);
                for(int k:SIDES)d.box(k*2.29,0,0,.421,1.065,1.113,GOLD);
                d.box(-.85,.259,0,1.358,.755,.786,colour);
                d.pop();
            }
            case PASS->{
                for(int k:SIDES){
                    d.line(1.558*k,.87,1.3,0,1.167+tilt*.57,1.798,.122,colour);
                    d.box(1.558*k,.923,1.348,.725,.36,.183,GOLD);
                }
                d.box(0,1.167+tilt*.57,1.798,.411,.441,.38,MILK);
            }
            case QUARRY->{
                d.push(-2.14,1.811,.836).lean(.51+.944*tilt);
                d.box(0,-.542,0,.329,1.387,.212,SILVER);
                oval(d,SILVER,0,-1.407,0,.57,.761,.226,6);
                d.box(0,.205,0,.44,.52,.334,GOLD);
                d.pop();
            }
            case FALLS->{
                for(int k:SIDES){
                    d.push(k*1.443,.709,1.269).lean(-k*.16);
                    d.box(0,0,0,.834,.452,.156,colour);
                    d.box(-.515,0,0,.25,.642,.161,MILK);
                    d.pop();
                }
                if(detail>0)for(int i=0;i<3;i++)
                    d.box(1.476+i*.217,.338,1.349,.108,.496,.123,GOLD);
            }
            case ROOTS->{
                d.push(.813,2.87,1.518).lean(-.113+tilt*.269);
                d.box(0,0,0,1.74,1.14,.19,MILK);
                d.box(0,0,.165,1.46,.184,.156,colour);
                for(int k:SIDES){
                    d.push(-.28,k*.219,.143).lean(k*.695);
                    d.box(0,0,0,.81,.184,.184,colour);
                    d.pop();
                }
                d.pop();
            }
            case DIAL->{
                d.push(3.633,3.198,0).lean(-.37*tilt);
                d.box(0,-.831,0,.292,1.522,.294,DARK);
                oval(d,GOLD,0,-1.57,0,.467,.51,.544,6);
                d.pop();
            }
            case SKY->{
                for(int k:SIDES){
                    d.push(k*1.428,2.164,1.357).yaw(k*(1.396-1.26*tilt));
                    d.box(-k*.637,0,0,1.28,3.511,.245,colour);
                    d.box(-k*.583,-1.51,.171,1.199,.257,.17,GOLD);
                    if(k==1)d.box(-k*.943,1.35,.169,.682,.671,.182,CANDLE);
                    d.pop();
                }
            }
            case CHOIR->{
                if(detail>0)rim(d,3.47,.332+tilt*.293,.045,.061,MILK,12);
                d.box(.516,3.421,-.217,.437,.089,.25,POOL);
            }
        }
    }

    static void knot(FairPaint d,CourtGuest g,int p,Vector3f mid,double slant,double span,double t){
        int mark=ribbon(p);
        if(mark==0 || g.hearing()==null)return;
        double start=g.drill()?span*.37:3.413;
        d.push(mid.x,mid.y,mid.z).lean(slant);
        d.push(-start,g.drill()?-.083:.753,g.drill()?-.861:-2.961);
        int colour=g.hearing().road.colour;
        d.box(0,0,0,1.067,.72,.537,GOLD);
        if(mark==1){
            // Joined ends, two short tassels.
            for(int k:SIDES){
                d.push(k*.253,-.129,-.23).lean(k*.213+.075*sin(t*.117+k));
                d.box(0,-.848,0,.613,1.904,.21,k==1?colour:MILK);
                d.box(0,-1.596,-.143,.681,.279,.156,GOLD);
                d.pop();
            }
        }else{
            // One visible pennant long enough to see from the steps.
            d.push(0,-.052,-.266).lean(.107*sin(t*.11));
            d.box(0,-1.742,0,.955,3.527,.214,colour);
            for(int i=0;i<2;i++)d.box(0,-2.258-.486*i,-.142,.973,.206,.162,MILK);
            d.pop();
        }
        d.pop();d.pop();
    }
}
