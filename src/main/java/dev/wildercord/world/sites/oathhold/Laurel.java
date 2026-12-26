package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** A set of five promises, earned in any order. The day belongs to the
 * player, so a second smith in another district cannot pay twice. */
enum Laurel {
    SQUIRE(0,"fallen_knight","The Empty Harness",BAKER_COOK,"a road lunch",
        "An empty suit stood watch on the kitchen steps until the last pot went cold.",
        "The cook has been setting out a second place all winter. Now it is yours."),
    PIKE(1,"oathbound_halberdier","Pike of the Sound",FISHMONGER_SAILOR,"a diver's blessing",
        "A pike can hold a boat against a wall. Watch which foot he plants.",
        "A whole crew of fishers owes its breath to that pike. They will lend you theirs."),
    EDGE(2,"oathbound_blade_champion","Red of the Canopy",BLACKSMITH,"a quarter repair",
        "She gave up a year in the Guard to cut the silk free. Give her an honest bout.",
        "Red left her year's wages at the forge. Put them toward the edge of a worn tool."),
    SHIELD(3,"oathbound_bastion","The Door at Low Tide",PRIEST_CLERIC,"four golden hearts",
        "The abbey lost its doors to the flood. He stood in the gap.",
        "The abbey kept a piece of his shield. Ask a prelate to set it over your heart."),
    STANDARD(4,"oathbound_banner_marshal","The Last Standard",CLOTHIER_TAILOR,"a safe descent",
        "Blue fought the second round on a broken leg. His standard went out on the last boat.",
        "The clothiers still have enough silk for one more sail. Ask them before you climb.");

    final int bit;
    final String target, title, gift, entry, victory;
    final OathholdCitizenRules.Archetype host;

    Laurel(int slot,String target,String title,OathholdCitizenRules.Archetype host,String gift,String entry,String victory){
        bit=1<<slot;
        this.target=target;
        this.title=title;
        this.host=host;
        this.gift=gift;
        this.entry=entry;
        this.victory=victory;
    }
    static Laurel forTarget(String key){
        for(var k:values())if(k.target.equals(key))return k;
        return null;
    }
    static Laurel forHost(OathholdCitizenRules.Archetype role){
        for(var k:values())if(k.host==role)return k;
        return null;
    }
    record Tally(int won,int used,long day){
        static final Tally EMPTY=new Tally(0,0,Long.MIN_VALUE);
        static final Codec<Tally> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.INT.fieldOf("won").forGetter(Tally::won),
            Codec.INT.fieldOf("used").forGetter(Tally::used),
            Codec.LONG.fieldOf("day").forGetter(Tally::day)
        ).apply(i,Tally::new));
        boolean holds(Laurel k){return k!=null && (won&k.bit)!=0;}
        boolean available(Laurel k,long today){
            return holds(k) && (today>day || (used&k.bit)==0);
        }
        Tally earn(Laurel k){return holds(k)?this:new Tally(won|k.bit,used,day);}
        Tally use(Laurel k,long today){
            return available(k,today)?new Tally(won,(today>day?0:used)|k.bit,Math.max(day,today)):this;
        }
    }

    static boolean sand(OathholdQuests.ActiveJob job){
        return job.destX()==job.originX()-612 && job.destZ()==job.originZ()
            && OathholdQuestRules.JobCategory.ARENA_BOUT.id.equals(job.category());
    }

    static boolean inside(OathholdQuests.ActiveJob job,double x,double y,double z,int limit){
        double dx=x-job.destX()-.5,dz=z-job.destZ()-.5;
        return dx*dx+dz*dz<=limit*limit && y>=job.originY()+.8 && y<job.originY()+(limit<=22?2.6:13);
    }
}
