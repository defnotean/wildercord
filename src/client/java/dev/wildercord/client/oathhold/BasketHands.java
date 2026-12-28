package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.MarketHand;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.MarketCarving.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;

/** A bell, two distinct paddles and a lot carried in both hands.
 * Never load a partner's answer into the whole server's visible gear. */
final class BasketHands {
    private BasketHands(){}
    static double bow(MarketHand f,double t,double w){
        return switch(f.role()){
            case WEST,EAST -> .052-.211*w;
            case SELLER -> .114-.273*w;
            case CLERK -> .156+.353*w;
            case SCALES -> .067-.097*w;
            case USHER -> -.114*w;
        }+.029*cos(.185*t+f.id());
    }
    private static boolean won(MarketHand f,int n){return f.buyer() && (n==f.bid() || n==3);}
    static Vector3f hand(LampHands p,MarketHand f,int s,boolean lead){
        double t=p.t(),w=p.work(),bob=p.breath(),stride=p.speed()*cos(p.stride());
        double x=6.012,y=14.011,z=-1.52+2.731*s*stride;
        double wave=sin(.26*t+f.id());
        switch(f.role()){
            case WEST,EAST -> {
                if(lead){x=8.143+.483*wave;y=15.972+10.867*w+w*.847*wave;z=-4.7-1.05*w;}
                else if(won(f,p.settlement())){x=6.923;y=17.175+.851*bob;z=-6.89;}
                else{x=5.12;y=15.1+2.343*w;z-=2.78*w;}
            }
            case SELLER -> {x=4.39;y=16.145+7.817*w;z=-6.707+.893*w;}
            case SCALES -> {
                x=lead?7.64:3.938;
                y=lead?17.883+4.859*w+1.348*wave*w:16.341+1.821*w;
                z=lead?-6.179:-6.794;
            }
            case CLERK -> {
                if(lead){x=3.314-1.986*w+.459*wave*w;y=19.673-.431*w+.37*wave;z=-6.57;}
                else{x=3.244;y=16.11+.718*w;z=-6.318;}
            }
            case USHER -> {
                if(lead){x=7.148+2.461*w;y=18.172+5.948*w;z=-3.216-2.638*w;}
                else{y+=1.28*w;z-=2.98*w;}
            }
        }
        return new Vector3f((float)(s*x),(float)(y+p.lift()+bob*.196),(float)z);
    }

    static void draw(FairPaint d,LampHands p,MarketHand f,Vector3f a,Vector3f b,Vector3f m,int s,int detail){
        double t=p.t(),w=p.work(),motion=sin(t*.27+f.id()),sway=p.speed()*cos(p.stride());
        int dye=f.buyer()?f.bid()==1?PAPRIKA:AZURE:f.role()==MarketHand.Role.SELLER?CELADON:CHERRY;
        // A shoulder sash has the same colour as the paddle.
        d.push(0,p.lift()+20.98,-1.046).lean(-.08*sway);
        d.box(-5.083*s,0,0,3.36,1.612,5.282,dye);
        rod(d,dye,1.273,-5.56*s,-.206,-2.634,3.65*s,-7.811,-2.283);
        d.box(-4.9*s,-.658,-2.817,1.639,1.274,.55,GOLD);
        if(detail>0)tassel(d,dye,-4.7*s,-1.028,-3.212,3.448,sway*.246);
        d.pop();

        switch(f.role()){
            case WEST,EAST -> {
                d.push(a.x,a.y,a.z).lean(-s*(.382-.279*w+.081*motion)).tip(-.49+.427*w).yaw(.268*s+.172*motion);
                paddle(d,f.bid(),detail);d.pop();
                if(won(f,p.settlement())){
                    d.push(b.x,b.y-.864,b.z-.86).scale(2.866);
                    willow(d,0);
                    d.push(0,.92,0).yaw(PI).scale(.803);
                    goods(d,f.lot(),min(1,detail));d.pop();d.pop();
                }else{
                    d.push(b.x,b.y-.381,b.z).lean(.154*sway);
                    turn(d,7,0x943e14,-3.23,.537,-2.28,1.565,-1.075,1.461,-.475,.553);
                    rim(d,-.761,1.077,.335,.137,GOLD,7);d.pop();
                }
            }
            case SELLER -> {
                d.push(m.x,m.y+.75,m.z).lean(.031*motion);
                d.box(0,.14,0,11.008,.827,5.782,OXIDE);
                d.box(0,.51,0,11.256,.382,5.891,GOLD);
                d.push(0,.82,0).yaw(PI).scale(4.237);
                goods(d,f.lot(),detail);d.pop();
                for(int k:SIDE)d.box(k*5.064,.954,0,.427,.785,5.916,COPPER);
                d.pop();
            }
            case SCALES -> {
                d.push(a.x,a.y,a.z).lean(-s*(.516+.434*w*motion)).tip(.17+.81*w*cos(t*.31));
                bell(d,.649*w*sin(.298*t),detail);d.pop();
                d.push(b.x,b.y+.126,b.z).tip(-.832);
                d.box(0,0,0,3.773,5.037,.758,0x225786);
                d.box(0,0,-.42,3.294,4.401,.163,LINEN);
                for(int j=0;j<4;j++)d.box(0,1.311-.58*j,-.547,2.206,.221,.13,CHERRY);
                d.pop();
            }
            case CLERK -> {
                d.push(b.x+s*2.149,b.y+.687,b.z).tip(.92);
                for(int h:SIDE){
                    d.push(h*2.489,0,0).yaw(-h*.179);
                    d.box(0,0,.18,5.142,7.339,.53,MARINE);
                    d.box(0,0,-.292,4.846,6.982,.388,LINEN);
                    for(int j=0;j<5;j++)d.box(0,-1.97+j*1.06,-.523,3.13,.222,.13,j%2==0?COPPER:OXIDE);
                    d.pop();
                }
                d.pop();
                rod(d,DARK,.282,a.x-s*1.06,a.y-2.117,a.z+.361,a.x+1.011*s,a.y+2.484,a.z-.77);
                plume(d,PAPRIKA,GOLD,a.x,a.y+1.917,a.z,a.x+s*2.715,a.y+7.114,a.z-1.353,1.068,.122,true);
            }
            case USHER -> {
                d.push(a.x,a.y,a.z).lean(-s*.181);
                turn(d,8,OXIDE,-3,.419,8,.461);
                rim(d,7.369,1.047,.742,.372,GOLD,8);
                if(detail>0)tassel(d,PAPRIKA,0,7.222,.862,4.683,sway*.143);
                d.push(0,9.046,0).scale(3.142);
                fish(d,false,true,min(detail,1));d.pop();d.pop();
            }
        }
    }
}
