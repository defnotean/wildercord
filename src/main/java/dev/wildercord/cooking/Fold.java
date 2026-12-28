package dev.wildercord.cooking;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** The seal on a parcel is legible without looking. Three wedges on
 * the counter, numbered from the customer's left, make the three seams. */
public enum Fold {
    SAIL("Red Sail","red_sail_dumpling",4,3,"0121","cod",75),
    CROWN("Eight Arm","eight_arm_dumpling",12,11,"10201","beetroot",90),
    PAWS("Other Boot","other_boot_dumpling",9,10,"02021","sweet berries",45);

    public static final List<Fold> ALL=List.of(values());
    public final String title,key,material;
    public final int teacher,guest,seconds;
    private final String order;
    Fold(String title,String key,int teacher,int guest,String order,String material,int seconds){
        this.title=title;this.key=key;this.teacher=teacher;this.guest=guest;
        this.order=order;this.material=material;this.seconds=seconds;
    }
    public int bit(){return 1<<ordinal();}
    public int length(){return order.length();}
    public int pinch(int i){return order.charAt(i)-'0';}
    public String direction(int i){
        return switch(pinch(i)){
            case 0->"left";
            case 1->"middle";
            default->"right";
        };
    }
    public Item filling(){
        return switch(this){
            case SAIL->Items.COD;
            case CROWN->Items.BEETROOT;
            case PAWS->Items.SWEET_BERRIES;
        };
    }
}
