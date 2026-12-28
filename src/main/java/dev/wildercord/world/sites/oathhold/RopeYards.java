package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RailLesson.X;
import static dev.wildercord.world.sites.oathhold.RailLesson.Z;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Two counterweight sheds beside the entrance to the lists. The north
 * crew dried its boat upside down. The south crew turned the end of
 * the old slipway into a tall sheering frame to lift the keel. */
final class RopeYards {
    private RopeYards(){}
    static final Block PRINT=CHISELED_COPPER.waxed().weathered();
    static final Block SEAL=CHISELED_RESIN_BRICKS;
    private static final Block TAR=STRIPPED_DARK_OAK_LOG,MAST=STRIPPED_SPRUCE_LOG,CHERRY=STRIPPED_MANGROVE_LOG;
    private record Dyeworks(Block cloth,Block dark,Block tile,Block shine,Block glass){}
    private static final Dyeworks RUST=new Dyeworks(WOOL.orange(),CHERRY,DYED_TERRACOTTA.red(),LIT,FIREGLASS);
    private static final Dyeworks RAIN=new Dyeworks(WOOL.lightBlue(),WARPED_PLANKS,TEAL,SEA_LANTERN,WATERGLASS);
    static final CivicPlan WINDOWS=new CivicPlan(RopeYards::canal,true);
    static final CivicPlan NORTH_HALL=hall(-1),SOUTH_HALL=hall(1);
    static CivicPlan hallAt(int side){return side<0?NORTH_HALL:SOUTH_HALL;}
    static void place(OathholdCanvas c){
        for(int s:SIDES){
            if(!c.intersects(X-7,s*Z-16,X+7,s*Z+16))continue;
            hallAt(s).place(c);
            c.lecternBook(X-s*4,1,s*(Z-5),s<0?WEST:EAST,s<0?"Two Hands Free":"The Bottom Board",
                s<0?"Winnie Quill":"Bram Weir",List.of(
                s<0?"I thought I could jump a boom. Ollie had to fish me out with a boat hook. Now I sit when I hear a rope sing.":
                    "If you take a yard off both sides of a gate you get a very narrow gate. Pull out the middle board and you get a door.",
                s<0?"Touch the green copper flower with an empty hand. Face north. Duck for the collar cut. Jump a low blade as the little weight falls.":
                    "Touch the green copper flower with an empty hand. Face south. Stand square. When the weight drops, step sideways one block. Stay there until the blade clears.",
                "Keep three ribbons out of four. Cross the avenue to the other shed. Ollie is mending his gloves at Canal Curios by the Stone Loach."));
        }
    }
    private static CivicPlan hall(int side){
        return new CivicPlan(w->{
            var p=w.facade(X,0,side*Z,side<0?NORTH:SOUTH);
            var dye=side<0?RUST:RAIN;
            boards(p,dye);
            portal(p,dye,side<0);
            for(int s:SIDES){
                for(int z:new int[]{-4,3,9})column(p,5*s,z,dye);
                p.along(5*s,7,-9,12,TAR);
                p.along(5*s,8,-7,12,dye.dark);
                p.along(6*s,7,-8,13,BRASS);
                p.along(6*s,8,-6,10,SPRUCE_SLAB);
                for(int z:new int[]{-6,0,6,11}){
                    p.put(6*s,7,z,GOLD);
                    p.lamp(6*s,6,z,z==0?2:1,side>0);
                }
                p.along(4*s,7,-6,12,dye.tile);
                p.along(4*s,2,12,14,MAST);
            }
            if(side<0)hull(p,dye);
            else crane(p,dye);
            back(p,dye,side<0);
        },true);
    }

    private static void boards(Stonework p,Dyeworks c){
        for(int z=-10;z<=15;z++)for(int x=-6;x<=6;x++){
            int a=abs(x);
            if(a+max(0,-z-7)+max(0,z-12)>7)continue;
            Block b=a==6?TAR:a==5 || z== -8 || z==13?c.dark:
                a==4 || z== -7 || z==12?MAST:(3*x-z)%8==0?OAK_PLANKS:SPRUCE_PLANKS;
            int r=a+abs(z);
            if(r<=4)b=r==4?TAR:r==3?c.tile:r==2?BRASS:BOND;
            if(z>=3 && z<10 && a<=1)b=a==1?TAR:z%3==0?COPPER:POLISHED_BLACKSTONE;
            if(a==0 && z< -2)b=z%3==0?c.shine:BRASS;
            if(a==3 && z%3==0)b=c.shine;
            p.put(x,0,z,b);
        }
        p.put(0,0,0,PRINT);
        p.put(0,0,1,GOLD);
        for(int s:SIDES){
            p.put(2*s,0,0,c.shine);
            p.put(4*s,0,-5,c.shine);
            p.put(4*s,1,-6,BARREL);
            p.put(4*s,2,-6,LANTERN);
            p.put(s*5,1,-6,CRAFTING_TABLE);
            p.put(5*s,1,10,BARREL);
            p.put(5*s,2,10,FLOWER_POT);
            p.put(5*s,1,11,c.cloth);
            p.stair(5*s,1,12,DARK_OAK_STAIRS,SOUTH);
        }
        p.put(4,1,-5,FLETCHING_TABLE);
    }

