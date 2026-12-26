package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Two trades flanking the Exchange. The brass of the eastern mint
 * appears in the thread on the west, where lamp keepers take in silk. */
final class SixHours {
    private SixHours(){}
    private static final Block BEAM=STRIPPED_DARK_OAK_LOG,BAR=STRIPPED_SPRUCE_LOG,
        PINK=DYED_TERRACOTTA.pink(),MAROON=DYED_TERRACOTTA.red(),MULBERRY=DYED_TERRACOTTA.purple();
    static final CivicPlan PLAN=new CivicPlan(SixHours::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(-96,535,96,621) || c.clipMinLx()>-74 && c.clipMaxLx()<74)return;
        PLAN.place(c);
        c.lecternBook(86,1,577,WEST,"A Left-Handed Book","The mint",List.of(
            "Left for the people who owe us money. Right for the people who are owed money. From the street every entry looks correct. Come round to the clerk's side.",
            "The girl in red worked six hours. Her name is on the brass mould on the wrong side. Bring her claim to the gilded stone and walk around it to make the transfer.",
            "The lamp clerk once took this book off me and wrote left and right all the way down the insides of the covers. We were fourteen at the time."));
        c.lecternBook(86,1,589,WEST,"Marks in the Margin","Len, night shift",List.of(
            "A square for a boat with a mast, a curl for a rowing boat and a point for a little one that will fit down an alley. I had four left to tick off.",
            "Then the girl rang the bell. I could see white handkerchiefs come out of fifty windows. A fellow next to me buried his face in his hands.",
            "It was the man who'd printed the list of the dead."));
        c.lecternBook(-86,1,577,EAST,"A Green Name","Lou",List.of(
            "Len calls it a good coat. There are places on the lining where you can see straight out. It landed on the verandah here rolled up in a length of apricot silk.",
            "I found a scrap of my old green dress behind the collar. When I read the name, I sat down on the nearest step. It's a strange thing to recognise work you did before you could write."));
        c.lecternBook(-86,1,590,EAST,"His Half","The lamplighter",List.of(
            "My wife carries my half of the story. You can ask her. I've signed the bottom if you'd like to read it to the square. I'd best stay with the lights.",
            "When I came home, she brought me a dry shirt and turned her chair to face the door. She watched me come in twice."));
    }

    private static void build(Stonework root){
        for(int s:SIDES){
            boolean coin=s==1;
            var p=root.facade(85*s,0,578,coin?WEST:EAST);
            for(int z=-10;z<=10;z++)for(int u=-42;u<=42;u++){
                int k=abs(u);
                boolean outside=z>4 || k>19;
                Block b=outside?(z==6 || z==9 || k==22?MID:PALE):coin?BOND:SPRUCE_PLANKS;
                if(z==7 && k%5==0)b=k%10==0?LIT:coin?BRASS:PINK;
                if(k<=18 && z==2)b=coin?COPPER_ROSE:CHERRY_PLANKS;
                if(k<=18 && z==3)b=k%6==0?LIT:coin?BRASS:MAROON;
                p.put(u,0,z,b);
            }
            pavement(p,coin);
            if(coin)mint(p);
            else silk(p);
        }
    }

    private static void pavement(Stonework p,boolean coin){
        // Low hedge, painted seats and lights frame the open walk.
        // Keep a crossing opposite each of the three trades.
        int[] bays={-37,-24,-14,-9,9,14,24,37};
        for(int k:bays){
            p.across(k-2,0,6,k+2,GRASS_BLOCK);
            int side=Integer.signum(k);
            p.leaf(k-2*side,1,6,AZALEA_LEAVES);
            p.leaf(k+2*side,1,6,FLOWERING_AZALEA_LEAVES);
            p.put(k-side,1,6,coin?WHITE_TULIP:PINK_TULIP);
            p.put(k+side,1,6,coin?CORNFLOWER:ALLIUM);
            p.post(k,1,6,4,DARK_OAK_FENCE);
            p.put(k,1,6,coin?ASHLAR:BRICKS);
            p.put(k,4,6,BRASS);
            p.put(k,5,6,LANTERN);
            p.put(k,0,11,BRASS);
            for(int i=-2;i<=2;i++){
                if(abs(i)<2)p.stair(k+i,1,11,coin?SPRUCE_STAIRS:CHERRY_STAIRS,SOUTH);
                else{
                    p.put(k+i,1,11,BAR);
                    p.put(k+i,2,11,i<0?POTTED_FERN:POTTED_ALLIUM);
                }
            }
        }
    }

    private static void mint(Stonework p){
        // A temple in brick, built to stand over the double screw.
        p.box(-18,1,-9,18,13,-9,LOW);
        p.box(-18,13,-9,18,13,3,BEAM);
        for(int s:SIDES){
            p.box(s*18,1,-9,s*18,13,3,BRICKS);
            p.box(s*18,1,-4,s*18,5,0,AIR);
            p.along(s*18,6,-4,0,BRASS);
        }
        for(int i=-18;i<=18;i+=6){
            for(int z:new int[]{-9,3}){
                p.post(i,1,z,13,PALE);
                p.put(i,1,z,MID);
                p.put(i,2,z,CHISELED_QUARTZ_BLOCK);
                p.post(i,3,z,10,QUARTZ_PILLAR);
                p.put(i,10,z,BRASS);
                p.put(i,11,z,CHISELED_QUARTZ_BLOCK);
                p.post(i,12,z,13,BRICKS);
                for(int s:SIDES){
                    p.corbel(i+s,10,z,QUARTZ_STAIRS,s>0?WEST:EAST);
                    p.corbel(i+s,11,z,BRICK_STAIRS,s>0?WEST:EAST);
                }
            }
            p.along(i,12,-9,4,BEAM);
            p.put(i,12,4,GOLD);
            p.put(i,11,4,BRASS);
            if(i==18)continue;
            lancet(p,i+3,3,-9,2,6,2,HONEY,FIREGLASS);
            p.across(i+1,12,3,i+5,BRICKS);
            p.across(i+1,11,3,i+5,COPPER_ROSE);
            p.across(i+1,10,3,i+5,BAR);
            p.lamp(i+3,9,3,3,false);
            p.along(i+3,12,-9,4,DARK_OAK_PLANKS);
            p.lamp(i+3,11,-5,3,false);
            if(abs(i+3)>5){
                p.post(i+3,1,3,2,PALE);
                p.put(i+3,1,3,COPPER);
                p.put(i+3,3,3,POTTED_AZALEA);
            }
        }
        // Narrow glazed roof lights above both runs of desks.
        for(int z=-10;z<=4;z++){
            int rise=7-abs(z+3),high=14+rise;
            for(int i=-19;i<=19;i++){
                boolean edge=i%6==0 || abs(i)==19;
                p.put(i,high-1,z,edge?BRASS:BEAM);
                p.put(i,high,z,edge?COPPER_ROSE:TEAL);
                if(!edge && rise>3){
                    p.put(i,13,z,PEARL);
                    p.put(i,high-1,z,HONEY);
                    p.put(i,high,z,FIREGLASS);
                }
            }
            for(int s:SIDES)p.post(s*18,14,z,high-1,rise>2?FIREGLASS:BRICKS);
        }
        p.across(-19,22,-3,19,MINT);
        for(int s:SIDES){
            for(int i=0;i<=6;i++){
                p.post(i*s,13,3,21-i,BRICKS);
                p.post(i*s,13,4,21-i,MAROON);
                p.along(i*s,22-i,0,5,TEAL);
                p.put(i*s,22-i,6,GOLD);
            }
            for(int i:new int[]{12,18}){
                p.post(s*i,14,-3,23,BRICKS);
                p.put(i*s,21,-3,PALE);
                p.put(i*s,23,-3,BRASS);
                p.put(i*s,24,-3,LANTERN);
            }
            for(int i:new int[]{11,15}){
                int u=i*s;
                p.box(u-1,1,-6,u+1,1,-4,BOOKSHELF);
                p.put(u,2,-5,GRINDSTONE);
                p.put(u-s,2,-4,ANVIL);
                p.put(u+s,2,-4,LANTERN);
                p.put(u,1,-1,CARTOGRAPHY_TABLE);
                p.put(u,1,0,SPRUCE_SLAB);
            }
        }
        // The six hour coin, visible from the counting house balcony.
        for(int r=1;r<4;r++)ring(p,0,16,5,r,r==3?BRASS:r==1?GOLD:LIT);
        for(int j=0;j<6;j++)ray(p,0,16,6,j*PI/3,1,2,GOLD);
        p.put(0,16,6,LIT);
        p.post(0,23,3,26,BRASS);
        p.put(0,26,3,GOLD);
        p.put(0,27,3,END_ROD);
        press(p);
        bars(p);
        smelt(p);
    }

    private static void press(Stonework p){
        for(int s:SIDES){
            int u=s*4;
            p.post(u,1,-2,10,BEAM);
            p.post(u,1,-2,2,COPPER_ROSE);
            p.put(u,8,-2,BRASS);
            p.put(u,10,-2,GOLD);
            p.put(u,1,-3,SMITHING_TABLE);
            p.put(u,2,-3,LANTERN);
            if(s<0)p.put(u,1,-1,PALE);
            p.put(6*s,1,-6,CHISELED_BOOKSHELF);
            p.put(6*s,2,-6,CARTOGRAPHY_TABLE);
            p.put(6*s,3,-6,POTTED_ALLIUM);
            for(int i=1;i<=3;i++){
                p.put(i*s,1,-2,i==3?COPPER:BEAM);
                p.put(i*s,0,-2,LOW);
                p.put(i*s,0,-4,i==2?BRASS:WHITE);
            }
        }
        p.put(0,0,-2,BRASS);
        p.put(0,1,-2,GILDED_BLACKSTONE);
        // A walking mob cannot climb onto the metal trays.
        p.across(-3,2,-2,3,DARK_OAK_SLAB);
        p.across(-3,9,-2,3,BRASS);
        p.across(-3,10,-2,3,BAR);
        p.box(-1,10,-3,1,10,-1,NIGHT);
        p.post(0,8,-2,11,COPPER_ROSE);
        p.put(0,8,-2,GOLD);
        p.put(0,11,-2,GRINDSTONE);
        p.put(0,13,-2,SEA_LANTERN);
        p.put(8,1,-1,BARREL);
        p.put(9,1,-1,BARREL);
        p.put(8,2,-1,LANTERN);
    }

    private static void bars(Stonework p){
        // Bullion leaves the north court in small locked wagons.
        for(int s:SIDES){
            int u=s*5-31;
            p.box(u-3,1,-8,u+3,1,-5,ASHLAR);
            for(int i=-2;i<=2;i++){
                p.post(u+i,2,-7,3,RAW_GOLD_BLOCK);
                p.put(u+i,2,-6,i%2==0?RAW_GOLD_BLOCK:BRASS);
            }
            p.box(u-1,4,-7,u+1,4,-7,GOLD);
            for(int j:new int[]{-8,-5}){
                p.across(u-3,6,j,u+3,BEAM);
                p.across(u-2,7,j,u+2,COPPER_ROSE);
                p.box(u-2,2,j,u+2,5,j,IRON_BARS);
                for(int t:SIDES){
                    p.post(u+3*t,1,j,6,BEAM);
                    p.put(u+3*t,7,j,GOLD);
                    p.put(u+3*t,8,j,LANTERN);
                }
            }
            for(int t:SIDES)p.box(u+3*t,2,-7,u+3*t,5,-6,IRON_BARS);
            p.box(u-3,6,-7,u+3,6,-6,SPRUCE_PLANKS);
        }
        for(int z:new int[]{1,5}){
            for(int u:new int[]{-33,-29}){
                p.put(u,1,z,GRINDSTONE);
                p.put(u,2,z,BEAM);
                p.post(u,3,z,5,DARK_OAK_FENCE);
            }
            p.across(-32,2,z,-30,SPRUCE_SLAB);
            p.across(-33,6,z,-29,TEAL);
        }
        p.box(-34,2,2,-28,2,4,SPRUCE_PLANKS);
        p.box(-34,6,2,-28,6,4,MINT);
        p.across(-36,1,3,-34,BAR);
        for(int n=0;n<5;n++){
            p.put(-33+n,3,2,BARREL);
            if(n%2==1)p.put(-33+n,4,2,LANTERN);
            p.put(-33+n,3,4,n==3?RAW_GOLD_BLOCK:STRIPPED_OAK_LOG);
        }
        p.across(-33,4,4,-29,DARK_OAK_FENCE);
    }

    private static void smelt(Stonework p){
        p.box(24,1,-9,39,1,-6,POLISHED_BLACKSTONE_BRICKS);
        for(int i=0;i<3;i++){
            int u=26+5*i;
            int top=18+i*3;
            p.box(u-1,2,-9,u+1,top,-7,BRICKS);
            for(int h=6;h<=top;h+=4)p.box(u-1,h,-9,u+1,h,-7,WHITE);
            p.box(u-1,top,-9,u+1,top,-7,BRASS);
            p.put(u,top+1,-8,SOUL_CAMPFIRE);
            p.put(u,2,-6,BLAST_FURNACE);
            p.put(u,3,-6,MAGMA_BLOCK);
            p.put(u,4,-6,GLOWSTONE);
            p.post(u,3,-5,4,IRON_BARS);
            p.corbel(u,5,-5,BRICK_STAIRS,NORTH);
            p.put(u,5,-6,BRICKS);
            for(int s:SIDES){
                p.post(u+s,2,-6,5,BRICKS);
                p.post(u+s,1,-5,4,NIGHT);
                p.put(u+s,5,-5,COPPER_ROSE);
                p.put(u+s,1,-2,s==1?ANVIL:SMITHING_TABLE);
            }
            p.put(u,1,3,CAULDRON);
            p.put(u-1,1,3,BARREL);
            p.put(u-1,2,3,LANTERN);
            p.put(u+1,1,3,RAW_IRON_BLOCK);
        }
        for(int j:new int[]{-4,4}){
            p.across(23,7,j,39,BEAM);
            for(int u=24;u<=39;u+=5){
                p.post(u,1,j,7,BEAM);
                p.put(u,6,j,BRASS);
            }
        }
        for(int z=-5;z<=5;z++){
            int h=11-abs(z)/2;
            p.across(23,h-1,z,40,BAR);
            p.across(23,h,z,40,z%3==0?COPPER_ROSE:DARK);
            for(int u=24;u<=39;u+=5)if(abs(z)==4)p.post(u,8,z,h-1,BEAM);
        }
        for(int u=26;u<=36;u+=5)p.lamp(u,9,0,4,false);
    }

    private static void silk(Stonework p){
        // Three independent silk roofs, with a deep red lantern over
        // the gap between each pair. The front folds back in good weather.
        p.box(-18,1,-9,18,9,-9,CHERRY_PLANKS);
        for(int i=-18;i<=18;i+=6){
            p.along(i,8,-9,5,BEAM);
            for(int z:new int[]{-9,4}){
                p.post(i,1,z,10,BEAM);
                p.put(i,1,z,PALE);
                p.put(i,2,z,BAR);
                p.put(i,3,z,BRASS);
                p.put(i,7,z,GOLD);
                for(int s:SIDES){
                    p.corbel(i+s,7,z,CHERRY_STAIRS,s>0?WEST:EAST);
                    p.corbel(i+s,8,z,SPRUCE_STAIRS,s>0?WEST:EAST);
                }
            }
            if(i==18)continue;
            for(int x=i+1;x<=i+5;x++){
                p.post(x,2,-9,6,x==i+3?PINK:PEARL);
                p.put(x,4,-9,x==i+3?LIT:CHERRY_FENCE);
                p.put(x,1,-8,x==i+3?LOOM:CHERRY_PLANKS);
                p.put(x,2,-8,x==i+3?LANTERN:x%2==0?CARPET.white():CARPET.red());
                p.put(x,8,4,MULBERRY);
                p.put(x,9,4,x==i+3?GOLD:PINK);
                if(x==i+2 || x==i+4){
                    p.put(x,7,4,MAROON);
                    p.put(x,6,4,BRASS);
                }
            }
            p.lamp(i+3,7,4,2,false);
            p.along(i+3,8,-9,3,BAR);
            p.lamp(i+3,7,-6,2,false);
        }
        for(int i:new int[]{-12,0,12}){
            boolean rich=i==0;
            for(int j=-6;j<=6;j++){
                int h=(rich?18:15)-abs(j),u=i+j;
                p.along(u,h-1,-10,5,BEAM);
                p.along(u,h,-10,6,rich?MAROON:MULBERRY);
                p.post(u,10,-9,h-1,abs(j)<3?STAINED_GLASS.pink():CHERRY_PLANKS);
                p.post(u,10,4,h-1,abs(j)%2==0?PEARL:PINK);
                p.put(u,h-1,5,CHERRY_PLANKS);
                p.put(u,h,6,BRASS);
                if(j%3==0)p.put(u,h+1,6,GOLD);
                if(j==0)p.along(u,h+1,-10,6,COPPER_ROSE);
            }
            if(rich){
                p.post(i,11,5,15,BRASS);
                p.across(i-2,13,5,i+2,BRASS);
                ring(p,i,13,5,2,MAROON);
                p.put(i,13,6,GLOWSTONE);
                p.post(i,19,1,23,BRASS);
                p.put(i,22,1,LIT);
                p.put(i,24,1,END_ROD);
            }else{
                p.post(i,1,-3,3,BOOKSHELF);
                for(int s:SIDES){
                    p.put(i+s,1,-3,LOOM);
                    p.put(i+s,1,-2,SPRUCE_SLAB);
                    p.put(i+s*3,1,2,BARREL);
                    p.put(i+s*3,2,2,s<0?LANTERN:POTTED_CORNFLOWER);
                }
                p.box(i-2,1,1,i+2,1,1,BAR);
                for(int j=-2;j<=2;j++)p.put(i+j,2,1,switch(j){
                    case -2->CARPET.pink();case -1->CARPET.red();case 0->CARPET.white();
                    case 1->CARPET.blue();default->CARPET.green();
                });
            }
        }
        for(int i:new int[]{-6,6}){
            p.post(i,9,5,13,BEAM);
            p.put(i,14,5,BRASS);
            p.box(i-1,10,5,i+1,11,6,STAINED_GLASS.red());
            p.put(i,10,6,LIT);
            p.put(i,11,6,FIREGLASS);
            p.put(i,12,6,BEAM);
            p.put(i,9,6,BRASS);
            p.put(i,8,6,MAROON);
            p.lamp(i,7,6,2,false);
        }
        // Two spare looms and the tucking board face the street.
        p.across(-7,1,-5,2,CHERRY_PLANKS);
        p.put(-6,2,-5,LOOM);
        p.put(-3,2,-5,LOOM);
        p.put(-1,2,-5,LANTERN);
        p.put(2,2,-5,POTTED_FERN);
        p.box(-7,1,-1,-4,1,-1,BEAM);
        p.put(-4,2,-1,LANTERN);
        p.put(-5,2,-1,CARPET.green());
        p.put(-6,2,-1,CARPET.green());
        p.put(-7,2,-1,CARPET.gray());
        p.put(-6,0,-3,BRASS);
        p.put(0,13,-3,SEA_LANTERN);
        p.along(0,14,-9,4,BEAM);
        house(p,-31);
        dyers(p);
    }

    private static void house(Stonework p,int u){
        // A covered sample room between the dyers and the south quay.
        p.box(u-6,1,-8,u+6,8,-8,MAROON);
        p.box(u-6,9,-8,u+6,9,3,BEAM);
        p.box(u-7,10,-9,u+7,10,4,MULBERRY);
        for(int j=1;j<=4;j++){
            p.box(u-7+j,10+j,-9+j,u+7-j,10+j,4-j,j==4?BRASS:MAROON);
            for(int s:SIDES)for(int v:new int[]{-9+j,4-j})
                p.put(u+s*(7-j),10+j,v,COPPER_ROSE);
        }
        for(int s:SIDES){
            int x=u+s*6;
            p.box(x,1,-7,x,8,-4,CHERRY_PLANKS);
            p.box(x,1,0,x,8,3,BEAM);
            p.box(x,2,-7,x,5,-5,PEARL);
            p.box(x,2,1,x,6,2,STAINED_GLASS.red());
            for(int j=0;j<2;j++){
                int k=x-s*j*3;
                p.post(k,1,3,8,BAR);
                p.put(k,2,3,BRASS);
                p.put(k,7,3,BRASS);
                p.post(k,1,-8,8,BEAM);
                p.lamp(k,9,4,3,false);
            }
            p.across(x<u?x+1:x-2,1,3,x<u?x+2:x-1,CHERRY_PLANKS);
            p.put(x-s,2,3,POTTED_AZALEA);
            p.put(x-s*2,2,3,POTTED_FLOWERING_AZALEA);
            p.along(x-s,1,-7,-4,BOOKSHELF);
            p.put(x-s,2,-5,LANTERN);
            p.along(x-s,1,0,2,CHERRY_PLANKS);
            p.put(x-s,2,1,LOOM);
            p.put(u+s*3,1,-4,BARREL);
            p.put(u+s*3,2,-4,POTTED_ALLIUM);
            p.along(u+s*2,1,0,2,SPRUCE_SLAB);
        }
        p.frame(u-2,1,-6,u+2,-5,STRIPPED_BIRCH_LOG);
        p.across(u-4,8,3,u+4,CHERRY_PLANKS);
        p.box(u-3,7,3,u+3,7,4,BAR);
        p.lamp(u,6,3,2,false);
        p.put(u,2,-6,LOOM);
        p.put(u,2,-5,CARPET.yellow());
        p.put(u,1,-3,SPRUCE_SLAB);
        for(int i=-2;i<=2;i++){
            p.post(u+i,3,-8,7,switch(abs(i)){
                case 2->WOOL.pink();case 1->WOOL.magenta();default->WOOL.red();
            });
            p.put(u+i,7-abs(i),-8,GOLD);
            p.put(u+i,5-abs(i),-8,WOOL.white());
        }
    }

    private static void dyers(Stonework p){
        // The three stone vats are lined with dark glass. Leave the
        // working side open between them and the drying frames.
        for(int i=0;i<3;i++){
            int u=26+5*i;
            Block bath=i==0?STAINED_GLASS.red():i==1?STAINED_GLASS.purple():AZURE;
            Block base=i==0?MAROON:i==1?MULBERRY:BLUE;
            p.box(u-2,0,-9,u+2,1,-4,BAR);
            p.box(u-1,0,-8,u+1,0,-5,base);
            p.box(u-1,1,-8,u+1,1,-5,bath);
            p.put(u,0,-7,LIT);
            p.stair(u,1,-3,SPRUCE_STAIRS,NORTH);
            p.put(u+2,2,-4,LANTERN);
            p.put(u+2,2,-9,BARREL);
            for(int s:SIDES){
                p.post(u+2*s,1,2,7,BEAM);
                p.put(u+2*s,1,2,BRASS);
                p.put(u+2*s,8,2,LANTERN);
                p.post(u+s,3,2,6,base);
                p.put(u+s,5,2,WHITE);
                p.put(u+s,3,2,BRASS);
            }
            p.post(u,3,2,7,base);
            p.put(u,4,2,GOLD);
            p.across(u-2,7,2,u+2,BAR);
            p.put(u,1,2,CAULDRON);
        }
        p.across(23,0,4,40,MOSS_BLOCK);
        for(int i=23;i<=40;i++){
            if(i%3==1)p.leaf(i,1,4,FLOWERING_AZALEA_LEAVES);
            else p.put(i,1,4,i%2==0?ALLIUM:POPPY);
        }
    }
}
