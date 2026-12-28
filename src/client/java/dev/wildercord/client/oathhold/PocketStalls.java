package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import dev.wildercord.world.sites.oathhold.PocketMarket;

/** One minute, one table. A little counter unfolds from the page.
 * The shutters open before the roof lifts and the counter turns.
 * Customers stand on either side. There is no display inventory. */
final class PocketStalls {
    private PocketStalls(){}
    private static final int WOOD=0x672336,PAPER=0xffebae,MARINE=0x183868,RED=0xb41134;
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var world=mc.level;
        long now=world.getGameTime();
        double tick=now+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var p:world.players()){
            var f=PocketMarket.model(p,now);
            if(f==null)continue;
            var a=f.at();
            double r=eye.pos.distanceToSqr(a.getX()+.5,a.getY()+1.24,a.getZ()+.5);
            if(r>32*32 || !world.getChunkSource().hasChunk(a.getX()>>4,a.getZ()>>4)
                    || !world.getBlockState(a).is(Blocks.CRAFTING_TABLE) || !world.getBlockState(a.above()).isAir()
                    || !eye.cullFrustum.isVisible(new AABB(a).inflate(.21,1.27,.21)))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(a.getX()+.5-eye.pos.x,a.getY()+1.002-eye.pos.y,a.getZ()+.5-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(Playbill.night(world.getOverworldClockTime()));
                stand(d,f,tick-f.start(),r<10*10?2:r<20*20?1:0);
            });
            stack.popPose();
        }
    }
    private static double ease(double u){
        u=clamp(u,0.,1.);
        return u*u*(3-2*u);
    }
    static void stand(FairPaint d,PocketMarket.Stall f,double t,int k){
        double now=min(t,1200-t);
        double paper=ease(now/8),lift=ease((now-5)/13),roof=ease((now-13)/11);
        int ink=Handcart.cloth(f.shop()),flag=f.colour()==1?JADE:CORAL;
        int e=f.trim()%2==0?MARINE:RED;
        d.preserveFaces();
        d.push(0,.008,0).yaw(-f.face()*PI/2).scale(1,.871,1);
        d.box(0,.009,0,.513,.019,.786,PAPER);
        for(int s:SIDE){
            d.push(.246*s,.018,0).lean(PI*(1-paper)*.961*s);
            d.box(.119*s,.0045,0,.241,.019,.786,PAPER);
            d.box(.196*s,.017,0,.022,.007,.789,e);
            d.pop();
        }
        if(lift>.008){
            d.push(0,.032,0).scale(1,lift,1);
            d.box(0,.041,0,.854,.077,.713,WOOD);
            d.box(0,.077,0,.802,.023,.726,HONEY);
            d.box(0,.113,0,.772,.065,.704,e);
            d.box(0,.139,0,.798,.024,.724,ink);
            d.box(0,.151,0,.761,.007,.681,felt(f.shop()));
            for(int s:SIDE){
                if(k>0)keeper(d,f.shop(),s,s>0?ink:e,t);
                for(int p:SIDE){
                    d.box(s*.407,.061,p*.317,.049,.126,.065,BRASS);
                    d.box(s*.254,.114,p*.367,.142,.008,.012,HONEY);
                }
            }
            for(int s:SIDE){
                for(int side:SIDE){
                    d.box(.366*s,.426,side*.297,.039,.614,.04,WOOD);
                    d.box(.366*s,.233,side*.297,.051,.178,.052,BRASS);
                    d.box(.366*s,.661,side*.297,.06,.083,.062,HONEY);
                }
                d.box(0,.674,.302*s,.731,.03,.042,BRASS);
                for(int i=0;i<f.rank();i++){
                    d.push(.107*(i+.5-f.rank()*.5),.096,.372*s).lean(PI/4);
                    d.box(0,0,0,.059,.059,.023,i==1?flag:HONEY);
                    d.pop();
                }
            }
            // Four different roof constructions. Each trade cuts a
            // different number of folds and ties under its own sign.
            if(roof>.015){
                d.push(0,.708,0).scale(1,roof,1);
                canopy(d,f.shop(),ink,e,flag,t,k);
                d.pop();
            }
            turn(d,12,BRASS,.155,.262,.178,.27,.193,.259,.193,0);
            turn(d,14,WOOD,.193,.252,.233,.238,.234,0);
            turn(d,14,PAPER,.231,.224,.24,.219,.24,0);
            double angle=t*.048;
            d.push(0,.244,0).yaw(angle);
            if(k>0)for(int i=0;i<12;i++){
                d.push(0,0,0).yaw(i*PI/6);
                d.box(.246,-.033,0,.019,.031,.022,i%2==0?HONEY:flag);
                d.pop();
            }
            double scale=switch(f.shop()){
                case 1,15->.716;
                case 0,4,5,6,10,14->.438;
                default->.551;
            };
            d.push(0,0,0).scale(scale);
            Goods.sample(d,f.shop(),ink,t,2,k>0);
            d.pop();
            if(k>0)for(int j=0;j<6;j++){
                d.push(0,0,0).yaw(j*PI/3);
                d.box(.215,.0003,0,.027,.012,.036,j%2==0?PAPER:flag);
                d.pop();
            }
            d.pop();
            d.pop();
        }
        d.pop();
    }
    private static int felt(int n){
        return switch(n/4){
            case 0->0x601233;case 1->0x451e19;case 2->0x312558;default->0x094960;
        };
    }
    /** Two folded paper shopkeepers, balanced on the rails. At
     * opposite ends of the page they take turns calling to customers. */
    private static void keeper(FairPaint d,int n,int side,int dye,double t){
        double pulse=.5+.5*sin(t*.164+PI*(side>0?1:0));
        double raise=pow(pulse,3),nod=.36*pow(1-pulse,4);
        boolean light=side>0;
        int face=light?0xffd09c:0xb2654c,hair=light?0x782c27:0x231a31;
        d.push(.313*side,.152,.156*side).yaw(-side*PI*(light?.32:.68));
        d.box(0,.021,0,.113,.039,.113,WOOD);
        d.push(0,.038,0).tip(nod);
        d.box(0,.047,0,.096,.095,.085,dye);
        d.box(0,.032,0,.109,.018,.092,HONEY);
        d.box(0,.13,.002,.116,.104,.093,face);
        d.box(0,.178,0,.123,.039,.097,hair);
        d.box(0,.145,-.044,.125,.087,.032,hair);
        for(int s:SIDE){
            d.box(s*.031,.133,.051,.013,.023,.011,LEAD);
            d.push(.052*s,.085,0).tip(s<0?.419:.645+1.52*raise).lean(s<0?.417*s:.829*s+.427*raise);
            d.box(0,-.024,0,.036,.069,.04,dye);
            d.box(0,-.072,0,.033,.029,.035,face);
            d.pop();
        }
        d.box(0,.112,.054,.019,.008,.006,RED);
        switch(n){
            case 1,15 -> {
                d.box(0,.2,0,.124,.035,.107,SILK);
                for(int i=-1;i<=1;i++)oval(d,SNOWCAP,i*.043,.224,.011,.064,i==0?.083:.056,.114,7);
            }
            case 0,3,9,10->{
                d.box(0,.183,.004,.131,.019,.107,Handcart.cloth(n));
                d.push(-.047,.193,.026).lean(.638+.237*raise);
                d.box(0,.031,0,.024,.086,.037,CORAL);
                d.box(.021,.039,0,.02,.062,.043,HONEY);
                d.pop();
            }
            case 4,5,6,7 -> {
                d.box(0,.189,0,.139,.066,.126,INDIGO);
                d.box(0,.176,0,.154,.017,.14,HONEY);
                d.box(0,.233,-.026,.033,.06,.098,RED);
            }
            default -> {
                d.box(0,.184,0,.165,.017,.147,HONEY);
                d.box(0,.204,0,.101,.032,.095,dye);
                d.box(0,.222,0,.073,.013,.085,BRASS);
            }
        }
        d.pop();
        d.pop();
    }
    private static void canopy(FairPaint d,int n,int ink,int e,int flag,double t,int k){
        int ward=n/4,pleats=3+(n%4);
        double w=.943/pleats;
        for(int s:SIDE){
            for(int i=0;i<pleats;i++){
                double x=-.4715+w*(i+.5);
                int dye=(i&1)==0?ink:ward==3?PAPER:e;
                double a=ward==0?.197:ward==1?.114:ward==2?.211:.176;
                double h=ward==2?.075*pow(2*x,2):ward==3?.03*sin(t*.147+i):0;
                beam(d,dye,w+.001,.036,x,a,0,x,h,.389*s);
                d.box(x,h-.024,.387*s,w,.037,.047,BRASS);
                double len=ward==0?.045+.028*(i%2):ward==3?.061:.018;
                d.box(x,h-.039-len*.5,.391*s,w*.917,len,.031,dye);
                if(k>0){
                    double beamY=h-.036-len;
                    d.box(x,beamY,.392*s,w*.723,.017,.034,HONEY);
                    d.push(x,beamY-.008,.39*s).lean(PI/4);
                    d.box(0,0,0,.027,.027,.036,PAPER);
                    d.pop();
                    rod(d,PAPER,.009,x-.427*w,a+.022,0,x-.427*w,h+.02,.386*s);
                }
                if(ward==1){
                    d.box(x,.099,.129*s,w*.633,.097,.057,dye);
                    d.box(x,.152,.129*s,w*.691,.017,.062,HONEY);
                }
            }
            if(ward==2){
                d.box(.432*s,.133,0,.048,.239,.852,e);
                rod(d,HONEY,.038,.429*s,.186,.35,.429*s,.25,.435);
                rod(d,HONEY,.038,.429*s,.186,-.35,.429*s,.25,-.435);
            }
            if(k>0){
                // The two silk pendants swing on separate hinges.
                d.push(.409*s,-.011,.341*s).lean(.159*sin(t*.143+s));
                turn(d,7,flag,-.115,.018,-.064,.057,-.017,.043,0,.024);
                tassel(d,HONEY,0,-.115,0,.091,.035*sin(t*.187));
                d.pop();
            }
        }
        d.box(0,ward==1?.111:.206,0,.974,.032,.058,HONEY);
        if(k>0)for(int s:SIDE){
            double y=ward==1?.118:.218;
            d.push(.367*s,y,0).lean(.031*sin(.18*t));
            d.box(0,.026,0,.019,.111,.021,WOOD);
            d.box(.05*s,.068,.002,.098,.055,.012,flag);
            d.box(.05*s,.049,.002,.103,.012,.016,PAPER);
            d.pop();
            for(int b:SIDE){
                bend(d,HONEY,.017,.366*s,-.151,.3*b,.298*s,-.074,.307*b,.183*s,-.025,.306*b);
                d.box(.365*s,-.146,b*.295,.054,.046,.051,ink);
            }
        }
        double h=ward==1?.139:.23;
        d.push(0,h+.059,0).yaw(.26*sin(t*.094)).lean(PI*.25);
        d.box(0,0,0,.117,.117,.058,e);
        d.box(0,0,0,.084,.084,.064,flag);
        d.pop();
    }
}
