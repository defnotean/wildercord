package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.ACROPOLIS_Y;

/** The gallery steps stop at the four compass aisles. All eight
 * straw faces still have a full lane twenty blocks long. */
final class Lists {
    private Lists(){}
    static final int AY=ACROPOLIS_Y;
    static final Block TIMBER=STRIPPED_DARK_OAK_LOG,PLANK=SPRUCE_PLANKS;
    private static final Block[] LIVERIES={WOOL.red(),WOOL.blue(),WOOL.green(),WOOL.purple()};
    private static final CivicPlan PLAN=new CivicPlan(Lists::build,true);

    static CivicPlan plan(){return PLAN;}
    static void place(OathholdCanvas c){
        PLAN.place(c,0,AY,0);
        c.lecternBook(-85,AY+1,-158,SOUTH,"Eight Ends","Lee, fletcher",List.of(
            "Tap the fletching table beside me with a bare hand for your first bow and arrows. Take a place on the dark stripe with the gold square. You can shoot either target in that lane.",
            "Visit all four lanes. The center pays fifteen points. I keep your best shot at each of the eight, even if you leave for a year. There is a bow in my case for the first eighty points.",
            "Kit took the last bow into the flood. He put a line through the top window from the other bank. Today the washerwomen hang their sheets from it."));
        c.lecternBook(-58,AY+1,-155,SOUTH,"A Hole for a Ribbon","Captain Ida",List.of(
            "Our fourth silk has a hole the size of a coin just above the hem. A fellow won his place by shooting through it. The order has never agreed whether he meant to.",
            "I stood with him on the watch that night. He had his arrow drawn. I told him to wait until the boat came under our wall. When it did, there was our son in the bow."));
        c.lecternBook(-75,AY+1,-78,SOUTH,"Four at a Time","Page, second class",List.of(
            "The man in red keeps trying to split the shield. Every time, his teacher takes one step forward and the boy has to work to get the sword back.",
            "On the far side, watch the long end of the pole. If the sun knight puts a foot on it first the whole yard buys him lunch. He once went three weeks without paying."));
        c.lecternBook(-48,AY+1,-93,WEST,"By the Laurel Gate","A bench full of pages",List.of(
            "We owe the boy in red sixteen hot rolls. The big knight wanted to know who taught him to turn with the shield. We said a boatman. She works the crossing now."));
    }

    private static void build(Stonework p){
        range(p);
        rail(p);
        reviews(p);
        laurels(p);
        p.put(-83,1,-117,GILDED_BLACKSTONE);
        p.put(-75,0,-78,GOLD);
        p.put(-48,0,-93,GOLD);
        p.put(-58,0,-155,GOLD);
        p.put(-85,0,-158,GOLD);
        for(int i=0;i<4;i++){
            int x=-83+8*i;
            p.put(x,0,-158,GILDED_BLACKSTONE);
            p.put(x+1,1,-158,BARREL);
            p.put(x,1,-158,FLETCHING_TABLE);
            p.put(x+1,2,-158,LANTERN);
        }
    }

