package dev.wildercord.client.oathhold;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;

/** The cloth vanes, the hanging fruit and the pennant all feel the
 * same passing gust. No tickers, block entities or stored angle. */
final class IslandWind {
    private IslandWind(){}
    private static final int MILK=0xffedcd,CRIMSON=0xb82122,VERMILION=0xf73f19,PITCH=0x2b111e;
    private static final int[] BLOOM={0xda70e0,0x7c3588,0xec95e9,0xa847ac,0xb458ac};
    private static final int[][] HANG={
        {-22,22,10,6},{-19,22,11,4},{-25,23,9,5},
        {-34,17,9,5},{-36,17,7,4},{-32,17,6,6},
        {-6,19,4,5},{-3,19,1,6},{-1,15,6,5},{2,15,5,4},
        {-34,8,2,4},{-36,8,0,5},{-20,21,-9,8},{-18,19,-12,5},
        {-9,22,-8,4},{-6,21,-14,6},{-32,21,-5,5},{-22,20,-12,6}
    };

    static void submit(LevelRenderContext context,Minecraft mc,BlockPos home,Identifier material){
        var level=mc.level;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=home.getX()+X+.5,y=home.getY()+DECK,z=home.getZ()+Z+.5;
        double dist=eye.distanceToSqr(x,y+8,z);
        if(dist>=203*203 || !camera.cullFrustum.isVisible(new AABB(x-45,y-33,z-43,x+46,y+37,z+33)))return;
        var stone=home.offset(TREE_X,DECK+1,TREE_Z);
        var light=home.offset(MOOR_X,DECK,MOOR_Z);
        var cog=home.offset(X-25,DECK+21,Z+7);
        boolean figs=level.hasChunkAt(stone) && level.getBlockState(stone).is(Blocks.LODESTONE);
        boolean berth=level.hasChunkAt(light) && level.getBlockState(light).is(Blocks.SEA_LANTERN);
        boolean wheel=level.hasChunkAt(cog) && level.getBlockState(cog).is(Blocks.GOLD_BLOCK);
        if(!figs && !berth && !wheel)return;
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=dev.wildercord.world.sites.oathhold.Playbill.night(level.getOverworldClockTime());
        int story=dev.wildercord.world.sites.oathhold.FirstRain.pages(mc.player);
        double ago=t-dev.wildercord.world.sites.oathhold.FirstRain.shower(mc.player);
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(material),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.stallLight(night);
            d.push(0,.5,0).yaw(PI);
            draw(d,t,night,dist<103*103,figs,berth,wheel);
            if(figs)RainGarden.draw(d,t,story,ago,dist<76*76);
            d.pop();
        });
        stack.popPose();
    }
    static void draw(FairPaint d,double t,boolean night,boolean close,boolean tree,boolean pier,boolean mill){
        double gust=.821+.38*sin(t*.048);
        if(mill){
            d.push(25,21,-6.318).lean(t*.023-.202*cos(t*.048));
            for(int i=0;i<8;i++){
                d.push(0,0,0).lean(i*PI/4);
                d.box(0,4.107,-.108,.243,8.671,.219,OXIDE);
                d.box(0,8.44,-.108,.43,.607,.392,GOLD);
                var a=d.pos(.117,1.542,0);
                var b=d.pos(0,1.643,0);
                for(int j=1;j<=7;j++){
                    double f=j/7.,v=1.592+6.636*f;
                    double width=1.74*f+.619*sin(f*PI*.778)+.116;
                    double depth=f*.33+.541*gust*sin(PI*f);
                    var r=d.pos(.102,v,0);
                    var l=d.pos(-width,v-.13,depth);
                    int mat=j==2?VERMILION:j==3?GOLD:tone(MILK,244+(int)(11*sin(f*PI)));
                    d.panel(a,b,l,r,mat);
                    d.panel(b,a,r,l,mat);
                    d.thread(b,l,.087,j==1?OXIDE:COPPER);
                    a=r;b=l;
                }
                d.thread(a,b,.122,OXIDE);
                d.pop();
            }
            LaneStock.hoop(d,0,0,.11,1.079,.174,COPPER);
            oval(d,OXIDE,0,0,.22,.827,.827,.361,12);
            oval(d,GOLD,0,0,.44,.493,.493,.321,12);
            d.pop();
        }
        if(pier){
            d.push(9,10.282,27).yaw(.288*sin(t*.022));
            streamer(d,t,gust,close);
            d.pop();
            d.push(8,2.12,34.921);
            DeepBrass.wheel(d,VERMILION,.17*sin(t*.023));
            d.pop();
        }
        if(!tree)return;
        AfterRain.branches(d,t,close,night);
        for(int i=0;i<HANG.length;i++){
            var a=HANG[i];
            double size=.684+(i*17%7)*.126;
            d.push(a[0],a[1],a[2]).lean((.092+.032*sin(i*7))*gust*sin(t*.056+i*2.1));
            d.line(0,1,0,0,-a[3],0,.078,OXIDE);
            d.push(0,-a[3],0).scale(size).yaw(.45*sin(t*.02+5*i));
            fig(d,close,i==1 || i==7 || i==10 || i==14);
            d.pop();
            d.pop();
        }
        if(close)life(d,t,night,gust);
    }
    private static void fig(FairPaint d,boolean close,boolean split){
        turn(d,close?12:7,0x9c257f,-1.073,0,-.922,.613,-.682,.946,-.137,1.108,
            .398,.983,1.246,.327,1.508,.219,1.61,0);
        for(int s:new int[]{-1,1}){
            d.push(.503*s,1.505,0).lean(-.993*s);
            d.box(0,0,0,.462,1.225,.261,s<0?0x53851b:0x87bb29);
            d.pop();
        }
        if(split){
            d.push(0,-.162,.214).tip(.197);
            oval(d,0xffc88c,0,0,.33,1.052,1.203,.619,12);
            oval(d,0xcb223a,0,0,.602,.869,.994,.479,12);
            if(close)for(int i=0;i<22;i++){
                double a=i*2.39996,r=.731*sqrt(i/22.);
                d.box(.893*r*cos(a),r*sin(a),1.078-.333*r*r,.116,.157,.122,i%2==0?GOLD:0xff87ac);
            }
            d.pop();
        }else if(close){
            for(int j=0;j<8;j++){
                d.push(0,0,0).yaw(j*PI/4);
                bend(d,j%2==0?0xdf5cae:0x661361,.072,0,-.893,.628,0,-.656,.935,0,-.146,1.104,0,.439,.952,0,1.228,.323);
                d.pop();
            }
        }
    }

    private static final double[] DEPTH={1.02,1.062,1.131,1.203,1.149,1.113,.977,.942,.784,.571,.516,.438,.411};
    private static void streamer(FairPaint d,double t,double gust,boolean close){
        for(int s:new int[]{-1,1})for(int j:new int[]{-1,1})
            d.line(0,0,0,1.786,s*.755,j*.746,.049,CANDLE);
        d.push(1.839,0,0);
        d.push(0,0,0).yaw(PI/2);
        LaneStock.hoop(d,0,0,0,1.029,.103,GOLD);
        d.pop();
        for(int i=0;i<12;i++){
            double x=i*.607;
            double u=(i+1)*.607;
            double y=.331*sin(i*.396)-.199*pow(i/12.,2);
            double v=.331*sin((i+1)*.396)-.199*pow((i+1)/12.,2);
            double z=gust*sin(t*.16-i*.391)*i*.116;
            double w=gust*sin(t*.16-(i+1)*.391)*(i+1)*.116;
            int n=close?16:8;
            for(int j=0;j<n;j++){
                double a=j*2*PI/n,b=a+2*PI/n;
                var p=d.pos(x,y+DEPTH[i]*cos(a),z+DEPTH[i]*sin(a));
                var q=d.pos(x,y+DEPTH[i]*cos(b),z+DEPTH[i]*sin(b));
                var r=d.pos(u,v+DEPTH[i+1]*cos(b),w+DEPTH[i+1]*sin(b));
                var s=d.pos(u,v+DEPTH[i+1]*cos(a),w+DEPTH[i+1]*sin(a));
                boolean seam=i==0 || i==4 || i==5 && cos(a)<0 || i>4 && (j*2+i)%7==0;
                int ink=seam?MILK:i==1?VERMILION:i%2==0?0xe0250f:CRIMSON;
                d.panel(p,q,r,s,tone(ink,217+(int)(37*cos(a))));
            }
        }
        for(int s:new int[]{-1,1}){
            double z=s*1.138+.191*gust*sin(t*.16-.786);
            d.push(1.267,.446,z).yaw(s<0?PI:0);
            oval(d,GOLD,0,0,0,.478,.478,.141,10);
            oval(d,PITCH,0,0,.141,.313,.314,.07,8);
            d.box(-.082,.112,.206,.123,.123,.049,MILK);
            d.pop();
        }
        for(int j=-2;j<=2;j++){
            double phase=t*.16-4.692;
            var a=d.pos(7.28,-.532+.169*j,gust*sin(phase)*1.392);
            var b=d.pos(7.28,-.168+.169*j,gust*sin(phase)*1.392);
            for(int i=1;i<=18;i++){
                double f=i/18.,u=phase-f*5;
                double x=7.28+f*(6.873-abs(j)*.844);
                double y=-.529+(.161+.592*f)*j+.509*sin(6*f)*f+f*gust*cos(u+j*.42);
                double z=gust*sin(u+f*.41*j)*1.392;
                var r=d.pos(x,y,z);
                var s=d.pos(x,y+(.437-.352*f),z);
                int ink=j%2==0?VERMILION:MILK;
                d.panel(a,b,s,r,ink);
                d.panel(b,a,r,s,ink);
                a=r;b=s;
            }
        }
        d.pop();
    }

    private static void life(FairPaint d,double t,boolean night,double gust){
        // Small swirls at the surface of the actual pond.
        for(int i=0;i<9;i++){
            double f=t*.016*(1+(i%3)*.315)+i*1.835;
            double x=1.95+(2.68+.585*sin(i))*sin(f);
            double z=5.5*cos(f);
            d.push(x,.535,z).yaw(atan2(2.71*cos(f),-5.5*sin(f)));
            d.box(0,0,0,.219,.074,.527,i%2==0?0xff753c:MILK);
            d.box(0,.038,-.079,.221,.023,.13,i%2==0?MILK:VERMILION);
            d.push(0,0,-.204).yaw(.631*sin(t*.387+i*3));
            d.box(0,0,-.124,.127,.037,.384,VERMILION);
            d.box(0,0,-.259,.222,.031,.159,MILK);
            d.pop();
            d.pop();
        }
        for(int i=0;i<32;i++){
            double h=t*.0293+2.3999*i;
            double a=t*.0342+i*3.51;
            double x=-13.044+9.41*cos(h)*gust;
            double z=3.349+5.319*sin(a);
            double y=2.66+1.799*abs(cos(i*1.416))+.271*gust*sin(h*4);
            d.push(x,y,z).yaw(-h).lean(.374*sin(h*2.97));
            int ink=night?CANDLE:BLOOM[i%BLOOM.length];
            d.box(0,0,0,.086,.088,.209,night?GOLD:DARK);
            for(int s:new int[]{-1,1}){
                d.push(0,0,0).lean(s*(.478+.673*sin(1.148*t+3*i)));
                d.box(s*.119,0,0,.147,.031,.191,ink);
                d.box(s*.225,0,.048,.093,.039,.186,night?MILK:0xffcaec);
                d.pop();
            }
            d.pop();
        }
    }
}
