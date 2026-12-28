package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.RelayHand;
import org.joml.Vector3f;

/** The seal comes down onto the other hand's letter. The groom uses
 * the pump lever's clock and takes the bucket by its bail. */
final class RelayClerk {
    private RelayClerk(){}
    static double bow(RelayHand f,double t,double work){
        return work*(f.clerk()?.012+.046*f.seal(t)-.074*f.offer(t):
            .094-.163*cos(f.handle(t))+.342*f.offer(t))-.093*work*f.call(t);
    }
    static Vector3f hand(LampHands p,RelayHand f,int s,boolean lead){
        double t=p.t(),w=p.work(),step=p.speed()*cos(p.stride()),call=f.call(t)*w;
        double x=6.831,y=14.289+p.breath()*.354,z=-4.117+step*s*3.71;
        if(f.clerk()){
            double seal=f.seal(t),shelf=f.offer(t);
            double work=span(f.beat(t),0,7,63,75);
            if(lead){
                x+=w*(-2.788*work-2.568*shelf);
                y+=w*((12.563-2.313*seal)*work+8.664*shelf)+10.276*call;
                z+=w*(-2.291*work-2.436*shelf)-1.323*call;
                // Land squarely on the raised wax. The other wrist is
                // already clamped to the rig, even during a deep bow.
                if(work*w>0){
                    // Lift high enough for a visitor on the other side
                    // of the desk to see the brass before it comes down.
                    y+=(28.818-.59*seal-y)*work*w;
                }
                if(seal*w>0){
                    var target=wax(p.hand(-s),s).sub(foot());
                    double lock=seal*w;
                    x+=(s*target.x-x)*lock;
                    y+=(target.y-p.lift()-y)*lock;
                    z+=(target.z-z)*lock;
                }
            }else{
                x-=w*(4.265-1.138*call);
                y+=w*(4.467+4.111*shelf)+.648*step;
                z-=w*2.437;
                // The bench has a fixed height. Tall and short clerks
                // both lift the same corner of paper over the brass lip.
                double press=span(f.beat(t),-1,9,57,68)*w;
                double lift=1.088+.083*(1-seal);
                y+=(lift*16/p.size()-p.lift()-y)*press;
                z+=(-.478*16/p.size()-z)*press;
                x+=(.903-x)*press;
            }
        }else if(s==1){
            double arm=f.handle(t),weight=span(f.beat(t),-3,4,98,111)*w;
            double targetX=.751-.609*(.697*cos(arm)-.112*sin(arm));
            double targetY=1.072+.609*(1.066+.112*cos(arm)+.697*sin(arm));
            x+=(targetX*16/p.size()-x)*weight;
            y+=(targetY*16/p.size()-p.lift()-y)*weight+7.802*call;
            z+=(-.483*16/p.size()-z)*weight-2.252*call;
        }else{
            x-=w*1.248;
            y+=4.081*w+2.919*w*f.offer(t);
            z-=w*(1.417+1.515*f.offer(t));
        }
        if(!f.clerk()){
            // The second hand takes the other trunnion before the
            // bucket turns. Keep the rim out in front of the apron.
            double grasp=grip(f.beat(t))*w;
            if(grasp>0){
                double height=min(22.027,1.313*16/p.size())-p.lift();
                // The nearer arm limits the reach of both wrists.
                double front=-11.263;
                var tilt=p.spine();
                for(int side:SIDE){
                    var shoulder=tilt.transform(new Vector3f(6.25F*side,9.85F,.12F));
                    double dx=shoulder.x-side*3.812,dy=11.4+shoulder.y-height;
                    front=max(front,shoulder.z-sqrt(max(.01,8.671*8.671-dx*dx-dy*dy)));
                }
                x+=(3.812-x)*grasp;
                y+=(height-y)*grasp;
                z+=(front-z)*grasp;
            }
        }
        return new Vector3f((float)(s*x),(float)(y+p.lift()),(float)z);
    }
    static double grip(double phase){return span(phase,198,214,253,269);}
    static double tip(double phase){return -1.144*span(phase,212,224,239,254);}
    static Vector3f lip(Vector3f hand,double grasp){
        return new Vector3f(hand).add((float)(3.812*grasp),(float)(-2.293*(1-grasp)),0);
    }
    // The stream begins at the low edge of the rotating brass lip.
    // Its end lies inside the notch in the stall, below the rim.
    static Vector3f water(Vector3f lip,double tip,float size,double u){
        var point=new Vector3f(0,.218F,-3.463F).rotateX((float)tip).add(lip);
        double to=16./size;
        var fall=new Vector3f(.04F,(float)(.89*to),(float)(-1.093*to));
        point.lerp(fall,(float)u);
        point.y+=5.296*u*(1-u);
        return point;
    }
    private static void pour(FairPaint d,Vector3f grip,double tip,double flow,float size,double t){
        var a=water(grip,tip,size,0);
        for(int j=1;j<=8;j++){
            double v=j*.125;
            var b=water(grip,tip,size,v);
            rod(d,j%3==0?0x3ba6d7:0x5bceea,(.354-.158*v)*flow,a.x,a.y,a.z,b.x,b.y,b.z);
            d.line(a.x+.176*flow,a.y+.196*flow,a.z,b.x+.176*flow,b.y+.196*flow,b.z,.039*flow,0xc0faff);
            a=b;
        }
        for(int j=0;j<7;j++){
            double k=(t*1.44+j*3.3)%11;
            double r=.98+.446*k,theta=j*2.409;
            d.box(a.x+cos(theta)*r,a.y+.73+.789*k-.078*k*k,a.z+sin(theta)*r,.383*flow,.572*flow,.38*flow,
                j%2==1?0x6ccefb:0xc8faff);
        }
    }
    static final float PAPER=8.081F;
    static Vector3f foot(){return new Vector3f(0,-3.184F,-1.132F);}
    static Vector3f wax(Vector3f wrist,int side){
        // Outer crown of EnvelopeRack's raised seal, after folding flat.
        return new Vector3f(wrist).add(side*4.272F,.764F+PAPER*.158F,-1.282F+PAPER*.058F);
    }
    static void draw(FairPaint d,LampHands p,RelayHand f,Vector3f hi,Vector3f lo,int side,int detail){
        int dye=HighBadges.livery(f.house().gate.face()).dye();
        int ink=f.clerk()?dye:0x2b5364;
        // A crossbody strap and a buckled waist pouch. The second
        // house on Clock Road has white piping instead of blue.
        d.push(0,11.4+p.lift(),0).rotate(p.spine());
        int trim=switch(f.house()){case SUN->HONEY;case SILK->Enamel.SILK;case LION->CORAL;case BELL->JADE;};
        int s=f.clerk()?1:-1;
        beam(d,ink,1.509,.624,3.863*s,10.997,-2.671,-4.106*s,1.024,-3.813);
        beam(d,trim,.286,.41,4.094*s,10.881,-3.158,-3.801*s,1.024,-4.32);
        d.box(0,1.043,0,9.434,1.38,6.652,ink);
        d.box(-3.867*s,.041,-2.634,3.816,4.476,3.15,OXIDE);
        d.box(-3.87*s,.652,-4.139,4.138,2.727,.798,ink);
        d.box(-3.875*s,.397,-4.599,1.177,1.27,.64,GOLD);
        d.box(1.567*s,7.964,-3.564,2.268,2.368,.742,ink);
        d.push(1.567*s,7.964,-4.022).lean(.785);
        d.box(0,0,0,1.342,1.342,.471,trim);
        d.pop();d.pop();
        if(p.portrait())return;
        if(f.clerk()){
            double t=p.t(),w=p.work(),press=span(f.beat(t),0,7,63,76)*w;
            double reach=f.offer(t)*w,down=press*f.seal(t);
            var target=wax(lo,side);
            d.push(target.x,lo.y+.764,lo.z-1.282).tip(-PI*.5*(1-reach)).lean(.093*sin(t*.165)*(1-down));
            EnvelopeRack.envelope(d,PAPER,0xbc1a36,detail>0);
            d.pop();
            d.push(hi.x,hi.y,hi.z).lean(-side*press*.296*(1-down));
            d.push(0,0,-1.132);
            turn(d,8,0x591831,-2.537,.416,-.199,.468,1.404,1.156,2.886,.936,3.298,.644,3.467,0);
            rim(d,1.672,1.159,.434,.149,GOLD,8);
            rim(d,2.911,1.053,.281,.147,HONEY,8);
            turn(d,10,GOLD,-3.184,0,-3.164,1.173,-2.682,1.209,-2.192,.478);
            rim(d,-2.764,1.256,.224,.067,CANDLE,10);
            d.pop();
            d.pop();
            if(detail>0 && down>.62)glint(d,target.x,target.y+.323,target.z-.438,(down-.62)*2.731,LIGHT);
        }else{
            var b=side<0?hi:lo;
            double phase=f.beat(p.t());
            double grip=grip(phase)*p.work(),tip=tip(phase)*p.work();
            var rim=lip(b,grip);
            d.push(rim.x,rim.y,rim.z).lean(-.123*p.speed()*cos(p.stride())*(1-grip)).tip(tip);
            int n=detail==2?12:8;
            // Hinge the bail back against the bucket, clear of the water.
            for(int j:SIDE){
                rod(d,GOLD,.226,-1.289*grip,2.293*(1-grip),3.692*grip,j*3.812,0,0);
                d.box(j*3.812,0,0,.853,.941,.966,BRASS);
            }
            d.push(0,2.293,0);
            turn(d,n,0x12556b,-6.177,.02,-6.076,3.049,-2.132,3.636,-2.084,3.279,-5.674,2.838);
            rim(d,-2.293,3.728,.481,.132,GOLD,n);
            rim(d,-5.759,3.211,.426,.131,0x84d9d9,n);
            rim(d,-3.391,3.571,.391,.086,0x43d6cb,n);
            double fill=span(phase,11,93,214,242);
            if(fill>0){
                double y=-5.355+fill*2.676;
                band(d,y,2.693+fill*.532,y-.008,.01,0x44dfff,n);
            }
            d.pop();d.pop();
            double flow=span(phase,217,222,239,246)*p.work();
            if(flow>0 && detail>0)pour(d,rim,tip,flow,p.size(),phase);
        }
    }
}
