package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.FerryKnot;
import dev.wildercord.world.sites.oathhold.RailLesson;
import dev.wildercord.world.sites.oathhold.SecondHand;

/** A treadle, two hanging weights, a return drum and four ribbons.
 * The weights drop on the cue for the feet. The shaft turns with
 * them. A low cut sends the shavings curling across the deck. */
final class Counterweights {
    private Counterweights(){}
    static void draw(FairPaint d,RailLesson f,float age,double t,FerryKnot.Round round,SecondHand book,int detail,boolean quiet){
        boolean north=f.side<0,fine=detail>1;
        int dye=north?0xdb3120:0x126398,glass=north?FIRE:JADE;
        var m=f.sample(age);
        double time=age-f.hit;
        double drop=span(time,-15,-7,5,22);
        double load=span(time,-24,-12,-7,2);
        double kick=span(time,-6,-.5,1,9);
        double x=m.x(true)/16,z=m.z(true)/16;
        double spin=drop*4.873-.418*load+.073*sin(t*.194);
        int count=round!=null?round.score():book.best(f.side);
        carriage(d,x,z,kick,dye,fine);
        int n=detail==0?8:16;
        for(int s:SIDE){
            double weight=3.952-drop*2.636+load*.365-.13*kick;
            double cx=2.608*s;
            double axle=5.037;
            // An iron post at each end. The supporting gantry keeps the
            // horizontal shaft out of the committed downswing.
            d.box(s*3.461,2.938,6.344,.267,5.866,.286,OXIDE);
            d.box(s*3.461,.276,6.344,.545,.527,.572,LEAD);
            d.box(s*3.461,4.58,6.344,.321,.192,.362,GOLD);
            beam(d,BRASS,.23,.244,s*3.461,4.22,6.344,s*2.44,5.697,6.344);
            d.push(cx,axle,6.025).lean(s*spin);
            bight(d,.74,dye,n);
            d.pop();
            rod(d,STEEL,.066,cx+s*.732,axle,6.025,cx+s*.732,weight,6.025);
            rod(d,RUSSET,.046,cx+s*.686,axle,5.962,cx+s*.686,weight,5.962);
            d.push(cx+s*.732,weight,6.025).yaw(-s*.2*spin);
            sinker(d,dye,glass,n,fine);
            d.pop();

            if(detail>0)bird(d,f,time,t,s,dye,glass,fine);
            double a=z+.39;
            double anchor=1.29+.19*kick;
            double q=x+s*.367;
            rod(d,STEEL,.087,cx-s*.732,axle,6.025,q,anchor,a);
            rod(d,HONEY,.032,cx-s*.686,axle,5.966,q,anchor,a-.077);
            d.push(x+s*.488,anchor,a).tip(-.37);
            d.box(0,0,0,.19,.267,.306,GOLD);
            d.box(0,0,0,.109,.291,.337,STEEL);
            d.pop();
            if(detail>0)for(int k=0;k<2;k++){
                int ribbon=k+(s>0?2:0);
                double pull=clamp(count-ribbon,0,1);
                d.push(s*(1.503+k*.595),4.774,5.825).lean(s*(.184*kick+.059*sin(t*.128+k)));
                ribbon(d,pull>0?HONEY:dye,pull,t+k*14,glass);
                d.pop();
            }
            d.push(s*4.441,5.321,3).yaw(s<0?PI*.5:-PI*.5).scale(.63);
            standard(d,dye,t+s*7,north,fine);
            d.pop();
        }
        d.box(0,5.82,6.343,7.212,.24,.275,OXIDE);
        d.box(0,5.936,6.343,7.337,.043,.282,GOLD);
        d.box(0,5.013,6.175,6.73,.18,.18,STEEL);
        d.push(0,5.08,5.969).lean(-spin*.663);
        bight(d,.667,glass,n);
        d.pop();
        if(detail==0)return;
        flower(d,glass,dye,t,round!=null,load);
        if(time>=-3 && time<13 && !quiet)
            shavings(d,f,time,glass,fine);
    }
    /** The two little pilots show the footwork before the blade
     * leaves the shoulder. Each brass bird rides a folding arm. */
    private static void bird(FairPaint d,RailLesson form,double time,double t,int s,int dye,int jewel,boolean fine){
        boolean duck=form.action==RailLesson.Cut.DUCK,jump=form.action==RailLesson.Cut.JUMP;
        double wake=span(time,-16,-12,2,12);
        double n=span(time,-14,-7,3,14);
        double spring=span(time,-18,-15,-14,-9);
        double x=s*(1.929+(form.side>0?1.141*n:0));
        double y=1.585+sin(t*.079)*.027+(duck?-.81*n:jump?1.38*n-.215*spring:.228*sin(n*PI));
        double z=4.798;
        double wing=sin(time*1.14)*.526*wake+(jump?.42:-.18);
        double a=s*3.401;
        rod(d,LEAD,.103,a,1.534,6.012,x,1.534,5.395);
        rod(d,BRASS,.054,x,1.534,5.395,x,y,5.395);
        rod(d,BRASS,.054,x,y,5.395,x,y,z);
        d.push(x,y,z).lean(s*(.073+n*(form.side>0?.468:0))).yaw(-s*(.356-.986*n));
        d.tip(duck?-.8*n:jump?.531*n:.08*spring);
        d.box(0,.015,.18,.394,.461,.61,INDIGO);
        d.box(0,-.06,.024,.379,.333,.51,dye);
        d.box(0,-.02,-.161,.312,.331,.238,wake>.3?LIGHT:GOLD);
        d.box(0,.248,-.106,.441,.373,.393,jewel);
        d.box(0,.195,-.184,.467,.185,.284,LEAD);
        d.box(0,.108,-.32,.153,.084,.441,GOLD);
        d.box(0,.066,-.414,.091,.044,.278,RIM);
        for(int h:SIDE){
            d.box(h*.161,.214,-.332,.083,.089,.036,LIGHT);
            d.box(h*.172,.371,-.04,.169,.171,.267,INDIGO);
            d.push(h*.196,.093,.17).lean(h*(-.723+wake*.67+wing));
            for(int k=0;k<3;k++){
                double length=.224+.083*k+.071*wake;
                d.box(h*length*.5,-.029*k,.131*k,length,.105,.147,k==1?jewel:SKY);
                d.box(h*length,-.029*k,.131*k,.143,.102,.128,k==2?dye:LIGHT);
            }
            d.pop();
            if(fine){
                d.push(h*.091,.036,.435).lean(h*.135);
                d.box(0,.03,0,.135,.122,.444,SKY);
                d.box(0,.03,.214,.113,.129,.111,WHITE_CREST);
                d.pop();
            }
        }
        d.pop();
    }
    private static final int WHITE_CREST=0xfffaea;
    private static void carriage(FairPaint d,double x,double z,double kick,int dye,boolean fine){
        for(int s:SIDE){
            d.box(.526*s,.023,4.417,.065,.047,4.026,BRASS);
            d.box(.491*s,.028,4.417,.028,.032,4.024,LIGHT);
        }
        d.push(x,0,z);
        d.box(0,.043,0,1.464,.083,1.092,LEAD);
        d.box(0,.088,0,1.393,.024,.982,dye);
        d.box(0,.101,0,1.182,.009,.917,RUSSET);
        for(int s:SIDE){
            d.box(s*.683,.114,0,.066,.061,1.16,HONEY);
            d.box(0,.061,.547*s,1.484,.03,.066,GOLD);
            if(fine)for(int i=-2;i<=2;i++)d.box(.716*s,.113,i*.24,.079,.052,.058,STEEL);
            beam(d,OXIDE,.118,.132,s*.566,.087,.459,s*.472,1.302+.189*kick,.39);
        }
        d.pop();
    }
    private static void bight(FairPaint d,double r,int dye,int n){
        d.push(0,0,0).scale(r);
        halo(d,1,.141,n);
        d.push(0,0,.01).tip(PI*.5);
        turn(d,n,LEAD,-.201,.084,-.16,.29,.135,.29,.182,.169,.182,0);
        rim(d,-.16,.246,.074,.033,BRASS,n);
        d.pop();
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI*.25);
            d.box(0,.605,0,.147,.766,.106,i%2==0?dye:OXIDE);
            d.box(.034,.613,-.061,.039,.686,.031,HONEY);
            d.box(0,1.043,0,.207,.154,.19,RIM);
            d.box(0,1.078,-.066,.126,.116,.102,GOLD);
            d.pop();
        }
        d.box(0,0,-.201,.19,.19,.087,LIGHT);
        d.pop();
    }
    private static void sinker(FairPaint d,int dye,int jewel,int n,boolean fine){
        turn(d,n,LEAD,-.651,.01,-.539,.212,-.244,.349,-.112,.348,.147,.061,.173,0);
        rim(d,-.151,.366,.12,.037,GOLD,n);
        rim(d,-.493,.261,.106,.024,dye,n);
        rim(d,-.343,.337,.073,.015,jewel,n);
        rim(d,.047,.188,.078,.028,HONEY,n);
        if(fine)for(int i=0;i<6;i++){
            d.push(0,0,0).yaw(i*PI/3);
            d.box(0,-.313,.325,.062,.234,.061,BRASS);
            d.pop();
        }
        tassel(d,dye,0,-.588,0,.481,.119);
    }
    private static void ribbon(FairPaint d,int silk,double pull,double t,int gem){
        d.box(0,0,0,.532,.09,.107,BRASS);
        for(int i=0;i<6;i++){
            double sway=.11*sin(t*.106-i*.52);
            d.push(sway*(i/6.),-.14-.252*i,.07*i*sin(t*.084-i*.079)).lean(sway*.7);
            d.box(0,0,0,.375,.274,.058,i==0 || i==5?RIM:silk);
            for(int s:SIDE)d.box(s*.154,0,0,.037,.277,.089,i==0?HONEY:LIGHT);
            if(i==2){
                d.box(0,0,-.064,.236,.247,.084,LEAD);
                d.box(0,0,-.127,.135,.142,.056,pull>.4?gem:BRASS);
            }
            d.pop();
        }
    }
    private static void flower(FairPaint d,int jewel,int dye,double t,boolean active,double load){
        d.push(0,.013,0);
        d.patch(0,.001,0,.91,.91,LEAD);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            d.box(0,.004,.293,.071,.009,.301,i%2==0?dye:GOLD);
            d.box(0,.011,.334,.093,.012,.111,active?jewel:BRASS);
            d.pop();
        }
        turn(d,12,active?LIGHT:jewel,0,.121,.023,.153,.027,.067,.027,0);
        for(int s:SIDE){
            d.box(s*.138,.015,.653,.112,.024,.26,HONEY);
            d.box(s*.138,.018,.736,.082,.024,.071,LIGHT);
            d.push(s*.194,.016,-.107).yaw(.213*s);
            d.box(0,.011,0,.121,.019,.213,GOLD);
            d.box(0,.011,-.192,.123,.018,.092,LIGHT);
            d.pop();
        }
        d.pop();
        for(int s:SIDE)for(int i=0;i<4;i++){
            double y=1.737-.267*i;
            d.push(2.507*s,y,5.917).scale(.36);
            if(active && i<=round(load*3))glint(d,0,0,0,.516+sin(t*.41+i)*.13,LIGHT);
            d.pop();
        }
    }
    private static void shavings(FairPaint d,RailLesson f,double t,int gem,boolean fine){
        int count=fine?24:12;
        boolean over=f.action==RailLesson.Cut.DUCK;
        for(int i=0;i<count;i++){
            double age=t+2-((i*7)%5)*.861;
            if(age<0 || age>10)continue;
            double p=age/10;
            int s=(i%2==0?1:-1);
            double r=1.277+(i%4)*.437;
            double x=s*r*(.47+.621*p);
            double z=.545+i%7*.296-.925*p;
            double y=over?1.4+.411*(1-p):.076;
            double lift=sin(PI*p)*(.199+(i%3)*.171);
            d.push(x,y+lift,z).lean(-s*(.41+2.23*p)).tip(p*1.656);
            d.box(0,0,0,.031,.115*(1-p)+.037,.016,i%5==0?gem:i%2==0?GOLD:SILK);
            d.pop();
        }
    }
}