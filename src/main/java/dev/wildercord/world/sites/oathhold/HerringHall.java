package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** A covered market on the northern shore, with three public crossings.
 * Local z is east. The fish on the beam faces the village. */
final class HerringHall {
    private HerringHall(){}
    private static final int X=712,Z=-254;
    private static final Block OAK=STRIPPED_OAK_WOOD, PINE=STRIPPED_SPRUCE_WOOD, FRAME=DARK_OAK_WOOD;
    private static final int[] STALL={-55,-29,-14,14,29,55};
    static final CivicPlan PLAN=new CivicPlan(HerringHall::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(644,-286,780,-222))return;
        PLAN.place(c);
        for(int s:SIDES)for(int v:new int[]{-14,55})for(int t:new int[]{-3,-1,1,3})
            FishStall.herring(c,X+v+t,Z-s*10,s);
        c.lecternBook(715,1,-247,NORTH,"The Twelve Knives","Auctioneer",List.of(
            "Each table has one knife in the rack. We take them out in order of the boats coming home. At the last knife the white fish come off the ice. Find our tally up the north steps.",
            "Don't wait for the twelfth. There's never a twelfth on the day of the running tide. The last boat stays outside the gates to guide strangers in."));
        c.lecternBook(725,12,-274,SOUTH,"A Knife Left Over","Warden of the hall",List.of(
            "I remember an extra knife going into the rack that morning. A thin one. A bread knife, hardly a blade at all.",
            "The little baker said her mother had borrowed a boat and gone out with a pot of soup. As far as the knives were concerned, that made her a fisherman."));
        c.lecternBook(699,12,-234,NORTH,"How to Find Us","Signed in blue pencil",List.of(
            "The runners go west for the bathhouse and east for the village. The gulls come straight through the middle here. I've had to stitch up the nets twice.",
            "If you're collecting a parcel, try the red house opposite the net tower. My sister hangs her sheets out on the line when the post comes."));
    }

    private static void build(Stonework p){
        var a=p.facade(X,0,Z,EAST);
        for(int v=-67;v<=67;v++){
            a.across(-32,0,v,32,ASHLAR);
            for(int u=-28;u<=28;u++){
                int aj=Math.abs(u),lane=Math.abs(v)%14;
                Block tile=lane==0?LOW:aj==6?PALE:aj==7?BRASS:aj==8?DARK:
                    aj<6?(u+v)%5==0?MUD_BRICKS:BRICKS:aj<17?SMOOTH_SANDSTONE:aj<27?SPRUCE_PLANKS:ASHLAR;
                if(aj==7 && lane%7==0)tile=LIT;
                a.put(u,0,v,tile);
            }
            if(Math.abs(v)<=62)for(int s:SIDES)
                a.across(s<0?-24:14,11,v,s<0?-14:24,v%7==0?PINE:OAK_PLANKS);
        }
        for(int v=-42;v<=42;v+=42){
            for(int x=-5;x<=5;x++){
                a.across(-29,0,v+x,29,Math.abs(x)==5?PALE:x==0?TERRACOTTA:BRICKS);
                p.stair(X+v+x,1,-222,STONE_BRICK_STAIRS,SOUTH);
            }
            for(int i=0;i<8;i++)rayOnGround(a,v,i);
            a.put(0,0,v,LIT);
        }
        pitch(a,0,23,63,-63,26,16,TEAL,MINT);
        for(int s:SIDES){
            for(int u=1;u<=22;u++){
                int h=23+Math.round((26-u)*16/26f);
                int lo=23+Math.round((25-u)*16/26f);
                if(u%7==0)continue;
                for(int v=-61;v<=61;v++)if(Math.floorMod(v,12)>0)
                    a.post(s*u,lo-1,v,h,v%6==0?STAINED_GLASS.cyan():WATERGLASS);
            }
            var q=a.facade(0,0,62*s,s>0?SOUTH:NORTH);
            end(q);
            gallery(a,s);
        }
        for(int v=-60;v<=60;v+=12){
            a.across(-24,23,v,24,FRAME);
            for(int s:SIDES){
                a.rib(24*s,23,v,0,38,v,PINE);
                a.rib(0,24,v,14*s,29,v,OAK);
                a.rib(9*s,23,v,19*s,26,v,OAK);
                a.post(s*20,21,v,26,FRAME);
            }
            a.post(0,23,v,38,FRAME);
            if(v%24!=0){
                for(int s:SIDES)panier(a,7*s,22,v,Math.abs(v)==12?6:10);
            }
            else if(v!=0){
                banner(a,0,19,v,3,9,v>0?BLUE:TEAL);
                for(int s:SIDES)a.post(3*s,21,v,22,IRON_CHAIN);
            }
        }
        marlin(a);
        for(int s:SIDES){
            for(int i=0;i<STALL.length;i++){
                int v=STALL[i];
                var q=a.facade(s*13,0,v,s<0?EAST:WEST);
                booth(q,i,s);
                weights(p,X+v,s,i);
                if(Math.abs(v)<40)packing(p,X+v,s,i);
            }
            // One sheltered waiting place to the side of each crossing.
            // The middle eleven paving stones belong to through traffic.
            for(int v:new int[]{-35,9,35}){
                for(int j=20;j<=21;j++)p.stair(X+v,1,Z+s*j,SPRUCE_STAIRS,v==35?WEST:EAST);
                p.put(X+v,1,Z+s*22,FRAME);
                p.put(X+v,2,Z+s*22,LANTERN);
            }
            for(int end:SIDES){
                stairs(a,20*s,end);
                returns(p,end,s);
            }
        }
    }

    private static void rayOnGround(Stonework a,int v,int i){
        double t=i*Math.PI/4;
        a.rib(0,0,v,(int)Math.round(Math.cos(t)*5),0,v+(int)Math.round(Math.sin(t)*5),i%2==0?GOLD:BRASS);
    }

    private static void end(Stonework p){
        for(int x=-24;x<=24;x++){
            int h=23+Math.round((26-Math.abs(x))*16/26f);
            p.post(x,18,0,h,x%5==0?PINE:GLASS);
            for(int y=18;y<h;y+=5)p.put(x,y,0,FRAME);
            p.post(x,h-2,1,h,FRAME);
            if(x%4==0)p.put(x,h,2,GOLD);
        }
        for(int s:SIDES){
            p.box(s>0?12:-24,1,0,s>0?24:-12,20,0,BRICKS);
            for(int u:new int[]{12,23}){
                p.box(s*u-1,1,-1,s*u+1,21,1,FRAME);
                for(int y:new int[]{3,11,18})p.put(s*u,y,2,GOLD);
            }
            lancet(p,s*17,4,0,4,4,4,WATERGLASS,LIT);
            banner(p,s*17,21,3,3,9,TEAL);
            p.along(17*s,22,0,3,FRAME);
            for(int t=0;t<2;t++)p.rib(11*s,12+t,2,0,22+t,2,t==0?OAK:FRAME);
        }
        arch(p,0,1,0,9,10,9,2,PINE,FRAME);
        wheel(p,0,29,1,6,8,false);
        p.across(-23,23,1,23,FRAME);
        p.across(-21,24,1,21,PINE);
        mast(p,0,40,0,7,true);
    }

    private static void gallery(Stonework p,int s){
        int wall=24*s;
        p.box(wall,1,-62,wall,22,62,BRICKS);
        for(int i=-4;i<=4;i++){
            int z=14*i;
            var q=p.facade(wall,0,z,s>0?EAST:WEST);
            if(i%3==0){
                arch(q,0,1,0,5,5,4,2,WHITE,PALE);
                q.across(-7,11,2,7,FRAME);
                q.along(0,11,1,3,FRAME);
                q.lamp(0,10,3,3,false);
            }else for(int d:SIDES){
                lancet(q,3*d,3,0,2,4,2,HONEY,LIT);
                q.stair(3*d,1,1,STONE_BRICK_STAIRS,NORTH);
            }
            lancet(q,0,13,0,4,4,3,PEARL,WATERGLASS);
            q.across(-7,11,1,7,FRAME);
            q.across(-7,22,1,7,FRAME);
            for(int u:SIDES){
                q.post(u*7,1,1,22,FRAME);
                q.post(u*6,12,1,22,PINE);
                q.rib(u*6,17,2,u*2,21,2,PINE);
                q.put(u*6,16,2,GOLD);
                q.put(u*5,11,2,PINE);
                q.lamp(u*5,10,2,4,false);
                q.leaf(u*6,12,2,FLOWERING_AZALEA_LEAVES);
                for(int j=0;j<5;j++)
                    q.leaf(u*7,13-j,2,j%3==2?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            if(i%3==0){
                for(int u:SIDES)q.post(u*6,1,2,11,LOW);
                q.across(-6,11,2,6,PINE);
                for(int u:SIDES){
                    q.rib(0,22,3,u*7,13,3,WHITE);
                    q.rib(0,23,3,u*7,14,3,TEAL);
                }
                q.post(0,23,2,25,GOLD);
                q.put(0,26,2,LANTERN);
            }
        }
        p.across(s>0?14:-24,11,0,s>0?24:-14,PINE);
        p.along(14*s,12,-61,61,SPRUCE_FENCE);
        p.along(14*s,11,-61,61,FRAME);
        p.along(14*s,21,-61,61,FRAME);
        for(int v=-49;v<=49;v+=14){
            p.post(14*s,1,v,22,FRAME);
            p.put(14*s,11,v,GOLD);
            for(int d:SIDES){
                p.rib(14*s,16,v,14*s,21,v+d*5,PINE);
                p.rib(14*s,6,v,14*s,10,v+d*4,PINE);
            }
            p.rib(14*s,17,v,21*s,23,v,PINE);
            p.rib(14*s,17,v,6*s,23,v,FRAME);
            var q=p.facade(14*s,0,v,s<0?EAST:WEST);
            q.along(0,17,0,5,PINE);
            q.lamp(0,16,5,5,false);
            q.box(-2,12,1,2,12,1,SPRUCE_PLANKS);
            for(int x=-2;x<=2;x++){
                q.leaf(x,13,1,x%2==1?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(x%2==0)q.put(x,14,1,x==0?ALLIUM:CORNFLOWER);
            }
            q.box(-3,1,5,3,1,5,SPRUCE_PLANKS);
            for(int u=-3;u<=3;u++){
                q.leaf(u,2,5,Math.abs(u)%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(Math.abs(u)%2==0)q.put(u,3,5,u==2?ALLIUM:POPPY);
            }
            q.put(0,3,5,LANTERN);
        }
        for(int v=-39;v<=39;v+=13){
            var q=p.facade(21*s,11,v,s<0?EAST:WEST);
            q.across(-3,1,0,3,SPRUCE_PLANKS);
            q.put(1,1,0,CARTOGRAPHY_TABLE);
            q.put(-1,2,0,FLOWER_POT);
            q.put(2,2,0,LANTERN);
            q.put(0,2,0,BOOKSHELF);
            // Pairs leave the centre open to the warden's and runner's
            // books. Keep the cross aisles from the stairs to the bins.
            int start=s<0 && v==-39?-3:-2;
            for(int i=start;i<=start+1;i++)q.stair(i,1,2,SPRUCE_STAIRS,SOUTH);
            if(s<0?v>=0:v!=0 && v!=39){
                for(int i=1;i<=2;i++)q.stair(i,1,2,SPRUCE_STAIRS,SOUTH);
            }
            q.box(-5,1,-2,-4,4,-2,BOOKSHELF);
            q.put(5,1,-1,BARREL);
            q.put(5,2,-1,POTTED_ALLIUM);
            q.along(0,10,-3,7,FRAME);
            q.lamp(0,9,4,4,false);
        }
    }

    // The last clerk in either direction works above the stairwell.
    // Fit the table against the end wall without bridging the opening.
    private static void returns(Stonework p,int end,int side){
        int z=Z+side*19;
        for(int i=60;i<=61;i++){
            int x=X+end*i;
            p.put(x,12,z,i==60?CARTOGRAPHY_TABLE:PINE);
            p.stair(x,12,z-2*side,SPRUCE_STAIRS,side>0?NORTH:SOUTH);
        }
        p.put(X+end*61,13,z,LANTERN);
        // A dry bench for the crews coming in at either end. Keep the
        // full width of the stair landing clear in front of their feet.
        for(int i=20;i<=21;i++)p.stair(X+end*61,1,Z+side*i,SPRUCE_STAIRS,end<0?WEST:EAST);
    }

    // Work behind the actual lots, out of the bidding lanes. The northern
    // side receives copper, ice, pumpkin and iron. Kelp, gold leaf, light,
    // melon and straw come up the opposite side.
    private static void packing(Stonework p,int x,int side,int lot){
        boolean north=side<0;
        int z=Z+side*22;
        Block apron=switch(lot){
            case 1 -> north?WOOL.orange():WOOL.yellow();
            case 2 -> north?WOOL.lightBlue():WOOL.purple();
            case 3 -> north?WOOL.green():WOOL.pink();
            default -> north?WOOL.blue():WOOL.red();
        };
        Block tool=switch(lot){
            case 1 -> north?SMITHING_TABLE:LOOM;
            case 2 -> north?WATER_CAULDRON:CARTOGRAPHY_TABLE;
            case 3 -> north?SMOKER:COMPOSTER;
            default -> north?SMITHING_TABLE:LOOM;
        };
        p.across(x-3,1,z,x+3,PINE);
        if(tool==WATER_CAULDRON)p.put(x,1,z,tool.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        else if(tool==SMOKER)p.put(x,1,z,tool.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
        else p.put(x,1,z,tool);
        p.put(x-1,1,z,CRAFTING_TABLE);
        p.put(x+1,1,z,OAK);
        p.put(x+1,2,z,switch(lot){
            case 1 -> north?RAW_COPPER_BLOCK:CARPET.yellow();
            case 2 -> north?PACKED_ICE:SEA_LANTERN;
            case 3 -> north?PUMPKIN:MELON;
            default -> north?GRINDSTONE:HAY_BLOCK;
        });
        for(int s:SIDES){
            int u=x+s*4;
            p.post(u,1,z,6,FRAME);
            p.put(u,4,z,BRASS);
            p.put(u,1,z-side,BARREL);
            p.put(u,2,z-side,s<0?FLOWER_POT:LANTERN);
            p.stair(x+s*2,1,z-2*side,SPRUCE_STAIRS,north?SOUTH:NORTH);
            p.stair(x+s*3,1,z-2*side,SPRUCE_STAIRS,north?SOUTH:NORTH);
            p.put(x+s*3,2,z,lot==3?FLOWER_POT:HEAVY_WEIGHTED_PRESSURE_PLATE);
        }
        p.across(x-4,7,z,x+4,FRAME);
        p.across(x-4,7,z-side,x+4,PINE);
        for(int u=-4;u<=4;u++)p.put(x+u,6,z-side,Math.abs(u)%3==0?WOOL.white():apron);
        for(int u:new int[]{-2,2})p.lamp(x+u,5,z-side,1,false);
    }

    private static void stairs(Stonework p,int x,int end){
        for(int y=1;y<=11;y++){
            int v=end*(59-y);
            for(int i=-1;i<=1;i++){
                p.post(x+i,1,v,y-1,OAK);
                p.stair(x+i,y,v,SPRUCE_STAIRS,end>0?NORTH:SOUTH);
                p.box(x+i,y+1,v,x+i,y+4,v,AIR);
            }
            for(int u:SIDES){
                p.put(x+2*u,y,v,FRAME);
                p.put(x+2*u,y+1,v,SPRUCE_FENCE);
                p.put(x+2*u,12,v,DARK_OAK_FENCE);
                if(y%5==1){
                    p.post(x+2*u,1,v,y,PINE);
                    p.put(x+2*u,y+1,v,PINE);
                    p.put(x+2*u,y+2,v,LANTERN);
                }
            }
        }
    }

    /** The covered counter reaches the brass stripe. Keep a
     * five-wide opening for the partners at each scale, three
     * uninterrupted crossings and the length of the central aisle. */
    private static void weights(Stonework p,int x,int s,int i){
        int front=Z+s*6,post=Z+s*7;
        for(int h:SIDES){
            int u=x+h*4;
            p.put(u,0,post,LIT);
            p.put(u,1,post,GOLD);
            p.post(u,2,post,4,STRIPPED_MANGROVE_WOOD);
            p.put(u,5,post,GOLD);
            p.put(u,6,post,FRAME);
            p.rib(u,4,post,u,6,Z+10*s,PINE);
            p.put(u,1,front,FRAME);
            p.put(u+2*h,0,front,LIT);
            p.put(u-h,1,front,BARREL);
            p.put(u+h,1,front,SPRUCE_PLANKS);
            p.put(u+h,2,front,LANTERN);
            p.put(u+h,1,post,i%3==0?HAY_BLOCK:BARREL);
            p.put(u+h,2,post,COMPOSTER);
            p.leaf(u+h,3,post,i%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            p.put(u-h,12,Z+s*14,GOLD);
            p.put(u-h,13,Z+s*14,LANTERN);
        }
        for(int j=-4;j<=4;j++){
            p.put(x+j,6,post,j%2==0?PINE:OAK);
            p.put(x+j,7,post,Math.abs(j)>2?TEAL:MINT);
        }
        for(int j=-2;j<=2;j++){
            p.put(x+j,1,Z+s*9,j==0?LIT:SPRUCE_PLANKS);
            p.put(x+j,0,Z+s*5,j==0?BRASS:j<0?DYED_TERRACOTTA.red():DYED_TERRACOTTA.blue());
        }
    }

    private static void booth(Stonework p,int k,int s){
        Block stripe=switch(Math.floorMod(k+s,4)){
            case 0->WOOL.cyan();
            case 1->WOOL.yellow();
            case 2->WOOL.lightBlue();
            default->WOOL.red();
        };
        for(int x=-5;x<=5;x++){
            int base=Math.floorMod(x,4)<2?0:1;
            var paint=base==0?WOOL.white():stripe;
            for(int z=-3;z<=4;z++){
                int y=10-(z+3)/2;
                p.put(x,y,z,paint);
                if(z%2==0)p.put(x,y-1,z,paint);
            }
            if(Math.abs(x)==5){
                p.post(x,1,-2,10,FRAME);
                p.post(x,1,3,7,FRAME);
                p.rib(x,6,3,x,9,-1,PINE);
            }else{
                p.put(x,1,2,x%2==0?SPRUCE_PLANKS:BARREL);
                if(Math.abs(x)>=2)p.put(x,2,2,switch(k){
                    case 0->s>0?SPONGE:DRIED_KELP_BLOCK;
                    case 1->s>0?RAW_COPPER_BLOCK:RAW_GOLD_BLOCK;
                    case 2->s>0?PACKED_ICE:SEA_LANTERN;
                    case 5->x%4==0?SEA_LANTERN:PACKED_ICE;
                    case 3->s>0?CARVED_PUMPKIN:MELON;
                    default->s>0?RAW_IRON_BLOCK:HAY_BLOCK;
                });
                if(Math.abs(x)==3)p.put(x,3,2,LANTERN);
                // A real way through from the scales to the packing
                // side. A pot needs a solid support, even on a shelf.
                if(x!=0){
                    p.put(x,1,-3,BARREL);
                    if(Math.abs(x)==3)p.put(x,2,-3,LANTERN);
                    else if(Math.abs(x)<3){
                        p.put(x,2,-3,OAK_PLANKS);
                        p.put(x,3,-3,x%2==0?POTTED_FERN:FLOWER_POT);
                    }
                }
            }
        }
        p.across(-4,5,-3,4,PINE);
        for(int u:new int[]{-4,4})p.post(u,2,-3,4,FRAME);
        p.lamp(0,4,-3,1,false);
        p.across(-5,6,3,5,PINE);
        for(int x:new int[]{-3,-1,1,3}){
            if(k==2 || k==5)p.put(x,5,3,IRON_CHAIN);
            else if(Math.abs(x)==3)p.lamp(x,5,3,1,false);
        }
        for(int d:SIDES){
            p.put(d*5,1,4,COMPOSTER);
            p.leaf(d*5,2,4,FLOWERING_AZALEA_LEAVES);
            p.put(d*5,3,4,d>0?CORNFLOWER:ALLIUM);
            p.put(d*4,1,3,BARREL);
            p.put(d*4,2,3,LANTERN);
        }
    }

    private static void marlin(Stonework p){
        // Double-sided, modeled in three layers. A chipped tail on the
        // high side is how the runners recognize their meeting point.
        var ink=new Block[]{BRASS,GOLD,WHITE,LIT,DARK,BLUE,TEAL};
        String[] pattern={
            "            1              ",
            "           121            1",
            "          11201          11",
            "         1122201        10 ",
            "       11155555000    110  ",
            "     1141122222222111111   ",
            "111111111111111111101110   ",
            "      12223321211100  110  ",
            "       011110010       110 ",
            "           0101          11",
            "              1           1"
        };
        p.panel(-13,19,0,ink,pattern);
        for(int s:SIDES){
            for(int i=-6;i<=6;i++){
                int h=3-Math.abs(i)/3;
                p.post(i,13-h/2,s,13+h/2,i%3==0?GOLD:BRASS);
                p.put(i,13+h/2,s,WHITE);
            }
            p.rib(-5,12,s,1,10,s,GOLD);
            p.put(-6,14,s,NIGHT);
            p.put(-6,15,s,LIT);
        }
        for(int x:new int[]{-6,8}){
            p.post(x,15,0,22,IRON_CHAIN);
            p.put(x,15,0,GOLD);
        }
    }
}