    private static void column(Stonework p,int x,int z,Dyeworks c){
        int s=Integer.signum(x);
        p.post(x,1,z,8,MAST);
        p.put(x,1,z,NIGHT);
        p.put(x,2,z,BRASS);
        p.put(x,5,z,c.dark);
        p.put(x,6,z,GOLD);
        p.put(x+s,1,z,CHISELED_TUFF_BRICKS);
        p.post(x+s,2,z,4,DARK_OAK_FENCE);
        p.put(x+s,5,z,c.shine);
        p.corbel(x+s,6,z,DARK_OAK_STAIRS,s<0?EAST:WEST);
        for(int u:SIDES)p.corbel(x,6,z+u,SPRUCE_STAIRS,u<0?SOUTH:NORTH);
    }
    private static void portal(Stonework p,Dyeworks c,boolean boat){
        for(int s:SIDES){
            int x=4*s;
            p.post(x,1,-8,10,TAR);
            p.post(x+s,1,-8,7,c.dark);
            p.put(x,1,-9,NIGHT);
            p.post(x,2,-9,4,c.tile);
            p.put(x,5,-9,c.shine);
            p.put(x,6,-9,GOLD);
            p.lamp(x,6,-10,2,!boat);
            p.put(x,7,-10,MAST);
            p.put(x,7,-9,BRASS);
            p.post(5*s,8,-8,boat?11:14,MAST);
            p.put(5*s,boat?12:15,-8,c.shine);
            p.post(5*s,6,-9,9,c.cloth);
            p.put(5*s,7,-9,WOOL.white());
            p.corbel(3*s,5,-8,DARK_OAK_STAIRS,s<0?WEST:EAST);
            p.put(3*s,6,-8,c.tile);
            p.put(2*s,6,-8,GOLD);
        }
        p.across(-5,7,-8,5,TAR);
        p.across(-4,8,-8,4,c.tile);
        p.across(-4,9,-8,4,MAST);
        p.across(-3,8,-9,3,BRASS);
        p.panel(-1,9,-10,new Block[]{GOLD,c.dark,c.shine},
            " 0 ","010"," 2 ");
        p.put(0,7,-9,c.dark);
        p.lamp(0,6,-8,1,false);
    }

    /** Taper the ends and leave the ribs and curved sides exposed. */
    private static void hull(Stonework p,Dyeworks c){
        for(int z=-10;z<=13;z++){
            int end=max(0,max(-z-4,z-7));
            int w=max(0,5-end);
            int keel=12+max(0,end-3);
            for(int x=-w;x<=w;x++){
                int a=abs(x),y=keel-(a+1)/2;
                p.put(x,y,z,a==0?TAR:z%4==0?MAST:a==w?c.dark:SPRUCE_PLANKS);
                if(z%4==0 && a>0)p.put(x,y-1,z,CHERRY);
                if(a==w && w>0)p.put(x,y-1,z,a%2==0?GOLD:c.tile);
                if(a==1 && abs(z)%3==0)p.put(x,y+1,z,c.shine);
            }
            if(end>=5)p.post(0,9,z,keel,TAR);
        }
        for(int z:new int[]{-4,3,9}){
            p.across(-6,8,z,6,CHERRY);
            p.across(-4,9,z,4,BRASS);
            p.post(0,10,z,12,TAR);
            for(int s:SIDES){
                p.rib(5*s,9,z,s,12,z,MAST);
                p.put(6*s,8,z,c.shine);
                p.put(6*s,9,z,BRASS);
                p.post(6*s,10,z,12,DARK_OAK_FENCE);
                p.put(6*s,13,z,LANTERN);
            }
        }
        for(int z:new int[]{-10,13}){
            p.put(0,16,z,GOLD);
            p.put(0,17,z,c.shine);
            p.lamp(0,11,z,2,false);
            for(int s:SIDES){
                p.post(s,13,z,14,c.dark);
                p.put(2*s,14,z,BRASS);
                p.put(2*s,15,z,c.shine);
            }
        }
    }

