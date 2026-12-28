package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdQuestRules.JobCategory.*;

/** Three crews camp behind the adventurers' hall. Their own work
 * overlaps with the six trades on the public request boards. */
public enum Outfit {
    WAKE("Reedwake",120,0x0e5270,0x15b9ae,0xffd99c,CARGO_DELIVERY,WORK_SHIFT),
    DANDELION("The Dandelions",136,0xb44615,0xffb423,0xfff7c3,CLEANING,MONSTER_HUNT),
    ROSE("Briar Rose",152,0x731743,0xde3a52,0xffd2bc,HERB_GATHERING,ARENA_BOUT);

    public static final List<Outfit> ALL=List.of(values());
    public final String name;
    public final int x,shade,dye,light;
    public final OathholdQuestRules.JobCategory first,second;
    Outfit(String name,int x,int shade,int dye,int light,OathholdQuestRules.JobCategory first,
           OathholdQuestRules.JobCategory second){
        this.name=name;this.x=x;this.shade=shade;this.dye=dye;this.light=light;
        this.first=first;this.second=second;
    }
    public boolean knows(String trade){return first.id.equals(trade) || second.id.equals(trade);}
    public BlockPos desk(){return new BlockPos(x,1,40);}
    public Outrider member(int n){return n>=0 && n<6?Outrider.get(ordinal()*6+n+1):null;}
}
