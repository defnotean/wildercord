package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.Map;
import java.util.HashMap;
import net.minecraft.world.item.DyeColor;

/** The towpath between the lower wards and the four palace bridges. */
final class OsierQuay {
    private OsierQuay(){}
    private static final Block PILE=DARK_OAK_LOG, SHELF=STRIPPED_SPRUCE_WOOD;
    private static final Map<WillowBank,CivicPlan> PLANS=compile();
    private static Map<WillowBank,CivicPlan> compile(){
        var m=new HashMap<WillowBank,CivicPlan>();
        for(var q:WillowBank.LOTS){
            m.put(q,new CivicPlan(w->plan(w.facade(0,0,0,q.side().face.getOpposite()),q),true));
        }
        return Map.copyOf(m);
    }

    static CivicPlan plan(WillowBank q){return PLANS.get(q);}
    static void place(OathholdCanvas c){
        if(!c.intersects(-288,-288,288,288))return;
        for(var q:WillowBank.LOTS){
            int x=q.x(0,0),z=q.z(0,0);
            if(!c.intersects(x-27,z-27,x+27,z+27))continue;
            plan(q).place(c,x,0,z);
            if(q.corner()){
                MillWheel.place(c,q);
                OarBook.mill(c,q);
                continue;
            }
            for(int s:SIDES)for(int u:new int[]{-4,-2}){
                int i=q.x(s*11+u,q.center(s)-2),j=q.z(s*11+u,q.center(s)-2);
                DyeColor color=s<0?DyeColor.LIGHT_BLUE:DyeColor.YELLOW;
                c.bed(i,q.loft(s)?7:1,j,color,q.side().face);
            }
            if(q.boat()){
                WillowSlip.place(c,q);
                OarBook.read(c,q);
            }
        }
    }

    private static void plan(Stonework p,WillowBank q){
        for(int x=-23;x<=24;x++)for(int z=-18;z<=19;z++){
            int k=OathholdOrigin.hash(q.x(x,z),29,q.z(x,z));
            Block b=k<12?MOSSY_STONE_BRICKS:k<31?ANDESITE:k<80?STONE_BRICKS:COBBLESTONE;
            if(z>6 && z<13 || z< -12)b=k<7?MID:k<50?BRICKS:GRANITE;
            if(z==7 || z==12 || z==-13 || z==-18 || x==-22 || x==22)b=PALE;
            if(Math.abs(x)<=1)b=k<7?PALE:POLISHED_ANDESITE;
            if(z==19)b=MID;
            p.put(x,0,z,b);
        }
        if(q.corner()){
            CornerMill.build(p,q);
            return;
        }
        // Set the surface before the pilings and pads in this clip.
        p.box(-23,-1,20,24,-1,24,WATER);
        for(int s:SIDES){
            FisherHouse.build(p.facade(11*s,0,q.center(s),SOUTH),q.loft(s),q.paint(s));
            for(int j=-7;j<=7;j++){
                int x=s*(11+j);
                p.put(x,0,-12,GRASS_BLOCK);
                if(j%2==0)p.leaf(x,1,-12,AZALEA_LEAVES);
                else p.put(x,1,-12,(j+q.pattern())%2==0?CORNFLOWER:OXEYE_DAISY);
                if(q.center(s)>-4){
                    p.put(x,0,-11,GRASS_BLOCK);
                    p.leaf(x,1,-11,(j%3==0)?FLOWERING_AZALEA_LEAVES:OAK_LEAVES);
                }
            }
            for(int v:new int[]{-12,13}){
                int x=s*20;
                p.post(x,1,v,5,PILE);
                p.put(x,1,v,CHISELED_STONE_BRICKS);
                p.put(x,5,v,BRASS);
                p.across(x-2,6,v,x+2,SHELF);
                for(int m:SIDES){
                    p.corbel(x+m,5,v,SPRUCE_STAIRS,m>0?WEST:EAST);
                    p.lamp(x+m*2,5,v,1,false);
                }
                p.put(x,7,v,DARK_OAK_SLAB);
            }
        }
        WeepingWillow.plant(p.facade(13*q.hand(),0,16,SOUTH),q.pattern());
        counter(p.facade(-11*q.hand(),0,15,SOUTH),q);
        pontoon(p,q);
        net(p,q);
    }

