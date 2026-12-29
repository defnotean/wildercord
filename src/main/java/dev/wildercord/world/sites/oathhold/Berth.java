package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import static net.minecraft.world.level.block.Blocks.*;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** A row is broken up by the canal mouths, wall approaches and the
 * rigging square. The address determines beds, work and frontage. */
public record Berth(int x,int z,int rise,int style,int side,Archetype job) {
    public static final List<Berth> LOTS=List.of(
        new Berth(591,-241,2,1,-1,FISHMONGER_SAILOR),
        new Berth(612,-241,1,0,1,ALCHEMIST_HERBALIST),
        new Berth(591,-274,2,4,-1,BAKER_COOK),
        new Berth(612,-274,2,2,1,JEWELER_BANKER),
        new Berth(793,-241,2,3,1,CARPENTER_MASON),
        new Berth(815,-241,1,1,-1,FISHMONGER_SAILOR),
        new Berth(838,-242,2,2,-1,CLOTHIER_TAILOR),
        new Berth(887,-241,2,4,1,BAKER_COOK),
        new Berth(910,-241,1,5,1,FISHMONGER_SAILOR),
        new Berth(793,-274,1,5,-1,ALCHEMIST_HERBALIST),
        new Berth(815,-274,2,0,1,BLACKSMITH),
        new Berth(838,-274,2,4,-1,CARPENTER_MASON),
        new Berth(862,-274,1,1,-1,SCHOLAR_SCRIBE),
        new Berth(887,-274,2,3,-1,CITY_WATCHMAN),
        new Berth(910,-274,2,2,1,FISHMONGER_SAILOR),
        new Berth(495,241,2,5,1,BAKER_COOK),
        new Berth(518,241,1,4,-1,ALCHEMIST_HERBALIST),
        new Berth(560,241,2,1,-1,CLOTHIER_TAILOR),
        new Berth(582,241,1,0,1,CARPENTER_MASON),
        new Berth(495,274,2,3,-1,CITY_WATCHMAN),
        new Berth(518,274,2,0,-1,FISHMONGER_SAILOR),
        new Berth(541,274,1,5,1,BLACKSMITH),
        new Berth(563,274,2,2,1,CARPENTER_MASON),
        new Berth(590,274,1,4,1,BAKER_COOK),
        new Berth(612,274,2,3,1,SCHOLAR_SCRIBE),
        new Berth(651,275,2,0,1,CARPENTER_MASON),
        new Berth(674,275,1,1,-1,FISHMONGER_SAILOR),
        new Berth(697,275,2,3,1,BLACKSMITH),
        new Berth(720,275,2,5,1,CLOTHIER_TAILOR),
        new Berth(743,275,1,2,1,ALCHEMIST_HERBALIST),
        new Berth(766,275,2,4,-1,BAKER_COOK));

    /** The striped awning, lantern and barrel predate the new benches.
     * Keep the mounts independent of the heavy house plan on a remote
     * client. The blade of the sign spans three block columns. */
    public boolean intact(Level level,BlockPos city){
        var hem=city.offset(X(-3),5,Z(12));
        if(!level.hasChunkAt(hem) || !level.hasChunkAt(hem.east()) || !level.hasChunkAt(hem.west()))return false;
        if(!level.getBlockState(hem).is(WOOL.white()) || !level.getBlockState(hem.below(4)).is(BARREL) ||
                !level.getBlockState(hem.below(3)).is(LANTERN))return false;
        for(int i=-1;i<=1;i++){
            var under=hem.offset(i,-1,0);
            if(!level.isEmptyBlock(under) || !level.isEmptyBlock(under.below()))return false;
        }
        return true;
    }

    public int turn(){return z>0?-1:1;}
    public int X(int u){return x+u*turn();}
    public int Z(int v){return z+v*turn();}
    int high(){return 8*rise;}
    int highSide(int i){return ((i&1)==0?side:-side);}
}
