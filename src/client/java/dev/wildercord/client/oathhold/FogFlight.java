package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.FogHand;
import dev.wildercord.world.sites.oathhold.KnotBook;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** East wall, between the two boom ends. The sheaves, winding drum,
 * sling and shadows on the cloth share the haulers' clock. */
final class FogFlight {
    private FogFlight(){}
    private static final int WOOD=0x662430,HEMP=0xe4ad68,OAK=0xac4731,DEEP=0x142243,MILK=0xffedc1;
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        if(x<875 || x>1012 || abs(abs(z)-256)>103)return;
        var world=mc.level;
        int s=z<0?-1:1;
        var base=home.offset(946,0,s*226);
        double x0=base.getX()+.5,y=base.getY(),z0=base.getZ()+.5;
        if(!eye.cullFrustum.isVisible(new AABB(x0-3,y,z0+s*30-36,x0+7,y+13,z0+s*30+36)))return;
        int loaded=0;
        for(int i=0;i<4;i++){
            var a=home.offset(KnotBook.station(s,i));
            if(world.getChunkSource().hasChunk(a.getX()>>4,a.getZ()>>4) &&
                world.getBlockState(a).is(Blocks.CHISELED_COPPER.waxed().oxidized()))loaded|=1<<i;
        }
        if(loaded==0)return;
        int mask=loaded,knots=KnotBook.read(mc.player);
        boolean night=Playbill.night(world.getOverworldClockTime());
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double along=(eye.pos.z-z0)*s,off=hypot(x-946.5,eye.pos.y-y-4);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x0-eye.pos.x,y-eye.pos.y,z0-eye.pos.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            draw(d,s,knots,t,night,along,off,mask);
        });
        stack.popPose();
    }
    static void draw(FairPaint d,int s,int knots,double t,boolean night,double along,double off,int mask){
        d.preserveFaces();
        boolean lit=KnotBook.raised(knots,s);
        double u=FogHand.run(s,t);
        d.stallLight(night);
        if((mask&8)!=0 && hypot(off,along)<65){
            d.push(4.035,4.664,0).yaw(-PI*.5);
            wheel(d,s,knots,u,t,hypot(off,along)<27);
            d.pop();
            d.push(2.474,1.5,0).yaw(-PI*.5);
            winch(d,s,knots,t,3);
            d.pop();
        }
        for(int i=0;i<3;i++){
            int dist=28+12*i;
            if((mask&(1<<i))==0 || hypot(off,along-dist)>46)continue;
            d.push(3.474,1.5,s*dist).yaw(-PI*.5);
            winch(d,s,knots,t,i);
            d.pop();
        }
        d.stallLight(night);
        cable(d,s,t,lit,along);
        int level=hypot(off,along-u)<24?2:hypot(off,along-u)<48?1:0;
        if(hypot(off,along-u)<73)sling(d,s,t,u,lit,level);
    }
    private static void cable(FairPaint d,int s,double t,boolean lit,double along){
        int jewel=s<0?JADE:FIRE;
        for(int i=0;i<60;i+=2){
            if(abs(along-i)>60)continue;
            double y=FogHand.drop(i),v=FogHand.drop(i+2);
            int salt=i%4==0?HEMP:COPPER;
            rod(d,salt,.123,0,y,s*i,0,v,s*(i+2));
            rod(d,WOOD,.054,.206,y-.132,s*i,.206,v-.132,s*(i+2));
            if(i%6==0 && i>0){
                d.push(.006,y+.003,s*i).tip(.5*atan((y-v)*s));
                d.box(.083,-.041,0,.381,.268,.168,GOLD);
                d.box(.081,-.031,0,.404,.197,.097,jewel);
                d.pop();
                if(lit){
                    double a=sin(i*.45+t*.107);
                    oval(d,LIGHT,.587+.091*a,y-.458,i*s,.066,.109+.035*a,.07,6);
                }
            }
        }
    }
    static void sling(FairPaint d,int s,double t,double u,boolean lit,int k){
        double top=FogHand.drop(u),phase=FogHand.clock(s,t);
        double out=phase<480?0:PI;
        double start=phase<22?phase+22:phase>938?phase-938:44;
        double turn=phase>=458 && phase<502?PI*step(phase,458,502):
            start<44?PI+PI*step(start,0,44):out;
        int metal=s<0?JADE:FIRE;
        d.push(0,top,u*s);
        d.push(0,.169,0).lean(PI*.5).yaw(u*4.3);
        turn(d,12,WOOD,-.182,0,-.161,.225,.166,.225,.187,0);
        rim(d,.166,.218,.071,.031,GOLD,12);
        d.box(0,.206,0,.373,.082,.062,metal);
        d.pop();
        d.box(-.247,0,0,.095,.758,.138,BRASS);
        d.box(0,-.327,0,.564,.126,.169,COPPER);
        double h=3.051+.119*cos(t*.117),w=.071*sin(.107*t);
        rod(d,HEMP,.078,0,-.36,0,0,-1.05,0);
        d.push(0,-1.05,0).yaw(turn+(s>0?0:PI)).lean(w);
        for(int a:SIDE){
            rod(d,GOLD,.069,0,0,0,a*.318,-h+1.23,.373);
        }
        rod(d,HEMP,.068,0,0,0,0,-h+1.189,-.824);
        d.push(0,1.05-h,0).tip(.049*cos(.094*t));
        RibbonRay.swim(d,s<0,t,lit,k);
        if(lit){
            for(int i=0;i<12;i++){
                double q=2*PI*i/12.+.071*t;
                d.push(1.339*cos(q),-.357+.266*sin(q*3),1.372*sin(q)).lean(PI*.25+.057*t);
                d.box(0,0,0,.063,.091,.088,i%2==0?LIGHT:metal);
                d.pop();
            }
        }
        d.pop();
        d.pop();
        d.pop();
    }
    private static void hoop(FairPaint d,double r,double breadth,double depth,int color,int k){
        double z=depth*.5;
        d.push(0,0,0).tip(PI*.5);
        turn(d,k,color,-z,r-breadth,-z,r-.024,-.74*z,r,z*.74,r,z,r-.024,z,r-breadth);
        band(d,z,r-breadth,-z,r-breadth,tone(color,181),k);
        d.pop();
    }
    static void wheel(FairPaint d,int s,int knots,double run,double t,boolean detail){
        int field=s<0?PEACOCK:CLARET,glint=s<0?JADE:FIRE;
        boolean lit=KnotBook.raised(knots,s);
        int points=detail?48:24;
        // The winding face turns against a fixed frame and centre boss.
        d.push(0,0,0).lean(s*run/2.553);
        hoop(d,2.627,.39,.608,WOOD,points);
        d.push(0,0,.235);
        hoop(d,2.67,.113,.282,GOLD,points);
        hoop(d,2.357,.119,.163,COPPER,points);
        hoop(d,1.397,.102,.175,GOLD,points);
        d.pop();
        for(int i=0;i<12;i++){
            d.push(0,0,0).lean(PI*i/6);
            d.box(0,2.647,0,.422,.53,.436,i%2==0?COPPER:WOOD);
            d.box(0,2.832,.022,.438,.151,.478,i%2==0?GOLD:HEMP);
            beam(d,i%2==0?field:OAK,.241,.341,0,.419,0,0,2.3,0);
            shard(d,i%2==0?field:BRASS,GOLD,-.058,.704,.133,.583,2.201,.133,.242,.176,detail);
            d.push(.017,2.445,.335).lean(PI*.25);
            d.box(0,0,0,.218,.218,.145,lit?LIGHT:glint);
            d.pop();
            if(detail){
                d.box(0,2.129,.113,.305,.145,.32,GOLD);
                if(i%2==0)shard(d,glint,CANDLE,0,.901,.219,0,1.543,.208,.117,.13,true);
                else rod(d,HEMP,.059,0,1.746,.22,.286,2.045,.23);
            }
            d.pop();
        }
        d.push(0,0,.071).tip(PI*.5);
        turn(d,24,field,-.547,0,-.41,1.014,.147,.902,.266,.718,.381,0);
        rim(d,.22,.894,.13,.087,GOLD,24);
        d.pop();
        d.pop();
        glow(d);
        d.push(0,0,.482).tip(PI*.5);
        turn(d,18,GOLD,-.153,0,-.112,.708,.012,.716,.117,.616,.117,0);
        d.pop();
        oval(d,field,0,0,.605,.576,.573,.106,16);
        for(int dir:SIDE)shard(d,glint,MILK,.014*dir,-.224,.714,.486*dir,.157,.742,.159,.064,true);
        oval(d,lit?LIGHT:CANDLE,0,0,.768,.087,.123,.071,6);
        bend(d,lit?LIGHT:BRASS,.059,0,-.061,.748,0,-.316,.725,.097,-.408,.721);
        for(int dir:SIDE){
            // Chocks screwed to the stone feet. The haulers' lines
            // feed through a stationary brass ring on either side.
            beam(d,WOOD,.205,.275,dir*1.938,-2.793,-.174,dir*1.384,-1.734,1.079);
            d.push(dir*1.384,-1.734,1.079).yaw(dir*.471);
            hoop(d,.176,.061,.088,GOLD,10);
            d.pop();
        }
        // The hanging pennants fill in independently as the player
        // brings the three spindles into tune.
        for(int col=-1;col<=1;col++){
            boolean match=KnotBook.match(knots,s,col+1);
            double q=.04*sin(t*.086+col);
            d.push(col*.685,-2.84,.598).lean(q);
            d.box(0,0,0,.552,.807,.141,match?glint:field);
            d.push(0,-.376,0).lean(PI*.25);
            d.box(0,0,0,.386,.386,.123,match?glint:field);
            d.box(0,.023,.01,.204,.204,.157,GOLD);
            d.pop();
            if(match)oval(d,LIGHT,0,-.04,.094,.113,.143,.073,6);
            d.pop();
        }
    }
    static void winch(FairPaint d,int s,int n,double t,int i){
        int field=s<0?PEACOCK:CLARET,light=s<0?JADE:FIRE;
        boolean head=i==3,ok=head?KnotBook.raised(n,s):KnotBook.match(n,s,i);
        int count=head?(ok?3:0):KnotBook.wound(n,s,i);
        glow(d);
        if(!head){
            int k=KnotBook.target(s,i);
            // Block face to the left of the hanging lights stays
            // accessible from the entire width of the footway.
            d.push(0,3.499,.273);
            rod(d,WOOD,.131,-1.569,-.115,0,1.569,-.115,0);
            for(int j=1-k;j<k;j+=2){
                double a=.046*sin(t*.119+j*.91);
                d.push(j*.441,-.156,0).lean(a);
                rod(d,HEMP,.089,0,0,0,0,-.606,0);
                d.push(0,-.966,0);
                hoop(d,.406,.119,.158,GOLD,14);
                d.push(0,0,.003).lean(.746);
                d.box(0,0,0,.343,.343,.144,light);
                d.box(0,0,0,.15,.15,.21,LIGHT);
                d.pop();
                d.pop();
                d.box(0,-1.362,0,.149,.184,.199,BRASS);
                tassel(d,ok?LIGHT:light,0,-1.363,0,.574,a*2);
                d.pop();
            }
            d.pop();
        }
        d.push(0,0,.073);
        d.box(0,0,0,.841,.846,.149,field);
        hoop(d,.425,.098,.25,GOLD,16);
        d.push(0,0,.179).lean(-PI/2*count);
        d.box(0,.134,0,.143,.492,.083,MILK);
        d.box(0,.296,.026,.174,.091,.128,ok?LIGHT:COPPER);
        d.pop();
        oval(d,CANDLE,0,0,.264,.132,.132,.118,8);
        for(int j=0;j<3;j++){
            d.push((j-1)*.696,.657,.017).lean(PI*.25);
            d.box(0,0,0,.449,.449,.141,WOOD);
            d.box(0,0,.071,.37,.37,.089,GOLD);
            d.box(0,0,.114,.249,.249,.077,j<count?ok?LIGHT:light:DEEP);
            d.pop();
        }
        d.pop();
    }
}
