package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class HighStreetTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=2;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void fourTrades(){
        int count=0;
        var signatures=new java.util.HashSet<String>();
        for(var q:OuterWorkshop.SITES){
            String name=q.name();
            var notes=WorkSlips.notes(q);
            assertTrue(signatures.add(notes.title()) && signatures.add(notes.reply()));
            var p=HighStreet.plan(q);
            ShipyardTest.together(name,p);
            int x=q.x(0),z=q.z(0);
            assertArrayEquals(new int[]{-23,-24,23,24},p.bounds());
            clear(p,q.x(-4)-x,0,q.z(14)-z);
            clear(p,q.x(5)-x,0,q.z(-18)-z);
            assertTrue(p.at(q.x(4)-x,1,q.z(14)-z).is(GILDED_BLACKSTONE));
            for(int i=-23;i<=23;i++){
                clear(p,i,0,q.z(16)-z);
                for(int j=-24;j<=-20;j++)clear(p,i,0,q.z(j)-z);
            }
            for(int i:new int[]{-19,19})for(int j=-24;j<=24;j++)clear(p,i,0,j);
            for(var r:OuterWorkshop.ALL){
                int u=r.lx()-x,v=r.lz()-z;
                if(Math.abs(u)>23 || Math.abs(v)>24)continue;
                clear(p,u,r.ly()-1,v);count++;
            }
        }
        assertEquals(57,count);
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(OuterWorkshop.ALL));
    }

    @Test void movingPartsHaveSpace(){
        var m=HighStreet.plan(OuterWorkshop.BREADHOUSE);
        for(int u=-12;u<=12;u++)for(int y=15;y<=37;y++){
            if(u*u+(y-25)*(y-25)>144 || Math.abs(u)<2 && Math.abs(y-25)<2)continue;
            for(int z=-7;z<=-5;z++){
                var b=m.at(u,y,z);
                assertTrue(b==null || b.isAir(),u+" "+y+" "+z+" "+b);
            }
        }
        var f=HighStreet.plan(OuterWorkshop.BELLHOUSE);
        for(int u=-4;u<=4;u++)for(int y=6;y<=16;y++){
            for(int z=-1;z<=9;z++){
                var block=f.at(u,y,z);
                assertTrue(block==null || block.isAir(),"lip "+u+" "+y+" "+z+" "+block);
            }
        }
    }
}
