package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.RailWatch;
import dev.wildercord.world.sites.oathhold.WatchLights;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static dev.wildercord.client.oathhold.WatchFleet.*;
import static java.lang.Math.*;

/** One light for each matched log. The second watch ties on a
 * second pennant. The notches are short enough for a child. */
final class WatchLoft {
    private WatchLoft(){}
    private static final int[] SIDES={-1,1};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        GuildRelief.submit(c,mc,home,mat);
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        var origin=home.offset(RailWatch.X,16,RailWatch.Z);
        if(!origin.closerToCenterThan(eye,78))return;
        int bits=WatchLights.record(mc.player);
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(int i=0;i<21;i++){
            boolean rack=i==12,meal=i>12;
            int floor=i<6 || i>=12?0:9;
            int x=rack?24:meal?(i<17?-9:9):8*(i%6)-28;
            int z=meal?-13+8*((i-13)%4):-28;
            var base=origin.offset(x,floor,z);
            var marker=base.offset(0,meal?2:6,0);
            double dist=eye.distanceToSqr(base.getX()+.5,base.getY()+3,base.getZ()+.5);
            if(dist>(meal?30*30:44*44) || !cam.cullFrustum.isVisible(new AABB(base).inflate(rack?7:4,8,5)))continue;
            if(!mc.level.getChunkSource().hasChunk(marker.getX()>>4,marker.getZ()>>4)
                    || !mc.level.getBlockState(marker).is(meal?Blocks.LANTERN:Blocks.OCHRE_FROGLIGHT))continue;
            // Older keeps still have the three-block tables. Put each
            // place setting on the actual edge of its own table.
            boolean narrow=meal && mc.level.getBlockState(base.offset(0,1,3)).is(Blocks.STRIPPED_DARK_OAK_WOOD)
                && mc.level.getBlockState(base.offset(1,1,2)).isAir();
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(base.getX()+.5-eye.x,base.getY()+1-eye.y,base.getZ()+.5-eye.z);
            int index=i;
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(false);
                if(rack)rail(d,t,dist<23*23);
                else if(narrow)setting(d,index,dist<17*17);
                else if(meal)table(d,t,index,dist<17*17);
                else bunk(d,t,index,bits,dist<18*18);
            });
            stack.popPose();
        }
    }
    private static void bunk(FairPaint d,double t,int index,int bits,boolean fine){
        int i=index%6;
        int dye=GLASS[i];
        boolean complete=(WatchLights.lit(bits)&1<<i)!=0;
        d.push(0,5.52,.522);
        double q=t+i*19;
        for(int s:SIDES){
            d.push(s*1.427,.478,0).lean(s*.083);
            d.box(0,-.87,0,.626,1.892,.091,dye);
            d.box(0,-1.611,0,.652,.062,.115,GOLD);
            for(int j=-1;j<=1;j++){
                d.push(j*.219,-1.79,.024).tip(.11*sin(q*.074)+j*.097);
                d.box(0,-.14,.004,.067,.291,.073,COPPER);
                oval(d,j==0?CANDLE:GOLD,0,-.34,0,.061,.117,.069,6);
                d.pop();
            }
            d.pop();
            int id=i+(s<0?1:7);
            if(WatchLights.met(bits,id)){
                d.push(s*1.072,-.173,.173).lean(-s*.143);
                d.box(0,-.426,0,.348,1.376,.174,SILK);
                d.box(0,-1.019,0,.366,.182,.214,CLARET);
                d.pop();
            }
        }
        d.push(0,0,.016).tip(PI*.5);
        turn(d,12,STEEL,0,1.011,.193,.957,.194,0);
        rim(d,.18,1.025,.186,.057,GOLD,12);
        d.pop();
        d.push(0,-.418,.303).scale(1.04);
        if(complete){
            glow(d);
            lamp(d,i,q,fine);
        }else signal(d,i,dye,fine);
        d.pop();d.pop();
    }
    static void signal(FairPaint d,int i,int dye,boolean fine){
        switch(i){
            case 0->{
                d.push(0,.413,0);sun(d,.453,9);d.pop();
                d.box(0,.418,.013,.123,1.163,.067,dye);
            }
            case 1->{
                for(int s:SIDES){
                    d.push(0,.435,0).yaw(-s*.34);
                    d.box(s*.268,0,0,.549,.87,.093,BLUE);
                    d.box(s*.251,.032,.074,.486,.806,.044,SNOWCAP);
                    for(int k=-1;k<=1;k++)d.box(s*.249,k*.131,.102,.277,.058,.018,CLARET);
                    d.pop();
                }
            }
            case 2->{
                for(int s:SIDES){
                    d.push(0,.231,0).lean(s*.782);
                    oval(d,dye,0,.321,0,.186,.418,.106,7);
                    d.box(0,.232,.121,.032,.579,.043,SILK);d.pop();
                }
            }
            case 3->{
                for(int s:SIDES){
                    d.push(0,.337,0).lean(s*.713);
                    d.box(0,0,.11*s,.194,1.42,.188,dye);
                    for(int k:SIDES)d.box(0,k*.571,.11*s,.207,.089,.201,GOLD);
                    d.pop();
                }
            }
            case 4->{
                d.push(0,.426,0).tip(PI*.5);
                turn(d,12,dye,0,.526,.094,.481,.095,0);
                rim(d,.093,.501,.086,.022,CANDLE,12);
                for(int s:SIDES)for(int k:SIDES)d.box(s*.147,.126,k*.147,.127,.051,.127,DARK);
                d.pop();
            }
            default->{
                bend(d,GOLD,.047,-.31,.608,0,-.221,.91,0,.221,.91,0,.31,.608,0);
                oval(d,dye,0,.318,0,.422,.346,.311,8);
                rim(d,.624,.317,.124,.037,CANDLE,9);
                bend(d,COPPER,.091,.313,.241,0,.525,.331,0,.593,.596,0);
            }
        }
    }
    private static void rail(FairPaint d,double t,boolean fine){
        d.push(-.026,2.237,.728);
        d.box(-.146,0,0,8.521,.401,.446,0x862e19);
        d.box(-.151,.146,.187,8.541,.112,.139,0xe0973e);
        for(int i=0;i<6;i++){
            double x=1.318*i-3.629;
            d.box(x,0,0,.336,.486,.508,GLASS[i]);
            for(int s:SIDES)d.box(x+.167*s,0,0,.049,.513,.538,CANDLE);
            d.push(x,1.281+.127*sin(t*.071+i),-.051).scale(.716);
            signal(d,i,GLASS[i],fine);
            d.pop();
        }
        for(int k=-2;k<=2;k++){
            d.push(4.07,.079*k,0).lean(.039*k);
            d.box(.172,0,0,.645-.106*abs(k),.073,.429,k>0?0x9a553b:0xdf9858);
            d.pop();
        }
        d.pop();
        d.push(-5,.35,.508);
        for(int i=0;i<13;i++){
            double y=.551+i*.058+i*i*.0018;
            d.box(.219,y,0,i%4==0?.53:.317,.017,.021,DARK);
            if(i%4==0){
                d.box(-.178,y,.014,.074,.039,.032,GLASS[3]);
                if(fine)for(int k=0;k<i/4+1;k++)d.box(-.287-.043*k,y,.013,.024,.077,.028,CANDLE);
            }
        }
        d.pop();
    }
    private static void setting(FairPaint d,int i,boolean fine){
        int colour=GLASS[i%6];
        for(int s:SIDES){
            d.push(0,1.0625,s*3).scale(1.62);
            if(i<17 || s<0)bowl(d,colour,fine);
            else loaf(d,0,0,0,.77,i*.71,fine);
            d.pop();
            d.push(0,1.0625,s);
            loaf(d,0,0,0,1.17,i*.39+s*.37,fine);
            d.pop();
        }
    }
    private static void table(FairPaint d,double t,int i,boolean fine){
        int colour=GLASS[i%6];
        for(int s:SIDES){
            d.push(0,1.015,s*2.35);
            d.box(0,0,0,2.91,.052,.426,colour);
            d.box(0,.035,0,2.98,.016,.041,GOLD);
            for(int j:SIDES){
                d.push(.899*j,.021,.172*s).scale(1.26);
                if((i+j+s)%2==0)bowl(d,colour,fine);
                else loaf(d,0,0,0,.863,i*.64,fine);
                d.pop();
            }
            d.pop();
        }
    }
}