    private static void range(Stonework p){
        for(int i=0;i<4;i++){
            int x=-85+i*8;
            var a=p.facade(x,0,-184,SOUTH);
            Block cloth=LIVERIES[i];
            for(int u=-3;u<=3;u++)for(int v=1;v<=19;v++){
                int k=OathholdOrigin.hash(x+u,9,v);
                a.put(u,0,v,Math.abs(u)==3?PALE:Math.abs(u)==2?PODZOL:
                    k<19?MOSS_BLOCK:k<31?COARSE_DIRT:GRASS_BLOCK);
            }
            for(int u=-3;u<=3;u++){
                int h=7+(3-Math.abs(u));
                a.post(u,5,-2,h,PLANK);
                a.put(u,5,0,cloth);
                a.put(u,h,0,GOLD);
                a.put(u,h,-1,TIMBER);
                for(int v=-4;v<=1;v++){
                    a.post(u,h,v,h+1,v==1?GOLD:v==-4?BRASS:cloth);
                }
                a.put(u,h+2,0,h%2==0?GOLD:BRASS);
            }
            a.along(0,10,-5,2,GOLD);
            a.post(0,11,-1,15,BRASS);
            a.put(0,16,-1,LIT);
            a.put(0,17,-1,END_ROD);
            for(int s:SIDES){
                a.put(s,4,0,cloth);
                a.post(3*s,1,0,6,TIMBER);
                a.put(3*s,1,0,LOW);
                a.put(3*s,5,0,GOLD);
                a.put(3*s,6,0,LIT);
                a.put(3*s,6,1,LANTERN);
                a.put(3*s,5,1,SPRUCE_PLANKS);
                a.put(3*s,3,0,BRASS);
                a.stair(s,1,0,SPRUCE_STAIRS,NORTH);
                a.post(s*2,1,0,3,HAY_BLOCK);
                a.post(s*2,4,0,5,TIMBER);
            }
            a.post(0,1,0,5,TIMBER);
            a.across(-2,6,0,2,TIMBER);
            a.across(-2,7,0,2,cloth);
            a.put(0,6,1,GOLD);
            // A striped shelter, open above the string hand.
            for(int u=-4;u<=4;u++)for(int w=-166;w<=-156;w++){
                int h=9-Math.abs(w+161)/2;
                Block b=Math.floorMod(u,5)==0?WOOL.white():cloth;
                p.put(x+u,h,w,b);
                if(Math.abs(w+161)%2==1)p.put(x+u,h-1,w,b);
                if(w==-166 || w==-156){
                    p.put(x+u,h-1,w,Math.abs(u)%2==0?BRASS:b);
                    if(Math.abs(u)==4)p.put(x+u,h-2,w,GOLD);
                }
            }
            p.along(x,8,-163,-159,TIMBER);
            p.put(x,9,-161,cloth);
            p.put(x,10,-161,BRASS);
            p.put(x,11,-161,GOLD);
            p.put(x,12,-161,LANTERN);
        }
        for(int x=-89;x<=-57;x+=8){
            p.post(x,1,-184,9,TIMBER);
            p.put(x,2,-184,BRASS);
            p.put(x,9,-184,LIT);
            p.along(x,0,-183,-165,MID);
            for(int z=-183;z<=-167;z++){
                p.put(x,1,z,DARK_OAK_FENCE);
                if(z%4==0){
                    p.put(x,1,z,LOW);
                    p.put(x,2,z,z%8==0?GOLD:TIMBER);
                    p.put(x,3,z,LANTERN);
                }
            }
            for(int z:new int[]{-165,-157}){
                p.post(x,1,z,7,TIMBER);
                p.put(x,1,z,LOW);
                p.put(x,4,z,GOLD);
                p.put(x,6,z,LIT);
            }
            p.along(x,6,-165,-157,TIMBER);
            p.put(x,5,-161,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        }
    }

    private static void rail(Stonework p){
        for(int s:SIDES){
            int x=s<0?-85:-62;
            for(int k=0;k<3;k++){
                int z=-151+k*8;
                p.post(x,2,z,3,TIMBER);
                p.put(x,4,z,GOLD);
                p.put(x,5,z,LANTERN);
            }
            // Vertical racks in the middle aisle, well back from the tilt.
            int u=-74+s*5;
            p.along(u,1,-149,-137,PLANK);
            for(int z=-149;z<=-137;z++){
                p.put(u,0,z,LOW);
                if((z+1)%4==0){
                    p.post(u,1,z,5,TIMBER);
                    p.put(u,5,z,GOLD);
                    p.put(u,6,z,LANTERN);
                }else p.put(u,2,z,(z%2==0?GRINDSTONE:SMITHING_TABLE));
                p.put(u,4,z,STRIPPED_SPRUCE_LOG);
            }
            p.put(u,1,-140,ANVIL);
        }
        for(int z:new int[]{-124,-120}){
            for(int s:SIDES){
                int x=-74+s*7;
                p.post(x,1,z,12,TIMBER);
                p.post(x,1,z,2,MID);
                p.put(x,5,z,BRASS);
                p.put(x,8,z,GOLD);
                p.rib(x,7,z,-74+3*s,11,z,STRIPPED_OAK_LOG);
                p.put(x,12,z,LIT);
                p.put(x,13,z,GOLD);
            }
            p.across(-82,11,z,-66,TIMBER);
        }
        for(int z=-125;z<=-119;z++){
            int h=15-Math.abs(z+122);
            p.box(-82,h,z,-66,h+1,z,Math.abs(z+122)==0?BRASS:OrderKeep.ROOF);
            p.put(-82,h+1,z,BOND);
            p.put(-66,h+1,z,BOND);
        }
        for(int x=-80;x<=-68;x++){
            p.put(x,11,-119,Math.abs(x+74)<3?BRASS:WOOL.red());
            p.put(x,10,-119,Math.abs(x+74)%4==0?BRASS:WOOL.red());
            if(Math.abs(x+74)%4==0)p.lamp(x,9,-119,1,false);
        }
        p.post(-74,12,-119,15,BRASS);
        p.put(-74,13,-118,GOLD);
        p.put(-74,14,-118,LIT);
    }

    private static void reviews(Stonework p){
        for(int side:SIDES){
            int x=-74;
            var facing=side<0?EAST:WEST;
            var cloth=side<0?WOOL.red():WOOL.blue();
            for(int end:SIDES){
                int z=-100+10*end;
                for(int k=-4;k<=4;k++){
                    int v=z+k;
                    int u=x+side*12;
                    p.put(u,1,v,k%3==0?CHISELED_QUARTZ_BLOCK:SMOOTH_QUARTZ);
                    p.put(u,2,v,GRASS_BLOCK);
                    p.put(u,3,v,k%2==0?CORNFLOWER:WHITE_TULIP);
                    p.put(u+side,1,v,PLANK);
                    p.put(u+side*2,1,v,PLANK);
                    p.post(u+side*3,1,v,2,PLANK);
                    p.post(u+side*4,1,v,2,TIMBER);
                    if(k==0 || Math.abs(k)==3){
                        p.stair(u,1,v,QUARTZ_STAIRS,facing.getOpposite());
                        p.post(u,2,v,3,AIR);
                        p.stair(u+side*2,2,v,SPRUCE_STAIRS,facing.getOpposite());
                    }else{
                        p.stair(u+side*2,2,v,DARK_OAK_STAIRS,facing.getOpposite());
                        p.stair(u+side*4,3,v,DARK_OAK_STAIRS,facing.getOpposite());
                    }
                    if(Math.abs(k)==4){
                        p.post(u+side*4,1,v,12,TIMBER);
                        p.put(u+side*4,4,v,GOLD);
                        p.put(u+side*4,9,v,GOLD);
                        p.put(u+side*4,12,v,LIT);
                        p.put(u+side*4,13,v,DARK_OAK_FENCE);
                        p.put(u+side*4,14,v,LANTERN);
                        p.rib(u+side*4,5,v,u,9,v,TIMBER);
                        p.put(u,9,v,GOLD);
                        p.put(u,10,v,LIT);
                        p.put(u,11,v,GOLD);
                        p.lamp(u,8,v,1,false);
                    }
                    if(k!=0 && Math.abs(k)!=3){
                        p.put(u,1,v,k%2==0?GOLD:cloth);
                    }
                }
                for(int v=z-5;v<=z+5;v++){
                    for(int j=12;j<=16;j++){
                        int y=9+(j-11)/2;
                        p.put(x+side*j,y,v,Math.floorMod(v,4)==1?WOOL.white():cloth);
                        if(j%2==1)p.put(x+side*j,y-1,v,cloth);
                        if(j==12 && v%2==1)p.put(x+side*j,y-1,v,BRASS);
                    }
                }
            }
            // The crossed walk by the ring remains an entrance.
            for(int k:new int[]{-17,17}){
                int a=x+9*side,v=-100+k;
                p.post(a,1,v,13,STRIPPED_SPRUCE_LOG);
                p.post(a,1,v,2,LOW);
                p.put(a,3,v,BRASS);
                p.put(a,13,v,GOLD);
                p.put(a,14,v,LIT);
                p.put(a,15,v,END_ROD);
                p.across(a-2,11,v,a+2,TIMBER);
                p.put(a-2,11,v,GOLD);
                p.put(a+2,11,v,GOLD);
                for(int i=-1;i<=1;i++){
                    p.post(a+i,6+Math.abs(i),v,10,cloth);
                    p.put(a+i,6+Math.abs(i),v,GOLD);
                }
            }
            for(int i=0;i<3;i++){
                int a=x+side*(8+i*3);
                p.put(a,4,-71,BARREL);
                p.put(a,5,-71,i==1?LANTERN:FLOWER_POT);
            }
        }
        for(int i=-1;i<=1;i++)for(int s:SIDES){
            int x=-74+s*(6+i*2);
            p.put(x,1,-79,STRIPPED_OAK_LOG);
            p.put(x,2,-79,i==0?LANTERN:i<0?ANVIL:FLOWER_POT);
        }
    }

    private static void laurels(Stonework p){
        for(int z:new int[]{-182,-163,-143,-113,-88,-68}){
            int x=-50;
            for(int i=-2;i<=2;i++)for(int j=-3;j<=3;j++){
                int a=Math.abs(i),b=Math.abs(j);
                if(a+b>=5)continue;
                boolean border=a==2 || b==3 || a+b==4;
                p.put(x+i,1,z+j,border?STONE_BRICK_SLAB:GRASS_BLOCK);
                if(!border){
                    if(b==2)p.put(x+i,2,z+j,i==0?CORNFLOWER:AZURE_BLUET);
                    else p.leaf(x+i,2,z+j,FLOWERING_AZALEA_LEAVES);
                }
            }
            p.post(x,2,z,9,CHERRY_LOG);
            for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
                int d=i*i+j*j;
                if(d>10)continue;
                for(int h=6+d/6;h<=13-d/2;h++){
                    if(i==0 && j==0 && h<9)continue;
                    p.leaf(x+i,h,z+j,d>7?AZALEA_LEAVES:CHERRY_LEAVES);
                }
            }
            for(int s:SIDES){
                p.put(x,6,z+s,CHERRY_LOG);
                p.put(x,6,z+s*2,CHERRY_LOG);
                p.lamp(x,5,z+s*2,1,false);
            }
        }
        for(int z=-186;z<=-61;z++)for(int offset:new int[]{-53,-47})
            p.put(offset,0,z,z%9==0?LIT:z%3==0?BRASS:PALE);
    }
}
