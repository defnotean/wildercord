package dev.wildercord.world.dungeons;

import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.DungeonPiece.noise;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The old seed house. Copper butterflies unfold over a conservatory
 * carried on an arcade, so water and daylight pass below the beds. */
final class GlassConservatory {
    private GlassConservatory() {}
    private static final Block JADE=CUT_COPPER.waxed().oxidized();
    private static final Block RIB=CUT_COPPER.waxed().weathered();
    private static final Block VENT=COPPER_GRATE.waxed().oxidized();
    private static final Block CAP=CUT_COPPER_STAIRS.waxed().oxidized();
    private static final Block GILT=CUT_COPPER.waxed().exposed();
    private static final Block FROST=STAINED_GLASS.lightBlue();
    private static final Block HONEY=STAINED_GLASS.yellow();
    private static final int[] ROOF={10,12,13,14,15,15,16,16,16,17,17,17,17,17};
    private static final int[] PIERS={1,10,18,26,35};

    static void build(Stonework p){
        arches(p);
        bolster(p);
        glass(p);
        arbour(p,7,10,1);
        arbour(p,21,27,-1);
        for(int z:new int[]{1,35}){
            facade(p,z);
            for(int x:new int[]{1,27})turret(p,x,z);
        }
        wings(p,12,1);
        wings(p,24,-1);
    }

