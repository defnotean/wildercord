package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GardenStreet;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Heads centred on the top of the stalk. A fold has a ridge down
 * the middle and a contrasting back, like the tiny high points of
 * light on a real petal. The wide end can turn up or fall over. */
final class CanalFlower {
    private CanalFlower(){}
    static final int INK=0x12474a, IVY=0x148765, LIME=0x95da51, PINE=0x054d48, CREAM=0xffefbb;
    static int petal(GardenStreet a,boolean wet){return wet?a.heart:a.petal;}

    private static void fold(FairPaint d,int tint,double l,double w,double curl,double end,int fine){
        int n=fine==0?2:4;
        var mid=d.pos(0,0,0);
        var left=d.pos(-w*.12,-.01,0);
        var right=d.pos(w*.12,-.01,0);
        for(int i=1;i<=n;i++){
            double a=(double)i/n;
            double b=w*(sin(a*PI)*(.73+.39*a)+a*end+.035);
            double y=l*(curl*a*a+.145*sin(a*PI));
            var l1=d.pos(-b,y-b*.36,l*a);
            var r1=d.pos(b,y-b*.36,l*a);
            var m1=d.pos(0,y,l*a);
            int lit=i==1?tone(tint,166):i==n?brighten(tint,78):tint;
            d.panel(left,l1,m1,mid,lit);
            d.panel(mid,m1,r1,right,brighten(lit,42));
            d.panel(mid,m1,l1,left,tone(lit,154));
            d.panel(right,r1,m1,mid,tone(lit,184));
            left=l1;right=r1;mid=m1;
        }
    }

