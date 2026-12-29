package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The west keep. The four standards represent a wall, two crossed
 * blades, the halberd, and the marshal's rallying sun. */
final class OrderKeep {
    private OrderKeep(){}
    static final Block MAROON=DYED_TERRACOTTA.red(),ROOF=RED_NETHER_BRICKS;
    static final CivicPlan PLAN=new CivicPlan(OrderKeep::build);

    private static void build(Stonework p){
        for(int x=-35;x<=35;x++)for(int z=-38;z<=37;z++){
            boolean aisle=Math.abs(x)<=4 || Math.abs(z-14)<=2;
            p.put(x,0,z,aisle?Math.abs(x)==4?BRASS:ASHLAR:SPRUCE_PLANKS);
            if(Math.abs(x)>16 || z<=-20 || z>=29)p.put(x,9,z,DARK_OAK_PLANKS);
        }
        for(int s:SIDES){
            var a=p.facade(35*s,0,0,s==1?EAST:WEST);
            a.box(-37,1,-1,37,20,0,ASHLAR);
            a.across(-37,9,1,37,LOW);
            a.across(-37,10,1,37,BRASS);
            for(int k=-24;k<=24;k+=12){
                for(int y:new int[]{2,11}){
                    a.box(k-2,y,-1,k+2,y+6,-1,AIR);
                    lancet(a,k,y,0,3,4,3,HONEY,FIREGLASS);
                }
                shaft(a,k+6,0,2,17,false);
                needle(a,k+6,17,2,2,10,ROOF,DARK);
            }
            a.across(-37,19,1,37,MID);
            a.across(-37,20,1,37,DARK);
            if(s>0){
                a.box(-17,1,-1,-11,7,3,AIR);
                arch(a,-14,1,1,3,4,3,3,PALE,LOW);
            }
            a.box(-34,20,-16,34,32,-15,PALE);
            for(int w=16;w<=37;w++){
                int h=21+(37-w)*8/21;
                p.along(s*w,h,-39,38,ROOF);
                p.along(s*w,h-1,-39,38,DARK);
                for(int z=-36;z<=36;z+=12)p.post(s*w,h,z,h+1,BRASS);
            }
            for(int k=-30;k<=30;k+=12)lancet(a,k,24,-15,3,4,3,RUBY,HONEY);
        }
        pitch(p,0,32,40,-40,21,19,ROOF,DARK);
        for(int x=-35;x<=35;x++){
            int u=Math.abs(x);
            int top=u<=20?51-u*19/21:20+(37-u)*8/21;
            p.box(x,1,-38,x,top,-37,ASHLAR);
            p.box(x,1,36,x,top,37,u<=17?PALE:ASHLAR);
        }
        wall(p);
        furnish(p);
        SplitRail.furnish(p);
        watchBenches(p);
        for(int s:SIDES)service(p,s);
        yard(p);
    }

    private static void standard(Stonework p,int x,int y,int z,int clan){
        Block cloth=switch(clan){case 0->BLUE;case 1->MAROON;case 2->TEAL;default->NIGHT;};
        for(int i=-4;i<=4;i++)p.post(x+i,y-16+Math.abs(i),z,y,Math.abs(i)==4?BRASS:cloth);
        p.across(x-5,y+1,z,x+5,DARK_OAK_LOG);
        for(int t:SIDES){
            p.put(x+5*t,y+1,z+1,GOLD);
            p.lamp(x+5*t,y,z,4,false);
        }
        var a=p.facade(x,y-6,z+1,SOUTH);
        switch(clan){
            case 0 -> {
                for(int i=-3;i<=3;i++){
                    if(i!=0)a.post(i,-2,0,i%3==0?3:1,GOLD);
                    else a.put(0,1,0,LIT);
                }
            }
            case 1 -> {
                for(int s:SIDES){
                    a.rib(s*3,-3,0,s*-3,3,0,WHITE);
                    a.rib(3*s,-1,0,s,-3,0,GOLD);
                }
            }
            case 2 -> {
                a.post(0,-5,0,4,GOLD);
                a.rib(0,1,0,3,3,0,BOND);
                a.post(-2,0,0,2,WHITE);
                a.put(-1,1,0,GOLD);
            }
            default -> {
                for(int s=0;s<8;s++)ray(a,0,0,0,s*Math.PI/4,1,s%2==0?3:2,GOLD);
                a.put(0,0,0,LIT);
            }
        }
    }

