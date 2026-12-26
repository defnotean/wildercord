package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class RoofworkTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void clear(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->"blocked at "+x+","+y+","+z+" by "+b);
    }

    @Test void flightsClearEachOtherAndFinishBesideTheTable(){
        var shapes=new java.util.HashSet<String>();
        int checked=0;
        for(var t:Theme.values())if(t!=Theme.CITADEL)for(var roof:Roof.values()){
            for(int turn:new int[]{-1,1})for(int d:new int[]{5,6})for(int n=2;n<=4;n++){
                var h=new House(7,d,n,t,roof,turn==1?Direction.SOUTH:Direction.NORTH,true);
                var p=h.plan();
                for(int k=0;k<n;k++)for(int lane=-5;lane<=-4;lane++){
                    int x=lane*turn;
                    for(int j=0;j<=4;j++){
                        int z=(3-j)*turn,y=k*5+1+j;
                        assertTrue(p.at(x,y,z).is(SPRUCE_STAIRS));
                        assertNotNull(p.at(x,y-1,z));
                        for(int up=1;up<=3;up++)clear(p,x,y+up,z);
                    }
                }
                for(int y=h.top()+1;y<=h.top()+2;y++){
                    for(int u=-5;u<=2;u++)clear(p,u*turn,y,-2*turn);
                    for(int u=0;u<4;u++)clear(p,u*turn,y,0);
                }
                assertTrue(p.at(4*turn,h.top()+1,turn).is(STRIPPED_SPRUCE_LOG));
                if(turn==1 && n==4 && d==6){
                    StringBuilder sign=new StringBuilder();
                    for(int x=-8;x<=8;x++)for(int z=-7;z<=7;z++){
                        int y=45;
                        while(y>20 && (p.at(x,y,z)==null || p.at(x,y,z).isAir()))y--;
                        sign.append((char)('a'+y-20));
                    }
                    assertTrue(shapes.add(sign.toString()),h.toString());
                }
                checked++;
            }
        }
        assertEquals(192,checked);
        assertEquals(16,shapes.size());
    }

    @Test void everyCrossingHasTwoDoorsAndAvoidsPillowsAndStairWells(){
        int links=0,attics=0,covered=0;
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48){
            if(OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20))continue;
            var b=WardPlan.at(x-20,z-20);
            var a=WardStreets.addresses(b);
            for(var h:a)if(h.house().attic())attics++;
            var road=GalleryLink.forBlock(b,a);
            if(road==null)continue;
            links++;
            if(road.covered())covered++;
            int endpoints=0;
            for(var shop:a){
                var h=shop.house();
                if(shop.z()-2*h.turn()!=road.z())continue;
                assertEquals(12,Math.abs(shop.x()-road.x()));
                assertNotEquals(-2,h.pillowZ());
                var p=h.plan();
                for(int u=-5;u<=5;u++){
                    for(int y=6;y<=7;y++)clear(p,u,y,-2*h.turn());
                }
                endpoints++;
            }
            assertEquals(2,endpoints);
            var p=road.plan();
            for(int u=-5;u<=5;u++){
                assertNotNull(p.at(u,5,0));
                clear(p,u,6,0);
                clear(p,u,7,0);
            }
        }
        assertEquals(1450,attics);
        assertEquals(348,links);
        assertEquals(193,covered);
    }
}
