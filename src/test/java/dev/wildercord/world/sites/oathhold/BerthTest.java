package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BerthTest {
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

    @Test void shops(){
        ShipyardTest.together("hall",HerringHall.PLAN);
        assertEquals(31,Berth.LOTS.size());
        assertEquals(194,BerthFolk.ALL.size());
        var seen=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(var a:BerthFolk.ALL){
            int x=a.lx(),z=a.lz();
            var p=(x>=645 && x<=779 && z<0)?HerringHall.PLAN:NetHouses.PLAN;
            clear(p,x,a.ly()-1,z);
            assertTrue(seen.add(new net.minecraft.core.BlockPos(x,a.ly(),z)));
        }
        var h=HerringHall.PLAN;
        for(int u=-29;u<=29;u++)for(int v:new int[]{-42,0,42})clear(h,712+v,0,-254-u);
        for(int v=-65;v<=65;v++)clear(h,712+v,0,-254);
        for(var b:new int[][]{{715,0,-247},{725,11,-274},{699,11,-234}})clear(h,b[0],b[1],b[2]);
    }

    @Test void homes(){
        var plan=NetHouses.PLAN;
        for(var h:Berth.LOTS){
            clear(plan,h.x(),8,h.Z(10));
            for(int w=-9;w<=9;w++)clear(plan,h.x(),0,h.Z(w));
            for(int j=1;j<=h.rise();j++){
                for(int d:new int[]{-2,2}){
                    clear(plan,h.X(d),j*8,h.Z(-5));
                    clear(plan,h.X(d),j*8,h.Z(-6));
                }
                for(int y=1;y<=8;y++)for(int i=4;i<=6;i++)
                    clear(plan,h.X(i*h.highSide(j-1)),(j-1)*8+y,h.Z(y-5));
            }
        }
        for(var b:new int[][]{{839,-245},{540,235},{695,279},{864,-239}})clear(plan,b[0],0,b[1]);
    }
}
