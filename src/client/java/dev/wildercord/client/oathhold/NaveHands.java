package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.GateHours;
import dev.wildercord.world.sites.oathhold.LoftFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.TurnedMetal.DARK;
import static dev.wildercord.client.oathhold.TurnedMetal.GOLD;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static dev.wildercord.world.sites.oathhold.NaveTurn.*;
import static java.lang.Math.*;

/** Paper slides from the edge of the book under a hinged clip at the
 * top of the lamp. Both props stay in their owners' hands. The two
 * holders agree on the same world point even at different heights. */
final class NaveHands {
    private NaveHands(){}
    private static final int PAGE=0xffecc2,FOLD=0xd4a25b;
    static boolean live(LampHands h){
        return !h.portrait() && (h.f() instanceof LoftFolk f && f.nave() ||
            h.f() instanceof GateHours g && g.atDrum() && h.settlement()!=0);
    }
    private static double offer(int p){
        int move=action(p);
        return move==GIVE || move==TAKE?reach(p):0;
    }
    static double bow(int p){
        double turn=expression(p);
        return switch(action(p)){
            case GIVE,TAKE->.103*offer(p);
            case WRITE->.205*turn;
            case TELL->-.061*turn;
            case LISTEN->.074*sin(age(p)*.119)*turn;
            default->.041*turn;
        };
    }
    static Vector3f hand(LampHands h,LoftFolk role,int side){
        int state=h.settlement(),part=action(state);
        boolean carries=role.trade()==BEARER;
        double work=offer(state);
        double explain=part==TELL?expression(state):0;
        double check=part==WRITE?expression(state):0;
        double stroke=check*sin(.24*age(state));
        double outward=side*(carries?2.83:4.88)+stroke*.29;
        double y=h.lift()+(carries?19.52:18.39)+h.breath()*.191+side*stroke*.45+1.19*work;
        double z=-(carries?6.47:6.08)-.75*explain-2.53*work+.44*check;
        if(side>0){
            outward-=check*2.11;
            y+=check*2.12;
            z-=check*.623;
        }
        if(h.acting()!=null)y+=explain*h.acting().cue()*.84;
        return new Vector3f((float)outward,(float)y,(float)z);
    }
    static Vector3f support(LampHands h,Vector3f left){
        // The left palm keeps the weight while the right hand writes.
        return new Vector3f(left).add(4.88F,0,0);
    }
    static Vector3f fold(LampHands h,Vector3f middle){
        double pass=offer(h.settlement());
        boolean lamp=h.f().gesture()==BEARER;
        var leaving=new Vector3f(middle).add(0,lamp?.34F:1.31F,lamp?-.76F:-1.47F);
        var meeting=new Vector3f(0,(float)(HEIGHT*16/h.size()),(float)(-REACH*16/h.size()));
        return leaving.lerp(meeting,(float)pass);
    }
    static void margin(FairPaint d,LampHands h,int petal,int trim,int lod){
        int p=h.settlement(),style=mark(p);
        if(style==SHARED){
            // Matching registration tabs in every copy.
            for(int k:new int[]{-1,1}){
                d.push(k*3.11,2.81,-1.73).yaw(-k*.41);
                d.box(0,.044,0,1.11,1.91,.151,petal);
                d.box(0,.841,-.12,1.18,.531,.151,GOLD);
                if(lod>0)d.box(0,.216,-.118,.38,.48,.149,trim);
                d.pop();
            }
        }else if(style==SOLO){
            // A single silk ribbon with a small brass weight.
            d.push(1.02,-.85,-1.33).lean(.079*sin(.138*h.t()));
            d.box(0,0,0,.872,7.642,.186,trim);
            d.box(0,-3.41,-.114,1.142,.691,.307,GOLD);
            d.box(0,-4.11,-.014,.697,.896,.263,petal);
            d.pop();
        }
    }
    static void leaf(FairPaint d,LampHands h,Vector3f middle,int petal,int trim,int lod){
        int p=h.settlement(),move=action(p);
        if(h.f().gesture()==BEARER && (move==GIVE || move==TAKE)){
            var clip=fold(h,middle);
            d.line(middle.x,middle.y,middle.z,clip.x,clip.y,clip.z,.206,GOLD);
            d.push(clip.x,clip.y,clip.z);
            d.box(0,0,0,1.98,1.074,.645,GOLD);
            d.push(0,.459,-.211).tip(-1.38*offer(p));
            d.box(0,-.597,0,.674,1.277,.27,trim);
            d.pop();d.pop();
        }
        if(!hasSlip(p))return;
        var sheet=fold(h,middle);
        double open=move==WRITE?expression(p):0;
        double slide=offer(p);
        d.push(sheet.x,sheet.y,sheet.z).tip(.646+slide*(PI*.5-.646)-.069*open);
        double width=4.43;
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).yaw(s*(.714-.639*open-.714*slide));
            d.box(s*width*.25,0,0,width*.5,2.57,.22,PAGE);
            d.box(s*width*.25,.94,-.134,width*.45,.194,.141,trim);
            if(lod>0)for(int i=0;i<3;i++)
                d.box(s*width*.23,.384-.47*i,-.154,i==2?1.045:1.539,.129,.13,i==0?petal:DARK);
            d.pop();
        }
        d.box(0,0,-.04,.268,2.69,.263,FOLD);
        if(open>0){
            double x=.61+sin(age(p)*.257)*1.14;
            d.push(x,.407-.84*age(p)/SPAN,-.297);
            d.box(0,0,0,.252,.48,.331,GOLD);
            var nib=d.pos(0,0,0);
            d.pop();d.pop();
            var hand=h.hand(1);
            var grip=d.pos(hand.x-.58,hand.y-.23,hand.z-.887);
            var plume=new Vector3f(grip).sub(nib).normalize(1.42F).add(grip);
            d.thread(nib,plume,.152,DARK);
            d.thread(grip,plume,.231,petal);
            return;
        }
        d.pop();
    }
    static StreetFace mood(LampHands h,int palette){
        boolean nave=h.f() instanceof LoftFolk;
        int p=h.settlement();
        boolean mended=nave && mark(p)!=0;
        double down=nave?-.42*offer(p)-(action(p)==WRITE?.26:0):-.16;
        double tension=nave && h.f().gesture()==CHOIR && !mended?.29:.047;
        return new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,
            mended?.50:.117,tension,0,.045,.125*sin(h.f().id()+.063*h.t()),down,0,.48);
    }
    static void perform(FairPaint d,LampHands h,int palette,int lod){
        perform(d,h,palette,lod,1);
    }
    static void perform(FairPaint d,LampHands h,int palette,int lod,double fit){
        var face=h.expression()==null?mood(h,palette):h.expression();
        var neck=h.spine().transform(new Vector3f(0,11.01F,0));
        d.push(0,0,0).scale(h.size()/16);
        d.faceLight(true);
        d.push(neck.x,14.18+h.lift()+neck.y,neck.z).rotate(h.gaze()).scale(fit);
        face.byLantern(d,h.f().id(),palette,h.t(),lod);
        d.pop();
        d.faceLight(false);
        for(int s:new int[]{1,-1}){
            var wrist=h.hand(s);
            boolean book=h.f().gesture().pew();
            double release=book?.28+.22*offer(h.settlement()):.075;
            d.push(wrist.x,wrist.y,wrist.z).lean(s*(book?.382:.181));
            d.box(0,0,-.113,1.715,1.287,1.077,face.palm());
            d.push(-s*.774,.158,-.716).lean(-s*.44);
            d.box(0,.104,-.056,.627,.773,.837,face.palm());
            d.pop();
            int fingers=lod==2?4:2;
            double width=1.81/fingers;
            for(int i=0;i<fingers;i++){
                d.push(s*(i-(fingers-1)*.5)*width,-.379,-.736).tip((1-release)*.916+.031*i);
                d.box(0,-.114,-.154,width*.92,.521,.694,face.palm());
                d.push(0,-.217,-.401).tip((1-release)*.76);
                d.box(0,-.116,-.028,width*.85,.447,.485,face.palm());
                if(lod==2)d.box(0,-.139,-.281,width*.69,.21,.12,face.crease());
                d.pop();d.pop();
            }
            d.pop();
        }
        d.pop();
    }
}
