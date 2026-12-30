package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.BenchWork;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.GuildHand;
import dev.wildercord.world.sites.oathhold.GuildSquare.Trade;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

/** Work travels with the hands. In particular, the lead hand can play
 * a stroke, turn a crank, pull slack or demonstrate the finished part.
 * The other hand holds the work. Nothing is anchored to an empty counter
 * while its maker is away from it. */
final class GuildTools {
    private GuildTools(){}
    private static final int[] BINDING={CLARET,BLUE,0xaf235e,PEACOCK,0x72329d,0x89411e,0x337638,VERMILION};
    private static int dye(BenchWork f){
        return BINDING[(f.craft().ordinal()+f.trim()*3)%8];
    }
    static double tick(BenchWork f,double time){
        return time*(.169+.023*(f.rhythm()%7))+f.id()*1.25;
    }
    private static double swing(double a){
        double t=a/(2*PI);
        t-=floor(t);
        return span(t,.061,.648,.703,.818)+.147*span(t,.843,.895,.917,.986);
    }
    // Petra brings the clock pattern on her round. Keep the broom
    // for the sweep of the arcade after the other hands have left.
    private static boolean delivering(BenchWork f,double t){
        if(!(f instanceof GuildHand g) || !"city_sweeper_satchel_1".equals(CityDress.workshop(g)))return false;
        double phase=g.local(t);
        return phase<.635 || phase>=.984;
    }
    /** A habit at the bench. Speech, listening and handovers keep
     * their own targets. Let the eyes lead the hand by a few frames. */
    static Quaternionf glance(GuildHand g,LampHands pose,Quaternionf head){
        String coat=CityDress.workshop(g);
        if(coat==null || g.speaking(pose.t()))return head;
        double a=tick(g,pose.t()+2),w=pose.work(),off=sin(a*.277);
        double turn=g.id()%3==1?-1:1;
        switch(coat){
            case "city_townsfolk_chime_1" -> {
                // Bring the brass to one ear and listen to the decay.
                double listen=w*(.5-.5*cos(a*.5));
                head.rotateY((float)(turn*(.13+.37*listen))).rotateX((float)(.07+.15*listen))
                    .rotateZ((float)(turn*(.13-.249*listen)));
            }
            case "city_sweeper_satchel_1" -> {
                // Look up from the dial to the person receiving it.
                double lift=delivering(g,pose.t())?.5+.5*cos(a*.482):0;
                head.rotateY((float)(turn*(lift*.223-.164))).rotateX((float)(w*lift*.41))
                    .rotateZ((float)(-.137+.063*off));
            }
            case "city_townsfolk_striker_2" -> {
                double aim=w*(.5+.5*cos(a*.64));
                head.rotateY((float)(turn*(aim*.424-.093))).rotateX((float)(.129+.071*aim))
                    .rotateZ((float)(-.114-.086*aim));
            }
            case "city_sweeper_brush_2" -> {
                double sweep=tidying(g,pose.t(),w);
                head.rotateY((float)(turn*(.217*off-.239*sweep*sin(a*.719))))
                    .rotateX((float)(.224*w-.327*sweep)).rotateZ((float)(.14-.083*sweep));
            }
        }
        return head;
    }

