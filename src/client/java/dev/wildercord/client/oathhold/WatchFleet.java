package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.WatchLights;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Six oil lights riding in the wake of a real boat. The lights
 * follow the waterline and drop away at the bank. Only the helmsman
 * sees the seventh, a white finch on the bearing of their choice. */
final class WatchFleet {
    private WatchFleet(){}
    static final int[] GLASS={0xffad19,0x238bff,0x28da80,0xff6021,0xf952ac,0xfa1c47,0xe1fcff};
    private static final int[] SIDES={-1,1};
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var level=mc.level;
        float p=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double now=level.getGameTime()+p;
        for(var who:level.players()){
            int lamps=WatchLights.wake(who);
            if(lamps==0 || who.isInvisible() || who.isSpectator() || !who.isAlive()
                    || !(who.getVehicle() instanceof AbstractBoat boat) || boat.getControllingPassenger()!=who)continue;
            var centre=boat.getPosition(p);
            double distance=centre.distanceToSqr(eye.pos);
            if(distance>46*46 || !eye.cullFrustum.isVisible(boat.getBoundingBox().inflate(6)))continue;
            float yaw=(float)toRadians(-Mth.rotLerp(p,boat.yRotO,boat.getYRot()));
            double time=now+boat.getId()*17;
            for(int i=0;i<6;i++){
                if((lamps&1<<i)==0)continue;
                int sign=(i&1)==0?-1:1;
                double x=sign*(1.21+.316*(i/2)+.125*cos(time*.091+i));
                double z=-1.34-1.176*(i/2)+.119*sin(time*.073-i);
                var at=centre.add(new Vec3(x,0,z).yRot(yaw));
                double h=water(mc,at);
                if(Double.isNaN(h))continue;
                var d=at.subtract(eye.pos);
                paint(c,mat,i,new Vec3(d.x,h-eye.pos.y,d.z),yaw,time-6*i,distance<23*23);
            }
            if(who!=mc.player)continue;
            var target=WatchLights.lead(who);
            if(target==null)continue;
            double a=target.getX()+.5-centre.x,b=target.getZ()+.5-centre.z;
            double bearing=hypot(a,b)<.07?yaw:atan2(a,b);
            var guide=perch(centre,target);
            BlockPos pos=BlockPos.containing(guide);
            if(level.getChunkSource().hasChunk(pos.getX()>>4,pos.getZ()>>4)
                    && level.getBlockState(pos).getCollisionShape(level,pos).isEmpty())
                paint(c,mat,6,guide.subtract(eye.pos),bearing,now,true);
        }
    }
    // Rise as we reach the mooring. Even if the boat rows over the
    // last block the light stays above it instead of flying ahead.
    static Vec3 perch(Vec3 centre,BlockPos target){
        double x=target.getX()+.5-centre.x,z=target.getZ()+.5-centre.z;
        double distance=hypot(x,z);
        double ratio=3.43/max(3.43,distance);
        double u=max(0,1-distance/3.43);
        return centre.add(x*ratio,1.135+1.538*u*u*(3-2*u),z*ratio);
    }
    private static double water(Minecraft mc,Vec3 point){
        var l=mc.level;
        var p=BlockPos.containing(point.x,point.y+.61,point.z);
        if(!l.getChunkSource().hasChunk(p.getX()>>4,p.getZ()>>4))return Double.NaN;
        for(int k=0;k<3;k++,p=p.below()){
            var state=l.getBlockState(p);
            if(!state.getCollisionShape(l,p).isEmpty())break;
            var wet=state.getFluidState();
            if(wet.is(FluidTags.WATER))return p.getY()+wet.getHeight(l,p);
        }
        return Double.NaN;
    }
    private static void paint(LevelRenderContext c,Identifier mat,int i,Vec3 at,double yaw,double t,boolean fine){
        var s=c.poseStack();
        s.pushPose();
        s.translate(at.x,at.y,at.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(s,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.push(0,0,0).yaw(yaw);
            if(i==6){
                d.push(0,.174*cos(t*.142),0).scale(.48);
                bird(d,t);
                d.pop();
            }else{
                d.push(0,.014+.037*sin(t*.168),0).lean(.091*sin(t*.21)).tip(.121*cos(t*.136)).scale(.64);
                lamp(d,i,t,fine);
                d.pop();
                if(fine)for(int k=0;k<7;k++){
                    double q=t/24+.141*k;q-=floor(q);
                    double w=(1-q)*.088;
                    d.box(.198*sin(t*.092+3*k),.014+.078*abs(sin(PI*2*q)),.133-q*.93,
                        w,.013,w*1.438,k%2==0?GLASS[i]:CANDLE);
                }
            }
            d.pop();
        });
        s.popPose();
    }
    private static void bird(FairPaint d,double t){
        double lift=sin(t*.442)*.83;
        oval(d,0x259cc9,0,.06,0,.191,.207,.473,8);
        oval(d,SNOWCAP,0,.142,.159,.199,.243,.344,8);
        d.box(0,.182,.528,.114,.105,.218,GOLD);
        for(int s:SIDES){
            d.box(s*.139,.21,.335,.06,.065,.057,DARK);
            d.push(.134*s,.133,0).lean(lift*s);
            oval(d,0x52e5fc,s*.27,0,0,.373,.091,.239,7);
            for(int k=0;k<5;k++){
                d.push(s*(.47-.043*k),.016,.105-k*.09).yaw(s*(1.571+.164*k));
                oval(d,k==0?CANDLE:SNOWCAP,0,0,.271,.072,.061,.49-.044*k,6);
                d.pop();
            }
            d.pop();
            oval(d,SNOWCAP,s*.102,.094,-.481,.094,.056,.287,6);
        }
        d.push(0,-.56,0).scale(.56);
        lamp(d,6,t,true);
        d.pop();
        for(int k=0;k<4;k++){
            double q=t*.049+.25*k;q-=floor(q);
            d.box(.081*cos(t*.17+k),.08+.112*sin(t*.16+k),-.64-q*1.79,.09*(1-q),.091,.168,
                k%2==0?CANDLE:SNOWCAP);
        }
    }

    static void lamp(FairPaint d,int i,double t,boolean fine){
        int dye=GLASS[i],n=fine?10:6;
        turn(d,n,STEEL,-.06,.153,.069,.31,.152,.345);
        rim(d,.156,.357,.061,.024,GOLD,n);
        int petals=i==2?5:i==4?8:6;
        if(fine)for(int k=0;k<petals;k++){
            d.push(0,.148,0).yaw(2*PI*k/petals).tip(-.241-.165*sin(t*.127+k));
            oval(d,dye,0,0,.271,.126,.063,.191,6);
            d.pop();
        }
        int sides=switch(i){case 1,3->4;case 2->6;default->8;};
        double low=i==5?.279:i==3?.163:.228;
        double high=i==0?.77:i==4?.66:.594;
        turn(d,sides,dye,.17,.151,.293,low,high-.08,low*.871,high,.123);
        if(fine)for(int s=0;s<sides;s++){
            d.push(0,0,0).yaw((s+.5)*PI*2/sides);
            double z=.94*low*cos(PI/sides);
            d.push(0,(.2+high)*.5,z).tip(-.084);
            d.box(0,.021,0,low*.53,(high-.32)*.74,.026,brighten(dye,83));
            d.box(0,.026,.018,.038,.118,.021,CANDLE);
            d.pop();
            d.pop();
        }
        rim(d,high,.196,.074,.023,COPPER,n);
        turn(d,n,GOLD,high+.014,.231,high+.071,.134,high+.165,.014);
        if(!fine)return;
        for(int s:SIDES){
            d.push(0,high+.03,0).lean(s*.631);
            d.box(0,.082,0,.031,.211,.031,CANDLE);
            d.pop();
        }
        double a=high+.224+.046*sin(.31*t);
        oval(d,CANDLE,0,a,0,.046,.078,.046,6);
        d.box(0,a+.193,.018,.051,.051,.051,SNOWCAP);
    }
}
