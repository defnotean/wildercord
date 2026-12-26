package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Two paths to the sealed rooms. On the surface their books and branches open towards the descent. */
public final class Frontispiece {
    private Frontispiece(){}

    private static final Block BLACK=POLISHED_BLACKSTONE;
    private static final Block DARK=DEEPSLATE_TILES;
    private static final Block INK=CONCRETE.blue();
    private static final Block SIGN=CHISELED_DEEPSLATE;
    private static final Block COLD=SEA_LANTERN;
    private static final Block WARM=OCHRE_FROGLIGHT;
    private static final Block BRASS=HONEYCOMB_BLOCK;
    private static final Block EDGE=POLISHED_ANDESITE;
    private static final Block SHADE=STAINED_GLASS.blue();
    private static final Block MOSS=MOSSY_STONE_BRICKS;
    private static final Block VEIL=STAINED_GLASS.lime();
    private static final Block GREEN=VERDANT_FROGLIGHT;
    private static final Block ROOT=DARK_OAK_WOOD;
    private static final Block SPRIG=OAK_WOOD;

    public static void archive(Stonework p){
        // The two side stairs climb to the open portico over the entry.
        // From the top a reader can see the bookmark hanging at eye level.
        for(int s:new int[]{-1,1}){
            for(int d=5;d<=14;d++){
                int x=20+s*d;
                for(int z=0;z<=18;z++){
                    if(z<4 && d>8)continue;
                    if(z>15 && d<7)continue;
                    p.pile(x,24,z,DEEPSLATE_BRICKS);
                    p.put(x,25,z,d==14?SIGN:z%5==0?POLISHED_DEEPSLATE:DARK);
                    if(d<=7 && z<=10){
                        int y=26+z;
                        p.post(x,26,z,y-1,DEEPSLATE_BRICKS);
                        p.stair(x,y,z,POLISHED_DEEPSLATE_STAIRS,NORTH);
                        p.post(x,y+1,z,y+4,AIR);
                    }
                    if(d==8 && z<=10){
                        p.post(x,26,z,26+z,POLISHED_DEEPSLATE);
                        p.put(x,27+z,z,z%3==0?WARM:POLISHED_ANDESITE_SLAB);
                    }
                    if(z>=11 && z<=16 && d<=12){
                       p.post(x,26,z,35,BLACK);
                        p.put(x,36,z,POLISHED_DEEPSLATE);
                    }
                }
            }
            for(int z:new int[]{5,10,16}){
                int x=20+12*s;
                for(int h=26;h<=39;h++){
                    int r=h==26 || h==27 || h==31 || h>=38?2:1;
                    octagon(p,x,h,z,r,h==31 || h==38?EDGE:h==27?SIGN:DARK,BLACK);
                }
                p.post(x,32,z-1,36,COLD);
                p.post(x,32,z-2,36,SHADE);
                p.post(x+2*s,32,z,36,INK);
                p.put(x+2*s,34,z,BRASS);
                p.put(x,37,z-2,BRASS);
                p.put(x,31,z-2,RUSSET);
                cupola(p,x,40,z,TILE,SIGN,COLD);
            }
            for(int z=5;z<=16;z++){
                int x=20+s*14;
                p.put(x,32,z,EDGE);
                p.put(x,38,z,POLISHED_DEEPSLATE);
                p.put(x,39,z,DEEPSLATE_TILE_SLAB);
                if(z%5==2){
                    p.put(x,33,z,WARM);
                    p.put(x,34,z,BLACK);
                }
            }
            // The gilded nib sits in an inkwell below a split white vane.
            int x=20+s*10;
            for(int y=25;y<=29;y++){
                if(y==25)for(int i=-2;i<=2;i++)for(int k=0;k<=4;k++)p.pile(x+i,24,k,DEEPSLATE_BRICKS);
                octagon(p,x,y,2,2,y==29?BRASS:y==26?SIGN:POLISHED_DEEPSLATE,BLACK);
            }
            for(int d:new int[]{-1,1}){
                p.post(x+d,27,0,28,RUSSET);
                p.put(x+d,29,0,WARM);
            }
            p.put(x,27,0,COLD);
            p.put(x,27,-1,SHADE);
            p.put(x,28,0,BRASS);
            for(int h=0;h<=14;h++){
                int ox=x+s*(h/2),y=30+h;
                int w=h<3?0:h<6?1:h<10?2:h<13?1:0;
                for(int a=-w;a<=w;a++){
                    p.put(ox+a,y,1,a==0?BRASS:h%3==0?BONE_BLOCK:QUARTZ_BLOCK);
                    p.put(ox+a,y,2,a==0?OCHRE:MILK);
                    if(a!=0 && h%4==1)p.put(ox+a,y+1,0,QUARTZ_SLAB);
                }
                if(h>=3 && h%2==0)p.put(ox-s,y,1,BONE_BLOCK);
                if(h<=2)p.put(ox,y,0,CUT_COPPER.waxed().unaffected());
            }
            for(int d=1;d<=4;d++){
                int x1=20+s*d;
                p.post(x1,32,10,36,BLACK);
                p.put(x1,33,9,SIGN);
                p.put(x1,34,9,d==1?COLD:INK);
                p.post(x1,35,9,36,d==3?BRASS:EDGE);
            }
        }
        // A relief in the back wall draws the eye down the well.
        // The roof of the descending stair is already below this wall.
        for(int a=-4;a<=4;a++){
            int x=20+a;
            p.post(x,26,14,35,DARK);
            p.post(x,26,13,35,Math.abs(a)>=3?POLISHED_DEEPSLATE:SIGN);
            for(int y=27;y<=34;y++){
                int k=Math.abs(a)+Math.abs(31-y);
                if(k==3)p.put(x,y,12,BRASS);
                if(k<3){
                    p.put(x,y,13,COLD);
                    p.put(x,y,12,Math.abs(a)==0?STAINED_GLASS.lightBlue():SHADE);
                }
            }
            if(Math.abs(a)==4){
                p.post(x,26,12,35,DEEPSLATE_BRICKS);
                p.post(x,28,11,33,INK);
                for(int y:new int[]{27,34})p.put(x,y,11,WARM);
            }
        }
        for(int i=0;i<=3;i++){
            p.across(20-i,26+i,11,20+i,WARM);
            if(i>0)p.across(21-i,26+i,11,19+i,INK);
        }
        // No solid block projects into a stair or its headroom.
        for(int x=13;x<=27;x++){
            p.along(x,36,12,17,POLISHED_DEEPSLATE);
            p.put(x,37,17,SIGN);
            p.put(x,38,17,DEEPSLATE_BRICK_WALL);
            if(x%4==0)p.put(x,39,17,SOUL_LANTERN);
            if(x<=16 || x>=24)p.post(x,37,12,41,AIR);
        }
        for(int x=14;x<=26;x+=3){
            p.post(x,37,15,40,SIGN);
            p.put(x,41,15,BRASS);
            p.put(x,39,14,COLD);
            p.put(x,40,14,SHADE);
        }
        p.across(13,42,15,27,BLACK);
        p.across(13,43,15,27,EDGE);
        p.put(20,36,8,BRASS);
        p.put(20,37,8,WARM);

        // Open binding. Each leaf bends in two axes on its way to
        // the spine. The gilt lines follow the curve on both pages.
        for(int d=-14;d<=14;d++){
            int a=Math.abs(d);
            int lift=a==0?0:a<5?1+a/2:a<10?3:2;
            for(int i=0;i<=13;i++){
                int x=20+d,y=43+lift+i,z=7+i/2+(a>10?1:0)-(a<4?1:0);
                boolean edging=i==0 || i==13 || a>=13;
                boolean title=i==10 && a>=4 && a<=10;
                boolean ink=i>=3 && i<=8 && i%2==0 && a>=3 && a<=11 && (i+a+(d>0?3:0))%7!=0;
                Block paper=a==0?BRASS:edging?MILK:ink?SMOOTH_SANDSTONE:title?OCHRE:QUARTZ_BLOCK;
                p.along(x,y,z,z+2,paper);
                p.put(x,y,z+3,edging?CUT_COPPER.waxed().unaffected():a==0?BRASS:INK);
                if(a==1)p.put(x,y,z,BONE_BLOCK);
                if((i==1 || i==12) && a>1 || a==12 && i>0 && i<13)p.put(x,y,z-1,BRASS);
                if(ink || title)p.put(x,y,z-1,i==4?RUSSET:BRASS);
                if(i==0 || i==13){
                    p.along(x,y+(i==0?-1:1),z+1,z+3,BRASS);
                    p.put(x,y,z+4,BLACK);
                }
                if(a>13){
                    int outer=x+Integer.signum(d);
                    p.put(outer,y,z+3,BLACK);
                    if(i%4==0)p.put(outer,y,z+2,CUT_COPPER.waxed().unaffected());
                }
            }
        }
        // Tucked beneath the top edge and loose at the bottom.
        for(int i=0;i<20;i++){
            int y=59-i,z=12-i/2,x=24+i/8;
            p.across(x-1,y,z,x+1,INK);
            p.put(x,y,z-1,WOOL.blue());
            if(i%4==0)p.put(x,y,z-1,SHADE);
        }
        for(int x=-2;x<=2;x++)for(int y=-2;y<=2;y++){
            int d=Math.abs(x)+Math.abs(y);
            if(d>2)continue;
            p.put(26+x,40+y,2,d==2?BRASS:COLD);
            if(d<2)p.put(26+x,40+y,1,SHADE);
        }
        p.lamp(26,37,2,0,true);
        for(int x=-10;x<=10;x++){
            int y=61-x*x/11;
            p.post(20+x,y,17,y+1,x%4==0?WARM:BRASS);
            p.put(20+x,y,18,CUT_COPPER.waxed().unaffected());
        }
        p.post(20,60,16,62,WARM);
        for(int s:new int[]{-1,1}){
            p.post(20+10*s,49,17,52,BRASS);
            p.rib(20+10*s,50,17,20+12*s,46,16,BRASS);
            p.rib(20+9*s,52,17,20+9*s,50,16,RUSSET);
        }
        lowerArchive(p);
    }