    private static void wall(Stonework p){
        for(int z:new int[]{-35,34})for(int s:SIDES){
            int x=33*s;
            int h=z==34?40:49;
            turret(p,x,0,z,6,h,16,false);
            needle(p,x,h,z,8,18,ROOF,DARK);
            for(int i:SIDES){
                p.post(x+i*4,1,z+5,h-1,MID);
                p.post(x+i*4,3,z+6,h-4,PALE);
                needle(p,x+i*4,h-2,z+5,2,9,DARK,BRASS);
            }
            mast(p,x,h+19,z,5,true);
        }
        for(int s:SIDES){
            for(int u:new int[]{10,25}){
                int x=u*s;
                shaft(p,x,0,38,23,false);
                shaft(p,x,0,41,23,true);
                needle(p,x,22,39,4,18,ROOF,MID);
            }
            StoneVigil.guardian(p,14*s,0,48,SOUTH);
            standard(p,32*s,32,42,s<0?0:3);
            standard(p,17*s,23,41,s<0?1:2);
            for(int i=0;i<4;i++){
                var f=p.facade(0,0,-38,NORTH);
                int x=(i*8+3)*s;
                for(int y:new int[]{2,12}){
                    f.box(x-2,y,-1,x+2,y+6,-1,AIR);
                    lancet(f,x,y,0,3,4,3,FIREGLASS,HONEY);
                }
            }
        }
        arch(p,0,1,37,6,4,4,2,LOW,DARK);
        for(int y:new int[]{9,15}){
            p.across(-9,y,38,9,MID);
            p.across(-9,y,39,9,GOLD);
        }
        for(int i=-2;i<=2;i++)p.post(3*i,9,38,14,QUARTZ_PILLAR);
        for(int i=-7;i<=7;i++){
            int h=44-Math.abs(i);
            p.post(i,17,38,h,MAROON);
            p.put(i,h+1,38,GOLD);
        }
        // A great pointed shield in front of two white blades.
        for(int s:SIDES){
            p.rib(s*11,18,39,-s*11,40,39,GOLD);
            p.rib(s*11,19,39,-s*11,41,39,WHITE);
            p.rib(s*6,18,39,s*11,23,39,GOLD);
        }
        for(int i=-8;i<=8;i++)for(int y=20+Math.abs(i);y<=36-Math.abs(i)/3;y++){
            boolean rim=Math.abs(i)==8 || y==20+Math.abs(i) || y==36-Math.abs(i)/3;
            p.put(i,y,41-Math.abs(i)/4,rim?GOLD:DARK);
        }
        for(int k=0;k<12;k++)ray(p,0,30,42,k*Math.PI/6,1,k%3==0?5:3,GOLD);
        ring(p,0,30,42,2,LIT);
        p.put(0,30,42,GOLD);
        for(int h:new int[]{24,29,34})p.along(0,h,39,40,BRASS);
    }

