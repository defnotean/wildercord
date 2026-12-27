package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

import static dev.wildercord.world.sites.oathhold.Slipway.*;

/** The chartmakers work under the high water mark. The charting
 * floor starts twelve blocks above the market, just under the lip
 * of the conch. A load of wet canvas fits through the winding stair. */
final class Windward {
    private Windward(){}

    static int bend(int i){
        return switch(i){
            case 0,1->10;
            case 2,10,11->9;
            case 3,9->8;
            case 4,8->7;
            default ->6;
        };
    }
    static void build(Stonework p){
        for(int s:SIDES){
            for(int t:SIDES)office(p,s,t,BARK,t==1?CARTOGRAPHY_TABLE:BOOKSHELF,s==1?COVE:TARTAN);
            for(int x:new int[]{-15,-5,5,15}){
                if(s==1 && abs(x)==5)goldPost(p,x,1,9,11,QUARTZ_PILLAR);
                else shaft(p,x,1,s==1?9:-14,11,true);
            }
            for(int x:new int[]{-10,0,10}){
                var a=p.facade(x,0,s==1?9:-14,s==1?SOUTH:NORTH);
                mould(a,0,3,0,4,3,4,MINT);
                mould(a,0,3,1,4,4,4,BRASS);
                a.lamp(0,10,0,4,false);
            }
            shaft(p,15*s,1,-3,11,true);
            booth(p,s*17,-9,s>0?EAST:WEST,COVE,BARREL,BOOKSHELF,CARTOGRAPHY_TABLE);
            booth(p,s*12,-18,NORTH,TARTAN,CHISELED_BOOKSHELF,MOSS_BLOCK);
            basket(p,s*17,13,true);
        }
        // A compass laid into the flagstones over the window arcade.
        base(p,0,11,-3,18,14,2,BOND);
        base(p,0,12,-3,18,14,2,WHITE);
        for(int x=-18;x<=18;x++)for(int z=-17;z<=11;z++){
            int u=18-abs(x),v=14-abs(z+3);
            if(u+v<2)continue;
            if(min(u,v)==0 || u+v==2){
                p.put(x,12,z,BRASS);
                p.put(x,13,z,BIRCH_FENCE);
                if((u+v)%5==1 || u+v==2)stanchion(p,x,13,z,WHITE);
            }else if(min(u,v)==1 || u+v==3)p.put(x,12,z,MINT);
            int r=(int)round(hypot(x-9,z-2));
            if(r<=7)p.put(x,12,z,r==7?TEAL:r==6?GOLD:r==5?BLUE:abs(x-9)==abs(z-2)?BRASS:
                z==2 || x==9?JADE:PALE);
        }
        p.put(0,12,0,SEA_LANTERN);
        for(int x=-12;x<0;x+=5)for(int z:new int[]{-11,-3,5}){
            p.across(x,13,z,x+2,BOOKSHELF);
            p.put(x+1,13,z,CARTOGRAPHY_TABLE);
            p.put(x,14,z,LANTERN);
            p.put(x+2,14,z,FLOWER_POT);
            p.stair(x+1,13,z+1,BIRCH_STAIRS,SOUTH);
        }
        // At the back the public passage looks out across the city.
        for(int x=-14;x<=14;x+=7){
            p.post(x,13,-13,26,QUARTZ_PILLAR);
            p.put(x,15,-13,GOLD);
            p.put(x,23,-13,GOLD);
            if(x<14)lancet(p,x+3,13,-13,3,6,3,WATERGLASS,TEAL);
            p.rib(x,25,-13,x,30,-5,RED);
            if(x<=0)p.post(x,13,1,24,QUARTZ_PILLAR);
            p.across(x-3,24,-13,x+3,TEAL);
            p.across(x-3,23,-13,x+3,BRASS);
            if(x<14)p.lamp(x+3,24,-12,3,false);
        }
        for(int s:SIDES){
            var a=p.facade(14*s,12,-5,s>0?EAST:WEST);
            for(int i=-6;i<=5;i+=5)lancet(a,i,1,0,2,4,3,WATERGLASS,COPPER);
            p.across(-17,20,-4+6*s,-3,BOND);
            p.post(-15,13,-4+6*s,21,QUARTZ_PILLAR);
        }
        for(int j=0;j<5;j++)p.box(-16,24+j,-16+j,16,24+j,-7-j,j==0?COPPER:SCARLET);
        for(int x=-16;x<=-2;x++){
            int h=20+min(x+16,-2-x)/3;
            p.along(x,h,-10,4,abs(x)%3==1?GOLD:PINE);
            if(x%4==0)p.lamp(x,h-1,4,2,false);
        }
        // Signal kiosk and the long curved approach.
        for(int s:SIDES)for(int t:SIDES)goldPost(p,-10+s*5,13,8+2*t,5,CINNAMON);
        pitch(p,-10,18,12,5,7,4,PINE,TEAL);
        booth(p,-12,15,SOUTH,TARTAN,BOOKSHELF,CHISELED_BOOKSHELF);
        booth(p,0,13,SOUTH,COVE,CARTOGRAPHY_TABLE,BOOKSHELF,BARREL);
        buoy(p,-15,13,-13,17,PINE);
        pennant(p,-17,26,-13,1,COVE);
        pennant(p,16,14,6,-1,COVE);
        stair(p);
        p.put(9,13,2,LODESTONE);
        for(int s:SIDES){
            p.put(9+3*s,13,2,s>0?GOLD:MINT);
            p.put(9+3*s,14,2,LANTERN);
        }
    }

    private static void stair(Stonework p){
        for(int i=0;i<12;i++){
            int x=bend(i),z=20-i,y=i+1;
            int next=i<11?bend(i+1)-x:0;
            for(int u=-2;u<=2;u++){
                p.post(x+u,max(0,y-2),z,y+4,AIR);
                p.stair(x+u,y,z,QUARTZ_STAIRS,NORTH);
                p.put(x+u,y-1,z,u==0?GOLD:BOND);
                if(y>1)p.put(x+u,y-2,z,TEAL);
            }
            for(int s:SIDES){
                int j=x+3*s;
                p.post(j,max(0,y-1),z,y,WHITE);
                p.put(j,y+1,z,BIRCH_FENCE);
                if(i%4==0 || i==11)stanchion(p,j,y+1,z,BRASS);
                if(next==s && i<11)p.put(j,y,z-1,WHITE);
            }
        }
        p.box(7,13,7,11,17,8,AIR);
        p.across(7,12,8,11,WHITE);
    }
}
