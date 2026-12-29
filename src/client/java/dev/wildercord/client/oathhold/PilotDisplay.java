package dev.wildercord.client.oathhold;

import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.world.sites.oathhold.PilotChart;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The pilot's table. Aim at a vessel to read its name and the actual
 * foot of the gangway. The plate is depth tested in the room. */
final class PilotDisplay {
    private PilotDisplay(){}
    private static final int INK=0x102449, PEARL=0xfff5db, JADE=0x3ac292, FIRE=0xf34e29, AMBER=0xed601f;
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos city,Identifier mat){
        var camera=c.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=city.getX()+518.5,y=city.getY(),z=city.getZ()+.5;
        if(eye.y<y+13 || eye.y>=y+24 || abs(eye.x-x)>16 || abs(eye.z-z)>24 ||
                !camera.cullFrustum.isVisible(new AABB(x-5,y+14,z-5,x+5,y+20,z+5)))return;
        var level=mc.level;
        var coast=city.offset(514,14,0);
        if(!level.hasChunkAt(coast))return;
        boolean old=!level.getBlockState(coast).is(REDSTONE_BLOCK);
        if(old && !level.getBlockState(coast.above(2)).is(REDSTONE_BLOCK))return;
        var base=city.offset(518,old?16:15,0);
        for(var b:PilotChart.FLEET){
            var mark=base.offset(b.east,0,b.south);
            if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(old?b.original:b.felt) ||
                    !level.getBlockState(mark.above()).isAir())return;
        }
        var zero=new Vec3(x,y+(old?17:15.0625),z);
        var relative=eye.subtract(zero);
        boolean near=relative.lengthSqr()<12*12;
        var selected=near?PilotChart.sight(relative,
            new Vec3(camera.orientation.transform(new Vector3f(0,0,-1)))):null;
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(-relative.x,-relative.y,-relative.z);
        boolean night=Playbill.night(level.getOverworldClockTime());
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            if(!old){
                light(d,3,-1);
                light(d,4,-4);
            }
            for(var ship:PilotChart.FLEET){
                d.push(ship.east,0,ship.south).yaw(ship.heading()<0?PI:0);
                d.box(0,.029,0,.821,.068,.48,ship==selected?GOLD:INK);
                d.push(0,.055,0).scale(.018);
                model(d,ship,near);
                d.pop();
                d.pop();
            }
        });
        if(selected!=null){
            stack.translate(selected.east,1.82,selected.south);
            RenderCompat.rotate(stack,camera.orientation);
            float scale=(float)min(1,relative.distanceTo(new Vec3(selected.east,1.82,selected.south))*.174);
            stack.scale(scale,scale,scale);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.box(0,0,0,3.78,.734,.062,GOLD);
                d.box(0,0,.033,3.725,.68,.036,INK);
            });
            BirdsongWalk.label(c,mc,0,.136,.066,0,selected.title(),3.46F,.035F,0xffdc86);
            BirdsongWalk.label(c,mc,0,-.135,.064,0,selected.direction(city),3.53F,.024F,PEARL);
        }
        stack.popPose();
    }

    private static void light(FairPaint d,int x,int z){
        d.push(x,-.063,z);
        turn(d,8,COPPER,0,.24,.075,.188,.086,.133);
        turn(d,8,PEARL,.085,.124,.224,.124);
        turn(d,8,GOLD,.222,.172,.299,0);
        d.pop();
    }

    private static int colour(PilotChart f){
        return switch(f){
            case CROWN->0x2558c8;
            case KITE->0xda2839;
            case HART->PEARL;
            case BELL->0x298654;
            case SCHOOL->0x8536c5;
            case SALT->AMBER;
        };
    }

    // Coordinates follow Shipwright. Local X is forward and Z is
    // starboard. Keep each model inside its own stretch of water.
    private static void model(FairPaint d,PilotChart f,boolean near){
        double len=f.length(),r=f.beam();
        int dye=colour(f);
        double h=switch(f){case HART->7;case SALT->5;default->8;};
        for(int side:SIDES){
            double z=side*r;
            var a=d.pos(-len*.91,h,z*.49);
            var b=d.pos(-len*.36,h,z);
            var c=d.pos(len*.44,h,z*.88);
            var e=d.pos(len,h+2,0);
            var v=d.pos(-len*.71,0,0);
            var w=d.pos(len*.74,0,0);
            d.panel(a,b,c,e,COPPER);
            d.panel(a,e,d.pos(-len*.91,h,0),a,COPPER);
            d.panel(a,b,d.pos(-len*.36,0,0),v,OXIDE);
            d.panel(b,c,d.pos(len*.44,0,0),d.pos(-len*.36,0,0),side>0?RUSSET:DARK);
            d.panel(c,e,w,d.pos(len*.44,0,0),RUSSET);
            d.panel(a,v,d.pos(-len*.91,h,0),a,OXIDE);
            if(near){
                d.thread(a,b,.011,dye);
                d.thread(b,c,.011,dye);
                d.thread(c,e,.011,dye);
            }
        }
        d.box(-len*.632,h,-.1,len*.34,6,r*1.26,dye);
        d.box(-len*.632,h+3.16,-.1,len*.36,.933,r*1.31,GOLD);
        switch(f){
            case CROWN->crown(d,dye,near);
            case KITE->kite(d,dye,near);
            case HART->hart(d,near);
            case BELL->bell(d,dye,near);
            case SCHOOL->school(d,dye,near);
            case SALT->salt(d,dye,near);
        }
    }

    private static void mast(FairPaint d,double x,double h,int dye,boolean near){
        d.box(x,h*.5+2,0,1.32,h-4,1.32,DARK);
        d.box(x,h+.61,0,2,2,2,GOLD);
        d.panel(d.pos(x,h,0),d.pos(x-10,h+1,.88),d.pos(x-8,h-4,1.03),d.pos(x,h-4,0),dye);
        if(near)for(int s:SIDES)d.line(x,h-1,0,x,8,s*8,.006,COPPER);
    }

    private static void course(FairPaint d,double x,double bottom,double top,double w,int dye,boolean near){
        d.box(x,top,0,1.07,1.03,2*w+3,DARK);
        int n=near?4:2;
        for(int j=0;j<n;j++){
            double a=(double)j/n,b=(double)(j+1)/n;
            double xa=x+3.61*sin(PI*a),xb=x+3.61*sin(PI*b);
            double ya=top+(bottom-top)*a,yb=top+(bottom-top)*b;
            d.panel(d.pos(xa,ya,-w),d.pos(xa,ya,w),d.pos(xb,yb,w),d.pos(xb,yb,-w),
                tone(dye,255-62*j/n));
            if(dye==AMBER){
                for(int k=-1;k<=1;k++){
                    double u=16*k;
                    d.panel(d.pos(xa+.084,ya,u-2.5),d.pos(xa+.084,ya,u+2.5),
                        d.pos(xb+.084,yb,u+2.5),d.pos(xb+.084,yb,u-2.5),PEARL);
                }
            }else if(near)d.panel(d.pos(xa+.067,ya,-1),d.pos(xa+.067,ya,1),
                d.pos(xb+.067,yb,1),d.pos(xb+.067,yb,-1),GOLD);
        }
        d.box(x,bottom,0,.672,1.43,w*2,GOLD);
    }

    private static void crown(FairPaint d,int dye,boolean near){
        mast(d,-24,61,dye,near);
        mast(d,-2,78,dye,near);
        mast(d,20,61,dye,near);
        course(d,-24,26,52,14,PEARL,near);
        course(d,-2,17,50,20,dye,near);
        course(d,-2,54,72,14,PEARL,near);
        course(d,20,18,40,13,PEARL,near);
        course(d,20,43,57,10,dye,near);
        d.line(20,59,0,49,17,0,.009,GOLD);
        d.line(34,9,0,50,17,0,.023,GOLD);
        d.box(43,16,0,8,9,7,OXIDE);
        for(int n=-1;n<=1;n++)d.box(43,21+abs(n),3*n,9,4,1.92,GOLD);
        if(near)for(int s:SIDES)for(int i=-2;i<=2;i++)
            d.box(i*6,6,s*11,2.72,2.58,2.2,INK);
    }

    private static void kite(FairPaint d,int dye,boolean near){
        fan(d,-18,32,53,14,dye,near);
        fan(d,-2,18,68,18,dye,near);
        fan(d,15,19,60,17,dye,near);
        fan(d,30,21,43,12,dye,near);
        for(int i=0;i<2;i++){
            d.box(-28,13+6*i,0,13-i*3,5,13-i*2,INK);
            d.box(-28,16+6*i,0,19-i*3,2,16-i*2,dye);
            for(int s:SIDES)d.line(-28,16+6*i,s*(7-i),-28,19+6*i,s*(10-i),.018,GOLD);
        }
    }

    private static void fan(FairPaint d,double x,double low,double top,double reach,int dye,boolean near){
        mast(d,x,top+2,dye,near);
        int n=near?6:3;
        var a=d.pos(x,low,0);
        var b=d.pos(x-reach,low+1,-8);
        for(int j=1;j<=n;j++){
            double q=(double)j/n,y=low+(top-low)*q;
            var p=d.pos(x,y,0);
            var end=d.pos(x-reach*(1.12-.57*q*q),y+4*q,-9-q);
            d.panel(a,b,end,p,j%2==1?dye:tone(dye,208));
            d.thread(p,end,.012,COPPER);
            a=p;b=end;
        }
    }

    private static void hart(FairPaint d,boolean near){
        for(int i=0;i<3;i++){
            double x=-19+i*19,h=i==1?68:57;
            mast(d,x,h,JADE,near);
            var top=d.pos(x,h-4,0);
            var heel=d.pos(x-16,19,6);
            var toe=d.pos(x+5,16,0);
            d.panel(top,heel,toe,top,PEARL);
            d.thread(top,heel,.015,JADE);
            d.thread(heel,toe,.018,JADE);
        }
        var point=d.pos(55,19,0);
        d.panel(d.pos(19,51,0),point,d.pos(22,18,0),d.pos(19,51,0),PEARL);
        d.thread(d.pos(24,12,0),point,.024,GOLD);
        d.line(34,10,0,43,19,0,.048,PEARL);
        for(int s:SIDES){
            d.line(42,19,0,40,25,s*6,.013,JADE);
            d.line(40,25,s*6,34,27,s*8,.013,GOLD);
        }
    }

    private static void bell(FairPaint d,int dye,boolean near){
        mast(d,-5,63,GOLD,near);
        course(d,-5,16,51,22,dye,near);
        d.line(-5,60,0,31,14,0,.009,COPPER);
        for(int s:SIDES){
            d.box(16,18,s*9,2,23,2,OXIDE);
            d.line(16,10,s*9,25,30,s*16,.025,GOLD);
            d.line(16,29,s*9,25,29,s*16,.007,INK);
            d.line(-5,32,0,-3,43,s*11,.02,PEARL);
        }
        d.box(-27,19,0,2,16,2,OXIDE);
        d.box(-30,26,0,8,1.4,2,OXIDE);
        d.push(-33,23,0);
        turn(d,near?8:5,GOLD,-5,4.1,-3,2.86,0,1.91,3,.88);
        d.pop();
    }

    private static void school(FairPaint d,int dye,boolean near){
        mast(d,-2,64,GOLD,near);
        mast(d,20,52,GOLD,near);
        course(d,-2,18,52,21,dye,near);
        course(d,20,20,42,14,dye,near);
        d.push(-23,11,0);
        turn(d,near?12:6,INK,0,11,5,10,12,5,13,0);
        rim(d,6,10,1.82,1,GOLD,8);
        d.pop();
        d.push(33,18,0).tip(PI/2);
        rim(d,0,7,2,1,GOLD,10);
        d.pop();
        d.box(1.61,36,-7,.94,11,2,PEARL);
        d.box(1.61,36,-7,.94,2,11,PEARL);
    }

    private static void salt(FairPaint d,int dye,boolean near){
        mast(d,-2,53,FIRE,near);
        course(d,-2,13,44,23,dye,near);
        for(int s:SIDES){
            d.line(s*26,6,0,s*40,17,0,.039,COPPER);
            d.line(s*40,17,0,s*35,23,0,.036,GOLD);
            d.box(s*35,24,0,4,5,4,FIRE);
            for(int i=-3;i<=3;i++){
                if(near || (i&1)==0)d.line(i*6,7,s*6,i*6-5,0,s*21,.012,COPPER);
                d.box(i*6,7,s*9,5,6,1.59,(i&1)==0?dye:PEARL);
            }
        }
    }
}
