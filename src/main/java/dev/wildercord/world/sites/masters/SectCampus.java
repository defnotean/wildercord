package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** A working academy between the foot of the mountain and its trial.
 * -Z is the public road and +Z is the high stair. A clear central avenue
 * lets the school's silhouette tower above the teaching buildings. */
final class SectCampus extends GreatCourt {
    private final SectSilk silk;
    private final String house;

    private SectCampus(SchoolPlan.Drawing land,String house,SectSilk silk){
        super(land,new SchoolPlan.Stone(STONE,STONE_BRICKS,CHISELED_STONE_BRICKS,
            silk.flagstone(),STONE_BRICK_STAIRS,silk.light(),silk.thread()));
        this.silk=silk;
        this.house=house;
    }

    static void build(SchoolPlan.Drawing land,String house){
        var c=new SectCampus(land,house,SectSilk.of(house));
        c.square();
        c.platform();
        c.terrace();
        c.courtyard();
        c.pond();
        // Open the stone beds along the gardeners' path. Keep the curb
        // on either side of each cut and clear two exits from the jetty.
        for(int s:SIDES){
            c.p.across(s*21-1,1,-23,s*21+1,AIR);
            c.p.along(s*24,1,-27,-23,AIR);
            for(int xx=19;xx<=23;xx++)for(int zz=-25;zz<=-24;zz++){
                if(xx==20 && zz==-25)continue;
                c.p.put(xx*s,1,zz,xx%3==0?AZURE_BLUET:xx%2==0?FERN:ALLIUM);
            }
            c.p.along(s*33,1,-27,-23,AIR);
        }
        MountainGate.draw(c.p,c.silk);
        StudyHalls.draw(c.p,c.silk,house);
        SectGrounds.extend(land,c.silk);
    }

    private void square(){
        for(int z=-31;z<=31;z++)for(int x=-81;x<=81;x++){
            int d=Math.abs(x);
            if(z< -21 && d<8)continue;
            if(d+Math.abs(z)>106)continue;
            int n=grain(x,0,z);
            boolean rim=z==31 || z==-31 || d==81;
            Block block=silk.flagstone();
            if(d>40 || z< -19 || z>28)block=n<14?ANDESITE:STONE_BRICKS;
            if(d==40 || z== -16 || z==28)block=POLISHED_ANDESITE;
            if(d<=39 && z>=-15 && z<=27){
                if(d%6==1 && (z+5)%7==0)block=CHISELED_STONE_BRICKS;
                if(d==8)block=stone.wall();
                if(d==9 && z%3!=0)block=silk.thread();
                if(d<=7 && z%6==0)block=POLISHED_ANDESITE;
            }
            if(z>=28 && d<=6)block=d==6?STONE_BRICKS:silk.flagstone();
            land.floor(x,0,z,rim?stone.edge():block);
            if(z< -22 && d>16 && d<=41 && d%13!=0 && z> -31)
                p.put(x,0,z,MOSS_BLOCK);
        }
        // The school's woven crest, repeated in a large mosaic in the avenue.
        for(int x=-11;x<=11;x++)for(int j=-11;j<=11;j++){
            double r=Math.hypot(x,j);
            if(r>11.1)continue;
            int z=3+j;
            var b=r>10.25?silk.thread():r>9.5?silk.paint():r>8.9?POLISHED_ANDESITE:silk.flagstone();
            if(x>=-6 && x<=6 && j>=-6 && j<=6 && silk.stitch((x+6)/2,(6-j)/2))
                b=(x==0 && j==0)?silk.light():silk.paint();
            if(Math.abs(x)+Math.abs(j)==11 && r>10)b=silk.light();
            p.put(x,0,z,b);
        }
        // Every student has a mark. The classroom repeats these rows.
        for(int x=-34;x<=-16;x+=6)for(int z=-5;z<=9;z+=7){
            p.frame(x-2,0,z-2,x+2,z+2,STONE_BRICKS);
            for(int side:SIDES)p.put(x+side,0,z,silk.paint());
            p.put(x,0,z+1,CHISELED_STONE_BRICKS);
            p.put(x,0,z-2,silk.light());
        }
        for(int side:SIDES){
            for(int x=9;x<=79;x++){
                if(x<26 || x>38){
                    p.put(side*x,1,30,QUARTZ_SLAB);
                    if(x%4==0){
                        p.post(side*x,1,30,2,CHISELED_QUARTZ_BLOCK);
                        p.put(side*x,3,30,LANTERN);
                    }
                }
            }
            for(int z=-27;z<=28;z++)p.post(80*side,1,z,2,STONE_BRICKS);
            for(int x=39;x<=79;x++)p.put(x*side,1,-29,STONE_BRICK_WALL);
        }
    }

