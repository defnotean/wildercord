package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WillowBankTest {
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

    @Test void slips(){
        var names=new java.util.HashSet<String>();
        int houses=0;
        for(var q:WillowBank.LOTS){
            var p=OsierQuay.plan(q);
            ShipyardTest.together(q.toString(),p);
            int x=q.x(0,0),z=q.z(0,0);
            for(int u=-23;u<=24;u++){
                for(int v:new int[]{-17,-16,-15,-14,9,10,11}){
                    int y=q.corner() && v>=9?Math.max(0,Math.min(3,Math.min(u-3,19-u))):0;
                    clear(p,q.x(u,v)-x,y,q.z(u,v)-z);
                }
                for(int v=27;v<=32;v++){
                    for(int y=-2;y<4;y++)assertNull(p.at(q.x(u,v)-x,y,q.z(u,v)-z));
                }
            }
            if(q.corner())continue;
            houses+=2;
            if(q.boat()){
                assertTrue(names.add(OarBook.name(q)));
                for(int u=-7;u<=-5;u++)for(int v=22;v<=24;v++){
                    int i=q.x(u,v)-x,j=q.z(u,v)-z;
                    assertTrue(p.at(i,-1,j).is(WATER));
                    for(int h=0;h<3;h++)assertNull(p.at(i,h,j));
                }
            }
            for(int s:new int[]{-1,1}){
                for(int dx:new int[]{-4,-2})for(int dz:new int[]{-3,-2}){
                    int u=11*s+dx,v=q.center(s)+dz;
                    clear(p,q.x(u,v)-x,q.loft(s)?6:0,q.z(u,v)-z);
                }
                if(q.loft(s))for(int i=1;i<=6;i++){
                    int u=11*s+4,v=q.center(s)+3-i;
                    clear(p,q.x(u,v)-x,i,q.z(u,v)-z);
                }
            }
        }
        assertEquals(16,names.size());
        assertEquals(64,houses);
    }

    @Test void seats(){
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(WillowBank.ALL));
        int count=0;
        var spots=new java.util.HashSet<String>();
        for(var q:WillowBank.LOTS){
            var p=OsierQuay.plan(q);
            int[] b=p.bounds();
            for(var job:WillowBank.ALL){
                int u=job.lx()-q.x(0,0),v=job.lz()-q.z(0,0);
                if(u<b[0] || v<b[1] || u>b[2] || v>b[3])continue;
                clear(p,u,job.ly()-1,v);
                assertTrue(spots.add(job.lx()+" "+job.ly()+" "+job.lz()));
                count++;
            }
        }
        assertEquals(144,count);
    }

    @Test void current(){
        for(var r:GateRoad.values()){
            var mill=MillTrade.at(r);
            assertNotEquals(mill.input(),mill.output());
            assertTrue(mill.count()>0 && mill.amount()>0);
            for(int i=0;i<MillWheel.COUNT;i++){
                var a=MillWheel.pose(r,i,0).getMatrix();
                assertTrue(a.equals(MillWheel.pose(r,i,MillWheel.PERIOD).getMatrix(),.001f));
                assertFalse(a.equals(MillWheel.pose(r,i,20).getMatrix(),.001f));
                // Check every blade corner at successive phases, including
                // beneath the water, against both bearings and the bridge.
                for(int t=0;t<MillWheel.PERIOD;t+=8){
                    var matrix=MillWheel.pose(r,i,t).getMatrix();
                    for(int k=0;k<8;k++){
                        var pos=matrix.transformPosition(new org.joml.Vector3f(k&1,k>>1&1,k>>2&1));
                        double across=pos.x*r.face.getStepZ()-pos.z*r.face.getStepX();
                        double along=pos.z*r.face.getStepZ()+pos.x*r.face.getStepX();
                        assertTrue(Math.abs(across)<2.45 && Math.hypot(along,pos.y)<6.6);
                    }
                }
            }
        }
    }
}