    /** A tall shear and two triangular fans of rain glass. Keep the
     * space above the moving sword clear for the full rising stroke. */
    private static void crane(Stonework p,Dyeworks c){
        for(int z:new int[]{-8,-4,3,9,13}){
            int peak=19-abs(z-3)/3;
            for(int s:SIDES){
                p.rib(5*s,8,z,0,peak,z,TAR);
                p.rib(6*s,9,z,s,peak+1,z,c.tile);
                for(int u=1;u<=5;u++){
                    int y=8+((5-u)*(peak-8)+2)/5;
                    p.post(s*u,8,z,max(9,y-1),u==3?WARPED_PLANKS:c.glass);
                    p.put(s*u,y,z,u==3?GOLD:c.dark);
                }
                p.put(6*s,10,z,c.shine);
            }
            p.post(0,9,z,peak+1,TAR);
            p.put(0,peak+1,z,GOLD);
            p.put(0,peak+2,z,c.shine);
        }
        for(int s:SIDES)for(int z=-8;z<=13;z++){
            int y=19-abs(z-3)/3;
            if(s<0)p.put(0,y,z,TAR);
            p.put(4*s,10,z,c.dark);
            p.put(5*s,10,z,c.tile);
            p.put(6*s,9,z,PRISMARINE_BRICK_SLAB);
            if(z%3==0)p.put(6*s,10,z,c.shine);
        }
        p.along(0,8,-8,13,TAR);
        for(int s:SIDES){
            p.across(-5,9,s<0?-4:9,5,TAR);
            p.post(2*s,8,3,14,IRON_CHAIN);
            p.put(2*s,15,3,GOLD);
        }
    }
    private static void back(Stonework p,Dyeworks c,boolean boat){
        for(int x=-5;x<=5;x++){
            int a=abs(x),h=12-a;
            p.post(x,1,13,h,c.dark);
            p.post(x,1,12,2,TAR);
            p.put(x,3,13,BRASS);
            p.put(x,h,13,c.shine);
            p.put(x,h+1,13,TAR);
            if(a==4)p.post(x,2,12,9,MAST);
            else if(a<4)p.put(x,2,12,x==0?SMITHING_TABLE:a==2?LANTERN:IRON_BARS);
        }
        p.panel(-3,10,12,new Block[]{c.cloth,WOOL.white(),c.shine,BRASS,c.tile},boat?
            new String[]{"   2   ","  131  "," 11311 ","   3   ","2  3  2"," 11111 ","  222  "}:
            new String[]{"   2   ","  121  ","  131  ","  131  ","1 131 1"," 21312 ","   2   "});
        for(int s:SIDES){
            p.post(4*s,1,14,7,MAST);
            p.along(4*s,7,11,14,TAR);
            p.across(-4,7,14,4,TAR);
            p.put(4*s,1,15,BARREL);
            p.put(4*s,2,15,WOOL.orange());
            p.lamp(2*s,6,14,2,boat);
        }
        p.across(-3,1,14,3,SPRUCE_STAIRS);
        p.across(-3,2,14,3,c.dark);
        p.across(-3,3,14,3,c.tile);
        p.put(0,3,14,c.shine);
    }

    /** The three existing sills support the moving window displays.
     * The street has two clear walking lanes under the new awnings. */
    private static void canal(Stonework p){
        for(int i=0;i<3;i++){
            int z=72+6*i,r=i==1?2:3;
            Block sign=i==1?WOOL.orange():WOOL.pink();
            for(int u=-r;u<=r;u++){
                int w=z+u;
                boolean pale=(abs(u)&1)==1;
                p.put(34,5,w,abs(u)==r?BRASS:CHERRY);
                p.put(33,5,w,pale?WOOL.white():sign);
                p.put(32,4,w,pale?WOOL.white():sign);
                p.ledge(31,4,w,pale?QUARTZ_SLAB:CUT_RED_SANDSTONE_SLAB);
                if(abs(u)==r){
                    p.put(33,5,w,MAST);
                    p.put(32,5,w,GOLD);
                    p.put(32,4,w,MAST);
                    p.put(31,4,w,CHERRY);
                    p.put(31,3,w,LANTERN.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
                }
            }
        }
        for(int z:new int[]{69,76,80,87}){
            p.put(34,1,z,SEAL);
            p.put(34,2,z,CHERRY);
            p.put(34,3,z,LIT);
            p.put(34,4,z,GOLD);
            p.put(33,4,z,CHERRY);
            p.put(33,6,z,BRASS);
            p.post(33,7,z,9,TAR);
            p.post(33,10,z,11,IRON_CHAIN);
            p.put(33,12,z,GOLD);
            p.post(32,6,z,9,WOOL.red());
            p.put(32,8,z,BRASS);
            p.put(32,7,z,LIT);
        }
        p.along(33,10,69,87,CHERRY);
        for(int z:new int[]{69,87}){
            p.along(32,0,z-1,z+1,BRASS);
            p.put(32,0,z,SEAL);
            p.across(30,8,z,33,TAR);
            p.put(30,9,z,BRASS);
            p.put(30,8,z,LIT);
            p.lamp(30,7,z,2,false);
        }
    }
}