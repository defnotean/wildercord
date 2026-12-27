package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Four animals told of in the watch books. Local +Z points towards
 * the snout. Each lateral slice rides a different vertebra and tangent.
 * The long banners flex again at their own ray tips. */
final class RiverFish {
    private RiverFish(){}
    static final int INK=0x221029,IVORY=0xfff4d2,FLASH=0xffe876;
    private record Coat(int base,int dark,int sun,int foam,int fire,int edge){}
    private static final Coat[] COATS={
        new Coat(0x409eaa,0x122842,0xe5faf5,0xbcdadf,0xeb6729,0xffcb50),
        new Coat(0xff7095,0x681354,0xffe4ce,0xfff9de,0xca327a,0xffc558),
        new Coat(0xff6e13,0x2e1021,0xffdb52,0xffbd45,0xd01f18,0x161426),
        new Coat(0x4867f5,0x21104d,0x6bfbfa,0xd9ffff,0xdb45d8,0xffce51)
    };
    static int colour(int k){return COATS[k].base;}
    static int accent(int k){return COATS[k].sun;}
    private static final double[][] HEIGHTS={
        {.182,.413,.718,.908,1.037,.978,.939,.841,.701,.621,.445,.31,.234},
        {.204,.648,1.109,1.451,1.577,1.584,1.496,1.216,.953,.66,.425,.273,.182},
        {.282,.808,1.221,1.596,1.784,1.826,1.704,1.481,1.249,.884,.473,.287,.227},
        {.149,.454,.783,1.141,1.256,1.312,1.217,1.012,.785,.594,.435,.347,.252}
    };
    private static double width(int k,double h){return h*(k==1?.487:k==0?.781:k==2?.903:.746);}
    private static double length(int k){return k==0?9.21:k==2?6.137:k==3?8.57:7.34;}
    private static double x(int k,double t,double f){
        return (.074+f*f*(k==3?1.061:.794))*sin(t*.139-f*6.471);
    }
    private static double y(int k,double t,double f){
        return -.232+sin(f*PI+.136)*.347+.131*f*cos(t*.082-f*5.721);
    }
    private static double z(int k,double f){return (.452-f)*length(k);}
    private static double turn(int k,double t,double f){
        return atan2(x(k,t,f-.026)-x(k,t,f+.026),.052*length(k));
    }
    private static void bone(FairPaint d,int k,double t,double f){
        d.push(x(k,t,f),y(k,t,f),z(k,f)).yaw(turn(k,t,f));
    }
    private static int hue(int k,int ring,int i,int n,int scale){
        var c=COATS[k];
        double a=sin((i+.5)*2*PI/n);
        int coat=switch(k){
            case 0->a<-.483?c.foam:a<-.217?c.sun:a>.725?c.dark:abs(a)<.211?
                (ring%2==0?c.edge:c.fire):ring%3==0?c.sun:c.base;
            case 1->a<-.641?c.foam:(ring==3 || ring==6 || ring==9)?c.fire:a>.52?c.base:
                ring%3==2?c.sun:c.foam;
            case 2->a<-.712?c.edge:a<-.421?c.fire:(ring>=6 && ring<=9 && a>.515)?c.sun:
                ring%4==0 && a<.371?c.dark:(ring+i)%3==0?c.fire:c.base;
            default->a<-.673?c.foam:ring<3?c.dark:(ring==7 || ring==8) && a>.234?c.fire:
                (ring+i)%3==1 || abs(a)<.163?c.sun:c.base;
        };
        return tone(coat,scale);
    }
    private static void spine(FairPaint d,int k,double t,int detail){
        int n=detail>1?16:detail==1?12:8;
        var a=new Vector3f[n];var b=new Vector3f[n];
        int step=detail==0?2:1;
        for(int j=0;j<=12;j+=step){
            double f=j/12.;
            bone(d,k,t,f);
            double h=HEIGHTS[k][j],w=width(k,h);
            for(int i=0;i<n;i++){
                double phi=2*PI*i/n;
                b[i]=d.pos(w*cos(phi),h*sin(phi),0);
            }
            if(j==0 || j==12){
                var tip=d.pos(0,0,j==0?.091:-.073);
                for(int i=0;i<n;i++){
                    int m=(i+1)%n;
                    if(j==0)d.panel(tip,b[i],b[m],tip,COATS[k].fire);
                    else d.panel(tip,b[m],b[i],tip,COATS[k].dark);
                }
            }
            if(j!=0)for(int i=0;i<n;i++){
                int m=(i+1)%n;
                double angle=(i+.5)*2*PI/n;
                int shine=(int)(209+33*sin(angle)+12*cos(j+i*1.714));
                int tone=hue(k,j,i,n,shine);
                d.panel(a[i],b[i],b[m],a[m],tone);
                if(detail>0 && j>2 && j<11 && abs(cos(angle))>.25){
                    // Off-centre diamond. The ridge catches the light
                    // on one half of the scale when the flank turns.
                    var p=new Vector3f(b[m]).lerp(b[i],.5F);
                    var q=new Vector3f(a[i]).lerp(a[m],.5F);
                    var l=new Vector3f(a[i]).lerp(b[i],.327F);
                    var r=new Vector3f(a[m]).lerp(b[m],.327F);
                    var mid=d.pos(1.078*w*cos(angle),1.066*h*sin(angle),.316*length(k)/12);
                    int hi=brighten(tone,(j+i)%4==0?92:43);
                    d.panel(q,l,mid,mid,hi);d.panel(l,p,mid,mid,tone);
                    d.panel(p,r,mid,mid,tone(tone,187));d.panel(r,q,mid,mid,tone(tone,234));
                    if(k==0 && j%2==0)d.thread(mid,p,.024,COATS[k].edge);
                }
            }
            var tmp=a;a=b;b=tmp;
            d.pop();
        }
    }

