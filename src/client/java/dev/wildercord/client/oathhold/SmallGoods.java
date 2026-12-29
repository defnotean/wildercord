package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.SignMaker.*;

import dev.wildercord.world.sites.oathhold.OpenHouses;
import static dev.wildercord.client.oathhold.ShopFrame.*;

/** The boards are 3 blocks wide. Leave a space for the working hand
 * at the centre of every counter. The goods sit at either end. */
final class SmallGoods {
    private SmallGoods(){}
    static void show(FairPaint d,OpenHouses h,double t,int k){
        // Keep the centre of each sill below the line from the
        // customer's eyes to the maker's mouth and working hands.
        d.push(-3,2.111,.068).scale(1.011,.512,.789);
        int job=h.job();
        if(h.colour()==1)d.scale(-1,1,1);
        switch(job){
            case 0->bread(d,t,k);
            case 1->dress(d,t,k);
            case 2->roots(d,t,k);
            case 3->TownSamples.iron(d,t,k);
            case 4->TownSamples.toys(d,t,k);
            case 5->TownSamples.paper(d,t,k);
            case 6->Treasures.catchOfDay(d,t,k);
            case 7->Treasures.purse(d,t,k);
            case 8->Treasures.music(d,t,k);
            default->throw new IllegalArgumentException("Unknown window");
        }
        d.pop();
    }

    private static void bread(FairPaint d,double t,int k){
        for(int s:PAIR){
            d.push(.818*s,.006,.096);
            turn(d,9,0xad5223,0,.26,.08,.304,s==1?.135:.25,.39);
            rim(d,.081,.329,.046,.026,EDGE,9);
            rim(d,s==1?.14:.234,.402,.064,.026,COPPER,9);
            if(k>0)for(int j=0;j<9;j++){
                d.push(0,0,0).yaw(j*2*PI/9);
                rod(d,MALT,.046,0,.012,.249,0,s==1?.147:.243,.378);
                d.pop();
            }
            for(int j=-1;j<=1;j++){
                d.push(.167*j,.143,s<0?.134*abs(j):-.097*j);
                if(s<0){
                    d.lean(-.382*j).tip(-.109+.215*j);
                    oval(d,j==0?0xcc5819:0xfa9426,0,.247,0,.113,j==0?.49:.392,.118,7);
                    for(int i=0;i<3;i++)
                        rod(d,LACE,.027,-.079,.285+i*.117,.088,.077,.365+i*.117,.079);
                }else{
                    d.yaw(-.39);
                    oval(d,0xf99929,0,.049+(j==0?.053:0),0,.164,.142,.219,7);
                    if(k>0)for(int i:PAIR)d.box(.044*i,.16+(j==0?.053:0),.061,.033,.061,.184,LACE);
                }
                d.pop();
            }
            d.pop();
        }
        d.push(.012,.079,.479).yaw(.284);
        oval(d,0xc45215,0,0,0,.289,.131,.142,9);
        for(int i=-2;i<3;i++)dot(d,SHELL,i*.083,.089,.066,.033);
        d.pop();
        if(k>0)for(int j=0;j<3;j++){
            double a=t*.022+.319*j;
            double f=a-floor(a);
            double w=.017*sin(f*PI);
            double x=.886+.117*j;
            bend(d,0xffe0bf,w,x,.271+.17*f,.217,x-.042,.322+.176*f,.223,x+.029,.392+.141*f,.201);
        }
    }

