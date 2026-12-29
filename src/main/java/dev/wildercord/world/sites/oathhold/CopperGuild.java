package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The adventurers' hall. A pair of gilded roof griffins on the
 * south front share one shield. The western door faces the canal. */
final class CopperGuild {
    private CopperGuild(){}
    static final CivicPlan PLAN=new CivicPlan(CopperGuild::build);

    private static void build(Stonework p){
        for(int x=-20;x<=20;x++)for(int z=-19;z<=19;z++){
            int u=Math.abs(x),v=Math.abs(z);
            Block b=(u+v)%2==0?MID:PALE;
            if(v<=3 || u<=3)b=u==3 && v>=3 || v==3 && u>=3?BRASS:INDIGO;
            int r=(int)Math.round(Math.hypot(x,z));
            if(r<9)b=r==8?GOLD:r==7?LOW:r==6?PALE:BLUE;
            if(r<6 && (x==z || -x==z || x==0 || z==0))b=r<4 || u*v==0?GOLD:BRASS;
            if(x==0 && z==0)b=LIT;
            p.put(x,0,z,b);
            if(u>=12 || v>=10)p.put(x,10,z,v==10 || u==12?BRASS:SPRUCE_PLANKS);
        }
        for(int s:SIDES){
            var side=p.facade(20*s,0,0,s>0?EAST:WEST);
            side.box(-18,1,0,18,24,0,ASHLAR);
            side.across(-18,11,1,18,MID);
            side.across(-18,22,1,18,GOLD);
            side.across(-18,23,1,18,BOND);
            for(int k=-12;k<=12;k+=12){
                if(k==0 && s<0)arch(side,0,1,0,4,5,4,2,PALE,WHITE);
                else lancet(side,k,2,0,4,4,3,WATERGLASS,PEARL);
                lancet(side,k,13,0,4,4,4,HONEY,AZURE);
                for(int t:SIDES){
                    int x=k+5*t;
                    shaft(side,x,0,1,12,false);
                    shaft(side,x,12,1,12,true);
                    needle(side,x,23,1,2,9,TEAL,WHITE);
                }
            }
            var face=p.facade(0,0,s*19,s>0?SOUTH:NORTH);
            for(int u=-20;u<=20;u++){
                int h=24+profile(u,20,15);
                face.post(u,1,0,h,Math.abs(u)>17?LOW:BOND);
                face.put(u,h,1,GOLD);
            }
            if(s<0){
                for(int x=-15;x<=15;x+=10){
                    lancet(face,x,2,0,4,4,3,WATERGLASS,HONEY);
                    lancet(face,x,12,0,4,7,4,AZURE,PEARL);
                }
                wheel(face,0,30,0,6,8,true);
            }
        }
        // A barrel roof in patinated copper, with gold weather ribs
        // and a second, internal arc of beams across the hall.
        for(int u=-21;u<=21;u++){
            int h=23+profile(u,21,18),low=23+profile(Math.abs(u)+1,21,18);
            p.box(u,low-1,-20,u,h-1,20,DARK);
            p.box(u,low,-20,u,h,20,Math.floorMod(u,5)==1?MINT:TEAL);
            for(int z=-20;z<=20;z+=10){
                p.post(u,low,z,h+1,z%20==0?GOLD:COPPER);
                if(Math.abs(u)<19)p.put(u,h-2,z,SPRUCE_LOG);
            }
            for(int t:SIDES){
                p.post(u,low-1,t*21,h+1,WHITE);
                if(u%5==0)p.put(u,h+2,t*21,GOLD);
            }
        }
        p.along(0,43,-21,21,BRASS);
        mast(p,0,44,-16,7,true);
        mast(p,0,44,16,7,true);
        portico(p);
        inside(p);
        freight(p);
    }