    // A swept fin in the yz plane. Long rays pull their neighbours
    // along. The last strip glows against the water. Tail fans and
    // pectorals are rotated about the root of the fin, never the fish.
    private static void fin(FairPaint d,double w,double length,double angle,double t,int n,int base,int tip,int ray){
        Vector3f inner=d.pos(0,0,0),mid=null,rim=null,edge=null;
        for(int i=0;i<=n;i++){
            double f=i/(double)n;
            double a=angle+(f-.5)*w;
            double cut=(.636+.364*sin(PI*f))*(i%2==1?.901:1);
            double r=length*cut;
            double x=.133*r*sin(t*.186-f*2.271);
            double y=r*sin(a),z=-r*cos(a);
            var m=d.pos(x*.25,y*.46,z*.46);
            var q=d.pos(x*.724,y*.817,z*.817);
            var e=d.pos(x,y,z);
            if(i>0){
                int ink=i%2==1?base:brighten(base,43);
                membrane(d,inner,mid,m,inner,ink);
                membrane(d,mid,rim,q,m,tone(ink,205));
                membrane(d,rim,edge,e,q,i%2==0?tip:brighten(tip,31));
                d.thread(e,edge,.021,ray);
            }
            if(i%2==0){
                d.thread(inner,m,.031,ray);d.thread(m,q,.024,ray);d.thread(q,e,.019,ray);
            }
            mid=m;rim=q;edge=e;
        }
    }
    private static void membrane(FairPaint d,Vector3f a,Vector3f b,Vector3f c,Vector3f e,int rgb){
        d.panel(a,b,c,e,rgb);
        d.panel(e,c,b,a,tone(rgb,219));
    }
    private static void fins(FairPaint d,int k,double t,int detail){
        var c=COATS[k];
        bone(d,k,t,.962);
        d.yaw(.526*sin(t*.139-7.08));
        int cnt=detail>1?12:detail>0?8:4;
        for(int s:SIDE){
            d.push(0,0,0).lean(k==2?.424*s*sin(t*.13):k==3?.187*s:0);
            double a=s*(.491+.122*cos(t*.144));
            if(k==0)fin(d,.952,s==1?3.572:2.359,a,t,cnt,c.base,c.fire,c.edge);
            if(k==1)fin(d,1.028,3.363,a,t+6*s,cnt,c.foam,c.base,c.edge);
            if(k==2){
                for(int r:SIDE){
                    d.push(0,0,0).yaw(.544*r);
                    fin(d,1.294,2.865,a,t+2*s,cnt,c.fire,c.edge,c.sun);
                    d.pop();
                }
            }
            if(k==3){
                fin(d,.846,4.276,a,t+3*s,cnt,c.base,c.sun,c.edge);
                d.push(0,0,0).yaw(.074*s);
                fin(d,.328,5.346,a*1.42,t+3*s,cnt,c.fire,c.sun,IVORY);
                d.pop();
            }
            d.pop();
        }
        d.pop();
        // Counter-stroking pectorals. A second, shorter pair keeps
        // the belly off the water at the top of a jump.
        for(int j=0;j<(detail==0?1:2);j++){
            int ring=4+3*j;
            bone(d,k,t,ring/12.);
            double r=HEIGHTS[k][ring];
            for(int s:SIDE){
                d.push(.782*s*width(k,r),-.329*r,0)
                    .lean(-s*(1.643+.363*sin(t*.156-j)+.182*j));
                fin(d,j==0?1.071:.901,(k==3?3.799:k==0?2.176:2.973)-j*1.473,
                    1.084,t+7*j,cnt,k==1?IVORY:c.fire,k==0?c.sun:c.edge,c.edge);
                d.pop();
            }
            d.pop();
        }
        if(k==0 || k==2){
            bone(d,k,t,.408);
            d.push(0,HEIGHTS[k][5]*.898,0);
            fin(d,1.221,k==0?1.964:2.003,.623,t,cnt,c.fire,c.dark,c.edge);
            d.pop();d.pop();
            // Inverted copper caps, each fixed to a different plate.
            for(int j=2;j<=11;j++){
                bone(d,k,t,j/12.);
                double r=HEIGHTS[k][j];
                if(k==0){
                    d.push(0,r*.78,0).tip(-.58);
                    turnCap(d,c,1-.052*j);
                    d.pop();
                }else if(j%2==1){
                    oval(d,c.sun,0,r*.93,0,.24,.289,.368,6);
                }
                d.pop();
            }
        }else{
            for(int i=0;i<5;i++){
                int j=3+i;
                bone(d,k,t,j/12.);
                d.push(0,.936*HEIGHTS[k][j],0).lean(.238*sin(.117*t-i*.517));
                fin(d,k==1?.575:.342,(k==1?2.664:1.759)+.457*cos(i-2.),
                    .871+i*.092,t+i*3,detail>0?6:2,k==1?IVORY:c.base,k==1?c.base:c.sun,c.edge);
                d.pop();d.pop();
            }
        }
    }
    private static void turnCap(FairPaint d,Coat c,double scale){
        d.scale(scale);
        TurnedMetal.turn(d,5,c.edge,-.06,.527,.331,.36,.721,.12,.992,0);
    }
    private static void face(FairPaint d,int k,double t,int detail){
        var c=COATS[k];
        double f=2/12.;
        bone(d,k,t,f);
        double high=HEIGHTS[k][2],w=width(k,high);
        double eye=k==2?.353:k==0?.212:.279;
        for(int s:SIDE){
            double a=w*s;
            d.push(a*.94,high*.213,.09).yaw(s*1.04);
            oval(d,c.dark,0,0,0,eye*1.328,eye*1.281,.147,8);
            oval(d,c.edge,0,0,.082,eye*1.069,eye*1.079,.159,8);
            oval(d,INK,0,0,.163,eye*.79,eye*.97,.136,8);
            oval(d,IVORY,.221*s*eye,.45*eye,.289,eye*.255,eye*.265,.045,5);
            if(k==0 || k==3)rod(d,c.sun,.074,s*eye,.814*eye,.197,-s*eye*1.779,eye*1.662,.144);
            d.pop();
            if(detail>0){
                // Three layered gill covers flare at each breath.
                d.push(a*1.066,-.062,-.708).yaw(s*1.49);
                for(int i=0;i<3;i++){
                    d.push(-s*(i*.163),0,.128-.113*i).lean(-.137*s);
                    oval(d,i==1?c.edge:i==2?c.dark:c.base,0,0,.052*cos(.27*t),.35,high*.63,.118,7);
                    d.pop();
                }
                d.pop();
            }
        }
        // Each face has a different outline even head on.
        if(k==0){
            d.push(0,-.071,.815).tip(-.032);
            oval(d,0x316978,0,.06,.528,.418,.246,1.511,8);
            oval(d,0xe7faf9,0,.063,1.02,.367,.187,1.186,8);
            rod(d,c.edge,.085,0,.281,.38,0,.194,2.252);
            d.pop();
        }
        if(k==1){
            for(int i=-2;i<=2;i++){
                double r=.196-.035*abs(i);
                oval(d,c.dark,.177*i,high*.926-.061*i*i,0,r*1.243,r*1.381,r*1.287,7);
                oval(d,IVORY,.177*i,high*1.062-.06*i*i,.061,r,r,r,7);
            }
            glint(d,0,1.312*high,.156,.224,FLASH);
        }
        if(k==2){
            for(int j=0;j<3;j++)for(int i=-1;i<=1;i++){
                oval(d,(i+j)%2==0?0xff5522:0xe43222,.316*i,high*(1.023-.134*i*i),.533-.366*j,
                    .463,.457,.423,8);
            }
        }
        if(k==3){
            d.push(0,.816,.338).tip(-.629);
            oval(d,c.dark,0,0,0,.682,.37,.51,9);
            glint(d,0,.043,.513,.338,c.edge);
            for(int s:SIDE){
                d.push(s*.297,0,-.209).lean(-.317*s);
                fin(d,.512,1.947,.84,t+6*s,7,c.fire,c.dark,c.edge);
                d.pop();
            }
            d.pop();
        }
        d.pop();
        bone(d,k,t,0);
        double w0=HEIGHTS[k][0],gape=.112+.058*cos(t*.255);
        oval(d,c.dark,0,-.091,.091,w0*1.356,gape,.142,7);
        for(int s:SIDE){
            oval(d,c.fire,0,-.091+s*gape,.162,w0*1.229,.068,.124,7);
            if(k==2)continue;
            var p=d.pos(s*w0*.65,-.097,.126);
            for(int j=1;j<=7;j++){
                double a=j/7.;
                double len=k==3?2.063:k==0?1.286:.895;
                var q=d.pos(s*(w0+a*1.314*len),-.081-len*a*(1.416-a*1.127)+.133*a*sin(t*.134-j),
                    .196+sin(a*4.21)*len);
                d.thread(p,q,.054-a*.034,k==1?IVORY:FLASH);
                p=q;
            }
        }
        d.pop();
    }

    static void draw(FairPaint d,int k,double t,int detail){
        spine(d,k,t,detail);
        face(d,k,t,detail);
        fins(d,k,t,detail);
    }
}