    private void platform(){
        // The platform is one step high and open in all four directions.
        int cx=23,cz=5;
        for(int u=-10;u<=10;u++)for(int v=-10;v<=10;v++){
            int x=cx+u,z=cz+v;
            int d=Math.max(Math.abs(u),Math.abs(v));
            int k=Math.abs(u)+Math.abs(v);
            if(k>16)continue;
            boolean edge=d==10 || k==16;
            Block b=edge?silk.lacquer():d==9 || k==15?silk.paint():BIRCH_PLANKS;
            if(d==7 || k==12)b=STRIPPED_OAK_LOG;
            if(d<=5 && (v==0 || v==1))b=silk.silk();
            if(Math.abs(u)==6 && v==0)b=silk.thread();
            p.put(x,1,z,b);
            if(!edge)continue;
            if(Math.min(Math.abs(u),Math.abs(v))<=2){
                p.stair(x,1,z,SPRUCE_STAIRS,Math.abs(u)==10?(u<0?EAST:WEST):(v<0?NORTH:SOUTH));
            }else if(Math.abs(u)==6 || Math.abs(v)==6 || k==13){
                p.post(x,2,z,3,silk.lacquer());
                p.put(x,4,z,silk.thread());
                if(k==16)p.put(x,5,z,LANTERN);
            }else p.put(x,2,z,DARK_OAK_FENCE);
        }
        for(int x:new int[]{20,27})for(int z:new int[]{4,7})p.put(x,1,z,CHISELED_QUARTZ_BLOCK);
        for(int x:new int[]{12,34})for(int z:new int[]{-6,16})incense(x,z);
    }

    private void incense(int x,int z){
        for(int s:SIDES){
            p.post(x+s,1,z,2,CHISELED_POLISHED_BLACKSTONE);
            p.post(x,1,z+s,2,CHISELED_POLISHED_BLACKSTONE);
            p.put(x+s,3,z,BRASS);
            p.put(x,3,z+s,BRASS);
        }
        p.put(x,1,z,NIGHT);
        p.put(x,2,z,silk.light());
        p.put(x,3,z,house.equals("hollow") || house.equals("rime")?SOUL_CAMPFIRE:CAMPFIRE);
    }

    /** The angler slips behind the gate, to a short timber jetty on
     * the east pond. Water is boxed in even when the approach is steep. */
    private void pond(){
        for(int x=24;x<=33;x++)for(int z=-30;z<=-23;z++){
            int edge=Math.min(Math.min(x-24,33-x),Math.min(z+30,-23-z));
            boolean corner=(x==25 || x==32) && (z== -29 || z== -24);
            if(edge==0 || corner){
                land.floor(x,0,z,STONE_BRICKS);
                p.put(x,-1,z,STONE_BRICKS);
                if(z==-30 && x%3==0){
                    p.put(x,1,z,CHISELED_STONE_BRICKS);
                    p.put(x,2,z,LANTERN);
                }
            }else{
                land.floor(x,-2,z,(x+z)%4==0?SEA_LANTERN:PRISMARINE);
                p.put(x,-1,z,WATER);
                p.put(x,0,z,WATER);
                if(z== -28 && (x==27 || x==31))p.put(x,1,z,LILY_PAD);
            }
        }
        p.box(27,0,-24,30,0,-22,SPRUCE_PLANKS);
        for(int x:new int[]{27,30})p.put(x,0,-24,STRIPPED_SPRUCE_LOG);
    }

