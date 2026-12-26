package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** West and east light have opposing colours. Behind the choir a real
 * fan of pipes bends round the apse. The open belfry rises above the
 * crossing, between the two long runs of lead roof. */
final class HighCovenant {
    private HighCovenant(){}
    private static final Block RED=CONCRETE.red();
    static final CivicPlan PLAN=new CivicPlan(HighCovenant::build);

    private static void build(Stonework p){
        for(int x=-23;x<=23;x++)for(int z=-54;z<=52;z++){
            int u=Math.abs(x);
            int a=Math.abs(Math.floorMod(z+3,6)-3);
            Block b=u<=2?RED:u==3?GOLD:((x+z)&1)==0?CALCITE:PALE;
            if(u==12 || u==21)b=LOW;
            if(u>13 && u<21 && Math.abs(u-17)+a<=3)b=tile(u,a);
            if(u==2 && z%4==0)b=LIT;
            p.put(x,0,z,b);
        }
        pitch(p,0,45,53,-55,16,20,BLUE,SKY);
        for(int s:SIDES){
            for(int w=14;w<=25;w++){
                int y=22+(25-w);
                p.along(s*w,y,-54,52,BLUE);
                p.along(s*w,y-1,-54,52,DARK);
                for(int z=-42;z<=42;z+=12)p.post(s*w,y,z,y+1,SKY);
            }
            var longWall=p.facade(s*23,0,0,s>0?EAST:WEST);
            longWall.box(-53,1,0,53,23,0,BOND);
            longWall.box(-54,23,-9,52,45,-9,PALE);
            longWall.box(-54,32,-9,53,33,-8,BOND);
            longWall.across(-54,44,-8,53,GOLD);
            longWall.across(-54,21,1,53,GOLD);
            longWall.box(-52,1,1,52,2,1,ASHLAR);
            for(int z=-48;z<=48;z+=12){
                Block glass=s<0?AZURE:RUBY;
                lancet(longWall,z,4,0,4,9,6,glass,s<0?WATERGLASS:HONEY);
                lancet(longWall,z,34,-9,4,5,4,glass,PEARL);
                mould(longWall,z,23,-10,6,6,10,WHITE);
                mould(longWall,z,1,-10,6,16,7,PALE);
                var side=p.facade(0,0,z,s>0?EAST:WEST);
                side.rib(-2,34,16,-2,31,19,PALE);
                if(Math.abs(z)<41){
                    side.stair(0,1,22,QUARTZ_STAIRS,EAST);
                    side.post(0,2,22,3,QUARTZ_PILLAR);
                    side.put(0,4,22,LIT);
                    side.put(0,5,22,END_ROD);
                    side.put(1,1,22,POTTED_AZURE_BLUET);
                    side.put(-1,1,22,POTTED_BLUE_ORCHID);
                }
            }
        }
        for(int z=-42;z<=42;z+=12)vault(p,z);
        for(int z=-36;z<=36;z+=12){
            if(z==0)continue;
            panier(p,0,49,z,24);
            p.post(0,49,z,63,IRON_CHAIN);
            for(int s:SIDES)p.rib(0,33,z,s*8,43,z,IRON_CHAIN);
        }
        endWall(p.facade(0,0,52,SOUTH),true);
        endWall(p.facade(0,0,-54,NORTH),false);
        for(int s:SIDES){
            for(int z:new int[]{-49,47}){
                int h=z>0?61:43;
                turret(p,s*20,0,z,6,h,z>0?24:21,true);
                if(z>0){
                    for(int d:SIDES){
                        p.post(s*20+d*4,4,z+5,h-3,QUARTZ_PILLAR);
                        needle(p,s*20+d*4,h-3,z+5,2,12,BLUE,PALE);
                    }
                    banner(p,s*20,29,54,3,19,BLUE);
                    lancet(p,s*20,39,53,3,10,6,DARK,GOLD);
                    p.across(s*20-3,36,54,s*20+3,BRASS);
                }
            }
        }
        crossing(p);
        choir(p);
    }

    private static Block tile(int u,int a){
        int d=Math.abs(u-17)+a;
        return d==3?MID:d==0?LIT:d==1?SKY:BOND;
    }