    static double bow(BenchWork f,double time,double w){
        if(f.speaking(time))return -.085+.048*sin(time*.433);
        double a=tick(f,time);
        if(delivering(f,time))return -.037+w*(.054+.087*cos(a*.482));
        if(brush(f))return -.024+.044*w*cos(a*.358)+tidying(f,time,w)*(.249+.066*cos(.719*a));
        if(f.duty()==4)return w*(.182+.067*cos(a));
        if(f.duty()==1 && f.craft()==Trade.WATCH)return w*(-.042+.063*sin(a*.5));
        if(f.duty()==1 && f.craft()==Trade.DROP)return w*(.034+.059*cos(a*.64));
        if(f.duty()!=0)return w*(f.duty()==5?-.021:.082+.044*cos(a));
        return w*switch(f.craft()){
            case DROP,HELM,KEEL -> .279-.387*swing(a);
            case LANTERN,LENS,LIGHT,MOON -> -.063-.087*sin(a);
            case NOODLES,SILK,NET -> .118+.093*cos(a);
            case TIGER,QUILL,WATCH,OWL,SUMS,KEYS -> .158+.052*sin(a*.389);
            default -> .072+.056*sin(a);
        };
    }
    static Vector3f hand(BenchWork f,double time,int s,boolean lead,double w,double lift,double breath){
        double a=tick(f,time),c=w*cos(a),v=w*sin(a),r=w*.5-.5*c;
        double x=lead?3.648:3.296,y=17.234,z=-6.621;
        switch(f.duty()){
            case 1,2 -> {
                if(f.duty()==1 && f.craft()==Trade.WATCH){
                    double listen=w*(.5-.5*cos(a*.5));
                    x=lead?2.884+.579*v:6.166-.927*listen;
                    y+=lead?2.419+.418*c:2.831+2.376*listen;
                    z+=lead?1.316+v*.278:.719+listen*1.609;
                }else if(f.duty()==1 && f.craft()==Trade.DROP){
                    double ring=w*(.5+.5*cos(a*.64));
                    // The hammer crosses the centre of the apron below the chin.
                    // Keep the face clear of the cap during the inspection.
                    x=lead?-.649-.474*ring:6.093-.363*ring;
                    y+=lead?2.858+.442*v:6.452+1.137*ring;
                    z+=lead?1.196+.247*c:.552-.739*ring;
                }else{x=lead?2.37+v*1.181:3.921;y+=lead?2.477+.578*c:.23;z+=lead?-.537:-.17;}
            }
            case 3 -> {x=lead?4.386+v:3.381;y+=lead?1.725+r*2.118:-.436;z+=lead?-.99*c:.27;}
            case 4 -> {
                if(delivering(f,time)){
                    double give=.5+.5*cos(a*.482);
                    x=lead?5.121+.33*v:3.737;
                    y=lead?18.672+1.872*give:15.719+.211*c;
                    z=lead?-5.631-2.068*give:-2.239;
                }else if(brush(f)){
                    double tidy=tidying(f,time,w),sway=sin(.719*a);
                    x=lead?4.733+tidy*(1.368*sway-1.35):4.187+.709*tidy;
                    y=lead?22.96+.323*c-1.889*tidy:15.02+.219*v+.528*tidy;
                    z=lead?-3.892-1.267*tidy:-2.032-.544*tidy;
                }else{
                    x=lead?3.662+.541*v:1.949-.983*v;
                    y=lead?20.974+.771*c:15.471+.996*c;
                    z=lead?-4.481:-6.43+v*.758;
                }
            }
            case 5 -> {x=lead?6.297:4.193;y+=lead?2.827*w+.495*v:-2.693;z+=lead?1.581:2.454;}
            default -> {
                switch(f.craft()){
                    case DROP,HELM,KEEL -> {
                        double liftHammer=w*swing(a);
                        x=lead?3.369+1.513*liftHammer:3.568;
                        y+=lead?.22+7.638*liftHammer:.318*c;
                        z+=lead?liftHammer*3.632:-1.181;
                    }
                    case WYRM,LANTERN -> {
                        x=lead?1.368+2.541*(1-r):4.749;
                        y+=lead?2.231+2.947*r:.17+1.046*r;
                        z+=lead?1.661*r:-1.297;
                    }
                    case KEYS,ENGINE,WATCH,MILL,HELM_WHEEL -> {
                        double mul=f.craft()==Trade.HELM_WHEEL?2.682:1.742;
                        x=lead?2.848+mul*c:3.782;
                        y+=lead?1.379+mul*v:.917;
                        z+=lead?.878*c:-.968;
                    }
                    case OWL,DIRIGIBLE,ORBIT,MOON,WHALE -> {
                        x=4.17;y+=1.389+1.817*r+.491*v*s;z+=1.176*r;
                    }
                    case TONIC,LOBSTER,SWEETS,CITRON,WAVE,BLOOM -> {
                        x=lead?3.481-1.42*r:3.072;
                        y+=lead?1.873+3.591*r:1.131*v;
                        z+=lead?.348*v:-.468;
                    }
                    case LENS,LIGHT -> {x=lead?2.138:4.866;y+=lead?1+5.441*r:.628;z+=lead?1.643*r:0;}
                    case QUILL,TIGER,SUMS -> {x=lead?1.556+1.929*v:3.533;y+=lead?2.16+.633*c:.131;z+=lead?-.662*c:-.849;}
                    case SILK,NOODLES -> {x=lead?2.556+2.011*v:3.527;y+=lead?1.566+5.266*r:.327;z+=lead?-.661:-.258;}
                    case FAN,HARP -> {x=lead?2.543+1.195*c:3.581;y+=lead?3.352+1.895*v:.872;z+=lead?1.286*c:-1.031;}
                    case CARPET,NET -> {x=3.561+3.118*r;y+=s*(1.284+1.677*v);z+=.832*c;}
                }
            }
        }
        if(f.duty()==0){
            // Lean across the front edge of the table. A stocky sleeve
            // can hide the work against the chest even on a valid rig.
            z-=1.173+.666*w;
            y+=(1.042+.984*w)*max(0,min(1,(22.647-y)*.39));
            if(lead && f.craft()==Trade.NOODLES)y+=.779;
        }
        if(f.speaking(time) && lead && f.duty()!=4){
            y+=.691+.607*sin(a*1.427);
            z-=.836;
        }
        return new Vector3f((float)(s*x),(float)(y+lift+.173*breath),(float)z);
    }
    static void draw(FairPaint d,BenchWork f,Vector3f h,Vector3f b,Vector3f m,
                     double time,int s,int detail,double w,double lift){
        int ink=dye(f);
        boolean fine=detail>1;
        double a=tick(f,time),v=w*sin(a);
        apron(d,f,ink,detail,lift,s);
        if(detail==0 && !f.bench())return;
        switch(f.duty()){
            case 1,2 -> {
                if(f.duty()==1 && f.craft()==Trade.WATCH)bell(d,b,s,v,fine);
                else if(f.duty()==1 && f.craft()==Trade.DROP)knockers(d,h,b,s,a,w,fine);
                else note(d,h,b,s,a*w,ink,f.duty()==1,fine);
            }
            case 3 -> {
                plate(d,b,s,2.37);
                d.push(h.x,h.y,h.z).lean(-s*.632).yaw(a*.471);
                turn(d,8,GOLD,-.34,0,-.34,1.423,.34,1.423,.34,0);
                d.box(0,.386,0,1.223,.265,1.172,ink);
                d.pop();
                pack(d,b.x+1.721*s,b.y+1.947,b.z,ink,2.672);
            }
            case 4 -> {
                if(delivering(f,time))clockSlip(d,h,s,a,fine);
                else if(brush(f))besom(d,h,s,a,tidying(f,time,w),w,fine);
                else sweep(d,h,b,s,v,ink,fine);
            }
            case 5 -> {
                lamp(d,h.x,h.y,h.z,ink,.847,.112*v);
                d.push(b.x,b.y,b.z).lean(s*.19).tip(.37);
                d.box(0,-1.645,0,.98,6.94,1.091,DARK);
                d.box(0,1.91,0,1.304,1.47,1.34,GOLD);
                d.box(0,-.281,0,3.14,.579,1.401,ink);
                d.pop();
            }
            default -> {
                var trade=f.craft();
                switch(trade.quarter()){
                    case 0 -> smith(d,trade,h,b,m,s,a,w,ink,fine);
                    case 1 -> college(d,trade,h,b,m,s,a,w,ink,fine);
                    case 2 -> market(d,trade,h,b,m,s,a,w,ink,fine);
                    case 3 -> harbour(d,trade,h,b,m,s,a,w,ink,fine);
                }
            }
        }
    }

