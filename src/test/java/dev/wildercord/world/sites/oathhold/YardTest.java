package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class YardTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private void clear(int x,int y,int z){
        var p=Drydock.PLAN;
        assertTrue(p.at(x,y,z)!=null && !p.at(x,y,z).isAir(),()->"ground "+x+","+y+","+z);
        for(int h=1;h<=3;h++){
            var b=p.at(x,y+h,z);
            assertTrue(b==null || b.isAir(),"blocked "+x+","+(y+h)+","+z+" "+b);
        }
    }

    @Test void timberStrapsLeaveAFullPavementAtTheShopSigns(){
        var yard=Drydock.PLAN;
        for(int x:new int[]{596,766}){
            for(int j=0;j<3;j++){
                int z=Drydock.stackZ(j);
                assertTrue(z>250 && z+1<259);
                assertNotNull(yard.at(x+3,2,z+1));
                assertFalse(yard.at(x+3,2,z+1).isAir());
            }
            for(int z=259;z<=261;z++)for(int i=1;i<=10;i++)for(int y=1;y<=3;y++){
                var state=yard.at(x+i,y,z);
                assertTrue(state==null || state.isAir(),"timber in pavement at "+(x+i)+","+z);
            }
        }
    }

    @Test void scaffolding(){
        ShipyardTest.together("yard",Drydock.PLAN);
        for(var a:SlipCrew.ALL)if(a.lz()>222)clear(a.lx(),a.ly()-1,a.lz());
        for(int d:new int[]{1,-1})for(int y=1;y<=17;y++)
            for(int z=226;z<=228;z++)clear(688+d*(47-y),y,z);
        for(int i=0;i<10;i++)for(int z=238;z<=242;z++)clear(681+i,17-i,z);
        for(int z=227;z<=234;z++)clear(689,17,z);
        assertEquals(37,SlipCrew.ALL.size());
    }

    @Test void hoist(){
        for(int x:new int[]{624,752}){
            assertTrue(Drydock.PLAN.at(x,2,232).is(LEVER));
            assertTrue(Drydock.PLAN.at(x,1,232).is(GOLD_BLOCK));
            int dir=ShipyardWheel.direction(x);
            var before=ShipyardWheel.pose(6,dir,0);
            var after=ShipyardWheel.pose(6,dir,ShipyardWheel.TURNS);
            assertEquals(12,after.translation().y()-before.translation().y(),.001);
            float last=-5;
            for(int i=0;i<=ShipyardWheel.TURNS;i++){
                float y=ShipyardWheel.pose(6,dir,i).translation().y();
                assertTrue(y>last);
                last=y;
                for(int rope:new int[]{4,5}){
                    var cable=ShipyardWheel.pose(rope,dir,i);
                    assertEquals(16.24,cable.translation().y()+cable.scale().y(),.001);
                    assertEquals(y+1.14,cable.translation().y(),.001);
                }
                for(int a=0;a<4;a++){
                    var spoke=ShipyardWheel.pose(a,dir,i);
                    var center=spoke.getMatrix().transformPosition(new org.joml.Vector3f(.5f));
                    assertEquals(0,center.length(),.002);
                }
            }
            for(int dx=-6;dx<=6;dx++)for(int z=238;z<=242;z++)for(int y=20;y<=36;y++){
                var b=Drydock.PLAN.at(x+dir*38+dx,y,z);
                assertTrue(b==null || b.isAir(),"load through "+b+" at "+dx+","+y+","+z);
            }
        }
    }
}
