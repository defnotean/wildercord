package dev.wildercord.aura.world;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** A place in the community is independent of the player's Aura lineage. */
public enum SectRole {
    NOVICE(.87F), OUTER(.91F), INTERMEDIATE(.96F), INNER(.99F),
    INSTRUCTOR(1.03F), ARCHIVIST(.94F), SWEEPER(.89F), ELDER(1.02F);

    private final String id=name().toLowerCase(Locale.ROOT);
    public final float scale;
    SectRole(float scale){this.scale=scale;}
    public String id(){return id;}
    public boolean sword(){return ordinal()<=INNER.ordinal();}
    public boolean student(){return this==NOVICE || this==OUTER;}
    public Component title(){return Component.translatable("sect.wildercord.rank."+id);}
    private static final SectRole[] RANKS=values();
    public static SectRole get(int index){return index>=0 && index<RANKS.length?RANKS[index]:NOVICE;}
    public static SectRole read(String name){
        for(SectRole role:RANKS)if(role.id.equals(name))return role;
        return NOVICE;
    }

    public static int school(String name){
        for(int i=0;i<MastersRules.SCHOOLS;i++)if(MastersRules.schoolId(i).equals(name))return i;
        return MastersRules.EMBER;
    }

    public enum Period {
        DRILL, READING, SUPPER, VIGIL;

        public static Period at(long clock){
            int tick=Math.floorMod(clock,24000);
            if(tick<5500 || tick>=8500 && tick<11700)return DRILL;
            if(tick<8500)return READING;
            return tick<13900?SUPPER:VIGIL;
        }
    }
}
