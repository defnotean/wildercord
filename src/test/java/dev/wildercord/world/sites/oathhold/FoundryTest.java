package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FoundryTest {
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

    private static int contained(CivicPlan p, Block liquid, int height){
        var b=p.bounds();
        int n=0;
        for(int x=b[0];x<=b[2];x++)for(int z=b[1];z<=b[3];z++)for(int y=0;y<=height;y++){
            var state=p.at(x,y,z);
            if(state==null||!state.is(liquid))continue;
            n++;
            for(var side:Direction.values()){
                if(side==Direction.UP && liquid==WATER)continue;
                var adjacent=p.at(x+side.getStepX(),y+side.getStepY(),z+side.getStepZ());
                assertTrue(adjacent!=null && (adjacent.is(liquid)||adjacent.isCollisionShapeFullBlock(
                    EmptyBlockGetter.INSTANCE,BlockPos.ZERO)),"leak at "+x+","+y+","+z+" "+side);
            }
        }
        return n;
    }

    @Test void sluiceAndShieldedFlumes(){
        assertEquals(484,contained(WestWater.PLAN,WATER,19));
        assertEquals(90,contained(HammerFoundry.PLAN,LAVA,15));
        for(int y=1;y<=19;y++)assertTrue(WestWater.PLAN.at(-173,y,39).is(WATER));
        for(int y=2;y<=17;y++){
            assertTrue(WestWater.PLAN.at(-173,y,40).is(GLASS));
            for(int z=41;z<=46;z++)assertTrue(WestWater.PLAN.at(-173,y,z).isAir());
        }
        assertTrue(WestWater.PLAN.at(-180,9,30).is(POLISHED_BLACKSTONE_BRICKS));
        for(int x=-210;x<=-190;x++)for(int z=-4;z<=4;z++){
            clear(WestWater.PLAN,x,0,z);
            clear(WestWater.PLAN,x,3,z);
        }
    }

    @Test void frontAndGallery(){
        var p=HammerFoundry.PLAN;
        for(int s:new int[]{-1,1}){
            for(int u=-1;u<=1;u++)for(int j=0;j<=10;j++){
                int x=17*s+u,z=s<0?8-j:5+j;
                assertTrue(p.at(x,Math.min(10,j+1),z).is(j==10?POLISHED_TUFF:POLISHED_TUFF_STAIRS));
                clear(p,x,Math.min(10,j+1),z);
            }
            int x=10*s;
            assertTrue(p.at(x-3,1,-5).is(BLAST_FURNACE));
            assertTrue(p.at(x+3,1,-5).is(ANVIL));
            assertTrue(p.at(x,s<0?53:46,-11).is(CAMPFIRE));
        }
        clear(p,20,0,-13);
        clear(p,0,10,-16);
        for(int x=-21;x<=21;x++)clear(p,x,0,0);
        for(int z=11;z<=50;z++)clear(p,0,0,z);
        assertTrue(p.at(0,9,9).is(SHROOMLIGHT));
        assertTrue(p.at(17,11,26).is(OCHRE_FROGLIGHT));
        assertTrue(OathholdOrigin.overlapsInnerLandmark(-189,99,-163,125));
    }

    @Test void crew(){
        int seen=0,smiths=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x< -190||x> -130||z<34||z>126)continue;
            clear(HammerFoundry.PLAN,x+164,0,z-73);
            clear(WestWater.PLAN,x,0,z);
            clear(WingYard.PLAN,x,0,z);
            if(WingMaker.at(x,who.ly(),z,who.archetype())==null)seen++;
            else smiths++;
        }
        assertEquals(6,seen);
        assertEquals(29,smiths);
    }
}
