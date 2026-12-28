package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Garrison.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A street sign, a house colour and a short incident that the four
 * neighbours remember together. Keep the two visitor aisles and both
 * ends of every bed clear. The chapel book is placed after the shell. */
record WardHouse(Ward ward,DyeColor cloth,DyeColor binding,Block wood,Block flower,
                 String glass,String title,List<String> pages){
    private static final List<WardHouse> HOUSES=List.of(
        new WardHouse(Ward.ROOT,DyeColor.LIME,DyeColor.GREEN,OAK_PLANKS,POTTED_FERN,
            " 1   1 / 11 11 /0112110/ 12221 /  121  /   0   ","A cup with a bite",List.of(
                "The children dug a well in the flowerbed and came up with a tooth. Nima was the only one who looked frightened.",
                "Bo put the tooth in his sister's spare boot. Sol has taken to wearing the pair to bed, so we're out of hiding places.",
                "Jory suggested a pear tree. Fenna took a stitch of green silk through the root, so we'll know which one it is.")),
        new WardHouse(Ward.SNOW,DyeColor.LIGHT_BLUE,DyeColor.BLUE,BIRCH_PLANKS,POTTED_AZURE_BLUET,
            "   1   / 1 0 1 /  101  /1002001/  101  / 1 1 1 ","The first whistle",List.of(
                "Bess can sound a note that turns every cat on the wall. We wrote it down. Nobody here can make head or tail of the result.",
                "Vico fixed the bell. Tami oiled the latch. Nell folded the paper into a boat and set it off in the meltwater.",
                "If you see a small boat sailing against the current, give a little whistle for the captain.")),
        new WardHouse(Ward.TIN,DyeColor.LIGHT_GRAY,DyeColor.ORANGE,SPRUCE_PLANKS,POTTED_ORANGE_TULIP,
            " 1  1  /  11   /0000011/1200011/ 1111  /0000000","Tin for a song",List.of(
                "Oren and Piri argued for most of the morning about how far the echo of a falling spoon could carry on the stair.",
                "Amel brought in a second spoon. In the interests of science we dropped the pair into a tin cup.",
                "Ida sent up a note from the orchard. It said, one thousand steps.")),
        new WardHouse(Ward.SALT,DyeColor.CYAN,DyeColor.WHITE,WARPED_PLANKS,POTTED_WHITE_TULIP,
            "  1    / 111   / 1221  /  11   /01  100/1000011","Six at the table",List.of(
                "Tor laid a place by the window. He told Sela we'd have company. Dane thought he meant the woman with the white gloves.",
                "Enid knew better. She asked me for two small spoons and a clean cloth before we put the bread out.",
                "One of the kittens has six toes. I won't say which. You'll have to come and count for yourself.")),
        new WardHouse(Ward.HILL,DyeColor.BLUE,DyeColor.CYAN,DARK_OAK_PLANKS,POTTED_BLUE_ORCHID,
            "  11   / 1221  /12 1 11/1 00121/1101221/0111000","Flood marks",List.of(
                "Mira asked us how high the flood came. Each of us put a thumb on the wall. None of the thumbs quite lined up.",
                "Hana's mark was the lowest until Niko admitted he'd been wearing his boots on a chair.",
                "Mara had to be lifted up onto the dresser. A week after the flood her mark is the only one we can't wash off.")),
        new WardHouse(Ward.PEAR,DyeColor.YELLOW,DyeColor.LIME,BAMBOO_PLANKS,POTTED_CACTUS,
            "   001 /   01  /  11   / 1221  /122221 / 1111  ","Four neat slices",List.of(
                "Esra sent us a peach and a letter saying it was ripe. Cal put it on the sill to see whether it was going to do anything about that.",
                "Ketti waited for the right moment to cut it. Four even slices, the fifth a little thinner.",
                "Meli slid the thin one under my door on a folded note. We had all forgotten it was my birthday, including me.")),
        new WardHouse(Ward.SHOE,DyeColor.RED,DyeColor.BROWN,MANGROVE_PLANKS,POTTED_RED_TULIP,
            " 11    / 10    / 112   / 11111 /1222221/0000000","The long fitting",List.of(
                "Old Shoe takes its name from the signboard outside. Or so Pax told me while making new heels for the three of us.",
                "Ada measures flour in the right shoe. Gil keeps a letter folded into the left. Ola says it was only ever one shoe.",
                "We asked Pax again. This time he pointed at a cloud. It did look a bit like a shoe.")),
        new WardHouse(Ward.SPARK,DyeColor.ORANGE,DyeColor.RED,CRIMSON_PLANKS,POTTED_POPPY,
            "    1  /   12  / 12211 /  120  /  21   /  1    ","One good spark",List.of(
                "Sia held a feather to the lamp and asked Nils how long it would take to catch. Nils went for a jug.",
                "Oona was still laughing when Rafi flung open the window. There's a little black mark on the latch to remember us by.",
                "I've tied back the curtains. If you hear the drum, bring a bucket first and ask questions later.")),
        new WardHouse(Ward.GROW,DyeColor.PURPLE,DyeColor.MAGENTA,CHERRY_PLANKS,POTTED_ALLIUM,
            " 1  1  / 1221  /112211 /  11  0/0 1 01 / 1111  ","The wrong garden",List.of(
                "Kian planted a stone. Lu brought water, Moss made a fence and Rin sat on the step to see what would grow.",
                "By morning someone had painted a little gold star on it. By evening there were six more.",
                "I know exactly who has the paint. I shall tell you on the day we have enough stars to see home.")),
        new WardHouse(Ward.RAIN,DyeColor.LIGHT_BLUE,DyeColor.PURPLE,WARPED_PLANKS,POTTED_CORNFLOWER,
            " 1  1  / 2  2  /1 10  1/0011100/0112110/ 00000 ","The rain drum",List.of(
                "Lin Penn wrote home for a new pail. Eda knotted it to the downpipe. When the rain came Mei stood under it to sing.",
                "The note was almost right. Calen put one little dent in the bottom with a hammer and there it was.",
                "When you pass our window in the rain you can hear two voices. Mei is the higher one.")),
        new WardHouse(Ward.SUN,DyeColor.PINK,DyeColor.YELLOW,ACACIA_PLANKS,POTTED_OXEYE_DAISY,
            "   0   /  010  /0012100/  010  / 1 0 1 /1000001","Hold the light",List.of(
                "Neve caught the first light in a drinking glass. Wen held the paper and Arla traced a circle round the spot it made on the wall.",
                "Tao stitched the circle into the quilt. At noon he picked it all out again. He wasn't happy with the colour.",
                "We will have another go tomorrow. You may sleep here if you promise to wake us before the sun."))
    );
    static WardHouse at(WallCourt q){
        for(var h:HOUSES)if(q.equals(h.ward.house))return h;
        throw new IllegalArgumentException(q.toString());
    }
    static final int READER=2,DOOR=15;
    void prepare(OathholdCanvas c){
        var q=ward.house;
        for(int j=0;j<4;j++){
            int u=Ward.bed(j);
            c.bed(q.x(u,9),1,q.z(u,9),j%2==0?cloth:binding,q.side().face);
        }
        c.lecternBook(q.x(READER,DOOR),1,q.z(READER,DOOR),q.side().face.getOpposite(),
            title,ward.title+" Ward",pages);
    }
    void dress(Stonework p){
        var main=WOOL.pick(cloth);
        var edge=WOOL.pick(binding);
        var tint=STAINED_GLASS.pick(cloth);
        var border=STAINED_GLASS.pick(binding);
        int i=ward.ordinal();
        // The lantern above the basin is visible between both sets
        // of curtains. Morning sun also comes through the side panes.
        p.box(-10,1,6,10,7,6,BOND);
        for(int s:SIDES){
            int bay=s*6;
            p.box(bay-2,3,6,bay+2,6,6,tint);
            for(int u=-2;u<=2;u++){
                p.put(bay+u,3,6,border);
                p.put(bay+u,6,6,border);
                p.put(bay+u,4+Math.floorMod(i+u,2),6,Math.abs(u)==2?PEARL:Math.abs(u)==1?tint:LIT);
            }
            // Needle and rail above a cloth pelmet.
            p.across(bay-3,6,7,bay+3,wood);
            for(int u=-3;u<=3;u++){
                p.put(bay+u,5,7,((u+i)&1)==0?main:edge);
                if(Math.abs(u)==3){
                    p.post(bay+u,2,7,4,main);
                    p.put(bay+u,3,7,GOLD);
                }else if(u==0)p.put(bay,4,7,edge);
            }
            p.across(bay-3,1,7,bay+3,wood);
            // Each pair has its own shelf. The support at u=6
            // divides the two beds without closing in their feet.
            p.put(bay,1,8,wood);
            p.put(bay,2,8,flower);
            p.put(bay+3*s,1,8,wood);
            p.put(bay-3*s,1,8,wood);
            p.along(s*10,1,7,14,wood);
            p.post(s*10,2,7,6,BOOKSHELF);
            p.post(s*10,2,14,6,wood);
            p.along(s*10,5,8,13,SPRUCE_SLAB);
            p.put(s*10,2,9,flower);
            p.put(s*10,2,13,i%2==0?LANTERN:SOUL_LANTERN);
            p.box(s*11,3,9,s*11,6,12,border);
            p.box(s*11,4,10,s*11,5,11,tint);
            for(int v=8;v<=14;v++){
                p.put(s*9,0,v,wood);
                p.put(s*3,0,v,v%3==0?BRASS:wood);
            }
            p.across(bay-2,0,14,bay+2,wood);
            p.across(bay-2,0,10,bay+2,wood);
            p.put(bay,0,12,edge);
            p.put(bay,2,15,flower);
            p.across(bay-2,4,15,bay+2,wood);
            p.across(bay-2,5,15,bay+2,border);
            p.post(s*9,6,15,7,wood);
            p.post(s*3,5,15,7,wood);
            p.put(s*3,4,15,BRASS);
            for(int u=4;u<=8;u++)p.put(s*u,6,16,u%2==0?main:edge);
            p.put(s*10,5,16,edge);
            p.lamp(s*9,6,14,2,(i&1)==0);
        }
        p.across(-2,6,7,2,wood);
        p.post(-2,2,7,5,BOOKSHELF);
        p.post(2,2,7,5,BOOKSHELF);
        p.box(-1,3,7,1,5,7,CUT_SANDSTONE);
        p.put(0,4,7,LIT);
        p.put(-1,2,7,flower);
        p.across(-2,0,15,2,wood);
        for(int z=9;z<=14;z++){
            int a=Math.abs(z-12);
            p.put(0,0,z,a==0?LIT:a==1?edge:main);
            for(int s:SIDES){
                p.put(s,0,z,a==1?main:a==0?edge:wood);
                p.put(2*s,0,z,a==0?main:wood);
            }
        }
        // A different sign on the street at each house, with a
        // cream border so it can be read between tram stops at dusk.
        p.across(-11,7,17,11,edge);
        for(int x=-10;x<=10;x+=2)p.put(x,6,17,main);
        for(int s:SIDES){
            p.post(s*4,8,17,12,TIMBER);
            p.put(s*4,10,17,BRASS);
            p.put(s*3,8,17,LIT);
        }
        p.box(-3,8,17,3,13,17,SMOOTH_SANDSTONE);
        p.panel(-3,13,17,new Block[]{edge,main,LIT},glass.split("/"));
        p.across(-3,14,17,3,wood);
        // Hang the lantern rail from both ends of the doorway frame.
        // Its centre stays low enough to see the glass from the street.
        for(int s:SIDES)p.along(2*s,6,14,16,wood);
        p.across(-2,6,14,2,wood);
        p.lamp(0,5,14,1,false);
        // Keep the view across the beds clear at standing height.
        for(int u:new int[]{-9,-3,3,9}){
            p.along(u,6,8,12,wood);
            p.put(u,5,11,main);
            p.put(u,4,11,(i%3==1?SOUL_LANTERN:LANTERN).defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        }
    }
}
