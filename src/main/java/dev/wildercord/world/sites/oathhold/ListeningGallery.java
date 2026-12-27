package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Paired stalls under the two halves of a night sky. Keep the eleven
 * blocks between the terraces and the organ's three approaches clear. */
final class ListeningGallery {
    private ListeningGallery(){}
    static final CivicPlan PLAN=new CivicPlan(ListeningGallery::draw,true);
    static void place(OathholdCanvas c){
        PLAN.place(c,0,0,0);
        if(c.intersects(-33,-682,33,-682))for(int s:SIDES)
            c.lecternBook(33*s,2,-682,SOUTH,"Two Banks of a Road",s<0?"The west row":"The east row",List.of(
                "The clock has two faces. One is high up on the organ. The other wears twenty-four hats and comes up here after work.",
                "Count the pairs of lamps from the aisle. Six places in front. Six more behind. The same hour sits on opposite sides of the road.",
                "Ask a listener for a message. Take it across to their other half. Watch for the little courier."));
    }

    private static void draw(Stonework p){
        for(int s:SIDES){
            for(int i=6;i<=46;i++)for(int z=-695;z<=-679;z++){
                if(z<=-692 && i>=32 && i<=40)continue;
                int edge=min(min(i-6,46-i),min(-679-z,z+695));
                int dx=abs(floorMod(i-6,8)-4),dz=abs(z+688);
                int r=abs(floorMod(z+681,6)-3);
                Block ink=edge==0?PALE:edge==1?BRASS:INDIGO;
                if(edge>=2){
                    if(dx+r<=3)ink=BLUE;
                    if(dx+r==2)ink=MINT;
                    if(dx==0 || r==0)ink=PALE;
                    if(dx+r==0)ink=LIT;
                    if(dx==r && dx==1)ink=GOLD;
                    if((i-8)%4==0)ink=dz%3==1?GOLD:NIGHT;
                }
                p.put(i*s,1,z,ink);
            }
            for(int x=9;x<=29;x+=4)for(int z:new int[]{-686,-691}){
                for(int w=-1;w<=1;w++)p.stair(s*(x+w),2,z,CHERRY_STAIRS,NORTH);
                p.put((x+2)*s,2,z,BOND);
                p.put((x+2)*s,3,z,LANTERN);
            }
            // Leaves, flowers and lamps stand on a solid footing.
            for(int x:new int[]{7,33})for(int z:new int[]{-691,-686}){
                p.put(s*x,2,z,CHISELED_QUARTZ_BLOCK);
                p.put(s*x,3,z,MOSS_BLOCK);
                p.put(s*x,4,z,s<0?CORNFLOWER:PINK_TULIP);
            }
            for(int j=0;j<=3;j++){
                int x=(7+8*j)*s,z=-694;
                p.put(x,2,z,CHISELED_QUARTZ_BLOCK);
                p.post(x,3,z,9,QUARTZ_PILLAR);
                for(int y:new int[]{3,8,10})p.put(x,y,z,GOLD);
                p.put(x,11,z,LIT);
                p.put(x,12,z,CHISELED_QUARTZ_BLOCK);
                p.put(x,13,z,END_ROD);
                if(j==3)break;
                for(int u=1;u<=7;u++){
                    int h=11-abs(4-u);
                    p.post(x+s*u,h,z,11,BOND);
                    p.put(x+s*u,12,z,MINT);
                    p.put(x+s*u,13,z,TEAL);
                    if(u%2==0)p.put(x+s*u,11,z,LIT);
                }
                p.lamp(x+4*s,10,z,2,false);
            }
            for(int d:SIDES){
                int z=-686+d*4;
                p.across(38*s,2,z,42*s,BOND);
                for(int x=38;x<=42;x++){
                    p.put(x*s,3,z,MOSS_BLOCK);
                    p.put(x*s,4,z,(x+d)%2==0?CORNFLOWER:WHITE_TULIP);
                }
                int x=44*s;
                p.put(x,2,z,CHISELED_QUARTZ_BLOCK);
                p.post(x,3,z,9,STRIPPED_CHERRY_LOG);
                for(int y=6;y<=12;y++){
                    int r=y==12?1:y<8?2:3;
                    for(int i=-r;i<=r;i++)for(int k=-r;k<=r;k++)
                        if(abs(i)+abs(k)<=r+1 && (i!=0 || k!=0 || y>9))
                            p.leaf(x+i,y,z+k,y%3==0 && k%2==0?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                }
                p.lamp(x-2*s,8,z,3,false);
            }
            p.put(38*s,2,-686,BARREL);
            p.put(42*s,2,-686,BARREL);
            p.across(39*s,2,-686,41*s,STRIPPED_CHERRY_LOG);
            p.put(38*s,3,-686,LANTERN);
            p.put(39*s,3,-686,CAKE);
            p.put(41*s,3,-686,FLOWER_POT);
            p.put(42*s,3,-686,LANTERN);
            for(int x:new int[]{39,41})for(int d:SIDES)
                p.stair(x*s,2,-686+2*d,CHERRY_STAIRS,d<0?NORTH:SOUTH);
        }
    }
}
