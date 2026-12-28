package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Cloth canopies and high ropes tie the two halves of the play
 * together. Foot traffic, wagons and the ends of the side streets
 * have right of way. Only the ring has permanent street furniture. */
final class SilkFair {
    private SilkFair(){}
    private static final int[] BOTH={-1,1};
    private record Cloth(Block silk,Block back,Block edge){}
    private static final CivicPlan PLAN=new CivicPlan(p->{
        for(var s:ShowStreet.ALL)if(s.ring()){
            var w=p.facade(s.x(0,0),0,s.z(0,0),s.road().face);
            var cloth=cloth(s.play());
            floor(w,cloth);
            int end=(s.index()+s.colour())%2==0?-1:1;
            if(s.colour()%2==0)gate(w,cloth,13*end);
            else sail(w,cloth,13*end);
            post(w,cloth,-13*end,-4,9);
            post(w,cloth,-13*end,4,9);
            flags(w,cloth,-13*end);
            for(int i:BOTH)booth(w,cloth,i,i*end>0?-1:1,s.play()+i);
        }
    },true);
    static CivicPlan plan(){return PLAN;}
    static void place(OathholdCanvas c){
        if(c.intersects(-289,-240,-281,240) || c.intersects(281,-240,289,240) ||
           c.intersects(-240,-289,240,-281) || c.intersects(-240,281,240,289))PLAN.place(c);
    }

    private static Cloth cloth(int n){
        return switch(n){
            case 0->new Cloth(WOOL.red(),RED_NETHER_BRICKS,WOOL.pink());
            case 1->new Cloth(WOOL.orange(),POLISHED_BLACKSTONE,WOOL.yellow());
            case 2->new Cloth(WOOL.purple(),PURPUR_BLOCK,WOOL.magenta());
            case 3->new Cloth(WOOL.red(),POLISHED_BLACKSTONE,WOOL.orange());
            case 4->new Cloth(WOOL.cyan(),DARK_PRISMARINE,WOOL.lightBlue());
            case 5->new Cloth(WOOL.yellow(),MUD_BRICKS,WOOL.orange());
            case 6->new Cloth(WOOL.blue(),DARK_PRISMARINE,WOOL.cyan());
            default->new Cloth(WOOL.green(),DEEPSLATE_TILES,WOOL.lime());
        };
    }
    private static void floor(Stonework w,Cloth f){
        for(int u=-16;u<=16;u++){
            int k=abs(u);
            for(int v=-4;v<=4;v++){
                int a=abs(v);
                if(k+a<4)w.put(u,0,v,k+a==3?f.back:k==a?OCHRE_FROGLIGHT:SMOOTH_SANDSTONE);
                else if(k==13)w.put(u,0,v,a%2==0?CUT_COPPER.waxed().weathered():CHISELED_SANDSTONE);
                else if(k==12 || k==14)w.put(u,0,v,RED_SANDSTONE);
                else if(a==3 && k<12 && k%3==0)w.put(u,0,v,k%2==1?OCHRE_FROGLIGHT:f.back);
            }
        }
    }
    private static void post(Stonework w,Cloth f,int u,int v,int cap){
        w.post(u,1,v,cap,STRIPPED_DARK_OAK_LOG);
        w.put(u,1,v,CHISELED_TUFF_BRICKS);
        w.put(u,2,v,f.back);
        w.put(u,3,v,CUT_COPPER.waxed().exposed());
        w.put(u,cap-2,v,GOLD_BLOCK);
        w.put(u,cap,v,f.silk);
        w.put(u,cap+1,v,DARK_OAK_FENCE);
        w.put(u,cap+2,v,LANTERN);
        for(int i:BOTH){
            w.put(u+i,cap-1,v,SPRUCE_PLANKS);
            w.corbel(u+i,cap-2,v,SPRUCE_STAIRS,i>0?WEST:EAST);
        }
        w.lamp(u+(u>0?2:-2),cap-1,v,2,false);
        w.put(u+(u>0?2:-2),cap,v,DARK_OAK_PLANKS);
        w.put(u+(u>0?1:-1),cap,v,DARK_OAK_PLANKS);
    }

