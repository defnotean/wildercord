package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** The rescue at the east lock. Each row of scales rides the spine.
 * The tail trails the head by nearly half a stroke as the carp leaps. */
final class ApronCarp {
    private ApronCarp(){}
    static final int CREAM=0xffedcd, TANGERINE=0xff6e15, FIN=0xffc287, SEA=0x129b9e;
    static void draw(FairPaint d,double t,boolean fine,boolean night,double cheer){
        d.push(.474,17.316,-.795).lean(.09*sin(t*.015));
        halo(d,8.13,1.056,fine?54:28);
        for(int i=0;i<16;i++){
            d.lean(PI/8);
            stone(d,i%2==0?VERMILION:MOSS,0,8.104,.577,.591,.91);
            if(fine)for(int s:SIDE){
                d.push(0,0,.568).lean(s*.175);
                d.box(0,8.097,0,.933,.044,.086,RIM);
                d.box(.35*s,8.075,0,.088,.377,.113,LIGHT);
                d.pop();
            }
        }
        d.pop();
        double a=t*.067;
        for(int s:SIDE){
            tassel(d,CLARET,8.672*s,17.438,.461,4.112,.175*sin(t*.062+s));
            glint(d,8.671*s,17.41,.479,.804,LIGHT);
        }
        for(int j=0;j<3;j++){
            d.push(-7.54+3.54*j,9.385,-.034+j*.136).scale(.974-.104*j);
            wave(d,a+.916*j,fine);
            d.pop();
        }
        d.push(1.154,17.995+.511*sin(a)+cheer*.766,3.399).lean(.524+.081*cos(a)).tip(.183).scale(1.357);
        double swish=sin(a-1.76);
        d.push(-4.017,-.212,.211+1.579*swish).yaw(-.253*swish).lean(-.391+.151*cos(a));
        for(int s:SIDE)for(int j=0;j<6;j++){
            double q=j*.202;
            plume(d,j%2==0?CREAM:FIN,BRASS,0,.12*s,0,-4.89+1.873*q,
                s*(3.19-2.771*q),.334*s+.14*swish,1.254,s*.79,fine);
        }
        d.pop();
        scales(d,a,fine);
        // The dorsal sail and the paired fins hinge independently.
        for(int i=0;i<7;i++){
            double q=i*.166;
            plume(d,i%2==0?FIN:CREAM,BRASS,1.641-3.782*q,1.842-q*1.021,.247,
                -.645-4.218*q,3.273-1.477*q,.238+.866*q*swish,.92,.47,fine);
        }
        for(int s:SIDE){
            d.push(.828,-.338,1.624*s).lean(.244+.131*cos(a+s)).yaw(.097*sin(a+.573)*s);
            for(int i=0;i<5;i++){
                double q=i*.25;
                plume(d,i%2==0?FIN:CREAM,HONEY,.284,-.187,0,-1.386-2.021*q,
                    -3.83+2.32*q,s*(.376+q*.78),1.378,.277,true);
            }
            d.pop();
        }
        d.push(2.493,.216,.258).yaw(-.317+.119*sin(a+.671)).lean(.057*cos(a));
        oval(d,CREAM,.398,.113,0,2.134,1.923,1.725,14);
        oval(d,TANGERINE,.696,.968,0,1.679,1.126,1.54,12);
        d.push(2.391,.054,.09).lean(-PI*.5).scale(1+.091*sin(a),1,1.257);
        turn(d,12,TANGERINE,-.689,1.126,.142,.647,.351,.791,.439,.634,.212,.459);
        turn(d,12,RUST_INNER,.212,.514,-.236,.206,-.336,0);
        rim(d,.378,.762,.211,.097,LIGHT,12);
        d.pop();
        for(int s:SIDE){
            d.push(.919,.659,1.397*s).yaw(s==1?.14:PI-.14);
            oval(d,HONEY,0,0,0,.683,.688,.317,11);
            oval(d,INDIGO,0,0,.118,.509,.521,.29,10);
            oval(d,MOSS,.016*s,-.042,.261,.369,.374,.211,9);
            oval(d,LEAD,.069*s,.014,.428,.242,.256,.124,8);
            d.box(.144*s,.211,.497,.211,.186,.08,LIGHT);
            d.pop();
            stem(d,HONEY,.79,7,-.953,1.691,.76*s,.048,-.382,.788,1.616*s,.123,
                -.537,-.203,1.763*s,.071,-1.088,-1.416,1.16*s,.033);
            stem(d,HONEY,1,6,2.477,.013,.93*s,.106,2.755,-1.011,1.74*s,.11,
                2.394,-2.237,1.847*s,.082,1.532,-2.982,1.872*s,.077,
                1.277+.481*cos(a+s),-4.795,2.013*s,0);
        }
        d.pop();
        d.pop();
        for(int i=0;i<3;i++){
            d.push(6.632-3.435*i,9.381,1.677+.364*i).yaw(PI*(i%2)).scale(.712+.083*i);
            wave(d,a+i,fine);
            d.pop();
        }
        if(fine)for(int i=0;i<16;i++){
            double q=(i*.317+t*.021)%1;
            d.push(-5.651-(i%5)+q*7.203,11.847+q*(1-q)*(16+3*(i%4)),2.51+.615*cos(i)).lean(1.54-q*3);
            oval(d,i%3==0?JADE:SNOWCAP,0,0,0,.113,.268,.114,6);
            d.pop();
        }
    }

