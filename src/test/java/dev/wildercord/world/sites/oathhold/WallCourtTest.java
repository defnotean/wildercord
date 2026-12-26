package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WallCourtTest {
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

    @Test void track(){
        var names=new java.util.HashSet<String>();
        var seen=new java.util.HashSet<CivicPlan>();
        int stables=0,beds=0,stair=0;
        for(var q:WallCourt.COURTS){
            var p=Garrison.plan(q);
            int x=q.x(0,0),z=q.z(0,0);
            if(seen.add(p))ShipyardTest.together(q.toString(),p);
            if(q.corner()){
                clear(p,q.x(0,33)-x,0,q.z(0,33)-z);
                continue;
            }
            if(q.side()==GateRoad.EAST)assertTrue(Math.abs(q.along())>288);
            for(int u=-24;u<24;u++)for(int j=22;j<=26;j++)clear(p,q.x(u,j)-x,0,q.z(u,j)-z);
            switch(q.use()){
                case STAIRS -> {
                    stair++;
                    for(int i=1;i<=20;i++)for(int v=8;v<=13;v++)
                        clear(p,q.x(i-14,v)-x,i,q.z(i-14,v)-z);
                    clear(p,q.x(12,11)-x,10,q.z(12,11)-z);
                    for(int v=3;v<=12;v++)clear(p,q.x(13,v)-x,20,q.z(13,v)-z);
                }
                case STABLE -> {
                    stables++;
                    for(int s:new int[]{-1,1}){
                        assertTrue(names.add(Garrison.mare(q,s)));
                        for(int i=9;i<=11;i++)for(int v=10;v<=12;v++)clear(p,q.x(s*i,v)-x,0,q.z(s*i,v)-z);
                        for(int k:new int[]{9,10})
                            assertTrue(p.at(q.x(s*k,15)-x,1,q.z(s*k,15)-z).is(SPRUCE_FENCE_GATE));
                    }
                }
                case INFIRMARY -> {
                    for(int i:new int[]{-7,-4,4,7}){
                        beds++;
                        for(int j=8;j<=10;j++)clear(p,q.x(i,j)-x,0,q.z(i,j)-z);
                    }
                }
                default -> {}
            }
        }
        assertEquals(25,stables);
        assertEquals(30,stair);
        assertEquals(44,beds);
    }

    @Test void staff(){
        assertEquals(138,WallCourt.COURTS.size());
        assertEquals(396,WallCourt.ALL.size());
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(WallCourt.ALL));
        var roll=new java.util.HashSet<String>();
        for(var a:WallCourt.ALL){
            String place=a.lx()+","+a.ly()+","+a.lz();
            assertTrue(roll.add(place),place);
        }
    }
}
