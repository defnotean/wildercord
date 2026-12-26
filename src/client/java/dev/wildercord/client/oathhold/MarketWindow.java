package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairPitch;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;

/** Each shop window makes its own goods. Match the props to the
 * counter surface, the awning beam and the points where the lamp
 * chains meet the wooden poles. */
final class MarketWindow {
    private MarketWindow(){}
    private static final int[] DYESTUFF={0xad2039,0xed6a26,0x319768,0x0b7784,0x224280,
        0xdc4761,0xae5e27,0x86366b,0x227caf};
    private static final int WOOD=0x663631,GILT=0xf6a345,RED=0x9b1433;
    private static int dye(int n){return DYESTUFF[floorMod(n,DYESTUFF.length)];}

    static void draw(FairPaint d,FairPitch q,double t,boolean close){
        for(int s:BOTH){
            int c=dye(q.dye()+(s>0?3:0));
            if(q.use()==ARCH){
                d.push(6*s,2,4);
                for(int j:BOTH){
                    d.push(j*1.924,0,-.15).scale(.676);
                    FireGlass.china(d,0x21448e,0x179499,true,close);
                    d.pop();
                }
                d.pop();
                continue;
            }
            if(q.use()==ORANGE){
                d.push(10*s,9,5);
                Peel.canopy(d,t,q.dye()+s);
                d.pop();
            }
            int u=s*(q.use()==ORANGE?6:7);
            d.push(u,2,8);
            switch(q.use()){
                case GLASS -> FireGlass.glass(d,s,t);
                case POTTERY -> FireGlass.pottery(d,s,t,close);
                case TEAHOUSE -> FireGlass.tea(d,s);
                case KITES -> SilkKites.kites(d,s,t,q.face()==net.minecraft.core.Direction.NORTH);
                case RIBBON -> SilkKites.dress(d,s,t);
                case ORANGE -> Peel.crate(d,s,t);
                case SUGAR,SAFFRON -> Peel.dishes(d,s,q.use()==SUGAR);
                default -> {}
            }
            int n=switch(q.use()){
                case ORANGE,TEAHOUSE -> 2;
                default -> 4;
            };
            d.box(0,-.077,.537,2*n+.976,.161,.094,WOOD);
            d.box(0,-.033,.597,2*n+.93,.074,.045,GILT);
            for(int j=-n+1;j<n;j++){
                d.box(j,-.734,.538,1.004,.118,.089,c);
                if(j%2==0){
                    d.box(j,-.496,.581,.735,.984,.105,c);
                    d.box(j,-.838,.653,.744,.082,.071,HONEY);
                    Theatre.star(d,j,-.446,.677,.278,LIGHT);
                }
            }
            d.pop();
            if(q.use()!=ORANGE){
                int y=switch(q.use()){
                    case GLASS,POTTERY -> 7;
                    case RIBBON -> 6;
                    case TEAHOUSE -> 8;
                    case SUGAR,SAFFRON -> s>0?6:5;
                    default -> 5;
                };
                trim(d,u,y,c,q.use()==TEAHOUSE?6:5);
            }
        }
    }

    private static void trim(FairPaint d,int x,int h,int color,int half){
        d.push(x,h,9.531);
        d.box(0,.122,0,half*2+1.804,.136,.059,HONEY);
        for(int i=-half;i<=half;i++){
            int shade=floorMod(i,4)<2?color:MILK;
            d.box(i,-.103,-.052,1,.29,.294,shade);
            d.box(i,-.264,-.052,.802,.182,.293,shade);
            d.box(i,-.396,-.052,.621,.134,.265,HONEY);
            d.box(i,-.48,-.051,.199,.16,.161,GOLD);
        }
        d.pop();
    }

    static void bunting(FairPaint d,FairPitch q,double t){
        if(q.use()==ARCH){
            for(int s:BOTH){
                d.push(s*10.919,12.51,13.715).yaw(-s*PI/2);
                colors(d,t+s*19,s<0?RED:0x25488f,true);
                d.pop();
            }
            d.push(0,11,13);
            cords(d,8.619,1.143,true);
            d.pop();
            return;
        }
        garland(d,t,-14,12,q.dye());
        if(q.stage())garland(d,t,14,12,q.dye()+2);
        else garland(d,t,11,12+q.dye()%3,q.dye()+1);
    }

