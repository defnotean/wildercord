package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.ExchangeRooms;
import dev.wildercord.world.sites.oathhold.ExchangeRooms.Trade;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;

/** Inlaid fasciae, the repairer's trial dial and samples on the benches.
 * The masonry and usable counters stand on their own. Earlier versions
 * of the Exchange have neither the work blocks nor these lintels. */
final class ExchangeView {
    private ExchangeView(){}
    private static final Trade[] SHOPS=Trade.values();
    private static final int[] ENDS={-1,1};
    private static final int CREAM=0xfff7d7,VERDIGRIS=0x55c6b7,ROSE=0xc12f43;

    static void submit(LevelRenderContext context,ClientLevel level,BlockPos origin,Identifier texture){
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(origin.getX()-eye.x)>51 || abs(origin.getZ()+ExchangeRooms.CROSSING-eye.z)>56 ||
            abs(origin.getY()+5-eye.y)>22)return;
        long ticks=level.getOverworldClockTime();
        for(var trade:SHOPS){
            int face=trade.front();
            var p=origin.offset(trade.x(),1,trade.z());
            double x=p.getX()+.5,y=p.getY()-1,z=p.getZ()+.5;
            double dx=x-eye.x,dz=z-eye.z;
            double distance=dx*dx+dz*dz;
            if(distance>36*36 || face*dz>1 || !camera.cullFrustum.isVisible(
                    new AABB(x-3.6,y+1.9,z-2.3,x+3.6,y+9.9,z+2.3)))continue;
            var crest=p.offset(0,7,face);
            if(!level.hasChunkAt(p) || !level.hasChunkAt(crest) ||
                !level.getBlockState(p).is(trade.table) || !level.getBlockState(crest).is(trade.color) ||
                !level.getBlockState(crest.above()).is(OCHRE_FROGLIGHT))continue;
            var left=p.offset(-face,0,0);
            boolean stock=distance<18*18 && level.hasChunkAt(left) &&
                level.getBlockState(left).is(DARK_OAK_PLANKS) && level.getBlockState(left.above()).isAir();
            var mechanism=p.offset(0,3,-face);
            boolean dial=trade==Trade.HOURS && level.hasChunkAt(mechanism) &&
                level.getBlockState(mechanism).is(OCHRE_FROGLIGHT);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(dx,y-eye.y,dz);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(texture),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                d.stallLight(Playbill.night(ticks));
                d.push(0,0,0).yaw(face<0?PI:0);
                sign(d,trade);
                if(dial)dial(d,ticks);
                if(stock)stock(d,trade);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static void sign(FairPaint d,Trade trade){
        int enamel=switch(trade){case BREAD->ROSE;case LIGHT->TEAL;case FLAGS->BLUE;case HOURS->OXIDE;};
        d.push(0,8.48,1.53);
        d.box(0,0,0,6.92,.86,.11,DEEP);
        d.box(0,0,.06,6.81,.65,.083,enamel);
        for(int s:ENDS){
            d.box(0,.381*s,.091,6.94,.059,.081,GOLD);
            for(int i=0;i<3;i++){
                double a=s*(1.334+i*.813);
                d.push(a,0,.123).lean(PI/4);
                d.box(0,0,0,.397,.397,.05,GOLD);
                d.box(0,0,.027,.276,.276,.051,DEEP);
                d.box(0,0,.052,.127,.127,.051,CREAM);
                d.pop();
            }
        }
        d.push(0,0,.13).tip(PI/2);
        turn(d,12,DEEP,0,.751,.184,.864,.203,0);
        rim(d,.152,.876,.163,.049,GOLD,12);
        d.pop();
        d.push(0,0,.346);
        switch(trade){
            case BREAD->{
                for(int i=-1;i<=1;i++){
                    d.push(.311*i,-.043,0).lean(-.37*i);
                    d.box(0,0,0,.042,.948,.071,COPPER);
                    for(int j=0;j<4;j++)for(int s:ENDS){
                        d.push(.065*s,.349-.152*j,0).lean(-.66*s);
                        d.box(0,0,0,.097,.226,.11,j==3?GOLD:CANDLE);
                        d.pop();
                    }
                    d.pop();
                }
                d.box(0,-.305,.068,.63,.093,.115,ROSE);
            }
            case LIGHT->{
                d.box(0,0,0,.553,.616,.069,CANDLE);
                for(int s:ENDS){
                    d.box(.291*s,0,.052,.059,.69,.064,GOLD);
                    d.box(0,.374*s,.044,.823,.109,.091,COPPER);
                    d.box(0,.471*s,.071,.397,.108,.093,GOLD);
                    d.box(0,.584*s,.039,.125,.197,.07,GOLD);
                }
                d.box(0,0,.054,.093,.715,.11,CREAM);
            }
            case FLAGS->{
                d.box(-.378,0,0,.063,1.139,.064,GOLD);
                for(int i=0;i<5;i++){
                    double y=.14+.066*cos(i*1.48);
                    d.box(i*.188-.255,y,0,.191,.545,.069,i%2==0?CREAM:WAX);
                    d.box(i*.188-.255,y-.177,.051,.196,.088,.05,VERDIGRIS);
                }
            }
            case HOURS->sun(d,.726,12);
        }
        d.pop();
        d.pop();
    }

    private static void dial(FairPaint d,long ticks){
        d.push(0,4.5,-.49);
        d.push(0,0,0).tip(PI/2);
        turn(d,24,DEEP,0,1.638,.108,1.675,.13,0);
        rim(d,.083,1.701,.185,.031,GOLD,24);
        rim(d,.133,1.24,.046,.015,TEAL,24);
        d.pop();
        for(int i=0;i<12;i++){
            d.push(0,0,.168).lean(i*PI/6);
            d.box(0,1.44,0,i%3==0?.132:.081,i%3==0?.328:.217,.091,i%3==0?CREAM:GOLD);
            d.pop();
        }
        // +Z points out of the case. Both hands share the tower's time.
        for(int i=0;i<2;i++){
            boolean minute=i==1;
            double tail=minute?.291:.218,length=minute?1.285:.877;
            d.push(0,0,.254+i*.085).lean(ExchangeRooms.hand(minute,ticks));
            d.box(0,(length-tail)*.5,0,minute?.081:.147,length+tail,.067,minute?CREAM:GOLD);
            d.push(0,length-.09,.012).lean(PI/4);
            d.box(0,0,0,.157,.157,.073,minute?CREAM:GOLD);
            d.pop();
            d.pop();
        }
        d.push(0,0,.346).tip(PI/2);
        turn(d,8,COPPER,0,.194,.113,.159,.144,0);
        d.pop();
        d.pop();
    }

    private static void stock(FairPaint d,Trade trade){
        d.push(-1,2.005,.015);
        switch(trade){
            case BREAD->pie(d);
            case LIGHT->pot(d,TEAL,true);
            case FLAGS->{
                for(int s:ENDS){
                    d.push(s*.181,0,-.124).scale(.85);
                    bolt(d,s>0?CREAM:BLUE);
                    d.pop();
                }
            }
            case HOURS->{
                d.push(-.074,0,.126).yaw(.19);
                book(d,ROSE);
                d.pop();
            }
        }
        d.pop();
    }
}
