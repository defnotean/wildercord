package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class PalaceFallsTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=2;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void pools(){
        for(var q:WaterStair.values()){
            var p=PalaceFalls.plan(q);
            ShipyardTest.together(q.name(),p);
            int water=0;
            for(int u=-20;u<=20;u++)for(int v=5;v<=22;v++)for(int y=0;y<=20;y++){
                int x=q.x(v)-q.x(0),z=q.z(u)+128;
                var a=p.at(x,y,z);
                if(a==null || !a.is(WATER))continue;
                water++;
                if(!a.getFluidState().isSource()){
                    if(v==10)assertTrue(y>6);
                    else if(v==14)assertTrue(y>3);
                    else assertEquals(17,v);
                    assertTrue(p.at(x,y-1,z).is(WATER));
                    continue;
                }
                for(var d:net.minecraft.core.Direction.values()){
                    if(d==net.minecraft.core.Direction.UP)continue;
                    var n=p.at(x+d.getStepX(),y+d.getStepY(),z+d.getStepZ());
                    assertTrue(n!=null && (n.is(WATER) || n.isSolid()),u+" "+y+" "+v+" "+d+" "+n);
                }
            }
            assertTrue(water>540,"basins "+water);
        }
    }

    @Test void stairs(){
        int n=0;
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(WaterStair.ALL));
        for(var q:WaterStair.values()){
            var p=PalaceFalls.plan(q);
            for(int s:new int[]{-1,1})for(int a:new int[]{39,57,73}){
                for(int u=a-4;u<=a+4;u++)clear(p,q.x(29)-q.x(0),0,q.z(u*s)+128);
                assertTrue(p.at(q.x(30)-q.x(0),1,q.z((a+2)*s)+128).is(SPRUCE_STAIRS));
            }
            for(int v=24;v<=27;v++)for(int u=-83;u<=83;u++)clear(p,q.x(v)-q.x(0),0,q.z(u)+128);
            for(int s:new int[]{-1,1}){
                int y=0;
                for(int v=23;v>=0;v--){
                    if(v>=16 || v>=5 && v<=12)y++;
                    for(int i=-4;i<=4;i++)clear(p,q.x(v)-q.x(0),y,q.z(s*70+i)+128);
                }
                assertEquals(16,y);
            }
            for(var post:WaterStair.ALL){
                if(Integer.signum(post.lx())!=q.side)continue;
                clear(p,post.lx()-q.x(0),post.ly()-1,post.lz()+128);
                n++;
            }
            clear(p,q.x(5)-q.x(0),0,q.z(-4)+128);
            clear(p,q.x(10)-q.x(0),0,q.z(51)+128);
        }
        assertEquals(30,n);
    }

    @Test void order(){
        assertEquals(0,EarlyBell.next(0,true));
        assertEquals(0,EarlyBell.next(0,false));
        assertEquals(1,EarlyBell.next(1,false));
        assertEquals(3,EarlyBell.next(1,true));
        assertEquals(3,EarlyBell.next(3,true));
        assertEquals(7,EarlyBell.next(3,false));
        assertEquals(7,EarlyBell.next(7,false));
        assertNotEquals(EarlyBell.hint(7),EarlyBell.hint(3));
    }
}
