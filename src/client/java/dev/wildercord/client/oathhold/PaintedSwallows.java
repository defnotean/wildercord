package dev.wildercord.client.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.SecondHelping;
import dev.wildercord.world.sites.oathhold.SwallowWall;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Daybreak above the north flight. The stone is visible from outside
 * the wall. On the stair itself you can count the sixteen individual
 * lamps in the cornice. One lights for every reply brought home. */
final class PaintedSwallows {
    private PaintedSwallows(){}
    private static final int SEAM=0x201643,BACK=0x132366;
    static int lamps(SecondHelping book){
        int n=0;
        for(var d:SchoolDish.ALL)if(book.returned(d))n|=1<<d.ordinal();
        return n;
    }

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=home.getX()+.5,y=home.getY()+SwallowWall.SUN-5,z=home.getZ()+SwallowWall.WALL;
        if(abs(eye.x-x)>89 || eye.z>z+.6 || eye.z<z-84 || abs(eye.y-y)>62 ||
            !camera.cullFrustum.isVisible(new AABB(x-17,y-15,z-21,x+17,y+14,z+.1)))return;
        var level=mc.level;
        var sun=home.offset(0,SwallowWall.SUN,SwallowWall.WALL);
        if(!level.hasChunkAt(sun) || !level.hasChunkAt(sun.east(15)) || !level.hasChunkAt(sun.west(15)) ||
            !level.getBlockState(sun).is(Blocks.OCHRE_FROGLIGHT) ||
            !level.getBlockState(sun.west(13).below(5)).is(Blocks.OCHRE_FROGLIGHT) ||
            !level.getBlockState(sun.east(13).below(5)).is(Blocks.OCHRE_FROGLIGHT))return;
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        double time=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int lit=lamps(SecondHelping.read(mc.player));
        boolean dark=Playbill.night(level.getOverworldClockTime());
        boolean fine=eye.distanceToSqr(x,y+4,z)<33*33;
        var feet=home.offset(8,4,-222);
        boolean rails=level.hasChunkAt(feet) && level.hasChunkAt(feet.west(16)) &&
            level.getBlockState(feet).is(Blocks.GOLD_BLOCK) && level.getBlockState(feet.west(16)).is(Blocks.GOLD_BLOCK);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.push(0,0,0).yaw(PI);
            draw(d,lit,time,dark,fine,rails);
            d.pop();
        });
        stack.popPose();
    }

    static void draw(FairPaint d,int lit,double time,boolean dark,boolean fine,boolean rails){
        d.preserveFaces();
        d.stallLight(dark);
        // Vary the glaze gently between neighbouring half-block tiles.
        for(int j=-13;j<=13;j++){
            int h=SwallowWall.roof(j);
            d.box(j,h*.5,.048,1,h,.096,SEAM);
        }
        d.push(0,0,0).tip(PI*.5);
        int count=fine?2:1;
        double size=1./count;
        for(int i=0;i<count*27;i++){
            int high=SwallowWall.roof(i/count-13)*count;
            for(int j=0;j<high;j++){
                double u=(i+.5)*size-13.5,v=(j+.5)*size;
                double halo=max(0,1-hypot(u*.59,v-5.85)/8);
                int k=floorMod(i*13+j*17+i*j*3,12);
                int ink=j<count?0x086485:j<count*3?0x135895:BACK;
                int pigment=brighten(ink,(int)(22*halo+k));
                d.patch(u,.099,-v,size-.015,size-.015,pigment);
                if(fine && k<7)d.patch(u,.103,-v-.225,.456,.018,brighten(pigment,22));
            }
        }
        d.pop();
        d.box(0,.287,.16,27.35,.411,.24,BRASS);
        d.box(0,.455,.285,27.35,.077,.1,LIGHT);
        d.box(0,.101,.254,27.35,.113,.161,RIM);
        double cx=0,cy=5.522;
        d.push(cx,cy,.218);
        for(int j=-3;j<=3;j++){
            double a=j*.407;
            double r=4.805-abs(j)*.19;
            shard(d,HONEY,BRASS,sin(a)*1.871,cos(a)*1.871,.028,
                sin(a)*r,cos(a)*r,.022,.433,.276,false);
        }
        glow(d);
        oval(d,BRASS,0,0,.045,2.26,2.14,.29,fine?22:13);
        oval(d,0xffb216,0,0,.155,2.037,1.96,.348,fine?20:12);
        if(fine){
            // Faceted central disc and a glimmer passing over its edge.
            for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){
                double r=hypot(i,j)/4.6;
                if(r>.938)continue;
                double h=.544-.18*r*r;
                int c=brighten(0xffa011,(int)(66*(1-r)+19*(j+4)));
                d.box(i*.412,j*.412,h,.403,.403,.064,c);
            }
            glint(d,.79,.62,.601,.126+.092*(1+cos(time*.072)),LIGHT);
        }
        d.pop();
        d.stallLight(dark);
        for(int s:SIDE){
            d.push(0,0,0).scale(s,1,1);
            SwallowCarving.breakers(d,fine);
            SwallowCarving.courier(d,fine);
            cornice(d,s,lit,time,dark,fine);
            if(rails)rail(d,dark);
            d.pop();
        }
    }

    private static void cornice(FairPaint d,int side,int lit,double time,boolean dark,boolean fine){
        // Rolled brass sweeps up into a shallow crown over the sun.
        double[] line={0,11.793,.236, 2.14,11.515,.236, 3.854,10.56,.236,
            5.19,8.956,.236, 11.81,8.956,.236, 13.36,7.39,.236,13.36,.30,.236};
        bend(d,RIM,.456,line);
        for(int i=2;i<line.length;i+=3)line[i]+=.127;
        bend(d,HONEY,.313,line);
        for(int i=1;i<line.length;i+=3)line[i]+=.109;
        for(int i=2;i<line.length;i+=3)line[i]+=.134;
        bend(d,LIGHT,.066,line);
        d.box(9.521,8.375,.161,7.044,.504,.153,0x11394b);
        for(int k=0;k<8;k++){
            // Order matches the two rows on the flip side of the chart.
            int n=side<0?k:15-k;
            double x=12.517-k*.895;
            boolean home=(lit&1<<n)!=0;
            double r=home?.26:.18;
            d.push(x,8.384,.334).lean(PI/4);
            d.box(0,0,0,.498,.498,.146,home?HONEY:0x916035);
            if(home)glow(d);
            d.box(0,0,.101,r*1.39,r*1.39,.147,home?0xff8b1a:0x133159);
            if(home)d.box(0,0,.204,.237,.237,.092,LIGHT);
            d.pop();
            if(home && fine)glint(d,x,8.394,.605,.24+.084*sin(time*.094+n),LIGHT);
            d.stallLight(dark);
        }
        for(int j=0;j<3;j++){
            double end=7.74+j*1.984;
            plume(d,0xdc8d2b,0x81411d,end-1.167,9.06,.15,end,10.42+(j==1?.85:0),.29,.742,-.307,true);
            beam(d,0xffcb60,.064,.071,end-1.13,9.01,.32,end-.40,10.04+(j==1?.493:0),.39);
        }
        for(int t:SIDE){
            d.box(15+t*1.28,5.84,1.021,.213,8.344,.25,0xffd883);
            d.box(15+t*.562,8.253,1.08,.116,1.801,.155,BRASS);
        }
        d.box(15,9.85,1.101,3.425,.234,.288,HONEY);
        d.box(15,1.815,1.16,3.188,.222,.278,HONEY);
        glow(d);
        glint(d,15,7.879,1.211,.428+.12*sin(time*.093),LIGHT);
        d.stallLight(dark);
    }
    private static void rail(FairPaint d,boolean dark){
        for(double dx:new double[]{-.44,.44}){
            beam(d,BRASS,.122,.237,8+dx,-13.943,18.99,8+dx,1.036,4.01);
            beam(d,LIGHT,.138,.073,8+dx,-13.826,18.99,8+dx,1.153,4.01);
        }
        for(int i=2;i<=14;i+=4){
            double y=i-15,z=19.5-i;
            d.box(8,y+1.982,z,1.256,.173,1.256,HONEY);
            d.box(8,y+1.048,z,1.151,.124,1.124,BRASS);
            for(int t:SIDE)for(int u:SIDE)
                d.box(8+t*.47,y+1.5,z+u*.47,.12,1.044,.12,BRONZE_RAIL);
            glow(d);
            glint(d,8,y+1.57,z+.53,.233,LIGHT);
            d.stallLight(dark);
        }
    }
    private static final int BRONZE_RAIL=0xf4aa32;
}
