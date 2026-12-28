package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OrderDrill;
import net.minecraft.core.BlockPos;
import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Three flanking hills. Permanent masonry is shared across clips.
 * Beds, books, loot and the four soldiers belong to each new city. */
public final class OathholdAcropolisHalls {
    private OathholdAcropolisHalls(){}
    private static final int AY=OathholdOrigin.ACROPOLIS_Y;
    private static final class Gardens {
        static final CivicPlan PLAN=new CivicPlan(OathholdAcropolisHalls::terraces);
        static final CivicPlan LOGES=new CivicPlan(BellCourt::walk);
    }

    public static void build(OathholdCanvas c){
        if(!c.intersects(-184,-214,184,-46))return;
        Gardens.PLAN.place(c,0,AY,0);
        StarGarden.place(c);
        SixKeels.high(c);
        if(c.intersects(-184,-212,-47,-52))orders(c);
        RedRam.place(c);
        if(c.intersects(44,-176,117,-52))arcanum(c);
        if(c.intersects(115,-210,184,-54))cathedral(c);
        MothLoft.PLAN.place(c,0,AY,0);
        Gardens.LOGES.place(c,0,AY,0);
    }

    private static void terraces(Stonework p){
        Portico.paths(p);
        // Marble paths line up with the landings of the three public stairs.
        for(int x:new int[]{-132,80,150})for(int u=-5;u<=5;u++){
            p.along(x+u,0,x<0?-106:-94,-53,Math.abs(u)==5?LOW:
                Math.abs(u)==4?BRASS:u==0?(x<0?OrderKeep.MAROON:x==80?TEAL:BLUE):BOND);
        }
        for(int s:SIDES){
            // Rose walks in front of the barracks and the cathedral.
            for(int x:new int[]{-132,150}){
                int cx=x+s*(x<0?15:16);
                int cz=x<0?-74:-66;
                p.box(cx-7,0,cz-11,cx+7,0,cz+11,GRASS_BLOCK);
                p.frame(cx-8,1,cz-12,cx+8,cz+12,PALE);
                for(int i=-7;i<=7;i++){
                    p.leaf(cx+i,1,cz-11,FLOWERING_AZALEA_LEAVES);
                    p.leaf(cx+i,1,cz+11,AZALEA_LEAVES);
                }
                for(int j=-11;j<=11;j++){
                    if(Math.abs(j)>2)p.leaf(cx+7*s,1,cz+j,AZALEA_LEAVES);
                    if(Math.abs(j)<3){
                        p.across(cx-8,0,cz+j,cx+8,BOND);
                        p.across(cx-8,1,cz+j,cx+8,AIR);
                    }
                }
                for(int k:SIDES){
                    base(p,cx,0,cz+k*7,4,3,2,MID);
                    base(p,cx,0,cz+k*7,3,2,1,GRASS_BLOCK);
                    for(int i=-3;i<=3;i++){
                        p.put(cx+i,1,cz+k*7,POPPY);
                        if(Math.abs(i)<3)p.put(cx+i,1,cz+k*8,RED_TULIP);
                    }
                    p.post(cx,1,cz+k*7,3,QUARTZ_PILLAR);
                    p.put(cx,4,cz+k*7,CHISELED_QUARTZ_BLOCK);
                    p.put(cx,5,cz+k*7,LIT);
                }
                for(int u=-2;u<=2;u++)p.stair(cx+u,1,cz-2,CHERRY_STAIRS,NORTH);
                StoneVigil.statuette(p,cx,0,cz-12,SOUTH);
            }
            flambeau(p,-132+s*6,1,-59);
            flambeau(p,150+s*6,1,-59);
        }
    }

