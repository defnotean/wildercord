package dev.wildercord.world.dungeons;

import static dev.wildercord.world.dungeons.PavilionRoof.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The sanctuary's four galleries. Two lampshades in the great gables
 * form a pair of eyes visible from both approaches after dark. */
final class ShrineGalleries {
    private ShrineGalleries() {}

    static void build(Stonework p){
        // Buttresses reach the real ground under the edges of the island.
        for(int x:new int[]{3,9,16,24,32,40,47,53})for(int z:new int[]{1,17,43,68})
            for(int d=-1;d<=1;d++)p.pile(x+d,-1,z,STONE_BRICKS);
        for(int x:new int[]{3,53})for(int z=3;z<70;z+=7)
            for(int d=-1;d<=1;d++)p.pile(x,-1,z+d,MOSSY_STONE_BRICKS);

        for(int tier=0;tier<4;tier++)gallery(p,tier);
        greatRoof(p);
        for(int z:new int[]{29,55}){
            p.across(21,40,z,35,WOOD);
            for(int x:new int[]{22,25,31,34}){
                int drop=z==29 && (x==25 || x==31)?2:1;
                p.post(x,41,z,41,IRON_CHAIN);
                p.post(x,40-drop,z,39,IRON_CHAIN);
                p.put(x,39-drop,z,PEARLESCENT_FROGLIGHT);
                p.put(x,38-drop,z,CHERRY_SLAB);
            }
        }
        for(int x:new int[]{21,35})for(int z:new int[]{29,38,56}){
            p.post(x,27,z,30,IRON_CHAIN);
            p.put(x,27,z,OCHRE_FROGLIGHT);
            p.put(x,26,z,CHERRY_SLAB);
        }
        // Project carved returns at both short fronts and a crest on each side.
        for(int tier=0;tier<3;tier++){
            int high=13+9*tier;
            for(int side:new int[]{-1,1}){
                int edge=28+side*(26-tier*2);
                for(int dz=-8;dz<=8;dz++){
                    int h=high+4-Math.abs(dz)/2;
                    int z=43+dz;
                    int a=Math.min(edge,edge-side*4),b=Math.max(edge,edge-side*4);
                    p.box(a,high,z,b,h,z,WOOD);
                    p.across(a,h,z,b,INK);
                    p.put(edge,h-1,z,AMBER);
                    for(int x=a;x<=b;x++)p.stair(x,h+1,z,DEEPSLATE_TILE_STAIRS,dz<0?NORTH:SOUTH);
                }
                p.put(edge,high+1,43,OCHRE_FROGLIGHT);
                p.put(edge,high+2,43,AMBER);
            }
        }
        // Two strings of lanterns lead the traveller to the bridge.
        for(int side:new int[]{-1,1}){
            int x=28+side*5;
            for(int z:new int[]{8,15}){
                p.post(x,5,z,8,RED);
                p.put(x,5,z,POLISHED_BLACKSTONE_BRICKS);
                p.put(x,9,z,BRONZE);
                p.put(x,10,z,DEEPSLATE_TILE_SLAB);
                p.put(x-side,8,z,WOOD);
                p.lamp(x-side,7,z,0,false);
            }
            for(int z=9;z<15;z++)p.put(x,8,z,DARK_OAK_FENCE);
        }
    }

    private static void gallery(Stonework p,int tier){
        int left=6+2*tier,right=56-left,near=18+2*tier,far=86-near;
        int floor=4+9*tier,top=floor+(tier==3?12:9);
        var timber=tier==1?STRIPPED_CHERRY_LOG:RED;
        var accent=tier==1?CHERRY_PLANKS:BRONZE;
        apron(p,left,near,right,far,top,4,accent);
        for(int z:new int[]{near,far}){
            int s=z==near?-1:1;
            // The ground-floor entrance and all interior stair landings stay clear.
            for(int x=left;x+4<=right;x+=4){
                if(tier==0 && s==-1 && x>=22 && x<34)continue;
                screen(p,x,floor+2,z,x+4,5,timber);
            }
            for(int x=left;x<=right;x++){
                if(tier==0 && s==-1 && x>=24 && x<=32)continue;
                int i=x-left;
                p.put(x,floor+1,z+s,DARK_OAK_PLANKS);
                p.put(x,floor+2,z+s,i%4==0?timber:MANGROVE_FENCE);
                if(i%4==0){
                    p.post(x,floor+2,z+s,top-1,timber);
                    p.put(x,top-3,z+s,WOOD);
                    p.put(x,top-2,z+s*2,RED);
                    p.put(x,top-2,z+s*3,BRONZE);
                }else if(i%8==2){
                    p.lamp(x,top-3,z+s*3,1,tier==3);
                }
            }
            if(tier<3){
                int lip=z+s*5;
                brow(p,28,top,Math.min(lip,z),Math.max(lip,z),9-tier,4,AMBER);
                p.panel(26,top+2,lip,new net.minecraft.world.level.block.Block[]{RED,AMBER,OCHRE_FROGLIGHT},
                    "  1  "," 121 ","11211","  1  ");
            }
        }
        for(int x:new int[]{left,right}){
            int s=x==left?-1:1;
            for(int z=near;z<=far;z++){
                int bay=Math.min(z-near,far-z)%4;
                p.put(x+s,floor+1,z,DARK_OAK_PLANKS);
                if(bay==0){
                    p.post(x+s,floor+2,z,top-1,timber);
                    p.put(x+s,top-3,z,WOOD);
                    p.put(x+s*2,top-2,z,RED);
                    p.put(x+s*3,top-2,z,BRONZE);
                }else{
                    p.put(x+s,floor+2,z,MANGROVE_FENCE);
                    for(int i=3;i<=5;i++)p.put(x,floor+i,z,i==3 || bay==2?OCHRE_FROGLIGHT:STAINED_GLASS.orange());
                    if(bay==2 && (z-near)%8<4)p.lamp(x+s*3,top-3,z,1,tier==3);
                }
            }
        }
    }

