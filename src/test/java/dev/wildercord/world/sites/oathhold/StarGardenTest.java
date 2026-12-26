package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class StarGardenTest {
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

    @Test void galleries(){
        var places=OathholdPopulation.sampleAllPlannedCitizens();
        assertTrue(places.containsAll(RoseWalk.ALL));
        ShipyardTest.together("rose",StarGarden.ROSE);
        ShipyardTest.together("memorial",StarGarden.MEMORIAL);
        var seen=new java.util.HashSet<String>();
        for(var post:RoseWalk.ALL){
            assertTrue(seen.add(post.lx()+" "+post.lz()));
            boolean east=post.lx()>0;
            clear(east?StarGarden.ROSE:StarGarden.MEMORIAL,
                post.lx()-(east?RoseWalk.X:RoseWalk.WEST),0,
                post.lz()-(east?RoseWalk.Z:RoseWalk.NORTH));
        }
        assertEquals(14,seen.size());
        clear(StarGarden.ROSE,-4,0,20);
        clear(StarGarden.ROSE,26,0,-19);
        clear(StarGarden.MEMORIAL,6,0,-2);
    }

    @Test void circles(){
        for(int i=0;i<Armillary.COUNT;i++){
            var pose=Armillary.pose(i,0).getMatrix();
            assertTrue(pose.equals(Armillary.pose(i,1440).getMatrix(),.001f));
            assertFalse(pose.equals(Armillary.pose(i,Armillary.STEP).getMatrix(),.001f));
            for(int t=0;t<720;t+=Armillary.STEP){
                var matrix=Armillary.pose(i,t).getMatrix();
                var next=Armillary.pose(i,t+24).getMatrix();
                var start=matrix.transformPosition(new org.joml.Vector3f(.5f));
                if(i>=40)assertTrue(start.distance(next.transformPosition(new org.joml.Vector3f(.5f)))>1.1f,"slow stone "+i+" tick "+t);
                for(int k=0;k<8;k++){
                    var a=matrix.transformPosition(new org.joml.Vector3f(k&1,k>>1&1,k>>2&1));
                    assertTrue(a.length()<5.35 && a.length()>2.61 && Math.abs(a.y)<3.42);
                }
            }
        }
    }

    @Test void dial(){
        var p=StarGarden.ROSE;
        var glass=new java.util.HashSet<net.minecraft.world.level.block.Block>();
        for(int i=0;i<8;i++){
            int u=RoseWalk.U[i],v=RoseWalk.V[i];
            assertTrue(glass.add(StarGarden.lens(i)));
            assertTrue(p.at(u,2,v).is(StarGarden.lens(i)));
            assertTrue(p.at(u,1,v).is(QUARTZ_PILLAR));
            assertTrue(p.at(u,0,v).is(GOLD_BLOCK));
            clear(p,u+1,0,v);
            for(int j=0;j<8;j++){
                int n=StarDial.next(i,j);
                assertEquals(j==i?i+1:j==i-1?i:j==0?1:0,n);
            }
        }
    }

    @Test void pool(){
        var p=StarGarden.ROSE;
        int water=0;
        for(int u=-20;u<=20;u++)for(int v=-20;v<=20;v++)for(int y=-1;y<=0;y++){
            var b=p.at(u,y,v);
            if(b==null || !b.is(WATER))continue;
            for(var d:net.minecraft.core.Direction.values()){
                if(d==net.minecraft.core.Direction.UP)continue;
                var q=p.at(u+d.getStepX(),y+d.getStepY(),v+d.getStepZ());
                assertTrue(q!=null && (q.is(WATER) || q.isSolid()),u+" "+y+" "+v+" "+q);
            }
            water++;
        }
        assertTrue(water>265);
    }
}
