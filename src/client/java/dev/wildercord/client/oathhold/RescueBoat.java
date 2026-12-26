package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** A clinker hull in two slings. The ropes run all the way up to
 * the two blocks in the beam even as the hull rocks on its tackles. */
final class RescueBoat {
    private RescueBoat(){}
    private static final int SCARLET=0xe1351d,LACQUER=0x831822,RED=0xbc2217,BLUE=0x19518d,
        WHITE=0xfff4d6,HEMP=0xe6a657,TAR=0x241529,OAK=0x964017;
    private static final int[] SIDES={-1,1};
    private static final int[] PLANKS={LACQUER,RED,SCARLET,SCARLET,WHITE,BLUE,WHITE,RED,SCARLET,OAK};

    static void bell(FairPaint d,double t){
        d.push(-19,28.2,1).lean(.031*sin(PI*t/98));
        d.box(0,-.333,0,3.03,.55,.523,DARK);
        for(int s:SIDES){
            d.box(s*.927,-.382,0,.153,.623,.568,GOLD);
            d.box(s*.31,-.69,0,.255,.832,.29,COPPER);
        }
        turn(d,32,DARK,-4.422,1.673,-4.265,1.47,-3.592,1.102,-1.809,.926,-1.28,.12);
        turn(d,32,0xd98822,-4.422,1.671,-4.411,1.84,-4.26,1.923,-4.177,1.857,
            -3.744,1.532,-3.2,1.288,-1.591,1.125,-1.246,.992,-1.123,.82,-.908,.376,-.908,0);
        rim(d,-4.231,1.941,.177,.085,GOLD,32);
        rim(d,-3.692,1.536,.18,.048,GOLD,32);
        rim(d,-3.442,1.415,.076,.04,OXIDE,32);
        rim(d,-1.755,1.19,.122,.06,GOLD,32);
        rim(d,-1.509,1.162,.079,.05,OXIDE,32);
        for(int i=0;i<12;i++){
            d.push(0,0,0).yaw(i*PI/6);
            d.line(-.28,-1.91,1.147,0,-2.187,1.213,.055,GOLD);
            d.line(0,-2.187,1.213,.28,-1.91,1.147,.055,GOLD);
            d.box(0,-3.157,1.307,.151,.214,.074,GOLD);
            d.pop();
        }
        d.push(0,-1.368,0).lean(.088*sin(t*.086+.56));
        turn(d,16,STEEL,-3.137,.105,-.12,.079);
        turn(d,16,COPPER,-3.53,0,-3.457,.213,-3.23,.28,-3.079,.26,-2.955,.176,-2.92,.012);
        d.pop();
        d.pop();
    }

    private static double beam(double x){
        double u=abs(x)/5.773;
        return 1.717*max(.019,1-.38*u*u-.614*pow(u,4));
    }
    private static double lift(double x){
        double u=abs(x)/5.773;
        return .123*u*u+.684*pow(u,4)+(x<0?.223:0)*pow(u,6);
    }
    private static double spread(double x,double layer){
        return beam(x)*(.096+.926*sqrt(layer)*(.674+.328*layer));
    }
    private static Vector3f edge(FairPaint d,double x,double layer,int s,double outer){
        return d.pos(x,lift(x)+1.731*layer,s*(spread(x,layer)+outer));
    }

