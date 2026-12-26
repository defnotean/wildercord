package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Three bays glazed in leadwork. The branch of a peach tree crosses
 * the glass in the centre and a narrow pool runs under each gallery. */
final class GlassOrchard {
    private GlassOrchard(){}
    private static final Block RIB=CUT_COPPER.waxed().unaffected(),IRON=POLISHED_BLACKSTONE_BRICKS;
    private static int archY(int j,int r){
        double u=j/(double)r;
        return 9+(int)Math.round(r*.94*Math.sqrt(Math.max(0,1-u*u)));
    }

    static void draw(Stonework p){
        p.box(-21,0,-9,21,0,9,BOND);
        for(int z=-9;z<=9;z++){
            for(int x=-20;x<=20;x++){
                if(Math.abs(z)==7 || Math.abs(x)==3)p.put(x,0,z,MINT);
                else if(Math.abs(x)%6==0 && z%4==0)p.put(x,0,z,LIT);
            }
        }
        for(int s:SIDES){
            p.box(-20,1,s*9,20,2,s*9,LOW);
            p.box(-20,3,s*9,20,9,s*9,PEARL);
            p.box(s*20,1,-9,s*20,2,9,LOW);
            p.box(s*20,3,-9,s*20,9,9,WATERGLASS);
            for(int j=-8;j<=8;j+=4){
                p.post(20*s,3,j,9,MINT);
                p.put(20*s,5,j,GOLD);
                p.put(20*s,8,j,LIT);
            }
            for(int x=-20;x<=20;x++){
                int k=Math.abs(x);
                if(k%4==0){
                    p.post(x,1,9*s,10,k%8==0?RIB:MINT);
                    p.put(x,6,9*s,GOLD);
                    p.put(x,9,9*s,LIT);
                }else{
                    p.put(x,3,9*s,k%2==0?TEAL:MINT);
                    p.put(x,8,9*s,k%2==0?HONEY:LIT);
                }
            }
            p.across(-20,10,9*s,20,TEAL);
            p.across(-20,2,9*s,20,MINT);
        }
        for(int x:new int[]{-14,0,14}){
            int r=x==0?8:6;
            for(int v=-9;v<=9;v++){
                int y=archY(v,9);
                int low=archY(Math.abs(v)+1,9);
                for(int j=-r;j<=r;j++){
                    boolean bar=Math.abs(v)==9 || v==0 || j==0 || Math.abs(j)==r || (j+2)%4==0;
                    if(Math.abs(j)==r)p.post(x+j,10,v,y,Math.abs(v)%4==0?MINT:WATERGLASS);
                    p.post(x+j,Math.max(10,low),v,y,bar?v==0?RIB:TEAL:PEARL);
                    if(Math.abs(j)==r)p.put(x+j,y+1,v,MINT);
                }
            }
            for(int s:SIDES){
                int u=x+s*r;
                p.post(u,1,8,9,QUARTZ_PILLAR);
                p.post(u,1,-8,9,QUARTZ_PILLAR);
                p.put(u,10,8,LIT);
                p.put(u,10,-8,LIT);
                p.post(u,1,0,17,TEAL);
                p.put(u,7,0,GOLD);
                p.put(u,10,0,LIT);
            }
            p.across(x-r,18,0,x+r,RIB);
        }
        // Lantern cupola over the heat pipes.
        for(int s:SIDES)for(int t:SIDES)p.post(s*4,16,t*4,22,RIB);
        for(Direction front:FACES){
            var a=p.facade(0,0,0,front);
            a.box(-3,17,4,3,21,4,HONEY);
            a.across(-4,22,4,4,MINT);
            a.post(0,17,4,21,TEAL);
            a.put(0,20,4,LIT);
        }
        needle(p,0,23,0,6,8,MINT,RIB);
        for(int s:SIDES){
            var a=p.facade(s*14,0,-1,SOUTH);
            a.box(-4,0,-5,4,0,4,GRASS_BLOCK);
            for(int x=-4;x<=4;x++)for(int z=-5;z<=4;z++){
                boolean lip=Math.abs(x)==4 || z==-5||z==4;
                if(lip && !(z==4 && x==0)){
                    a.put(x,1,z,MINT);
                    if(x%3==0)a.put(x,2,z,POTTED_FERN);
                }
                if(Math.abs(x)==3)a.put(x,0,z,SEA_LANTERN);
            }
            SmallGardens.tree(a,0,-1,OathholdBuildings.Theme.SCHOLARS_NE,2);
            for(int j=-3;j<=3;j++){
                a.put(j,1,-4,j%2==0?PINK_TULIP:AZURE_BLUET);
                if(Math.abs(j)>1)a.put(j,1,2,j%2==0?RED_TULIP:OXEYE_DAISY);
            }
            a.across(-3,1,7,3,STRIPPED_SPRUCE_LOG);
            for(int n=-3;n<=3;n++)a.put(n,2,7,n%2==0?POTTED_LILY_OF_THE_VALLEY:POTTED_BLUE_ORCHID);
            for(int t:SIDES){
                int u=5*s;
                p.box(u-1,1,t*3-2,u+1,1,t*3+2,LOW);
                p.along(u,1,t*3-1,t*3+1,WATER);
                p.put(u,0,t*3,SEA_LANTERN);
                p.put(u,2,t*3+1,LILY_PAD);
                p.lamp(u,16,t*3,5,false);
            }
            p.along(3*s,1,-7,-3,BOOKSHELF);
            p.put(3*s,2,-5,LANTERN);
        }
        arch(p,0,1,9,3,6,4,2,BOND,RIB);
        p.box(-2,1,7,2,5,10,AIR);
        for(int s:SIDES){
            int x=s*9;
            for(int k=-2;k<=2;k++){
                p.put(x+k,1,10,LOW);
                p.leaf(x+k,2,10,k%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            p.put(x,3,10,LANTERN);
            int u=s*18;
            p.stair(u,1,10,QUARTZ_STAIRS,NORTH);
            p.lamp(u,8,10,3,false);
            p.put(u,9,10,BOND);
        }
        panier(p,0,17,0,8);
    }
}
