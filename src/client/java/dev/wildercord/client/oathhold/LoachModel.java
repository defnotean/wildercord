package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FerryKnot;
import dev.wildercord.world.sites.oathhold.LoachRoom;
import dev.wildercord.world.sites.oathhold.SecondHand;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Scale model over the shop log. The lighter in BellFleet has a derrick,
 * an orange pennant, a stack of timbers and a length of tournament rail
 * in her keel. Cast off one end of the actual support and she disappears. */
final class LoachModel {
    private LoachModel(){}
    private static final int PINE=0xd08c50,SMOKE=0x442332,SEA=0x13767a,CHALK=0xffe6b2,
        LINER=0x67311f,DOCK=0x81402b,FLAG=0xff6d19,RED=0xa32021,ROPE=0xe5ae69;

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier sheet){
        var eye=ctx.levelState().cameraRenderState;
        var pin=home.offset(LoachRoom.X,9,LoachRoom.Z+3);
        double x=pin.getX()+.5,y=home.getY()+5.24,z=pin.getZ()+.5;
        double distance=eye.pos.distanceToSqr(x,y,z);
        if(distance>28*28 || !eye.cullFrustum.isVisible(new AABB(x-3.3,y-1,z-1.4,x+3.3,y+4,z+1.4)))return;
        var level=mc.level;
        var chunks=level.getChunkSource();
        if(!chunks.hasChunk((pin.getX()-2)>>4,pin.getZ()>>4)
            || !chunks.hasChunk((pin.getX()+3)>>4,pin.getZ()>>4))return;
        // On earlier houses use the unbroken pendant lamp above the
        // shop book. Nothing writes to an old building or its inventory.
        var iron=level.getBlockState(pin);
        boolean rack=iron.is(STRIPPED_DARK_OAK_LOG);
        if(rack){
            var supports=CUT_COPPER.waxed().exposed();
            if(!level.getBlockState(pin.west(2)).is(supports)
                || !level.getBlockState(pin.east(2)).is(supports))return;
        }else{
            if(!iron.is(IRON_CHAIN) || !level.getBlockState(pin.below(6)).is(LANTERN)
                || !level.getBlockState(pin.offset(1,-8,2)).is(LECTERN)
                || !level.getBlockState(pin.offset(3,-8,-2)).is(GRINDSTONE))return;
            for(int i=1;i<=5;i++)if(!level.getBlockState(pin.below(i)).is(IRON_CHAIN))return;
        }
        var tally=FerryKnot.book(mc.player);
        double time=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(sheet),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(LightCoordsUtil.pack(13,8));
            draw(d,time,distance<14*14,rack,tally);
        });
        stack.popPose();
    }

    static void draw(FairPaint d,double time,boolean near,boolean rack,SecondHand tally){
        d.push(0,0,0).scale(1./3);
        for(int s=-1;s<=1;s+=2){
            double hook=rack?6*s:0;
            if(rack)d.box(hook,11.21,0,.671,.391,.663,STEEL);
            for(int edge=-1;edge<=1;edge+=2){
                double q=s*5.721;
                rod(d,LINER,.107,hook,11.28,0,q,2.96,edge*1.371);
                rod(d,COPPER,.121,q,2.96,edge*1.371,q,.63,edge*(s<0?2.53:1.981));
                d.box(q,2.93,edge*1.371,.234,.356,.251,GOLD);
            }
        }
        hull(d,near);
        crane(d,time,near,rack,tally);
        d.pop();
    }

    private static void hull(FairPaint d,boolean near){
        for(int i=-8;i<=8;i++){
            double w=max(.418,min(3,8.45-abs(i)+(i<0?1:0)));
            double rise=.121*pow(max(0,abs(i)-5),2);
            d.box(i,rise-.86,0,1.004,1.317,w*1.71,i%2==0?LINER:DOCK);
            d.box(i,rise-.271,0,1.013,.547,w*1.979,i%3==0?PINE:RUSSET);
            d.box(i,rise-.556,0,1.016,.133,w*2.022,GOLD);
            d.box(i,rise-.932,0,1.025,.507,w*1.789,SEA);
            for(int s=-1;s<=1;s+=2){
                double k=s*(w-.206);
                d.box(i,rise+.078,k,1.006,.368,.421,SMOKE);
                if(s<0 || abs(i)>1){
                    d.box(i,rise+.568,k,.269,1.243,.317,LINER);
                    if(near)d.box(i,rise+1.166,k,.386,.217,.386,GOLD);
                    if(i<8 && !(s>0 && i==-2)){
                        double v=max(.418,min(3,8.45-abs(i+1)+(i< -1?1:0)));
                        double next=.121*pow(max(0,abs(i+1)-5),2);
                        rod(d,COPPER,.217,i,rise+1.083,k,i+1,next+1.083,s*(v-.206));
                    }
                }
                if(near && abs(i)<6){
                    d.box(i,rise-1.116,s*w*.908,.137,1.141,.154,OXIDE);
                    d.box(i,rise-.855,s*w*.941,.338,.297,.153,GOLD);
                }
            }
        }
        // The salvaged tilt rail shows beneath the copper belly.
        for(int i=-6;i<=6;i++){
            d.box(i,-1.654,0,1.011,.404,1.692,i%2==0?RED:CHALK);
            if(i%3==0)d.box(i,-1.686,0,.241,.572,1.938,STEEL);
        }
        for(int side=-1;side<=1;side+=2){
            rod(d,DOCK,.471,side*5.972,-1.413,0,side*8.23,.955,0);
            d.box(side*8.147,1.522,0,.531,1.747,.603,OXIDE);
            d.box(side*8.147,2.465,0,.639,.269,.724,GOLD);
        }
        for(int i=0;i<4;i++)for(int j=0;j<((i==0||i==3)?1:2);j++){
            d.box(-6+i,.431+j*.681,0,.839,.633,4.097,(i+j)%2==0?RUSSET:PINE);
            if(near)for(int s=-1;s<=1;s+=2)d.box(-6+i,.431+j*.681,1.343*s,.923,.712,.178,LINER);
        }
    }

    private static void crane(FairPaint d,double time,boolean near,boolean rack,SecondHand tally){
        double mast=rack?-1:0;
        d.box(mast,5.084,0,.447,10.273,.439,LINER);
        d.box(1.628,8.756,0,7.743,.391,.464,PINE);
        d.box(mast,10.292,0,.583,.429,.583,GOLD);
        rod(d,RUSSET,.377,mast,5.526,0,2.362,8.753,0);
        rod(d,ROPE,.089,mast,9.611,0,-6.961,1.396,0);
        rod(d,ROPE,.084,mast,9.611,0,5.267,8.761,0);
        for(int i=0;i<3;i++)d.box(mast,7.473+i*.309,0,.56,.179,.57,COPPER);
        // The lifting screw turns a little before the load changes direction.
        double phase=time*.029;
        double pull=.5-.5*cos(phase);
        double y=3.192+1.415*pull;
        double x=4.809+.116*sin(phase-.49);
        d.box(4.81,8.542,0,.47,.724,.59,STEEL);
        for(int s=-1;s<=1;s+=2){
            rod(d,STEEL,.128,4.81,8.432,.181*s,x,y+1.703,s*.143);
            rod(d,ROPE,.119,x,y+1.703,0,x+s*1.179,y+.252,0);
            d.box(x+s*.761,y+.078,0,.304,1.429,1.993,OXIDE);
        }
        // Ollie's letter identifies the missing half of the old rail.
        // Use the same private tally as the little automaton in the street.
        if(tally.letter()){
            int ribbon=tally.tie()==SecondHand.BRASS?GOLD:RED;
            d.box(x,y-.359,0,4.47,.378,1.674,PINE);
            for(int i=-3;i<=3;i++){
                d.box(x+.592*i,y+.142,0,.603,.782,1.303,i%2==0?CHALK:RED);
                if(Math.abs(i)==2)d.box(x+.592*i,y+.183,0,.177,.978,1.487,ribbon);
            }
            d.box(x,y+.703,0,.733,.731,.699,ribbon);
            d.box(x,y+.703,.402,.261,.271,.164,LINER);
        }else{
            d.box(x,y,0,2.671,1.176,1.822,0x637179);
            d.box(x,y-.683,0,2.947,.247,2.143,DOCK);
            d.box(x,y+.027,0,.367,1.289,1.934,TurnedMetal.CANDLE);
        }
        if(near){
            d.push(4.809,8.709,.329).tip(PI/2).yaw(pull*6.5);
            turn(d,10,COPPER,0,0,0,.369,.169,.371,.169,0);
            d.box(0,.178,0,.169,.119,.712,GOLD);
            d.pop();
            if(!tally.letter())for(int i=0;i<4;i++)
                d.box(x-.976+i*.633,y+.2,.938,.276,.141,.082,CHALK);
        }
        for(int i=0;i<6;i++){
            double flow=sin(.035*time-i*.498);
            d.box(mast-.498-i*.566,9.314+.067*flow,flow*.144,.596,1.344-.069*i,.167,
                i==1?CHALK:FLAG);
            d.box(mast-.498-i*.566,8.627+.067*flow+.034*i,flow*.144,.593,.113,.184,RED);
        }
    }
}
