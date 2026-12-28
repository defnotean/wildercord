package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.Outfit.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The narrow north face of the guild. Open-ended sorting tables,
 * broad trees over three separate awnings, a level parade lane under
 * the pennants and a path to every house across the street. */
final class MusterYard {
    private MusterYard(){}
    private static final Block BOOT=POLISHED_TUFF,MOOR=STRIPPED_DARK_OAK_LOG;
    private static final int[] SIDE={-1,1};

    static final CivicPlan PLAN=new CivicPlan(MusterYard::build,true);
    private static void build(Stonework p){
        for(int x=109;x<=161;x++)for(int z=32;z<=42;z++){
            int u=abs(x-136);
            int d=min(u,abs(u-16)),v=abs(34-z);
            Block b=null;
            if(z==32 || z==36)b=d==0?OCHRE_FROGLIGHT:d==1?CUT_COPPER.waxed().unaffected():TUFF_BRICKS;
            if(v<2 && d<4){
                b=v==d?CHISELED_TUFF_BRICKS:d+v==2?CALCITE:d+v==3?MUD_BRICKS:STONE_BRICKS;
                if(d==0 && v==0)b=CHISELED_COPPER.waxed().unaffected();
            }
            if(z>=37 && d<=5){
                b=d==5 || z==42 || z==37?POLISHED_TUFF:(x+z)%2==0?SPRUCE_PLANKS:DARK_OAK_PLANKS;
                if(d==4 && z!=37)b=CUT_COPPER.waxed().unaffected();
            }
            if(b!=null)p.put(x,0,z,b);
        }
        for(var a:ALL)awning(p,a);
        for(int x:new int[]{112,128,144,160})tree(p,x);
    }
    private static void awning(Stonework p,Outfit a){
        int x=a.x;
        boolean boat=a==WAKE,school=a==Outfit.DANDELION;
        Block fold=boat?WOOL.cyan():school?WOOL.orange():WOOL.red();
        Block stripe=boat?WOOL.lightBlue():school?WOOL.yellow():WOOL.pink();
        Block edge=boat?WOOL.blue():school?WOOL.brown():WOOL.purple();
        for(int s:SIDE){
            int at=x+5*s;
            for(int z:new int[]{38,42}){
                p.put(at,1,z,BOOT);
                p.post(at,2,z,5,DARK_OAK_FENCE);
                p.put(at,6,z,STRIPPED_SPRUCE_LOG);
                p.corbel(at-s,5,z,SPRUCE_STAIRS,s<0?WEST:EAST);
                p.put(at,7,z,CUT_COPPER.waxed().unaffected());
            }
            p.along(at,6,37,42,MOOR);
            p.put(at,7,38,CHISELED_COPPER.waxed().unaffected());
            p.put(at,8,38,LANTERN);
            p.lamp(at,5,37,2,false);
            if(boat && s<0)p.put(at,1,41,ANVIL);
            else{
                p.put(at,1,41,boat?HAY_BLOCK:school?FLETCHING_TABLE:LOOM);
                p.put(at,2,41,s>0?LANTERN:FLOWER_POT);
            }
            p.stair(at,1,39,SPRUCE_STAIRS,s>0?EAST:WEST);
            p.stair(at,1,40,SPRUCE_STAIRS,s>0?EAST:WEST);
        }
        p.across(x-5,5,42,x+5,MOOR);
        p.across(x-5,5,38,x+5,MOOR);
        for(int i=-5;i<=5;i++){
            int d=abs(i);
            for(int z=37;z<=42;z++){
                int rise=boat?max(0,z-39)/2+(d==0?1:0):
                    school?min(3,(6-d)/2):max(0,2-min(abs(d-2),2));
                int y=6+rise;
                Block b=d==5?edge:(d==4 || d==1?stripe:fold);
                if(z==37 || z==42)b=d==0?CUT_COPPER.waxed().unaffected():d%2==0?WOOL.white():b;
                if(z==37 && d!=5){
                    p.put(x+i,y-1,z,d%2==1?fold:WOOL.white());
                    if(d==3)p.put(x+i,y-2,z,stripe);
                }
                if(d<5)p.put(x+i,y,z,b);
            }
        }
        p.lamp(x,5,41,2,false);
        // Keep the centre of each work surface solid for the equipment display.
        for(int i=-2;i<=2;i++){
            p.put(x+i,1,40,abs(i)==2?STRIPPED_SPRUCE_LOG:i==0?CHISELED_COPPER.waxed().unaffected():DARK_OAK_PLANKS);
        }
        if(boat){
            p.put(x-2,2,40,LANTERN);
            p.put(x+2,2,40,POTTED_FERN);
        }else if(school){
            p.put(x+2,2,40,LANTERN);
            p.put(x-2,2,40,POTTED_DANDELION);
        }else{
            p.put(x-2,2,40,POTTED_POPPY);
            p.put(x+2,2,40,LANTERN);
        }
    }
    private static void tree(Stonework p,int x){
        boolean pink=x==128 || x==160;
        Block leaf=pink?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES;
        Block wood=pink?CHERRY_LOG:DARK_OAK_LOG;
        int z=39,side=x<136?-1:1;
        p.box(x-1,1,z-1,x+1,1,z+1,TUFF_BRICK_SLAB);
        p.put(x,1,z,MOSS_BLOCK);
        for(int s:SIDE){
            p.put(x+s,1,z,MOSS_BLOCK);
            p.put(x+s,2,z,pink?ALLIUM:AZURE_BLUET);
            p.put(x+s,1,z+1,POLISHED_TUFF);
            p.put(x+s,2,z+1,LANTERN);
            p.stair(x+s,1,z-1,POLISHED_TUFF_STAIRS,SOUTH);
        }
        // Leave the windows exposed. Grow the branches out over the lane.
        p.post(x,2,z,7,wood);
        p.rib(x,6,z,x+side,9,z-1,wood);
        p.rib(x,5,z,x-side,7,z-3,wood);
        p.put(x-side,7,z-4,wood);
        p.lamp(x-side,6,z-4,2,false);
        crown(p,x-side,8,z-3,2,leaf);
        crown(p,x+side,10,z-1,3,leaf);
        crown(p,x-side,10,z,2,leaf);
    }
    private static void crown(Stonework p,int x,int y,int z,int r,Block leaf){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++)for(int k=-1;k<=1;k++){
            int a=x+i,b=z+j;
            if(b<33 || b>41 || a>161 || i*i+j*j+k*k*4>r*r+1)continue;
            int roll=Math.floorMod(a*83+b*71+(y+k)*43,17);
            if(k<0 && roll<7 || k>0 && roll<3)continue;
            p.leaf(a,y+k,b,leaf==CHERRY_LEAVES?leaf:roll<7?leaf:AZALEA_LEAVES);
        }
    }
}
