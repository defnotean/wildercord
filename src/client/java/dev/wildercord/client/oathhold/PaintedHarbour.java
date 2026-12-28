package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** A little perspective theatre on the fishmongers' wall. The bridge,
 * rails and moving boat sit on different planes. Tilda still runs out
 * to see her father's red pennant, just as the two of them remember it. */
final class PaintedHarbour {
    private PaintedHarbour(){}
    private static final int INDIGO=0x162044,INK=0x12182e,JADE=0x218687,
        MINT=0x87e2ba,GILT=0xf9b95b,LAMP=0xffec98,PLUM=0x50263a,
        TILE=0x19475e,FLAG=0xff3142;
    // Flat enamel, facing out of the frame. Coordinates in the painting,
    // with the floor at 0. The painted area is 10.45 by 4.55 blocks.
    private static void stripe(FairPaint d,double x,double y,double z,double w,double h,int c){
        d.push(x,y,z).tip(PI/2);
        d.patch(0,0,0,w,h,c);
        d.pop();
    }
    private static void span(FairPaint d,double x,double y,double u,double v,double z,double w,int c){
        d.push((x+u)/2,(y+v)/2,z).lean(atan2(v-y,u-x)).tip(PI/2);
        d.patch(0,0,0,hypot(v-y,u-x)+.017,w,c);
        d.pop();
    }
    private static void disc(FairPaint d,double x,double y,double z,double r,int c,int n){
        for(int i=0;i<n;i++){
            double a=i*(PI/n),b=(i+1)*(PI/n);
            double x0=x+r*cos(a),x1=x+r*cos(b),h0=r*sin(a),h1=r*sin(b);
            d.panel(d.pos(x0,y-h0,z),d.pos(x0,y+h0,z),d.pos(x1,y+h1,z),d.pos(x1,y-h1,z),c);
        }
    }
    private static void city(FairPaint d,int k,double t){
        int[] sky={0xe98354,0xe4815d,0xc96767,0x99576a,0x764565,
            0x543758,0x3c315d,0x2c2c57,0x222957,0x19254d};
        for(int i=0;i<sky.length;i++)stripe(d,0,1.515+i*.35,.051,10.76,.35,sky[i]);
        disc(d,-.65,3.64,.058,.777,0xffb167,15);
        disc(d,-.65,3.64,.061,.717,0xffe8a4,15);
        if(k>0)for(int j=0;j<39;j++){
            double x=4.973*cos(12.01*j),y=3.576+.944*cos(5.133*j);
            double r=.013+.011*sin(.071*t+j);
            stripe(d,x,y,.056,r,r,LAMP);
        }
        for(int j=0;j<8;j++){
            double x=((j*71+.097*t)%187)*.068-6.409;
            if(abs(x)>4.45)continue;
            double h=2.213+.245*j;
            stripe(d,x,h,.066,.659,.052,0xf3896b);
            stripe(d,x-.232,h-.056,.068,1.169,.051,0xffaa76);
        }
        // Two rows of buildings, their roofs climbing the sides of the picture.
        for(int side:new int[]{-1,1})for(int j=0;j<9;j++){
            double x=side*(.404+j*.571),h=1.971+j*.211+.458*sin(74*j+side*2);
            double y=h+.181,roof=.381;
            int color=j%2==0?0x464063:0x37325a;
            stripe(d,x,(1.31+y)*.5,.074,.571,y-1.31,color);
            span(d,x-roof,y,x,h+.461,.079,.079,INDIGO);
            span(d,x+roof,y,x,h+.461,.079,.079,INDIGO);
            if(k>0)for(double a:new double[]{-.142,.03,.186})
                stripe(d,x+a,h-.146,.082,.072,.178,(j+a>6)?GILT:0xb47857);
        }
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).scale(s,1,1);
            for(int j=0;j<4;j++){
                double x=1.797+.941*j,h=1.737+j*.393+(s>0?.415:.104)*cos(j*4.62);
                int plaster=(j+s)%3==0?0xa04f4d:0x853b46;
                stripe(d,x,(h+1.26)/2,.089,.941,h-1.26,plaster);
                if(k>0)stripe(d,x-.321,(h+1.26)/2,.091,.293,h-1.26,0xcb654b);
                for(int row=0;row<1+(h>2.661?1:0);row++){
                    double v=h-.247-.505*row;
                    stripe(d,x,v,.093,.812,.349,PLUM);
                    for(int i=-2;i<=2;i++)stripe(d,x+.147*i,v,.095,.11,.248,i==-2 || i>0?LAMP:0xff933a);
                    stripe(d,x,v-.128,.098,.978,.066,INK);
                }
                for(int tier=0;tier<(j==2?3:1);tier++){
                    double y=h+tier*.433,w=.494-tier*.059;
                    stripe(d,x,y+.114,.10,w*1.58,.246,TILE);
                    stripe(d,x,y+.272,.101,w*1.12,.179,TILE);
                    for(int l:new int[]{-1,1}){
                        span(d,x+l*w,y,x+l*w*.31,y+.328,.104,.128,INDIGO);
                        span(d,x+l*w*1.119,y+.105,x+l*w*.86,y,.108,.074,MINT);
                    }
                    stripe(d,x,y,.11,w*1.889,.053,JADE);
                    stripe(d,x,y-.058,.113,w*1.938,.053,INK);
                    stripe(d,x,y+.353,.116,w*.717,.054,GILT);
                }
            }
            d.pop();
        }
    }
    private static void water(FairPaint d,double t,int k){
        int[] blue={0x142743,0x17465e,0x146478,0x167887,0x188a96,0x218697,0x296278};
        for(int i=0;i<7;i++)stripe(d,0,.115+.197*i,.122,10.68,.197,blue[i]);
        for(int j=-5;j<=5;j++)for(int line=0;line<9;line++){
            double y=.237+.129*line,x=j-.211+.119*sin(t*.081+line*11+j*4);
            double w=(.216+.114*sin(line*7-j*13+t*.115))*(j==0?1.87:1);
            int c=j==0?LAMP:j%2==0?GILT:0x76d9cb;
            stripe(d,x,y,.128,w,.047,c);
            if(k>0)stripe(d,x+.348,y-.065,.129,w*.417,.027,0x94efd9);
        }
    }
    private static void launch(FairPaint d,double t,double x){
        d.push(x,.926+.053*sin(t*.077),.154).lean(.068*sin(t*.077+.9));
        stripe(d,0,-.162,0,1.104,.199,INK);
        stripe(d,.04,-.28,.002,.816,.051,0x0f4867);
        for(int s:new int[]{-1,1}){
            span(d,s*.453,-.163,s*.792,.111,.006,.172,PLUM);
            span(d,s*.463,-.085,s*.844,.159,.014,.052,GILT);
            stripe(d,s*.656,-.284,.013,.216,.039,MINT);
        }
        stripe(d,0,-.046,.018,1.028,.048,GILT);
        stripe(d,.277,.534,0,.041,1.352,INK);
        span(d,-.469,.082,.278,1.033,.002,.042,INK);
        for(int j=0;j<10;j++){
            double y=.122+.088*j,w=.692-j*.058;
            stripe(d,.217-.5*w,y,.011,w,.089,j%3==0?0xffb362:0xffe9c5);
        }
        // The one bit of red wool that makes this boat recognisable.
        for(int j=0;j<9;j++)stripe(d,.245-.067*j,
            1.122+.07*sin(.239*t-.762*j),.025,.079,.159-j*.007,FLAG);
        stripe(d,-.538,.072,.023,.112,.213,INK);
        disc(d,-.538,.222,.025,.077,INK,6);
        stripe(d,-.538,.271,.027,.231,.039,GILT);
        d.pop();
    }
    private static double height(double x){
        return 1.842+1.104*pow(max(0,1-pow(x/4.5,2)),1.64);
    }
    private static void arch(FairPaint d,int k){
        int n=k==0?13:23;
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).scale(s,1,1);
            for(int j=0;j<n;j++){
                double a=5.32*j/n,b=5.32*(j+1)/n;
                double h=height(a),u=height(b);
                double m=.825+1.581*sqrt(max(0,1-pow(a/2.923,2)));
                double o=.825+1.581*sqrt(max(0,1-pow(b/2.923,2)));
                d.panel(d.pos(a,m,.19),d.pos(b,o,.19),d.pos(b,u,.19),d.pos(a,h,.19),j%2==0?0x175e73:0x17536b);
                span(d,a,m,b,o,.204,.128,INK);
                span(d,a,m+.071,b,o+.071,.211,.066,MINT);
                if(k>0)span(d,a,m+.106,a,h-.021,.226,.026,0x359a93);
                span(d,a,h,b,u,.231,.137,INK);
                span(d,a,h,b,u,.239,.071,MINT);
                span(d,a,h-.156,b,u-.156,.221,.048,GILT);
            }
            for(int j=1;j<=6;j++){
                double x=.732*j,y=height(x);
                stripe(d,x,y+.232,.259,.086,.528,INK);
                stripe(d,x-.017,y+.235,.264,.035,.522,JADE);
                disc(d,x,y+.51,.27,.082,GILT,6);
                if(j==3 || j==6){
                    stripe(d,x,y+.869,.262,.049,1.207,INK);
                    stripe(d,x,y+1.021,.282,.322,.478,PLUM);
                    stripe(d,x,y+1.022,.286,.223,.363,LAMP);
                    stripe(d,x,y+1.279,.291,.411,.073,INK);
                    disc(d,x,y+1.376,.292,.074,GILT,7);
                    if(k>0){
                        stripe(d,x,y+1.021,.299,.031,.395,0xff9a42);
                        stripe(d,x,y+1.168,.3,.316,.042,FLAG);
                    }
                }
            }
            for(int j=0;j<12;j++){
                double x=j*.416,v=x+.416,y=height(x),w=height(v);
                span(d,x,y+.354,v,w+.354,.281,.096,INK);
                span(d,x,y+.388,v,w+.388,.284,.038,MINT);
                span(d,x,y+.185,v,w+.185,.287,.048,JADE);
            }
            stripe(d,3.938,.79,.24,2.472,.197,INDIGO);
            stripe(d,3.948,.889,.246,2.448,.071,JADE);
            for(int i=0;i<4;i++){
                double x=3.012+.619*i;
                stripe(d,x,1.303,.243,.467,.732,TILE);
                stripe(d,x,1.334,.249,.277,.487,0x142546);
                stripe(d,x,1.392,.253,.155,.16,i%2==0?GILT:MINT);
            }
            d.pop();
        }
    }
    private static void tilda(FairPaint d,double t,double x,double wave){
        double run=(1-wave)*sin(t*.581),arm=.548+.31*sin(t*.478);
        d.push(x,height(x)+.035*abs(run),.25);
        for(int s:new int[]{-1,1}){
            span(d,s*.052,.247,s*(.084+.148*run),.035,0,.071,INK);
            double high=s>0?wave:0;
            span(d,s*.088,.465,s*(.18+.072*run+.117*high),.318+high*arm,.013,.076,PLUM);
            disc(d,s*(.18+.072*run+.117*high),.318+high*arm,.016,.057,0xffbb86,5);
        }
        stripe(d,0,.355,.009,.274,.327,FLAG);
        stripe(d,0,.223,.01,.357,.091,0xef4c35);
        stripe(d,0,.54,.011,.317,.066,LAMP);
        disc(d,-.018,.724,.012,.177,INK,7);
        disc(d,-.137,.891,.012,.089,INK,6);
        disc(d,.019,.669,.013,.135,0xffb482,6);
        stripe(d,.022,.796,.014,.307,.052,INK);
        stripe(d,.091,.649,.016,.037,.046,INK);
        d.pop();
    }
    static void paint(FairPaint d,double t,int k){
        d.push(0,2,0);
        d.box(0,2.5,.024,10.927,4.94,.044,INK);
        city(d,k,t);water(d,t,k);
        double phase=(t%354)/354;
        double x=-4.54+9.08*step(phase,.122,.847);
        launch(d,t,x);
        arch(d,k);
        double wave=FairPaint.span(phase,.289,.379,.641,.708);
        double girl=-3.617+3.833*FairPaint.span(phase,.074,.363,.658,.968);
        tilda(d,t,girl,wave);
        // Cap both ends of the travelling slot, including at the turnaround.
        for(int s:new int[]{-1,1}){
            d.box(s*4.561,1.612,.214,1.701,2.003,.034,TILE);
            d.box(s*4.624,1.594,.239,1.667,1.908,.012,INDIGO);
            d.box(s*4.419,1.827,.292,1.883,.148,.081,JADE);
            d.box(s*4.536,1.936,.298,1.601,.068,.094,MINT);
            for(int i=0;i<3;i++){
                double a=3.948+i*.517;
                d.box(s*a,1.17,.271,.138,1.726,.102,PLUM);
                d.box(s*a,1.098,.327,.041,1.537,.014,COPPER);
                d.box(s*a,1.666,.302,.201,.07,.085,GILT);
            }
            d.box(s*5.328,2.5,.197,.256,4.928,.389,PLUM);
            d.box(s*5.359,2.5,.393,.135,4.873,.061,COPPER);
            d.box(s*5.202,2.5,.362,.058,4.63,.061,GILT);
            double y=2.5+2.347*s;
            d.box(0,y,.216,10.913,.231,.406,PLUM);
            d.box(0,y,.433,10.827,.106,.073,COPPER);
            d.box(0,y-s*.107,.412,10.87,.043,.068,GILT);
            for(int j=-5;j<=5;j++)
                stripe(d,j,y,.471,.098,.044,LAMP);
        }
        d.pop();
    }
}
