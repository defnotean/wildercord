package dev.wildercord.cooking;

import dev.wildercord.aura.world.MastersRules;
import java.util.List;
import java.util.Locale;

/** The menu is laid out in four quarters. Save the school number,
 * never the index into a printed menu or a position on the street. */
public enum SchoolDish {
    EMBER(0,"Bellows Skewers"), IRON(11,"Foundry Waffle"),
    THUNDER(4,"Thunder Twist"), CRIMSON(9,"Ribbon Apple"),
    STARLIT(7,"Midnight Star Bun"), HOURGLASS(8,"The Honey Hour"),
    ECHO(13,"Lavender Echo"), VENOM(15,"Garden Viper Tea"),
    DAWN(14,"First Light Tart"), VERDANT(5,"Jade Leaf Parcel"),
    DUNE(12,"Pistachio Dunes"), GALE(1,"Wind in a Teacup"),
    TIDE(10,"Kingfisher Cake"), RIME(3,"Raspberry Snow"),
    HOLLOW(6,"Night Sesame Bun"), STONE(2,"Plum Peak");

    public static final List<SchoolDish> ALL=List.of(values());
    public final int school;
    public final String title;
    SchoolDish(int school,String title){this.school=school;this.title=title;}
    public int bit(){return 1<<school;}
    public String id(){return "street_meal_"+name().toLowerCase(Locale.ROOT);}
    public String hall(){
        var word=MastersRules.schoolId(school);
        return Character.toUpperCase(word.charAt(0))+word.substring(1);
    }
    public String quarter(){
        return switch(ordinal()/4){
            case 0 -> "the Ironworks";
            case 1 -> "the Scholars' Quarter";
            case 2 -> "the Merchants' Quarter";
            default -> "the Maritime Quarter";
        };
    }
    public static SchoolDish of(int school){
        for(var dish:ALL)if(dish.school==school)return dish;
        throw new IllegalArgumentException("school "+school);
    }
}
