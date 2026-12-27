package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Team silks, laurel embroidery, the judges' table and the corners
 * of the practice floor. Red lines the arena side of the Sun Gate.
 * Blue changes places with it at the Moon Gate. */
final class TwoColours {
    private TwoColours(){}
    static final int RED=0xc11f36,BLUE=0x243fa2,SILK=0xffecc4,PINE=0x413042;
    private static final int[] BOTH={-1,1};

    static void laurel(FairPaint d,double x,double y,double z,double size){
        d.push(x,y,z).scale(size);
        for(int s:BOTH){
            for(int i=0;i<7;i++){
                double a=.363+i*.318;
                double h=.556*sin(a),v=-.601*cos(a);
                d.push(h*s,v,0).lean(a*s);
                d.box(0,0,0,.242,.042,.057,GOLD);
                for(int p:BOTH){
                    d.push(.026*s,p*.091,.027).lean(p*s*.652);
                    d.box(0,0,0,.214,.079,.048,p>0?CANDLE:GOLD);
                    d.box(.098*s,0,.006,.127,.038,.047,CANDLE);
                    d.pop();
                }
                d.pop();
            }
            d.push(.141*s,-.636,0).lean(-s*.838);
            d.box(0,0,0,.604,.078,.053,GOLD);
            d.pop();
        }
        d.pop();
    }
    private static int dye(int side,boolean red){return (side<0)==red?RED:BLUE;}

    static void street(FairPaint d,GamesRoad town,double t,double u,double v,boolean dark){
        // The long carpet is stitched with two interlocking lines.
        // Work just above the stone, with a little extra depth in
        // the near field so the seam is legible at riding height.
        if(abs(u)<36)for(int j=town.first()+2;j<town.last();j+=4){
            if(abs(v-j)>52)continue;
            for(int s:BOTH){
                d.box(s*2.354,1.014,j,.091,.017,4.019,GOLD);
                d.box(s*2.206,1.012,j,.052,.014,4.019,COPPER);
                for(int a:BOTH){
                    d.push(.486*s,1.016,j+a*1.001).yaw(-.45*s*a);
                    d.box(0,0,0,.116,.024,2.33,GOLD);
                    d.box(.176*s,.004,0,.054,.015,2.281,0xdd8a2c);
                    d.pop();
                }
            }
            d.push(0,1.024,j).yaw(PI/4);
            d.box(0,0,0,.562,.025,.562,COPPER);
            d.box(0,.015,0,.31,.029,.31,CANDLE);
            d.pop();
        }
        for(int x:STANDARDS){
            int loc=town.v(x);
            double dist=abs(v-loc);
            if(dist>74)continue;
            boolean tall=x!=-589 && x!=-578;
            for(int s:BOTH){
                int cloth=dye(s,town.day());
                if(dist<42){
                    d.push(5*s,7.5,loc);
                    d.box(0,-.41,0,1.15,.162,1.15,OXIDE);
                    d.box(0,.461,0,1.14,.141,1.14,GOLD);
                    for(int i:BOTH)for(int j:BOTH){
                        d.box(i*.477,0,j*.477,.113,1.13,.113,COPPER);
                        d.box(i*.492,-.51,j*.492,.158,.243,.158,GOLD);
                    }
                    d.box(0,-1.258,0,1.147,.184,1.147,cloth);
                    d.pop();
                }
                if(!tall)continue;
                d.push(3.506*s,14.247,loc);
                d.box(.145*s,0,0,3.527,.129,.135,OXIDE);
                d.box(.139*s,.07,0,3.544,.066,.141,GOLD);
                d.box(-1.608*s,.028,0,.167,.283,.262,CANDLE);
                double sway=.177*sin(t*.062+loc*.33);
                d.tip(sway*.793).lean(-.036+sway*.169);
                banner(d,cloth,t+.79*loc+s,dist<42);
                d.pop();
                if(dist<55){
                    d.push(s*5,14.78,loc);
                    for(int i=-1;i<=1;i++){
                        d.box(1.959*s,1.625-.77*i,0,2.302-.434*i,.764,.118,cloth);
                        d.box((.73+.339*i)*s,1.66-.77*i,0,.17,.793,.151,GOLD);
                    }
                    d.box(.483*s,2.378,0,1.153,.079,.106,GOLD);
                    d.box(0,1.112,0,.146,2.976,.146,COPPER);
                    d.box(0,2.558,0,.295,.352,.295,CANDLE);
                    d.pop();
                }
            }
            if(tall){
                fringe(d,loc,14.673,0,t,dark);
                if(x==-559 || x==-607){
                    double mid=(loc+town.v(x== -559?-546:-620))*.5;
                    fringe(d,mid,14.694,mid-loc,t+71,dark);
                }
            }
        }
        for(int s:BOTH){
            int at=35*town.side;
            if(abs(v-at)>39)continue;
            d.push(8*s,0,at).yaw(-s*PI*.5);
            for(int i:BOTH){
                d.box(2.128*i,3.918,-.943,.231,4.422,.214,PINE);
                d.box(2.128*i,6.192,-.943,.331,.356,.336,GOLD);
            }
            d.box(0,5.872,-.941,4.68,.184,.189,COPPER);
            d.push(0,4.181,-.847);
            d.box(0,0,0,3.829,3.415,.151,dye(s,town.day()));
            for(int i:BOTH)d.box(1.862*i,0,.091,.096,3.446,.106,GOLD);
            laurel(d,0,.049,.122,2.092);
            d.pop();
            d.pop();
        }
    }

