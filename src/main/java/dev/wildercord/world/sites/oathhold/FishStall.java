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
    static void river(OathholdCanvas c,WillowBank q){
        float angle=(float)Math.toRadians(-q.side().yaw());
        int center=-q.hand()*11;
        for(int k:new int[]{-3,-1,1,3}){
            int u=center+k;
            sample(c,q.x(u,13),2,q.z(u,13),k<0?Items.SALMON:Items.COD,false,angle);
        }
    }

    static void herring(OathholdCanvas c,int x,int z,int side){
        sample(c,x,5,z,x%4<2?Items.SALMON:Items.COD,true,side>0?0:(float)Math.PI);
    }

    private static void sample(OathholdCanvas c,int x,int y,int z,Item what,boolean hung){
        sample(c,x,y,z,what,hung,(float)Math.PI/2);
    }

    private static void sample(OathholdCanvas c,int x,int y,int z,Item what,boolean hung,float angle){
        if(!c.inClip(x,y,z))return;
        var item=EntityTypes.ITEM_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
        if(item==null)return;
        item.snapTo(c.wx(x)+.5,c.wy(y)+(hung?.12:.34),c.wz(z)+.5,0,0);
        item.addTag(hung?"wildercord.catch.line":"wildercord.catch.ice");
        item.getSlot(0).set(new ItemStack(what));
        Quaternionf turn=new Quaternionf().rotationY(angle);
        if(hung)turn.rotateZ((float)Math.PI*-.25f);
        else turn.rotateX(-.79f).rotateZ(.64f);
        item.setTransformation(new Transformation(new Vector3f(),turn,
            new Vector3f(hung?1.58f:1.32f),new Quaternionf()));
        c.level().addFreshEntity(item);
    }
}
