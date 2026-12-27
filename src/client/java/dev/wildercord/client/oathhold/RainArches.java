package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Rainfish;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import static dev.wildercord.world.sites.oathhold.RainCourse.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Five gusts. The whole clear diameter, the travel time and the
 * centres come from the same course used to catch each gust. */
final class RainArches {
    private RainArches(){}
    private static final int BLUE=0x2e70be, CYAN=0x40dfec, WHITE=0xfffada, RED=0xef321f, JADE=0x3ca281;
    static void submit(LevelRenderContext context,Minecraft mc,BlockPos home,Identifier white){
        if(!(mc.player.getVehicle() instanceof Rainfish fish) || !fish.courseOpen())return;
        var eye=context.levelState().cameraRenderState.pos;
        int now=fish.progress(),caught=fish.lights();
        double tick=fish.tickCount+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(int j=0;j<GATES;j++){
            int left=gate(j)-now;
            if(left< -5 || left>193)continue;
            var at=gate(home,j);
            double delta=eye.distanceToSqr(at);
            if(delta>123*123)continue;
            int n=j;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(at.x-eye.x,at.y-eye.y,at.z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(white),(p,v)->{
                var d=new FairPaint(p,v);
                d.push(0,0,0).yaw(toRadians(-bearing(gate(n))));
                ornament(d,tick,n,left,(caught&(1<<n))!=0,delta<72*72);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void ornament(FairPaint d,double t,int n,int left,boolean lit,boolean near){
        int dye=lit?WHITE:left>62?JADE:RED;
        double r=APERTURE;
        LaneStock.hoop(d,0,0,0,r+.19,.192,dye);
        LaneStock.hoop(d,0,0,0,r+.417,.069,GOLD);
        LaneStock.hoop(d,0,0,0,r+.013,.024,CANDLE);
        d.push(0,r+.644,0);
        oval(d,GOLD,0,0,0,1.142,1.142,.35,12);
        oval(d,dye,0,0,-.236,.999,.999,.267,10);
        for(int j=0;j<=n;j++){
            double x=(j-n*.5)*.316;
            d.box(x,0,-.517,.134,.516,.11,WHITE);
        }
        d.pop();
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI*.25+.3927);
            d.push(0,r+.344,0).lean(PI*.25);
            d.box(0,0,0,.516,.516,.35,GOLD);
            d.box(0,0,-.205,.362,.362,.138,BLUE);
            d.box(0,0,-.281,.194,.194,.067,WHITE);
            d.pop();
            if(i%2==0){
                for(int j=0;j<4;j++){
                    double a=min(1,j*.33);
                    oval(d,j%2==0?WHITE:0xace7ed,j*.56,r+.72-.241*a,.1,.732,.612-.103*j,.554,7);
                }
            }
            d.pop();
        }
        for(int s:new int[]{-1,1}){
            d.push((r+.241)*s,0,0);
            d.box(0,0,0,.452,1.568,.543,OXIDE);
            d.box(0,.736,0,.527,.161,.571,GOLD);
            d.box(0,-.736,0,.527,.161,.571,GOLD);
            if(near)for(int k=0;k<3;k++){
                var a=d.pos(0,.33*(k-1),0);
                var b=d.pos(0,.33*(k-1)+.277,0);
                for(int j=1;j<=21;j++){
                    double u=j/21.;
                    double x=s*u*(3.677-k*.836);
                    double y=.33*(k-1)+u*(.65*(k-1)+.735*sin(t*.241-5.681*u+n));
                    double z=u*(5.231+k*.73);
                    var p=d.pos(x,y,z);
                    var q=d.pos(x,y+.276,z);
                    int ink=k==0?CANDLE:k==1?CYAN:RED;
                    d.panel(a,b,q,p,ink);d.panel(b,a,p,q,ink);
                    d.thread(a,p,.037,GOLD);
                    a=p;b=q;
                }
            }
            d.pop();
        }
        if(near)for(int i=0;i<63;i++){
            double a=t*.028+i*2.3999,phase=(t*.036+.34291*i)%1;
            double radius=r*(1-.529*sin(phase*PI))+.382*sin(i*.681);
            d.box(radius*cos(a),radius*sin(a),10*phase-4,.074,.074,.436,i%3==0?CYAN:WHITE);
        }
    }
}
