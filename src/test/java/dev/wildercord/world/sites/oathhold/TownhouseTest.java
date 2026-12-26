package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class TownhouseTest {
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

    @Test void everyFloorHasAFlightWithAFreeLanding(){
        int count=0;
        for(var theme:Theme.values())for(var style:Roof.values()){
            for(int w:new int[]{5,7,8,10})for(int turn:new int[]{-1,1}){
                int d=w==10?11:w;
                var h=new House(w,d,4,theme,style,turn<0?Direction.NORTH:Direction.SOUTH);
                var plan=h.plan();
                for(int floor=0;floor<3;floor++){
                    int y=5*floor;
                    for(int i=0;i<h.width();i++){
                        int x=turn*(h.step()+i);
                        clear(plan,x,y,turn*4);
                        for(int j=0;j<5;j++){
                            int z=turn*(3-j);
                            assertTrue(plan.at(x,y+1+j,z).is(SPRUCE_STAIRS));
                            clear(plan,x,y+j+1,z);
                        }
                        clear(plan,x,y+5,-2*turn);
                    }
                    for(int u=0;u<=1;u++)clear(plan,turn*(h.pillowX()+u),y+5,turn*h.pillowZ());
                    count++;
                }
                if(w>=7)clear(plan,(w-2)*turn,0,(2-d)*turn);
                for(int k=-d;k<=d;k++){
                    for(int j=1;j<=2;j++){
                        var b=plan.at(0,j,k);
                        assertTrue(b==null || b.isAir(),"blocked in shop "+h+" "+k);
                    }
                }
            }
        }
        assertEquals(480,count);
    }

    @Test void businessSignsAreDifferentAndShopsHaveAnAisle(){
        var unique=new java.util.HashSet<String>();
        for(var job:Trade.values()){
            for(int r:new int[]{5,7,8,10})for(int turn:new int[]{-1,1}){
                var plan=new Shop(r,r,job,turn>0?Direction.SOUTH:Direction.NORTH).plan();
                if(turn==1 && r==7){
                    var bits=new StringBuilder();
                    for(int y=7;y<=11;y++)for(int x=3;x<=7;x++){
                        var b=plan.at(x,y,10);
                        bits.append(b.is(GOLD_BLOCK)||b.is(OCHRE_FROGLIGHT)?'x':'.');
                    }
                    assertTrue(unique.add(bits.toString()),"duplicate mark "+job);
                }
                for(int k=-r;k<=r;k++)clear(plan,0,0,k);
                for(int j=0;j<6;j++)clear(plan,turn*(2-r),j,(4-j)*turn);
            }
        }
    }
}