    private static void portico(Stonework p){
        arch(p,0,1,19,5,6,6,2,LOW,BOND);
        mould(p,0,1,21,7,6,8,PALE);
        for(int s:SIDES){
            int x=17*s;
            turret(p,x,0,16,4,31,12,true);
            banner(p,x,23,21,2,15,BLUE);
            for(int delta:SIDES){
                p.post(x+delta*3,1,19,30,QUARTZ_PILLAR);
                needle(p,x+delta*3,30,19,2,8,MINT,WHITE);
            }
            shaft(p,8*s,0,21,14,true);
            p.post(8*s,14,21,31,QUARTZ_PILLAR);
            needle(p,8*s,30,21,2,12,TEAL,WHITE);
            p.post(10*s,17,19,30,AZURE);
            lancet(p,11*s,2,19,3,6,4,HONEY,RUBY);
            flambeau(p,s*7,1,24);
            griffin(p,s);
        }
        // Black reveal beyond the two supporters.
        p.box(-6,16,20,6,33,20,NIGHT);
        for(int x=-6;x<=6;x++){
            int a=Math.abs(x);
            int bottom=15+a+a*a/16;
            int top=35-a/2;
            for(int y=bottom;y<=top;y++){
                boolean border=y==top || y==bottom || a==6;
                p.put(x,y,22-a/4,border?GOLD:a%3==1?SKY:BLUE);
            }
        }
        for(int i=0;i<12;i++)ray(p,0,26,23,i*Math.PI/6,1,i%3==0?5:i%2==0?4:3,BRASS);
        p.post(0,17,23,32,GOLD);
        p.across(-4,26,23,4,GOLD);
        ring(p,0,26,24,2,GOLD);
        p.put(0,26,24,LIT);
    }

    private static void griffin(Stonework p,int s){
        int x=11*s;
        p.post(x,15,22,22,PALE);
        p.box(x-1,17,22,x+1,21,23,BOND);
        p.post(x,20,23,24,WHITE);
        p.box(x-1,23,23,x+1,25,24,PALE);
        p.put(x-s,24,25,NIGHT);
        p.put(x+s,26,23,WHITE);
        p.put(x-s*2,23,24,GOLD);
        p.put(x-s*2,22,24,BRASS);
        for(int k=0;k<4;k++){
            p.rib(x+s,18+k,23,x+s*(4-k),24+k*2,22,k%2==0?WHITE:PALE);
            p.rib(x+s,19+k,24,x+s*(4-k),22+k*2,23,k%2==1?BOND:WHITE);
        }
        p.rib(x-s,20,24,x-s*4,23,23,WHITE);
        p.rib(x-s,18,24,x-s*4,19,23,BOND);
        p.rib(x,17,23,x+s*3,15,23,PALE);
        p.put(x+s*3,16,23,GOLD);
        p.put(x-s*4,23,23,GOLD);
        p.put(x-s*4,19,23,GOLD);
    }

