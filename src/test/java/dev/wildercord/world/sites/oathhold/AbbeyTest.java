package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class AbbeyTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan p,int x,int y,int z){
        for(int v=1;v<=3;v++){
            var b=p.at(x,y+v,z);
            assertTrue(b==null || b.isAir(),"closed at "+x+","+(y+v)+","+z+" by "+b);
        }
    }

    @Test void occupantsAndBooks(){
        var p=SovereignAbbey.PLAN;
        var by=OathholdPopulation.sampleAllPlannedCitizens();
        for(var who:AbbeyChapter.ALL)assertTrue(by.contains(who));
        int n=0,sellers=0,singers=0;
        for(var who:by){
            int x=who.lx(),z=who.lz()+604,y=who.ly()-1;
            if(Math.abs(x)>73 || Math.abs(z)>70)continue;
            clear(p,x,y,z);
            var booth=BoatClub.find(who.lx(),who.ly(),who.lz(),who.archetype());
            if(booth!=null && booth.vendor())sellers++;
            else if(Mummer.seat(x,who.ly(),who.lz(),who.archetype())!=null)singers++;
            else n++;
        }
        assertEquals(75,n);
        assertEquals(12,singers);
        assertEquals(4,sellers);
        clear(p,0,0,66);
        clear(p,0,0,-54);
        clear(p,-5,0,-54);
        clear(p,-14,0,62);
        for(int s:new int[]{-1,1}){
            clear(p,55*s,0,8);
            clear(p,28*s,36,-19);
            assertTrue(p.at(28*s,37,-25).is(BELL));
            for(int z:new int[]{4,22,40})assertTrue(p.at(40*s,2,z).is(BELL));
        }
    }

    @Test void fourStepsAndBeds(){
        var p=SovereignAbbey.PLAN;
        for(int s:new int[]{-1,1}){
            clear(p,41*s,0,-59);
            for(int y=1;y<=36;y++)clear(p,41*s,y,-59+y);
            for(int x=29;x<=41;x++)clear(p,x*s,36,-21);
            clear(p,55*s+5,0,-7);
            for(int y=1;y<=10;y++)clear(p,55*s+5,y,y-7);
            for(int z=6;z<=42;z+=6)for(int x:new int[]{48,49,61,62}){
                clear(p,x*s,10,z);
                if(s>0)clear(p,x,0,z+1);
            }
        }
    }

    @Test void noBookOverChest(){
        var p=SovereignAbbey.PLAN;
        assertTrue(p.at(0,0,-54)!=null);
        clear(p,0,0,-54);
        for(int z=-53;z<=17;z++)clear(p,0,0,z);
        for(int z=31;z<66;z++)clear(p,0,0,z);
    }
}
