package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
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

    @Test void handsAgreeWithEachOtherAndTheDay(){
        for(var dial:ExchangeTime.values()){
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