    private static void inside(Stonework p){
        for(int s:SIDES){
            for(int x=-12;x<=12;x++){
                p.put(x,11,s*10,DARK_OAK_FENCE);
                if(x%6==0)p.put(x,12,s*10,LANTERN);
            }
            for(int z=-10;z<=10;z++)
                p.put(12*s,11,z,DARK_OAK_FENCE);
            for(int z:new int[]{-8,0,8}){
                if(z!=0)shaft(p,s*12,0,z,10,false);
                shaft(p,s*12,10,z,15,true);
                p.post(s*12,25,z,30,STRIPPED_DARK_OAK_LOG);
                p.rib(s*12,23,z,0,36,z,DARK_OAK_LOG);
                p.rib(s*12,25,z,s*19,22,z,DARK_OAK_LOG);
                p.rib(s*12,27,z,0,36,z,GOLD);
            }
            readingRoom(p,s);
            for(int x:new int[]{-10,0,10}){
                if(x==0)continue;
                counter(p,x,s*12,s<0?SOUTH:NORTH,s<0?0:x<0?1:2);
            }
        }
        // Leave a straight line from the porch to both request boards.
        for(int s:SIDES){
            for(int z:new int[]{-12,12})counter(p,s*4,z,z<0?SOUTH:NORTH,z<0?3:4);
        }
        for(int i=0;i<10;i++){
            int z=-6-i;
            p.box(-18,1,z,-16,i,z,DARK_OAK_PLANKS);
            p.box(-18,i+1,z,-16,16,z,AIR);
            for(int x=-18;x<=-16;x++)p.stair(x,i+1,z,SPRUCE_STAIRS,NORTH);
            p.put(-15,i+1,z,DARK_OAK_LOG);
            p.put(-15,i+2,z,SPRUCE_FENCE);
            if(i%4==0)p.put(-15,i+3,z,LANTERN);
        }
        for(int z=-14;z<=10;z++){
            p.post(18,1,z,6,z%4==0?DARK_OAK_LOG:BOOKSHELF);
            p.put(18,7,z,DARK_OAK_PLANKS);
            if(z%4==0){
                p.put(17,3,z,SPRUCE_PLANKS);
                p.put(17,4,z,LANTERN);
            }
        }
        p.post(14,1,-3,5,STRIPPED_SPRUCE_LOG);
        p.post(14,1,3,5,STRIPPED_SPRUCE_LOG);
        p.along(14,5,-3,3,DARK_OAK_LOG);
        for(int s:SIDES){
            p.put(14,4,2*s,IRON_CHAIN);
            p.put(14,3,2*s,LANTERN);
        }
        p.put(16,1,0,CARTOGRAPHY_TABLE);
        for(int z:new int[]{-8,0,8}){
            p.across(-12,24,z,12,STRIPPED_DARK_OAK_LOG);
            p.post(0,24,z,36,IRON_CHAIN);
            panier(p,0,24,z,z==0?10:8);
            for(int s:SIDES)p.lamp(10*s,23,z,7,false);
        }
        // The two waiting rows turn towards the receptionists. Leave
        // their centre aisle, the brass compass and both boards clear.
        for(int s:SIDES){
            for(int i=0;i<3;i++)p.stair(-5-i,1,s*8,DARK_OAK_STAIRS,s>0?NORTH:SOUTH);
            for(int i=0;i<2;i++)p.stair((s<0?6:5)+i,1,s*8,DARK_OAK_STAIRS,s>0?NORTH:SOUTH);
        }
        for(int s:SIDES)for(int z:new int[]{-5,5}){
            p.put(s*6,1,z,SPRUCE_PLANKS);
            p.put(s*6,2,z,LANTERN);
            for(int i=7;i<=9;i++)
                p.stair(s*i,1,z,DARK_OAK_STAIRS,z>0?SOUTH:NORTH);
        }
    }

