package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GardenShade;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import dev.wildercord.world.sites.oathhold.LoftWatch;
import dev.wildercord.world.sites.oathhold.SeedBook;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LampMoth.winged;
import static dev.wildercord.world.sites.oathhold.LoftWatch.*;
import static java.lang.Math.*;

/** A procession moving north up the nave. Stop short of the organ.
 * No per-frame network traffic and no touchable moth until the night call. */
final class LoftLights {
    private LoftLights(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=home.getX()+150.5, y=home.getY()+17, z=home.getZ()+.5;
        double side=eye.pos.x-x,depth=eye.pos.z-z;
        if(abs(side)>26 || depth< -204 || depth> -59 || eye.pos.y<y-2 || eye.pos.y>y+51
            || !eye.cullFrustum.isVisible(new AABB(x-14,y,z-185,x+14,y+23,z-93)))return;
        int lights=0;
        var world=mc.level;
        for(int j=0;j<3;j++){
            var marker=home.offset(150,16,altar(j));
            if(world.getChunkSource().hasChunk(marker.getX()>>4,marker.getZ()>>4)
                && world.getBlockState(marker).is(Blocks.PEARLESCENT_FROGLIGHT))lights|=1<<j;
        }
        if(lights==0)return;
        int mask=lights;
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long seeds=SeedBook.page(mc.player),show=flight(mc.player);
        int k=verse(mc.player),stem=GardenShade.stem(mc.player);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
        c.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->
            vigil(new FairPaint(pose,ink,true),mask,seeds,stem,k,show,t,depth));
        stack.popPose();
    }
    static void vigil(FairPaint d,int mask,long seeds,int stem,int k,long show,double t,double depth){
        int count=SeedBook.count(seeds);
        int next=LoftWatch.next(k,count);
        int which=(int)(show&7)-1,back=(int)(show>>>3)&63;
        double age=show==0?512:t-(show>>>9)+1;
        var flower=GardenShade.street(stem);
        int color=flower==null?0xa65cfe:CanalFlower.petal(flower,GardenShade.rain(stem));
        boolean ending=which==3 && back==0 && k==4;
        boolean motion=which>=0 && age>=0 && age<(back>0?25:ending?265:147);
        int seat=motion?min(which,2):min(k,2);
        double reach=back==0?step(age,0,HOLD):step(back,0,HOLD)*(1-step(age,0,25));
        double leave=ending?step(age,183,260):step(age,HOLD+15,HOLD+89);
        double choir=ending?span(age,HOLD,81,173,234):0;
        double descend=motion?reach*(back>0?1:1-leave):0;
        double trip=motion && back==0 && which<2?leave:0;
        double aim=altar(seat)-9.25+(seat<2?trip*(altar(seat+1)-altar(seat)):0);
        // The leading moth is nearly overhead between movements. Its
        // silhouette falls across the rose window when a pilgrim stops.
        double arc=sin(PI*trip);
        double h=11.08-descend*6.78+arc*3.47+.741*choir;
        double x=.519*sin(.028*t)+arc*3.08;
        double z=aim-.741*cos(.021*t)+descend*1.571-3.152*choir;
        double y=h+.253*cos(.081*t);
        double size=3.73-.844*descend+.349*sin(t*.018)-.314*choir;
        if((mask&(1<<seat))!=0 && abs(depth-z)<80){
            boolean fine=abs(depth-z)<39;
            glow(d);
            d.push(x,y,z).yaw(.184*sin(.047*t)+arc*PI*2).lean(.097*cos(.037*t)-.348*arc)
                .tip(-.089+.088*sin(t*.068)).scale(size);
            winged(d,t,color,descend,fine);
            d.pop();
            if(fine){
                for(int i=0;i<45;i++){
                    double phase=(i*.62843+t*.0093)%1;
                    double r=(1.23+size*.72)*sin(i*2.48+phase);
                    glint(d,x+r,y-3.4*phase+.466*cos(i),z+sin(phase*PI*2+i),
                        .099*(1-phase),i%2==0?0xffe782:brighten(color,136));
                }
            }
        }
        for(int j=0;j<3;j++){
            double dz=altar(j);
            if(abs(depth-dz)>43 || (mask&(1<<j))==0)continue;
            int tint=switch(j){case 0->0xffaf45;case 1->0x2ad1f4;default->0xe762ff;};
            d.push(0,0,dz);
            if(j==next){
                for(int i=0;i<16;i++){
                    double a=2.4*i+t*.039;
                    double c=(t*.014+i*.677)%1;
                    double r=(.832+.46*c);
                    glint(d,r*cos(a),.049+1.111*c,r*sin(a),.096*sin(PI*c),i%3==0?0xfff192:tint);
                }
            }
            if(j<k || j==next){
                for(int s:SIDE){
                    d.push(2.836*s,3.37+.246*sin(t*.107+j),s*.39).lean(s*.319).scale(.397);
                    winged(d,t*2.476+j*3+s,j<k?color:tint,.37,false);
                    d.pop();
                }
            }
            d.pop();
        }
        // Every flowering street sends one moth. They carry the colour
        // the player chose for that street rather than their equipped one.
        for(var a:GardenStreet.ALL){
            int id=a.ordinal(),q=SeedBook.state(seeds,a);
            if(!SeedBook.bloom(q))continue;
            double spin=id*PI*.25+t*.024;
            double flight=ending?span(age,40+id*3,75+id*3,154+id*3,220+id*3):0;
            double home=-99-id*10;
            double dest=home+(z+.731*cos(spin)-home)*flight;
            if(abs(depth-dest)>37)continue;
            double aX=6.92*(id%2==0?-1:1)+.674*cos(.071*t+id);
            double aY=5.39+.68*sin(.083*t-id);
            d.push(aX+(x+4.795*cos(spin)-aX)*flight,aY+(y+3.542*sin(spin)-aY)*flight,dest)
                .lean(.281*sin(spin)).yaw(.659*cos(.078*t)).scale(.866+.082*cos(spin));
            winged(d,1.968*t+id,CanalFlower.petal(a,SeedBook.wet(q)),.293,false);
            d.pop();
        }
    }
}
