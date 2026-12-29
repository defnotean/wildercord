package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;
import static dev.wildercord.client.oathhold.ShopBench.*;

import dev.wildercord.world.sites.oathhold.BenchHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The four benches and both messengers work to the same town clock.
 * The small locked case has handles on both edges. The worker turns
 * it over to inspect a sample, then passes it back to the runner. */
final class BenchHands {
    private BenchHands(){}
    private static final int LEATHER=0x59302c, STAIN=0x612137, CLOTH=0xffe4b8,
        IVORY=0xffe6b3, HONEY=0xffcb48, GLASS=0x09bdb4;
    private static final int[] COTTON={0x2441aa,0xb10d3c,0x773132,0x24416d,
        0x652626,0x923b31,0x3c4d6b,0x9f1224,0x522280,0x1a7973,0x32409c,0x612267,
        0x195473,0x087479,0x215076,0x115561,0xc63857,0x481b2e,0x462176,0x156472};

    /** The last part of the fall is deliberately short. Three distinct
     * blows, then a pause for the striker to turn the work. */
    static double lift(double u){
        if(u<0)return .11;
        if(u<5)return .223+.777*step(u,0,5);
        if(u<8)return 1-.035*step(u,5,8);
        if(u<11)return .965*(1-pow((u-8)/3,2));
        return .271*step(u,11.21,14)-.048*step(u,14,18);
    }
    private static double movement(BenchHand f,double t){
        double u=f.phase(t);
        return switch(f.job()){
            case DRESS -> .5+.5*sin(u*.374);
            case GEMS -> span(u%57,9,21,36,53);
            case BOOTS -> .5+.5*cos(.413*u);
            case HATS -> span(u%97,5,21,73,94);
            case SMITH -> lift(GuildLane.blow(u));
            case EDGE -> .5+.5*cos(u*.25);
            case SUIT -> span(u%83,5,34,44,76);
            case SHIELD -> .5+.5*sin(u*.271);
            case PAGES -> span(u%91,49,62,71,83);
            case BOTTLES -> span(u%73,16,35,47,64);
            case ORBIT -> span(u%102,21,39,61,94);
            case SCROLLS -> span(u%51,14,31,38,41);
            case BOAT -> .5+.5*cos(u*.209);
            case NETS -> .5+.5*cos(u*.133);
            case MAP -> span(u%83,6,18,56,77);
            case HELM -> .5+.5*sin(u*.168);
            default -> .5+.5*cos(u*.357);
        };
    }
    static double bow(BenchHand f,double t,double duty,int both){
        double offer=both==1?f.receive(t):0;
        double dutyBow;
        double v=movement(f,t);
        if(f.runner())dutyBow=.059+.024*v;
        else dutyBow=switch(f.job()){
            case SMITH -> .174-.245*v;
            case EDGE,HELM,NETS -> .081+.094*v;
            case PAGES,DRESS -> .183-.051*v;
            case ORBIT,HATS -> .081-.16*v;
            case GEMS,BOTTLES -> .136-.151*v;
            default -> .106+.065*v;
        };
        double visit=span(f.visit(t),222,253,317,349);
        return duty*(dutyBow*(1-visit)+.07*visit+.166*offer-(f.runner()?.142:.099)*f.check(t));
    }
    static Quaternionf spine(LampHands h,BenchHand f){
        double q=f.phase(h.t()),v=movement(f,h.t());
        double turn=switch(f.job()){
            case SMITH -> -.163*v;
            case EDGE -> .146-.315*v;
            case HELM -> .238-.539*v;
            case NETS -> -.344+.309*v;
            case SUIT,DRESS -> -.156+.112*v;
            case PAGES,MAP -> -.062-.127*v;
            default -> .086*cos(q*.063+f.seat());
        };
        double w=h.work()*(1-span(f.visit(h.t()),232,266,306,341));
        double roll=sin(q*.115+f.seat())*.058;
        return new Quaternionf().rotationYXZ((float)(w*turn),(float)(-.032-.868*h.bow()),(float)(roll*w));
    }
    static double gaze(LampHands h,BenchHand f){
        double t=h.t(),v=movement(f,t);
        double face=span(f.visit(t),227,257,309,348);
        double look=switch(f.job()){
            case SMITH->-.212+.162*v;
            case GEMS,BOTTLES,HATS,ORBIT->-.173+.358*v;
            case MAP,SHIELD->-.314+.177*v;
            case PINS,RIVETS,QUILL,TIDE->.065+.054*h.breath();
            default -> -.234+.068*h.breath();
        };
        return look*(1-face)+face*(.087+.054*sin(t*.26)-.134*f.check(t));
    }

