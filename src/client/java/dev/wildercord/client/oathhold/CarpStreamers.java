package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Open at the mouth, painted on both sides. Every scale, whisker
 * and seam uses the same travelling wave as its patch of cloth. */
final class CarpStreamers {
    private static final int IVORY=0xfff8da,INK=0x17132d;
    private static final double TAU=PI*2;
    private static final int[] SIDES={1,-1};
    private final FairPaint d;
    private final double t,phase,breath,size;
    private final int base,light,shade,fin,gild;
    private final boolean near;

    static void fly(FairPaint d,double t,boolean close){
        new CarpStreamers(d,t,true,close).fly();
        new CarpStreamers(d,t,false,close).fly();
    }

    /** The silk and scales on a personal line bend just like the
     * big fish above the loft. The wind holds the head above the player. */
    static void carried(FairPaint d,double time,KitePose f,double height,boolean detailed){
        var fish=new CarpStreamers(d,time*1.45,f.sun(),detailed,.209);
        var grip=d.pos(f.x(),f.y(),f.z());
        double x=.811+.281*sin(fish.phase),y=height+.125*cos(fish.phase),z=-.51+.176*sin(fish.t);
        double arc=.361+.269*sin(fish.phase*.8);
        d.push(x*f.side(),y,z).yaw(f.side()>0?arc-PI:-arc)
            .lean(.083+.081*sin(fish.phase)).scale(fish.size);
        for(int s:SIDES)d.thread(grip,fish.skin(.09,s*.982,0),.017,IVORY);
        fish.paint();
        d.pop();
    }
    private CarpStreamers(FairPaint paint,double now,boolean red,boolean close){
        this(paint,now,red,close,red?1.04:.801);
    }
    private CarpStreamers(FairPaint paint,double now,boolean red,boolean close,double multiplier){
        d=paint;
        t=now*TAU/120;
        phase=t+(red?0:1.1);
        breath=sin(phase*.6);
        size=multiplier;
        base=red?0xef4511:0x154bb9;
        light=red?0xff8b18:0x40adff;
        shade=red?0x8d1331:0x172573;
        fin=red?0xffcf37:0x5de9fa;
        gild=red?0xffb02b:0xffc343;
        near=close;
    }

    private void fly(){
        boolean red=size>1;
        double u=red?-17:-20, h=red?36.79:29.96, v=red?14.56:12.978;
        double anchor=red?-20:-24;
        double height=red?22.138:18.25;
        if(red){
            d.box(anchor,height,7.969,.181,.225,4.21,DARK);
            d.box(anchor,height,9.833,.27,.283,.171,GOLD);
            d.line(anchor,20.321,6,anchor,22.114,9.346,.091,COPPER);
        }
        var fixed=d.pos(anchor,height,red?9.833:8);
        var nose=d.pos(u-.45,h+.54*sin(phase),v+.56*breath);
        var knot=new Vector3f(nose).lerp(fixed,.178f);
        d.thread(fixed,knot,.043,0xc08a46);
        d.thread(new Vector3f(fixed).add(0,.043F,0),knot,.024,IVORY);
        d.push(u,h+.54*sin(phase),v+.56*breath).yaw(-.117+.091*sin(phase*.8))
            .lean(.083+.107*sin(phase*.6)).tip(.12*cos(phase)).scale(size);
        for(int i=0;i<3;i++)d.thread(knot,skin(0,TAU*i/3,0),.035*size,IVORY);
        paint();
        d.pop();
    }

    private void paint(){
        body();
        face();
        if(near)scales();
        fins();
        tails();
    }

    private double radius(double x){
        double k=clamp(x/11,0,1);
        return (1.046+.648*sin(PI*pow(k,.86))-.448*k-.092*k*k)
            *(1+.026*sin(phase*2-.97*x));
    }
    private double yc(double x){
        return x*(.044*sin(phase*1.4-.51*x)+.011*cos(2*phase-.77*x));
    }
    private double zc(double x){
        return x*(.104*sin(phase-.421*x)+.033*sin(phase*1.8-.72*x+.74));
    }
    private Vector3f skin(double x,double a,double dr){
        double r=radius(x)+dr;
        return d.pos(x,yc(x)+r*sin(a),zc(x)+r*cos(a));
    }

    private void body(){
        int n=near?24:16;
        // Separate inner liner, with the thread visible along the open lip.
        double x0=0;
        for(int j=0;j<=25;j++){
            double x=j==0?.183:j==1?.31:j==2?.412:(j-2)*10.588/23+.412;
            int color=j==0?IVORY:j==1?gild:j==2?shade:j==9?IVORY:j==10?gild:base;
            for(int k=0;k<n;k++){
                double a=TAU*k/n,b=TAU*(k+1)/n;
                int pigment=sin(a)<-.76 && j>3 && j!=9?IVORY:
                    sin(a)>.668 && j>2 && j!=9?light:color;
                int dye=tone(pigment,(int)(220+34*sin(a+.27)));
                var p=skin(x0,a,0);
                var q=skin(x,a,0);
                var r=skin(x,b,0);
                var s=skin(x0,b,0);
                d.panel(p,q,r,s,dye);
                // Cutout draws backfaces too. The liner sits inside the skin,
                // otherwise its darker colour wins the depth test from outside.
                if(near && (j<10 || j>18)){
                    var pa=skin(x0,a,-.041);
                    var pb=skin(x0,b,-.041);
                    var qa=skin(x,a,-.041);
                    var qb=skin(x,b,-.041);
                    d.panel(pa,pb,qb,qa,j<2?IVORY:j<6?tone(shade,199):tone(shade,127));
                    if(j==0)d.panel(p,s,pb,pa,gild);
                    if(j==25)d.panel(q,qa,qb,r,gild);
                }
                if(j==0){
                    d.thread(p,s,.081*size,gild);
                    d.thread(q,r,.045*size,shade);
                }
            }
            x0=x;
        }
    }