    static void launch(FairPaint d,double t,boolean close,double raised){
        double swing=sin(t*PI/89),roll=sin(t*PI/51+.31);
        for(int s:SIDES){
            d.push(-16+s*5,11.971,3);
            d.box(0,-.211,0,.221,.584,.221,STEEL);
            d.box(0,-.479,0,.587,.433,.34,OXIDE);
            d.push(0,-.477,0).tip(PI/2);
            turn(d,12,GOLD,-.279,0,-.272,.18,.262,.18,.279,0);
            d.pop();
            d.pop();
        }
        var port=d.pos(-21,11.454,3);
        var starboard=d.pos(-11,11.454,3);
        d.push(-16+.064*swing,4.223+.035*roll+raised*2.348,3.304+.166*swing).tip(.039*roll).lean(.017*swing);
        d.box(0,.022,0,7.741,.164,.258,TAR);
        for(int s:SIDES)for(int j=0;j<10;j++){
            double level=j*.1,tall=level+.1;
            int color=PLANKS[j];
            for(int i=0;i<24;i++){
                double x=(i-12)*.481,next=x+.481;
                var a=edge(d,x,level,s,.054);
                var b=edge(d,next,level,s,.054);
                var c=edge(d,next,tall,s,0);
                var q=edge(d,x,tall,s,0);
                if(s>0)d.panel(a,b,c,q,color);
                else d.panel(q,c,b,a,color);
                if(close){
                    d.thread(a,b,.026,tone(color,156));
                    var r=edge(d,x,level,s,-.011);
                    var g=edge(d,next,level,s,-.011);
                    d.panel(a,r,g,b,DARK);
                    d.panel(b,g,r,a,DARK);
                    if(s>0)d.panel(q,c,g,r,0xa75221);
                    else d.panel(r,g,c,q,0xb35a26);
                    if(i%2==0)d.thread(a,q,.012,GOLD);
                }
                if(j==9){
                    d.thread(c,q,.116,OAK);
                    d.thread(edge(d,x,1,s,.073),edge(d,next,1,s,.073),.044,GOLD);
                }
            }
        }
        for(int s:SIDES){
            d.push(s*5.68,1.516,0).lean(-.131*s);
            d.box(0,0,0,.215,2.472,.372,OAK);
            d.box(0,1.19,0,.287,.22,.426,GOLD);
            d.pop();
            d.line(0,.02,0,s*3.75,.125,0,.128,TAR);
            d.line(3.75*s,.125,0,5.68*s,.885,0,.12,TAR);
        }
        for(int i=-4;i<=4;i++){
            double x=i*1.19;
            if((i&1)==0){
                d.box(x,1.26+lift(x),0,.59,.141,beam(x)*1.7,RUSSET);
                d.box(x,1.332+lift(x),0,.453,.009,beam(x)*1.647,COPPER);
            }
            for(int s:SIDES){
                if(close)for(int j=0;j<5;j++)d.thread(edge(d,x,j*.2,s,-.063),
                    edge(d,x,(j+1)*.2,s,-.063),.078,OXIDE);
                if(i%2==1){
                    double z=s*beam(x);
                    d.box(x,1.791+lift(x),z,.206,.242,.141,TAR);
                    d.box(x,1.912+lift(x),z,.407,.07,.152,GOLD);
                }
            }
        }
        for(int k:SIDES){
            double x=k*3.694;
            var pulley=k<0?port:starboard;
            var knot=d.pos(x,3.783,.01);
            for(int s:SIDES){
                d.thread(knot,pulley,.081,HEMP);
                d.thread(d.pos(x+s*.094,3.787,.01),pulley,.035,CANDLE);
                d.thread(knot,edge(d,x,1,s,.113),.079,HEMP);
                for(int j=0;j<8;j++)d.thread(edge(d,x,j/8.,s,.113),
                    edge(d,x,(j+1)/8.,s,.113),.084,HEMP);
            }
            d.box(x,3.79,0,.351,.49,.274,DARK);
            d.box(x,3.79,0,.228,.24,.306,GOLD);
            d.box(x,lift(x),0,.127,.221,.635,HEMP);
        }
        if(close){
            if(raised>.025)ChalkWings.keel(d);
            for(int s:SIDES){
                d.push(0,1.492,s*.564).yaw(.072*s).lean(.09*s);
                d.box(0,0,0,8.539,.079,.108,HEMP);
                d.box(3.665*s,0,0,1.58,.133,.437,OAK);
                d.box(4.17*s,0,0,.148,.142,.444,WHITE);
                d.box(3.93*s,0,0,.241,.142,.444,SCARLET);
                d.pop();
            }
        }
        d.pop();
    }

    private static void ring(FairPaint d){
        for(int i=0;i<32;i++){
            double a=(i+.5)*PI/16;
            d.push(.653*sin(a),.653*cos(a),0).lean(-a);
            d.box(0,0,0,.148,.26,.247,(i+2)%8<4?SCARLET:WHITE);
            d.box(0,0,.115,.142,.224,.087,(i+2)%8<4?0xf34922:0xfff6e9);
            d.pop();
            d.line(.88*sin(a),.88*cos(a),0,.88*sin(a+PI/16),.88*cos(a+PI/16),0,.027,HEMP);
        }
        for(int s:SIDES){
            d.line(.67*s,0,0,.891*s,0,0,.049,HEMP);
            d.line(0,.67*s,0,0,.891*s,0,.049,HEMP);
        }
    }
    static void stores(FairPaint d,double t,boolean handle,double raised){
        for(int s:SIDES){
            d.push(-16+s*8,4.637,7.741).tip(.062);
            ring(d);
            d.pop();
        }
        for(int j=-2;j<=2;j++){
            d.push(-16+j*1.063,2.316,-5.17+abs(j)*.12).lean(.079*j);
            d.box(0,1.951,0,.123,4.69,.124,HEMP);
            d.box(0,4.219,0,.35,.19,.145,OAK);
            d.box(0,4.958,0,.474,1.429,.188,RED);
            d.box(0,5.287,0,.488,.201,.194,WHITE);
            d.box(0,5.541,0,.48,.197,.191,j%2==0?BLUE:GOLD);
            d.pop();
        }
        d.box(-16,4.977,-5.25,6.814,.18,.227,DARK);
        d.push(-21,1.146,4);
        for(int j=0;j<4;j++)rim(d,.188*j,.854-j*.051,.186,.054,HEMP,24);
        d.pop();
        if(handle){
            d.push(-8,2.527,7.578).tip(PI/2).yaw(raised*PI*4.25);
            turn(d,20,DARK,-.21,.28,.146,.28,.206,.202);
            for(int i=0;i<8;i++){
                d.push(0,.213,0).yaw(i*PI/4);
                d.box(0,0,.58,.082,.128,1.147,OXIDE);
                d.box(0,0,1.113,.139,.136,.17,GOLD);
                d.pop();
            }
            rim(d,.213,.932,.183,.061,COPPER,24);
            turn(d,16,GOLD,.169,.229,.32,.23,.361,.2,.38,.01);
            d.pop();
        }
    }
}