    private static void banner(FairPaint d,int cloth,double t,boolean near){
        for(int j=-4;j<=4;j++){
            double x=j*.318;
            double h=6.436-abs(j)*.369;
            d.box(x,-h*.5,0,.32,h,.104,abs(j)==4?GOLD:j%3==0?brighten(cloth,32):cloth);
            if(abs(j)==1){
                d.box(x,-.835,0,.221,1.628,.113,SILK);
                d.box(x,-4.903,0,.221,1.864,.113,SILK);
            }
            d.box(x,-h,0,.318,.157,.112,GOLD);
        }
        for(int j:BOTH){
            d.box(1.271*j,0,0,.217,.316,.228,GOLD);
            if(near){
                tassel(d,cloth,j*1.374,-4.767,0,.954,.108*sin(t*.083));
                d.push(0,-2.878,0).yaw(j<0?PI:0);
                laurel(d,0,0,.104,1.434);
                d.pop();
            }else if(j==1){
                d.push(0,-2.878,.095);
                d.box(0,0,0,.695,.695,.262,0xffc452);
                d.pop();
            }
        }
    }
    private static void fringe(FairPaint d,double v,double h,double pitch,double t,boolean dark){
        for(int i=-8;i<=8;i++){
            double s=i/8.,x=5*s,y=h-1.479*(1-s*s),z=v-pitch*s;
            double a=(i+1)/8.;
            if(i<8)d.line(x,y,z,a*5,h-1.479*(1-a*a),v-pitch*a,.041,GOLD);
            d.push(x,y-.041,z).yaw(atan2(pitch,5)).lean(atan(.62*s)).tip(.141*sin(t*.14+i*.794));
            int fill=switch(floorMod(i,4)){case 0->SILK;case 1->RED;case 2->GOLD;default->BLUE;};
            double len=(i%2==0?.843:.681);
            d.box(0,-len*.366,0,.432,.712*len,.051,fill);
            for(int sgn:BOTH){
                d.box(.141*sgn,-len*.776,0,.147,.396*len,.053,fill);
            }
            d.pop();
        }
    }

    static void ring(FairPaint d,boolean red,double t,boolean night){
        d.push(-7,0,16).yaw(PI*.5);
        int cloth=red?RED:BLUE;
        for(int s:BOTH){
            // The visitor can see through the open middle. No rope in
            // the fencers' path or between the bell and a player.
            for(int j=-2;j<=2;j++){
                double x=(3.625+j)*s;
                d.box(x,1.46,3.57,.992,.871,.081,cloth);
                d.box(x,1.09,3.623,.989,.12,.046,GOLD);
            }
            for(int j=0;j<8;j++){
                double x=1.245+.589*j,q=j/8.;
                d.line(x*s,2.03+q*1.45-.41*sin(q*PI),3.567,
                    (x+.589)*s,2.03+(q+.125)*1.45-.41*sin((q+.125)*PI),3.567,.044,GOLD);
            }
            d.push(3.288*s,1.664,3.678);
            laurel(d,0,-.143,0,.63);
            d.pop();
            d.push(5.967*s,0,-2.458);
            d.box(0,4.241,0,2.087,4.378,.126,cloth);
            d.box(0,6.534,0,2.594,.128,.164,GOLD);
            for(int j:BOTH){
                d.box(.872*j,4.288,.079,.104,4.482,.077,GOLD);
                tassel(d,cloth,1.257*j,6.501,0,1.287,.074*cos(t*.054+j));
            }
            laurel(d,0,4.579,.119,1.016);
            d.pop();
        }
        d.push(0,2.5,4.508);
        d.box(0,0,0,.83,.858,.048,cloth);
        sun(d,.382,8);
        d.pop();
        d.pop();
    }
    static void court(FairPaint d,boolean red,double t){
        d.push(-7,0,-16).yaw(PI*.5);
        int cloth=red?RED:BLUE;
        d.box(0,1.552,1.541,3.023,.879,.092,cloth);
        for(int i=-1;i<=1;i++){
            d.box(i*1.016,1.164,1.601,1.02,.089,.051,GOLD);
            laurel(d,i*1.016,1.563,1.656,.442);
        }
        for(int i=-3;i<=2;i++){
            d.push(i*.297,2.023+i*.003,1).yaw(sin(i*13.96)*.385);
            d.box(0,0,0,.518,.016,.66,SILK);
            for(int j=-2;j<3;j++)d.box(-.025,.009,j*.064,.294+.053*cos(i*j),.012,.018,OXIDE);
            d.box(.117,.011,.223,.128,.023,.13,RED);
            d.pop();
        }
        d.push(1.189,2,1.099);
        turn(d,8,STEEL,0,.119,.204,.147,.25,.084,.282,.081);
        rod(d,GOLD,.022,0,.232,0,.168,.813,.061);
        d.push(.133,.695,.055).lean(-.42);
        d.box(0,0,0,.099,.327,.037,0xfffdf5);
        d.pop();d.pop();
        for(int s:BOTH){
            d.push(s*4.5,5.811,2.171);
            d.box(0,-.739,0,1.94,3.26,.099,cloth);
            d.box(0,-2.316,0,2.038,.144,.175,GOLD);
            laurel(d,0,-.587,.083,1.146);
            d.pop();
        }
        d.pop();
    }
}