    private static int ridge(int step){
        double u=1-Math.abs(step)/19.0;
        return 43+(int)Math.round(14*u*(.88+.12*u))+(Math.abs(step)>17?1:0);
    }

    private static void greatRoof(Stonework p){
        for(int step=-19;step<=19;step++){
            int x=28+step;
            int h=ridge(step);
            var facing=step<0?EAST:WEST;
            for(int z=21;z<=65;z++){
                int end=Math.min(z-21,65-z);
                int lift=end==0?1:0;
                if(end==2)p.post(x,43,z,h-1,INK);
                p.put(x,h+lift,z,INK);
                if(step%5==0)p.put(x,h+1+lift,z,POLISHED_BLACKSTONE_BRICK_SLAB);
                else p.stair(x,h+1+lift,z,DEEPSLATE_TILE_STAIRS,facing);
                if(end<=1){
                    p.put(x,h+lift-1,z,end==0?AMBER:RED);
                    if(end==0 && step!=0 && ridge(step-Integer.signum(step))>h)
                        p.put(x,h+lift,z,AMBER);
                    p.put(x,h+lift-2,z,WOOD);
                }
            }
        }
        for(int z:new int[]{21,65}){
            int inside=z==21?1:-1;
            for(int side:new int[]{-1,1}){
                ear(p,side,z+inside*5,inside);
                int eye=28+side*8;
                var colors=new net.minecraft.world.level.block.Block[]{
                    POLISHED_BLACKSTONE,AMBER,OCHRE_FROGLIGHT,SHROOMLIGHT};
                String[] eyeRows={"        00","  01111130"," 132202231","0322202230","011220200 ","  01110   "};
                for(int i=0;i<eyeRows.length;i++)for(int j=0;j<eyeRows[i].length();j++){
                    char mark=eyeRows[i].charAt(j);
                    if(mark!=' ')p.put(eye+side*(j-5),49-i,z+inside,colors[mark-'0']);
                }
                for(int n=0;n<3;n++){
                    int start=28+side*6;
                    p.rib(start,43-n,z,start+side*6,44-2*n,z,BRONZE);
                }
            }
            p.panel(26,55,z,new net.minecraft.world.level.block.Block[]{INK,BRONZE,AMBER,OCHRE_FROGLIGHT},
                "  1  "," 121 ","12321"," 121 ","  1  ");
            p.post(28,56,z,59,BRONZE);
            p.put(28,60,z,END_ROD);
        }
        // Sorin mast and its graduated rings, above the ridge light.
        p.post(28,58,43,65,RED);
        for(int i=0;i<3;i++){
            int y=59+i*2,r=3-i;
            p.box(28-r,y,43-r,28+r,y,43+r,INK);
            p.frame(28-r,y,43-r,28+r,43+r,AMBER);
        }
        p.put(28,65,43,BRONZE);
        p.put(28,66,43,OCHRE_FROGLIGHT);
        p.put(28,67,43,END_ROD);
    }

    /** A folded ear has a lit inner face and two dark sloping ridges. */
    private static void ear(Stonework p,int side,int z,int inward){
        for(int h=0;h<=14;h++){
            int a=5+(int)Math.round(h*.7),b=17-h/7;
            for(int d=a;d<=b;d++){
                int x=28+side*d,y=48+h;
                int thick=1+(14-h)/3;
                for(int k=0;k<=thick;k++){
                    boolean inner=k==0 && d>a && d<b;
                    var block=inner?(d==a+1 || d==b-1?RED:h%4==1?OCHRE_FROGLIGHT:CHERRY_PLANKS):INK;
                    p.put(x,y,z+k*inward,block);
                }
                if(d==b || d==a)p.put(x,y,z-inward,POLISHED_BLACKSTONE_BRICKS);
            }
        }
    }
}