    static void uniform(FairPaint d,BenchWork f,int detail,double lift,int s){apron(d,f,dye(f),detail,lift,s);}
    private static void apron(FairPaint d,BenchWork f,int ink,int detail,double lift,int s){
        if(f instanceof GuildHand tailor && CityDress.workshop(tailor)!=null)return;
        if(f.duty()>1){
            d.push(-5.732*s,20.71+lift,-1.067).lean(s*.187);
            d.box(0,.386,0,3.56,1.593,4.757,ink);
            d.box(0,0,0,3.684,.427,4.911,GOLD);
            d.pop();
            return;
        }
        int edge=f.duty()==1?SILK:GOLD;
        int field=f.duty()==1?tone(ink,141):ink;
        d.push(0,lift,0);
        for(int t:SIDE){
            beam(d,field,1.47,.691,t*3.317,22.266,-2.183,t*2.479,17.876,-2.773);
            d.box(t*3.517,22.073,-2.288,1.774,.678,1.223,edge);
        }
        d.box(0,14.062,-2.54,6.613,8.594,.67,field);
        d.box(0,13.398,-2.963,7.431,1.237,.413,OXIDE);
        d.box(0,10.634,-2.921,6.759,.563,.36,edge);
        if(detail>0){
            d.box(0,13.393,-3.238,1.734,1.513,.253,edge);
            d.box(0,13.393,-3.409,.935,.701,.156,field);
            d.push(0,16.051,-3.011).lean(PI*.25);
            int points=f.craft().quarter()+1;
            for(int j=0;j<points;j++)d.box((j-.5*(points-1))*.922,0,0,.517,2.419,.294,edge);
            d.pop();
        }
        d.pop();
    }
    private static void plate(FairPaint d,Vector3f b,int s,double radius){
        d.push(b.x+s*(radius-.531),b.y+.422,b.z);
        turn(d,10,SILK,-.33,.02,-.286,radius*.79,.261,radius,.431,radius,.084,radius*.74,.06,.03);
        rim(d,.238,radius,.291,.094,COPPER,10);
        d.pop();
    }
    private static void pack(FairPaint d,double x,double y,double z,int ink,double size){
        d.push(x,y,z).scale(size/3.);
        d.box(0,0,0,3.156,2.224,2.764,ink);
        d.box(0,.949,0,3.321,.61,2.894,brighten(ink,71));
        d.box(0,0,0,.477,2.669,3.026,HONEY);
        d.box(0,0,0,3.453,2.657,.498,HONEY);
        for(int k:SIDE){
            d.push(k*.478,1.54,0).lean(k*.478);
            d.box(0,0,0,1.334,.463,.763,SILK);
            d.pop();
        }
        d.pop();
    }
    private static void note(FairPaint d,Vector3f h,Vector3f b,int s,double a,int ink,boolean wing,boolean fine){
        double x=b.x+2.941*s,y=b.y+.379,z=b.z;
        d.push(x,y,z).tip(-.953);
        d.box(0,0,0,6.941,5.446,.429,wing?INDIGO:ink);
        d.box(0,0,.239,6.38,4.982,.136,wing?BLUE:SILK);
        if(wing){
            // Chalk outline of the four-piece mail wing.
            for(int k:SIDE){
                bend(d,SNOWCAP,.179,0,-1.577,.379,k*2.791,1.555,.379,k*.466,.795,.379,0,-1.577,.379);
                if(fine)rod(d,HONEY,.155,k*1.387,-.173,.406,k*.494,.795,.406);
            }
        }else{
            for(int j=-2;j<=2;j++)d.box(-.381,.723*j,.424,j==-2?2.893:4.177,.219,.138,j==2?CLARET:DARK);
            d.box(2.131,-1.389,.479,1.049,.98,.325,CLARET);
        }
        d.box(0,-.054,-.286,5.582,.812,.123,BRASS);
        d.box(0,-.054,-.381,1.175,2.091,.124,HONEY);
        d.pop();
        rod(d,wing?SNOWCAP:DARK,.296,x+s*(.957+.982*sin(a)),y+.699,z-.236,h.x,h.y,h.z);
        if(!wing)plume(d,SILK,GOLD,h.x,h.y,h.z,h.x+s*1.317,h.y+3.93,h.z-.437,1.272,.39,fine);
    }
    private static void clockSlip(FairPaint d,Vector3f h,int s,double a,boolean fine){
        int ink=0x78452a;
        d.push(h.x,h.y-.127,h.z-.677).lean(-s*(.224+.072*sin(a*.482))).tip(.226+.161*cos(a*.482));
        d.box(.64*s,-2.72,0,4.374,5.727,.243,0xffe3ab);
        d.box(.64*s,-2.648,-.137,3.947,5.06,.091,0xfff0c9);
        d.push(.64*s,-2.579,-.209);
        int n=fine?12:8;
        for(int j=0;j<n;j++){
            double u=j*2*PI/n,v=(j+1)*2*PI/n;
            d.stroke(1.42*cos(u),1.42*sin(u),0,1.42*cos(v),1.42*sin(v),0,.136,ink);
            if(fine)d.stroke(1.173*cos(u),1.173*sin(u),0,1.426*cos(u),1.426*sin(u),0,.101,ink);
        }
        d.stroke(0,0,-.04,.53,.573,-.04,.161,ink);
        d.stroke(0,0,-.04,-.941,.218,-.04,.139,ink);
        d.box(-.247,-1.933,0,2.671,.141,.119,ink);
        d.box(1.211,-2.052,.008,.566,.622,.196,CLARET);
        d.pop();d.pop();
    }
    /** The stand sits on the palm. A turned brass dome, a dark rebate
     * and a separate push button stay upright as the wrist comes up. */
    private static void bell(FairPaint d,Vector3f b,int s,double swing,boolean fine){
        int n=fine?12:7;
        d.push(b.x-.218*s,b.y+.681,b.z-.238).lean(-.101*s*swing);
        turn(d,n,DARK,0,0,0,1.615,.216,1.743,.448,1.683,.448,0);
        rim(d,.237,1.77,.209,.064,COPPER,n);
        turn(d,n,OXIDE,.448,1.526,.612,1.541,.669,1.479);
        turn(d,n,GOLD,.669,1.479,1.141,1.427,1.674,1.148,1.961,.71,2.077,0);
        rim(d,.767,1.55,.167,.071,CANDLE,n);
        turn(d,6,DARK,1.998,.187,2.457,.187);
        turn(d,8,GOLD,2.44,.428,2.684,.412,2.702,0);
        if(fine){
            d.box(-.564,1.627,-.998,.186,.513,.204,0xfff5c9);
            d.box(-.862,1.271,-.994,.241,.173,.179,CANDLE);
        }
        d.pop();
    }
    /** One handle, two independently swinging brass knockers. The loops
     * start at the off hand. The small turned pin hammer is in the other. */
    private static void knockers(FairPaint d,Vector3f h,Vector3f b,int s,double a,double w,boolean fine){
        d.push(h.x,h.y,h.z).lean(s*(.343+.093*w*cos(.64*a))).tip(-.198);
        turn(d,6,RUSSET,-1.823,.294,-1.354,.372,3.798,.289);
        rim(d,-1.514,.391,.266,.067,GOLD,6);
        d.push(0,3.668,0).lean(PI/2);
        turn(d,8,OXIDE,-1.786,0,-1.786,.84,-1.631,.982,1.631,.982,1.783,.838,1.783,0);
        for(int k:SIDE)rim(d,k*1.402,1.035,.252,.048,COPPER,8);
        d.pop();
        d.pop();
        for(int k:SIDE){
            double x=1.276*k,y=-2.062,z=-.484;
            d.push(b.x,b.y,b.z).lean(.113*w*sin(a*.64+.419*k)).tip(.086*w*sin(a+.18*k));
            rod(d,RUSSET,.344,0,0,0,x,y,z);
            d.push(x,y-.639,z).yaw(-.144*s+.183*k);
            d.box(0,.139,0,1.687,1.587,.651,COPPER);
            for(int side:SIDE){
                d.box(side*.737,.844,0,.506,.472,.764,GOLD);
                d.box(side*.362,.248,-.381,.228,.191,.192,STEEL);
                if(fine)d.box(side*.714,-.378,-.073,.486,.644,.606,OXIDE);
            }
            d.box(0,-.214,-.416,.832,.719,.376,GOLD);
            d.box(0,-.054,-.624,.352,.222,.121,DARK);
            d.push(0,-1.529,-.542).tip(PI/2+.127*w*cos(a*.92+k*.317));
            int n=fine?10:6;
            turn(d,n,GOLD,-.159,.679,-.143,.946,.116,1.078,.225,.815,.225,.679);
            turn(d,n,COPPER,.225,.679,-.159,.679);
            d.pop();
            d.pop();
            d.pop();
        }
    }
    private static void lamp(FairPaint d,double x,double y,double z,int ink,double scale,double sway){
        d.push(x,y,z).lean(sway).scale(scale);
        for(int k:SIDE)rod(d,HONEY,.267,0,0,0,1.923*k,-2.401,0);
        d.box(0,-4.74,0,3.537,4.558,3.557,CANDLE);
        for(int k:SIDE){
            d.box(0,-4.74+k*2.297,0,4.944,.815,4.937,ink);
            d.box(0,-4.74+k*1.808,0,4.484,.291,4.489,GOLD);
            for(int u:SIDE)d.box(1.804*k,-4.74,1.804*u,.619,4.411,.636,OXIDE);
        }
        d.box(0,-2.041,0,3.481,.864,3.546,GOLD);
        tassel(d,ink,0,-7.294,0,2.098,-sway);
        d.pop();
    }
    // Matthias pulls the loose scale away from the forge with a long
    // switch broom. The shaft runs through the solved hand, even on steps.
    private static boolean brush(BenchWork f){
        return f instanceof GuildHand g && "city_sweeper_brush_2".equals(CityDress.workshop(g));
    }
    static double tidying(BenchWork f,double t,double w){
        return w*span(f.local(t),.635,.765,.879,.984);
    }
    static Vector3f bristles(int side,double a,double tidy,double work){
        double stroke=sin(.719*a);
        return new Vector3f((float)(side*(8.85+tidy*(7.17*stroke-7.47))),
                (float)(.31+.758*(1-work)+.56*tidy*max(0,-cos(.719*a))),
                (float)(-5.34-4.32*tidy-.746*tidy*cos(.719*a)));
    }
    private static void besom(FairPaint d,Vector3f h,int side,double a,double tidy,double work,boolean fine){
        var base=bristles(side,a,tidy,work);
        double x=h.x-base.x,z=h.z-base.z;
        double rise=atan2(hypot(x,z),h.y-base.y);
        d.push(base.x,base.y,base.z).yaw(atan2(x,z)).tip(rise);
        d.box(0,16.048,0,.616,19.672,.602,0x924a24);
        d.box(-.108,16.432,-.294,.172,18.911,.05,0xdf9655);
        d.box(0,25.862,0,.626,.284,.617,0xe7aa62);
        d.box(0,7.503,0,.694,.58,.69,0x542615);
        // Dark, split willow inside, loose light ends outside the binding.
        int count=fine?13:7;
        for(int i=0;i<count;i++){
            double u=2*PI*i/count,c=cos(u),s=sin(u),radius=1.426+.269*cos(3*u);
            double tx=c*radius,tz=s*radius;
            double y=max(.013,tan(rise)*tz+.102*(i%4));
            int color=switch(i%4){
                case 0 -> 0x9a5125;
                case 1 -> 0x733416;
                case 2 -> 0xb66a2d;
                default -> 0x542914;
            };
            rod(d,color,fine?.393:.647,.373*c,6.82+i%3*.17,.373*s,tx,y,tz);
            if(fine){
                rod(d,0x693318,.296,.243*c,5,.243*s,.634*tx,.636*y+.116,.634*tz);
                rod(d,0xdb8c47,.145,.754*c,4.57,.754*s,tx*1.158,.272+y*1.158,tz*1.158);
            }
        }
        for(int i=0;i<3;i++){
            double r=1.663-.148*i;
            d.box(0,5.458+.391*i,0,r,.343,r,i==1?0xc18441:0x693316);
        }
        d.pop();
    }
    private static void sweep(FairPaint d,Vector3f h,Vector3f b,int s,double v,int ink,boolean fine){
        double x=b.x-2.016*s*(1+v),y=4.074,z=b.z-1.383;
        bend(d,RUSSET,.714,h.x+s*.633,h.y+2.169,h.z,h.x,h.y,h.z,b.x,b.y,b.z,x,y,z);
        d.push(x,y,z).lean(-.13*s*(1+v)).yaw(.471*s*v);
        for(int j=-3;j<=3;j++){
            double dx=j*.671;
            beam(d,j%2==0?GOLD:SILK,.964,1.201,dx*.516,.41,0,dx,-3.691+.149*abs(j),.426);
            if(fine)rod(d,COPPER,.206,dx*.416,-1.114,-.43,dx,-3.7,-.23);
        }
        d.box(0,.344,0,3.667,.957,1.877,ink);
        d.box(0,-.245,0,3.934,.426,1.964,GOLD);
        d.pop();
    }
    private static void wheel(FairPaint d,double x,double y,double z,int ink,double angle,double scale,int n){
        d.push(x,y,z).lean(angle).scale(scale);
        for(int i=0;i<n;i++){
            d.push(0,0,0).lean(i*2*PI/n);
            d.box(0,1.97,0,.44,3.943,.41,ink);
            d.box(0,3.974,0,.563,1.301,.724,GOLD);
            d.pop();
        }
        d.box(0,0,0,1.51,1.497,1.432,HONEY);
        d.tip(PI*.5);
        turn(d,14,COPPER,-.487,3.17,-.487,3.582,-.31,3.759,.31,3.759,.487,3.582,.487,3.17,-.487,3.17);
        d.pop();
    }