    private static void whorl(FairPaint d,int c,int n,double l,double w,double curl,double end,
                              double tilt,double turn,int detail){
        for(int i=0;i<n;i++){
            d.push(0,0,0).yaw(turn+i*(2*PI/n)).tip(-tilt-.047*cos(i*7.183));
            fold(d,(i&1)==1?brighten(c,23):c,l,w,curl,end,detail);
            d.pop();
        }
    }
    private static void heart(FairPaint d,int n,int c,double y,double reach,int detail){
        turn(d,detail==0?5:8,c,-.036,.03,.049,.178,y*.76,.114,y,.021);
        if(detail==0)return;
        for(int i=0;i<n;i++){
            d.push(0,0,0).yaw(i*2*PI/n);
            double h=y+.021+.087*sin(i*1.88);
            rod(d,tone(c,182),.019,0,.038,.066,0,h,reach);
            d.box(0,h,reach,.058,.067,.081,CREAM);
            d.pop();
        }
    }
    private static void cup(FairPaint d,int tint,boolean narrow,int detail){
        int n=detail==0?5:8;
        double w=narrow?.256:.401;
        turn(d,n,tone(tint,180),0,.05,.092,.21,.24,w);
        turn(d,n,tint,.24,w,.49,w*.967,.591,w*1.12);
        turn(d,n,brighten(tint,66),.591,w*1.12,.541,w*.815,.121,.134);
        d.push(0,.527,0);
        whorl(d,tint,n,w*1.681,w*.556,-.43,.06,.554,.12,detail);
        d.pop();
        heart(d,4,GOLD,.613,.112,detail);
    }
    private static void rose(FairPaint d,int tint,int layers,int detail){
        for(int k=0;k<(detail==0?2:layers);k++){
            d.push(0,k*.064,0);
            whorl(d,k==0?tone(tint,174):brighten(tint,24*k),6-k%2,.589-.108*k,
                .243-.038*k,.47,.45,.19+k*.241,.327+.883*k,detail);
            d.pop();
        }
        heart(d,3,0xffb81a,.438,.083,0);
    }
    private static void spray(FairPaint d,int tint,int count,double clock,boolean hang,int detail){
        rod(d,IVY,.064,0,0,0,0,.844,0);
        for(int k=0;k<count;k++){
            double v=k/(double)count;
            d.push(0,.094+v*.81,0).yaw(clock*.076+2.39996*k).tip(hang?.67:-.32-v*.733);
            rod(d,IVY,.035,0,0,0,0,0,.33-v*.22);
            d.push(0,0,.33-v*.22).tip(hang?PI-.64:1.21).scale(.593-v*.243);
            if(hang && detail>0)cup(d,tint,true,0);
            else{
                whorl(d,brighten(tint,k*8),4,.408,.144,.16,.276,.22,.127*k,0);
                d.box(0,.123,0,.131,.171,.144,CANDLE);
            }
            d.pop();d.pop();
        }
    }
    static void head(FairPaint d,GardenStreet a,boolean wet,double t,int detail){
        int tint=petal(a,wet);
        double opening=.047*sin(t*.087);
        d.push(0,0,0).lean(opening);
        switch(a){
            case LILAC->{
                if(wet)spray(d,tint,detail>0?9:5,t*.032,false,detail);
                else{
                    for(int s:new int[]{-1,1}){
                        d.push(0,0,0).lean(s*.942);
                        whorl(d,tint,3,.457,.202,.372,.23,.597,.482,detail);
                        d.pop();
                    }
                    heart(d,5,CANDLE,.761,.149,detail);
                }
            }
            case APRICOT->{
                if(wet)cup(d,tint,false,detail);
                else{
                    whorl(d,0xed6615,13,.69,.133,-.247,.071,.126,.23,detail);
                    if(detail>0)whorl(d,tint,11,.524,.147,.179,.211,.086,.11,1);
                    heart(d,9,0x8b350d,.215,.207,detail);
                }
            }
            case CINDER->{
                if(wet){
                    whorl(d,0xae1536,5,.482,.242,.347,.266,.084,0,detail);
                    heart(d,7,tint,.337,.241,detail);
                }else rose(d,tint,4,detail);
            }
            case STONE->{
                if(wet){
                    whorl(d,0x733727,8,.724,.104,0,.043,.061,.047,detail);
                    whorl(d,tint,4,.648,.221,0,.025,.213,.491,detail);
                    heart(d,0,GOLD,.226,.021,detail);
                }else{
                    for(int n=0;n<6;n++){
                        d.push(0,0,0).yaw(n*PI/3).tip(.523+n%2*.357);
                        turn(d,5,tint,0,.06,.32,.144,.486,.11,.562,0);
                        d.pop();
                    }
                }
            }
            case ASTER->{
                if(wet){
                    whorl(d,tint,7,.701,.168,-.214,.066,.51+opening,.3,detail);
                    whorl(d,CREAM,7,.421,.137,.27,.032,.23,.721,0);
                }else{
                    whorl(d,0x4922b2,5,.691,.232,-.46,.043,.457,.136,detail);
                    whorl(d,tint,5,.54,.212,-.45,.015,.86+opening,.813,detail);
                }
                heart(d,5,wet?0xed6615:CANDLE,.389,.2,detail);
            }
            case KESTREL->{
                if(wet){
                    whorl(d,tint,3,.718,.267,-.68,.02,.936,.23,detail);
                    whorl(d,0xffdec3,3,.521,.09,-.456,.01,.601,1.277,detail);
                    heart(d,4,CANDLE,.508,.268,detail);
                }else{
                    for(int i=-4;i<=4;i++){
                        d.push(0,0,0).lean(i*.31).tip(-1.313+.11*sin(i));
                        fold(d,i%2==0?tint:0x78e1f4,.693,.095,.111,.122,detail);
                        d.pop();
                    }
                    heart(d,3,GOLD,.195,.12,detail);
                }
            }
            case POOL->{
                if(wet){
                    cup(d,tint,false,detail);
                    d.push(0,.524,0);
                    whorl(d,0xffad49,9,.531,.09,.124,.41,.25,0,detail);
                    d.pop();
                }else spray(d,tint,detail>0?5:3,t*.024,true,detail);
            }
            case MINT->{
                if(wet){
                    cup(d,tint,true,detail);
                    d.push(0,.103,0).tip(-1.14);
                    fold(d,0x6fe462,.73,.377,.341,.25,detail);
                    d.pop();
                }else{
                    whorl(d,tint,5,.498,.272,.204,.079,.35,.128,detail);
                    for(int i=0;i<3;i++){
                        d.push(0,0,0).yaw(2*PI*i/3).tip(.328).scale(.493);
                        spray(d,0xffebd9,3,t*.044,false,0);
                        d.pop();
                    }
                }
            }
        }
        d.pop();
    }

    static void stalk(FairPaint d,double t,double height,int detail){
        double arc=.064*sin(t*.061);
        rod(d,INK,.082,0,0,0,arc,height*.53,0);
        rod(d,IVY,.063,arc,height*.53,0,0,height,0);
        for(int k=0;k<(detail>0?6:3);k++){
            d.push(arc*.67,(.191+.106*k)*height,0).yaw(k*2.3999).tip(-.426-.117*k+arc);
            fold(d,k%2==1?IVY:LIME,.577-.043*k,.161,-.377,.016,detail);
            d.pop();
        }
    }
}
