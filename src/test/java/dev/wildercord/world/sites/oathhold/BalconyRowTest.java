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


    @Test void clearAndWorkingAtEveryHeight(){
        var used=new java.util.HashSet<Lane.Use>();
        for(var r:RoofGarden.all()){
            used.add(r.lane().trade());
            var p=r.plan();
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int h=1;h<=3;h++)clear(p,x,h,z);
            int t=r.turn();
            assertSame(r,RoofGarden.counter(r.u(),r.v()));
            int dx=r.u()-r.x(),dz=r.v()-r.z();
            assertTrue(p.at(dx,1,dz).is(CHISELED_TUFF_BRICKS));
            assertTrue(p.at(dx+t,1,dz).is(RoyalMasonry.BRASS));
            for(int h=1;h<=2;h++)clear(p,dx-2*t,h,dz);
            for(int x=-5;x<=0;x++)for(int h=1;h<=2;h++)clear(p,t*x,h,-2*t);
            for(int x=-5;x<=-4;x++)for(int z=-1;z<=3;z++)for(int h=0;h<=3;h++)clear(p,x*t,h,z*t);
        }
        assertTrue(used.size()>=12,used.toString());
        System.out.println("ROOF SHOPS "+RoofGarden.all().size()+" houses in "+used.size()+" trades");
    }

    @Test void theFourPitchesStayOnTheirOwnPartyWalls(){
        int[] count=new int[4];
        var checked=new java.util.HashSet<House>();
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48){
            if(OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20))continue;
            for(var a:WardStreets.addresses(WardPlan.at(x-20,z-20))){
                var h=a.house();
                if(h.climb())continue;
                count[GableEnds.shape(h)]++;
                if(!checked.add(h))continue;
                var p=h.plan();
                for(int u=-8;u<=8;u++)for(int v=-h.d()-1;v<=h.d()+1;v++){
                    boolean cover=false;
                    for(int y=0;y<=15;y++)if(p.at(u,h.top()+y,v)!=null && !p.at(u,h.top()+y,v).isAir())cover=true;
                    assertTrue(cover,h+" "+u+","+v);
                }
                for(int i=-10;i<=10;i++)for(int s:new int[]{1,-1})for(int y=1;y<=15;y++){
                    clear(p,i,h.top()+y,(h.d()+2)*s);
                    clear(p,9*s,h.top()+y,i);
                }
            }
        }
        for(int n:count)assertTrue(n>125);
        System.out.println("PRIVATE EAVES "+java.util.Arrays.toString(count)+" in "+checked.size()+" sections");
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
