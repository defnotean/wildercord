package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.EightEnds;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** The four houses fly their own silks. Each archer sees the marks
 * they earned on the boards under the eaves. */
public final class OrderSilks {
    private OrderSilks(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int[] CLOTH={0xcb2242,0x224fb4,0x0a805f,0x7433a5};
    private static final int IVORY=0xffefc4;
    private static final int[] SIDES={-1,1};
    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        Vec3 eye=camera.pos;
        var center=play.origin().offset(-74,16,-100);
        double x=center.getX()+.5,y=center.getY(),z=center.getZ()+.5;
        if(eye.distanceToSqr(x,y+7,z-36)>22201)return;
        if(!camera.cullFrustum.isVisible(new AABB(x-21,y,z-91,x+23,y+20,z+23)))return;
        var range=center.offset(-9,0,-58);
        var ring=center.offset(-9,1,-17);
        boolean showEnds=level.hasChunkAt(range) && level.getBlockState(range).is(Blocks.GILDED_BLACKSTONE)
                && eye.distanceToSqr(x,y+5,z-75)<9200;
        boolean showPass=level.hasChunkAt(ring) && level.getBlockState(ring).is(Blocks.GILDED_BLACKSTONE)
                && eye.distanceToSqr(x,y+7,z-10)<9200;
        if(!showPass && !showEnds)return;
        int results=EightEnds.scores(mc.player);
        boolean night=Playbill.night(Math.floorMod(level.getOverworldClockTime(),24000));
        float delta=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double wind=(level.getGameTime()%14400+delta)*PI/40;
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            if(showEnds)archery(d,results,wind);
            if(showPass)terraces(d,wind);
        });
        stack.popPose();
    }

    // Relief on each standard reads as a separate device in silhouette.
    private static void crest(FairPaint d,int which){
        switch(which){
            case 0 -> {
                for(int i=0;i<9;i++){
                    d.push(0,0,0).lean(i*PI*2/9);
                    d.box(0,.458,0,.139,.548,.049,GOLD);
                    d.box(0,.724,.009,.093,.219,.068,CANDLE);
                    d.pop();
                }
                d.push(0,0,.047).lean(PI/4);
                d.box(0,0,0,.469,.469,.069,IVORY);d.pop();
            }
            case 1 -> {
                for(int s:SIDES){
                    d.push(0,0,0).lean(s*PI/4);
                    d.box(0,.18,0,.122,1.431,.06,IVORY);
                    d.box(0,-.309,.043,.639,.122,.074,GOLD);
                    d.box(0,-.541,.035,.161,.416,.099,GOLD);
                    d.pop();
                }
            }
            case 2 -> {
                d.box(0,-.177,0,.131,1.518,.082,GOLD);
                for(int s:SIDES){
                    d.push(s*.273,.319,.077).lean(s*.683);
                    d.box(0,0,0,.351,.917,.085,IVORY);
                    d.pop();
                }
                d.push(0,.66,.095).lean(PI/4);
                d.box(0,0,0,.532,.532,.089,CANDLE);d.pop();
            }
            case 3 -> {
                for(int s:SIDES){
                    d.line(0,-.644,0,s*.78,.786,0,.091,GOLD);
                    for(int j=0;j<3;j++){
                        d.push(s*(.44+j*.149),-.223+j*.338,0).lean(s*.407);
                        d.box(0,0,0,.62,.17,.079,IVORY);
                        d.pop();
                    }
                }
                Theatre.star(d,0,0,.07,.482,CANDLE);
            }
            default -> throw new IllegalArgumentException();
        }
    }

    private static void plaque(FairPaint d,int i){
        d.box(0,0,-.023,2.236,2.328,.113,GOLD);
        d.box(0,0,.04,2.031,2.307,.071,CLOTH[i]);
        for(int j=0;j<4;j++){
            d.box(0,-1.246-j*.21,-.013,2.23-j*.559,.255,.149,GOLD);
            d.box(0,-1.201-j*.21,.066,1.926-j*.553,.32,.065,CLOTH[i]);
        }
        d.push(0,0,.166);
        crest(d,i);
        d.pop();
        d.box(0,1.231,-.063,2.69,.149,.161,COPPER);
        for(int s:SIDES)d.box(s*1.364,1.231,0,.231,.226,.276,GOLD);
    }

    private static void ribbon(FairPaint d,double t,int color,double length){
        // Two tails separate as they stream over the onlookers.
        for(int i=0;i<18;i++){
            double a=i/18.0;
            double y=-1.644+.235*sin(2*t-11*a)+.245*cos(5.7*a+.68*t);
            double z=a*.62*sin(13*a-t);
            double h=1.277*(1-.73*a);
            int ink=tone(color,(int)(217+36*cos(11*a-2*t)));
            d.push(.222+a*length,y,z).yaw(-.45*a*cos(13*a-t)).lean(.205*sin(11*a-t));
            d.box(0,.422*a,0,.164+length/18,h,.116,ink);
            d.box(0,-.45*a,0,.165+length/18,h,.096,ink);
            d.box(0,h*.5+.422*a,.036,.112+length/18,.102,.129,GOLD);
            d.pop();
        }
    }

    private static void terraces(FairPaint d,double t){
        for(int s:SIDES){
            double z=s*17;
            int c=s>0?0:1;
            for(int u:SIDES){
                double x=9*u;
                d.push(x,8.694,z+.601).scale(1.355);
                crest(d,u>0?1:0);
                d.pop();
                d.push(x,8.694,z-.601).yaw(PI).scale(1.355);
                crest(d,u>0?1:0);
                d.pop();
                d.push(x,14.625,z);
                ribbon(d,t+.71*z,u<0?CLOTH[0]:CLOTH[1],6.162);
                d.pop();
            }
            for(int i=0;i<24;i++){
                double u=i*.75-9;
                double y=12.622+.01981*u*u;
                double b=12.622+.01981*(u+.75)*(u+.75);
                d.line(u,y,z,u+.75,b,z,.051,COPPER);
                int ink=i%3==1?GOLD:CLOTH[c];
                d.push(u+.375,(y+b)*.5,z).lean(.039*u).tip(.29*sin(t*1.5+.4*i));
                for(int j=0;j<5;j++)d.box(0,-.094-j*.144,0,.639-.128*j,.183,.091,ink);
                d.pop();
            }
        }
        for(int s:SIDES){
            for(int axis:SIDES)for(int k=-1;k<=1;k++){
                double z=10*axis+k*2.163;
                if(k==0)continue;
                d.push(11.43*s,2.074,z).yaw(-s*PI/2).scale(.456);
                plaque(d,s<0?0:1);d.pop();
            }
            // A rack with a different shaft, shoe and spearhead for
            // each pair of students beside the two tilting rails.
            for(int slot=0;slot<9;slot++){
                double z=-48.668+slot*1.306;
                d.push(4.468*s,2.556,z).yaw(-s*PI/2).tip(-.086);
                int ink=CLOTH[(slot+(s<0?2:0))%4];
                double height=slot%3==0?3.5:slot%3==1?2.951:3.278;
                d.box(0,.95,0,.138,4.85,.138,slot%2==0?0xa04720:0x662d20);
                for(int k=0;k<=4;k++)d.box(0,k*.224,0,.16,.117,.169,k%2==0?ink:COPPER);
                d.box(0,-1.36,0,.218,.296,.211,GOLD);
                d.box(0,height-.346,0,.235,.386,.228,GOLD);
                for(int k=0;k<4;k++)
                    d.box(0,height+k*.198,0,.42-k*.098,.239,.161,k==3?IVORY:0xb1b8cc);
                for(int k=0;k<6;k++)d.box(k*.062,height-.62-.2*k,.156,.409-k*.048,.211,.033,ink);
                d.pop();
            }
        }
    }
    private static void archery(FairPaint d,int results,double wind){
        for(int i=0;i<4;i++){
            int x=EightEnds.laneX(i)+74;
            d.push(x,7.245,-82.731).scale(1.441);
            plaque(d,i);
            d.pop();
            d.push(x,17.462,-85.11);
            ribbon(d,wind+i*.913,CLOTH[i],5.939);
            d.pop();
            d.push(x,6.785,-55.24);
            d.box(0,0,-.179,1.732,1.469,.254,0x46283a);
            d.box(0,0,-.042,1.599,1.319,.138,CLOTH[i]);
            d.push(0,0,.073).scale(.598);crest(d,i);d.pop();
            d.pop();
            for(int j=0;j<2;j++){
                int k=2*i+j,sign=j==0?-1:1;
                int mark=EightEnds.best(results,k);
                d.push(x+sign,2.5,-83.458);
                // Real front face remains unobscured. Every ring fits
                // into the one-block square the arrow can actually hit.
                d.push(0,0,0).tip(PI/2);
                for(int q=0;q<5;q++){
                    double size=.506-q*.101;
                    int ink=q==4?GOLD:q%2==0?0xbd1d25:0xfff1bd;
                    band(d,q*.009,size,q*.009+.004,max(0,size-.111),ink,20);
                }
                d.pop();
                d.box(0,1.464,-.006,1.314,1.055,.213,COPPER);
                d.box(0,1.464,.116,1.18,.946,.107,0x282436);
                if(mark==15)Theatre.star(d,0,1.489,.224,.409,CANDLE);
                else if(mark>0){
                    for(int u=0;u<mark;u++){
                        d.box((u%5-2)*.189,1.213+u/5*.267,.232,.146,.214,.086,u<10?0x72ddf8:GOLD);
                    }
                }else{
                    d.box(0,1.444,.193,.379,.086,.062,IVORY);
                }
                d.pop();
            }
            // A longbow and quiver on each table.
            d.push(x+2,2,-58);
            d.box(0,.076,0,.859,.148,.741,OXIDE);
            for(int s:SIDES){
                for(int j=0;j<5;j++){
                    double a=j*.244,b=(j+1)*.244;
                    d.line(s*.48*sin(a),.481+.74*cos(a),-.124,
                        s*.48*sin(b),.481+.74*cos(b),-.124,.064,j%3==0?GOLD:0xcb7e27);
                }
                d.line(0,.478,.21,s*.467,.724,-.124,.02,IVORY);
            }
            d.box(0,1.211,-.124,.358,.152,.131,0x833616);
            d.box(0,.653,-.253,.123,1.133,.171,OXIDE);
            d.box(0,1.105,-.217,.269,.101,.413,COPPER);
            d.push(-1.296,-.966,0);
            turn(d,10,OXIDE,-.061,.313,.831,.439,.862,.375,.695,0);
            rim(d,.698,.473,.111,.113,GOLD,10);
            for(int j=0;j<7;j++){
                double a=j*PI*2/7;
                d.push(.236*cos(a),.723,.236*sin(a)).yaw(-a).lean(-.158+sin(i+j*7)*.112);
                double height=1.247+.107*cos(j);
                d.box(0,height*.5,0,.046,height,.04,COPPER);
                d.box(0,height-.15,0,.137,.364,.049,j%2==0?CLOTH[i]:IVORY);
                d.pop();
            }
            d.pop();
            d.pop();
        }
    }
}
