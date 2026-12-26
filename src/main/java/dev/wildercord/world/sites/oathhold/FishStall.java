package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The stall has no inventory. The saved displays are the catch on
 * strings and the samples on the ice, visible from either side. */
final class FishStall {
    private FishStall(){}
    static void place(OathholdCanvas c){
        for(int s:new int[]{1,-1})for(int i=-3;i<=3;i+=2){
            int z=s*32+i;
            sample(c,544,5,z,i*s>0?Items.COD:Items.SALMON,true);
            sample(c,543,4,z,i*s>0?Items.SALMON:Items.COD,false);
        }
    }
    private static void sample(OathholdCanvas c,int x,int y,int z,Item what,boolean hung){
        if(!c.inClip(x,y,z))return;
        var item=EntityTypes.ITEM_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
        if(item==null)return;
        item.snapTo(c.wx(x)+.5,c.wy(y)+(hung?.23:.11),c.wz(z)+.5,0,0);
        item.addTag(hung?"wildercord.catch.line":"wildercord.catch.ice");
        item.getSlot(0).set(new ItemStack(what));
        Quaternionf turn=new Quaternionf().rotationY((float)Math.PI/2);
        if(hung)turn.rotateZ((float)Math.PI*.25f);
        else turn.rotateX((float)-Math.PI/2).rotateZ(-.48f);
        item.setTransformation(new Transformation(new Vector3f(),turn,
            new Vector3f(hung?1.97f:1.44f),new Quaternionf()));
        c.level().addFreshEntity(item);
    }
}
