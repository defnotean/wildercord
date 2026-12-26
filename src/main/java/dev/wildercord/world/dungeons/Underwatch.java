package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Three different warnings above the sinkholes. No work crosses the bounds of an adjacent chunk. */
final class Underwatch {
    private Underwatch(){}

    private static final Block ASH=POLISHED_BLACKSTONE;
    private static final Block ROCK=POLISHED_DEEPSLATE;
    private static final Block LIGHT=PEARLESCENT_FROGLIGHT;
    private static final Block GILT=HONEYCOMB_BLOCK;
    private static final Block OIL=OCHRE_FROGLIGHT;
    private static final Block INK=CONCRETE.black();
    private static final Block AQUA=STAINED_GLASS.cyan();
    private static final Block VIOLET=STAINED_GLASS.magenta();
    private static final Block VEIN=CRYING_OBSIDIAN;
    private static final Block JADE=DARK_PRISMARINE;
    private static final Block REED=PRISMARINE_BRICKS;
    private static final Block CRUST=MOSSY_STONE_BRICKS;
    private static final Block RIME=STAINED_GLASS.lightBlue();
    private static final Block HEART=SEA_LANTERN;
    private static final Block SNOWCAP=SNOW_BLOCK;
    private static final Block CLAW=POLISHED_DIORITE;

