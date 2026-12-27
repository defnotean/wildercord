package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.AudienceHall;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Petition;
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
import static java.lang.Math.*;

/** Six signing tables down the nave. Only put the gilding on a pair
 * of surviving posts. The brass model follows the same axes as the
 * old furniture, turned to face a traveller walking down the carpet. */
final class SealOffice {
    private static final int ROSE=0xd71935, INK=0x171345, OAK=0x4a2221;
    private static final int[] SIDES={-1,1};
    private SealOffice(){}

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier texture,double t,
                       boolean night,CourtRoll roll){
        var level=mc.level;
        var cam=ctx.levelState().cameraRenderState;
        var p=cam.pos;
        if(abs(p.x-home.getX())>77 || abs(p.z-home.getZ()+142)>100)return;
        for(int n=0;n<AudienceHall.TABLES;n++){
            var key=home.offset(AudienceHall.tableX(n),17,AudienceHall.tableZ(n));
            double x=key.getX()+.5,y=key.getY()+1,z=key.getZ()+.5;
            double r=p.distanceToSqr(x,y+2,z);
            if(r>72*72 || !cam.cullFrustum.isVisible(new AABB(x-2,y-1,z-6,x+2,y+7,z+6)))continue;
            if(!level.getChunkSource().hasChunk(key.getX()>>4,(key.getZ()-5)>>4)
                || !level.getChunkSource().hasChunk(key.getX()>>4,(key.getZ()+5)>>4)
                || !level.getBlockState(key).is(Blocks.GILDED_BLACKSTONE)
                || !level.getBlockState(key.north(2).above(4)).is(Blocks.DARK_OAK_FENCE)
                || !level.getBlockState(key.south(2).above(4)).is(Blocks.DARK_OAK_FENCE))continue;
            int detail=r<17*17?2:r<37*37?1:0;
            int station=n;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-p.x,y-p.y,z-p.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(texture),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,0,0).yaw((station%2==0?1:-1)*PI*.5);
                arch(d,station,roll,t,detail);
                DeskWork.fill(d,station,roll,t,detail);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static void arch(FairPaint d,int station,CourtRoll roll,double t,int detail){
        double wave=t*.0587+station*1.721;
        for(int s:SIDES){
            double x=s*2;
            d.box(x,2,0,.302,4,.302,OAK);
            d.box(x,.162,0,.49,.29,.49,COPPER);
            d.box(x,3.896,0,.56,.185,.56,GOLD);
            d.box(x,4.141,0,.261,.4,.261,OXIDE);
            d.push(x,4.379,0).lean(PI*.25);
            d.box(0,0,0,.284,.284,.257,GOLD);
            d.box(0,0,.149,.107,.107,.061,CANDLE);
            d.pop();
            d.box(x,3.19,0,.416,.159,.417,GOLD);
            if(detail>0){
                d.box(x,1.122,0,.37,.123,.37,GOLD);
                d.box(x,3.015,0,.388,.059,.388,COPPER);
                d.box(x,.534,0,.389,.229,.389,OXIDE);
                d.box(x,3.738,0,.4,.11,.401,COPPER);
                if(detail==2){
                    d.box(x-.061,2,.153,.042,3.88,.017,0x925331);
                    d.box(x,.638,0,.427,.069,.421,GOLD);
                    d.box(x,4.091,0,.308,.061,.328,GOLD);
                    d.box(x,3.939,0,.563,.051,.563,CANDLE);
                }
            }
            // A crown and two interlocking trefoils. Each narrow fillet
            // bends round a dark wood core and catches a line of light.
            bend(d,OAK,.283,x,3.19,0,1.48*s,3.9,0,1.02*s,4.075,0,0,4.118,0);
            bend(d,GOLD,.136,x,3.19,.114,1.48*s,3.9,.114,1.02*s,4.075,.114,0,4.118,.114);
            bend(d,GOLD,.128,x,2.52,0,1.764*s,2.91,0,1.458*s,3.021,0,s,2.829,0,
                .842*s,3.118,0,.51*s,3.286,0,.236*s,3.221,0,0,2.98,0);
            d.box(2.98*s,3.157,0,2.13,.117,.112,GOLD);
            d.box(4.067*s,3.157,0,.168,.247,.216,CANDLE);
            if(detail>0){
                d.push(.557*s,3.737,0).lean(PI*.25);
                d.box(0,0,0,.607,.607,.092,INK);
                d.box(0,0,.052,.178,.178,.112,GOLD);
                d.pop();
                bend(d,COPPER,.088,2*s,2.612,-.094,1.77*s,3.313,-.094,1.36*s,3.451,-.094,s,2.829,-.094);
                bend(d,GOLD,.08,.984*s,3.088,.071,1.071*s,3.599,.071,1.283*s,3.791,.071,
                    1.452*s,3.658,.071,1.573*s,3.33,.071);
                bend(d,OAK,.146,2*s,3.492,0,2.302*s,3.67,0,2.731*s,3.567,0,3.012*s,3.161,0);
                if(detail==2){
                    bevel(d,s,0);
                    bevel(d,s,1);
                }
            }
            for(int i=0;i<2;i++){
                int slot=(station*2+i+(s>0?4:0))%8;
                var q=Petition.ALL.get(slot);
                var seal=q.road.tokens.get(roll.offered(q)?(roll.drill(q)?1:0):(s>0?1:0));
                d.push(s*(2.59+.767*i),3.148,.007).tip(s*.04*cos(wave+i)).scale(.715);
                ribbon(d,roll.offered(q)?seal.rgb:(i==0?ROSE:0x0a9a99),t+slot*27,detail,roll.filed(q));
                d.pop();
            }
            if(detail>0){
                // A little folded letter turns on its gilded support.
                d.push(s*3.023,3.515,0).yaw(s*-.718).scale(.754);
                d.box(0,.183,0,.044,.58,.044,COPPER);
                d.push(0,.515,0).lean(.074*sin(wave)).tip(-.125);
                dove(d,t+s*74+station*47,detail);
                d.pop();d.pop();
            }
        }
        crown(d,detail);
        d.push(0,3.29,0).lean(.06*sin(wave*.75)).yaw(.251*sin(wave*.394));
        for(int s:SIDES){
            rod(d,COPPER,.064,s*.328,0,0,s*.34,-.863,0);
            if(detail>0)for(int i=0;i<4;i++)d.box(s*.333,-.187-i*.165,0,.093,.114,.093,CANDLE);
        }
        d.push(0,-1.229,0);
        stamp(d,detail,roll.count()==8);
        d.pop();
        if(detail>0)for(int i=-1;i<=1;i++)tassel(d,GOLD,.26*i,-1.644+.055*abs(i),0,.475-.118*abs(i),.082*sin(wave*.964+i));
        d.pop();
    }

    private static void bevel(FairPaint d,int s,int i){
        double x=i==0?.251:1.274,y=i==0?3.572:3.749;
        bend(d,CANDLE,.065,s*(x-.231),y-.116,.126,s*x,y+.131,.126,s*(x+.209),y-.047,.126);
        d.push(s*x,y+.128,.126).lean(PI*.25);
        d.box(0,0,0,.1,.1,.12,GOLD);
        d.pop();
    }

    private static void ribbon(FairPaint d,int dye,double t,int detail,boolean signed){
        int fill=tone(dye,197);
        for(int s:SIDES){
            d.push(s*.218,0,0).tip(.074*sin(t*.049+s*.278));
            d.box(0,-.86,0,.449,1.724,.064,fill);
            d.push(0,-1.69,0).lean(-s*.785);
            d.box(0,0,0,.308,.308,.059,fill);
            d.pop();
            d.box(s*.153,-.842,0,.045,1.736,.084,GOLD);
            if(detail>0){
                d.box(0,-.096,.025,.429,.081,.078,CANDLE);
                rod(d,GOLD,.059,-s*.215,-1.38,.058,s*.196,-1.79,.058);
                d.box(0,-.01,0,.095,.2,.164,dye);
            }
            d.pop();
        }
        d.push(0,-.792,.11).lean(PI*.25);
        d.box(0,0,0,.281,.281,.061,signed?CANDLE:GOLD);
        if(detail>0){
            d.box(0,0,.041,.119,.118,.059,signed?ROSE:fill);
            if(detail==2)for(int s:SIDES){
                d.box(.31*s,0,0,.112,.112,.066,GOLD);
                d.box(0,.31*s,0,.112,.112,.066,GOLD);
            }
        }
        d.pop();
    }

    static void crown(FairPaint d,int detail){
        d.push(0,4.156,.073);
        d.box(0,0,0,1.26,.23,.277,COPPER);
        d.box(0,.082,.122,1.286,.109,.116,CANDLE);
        for(int i=-1;i<=1;i++){
            double x=i*.598,h=i==0?.69:.48;
            d.push(x,0,0).lean(-i*.252);
            d.box(0,h*.47,0,.141,h,.199,GOLD);
            d.push(0,h,0).lean(PI*.25);
            d.box(0,0,0,.293,.293,.252,GOLD);
            if(detail>0)d.box(0,0,.127,.113,.113,.046,CANDLE);
            d.pop();d.pop();
        }
        d.pop();
    }

    private static void stamp(FairPaint d,int detail,boolean complete){
        int edge=complete?GOLD:0x991838;
        if(detail==0){
            d.push(0,0,0).lean(PI*.25);
            d.box(0,0,0,.849,.849,.19,edge);
            d.box(0,0,0,.564,.564,.234,complete?CANDLE:ROSE);
            d.pop();
            return;
        }
        d.push(0,0,0).tip(PI*.5);
        int n=detail==2?14:9;
        turn(d,n,edge,-.153,0,-.152,.45,-.103,.581,.095,.59,.151,.481,.152,0);
        rim(d,.147,.523,.101,.051,complete?CANDLE:0xff4e42,n);
        d.pop();
        if(complete)sun(d,.376,8);
        else{
            for(int i=0;i<4;i++){
                d.push(0,0,.192).lean(i*PI*.5);
                d.box(0,.136,0,.062,.304,.071,0xf84943);
                d.push(0,.264,0).lean(PI*.25);
                d.box(0,0,0,.114,.114,.095,0xff5942);
                d.pop();
                if(detail==2)d.box(.075,.172,0,.051,.081,.086,0xda2334);
                d.pop();
            }
        }
    }

    private static void dove(FairPaint d,double t,int detail){
        d.box(0,0,0,.587,.21,.198,0xffe2c7);
        d.box(.266,.105,0,.226,.228,.198,0xfff6df);
        d.box(.407,.078,0,.096,.069,.112,COPPER);
        d.box(-.339,-.025,0,.286,.071,.273,0xffefce);
        for(int s:SIDES){
            d.push(0,0,.079*s).tip(-s*(.881+.262*cos(t*.081)));
            d.box(-.065,0,.246*s,.374,.059,.535,0xfff3d9);
            if(detail==2){
                d.box(.319,.138,.103*s,.037,.032,.016,DARK);
                for(int i=0;i<3;i++)d.box(.052-.134*i,0,s*(.507-i*.056),.107,.033,.192,CANDLE);
            }
            d.pop();
        }
        double x=-.365,y=-.044;
        for(int i=1;i<=6;i++){
            double a=-.375-.165*i,b=-.059-.059*i+.084*sin(t*.091-.78*i);
            beam(d,ROSE,.039,.097,x,y,0,a,b,.039*sin(i));
            x=a;y=b;
        }
    }
}