    static Vector3f hand(LampHands h,BenchHand f,int s){
        double t=h.t(),q=f.phase(t),v=movement(f,t),w=h.breath(),u=h.size();
        double x=s*4.169,y=17.36+h.lift()+.24*w,z=-6.33;
        boolean a=s<0;
        switch(f.job()){
            case DRESS->{x=a?-4.8+2.403*v:3.714;y+=a?3.12*v:1.3;z-=a?1.439:1.482*v;}
            case GEMS->{x=s*(4.027-.767*v);y+=a?2.13+3.73*v:1.34+5.02*v;z-=1.264-1.171*v;}
            case BOOTS->{x=a?-4.131:3.511+1.731*v;y+=a?1.024:1.113+3.919*v;z-=a?1.496:1.162;}
            case HATS->{x=s*(3.441+1.077*v);y+=1.51+4.231*v;z-=1.452-.979*v;}
            case SMITH->{
                if(a){
                    x=-4.637-.984*v;y=22.979/u+3.929*v;z=-7.888/u+5.146*v;
                }else{x=5.384;y=20.15/u+.238*w;z=-7.44/u;}
            }
            case EDGE->{x=a?-4.974:3.897-2.971*v;y+=a?1.517:1.288+3.178*v;z-=a?1.34:.763;}
            case SUIT->{x=a?-4.73:-.91+6.67*v;y+=2.092+(a?1.677*v:2.59*v);z-=1.5;}
            case SHIELD->{x=a?-3.845:2.897+1.239*cos(q*.213);y+=a?1.674:2.472+3.733*v;z-=1.023;}
            case PAGES->{x=a?-4.625:2.644-1.468*v;y+=a?1.016+3.716*v:1.274+1.972*v;z-=1.327;}
            case BOTTLES->{x=a?-2.776:4.229-v*1.742;y+=a?1.367:1.506+4.979*v;z-=.857+.785*v;}
            case ORBIT->{x=s*(3.013+.463*v);y+=1.017+5.474*v+(a?1:0);z-=1.153+.222*v;}
            case SCROLLS->{x=a?-3.896:2.348;y+=a?.981:1.261+4.298*v;z-=a?1.577:.741+v;}
            case BOAT->{x=a?-5.221+2.058*v:4.168-2.737*v;y+=a?1.328:2.681+2.09*v;z-=1.16+.672*v;}
            case NETS->{x=s*(2.972+3.382*v);y+=a?1.302+3.401*v:3.846-2.712*v;z-=1.551;}
            case MAP->{x=a?-4.683:-.627+5.672*v;y+=a?1.8:1.051+2.096*v;z-=1.217;}
            case HELM->{x=a?-5.346+1.5*v:4.736-2.087*v;y+=a?4.238-2.47*v:1.524+2.466*v;z-=1.297;}
            default->{x=s*3.604;y+=1.297+.234*v;z-=.707;}
        }
        double wait=span(f.visit(t),229,258,311,341);
        double offer=h.settlement()==1?f.receive(t):0;
        double open=offer*f.check(t);
        double reach=offer*(1-open);
        if(!f.runner()){
            x+=wait*(4.417*s-x);y+=wait*(16.417-y);z+=wait*(-5.71-z);
        }
        x+=reach*(s*3.58/u-x);
        y+=reach*(18.92/u-y);
        z+=reach*(-8.33/u-z);
        if(open>0){
            x+=open*(s*(f.runner()?4.74:3.449)/u-x);
            y+=open*((f.runner()?15.017:20.349)/u-y);
            z+=open*((f.runner()?-4.716:-8.311)/u-z);
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }

    static void draw(FairPaint d,LampHands h,BenchHand f,Vector3f a,Vector3f b,int k){
        int c=COTTON[f.job().ordinal()];
        int trim=stripe(f.lane(),f.seat());
        double t=h.t(),q=f.phase(t),v=movement(f,t);
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        apron(d,f,c,trim,k);
        d.pop();
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        cap(d,f,c,trim,k,t);
        d.pop();
        if(h.portrait())return;
        var mid=a.lerp(b,.5F,new Vector3f());
        if(f.holding(t,h.settlement()==1)){
            double pass=h.settlement()==1?f.receive(t):0;
            double tilt=pass*f.check(t);
            d.push(mid.x,mid.y-.969/h.size(),mid.z-2.438*pass*(1-tilt)/h.size())
                .tip(-.149*tilt).scale(1/h.size());
            sample(d,f,tilt,k);
            d.pop();
        }
        if(f.runner() || h.work()==0)return;
        double show=1-span(q,226,254,313,347);
        if(show<=0)return;
        switch(f.job()){
            case DRESS->{
                d.push(a.x,a.y,a.z).lean(.213*v).scale(show);
                for(int j:PAIR){
                    d.push(0,.733,-.142).lean(j*(.109+.259*v));
                    d.box(0,1.357,0,.391,3.671,.348,SILVER);
                    d.push(0,-1.186,0);halo(d,.806,.251,8);d.pop();d.pop();
                }
                d.pop();
                if(k>0)d.line(a.x,a.y+.496,a.z,mid.x,mid.y,mid.z,.092,IVORY);
                d.push(b.x,b.y,b.z).scale(show);
                d.box(0,.078,0,1.893,3.083,1.323,trim);
                d.box(0,.492,0,1.971,.33,1.454,GOLD);
                d.pop();
            }
            case GEMS->{
                d.push(b.x,b.y,b.z).scale(show).lean(-.314);
                rod(d,LEATHER,.483,0,-1.73,0,0,2.299,0);
                d.push(0,3.377,0);halo(d,1.676,.269,9);
                if(k>0)glint(d,.876,.476,.147,.481,LEMON);
                d.pop();d.pop();
                d.push(a.x,a.y+1.23,a.z).yaw(PI).scale(show);
                jewel(d,0,0,0,.658,.861,BLUE,ROYAL);d.pop();
            }
            case BOOTS->{
                d.push(b.x,b.y,b.z).scale(show).tip(.719-1.021*v);
                d.box(0,.612,0,.593,5.892,.608,TRIM);
                d.box(0,3.89,0,2.388,1.271,1.456,IRON);
                d.pop();
                d.push(a.x,a.y,a.z).scale(show);
                d.box(0,.57,0,1.241,1.996,1.762,WOOD);
                d.box(.69,.165,0,1.132,1.148,1.654,TRIM);d.pop();
            }
            case HATS->{
                d.push(mid.x,mid.y-.693,mid.z).scale(show).lean(.113*v);
                turn(d,8,trim,-.357,0,-.327,4.344,0,4.132,.07,2.643,2.51,2.33,2.81,0);
                rim(d,.51,2.816,.567,.068,GOLD,8);
                plume(d,IVORY,GOLD,1.421,.16,-2.587,4.747,5.528,-1.274,1.791,.584,k>1);
                d.pop();
            }
            case SMITH->hammer(d,h,a,b,q,v,show);
            case EDGE->{
                rod(d,WOOD,.966,a.x,a.y-1.277,a.z,a.x,a.y+1.482,a.z);
                rod(d,GOLD,.676,a.x-1.784,a.y+1.568,a.z,a.x+1.784,a.y+1.568,a.z);
                d.push(a.x,a.y+1.74,a.z).scale(show);
                stem(d,SILVER,.457,5,0,0,0,.533,6.13,1.91,-.124,.826,11.881,3.944,.1,0);
                d.pop();
                d.push(b.x,b.y+1,b.z).scale(show).lean(-.733);
                d.box(0,0,0,2.71,1.749,1.667,SLATE);d.pop();
            }
            case SUIT->{
                d.push(a.x+.79,a.y+.522,a.z).scale(show);
                turn(d,9,IRON,-1.771,1.792,1.924,2.615,2.83,1.246,2.93,0);
                rim(d,.987,2.533,.411,.106,GOLD,9);d.pop();
                d.push(b.x,b.y,b.z).scale(show);d.box(0,.24,0,2.553,1.158,1.837,SILK);d.pop();
            }
            case SHIELD->{
                d.push(a.x,a.y-.346,a.z).scale(show);
                turn(d,7,WOOD,-1.617,1.459,.596,1.293,.606,0);
                turn(d,7,trim,.651,1.091,.654,0);d.pop();
                d.push(b.x,b.y,b.z).scale(show).lean(.29).tip(.669-v);
                d.box(0,.341,0,.412,5.207,.427,HEM);
                d.box(0,3.137,0,1.146,1.532,.684,trim);d.pop();
            }
            case PAGES->{
                d.push(a.x+1.395,a.y,a.z).scale(show).tip(-.216);
                d.box(0,0,0,5.149,.456,4.415,IVORY);
                d.box(0,-.332,0,5.435,.348,4.554,c);d.pop();
                d.push(b.x,b.y,b.z).scale(show).lean(-.263+.077*sin(t*.861));
                plume(d,SNOWCAP,GOLD,0,-1.111,0,.946,5.948,-.322,1.941,.679,k>0);
                rod(d,GOLD,.243,0,-1.926,0,1.227,5.793,-.152);d.pop();
            }
            case BOTTLES->{
                d.push(a.x,a.y,a.z).scale(show);
                flask(d,0x2984f5);d.pop();
                d.push(b.x,b.y,b.z).scale(show).lean(1.891*v);
                flask(d,trim);d.pop();
                if(v>.966)d.line(b.x-2.491,b.y-1.08,b.z,a.x,a.y+2.799,a.z,.178,CALYPSO);
            }
            case ORBIT->{
                d.push(mid.x,mid.y,mid.z).scale(show*6.421).yaw(-.665+.217*v).tip(-1.19+.281*v);
                CollegeTable.scope(d,k);d.pop();
            }
            case SCROLLS->{
                d.push(a.x,a.y,a.z).scale(show).lean(-1.33);
                turn(d,7,IVORY,-2.173,.886,2.374,.846,2.374,.334);
                rim(d,1.077,.945,.493,.096,trim,7);
                d.pop();
                d.push(b.x,b.y,b.z).scale(show);
                turn(d,7,GOLD,-2.761,0,-2.757,1.362,-1.729,1.333,-1.121,.392,1.463,.617,1.676,0);
                d.pop();
            }
            case BOAT->{
                d.push(a.x+1.396,a.y,a.z).scale(show).lean(.117);
                d.box(0,0,0,5.141,1.271,1.597,TRIM);
                d.box(0,1,0,6.906,.706,2.02,WOOD);
                rod(d,LEATHER,.361,0,.863,0,0,6.927,0);
                d.box(-1.297,4.196,0,2.481,2.718,.236,IVORY);
                d.pop();
                d.line(a.x+1.5,a.y+6.361,a.z,b.x,b.y,b.z,.128,HEM);
            }
            case NETS->{
                if(k>0)for(int i=0;i<=5;i++){
                    var p=a.lerp(b,.2F*i,new Vector3f());
                    double drop=show*(1+3.494*(1-v)*sin(.626*i));
                    d.line(p.x,p.y,p.z,p.x,p.y-drop,p.z,.149,HEM);
                    d.box(p.x,p.y-drop,p.z,.939,1.046,1.071,GLASS);
                }
                rod(d,IVORY,.224,a.x,a.y,a.z,b.x,b.y,b.z);
            }
            case MAP->{
                d.push(a.x+1.296,a.y,a.z).scale(show).tip(-.162);
                d.box(0,0,0,5.781,.337,4.173,PAPER);
                d.box(.45,.269,-.496,2.369,.131,1.318,MOSS);
                d.pop();
                rod(d,COPPER,.229,b.x,b.y,b.z,a.x+3.167*v,a.y+.517,a.z);
            }
            case HELM->{
                d.push(mid.x,mid.y-.494,mid.z).scale(show).lean(.192-.412*v);
                for(int j=0;j<3;j++){
                    d.push(.095*j,0,-.58*j);halo(d,3.016,.484,9);d.pop();
                }
                d.pop();
            }
            default->{}
        }
    }
    private static void flask(FairPaint d,int c){
        turn(d,7,c,-1.366,.611,-.116,1.42,1.077,1.173,1.542,.503,2.892,.431);
        rim(d,2.799,.569,.441,.086,GOLD,7);
        d.box(.811,.257,-1.041,.391,.571,.361,IVORY);
    }

    static Vector3f hammerHead(LampHands h,double v){
        return new Vector3f((float)(-2.144-5.001*v),(float)(25.686+8.19*v),
            (float)(-12.168+9.91*v)).div(h.size());
    }
    private static void hammer(FairPaint d,LampHands h,Vector3f a,Vector3f b,double q,double v,double show){
        var head=hammerHead(h,v);
        var tip=a.lerp(head,-.42F,new Vector3f());
        rod(d,LEATHER,.857*show,tip.x,tip.y,tip.z,head.x,head.y,head.z);
        d.push(head.x,head.y,head.z).scale(show/h.size()).tip(.928*v);
        d.box(0,0,0,3.471,2.411,2.775,IRON);
        d.box(0,-1.247,0,3.721,.524,2.969,SILVER);
        d.box(0,.961,0,3.674,.466,2.873,SLATE);
        d.box(0,0,0,.796,2.633,2.937,HEM);
        d.pop();
        // Tongs move the hot end only between sets of three blows.
        for(int i:PAIR){
            double open=span(q%72,53,59,66,72);
            rod(d,SLATE,.359*show,b.x+.707*i,b.y,b.z,
                (4.84+.656*open-.58*i)/h.size(),24/h.size(),-12.7/h.size());
        }
    }
    // A deep, brass-bound case. Keep the coloured panels and clasp
    // below the handles so you can see them between four wrists.
    private static void sample(FairPaint d,BenchHand f,double tilt,int k){
        int ink=backing(f.lane().road());
        int enamel=switch(f.lane().road()){
            case 0->0xe41740; case 1->0x107bb8; case 2->0xa739cb; default->0x0eab89;
        };
        d.box(0,-.839,0,5.959,3.441,4.496,ink);
        d.box(0,-2.487,0,6.274,.621,4.806,GOLD);
        d.box(0,.607,0,6.336,.619,4.811,BRIGHT);
        d.box(0,.937,0,5.52,.141,3.847,0x511630);
        for(int s:PAIR){
            rod(d,BRIGHT,.661,3.579*s,.967,-2.664,3.579*s,.967,2.663);
            for(int end:PAIR){
                rod(d,GOLD,.477,3.58*s,.967,end*2.443,2.59*s,.663,end*1.791);
                d.box(2.845*s,-.948,2.115*end,.58,2.648,.538,GOLD);
            }
            d.box(0,-.81,2.21*s,5.351,1.923,.364,enamel);
            d.push(s*2.974,-.926,0).yaw(PI*.5*s);
            d.box(0,0,.052,3.969,2.247,.329,enamel);
            d.box(0,.03,.27,.417,2.513,.149,BRIGHT);
            if(k>0)jewel(d,0,-.184,.337,.928,.951,LEMON,GLASS);
            d.pop();
        }
        d.push(0,.99,2.191).tip(tilt*1.268);
        d.box(0,.227,-2.203,6.193,.715,4.426,ink);
        d.box(0,.602,-2.188,5.717,.19,3.917,enamel);
        if(k>0){
            d.box(0,.721,-2.173,.504,.183,4.178,GOLD);
            d.box(0,.718,-2.185,5.849,.172,.463,BRIGHT);
            d.box(0,-.469,-4.484,1.177,1.826,.27,GOLD);
        }
        d.pop();
        if(tilt>0){
            d.push(0,1.021+tilt*.45,0).scale(tilt);
            oval(d,BRIGHT,0,.14,0,1.711,1.369,1.637,7);
            if(k>0)rim(d,.12,1.733,.429,.243,LEMON,8);
            d.pop();
        }
    }
    private static void apron(FairPaint d,BenchHand f,int c,int trim,int k){
        int r=f.lane().road();
        d.box(0,.882,0,10.43,1.683,7.512,c);
        d.box(0,.372,0,10.576,.441,7.63,r==3?SILK:GOLD);
        if(f.runner()){
            // The folded note rides in a pocket on the back.
            for(int s:PAIR){
                beam(d,c,1.938,1.282,4.133,10.167,s*3.849,-4.163,.762,s*3.784);
                if(k>0)beam(d,GOLD,.246,.437,4.483,10.23,s*4.576,-3.827,.747,s*4.553);
            }
            d.box(-2.388,1.834,4.951,5.436,4.167,2.727,LEATHER);
            d.box(-2.376,4.151,4.44,4.112,1.333,.423,IVORY);
            d.box(-2.376,2.527,6.34,5.586,1.773,.561,c);
            buckle(d,-2.376,2.127,6.69,1.298,1.067);
        }else if(r==0 || r==1){
            d.box(0,4.306,-3.834,8.071,7.608,.389,c);
            d.box(0,-1.226,-3.623,8.27,3.17,.729,c);
            d.box(0,-2.352,-4.062,8.128,.399,.173,trim);
            d.box(0,3.328,-4.131,4.711,2.343,.493,trim);
            for(int s:PAIR){
                beam(d,LEATHER,1.336,.726,s*3.783,10.068,-3.531,s*2.538,7.091,-3.932);
                d.box(2.456*s,7.423,-4.27,.631,.634,.539,GOLD);
                if(k>0)d.box(1.096*s,4.781,-4.292,.537,2.113,.469,s==1?SILVER:HEM);
            }
        }else{
            d.box(0,8.93,0,11.398,2.193,8.205,c);
            d.box(0,8.012,0,11.49,.469,8.337,trim);
            for(int s:PAIR){
                d.box(5.39*s,9.141,.14,3.329,1.914,7.234,c);
                d.box(5.39*s,9.591,.14,3.723,.378,7.431,GOLD);
                beam(d,trim,1.518,.847,s*3.873,8.216,-3.997,s*1.664,1.042,-3.581);
            }
            d.push(0,7.923,-4.369).yaw(PI);
            jewel(d,0,0,0,.932,1.312,r==2?CALYPSO:BLUE,INK);d.pop();
        }
        if(k>0){
            d.box(-4.58,.657,-2.887,2.371,3.942,2.931,LEATHER);
            d.box(-4.58,1.603,-4.421,2.478,.997,.44,trim);
            d.box(-4.58,1.053,-4.731,.563,.713,.334,GOLD);
        }
    }
    private static void cap(FairPaint d,BenchHand f,int c,int trim,int k,double t){
        int r=f.lane().road();
        if(f.runner()){
            d.box(0,7.02,0,10.549,1.822,10.271,c);
            d.box(0,7.166,-.627,10.838,.471,11.524,trim);
            d.push(2.127,7.611,-5.136).yaw(PI);
            jewel(d,0,0,0,.892,.928,GOLD,COPPER);d.pop();
            if(k>0){
                d.push(3.382,7.721,.015).lean(.098*sin(t*.266));
                plume(d,r==1?CORAL:IVORY,GOLD,0,0,-2.469,3.421,4.414,.951,2.012,.181,true);
                d.pop();
            }
            return;
        }
        boolean hat=f.job()==BenchHand.Craft.HATS || f.job()==BenchHand.Craft.ORBIT || f.job()==BenchHand.Craft.MAP;
        if(hat){
            d.push(0,7.582,-.071).lean(.079*(f.seat()-1.5));
            turn(d,9,c,0,7.437,.47,7.116,.54,5.294,3.331,4.734,4.119,2.717,4.119,0);
            rim(d,.104,7.571,.468,.166,HEM,9);
            rim(d,1.624,5.399,.788,.196,trim,9);
            if(k>0)plume(d,IVORY,BRIGHT,-2.617,1.104,-4.497,-5.672,5.476,-1.057,1.761,-.367,true);
            d.pop();
        }else if(r==1 || f.job()==BenchHand.Craft.BOTTLES){
            d.box(0,6.916,0,10.195,1.487,10.143,LEATHER);
            for(int s:PAIR){
                d.push(s*2.026,7.277,-5.226).yaw(PI);
                d.push(0,0,0).tip(PI*.5);
                turn(d,7,SLATE,-.071,1.472,.226,1.524,.231,0);d.pop();
                halo(d,1.521,.359,8);
                d.box(.17,.44,.36,1.374,.331,.239,SILVER);
                d.pop();
            }
        }else if(r==3){
            d.box(0,7.422,0,10.344,1.679,10.277,c);
            d.box(0,6.779,0,10.567,.483,10.421,IVORY);
            d.box(4.393,6.992,4.314,2.632,2.061,2.8,trim);
            for(int s:PAIR)plume(d,c,HEM,4.253,7.215,4.321,5.129+1.118*s,2.08+s,
                6.311+.237*sin(.176*t),1.913,-.316,false);
        }else{
            d.box(0,7.217,0,10.159,.826,10.186,c);
            for(int s:PAIR){
                d.box(5.011*s,5.391,0,.857,3.733,1.748,c);
                if(k>0)d.box(5.271*s,3.983,-.206,.819,.859,.849,GOLD);
            }
            if(k>0)for(int i=0;i<4;i++){
                d.push(-3.819,7.011,-4.427).lean(i*.797);
                d.box(0,0,0,1.021,3.128,.993,trim);d.pop();
            }
            d.box(-3.814,7.034,-5.213,1.049,1.039,.676,GOLD);
        }
    }
}