    private static void dress(FairPaint d,double t,int k){
        int[] palette={0x6d1e76,0xe63965,0x384080,0x941378};
        for(int i=0;i<4;i++){
            d.push(-.992,.064+.124*i,.089).scale(.741,1,1).yaw(.076+.084*sin(i*2.47));
            d.box(0,0,0,.936,.124,.519,palette[i]);
            d.box(-.097,.009,.249,.706,.046,.042,brighten(palette[i],88));
            d.box(.141,0,.269,.046,.127,.031,SUN);
            d.box(.238,0,.269,.019,.127,.032,CANDLE);
            d.pop();
        }
        d.push(-.773,.493,.347);
        int brocade=0xa01963;
        bend(d,brocade,.095,0,0,-.181,0,-.119,.116,0,-.413,.263,0,-.459,.492);
        for(int i=-1;i<=1;i++){
            d.push(.113*i,-.065,0).tip(.029*i);
            beam(d,brocade,.131,.067,0,.084,-.136,0,-.419,.226);
            d.box(0,-.404,.348,.131,.089,.252,brocade);
            d.box(0,-.537,.496,.099,.024,.06,SUN);
            dot(d,CANDLE,0,-.647,.516,.037);
            beam(d,brocade,.131,.062,0,-.398,.478,.005,-.816,.521+.022*sin(.14*t));
            if(k>0)tassel(d,SUN,0,-.796,.543,.122,sin(.112*t+i)*.179);
            d.pop();
        }
        d.pop();
        d.push(1.065,0,.058).yaw(.311*sin(.038*t));
        turn(d,8,OXIDE,0,.224,.035,.224,.102,.044,.797,.042);
        turn(d,8,0xedb46b,.18,.182,.301,.132,.454,.166,.566,.231,.634,.206,.694,.074,.733,.069);
        turn(d,8,0xcd3456,.185,.211,.297,.151,.474,.19,.531,.236);
        rim(d,.317,.177,.047,.03,SUN,9);
        rim(d,.726,.091,.046,.02,GOLD,8);
        dot(d,SUN,0,.803,0,.079);
        if(k>0){
            for(int s:PAIR)rod(d,0xff9f64,.056,.172*s,.611,.094,0,.438,.213);
            jewel(d,.111,.491,.218,.052,.071,MINT,TEAL);
        }
        d.pop();
        d.push(.216,.122,.461).lean(.057).yaw(-.319).tip(PI/2);
        turn(d,7,0xbf2ada,-.14,0,-.14,.091,.14,.091,.14,0);
        turn(d,7,EDGE,.12,0,.12,.112,.153,.112,.153,0);
        d.box(0,.155,0,.061,.012,.061,MALT);
        for(int i=-1;i<=1;i++)rim(d,.05*i,.096,.018,.012,0xe788ff,7);
        for(int s:PAIR)rim(d,.137*s,.117,.059,.026,EDGE,7);
        d.pop();
    }
    static void bottle(FairPaint d,int ink,double x,double z,double size,double t,int k){
        d.push(x,0,z).scale(size);
        int n=k==0?6:9;
        turn(d,n,ink,.006,0,.013,.21,.106,.288,.446,.285,.589,.145,.821,.141,.833,0);
        rim(d,.101,.294,.053,.028,GOLD,n);
        rim(d,.773,.177,.074,.039,SUN,n);
        turn(d,6,OXIDE,.809,.116,.933,.143,.941,0);
        d.box(-.129,.334,.259,.071,.22,.044,brighten(ink,166));
        d.box(.056,.298,.28,.208,.169,.029,SHELL);
        d.box(.063,.298,.298,.142,.037,.031,JOINT);
        if(k>0){
            double u=t/49;
            dot(d,SNOWCAP,.126,.141+.299*(u-floor(u)),.26,.051);
        }
        d.pop();
    }
    private static void roots(FairPaint d,double t,int k){
        bottle(d,0x9c33c1,-.924,-.009,.716,t,k);
        bottle(d,0xff6736,-1.207,.298,.449,t+15,k);
        bottle(d,0x1dbb86,-.689,.327,.492,t+31,k);
        d.push(.811,0,.04);
        turn(d,9,0xc4aaaf,0,.131,.087,.167,.146,.128,.207,.209,.326,.283,.33,.217,.218,.112,.221,0);
        rim(d,.315,.29,.053,.037,SHELL,9);
        rod(d,0xe5b476,.099,.031,.257,0,.257,.639,.039);
        for(int i=-3;i<=3;i++){
            plume(d,i%2==0?0x52b84f:0xb1e55b,MOSS,0,.251,0,.115*i,.413+.188*sin(i+.079*t),.041*i,.109,.216,false);
        }
        d.pop();
        for(int j=0;j<4;j++){
            double x=(j%2==0?-1:1)*(.716+.37*(j/2));
            d.push(x,1.553,.506).lean(.064*cos(t*.081+j));
            d.box(0,-.071,0,.028,.171,.026,GOLD);
            for(int i=-1;i<=1;i++){
                plume(d,i%2==0?0x7bc334:0x419242,SHELL,0,-.141,0,.113*i,-.386-.102*cos(j+i),-.056*i,.101,.309,false);
                if(k>0 && j%2==0)for(int a=0;a<3;a++)
                    dot(d,a%2==0?0x854bac:0xd992ff,.091*i,-.338-.047*a,.052,.045);
            }
            d.pop();
        }
    }
}
