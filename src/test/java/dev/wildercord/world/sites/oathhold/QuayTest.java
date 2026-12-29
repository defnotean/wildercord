package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class QuayTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(int x,int y,int z){
        var p=EastQuay.PLAN;
        var below=p.at(x,y,z);
        assertTrue(below!=null && !below.isAir(),"no floor "+x+" "+y+" "+z);
        for(int i=1;i<=3;i++){
            var b=p.at(x,y+i,z);
            assertTrue(b==null || b.isAir(),"closed at "+x+","+(y+i)+","+z+" by "+b);
        }
    }

    @Test void street(){
        var p=EastQuay.PLAN;
        ShipyardTest.together("Quay",p);
        var homes=new java.util.HashSet<net.minecraft.core.BlockPos>();
        int count=0,players=0,diners=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=a.lx(),y=a.ly(),z=a.lz();
            if(x<501 || x>555 || Math.abs(z)>221)continue;
            assertTrue(homes.add(new net.minecraft.core.BlockPos(x,y,z)));
            clear(x,y-1,z);
            var actor=PennyPlayer.at(x,y,z,a.archetype());
            if(actor!=null){
                assertTrue(actor.street().quay());
                players++;
            }else if(Teahouse.at(x,y,z,a.archetype())!=null){
                assertTrue(EightLadles.KITCHEN.at(x,y-1,z)!=null);
                for(int h=0;h<3;h++)assertNull(EightLadles.KITCHEN.at(x,y+h,z));
                diners++;
            }else count++;
        }
        assertEquals(114,count);
        assertEquals(16,players);
        assertEquals(12,diners);
        clear(551,1,12);
        clear(551,1,-12);
        clear(537,1,-2);
        clear(518,1,0);
        clear(522,1,-8);
        clear(511,13,0);
        clear(518,24,-7);
        clear(521,1,45);
        clear(525,10,53);
        clear(518,9,86);
        clear(552,1,6);
        for(int s:new int[]{-1,1}){
            for(int j=1;j<=12;j++)clear(512+j,1+j,s*17);
            for(int j=1;j<=11;j++)clear(527-j,13+j,s*11);
            for(int z:EastQuay.ROW)assertTrue(p.at(542,4,s*z).is(LANTERN));
        }
    }

    @Test void fishAndStudy(){
        var plan=EastQuay.PLAN;
        for(int s:new int[]{-1,1})for(int k=-3;k<=3;k+=2){
            assertTrue(plan.at(543,3,s*32+k).is(PACKED_ICE));
            assertTrue(plan.at(544,5,s*32+k).is(IRON_CHAIN));
        }
        for(var h:FishRow.values())for(int j=1;j<h.levels;j++){
            int floor=1+j*9;
            assertTrue(plan.at(512,floor+6,h.z).is(RoyalMasonry.BRASS));
            assertTrue(plan.at(518,floor,h.z).is(WOOL.yellow()));
        }
    }

    @Test void chambers(){
        assertEquals(10,FishRow.values().length);
        int n=0;
        var jobs=new java.util.HashSet<OathholdCitizenRules.Archetype>();
        for(var f:FishRow.values()){
            assertTrue(jobs.add(f.job));
            clear(511,1,f.z);
            for(int j=1;j<f.levels;j++){
                int back=j==1?1:-1;
                for(int t=1;t<=9;t++)
                    clear(518+back*(t-6),t+9*(j-1)+1,f.z-f.side*back*(f.width-3));
                for(int s:new int[]{-1,1}){
                    clear(510,1+9*j,f.z+s*2);
                    clear(509,1+9*j,f.z+s*2);
                    n++;
                }
            }
        }
        assertEquals(28,n);
        for(int s:new int[]{-1,1})for(int u=7;u<=13;u+=3){
            clear(509,10,52+s*u);
            clear(508,10,52+s*u);
        }
        for(int j=2;j<=10;j++)clear(511+j,j,63);
        for(int j=2;j<=9;j++)clear(504+j,j,82);
    }

    @Test void kitchenBoothsHaveFootRoomAndDinersNoLongerWalkOnDishes(){
        var p=EastQuay.PLAN;
        int[] count=new int[12];
        var tables=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(int y:new int[]{2,3,10,11})for(int x=505;x<=535;x++)for(int z=36;z<=91;z++){
            var seat=p.at(x,y,z);
            if(seat==null || !seat.is(OAK_STAIRS))continue;
            var f=StreetSeat.Place.facing(seat);
            assertNotNull(f);
            int u=f.getStepX(),v=f.getStepZ();
            var a=p.at(x+v,y,z-u);
            var b=p.at(x-v,y,z+u);
            assertTrue(a!=null && StreetSeat.Place.row(seat,a) || b!=null && StreetSeat.Place.row(seat,b));
            assertTrue(p.at(x,y-1,z).isSolidRender());
            assertTrue(p.at(x+u,y-1,z+v).isSolidRender());
            for(int j=0;j<2;j++){
                var head=p.at(x,y+j+1,z);
                var front=p.at(x+u,y+j,z+v);
                assertTrue(head==null || head.isAir());
                assertTrue(front==null || front.isAir());
            }
            var back=p.at(x-u,y+1,z-v);
            assertFalse(back!=null && f==StreetSeat.Place.facing(back));
            assertTrue(p.at(x+2*u,y,z+2*v).isSolidRender());
            tables.add(new net.minecraft.core.BlockPos(x+2*u,y,z+2*v));
            count[y]++;
        }
        assertEquals(42,count[2]);
        assertEquals(6,count[3]);
        assertEquals(9,count[10]);
        assertEquals(12,count[11]);
        for(var resident:CivicRoads.all()){
            for(var route:java.util.List.of(resident.sleep,resident.wash,resident.dinner,resident.visit,resident.leisure)){
                for(int j=0;j<=route.last();j++){
                    int step=route.step(j),x=CivicRoads.x(step),z=CivicRoads.z(step);
                    if(x<505 || x>535 || z<36 || z>91)continue;
                    var here=CivicRoads.local(step);
                    assertFalse(tables.contains(here) || tables.contains(here.below()),()->"over dinner at "+here);
                    var floor=p.at(x,here.getY()-1,z);
                    assertTrue(floor!=null && !floor.isAir(),()->"lost route at "+here);
                    for(int i=0;i<=1;i++){
                        var at=p.at(x,here.getY()+i,z);
                        assertTrue(at==null || at.isAir() || at.getCollisionShape(
                            net.minecraft.world.level.EmptyBlockGetter.INSTANCE,here.above(i)).isEmpty(),
                            ()->"walk obstructed at "+here+" by "+at);
                    }
                }
            }
        }
    }

    @Test void theMarlinAndTheThirdPotLeaveTheirStoriesInTheRooms(){
        var p=EastQuay.PLAN;
        for(int[] plate:new int[][]{{533,3,64},{533,3,44},{524,3,48},{515,3,46}}){
            var food=p.at(plate[0],plate[1],plate[2]);
            assertTrue(food.is(SEA_PICKLE) && food.getFluidState().isEmpty());
            assertEquals(2,food.getValue(net.minecraft.world.level.block.SeaPickleBlock.PICKLES));
        }
        assertTrue(p.at(510,11,56).is(CHISELED_BOOKSHELF));
        assertTrue(p.at(510,13,56).is(WALL_BANNER.blue()));
        assertTrue(p.at(509,13,56).is(BRICKS));
        for(int i=0;i<3;i++){
            int z=88-i;
            assertTrue(p.at(513,10,z).is(SMOKER));
            assertEquals(i+1,p.at(513,11,z).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL));
            clear(514,9,z);
            assertTrue(p.at(526,4,79+i*3).is(WATER_CAULDRON));
        }
        for(int z:new int[]{78,86})assertTrue(p.at(527,6,z).is(WALL_BANNER.lightBlue()));
        for(int z:new int[]{42,56}){
            for(int i=-1;i<=1;i++)clear(524,2,z+i);
            for(int s:new int[]{-1,1})assertTrue(p.at(526,2,z+s*2).is(STONE_BRICK_STAIRS));
        }
    }
}
