package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.ShopWindow;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import dev.wildercord.world.sites.oathhold.BarrowBook;
import dev.wildercord.world.sites.oathhold.PocketMarket;

/** A drying rack made of two booms locked to the timber lintel.
 * Stop at the line to find the supplier of the last piece on a cart.
 * The inside edge carries the colours of the apprentice's own shop. */
final class DryingLines {
    private DryingLines(){}
    private static final int UMBER=0x592335,ROSE=0xfb819b,PITCH=0x34223a,BLUEBELL=0x748be9;
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        double near=min(abs(x),abs(z)),far=max(abs(x),abs(z));
        if(far<235 || far>961 || near>108 || eye.pos.y-home.getY()>47)return;
        var world=mc.level;
        var chunks=world.getChunkSource();
        boolean night=Playbill.night(world.getOverworldClockTime());
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long page=BarrowBook.book(mc.player);
        var ledger=PocketMarket.read(mc.player);
        for(int i=0;i<ShopWindow.ALL.size();i++){
            var f=ShopWindow.ALL.get(i);
            double x0=home.getX()+f.x(0,-16)+.5,z0=home.getZ()+f.z(0,-16)+.5;
            double y=home.getY();
            double r=eye.pos.distanceToSqr(x0,y+5,z0);
            if(r>62*62 || !eye.cullFrustum.isVisible(new AABB(x0-9,y+1,z0-9,x0+9,y+9,z0+9)))continue;
            var hook=home.offset(f.x(2,-16),6,f.z(2,-16));
            if(!chunks.hasChunk(hook.getX()>>4,hook.getZ()>>4)
                || !world.getBlockState(hook).is(Blocks.DARK_OAK_LOG))continue;
            var table=home.offset(f.x(5,-15),2,f.z(5,-15));
            boolean goods=r<28*28 && chunks.hasChunk(table.getX()>>4,table.getZ()>>4)
                && world.getBlockState(table).is(Blocks.CRAFTING_TABLE);
            int chosen=BarrowBook.state(page,i/4);
            boolean open=ledger.stamped(i/4);
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x0-eye.pos.x,y-eye.pos.y,z0-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(-toRadians(f.yaw()));
                draw(d,f,t+f.middle()*5,r<22*22?2:r<38*38?1:0,chosen,open,goods,night);
                d.pop();
            });
            stack.popPose();
        }
    }
    private static int swatch(int k){
        return switch(floorMod(k,9)){
            case 0 -> CORAL;case 1 -> SILK;case 2 -> MOSS;case 3 -> BLUEBELL;
            case 4 -> HONEY;case 5 -> PEACOCK;case 6 -> VERMILION;case 7 -> ROSE;default -> SKY;
        };
    }
    static void draw(FairPaint d,ShopWindow f,double t,int k,int chosen,boolean open,boolean goods,boolean night){
        int ink=Handcart.cloth(f.shop()),trim=chosen==2?JADE:chosen==1?HONEY:SILK;
        int pattern=(f.pattern()+f.shop()+f.trim())%7;
        double wind=sin(t*.066+pattern),flap=sin(t*.123);
        d.stallLight(night);
        // The windlass and weathercock are visible from the next lane.
        for(int s:SIDE){
            double x=2*s;
            d.box(x,6.465,-.762,.22,.274,1.552,UMBER);
            rod(d,BRASS,.138,x,5.457,-.421,x,6.38,-1.36);
            d.box(x,6.509,-1.435,.326,.384,.271,BRASS);
            if(k>0){
                d.box(x,7.891,0,.13,1.05,.123,UMBER);
                oval(d,HONEY,x,8.46,0,.318,.388,.312,7);
                d.push(x,8.334,0).yaw(PI*.5+wind*.372);
                d.box(.421,-.18,0,.841,.416,.042,ink);
                d.box(.383,-.334,0,.803,.08,.071,trim);
                d.pop();
            }
        }
        int ward=f.shop()/4;
        for(int s:SIDE){
            int base=pattern+3*(1+s);
            // The line is tied down to the corner rails so it never
            // hangs in the walking strip. Pegs follow the sag.
            double lastX=2*s,lastY=6.55,lastZ=-1.41;
            if(k>0){
                rod(d,UMBER,.114,7.923*s,2.741,0,7.923*s,5.699,-.551);
                rod(d,BRASS,.083,7.923*s,3.622,-.141,7.923*s,4.934,-.928);
                oval(d,BRASS,7.923*s,5.716,-.551,.166,.225,.218,7);
            }
            for(int i=1;i<=6;i++){
                double u=i/6.,x=s*(2+5.923*u),y=6.55-.834*u-.453*sin(PI*u),z=-1.41+.857*u;
                rod(d,CREAM,.047,lastX,lastY,lastZ,x,y,z);
                lastX=x;lastY=y;lastZ=z;
                if(i==6)break;
                double r=sin(t*.072+x*1.066);
                int dye=i==1 || i==5?ink:swatch(base+i*4);
                d.push(x,y,z).tip(.144+.186*r+.048*flap).lean(-.035*s+.023*r);
                if(k>0)for(int a:SIDE)d.box(.221*a,.028,0,.044,.236,.099,BRASS);
                if(s<0 && ward==1){
                    // Guild blazons waiting for a fresh rim.
                    d.box(0,-.513,0,.81,.979,.137,dye);
                    d.push(0,-.961,0).lean(PI/4);
                    d.box(0,0,0,.578,.578,.137,dye);
                    d.box(0,.297,-.096,.411,.411,.124,trim);
                    d.pop();
                    d.box(0,-.095,0,.891,.148,.176,BRASS);
                }else if(s>0 && ward==2){
                    int shape=6+(base+i)%3;
                    d.box(0,-.158,0,.048,.36,.046,UMBER);
                    d.push(0,-.694-(i%2)*.29,0);
                    if(i%2!=0)d.box(0,.505,0,.052,.48,.047,UMBER);
                    turn(d,shape,dye,-.482,.166,-.278,.356,.211,.357,.38,.222);
                    if(night)glow(d);
                    turn(d,shape,LIGHT,-.207,.366,.107,.367);
                    d.stallLight(night);
                    if(k>0)tassel(d,dye,0,-.466,0,.539,r*.155);
                    d.pop();
                }else garment(d,i+dye+ward,ward,dye,trim,r,k);
                d.pop();
            }
        }
        d.push(0,6.431,-.752).tip(-.056);
        d.box(0,0,0,3.364,.624,.281,PITCH);
        d.box(0,-.038,-.171,3.281,.537,.084,ink);
        for(int s:SIDE){
            d.box(1.514*s,0,-.25,.096,.544,.129,BRASS);
            for(int j=0;j<2;j++)d.box(.912*s,j*.207-.118,-.255,1.01,.056,.076,trim);
        }
        d.push(0,.071,-.285).lean(PI*.25);
        d.box(0,0,0,.722,.722,.165,open?HONEY:UMBER);
        d.box(0,0,-.114,.512,.512,.092,trim);
        if(chosen==1 || chosen==2)d.box(0,0,-.179,.31,.31,.087,open?SNOWCAP:ink);
        d.pop();
        d.pop();
        if(goods){
            // Stock on the spare barrel. Leave the work surface free
            // for the moving blade, the roller or the book.
            d.push(4,3.014,1).yaw(-PI*.92).scale(1.162);
            Goods.sample(d,f.shop(),ink,t,2,k>1);
            d.pop();
            for(int s:SIDE){
                d.push(5+s*1.776,5.802,.682).lean(.057*cos(t*.054)).yaw(.2);
                rod(d,UMBER,.054,0,0,0,0,-.51,0);
                if(ward==1 || ward==3){
                    d.box(0,-.768,0,.096,.594,.089,RIM);
                    d.box(0,-.91,0,.427,.082,.085,BRASS);
                    shard(d,ASH,CREAM,0,-.925,0,0,-1.966,0,.132,.061,true);
                }else{
                    turn(d,8,ink,-1.13,.107,-.92,.197,-.626,.191,-.513,.119);
                    rim(d,-.61,.212,.092,.041,HONEY,7);
                    tassel(d,trim,0,-1.119,0,.467,.095*flap);
                }
                d.pop();
            }
        }
    }

    private static final int CREAM=0xffe7aa;
    private static void garment(FairPaint d,int n,int ward,int ink,int trim,double wave,int k){
        int cut=floorMod(n,5);
        double drop=.908+.16*floorMod(n+1,4)+(ward==3?.16:0);
        if(ward==3 && cut%2==0){
            for(int j=0;j<4;j++){
                double w=.787-j*.181;
                d.box(.5*(.797-w),-.16-j*.302,0,w,.313,.061,j==1?trim:ink);
            }
            return;
        }
        double w=cut==0?.524:cut==1?.674:cut==2?.823:.701;
        d.box(0,-.244,0,w,.522,.077,ink);
        if(cut==0 || cut==3)for(int s:SIDE){
            d.push(.33*s,-.166,0).lean(.557*s);
            d.box(0,0,0,.256,.409,.102,ink);
            d.box(0,-.208,0,.263,.061,.116,trim);
            d.pop();
        }
        int parts=cut==1?2:1;
        for(int j=0;j<parts;j++){
            double wid=parts==2?(w-.054)/2:w;
            d.push(parts==2?(j==0?-1:1)*(wid*.5+.033):0,-.485,0).tip(.221*wave+.048*j);
            d.box(0,(.481-drop)*.5,0,wid,drop-.451,.082,ink);
            d.box(0,.574-drop,0,wid+.019,.082,.098,trim);
            if(k>0 && cut==2)for(int s:SIDE)d.box(s*.251,(.48-drop)*.5,0,.068,drop-.471,.091,trim);
            d.pop();
        }
        if(k>0){
            if(cut==0 || cut==3)d.box(0,-.063,0,.224,.133,.101,trim);
            else d.box(0,-.397,0,w+.03,.069,.089,trim);
        }
    }
}
