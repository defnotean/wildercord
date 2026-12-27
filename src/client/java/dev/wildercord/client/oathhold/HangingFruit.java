package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.NightOrchard;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;


/** Lanterns are hung from the actual branch ends. The same old
 * tree carries fruit, paper wishes and light at different heights. */
final class HangingFruit {
    private HangingFruit(){}
    static final int SCARLET=0xfa2443,ROSE=0xff604c,FLAME=0xff952c,NIGHT=0x93102b,
        PINE=0x216b4b,LEAF=0x78bd54,LIME=0xbfdd56,HONEY=0xffbe51,IVORY=0xffefbb;
    private static final int[] BOTH={-1,1};

    static void draw(FairPaint d,double t,boolean near,boolean dark){
        int index=0;
        for(var branch:NightOrchard.CROWN){
            int x=branch.x(),y=branch.y(),z=branch.z();
            for(int j=0;j<9;j++){
                if(!near && j%2!=0)continue;
                double a=index*.429+j*2*PI/9;
                double h=1.731+.814*sin(t*.062+index*3.4+j);
                d.push(x+cos(a)*3.83,y+1.686,z+sin(a)*3.83)
                    .lean(.097*sin(t*.057+a+x)).tip(.121*sin(t*.059+z+a));
                if(j%3==0){
                    double drop=2.736+1.171*sin(a*7+index);
                    d.line(0,-drop,0,0,0,0,.071,COPPER);
                    lamp(d,t+j,drop,.792+.276*cos(a*2),near,dark,j==0?0:j==3?1:2);
                }else{
                    d.line(0,-1.071,0,0,0,0,.119,DARK);
                    d.push(0,-1.316,0).scale(.871+.067*h);
                    oval(d,j%2==0?FLAME:0xff691b,0,-.603,0,1.138,.984,1.126,9);
                    turn(d,8,PINE,.064,.117,.378,.426,.511,.106);
                    if(near)for(int s:BOTH){
                        d.push(.541*s,.371,0).lean(.321*s);
                        d.box(.187*s,0,0,1.28,.147,.621,s==1?PINE:LEAF);
                        d.pop();
                        if(j%2==0)d.box(.723*s,-.461,.807,.204,.349,.111,HONEY);
                    }
                    d.pop();
                }
                d.pop();
            }
            index++;
        }
        for(int s:BOTH){
            double length=10.68;
            var last=d.pos(s*15.62,18.632,4.39);
            for(int j=1;j<=16;j++){
                double f=j/16.;
                double x=(15.62-length*f)*s,z=4.39+6.887*f;
                double y=18.632-5.749*f-2.118*sin(PI*f);
                var next=d.pos(x,y,z);
                d.thread(last,next,.071,CANDLE);
                if((j&1)==0 && near){
                    d.push(x,y,z).lean(.194*sin(t*.067+j));
                    lamp(d,t+j,0,.411,true,dark,j%3);
                    d.pop();
                }
                last=next;
            }
        }
        if(near){
            wishes(d,t,dark);
            for(int s:BOTH){
                for(int i=0;i<4;i++){
                    double x=s*(.927+i*1.99);
                    d.push(x,10.184,13.076).lean(.082*sin(t*.072+x));
                    lamp(d,t+i,0,.728+.124*cos(i*2),true,dark,i%3);
                    d.pop();
                }
            }
            d.push(0,6.51,2.153);
            sun(d,1.187,12);
            d.pop();
        }
    }

    static void lamp(FairPaint d,double t,double drop,double size,boolean near,boolean dark,int kind){
        d.push(0,-drop,0).scale(size);
        turn(d,8,GOLD,-.139,.734,.131,.789,.209,.448);
        int color=kind==1?FLAME:kind==2?ROSE:SCARLET;
        if(dark)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        turn(d,10,color,-2.352,.567,-1.929,1.046,-.418,1.046,-.021,.576);
        rim(d,-1.72,1.076,.087,.042,HONEY,10);
        rim(d,-.599,1.076,.087,.042,HONEY,10);
        if(near)for(int i=0;i<10;i++){
            d.push(0,0,0).yaw(i*PI/5);
            d.box(0,-1.193,1.04,.072,1.578,.088,NIGHT);
            if(i%2==0){
                d.push(0,0,0).yaw(PI/10);
                d.push(0,-1.144,1.032).lean(PI/4);
                d.box(0,0,0,.521,.521,.052,CANDLE);
                d.box(0,0,.035,.281,.281,.044,color);
                d.pop();d.pop();
            }
            d.pop();
        }
        d.stallLight(dark);
        turn(d,8,GOLD,-2.518,.112,-2.424,.714,-2.297,.746);
        tassel(d,kind==0?SCARLET:GOLD,0,-2.4,0,1.616,.148*sin(t*.064));
        d.pop();
    }

    private static void wishes(FairPaint d,double t,boolean dark){
        for(int k=0;k<3;k++){
            double y=18.621+k*.294;
            for(int i=-12;i<=12;i++){
                double x=i*.349;
                double sag=.393*sin(x*1.466+PI*.5);
                double top=y+sag;
                double z=2.219+.516*k;
                d.line(x,top,z,x+.359,y+.393*sin((x+.349)*1.466+PI*.5),z,.047,GOLD);
                if((i+2*k)%3!=1)continue;
                d.push(x,top,z).tip(.276*sin(t*.12+i)).lean(.169*sin(.052*t+i+k));
                d.box(0,-.416,0,.344,.807,.056,k==0?SCARLET:IVORY);
                d.box(0,-.169,.039,.191,.186,.061,k==0?CANDLE:SCARLET);
                for(int j=0;j<3;j++)
                    d.box(0,-.34-.102*j,.041,.139+.071*cos(i+5*j),.046,.061,OXIDE);
                d.pop();
            }
        }
        for(int s:BOTH){
            d.push(3.14*s,18.24,2.57);
            lamp(d,t+31*s,0,.647,true,dark,1);
            d.pop();
        }
    }
}
