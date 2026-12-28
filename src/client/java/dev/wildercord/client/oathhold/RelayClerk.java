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
        return work*(f.clerk()?.146+.109*f.seal(t)-.179*f.offer(t):
            .094-.163*cos(f.handle(t))+.342*f.offer(t))-.093*work*f.call(t);
    }
    static Vector3f hand(LampHands p,RelayHand f,int s,boolean lead){
        double t=p.t(),w=p.work(),step=p.speed()*cos(p.stride()),call=f.call(t)*w;
        double x=6.831,y=14.289+p.breath()*.354,z=-4.117+step*s*3.71;
        if(f.clerk()){
            double seal=f.seal(t),shelf=f.offer(t);
            double work=span(f.beat(t),0,7,63,75);
            if(lead){
                x+=w*(-4.034*work-2.568*shelf);
                y+=w*((9.541-3.635*seal)*work+8.664*shelf)+10.276*call;
                z+=w*(-2.291*work-2.436*shelf)-1.323*call;
                // Land squarely on the raised wax. The other wrist is
                // already clamped to the rig, even during a deep bow.
                if(work*w>0){
                    // Lift high enough for a visitor on the other side
                    // of the desk to see the brass before it comes down.
                    y+=(25.823-.59*seal-y)*work*w;
                }
                if(seal*w>0){
                    var target=wax(p.hand(-s),s).add(0,2.139F,0);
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
                double lift=1.173+.169*(1-seal);
                y+=(lift*16/p.size()-p.lift()-y)*press;
                z+=(-.425*16/p.size()-z)*press;
                x+=(.983-x)*press;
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
            double pour=f.offer(t)*w;
            x+=(2.929-x)*pour;
            y+=(1.472*16/p.size()-p.lift()-y)*pour;
            z+=(-8.207-z)*pour;
        }
        return new Vector3f((float)(s*x),(float)(y+p.lift()),(float)z);
    }
    // The stream begins at the low edge of the rotating copper lip.
    // Its end lies inside the notch in the stall, below the rim.
    static Vector3f water(Vector3f grip,double tip,float size,double u){
        var point=new Vector3f(0,-2.173F,-2.386F).rotateX((float)tip).add(grip);
        double to=16./size;
        var fall=new Vector3f(.04F,(float)(.89*to),(float)(-1.093*to));
        point.lerp(fall,(float)u);
        point.y+=12.639*u*(1-u);
        return point;
    }
    private static void pour(FairPaint d,Vector3f grip,double tip,double flow,float size,double t){
        var a=water(grip,tip,size,0);
        for(int j=1;j<=8;j++){
            double v=j*.125;
            var b=water(grip,tip,size,v);
            rod(d,j%3==0?JADE:SKY,(.491-.187*v)*flow,a.x,a.y,a.z,b.x,b.y,b.z);
            d.line(a.x-.24*flow,a.y+.243*flow,a.z,b.x-.24*flow,b.y+.243*flow,b.z,.093*flow,LIGHT);
            a=b;
        }
        for(int j=0;j<7;j++){
            double k=(t*1.44+j*3.3)%11;
            double r=.98+.446*k,theta=j*2.409;
            d.box(a.x+cos(theta)*r,a.y+.73+.789*k-.078*k*k,a.z+sin(theta)*r,.383*flow,.572*flow,.38*flow,
                j%2==1?JADE:LIGHT);
        }
    }
    static Vector3f wax(Vector3f wrist,int side){
        return new Vector3f(wrist).add(side*2.317F,1.122F,-.597F);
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
            d.push(target.x,lo.y+.529,lo.z-.963).tip(-PI*.5*(1-reach)).lean(.093*sin(t*.165)*(1-down));
            EnvelopeRack.envelope(d,6.31,dye,detail>0);
            d.pop();
            d.push(hi.x,hi.y,hi.z).lean(-side*press*.456*(1-down));
            turn(d,8,RUSSET,-1.573,.369,-.199,.468,.839,.732,1.619,.578,1.937,0);
            turn(d,8,GOLD,-2.085,0,-2.057,.997,-1.624,1.079,-1.367,.386);
            d.pop();
            if(detail>0 && down>.62)glint(d,target.x,target.y+.323,target.z-.438,(down-.62)*2.731,LIGHT);
        }else{
            var b=side<0?hi:lo;
            double phase=f.beat(p.t());
            double pour=span(phase,211,223,240,254)*p.work();
            double tip=-1.375*pour;
            d.push(b.x,b.y,b.z).lean(-.123*p.speed()*cos(p.stride())).tip(tip);
            int n=detail==2?9:6;
            for(int j:SIDE)rod(d,GOLD,.253,0,0,0,j*2.678,-2.186,0);
            turn(d,n,COPPER,-6.177,.02,-6.076,2.011,-2.132,2.656,-2.084,2.188,-5.674,1.646);
            rim(d,-2.293,2.758,.442,.121,GOLD,n);
            double fill=span(phase,11,93,213,243);
            if(fill>0){
                double y=-5.355+fill*2.676;
                band(d,y,1.624+fill*.723,y-.008,.01,SKY,n);
            }
            d.pop();
            double flow=span(phase,217,222,239,246)*p.work();
            if(flow>0 && detail>0)pour(d,b,tip,flow,p.size(),phase);
        }
    }
}
