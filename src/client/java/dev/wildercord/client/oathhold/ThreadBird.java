package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.LanternPets.*;

/** Bobbin's outer flight feathers fold just after the wing beats.
 * The needle is gripped under the chest. The loose thread trails
 * from the reel, swinging on the same pin as the little feet. */
final class ThreadBird {
    private ThreadBird(){}
    static final int ROSE=0xf20e38, HOT=0xff521e, SUN=0xff9d15, PLUM=0x882365;
    static void draw(FairPaint d,double t,int k,double greet){
        double beat=.253*t;
        double rise=.084*sin(beat-.52);
        d.push(0,rise,0).tip(-.058+.088*cos(beat)+.116*greet);

        for(int i=-1;i<2;i++){
            double w=t*.114+i*.72;
            d.push(.081*i,.027,-.375).yaw(PI*.5-.432*i);
            double u=.828-.403*i+.21*cos(w);
            double v=.096*sin(w-.46);
            double lift=-.397+i*.259;
            stem(d,i==0?ROSE:i>0?0xcf1548:VERMILION,.318,6,
                -.024,.014,0,.087,
                .324,-.221,i*.102,.099,
                .877,lift+.116*sin(w),.10*i,.104,
                1.182,lift+.076+.206*sin(w-.71),.178*i,.153,
                1.504-.167*i,lift+.168+.24*sin(w-1.2),.247*i,.102,
                1.789+.151*u,lift-.19+.39*sin(w-1.67),.173*i+v,.003);
            if(k>0){
                bend(d,i==0?CORAL:0xff8d25,.022,.532,lift*.641,.108*i+.02,.87,lift+.186*sin(w)+.022,.11*i+.048,
                    1.182,lift+.076+.206*sin(w-.71),.178*i+.051,1.49-.167*i,lift+.168+.24*sin(w-1.2),.247*i+.024);
                d.push(1.18,lift+.081+.19*sin(w-.74),.23*i+.044).scale(.089);
                jewel(d,0,0,0,1,.76,SUN,ROSE);
                d.pop();
            }
            d.pop();
        }
        d.push(0,.061,-.075).tip(PI*.5+.198);
        turn(d,8,WINE,-.764,0,-.415,.256,.193,.35,.422,.249,.526,0);
        d.pop();
        oval(d,ROSE,0,.186,.021,.356,.319,.478,8);

        for(int side:PAIR){
            d.push(.22*side,.129,.027).scale(side,1,1);
            d.lean(.084+.36*cos(beat));
            d.yaw(.079+.082*sin(beat));
            wing(d,k,beat);
            d.pop();
        }
        d.push(0,-.034,.258).tip(-.18);
        heart(d,t,.231,k);
        d.pop();
        d.push(0,.437,.394).yaw(.266*sin(t*.051)+greet*.224).lean(.112*greet);
        gem(d,ROSE,0,0,0,.351,.317,.34);
        gem(d,SILK,0,-.14,.032,.313,.158,.348);
        for(int s:PAIR){
            d.push(0,.02,0).scale(s,1,1);
            for(int j=0;j<2;j++)
                leaf(d,j==1?HOT:CLARET,0xffb338,.199,j*.106-.062,.13,.501,.128*j-.079,-.388,.227,.326,k);
            d.push(.219,.018,.289).yaw(.679).lean(.081);
            eye(d,t,.089,WINE,k);
            d.pop();
            rod(d,WINE,.024,.164,.126,.315,.298,.151,.241);
            d.pop();
        }
        for(int j=-1;j<2;j++){
            double x=j*.198,y=.491-abs(j)*.055+.021*sin(t*.133+j),z=-.169+.03*j;
            rod(d,AMBER,.032,.012,.261,-.007,x,y,z);
            d.push(x,y,z).lean(.743).yaw(.38);
            d.box(0,0,0,.093,.116,.106,SUN);d.pop();
        }
        if(k>0)for(int i=-1;i<=1;i++)
            leaf(d,CLARET,GILT,.119*i,.147,-.281,.206*i,-.206,-.413,.178,.194,0);
        d.push(0,-.042,.304).tip(PI*.5+.07);
        turn(d,5,SUN,-.037,.136,.121,.11,.237,0);
        d.pop();
        d.pop();
        reel(d,t,k);
        d.pop();
    }

    private static void wing(FairPaint d,int k,double beat){
        d.push(.483,.123,-.036).lean(-.106+.245*sin(beat+.731));
        for(int i=0;i<6;i++){
            double a=.407-.134*i+.061*cos(beat-.302*i);
            double len=1.246-.096*i;
            d.push(-.139-i*.038,.116-i*.028,-.047*i).lean(a);
            leaf(d,i==0?ROSE:i==1?HOT:SUN,0xffc934,0,0,0,len,.031-i*.083,-.193,.429-.016*i,-.316,k);
            if(i<4)leaf(d,i<2?CLARET:0xe14511,GILT,-.119,-.046,.021,.53,.043-.091*i,-.019,.251,-.12,k);
            d.pop();
        }
        d.pop();
        leaf(d,PLUM,GOLD,-.009,-.015,0,.736,.296,-.081,.431,.335,k);
        for(int i=0;i<4;i++)
            leaf(d,i==0?ROSE:0x852064,0xff8126,.109+i*.09,.077+i*.034,.033,
                .174+i*.153,-.25+.059*i,-.078,.181,.31,k);
        stem(d,AMBER,.66,5,-.031,0,.093,.024,.297,.087,.083,.053,.618,.261,.11,.097,
            .827,.386,.068,.055,.99,.478,.017,0);
        if(k>0){
            d.push(.641,.241,.192).scale(.078);
            jewel(d,0,0,0,1,1,LIT,0xff7900);d.pop();
        }
    }
    private static void reel(FairPaint d,double t,int k){
        d.push(0,-.163,.014).tip(.217*sin(t*.114)+.216);
        for(int s:PAIR){
            rod(d,OXIDE,.046,s*.102,0,0,s*.112,-.139,.159);
            d.box(s*.116,-.159,.176,.107,.089,.15,AMBER);
        }
        d.push(0,-.166,.184).lean(-PI*.5).yaw(.82);
        turn(d,5,GOLD,-.376,.021,.193,.024,.458,0);
        d.pop();
        d.push(0,-.328,.151).lean(PI*.5);
        turn(d,8,CLARET,-.186,.1,.186,.1);
        for(int i:PAIR){
            rod(d,OXIDE,.021,.015,i*.139,0,.157,i*.139,.02);
            d.push(0,.181*i,0).scale(1,i,1);
            turn(d,8,AMBER,-.023,.095,-.014,.14,.024,.142,.037,.056,.037,0);
            d.pop();
        }
        if(k>0)for(int i=-3;i<=3;i++)rim(d,.041*i,.112,.039,.013,i%2==0?ROSE:VERMILION,7);
        d.pop();
        if(k>0)bend(d,ROSE,.018,-.102,-.357,.269,-.266,-.421,.203,-.316,-.54,.132,
            -.202+.099*sin(t*.167),-.649,.086,-.113,-.61,-.034);
        d.pop();
    }
}
