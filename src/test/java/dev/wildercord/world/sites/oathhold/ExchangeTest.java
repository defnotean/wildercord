package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class ExchangeTest {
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

    @Test void everyoneHasRoom(){
        var p=KingsExchange.PLAN;
        var plan=OathholdPopulation.sampleAllPlannedCitizens();
        for(var s:ExchangeStaff.ALL)assertTrue(plan.contains(s));
        int n=0,guests=0,sellers=0,dancers=0;
        for(var s:plan){
            if(Math.abs(s.lx())>73 || Math.abs(s.lz()-604)>70)continue;
            clear(p,s.lx(),s.ly()-1,s.lz());
            var booth=BoatClub.find(s.lx(),s.ly(),s.lz(),s.archetype());
            if(booth!=null && booth.vendor())sellers++;
            else if(SupperGuests.ALL.contains(s)){
                clear(FirstLight.PLAN,s.lx(),s.ly()-1,s.lz());
                guests++;
            }else if(Mummer.seat(s.lx(),s.ly(),s.lz(),s.archetype())!=null)dancers++;
            else n++;
        }
        assertEquals(103,n);
        assertEquals(24,dancers);
        assertEquals(4,sellers);
        assertEquals(13,guests);
    }

    @Test void aboveTheHall(){
        var p=KingsExchange.PLAN;
        for(int s:new int[]{-1,1}){
            for(int j=0;j<=12;j++)clear(p,s*54,j,551+j);
            for(int t:new int[]{-1,1}){
                for(int j=0;j<=28;j++)clear(p,s*(48-j),j+12,563+t*16);
                for(int j=14;j<20;j++)clear(p,s*j,40,563+t*16);
            }
            for(int j=0;j<=29;j++)clear(p,s*11,40+j,549+j);
            clear(p,39*s,0,558);
            clear(p,40*s,0,562);
            clear(p,36*s,12,572);
        }
        clear(p,0,40,582);
        clear(p,0,69,556);
        clear(p,0,0,540);
        clear(p,-18,0,653);
    }

    @Test void customersCanSeeThroughTheLancetsAndUseBothFloors(){
        var p=KingsExchange.PLAN;
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            int z=t<0?546:581;
            var trade=s<0?(t<0?CRAFTING_TABLE:SMOKER):(t<0?LOOM:SMITHING_TABLE);
            var sample=s<0?(t<0?CARTOGRAPHY_TABLE:CRAFTING_TABLE):(t<0?LOOM:ANVIL);
            assertTrue(p.at(s*13,1,z).is(trade));
            clear(p,s*13,0,z-t);
            clear(p,s*13,0,z-2*t);
            assertTrue(p.at(s*22,13,563+t*18).is(sample));
            clear(p,s*22,12,563+t*17);
            for(int v=10;v<=13;v++){
                int row=563+t*v;
                var seat=p.at(s*13,13,row);
                assertTrue(seat.is(SPRUCE_STAIRS));
                assertEquals(s<0?EAST:WEST,StreetSeat.Place.facing(seat));
                assertTrue(StreetSeat.Place.row(seat,p.at(s*13,13,row+(v==13?-t:t))));
                clear(p,s*12,12,row);
                assertNull(p.at(s*13,14,row));
                assertNull(p.at(s*13,15,row));
            }
            for(int x=33;x<=35;x++){
                int u=x*s;
                var seat=p.at(u,13,563+t*14);
                assertEquals(t<0?NORTH:SOUTH,StreetSeat.Place.facing(seat));
                assertTrue(StreetSeat.Place.row(seat,p.at(u+(x==35?-s:s),13,563+t*14)));
                clear(p,u,12,563+t*15);
                assertNull(p.at(u,14,563+t*14));
                assertNull(p.at(u,15,563+t*14));
            }
            for(int a=22;a<=58;a+=12){
                for(int u=-4;u<=4 && a+u<=58;u++)for(int y=14;y<=26+RoyalMasonry.profile(Math.abs(u)+1,5,7);y++){
                    var inside=p.at(s*(a+u),y,563+t*20);
                    var outside=p.at(s*(a+u),y,563+t*21);
                    assertTrue(inside.isAir(),"blocked at "+s*(a+u)+","+y+","+t*20);
                    assertTrue(outside!=null && !outside.isAir(),"open to rain at "+a+","+u+","+y);
                }
            }
            assertTrue(p.at(s*60,14,563+t*20).is(RoyalMasonry.LIT),"turret");
        }
    }

    @Test void theMoonAndPansHangAboveTwoOpenStreets(){
        var p=KingsExchange.PLAN;
        for(int x=-12;x<=12;x++)for(int z=-18;z<=18;z++){
            if(Math.abs(x)<=6 || Math.abs(z)<=3){
                clear(p,x,0,563+z);
                clear(p,x,3,563+z);
            }
        }
        assertTrue(p.at(0,18,561).is(RoyalMasonry.LIT));
        for(int s:new int[]{-1,1}){
            assertTrue(p.at(s*7,7,561).is(RoyalMasonry.LIT));
            for(int i:new int[]{-1,1})for(int y=9;y<=11;y++)
                assertTrue(p.at(s*7+2*i,y,561).is(IRON_CHAIN));
        }
    }

    @Test void furnitureMissesExistingWalksAndBedrooms(){
        // Check the changes alone. A stair on an older route may
        // legitimately intersect that walk's three-block clearance.
        var p=new CivicPlan(t->ExchangeRooms.fit(t.facade(0,0,563,SOUTH)));
        int n=0;
        for(var h:CivicRoads.all()){
            var head=CivicRoads.local(h.pillow);
            var foot=head.relative(h.head.getOpposite());
            for(var end:java.util.List.of(head,foot))
                clear(p,end.getX(),end.getY()-1,end.getZ());
            for(var path:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
                for(int i=0;i<=path.last();i++){
                    int at=path.step(i);
                    int x=CivicRoads.x(at),z=CivicRoads.z(at);
                    if(Math.abs(x)>60 || Math.abs(z-563)>20)continue;
                    clear(p,x,CivicRoads.y(at)-1,z);
                    n++;
                }
            }
        }
        assertTrue(n>0,"missing Exchange paths");
    }

    @Test void handsAgreeWithEachOtherAndTheDay(){
        for(var dial:ExchangeTime.values()){
            if(dial.side>0)for(int tick:new int[]{-250,0,2100,4250,15750,24100})
                assertEquals(dial.rotation(tick),ExchangeRooms.hand(dial.minute,tick));
            double first=dial.rotation(0);
            assertEquals(dial.minute?1:-1,Math.cos(first),.001);
            assertEquals(dial.minute?-dial.side:dial.side,Math.sin(dial.rotation(dial.minute?250:3000)),.001);
            assertEquals(dial.rotation(328),dial.rotation(24328));
            assertEquals(dial.rotation(0),dial.rotation(-24000));
            var arm=dial.hand(1000);
            assertEquals(dial.minute?10.8:7.5,arm.scale().y(),.001);
        }
        var p=KingsExchange.PLAN;
        for(int s:new int[]{-1,1})for(int z:new int[]{26,27}){
            for(int x=-10;x<=10;x++)for(int dy=-10;dy<=10;dy++){
                double r=Math.hypot(x,dy);
                if(r>=10 || r<1)continue;
                var b=p.at(x,54+dy,563+s*z);
                assertTrue(b==null || b.isAir(),"hands through "+b+" at "+x+" "+dy+" "+z);
            }
        }
    }
}