    private static void arches(Stonework p){
        for(int z:PIERS)for(int x:new int[]{1,10,18,27}){
            for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
                if(Math.abs(i)+Math.abs(j)>1)continue;
                p.pile(x+i,-1,z+j,noise(x+i,z+j)<34?MOSSY_STONE_BRICKS:STONE_BRICKS);
            }
        }
        for(int x:new int[]{1,27}){
            for(int i=1;i<PIERS.length;i++)for(int z=PIERS[i-1];z<=PIERS[i];z++){
                int d=Math.min(z-PIERS[i-1],PIERS[i]-z);
                int bottom=d<2?-4:d==2?-2:-1;
                p.post(x,bottom,z,-1,d==0?CHISELED_STONE_BRICKS:STONE_BRICKS);
                if(d==2)p.corbel(x,-3,z,STONE_BRICK_STAIRS,z-PIERS[i-1]==2?SOUTH:NORTH);
                p.ledge(x==1?0:28,-1,z,STONE_BRICK_SLAB);
            }
        }
        for(int z:new int[]{1,35})for(int x=1;x<=27;x++){
            int d=Math.min(Math.min(Math.abs(x-10),Math.abs(x-18)),Math.min(x-1,27-x));
            p.post(x,d<2?-4:d==2?-2:-1,z,-1,d==0?CHISELED_STONE_BRICKS:STONE_BRICKS);
            if(x!=14)p.ledge(x,-1,z==1?0:36,STONE_BRICK_SLAB);
        }
    }

    private static void bolster(Stonework p){
        // Express the load path below the glass. Each face has a carved
        // springing over a wider foot and pockets of tree roots.
        for(int x:new int[]{1,10,18,27})for(int z:new int[]{1,35}){
            int side=z==1?-1:1;
            p.post(x,-4,z+side,-1,CHISELED_STONE_BRICKS);
            for(int sign:new int[]{-1,1}){
                if(x==1 && sign<0 || x==27 && sign>0)continue;
                p.post(x+sign,-3,z+side,-1,MOSSY_STONE_BRICKS);
                p.put(x+2*sign,-1,z+side,STONE_BRICKS);
                p.corbel(x+2*sign,-2,z+side,STONE_BRICK_STAIRS,sign>0?WEST:EAST);
                p.corbel(x+3*sign,-1,z+side,STONE_BRICK_STAIRS,sign>0?WEST:EAST);
            }
        }
        for(int x:new int[]{0,28}){
            int side=x==0?1:-1;
            for(int z:PIERS){
                p.post(x,-4,z,-1,CHISELED_STONE_BRICKS);
                for(int sign:new int[]{-1,1}){
                    if(z==1 && sign<0 || z==35 && sign>0)continue;
                    p.post(x,-3,z+sign,-1,MOSSY_STONE_BRICKS);
                    p.corbel(x,-2,z+2*sign,STONE_BRICK_STAIRS,sign>0?SOUTH:NORTH);
                }
                int k=z==35?-1:1;
                p.pile(x,-4,z+k,MANGROVE_ROOTS);
                p.pile(x+side,-4,z+k,DARK_OAK_LOG);
                p.pile(x+side*2,-3,z+k,MOSSY_COBBLESTONE);
            }
        }
    }

    /** Train a pair of heavy hanging azalea beds over the guards.
     * Keep daylight off the archer's starting position and the nearby path. */
    private static void arbour(Stonework p,int x,int z,int side){
        for(int a=-4;a<=4;a++)for(int b=-5;b<=5;b++){
            int u=x+a,v=z+b;
            if(u==9 && v==12 || u==19 && v==24)continue;
            if((u==5 || u==23) && (v==6 || v==12 || v==26 || v==32))continue;
            int r=a*a*3+2*b*b;
            if(r>55)continue;
            int n=noise(u,v);
            if(r<41){
                p.put(u,7,v,Math.abs(a)==2 || Math.abs(b)==3?STRIPPED_DARK_OAK_LOG:ROOTED_DIRT);
                p.put(u,8,v,MOSS_BLOCK);
                if(n<38)p.put(u,9,v,n<13?FLOWERING_AZALEA:AZALEA);
            }
            if(r>=32){
                for(int d=0;d<1+n%3;d++)
                    p.leaf(u,8-d,v,(n+d)%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }else if(n<12)p.put(u,6,v,HANGING_ROOTS);
        }
        for(int a:new int[]{-2,2})for(int b:new int[]{-3,3}){
            int u=x+a,v=z+b;
            p.post(u,8,v,ROOF[13-Math.abs(14-u)]-1,IRON_CHAIN);
            p.put(u,7,v,JADE);
        }
        p.put(x+3*side,7,z,GILT);
        p.lamp(x+3*side,6,z,2,false);
    }

    private static void glass(Stonework p){
        for(int side:new int[]{-1,1}){
            for(int i=0;i<ROOF.length;i++){
                int x=14+side*(13-i);
                int y=ROOF[i],lo=i==0?10:ROOF[i-1];
                for(int z=1;z<=35;z++){
                    boolean rib=z==1 || z==6 || z==12 || z==18 || z==24 || z==30 || z==35;
                    if(z==1 || z==35)p.post(x,10,z,y,GLASS);
                    Block pane=rib?JADE:(i==3 || i==9 || z==17 || z==19)?FROST:GLASS;
                    p.post(x,lo,z,y,pane);
                    if(rib && (i==1 || i==4 || i==7 || i==10))
                        p.stair(x,y+1,z,CAP,side<0?EAST:WEST);
                }
            }
            int x=14+side*13,edge=x+side;
            for(int z=2;z<35;z++){
                p.put(x,1,z,MOSSY_STONE_BRICKS);
                p.put(x,6,z,JADE);
                p.put(x,10,z,RIB);
                p.stair(edge,0,z,STONE_BRICK_STAIRS,side<0?EAST:WEST);
                p.stair(edge,6,z,CAP,side<0?EAST:WEST);
                if(z%6==0){
                    p.post(x,1,z,10,QUARTZ_PILLAR);
                    p.post(edge,1,z,5,STONE_BRICK_WALL);
                    p.put(edge,5,z,CHISELED_STONE_BRICKS);
                    p.put(edge,7,z,VENT);
                    p.corbel(edge,9,z,QUARTZ_STAIRS,side<0?EAST:WEST);
                    p.put(edge,10,z,JADE);
                }else if(z%6==3){
                    p.put(x,5,z,HONEY);
                    p.put(x,9,z,FROST);
                    p.lamp(edge,5,z,1,false);
                }else{
                    int drop=1+noise(x,z)%3;
                    for(int d=0;d<drop;d++)
                        p.leaf(edge,7+d,z,noise(edge+d,z)<34?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                }
            }
        }
        for(int z=2;z<35;z++){
            p.put(14,17,z,z%6==0?OCHRE_FROGLIGHT:VENT);
            p.put(14,18,z,CUT_COPPER_SLAB.waxed().oxidized());
        }
        for(int x:new int[]{9,19})for(int z:new int[]{12,24}){
            p.post(x,2,z,14,QUARTZ_PILLAR);
            for(int y:new int[]{1,5,11,15})p.put(x,y,z,JADE);
            for(int s:new int[]{-1,1}){
                p.rib(x,12,z,x+3*s,15,z,RIB);
                p.rib(x,12,z,x,15,z+3*s,RIB);
                p.leaf(x+s,11,z,FLOWERING_AZALEA_LEAVES);
                p.lamp(x+2*s,13,z,2,false);
            }
        }
        for(int x:new int[]{5,23})for(int z:new int[]{6,12,26,32}){
            p.put(x,14,z,JADE);
            for(int s:new int[]{-1,1}){
                p.leaf(x+s,6,z,FLOWERING_AZALEA_LEAVES);
                p.leaf(x,6,z+s,AZALEA_LEAVES);
            }
        }
    }

    private static void facade(Stonework p,int z){
        int face=z==1?0:36;
        for(int x=2;x<=26;x++){
            if(Math.abs(x-14)>2)p.put(x,1,z,MOSSY_STONE_BRICKS);
            if(x<11 || x>17)p.stair(x,0,face,STONE_BRICK_STAIRS,z==1?NORTH:SOUTH);
            if(Math.abs(x-14)>3)p.put(x,6,z,JADE);
        }
        for(int side:new int[]{-1,1}){
            int jamb=14+side*3;
            p.post(jamb,1,face,5,QUARTZ_PILLAR);
            p.post(jamb,1,z,7,JADE);
            p.put(jamb,1,face,CHISELED_QUARTZ_BLOCK);
            p.corbel(jamb-side,4,face,QUARTZ_STAIRS,side<0?WEST:EAST);
            for(int d:new int[]{6,10}){
                int x=14+side*d;
                p.post(x,1,z,ROOF[13-d]-1,QUARTZ_PILLAR);
                p.post(x,1,face,7,STONE_BRICK_WALL);
                p.put(x,7,face,JADE);
                p.put(x,8,face,OCHRE_FROGLIGHT);
                p.put(x,9,face,VENT);
                p.put(x,10,face,GILT);
            }
            for(int d=4;d<=11;d++){
                int x=14+side*d;
                p.put(x,5,face,CUT_COPPER_SLAB.waxed().oxidized());
                if(d%4!=2){
                    p.leaf(x,6,face,d%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    if(d%3==0)p.leaf(x,7,face,FLOWERING_AZALEA_LEAVES);
                    p.put(x,2,z,STAINED_GLASS.lime());
                }
            }
        }
        p.box(12,0,face,16,0,face,STONE_BRICKS);
        p.across(11,5,face,17,QUARTZ_BRICKS);
        p.across(11,5,z,17,JADE);
        p.lamp(14,4,face,0,false);
        // Petals are recessed a block into the arch. The darker mullions
        // outline a warm heart even when the garden behind it is backlit.
        var colors=new Block[]{QUARTZ_BRICKS,JADE,HONEY,OCHRE_FROGLIGHT,STAINED_GLASS.lime(),RIB,
            STAINED_GLASS.pink(),PEARLESCENT_FROGLIGHT,CHISELED_QUARTZ_BLOCK,STAINED_GLASS.orange()};
        p.panel(9,16,face,colors,
            "   00800   ",
            "  0173710  ",
            " 011767110 ",
            "01661716610",
            "07671317670",
            "03713931730",
            "07671317670",
            "01661716610",
            " 014767410 ",
            "  0173710  ",
            "   00800   ");
        p.put(14,11,face,OCHRE_FROGLIGHT);
        for(int x=11;x<=17;x++)for(int y=8;y<=14;y++)
            if((x-14)*(x-14)+(y-11)*(y-11)<11)
                p.put(x,y,z,STAINED_GLASS.orange());
        for(int x:new int[]{6,22}){
            p.put(x,5,face,QUARTZ_BRICKS);
            p.lamp(x,4,face,1,false);
        }
        for(int x:new int[]{10,18}){
            p.post(x,1,face,4,RIB);
            p.put(x,5,face,CHISELED_QUARTZ_BLOCK);
        }
        p.put(14,17,face,CHISELED_QUARTZ_BLOCK);
        p.put(14,18,face,GILT);
        p.put(14,19,face,END_ROD);
    }

    private static void turret(Stonework p,int x,int z){
        for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
            boolean corner=a*b!=0;
            int u=x+a,v=z+b;
            p.post(u,0,v,2,MOSSY_STONE_BRICKS);
            p.post(u,3,v,11,corner?QUARTZ_PILLAR:VENT);
            p.post(u,12,v,14,corner?QUARTZ_PILLAR:HONEY);
            for(int y:new int[]{2,7,11,15})p.put(u,y,v,corner?CHISELED_QUARTZ_BLOCK:JADE);
            if(!corner)p.put(u,16,v,JADE);
            else {
                p.stair(u,16,v,CAP,a<0?EAST:WEST);
                if(noise(u,v)<46)for(int y=3;y<7;y++)p.leaf(u,y,v,y%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
            }
        }
        for(int y:new int[]{4,9,12,13,14})p.put(x,y,z,OCHRE_FROGLIGHT);
        p.put(x,17,z,JADE);
        p.put(x,18,z,GILT);
        p.put(x,19,z,END_ROD);
        int sx=x==1?1:-1,sz=z==1?1:-1;
        for(int k=-1;k<=1;k++){
            p.put(x+sx*2,15,z+k,JADE);
            p.put(x+k,15,z+sz*2,JADE);
        }
        for(int i=0;i<4;i++){
            int u=x+sx*(i+2),v=z-sz;
            for(int h=0;h<3+(i%2);h++)p.leaf(u,7-h,v,h%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
            p.leaf(x-sx,8,z+sz*(2+i),FLOWERING_AZALEA_LEAVES);
        }
        p.put(x-sx,10,z+sz*2,OCHRE_FROGLIGHT);
        p.put(x+sx*2,10,z-sz,OCHRE_FROGLIGHT);
    }

    private static void wings(Stonework p,int z,int turn){
        for(int side:new int[]{-1,1})for(int d=0;d<12;d++){
            int x=14+side*d;
            int at=z+turn*(d/4);
            int lo=17+(d>6?d-6:0),hi=17+(int)Math.round(6*Math.sin(Math.min(9,d)*Math.PI/18));
            for(int y=lo;y<=hi;y++){
                Block b=y==hi || y==lo || d==11?RIB:d==5 || d==9?GILT:y==hi-1?OCHRE_FROGLIGHT:HONEY;
                p.put(x,y,at,b);
                if(d%4==0 && d>0)p.put(x,y,at-turn,b);
            }
        }
    }
}