    private static void garland(FairPaint d,double t,int u,int height,int dye){
        d.push(u,height-2,13).yaw(PI/2);
        for(int i=-1;i<=1;i++){
            int j=3*i;
            int lift=i==0?0:1;
            d.push(j,-1.52+lift,0).yaw(.069*sin(t*PI/80+i));
            int paper=(dye+i)%2==0?0xe74a29:0xffbd4e;
            d.box(0,0,0,1.421,1.513,1.113,paper);
            d.box(0,0,0,1.118,1.514,1.422,paper);
            d.box(0,.101,0,1.294,1.304,1.291,brighten(paper,17));
            for(int s:BOTH){
                d.box(0,s*.726,0,1.439,.138,1.17,HONEY);
                d.box(0,s*.726,0,1.169,.138,1.441,HONEY);
                d.box(0,s*.884,0,.79,.184,.812,WOOD);
                d.box(0,s*.401,0,1.224,.098,1.435,brighten(paper,79));
            }
            Theatre.star(d,0,0,.73,.322,LIGHT);
            Theatre.star(d,0,0,-.73,.322,LIGHT);
            d.push(0,-.962,0).lean(.157*sin(t*PI/60+j));
            d.box(0,-.177,0,.096,.356,.074,HONEY);
            d.box(0,-.474,0,.263,.426,.23,RED);
            d.box(0,-.682,0,.194,.121,.225,GILT);
            d.pop();d.pop();
        }
        for(int s:BOTH){
            d.push(4.968*s,1.565,0);
            d.box(0,.08,0,.28,.246,2.352,WOOD);
            d.pop();
        }
        d.pop();
        d.push(u,height-1.683,10.121).yaw(-PI/2);
        d.box(0,.183,0,4.425,.218,.225,WOOD);
        d.box(2.229,.184,0,.316,.319,.319,GOLD);
        colors(d,t+u*11,dye%2==0?0x213865:0xa01732,false);
        d.pop();
        d.push(u,height-3.74,13).yaw(PI/2);
        cords(d,5.012,.854,false);
        d.pop();
    }

    private static void colors(FairPaint d,double t,int cloth,boolean big){
        d.push(0,0,0).tip(.048*sin(t*PI/120)).scale(big?1.216:1);
        for(int i=-6;i<=6;i++){
            double w=4.076+.153*abs(i);
            d.box(i*.202,-w*.5,0,.207,w,.122,abs(i)==6?GILT:cloth);
            d.box(i*.202,.015,0,.214,.166,.147,HONEY);
            d.box(i*.202,-w,0,.209,.147,.14,GILT);
            d.box(i*.202,-w+.43,0,.209,.118,.165,LIGHT);
            if(i%3==0)d.box(i*.202,-w-.211,0,.134,.342,.124,WOOD);
        }
        for(int s:BOTH){
            d.push(0,0,0).yaw(s<0?PI:0);
            d.push(0,-1.844,.084);
            for(int j=0;j<8;j++){
                d.push(0,0,.012).lean(j*PI*.25);
                d.box(0,.43,.036,.103,j%2==0?.954:.493,.049,HONEY);
                d.box(0,.273,.076,.187,.409,.066,GILT);
                d.pop();
            }
            d.box(0,0,.098,.282,.303,.121,LIGHT);
            d.pop();
            for(int i=-4;i<=4;i++){
                double y=-3.249+.122*cos(i*1.388);
                d.box(i*.246,y,.13,.253,.179,.081,MILK);
                d.box(i*.246,y-.326,.13,.255,.108,.073,HONEY);
            }
            d.pop();
        }
        d.pop();
    }

    private static void cords(FairPaint d,double width,double sag,boolean gala){
        for(int i=-6;i<=6;i++){
            double x=i*width/6,y=sag*(i*i/36.-1);
            if(i!=6)d.line(x,y,0,(i+1)*width/6,sag*((i+1)*(i+1)/36.-1),0,.028,WOOD);
            if(i%3==0)continue;
            int flag=i%2==0?RED:i>0?MILK:0x16677e;
            d.push(x,y,0).lean(i*.034).scale(gala?1.51:.756);
            for(int j=0;j<4;j++)d.box(0,-.157-j*.258,0,.877-.219*j,.26,.084,j==3?HONEY:flag);
            d.pop();
        }
    }
}
