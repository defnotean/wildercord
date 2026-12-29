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

/** Window, shutter and canopy in one frame centred on the sill.
 * All three coverings stop behind the line of pedestrians. */
final class ShopFrame {
    private ShopFrame(){}
    static final int OAK=0x6b372c, EDGE=0xc0743d, JOINT=0x492233, LACE=0xffdda1;
    private static final int[][] CLOTH={
        {0xb31929,0xff6349,0xffb163},{0x8f1444,0xd63181,0xeb6aaa},{0x047a4e,0x31bd74,0x7dc934},
        {0x411f32,0x713334,0xb44939},{0x037785,0x22bdc6,0x6ae7da},{0x23339c,0x5055d6,0x277acc},
        {0x155b98,0x289ad0,0x24baca},{0x681249,0xb8295c,0xeb4e65},{0x2c185a,0x732f96,0x4458cc}
    };
    static int body(int job){return CLOTH[job][0];}
    static int fold(int job){return CLOTH[job][1];}
    static int light(int job){return CLOTH[job][2];}
    static void window(FairPaint d,OpenHouses h,double t,int k){
        int job=h.job();
        // The top board runs from inside to outside across the low wall.
        d.push(-3,0,0);
        d.box(0,2.021,.241,3.281,.107,1.47,OAK);
        d.box(0,2.074,.241,3.322,.051,1.498,EDGE);
        d.box(0,1.882,.741,3.004,.237,.321,JOINT);
        d.box(0,1.897,.905,3.051,.086,.04,brighten(OAK,53));
        d.box(0,1.423,.507,2.955,.793,.091,OAK);
        for(int j=0;j<(k==0?3:9);j++){
            double w=k==0?.989:.328;
            d.box(j*w-1.48+w*.5,1.441,.583,w-.01,.67,.093,j%2==0?JOINT:0x56293b);
        }
        d.box(0,1.076,.574,3.119,.116,.181,EDGE);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            // The short corbels carry the ends of the lintel
            // beside the doorway. Keep both diagonal sightlines to
            // the person behind the sill at pedestrian eye height.
            d.box(1.446,1.522,.536,.207,1.018,.25,OAK);
            d.box(1.467,1.551,.652,.117,1.022,.087,EDGE);
            d.box(1.446,3.541,.536,.204,.988,.25,OAK);
            d.box(1.467,3.512,.652,.117,.921,.087,EDGE);
            d.box(1.441,1.304,.671,.249,.509,.154,JOINT);
            rod(d,EDGE,.131,1.188,1.503,.576,1.188,1.922,.92);
            d.box(1.425,3.067,.685,.261,.103,.123,SUN);
            if(k>0){
                rod(d,OXIDE,.047,1.437,3.115,.637,1.488,3.571,2.087);
                bend(d,OAK,.162,1.428,3.076,.55,1.321,3.331,.54,1.022,3.644,.541,.638,3.793,.537);
                d.box(1.424,3.329,.685,.112,.416,.065,JOINT);
                dot(d,GOLD,1.424,3.294,.739,.069);
                dot(d,GOLD,1.188,1.899,.913,.049);
            }
            d.pop();
        }
        d.box(0,3.893,.571,2.94,.261,.245,JOINT);
        d.box(0,3.792,.673,2.851,.071,.094,EDGE);
        // A narrow runner hangs over the lip. The merchant can reach
        // the tabletop behind it and look over the higher goods.
        double tab=h.colour()==1?-.719:.713;
        d.push(tab,2.101,.983);
        d.box(0,.003,-.299,.783,.028,.613,body(job));
        d.box(0,-.219,.013,.785,.459,.028,fold(job));
        d.push(0,-.416,.016).scale(1,.564,1).lean(PI*.25);
        d.box(0,0,0,.547,.547,.041,fold(job));
        d.pop();
        for(int s:PAIR)rod(d,GOLD,.036,0,-.645,.041,.376*s,-.428,.038);
        if(k>0){
            crest(d,job);
            tassel(d,light(job),0,-.671,.049,.217,.144*cos(.178*t));
        }
        d.pop();
        d.pop();
        awning(d,h,t,k);
        if(k>0)garden(d,h,t,k);
    }

    // Embroidery on the front edge repeats the tools of the trade.
    private static void crest(FairPaint d,int job){
        d.push(0,-.301,.066);
        int ink=job==4?0x18425a:SHELL;
        switch(job){
            case 0->{
                for(int i=0;i<3;i++){
                    d.push(0,.06,0).lean(i*PI*2/3.);
                    ring(d,0,0,-.099,0,.097,.019,9,ink);
                    d.pop();
                }
            }
            case 1->{
                for(int s:PAIR){
                    ring(d,0,.092*s,-.071,0,.056,.019,8,ink);
                    rod(d,GOLD,.031,.067*s,-.014,.016,-.11*s,.188,.016);
                }
            }
            case 2->{
                for(int i=-2;i<=2;i++){
                    d.push(0,-.129,0).lean(.467*i);
                    plume(d,ink,ink,0,0,0,.011,.307-.021*abs(i),0,.096,.123,false);
                    d.pop();
                }
            }
            case 3->{
                d.push(0,0,0).lean(-.704);
                d.box(0,-.028,0,.044,.293,.04,GOLD);
                d.box(0,.117,0,.237,.093,.047,ink);
                d.pop();
            }
            case 4->{
                d.push(0,.096,0).lean(-.582);
                d.box(-.039,0,0,.207,.096,.022,ink);
                d.box(.073,-.111,0,.047,.316,.027,GOLD);
                d.pop();
                for(int j=0;j<3;j++)rod(d,ink,.022,-.21+.043*j,-.078,.021,-.111+.031*j,.016,.021);
            }
            case 5->{
                ring(d,0,0,0,0,.156,.016,9,ink);
                for(int i=0;i<4;i++){
                    d.lean(PI/2);
                    plume(d,i%2==0?GOLD:SHELL,ink,0,0,0,0,.209,.016,.09,0,false);
                }
            }
            case 6->{
                oval(d,ink,-.047,0,0,.156,.074,.024,6);
                for(int s:PAIR)rod(d,ink,.035,.077,0,0,.171,.086*s,0);
                dot(d,TEAL,-.117,.014,.019,.022);
            }
            case 7->{
                d.box(0,0,0,.033,.286,.028,GOLD);
                for(int s:PAIR){
                    rod(d,ink,.028,0,.094,0,.139*s,.071,0);
                    d.box(.125*s,.016,0,.018,.123,.017,SUN);
                    oval(d,ink,.125*s,-.053,0,.079,.031,.021,6);
                }
                jewel(d,0,.111,0,.047,.051,MINT,TEAL);
            }
            default->{
                ring(d,0,0,0,0,.139,.057,12,GOLD);
                oval(d,fold(job),.043,.033,.058,.131,.137,.028,9);
                dot(d,SHELL,.115,.116,.104,.053);
            }
        }
        d.pop();
    }

    static void awning(FairPaint d,OpenHouses h,double t,int k){
        int job=h.job(),style=h.colour();
        int count=job==4 || job==8 || style==1?9:job==3 || job==6?5:7;
        double w=3.486/count;
        d.push(-3,4.604,1.418);
        d.box(0,-.861,.699,3.522,.156,.162,body(job));
        for(int i=0;i<count;i++){
            double x=(i+.5-count*.5)*w;
            double u=i*PI/(count-1),wind=.019*sin(.107*t+.93*i);
            int tint=i%2==0?body(job):job==2 || job==5 || job==6 && style==1?SILK:style==2?light(job):fold(job);
            double v=.024*abs(x),fall=.833+.037*sin(u);
            beam(d,tint,w+.009,.101,x,.16,0,x,-fall-.067,.811+v);
            d.push(x,-fall,.805+v).tip(wind-.041);
            double hem=switch(job){
                case 3,5->.212;
                case 1,8->.269+.116*sin(u);
                case 0,6->.212+.079*(i%2);
                default->style==2?.277+.082*sin(u):.269;
            };
            d.box(0,-hem*.42,0,w+.008,hem*1.208,.108,tint);
            d.box(0,-.079,.072,w+.002,.039,.077,brighten(tint,38));
            d.box(0,-hem,.016,w+.006,.041,.087,GOLD);
            if(k>0){
                if(job==1 || job==6 || job==8){
                    bend(d,SUN,.037,-w*.5,-hem,.05,-w*.172,-hem-.082,.088,
                        w*.147,-hem-.094,.089,w*.5,-hem,.05);
                }else if(job!=3 && job!=5){
                    d.push(0,-hem-.011,.022).scale(w,.243,.062).lean(PI/4);
                    d.box(0,0,0,.662,.662,.547,tint);
                    d.pop();
                }
                rod(d,brighten(tint,73),.018,-w*.48,.025,.059,-w*.48,-hem,.062);
                dot(d,SHELL,0,-hem+(job==3 || job==5?.083:-.079),.099,.031);
            }
            d.pop();
        }
        for(int s:PAIR){
            rod(d,GOLD,.074,1.761*s,.192,-.022,1.761*s,-.87,.844);
            d.box(1.753*s,-.872,.857,.163,.102,.117,SUN);
            if(k>0)tassel(d,fold(job),1.752*s,-.913,.833,.438,.116*sin(.151*t+s));
        }
        d.pop();
    }

    private static void garden(FairPaint d,OpenHouses h,double t,int k){
        d.push(-3,5.278,1.601);
        int job=h.job(),colour=job==1 || job==4?0xff9fbf:job==2 || job==6?0xff7044:
            job==5 || job==8?0xb36bff:0xff5453;
        d.box(0,.085,0,2.948,.221,.444,OAK);
        d.box(0,.19,0,3.021,.061,.483,EDGE);
        for(int s:PAIR){
            d.box(1.206*s,.051,.2,.097,.321,.132,JOINT);
            dot(d,GOLD,1.196*s,.083,.273,.047);
        }
        for(int i=-4;i<=4;i++){
            double y=.259+.051*sin(.079*t+.653*i)+.057*cos(i*2.156);
            d.push(i*.317,y,.067).lean(.155*sin(.107*t+i));
            d.box(0,.017,0,.352,.182,.292,i%2==0?0x198053:0x326c25);
            if(k>1 || i%2==0){
                for(int j=0;j<4;j++){
                    d.push(0,.123,.153).lean(PI*.5*j+1.059*i);
                    d.box(0,.079,0,.126,.119,.089,j%2==0?colour:brighten(colour,55));
                    d.pop();
                }
                d.box(0,.121,.221,.086,.09,.118,SUN);
            }
            if(i%2!=0)plume(d,0x59c745,0x43912c,.034,.121,.149,.208,-.277,.206,.212,.085,false);
            d.pop();
        }
        d.pop();
    }
}