    private static void vault(Stonework p,int z){
        mould(p,0,1,z,13,28,21,PALE);
        mould(p,0,1,z+1,13,28,20,BOND);
        for(int s:SIDES){
            shaft(p,s*13,0,z,30,true);
            var a=p.facade(0,0,z,s>0?EAST:WEST);
            a.box(-1,1,23,1,25,25,PALE);
            a.post(0,1,26,23,BOND);
            a.box(-1,1,25,1,3,27,LOW);
            a.put(0,20,27,GOLD);
            needle(a,0,25,25,2,10,TEAL,WHITE);
            a.box(-1,25,14,1,47,15,BOND);
            needle(a,0,47,15,2,9,BLUE,BOND);
            // Paired flying buttresses, with an open arch below each.
            for(int k=0;k<=10;k++){
                int y=43-k;
                a.post(0,y-1,15+k,y+1,WHITE);
                a.post(0,y-5,15+k,y-4,PALE);
                if(k%2==0)a.post(0,y-4,15+k,y-1,DIORITE_WALL);
                if(k>7)a.post(0,25,15+k,y-5,MID);
            }
            var wall=p.facade(0,0,z,s>0?WEST:EAST);
            banner(wall,0,24,-11,2,12,Math.floorMod(z,24)==6?BLUE:RED);
            wall.lamp(0,10,-11,4,false);
            for(int d:SIDES)for(int k=0;k<=12;k++){
                int h=28+profile(k,13,21);
                int prev=28+profile(k+1,13,21);
                p.post(s*k,prev,z+d*(12-k)/2,h,WHITE);
            }
        }
        ring(p,0,41,z,3,GOLD);
        p.put(0,41,z,LIT);
    }