    private static void hammer(FairPaint d,Vector3f h,Vector3f b,int s,double a,double w,int cap,boolean iron){
        double up=w*swing(a),x=b.x+3.084*s;
        // The hammer head comes to rest on the held workpiece.
        double u=x+.733*s+up*s*4.447,y=b.y+2.069+up*10.42,z=b.z-.606+up*3.9;
        rod(d,OXIDE,.687,h.x+1.118*s,h.y-.674,h.z,h.x,h.y,h.z);
        rod(d,RUSSET,.721,h.x,h.y,h.z,u,y,z);
        d.push(u,y,z).lean(-.32*s*up);
        d.box(0,0,0,2.481,2.167,2.168,cap);
        d.box(.714*s,.11,0,.566,2.348,2.343,GOLD);
        d.box(-1.349*s,0,0,.886,1.79,1.832,brighten(cap,67));
        d.pop();
        d.box(x,b.y+.368,b.z,5.331,1.208,1.854,iron?FIRE:COPPER);
        rod(d,STEEL,.511,b.x-.738*s,b.y,b.z,x,b.y-.341,b.z);
        if(!iron)return;
        double p=a/(2*PI);
        p-=floor(p);
        if(w>.67 && p>.807 && p<.976){
            double at=(p-.807)*5.91;
            for(int i=0;i<6;i++){
                double k=at*(i-2.5)*2.573;
                d.box(x+k*s,b.y+1+at*(13-at*12),b.z-at*(i%3+1),.393,.579,.392,i%2==0?CANDLE:FIRE);
            }
        }
    }
    private static void smith(FairPaint d,Trade t,Vector3f h,Vector3f b,Vector3f m,int s,
                              double a,double w,int ink,boolean fine){
        double x=b.x+s*2.638,y=b.y+1.876,z=b.z-.283,v=w*sin(a);
        switch(t){
            case DROP,HELM -> {
                hammer(d,h,b,s,a,w,STEEL,true);
                if(t==Trade.HELM){
                    d.push(x,b.y-.098,z);
                    turn(d,9,0x647c9b,-2.416,0,-2.243,1.526,-1.087,2.571,0,2.792);
                    rim(d,-.207,2.862,.495,.117,GOLD,9);
                    d.box(0,-.938,-2.381,.639,2.491,1.031,ink);
                    d.pop();
                }
            }
            case WYRM,LANTERN -> {
                boolean glass=t==Trade.LANTERN;
                double u=b.x-2.898*s,heat=1.592+.52*w*(1-cos(a));
                rod(d,STEEL,.706,h.x,h.y,h.z,b.x,b.y,b.z);
                rod(d,COPPER,.679,b.x,b.y,b.z,u,b.y-.93,z);
                d.push(u,b.y-1.1,z).lean(-s*(1.168+.158*v));
                turn(d,8,glass?SKY:VERMILION,-2.277,0,-1.983,1.467,-.776,heat,.579,heat,1.743,.658,2.055,.261);
                rim(d,.366,heat+.01,.437,.101,glass?JADE:GOLD,8);
                rim(d,1.687,.905,.568,.111,DARK,8);
                d.box(-.719,-.413,-heat+.147,.49,1.558,.412,glass?SNOWCAP:CANDLE);
                d.pop();
            }
            case WATCH,ENGINE -> {
                double size=t==Trade.WATCH?1.094:1.201;
                z-=1.632;
                if(t==Trade.WATCH){
                    d.push(x,y,z+.119).tip(PI*.5);
                    turn(d,12,SILK,-.16,0,-.16,3.634,.12,3.634,.12,0);
                    d.pop();
                }
                wheel(d,x,y,z,ink,.971*v,size,t==Trade.WATCH?12:7);
                if(t==Trade.WATCH){
                    rod(d,CLARET,.543,x,y,z-.967,x-.273*v,y+3.099,z-.967);
                    rod(d,DARK,.554,x,y,z-1.04,x-2.141,y-1.049,z-1.04);
                    bend(d,GOLD,.248,x,y-2.331,z,x+.788,y-3.875,z,x+2.37*s,y-3.688,z,x+2.596*s,y-2.171,z);
                }else{
                    wheel(d,x-3.771*s,y-2.336,z-.854,STEEL,-v*1.641,.593,6);
                }
                rod(d,COPPER,.43,h.x,h.y,h.z,x+1.541*s,y+1.323*v,z-.789);
            }
            case KEYS -> {
                d.push(x,y,z).lean(v*.47);
                d.box(0,-1.166,0,4.612,3.709,1.735,ink);
                for(int k:SIDE)d.box(k*1.243,1.683,0,.611,2.231,.786,COPPER);
                d.box(0,2.914,0,3.056,.764,.814,GOLD);
                d.box(0,-.932,-.923,1.349,1.342,.374,DARK);
                d.box(0,-1.565,-.92,.74,1.361,.382,DARK);
                d.pop();
                rod(d,CANDLE,.421,h.x,h.y,h.z,x,y-1.136,z-1.086);
                wheel(d,h.x+1.346*s,h.y,h.z,RUSSET,v,.339,3);
            }
            case DIRIGIBLE -> {
                d.push(m.x,m.y,m.z).lean(v*.233);
                oval(d,ink,0,2.276,0,4.371,2.111,2.128,10);
                for(int k:SIDE){
                    d.push(k*1.62,2.28,0).lean(PI*.5);
                    rim(d,0,2.039,.339,.094,GOLD,10);
                    d.pop();
                    rod(d,GOLD,.221,1.272*k,-1.355,0,3.317*k,1.376,0);
                }
                d.box(0,-1.658,0,3.756,1.437,2.013,OXIDE);
                d.box(0,-1.135,0,4.271,.483,2.293,GOLD);
                d.box(-4.396,2.989,0,1.437,2.462,.465,CORAL);
                d.pop();
            }
            default -> throw new IllegalArgumentException(t.name());
        }
    }