    private static void lowerArchive(Stonework p){
        // Down the stair, little pairs of illuminated margins repeat
        // the binding seen above. The treads and lintels stay intact.
        for(int s:new int[]{-1,1}){
            int a=20+s*2;
            for(int z=9;z<=29;z++){
                int y=31-z;
                p.put(a,y+1,z,BLACK);
                p.put(a,y+3,z,z%4==1?COLD:SIGN);
                p.put(a,y+2,z,z%4==1?INK:POLISHED_DEEPSLATE);
            }
            for(int z=31;z<=47;z++){
                int x=20+10*s;
                p.put(x,8,z,z%4==2?BRASS:BEAM);
                p.put(x,9,z,z%4==2?COLD:DARK);
                p.put(20+7*s,10,z,z%4==2?INK:SIGN);
                if(z%4!=2)continue;
                p.put(x-s,8,z,BLACK);
                p.corbel(x-s,7,z,DEEPSLATE_BRICK_STAIRS,s<0?WEST:EAST);
                p.rib(x-s,9,z,20+5*s,11,z,POLISHED_DEEPSLATE);
                p.put(20+s*4,11,z,BRASS);
                p.put(20+s*3,11,z,WARM);
            }
            for(int z:new int[]{48,60}){
                int x=20+4*s;
                p.post(x,3,z-1,7,BLACK);
                p.post(x,4,z-1,6,INK);
                p.put(x,7,z-1,BRASS);
                p.put(x,8,z-1,COLD);
                p.put(x,9,z-1,SIGN);
                p.put(x-s,7,z-1,EDGE);
                p.post(x-2*s,8,z-1,9,INK);
                p.put(x-3*s,9,z-1,WARM);
            }
            for(int z=49;z<=59;z++){
                p.put(20+s*6,7,z,z%4==2?OCHRE:SIGN);
                p.put(20+s*5,9,z,z%4==2?WARM:BLACK);
                if(z%4==2) p.put(20+s*5,8,z,STAINED_GLASS.orange());
            }
        }
        // A reading lamp under each end of the dome's compass.
        // The hexagram below it is still the original fight floor.
        for(int x=-11;x<=11;x++)for(int z=-11;z<=11;z++){
            double r=Math.hypot(x,z);
            if(r>11.5 || r<1)continue;
            int h=13+(int)Math.floor(Math.sqrt(144-r*r)*.55);
            Block b=r>=10.5?INK:r>9.5?BRASS:r>6.4&&r<7.4?SIGN:null;
            if(x==0 || z==0 || Math.abs(x)==Math.abs(z))b=r>5 && r<7?COLD:r<3?WARM:EDGE;
            if(b!=null)p.put(20+x,h,77+z,b);
            if(r>9.5 && (x==0 || z==0))p.put(20+x,h-1,77+z,STAINED_GLASS.lightBlue());
        }
        p.post(20,17,77,19,WARM);
        p.put(20,16,77,AMETHYST_BLOCK);
        for(int z=74;z<=80;z++){
            p.put(39,7,z,BLACK);
            p.put(39,6,z,z%3==2?COLD:INK);
            p.put(39,5,z,z%3==2?BRASS:SIGN);
            p.put(34,7,z,z%2==0?BRASS:BLACK);
        }
    }

