package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.CloisterView.*;

/** Each peg stays on the rope. A travelling fold reaches the loose
 * edge last. The other cloister dries the fresh impressions in pairs. */
final class DryingLine {
    private DryingLine(){}
    private static final int[] BOTH={-1,1};
    private static double fall(double x){return 4.547-.486*sin(PI*x/9);}
    private static Vector3f fold(FairPaint d,double u,double v,double height,double t){
        double ripple=sin(t*.057-u*2.304-v*1.14)+sin(t*.114+u*.738-v*2.811)*.58;
        double flounce=.166*cos(5.852*u-.411*v)+v*.327*ripple;
        return d.pos(u+.119*v*sin(.091*t-u),fall(u)-height*v+.196*v*abs(flounce),v*(.307+flounce));
    }
    static void show(FairPaint d,int at,boolean east,double t,boolean near){
        d.push(at,0,7);
        for(int i=0;i<18;i++){
            double x=.5*i;
            d.line(x,fall(x),0,x+.5,fall(x+.5),0,.034,OAK);
        }
        int n=east?4:6;
        double size=(8.27-.187*n)/n;
        for(int i=0;i<n;i++){
            double x=.469+i*(size+.187);
            double h=east?(i%3==1?2.236:i==2?1.421:1.936):1.44;
            int paint=east?(i==2?0xb4d5f7:MILK):WAX;
            for(int k=0;k<2;k++){
                double a=x+.065+k*(size-.13);
                d.push(a,fall(a)+.057,0).lean(-.083+k*.175);
                d.box(0,0,0,.073,.295,.143,COPPER);
                d.box(0,.083,-.09,.067,.141,.067,ASH);
                d.pop();
            }
            int across=near?8:4;
            double wind=t+at*3+i*5;
            for(int j=0;j<across;j++){
                double u=x+size*j/across,r=x+size*(j+1)/across;
                double v=0;
                var a=fold(d,u,0,h,wind);
                var b=fold(d,r,0,h,wind);
                int shade=(int)(223+28*sin((u+r)*2.417+t*.043));
                for(int row=0;row<6;row++){
                    v=switch(row){case 0->.233;case 1->.483;case 2->.76;case 3->.882;case 4->.927;default->1;};
                    var c=fold(d,r,v,h,wind);
                    var e=fold(d,u,v,h,wind);
                    int color=row==4?(east?(i%2==0?BLUE:RED):TRIM):paint;
                    d.panel(e,c,b,a,tone(color,shade));
                    d.panel(new Vector3f(a).add(0,0,-.012F),new Vector3f(b).add(0,0,-.012F),
                        new Vector3f(c).add(0,0,-.012F),new Vector3f(e).add(0,0,-.012F),tone(color,shade));
                    a=e;b=c;
                }
                if(!east && near && j>=1 && j<across-1)for(int sub=0;sub<6;sub++){
                    double y=.219+sub*.086;
                    if((j==across-2 || j==1) && sub%3==0)continue;
                    var c=fold(d,u,y,h,wind);
                    var e=fold(d,r,y,h,wind);
                    d.thread(c,e,sub==0?.022:.011,sub==0?RED:OXIDE);
                }
            }
        }
        d.pop();
    }
    static void honey(FairPaint d,double t,boolean night){
        d.push(31,2,-3);
        turn(d,10,MILK,0,.171,.022,.22,.386,.272,.477,.167,.529,.156,.532,0);
        rim(d,.269,.264,.182,.01,ASH,10);
        rim(d,.47,.184,.054,.01,RUSSET,10);
        turn(d,10,GOLD,.512,.155,.55,.141,.588,0);
        d.box(0,.259,.279,.117,.147,.026,WAX);
        d.pop();
        for(int i=0;i<3;i++){
            double x=27+4*i;
            d.push(x,2,-5.461);
            d.box(0,.31,0,.643,.12,.067,BLACK);
            d.box(0,.236,.098,.654,.063,.31,OAK);
            for(int j=0;j<4;j++){
                double a=t+j*37+i*61;
                double q=(a%232)/232;
                if(night)break;
                double f=span(q,.058,.373,.644,.941);
                double fly=sin(PI*f);
                double v=.231+f*(10.647+j*.386);
                double u=(j-1.5)*.859*f+sin(q*PI*2)*.879*fly;
                double y=.416+.839*f+.714*sin(q*PI)+.057*sin(a*.23)+fly*(.81+.242*cos(q*PI*8));
                d.push(u,y,v).yaw(q<.5?.12:PI-.09).lean(sin(q*PI*12)*.23);
                d.box(0,.005,-.021,.16,.143,.178,0xe48b13);
                d.box(0,0,.083,.156,.148,.086,BLACK);
                d.box(0,0,-.072,.169,.155,.044,BLACK);
                d.box(0,-.006,.114,.136,.106,.061,GOLD);
                for(int s:BOTH){
                    d.box(.058*s,.012,.146,.053,.06,.025,BLACK);
                    d.box(.058*s,.029,.162,.027,.022,.014,MILK);
                    d.line(.036*s,.041,.109,.091*s,.109,.146,.011,DARK);
                    d.push(.05*s,.062,-.016).lean(s*(.473+.736*cos(a*1.62)));
                    d.box(.091*s,0,0,.181,.019,.107,0xb3edfc);
                    d.box(.149*s,.007,.048,.046,.019,.026,MILK);
                    d.pop();
                }
                d.pop();
            }
            d.pop();
        }
    }

    static void type(FairPaint d,double t){
        for(int i:new int[]{-33,-27}){
            double phase=(t+5000+i*73)%152;
            double drop=span(phase,6,57,71,118);
            d.push(i,2.022,-6);
            d.box(0,.052,0,1.165,.086,.876,MILK);
            for(int k=0;k<5;k++)d.box(0,.096,k*.122-.244,.763-k*.049,.016,.035,k==0?RED:BLACK);
            d.push(0,.936-drop*.723,0);
            d.box(0,0,0,1.139,.184,.86,OXIDE);
            d.box(0,.067,0,1.214,.128,.873,COPPER);
            d.box(0,1.181,0,.253,2.243,.261,STEEL);
            for(int j=0;j<14;j++)d.box(0,j*.143+.187,0,.37,.053,.39,ASH);
            d.pop();
            d.push(0,1.52,.806).lean(drop*PI*2);
            for(int j=0;j<6;j++){
                d.lean(PI/3);
                d.box(0,.287,0,.053,.573,.061,ASH);
                d.box(0,.576,0,.709,.054,.089,COPPER);
                if(j==0)d.box(0,.596,.161,.123,.124,.417,GOLD);
            }
            d.pop();d.pop();
        }
    }
}
