package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.HotRolls;
import dev.wildercord.world.sites.oathhold.RamHand;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.HotRolls.*;
import static java.lang.Math.*;

/** A rolling pin rides between Liss's hands. The ring around each
 * bun is private, but every person on the terrace can see her work. */
final class RamBread {
    private RamBread(){}
    private static final int FLAX=0xffefbf, GOLD=0xffb228, APPLE=0xcf263f,
        CRUST=0xd97423, RYE=0x782f18, CELADON=0x10827d, IRON=0x202838;
    private static final int[] SIDE={-1,1}, CREST={APPLE,0x3a76ed,CELADON,0xaf46da};
    static int colour(RamHand f){
        return f.order()>=0?CREST[f.order()]:switch(f.id()){
            case 2,4->CELADON;case 6->0x3657ab;case 8->0x9858ac;default->APPLE;
        };
    }

    static boolean dress(FairPaint d,RamHand f,Vector3f high,Vector3f low,Vector3f mid,
            double time,int side,int detail,double work,double lift){
        int dye=colour(f);
        boolean apron=f.id()<=4,trainee=f.id()==5 || f.id()==7;
        boolean fine=detail>0;
        d.push(0,14.15+lift,0);
        d.box(0,0,0,8.91,1.88,5.27,tone(dye,151));
        d.box(0,.35,0,9.32,.61,5.36,dye);
        d.box(0,.1,-2.743,1.56,1.42,.411,GOLD);
        if(apron || trainee || f.order()>=0){
            int base=apron?FLAX:dye;
            d.box(0,-2.921,-2.611,7.96,5.183,.398,base);
            d.box(0,3.172,-2.39,5.664,5.048,.61,base);
            for(int i:SIDE){
                rod(d,apron?dye:FLAX,.714,2.18*i,5.064,-2.338,3.019*i,7.734,-1.416);
                d.box(i*3.475,-2.96,-2.832,.506,5.134,.194,apron?dye:GOLD);
            }
            d.box(0,-4.34,-2.91,7.84,.698,.23,apron?dye:GOLD);
            d.push(0,3.667,-2.967).lean(.785);
            d.box(0,0,0,2.394,2.394,.266,apron?dye:GOLD);
            d.pop();
        }
        d.pop();
        if(f.id()<=2){
            // Roll along the local Z axis while both palms follow the handles.
            rod(d,RYE,.79,low.x,low.y,low.z,high.x,high.y,high.z);
            d.push(mid.x,mid.y,mid.z).lean(PI*.5).yaw(-1.73*sin(time*.162)*work);
            turn(d,9,CRUST,-2.87,.21,-2.6,1.237,2.6,1.237,2.87,.21);
            for(int k:SIDE)rim(d,k*2.116,1.279,.426,.08,GOLD,9);
            d.box(0,0,1.208,.283,3.467,.202,FLAX);
            d.pop();
        }else if(f.id()==3 || f.id()==4 || f.id()>8 && f.id()%2==0){
            d.push(mid.x,mid.y-.933,mid.z);
            d.box(0,.183,0,9.2,.744,6.142,RYE);
            for(int k:SIDE){
                d.box(k*4.627,.49,0,.376,1.649,6.282,GOLD);
                d.box(0,.59,k*3,9.247,1.013,.271,dye);
                for(int i:SIDE){
                    if(f.id()<5)oval(d,f.id()==3?APPLE:FLAX,k*1.914,1.6,1.479*i,1.251,1.181,1.147,6);
                    else SupperWare.loaf(d,k*2.153,.589,1.442*i,6.996,.143*i,fine);
                }
            }
            d.pop();
        }else if(trainee || f.id()==9){
            d.push(high.x,high.y,high.z-.939).tip(PI*.5-.384*work).lean(.17*work);
            turn(d,10,dye,-.843,4.208,.317,5.318,1.238,2.741);
            turn(d,9,GOLD,1.038,1.691,2.122,.371);
            rim(d,.119,5.17,.728,.23,GOLD,10);
            d.pop();
            if(f.id()==5)SupperWare.loaf(d,low.x,low.y+.37,low.z,7.19,.41,fine);
        }else if(f.id()==6){
            float x=high.x-low.x,y=high.y-low.y,z=high.z-low.z;
            rod(d,RYE,.91,high.x+x*.927,high.y+y*.927,high.z+z*.927,
                low.x-x*.63,low.y-y*.63,low.z-z*.63);
            d.push(high.x+x*.903,high.y+y*.903,high.z+z*.903).lean(atan2(y,x));
            d.box(0,0,0,7.24,3.29,.788,CELADON);
            d.box(0,0,-.381,7.24,.589,.138,GOLD);
            d.pop();
        }else if(f.id()==13 || f.id()==15){
            d.push(high.x,high.y,high.z).lean(side*(.04+.125*work));
            d.box(0,1.11,0,.745,26.487,.728,RYE);
            d.box(0,14.29,0,1.49,1.194,1.371,GOLD);
            for(int k=0;k<5;k++){
                d.box((1.186+1.44*k)*side,10.11,.726*sin(.139*time-.51*k),
                    1.578,6.315-.476*k,.399,dye);
            }
            d.pop();
        }else if(f.id()==11){
            d.push(high.x,high.y,high.z).tip(-.336-.63*work);
            d.box(0,2,0,1.066,7.886,1.134,RYE);
            d.box(0,6,0,2.786,3.61,6.824,IRON);
            d.box(0,6,0,3.142,3.855,2.006,GOLD);
            d.pop();
        }else return false;
        return true;
    }

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier texture,
                       double t,boolean night){
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        var root=home.offset(-74,16,-57);
        if(eye.distanceToSqr(root.getX(),root.getY()+4,root.getZ())>129*129)return;
        int tray=HotRolls.tray(mc.player);
        // Existing cities keep the old open terrace. Each piece of
        // tableware needs its own marker in the chunk under its feet.
        for(int i=-2;i<5;i++){
            int part=i;
            BlockPos at=i==4?root.offset(0,20,0):i>=0?home.offset(-102,16,RamHand.bay(i)):
                root.offset(i==-2?-20:20,0,0);
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5;
            boolean oven=i<0,clock=i==4;
            double dist=eye.distanceToSqr(x,y+2,z);
            if(!clock && dist>66*66 || !cam.cullFrustum.isVisible(new AABB(x-6,y-6,z-6,x+6,y+7,z+6)))continue;
            BlockPos marker=clock?at.offset(0,0,-5):oven?at.offset(-3,1,3):at.offset(-4,3,0);
            var level=mc.level;
            if(!level.getChunkSource().hasChunk(marker.getX()>>4,marker.getZ()>>4) ||
                !level.getBlockState(marker).is(clock?Blocks.GOLD_BLOCK:oven?Blocks.LAPIS_BLOCK:Blocks.OCHRE_FROGLIGHT))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(texture),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                boolean fine=dist<24*24;
                if(clock)dial(d,t,tray);
                else if(oven)oven(d,t,tray,fine);
                else counter(d,part,t,tray,fine);
            });
            stack.popPose();
        }
    }

    private static void dial(FairPaint d,double t,int n){
        // At the back of the ram an empty peg is a tray still owed.
        for(int i=0;i<16;i++){
            double angle=i*PI/8,x=round(4*sin(angle)),y=round(4*cos(angle));
            boolean full=served(n,i/4);
            d.push(x,y+.5,-4.566).tip(-PI/2);
            turn(d,8,full?CREST[i/4]:IRON,0,.458,.087,.458,.088,.342);
            if(full)SupperWare.loaf(d,0,.091,0,1.45,t*.008+angle,false);
            d.pop();
        }
        d.push(0,.5,-5.566).lean(t*.019);
        d.box(0,.829,0,.194,2.649,.139,APPLE);
        d.box(0,2.077,-.041,.317,.429,.246,GOLD);
        d.box(0,0,0,.378,.412,.333,FLAX);
        d.pop();
    }
    private static void oven(FairPaint d,double t,int n,boolean fine){
        for(int i=0;i<4;i++){
            double x=-3+i*2;
            boolean picked=stage(n)==i,lit=picked && ready(i,(long)t);
            double bounce=.5+.5*cos(2*PI*(t+i*31-16)/72);
            double top=2.028+(picked?.174*bounce:0);
            d.push(x,top,3);
            turn(d,8,RYE,0,.399,.047,.461,.091,.463);
            rim(d,.084,.476,.063,.027,lit?GOLD:picked?0x34dee8:CRUST,8);
            if(i==0)oval(d,FLAX,0,.202,0,.32,.141,.295,7);
            else if(i==3 || stage(n)>i){
                for(int k:SIDE)for(int j:SIDE)SupperWare.loaf(d,k*.211,.085,j*.164,.791,.198*k,fine);
            }else{
                double lift=picked?.16*bounce:.077;
                oval(d,0xf3ae63,0,.149+lift,0,.362,.091+lift,.284,8);
                d.box(0,.213+2*lift,0,.379,.048,.089,FLAX);
            }
            if(picked){
                // Closing the ring is the cue. Readable without colour.
                double h=lit?.533:.88+.324*(1-bounce);
                rim(d,h,lit?.471:.614,.07,.021,lit?GOLD:0x47dedf,12);
                for(int j:SIDE){
                    double y=lit?h+.295:h+.677;
                    rod(d,FLAX,.066,j*.198,y,0,0,y-.194,0);
                    if(fine)for(int k=0;k<4;k++){
                        double a=(t*.018+k*.24)%1;
                        d.box(j*(.328+.063*sin(t*.21+2*k)),.16+a*.54,.197*cos(k+t*.128),
                            .052,.047,.044,lit?GOLD:FLAX);
                    }
                }
            }
            d.pop();
        }
        // A rolling flour sack and cooling rack keep the oven corners
        // occupied without hiding the four touch surfaces.
        for(int s:SIDE){
            tassel(d,APPLE,s*3.57,3.993,4.386,.371+.087*sin(t*.136),.127*sin(t*.08+s));
            d.push(s*2,2.026,3);
            if(s==1){
                turn(d,7,0x8c4f2c,0,.245,.351,.309,.493,.183);
                rim(d,.413,.257,.092,.031,FLAX,8);
                oval(d,FLAX,0,.479,0,.221,.11,.197,7);
            }else{
                d.box(0,.079,0,.658,.139,.594,RYE);
                SupperWare.loaf(d,0,.159,0,1.014,.127,fine);
            }
            d.pop();
        }
    }

    private static void counter(FairPaint d,int i,double t,int n,boolean fine){
        int colour=CREST[i];
        boolean done=served(n,i);
        d.push(.372,1,0).yaw(PI/2);
        d.box(0,.391,.187,.976,.644,.14,colour);
        d.box(0,.125,.265,.927,.064,.055,GOLD);
        for(int j:SIDE)tassel(d,colour,.391*j,.169,.271,.138,.075*sin(t*.122+i));
        d.pop();
        d.push(0,2.011,0);
        turn(d,9,RYE,0,.298,.083,.448,.169,.463);
        rim(d,.156,.471,.049,.021,GOLD,8);
        if(done){
            for(int k:SIDE)for(int j:SIDE)
                SupperWare.loaf(d,.151*k,.153,.211*j,.781,PI/2+j*.08,fine);
        }else if(stage(n)==4){
            double h=.726+.137*sin(t*.172+i);
            for(int s:SIDE)rod(d,GOLD,.104,0,h,s*.311,0,h-.319,0);
        }
        d.pop();
    }
}
