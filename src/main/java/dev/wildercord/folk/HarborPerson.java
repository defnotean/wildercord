package dev.wildercord.folk;

import dev.wildercord.ocean.BrineMerchant;
import dev.wildercord.ocean.OceanRules.MerchantProfession;
import dev.wildercord.wildlife.SakuraVillager;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;

/** Clothing follows saved identity. Use neither the changing network id
 * nor the server's spawn order to choose a face. */
public enum HarborPerson {
    TEA_MASTER(.962F,5.14F),
    MAIDEN(.96F,4.75F),
    SWORDSMITH(.991F,3.87F),
    LANTERN_MAKER(.985F,4.19F),
    HOSTESS(.951F,4.14F),
    KOI_FISHER(.983F,5.91F),
    PEARL_JEWELER(.985F,5.68F),
    ABYSSAL_CARTOGRAPHER(.976F,6.11F),
    KELP_ALCHEMIST(.963F,5.27F);

    public final String id;
    public final float height;
    public final float seconds;
    private final String[] variations;
    HarborPerson(float height,float seconds){
        this.id=name().toLowerCase(Locale.ROOT);
        this.height=height;
        this.seconds=seconds;
        this.variations=new String[]{id,id+"_1",id+"_2"};
    }

    public String rig(UUID key){
        return variations[Math.floorMod(key.hashCode(),variations.length)];
    }

    public static HarborPerson blossom(int role){
        return switch(role){
            case SakuraVillager.SHRINE_MAIDEN -> MAIDEN;
            case SakuraVillager.SWORDSMITH -> SWORDSMITH;
            case SakuraVillager.LANTERN_MAKER -> LANTERN_MAKER;
            case SakuraVillager.ONSEN_KEEPER -> HOSTESS;
            case SakuraVillager.FISHERMAN -> KOI_FISHER;
            default -> TEA_MASTER;
        };
    }

    public static HarborPerson ocean(MerchantProfession job){
        return switch(job){
            case PEARL_JEWELER -> PEARL_JEWELER;
            case ABYSSAL_CARTOGRAPHER -> ABYSSAL_CARTOGRAPHER;
            case KELP_ALCHEMIST -> KELP_ALCHEMIST;
        };
    }

    public static HarborPerson look(LivingEntity resident){
        if(resident instanceof SakuraVillager artist)return blossom(artist.role());
        if(resident instanceof BrineMerchant trader)return ocean(trader.getMerchantProfession());
        return null;
    }
}
