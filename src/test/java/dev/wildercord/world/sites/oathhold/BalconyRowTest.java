package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BalconyRowTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void clear(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->"blocked at "+x+","+y+","+z+" by "+b);
    }


    @Test void retainTheBedroomsInEachWardAndEveryDelivery(){
        int[] spare=new int[Theme.values().length];
        int terraces=0,relocated=0,kept=0;
        var all=new java.util.HashSet<BalconyRow.Platform>();
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48){
            if(OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20))continue;
            var lot=WardPlan.at(x-20,z-20);
            var before=WardStreets.original(lot);
            var after=WardStreets.addresses(lot);
            assertEquals(before.length,after.length);
            for(int j=0;j<after.length;j++){
                var old=before[j];var a=after[j];var h=a.house();
                assertEquals(old.x(),a.x());
                assertEquals(old.z(),a.z());
                assertEquals(old.trade(),a.trade());
                assertEquals(old.house().attic(),h.attic());
                assertEquals(old.house().front(),h.front());
                assertTrue(h.floors()>=2 && h.floors()<=4);
                int delta=old.house().floors()-h.floors();
                spare[h.theme().ordinal()]+=delta;
                if(delta>0)relocated+=delta;
                for(var mail:LostMail.OFFICES)if(mail.x()==a.x() && mail.z()==a.z()){
                    assertEquals(old,a);
                    assertEquals(mail.top(),a.house().top());
                    kept++;
                }
                if(!h.lookout())continue;
                terraces++;
                all.add(new BalconyRow.Platform(a.x(),h.top()+1,a.z()));
                assertEquals(10,h.top());
                var p=h.plan();
                int s=h.turn();
                for(int u=-4;u<=0;u++){
                    for(int y=11;y<=12;y++)clear(p,u*s,y,-2*s);
                }
                for(int y=11;y<=13;y++)clear(p,0,y,0);
                assertTrue(p.at(h.step()*s,10,-s).is(SPRUCE_STAIRS));
            }
        }
        for(var f:FairDay.values())for(var v:BalconyRow.around(f))assertTrue(all.remove(v));
        assertTrue(all.isEmpty(),all.toString());
        assertEquals(16,kept);
        assertTrue(terraces>=24 && relocated>0);
        for(int n:spare)assertEquals(0,n);
        System.out.println("BALCONIES "+terraces+" lookouts, "+relocated+" bedrooms placed in the same ward, "+kept+" deliveries protected");
    }
}