    private static void glass(FairPaint d,Vector3f h,int s,double w,int ink,boolean scope){
        d.push(h.x,h.y,h.z).yaw(s*.269).tip(-PI*.5+.317*w);
        double end=scope?6.172:2.389;
        turn(d,10,ink,-1.47,.02,-1.47,1.118,.186,1.343,end,2.242);
        rim(d,-1.091,1.537,.712,.208,GOLD,10);
        rim(d,end,2.56,.816,.206,GOLD,10);
        turn(d,10,JADE,end+.129,2.21,end+.548,1.73,end+.797,0);
        if(scope)rim(d,2.88,2.017,.449,.156,COPPER,10);
        d.box(.44,end+.672,1.17,.91,.374,.63,SNOWCAP);
        d.pop();
    }
    private static void bottle(FairPaint d,double x,double y,double z,double tilt,int ink,double size){
        d.push(x,y,z).lean(tilt).scale(size);
        turn(d,8,ink,-1.452,.01,-1.452,1.613,-.616,2.114,.59,2.067,1.847,.799,2.438,.797,2.438,0);
        rim(d,2.238,1.013,.543,.158,GOLD,8);
        rim(d,-.376,2.183,.847,.189,brighten(ink,88),8);
        d.box(.615,.562,-1.931,.468,.954,.371,SNOWCAP);
        d.pop();
    }
    private static void college(FairPaint d,Trade t,Vector3f h,Vector3f b,Vector3f m,int s,
                                double a,double w,int ink,boolean fine){
        double x=b.x+s*2.429,y=b.y+.447,z=b.z-.186,v=w*sin(a),r=w*.5*(1-cos(a));
        switch(t){
            case OWL -> {
                d.push(m.x,m.y,m.z-1.379).lean(v*.103).tip(-.611).scale(1.138);
                for(int k:SIDE){
                    d.push(0,0,0).yaw(k*.43);
                    d.box(2.34*k,0,-.344,4.789,6.333,.387,ink);
                    d.box(2.177*k,0,.121,4.398,5.942,.738,SILK);
                    if(fine)for(int j=-2;j<=2;j++)d.box(2.213*k,j, .51,j==2?2.191:3.011,.168,.087,OXIDE);
                    d.box(2.163*k,0,-.697,3.383,.561,.312,HONEY);
                    d.pop();
                }
                d.box(0,0,-.617,.972,6.431,.373,OXIDE);
                if(fine){
                    d.push(0,0,.516).yaw((r-.5)*2.42);
                    d.box(1.987,0,0,4.031,5.8,.124,SNOWCAP);
                    d.pop();
                }
                d.pop();
            }
            case LENS -> {
                glass(d,h,s,r,ink,false);
                pack(d,b.x+s,b.y+.531,z,BLUE,2.674);
            }
            case ORBIT,MOON -> {
                boolean night=t==Trade.MOON;
                d.push(m.x,m.y+.863,m.z).lean(v*.223);
                oval(d,night?INDIGO:BLUE,0,0,0,2.898,2.898,2.898,10);
                d.push(0,0,0).lean(.57).yaw(.616*v);
                rim(d,0,4.119,.442,.221,GOLD,14);
                oval(d,night?SILK:CORAL,3.96*cos(a*.423),0,3.96*sin(a*.423),.946,.946,.946,8);
                d.pop();
                d.push(0,0,0).tip(PI*.5);
                rim(d,0,3.471,.481,.239,night?CANDLE:COPPER,14);
                d.pop();
                if(night){
                    for(int j=-3;j<=3;j++)d.box(-1.771+.161*j*j,.694*j,-2.362,.763,.856,.682,CANDLE);
                }else d.box(0,0,-2.941,.389,5.947,.224,JADE);
                d.pop();
            }
            case SUMS -> {
                d.push(x+.632*s,y+.848,z).tip(-.464);
                for(int k:SIDE){
                    d.box(0,k*2.731,0,7.631,.648,.997,ink);
                    d.box(k*3.537,0,0,.673,5.533,.997,ink);
                }
                for(int j=-1;j<=1;j++){
                    rod(d,HONEY,.197,-3.635,j*1.417,0,3.635,j*1.417,0);
                    for(int i=-1;i<=1;i++){
                        double p=i*1.514+sin(a+j)*w;
                        d.box(p,j*1.417,0,1.021,1.137,1.233,i==0?CORAL:SILK);
                    }
                }
                d.pop();
            }
            case TONIC -> {
                bottle(d,x,y+1.083,z,0,MOSS,1);
                bottle(d,h.x,h.y+.762,h.z,s*(.277+1.929*r),ink,.727);
                if(r>.811)rod(d,JADE,.201,h.x-s*1.803,h.y-.149,h.z,x,y+3.397,z);
            }
            case QUILL -> note(d,h,b,s,a,ink,false,fine);
            case BLOOM -> {
                d.push(x,y,z);
                turn(d,8,OXIDE,-.487,0,-.487,1.493,1.386,2.01,1.386,0);
                rim(d,1.146,2.21,.576,.139,RUSSET,8);
                rod(d,MOSS,.392,0,1.39,0,.193*v,5.73,0);
                for(int k:SIDE)plume(d,0x55ae2f,MOSS,0,2.363,0,2.428*k,3.65,0,1.929,.3,fine);
                d.push(.193*v,5.669,0);
                for(int j=0;j<5;j++){
                    d.push(0,0,0).lean(j*PI*.4);
                    d.box(0,1,0,1.297,1.99,.892,ink);
                    d.pop();
                }
                d.box(0,0,-.511,1.15,1.233,.668,HONEY);
                d.pop();d.pop();
                bend(d,STEEL,.252,h.x,h.y,h.z,h.x-s*1.32,h.y-.643,h.z,x,y+3.337,z);
            }
            default -> throw new IllegalArgumentException(t.name());
        }
    }