    private void terrace(){
        // Watching gallery with a drum, suspended bells and a side entrance
        // to the high stair. A pair of pupils can rest beside each column.
        for(int side:SIDES){
            var v=p.at(25*side,0,25,NORTH);
            for(int x=-12;x<=12;x+=6){
                v.post(x,1,3,8,silk.lacquer());
                v.put(x,1,3,CHISELED_QUARTZ_BLOCK);
                v.post(x,1,-3,8,silk.lacquer());
                v.put(x,1,-3,CHISELED_QUARTZ_BLOCK);
                v.put(x,6,-3,silk.thread());
                v.lamp(x,5,-4,1,false);
                v.post(x,6,-4,8,WOOD);
            }
            v.across(-13,7,-3,13,WOOD);
            v.across(-13,7,3,13,WOOD);
            v.frame(-13,8,-4,13,4,silk.lacquer());
            roof(v,0,10,0,15,6,4,silk.tile(),WOOD,silk.thread());
            gable(v,0,11,-6,6,6,3,silk.lacquer(),silk.tile(),silk.thread());
            for(int x=-10;x<=10;x+=7){
                v.across(x,1,2,x+3,DARK_OAK_SLAB);
                v.across(x,2,3,x+3,DARK_OAK_TRAPDOOR);
            }
            int x=side*13;
            p.box(x-1,1,25,x+1,1,27,WOOD);
            for(int s:SIDES){
                p.post(x+2*s,1,26,6,silk.lacquer());
                p.put(x+2*s,2,26,silk.thread());
            }
            p.across(x-2,6,26,x+2,WOOD);
            if(side>0){
                p.put(x,5,26,IRON_CHAIN);
                p.post(x,3,26,4,silk.thread());
                p.box(x-1,2,25,x+1,2,27,BRASS);
                p.put(x,1,26,silk.light());
            }else{
                p.box(x-1,2,25,x+1,4,27,silk.lacquer());
                p.box(x-1,2,25,x+1,4,25,BONE_BLOCK);
                p.put(x,3,25,silk.paint());
                p.post(x-2,3,24,4,DARK_OAK_FENCE);
            }
        }
    }

    private void courtyard(){
        for(int side:SIDES){
            // Wooden striking posts and racks of practice swords.
            for(int z:new int[]{-6,0,6,12}){
                int x=side*38;
                p.put(x,1,z,CHISELED_STONE_BRICKS);
                p.post(x,2,z,4,STRIPPED_SPRUCE_LOG);
                p.along(x,3,z-1,z+1,STRIPPED_OAK_LOG);
                p.put(x,3,z,HAY_BLOCK);
                p.put(x,4,z,TARGET);
                p.put(x,5,z,SPRUCE_SLAB);
            }
            for(int k=0;k<3;k++){
                int x=side*(15+k*8);
                for(int s:SIDES)p.post(x+2*s,1,-14,3,WOOD);
                p.across(x-2,1,-14,x+2,SPRUCE_PLANKS);
                for(int i=-1;i<=1;i++){
                    p.post(x+i,2,-14,3,STRIPPED_BIRCH_LOG);
                    p.put(x+i,4,-14,DARK_OAK_FENCE);
                }
                p.across(x-2,3,-15,x+2,SPRUCE_FENCE);
            }
            // Flowering trees flank the wide central teaching court.
            tree(p,side*36,-26,side,silk.tree());
            tree(p,side*21,-26,-side,silk.tree());
            tree(p,side*75,21,side,silk.tree());
            tree(p,side*75,-18,-side,silk.tree());
        }
    }

    static void tree(Stonework p,int x,int z,int s,Block leaves){
        p.box(x-2,0,z-2,x+2,0,z+2,MOSS_BLOCK);
        p.frame(x-3,1,z-3,x+3,z+3,CHISELED_STONE_BRICKS);
        p.rib(x,1,z,x+s,6,z,CHERRY_LOG);
        for(int i=0;i<3;i++){
            int cx=x+(i-1)*3*s,cz=z+(i==1?2:0),h=7+i*2;
            p.rib(x+s,4+i,z,cx,h,cz,CHERRY_LOG);
            for(int a=-4;a<=4;a++)for(int b=-4;b<=4;b++){
                int n=grain(cx+a,h,cz+b);
                int d=a*a+b*b;
                if(d>13+n%5 || Math.abs(cz+b)>31)continue;
                for(int y=h-d/8;y<=h+1-d/14;y++)p.leaf(cx+a,y,cz+b,leaves);
                if(n<15)p.leaf(cx+a,h-1-d/8,cz+b,leaves);
            }
        }
    }
}
