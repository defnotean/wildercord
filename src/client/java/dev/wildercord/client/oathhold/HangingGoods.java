package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

/** Three-dimensional trades hanging in the open air. Face the line
 * of travel. Clothes, scales, coals and sails respond to the weather. */
final class HangingGoods {
    private HangingGoods(){}
    static void symbol(FairPaint d,int trade,double t,int detail){
        double a=t*.083;
        boolean fine=detail==2;
        int ink=Handcart.cloth(trade);
        switch(trade){
            case 0->{  // violet court coat and a helical gold thread
                d.push(0,-1.307,0).lean(.091*sin(a)).scale(3.84);
                Goods.sample(d,0,ink,t,2,fine);
                d.pop();
                for(int s:SIDE){
                    d.push(s*1.203,-.821,0).lean(-s*.431+.097*cos(a+s));
                    rod(d,GOLD,.081,0,0,0,0,.844,0);
                    d.box(0,.857,0,.161,.147,.183,LIGHT);
                    d.pop();
                }
            }
            case 1->{ // large lattice tart in a red enamel pan
                d.push(0,-.204,0).tip(.51+.11*cos(a));
                turn(d,detail==0?8:16,CLARET,-.51,0,-.403,1.028,.128,1.339,.129,0);
                rim(d,.136,1.315,.149,.057,HONEY,12);
                turn(d,12,RYE,.178,1.207,.39,1.011,.529,.682,.572,0);
                for(int i=-2;i<=2;i++){
                    double x=i*.342,z=sqrt(1.117-x*x),h=.517-.138*x*x;
                    rod(d,CRUMB,.113,x,h,-z,x,h,z);
                    rod(d,HONEY,.092,-z,h+.052,x,z,h+.052,x);
                }
                if(detail>0)for(int i=0;i<12;i++){
                    d.yaw(PI/6);
                    oval(d,CRUMB,0,.213,1.157,.309,.136,.192,5);
                }
                d.pop();
                if(detail>0)for(int j:SIDE){
                    d.push(.4*j,.496,0);
                    still(d,t+31*j,.52,.922);
                    d.pop();
                }
            }
            case 2,13->{
                // The street runs under both faces. Tilt the dials
                // outward at their crowns, in opposite directions.
                int edge=trade==2?GOLD:COPPER;
                halo(d,1.236,.224,18);
                oval(d,STEEL,0,0,0,1.262,1.192,.393,10);
                for(int s:SIDE){
                    d.push(0,0,.359*s).yaw(s==1?0:PI).tip(.262);
                    d.push(0,0,0).tip(PI/2);
                    turn(d,16,edge,-.33,0,-.26,1.009,.06,1.154,.162,1.077,.162,0);
                    turn(d,16,trade==2?INDIGO:PEACOCK,.159,1.029,.181,.943,.185,0);
                    d.pop();
                    for(int i=0;i<12;i++){
                        d.push(0,0,.204).lean(i*PI/6);
                        d.box(0,.849,0,.067,i%3==0?.273:.143,.087,i%3==0?HONEY:SILK);
                        d.pop();
                    }
                    d.push(0,0,.251);
                    if(trade==2){
                        d.lean(-t*.018);
                        d.box(0,.329,0,.079,.807,.066,LIGHT);
                        d.lean(.531+t*.016);
                        d.box(0,.21,.093,.102,.547,.092,GOLD);
                    }else{
                        d.lean(1.141+sin(t*.093)*.446);
                        shard(d,CORAL,HONEY,0,-.109,0,0,.812,.039,.39,.138,false);
                        shard(d,SNOWCAP,HONEY,0,.149,0,0,-.796,.041,.39,.138,false);
                    }
                    oval(d,HONEY,0,0,.187,.134,.134,.102,5);
                    d.pop();
                    d.pop();
                }
                if(trade==2){
                    double b=.386*sin(a*.794);
                    d.push(0,-1.095,0).lean(b);
                    d.box(0,-.397,0,.092,.942,.098,BRASS);
                    oval(d,HONEY,0,-.773,0,.239,.286,.174,6);
                    d.pop();
                }else for(int s:SIDE)plume(d,SILK,HONEY,0,0,0,1.643*s,0,0,.33,.13,false);
            }
            case 3,9,10->{  // perfume, lavender, incense
                d.push(0,-1.207,0).lean(.196*sin(a*.42)).scale(trade==10?3.268:4.246);
                Goods.sample(d,trade,ink,t,2,fine);
                d.pop();
                if(trade==9)for(int s:SIDE){
                    d.push(.824*s,-.923,-.096).lean(.123*s);
                    stem(d,MOSS,1,5,0,0,0,.071,s*.451,.868,0,.051,s*.331,1.951,0,.012);
                    for(int k=0;k<3;k++)plume(d,k==2?PLUM:LIME,HONEY,.412*s,.474*k+.423,0,
                        s*(k==1?.821:.119),.538*k+1,.068,.358,.243*s,false);
                    d.pop();
                }
                if(trade==3)for(int j=-1;j<=1;j++){
                    double b=t*.02871+(j+2)*.346;
                    double h=b-floor(b);
                    double x=1.224*(j==0?-1:1)+.181*cos(a+j*3);
                    oval(d,j==1?PLUM:j==0?CORAL:JADE,x,.769-h*1.713,.177,.142,.196,.144,6);
                }
                if(trade==10)for(int s:SIDE)
                    plume(d,LIGHT,BRASS,s*.74,-1.01,0,s*1.031,.99,-.383,.339,.631*s,false);
            }
            case 4->{ // sword with two curling trails of sparks
                d.push(.29,-1.33,0).lean(.421).scale(2.628);
                Goods.sample(d,trade,ink,t,1,fine);
                d.pop();
                for(int j=0;j<8;j++){
                    double f=t*.021+j*.371;
                    double h=f-floor(f);
                    glint(d,(j%2==0?1:-1)*(.544+.773*h+.125*cos(a+j)),
                        -1.213+h*2.06,.023,.191*sin(h*PI),j%2==0?HONEY:FIRE);
                }
            }
            case 5->{ // sun badge on a heater shield
                d.push(0,.03,0).lean(.069*sin(a));
                d.box(0,.378,0,2.352,1.396,.291,CLARET);
                for(int k=0;k<4;k++)d.box(0,-.421-.25*k,0,1.978-.462*k,.297,.31,CLARET);
                for(int s:SIDE){
                    bend(d,HONEY,.151,1.181*s,1.104,0,1.174*s,-.243,0,0,-1.409,0);
                    d.box(0,.119,s*.177,.209,1.72,.096,BRASS);
                    d.push(0,.247,s*.21).yaw(s==1?0:PI);
                    sun(d,.706,9);
                    d.pop();
                }
                d.box(0,1.094,0,2.452,.172,.276,GOLD);
                d.pop();
            }
            case 6->{ // bow flexing and coming to full draw
                double pull=pow(.5+.5*sin(a*.86),2);
                d.push(0,0,0).lean(.361);
                for(int s:SIDE){
                    stem(d,GOLD,.88,6,-.68,0,0,.14,-.662,.489*s,0,.106,-.277,.975*s,0,.091,
                        .148+.256*pull,1.337*s,0,.047,.091+.326*pull,1.546*s,0,.013);
                    rod(d,SILK,.042,.148+.256*pull,1.337*s,0,.228+.791*pull,0,0);
                    plume(d,CORAL,BRASS,.684*pull,0,0,.257+.734*pull,.239*s,0,.188,.22,false);
                }
                rod(d,RYE,.059,-1.521+.568*pull,0,0,.249+.791*pull,0,0);
                shard(d,SNOWCAP,PEACOCK,-1.122+.568*pull,0,0,-1.831+.568*pull,0,0,.391,.106,fine);
                d.pop();
            }
            case 7->{
                d.push(0,-.747,0).yaw(.252*cos(a)).scale(3.518);
                Goods.sample(d,trade,ink,t,2,fine);
                d.pop();
            }
            case 8->{ // tall open pages, readable on both approaches
                for(int s:SIDE){
                    d.push(0,-.241,0).yaw(s>0?0:PI).tip(.227);
                    for(int h:SIDE){
                        d.push(0,0,.093).yaw(-h*.254).lean(h*.139);
                        d.box(.651*h,0,0,1.362,1.841,.169,INDIGO);
                        d.box(.632*h,0,.128,1.209,1.629,.204,HONEY);
                        d.box(.632*h,0,.227,1.191,1.595,.091,SILK);
                        for(int k=-2;k<=2;k++){
                            double width=k==-2?.512:.768+.041*sin(k);
                            d.box(.592*h,.236*k,.283,width,.049,.019,k==1?CLARET:RIM);
                        }
                        if(h==1)d.box(.918,-.611,.297,.114,.891,.051,CORAL);
                        d.pop();
                    }
                    d.box(0,.007,.26,.126,1.852,.117,GOLD);
                    d.push(-.353,-.749,.452).lean(-.514-.103*sin(a));
                    rod(d,HONEY,.072,0,0,0,0,2.471,0);
                    plume(d,PEACOCK,LIGHT,0,.784,0,0,2.794,0,.669,-.241,false);
                    for(int k=0;k<4;k++)plume(d,k%2==0?JADE:SNOWCAP,HONEY,0,.937+.324*k,.066,
                        .423,1.487+.318*k,.07,.234,.21,false);
                    d.pop();
                    d.pop();
                }
            }
            case 11->{
                d.push(0,-.97,0).yaw(a*.46).scale(3.278);
                Goods.sample(d,trade,ink,t,2,fine);
                d.pop();
                for(int i=0;i<3;i++){
                    double r=2*PI*i/3+a*.419;
                    glint(d,1.311*sin(r),1.37*cos(r),.156,.171,SNOWCAP);
                }
            }
            case 12->{
                d.push(0,0,0).lean(.26*sin(a)).scale(1.306);
                ChorusBadge.leap(d,false,a,0,false);
                d.pop();
            }
            case 14->{ // a harbour boat with a swinging lateen
                d.push(0,-.916+.146*sin(a),0).lean(.209*sin(.873*a));
                stem(d,RIM,1.432,6,-1.382,.361,0,.022,-.759,0,0,.267,.741,0,0,.309,
                    1.472,.492,0,.017);
                d.box(0,1.272,0,.104,2.294,.091,GOLD);
                for(int s:SIDE)plume(d,s==1?SNOWCAP:JADE,GOLD,s*.086,.391,0,.561*s,s==1?2.271:1.896,
                    .248*sin(a),1.114,.429*s,fine);
                d.pop();
            }
            default->{
                d.push(0,-1.07,0).lean(-.16+.172*sin(a*.34)).scale(3.663);
                Goods.sample(d,trade,ink,t,2,fine);
                d.pop();
                if(detail>0)for(int s:SIDE)for(int j=0;j<4;j++){
                    double x=1.221*s,y=-.661+.385*j;
                    plume(d,j==3?HONEY:CRUMB,GOLD,x,y,0,x+.291*s,y+.606,0,.261,s*.137,false);
                }
            }
        }
    }
}