    private static void weave(FairPaint d,Vector3f h,Vector3f b,int s,int ink,boolean net,boolean fine){
        for(int j=0;j<5;j++){
            double x=b.x+(h.x-b.x)*j*.25,y=b.y+(h.y-b.y)*j*.25;
            double z=b.z+(h.z-b.z)*j*.25;
            int thread=j==2?HONEY:j%2==0?ink:SILK;
            rod(d,thread,net?.226:.671,x,y+.311,z,x,y-4.437,z-.627);
            if(j==4)break;
            double u=x+(h.x-b.x)*.25,v=y+(h.y-b.y)*.25,k=z+(h.z-b.z)*.25;
            if(net){
                for(int a=0;a<3;a++){
                    double q=a*1.427;
                    rod(d,SILK,.171,x,y-q,z-q*.15,u,v-q-1.404,k-(q+1.404)*.15);
                    rod(d,SILK,.171,x,y-q-1.404,z-(q+1.404)*.15,u,v-q,k-q*.15);
                }
            }else{
                for(int a=0;a<4;a++){
                    double q=a*1.087;
                    beam(d,(j-a)%2==0?thread:ink,.429,1.172,x,y-q,z-q*.15,u,v-q,k-q*.15);
                }
            }
            if(fine)tassel(d,net?COPPER:GOLD,x,y-4.339,z-.643,1.519,.091*s);
        }
    }
    private static void market(FairPaint d,Trade t,Vector3f h,Vector3f b,Vector3f m,int s,
                               double a,double w,int ink,boolean fine){
        double x=b.x+s*2.462,y=b.y+.368,z=b.z-.102,v=w*sin(a),r=.5*w*(1-cos(a));
        switch(t){
            case SILK -> {
                d.push(x,y+.474,z).tip(PI*.5).yaw(v*1.261);
                turn(d,10,ink,-1.719,0,-1.719,1.668,1.729,1.668,1.729,0);
                for(int j:SIDE)rim(d,j*1.771,2.046,.484,.177,COPPER,10);
                for(int i=0;i<=4;i++)rim(d,-1.361+.682*i,1.738,.241,.079,SILK,10);
                d.pop();
                bend(d,SILK,.211,x,y+2.197,z,m.x,m.y-.817*(1-r),m.z-1.208,h.x,h.y,h.z,h.x+1.069*s,h.y-2.57,h.z);
            }
            case NOODLES -> {
                z-=2.147;
                x+=.68*s;
                d.push(x,y,z).scale(1.168,1.113,1.168);
                turn(d,12,SILK,-.332,0,-.332,1.742,1.744,3.338,1.744,0);
                turn(d,12,FIRE,1.743,3.111,1.763,0);
                rim(d,1.594,3.422,.411,.186,ink,12);
                d.pop();
                for(int k:SIDE){
                    rod(d,OXIDE,.364,h.x+s*1.863,h.y+k*.658,h.z+.873,x+.381*k,h.y-.366,z-.581);
                    bend(d,CANDLE,.343,x+.381*k,h.y-.366,z-.581,x+k*(.771+.373*v),m.y+1.192,z-.818,x+k,y+2.113,z);
                    bend(d,HONEY,.246,x+.136*k,h.y-.366,z-.582,x+k*.47,m.y+.989,z-.164,x+k*.58,y+2.117,z);
                    double u=(a*.062+(k+1)*.25)%1;
                    d.box(x+1.78*k+v*.571,y+2.55+3.76*u,z+.216,.299,.682,.298,SILK);
                }
                for(int j=0;j<4;j++)d.box(x+sin(j*1.877)*1.684,y+2.113,z+cos(j*1.877)*1.622,.849,.291,1.096,MOSS);
            }
            case CITRON,SWEETS -> {
                boolean fruit=t==Trade.CITRON;
                plate(d,b,s,3.09);
                if(fruit){
                    for(int j=-1;j<=1;j++){
                        double u=x+j*1.408,en=y+(j==0?2.679:1.196);
                        oval(d,j==0?HONEY:FIRE,u,en,z,1.213,1.167,1.276,8);
                        plume(d,MOSS,PEACOCK,u,en+1.032,z,u+j+1.327,en+1.704,z-.161,.971,.354,false);
                    }
                    oval(d,GOLD,h.x,h.y+.686,h.z,1.356,1.284,1.329,8);
                }else{
                    d.push(x,y+.601,z);
                    turn(d,10,OXIDE,-.075,0,-.075,2.041,1.956,2.041);
                    turn(d,10,SNOWCAP,1.954,2.236,2.366,2.236,2.366,0);
                    rim(d,.919,2.138,.368,.117,CORAL,10);
                    oval(d,CORAL,.247,2.762,-.279,.669,.641,.673,8);
                    d.pop();
                    d.push(h.x,h.y,h.z).lean(-s*.617);
                    turn(d,7,SILK,-2.871,.069,1.457,1.659,2.216,.271,2.216,0);
                    rim(d,1.711,1.286,.36,.082,ink,7);
                    d.pop();
                }
            }
            case TIGER -> {
                d.push(x+.481*s,y+1.587,z).lean(.084*v);
                d.box(0,0,0,6.28,4.893,.833,FIRE);
                for(int k:SIDE){
                    d.push(2.39*k,2.346,0).lean(-.497*k);
                    d.box(0,0,0,1.73,2.104,.89,OXIDE);
                    d.pop();
                    d.push(1.583*k,.458,-.61).lean(.347*k);
                    d.box(0,0,0,2.162,.849,.477,SILK);
                    d.box(0,0,-.29,.775,1.041,.317,DARK);
                    d.pop();
                    for(int i=0;i<2;i++)d.box(k*2.491,-.671-i*.866,-.583,1.333,.443,.431,DARK);
                }
                d.box(0,-1.197,-.824,2.629,1.864,.921,SILK);
                d.box(0,-.706,-1.341,1.008,.811,.446,DARK);
                d.pop();
                rod(d,RUSSET,.357,h.x,h.y,h.z,x,y+1.163,z+.36);
            }
            case CARPET -> weave(d,h,b,s,ink,false,fine);
            case FAN -> {
                d.push(b.x+s*1.47,y-.327,z).lean(-.408*s);
                for(int j=-4;j<=4;j++){
                    d.push(0,0,0).lean(j*(.126+.108*r));
                    d.box(0,3.91,0,1.131+1.082*r,3.856,.367,j%2==0?ink:brighten(ink,91));
                    d.box(0,3.112,-.176,.186,6.147,.249,HONEY);
                    d.box(0,5.532,0,1.441,.499,.613,GOLD);
                    d.pop();
                }
                d.pop();
                rod(d,OXIDE,.339,h.x,h.y,h.z,x+.526*v,y+3.977,z+.223);
            }
            case HARP -> {
                double edge=x+3.247*s;
                bend(d,BRASS,.887,b.x,y,z,b.x,y+6.624,z,edge,y+5.437,z,edge,y+1.937,z,b.x,y,z);
                for(int j=1;j<6;j++){
                    double u=b.x+.909*j*s;
                    bend(d,SILK,.129,u,y+.292*j,z,u+.179*sin(a*5+j)*w,y+3.67,z,u,y+6.624-.179*j,z);
                }
            }
            default -> throw new IllegalArgumentException(t.name());
        }
    }

