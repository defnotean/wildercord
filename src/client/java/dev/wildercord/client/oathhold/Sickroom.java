package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.WardFolk;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Lay the needlework on the same axis as the occupied bed, before
 * applying height variation to the sleeper. At the foot of the bed
 * the patch faces a visitor standing in the aisle. */
public final class Sickroom {
    private static final RenderStateDataKey<WardFolk> REST=RenderStateDataKey.create(()->"wildercord:turn_down");
    private static final int CREAM=0xffecc6,GOLD=0xf9b543;
    private static final int[] BOTH={-1,1};
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private Sickroom(){}
    public static void pillow(LivingEntityRenderState state,WardFolk f){
        if(f!=null && f.resident())state.setData(REST,f);
    }
    public static void submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        var owner=v.getData(REST);
        if(owner==null)return;
        var story=owner.story();
        boolean fold=owner.seat()%2==1;
        var art=StitchPattern.of(story.gift(),fold);
        double age=v.ageInTicks+71*owner.id();
        int colour=story.gift().rgb;
        int light=v.lightCoords;
        double scale=v.scale;
        boolean close=v.distanceToCameraSq<18*18;
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.lit(light);
            d.scale(scale/16);
            draw(d,age,colour,fold,art,close);
        });
    }
    static void draw(FairPaint d,double age,int colour,boolean fold,StitchPattern art,boolean close){
        double breath=sin(age*.064)*.155;
        int dark=tone(colour,141),hem=brighten(colour,72);
        int base=fold?0x1e3258:0x33305a;
        d.box(0,.82,-1.84,14,3.43,9.1,0xc9b89e);
        d.box(0,2.51,-1.95,13.61,.95,8.36,CREAM);
        d.box(0,2.94,-1.98,11.96,.58,7.85,CREAM);
        for(int s:BOTH)d.box(6.081*s,3.002,-2,.389,.19,7.85,hem);
        // Blanket sides wrap below the bed edge. At the shoulder
        // the top rises with the hand tucked underneath it.
        for(int s:BOTH){
            d.box(8.08*s,.49,13.12,.41,5.12,22.46,dark);
            d.box(8.12*s,-1.68,13.12,.41,.88,22.46,colour);
            d.box(8.13*s,-1.23,13.12,.44,.163,22.48,GOLD);
            d.box(7.36*s,2.116,13.04,1.897,2.94,22.63,hem);
            d.box(6.185*s,3.186,13.19,1.733,2.22,22.46,colour);
            d.box(5.22*s,4.15,11.58,1.681,2.01,14.454,hem);
        }
        d.box(0,1.53,13.61,13.79,5.08,21.42,colour);
        d.box(0,3.18,12.44,11.16,4.49,15.725,base);
        d.box(0,.622,24.251,16.22,4.82,.46,dark);
        d.box(0,-1.312,24.316,16.235,.423,.47,GOLD);
        d.box(0,3.26,22.465,13.271,1.806,3.344,hem);
        d.box(0,4.691,22.58,12.96,.27,.61,GOLD);
        d.box(0,4.651,21.82,12.954,.206,.76,hem);
        for(int s:BOTH){
            d.box(5.05*s,5.52,13.118,.38,.221,14.133,GOLD);
            if(close)for(int i=0;i<7;i++)d.box(4.594*s,5.53,7.09+i*2.03,.211,.185,.876,CREAM);
        }
        // Top fold, contrasting piping and a different stitched picture per patient.
        d.push(0,breath,0);
        d.box(0,3.921,5.86,13.718,3.36,3.458,colour);
        d.box(0,3.84,3.91,13.891,1.718,1.924,CREAM);
        d.box(0,4.765,4.793,13.892,1.363,.793,CREAM);
        d.box(0,5.491,5.56,13.618,.786,.73,hem);
        d.box(0,5.541,6.51,13.624,.764,.43,GOLD);
        d.pop();
        if(close){
            d.push(0,0,13.43);
            CampCanvas.embroider(d,art,.854,5.641);
            d.pop();
            for(int x=-7;x<=7;x+=2){
                d.box(x,-1.756,24.43,.477,1.916,.401,CREAM);
                d.box(x,-2.539,24.542,.752,.613,.457,hem);
            }
        }
    }
}