    // Painted arch or two sweeps of linen at the head of a street.
    private static void gate(Stonework w,Cloth f,int u){
        for(int i:BOTH){
            post(w,f,u,4*i,11);
            w.corbel(u,6,3*i,SPRUCE_STAIRS,i<0?NORTH:SOUTH);
            w.post(u,7,3*i,9,f.back);
            w.put(u,7,3*i,SHROOMLIGHT);
            w.corbel(u,7,2*i,QUARTZ_STAIRS,i<0?NORTH:SOUTH);
        }
        for(int a=-3;a<=3;a++){
            int k=abs(a);
            w.put(u,8,a,k==0?OCHRE_FROGLIGHT:k==2?GOLD_BLOCK:f.back);
            w.put(u,9,a,k==1?f.edge:f.silk);
            w.put(u,10,a,DARK_OAK_PLANKS);
            for(int i:BOTH){
                w.put(u+i,10,a,f.back);
                if(k==0)w.put(u+i,9,a,CHISELED_RED_SANDSTONE);
                if(k==2)w.lamp(u+i,9,a,2,false);
            }
            w.put(u,11,a,k<=1?GOLD_BLOCK:DARK_OAK_SLAB);
            if(k<=1)w.put(u,12,a,k==0?OCHRE_FROGLIGHT:f.edge);
        }
        w.put(u,13,0,CHISELED_SANDSTONE);
    }
    private static void sail(Stonework w,Cloth f,int u){
        for(int i:BOTH)post(w,f,u,4*i,11);
        for(int a=-3;a<=3;a++){
            int h=8+abs(a)/2;
            for(int x=-2;x<=2;x++){
                int y=h+abs(x)/2;
                w.put(u+x,y,a,x==0?f.edge:abs(x)==1?f.silk:WOOL.white());
                if(abs(x)==1)w.put(u+x,y+1,a,f.silk);
                if(abs(x)==2 && abs(a)%2==1)w.put(u+x,y-1,a,f.silk);
            }
            if(a%2==0)w.lamp(u,h-1,a,a==0?1:2,false);
        }
    }
    private static void flags(Stonework w,Cloth f,int u){
        for(int a=-3;a<=3;a++){
            int h=7+abs(a)/2;
            w.post(u,h,a,h+(abs(a)==1?1:0),SPRUCE_FENCE);
            if(a==0)w.lamp(u,h-1,a,1,false);
            else if(abs(a)%2==1)w.put(u,h-1,a,abs(a)==1?f.edge:f.silk);
        }
    }

    // The travelling stage runs past the booths, never through them.
    private static void booth(Stonework w,Cloth f,int side,int dir,int k){
        int v=side*4;
        for(int j=0;j<=6;j++){
            int u=(7+j)*dir;
            Block stripe=j%3==1?WOOL.white():f.silk;
            if(j<6){
                w.put(u,6,v,stripe);
                w.put(u,5,3*side,stripe);
                w.put(u,6,3*side,stripe);
                w.put(u,5,2*side,j%3==1?f.edge:stripe);
            }
            if(j==0){
                w.post(u,1,v,5,STRIPPED_SPRUCE_LOG);
                w.put(u,2,v,CHISELED_SANDSTONE);
                w.put(u,4,v,f.back);
                w.corbel(u,5,3*side,SPRUCE_STAIRS,side<0?NORTH:SOUTH);
            }else if(j<6){
                boolean flowers=floorMod(k+j,3)==0;
                w.put(u,1,v,flowers?COMPOSTER:j==3?BOOKSHELF:STRIPPED_SPRUCE_LOG);
                if(flowers)w.put(u,2,v,AZALEA_LEAVES);
                else if(j==3)w.put(u,2,v,LANTERN);
                else if(j%2==0)w.put(u,2,v,j==2?POTTED_CORNFLOWER:POTTED_ORANGE_TULIP);
            }
        }
    }
}
