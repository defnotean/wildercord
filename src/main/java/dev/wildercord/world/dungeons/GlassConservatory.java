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
        glass(p);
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
        // Lit four-leaf rose, eleven blocks across. The transparent amber
        // petals catch the hanging lamps behind the mullions after dusk.
        p.panel(9,16,face,new Block[]{QUARTZ_BRICKS,JADE,HONEY,OCHRE_FROGLIGHT,STAINED_GLASS.lime(),RIB},
            "   00000   ",
            "  0113110  ",
            " 014121410 ",
            "01441314410",
            "01141314110",
            "03221312230",
            "01141314110",
            "01441514410",
            " 014151410 ",
            "  0115110  ",
            "   00000   ");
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
        p.put(x,17,z,GILT);
        p.put(x,18,z,END_ROD);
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
