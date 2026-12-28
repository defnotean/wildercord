package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** Silk over bent ribs. The head is rigid. Each section behind the
 * last suspension eye turns a little later than the previous one. */
final class FishLantern {
    private FishLantern(){}
    private static final int BONE=0xffefae, SUN=0xffc95c, BLACK=0x160d24, RED=0xe73426,
        WINE=0x89132a, WHITE=0xfffada, INK=0x391833;
    private record Silk(int back,int cheek,int edge,int tail,int fin,int keel){}
    private static final Silk[] STOCK={
        new Silk(0x32152c,0xff7e29,0xffc64d,0xf4472b,0xffbf44,0xb82c21),
        new Silk(0x043c4d,0x40c3a0,0xf6e279,0x3ca792,0xf3f3b6,0x085d63),
        new Silk(0xb23e26,0xffba27,0xfff586,0xf98120,0xfbee8d,0xdb5121),
        new Silk(0x332251,0xb372c2,0xffcb85,0xcf3d79,0xffba9c,0x792f69)
    };
    private static final double[] X={-1.84,-1.731,-1.537,-1.311,-1.048,-.81,-.56,-.302,0,.28,.55,.84,1.08,1.33,1.51,1.68};
    private static final double[] H={.246,.425,.588,.708,.776,.814,.83,.81,.757,.671,.554,.428,.314,.24,.207,.177};
    private static final double[] Y={0,-.011,-.018,-.015,0,.021,.031,.039,.057,.084,.112,.151,.207,.267,.346,.472};
    private static double swing(double t,double x){
        double a=max(0,x-.37);
        return .074*a*a*sin(t*.075-a*1.94);
    }
    private static Vector3f point(FairPaint d,double t,int i,double a,double offset){
        double r=H[i]+offset,x=X[i];
        return d.pos(x,Y[i]+r*sin(a),.881*r*cos(a)+swing(t,x));
    }
    static void shape(FairPaint d,int index,double t,int detail){
        var colors=STOCK[index];
        int n=detail==2?24:detail==1?16:10;
        var first=new Vector3f[n];
        var next=new Vector3f[n];
        // The pale paper belly faces the street.
        for(int i=0;i<X.length;i++){
            for(int j=0;j<n;j++)next[j]=point(d,t,i,2*PI*j/n,0);
            if(i>0)for(int j=0;j<n;j++){
                int m=(j+1)%n;
                double a=2*PI*(j+.5)/n;
                double high=sin(a);
                int color=high<-.738?BONE:high<-.462?colors.edge:i<=5?colors.cheek:colors.back;
                if(i==1 && high>-.64)color=colors.tail;
                if(i==5 && high>-.51)color=colors.keel;
                int shade=(int)min(255,227+22*sin(a+.84)+13*sin(a*7+i*.15));
                d.panel(first[j],next[j],next[m],first[m],tone(color,shade));
                if(detail>0 && (i<6 || i%2==0)){
                    var p=point(d,t,i,a-PI/n,.005);
                    var q=point(d,t,i,a+PI/n,.005);
                    d.thread(p,q,i==5?.024:.009,high<-.44?0xe19b48:colors.keel);
                }
            }
            var swap=first; first=next; next=swap;
        }
        // The trailing edges overlap like roof tiles. Shorten each
        // arc with the taper of the body instead of shrinking the tip.
        int rows=detail==2?10:7;
        for(int j=0;j<rows;j++){
            double a=-.53+(PI+1.06)*(j+.5)/rows;
            double delta=(PI+1.06)*.465/rows;
            for(int i=6;i<=14;i++){
                double f=j%2==0?.15:.49;
                double radius=detail==2?.036:.066;
                var lo=point(d,t,i-1,a-delta,radius);
                var mid=point(d,t,i-1,a,radius);
                var hi=point(d,t,i-1,a+delta,radius);
                var l=lo.lerp(point(d,t,i,a-delta,radius),.93F,new Vector3f());
                var m=mid.lerp(point(d,t,i,a,radius),.93F,new Vector3f());
                var r=hi.lerp(point(d,t,i,a+delta,radius),.93F,new Vector3f());
                var tip=point(d,t,i+1,a,radius*.69);
                m.lerp(tip,(float)f);
                l.lerp(lo,(float)(.659-f));
                r.lerp(hi,(float)(.659-f));
                int ink=(i+j)%4==0?colors.fin:colors.cheek;
                if(i==6 || j==0 || j==rows-1)ink=colors.edge;
                d.panel(lo,l,m,mid,ink);
                d.panel(mid,m,r,hi,tone(ink,234));
                if(detail>0){
                    d.thread(l,m,.014,colors.edge);
                    d.thread(m,r,.014,colors.edge);
                }
            }
        }
        // Ribbed dorsal fin. Lower folds touch the back along the whole length.
        for(int i=5;i<14;i++){
            double h=Y[i]+H[i],v=Y[i+1]+H[i+1];
            double r=(14-i)*.032,s=(14-i)*.02;
            var a=d.pos(X[i],h-.078,swing(t,X[i]));
            var b=d.pos(X[i+1],v-.061,swing(t,X[i+1]));
            var c=d.pos(X[i+1]+.151,v+s,swing(t,X[i+1])+.02);
            var e=d.pos(X[i]+.142,h+r,swing(t,X[i])+.01);
            silk(d,colors.fin,a,b,c,e);
            d.thread(e,c,.038,colors.tail);
            if(detail>0)d.thread(a,e,.018,colors.keel);
        }
        for(int side:new int[]{1,-1}){
            d.push(0,0,0).scale(1,1,side);
            // Brass-rimmed glass eye, turned slightly forward.
            d.push(-1.369,.162,.542).yaw(-.461).tip(-.191);
            d.push(0,0,0).tip(PI/2);
            int cut=detail>0?14:8;
            turn(d,cut,colors.keel,-.127,.267,.048,.268,.102,.233);
            rim(d,.108,.237,.123,.045,GOLD,cut);
            turn(d,cut,BLACK,.136,.192,.193,.173,.23,.132,.255,0);
            d.pop();
            if(detail>0){
                d.box(-.058,.076,.241,.073,.067,.021,WHITE);
                d.box(.078,-.047,.251,.029,.034,.014,SUN);
            }
            d.pop();
            fin(d,colors,t,side,detail);
            if(detail>0){
                // Two gilt curls on short lacquered anchors at the mouth.
                double flex=.084*sin(t*.118+side);
                stem(d,GOLD,.867,6,-1.747,-.061,.285,.064,-1.927,-.033,.361,.042,
                    -2.107,.115+flex,.414,.028,-2.269,.172+flex,.496,.025,
                    -2.37,.136+flex,.553,.023,-2.381,.041+flex,.58,.021,-2.296,.043+flex,.58,.012);
                oval(d,colors.tail,-1.751,-.041,.292,.091,.078,.081,6);
            }
            d.pop();
        }
        d.push(-1.832,0,0).lean(PI/2).scale(.846,1,1.118);
        turn(d,12,colors.tail,-.06,.266,.039,.255,.095,.197);
        turn(d,12,BONE,.08,.206,.116,.163,.094,.126);
        turn(d,12,WINE,.094,.131,.089,0);
        d.pop();
        tail(d,colors,t,detail);
        if(detail>0)tassel(d,RED,-1.648,-.379,0,.539,.152*sin(.104*t));
    }
    private static void silk(FairPaint d,int ink,Vector3f a,Vector3f b,Vector3f c,Vector3f e){
        d.panel(a,b,c,e,ink);
        d.panel(e,c,b,a,ink);
    }
    private static void fin(FairPaint d,Silk colors,double t,int side,int detail){
        d.push(-.851,-.35,.537).yaw(-.591+.117*cos(.097*t+side)).tip(.311+.188*sin(.113*t));
        int n=detail>0?7:4;
        for(int j=0;j<n;j++){
            double u=j/(double)n,v=(j+1.)/n;
            var a=d.pos(.162*u,-.019*u,-.062);
            var b=d.pos(.162*v,-.019*v,-.062);
            var c=d.pos(.131+v*.676,-.653+.515*v*v,.216+.165*sin(v*PI));
            var e=d.pos(.131+u*.676,-.653+.515*u*u,.216+.165*sin(u*PI));
            silk(d,j%2==0?colors.fin:colors.edge,a,b,c,e);
            d.thread(c,e,.04,colors.tail);
            d.thread(a,e,j==0?.04:.015,colors.tail);
            if(j==n-1)d.thread(b,c,.033,colors.tail);
        }
        d.pop();
    }
    private static void tail(FairPaint d,Silk colors,double t,int detail){
        int n=detail==2?10:6;
        for(int j=0;j<n;j++){
            double a=j*2./n-1,b=(j+1)*2./n-1;
            double x=1.61;
            var u=d.pos(x,.424+a*.169,swing(t,x));
            var v=d.pos(x,.424+b*.169,swing(t,x));
            int folds=detail>0?4:2;
            for(int k=1;k<=folds;k++){
                double f=k/(double)folds;
                var r=fan(d,t,a,f);
                var s=fan(d,t,b,f);
                silk(d,k==1?colors.fin:j%2==0?colors.tail:brighten(colors.tail,39),u,r,s,v);
                if(j==0 || detail>0)d.thread(u,r,j==0?.039:.012,colors.keel);
                if(j==n-1)d.thread(v,s,.041,colors.keel);
                if(k==folds)d.thread(r,s,.033,colors.edge);
                u=r;v=s;
            }
        }
    }
    private static Vector3f fan(FairPaint d,double t,double v,double f){
        double u=f*(.72+.412*abs(v)-.241*v);
        double x=1.613+u;
        double y=.429+.765*f-.313*f*f+v*(.172+.314*f+.186*f*f);
        return d.pos(x,y,swing(t,x)*.76+.116*f*sin(.121*t+v*2.7));
    }
}
