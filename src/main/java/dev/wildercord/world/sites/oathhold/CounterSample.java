package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.content.WildercordItems;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A sample on a sloping desk. Its owner sells a real copy, the display
 * has no extractable inventory. */
final class CounterSample {
    private CounterSample(){}
    static Item item(Frontage.Shop shop){
        return switch(shop){
            case SILK -> Items.LEATHER_CHESTPLATE;
            case PASTRY -> Items.PUMPKIN_PIE;
            case SILVER -> Items.CLOCK;
            case DYE -> Items.DYE.magenta();
            case STEEL -> Items.IRON_SWORD;
            case SHIELDS -> Items.IRON_CHESTPLATE;
            case BOWS -> Items.BOW;
            case LEATHER -> Items.SADDLE;
            case QUILL -> Items.WRITABLE_BOOK;
            case BALM -> Items.HONEY_BOTTLE;
            case INCENSE -> Items.EXPERIENCE_BOTTLE;
            case GLASS -> WildercordItems.MANA_CRYSTAL;
            case CATCH -> Items.COOKED_COD;
            case CHARTS -> Items.COMPASS;
            case SAILS -> Items.LEAD;
            case BREAD -> Items.BREAD;
        };
    }

    static void set(OathholdCanvas c,Frontage.Lot h){
        int x=h.x(5,16),z=h.z(5,16);
        if(!c.inClip(x,3,z))return;
        var piece=EntityTypes.ITEM_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
        if(piece==null)return;
        piece.snapTo(c.wx(x)+.5,c.wy(3)+.54,c.wz(z)+.5,0,0);
        piece.addTag("wildercord.sample");
        piece.getSlot(0).set(new ItemStack(item(h.shop())));
        var turn=new Quaternionf().rotationY((float)Math.toRadians(-h.yaw())).rotateX(-.61f);
        piece.setTransformation(new Transformation(new Vector3f(),turn,new Vector3f(1.09f),new Quaternionf()));
        c.level().addFreshEntity(piece);
    }
}
