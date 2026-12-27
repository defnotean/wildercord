package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The crest is a seven-row embroidery repeated on the uniform, over
 * the gate, on the banners and in the paving of the court. */
public record SectSilk(DyeColor color,Block flagstone,Block lacquer,Block tile,Block light,
                Block thread,Block tree,String crest) {
    public static SectSilk of(String house){
        return switch(house){
            case "ember" -> new SectSilk(DyeColor.RED,SMOOTH_STONE,STRIPPED_MANGROVE_LOG,DEEPSLATE_TILES,
                OCHRE_FROGLIGHT,GOLD_BLOCK,CHERRY_LEAVES,"08 49 6b 3e 1c 2a 49");
            case "gale" -> new SectSilk(DyeColor.CYAN,SMOOTH_QUARTZ,STRIPPED_WARPED_STEM,PRISMARINE_BRICKS,
                SEA_LANTERN,QUARTZ_BRICKS,FLOWERING_AZALEA_LEAVES,"07 0e 1b 36 2c 58 20");
            case "stone" -> new SectSilk(DyeColor.GREEN,ANDESITE,STRIPPED_SPRUCE_LOG,POLISHED_TUFF,
                OCHRE_FROGLIGHT,CUT_COPPER.waxed().exposed(),SPRUCE_LEAVES,"08 1c 3e 77 55 5d 7f");
            case "rime" -> new SectSilk(DyeColor.LIGHT_BLUE,SMOOTH_QUARTZ,STRIPPED_PALE_OAK_LOG,PRISMARINE_BRICKS,
                PEARLESCENT_FROGLIGHT,IRON_BLOCK,PALE_OAK_LEAVES,"08 2a 1c 7f 1c 2a 08");
            case "thunder" -> new SectSilk(DyeColor.BLUE,POLISHED_ANDESITE,STRIPPED_DARK_OAK_LOG,BLACKSTONE,
                OCHRE_FROGLIGHT,GOLD_BLOCK,CHERRY_LEAVES,"04 0c 18 3e 0c 18 10");
            case "verdant" -> new SectSilk(DyeColor.GREEN,SMOOTH_STONE,STRIPPED_CHERRY_LOG,DARK_PRISMARINE,
                VERDANT_FROGLIGHT,GOLD_BLOCK,AZALEA_LEAVES,"41 49 2a 1c 3e 08 36");
            case "hollow" -> new SectSilk(DyeColor.PURPLE,POLISHED_ANDESITE,POLISHED_BASALT,DEEPSLATE_TILES,
                PEARLESCENT_FROGLIGHT,AMETHYST_BLOCK,PALE_OAK_LEAVES,"1c 22 49 55 49 22 1c");
            case "starlit" -> new SectSilk(DyeColor.BLUE,SMOOTH_STONE,STRIPPED_CRIMSON_STEM,POLISHED_BLACKSTONE_BRICKS,
                SEA_LANTERN,GOLD_BLOCK,FLOWERING_AZALEA_LEAVES,"08 08 1c 77 1c 08 08");
            case "hourglass" -> new SectSilk(DyeColor.MAGENTA,SMOOTH_SANDSTONE,STRIPPED_SPRUCE_LOG,DARK_PRISMARINE,
                OCHRE_FROGLIGHT,GOLD_BLOCK,ACACIA_LEAVES,"7f 22 14 08 14 2a 7f");
            case "crimson" -> new SectSilk(DyeColor.RED,SMOOTH_STONE,CRIMSON_HYPHAE,POLISHED_BLACKSTONE,
                SHROOMLIGHT,CUT_COPPER.waxed().exposed(),CHERRY_LEAVES,"1e 30 61 65 63 36 1c");
            case "tide" -> new SectSilk(DyeColor.CYAN,PRISMARINE_BRICKS,STRIPPED_WARPED_STEM,DARK_PRISMARINE,
                SEA_LANTERN,IRON_BLOCK,MANGROVE_LEAVES,"0e 13 26 47 49 36 00");
            case "iron" -> new SectSilk(DyeColor.GRAY,POLISHED_ANDESITE,POLISHED_BASALT,DEEPSLATE_TILES,
                SHROOMLIGHT,CUT_COPPER.waxed().exposed(),PALE_OAK_LEAVES,"1c 08 7f 3e 1c 1c 3e");
            case "dune" -> new SectSilk(DyeColor.ORANGE,SMOOTH_SANDSTONE,STRIPPED_ACACIA_LOG,RED_NETHER_BRICKS,
                OCHRE_FROGLIGHT,GOLD_BLOCK,ACACIA_LEAVES,"08 2a 41 1c 3e 63 3e");
            case "echo" -> new SectSilk(DyeColor.PURPLE,SMOOTH_STONE,STRIPPED_DARK_OAK_LOG,BLACKSTONE,
                PEARLESCENT_FROGLIGHT,IRON_BLOCK,CHERRY_LEAVES,"08 1c 22 2a 22 7f 08");
            case "dawn" -> new SectSilk(DyeColor.YELLOW,SMOOTH_SANDSTONE,STRIPPED_MANGROVE_LOG,RED_NETHER_BRICKS,
                OCHRE_FROGLIGHT,GOLD_BLOCK,CHERRY_LEAVES,"08 2a 08 1c 22 7f 3e");
            case "venom" -> new SectSilk(DyeColor.LIME,SMOOTH_STONE,STRIPPED_MANGROVE_LOG,DARK_PRISMARINE,
                VERDANT_FROGLIGHT,CUT_COPPER.waxed().oxidized(),MANGROVE_LEAVES,"3e 41 66 1c 08 08 14");
            default -> throw new IllegalArgumentException(house);
        };
    }

    Block silk(){return WOOL.pick(color);}
    public Block paint(){return CONCRETE.pick(color);}
    Block rug(){return CARPET.pick(color);}
    Block glass(){return STAINED_GLASS.pick(color);}

    public boolean stitch(int x,int y){
        int line=Integer.parseInt(crest,3*y,3*y+2,16);
        return (line & (1<<(6-x)))!=0;
    }

    void hanging(Stonework p,int x,int y,int z,int height){
        p.across(x-5,y,z,x+5,WOOD);
        for(int u=-4;u<=4;u++){
            int a=x+u,drop=height-Math.abs(u)/2;
            p.post(a,y-drop,z,y-1,Math.abs(u)==4?thread:silk());
            p.put(a,y-drop,z,thread);
            if(u%2==0){
                p.post(a,y-drop-2,z,y-drop-1,IRON_CHAIN);
                p.put(a,y-drop-3,z,thread);
            }
            if(Math.abs(u)<=3)for(int v=0;v<7;v++)
                if(stitch(u+3,v))p.put(a,y-v-2,z,v==3 && u==0?light:thread);
        }
    }
}
