package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.WildCamp;
import dev.wildercord.world.sites.oathhold.WildCamp.Act;
import dev.wildercord.world.sites.oathhold.SixPrints;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Each wagon has a little stage and a movable brass printing arm.
 * First comes a gilt dedication to the missing subject. A finished
 * study fills the empty frame and brings a young animal to the show. */
final class WildEvening {
    private static final Identifier PLATES=Wildercord.id("textures/gui/city_wild.png");
    private WildEvening(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dx=abs(eye.x-home.getX()),dz=abs(eye.z-home.getZ());
        if(abs(max(dx,dz)-930)>69 || min(dx,dz)>108 || abs(eye.y-home.getY())>81)return;
        var world=mc.level;
        var book=SixPrints.read(mc.player);
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var c:WildCamp.ALL){
            double x=home.getX()+c.x+.5,z=home.getZ()+c.z+.5,y=home.getY();
            double dist=eye.distanceToSqr(x,y+5,z);
            if(dist>68*68 || !camera.cullFrustum.isVisible(new AABB(x-12,y,z-12,x+12,y+16,z+12)))continue;
            var key=home.offset(c.point(0,1,4));
            var desk=home.offset(c.point(0,2,2));
            if(!world.hasChunkAt(key) || !world.hasChunkAt(desk) || !world.getBlockState(key).is(Blocks.CHISELED_TUFF)
                    || !world.getBlockState(desk).is(Blocks.CARTOGRAPHY_TABLE))continue;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            boolean full=book.done(c);
            double yaw=atan2(c.face.getStepX(),c.face.getStepZ());
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();
                d.push(0,0,0).yaw(yaw);
                booth(d,c,t,full,dist<19*19?2:dist<31*31?1:0);
                d.pop();
            });
            if(full)ctx.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(PLATES),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(yaw);
                print(d,c,t);
                d.pop();
            });
            stack.popPose();
        }
    }
    private static void frame(FairPaint d,WildCamp c,double t){
        d.push(0,6.884,-2.852).lean(.029*sin(.052*t+c.slot())).tip(-.094);
    }
    static void print(FairPaint d,WildCamp c,double t){
        frame(d,c,t);
        d.print(4.164,.194,(c.slot()*64+.32f)/384,.0032f,(c.slot()*64+63.68f)/384,.6368f);
        d.pop();
    }
    static void booth(FairPaint d,WildCamp c,double t,boolean full,int k){
        int accent=HearthAnimal.color(c);
        double press=sin(t*.114+c.slot()),v=t*.051+c.slot();
        var a=c.act(t,full);
        for(int s:SIDE){
            // A pair of curved rails supporting the print.
            stem(d,RIM,.843,6,5.93*s,5.74,-1.174,.164,4.532*s,8.971,-2.472,.151,2.824*s,9.805,-2.878,.112,
                1.971*s,9.595,-2.878,.097,1.397*s,8.723,-2.842,.064);
            rod(d,HONEY,.127,s*5.923,6.016,-1.199,s*1.912,8.643,-2.872);
            shard(d,accent,HONEY,2.9*s,9.473,-2.744,3.49*s,10.62,-2.785,.716,.409,false);
            for(int i=0;i<(k>0?5:2);i++){
                double r=.12*sin(.081*t+i);
                double x=(2.442+.505*i)*s;
                double y=9.633-.12*i-.052*i*i;
                double z=-2.735+.16*i;
                plume(d,i%2==0?accent:HONEY,BRASS,x,y,z,x+s*(.373+r),y+.642,z,.517,.151,false);
                double h=.703+.706*sin(.71*i);
                tassel(d,i%2==1?accent:CORAL,x,y,z+.357,h+.224,r);
            }
        }
        frame(d,c,t);
        d.box(0,0,0,4.36,4.36,.197,INDIGO);
        for(int i=0;i<4;i++){
            d.push(0,0,0).lean(PI*.5*i);
            d.box(0,2.173,0,4.526,.213,.34,OXIDE);
            d.box(0,2.227,.19,4.327,.09,.092,BRASS);
            d.box(0,2.129,.181,4.26,.065,.057,LIGHT);
            shard(d,accent,HONEY,1.861,1.859,.184,2.37,2.372,.184,.491,.258,false);
            if(k>0){
                d.box(0,2.019,.116,3.618,.069,.05,GOLD);
                for(int j=-4;j<=4;j++)
                    d.box(.399*j,2.218,.239,.229,.071,.034,j%2==0?accent:GOLD);
            }
            d.pop();
        }
        if(!full){
            d.push(0,0,.141);
            halo(d,1.493,.129,k>0?28:14);
            for(int i=0;i<12;i++){
                d.push(0,0,0).lean(i*PI/6+.173*sin(v)).scale(i%3==0?1:.891);
                shard(d,i%2==1?GOLD:accent,LIGHT,0,1.177,0,0,1.729,0,.22,.166,false);
                d.pop();
            }
            // An invitation to draw. Quill, nib, slit and shaft.
            d.push(-.173,-.201,.077).lean(-.64);
            shard(d,GOLD,LIGHT,0,-1.096,.031,0,-.208,0,.44,.096,false);
            for(int s:SIDE)for(int j=0;j<6;j++)
                plume(d,j%2==0?accent:SILK,GOLD,0,-.437+j*.281,.019,s*(.443-.039*j),.197+j*.246,.071,.382,0,false);
            rod(d,GOLD,.094,0,-.429,.079,0,1.437,.109);
            d.pop();
            glint(d,-.953,.61,.127,.281+.052*press,LIGHT);
            glint(d,.799,-.522,.123,.163,accent);
            d.pop();
        }
        d.pop();
        if(k>0){
            desk(d,t,accent,k);
            for(int s:SIDE){
                for(int j=0;j<7;j++){
                    double x=s*(4.138+.14*(j%2)+.111*sin(6.262*j+1.341*s));
                    double z=.096-.36*j;
                    double h=.332+.297*cos(5.27*j)+.137*(j%3);
                    d.push(x,2.004,z).lean(-s*.427+.114*sin(.094*t+j)).yaw(-s*.436);
                    plume(d,0x72b141,LEAD,0,0,0,-.359,h+.468,0,.417,0,false);
                    plume(d,0x16805b,LEAD,0,0,0,.218,h+.421,.149,.361,0,false);
                    shard(d,j%2==0?accent:CORAL,HONEY,0,h+.122,0,0,h+.769,0,.323,.251,false);
                    d.pop();
                }
            }
        }
        HearthAnimal.draw(d,c,t,a,k);
        if(full){
            double r=t-18;
            var b=c.act(r,true);
            double x=b.x()*.843,z=b.z()*.536+.846;
            double y=c==WildCamp.MOTH?b.y()-.793:2+.635*(b.y()-2);
            d.push(x,y,z).scale(.579);
            var child=new Act(0,0,0,b.yaw()-.489*sin(.087*t),b.stride(),b.pace(),b.rest(),b.trick(),1);
            HearthAnimal.draw(d,c,r,child,k>1?1:0);
            d.pop();
            for(int i=0;i<(k>0?14:6);i++){
                double q=t*.01224+i*.1367;
                q-=floor(q);
                double phase=i+q*PI*2;
                glint(d,x+(squash(a.x()-x)+.779)*sin(phase),y+.29+2.488*q,z+.629*cos(phase),
                    .095*sin(q*PI),i%2==0?HONEY:accent);
            }
        }
    }
    private static double squash(double x){return min(abs(x)*.656,.983);}
    private static void desk(FairPaint d,double t,int accent,int k){
        d.push(0,3,2);
        d.box(0,.066,0,3.219,.117,1.073,OXIDE);
        d.box(0,.149,0,3.27,.068,1.103,HONEY);
        d.box(0,.193,0,3.062,.026,.986,INDIGO);
        for(int s:SIDE){
            d.push(0,.376,.073).lean(-.219*s);
            d.box(.379*s,0,0,.766,.137,.84,SILK);
            d.box(.379*s,-.091,0,.79,.066,.89,CORAL);
            d.box(.379*s,.082,0,.671,.052,.777,SNOWCAP);
            if(k>1)for(int i=0;i<7;i++)d.patch(s*.329,.113,(i-3)*.082,.437+.114*cos(i),.031,i==0?accent:LEAD);
            d.pop();
            d.push(1.149*s,.212,0);
            turn(d,8,s<0?JADE:accent,0,.166,.091,.217,.244,.121,.302,.093);
            rim(d,.294,.098,.074,.023,GOLD,8);
            if(s<0){
                d.push(0,.257,0).lean(.416+.137*sin(t*.113));
                rod(d,BRASS,.042,0,0,0,0,.827,0);
                plume(d,SNOWCAP,HONEY,0,.186,0,.097,1.082,.181,.305,.212,true);
                d.pop();
            }else turn(d,8,RIM,.306,.059,.348,.093,.41,0);
            d.pop();
        }
        d.pop();
    }
}
