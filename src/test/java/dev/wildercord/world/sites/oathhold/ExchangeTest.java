package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.WallBannerBlock;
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

    @Test void daylightReachesBothReadingRoomsWithoutRemovingAnyExteriorGlass(){
        var p=KingsExchange.PLAN;
        int street=0,high=0,rose=0;
        for(int s:new int[]{-1,1}){
            for(int z=-16;z<=16;z++)for(int y=3;y<=52;y++){
                boolean low=y<=10 && Math.abs(z)>=9 && Math.abs(z)<=15;
                boolean upper=y>=15 && y<=29;
                boolean round=y>=32 && Math.abs(z)<=10;
                if(!low && !upper && !round)continue;
                var outer=p.at(s*(low?63:64),y,563+z);
                var behind=p.at(s*62,y,563+z);
                if(behind!=null && behind.isAir()){
                    assertTrue(outer!=null && !outer.isAir(),"hole at "+s+" "+y+" "+z);
                }
                if(outer==null || !(outer.getBlock() instanceof StainedGlassBlock))continue;
                assertTrue(behind.isAir(),"blind end wall at "+s+" "+y+" "+z);
                if(!low)assertTrue(p.at(63*s,y,563+z).isAir());
                if(low)street++;
                else if(upper){
                    high++;
                    var shelf=p.at(s*61,y,563+z);
                    assertFalse(shelf!=null && shelf.is(BOOKSHELF));
                }else rose++;
            }
            bench(p,61*s,13,561,565);
            bench(p,61*s,13,553,554);
            bench(p,61*s,13,572,573);
            for(int t:new int[]{-1,1}){
                assertTrue(p.at(61*s,13,563+3*t).is(t<0?CARTOGRAPHY_TABLE:SMITHING_TABLE));
                clear(p,60*s,12,563+3*t);
                assertTrue(p.at(61*s,19,563+6*t).is(BOOKSHELF));
                for(int u=52;u<=54;u++){
                    var seat=p.at(s*u,13,563+t*19);
                    assertEquals(t<0?SOUTH:NORTH,StreetSeat.Place.facing(seat));
                    assertTrue(StreetSeat.Place.row(seat,p.at(s*(u==54?53:u+1),13,563+t*19)));
                    clear(p,s*u,13,563+t*19);
                }
                assertTrue(p.at(s*55,13,563+t*19).is(CARTOGRAPHY_TABLE));
                for(int u=49;u<=55;u++)clear(p,s*u,12,563+t*18);
            }
        }
        assertEquals(84,street);
        assertEquals(528,high);
        assertEquals(424,rose);
    }

    @Test void allSixSteepleWindowsOpenBehindTheirGlass(){
        var p=KingsExchange.PLAN;
        for(int s:new int[]{-1,1}){
            for(int center:new int[]{552,563,574}){
                int panes=0;
                for(int z=center-4;z<=center+4;z++)for(int y=50;y<=65;y++){
                    var glass=p.at(16*s,y,z);
                    assertNotNull(glass,"missing outer wall");
                    if(!(glass.getBlock() instanceof StainedGlassBlock))continue;
                    panes++;
                    assertTrue(p.at(15*s,y,z).isAir(),"blocked glass at "+s+" "+y+" "+z);
                }
                assertEquals(97,panes);
                for(int end:new int[]{-4,4})assertTrue(p.at(15*s,49,center+end).is(RoyalMasonry.LIT));
            }
            // Each inlay must leave the clock's through axle intact.
            assertTrue(p.at(0,54,563+s*22).is(STRIPPED_DARK_OAK_LOG));
            assertTrue(p.at(0,54,563+s*23).is(RoyalMasonry.GOLD));
            int hours=0;
            for(int x=-11;x<=11;x++)for(int y=43;y<=65;y++){
                if(p.at(x,y,563+s*22).is(RoyalMasonry.LIT))hours++;
            }
            assertEquals(6,hours,"hours owed to the baker");
            for(int x:new int[]{51,57})for(int j=3;j<=11;j+=4){
                assertTrue(p.at(s*x,j+1,551+j).is(DARK_OAK_FENCE));
                assertTrue(p.at(s*x,j+2,551+j).is(LANTERN));
            }
        }
    }

    @Test void theTendersWorkWithinArmsReachAndLeaveTheLandingsOpen(){
        var p=KingsExchange.PLAN;
        int posts=0;
        for(var s:ExchangeStaff.ALL){
            if(s.ly()<41)continue;
            int x=s.lx(),z=s.lz();
            clear(p,x,s.ly()-1,z);
            var expected=z==548 && x<0?LOOM:z==579 && x>0?CRAFTING_TABLE:CARTOGRAPHY_TABLE;
            boolean reached=false;
            for(int i=x-1;i<=x+1;i++)for(int j=z-1;j<=z+1;j++){
                var b=p.at(i,s.ly(),j);
                if(b==null || !b.is(expected))continue;
                // An empty top and both open sides of any diagonal
                // rule out reaching through the corner of a cupboard.
                clear(p,i,s.ly(),j);
                if(i!=x && j!=z){
                    clear(p,i,s.ly()-1,z);
                    clear(p,x,s.ly()-1,j);
                }
                reached=true;
            }
            assertTrue(reached,"no "+expected+" beside "+s);
            posts++;
        }
        assertEquals(8,posts);
        for(int x=-4;x<=4;x+=2){
            var flag=p.at(x,74,545);
            assertTrue(flag.is(WALL_BANNER.white()));
            assertEquals(SOUTH,flag.getValue(WallBannerBlock.FACING));
            assertTrue(p.at(x,74,544).is(x==0?RoyalMasonry.GOLD:RoyalMasonry.BRASS));
        }
        for(int x=-14;x<=14;x++)for(int z:new int[]{547,548,578,579})clear(p,x,40,z);
        for(int s:new int[]{-1,1}){
            for(int z=548;z<=578;z++)clear(p,s,69,z);
            bench(p,13*s,41,565,568);
            bench(p,4*s,70,570,572);
        }
    }

    private static void bench(CivicPlan p,int x,int y,int start,int end){
        for(int z=start;z<=end;z++){
            var seat=p.at(x,y,z);
            assertTrue(seat.is(y==70?DARK_OAK_STAIRS:SPRUCE_STAIRS));
            assertEquals(x<0?EAST:WEST,StreetSeat.Place.facing(seat));
            assertTrue(StreetSeat.Place.row(seat,p.at(x,y,z==end?z-1:z+1)));
            clear(p,x,y,z);
            clear(p,x-Integer.signum(x),y-1,z);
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
        var p=new CivicPlan(t->{
            var hall=t.facade(0,0,563,SOUTH);
            ExchangeRooms.fit(hall);
            ClockRooms.fit(hall);
            ExchangeGallery.railLamps(hall);
            ExchangeGallery.readingRoom(hall);
        });
        int n=0,upstairs=0;
        for(var h:CivicRoads.all()){
            var head=CivicRoads.local(h.pillow);
            var foot=head.relative(h.head.getOpposite());
            for(var end:java.util.List.of(head,foot))
                clear(p,end.getX(),end.getY()-1,end.getZ());
            for(var path:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
                for(int i=0;i<=path.last();i++){
                    int at=path.step(i);
                    int x=CivicRoads.x(at),z=CivicRoads.z(at);
                    if(Math.abs(x)>61 || Math.abs(z-563)>22)continue;
                    clear(p,x,CivicRoads.y(at)-1,z);
                    if(CivicRoads.y(at)>=41)upstairs++;
                    n++;
                }
            }
        }
        assertTrue(n>upstairs && upstairs>0,"missing hall or tower paths");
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
