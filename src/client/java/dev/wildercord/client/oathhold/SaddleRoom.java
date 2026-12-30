package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Nosebag;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static java.lang.Math.*;

/** The left end of each bar shows the order. Feeding the horse
 * uncovers a picture from the groom's account at the other end.
 * The feed bowls themselves stay fixed to the actual orange bricks. */
final class SaddleRoom {
    private SaddleRoom(){}
    private static final int WINE=0x7e1e36, INK=0x1e2346, CREAM=0xffefce,
        BLUE=0x326ab1, RED=0xe93a36, LEAF=0x45ac68, TIDE=0x68cec6;
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat,int record){
        var level=mc.level;
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        var pose=c.poseStack();
        boolean night=Playbill.night(level.getOverworldClockTime());
        double y=home.getY();
        if(eye.z>home.getZ()-81 && eye.y<y+12)for(int i=0;i<8;i++){
            var block=home.offset(-712+7*i,5,-81);
            double x=block.getX()+1,z=block.getZ()+1;
            if(eye.distanceToSqr(x,y+5,z)>21*21 ||
                    !cam.cullFrustum.isVisible(new AABB(x-3,y+4,z-1,x+3,y+6,z+1)) ||
                    !level.hasChunkAt(block) || !level.getBlockState(block).is(DYED_TERRACOTTA.yellow()) ||
                    !level.hasChunkAt(block.east()) || !level.getBlockState(block.east()).is(DYED_TERRACOTTA.yellow()))continue;
            int runner=i;
            boolean ready=(record&1<<runner)!=0;
            pose.pushPose();
            pose.translate(x-eye.x,y+5.48-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(pose,RenderTypes.entityCutout(mat),(stack,out)->{
                var d=new FairPaint(stack,out);
                d.stallLight(night);
                tablet(d,runner,ready);
            });
            BirdsongWalk.label(c,mc,0,0,.126,0,Nosebag.runner(i),3.19F,.057F,ready?0xffffda:0xffdb91);
            pose.popPose();
        }

        // The drawing is pinned to the lintel immediately above the
        // old rail. Leave it up in already-built lofts, too.
        var pin=home.offset(-670,10,-82);
        double x=pin.getX()+.5,z=pin.getZ();
        if(eye.y<y+7 || eye.z>=z || eye.distanceToSqr(x,y+10,z)>15*15 ||
                !cam.cullFrustum.isVisible(new AABB(x-3,y+9,z-1,x+3,y+11,z+1)) ||
                !level.hasChunkAt(pin) || !level.getBlockState(pin).is(STRIPPED_SPRUCE_LOG) ||
                !level.getBlockState(pin.below(2)).is(SPRUCE_FENCE))return;
        pose.pushPose();
        pose.translate(x-eye.x,y+9.932-eye.y,z-eye.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(pose,RenderTypes.entityCutout(mat),(stack,out)->{
            var d=new FairPaint(stack,out);
            d.stallLight(night);
            d.push(0,0,0).yaw(PI);
            aqueduct(d);
            d.pop();
        });
        pose.popPose();
    }

    static void bag(FairPaint d,int i){
        d.push(0,.587,0).scale(1.22);
        portion(d,i);
        d.pop();
    }

    private static void portion(FairPaint d,int i){
        var food=Nosebag.ration(i);
        if(food==Items.SUGAR){
            for(int s:SIDES){
                d.push(.139*s,-.106,0).yaw(.212*s);
                d.box(0,0,0,.232,.207,.229,CREAM);
                d.pop();
            }
            d.push(0,.099,-.023).lean(-.165);
            d.box(0,0,0,.241,.216,.23,0xfffded);
            d.pop();
        }else if(food==Items.APPLE){
            for(int s:SIDES)oval(d,RED,s*.092,-.052,0,.16,.217,.207,6);
            d.box(-.102,.043,.196,.091,.087,.032,CREAM);
            rod(d,OXIDE,.047,0,.079,0,.075,.269,0);
            d.push(-.082,.192,0).lean(-.331);
            d.box(0,0,0,.209,.082,.077,LEAF);
            d.pop();
        }else if(food==Items.GOLDEN_CARROT){
            d.push(0,0,0).lean(-.579);
            turn(d,7,GOLD,-.323,.034,-.049,.116,.136,.146,.15,0);
            d.box(-.034,.069,.136,.093,.042,.041,CANDLE);
            for(int s:SIDES)rod(d,LEAF,.084,0,.11,0,.107*s,.306,0);
            d.pop();
        }else{
            for(int n=-1;n<=1;n++){
                d.push(0,0,.019*n).lean(.489*n);
                d.box(0,-.042,0,.048,.507,.047,COPPER);
                for(int k=0;k<3;k++)d.box(k%2==0?-.027:.033,.077+k*.084,.023,.094,.097,.079,
                    k==2?CANDLE:GOLD);
                d.pop();
            }
            d.box(0,-.07,.053,.213,.064,.107,RED);
        }
    }

    private static void tablet(FairPaint d,int i,boolean ready){
        d.box(0,0,.023,5.362,.839,.137,OXIDE);
        d.box(0,0,.09,5.277,.758,.043,ready?0x17534c:INK);
        for(int s:SIDES){
            d.box(0,.391*s,.114,5.291,.062,.057,GOLD);
            d.box(1.673*s,0,.111,.067,.788,.084,ready?CANDLE:GOLD);
            d.box(2.66*s,0,.085,.094,.821,.127,COPPER);
        }
        d.push(-2.17,0,.233).scale(.91,.91,.58);
        portion(d,i);
        d.pop();
        d.push(2.17,0,.136);
        if(ready)token(d,i);
        else{
            d.push(0,0,0).lean(PI/4);
            d.box(0,0,0,.392,.392,.062,COPPER);
            d.box(0,0,.045,.267,.267,.039,DARK);
            d.pop();
            d.box(0,0,.072,.101,.106,.076,GOLD);
        }
        d.pop();
    }

    private static void token(FairPaint d,int i){
        switch(i){
            case 0->{ // the white patch
                for(int k=-2;k<=2;k++)
                    d.box(-.044*k,.106*k,0,.492-.134*abs(k),.115,.076,CREAM);
                d.box(.171,-.084,.051,.137,.117,.039,INK);
            }
            case 1->{ // Button's borrowed hat
                d.box(0,-.131,0,.696,.082,.106,GOLD);
                d.box(0,.022,0,.417,.246,.117,CANDLE);
                d.box(0,-.042,.063,.456,.088,.042,RED);
            }
            case 2->{ // the finish rope
                for(int s:SIDES){
                    d.box(.291*s,0,0,.062,.557,.077,GOLD);
                    rod(d,CREAM,.056,.291*s,.181,.039,.012*s,-.042,.039);
                }
                d.box(0,-.03,.06,.141,.114,.076,RED);
            }
            case 3->{
                d.push(0,0,0).lean(-.717);
                d.box(0,-.121,0,.056,.442,.054,GOLD);
                oval(d,CANDLE,0,.159,0,.123,.162,.065,6);
                d.pop();
            }
            case 4->{ // a ferry under sail
                d.box(0,-.147,0,.641,.071,.096,CREAM);
                d.box(0,-.218,0,.419,.083,.081,COPPER);
                d.box(0,.069,0,.043,.424,.075,GOLD);
                for(int k=0;k<3;k++)d.box(-.103+.02*k,-.035+.105*k,.023,.179-.041*k,.107,.044,CREAM);
                d.box(.103,.063,.03,.166,.141,.042,RED);
            }
            case 5->{ // a coil of tow rope
                d.push(0,.021,.018).tip(PI/2);
                for(int k=0;k<3;k++)rim(d,0,.258-.076*k,.071,.059,k==1?GOLD:CANDLE,11);
                d.pop();
                d.box(.26,-.158,.036,.067,.282,.052,GOLD);
            }
            case 6->{ // the coat and hidden meal ticket
                d.box(0,-.008,0,.362,.506,.085,BLUE);
                for(int s:SIDES)rod(d,BLUE,.118,.143*s,.176,0,.298*s,-.096,0);
                d.box(.087,-.112,.048,.142,.094,.051,CREAM);
                d.box(0,.093,.046,.052,.263,.04,GOLD);
            }
            default->{ // all six passengers
                for(int k=0;k<6;k++){
                    double x=.223*(k%3-1),y=k<3?-.117:.122;
                    d.box(x,y,0,.144,.169,.069,CREAM);
                    d.box(x,y+.066,.024,.161,.071,.076,k%2==0?GOLD:RED);
                }
            }
        }
    }

    // A child's chalk drawing, made of crooked strokes on warm paper.
    // Six skiffs flank the bridge. Jun's gold cup rides along the roof.
    private static void aqueduct(FairPaint d){
        d.box(0,0,.007,4.768,1.7,.024,0xbb7041);
        d.box(0,.021,.021,4.692,1.597,.018,0xf4d898);
        for(int s:SIDES){
            d.box(2.19*s,.681,.035,.124,.12,.057,OXIDE);
            d.box(2.19*s,.681,.069,.055,.06,.022,GOLD);
            for(int k=0;k<5;k++){
                double x=s*(.233+.452*k);
                d.line(x-.198,-.649,.039,x+.185,-.587-.024*(k%3),.039,.024,BLUE);
                d.line(x-.127,-.705,.038,x+.236,-.71+.024*(k%2),.038,.017,TIDE);
            }
            d.box(s*.379,-.122,.036,.087,.926,.012,OXIDE);
            d.line(.366*s,-.261,.037,.272*s,-.087,.037,.036,OXIDE);
            d.line(.273*s,-.086,.037,0,-.043,.037,.033,OXIDE);
            d.line(.01,.113,.042,.737*s,.107,.042,.037,OXIDE);
            for(int i=0;i<3;i++){
                double x=s*(.826+.558*i);
                d.push(x,-.347+(i==1?.117:0),.041).lean(.079*(i-1)*s);
                d.box(0,-.028,0,.472,.07,.011,INK);
                d.box(0,-.091,0,.326,.062,.011,OXIDE);
                d.box(0,.162,0,.027,.329,.012,INK);
                int hue=i==1?BLUE:s>0?RED:LEAF;
                for(int k=0;k<4;k++){
                    double w=.194-k*.041;
                    d.box(-.024-w/2,.047+.066*k,.002,w,.073,.012,hue);
                }
                d.box(.079,.277,.004,.149,.062,.013,RED);
                d.pop();
            }
            d.push(.258*s,.241,.048).tip(PI/2);
            rim(d,0,.104,.048,.013,INK,8);
            d.pop();
        }
        d.box(.013,.405,.043,.705,.231,.014,BLUE);
        for(int k=-1;k<=1;k++)d.box(.208*k,.43,.053,.137,.106,.012,CREAM);
        d.box(.008,.544,.042,.825,.053,.017,INK);
        d.box(0,.637,.046,.082,.164,.018,OXIDE);
        d.box(0,.691,.056,.217,.083,.014,GOLD);
        for(int k=0;k<5;k++){
            d.push(1.53,.491,.036).lean(k*PI/5);
            d.box(0,0,0,.564,.041,.009,COPPER);
            d.pop();
        }
        d.box(1.53,.491,.049,.277,.243,.014,GOLD);
    }
}