    private static void harbour(FairPaint d,Trade t,Vector3f h,Vector3f b,Vector3f m,int s,
                                double a,double w,int ink,boolean fine){
        double x=b.x+s*2.316,y=b.y+.446,z=b.z-.117,v=w*sin(a),r=.5*w*(1-cos(a));
        switch(t){
            case KEEL -> hammer(d,h,b,s,a,w,OXIDE,false);
            case HELM_WHEEL -> wheel(d,m.x,m.y,m.z-.66,ink,1.266*v,.965,8);
            case MILL -> {
                d.push(x,y+1.446,z).lean(v*2.017);
                for(int i=0;i<4;i++){
                    d.push(0,0,0).lean(i*PI*.5);
                    d.box(.534,2.554,0,1.101,3.477,.478,SILK);
                    d.box(0,2.244,0,.367,4.477,.588,ink);
                    d.box(.534,4.171,-.064,1.322,.548,.588,ink);
                    d.pop();
                }
                d.box(0,0,0,1.572,1.572,1.572,HONEY);
                d.pop();
            }
            case WAVE -> {
                d.push(x,y+.471,z-1.185).lean(.211*v).scale(1.256);
                oval(d,0xffbacb,0,0,0,2.736,.728,2.611,10);
                d.push(0,0,2.069).tip(.741+.843*r);
                oval(d,0xca71a6,0,0,-2.104,2.736,.674,2.64,10);
                d.pop();d.pop();
                double u=h.x-.379*s,q=h.y+1.638;
                oval(d,0xb4faff,u,q,h.z-1.184,1.475,1.529,1.476,10);
                if(fine)glint(d,u-.331,q+.613,h.z-2.533,1.174,SNOWCAP);
            }
            case WHALE -> {
                d.push(m.x,m.y+.813,m.z).lean(v*.319);
                oval(d,0x475483,0,0,0,3.641,2.52,2.176,10);
                oval(d,SILK,.426,-1.194,0,3.097,1.537,2.051,9);
                d.box(1.86,.348,-1.882,.603,.743,.568,STEEL);
                for(int k:SIDE){
                    plume(d,0x475483,INDIGO,-3.034,0,0,-5.841,1.242+v,1.172*k,2.19,.557,false);
                    plume(d,0x647c9b,INDIGO,.041,0,1.965*k,-1.796,-1.651,2.326*k,1.797,.346,false);
                }
                d.pop();
            }
            case LOBSTER -> {
                d.push(x,y+1.126,z).lean(.342*v);
                oval(d,CORAL,0,0,0,2.16,1.397,1.447,8);
                for(int k:SIDE){
                    d.box(k*.834,.972,-1.069,.762,.774,.566,STEEL);
                    for(int j=0;j<3;j++)
                        bend(d,VERMILION,.362,1.256*k,-.374,0,k*(2.633+.483*j),-.507,-.469*j,k*(2.447+.692*j),-1.668,-.579*j);
                    d.push(2.57*k,.669,0).lean(k*(.385*v-.389));
                    d.box(0,.66,0,1.332,1.675,1.143,VERMILION);
                    for(int i:SIDE)d.box(i*.617,1.776,0,.519,1.069,1.017,CORAL);
                    d.pop();
                }
                d.pop();
                bend(d,DARK,.169,h.x,h.y,h.z,m.x,m.y-.747,m.z,x,y+1.336,z);
            }
            case LIGHT -> {
                glass(d,h,s,r,DARK,true);
                lamp(d,b.x,b.y,b.z,ink,.658,.144*v);
            }
            case NET -> weave(d,h,b,s,ink,true,fine);
            default -> throw new IllegalArgumentException(t.name());
        }
    }
}