    static void maze(Stonework p){
        // Trunks rooted to either side of the entry climb through the
        // terraces. The mask is visible from the swamp, not just above.
        for(int s:new int[]{-1,1}){
            for(int x:new int[]{6,10,13})for(int z:new int[]{3,8,28,34,39}){
                int u=15+s*x;
                if((z==3 || z==8) && x==6)continue;
                if(z>=28 && x<10)continue;
                int h=(z<10?17:14)-(x-6)/2;
                p.pile(u,-1,z,STONE_BRICKS);
                p.post(u,0,z,h,MOSS);
                p.put(u,1,z,CHISELED_STONE_BRICKS);
                p.put(u,h-1,z,EDGE);
                p.put(u,h,z,STONE_BRICK_SLAB);
                p.put(u,6,z,ROOT);
                p.post(u,7,z,9,OAK_LOG);
                p.put(u,9,z,MOSS_BLOCK);
                p.leaf(u,10,z,AZALEA_LEAVES);
                if(x==13 || x==10 && z>=28){
                    p.corbel(u,5,z-1,MOSSY_STONE_BRICK_STAIRS,SOUTH);
                    p.corbel(u,5,z+1,MOSSY_STONE_BRICK_STAIRS,NORTH);
                    p.lamp(u-s,5,z,1,false);
                    p.put(u-s,6,z,ROOT);
                }
            }
            for(int i=2;i<=10;i++){
                int x=15+s*(i+4);
                p.pile(x,-1,2,STONE_BRICKS);
                p.put(x,0,2,STONE_BRICKS);
                p.put(x,1,2,i%2==0?MOSSY_STONE_BRICK_SLAB:MOSS_BLOCK);
                if(i%2!=0)p.put(x,2,2,FERN);
                p.put(x,6,3,STONE_BRICKS);
                p.put(x,7,3,MOSS_BLOCK);
                p.leaf(x,8,3,FLOWERING_AZALEA_LEAVES);
                p.put(x,10,8,EDGE);
                p.put(x,11,8,MOSS_BLOCK);
            }
            for(int z=8;z<=40;z++){
                int x=15+13*s;
                p.put(x,8,z,MOSS);
                p.put(x,9,z,MOSS_BLOCK);
                p.leaf(x,10,z,z%5==1?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(z>=10 && z<25){
                    int a=x+s;
                    p.put(a,7,z,MOSS);
                    if(z%3==0){
                        p.post(a,0,z,6,CRACKED_STONE_BRICKS);
                        p.put(a,4,z,CHISELED_STONE_BRICKS);
                        p.put(a,6,z,EDGE);
                        p.corbel(a,6,z+1,STONE_BRICK_STAIRS,NORTH);
                        p.corbel(a,6,z-1,STONE_BRICK_STAIRS,SOUTH);
                    }else if(z%5==2){
                        p.post(x,3,z,5,GREEN);
                        p.post(a,3,z,5,VEIL);
                    }
                }
                if(z>11 && z<24){
                    p.put(x-s*4,8,z,MOSS_BLOCK);
                    p.leaf(x-s*4,9,z,AZALEA_LEAVES);
                    if(z%4==1)p.leaf(x-s*3,9,z,AZALEA_LEAVES);
                }
                if(z%6==2 && z>10){
                    p.post(x,9,z,13,MOSS);
                    p.put(x,11,z,SPRIG);
                    p.put(x,14,z,SHROOMLIGHT);
                    p.leaf(x,15,z,AZALEA_LEAVES);
                }
            }
            // Above the crossing, two recumbent arms meet on the
            // lantern tower. Do not enter the vault below its shingles.
            int x=15+10*s;
            root(p,x,8,11,x+s*2,14,21);
            root(p,x+s*2,14,21,15+s*5,18,28);
            root(p,15+s*5,18,28,x,15,36);
            root(p,x,15,36,x+3*s,7,41);
            root(p,x,14,35,15+s,18,39);
            copse(p,x,19,21,4,1);
            copse(p,15+6*s,22,30,5,0);
            copse(p,15+6*s,19,37,4,1);
            p.post(x+2*s,15,21,18,ROOT);
            p.post(15+6*s,17,30,21,SPRUCE_WOOD);

            // A pair of crooked branches. Contours run in and out of
            // the wall so they still read in profile.
            int[][] wood={{13,1,2},{10,5,1},{8,10,2},{4,13,2},{9,16,4},
                {11,23,6},{9,29,6},{5,33,8},{2,37,10},{4,42,11}};
            for(int i=1;i<wood.length;i++){
                var a=wood[i-1];var b=wood[i];
                root(p,15+s*a[0],a[1],a[2],15+s*b[0],b[1],b[2]);
            }
            root(p,15+11*s,20,7,15+10*s,12,18);
            root(p,15+9*s,25,7,15+8*s,21,16);
            root(p,15+8*s,21,16,15+9*s,17,24);
            root(p,15+9*s,27,6,15+6*s,33,2);
            root(p,15+s*6,33,2,15+12*s,36,4);
            root(p,15+s*4,39,10,15+10*s,42,13);
            root(p,15+s*5,32,8,15+10*s,32,17);
            root(p,15+10*s,32,17,15+10*s,37,24);
            copse(p,15+10*s,37,6,5,0);
            copse(p,15+10*s,43,13,5,1);
            copse(p,15+11*s,38,22,4,0);
            copse(p,15+7*s,33,17,5,1);
            root(p,15+4*s,41,10,15,46,12);
            root(p,15+5*s,12,1,15,14,2);
            p.rib(15+4*s,12,0,15,14,0,STRIPPED_OAK_WOOD);
        }
        copse(p,15,47,12,5,0);
        p.leaf(15,50,12,FLOWERING_AZALEA_LEAVES);
        // The living mask above the door, with two banks of lit leaves.
        for(int d=-8;d<=8;d++){
            int x=d+15,u=Math.abs(d);
            int h=29-u/2;
            p.box(x,14+u/2,5,x,h,10,u%3==0?ROOT:BEAM);
            p.post(x,16+u/2,4,h-1,STRIPPED_SPRUCE_WOOD);
            p.post(x,17+u/2,3,h-2,u%3==0?ROOT:DARK_OAK_LOG);
            p.put(x,h,5,MOSS_BLOCK);
            p.leaf(x,h+1,5,AZALEA_LEAVES);
        }
        for(int s:new int[]{-1,1}){
            for(int d=1;d<=6;d++){
                int x=15+d*s,y=20+d/2;
                p.post(x,y,2,y+1,BLACK);
                p.put(x,y+2,2,STRIPPED_OAK_WOOD);
                p.put(x,y-1,2,STRIPPED_SPRUCE_WOOD);
                if(d>1 && d<6){
                    p.put(x,y,2,GREEN);
                    p.put(x,y,1,d==4?GREEN:VEIL);
                    if(d==3 || d==4)p.put(x,y+1,2,GREEN);
                }
                p.put(x,y+3,2,BRASS);
                p.put(x,y+4,3,ROOT);
            }
            p.rib(15+3*s,24,3,15+s*5,28,3,STRIPPED_OAK_WOOD);
            p.rib(15+5*s,28,3,15+s*4,31,4,STRIPPED_OAK_WOOD);
            p.rib(15+s,17,1,15+6*s,20,1,STRIPPED_OAK_WOOD);
            p.rib(15+2*s,26,2,15,30,2,BRASS);
            p.rib(15+6*s,24,2,15+10*s,28,3,RUSSET);
            p.post(15+4*s,3,0,8,ROOT);
            p.put(15+4*s,4,0,GREEN);
            p.rib(15+4*s,8,0,15,11,0,SPRIG);
            for(int y=7;y<=10;y++)p.leaf(15+s,y,0,AZALEA_LEAVES);
        }
        p.post(15,16,1,28,ROOT);
        p.post(15,18,0,24,STRIPPED_OAK_WOOD);
        p.put(15,25,1,GREEN);
        p.put(15,25,0,VEIL);
        p.put(15,24,0,BRASS);
        // The alleys reunite as a tree inlaid in the back wall.
        // Keep the whole face solid right up to the closed ward.
        for(int a=-8;a<=8;a++){
            int x=15+a;
            int d=Math.abs(a);
            for(int y=1;y<=11;y++){
                Block base=y==11?EDGE:y<3?CHISELED_STONE_BRICKS:d%4==0?MOSS:STONE_BRICKS;
                if(d%4==0 && y>=2 && y<=9)base=ROOT;
                if(d%4==2 && y>=3 && y<=7)base=a<0?GREEN:WARM;
                if(y==8 && d%4==2 || y==2 && d%4==2)base=OCHRE;
                p.put(x,y,42,base);
            }
            p.put(x,12,42,MOSS_BLOCK);
            if(d%3!=2)p.leaf(x,13,42,a>0?ORANGE_POPLAR_LEAVES:AZALEA_LEAVES);
        }
        for(int s:new int[]{-1,1}){
            p.rib(15,4,42,15+4*s,8,42,STRIPPED_OAK_WOOD);
            p.rib(15+4*s,8,42,15+7*s,10,42,SPRIG);
            p.rib(15+3*s,7,42,15+s,11,42,ROOT);
            p.rib(15+7*s,2,42,15+4*s,4,42,SPRIG);
            p.rib(15+8*s,7,41,15+10*s,13,38,ROOT);
            p.post(15+10*s,1,40,15,ROOT);
            p.post(15+10*s,1,41,10,SPRIG);
            p.pile(15+10*s,-1,40,STONE_BRICKS);
            p.put(15+10*s,0,40,MOSS);
            p.leaf(15+10*s,11,41,AZALEA_LEAVES);
            copse(p,15+10*s,15,39,3,s>0?1:0);
        }
        p.post(15,9,42,10,SHROOMLIGHT);
        paths(p);
    }

    private static void root(Stonework p,int x,int y,int z,int u,int h,int w){
        p.rib(x,y,z,u,h,w,ROOT);
        p.rib(x,y,z+1,u,h,w+1,ROOT);
        p.rib(x,y+1,z,u,h+1,w,SPRIG);
        p.rib(x+1,y,z,u+1,h,w,DARK_OAK_LOG);
        p.rib(x-1,y,z,u-1,h,w,SPRUCE_WOOD);
        p.rib(x,y-1,z,u,h-1,w,ROOT);
    }

    private static void copse(Stonework p,int x,int y,int z,int rad,int autumn){
        for(int i=-rad;i<=rad;i++)for(int j=-rad;j<=rad;j++){
            int r=i*i+j*j;
            if(r>rad*rad)continue;
            int n=Math.floorMod(7*i+13*j+x*z,13);
            if(r>rad*rad-2 && n%3==1)continue;
            int h=(int)Math.round(.47*Math.sqrt(rad*rad-r));
            for(int k=-h;k<=h;k++){
                Block b=autumn==1?(k<0?RED_POPLAR_LEAVES:n%4==1?YELLOW_POPLAR_LEAVES:ORANGE_POPLAR_LEAVES)
                    :n%5==0?FLOWERING_AZALEA_LEAVES:n%3==0?AZALEA_LEAVES:DARK_OAK_LEAVES;
                p.leaf(x+i,y+k,z+j,b);
            }
            if(n==4 && j<0){
                p.leaf(x+i,y-h-1,z+j,AZALEA_LEAVES);
                p.leaf(x+i,y-h-2,z+j,AZALEA_LEAVES);
                p.put(x+i,y-h-3,z+j,HANGING_ROOTS);
            }
        }
    }

    private static void paths(Stonework p){
        // The two halves of the puzzle are visible in the floor. Leaves
        // on the Life side, amber bands and petrified branches on Earth.
        // Each fork weaves twice, with a side aisle for the chest.
        for(int s:new int[]{-1,1}){
            boolean live=s<0;
            Block b=live?GREEN:WARM;
            Block stone=live?MOSS:CHISELED_TUFF;
            for(int j=0;j<=6;j++){
                int x=15+s*j;
                p.put(x,0,10,j==0?CHISELED_STONE_BRICKS:j%3==1?b:stone);
                p.put(x,0,26,j%3==0?b:stone);
                if(j<=3){
                    p.put(x,6,10,b);
                    p.put(x,5,10,live?VEIL:STAINED_GLASS.orange());
                }
            }
            for(int z=2;z<=8;z++)for(int d=0;d<=2;d++){
                int x=15+s*(z/3+d);
                if(d==0)p.put(x,0,z,z%3==2?b:stone);
                if(z%3==0 && d>0)p.put(x,0,z-1,stone);
            }
            for(int z:new int[]{13,16,19,22}){
                p.put(15+s*11,6,z,ROOT);
                p.put(15+s*7,6,z,stone);
                p.put(15+s*5,6,z,ROOT);
                p.put(15+s*6,6,z,b);
                p.rib(15+s*3,4,z,15+s*5,6,z,SPRIG);
                p.rib(15+s*12,4,z,15+s*10,6,z,ROOT);
            }
        }
        for(int[] wall:new int[][]{{6,14,12},{3,17,7},{7,21,11}}){
            for(int x=wall[0];x<=wall[2];x++){
                int z=wall[1];
                p.post(x,1,z,4,ROOT);
                p.put(x,1,z,MOSS);
                if(x==wall[0] || x==wall[2]){
                    p.put(x,2,z,GREEN);
                    p.post(x,3,z,5,SPRIG);
                }else{
                    p.leaf(x,2,z,x%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                    p.leaf(x,3,z,DARK_OAK_LEAVES);
                    p.put(x,4,z,MOSS_BLOCK);
                }
            }
        }
        for(int[] wall:new int[][]{{22,12,16},{25,15,18},{20,19,22},{24,21,24}}){
            int x=wall[0];
            for(int z=wall[1];z<=wall[2];z++){
                p.post(x,1,z,4,CHISELED_TUFF);
                p.put(x,3,z,z%2==0?CUT_SANDSTONE:MUD_BRICKS);
                p.put(x,4,z,STRIPPED_MANGROVE_WOOD);
                p.put(x,5,z,BLACKSTONE_SLAB);
                if(z==wall[2])p.put(x,2,z,WARM);
            }
        }
        p.box(18,1,15,19,4,15,CHISELED_TUFF);
        p.box(21,1,19,22,4,19,CHISELED_TUFF);
        p.across(18,3,15,19,WARM);
        p.across(21,3,19,22,WARM);
        // Reinforce the lintel across the full height behind the ward.
        p.box(8,5,32,22,9,32,MOSS);
        for(int s:new int[]{-1,1}){
            Block light=s<0?GREEN:WARM;
            int x=15+s*3;
            p.post(x,1,31,5,ROOT);
            p.put(x,2,31,light);
            p.put(x,3,31,CHISELED_STONE_BRICKS);
            p.rib(x,5,31,15,7,31,SPRIG);
            p.put(x-s,5,31,light);
            p.post(15+s*5,3,41,8,MOSS);
            p.post(15+s*4,3,41,7,ROOT);
            p.rib(15+s*4,4,40,15+s,7,40,SPRIG);
            p.rib(15+s,7,40,15+s*3,9,39,SPRIG);
            p.put(15+s*2,5,41,light);
            p.put(15+s*2,5,40,s<0?VEIL:STAINED_GLASS.yellow());
            for(int z=34;z<=40;z++){
                p.put(15+4*s,9,z,z%2==0?ROOT:MOSS);
                if(z%3==1)p.put(15+4*s,8,z,light);
                p.put(15+5*s,0,z,z%2==0?MOSS:CHISELED_STONE_BRICKS);
            }
        }
        p.put(15,8,40,GREEN);
        p.put(15,7,40,SHROOMLIGHT);
    }
}