    private static void descent(Stonework q,int top,int near,boolean mine){
        // Leave the old winding route in place. A continuous service
        // ladder climbs the front wall, well away from the plunge pool.
        Block backing=mine?STRIPPED_SPRUCE_LOG:CRUST;
        Block tread=mine?SPRUCE_PLANKS:MOSSY_COBBLESTONE;
        for(int a=-2;a<=2;a++)for(int z=-near;z<=-4;z++){
            if(z==-4 && a!=0 && Math.abs(a)<2)continue;
            q.pile(a,top-2,z,backing);
            q.put(a,top-1,z,a==0?tread:backing);
            q.post(a,top,z,top+3,AIR);
        }
        for(int h=4;h<top;h++){
            q.put(0,h,-4,h%6==0?(mine?LIGHT:OIL):backing);
            q.put(0,h,-2,AIR);
            q.put(0,h,-3,LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,NORTH));
        }
        q.post(0,top,-3,top+2,AIR);
        for(int a:new int[]{-1,1}){
            q.post(a,top-3,-4,top-1,backing);
            q.post(a,top-3,-3,top-1,tread);
            q.post(a,top,-4,top+2,AIR);
            q.post(a,top,-3,top+2,AIR);
            q.post(2*a,top,-5,top+1,mine?SPRUCE_FENCE:MOSSY_COBBLESTONE_WALL);
            q.put(2*a,top+2,-5,mine?SOUL_LANTERN:LANTERN);
        }
        for(int z=-3;z<=3;z++)for(int x=-2;x<=2;x++){
            if(Math.abs(x)<2 && Math.abs(z)<3)continue;
            if(z==-3 && x==0)continue;
            q.put(x,3,z,tread);
            q.post(x,4,z,6,AIR);
        }
        q.put(0,3,-3,tread);
        q.put(0,3,4,tread);
        q.post(0,4,4,5,AIR);
    }

    static void spinner(Stonework p,int top){
        if(top<12 || top>36)return;
        var q=p.at(22,top,7,NORTH);
        // Two canted trestles and a brake wheel above the first sheave.
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{10,16}){
                int u=s*7;
                for(int a=-1;a<=1;a++){
                    q.pile(u+a,-1,z,COBBLESTONE);
                    q.post(u+a,0,z,3,ROCK);
                }
                q.rib(u,2,z,s*3,29,z,BEAM);
                q.rib(u+s,2,z,s*4,29,z,STRIPPED_SPRUCE_WOOD);
                q.rib(u,2,z+1,s*3,29,z+1,DARK_OAK_WOOD);
                q.rib(u,1,z,0,11,z,BEAM);
                q.rib(u-s,12,z,0,20,z,BEAM);
                q.rib(u-2*s,21,z,0,28,z,DARK_OAK_WOOD);
            }
            q.rib(7*s,2,10,6*s,9,16,BEAM);
            q.rib(6*s,9,16,4*s,21,10,DARK_OAK_WOOD);
            q.rib(4*s,21,10,3*s,28,16,BEAM);
            q.post(3*s,28,13,32,BEAM);
            q.put(3*s,33,13,DEEPSLATE_TILE_SLAB);
            q.lamp(3*s,26,10,2,true);
        }
        for(int y:new int[]{8,20,27}){
            int r=y==8?7:y==20?6:5;
            for(int z:new int[]{10,16})rail(q,-r,y,z,r,STRIPPED_SPRUCE_LOG);
            q.frame(-r,y,9,r,17,ASH);
            q.frame(-r,y+1,9,r,17,DARK_OAK_FENCE);
        }
        q.box(-5,27,9,5,27,17,TAR.solid());
        q.box(-3,28,10,3,28,16,FIR.solid());
        rail(q,-4,32,13,4,DARK_OAK_LOG);
        q.put(0,33,13,ROCK);
        q.put(0,34,13,SOUL_LANTERN);
        for(int a=-4;a<=4;a++)for(int b=-4;b<=4;b++){
            int d=a*a+b*b;
            if(d>19 || (d<11 && a!=0 && b!=0))continue;
            q.put(a,26+b,8,d>=11?ASH:RUSSET);
            if(d>=11)q.put(a,26+b,7,CRIMSON_HYPHAE);
        }
        q.put(0,26,7,ROCK);
        q.rib(0,26,7,0,20,2,IRON_CHAIN);
        q.post(0,7,0,19,IRON_CHAIN);
        // A heavy winch body with an articulated carapace in front.
        for(int z=-1;z<=11;z++){
            double t=(z-5)/6.5;
            int h=14+z/3,r=2+(int)Math.round(4*Math.sqrt(1-t*t));
            for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
                if(i*i+j*j*1.5>r*r+1)continue;
                Block b=Math.abs(i)==r || j>r/2?ASH:j<0?DEEPSLATE_TILES:CRIMSON_HYPHAE;
                if(z%3==1 && j>=0)b=(i%3==0?STRIPPED_CRIMSON_HYPHAE:BEAM);
                q.put(i,h+j,z,b);
            }
        }
        for(int s:new int[]{-1,1})for(int j=0;j<4;j++){
            int z=j*3,k=s*(10+j%2*3),h=20+j%2*3,w=-3+j*6;
            int foot=(j==0||j==3?15:19)*s,end=-5+j*8,elbow=(j==0||j==3?13:17)*s;
            arm(q,4*s,14+j,z,k,h,w);
            arm(q,k,h,w,elbow,12+j%2,end+1);
            arm(q,elbow,12+j%2,end+1,foot,2,end);
            q.box(k-1,h-1,w-1,k+1,h+1,w+1,ASH);
            q.put(k,h,w-2,STRIPPED_CRIMSON_HYPHAE);
            q.put(k,h+1,w,AMETHYST_BLOCK);
            for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
                q.pile(foot+a,-1,end+b,DEEPSLATE_BRICKS);
                q.post(foot+a,0,end+b,2,ROCK);
            }
            q.frame(foot-1,2,end-1,foot+1,end+1,ASH);
            q.put(foot,1,end-1,LIGHT);
            q.put(foot,1,end-2,VIOLET);
            q.lamp(k,h-2,w,3+j,true);
            q.post(k-s,h-6-j,w,h-2,COBWEB);
            if(j==0 || j==3){
                q.rib(k-2*s,h-5,w,elbow,11,end+1,COBWEB);
                q.rib(foot,3,end,foot-s*3,6,end+1,COBWEB);
            }
        }
        for(int s:new int[]{-1,1}){
            q.box(s<0?-5:1,12,-1,s<0?-1:5,16,1,ASH);
            for(int j=0;j<3;j++){
                int x=(1+2*j)*s,y=13+j,z=j==0?-3:j==1?-2:-1;
                q.post(x,y-1,z+1,y+1,LIGHT);
                q.post(x,y-1,z,y+1,VIOLET);
                q.put(x,y+2,z,CRIMSON_HYPHAE);
                q.put(x,y-2,z,BLACKSTONE_WALL);
                q.put(x,y,z-1,j==0?STAINED_GLASS.pink():VIOLET);
            }
            q.rib(s*4,12,-1,s*3,9,-3,ASH);
            q.rib(s*3,9,-3,s*2,8,-3,PURPUR_BLOCK);
            q.put(s*2,7,-3,END_ROD);
            q.rib(s*4,17,-1,s,16,-3,BEAM);
            q.rib(s*4,18,-1,s,17,-3,DEEPSLATE_BRICKS);
        }
        q.post(0,11,-2,16,CRIMSON_HYPHAE);
        // Pale knots overhead mark the actual nest. Keep pillars, egg
        // spawns, the descent thread and the silk pickup untouched.
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4+.18;
            int x=22+(int)Math.round(12*Math.cos(a)),z=45+(int)Math.round(12*Math.sin(a));
            int h=SilkHollowPiece.dome(SilkHollowPiece.reach(x,z));
            if(h<12)continue;
            p.post(x,h-4,z,h,COBWEB);
            p.put(x,h-4,z,LIGHT);
            p.put(x,h-5,z,VIOLET);
            p.put(x,h-6,z,COBWEB);
            for(int s:new int[]{-1,1}){
                p.put(x+s,h-4,z,VIOLET);
                p.put(x,h-4,z+s,VIOLET);
                p.put(x+s,h-3,z,WOOL.white());
                p.put(x,h-3,z+s,WOOL.lightGray());
                p.rib(x+2*s,h,z,x+s,h-3,z,COBWEB);
            }
            p.put(x,3,z,CRIMSON_HYPHAE);
        }
        // A pale cross in the ground picks out the recoverable skein
        // even from the far side of the lair.
        for(int s:new int[]{-1,1}){
            p.put(22+s,3,48,LIGHT);
            p.put(22+s*2,3,48,AMETHYST_BLOCK);
            p.put(22,3,48+s,AMETHYST_BLOCK);
        }
        for(int z:new int[]{14,22,26}){
            p.put(22,7,z,LIGHT);
            p.put(22,6,z,VIOLET);
        }
        descent(p.at(22,0,7,NORTH),top,7,true);
    }

    private static void arm(Stonework p,int x,int y,int z,int u,int v,int w){
        p.rib(x,y,z,u,v,w,ASH);
        p.rib(x,y+1,z,u,v+1,w,CRIMSON_HYPHAE);
        p.rib(x,y-1,z,u,v-1,w,BEAM);
        p.rib(x+1,y,z,u+1,v,w,POLISHED_BLACKSTONE_BRICKS);
        p.rib(x-1,y,z,u-1,v,w,ROCK);
        p.rib(x,y,z+1,u,v,w+1,BEAM);
    }

    static void wyrm(Stonework p,int top){
        if(top<8 || top>26)return;
        var head=p.at(20,top,0,NORTH);
        // Open jaw. The slot below the teeth follows the old descending
        // cleft. Deep blue ice at the palate sets off the pale fangs.
        for(int z=0;z<=24;z++){
            int w=z<3?4+z:z<10?6+z/3:z<=17?10:10-(z-17);
            int low=z<=3?14-z/2:14-z/3;
            int high=z<4?17+z/2:z<=10?19+(z-4)/2:z<=15?22:22-(z-15);
            if(z>=14)low=9-(z-14);
            for(int x=-w;x<=w;x++){
                int a=Math.abs(x);
                int crown=high-a*a/(w+2);
                int rim=low+Math.max(0,(w-a-2)/2);
                if(a<=3)rim=Math.max(5,rim);
                int floor=Math.max(a<4?5:0,rim);
                if(z>=12 && a<=5)continue;
                if(crown<floor)continue;
                head.post(x,floor,z,crown,a==w?BLUE_ICE:PACKED_ICE);
                head.put(x,floor,z,(a+z)%3==0?RIME:BLUE_ICE);
                if(a<w-1 && z%4!=0)head.put(x,crown,z,SNOWCAP);
                if(a==0 || a==1)head.put(x,crown,z,z%5==0?BLUE_ICE:PACKED_ICE);
                if(a>=4 && (z==6 || z==13 || z==18))head.put(x,crown+1,z,CLAW);
            }
            if(z>=12){
                // Back of the head, with an open throat instead of an
                // ice plug over the lower half of the walking ramp.
                int y=Math.max(7,high-3);
                if(w>=4){
                    head.box(-5,y,z,5,high,z,PACKED_ICE);
                    head.across(-4,y,z,4,BLUE_ICE);
                    head.put(0,y,z,z%4==0?HEART:RIME);
                }
            }
            for(int s:new int[]{-1,1}){
                int x=(w-1)*s;
                int y=Math.max(6,low);
                if(z<=15){
                    int tooth=z%3==1?4:z%3==2?1:0;
                    if(z==1)tooth=6;
                    head.post(x,y-tooth,z,y+1,z%3==1?MILK:CLAW);
                    if(tooth>=3){
                        head.put(x,y-tooth-1,z,DIORITE_WALL);
                        head.put(x,y-tooth-2,z,END_ROD.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.EndRodBlock.FACING,DOWN));
                    }
                    head.put(x,y+2,z,BLUE_ICE);
                    if(z>=6)head.put(x+s,y+3,z,PACKED_ICE);
                }
                if(z<19){
                    int jaw=z<5?5:z<=14?z/2+3:9;
                    x=jaw*s;
                    int lip=z<4?2:z<10?3:3+(z-10)*2;
                    int base=Math.max(-1,lip-4);
                    for(int k=0;k<=2;k++){
                        head.pile(x+k*s,-1,z,BLUE_ICE);
                        head.post(x+k*s,-1,z,base+3,BLUE_ICE);
                        head.post(x+k*s,base+1,z,lip,k==1?PACKED_ICE:CLAW);
                    }
                    head.put(x,lip,z,PACKED_ICE);
                    if(z%3==0){
                        int depth=z==3?3:2;
                        head.post(x,lip+1,z,lip+depth,MILK);
                        head.put(x,lip+depth+1,z,DIORITE_WALL);
                    }
                }
            }
        }
        for(int s:new int[]{-1,1}){
            // Root each cheek clear of the camp. Dark marking, glass
            // pupil and glint sit at three different depths.
            for(int z=10;z<=17;z++){
                int x=s*10,u=x+s;
                head.pile(x,-1,z,BLUE_ICE);
                head.post(x,0,z,16,BLUE_ICE);
                head.post(x,8,z,14,PACKED_ICE);
                int h=14+(z-10)/2;
                head.post(u,h-2,z,h+1,BLUE_ICE);
                if(z>=11 && z<=15){
                    head.post(u,h-1,z,h,HEART);
                    head.put(u+s,h-1,z,AQUA);
                    head.put(u+s,h,z,z==13?JADE:RIME);
                }
                head.put(u,h+2,z,CLAW);
                head.put(u+s,h+1,z,PACKED_ICE);
            }
            head.rib(s*4,15,0,s*7,16,9,BLUE_ICE);
            head.rib(s*4,16,0,s*7,17,9,PACKED_ICE);
            head.post(s*3,16,0,17,JADE);
            head.put(s*3,18,0,SNOWCAP);
            head.put(s*6,16,8,HEART);
            head.post(s*6,15,7,16,AQUA);
            // Swept-back horns, one high, one low. Their bases flare
            // into a fan of broken spurs behind the eye.
            horn(head,s*7,18,13,s*11,25,20,s*15,32,31);
            horn(head,s*11,13,16,s*14,19,22,s*19,23,28);
            horn(head,s*9,10,15,s*13,12,20,s*17,12,26);
            for(int i=0;i<4;i++){
                int x=(13+i*2)*s,z=i*4+2,h=3+i*3;
                head.pile(x,-1,z,BLUE_ICE);
                head.post(x,-1,z,h,PACKED_ICE);
                head.post(x-s,-1,z,h-2,BLUE_ICE);
                head.post(x-s,h-2,z+1,h-1,CLAW);
                head.rib(x,h,z,x,h+2,z+1,SNOWCAP);
            }
            for(int z=0;z<10;z+=3){
                int x=(9+z/3)*s;
                head.pile(x,-1,z,PACKED_ICE);
                head.post(x,-1,z,1,PACKED_ICE);
                head.put(x,2,z,BLUE_ICE);
                head.put(x,3,z,SOUL_LANTERN);
            }
        }
        // Set the back of the skull into the glacier. The throat is
        // visible through the jaws with the open cut continuing below it.
        for(int z=0;z<=24;z++)for(int a=-15;a<=15;a++){
            int abs=Math.abs(a);
            if(z>17 && abs<=10){
                int h=12-(z-18)/2+(abs<6?1:0);
                head.post(a,0,z,h,abs<6?BLUE_ICE:PACKED_ICE);
                if(z==18){
                    int d=abs*abs+(h-8)*(h-8);
                    head.post(a,0,17,h-1,abs<5?BLUE_ICE:CLAW);
                    if(abs<4)head.post(a,1,17,10-abs,abs==3?AQUA:RIME);
                    if(d<50)head.put(a,6,18,HEART);
                }
                head.put(a,h,z,SNOWCAP);
            }
            if(abs<6 || z>18 || abs>13+z%3)continue;
            head.pile(a,-2,z,BLUE_ICE);
            head.put(a,-1,z,abs>10?SNOWCAP:(a+z)%4==1?BLUE_ICE:PACKED_ICE);
            if(abs>=12 && (a*a+z*7)%9==1)head.put(a,0,z,SNOWCAP);
        }
        for(int s:new int[]{-1,1}){
            head.rib(4*s,14,0,10*s,17,4,CLAW);
            head.rib(5*s,15,0,10*s,18,4,PACKED_ICE);
            head.rib(5*s,18,3,10*s,21,7,BLUE_ICE);
            for(int i=0;i<4;i++){
                int x=(6+i)*s,y=16+i/2,z=3+i/2;
                head.post(x,y,z-1,y+1,i==1?JADE:HEART);
                head.post(x,y,z-2,y+1,i==1?JADE:AQUA);
                head.put(x,y+2,z-2,BLUE_ICE);
                head.put(x,y+3,z-2,SNOWCAP);
                head.put(x,y-1,z-1,PACKED_ICE);
            }
            for(int z=0;z<=13;z++){
                int h=1+z/3+(z%3==1?1:0);
                head.post(11*s,-1,z,h,BLUE_ICE);
                head.post(12*s,-1,z,h-1,PACKED_ICE);
                head.put(11*s,h,z,SNOWCAP);
            }
        }
        for(int i=0;i<6;i++){
            int z=10+i*2;
            int h=22-Math.max(0,z-15);
            head.rib(0,h,z,0,h+4,z+3,BLUE_ICE);
            head.rib(0,h,z+1,0,h+5,z+4,CLAW);
            for(int s:new int[]{-1,1})head.rib(s,h,z,s,h+2,z+2,PACKED_ICE);
        }
        // Replace a line of ceiling blocks above the drift with a
        // natural skylight. Nothing warm is close to ordinary ice.
        for(int z=25;z<=32;z++){
            p.put(20,9,z,z%3==0?HEART:RIME);
            p.put(20,10,z,BLUE_ICE);
        }
        for(int[] pos:GlacierDenPiece.PILLARS){
            int x=pos[0],z=pos[1];
            p.put(x,10,z,HEART);
            p.put(x,7,z,VEIN);
            p.put(x,6,z,RIME);
            p.put(x,5,z,VEIN);
        }
        for(int x:new int[]{16,24}){
            p.put(x,10,57,HEART);
            p.post(x,11,57,14,BLUE_ICE);
            p.put(x,9,57,RIME);
            p.put(x,8,57,DIORITE_WALL);
            p.put(x,9,58,PACKED_ICE);
        }
        for(int j=0;j<16;j++){
            double a=j*Math.PI/8;
            int x=20+(int)Math.round(10*Math.cos(a)),z=48+(int)Math.round(10*Math.sin(a));
            int h=GlacierDenPiece.dome(GlacierDenPiece.reach(x,z));
            if(h<13)continue;
            p.put(x,h,z,HEART);
            for(int s:new int[]{-1,1}){
                p.put(x+s,h,z,RIME);
                p.put(x,h,z+s,PACKED_ICE);
            }
            p.post(x,h-1-(j%3),z,h-1,RIME);
        }
    }

    private static void horn(Stonework q,int x,int y,int z,int u,int v,int w,int a,int b,int c){
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)
            q.rib(x+i,y+j,z,u+i,v+j,w,j==1?CLAW:j==0?PACKED_ICE:BLUE_ICE);
        q.rib(u,v-1,w,a,b-1,c,BLUE_ICE);
        q.rib(u,v,w,a,b,c,PACKED_ICE);
        q.rib(u,v+1,w,a,b+1,c+1,SNOWCAP);
    }

    static void coil(Stonework p,int top){
        if(top<14 || top>41)return;
        var q=p.at(24,top,8,NORTH);
        // A collapsed green ziggurat sits behind the daylight shaft.
        // The old mouth remains visible from straight down the trail.
        for(int a=-17;a<=17;a++)for(int b=-3;b<=25;b++){
            int w=Math.max(Math.abs(a),Math.abs(b-10));
            if(w>16 || Math.abs(a)+Math.abs(b-10)>25 || (b<7 && Math.abs(a)<6))continue;
            int h=Math.min(10,Math.max(0,16-w)/2*2);
            if(a==0 || Math.abs(a)==4)h=Math.min(h+1,10);
            q.pile(a,-1,b,CRUST);
            q.post(a,-1,b,h,(a+b)%4==0?MOSSY_COBBLESTONE:CRUST);
            q.put(a,h,b,h%4==0?CHISELED_STONE_BRICKS:(a*b)%5==0?MOSS_BLOCK:JADE);
            if(h<5 && Math.floorMod(a*13+b*37,17)==4){
                q.leaf(a,h+1,b,JUNGLE_LEAVES);
                q.leaf(a,h+2,b,AZALEA_LEAVES);
            }
        }
        // Stone from the temple has become scales. Outer belly bands
        // are lighter. Crossing courses in front hide the broken wall.
        for(int k=0;k<=230;k++){
            double t=k*Math.PI/61,d=14-k/34.0;
            int x=(int)Math.round(Math.sin(t)*d);
            int z=11+(int)Math.round(Math.cos(t)*d*.62);
            int h=3+k/16;
            int r=k<10?Math.max(1,k/3):k>220?3:4;
            for(int i=-r;i<=r;i++){
                int a=(int)Math.round(x+Math.sin(t)*i);
                int b=(int)Math.round(z+Math.cos(t)*i);
                int u=(int)Math.round(Math.sqrt(r*r-i*i));
                if(b<6 && Math.abs(a)<=5 && h-u<6)continue;
                for(int j=-u;j<=u;j++){
                    Block scale=j<=-2?CRUST:j==-1?REED:i==r?JADE:j==u?VERDIGRIS:JADE;
                    if((k%13)<=1 && i>=1)scale=j<0?CRUST:MOSS_BLOCK;
                    if(i>=r-1 && j==0 && k%17==1)scale=GILT;
                    q.put(a,h+j,b,scale);
                }
            }
        }
        // Back of the neck and flared mantle. The bend brings both
        // fangs out into daylight instead of hiding them in the canopy.
        for(int i=0;i<=18;i++){
            int x=(int)Math.round(8*Math.cos((i-6)*.141));
            int z=15-(int)Math.round(.78*i);
            int y=14+(int)Math.round(i*.82);
            int r=i<9?4:3;
            for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
                if(a*a+b*b>r*r+1)continue;
                Block cell=b<0 && Math.abs(a)<=2?CRUST:b<1?REED:a%3==0?JADE:VERDIGRIS;
                q.post(x+a,y-1,z+b,y+1,cell);
                if(i%4==0 && b==-r)q.put(x+a,y,z+b,GILT);
            }
        }
        for(int s:new int[]{-1,1}){
            for(int i=0;i<=9;i++){
                int x=5+s*(5+i),z=6+i/3;
                int h=31-i/3,base=15+i;
                q.post(x,base,z,h,JADE);
                q.post(x,base,z+1,h-1,MOSS_BLOCK);
                q.post(x,h-3,z,h,VERDIGRIS);
                q.post(x,base,z-1,h-3,i%3==0?REED:JADE);
                q.put(x,h,z,GILT);
                if(i%2==0)q.put(x,h-1,z-1,REED);
                if(i>=5 && i%2==1){
                    q.post(x,base-1,z,base+1,MOSS_BLOCK);
                    q.leaf(x,base-2,z,AZALEA_LEAVES);
                    q.leaf(x,base-3,z,JUNGLE_LEAVES);
                }
            }
        }
        // Rows of overlapping scales. The wedge widens at the eyes.
        for(int z=-6;z<=5;z++){
            int x=-3+(z+5)/2;
            int w=z<-4?3:z<=1?6:5;
            int y=25+(z+6)/4;
            for(int a=-w;a<=w;a++){
                int h=32+(z+6)/4-Math.abs(a)/2-(z<-3?2:0);
                q.post(x+a,y,z,h,JADE);
                q.put(x+a,y,z,a%2==0?CRUST:REED);
                q.put(x+a,y+1,z,(z+a)%4==0?GILT:VERDIGRIS);
                q.put(x+a,h,z,(a+z)%3==1?MOSS_BLOCK:VERDIGRIS);
                if(Math.abs(a)<=1){
                    q.put(x+a,h+1,z,REED);
                    q.put(x+a,h+2,z,JADE);
                }
            }
        }
        for(int s:new int[]{-1,1}){
            int x=-1+4*s;
            q.rib(x,30,-5,x+2*s,31,0,ASH);
            q.post(x,29,-5,31,ASH);
            q.put(x,30,-6,OIL);
            q.put(x,29,-6,GILT);
            q.put(x+s,30,-5,OIL);
            q.rib(x-s,31,-6,x+2*s,32,-3,REED);
            q.rib(x,32,-5,x+3*s,33,0,JADE);
            q.rib(x+2*s,31,-3,x+4*s,35,2,REED);
            q.rib(x+4*s,35,2,x+4*s,38,4,GILT);
            q.put(x+4*s,39,4,LIGHTNING_ROD.waxed().exposed());
            q.put(-3+s,28,-7,INK);
            q.put(-3+s,29,-7,REED);
            q.rib(x-s,31,-7,x+s,32,-6,JADE);
            q.post(x,29,-7,30,OIL);
            q.post(x+s,29,-7,30,STAINED_GLASS.yellow());
            q.post(x-s,29,-7,30,INK);
            q.put(x,28,-7,JADE);
            q.rib(x+2*s,32,-3,x+5*s,31,4,REED);
            int fang=-3+s*3;
            q.post(fang,20,-5,25,GILT);
            q.post(fang,21,-4,25,OIL);
            q.post(fang,22,-6,25,OCHRE);
            q.post(fang,18,-4,21,MILK);
            q.post(fang,16,-3,18,BONE_BLOCK);
            q.put(fang,16,-2,BONE_BLOCK);
            q.put(fang,15,-2,DIORITE_WALL);
            q.put(fang,14,-2,END_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.EndRodBlock.FACING,DOWN));
            q.rib(2+4*s,25,1,2+3*s,22,-1,RUSSET);
            // Approach. Pairs of stone cobras along the lower parapet.
            int u=s*17;
            for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
                q.pile(u+a,-1,b,ROCK);
                q.post(u+a,0,b,2,CRUST);
            }
            for(int i=3;i<=15;i++){
                int w=i<6?2:i<11?1:2;
                octagon(q,u,i,0,w,i%3==0?CRUST:JADE,REED);
                q.put(u,i,-w,i%4==0?OIL:VERDIGRIS);
            }
            q.box(u-2,14,-3,u+2,17,1,JADE);
            q.box(u-1,14,-5,u+1,16,-3,REED);
            for(int i:new int[]{-1,1}){
                q.put(u+2*i,16,-4,OIL);
                q.post(u+i,12,-5,14,GILT);
                q.put(u+2*i,17,-4,VERDIGRIS);
            }
            q.box(u-1,18,-1,u+1,18,1,MOSS_BLOCK);
            q.leaf(u,19,-1,AZALEA_LEAVES);
        }
        // The glow through the pool is the same gold as the fangs.
        // Fireflies inside the roots stay flush with the ground.
        for(int i=0;i<6;i++){
            double t=i*Math.PI/3+.4;
            int x=24+(int)Math.round(Math.cos(t)*4);
            int z=41+(int)Math.round(Math.sin(t)*4);
            p.put(x,4,z,i%2==0?SHROOMLIGHT:VERDANT_FROGLIGHT);
            p.put(24+(int)Math.round(Math.cos(t)),7+(i%3),41+(int)Math.round(Math.sin(t)),SHROOMLIGHT);
        }
        p.put(25,3,35,VERDANT_FROGLIGHT);
        p.put(23,3,35,VERDANT_FROGLIGHT);
        p.put(24,7,14,SHROOMLIGHT);
        p.put(25,7,18,SHROOMLIGHT);
        for(int i=0;i<12;i++){
            double t=i*Math.PI/6;
            int x=24+(int)Math.round(11*Math.sin(t)),z=41+(int)Math.round(11*Math.cos(t));
            p.put(x,0,z,OIL);
            p.put(x+1,0,z,REED);
            p.put(x-1,0,z,JADE);
            p.put(x,0,z+1,JADE);
            p.put(x,0,z-1,REED);
            int h=SerpentGrovePiece.dome(Math.hypot(x-24,z-41));
            p.put(x,h,z,SHROOMLIGHT);
            p.leaf(x,h-1,z,FLOWERING_AZALEA_LEAVES);
            for(int s:new int[]{-1,1}){
                p.leaf(x+s,h-1,z,JUNGLE_LEAVES);
                p.leaf(x,h-1,z+s,AZALEA_LEAVES);
            }
        }
        descent(p.at(24,0,8,NORTH),top,8,false);
    }
}
