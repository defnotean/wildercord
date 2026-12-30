package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.GuildHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;
import static java.lang.Math.*;

final class ProofHands {
    private ProofHands(){}
    private static final int PAPER=0xffefc7,INK=0x2f395c,BRASS=0xf2ba55,BLUE=0x2f8189,RED=0xb73843;
    static boolean live(LampHands h){
        return !h.portrait() && h.f() instanceof GuildHand && move(h.settlement())!=0;
    }
    static double work(int p){
        return switch(move(p)){
            case DRAW,MAKE,TEACH->.58+.4*weight(p);
            case CARRY->.17;
            case GIVE,TAKE->.26+.56*reach(p);
            case SAY,OFFER->.22+.17*weight(p);
            default->.168;
        };
    }
    static double bow(GuildHand f,int p){
        double k=weight(p);
        return switch(move(p)){
            case DRAW->k*(.187+.026*sin(age(p)*.271));
            case MAKE,TEACH->.095*reach(p);
            case GIVE,TAKE->.103*reach(p);
            case SAY,OFFER->-.067*k;
            case LISTEN->k*(.036+.033*cos(age(p)*.169+f.id()));
            default->.017*k;
        };
    }
    static Quaternionf spine(LampHands h,GuildHand f){
        int p=h.settlement();
        double turn=(f.id()%9-4)*.017+.083*h.speed()*sin(h.stride());
        double lean=(f.duty()==5?-.013:f.duty()==2?.038:.022)*h.breath();
        var chest=new Quaternionf().rotationYXZ((float)turn,(float)(-.063-.31*h.bow()-.067*h.work()),(float)lean);
        return h.acting()==null?chest:h.acting().spine(chest);
    }
    static double gaze(int p){
        return switch(move(p)){
            case DRAW->-.37*weight(p);
            case GIVE,TAKE,MAKE,TEACH->-.245*reach(p);
            case LISTEN->.038;
            default->-.04;
        };
    }
    static StreetFace face(LampHands h,int palette){
        var who=(GuildHand)h.f();
        int p=h.settlement();
        double worry=who.duty()==1 && design(p)==0?.29:.059;
        double bright=design(p)!=0?.29:.124;
        return new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,
            bright+.064*cos(who.id()),worry,0,who.duty()==5?.161:.053,
            .127*sin(h.t()*.083+who.id()),gaze(p)-.063,0,.47);
    }
    private static boolean custom(int p){
        return switch(move(p)){
            case CARRY,DRAW,MAKE,TEACH,GIVE,TAKE,OFFER->true;
            default->false;
        };
    }
    static Vector3f hand(LampHands h,GuildHand f,int side,boolean lead){
        int p=h.settlement();
        if(!custom(p)){
            var grip=GuildTools.hand(f,h.t(),side,lead,h.work(),h.lift(),h.breath());
            // Keep the guard on the hilt, and the broom in both hands.
            if(h.acting()!=null && f.duty()<=3 && lead)grip.y+=.66F*(float)h.acting().cue();
            return grip;
        }
        double a=age(p),k=reach(p);
        double x=side*3.684,y=18.794+h.lift()+h.breath()*.186,z=-6.731;
        if(handover(p)){
            double height=HEIGHT*16/h.size();
            x*=1-.119*k;
            y+=(height-.34-y)*k;
            z-=1.121*k;
        }else if(move(p)==OFFER){
            // Lift the copy at the invitation, over the open palms.
            double u=weight(p);
            x=side*(2.96+.209*u);
            y+=.83+.651*u;
            z+=.482-u*1.126;
        }else if(move(p)==CARRY){
            x=side*2.96;
            y+=.83+.26*h.speed()*abs(cos(h.stride()));
            z+=.482;
        }else if(move(p)==DRAW){
            if(lead){
                x-=side*(.829+1.287*sin(a*.264))*k;
                y+=1.331+(.57+.266*cos(a*.268))*k;
                z-=.624;
            }else x*=.866;
        }else{
            y+=1.54*k;z-=.681*k;
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static Vector3f contact(LampHands h,Vector3f middle){
        var p=new Vector3f(middle).add(0,.124F,-.854F);
        var touch=new Vector3f(0,(float)(HEIGHT*16/h.size()),(float)(-REACH*16/h.size()));
        return handover(h.settlement())?p.lerp(touch,(float)reach(h.settlement())):p;
    }
    private static int dye(int p){return (design(p)&1)==0?BLUE:RED;}
    static void tab(FairPaint d,LampHands h,int side){
        int p=h.settlement();
        // Two differently cut corners, with a brass pin added only
        // after the owner has pressed the working copy.
        var pin=h.spine().transform(new Vector3f(side*3.163F,8.151F,-2.286F));
        d.push(pin.x,pin.y+11.4+h.lift(),pin.z).rotate(h.spine()).lean(side*.114);
        d.box(0,0,0,.812,1.927,.27,dye(p));
        d.box((design(p)&1)==0?.177:-.177,-1.028,0,.461,.587,.27,dye(p));
        if(badge(p)>2)d.box(0,.597,-.157,.983,.411,.27,BRASS);
        d.pop();
    }
    /** Face the pattern towards the guest. The working notes on the
     * other side still face the courier when they lower their hands. */
    static void printFace(FairPaint d,GuildHand f,int p,int lod){
        int thread=dye(p);
        d.box(0,-.161,0,.227,.091,2.88,thread);
        d.box(.97,-.17,-.67,1.25,.095,.115,INK);
        d.box(.84,-.17,-.22,1.00,.095,.145,INK);
        d.box(.71,-.17,.13,.75,.095,.12,thread);
        d.box(.47,-.21,.83,.552,.179,.566,0xad252c);
        if(lod>1)d.box(.521,-.322,.774,.241,.061,.21,BRASS);
        switch(f.craft()){
            case WATCH->{
                for(int i=0;i<8;i++){
                    double a=i*PI/4,b=(i+1)*PI/4;
                    d.stroke(-1+.757*cos(a),-.19,.76*sin(a),
                        -1+.757*cos(b),-.19,.76*sin(b),.137,INK);
                }
                d.stroke(-1,-.229,0,-1.27,-.229,-.44,.121,thread);
                d.stroke(-1,-.229,0,-.39,-.229,.17,.149,thread);
            }
            case DROP->{
                d.stroke(-1.58,-.207,.89,-.675,-.207,-.97,.233,INK);
                d.stroke(-1.46,-.201,-.91,-.354,-.201,-.348,.449,thread);
                d.box(-1.54,-.204,-.05,.33,.156,.28,BRASS);
            }
            default->{
                d.box(-.986,-.177,0,1.312,.09,1.462,INK);
                d.box(-.986,-.23,0,.915,.056,1.055,thread);
                d.stroke(-1.32,-.283,.41,-.678,-.283,-.429,.181,BRASS);
            }
        }
    }
    static void draw(FairPaint d,LampHands h,GuildHand f,Vector3f high,Vector3f low,Vector3f mid,int side,int lod){
        int p=h.settlement();
        if(!custom(p)){
            GuildTools.draw(d,f,high,low,mid,h.t(),side,lod,h.work(),h.lift());
            return;
        }
        GuildTools.uniform(d,f,lod,h.lift(),side);
        if(move(p)==MAKE || move(p)==TEACH){
            d.push(mid.x,mid.y+.336,mid.z-.604);
            d.box(0,0,0,7.271,.389,3.906,0x9e543a);
            d.box(0,.189,-.084,6.858,.167,3.592,0xffdfa1);
            d.box(0,-.029,-1.965,6.873,.391,.224,dye(p));
            d.push(0,.29,-.247).yaw(-.628+.513*reach(p)+.176*sin(age(p)*.19));
            ProofModel.draw(d,f.craft(),(design(p)&1)==0,age(p),lod);
            d.pop();d.pop();
            return;
        }
        if(handover(p)){
            var target=contact(h,mid);
            d.stroke(mid.x,mid.y,mid.z,target.x,target.y,target.z,.261,BRASS);
            d.box(mid.x,mid.y,mid.z,6.52,.366,.487,dye(p));
        }
        if(!paper(p))return;
        boolean writing=move(p)==DRAW;
        var sheet=writing?new Vector3f(low).add(side*2.642F,.486F,-.696F):contact(h,mid);
        double open=writing?1:0;
        d.push(sheet.x,sheet.y,sheet.z).tip(writing?.312:1.24+.333*reach(p));
        d.box(0,0,0,5.957,.254,2.942+open,PAPER);
        if(move(p)==OFFER)printFace(d,f,p,lod);
        d.box(0,.152,0,.499,.193,3.001+open,dye(p));
        d.box(-1.641,.166,.43,1.662,.11,.16,INK);
        d.box(-1.686,.183,-.002,1.596,.114,.14,dye(p));
        d.box(1.326,.187,-.567,1.106,.136,.871,BRASS);
        if(lod==2)d.box(1.34,.244,-.57,.423,.149,.431,dye(p));
        if(writing){
            double stroke=sin(age(p)*.264)*1.021;
            var nib=d.pos(side*(.956+stroke),.243,-1.105+age(p)*.022);
            d.pop();
            var grip=d.pos(high.x,high.y,high.z-.6);
            var pen=new Vector3f(grip).sub(nib);
            if(pen.lengthSquared()>.0001F){
                // Both points have already passed through the pose stack.
                float unit=h.size()/16;
                pen.normalize(1.371F*unit).add(grip);
                d.thread(nib,pen,.116*unit,INK);
                d.thread(grip,pen,.21*unit,BRASS);
            }
            return;
        }
        d.pop();
    }
}
