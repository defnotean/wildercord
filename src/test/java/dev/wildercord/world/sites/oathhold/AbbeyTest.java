package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StainedGlassBlock;
import static net.minecraft.core.Direction.*;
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

    @Test void allSeventyTwoSeatsHaveAnOpenApproachAndAnOppositeDiner(){
        var p=SovereignAbbey.PLAN;
        for(int wing:new int[]{-55,55}){
            int seats=0;
            for(int u:new int[]{-6,-2,2,6})for(int z=-44;z<=-28;z++){
                int x=wing+u;
                var b=p.at(x,2,z);
                if(b==null || !b.is(SPRUCE_STAIRS))continue;
                int table=wing+4*Integer.signum(u);
                var face=table>x?EAST:WEST;
                assertEquals(face,StreetSeat.Place.facing(b));
                var other=p.at(2*table-x,2,z);
                assertEquals(face.getOpposite(),StreetSeat.Place.facing(other));
                var a=p.at(x,2,z-1);
                var c=p.at(x,2,z+1);
                assertTrue(a!=null && StreetSeat.Place.row(b,a) || c!=null && StreetSeat.Place.row(b,c));
                assertTrue(p.at(table,2,z).isSolidRender());
                assertTrue(p.at(x+face.getStepX(),1,z).isSolidRender());
                clear(p,x,2,z);
                clear(p,x+face.getStepX(),1,z);
                seats++;
            }
            assertEquals(36,seats);
            for(int u=-6;u<=6;u++)for(int z:new int[]{-38,-30}){
                if(Math.abs(u)==2 || Math.abs(u)==6)assertTrue(p.at(wing+u,1,z).is(BIRCH_STAIRS));
                clear(p,wing+u,Math.abs(u)>=2?1:0,z);
            }
            for(int z=-13;z<=13;z++){
                clear(p,wing,0,-36+z);
                for(int x=-3;x<=3;x++){
                    var b=p.at(wing+x,17,-36+z);
                    assertTrue(b==null || b.isAir());
                    boolean dry=false;
                    for(int y=18;y<=31;y++){
                        var roof=p.at(wing+x,y,-36+z);
                        if(roof!=null && roof.isSolidRender())dry=true;
                    }
                    assertTrue(dry,"roof over the light well");
                }
            }
            for(int s:new int[]{-1,1}){
                for(int z:new int[]{-44,-36,-28}){
                    assertTrue(p.at(wing+4*s,17,z).is(RoyalMasonry.BRASS));
                    assertTrue(p.at(wing+4*s,16,z).is(IRON_CHAIN));
                }
                int panes=0;
                for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){
                    var g=p.at(wing+i,18+j,-36+15*s);
                    if(g==null || !(g.getBlock() instanceof StainedGlassBlock))continue;
                    panes++;
                    assertTrue(p.at(wing+i,18+j,-36+14*s).isAir());
                }
                assertEquals(44,panes);
            }
            assertTrue(p.at(wing+8,1,-38).is(wing>0?SMOKER:CARTOGRAPHY_TABLE));
            assertTrue(p.at(wing+8,2,-33).is(wing>0?CAKE:BREWING_STAND));
            assertTrue(p.at(wing+8,1,-36).is(WATER_CAULDRON));
            for(int z=-41;z<=-31;z++)clear(p,wing+7,0,z);
        }
    }

    @Test void refectoryKeepsTheDailyRoutesThroughBothHalls(){
        int east=0,west=0;
        for(var h:CivicRoads.all()){
            for(var path:java.util.List.of(h.sleep,h.dinner,h.wash,h.leisure,h.visit)){
                for(int i=0;i<=path.last();i++){
                    int at=path.step(i);
                    int x=CivicRoads.x(at),z=CivicRoads.z(at);
                    if(Math.abs(Math.abs(x)-55)>9 || Math.abs(z+640)>13)continue;
                    int floor=CivicRoads.y(at)-1;
                    assertTrue(SovereignAbbey.PLAN.at(x,floor,z+604).isSolidRender(),"missing route floor");
                    clear(SovereignAbbey.PLAN,x,floor,z+604);
                    if(x<0)west++;
                    else east++;
                }
            }
        }
        assertTrue(east>0 && west>0);
    }

    @Test void noBookOverChest(){
        var p=SovereignAbbey.PLAN;
        assertTrue(p.at(0,0,-54)!=null);
        clear(p,0,0,-54);
        for(int z=-53;z<=17;z++)clear(p,0,0,z);
        for(int z=31;z<66;z++)clear(p,0,0,z);
    }
}