    private static void furnish(Stonework p){
        for(int z=-30;z<=30;z+=12){
            for(int s:SIDES){
                shaft(p,s*16,0,z,9,false);
                shaft(p,s*16,9,z,18,true);
                p.post(s*16,27,z,35,STRIPPED_DARK_OAK_LOG);
                p.rib(s*16,29,z,0,47,z,DARK_OAK_LOG);
                p.rib(s*16,22,z,s*8,33,z,DARK_OAK_LOG);
                p.rib(0,33,z,0,47,z,IRON_CHAIN);
                p.rib(s*16,18,z,s*22,21,z,SPRUCE_LOG);
                p.across(s<0?-34:17,19,z,s<0?-17:34,DARK_OAK_LOG);
                p.lamp(s*26,18,z,5,false);
                p.lamp(s*29,8,z,4,false);
                var flank=p.facade(0,0,z,s>0?WEST:EAST);
                banner(flank,0,24,-14,2,13,Math.floorMod(z,24)==6?MAROON:NIGHT);
                flank.post(0,10,-13,12,GOLD);
                flank.put(0,9,-13,LIT);
                flank.put(0,8,-13,MID);
                p.put(s*16,29,z+1,LIT);
                p.put(s*16,29,z-1,LIT);
            }
            p.across(-16,32,z,16,DARK_OAK_LOG);
            panier(p,0,32,z,19);
            for(int i:SIDES){
                p.post(i*9,13,z,31,IRON_CHAIN);
                p.put(i*9,16,z,GOLD);
                panier(p,i*9,14,z,6);
            }
        }
        for(int z=-35;z<=37;z++){
            for(int x=-3;x<=3;x++){
                boolean rim=Math.abs(x)==3;
                Block stone=rim?(Math.floorMod(z,7)==2?LIT:BRASS):
                    (x==0 && z%6==0?GOLD:MAROON);
                p.put(x,0,z,stone);
            }
        }
        for(int s:SIDES)for(int z=-25;z<=24;z+=7){
            p.put(7*s,0,z,LIT);
            p.put(25*s,0,z,LIT);
            if(Math.abs(z)>11)p.put(s*20,9,z,LIT);
            p.put(s*29,9,z,LIT);
        }
        for(int x=-28;x<=12;x+=8){
            for(int y:new int[]{0,9}){
                // Recess the western bunk into the foot of the old turret.
                p.box(x-1,y+1,-33,x+1,y+3,-28,AIR);
                p.box(x-1,y,-33,x+1,y,-28,SPRUCE_PLANKS);
                p.box(x-2,y+1,-36,x+2,y+4,-35,SPRUCE_PLANKS);
                p.post(x-2,y+1,-34,y+5,DARK_OAK_LOG);
                p.post(x+2,y+1,-34,y+5,DARK_OAK_LOG);
                p.across(x-2,y+5,-34,x+2,DARK_OAK_LOG);
                p.put(x,y+4,-34,LANTERN);
                p.put(x+2,y+1,-30,BARREL);
                p.put(x-1,y+1,-20,ANVIL);
                p.put(x-2,y+1,-30,CRAFTING_TABLE);
            }
        }
        for(int s:SIDES){
            for(int i=0;i<3;i++){
                int x=(8+i*8)*s;
                for(int h:new int[]{4,13}){
                    p.along(x,h,-37,-34,STRIPPED_DARK_OAK_LOG);
                    p.put(x,h,-33,LIT);
                }
                p.put(x,9,-25,LIT);
            }
        }
        for(int s:SIDES){
            // Recovered jousting rails in the gallery, short staves in four bindings.
            for(int i=0;i<4;i++){
                int x=31*s;
                p.along(x,10,-25+i*9,-20+i*9,OAK_LOG);
                p.along(x,11,-25+i*9,-21+i*9,STRIPPED_OAK_WOOD);
                p.put(x,11,-24+i*9,IRON_BLOCK);
            }
            for(int z=-19;z<=28;z++){
                p.put(s*17,10,z,DARK_OAK_FENCE);
                if(z%7==0)p.put(s*17,11,z,LANTERN);
            }
            for(int i=0;i<9;i++){
                int z=9-i;
                for(int k=21;k<=25;k++){
                    p.post(s*k,1,z,i,DARK_OAK_PLANKS);
                    p.post(s*k,i+1,z,13,AIR);
                    p.stair(s*k,i+1,z,SPRUCE_STAIRS,NORTH);
                }
            }
            for(int j=0;j<4;j++){
                int z=-13+8*j;
                int x=9*s;
                supper(p,x,z,j);
                int u=30*s;
                p.box(u-1,1,z-3,u+1,1,z-1,SPRUCE_PLANKS);
                p.put(u,2,z-2,SMITHING_TABLE);
                p.put(u,2,z-3,GRINDSTONE);
                p.put(u,2,z-1,LANTERN);
            }
            for(int floor:new int[]{0,9})for(int i=0;i<5;i++){
                int x=(19+i*2)*s;
                p.post(x,floor+1,27,floor+5,STRIPPED_DARK_OAK_LOG);
                p.post(x,floor+2,26,floor+4,IRON_BARS);
                p.put(x,floor+4,25,i%2==0?GOLD:IRON_BLOCK);
                p.put(x,floor+5,26,END_ROD);
            }
        }
    }