    // Each pair of desks corresponds to a pair of boats in the invoice.
    // Keep the north landing open and the eastern lookout at the glass.
    private static void readingRoom(Stonework p,int s){
        Block[] colours={CARPET.yellow(),CARPET.blue(),CARPET.green(),CARPET.orange(),CARPET.magenta(),CARPET.red()};
        for(int i=0;i<3;i++){
            int crew=i*2+(s<0?0:1);
            int u=(i-1)*(s>0?9:10),z=16*s;
            p.across(u-2,11,z,u+2,SPRUCE_PLANKS);
            p.put(u,11,z,CARTOGRAPHY_TABLE);
            p.put(u-1,12,z,colours[crew]);
            p.put(u+1,12,z,LANTERN);
            p.put(u+2,12,z,switch(crew){
                case 0 -> HONEY;
                case 1 -> CARPET.brown();
                case 2 -> POTTED_FERN;
                case 3 -> OAK_SLAB;
                case 4 -> CARPET.red();
                default -> FLOWER_POT;
            });
            for(int j=-1;j<=1;j++)p.stair(u+j,11,s*14,DARK_OAK_STAIRS,s>0?NORTH:SOUTH);
        }

        // The east gallery checks incoming cloth and bullion against the
        // copies. A clear through aisle stays between the shelves and rail.
        int z=s*6;
        p.along(18,11,z-2,z+2,DARK_OAK_PLANKS);
        p.put(18,11,z,s<0?LOOM:SMITHING_TABLE);
        p.put(18,12,z-1,s<0?CARPET.cyan():HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.put(18,12,z+1,s<0?CARPET.red():GRINDSTONE);
        for(int i=-1;i<=1;i++)p.stair(16,11,z+i,DARK_OAK_STAIRS,WEST);
        for(int k:new int[]{-2,2}){
            p.post(18,12,z+k,15,STRIPPED_DARK_OAK_LOG);
            p.put(18,14,z+k,BRASS);
        }
        p.along(18,15,z-1,z+1,SPRUCE_PLANKS);
        p.lamp(18,14,z,1,false);
        for(int j=-1;j<=1;j++)
            p.put(18,16,z+j,s<0?(j==0?WOOL.blue():WOOL.white()):(j==0?RAW_COPPER_BLOCK:IRON_BLOCK));
    }

    // A child's entry in the Ledger. Six boats, thirty blankets, one
    // lantern and one bell rope. The crews use their colours from the keep.
    private static void freight(Stonework p){
        Block[] sails={WOOL.yellow(),WOOL.blue(),WOOL.green(),WOOL.orange(),WOOL.magenta(),WOOL.red()};
        p.box(-9,15,18,9,34,18,INDIGO);
        p.across(-9,15,18,9,TEAL);
        p.across(-9,34,18,9,TEAL);
        for(int s:SIDES){
            p.post(9*s,15,18,34,TEAL);
            p.post(9*s,16,17,33,MINT);
            for(int row=0;row<3;row++){
                int y=16+row*6;
                Block sail=sails[2*row+(s<0?0:1)];
                p.put(s*9,y+2,17,LIT);
                p.put(s*9,y+3,17,GOLD);
                for(int i=3;i<=7;i++){
                    p.put(i*s,y,17,DARK_OAK_WOOD);
                    p.put(i*s,y+1,17,sail);
                    p.put(i*s,y-1,18,i%2==0?MINT:TEAL);
                }
                p.post(5*s,y+2,17,y+5,STRIPPED_OAK_LOG);
                p.put(5*s,y+5,17,GOLD);
                p.put(6*s,y+5,17,sail);
                for(int i=0;i<2;i++){
                    p.post(s*(4-i),y+2,17,y+4-i,sail);
                    p.post(s*(6+i),y+2,17,y+4-i,WOOL.white());
                }
                p.put(s*2,y+1,17,GOLD);
                p.put(s*2,y+2,17,BRASS);
                p.put(s*8,y+1,17,BRASS);
            }
        }
        p.across(-3,34,17,3,GOLD);
        p.across(-2,35,18,2,DARK_OAK_WOOD);
        p.box(-2,35,17,2,35,17,BRASS);
        p.box(-1,36,17,1,36,18,GOLD);
        p.along(0,34,16,18,LIT);
        p.lamp(0,33,16,17,false);
    }

    private static void counter(Stonework plan,int x,int z,Direction d,int desk){
        var p=plan.facade(x,0,z,d);
        Block shade=switch(desk){
            case 1->DYED_TERRACOTTA.red();
            case 2->MINT;
            case 4->BRASS;
            default -> BLUE;
        };
        p.across(-2,1,0,2,DARK_OAK_PLANKS);
        p.put(0,2,0,CARPET.blue());
        p.put(1,2,0,desk==1?GRINDSTONE:desk==2?POTTED_FERN:FLOWER_POT);
        p.put(-1,2,0,LANTERN);
        p.across(-2,5,0,2,DARK_OAK_LOG);
        for(int s:SIDES){
            p.post(2*s,1,0,5,DARK_OAK_LOG);
            p.put(2*s,4,1,GOLD);
            p.across(-2,6,s,2,shade);
            if(s==1)p.across(-2,6,0,2,shade);
        }
        p.put(0,5,1,GOLD);
        p.put(0,5,2,LIT);
        p.put(0,1,-4,switch(desk){
            case 1->SMITHING_TABLE;
            case 2->BREWING_STAND;
            default -> CARTOGRAPHY_TABLE;
        });
        p.post(2,1,-4,2,BARREL);
    }
}
