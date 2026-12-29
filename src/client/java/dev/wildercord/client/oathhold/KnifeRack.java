package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.LastBasket;
import dev.wildercord.world.sites.oathhold.MarketHand;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.LECTERN;

/** The warden's tally, above A Knife Left Over. A settled lot leaves its
 * winning colour on the empty peg. The bread knife has its own notch.
 * All marks are the visitor's, just like the scales downstairs. */
final class KnifeRack {
    private KnifeRack(){}
    private static final int OAK=0x6b3422, WOOD=0x462732, EDGE=0xfff6d4, METAL=0x98b5c5;

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat,LastBasket record,boolean night){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=home.getX()+725.5,y=home.getY()+14,z=home.getZ()-274.5;
        double r=eye.distanceToSqr(x,y+.76,z);
        if(r>28*28 || !camera.cullFrustum.isVisible(new AABB(x-2.5,y,z-.46,x+2.5,y+1.7,z+.46)))return;
        // The same desk exists in the earlier hall. Don't draw over a
        // player's work or leave a rack suspended when its bookcase goes.
        var shelf=home.offset(725,13,-275);
        var level=mc.level;
        if(!level.hasChunkAt(shelf) || !level.getBlockState(shelf).is(BOOKSHELF)
            || !level.getBlockState(shelf.below().south()).is(LECTERN))return;
        for(int i=-2;i<=2;i++)for(int j=1;j<=2;j++){
            var p=shelf.offset(i,j,0);
            if(!level.hasChunkAt(p) || !level.getBlockState(p).isAir())return;
        }
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            draw(d,record,r<11*11);
        });
        stack.popPose();
    }

    private static void draw(FairPaint d,LastBasket record,boolean near){
        d.preserveFaces();
        d.box(0,.077,0,.914,.163,.759,OAK);
        d.box(0,.161,0,1.593,.114,.522,COPPER);
        d.box(0,.821,0,4.606,1.274,.175,WOOD);
        d.box(0,.214,0,4.79,.141,.336,OXIDE);
        d.box(0,1.442,0,4.741,.147,.313,OAK);
        d.box(0,1.542,0,4.532,.074,.239,GOLD);
        for(int i=-1;i<=1;i+=2){
            d.box(i*2.29,.821,0,.112,1.38,.261,COPPER);
            if(near){
                d.box(i*.232,.788,.103,.028,1.115,.039,GOLD);
                d.box(i*2.29,1.427,.128,.145,.156,.085,CANDLE);
            }
        }
        for(int lot=0;lot<MarketHand.STALLS;lot++){
            double offset=(lot<6?lot-6:lot-5)*.336;
            d.push(offset,.292,.123);
            int choice=record.decision(lot);
            if(near)d.box(0,.917,.042,.082,.084,.225,COPPER);
            if(choice==0)blade(d,lot,near);
            else ribbon(d,choice,near);
            d.pop();
        }
        d.push(0,.292,.123);
        d.box(0,.917,.042,.09,.09,.225,GOLD);
        if(record.decision(11)==3)blade(d,12,near);
        d.pop();
    }

    private static void blade(FairPaint d,int lot,boolean near){
        boolean bread=lot==12;
        int kind=lot%3;
        int colour=bread?0xf5a831:HerringLight.grip(lot);
        double width=bread?.075:kind==0?.208:kind==1?.136:.107;
        double tip=bread?.028:kind==0?.144:.066;
        d.box(0,.881,.089,.094,.304,.094,colour);
        d.box(0,.74,.087,.19,.055,.098,bread?GOLD:COPPER);
        d.box(0,(.73+tip)*.5,.071,width,.73-tip,.055,METAL);
        if(!near)return;
        d.box(0,1.029,.087,.125,.045,.108,bread?EDGE:GOLD);
        d.box(0,.902,.146,.044,.044,.014,EDGE);
        d.box(width*.5-.012,.454,.104,.024,.527,.016,EDGE);
        if(bread){
            for(int i=0;i<8;i++)d.box(.046,.085+.071*i,.071,.036,.029,.053,EDGE);
        }else if(kind==0){
            d.box(-.057,.623,.105,.04,.04,.018,STEEL);
            d.box(0,tip,.071,width,.033,.058,EDGE);
        }else{
            d.push(-.017,tip,.071).lean(-.267);
            d.box(0,-.018,0,width*.62,.081,.053,METAL);
            d.pop();
        }
    }

    private static void ribbon(FairPaint d,int choice,boolean near){
        int colour=switch(choice){case 1->0xe83539;case 2->0x337ee6;default->GOLD;};
        d.box(0,.704,.085,.187,.478,.046,colour);
        if(!near)return;
        for(int s=-1;s<=1;s+=2){
            d.box(.059*s,.435,.085,.07,.117,.046,colour);
            d.box(.074*s,.691,.113,.012,.407,.013,EDGE);
        }
        d.push(0,.732,.119).lean(Math.PI/4);
        d.box(0,0,0,.099,.099,.024,choice==3?WOOD:GOLD);
        d.pop();
    }
}
