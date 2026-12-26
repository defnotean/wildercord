package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import net.minecraft.world.item.DyeColor;
import java.util.List;

/** High Sovereign Abbey. The old altar, cloister and north courier
 * posts keep their addresses. Z is measured from the abbey crossing. */
final class SovereignAbbey {
    static final int CENTRE=-604;
    static final CivicPlan PLAN=new CivicPlan(SovereignAbbey::build);
    private SovereignAbbey(){}

    static void place(OathholdCanvas c){
        if(!c.intersects(-79,-676,79,-530))return;
        PLAN.place(c,0,0,CENTRE);
        c.chest(0,1,-658,SOUTH,OathholdSites.LOOT_ARCANUM,801L);
        c.lecternBook(-5,1,-658,SOUTH,"Abbey Codex of Oathhold","Abbess of the Cloister",List.of(
            "Silent stone cloisters, cherry blossoms, and endless vigilance preserve the Sovereign City.\n\nI wrote that in summer. The ink ran as far as my elbow in the first flood.",
            "Break the rule of silence if it will wake even one sleeper. Let the bells speak for anyone too small to be heard.",
            "The two doors of the abbey now lie on the east wall of the infirmary. We used them as stretchers. I will leave the arch open."));
        c.lecternBook(55,1,-596,SOUTH,"The Seventh Bed","Infirmarian Sen",List.of(
            "The girl with the rope burn asked for a bed for her brother. I gave her two. She slept crosswise with her hand on the other blanket.",
            "He came in at the hour when the bell should have rung. His sleeves were full of water and he had a brass key between his teeth. She kicked me awake to show me."));
        c.lecternBook(-55,1,-596,SOUTH,"A Page Out of Order","Brother Cal",List.of(
            "A girl rang the dawn bell six hours early. The morning's record of the tide is in my hand. I saw the false sun too.",
            "A lamp that bright should have cast a shadow across my desk. It didn't. I went up the west steps after midnight to look at the water. Go and see what the keeper wrote."));
        c.lecternBook(-28,37,-623,SOUTH,"The West Chime","Bell Keeper",List.of(
            "Eight strikes in the mist for a ship on her way in. On the ninth I stopped. Someone was knocking on the east door below me.",
            "I could see a row of lamps where the river bends and, higher up, a single light like a second moon. The market clock still had hours to run."));
        c.lecternBook(28,37,-623,SOUTH,"The East Chime","Third Ringer",List.of(
            "I thought she had come to borrow the rope. The stairs were slick with river mud. I stood aside. Who else had seen the wharf from the water?",
            "The first note cracked the ice in every bowl on the sill. I rang the other bell myself. They forgot to put that in the charge."));
        c.lecternBook(-14,1,-542,SOUTH,"The Garth","Head Gardener",List.of(
            "Walk the four beds. Each has a plant with a use. Moss for a wound, blue petals for dye, poppies to remember and wheat for tomorrow.",
            "Three boat bells under each walk. Each time one came ashore we answered it from the tower. Ask the ringer why the last one sounded twice."));
        for(int s:SIDES){
            Direction d=s>0?EAST:WEST;
            for(int row=0;row<2;row++)for(int z=6;z<=42;z+=6){
                int x=49+row*12;
                c.bed(s*x,11,CENTRE+z,s>0?DyeColor.CYAN:DyeColor.BLUE,row==1?d:d.getOpposite());
                if(s==1)c.bed(x,1,CENTRE+z+1,DyeColor.WHITE,row==1?d:d.getOpposite());
            }
        }
    }

    private static void build(Stonework p){
        // Pilgrims pass the altar on either side and can take the
        // long way round, along the wall, when a service is being held.
        for(int z=-70;z<=70;z++)for(int x=-75;x<=75;x++){
            int u=Math.abs(x);
            boolean border=u==68 || u==73 || Math.abs(z)==65;
            Block b=border?LOW:(x+z)%7==0?MID:ASHLAR;
            if(u<6 && z>=-17)b=u==5?TEAL:u==4?WHITE:PALE;
            if(u==4 && z%6==0)b=LIT;
            if(Math.abs(z+64)<2 && u<66)b=PALE;
            if(z>58 && z<63 && u<66)b=BOND;
            if(u>=69 && u<=72)b=PALE;
            p.put(x,0,z,b);
        }
        AbbeyChoir.build(p);
        AbbeyBells.raise(p);
        AbbeyGarden.garth(p);
        AbbeyHouse.wings(p);
    }
}
