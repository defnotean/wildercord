package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The abbey doors were used as stretchers. The two open walks on
 * either side became wards, then a laundry and a printing works.
 * u runs along the building, v faces the abbey in each plan. */
final class WinterGarden {
    private WinterGarden(){}
    static final int CZ=-580;
    static final CivicPlan PLAN=new CivicPlan(WinterGarden::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(-95,-620,95,-540) || c.clipMinLx()>-76 && c.clipMaxLx()<76)return;
        for(int s:SIDES)for(int y=1;y<=7;y++)
            c.set(s*94,y,CZ+10*s,PLAN.at(94*s,y,CZ+10*s));
        PLAN.place(c);
        c.lecternBook(87,1,-571,WEST,"A Little Red Stitch","Sen Bellis",List.of(
            "The first thing I did was give everyone a blanket. We had half a dozen mothers in the kitchen and they each took a corner.",
            "The dog pulled a strip off one to bring us to the child. If he ever gives it up, bring me a block of white wool for the gold basket. There's a spare on the gold stone by the wash pool to the north.",
            "I asked her what she remembered. She drew the tide, the bell in the abbey and a blanket, in that order. It was a very good drawing. Cal can print it again on the brass stamps to the west."));
        c.lecternBook(-87,1,-589,EAST,"A Wet Page","Brother Cal",List.of(
            "When they took the little patient to the infirmary, there was still wet ink on the blanket. A page of writing had been pressed against it. All you saw at first was the pattern of the cloth.",
            "Copy those three marks with an empty hand on the stamps at my desk. You can always ask Sen for the order. Even when you miss one, the wash will take the ink right off the type.",
            "I am afraid we have accused a child on the evidence of a clock."));
        c.lecternBook(88,1,-548,WEST,"After the Frost","Orris the Bee Man",List.of(
            "Cold split the pear tree. When we went to lift it there was a family living in the branches and three jars of honey hanging by string.",
            "They gave me a jar and one very sleepy bee on the lid. All this from an armful of pear blossom. Touch the gold stone among the hives for a bottle to take along."));
        c.lecternBook(-89,1,-553,EAST,"The Inkmaker","Rella",List.of(
            "Add one oak gall, crushed. Save the juice for the hungry mouths of three dozen pens. My mother made it look easy.",
            "I found a shopping list in the folds of the tide book. Both names are in the same hand. Nessa has been buying tea for her brother since the snows came."));
        for(int u:new int[]{-16,-14,14,16}){
            c.bed(91,1,CZ+u,u>0?DyeColor.WHITE:DyeColor.LIGHT_BLUE,EAST);
        }
    }
    private static void build(Stonework root){
        for(int s:SIDES){
            boolean east=s==1;
            var p=root.facade(s*85,0,CZ,east?WEST:EAST);
            for(int u=-40;u<=40;u++)for(int v=-10;v<10;v++){
                boolean walk=abs(u)>37 || v==9 || abs(v)<=1 || abs(abs(u)-21)<2;
                Block b=walk?(v==1 || v==-1?PALE:abs(u)%8==0?BOND:CALCITE):GRASS_BLOCK;
                if(walk && u%10==0 && v==0)b=LIT;
                if(u%6==0 && v==9)b=east?SKY:TEAL;
                if(v<=-2 && abs(u)<20)b=PALE;
                p.put(u,0,v,b);
            }
            Stillroom.build(p,east);
            for(int u:new int[]{-19,-12,-5,4,11,18})bed(p,u,3,3,3,east);
            for(int u:new int[]{-18,-4,10})line(p,u,7,east);
            // Keep both ends of each line accessible from the abbey path.
            for(int i:new int[]{-18,-4,10}){
                for(int j=2;j<=7;j++){
                    p.put(i+j,0,8,MOSS_BLOCK);
                    if(j==2 || j==7){
                        p.put(i+j,1,8,BRICKS);
                        p.put(i+j,2,8,j==2?POTTED_AZALEA:POTTED_FLOWERING_AZALEA);
                    }else if(j==4 || j==5)p.put(i+j,1,8,east?CORNFLOWER:ALLIUM);
                    else p.leaf(i+j,1,8,j==3?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                }
            }
            if(east){
                pool(p);
                apiary(p);
                FrostPear.grow(p);
            }else{
                press(p);
                oak(p);
            }
        }
    }

    private static void bed(Stonework p,int x,int z,int w,int deep,boolean blue){
        for(int i=0;i<w;i++)for(int j=0;j<deep;j++){
            int k=floorMod(x*911+i*73+39*j,11),u=x+i,v=z+j;
            p.put(u,0,v,MOSS_BLOCK);
            if(k==5 || k==7){
                p.put(u,1,v,MOSS_BLOCK);
                p.put(u,2,v,k==5?OXEYE_DAISY:blue?BLUE_ORCHID:ALLIUM);
            }else if(k==6 || k==10)p.leaf(u,1,v,FLOWERING_AZALEA_LEAVES);
            else p.put(u,1,v,switch(k){
                case 0,1->AZURE_BLUET;
                case 2->blue?CORNFLOWER:POPPY;
                case 3->ALLIUM;
                case 8->LILY_OF_THE_VALLEY;
                default->FERN;
            });
        }
        for(int side:SIDES){
            int u=x+(side==1?w:-1);
            for(int j=0;j<deep;j++)p.put(u,1,z+j,SMOOTH_QUARTZ_SLAB);
        }
    }

    private static void line(Stonework p,int x,int z,boolean east){
        for(int i:new int[]{0,9}){
            p.post(x+i,1,z,4,SPRUCE_FENCE);
            p.put(x+i,4,z,east?BIRCH_PLANKS:ACACIA_PLANKS);
            p.put(x+i,5,z,LANTERN);
            p.put(x+i,1,z,STRIPPED_SPRUCE_LOG);
        }
    }
    private static void pool(Stonework p){
        p.frame(-36,1,-9,-26,-3,BOND);
        p.box(-35,0,-8,-27,0,-4,WATERGLASS);
        p.box(-35,1,-8,-27,1,-4,WATER);
        for(int i=-35;i<=-27;i+=2){
            p.put(i,0,-5,SEA_LANTERN);
            p.stair(i,1,-2,QUARTZ_STAIRS,NORTH);
        }
        p.across(-34,2,-9,-28,WHITE);
        p.across(-33,3,-9,-29,TEAL);
        p.across(-32,4,-9,-30,WHITE);
        p.post(-31,1,-9,5,WHITE);
        p.put(-31,3,-8,GOLD);
        p.put(-31,2,-8,WATER_CAULDRON.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL,3));
        for(int s:SIDES){
            int i=-31+4*s;
            p.post(i,1,-9,4,QUARTZ_PILLAR);
            p.put(i,5,-9,LANTERN);
            p.leaf(i,2,-8,FLOWERING_AZALEA_LEAVES);
            p.stair(i,1,-2,QUARTZ_STAIRS,NORTH);
        }
        for(int i=0;i<4;i++){
            p.put(-25,1,-7+i,WATER_CAULDRON.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL,3));
        }
        // Wool reserve, above dry flagstones.
        p.box(-28,0,3,-24,0,7,PALE);
        // A visitor coming from the abbey needs a sightline to the
        // gilt stone from the west as well as the white path.
        p.across(-29,1,4,-26,LOOM);
        p.put(-24,1,4,LOOM);
        p.put(-27,2,4,WOOL.white());
        p.put(-28,2,4,WOOL.lightBlue());
        p.put(-26,2,4,LANTERN);
        p.put(-25,0,3,BRASS);
        p.put(-25,1,3,GILDED_BLACKSTONE);
        bed(p,-36,3,5,2,true);
        WashCourt.draw(p);
    }
    private static void apiary(Stonework p){
        bed(p,24,4,5,4,true);
        bed(p,32,3,5,5,true);
        bed(p,24,-9,4,3,false);
        for(int i:new int[]{27,31,35}){
            p.box(i-1,0,-8,i+1,0,-4,BOND);
            p.post(i,1,-6,2,STRIPPED_OAK_LOG);
            p.put(i,2,-6,BEEHIVE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.BeehiveBlock.FACING,SOUTH));
            p.put(i,3,-6,HONEYCOMB_BLOCK);
            p.put(i,4,-6,SMOOTH_QUARTZ_SLAB);
            for(int s:SIDES){
                p.put(i+s,1,-6,MOSS_BLOCK);
                p.put(i+s,2,-6,s<0?CORNFLOWER:OXEYE_DAISY);
                p.stair(i+s,3,-6,SPRUCE_STAIRS,s<0?EAST:WEST);
            }
        }
        p.put(31,0,-3,BRASS);
        p.put(31,1,-3,GILDED_BLACKSTONE);
        p.put(32,0,-3,BOND);
        p.put(30,1,-3,BARREL);
        p.put(30,2,-3,LANTERN);
    }
    private static void press(Stonework p){
        // A rain cover for a pair of screw presses, under a row of
        // small roof lights. The outer aisle looks onto the ink oaks.
        p.box(-36,0,-9,-24,0,-2,BOND);
        for(int u=-36;u<=-24;u+=6){
            for(int v:new int[]{-9,-2}){
                p.post(u,1,v,6,STRIPPED_DARK_OAK_LOG);
                p.put(u,1,v,LOW);
                p.put(u,5,v,BRASS);
            }
            p.along(u,6,-9,-2,SPRUCE_PLANKS);
            p.lamp(u,5,-5,2,false);
        }
        for(int i=-10;i<=-1;i++){
            int h=7+min(10+i,-i-1);
            p.across(-37,h,i,-23,abs(i+6)<2?WATERGLASS:DARK_PRISMARINE);
            p.across(-37,h-1,i,-23,abs(i+6)<2?MINT:TEAL);
            for(int u:new int[]{-37,-30,-23})p.put(u,h,i,GOLD);
        }
        for(int u:new int[]{-33,-27}){
            for(int dx:SIDES){
                p.post(u+dx,1,-6,4,STRIPPED_DARK_OAK_LOG);
                p.put(u+dx,2,-6,COPPER);
                p.put(u+dx,4,-6,GOLD);
                p.put(u+dx,1,-7,BOOKSHELF);
                p.put(u+dx,2,-7,POTTED_FERN);
            }
            p.put(u,1,-6,CARTOGRAPHY_TABLE);
            p.put(u,3,-6,SMOOTH_STONE_SLAB);
            p.post(u,4,-6,6,QUARTZ_PILLAR);
            p.along(u,4,-7,-5,STRIPPED_SPRUCE_LOG);
            p.put(u,2,-7,WATER_CAULDRON);
            p.put(u,1,-7,BARREL);
        }
        bed(p,-36,4,4,4,false);
        bed(p,-29,4,5,3,false);
    }
    private static void oak(Stonework p){
        for(int x:new int[]{27,34}){
            for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
                int d=abs(i)+abs(j);
                if(d>4)continue;
                int u=x+i,z=j-6;
                p.put(u,0,z,d>=4?BOND:MOSS_BLOCK);
                for(int y=5;y<=9;y++)if(d+abs(7-y)<=5)
                    p.leaf(u,y,z,(i+3*j+y)%7==0?FLOWERING_AZALEA_LEAVES:y==5?DARK_OAK_LEAVES:OAK_LEAVES);
                if(d==2 && j<0)p.put(u,1,z,FERN);
            }
            p.post(x,1,-6,8,OAK_LOG);
            for(int s:SIDES){
                p.rib(x,3,-6,x+2*s,6,-6,OAK_LOG);
                p.lamp(x+s,4,-4,1,false);
                p.put(x+s,5,-4,OAK_LOG);
                p.along(x+s,5,-6,-4,OAK_LOG);
            }
            p.across(x-1,1,5,x+1,SPRUCE_PLANKS);
            for(int j=-1;j<=1;j++)p.stair(x+j,1,4,SPRUCE_STAIRS,SOUTH);
            p.put(x+2,1,5,BOOKSHELF);
            p.put(x+2,2,5,LANTERN);
            p.put(x-2,1,5,BARREL);
            p.put(x-2,2,5,POTTED_RED_TULIP);
        }
    }
}
