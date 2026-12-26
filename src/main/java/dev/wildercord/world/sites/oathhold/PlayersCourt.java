package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** An open-air playhouse. The painted flats show the moment the
 * ringer took a reflection for dawn. The player can take the stage
 * from the middle steps or pass through the wings. */
final class PlayersCourt {
    private PlayersCourt(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG, WOOD=STRIPPED_SPRUCE_LOG, RED=MANGROVE_PLANKS;
    private static final Block VELVET=WOOL.red(), BROCADE=WOOL.purple();

    static void draw(Stonework p){
        p.box(-20,0,-10,20,0,10,LOW);
        p.box(-19,0,-9,19,0,9,PALE);
        p.box(-16,1,-9,16,1,5,ASHLAR);
        p.box(-16,2,-9,16,2,5,STRIPPED_SPRUCE_LOG);
        p.frame(-16,2,-9,16,5,OAK);
        p.box(-8,2,-3,8,2,4,BIRCH_PLANKS);
        p.across(-7,1,6,7,RED);
        for(int x=-4;x<=4;x++){
            p.stair(x,1,7,MANGROVE_STAIRS,NORTH);
            p.stair(x,2,6,MANGROVE_STAIRS,NORTH);
        }
        for(int s:SIDES){
            for(int z=-4;z<=3;z++){
                p.stair(18*s,1,z,MANGROVE_STAIRS,s<0?EAST:WEST);
                p.stair(17*s,2,z,MANGROVE_STAIRS,s<0?EAST:WEST);
            }
            for(int v:new int[]{-8,5}){
                int x=15*s;
                p.box(x-1,3,v-1,x+1,19,v+1,OAK);
                p.box(x-1,4,v-1,x+1,5,v+1,BRICKS);
                p.box(x-1,16,v-1,x+1,17,v+1,RED);
                p.post(x,6,v+2,15,VELVET);
                p.put(x,14,v+2,GOLD);
                p.put(x,7,v+2,LIT);
                p.rib(13*s,14,v+1,8*s,19,v+1,WOOD);
                p.rib(13*s,15,v,8*s,20,v,GOLD);
            }
            p.along(15*s,18,-9,7,OAK);
            p.along(15*s,19,-9,7,BRASS);
            p.across(s*11-3,1,9,s*11+3,OAK);
            for(int j=-3;j<=3;j++){
                p.stair(s*11+j,1,8,SPRUCE_STAIRS,SOUTH);
                p.put(s*11+j,2,9,j==3||j==-3?LANTERN:SPRUCE_FENCE);
            }
            p.post(s*11,3,3,15,BROCADE);
            p.post(s*12,3,3,15,VELVET);
            p.post(s*13,3,3,15,BROCADE);
            p.put(s*12,8,4,GOLD);
            p.across(s*12-1,7,4,s*12+1,BRASS);
            for(int k=0;k<=8;k++){
                int drop=2+k*k/10;
                p.post(s*(k+2),16-drop,3,16,(k/2)%2==0?VELVET:BROCADE);
                p.put(s*(k+2),16-drop,4,GOLD);
            }
            p.put(s*10,3,-3,BARREL);
            p.put(s*10,4,-3,NOTE_BLOCK);
            p.put(s*10,5,-3,FLOWER_POT);
            p.put(s*9,3,-4,BARREL);
            p.put(s*9,4,-4,LIT);
            p.put(s*13,3,-7,LOOM);
            p.put(s*13,3,-5,CRAFTING_TABLE);
            p.put(s*13,4,-5,LANTERN);
            p.put(s*13,3,-4,BARREL);
            p.put(s*13,3,-3,BARREL);
            banner(p,s*16,16,8,2,10,BROCADE);
            p.lamp(s*6,15,4,3,false);
        }
        for(int z:new int[]{-8,3,5})p.across(-17,17,z,17,OAK);
        p.across(-15,16,4,15,RED);
        p.across(-17,18,5,17,GOLD);
        for(int i=-4;i<=4;i++)p.put(4*i,17,6,LIT);
        // A red barrel vault, with the recessed white masks in the fascia.
        for(int x=-19;x<=19;x++){
            int y=19+(int)Math.round(8*Math.sqrt(Math.max(0,1-x*x/361.0)));
            int lower=19+(int)Math.round(8*Math.sqrt(Math.max(0,1-(Math.abs(x)+1)*(Math.abs(x)+1)/361.0)));
            p.box(x,lower,-10,x,y,7,RED);
            for(int z:new int[]{-10,-5,0,5,8}){
                p.post(x,lower-1,z,y+1,z==8?GOLD:COPPER_ROSE);
                if(Math.abs(x)%6==0)p.put(x,y+2,z,BRASS);
            }
            p.post(x,19,7,y,OAK);
        }
        for(int s:SIDES){
            int x=s*5;
            p.panel(x-3,25,8,new Block[]{BOND,WHITE,NIGHT,VELVET},
                " 11111 ","1111111","1221221","1011101",s<0?"1211121":"1122211",
                s<0?" 12221 ":" 21112 ","  111  ");
            p.put(x,26,8,BRASS);
        }
        p.across(-16,18,7,16,RED);
        p.across(-16,19,8,16,BRASS);
        // Painted winter sky, first bell and double sun over a line of boats.
        p.box(-14,3,-8,14,17,-8,INDIGO);
        for(int x=-13;x<=13;x++){
            int ridge=6+(int)Math.round(1.5*Math.sin(x*.8));
            p.post(x,3,-7,ridge,BLUE);
            p.put(x,ridge,-7,WATERGLASS);
            if(x%4==0)p.put(x,14+x%3,-7,LIT);
            if(Math.abs(x)%3==0 && Math.abs(x)<=6)p.put(x,4,-6,GOLD);
        }
        ring(p,0,10,-7,4,GOLD);
        for(int i=0;i<12;i++)ray(p,0,10,-7,Math.PI*i/6,4,5,BRASS);
        for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++){
            if(x*x+y*y<=12)p.put(x,10+y,-7,LIT);
        }
        p.put(0,4,-5,LIT);
        for(int s:SIDES){
            p.box(7*s-2,5,-6,7*s+2,5,-6,WOOD);
            p.post(7*s,6,-6,11,OAK);
            p.box(7*s+1,7,-6,7*s+2,10,-6,WHITE);
            p.put(7*s+1,9,-6,GOLD);
            p.put(7*s,12,-6,LANTERN);
        }
        p.across(-6,22,0,6,OAK);
        p.post(0,22,0,26,OAK);
        panier(p,0,21,0,8);
    }
}
