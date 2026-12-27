package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The dancers need an uninterrupted floor. The aisles, planted seats
 * and all twelve counters remain accessible when a company is out.
 * The singers work on the short pavement behind the ambulatory. */
final class MasqueStreet {
    private MasqueStreet(){}
    static final int ORGAN=-670, SILK=628;
    private static final Block WINE=DYED_TERRACOTTA.red(), CHERRY=STRIPPED_CHERRY_LOG;
    static void flags(Stonework q,int s){
        Block ink=s<0?WINE:BLUE;
        for(int x=17;x<=67;x++)for(int z=-5;z<=5;z++){
            int a=abs(z),k=floorMod(x-4,10);
            Block b=a==5?ink:a==4?BOND:a==0?BRASS:a==1?PALE:WHITE;
            if(a==5 && k%5==0)b=LIT;
            if(a==0 && k%5==0)b=CHISELED_QUARTZ_BLOCK;
            if(a==2 && (k==0 || k==9))b=ink;
            if(a==3 && (k==1 || k==8))b=GOLD;
            q.put(s*x,0,z,b);
        }
        for(int i=0;i<5;i++){
            int x=s*SilkRoad.u(i),v=SilkRoad.v(s,i);
            for(int dx=-2;dx<=2;dx++)for(int dz=-1;dz<=1;dz++){
                int n=abs(dx)+abs(dz);
                if(n<=2)q.put(x+dx,0,v+dz,n==0?SEA_LANTERN:n==1?GOLD:ink);
            }
        }
        for(int x:new int[]{22,39,56,66})for(int t:SIDES){
            int a=x*s,z=8*t;
            q.put(a,1,z,BOND);
            q.post(a,2,z,11,STRIPPED_DARK_OAK_LOG);
            for(int y:new int[]{2,5,10})q.put(a,y,z,BRASS);
            q.put(a,8,z,ink);
            q.put(a,12,z,LIT);
            q.put(a,13,z,GOLD);
            q.along(a,9,z-t,z+t,STRIPPED_MANGROVE_LOG);
            q.lamp(a,9,z-t,2,false);
            q.lamp(a,9,z+t,3,false);
        }
    }

    static void books(OathholdCanvas c){
        if(!c.intersects(-27,-677,27,-668))return;
        for(int s:SIDES)c.lecternBook(s*22,1,-674,NORTH,s<0?"Roll of the Dancers":"The Space Between","Abbey Steps",
            s<0?List.of("Twelve to the west. Twelve to the east. Twenty-four envelopes. A woman with a needle through the brim of her hat waits at the foot of the steps.",
                "The porter sees her every year. She never asks for anything. Every year he brings one more envelope and slides it under the door.",
                "Join each dance by the fountain in the Exchange. Walk the five lights of each company from the tail to the pearl. /adventurer masque"):
            List.of("They bought me a stool high enough to play the organ. On the first morning I spent a whole hour going up and down on the seat.",
                "Three stops on the front. Play the colour you want to take home, the gold between them, then the other colour. Touch the three stones with your bare hand.",
                "You need both ends of the silk. Once you've made your choice you can call your little dragon from any road. /adventurer masque"));
    }

    static void organ(Stonework p){
        // Run at the end of the ward pass. z increases toward the abbey.
        for(int x=-26;x<=26;x++){
            int u=abs(x);
            for(int z=-5;z<=0;z++){
                Block b=z==-5 || u>=25?INDIGO:z==-4?MINT:z==-3?WHITE:z==-2?PALE:BLUE;
                if(z==-3 && u%3==0)b=u==0?WHITE:GOLD;
                if(z==-5 && u%4==0)b=GOLD;
                p.put(x,0,z,b);
            }
            if(u>21)continue;
            int top=u<8?16-u/3:u<15?14-(u-8)/2:10-(u-15)/2;
            for(int y=1;y<=top;y++){
                double r=hypot(x,y-11);
                Block b=u==21 || y==1?BOND:u<7 && y>=8?INDIGO:u%4==0?BLUE:NIGHT;
                if(y==top)b=GOLD;
                if(r<=8 && y>=7)b=r>7?GOLD:r>6?BRASS:INDIGO;
                if((y==2 || y==7) && u%4==2)b=LIT;
                if(y==4 && u==0)b=SEA_LANTERN;
                p.put(x,y,0,b);
            }
            p.put(x,top+1,0,WHITE);
            if(u==0 || u%3==0)p.put(x,top+2,0,END_ROD);
        }
        for(int s:SIDES){
            for(int i:new int[]{8,15,21}){
                int x=i*s;
                int y=i==21?10:i==8?13:11;
                p.post(x,1,-1,y,QUARTZ_PILLAR);
                for(int k:new int[]{2,y-2,y})p.put(x,k,-1,GOLD);
                p.put(x,y+1,-1,LIT);
                p.put(x,y+2,-1,QUARTZ_BRICKS);
                p.put(x,y+3,-1,END_ROD);
            }
            for(int x=22;x<=27;x++){
                p.put(s*x,1,-1,QUARTZ_BRICKS);
                p.put(s*x,2,-1,MOSS_BLOCK);
                p.put(s*x,3,-1,x%2==1?CORNFLOWER:BLUE_ORCHID);
            }
            p.post(s*24,3,-1,8,STRIPPED_DARK_OAK_LOG);
            for(int y=4;y<=10;y++){
                int a=y==10?0:1;
                for(int x=-a;x<=a;x++)for(int z=-a;z<=a;z++)
                    if(abs(x)+abs(z)<=a+1)p.leaf(s*24+x,y,-1+z,y%3==0?FLOWERING_AZALEA_LEAVES:SPRUCE_LEAVES);
            }
            p.put(s*24,11,-1,LIT);
            for(int x=23;x<=29;x++){
                p.stair(s*x,1,-4,CHERRY_STAIRS,SOUTH);
                if(x==23 || x==29){
                    p.put(s*x,1,-4,CHERRY);
                    p.put(s*x,2,-4,LANTERN);
                }
            }
            for(int x:new int[]{26,31}){
                p.put(s*x,1,-2,BOND);
                p.post(s*x,2,-2,6,DARK_OAK_FENCE);
                p.put(s*x,5,-2,GOLD);
                p.put(s*x,7,-2,LIT);
            }
        }
        for(int i=-1;i<=1;i++){
            p.put(i*3,1,-1,i==0?GOLD:i<0?REDSTONE_BLOCK:LAPIS_BLOCK);
            p.put(i*3,0,-2,LIT);
        }
    }

    private static class Frame {
        static final CivicPlan WALL=new CivicPlan(MasqueStreet::organ,true);
    }
    static CivicPlan face(){return Frame.WALL;}
    static void place(OathholdCanvas c){
        if(c.intersects(-47,-695,47,-679))ListeningGallery.place(c);
        if(!c.intersects(-32,-675,32,-670))return;
        face().place(c,0,0,ORGAN);
        books(c);
    }
}
