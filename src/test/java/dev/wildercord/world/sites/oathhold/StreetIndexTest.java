package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.OathholdPopulation.*;

final class StreetIndexTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @Test void everyPostOnceEvenWhenBuilderAndLocalChunkBoundariesDiffer(){
        var all=sampleAllPlannedCitizens();
        for(int offset:new int[]{0,3,8,15}){
            var hits=new ArrayList<PlannedSpawn>();
            for(int z=-1040+offset;z<1024;z+=16)for(int x=-1040+offset;x<1024;x+=16){
                int a=hits.size();
                StreetIndex.in(x,x+15,z,z+15,hits::add);
                for(int k=a;k<hits.size();k++){
                    var p=hits.get(k);
                    assertTrue(p.lx()>=x && p.lx()<x+16 && p.lz()>=z && p.lz()<z+16);
                }
            }
            assertEquals(all.size(),hits.size());
            assertEquals(new HashSet<>(all),new HashSet<>(hits));
        }
    }
    @Test void eachBoxPreservesAuthoredOrder(){
        var all=sampleAllPlannedCitizens();
        for(var r:new int[][]{{-160,-113,128,175},{-64,156,-66,48},{93,96,238,241},
            {-1033,1117,-1033,1117},{-16,7,-8,6},{-64,179,-185,-20},{955,1042,-168,-98}}){
            var piece=new ArrayList<PlannedSpawn>();
            StreetIndex.in(r[0],r[1],r[2],r[3],piece::add);
            assertEquals(all.stream().filter(p->p.lx()>=r[0]&&p.lx()<=r[1]&&p.lz()>=r[2]&&p.lz()<=r[3]).toList(),piece);
        }
    }
}