    // Overlapping half-moons. Shift every other row by half a tile.
    private void scales(){
        for(int j=0;j<8;j++){
            double x=4.01+j*.83;
            int n=10;
            for(int i=0;i<n;i++){
                double a=(i+.5*(j&1))*TAU/n;
                if(sin(a)<-.87)continue;
                int fill=(i+j*2)%4==0?light:(i+j)%3==0?shade:base;
                if(sin(a)>.7)fill=light;
                var point=skin(x-.15,a,.045);
                var prior=skin(x-.18,a-.35,.055);
                for(int k=1;k<=8;k++){
                    double t=PI*k/8;
                    var next=skin(x-.18+.946*sin(t),a-.35*cos(t),.06);
                    d.panel(point,prior,next,point,fill);
                    d.thread(prior,next,.066*size,IVORY);
                    prior=next;
                }
                d.thread(skin(x,a-.074,.075),skin(x+.298,a+.018,.075),.044*size,gild);
            }
        }
    }

    private void face(){
        for(int s:SIDES){
            double x=1.877,a=s==1?.09:PI-.09;
            double r=radius(x);
            d.push(x,yc(x)+r*sin(a),zc(x)+r*cos(a)).yaw(s==1?0:PI).tip(-.09*s);
            d.tip(PI*.5);
            turn(d,24,shade,-.248,.45,-.081,.68,.026,.7);
            turn(d,24,gild,.026,.703,.106,.667,.108,.55);
            turn(d,24,IVORY,.108,.55,.139,.533,.141,.321);
            turn(d,24,INK,.141,.35,.189,.304,.191,0);
            d.box(-.13*s,.198,-.1,.152,.07,.138,IVORY);
            d.box(.143*s,.197,.072,.076,.046,.07,gild);
            d.pop();

            var last=skin(.19,a-.33*s,.012);
            for(int k=1;k<=14;k++){
                double l=k/14.;
                var end=skin(.19+l*3.33,a-(.33+.44*sin(l*PI)+.06*sin(phase+5*l))*s,.053+l*.21);
                d.thread(last,end,(.068-.041*l)*size,gild);
                last=end;
            }
            if(near)for(int i=0;i<3;i++){
                double angle=a+s*(.563+i*.15);
                d.thread(skin(2.48,angle,.036),skin(3.18-.113*i,angle-.16*s,.033),.065*size,IVORY);
            }
        }
    }

    private void fins(){
        for(int f=0;f<3;f++){
            double a=f==0?PI/2:f==1?-.379:PI+.379;
            double x=f==0?4.1:3.49;
            var prev=skin(x,a,.015);
            var stem=prev;
            for(int i=1;i<=12;i++){
                double l=i/12.,j=x+l*(f==0?4.9:2.571);
                var foot=skin(j,a,.0);
                double flex=.20*sin(phase*2-j);
                double ray=f==0?pow(sin(l*PI),.735)*(.71+.18*sin(l*PI*6)):
                    (1.3+flex)*pow(sin(l*PI),.67);
                var tip=skin(j+.83*ray,a+flex*ray,ray);
                int pigment=i%3==0?fin:i%3==1?light:base;
                cloth(stem,foot,tip,prev,pigment);
                d.thread(prev,tip,.045*size,gild);
                prev=tip;stem=foot;
            }
        }
    }

    private void cloth(Vector3f a,Vector3f b,Vector3f c,Vector3f e,int color){
        d.panel(a,b,c,e,color);
    }
    private void tails(){
        for(int i=0;i<5;i++){
            double s=(i-2)*.5;
            double reach=4.4+.67*cos(PI*i*.5);
            double angle=asin(s);
            var a=skin(10.75,angle,.018);
            var b=skin(10.75,PI-angle,.018);
            int color=switch(i){case 0,4->fin;case 1,3->base;default->IVORY;};
            for(int j=1;j<=20;j++){
                double p=j/20d,u=10.75+reach*p;
                double y=yc(u)+s*(.525+1.183*p)+p*.387*cos(phase*1.41-u*.84+i*.37);
                double v=zc(u)+p*.49*sin(phase*2+i+u);
                double h=(.218+.176*sin(p*PI))*(1-.78*p*p);
                var c=d.pos(u,y-h,v-h*.46);
                var f=d.pos(u,y+h,v+h*.46);
                cloth(a,b,c,f,color);
                d.thread(a,f,.037*size,i%2==0?gild:IVORY);
                a=f;b=c;
            }
        }
    }
}
