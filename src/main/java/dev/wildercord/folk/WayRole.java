package dev.wildercord.folk;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Professional roles already present in the eight mail circuits.
 * The names of private visitors and their experience never live here. */
enum WayRole {
    COOK             (-1030,11060,Items.CARROT,        "campfire smoker camp_pot cauldron"),
    STABLEMASTER     (-1670,12110,Items.WHEAT,         "hay_block water_cauldron oak_fence spruce_fence"),
    EMISSARY          (1880,15350,Items.PAPER,          "lectern cartography_table bounty_board bookshelf"),
    CARAVANEER         (940,13850,Items.STRING,         "hay_block barrel campfire"),
    REEDKEEPER        (-430,11920,Items.SUGAR_CANE,     "sugar_cane barrel smoker campfire"),
    CAIRNKEEPER        (340,13920,Items.WOOL.white(),     "lantern campfire stonecutter"),
    KILNKEEPER        (-230,12720,Items.OAK_LOG,        "campfire smoker furnace blast_furnace"),
    BELOWKEEPER       (3240,16520,Items.COPPER_INGOT,   "bell note_block amethyst_block barrel"),
    TEA_MASTER        (-470,12430,Items.SUGAR,          "campfire cauldron water_cauldron smoker"),
    MAIDEN            (-710,11560,Items.DYE.red(),        "bell soul_lantern lantern cherry_leaves"),
    SWORDSMITH        (1150,12960,Items.IRON_NUGGET,    "anvil grindstone smithing_table blast_furnace"),
    LANTERN_MAKER     (2910,17350,Items.PAPER,          "lantern loom smithing_table crafting_table"),
    HOSTESS            (160,13980,Items.WOOL.white(),     "water water_cauldron barrel"),
    KOI_FISHER       (-1530,11440,Items.STRING,         "water barrel smoker"),
    PEARL_JEWELER     (1690,14870,Items.GOLD_NUGGET,    "sea_lantern prismarine_bricks barrel"),
    ABYSSAL_CARTOGRAPHER(510,12630,Items.PAPER,         "cartography_table lectern sea_lantern"),
    KELP_ALCHEMIST    (2620,16130,Items.KELP,           "brewing_stand kelp cauldron prismarine");

    enum Duty { SETUP, CRAFT, CALL, BREAK, VISIT, CLOSE, REST, COVER }
    static final WayRole[] ALL=values();
    final String id;
    final int begins,ends;
    final Item supply;
    private final String[] work;
    WayRole(int open,int close,Item item,String stations){
        id=name().toLowerCase(Locale.ROOT);
        begins=open;
        ends=close;
        supply=item;
        work=stations.split(" ");
    }

    static @Nullable WayRole of(LivingEntity m){
        if(m.isBaby() || RoadHand.look(m)!=null)return null;
        var local=LocalFolk.look(m);
        if(local!=LocalFolk.NONE)return ALL[local.ordinal()-1];
        var shore=HarborPerson.look(m);
        return shore==null?null:ALL[TEA_MASTER.ordinal()+shore.ordinal()];
    }

    static @Nullable WayRole named(String id){
        for(var who:ALL)if(who.id.equals(id))return who;
        return null;
    }

    int workplace(Identifier name){
        String block=name.getPath();
        for(int i=0;i<work.length;i++)if(work[i].equals(block))return i;
        return -1;
    }

    boolean inn(){return this==COOK || this==EMISSARY || this==STABLEMASTER;}
    boolean coast(){return this==PEARL_JEWELER || this==ABYSSAL_CARTOGRAPHER || this==KELP_ALCHEMIST;}
    boolean spring(){return ordinal()>=TEA_MASTER.ordinal() && !coast();}

    private static final String[] BLOSSOM=("Hana Haru Yuki Sora Kaoru Ren Aoi Mao Nao Kohaku "
        +"Yuu Chihiro Hikari Fuyu Rin Natsu").split(" ");
    private static final String[] TIDE=("Kelp Mica Rue Gale Sable Minnow Oar Copper Storm Shoal Cove "
        +"Clove Thimble Lake Slate Laurel").split(" ");
    String call(UUID id){
        long seed=Temperament.seed(id);
        if(spring())return BLOSSOM[(int)seed&15];
        if(coast())return TIDE[(int)seed&15];
        return RoadHand.COURIER.name(id);
    }

    /** Head to work at a different minute every day. Passing midnight
     * never splits the stablemaster's early shift into two duties. */
    Duty duty(UUID id,long clock,int discipline,int warmth,boolean rain){
        long seed=Temperament.seed(id);
        long day=Math.floorDiv(clock-begins+680L,24000);
        long swing=Temperament.mix(seed+day);
        int drift=Math.floorMod(seed,577)-288+Math.floorMod(swing,237)-118;
        int t=Math.floorMod(clock-begins-drift,24000);
        int span=ends-begins;
        boolean leisure=Math.floorMod(day+seed,7)==0;
        if(t>=span)return Duty.REST;
        if(t<700+(int)(seed&383))return Duty.SETUP;
        if(span-t<800+(int)(swing&383))return Duty.CLOSE;
        int lunch=4070+Math.floorMod(seed>>>5,2280)+(int)(swing&255);
        if(t>=lunch && t<lunch+(leisure?1750:850))return Duty.BREAK;
        int errands=1700+Math.floorMod(swing>>>11,1220);
        int chat=7370+Math.floorMod(seed>>>3,1780);
        if(t>=chat && t<chat+540+warmth*8 || leisure && t>lunch+1800)return rain?Duty.COVER:Duty.VISIT;
        if(t>=errands && t<errands+1230-discipline*4)return rain?Duty.COVER:Duty.CALL;
        return Duty.CRAFT;
    }
}
