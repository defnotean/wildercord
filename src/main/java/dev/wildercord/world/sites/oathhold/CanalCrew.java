package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Mooring, occupation and two pages in the log. Kept independent of
 * block registries so the civic census also works in a dry run. */
enum CanalCrew {
    GOLDEN_FINCH(-1,11,7,FISHMONGER_SAILOR,"Golden Finch",
        "We carried a lamp on a fish hook off the bow. Every time the boat turned, it made a second sunrise on the water.",
        "A girl waved from the cathedral. I raised the pole so she could see us. The bell struck dawn. The whole hill woke up."),
    LOOSE_LEAF(1,33,9,SCHOLAR_SCRIBE,"Loose Leaf",
        "The copyist wanted the tide book saved. I opened it to dry and there was a brown line across the page, right through the word midnight.",
        "The ink above it says the water stairs were dry. Below it, written in pencil, someone has counted six boats."),
    STILL_WATER(-1,71,7,ALCHEMIST_HERBALIST,"Still Water",
        "Three tins of mint, nine rolls of linen. My apprentice used every bit of it. She was still wrapping hands when we tied up.",
        "One blister I remember had the twist of a rope in it. The child said she had been all night pulling us up the hill."),
    STONE_LOACH(1,90,8,CARPENTER_MASON,"Stone Loach",
        "With a full load we could not clear the lower arch. A knight took the boards out of the lists and made two rafts in the street.",
        "There is still a length of the old tilting rail in my keel. The keeper at the west barracks has the other half."),
    PEARL_BUTTON(-1,101,7,CLOTHIER_TAILOR,"Pearl Button",
        "There is a little red coat in the inn. I put the buttons on a day before the flood. We found it and its owner in a fruit crate.",
        "The clerk came running after us. His brother was safe on the roof and had sent along a hat to keep the girl warm."),
    RED_KETTLE(1,135,9,BAKER_COOK,"Red Kettle",
        "The river took the loaves. We kept the pot and set it over a fire at the inn. By morning strangers were washing up as if they lived there.",
        "There were six crews, one girl with a blister and me. The guild ledger is in her hand. She kept the books while I stirred.");

    final int side,z,length;
    final Archetype craft;
    final String name;
    final List<String> log;
    CanalCrew(int side,int z,int length,Archetype craft,String name,String first,String last){
        this.side=side;
        this.z=z;
        this.length=length;
        this.craft=craft;
        this.name=name;
        log=List.of(first,last);
    }
}