    private static void orders(OathholdCanvas c){
        OrderKeep.PLAN.place(c,-132,AY,-142);
        Lists.place(c);
        for(int x=-160;x<=-120;x+=8){
            c.bed(x,AY+1,-172,DyeColor.GREEN,NORTH);
            c.bed(x,AY+10,-172,DyeColor.GREEN,NORTH);
        }
        c.chest(-160, AY + 1, -120, Direction.EAST, OathholdSites.LOOT_BARRACKS, 201L);
        c.chest(-104, AY + 1, -120, Direction.WEST, OathholdSites.LOOT_ARMORY, 202L);
        c.lecternBook(-132, AY + 1, -124, Direction.SOUTH,
            "Chronicles of the Four Orders", "Oathbound Chronicler",
            List.of(
                "Bastions hold the breach, Blade-Champions turn every steel edge, Halberdiers claim the skies, and Banner-Marshals rally the line.",
                "Let no squire cross these gates without mastering poise, guard, and counter.",
                "One winter all four orders left their posts at the first sound of the bell. The tide had reached the sills of the lower houses.",
                "By daybreak the tilting rails were rafts and the archery straw was in the nursery. The split rails in the loft are the ones we got back."
            ));
        var north=new BlockPos(c.wx(-74),c.wy(AY+1),c.wz(-105));
        var south=new BlockPos(c.wx(-74),c.wy(AY+1),c.wz(-95));
        OrderDrill.place(c.spawnMob(-78,AY+1,-105,AuraWorld.OATHBOUND_BLADE_CHAMPION,-90,true),north);
        OrderDrill.place(c.spawnMob(-70,AY+1,-105,AuraWorld.OATHBOUND_BASTION,90,true),north);
        OrderDrill.place(c.spawnMob(-78,AY+1,-95,AuraWorld.OATHBOUND_HALBERDIER,-90,true),south);
        OrderDrill.place(c.spawnMob(-70,AY+1,-95,AuraWorld.OATHBOUND_BANNER_MARSHAL,90,true),south);
    }

    private static void arcanum(OathholdCanvas c){
        ArcanumCourt.PLAN.place(c,80,AY,-124);
        int cx=80,cz=-124;
        c.chest(cx - 8, AY + 1, cz, Direction.EAST, OathholdSites.LOOT_ARCANUM, 211L);
        c.chest(cx + 8, AY + 1, cz, Direction.WEST, OathholdSites.LOOT_ARCANUM, 212L);
        c.lecternBook(cx, AY + 1, cz + 12, Direction.SOUTH,
            "Astral Cartography of Oathhold", "Arch-Copyist of the Dome",
            List.of(
                "Beneath the copper dome, runic scholars trace leylines across the Overworld while Knights guard the roads below.",
                "Look up at dusk to read the Starlit constellations painted across the weathered vault ribs.",
                "In the winter of the high tide a second sun rose at midnight. The harbor charts show dry water stairs and the tide book says every boat was afloat.",
                "Our copyist climbed the two flights to the upper stacks. From there she could see a golden circle on the water. The real sun came much later."
            ));
        for(int dx:SIDES)c.lecternBook(cx+dx*18,AY+21,cz+9,NORTH,
            dx<0?"Margin of the Tide Book":"In the Copyist’s Hand","Arcanum Night Watch",
            List.of(dx<0?"The water had reached the lantern windows. Every light in the inn could be seen twice. I have drawn both rows.":"The light came from the east, low down. Ask the people who keep the bell why they rang it before morning."));
    }

    private static void cathedral(OathholdCanvas c){
        HighCovenant.PLAN.place(c,150,AY,-140);
        int cx=150;
        c.lecternBook(cx - 5, AY + 2, -178, Direction.SOUTH,
            "Liturgy of the High Covenant", "Arch-Prelate",
            List.of(
                "Beneath vaulted stone and sapphire glass, Oathhold keeps the ancient vows unbroken.",
                "When water took the streets the youngest ringer woke to a light moving against the current. She pulled for dawn six hours early.",
                "They sent her to answer for the lost hours. The hall filled with people who had used them to carry their families up the steps."
            ));
        c.chest(cx + 4, AY + 3, -181, Direction.WEST, OathholdSites.LOOT_TREASURY, 221L);
    }
}
