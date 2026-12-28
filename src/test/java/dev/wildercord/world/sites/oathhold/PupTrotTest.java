package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;


class PupTrotTest {
    @BeforeAll static void launch(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void everyPawLandsOnClearGroundAndEveryPeriodCloses(){
        for(var dog:PupTrot.values()){
            boolean bread=dog==PupTrot.TEACAKE,sleep=dog==PupTrot.PECAN;
            var plan=bread?BreadHoist.LANE:FirstBellHouse.HOUSE;
            int y=sleep?2:1;
            for(int j=0;j<dog.period*4;j++){
                double t=j*.25;
                var q=dog.at(t);var next=dog.at(t+.25);
                assertEquals(q,dog.at(t+dog.period));
                assertEquals(q,dog.at(t-dog.period));
                assertTrue(hypot(next.x()-q.x(),next.z()-q.z())<.062);
                assertTrue(abs(next.yaw()-q.yaw())<.073);
                for(int i:new int[]{-1,1})for(int k:new int[]{-1,1}){
                    int u=(int)round(q.x()+.391*i),v=(int)round(q.z()+.323*k);
                    String id=dog+" at "+u+","+v;
                    assertNull(plan.at(u,y,v),id);
                    if(!bread)assertNotNull(plan.at(u,y-1,v),id);
                }
            }
            if(sleep)continue;
            assertEquals(1,dog.at(dog.period*.25).carry());
            assertEquals(0,dog.at(dog.period*.75).carry());
            assertEquals(dog.reach*2,dog.at(dog.period*.5).z()-dog.at(0).z(),1e-10);
        }
    }
}