    // Each order eats at a pair of tables. Tara serves the west first.
    // Bay's two half-filled bowls are waiting at the other end of the hall.
    private static void supper(Stonework p,int x,int z,int order){
        Block trim=switch(order){
            case 0 -> CARPET.blue();
            case 1 -> CARPET.red();
            case 2 -> CARPET.cyan();
            default -> CARPET.black();
        };
        p.along(x,1,z-3,z+3,SPRUCE_PLANKS);
        for(int s:SIDES){
            p.put(x,1,z+s*3,STRIPPED_DARK_OAK_WOOD);
            p.put(x,2,z+s*3,trim);
            for(int i=1;i<=2;i++){
                p.stair(x+2*s,1,z-i,DARK_OAK_STAIRS,s<0?WEST:EAST);
                p.stair(x+2*s,1,z+i,DARK_OAK_STAIRS,s<0?WEST:EAST);
            }
            p.put(x,2,z+s*2,x<0 || order==0?FLOWER_POT:HEAVY_WEIGHTED_PRESSURE_PLATE);
            p.put(x,2,z+s,order%2==0?trim:HEAVY_WEIGHTED_PRESSURE_PLATE);
        }
        p.put(x,2,z,LANTERN);
    }

    // The next watch takes over the same equipment upstairs. Leave the
    // line at -21 open, along with both conversation and work approaches.
    private static void watchBenches(Stonework p){
        int[] station={-27,-17,-10,-2,8,13};
        Block[] early={LANTERN,CARPET.brown(),CARPET.white(),FLOWER_POT,CARPET.magenta(),FLOWER_POT};
        Block[] late={BELL,CARPET.pink(),CARPET.white(),CARPET.orange(),CARPET.red(),FLOWER_POT};
        for(int i=0;i<station.length;i++){
            int x=station[i];
            for(int y:new int[]{1,10}){
                for(int z=-23;z<=-22;z++)p.stair(x+2,y,z,SPRUCE_STAIRS,EAST);
                p.put(x,y,-23,switch(i){
                    case 0,3 -> CRAFTING_TABLE;
                    case 1 -> CARTOGRAPHY_TABLE;
                    case 2,4 -> LOOM;
                    default -> y==1?SMOKER:CARTOGRAPHY_TABLE;
                });
                p.put(x,y,-22,STRIPPED_SPRUCE_WOOD);
                p.put(x,y+1,-22,y==1?early[i]:late[i]);
            }
        }
        for(int z=-23;z<=-22;z++){
            p.stair(25,1,z,SPRUCE_STAIRS,EAST);
            p.put(23,1,z,z==-23?FLETCHING_TABLE:CRAFTING_TABLE);
        }
        p.put(23,2,-22,LANTERN);
    }