    private static void counter(Stonework p,WillowBank q){
        for(int s:SIDES)for(int k:SIDES){
            p.post(4*s,1,k*2,5,PILE);
            p.put(4*s,1,k*2,ASHLAR);
            p.rib(4*s,3,2*k,2*s,5,k*2,SHELF);
            p.lamp(s*2,4,k*2,1,false);
        }
        Block sail=q.boat()?WOOL.cyan():WOOL.green();
        for(int x=-5;x<=5;x++)for(int v=-3;v<=3;v++){
            int h=7-Math.abs(v)*2/3;
            p.put(x,h,v,Math.floorMod(x,4)<2?sail:WOOL.white());
            if(v!=0)p.put(x,h+1,v,Math.floorMod(x,4)<2?sail:WOOL.white());
        }
        for(int x=-3;x<=3;x++){
            p.put(x,1,-2,BARREL);
            if(q.boat())p.put(x,2,-2,cargo(x%2==0?DEAD_TUBE_CORAL_FAN:DEAD_BRAIN_CORAL_FAN));
            else p.put(x,2,-2,x%2==0?POTTED_AZURE_BLUET:POTTED_ORANGE_TULIP);
        }
        p.across(-3,1,2,3,STRIPPED_DARK_OAK_LOG);
        p.put(0,1,2,q.boat()?SMOKER:LOOM);
        p.put(3,2,2,LANTERN);
        p.put(-3,2,2,FLOWER_POT);
    }

    private static void pontoon(Stonework p,WillowBank q){
        for(int x=-4;x<=4;x++)for(int v=17;v<=24;v++){
            p.put(x,0,v,Math.abs(x)==4?SHELF:v%3==0?OAK_PLANKS:SPRUCE_PLANKS);
        }
        for(int s:SIDES){
            int u=s*4;
            p.along(u,-1,17,24,PILE);
            for(int j:new int[]{18,21,24}){
                p.post(u,-5,j,1,PILE);
                p.put(u,1,j,STRIPPED_DARK_OAK_LOG);
                if(j==18)p.put(u,2,j,LANTERN);
            }
            p.put(s*3,1,18,BARREL);
            if(s>0 || !q.boat()){
                p.post(s*3,1,19,2,BARREL);
                p.put(s*3,3,19,POTTED_FERN);
            }
        }
        if(!q.boat()){
            p.put(-2,1,22,SMOKER);
            p.put(-3,1,22,BARREL);
        }
        p.post(6,1,14,4,SPRUCE_FENCE);
        p.post(-6,1,14,4,SPRUCE_FENCE);
        for(int i=-6;i<=6;i++){
            int y=Math.abs(i)>3?5:4;
            p.put(i,y,14,OAK_FENCE);
            if(Math.abs(i)==4)p.put(i,4,14,OAK_FENCE);
            if(i%3==0)p.lamp(i,y-1,14,0,false);
        }
    }

    private static void net(Stonework p,WillowBank q){
        int h=-q.hand();
        for(int u=9;u<=17;u++){
            int x=h*u,j=Math.abs(13-u);
            p.put(x,0,20,PILE);
            if(j==4){
                p.post(x,-4,20,4,PILE);
                p.put(x,5,20,OAK_FENCE);
                continue;
            }
            int y=j>=2?4:3;
            p.put(x,y,20,DARK_OAK_FENCE);
            if(j==2)p.put(x,3,20,DARK_OAK_FENCE);
            p.put(x,y-1,20,COBWEB);
            if(j<2)p.put(x,1,20,COBWEB);
        }
        for(int i=0;i<8;i++){
            int x=(10+2*i%11)*q.hand();
            int v=20+OathholdOrigin.hash(i,41,q.along())%4;
            p.put(x,0,v,LILY_PAD);
        }
        for(int x:new int[]{-21,21}){
            p.box(x-1,-5,20,x+1,-1,21,LOW);
            p.box(x-1,0,20,x+1,0,21,GRASS_BLOCK);
            p.leaf(x-1,1,21,FLOWERING_AZALEA_LEAVES);
            p.put(x,1,21,ALLIUM);
            p.put(x+1,1,21,FERN);
        }
    }
}
