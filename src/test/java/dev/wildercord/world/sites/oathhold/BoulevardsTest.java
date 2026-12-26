package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BoulevardsTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=3;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void crossings(){
        for(var r:GateRoad.values()){
            var p=Boulevards.plan(r);
            for(int v=249;v<=951;v++){
                if(r==GateRoad.EAST && v>=500)break;
                if(r==GateRoad.WEST?v>=536 && v<=688:v>=534 && v<=674)continue;
                for(int u=-5;u<=5;u++)clear(p,r.x(u,v),0,r.z(u,v));
                if(v%48==0)for(int u=-46;u<=46;u++)clear(p,r.x(u,v),0,r.z(u,v));
            }
        }
    }

    @Test void everyTrade(){
        assertEquals(124,Frontage.LOTS.size());
        for(var r:GateRoad.values()){
            var shops=java.util.EnumSet.noneOf(Frontage.Shop.class);
            var p=Boulevards.plan(r);
            for(var h:Frontage.LOTS){
                if(h.road()!=r)continue;
                shops.add(h.shop());
                var role=h.shop().office;
                for(int v:new int[]{2,17}){
                    assertEquals(h.shop(),Frontage.counter(h.x(4,v),2,h.z(4,v),role));
                    assertNull(Frontage.counter(h.x(4,v),2,h.z(4,v),OathholdCitizenRules.Archetype.TOWNSFOLK));
                    assertNull(Frontage.counter(h.x(4,v),10,h.z(4,v),role));
                    clear(p,h.x(4,v),1,h.z(4,v));
                }
                assertTrue(p.at(h.x(5,16),2,h.z(5,16)).isSolidRender());
                for(int y=3;y<=4;y++){
                    var item=p.at(h.x(5,16),y,h.z(5,16));
                    assertTrue(item==null || item.isAir());
                }
                clear(p,h.x(-2,13),1,h.z(-2,13));
                if(h.court()){
                    int x=r==GateRoad.EAST?-1:-4;
                    clear(p,h.x(x,-6),1,h.z(x,-6));
                    continue;
                }
                for(int y=1;y<8*h.floors();y+=8){
                    clear(p,h.x(0,h.sill()),y,h.z(0,h.sill()));
                    if(y==1)continue;
                    clear(p,h.x(4,-5),y,h.z(4,-5));
                    clear(p,h.x(4,-6),y,h.z(4,-6));
                    clear(p,h.x(1,h.sill()+1),y,h.z(1,h.sill()+1));
                    for(int i=0;i<8;i++)for(int x=-6;x<=-5;x++)
                        clear(p,h.x(x,-2+i),y-i,h.z(x,-2+i));
                }
            }
            assertEquals(4,shops.size());
        }
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(Frontage.ALL));
    }
}