    // At the south door a late watch can stop on the way in. Return a
    // blade to the east counter or bring a bowl to the west kitchen.
    private static void service(Stonework p,int s){
        int counter=s*8,back=s*12;
        boolean forge=s>0;
        Block colour=forge?MAROON:BLUE;
        for(int z:new int[]{22,27}){
            for(int x:new int[]{counter,back}){
                p.post(x,1,z,5,DARK_OAK_LOG);
                p.put(x,4,z,BRASS);
            }
        }
        for(int x=8;x<=12;x++){
            p.along(x*s,6,22,27,x==8 || x==12?STRIPPED_DARK_OAK_LOG:SPRUCE_PLANKS);
            p.along(x*s,7,22,27,x%2==0?colour:WHITE);
        }
        p.along(counter,5,22,27,colour);
        for(int z:new int[]{23,26})p.lamp(10*s,5,z,1,false);
        p.along(counter,1,23,26,STRIPPED_SPRUCE_WOOD);
        p.put(counter,1,23,forge?SMITHING_TABLE:CRAFTING_TABLE);
        p.put(counter,1,26,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        p.put(counter,2,24,forge?GRINDSTONE:FLOWER_POT);
        p.put(counter,2,25,forge?CARPET.red():HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.put(back,1,23,forge?ANVIL:HAY_BLOCK);
        p.put(back,1,24,(forge?BLAST_FURNACE:SMOKER).defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING,forge?WEST:EAST));
        p.post(back,2,24,7,forge?DEEPSLATE_BRICKS:BRICKS);
        p.put(back,8,24,IRON_BARS);
        p.put(back,1,25,forge?SMITHING_TABLE:CRAFTING_TABLE);
        p.put(back,1,26,SPRUCE_PLANKS);
        p.put(back,2,26,forge?LANTERN:FLOWER_POT);
    }

    private static void yard(Stonework p){
        for(int x=40;x<=78;x++)for(int z=-47;z<=77;z++){
            int a=Math.abs(x-58),b=Math.abs(z-42);
            int r=(int)Math.round(Math.hypot(a,b));
            Block tile=r<19?SANDSTONE:z<14?COARSE_DIRT:ASHLAR;
            if(r==18 || r==11)tile=DARK;
            if(r==17 || r==12 || r==4)tile=BRASS;
            if(r==16 && (a<2 || b<2 || a==b))tile=GOLD;
            if(r<4)tile=(x+z)%2==0?MAROON:ROOF;
            if(r>=5 && r<11 && (a==0 || b==0 || a==b))tile=MAROON;
            if(r>=19 && a<=4)tile=a==4?LOW:PALE;
            if(x==77 || z==76)tile=LOW;
            p.put(x,0,z,tile);
        }
        for(int z=-47;z<=74;z++){
            if(Math.abs(42-z)>4 && Math.abs(14-z)>3)p.put(78,1,z,STONE_BRICK_WALL);
            if(z%12==0){
                p.post(78,1,z,2,ASHLAR);
                p.put(78,3,z,LANTERN);
            }
        }
        // Recessed straw butts and pairs of targets. Each aisle has
        // a dark shooting line set twenty paces from the straw.
        p.box(42,1,-46,76,6,-45,LOW);
        for(int x=43;x<=75;x+=8){
            p.post(x,1,-44,7,STRIPPED_OAK_LOG);
            p.put(x,8,-44,LANTERN);
        }
        p.box(42,7,-46,76,7,-43,SPRUCE_PLANKS);
        for(int i=0;i<4;i++){
            int x=47+8*i;
            p.box(x-2,1,-44,x+2,4,-43,HAY_BLOCK);
            p.across(x-2,5,-43,x+2,i%2==0?MAROON:BLUE);
            for(int s:SIDES)p.put(x+s,2,-42,TARGET);
            p.across(x-3,0,-22,x+3,DARK);
            p.put(x,0,-22,GOLD);
            p.put(x+2,1,-16,FLETCHING_TABLE);
            p.put(x+3,1,-16,BARREL);
        }
        // Twin lists with a broken fence at either end and a clear
        // crossing behind the gate into the armoury.
        for(int x:new int[]{47,70}){
            for(int z=-11;z<=9;z++){
                p.put(x,1,z,DARK_OAK_FENCE);
                p.put(x,2,z,Math.floorMod(z,4)<2?WOOL.yellow():WOOL.red());
                for(int s:SIDES){
                    p.put(x+s*2,0,z,SAND);
                    p.put(x+s*3,0,z,SAND);
                }
            }
            for(int z:new int[]{-11,9}){
                p.post(x,1,z,5,DARK_OAK_LOG);
                mast(p,x,5,z,4,true);
            }
        }
        for(int x:new int[]{43,73})for(int z:new int[]{20,62}){
            p.box(x-1,1,z-1,x+1,1,z+1,LOW);
            p.post(x,2,z,5,CHISELED_STONE_BRICKS);
            flambeau(p,x,6,z);
            for(int s:SIDES){
                p.stair(x+s,2,z,STONE_BRICK_STAIRS,s>0?WEST:EAST);
                p.stair(x,2,z+s,STONE_BRICK_STAIRS,s>0?NORTH:SOUTH);
            }
        }
        // A covered gallery for the judges. Sitters face the sparring disc.
        for(int side:SIDES){
            int x=58+10*side;
            for(int j=0;j<3;j++){
                p.box(x-5,1,67+j*2,x+5,1+j,68+j*2,SPRUCE_PLANKS);
                for(int u=-5;u<=5;u++)
                    p.stair(x+u,1+j,67+j*2,DARK_OAK_STAIRS,SOUTH);
            }
            for(int k:SIDES)for(int z:new int[]{66,73}){
                p.post(x+6*k,1,z,10,DARK_OAK_LOG);
                p.put(x+6*k,8,z,GOLD);
            }
            p.box(x-6,10,65,x+6,10,74,SPRUCE_PLANKS);
            for(int j=-5;j<=5;j++){
                int h=16-Math.abs(j);
                p.across(x-7,h,70+j,x+7,j%3==0?GOLD:ROOF);
                p.across(x-7,h-1,70+j,x+7,STRIPPED_DARK_OAK_LOG);
            }
            for(int u=-5;u<=5;u++){
                p.put(x+u,9-Math.abs(u)%3,65,WOOL.red());
                p.post(x+u,10-Math.abs(u)%3,65,10,MAROON);
            }
            for(int s:SIDES)p.lamp(x+3*s,9,69,3,false);
        }
    }
}
