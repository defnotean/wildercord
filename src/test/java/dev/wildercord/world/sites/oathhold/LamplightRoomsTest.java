package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class LamplightRoomsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void pairedBedsAndNoPostsUnderThePillows(){
        var planned=OathholdPopulation.sampleAllPlannedCitizens();
        int[] beds={0,0};
        var plan=new CivicPlan(p->{
            for(var h:LamplightRooms.HOMES)LamplightRooms.gallery(p,h);
            for(var w:ShipwrightRow.ROW)ShipwrightRow.raise(p,w);
            ShipwrightRow.signal(p);
            ShipwrightRow.landing(p,1);
            ShipwrightRow.landing(p,-1);
        },true);
        for(var a:planned){
            var b=plan.at(a.lx(),a.ly(),a.lz());
            assertTrue(b==null || b.isAir(),()->"post "+a+" replaced by "+b);
        }
        for(var h:LamplightRooms.HOMES){
            int left=abs(h.front().getStepZ())==1?35:12;
            int deep=47-left;
            beds[0]+=pillows(plan,h.x()-left,h.z()-deep,h.x()+left,h.z()+deep,h.floor()+1);
        }
        for(var w:ShipwrightRow.ROW){
            int z=w.deck();
            int end=z+w.sign()*27;
            for(int n=0;n<w.levels();n++){
                int y=2+n*5;
                beds[1]+=pillows(plan,w.x()-12,min(z,end),w.x()+12,max(z,end),y);
                if(n+1==w.levels())continue;
                for(int k=0;k<5;k++){
                    int t=z+w.sign()*((n==0?7:16)+k);
                    int x=w.x();
                    assertTrue(plan.at(x,y+k,t).getBlock() instanceof StairBlock);
                    for(int j=1;j<=3;j++)assertTrue(plan.at(x,y+k+j,t).isAir());
                }
            }
        }
        assertArrayEquals(new int[]{712,400},beds);
        for(int z=-160;z<=160;z++){
            for(int u=-2;u<=2;u++){
                int x=(int)floor(HarborFerry.channel(z))+u;
                for(int y=-3;y<=4;y++)assertNull(plan.at(x,y,z),"channel "+x+","+z);
            }
        }
        for(int x=765;x<=790;x++)for(int y=2;y<=4;y++)for(int z=-2;z<=2;z++)
            assertNull(plan.at(x,y,z),"deck");
    }
    static int pillows(CivicPlan p,int x0,int z0,int x1,int z1,int y){
        int total=0;
        for(int z=z0;z<=z1;z++)for(int x=x0;x<=x1;x++){
            var b=p.at(x,y,z);
            if(b==null || !(b.getBlock() instanceof BedBlock))continue;
            var roof=p.at(x,y+1,z);
            assertTrue(roof==null || roof.isAir());
            assertNotNull(p.at(x,y-1,z));
            if(b.getValue(BedBlock.PART)==BedPart.HEAD){
                var d=b.getValue(BedBlock.FACING);
                assertEquals(b.setValue(BedBlock.PART,BedPart.FOOT),p.at(x-d.getStepX(),y,z-d.getStepZ()));
                total++;
            }
        }
        return total;
    }
}