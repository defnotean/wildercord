package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.HighBadges.*;
import dev.wildercord.world.sites.oathhold.GateLivery;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** The processional way. The two ends of a gate have different depths,
 * so the suspended silk has a proper back. No level is captured by a draw. */
final class HighDrapes {
    private HighDrapes(){}
    private static final double[] SEAM={-.247,-.322,-.495,-.862,-3.331,-7.942,-11.218,-11.491,-12.829,-13.117};
    private static final double[] BORDER={0,.061,.123,.267,.379,.465,.489,.654,.767,.871,.946,1};
    private static final int[] BRIGHT={102,228,166,249,188,104,124,236,173,251,193};

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.y-home.getY()-13)>103)return;
        for(var gate:GateLivery.ALL){
            double x=home.getX()+gate.x(0,0)+.5,z=home.getZ()+gate.z(0,0)+.5,y=home.getY();
            double dist=eye.distanceToSqr(x,y+10,z);
            if(dist>137*137 || !camera.cullFrustum.isVisible(new AABB(x-21,y,z-21,x+21,y+25,z+21)))continue;
            // Do not dress an older crossing, an ungenerated gate or an
            // empty chunk just because a camera is close to the plan.
            var world=mc.level;
            boolean fixed=true;
            for(int u:SIDE)for(int v:SIDE){
                var b=home.offset(gate.x(u*6,v*5),18,gate.z(u*6,v*5));
                if(!world.hasChunkAt(b) || !world.getBlockState(b).is(Blocks.OCHRE_FROGLIGHT))fixed=false;
            }
            if(!fixed)continue;
            int lod=dist<39*39?2:dist<76*76?1:0;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            boolean dark=Playbill.night(world.getOverworldClockTime());
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.push(0,0,0).yaw(gate.angle());
                draw(d,gate,t,dark,lod);
                d.pop();
            });
            stack.popPose();
        }
    }

    static void draw(FairPaint d,GateLivery g,double t,boolean dark,int lod){
        d.preserveFaces();
        var m=livery(g.face());
        d.stallLight(dark);
        if(!g.stair()){
            d.push(0,0,-11.731).yaw(PI);
            for(int s:SIDE){
                d.push(13.413*s,22.079,.122).yaw(-.041*s);
                banner(d,g,m,t+24*s,lod);
                d.pop();
            }
            d.pop();
            d.push(0,0,-6.78).yaw(PI);
            swag(d,g,m,t,lod);
            d.pop();
        }
        d.push(0,0,6.842);
        swag(d,g,m,t+97,lod);
        d.pop();
        ProcessionalLights.hang(d,g,m,t,dark,lod);
        if(lod>0 && !g.stair()){
            d.stallLight(dark);
            compass(d,m,2.013);
        }
    }

    private static void compass(FairPaint d,Silk m,double y){
        d.push(0,y,0).tip(-PI/2);
        for(int i=0;i<32;i++){
            double a=i*PI/16,b=(i+1)*PI/16;
            for(int side:SIDE){
                double r=side==1?3.453:2.922;
                d.panel(d.pos(sin(a)*r,cos(a)*r,0),d.pos(sin(a)*(r+.149),cos(a)*(r+.149),0),
                    d.pos(sin(b)*(r+.149),cos(b)*(r+.149),0),d.pos(sin(b)*r,cos(b)*r,0),i%2==0?HONEY:CANDLE);
            }
            d.push(0,0,.001).lean(a);
            tile(d,-.056,3.115,.056,i%4==0?3.452:3.328,i%4==0?m.silk():HONEY);
            d.pop();
        }
        for(int i=0;i<8;i++){
            d.push(0,0,.009).lean(i*PI/4);
            double r=i%2==0?4.275:2.746;
            for(int s:SIDE){
                var tip=d.pos(0,r,0);
                d.panel(d.pos(0,.361,.019),tip,d.pos(.529*s,1.114,0),d.pos(.119*s,.532,.002),s==1?CANDLE:BRASS);
            }
            d.pop();
        }
        d.push(0,0,.036).lean(PI/4);
        tile(d,-.449,-.449,.449,.449,GOLD);
        d.pop();
        d.pop();
    }
    private static void tile(FairPaint d,double x,double y,double a,double b,int ink){
        d.panel(d.pos(x,y,0),d.pos(a,y,0),d.pos(a,b,0),d.pos(x,b,0),ink);
    }

    private static void swag(FairPaint d,GateLivery g,Silk m,double t,int lod){
        // Four spans with the heaviest fall in the two centre bays.
        for(int s:SIDE){
            d.push(0,0,0).scale(s,1,1);
            fold(d,m,t*s,0,19.06,4.744,19.983,1.671,lod);
            fold(d,m,t*s,4.744,19.983,8.929,14.794,2.073,lod);
            pin(d,m,4.744,19.983,.169,.863,t,lod);
            pin(d,m,8.929,14.794,.158,1.227,t+s,lod);
            if(lod!=0){
                rod(d,BRASS,.141,4.744,19.96,-.176,4.744,20.503,-.477);
                rod(d,HONEY,.116,4.744,19.96,.034,5.747,19.516,-.288);
            }
            d.pop();
        }
        rod(d,HONEY,.116,0,18.924,0,0,22.48,-.041);
        d.push(0,19.131,.197);
        d.box(0,.314,0,.39,.531,.274,GOLD);
        glint(d,0,.29,.12,.571,LIGHT);
        d.pop();
        d.push(0,17.477,.448).lean(.041*sin(.051*t));
        if(g.outer()){
            for(int s:SIDE){
                plume(d,m.silk(),HONEY,.242*s,.157,0,1.744*s,.897,-.075,.64,-s*.27,lod>0);
                plume(d,GOLD,HONEY,.219*s,.078,0,1.542*s,.428,-.069,.473,-s*.13,lod>0);
            }
        }
        if(lod==2)halo(d,.701,.074,16);
        sun(d,1.274,lod==0?6:8);
        d.push(0,0,.254).scale(1.185);
        stone(d,m.stone(),0,0,0,.626,.79);
        d.pop();
        d.pop();
    }
    private static void pin(FairPaint d,Silk m,double x,double y,double z,double r,double t,int lod){
        d.push(x,y,z);
        d.box(0,0,-.273,.616,.553,.717,RIM);
        if(lod>0){
            stone(d,m.stone(),0,0,.1,.666,.865);
            tassel(d,HONEY,0,-.09,.217,1.369*r,.11*sin(t*.036+x));
        }else d.box(0,-.38,.071,.249,1.19,.284,GOLD);
        d.pop();
    }

    private static void fold(FairPaint d,Silk m,double t,double x,double y,double a,double b,double dip,int lod){
        int count=lod==2?20:lod==1?12:6;
        Vector3f[] last=new Vector3f[BORDER.length],next=new Vector3f[BORDER.length];
        for(int i=0;i<=count;i++){
            double u=(double)i/count;
            double k=4*u*(1-u);
            double base=y+(b-y)*u-dip*k;
            double len=.218+1.977*k;
            double wave=.149*sin(t*.049+u*2.388+x)*k;
            for(int j=0;j<BORDER.length;j++){
                double v=BORDER[j];
                double z=.075+k*(.198*cos(v*PI*4+.412)+.146*v+wave*v);
                var p=next[j]=d.pos(x+(a-x)*u,base-v*len,z);
                if(i==0 || j==0)continue;
                int ink=j<7?m.dye():j<11?m.silk():GOLD;
                d.panel(last[j],p,next[j-1],last[j-1],tone(ink,BRIGHT[j-1]));
            }
            if(lod>0 && i%2==1){
                double h=(.114+.23*k)*(i%4==1?.97:.644);
                d.box(x+(a-x)*u,base-len+.011-h*.5,.074+k*(.198*cos(.412)+.146+wave),.086,h,.102,GOLD);
            }
            var swap=last;last=next;next=swap;
        }
    }

    private static void banner(FairPaint d,GateLivery gate,Silk m,double t,int lod){
        d.box(0,.011,-.093,6.052,.253,.303,STEEL);
        d.box(0,.139,-.1,6.218,.069,.159,HONEY);
        for(int s:SIDE){
            d.push(0,0,0).scale(s,1,1);
            d.box(2.413,0,-.118,.369,.414,.422,GOLD);
            d.box(1.89,.026,-.484,.227,.491,1.144,COPPER);
            if(lod>0){
                // The crossarm coils back on itself.
                stem(d,HONEY,1,5,2.736,0,-.099,.083,3.198,0,-.099,.122,3.199,.45,-.099,.089,
                    2.726,.417,-.099,.077,2.728,.252,-.099,.055,2.918,.271,-.099,.033);
                stone(d,m.stone(),2.42,.045,.164,.37,.36);
                tassel(d,HONEY,2.97,-.035,-.076,1.589,.121*sin(.071*t));
            }
            d.pop();
        }
        for(int j=-3;j<=3;j++)d.box(.68*j,-.164,-.091,.179,.51,.387,GOLD);
        // Perpendicular pleats run the whole height of the cloth.
        int n=lod==2?32:lod==1?20:12;
        for(int i=0;i<n;i++){
            double u=2.*i/n-1,v=2.*(i+1)/n-1;
            int shade=(int)(199+48*cos(4*PI*(u+v)+.583));
            for(int j=0;j<SEAM.length-1;j++){
                double top=SEAM[j],bottom=SEAM[j+1];
                int c=j==1 || j==6 || j==8?GOLD:j==2?m.shade():m.dye();
                d.panel(cloth(d,u,bottom,t),cloth(d,v,bottom,t),cloth(d,v,top,t),cloth(d,u,top,t),tone(c,shade));
            }
        }
        for(int i=-2;i<=2;i++){
            double u=.5*i,ax=u*2.208;
            if(lod!=0){
                // The free tuft has the same local wind function as its seam.
                tassel(d,HONEY,ax,fall(u,-13.088),blow(u,-13.102,t),i%2==0?1.248:.791,.091*sin(t*.062+i));
                if(abs(i)==2){
                    var a=cloth(d,u,-.247,t);
                    for(int j=1;j<=10;j++){
                        var b=cloth(d,u,-.247-j*1.281,t);
                        d.thread(a,b,.057,GOLD);
                        a=b;
                    }
                }
            }
        }
        if(lod>0){
            for(int s:SIDE){
                double y=s>0?-1.516:-9.565;
                d.box(0,y,.305,.083,2.043,.113,HONEY);
                stone(d,m.stone(),0,y,.341,.487,.681);
                for(int j:SIDE)glint(d,.309*j,y,.372,.213,CANDLE);
            }
        }
        d.push(0,-5.432,.351);
        badge(d,gate.face(),1.982,t,lod);
        d.pop();
    }
    private static double fall(double u,double y){
        // The hem drops at the middle and at both outer corners.
        return y-step(-y,8,11.19)*1.086*abs(2*abs(u)-1);
    }
    private static double blow(double u,double y,double t){
        return .115*cos(8*PI*u)+.124+.171*step(-y,1,14)*sin(t*.053+u*3.21+y*.281);
    }
    private static Vector3f cloth(FairPaint d,double u,double y,double t){
        return d.pos(u*2.208,fall(u,y),blow(u,y,t));
    }
}
