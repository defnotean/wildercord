package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.YardHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A tray changes from the giving hand to the other person's
 * receiving hand. Each tool follows the solved wrist. Keep the tip
 * on the work and let the shoulder drive the stroke. */
final class YardTools {
    private YardTools(){}
    private static final int ASHWOOD=0x994326,TEA=0x63202b,CREAM=0xffdfa4,IRON=0x858aaa,FLINT=0x443555;
    private static double beat(YardHand f,double t){
        double duration=switch(f.shop()){
            case 4->23;case 5->16;case 10,13->47;case 2,8->20;case 6,9->33;default->29;
        };
        return (t+f.lot()*5)*2*PI/duration;
    }
    private static double strike(double t){return pow(.5+.5*cos(t),2.1);}
    static double bow(YardHand f,double t,double work){
        double q=beat(f,t);
        if(!f.maker())return (.058+.193*f.pass(t)+.026*sin(t*.155))*work;
        double a=switch(f.shop()){
            case 4,5,12->.169+.192*strike(q);
            case 0,7,14 ->.136+.073*sin(q);
            case 8,13->.324+.062*cos(q*.5);
            case 3,9,10,11 ->.053+.135*(.5+.5*sin(q));
            default ->.212+.091*sin(q);
        };
        return work*(a*(1-f.pass(t))+.054*f.pass(t));
    }
    static double gaze(LampHands h,YardHand f){
        if(!f.maker())return .008+.123*f.call(h.t())-.091*h.speed()+.053*h.breath();
        return -.263+.311*f.pass(h.t())+.089*cos(beat(f,h.t()));
    }
    static Quaternionf spine(LampHands h,YardHand f){
        double q=beat(f,h.t()),w=h.work(),pass=f.pass(h.t());
        double turn=f.maker()?.133*cos(q)*(1-pass):.061*h.speed()*sin(h.stride())-.079*pass;
        double lean=f.maker()?.054*sin(q):.053*cos(h.stride())*h.speed();
        return new Quaternionf().rotationYXZ((float)(turn*w),(float)(-.05-.751*h.bow()),(float)(lean*w));
    }
    static Vector3f hand(LampHands h,YardHand f,int s){
        double t=h.t(),q=beat(f,t),p=sin(q),c=cos(q),give=h.work()*f.pass(t);
        double x=4.637*s,y=17.59+.231*h.breath(),z=-7.719;
        if(f.maker()){
            double a=0,b=0,d=0;
            switch(f.shop()){
                case 0,7,14 -> {a=p*2.661;b=s*c*.726;d=s*p*1.243;}
                case 1,15 -> {a=.574*c;b=-.947*p;d=-2.126*c;}
                case 4,5,12 -> {
                    double blow=strike(q);
                    if(s>0){a=-1.156-1.42*blow;b=7.834*(1-blow)+1.248;d=3.783*(1-blow)-.883;}
                    else {a=.963;b=.677*blow;d=1.051*blow;}
                }
                case 3,9,10 -> {
                    if(s>0){a=-2.106+2.515*c;b=3.286+.992*p;d=1.945*p;}
                    else {a=.381;b=-.572;d=1.26;}
                }
                case 11 -> {a=p;b=4.683+.562*c;d=3.482*s*c;}
                case 2,8,13 -> {
                    if(s>0){a=-1.973+2.12*p;b=2.241+.711*cos(q*3);d=-.76+1.943*c;}
                    else {a=.367;b=-.313;d=-1.02;}
                }
                default -> {a=1.342*s+1.828*p;b=2.26*c;d=s*2.527*p;}
            }
            double k=(1-give)*h.work();
            x+=a*k;y+=b*k;z+=d*k;
        }
        x+=.666*s*give;z-=2.931*give;
        y+=h.lift()+.973*give;
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,YardHand f,Vector3f left,Vector3f right,int k,int light){
        int cloth=Handcart.cloth(f.shop()),thread=h.settlement()>=2?JADE:HONEY;
        d.preserveFaces();
        // A split apron for the master, a cross-body wrap and
        // sample pocket for the runner. Two ears of cloth trail the belt.
        d.push(0,11.45+h.lift(),0).rotate(h.spine());
        d.box(0,.657,0,9.39,1.83,6.941,cloth);
        d.box(0,.742,0,9.498,.356,7.046,thread);
        if(f.maker()){
            d.box(0,4.68,-3.302,6.085,7.76,.611,cloth);
            for(int s:SIDE){
                rod(d,thread,.588,2.527*s,8.391,-3.375,3.798*s,11.615,-1.66);
                d.push(1.958*s,.387,-3.416).tip(.163+.071*sin(h.t()*.143+s)).lean(.067*s);
                d.box(0,-2.384,0,3.888,5.441,.545,cloth);
                d.box(0,-4.412,0,3.93,.445,.636,thread);
                d.pop();
            }
            d.push(0,5.467,-3.688).lean(PI*.25);
            d.box(0,0,0,2.72,2.72,.376,thread);
            d.box(0,0,-.24,1.672,1.672,.212,TEA);
            d.pop();
        }else{
            d.push(0,5.977,-3.439).lean(.651);
            d.box(0,0,0,2.087,14.447,.684,cloth);
            d.box(.586,0,-.386,.338,14.417,.202,thread);
            d.pop();
            d.push(-4.715,-.49,.714).tip(-.152*h.speed()*sin(h.stride()));
            d.box(0,0,0,2.178,4.095,4.293,TEA);
            d.box(-.145,.846,0,2.181,1.737,4.624,cloth);
            d.box(-1.257,.038,0,.61,1.047,1.174,thread);
            d.pop();
        }
        d.pop();
        if(!f.maker())colours(d,h,f,cloth,thread,k);
        if(h.portrait())return;
        if(f.maker())tool(d,h,f,left,right,k,light);
        else tray(d,h,f,left,right,k,thread);
    }
    private static void colours(FairPaint d,LampHands h,YardHand f,int ink,int edge,int k){
        double t=h.t();
        double wave=.233*sin(h.stride())*h.speed()+.081*sin(t*.114+f.lot());
        if(f.low()){
            var head=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
            d.push(0,7.754,0).lean(.042);
            d.box(0,0,0,10.034,1.48,10.174,ink);
            d.box(0,-.492,0,10.232,.315,10.319,edge);
            int side=f.lot()%3==1?-1:1;
            d.box(4.989*side,.11,-.134,1.422,2.084,2.051,ink);
            for(int s:SIDE){
                d.push(5.306*side,0,-.12).tip(-.421+.193*s+wave).lean(side*.184);
                d.box(0,-2.582,.579*s,.78,5.832+s*.844,1.292,ink);
                d.box(0,-4.971-.377*s,.58*s,.812,.492,1.371,edge);
                d.pop();
            }
            if(k>0){
                rod(d,HONEY,.269,-4.015*side,-.281,.722,-6.378*side,1.192,-1.142);
                oval(d,HONEY,-6.416*side,1.211,-1.149,1.122,1.074,1.181,6);
            }
            d.pop();
            d.pop();
        }else{
            d.push(0,11.389+h.lift(),0).rotate(h.spine());
            d.box(0,10.801,0,10.677,1.583,7.313,ink);
            d.box(0,10.112,0,10.887,.427,7.547,edge);
            for(int s:SIDE){
                d.push(5.712*s,9.584,0).lean(.383*s);
                d.box(0,0,0,3.161,2.358,6.677,ink);
                d.box(1.163*s,0,0,.474,2.507,6.789,edge);
                d.pop();
            }
            d.push(2.764,10.712,3.449).tip(-.423+wave*.452).lean(-.128+wave);
            d.box(0,-3.681,0,2.679,7.477,.722,ink);
            d.push(0,-7.263,0).tip(-.31+.198*cos(t*.115)).lean(wave);
            d.box(0,-2.258,0,2.521,4.63,.659,ink);
            d.box(0,-3.978,0,2.622,.528,.694,edge);
            d.pop();
            d.pop();
            d.pop();
        }
    }
    private static void tray(FairPaint d,LampHands h,YardHand f,Vector3f a,Vector3f b,int k,int edge){
        double t=h.t();
        boolean full=(h.settlement()&1)!=0;
        int shop=full?f.partner().shop():f.shop(),ink=Handcart.cloth(shop);
        double slide=f.pass(t)*h.work()*(f.atBench(t)>.001?0:1);
        double x=(a.x+b.x)*.5+(full?-1:1)*3.757*slide;
        double y=.352+(a.y+b.y)*.5-.283*slide;
        double z=(a.z+b.z)*.5-1.369*slide;
        for(int s:SIDE){
            var hand=s<0?a:b;
            rod(d,BRASS,.488,hand.x,hand.y,hand.z,x+3.057*s,y,z+1.69);
        }
        d.push(x,y,z).lean(.043*h.speed()*cos(h.stride()));
        d.box(0,0,0,7.135,.726,6.53,TEA);
        d.box(0,.414,0,6.923,.381,6.374,edge);
        d.box(0,.683,0,6.438,.376,5.989,ink);
        d.push(0,.88,0).scale(7.66);
        Goods.sample(d,shop,ink,t,2,k>1);
        d.pop();
        d.pop();
    }
    private static void tool(FairPaint d,LampHands h,YardHand f,Vector3f a,Vector3f b,int k,int light){
        double t=h.t(),q=beat(f,t),y=16./h.size(),p=sin(q),hit=strike(q);
        double x=1.341*sin(q*.5);
        int ink=Handcart.cloth(f.shop());
        if(f.pass(t)>.49 || h.work()<.2){
            // Free hands to receive the runner's parcel or to talk.
            if((h.settlement()&1)!=0 && f.tick(t)>606){
                d.push((a.x+b.x)*.5,(a.y+b.y)*.5,-7.1).scale(7.5);
                Goods.sample(d,f.partner().shop(),Handcart.cloth(f.partner().shop()),t,2,false);
                d.pop();
            }
            return;
        }
        switch(f.shop()){
            case 0,7,14 -> {
                int wool=f.shop()==7?ASHWOOD:ink;
                rod(d,wool,1.033,a.x,a.y,a.z,b.x,b.y,b.z);
                d.push(a.x,a.y,a.z).lean(-.148).yaw(p);
                turn(d,8,TEA,-2.81,.94,-2.45,1.121,-2.348,.526,2.361,.526,2.439,1.182,2.87,.936);
                turn(d,8,wool,-2.17,.961,2.093,.961);
                d.pop();
                if(f.shop()==7){
                    rod(d,IRON,.511,b.x+1,b.y+1,b.z+1,b.x-2,b.y-1,b.z-.3);
                    d.box(0,y+.524,-9.8,6.571,.897,4.218,TEA);
                    oval(d,HONEY,0,y+1,-8.716,2.25,1.49,.45,8);
                }else{
                    double w=f.shop()==0?1.5:2.9;
                    rod(d,CREAM,.342,a.x,a.y,a.z,b.x,b.y+.347,b.z);
                    rod(d,ASHWOOD,.572,b.x,b.y,b.z,b.x-1,b.y-1,-11.433);
                    d.push(.311,y+.831,-10.74).yaw(p*.183);
                    d.box(0,0,0,7.381,.833,w,wool);
                    for(int s:SIDE)d.box(s*2.492,0,0,.519,1.062,w+.122,CREAM);
                    d.pop();
                }
            }
            case 1,15 -> {
                d.push(.057,y+.032,-11.227).scale(1+.084*p,.982-.079*p,1);
                turn(d,9,CREAM,0,3.782,.851,3.38,1.401,1.421,1.466,0);
                d.pop();
                rod(d,TEA,.637,a.x-1,a.y,a.z,b.x+1,b.y,b.z);
                d.push((a.x+b.x)*.5,(a.y+b.y)*.5,(a.z+b.z)*.5).lean(PI/2).yaw(2.318*cos(q));
                turn(d,8,ASHWOOD,-3.792,1.069,-3.318,1.29,3.318,1.29,3.792,1.069);
                d.box(0,.232,-1.277,.394,6.453,.161,CREAM);
                d.pop();
            }
            case 4,5,12 -> {
                int wood=f.shop()==12?ASHWOOD:FLINT;
                int target=f.shop()==4?IRON:f.shop()==5?BRASS:CORAL;
                d.push(-.436,y+.531,-10.821).yaw(.21);
                d.box(0,0,0,7.483,.961,4.761,wood);
                if(f.shop()==5)turn(d,10,BRASS,.416,2.762,1.286,2.03,1.67,0);
                else d.box(0,.821,0,6.231,.574,1.887,target);
                d.pop();
                rod(d,IRON,.476,a.x,a.y,a.z,-.942,y+1.412,-10.51);
                double u=y+2.217+8.827*(1-hit),z=-10.78+6.729*(1-hit);
                rod(d,ASHWOOD,.911,b.x+.812,b.y,b.z+1.374,.131,u,z);
                d.push(.297,u,z).tip(.138-.762*(1-hit));
                if(f.shop()==12){
                    d.box(0,0,0,.497,2.831,4.083,IRON);
                    d.box(0,-1.393,0,.343,.417,4.062,SNOWCAP);
                }else{
                    d.box(0,.184,0,2.477,2.641,3.779,IRON);
                    d.box(0,.163,.343,2.563,2.826,.977,BRASS);
                }
                d.pop();
                if(k>0 && f.shop()!=12 && hit>.34 && p<0){
                    glow(d);
                    for(int i=0;i<6;i++){
                        double r=i*PI/3,u0=1-hit;
                        rod(d,i%2==0?HONEY:FIRE,.23,u0*5*cos(r),y+1.981+u0*4,-10+u0*5*sin(r),
                            u0*8*cos(r),y+2.417+u0*5.141,-10+u0*8*sin(r));
                    }
                    d.lit(light);
                }
            }
            case 3,9,10 -> {
                double z=-10.24;
                d.push(-.647,y,z);
                turn(d,9,ink,0,2.28,1.704,3.499,2.611,3.427,2.787,2.921);
                rim(d,2.679,3.337,.572,.413,HONEY,9);
                turn(d,9,f.shop()==3?PLUM:f.shop()==9?MOSS:ASHWOOD,2.567,3.218,2.567,0);
                d.pop();
                rod(d,TEA,.743,b.x+.45,b.y+1.734,b.z+.936,x,y+2.189,z+p);
                for(int i=0;i<3 && k>0;i++){
                    double r=t*.019+i*.333;r-=floor(r);
                    d.box(.096+2*sin(q*.21+i),y+2.88+r*4,z+.449*cos(3*r),.644,.541,.661,f.shop()==10?ASH:CREAM);
                }
            }
            case 6 -> {
                rod(d,CREAM,.245,a.x,a.y,a.z,b.x,b.y,b.z);
                bend(d,ASHWOOD,.882,a.x,a.y,a.z,a.x*.724,a.y+1,-10,0,y+2,-12,b.x*.724,b.y+1,-10,b.x,b.y,b.z);
                d.box(0,y+2,-12,2.539,1.38,1.337,TEA);
            }
            case 11 -> {
                double u=-.223+x*.5;
                rod(d,IRON,.529,b.x,b.y,b.z+2.5,u,y+4.33,-12.314);
                d.push(u,y+4.06,-12.64).yaw(q*.24).scale(1+.148*p);
                oval(d,SKY,0,0,0,2.669,3.357,2.788,9);
                d.box(-.733,.728,-1.21,.45,1.129,.564,JADE);
                d.pop();
            }
            case 2,8,13 -> {
                d.push(0,y+.287,-11.3).yaw(-.143);
                if(f.shop()==2){
                    turn(d,12,HONEY,-.296,2.99,.743,2.775,.743,0);
                    rim(d,.719,2.91,.583,.254,BRASS,10);
                }else{
                    d.box(0,0,0,7.299,.537,5.282,CREAM);
                    for(int i=0;i<4;i++)d.box(0,.331,-1.58+i,5-.357*i,.064,.216,ink);
                }
                d.pop();
                rod(d,TEA,.349,b.x+1.409,b.y+2.293,b.z+1.76,p*1.928,y+1.111,-10.813+cos(q));
                if(f.shop()!=2){
                    d.push(b.x+1.583,b.y+2.123,b.z+1.753).lean(-.383);
                    shard(d,f.shop()==8?CORAL:SKY,CREAM,0,0,0,0,4.8,2.221,1.038,.479,k>0);
                    d.pop();
                }
            }
        }
    }
}
