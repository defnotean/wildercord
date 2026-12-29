package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.WateringYard;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** High relief fixed to the glazing. The same silhouette reads on
 * the return journey and on horseback. Fine cuts stop at 24 blocks. */
final class YardBadge {
    private YardBadge(){}
    private static final int RANGE=56, LINEN=0xfff6dc, FOAM=0x8bf5e8, SEA=0x19b2bd, RED=0xe44629;
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext context,Level level,BlockPos city,Identifier texture,boolean night){
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        double u=eye.x-city.getX()-.5,v=eye.z-city.getZ()-.5;
        double y=city.getY()+WateringYard.HEIGHT+.41;
        if(abs(max(abs(u),abs(v))-WateringYard.RING)>RANGE+7 || abs(eye.y-y)>RANGE)return;
        for(var sign:WateringYard.SIGNS){
            int dx=sign.face().getStepX(),dz=sign.face().getStepZ();
            double a=u-sign.x(),b=v-sign.z();
            if(a*dx+b*dz<.51 || a*a+b*b>(RANGE+1)*(RANGE+1))continue;
            double x=city.getX()+sign.x()+.5+dx*.506,z=city.getZ()+sign.z()+.5+dz*.506;
            double r=eye.distanceToSqr(x,y,z);
            if(r>RANGE*RANGE || !camera.cullFrustum.isVisible(new AABB(x-2,y-2,z-2,x+2,y+2,z+2))
                    || !WateringYard.intact(level,city.offset(sign.x(),WateringYard.HEIGHT,sign.z())))continue;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(texture),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(atan2(dx,dz));
                badge(d,sign.trade(),r<24*24);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static void badge(FairPaint d,WateringYard.Trade trade,boolean near){
        d.preserveFaces();
        int enamel=switch(trade){
            case OATS -> 0x791934;
            case SHOE -> 0x252352;
            case LINEN -> 0x08524c;
            case SAIL -> 0x123477;
        };
        int n=near?32:16;
        d.push(0,0,0).tip(PI/2);
        turn(d,n,DARK,0,1.71,.09,1.74);
        turn(d,n,GOLD,.09,1.74,.13,1.65,.16,1.54);
        turn(d,n,enamel,.16,1.54,.16,0);
        if(near){
            rim(d,.167,1.575,.039,.038,CANDLE,n);
            turn(d,n,COPPER,.167,1.475,.17,1.448);
        }
        d.pop();
        if(near)for(int i=0;i<12;i++){
            d.push(0,0,0).lean(i*PI/6);
            d.push(0,1.635,.16).lean(PI/4);
            d.box(0,0,0,.105,.105,.075,i%3==0?LINEN:OXIDE);
            d.pop();
            d.pop();
        }
        switch(trade){
            case OATS -> sheaf(d,near);
            case SHOE -> shoe(d,near);
            case LINEN -> line(d,near);
            case SAIL -> sail(d,near);
        }
    }

    // One flat cut of enamel, wound towards the street.
    private static void cut(FairPaint d,int c,double z,double x,double y,double u,double v,
                            double a,double b,double p,double q){
        d.panel(d.pos(x,y,z),d.pos(u,v,z),d.pos(a,b,z),d.pos(p,q,z),c);
    }

    private static void sheaf(FairPaint d,boolean near){
        for(int i=-1;i<=1;i++){
            d.push(0,-.49,i==0?.03:0).lean(i*.58);
            d.box(0,.27,.212,.117,1.95,.083,GOLD);
            for(int s:SIDES){
                d.push(0,0,0).scale(s,1,1);
                for(int j=0;j<3;j++){
                    double h=.48+j*.25;
                    cut(d,GOLD,.27,.01,h,.21,h+.12,.24,h+.38,.05,h+.28);
                    if(near){
                        cut(d,CANDLE,.279,.01,h,.05,h+.14,.24,h+.38,.05,h+.28);
                        d.line(.16,h+.23,.243,.3,h+.55,.243,.017,CANDLE);
                    }
                }
                d.pop();
            }
            cut(d,CANDLE,.28,0,1.22,.145,1.46,0,1.79,-.145,1.46);
            d.pop();
        }
        for(int s:SIDES){
            d.push(0,-.44,.32).lean(s*.95);
            d.box(0,-.405,0,.2,.74,.069,RED);
            d.box(0,-.682,.041,.205,.076,.023,CANDLE);
            d.pop();
        }
        d.box(0,-.46,.365,.72,.26,.095,RED);
        if(near){
            d.box(0,-.39,.419,.71,.039,.027,0xff9954);
            d.push(0,-.46,.42).lean(PI/4);
            d.box(0,0,0,.22,.22,.067,GOLD);
            d.pop();
        }
    }

    private static void shoe(FairPaint d,boolean near){
        int steps=near?18:10;
        d.push(0,-.1,.18).tip(PI/2);
        // A half ring forged open at the top, with two turned heels.
        for(int i=0;i<steps;i++){
            double a=i*PI/steps-PI/2,b=(i+1)*PI/steps-PI/2;
            arc(d,a,b,.58,1.13,.08,GOLD);
            if(near){
                arc(d,a,b,.62,1.04,.09,LINEN);
                arc(d,a,b,.79,.91,.1,COPPER);
            }
        }
        d.pop();
        for(int s:SIDES){
            d.push(.855*s,.425,.217).lean(s*.095);
            d.box(0,0,0,.55,1.074,.085,GOLD);
            d.box(0,.48,.072,.699,.24,.108,CANDLE);
            if(near){
                d.box(.02*s,-.079,.044,.415,.912,.044,LINEN);
                d.box(0,-.079,.07,.118,.919,.03,COPPER);
            }
            d.pop();
        }
        if(near){
            for(int s:SIDES){
                d.box(s*.812,.62,.318,.177,.177,.041,STEEL);
                d.box(s*.85,.127,.318,.177,.177,.041,STEEL);
            }
            for(int i=-2;i<=2;i++){
                d.push(0,-.1,.325).lean(i*.528);
                d.box(0,-.85,0,.177,.177,.042,STEEL);
                d.pop();
            }
        }
        d.push(0,.26,.225).lean(-.19);
        cut(d,CANDLE,0,0,-.475,.125,0,0,.47,-.125,0);
        cut(d,LINEN,.012,0,-.117,.369,0,0,.117,-.369,0);
        d.pop();
    }

    private static void arc(FairPaint d,double a,double b,double r,double t,double h,int color){
        d.panel(d.pos(t*sin(a),h,t*cos(a)),d.pos(t*sin(b),h,t*cos(b)),
            d.pos(r*sin(b),h,r*cos(b)),d.pos(r*sin(a),h,r*cos(a)),color);
    }

    private static void line(FairPaint d,boolean near){
        d.push(0,.08,0).lean(-.11);
        d.box(0,.65,.222,2.35,.135,.115,GOLD);
        // The folded end hangs behind the striped towel, like the
        // lengths on the rinse house rail below.
        d.box(.36,.093,.249,1.14,1.1,.052,0x85cfd8);
        d.box(-.12,.015,.282,1.415,1.414,.072,LINEN);
        for(int i=0;i<2;i++)d.box(-.12,-.57+i*.146,.329,1.417,.093,.023,SEA);
        for(int s:SIDES){
            d.box(s*.464-.12,.669,.335,.143,.378,.105,COPPER);
            if(near){
                d.box(s*.464-.134,.677,.395,.075,.322,.024,CANDLE);
                d.box(s*.464-.12,.675,.419,.149,.075,.025,OXIDE);
            }
        }
        if(near){
            for(int i=0;i<4;i++)d.box(i*.343-.639,.162,.326,.072,1.041,.017,0xd7dfd8);
            for(int i=0;i<11;i++)d.box(i*.122-.73,-.737,.284,.069,.138,.046,LINEN);
            for(int s:SIDES)d.box(1.128*s,.656,.237,.17,.23,.165,CANDLE);
        }
        d.pop();
        water(d,near);
    }

    private static void sail(FairPaint d,boolean near){
        d.box(.026,.298,.23,.106,1.951,.094,GOLD);
        cut(d,RED,.292,.05,.985,.613,1.105,.368,1.185,.05,1.292);
        cut(d,LINEN,.31,-1.28,-.253,-.094,-.253,-.094,1.03,-.145,1.014);
        cut(d,CANDLE,.293,.15,-.23,1.26,-.23,.394,.575,.15,.823);
        cut(d,RED,.297,-.791,-.78,.805,-.78,1.223,-.39,-1.232,-.39);
        d.box(0,-.423,.315,2.431,.112,.069,GOLD);
        if(near){
            cut(d,0xf1b478,.314,.15,-.23,1.26,-.23,1.11,-.092,.15,-.14);
            d.line(-1.101,-.226,.326,-.164,.81,.326,.037,SEA);
            for(int i=-2;i<=2;i++)d.box(i*.341,-.622,.32,.108,.101,.047,DARK);
        }
        water(d,near);
    }

    private static void water(FairPaint d,boolean near){
        for(int i=-2;i<2;i++){
            d.push((i+.5)*.464,-.968,.276).lean(i%2==0?.375:-.375);
            d.box(0,0,0,.544,.149,.075,FOAM);
            d.pop();
        }
        if(near)for(int s:SIDES){
            d.push(s*.26,-1.176,.206).lean(s*.233);
            d.box(0,0,0,.55,.09,.065,SEA);
            d.pop();
        }
    }
}