    private static final int RUST_INNER=0xab2e23;

    private static void scales(FairPaint d,double a,boolean fine){
        // Axial coordinate, centre height and girth. Close the bottom
        // first, then overlap flat embossed scales towards the head.
        double[] radius={.01,.456,.618,.812,1.047,1.262,1.498,1.721,1.824,1.943,2,2.071,2.081,2.043,1.932,1.66,1.072,.04};
        int count=fine?14:10;
        var rows=new org.joml.Vector3f[radius.length][count];
        for(int i=0;i<radius.length;i++){
            double q=i/(radius.length-1.), x=-4.437+.446*i;
            double y=-.277+.411*q+.367*sin(PI*q);
            double z=.248+1.694*(1-q)*(1-q)*sin(a-1.947+q*2.33);
            double r=radius[i];
            for(int j=0;j<count;j++){
                double angle=j*2*PI/count;
                rows[i][j]=d.pos(x,y-r*sin(angle),z+.841*r*cos(angle));
                if(i>1 && i<radius.length-1 && (fine || i%2==0)){
                    double theta=angle+(i%2==1?PI/count:0);
                    // Local forward is the radial normal.
                    d.push(x,y,z).scale(1,1,.841).tip(theta);
                    int col=(i+j*2)%9<3 || sin(theta)>.643?CREAM:(i+j)%4==0?VERMILION:TANGERINE;
                    double w=PI*r/count;
                    d.push(0,0,r+.041).lean(PI*.5).scale(w*2.218,fine?.816:1.413,.384);
                    var root=d.pos(0,-.218,0);
                    var m=d.pos(0,.409,.376);
                    var l=d.pos(-.508,.278,-.15);
                    var r1=d.pos(.508,.278,-.15);
                    var left=d.pos(-.317,.701,.003);
                    var right=d.pos(.317,.701,.003);
                    var tip=d.pos(0,.812,.14);
                    d.panel(l,root,m,m,col);
                    d.panel(root,r1,m,m,tone(col,199));
                    d.panel(l,m,tip,left,brighten(col,26));
                    d.panel(m,r1,right,tip,col);
                    d.thread(l,left,.024,HONEY);
                    d.thread(left,tip,.026,LIGHT);
                    d.thread(tip,right,.025,HONEY);
                    d.thread(right,r1,.024,BRASS);
                    d.pop();
                    d.pop();
                }
            }
            if(i>0)for(int j=0;j<count;j++){
                int k=(j+1)%count;
                d.panel(rows[i-1][j],rows[i-1][k],rows[i][k],rows[i][j],j<=count/2?SILK:RUST_INNER);
            }
        }
    }

    private static void wave(FairPaint d,double a,boolean fine){
        double crest=sin(a)*.227;
        d.lean(.039*cos(a));
        stem(d,PEACOCK,.861,9,-.526,0,0,.017,-.579,1.046,0,1.93,-.456,2.269,0,1.586,
            .082,3.557,0,1.221,1.461,4.32+crest,.017,.775,2.625,4.331+crest,.04,.361,
            3.141,3.463,.101,0);
        for(int i=0;i<3;i++){
            d.push(i*.451-.476,.419-i*.376,1.431-.035*i).scale(1-i*.15);
            stem(d,i==2?HONEY:SEA,.736,6,2.071,-1.03,0,.21,.611,.351,0,.336,-.553,1.539,0,.299,
                -.456,3.323,0,.224,.98,4.211+crest,0,.133,2.21,4.189+crest,0,0);
            d.pop();
        }
        for(int i=0;i<(fine?8:4);i++){
            double q=i/(fine?7.:3.);
            oval(d,SNOWCAP,-.983+q*4.01,3.38+crest+1.649*sin(q*2.907),.394,
                .613-.114*q,.506-.16*q+.122*sin(a+i),.746-.345*q,7);
        }
    }
}
