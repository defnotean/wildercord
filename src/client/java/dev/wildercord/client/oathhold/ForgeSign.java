package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.SignMaker.*;

/** The iron boar exhales in time with the forge. Below the eaves the
 * toy maker's squirrel turns a cone and a globe turns in a brass bow. */
final class ForgeSign {
    private ForgeSign(){}
    static void boar(FairPaint d,double t,int k){
        int iron=0x443952,edge=0x78708a,coal=0x221628;
        double gust=pow(max(0,cos(.153*t)),3);
        d.push(-.104,.086,0).lean(-.111+.053*gust);
        oval(d,iron,.041,.033,0,.727,.686,.445,8);
        for(int i=0;i<7;i++){
            double u=PI*(.166+.123*i);
            double a=sin(u),b=cos(u);
            double v=i%2==0?1.031:.943;
            stem(d,i%2==0?0x49405b:0x30233e,.841,5,-.439*a,.534*b,0,.211,
                -.71*a-.036,.751*b-.039,0,.219,-v*a,.927*b-.081,0,.006);
            if(b<-.21){
                double f=t*.044+.428*i;
                double q=f-floor(f);
                dot(d,brighten(MARIGOLD,(int)(gust*123)),-.709*a+.069*sin(t*.143+i),-.464-.462*q,
                    sin(i)*.229,.074*(1-q));
            }
        }
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            // Fold the ear back against the top facet of the helm.
            stem(d,iron,.668,6,.019,.339,.082,.221,-.068,.585,.204,.209,-.198,.937,.292,.014);
            plume(d,edge,DUSK,.062,.489,.319,-.177,.886,.301,.212,.084,false);
            oval(d,0x514762,-.129,-.119,.265,.43,.44,.292,7);
            d.push(.171,.047,.423).lean(-.326).yaw(.211);
            d.box(0,0,0,.427,.216,.116,coal);
            d.box(.038,-.016,.082,.29,.129,.067,brighten(0xff4900,(int)(gust*101)));
            d.box(.111,-.022,.126,.071,.124,.044,SHELL);
            d.pop();
            stem(d,edge,.673,5,-.354,.279,.377,.056,-.067,.276,.467,.147,
                .115,.218,.511,.132,.42,.064,.441,.057,.518,.061,.436,0);
            if(k>0){
                plume(d,iron,edge,-.032,-.096,.482,-.628,-.426,.538,.377,-.359,false);
                rod(d,0xa597aa,.023,-.231,.339,.494,.116,.276,.582);
                dot(d,GOLD,-.264,-.168,.567,.055);
            }
            d.pop();
        }
        stem(d,iron,.996,7,.011,-.146,0,.272,.412,-.224,0,.342,.721,-.219,0,.279);
        d.push(.736,-.226,0).lean(.092);
        d.box(0,0,0,.271,.332,.726,coal);
        d.box(.021,.085,0,.293,.211,.677,edge);
        d.box(.034,-.047,0,.29,.225,.693,iron);
        for(int s:PAIR){
            d.box(.183,.011,s*.188,.063,.167,.125,coal);
            d.box(.041,.012,.362*s,.149,.154,.049,coal);
        }
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            stem(d,SUN,.89,7,.381,-.413,.242,.117,.381,-.366,.404,.121,
                .386,-.29,.522,.106,.415,-.167,.561,.077,.466,-.041,.586,.048,.432,.056,.579,.005);
            if(k>0)rod(d,SHELL,.031,.427,-.291,.598,.456,-.137,.613);
            d.pop();
        }
        d.push(.752,-.326,0).lean(.126*sin(t*.142));
        ring(d,0,.097,-.214,0,.227,.056,k>0?16:8,GOLD);
        if(k>0)dot(d,SHELL,.244,-.391,.039,.042);
        d.pop();d.pop();
    }
    static void squirrel(FairPaint d,double t,int k){
        int fur=0xc44918,sun=0xfe8020,ear=0x852b1a;
        double e=sin(t*.139),a=.047*e;
        d.push(.236,-.421,0).lean(.086*e);
        stem(d,fur,.879,k==0?6:9,.013,.019,0,.099,.246,.114,0,.143,.428,.386,0,.169,
            .524,.635,0,.197,.532,.872,0,.243,.449,1.105,0,.251,.236,1.206,0,.265,
            .032,1.181,0,.218,-.071,1.018,0,.163,-.04,.875,0,.087,.089,.874,0,.003);
        if(k>0)for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            stem(d,sun,.376,6,.031,1.337,.111,.018,.308,1.262,.223,.066,.45,1.119,.241,.037,.59,.784,.163,0);
            plume(d,0xf05914,ear,.451,.948,.192,.323,.463,.252,.196,-.173,false);
            d.pop();
        }
        d.pop();
        stem(d,fur,.958,8,.166,-.534,0,.203,.143,-.229,0,.342,
            .084,.123,0,.279,-.106,.351,0,.195,-.226,.589,0,.074);
        oval(d,0xffcb70,-.113,-.149,0,.256,.379,.222,7);
        d.push(-.233,.418+.022*e,0).lean(.101*e);
        oval(d,sun,-.057,0,0,.338,.294,.32,8);
        oval(d,SHELL,-.283,-.096,0,.211,.124,.193,7);
        dot(d,DUSK,-.468,-.041,0,.087);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            stem(d,fur,.786,6,.043,.082,.121,.147,.029,.281,.199,.109,.119,.57,.211,.003);
            if(k>0)plume(d,0xffb560,sun,.004,.246,.305,.08,.474,.241,.113,-.04,false);
            bead(d,-.193,.005,.277,.068,k);
            d.pop();
        }
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            oval(d,sun,.138,-.313,.19,.247,.291,.181,7);
            oval(d,fur,-.001,-.563,.19,.233,.077,.109,6);
            stem(d,fur,.842,6,-.079,.157,.173,.089,-.144,-.019,.264,.112,-.396,-.044+a,.211,.092,
                -.489,-.069+a,.181,.019);
            oval(d,sun,-.477,-.058+a,.187,.113,.08,.063,6);
            d.pop();
        }
        d.push(-.58,-.126+a,0).lean(.379+.21*e).yaw(t*.049);
        turn(d,7,MALT,-.291,0,-.158,.161,.117,.202,.257,0);
        for(int j=0;j<3;j++){
            d.yaw(PI*.221);
            if(k==0)rim(d,.147*j-.14,.207,.081,.042,GOLD,6);
            else for(int i=0;i<6;i++){
                d.yaw(PI/3);
                plume(d,j%2==0?COPPER:GOLD,SUN,0,.127*j-.219,.131,0,.127*j-.036,.261,.197,0,false);
            }
        }
        d.pop();
        stem(d,COPPER,1,6,-1.095,-.51,0,0,-.53,-.633,0,.069,.125,-.662,0,.059,.822,-.756,0,.058,1.057,-.821,0,0);
        for(int s:PAIR){
            plume(d,GOLD,SHELL,.551*s,-.689,0,.929*s,-.965,0,.223,.16,true);
            plume(d,SUN,SHELL,.424*s,-.67,0,.608*s,-1.028,0,.196,-.187,true);
        }
    }
    static void globe(FairPaint d,double t,int k){
        d.push(0,.075,0).lean(.308);
        ring(d,0,0,0,0,.657,.036,k==0?12:22,GOLD);
        d.box(0,0,0,.076,1.568,.076,SUN);
        d.push(0,0,0).yaw(t*.056);
        oval(d,SEA,0,0,0,.562,.558,.562,k==0?8:12);
        // Longitudes painted on the ball, with a chain of islands.
        for(int i=0;i<(k==0?4:8);i++){
            d.push(0,0,0).yaw(PI*i/(k==0?4:8)).tip(PI*.5);
            int n=k==0?9:16;
            for(int j=0;j<n;j++){
                double a=j*PI*2/n,b=(j+1)*PI*2/n;
                rod(d,0x5aafff,.013,.569*sin(a),0,.569*cos(a),.569*sin(b),0,.569*cos(b));
            }
            d.pop();
        }
        for(int i=-2;i<=2;i++){
            double y=i*.191;
            rim(d,y,sqrt(.568*.568-y*y),.021,.009,i==0?GOLD:0x67ccff,k==0?10:16);
        }
        island(d,-.397,.271,.263,.166);
        island(d,-.637,.014,.136,.185);
        island(d,.14,.583,.164,.105);
        island(d,.584,.152,.196,.133);
        island(d,.693,-.218,.117,.241);
        island(d,1.301,-.694,.099,.078);
        island(d,2.23,-.038,.186,.287);
        island(d,2.829,.379,.239,.113);
        island(d,3.255,.163,.117,.157);
        island(d,4.243,-.553,.193,.151);
        d.pop();d.pop();
        for(int s:PAIR){
            d.push(0,-.55,-.116).scale(s,1,1).lean(.046*sin(t*.139));
            for(int i=0;i<4;i++)
                plume(d,i%2==0?SHELL:0xffde84,GOLD,.057+.162*i,.024*i,.062*i,
                    .961+.081*i,.116+.241*i,.072*i,.258,.117,k>0);
            d.pop();
        }
        turn(d,9,GOLD,-.992,0,-.891,.083,-.823,.186,-.74,.072,-.703,.256,-.646,.248,-.578,.111);
        rim(d,-.691,.288,.074,.048,SUN,9);
    }
    private static void island(FairPaint d,double u,double v,double w,double h){
        d.push(0,0,0).yaw(u).tip(-v);
        oval(d,0xffc34a,0,0,.531,w,h,.064,6);
        d.pop();
    }
}