    private static void endWall(Stonework f,boolean front){
        for(int x=-23;x<=23;x++){
            int u=Math.abs(x);
            int top=u<=14?64-u*20/16:22+25-u;
            f.post(x,1,0,top,PALE);
            f.put(x,top,1,BOND);
            if(u<=14){
                f.post(x,47,1,top,BLUE);
                f.post(x,top,2,top+1,BOND);
                if(u%4==0)f.put(x,top+2,2,GOLD);
            }
        }
        if(front){
            arch(f,0,1,1,5,7,8,3,LOW,WHITE);
            mould(f,0,1,3,8,8,9,PALE);
            mould(f,0,1,4,9,8,11,BOND);
            for(int s:SIDES){
                arch(f,s*12,1,0,2,5,5,2,ASHLAR,BOND);
                f.post(s*9,1,4,20,QUARTZ_PILLAR);
                needle(f,s*9,20,4,2,9,TEAL,BOND);
                f.post(s*14,1,2,44,BOND);
                needle(f,s*14,44,2,2,21,TEAL,WHITE);
                f.post(s*13,19,1,46,QUARTZ_PILLAR);
            }
            for(int i=0;i<16;i++)ray(f,0,53,2,i*Math.PI/8,.5,i%2==0?6:3,GOLD);
            f.put(0,53,3,LIT);
            mast(f,0,65,0,9,false);
            f.across(-3,71,0,3,GOLD);
        }
        int y=front?33:35;
        wheel(f,0,y,0,12,12,true);
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;
            int x=(int)Math.round(8*Math.cos(a)),v=y+(int)Math.round(8*Math.sin(a));
            ring(f,x,v,1,2,PALE);
            f.put(x,v,0,AZURE);
            f.put(x,v+1,0,WATERGLASS);
            f.put(x,v-1,0,BLUE);
            f.put(x-1,v,0,AZURE);
            f.put(x+1,v,0,AZURE);
        }
        ring(f,0,y,2,12,WHITE);
        ring(f,0,y,2,5,GOLD);
        ring(f,0,y,2,4,AZURE);
        f.put(0,y,2,LIT);
    }

    private static void crossing(Stonework p){
        octagon(p,0,52,0,8,17,PALE);
        base(p,0,68,0,9,9,5,LOW);
        base(p,0,69,0,9,9,5,BOND);
        base(p,0,84,0,9,9,5,GOLD);
        for(Direction d:FACES){
            var a=p.facade(0,0,0,d);
            lancet(a,0,55,8,3,5,4,AZURE,HONEY);
            for(int u:SIDES){
                a.box(u*5-1,69,6,u*5+1,84,8,BOND);
                a.post(u*5,69,9,84,QUARTZ_PILLAR);
                needle(a,u*5,83,8,2,10,TEAL,WHITE);
            }
            mould(a,0,70,8,4,8,5,WHITE);
            a.across(-4,71,8,4,IRON_BARS);
            a.across(-4,72,8,4,GOLD);
            a.across(-4,82,7,4,DARK_OAK_LOG);
            a.post(0,77,7,82,IRON_CHAIN);
            for(int y=74;y<=78;y++)a.across(y==74?-3:-1,y,7,y==74?3:1,GOLD);
            a.put(0,73,7,LIT);
            a.put(0,73,8,WHITE);
            a.put(0,74,8,BELL);
        }
        needle(p,0,85,0,10,25,TEAL,MINT);
        p.post(0,85,0,115,GOLD);
        p.across(-2,113,0,2,GOLD);
        p.put(0,116,0,LIT);
    }

    private static void choir(Stonework p){
        for(int z=-32;z<=43;z+=5)for(int s:SIDES){
            for(int i=4;i<=11;i++){
                p.stair(i*s,1,z,DARK_OAK_STAIRS,SOUTH);
                p.put(i*s,1,z+1,DARK_OAK_SLAB);
            }
            p.put(12*s,1,z,OathholdStreetscape.trapdoor(DARK_OAK_TRAPDOOR,s>0?EAST:WEST,true));
            p.put(3*s,1,z,OathholdStreetscape.trapdoor(DARK_OAK_TRAPDOOR,s>0?WEST:EAST,true));
        }
        p.box(-11,1,-53,11,1,-38,PALE);
        p.box(-9,2,-53,9,2,-41,WHITE);
        for(int x=-10;x<=10;x++)p.stair(x,1,-37,QUARTZ_STAIRS,NORTH);
        for(int x=-8;x<=8;x++)p.stair(x,2,-40,QUARTZ_STAIRS,NORTH);
        // Raised organ case, pipes grouped in inverted fans either side.
        p.box(-12,3,-53,12,7,-50,DARK_OAK_PLANKS);
        p.box(-12,8,-53,12,8,-49,GOLD);
        for(int x=-12;x<=12;x++){
            int h=16+Math.abs(Math.abs(x)-5)*2;
            p.post(x,9,-53,h,DARK_OAK_LOG);
            p.put(x,9,-52,LIT);
            p.put(x,h,-52,GOLD);
        }
        for(int x=-12;x<=12;x++){
            int d=Math.abs(Math.abs(x)-5);
            int z=-50+d/3;
            int h=14+d*2;
            p.post(x,9,z,h,x%2==0?GOLD:COPPER);
            if(x%2==0)p.post(x,10,z+1,h-2,QUARTZ_PILLAR);
            p.put(x,h,z,GOLD);
            p.put(x,h-1,z+1,DARK);
            if(x%3==1 || x%3==-1)p.put(x,9,z+1,LIT);
            p.put(x,11,z+1,IRON_BARS);
            if(x%4==0){
                p.post(x,3,z+3,9,DARK_OAK_LOG);
                p.put(x,10,z+3,LANTERN);
            }
        }
        // Two keyboards, alternating white and dark keys above the footwork.
        p.box(-6,3,-47,6,5,-46,DARK_OAK_PLANKS);
        for(int x=-5;x<=5;x++){
            p.put(x,6,-46,x%3==0?NIGHT:WHITE);
            p.put(x,5,-45,x%2!=0?NIGHT:BOND);
        }
        p.box(-3,3,-45,3,4,-44,BOND);
        p.across(-3,5,-44,3,GOLD);
        p.put(0,4,-43,GOLD);
        p.put(0,5,-43,LIT);
        for(int s:SIDES){
            p.put(s*3,6,-44,END_ROD);
            p.put(s*3,7,-44,LIT);
            p.put(s*3,8,-44,TORCH);
            StoneVigil.statuette(p,s*9,2,-43,SOUTH);
        }
    }
}
