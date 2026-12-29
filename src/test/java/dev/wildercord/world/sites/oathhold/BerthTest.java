package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.phys.Vec3;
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

    private static boolean open(int x,int y,int z){
        var b=NetHouses.PLAN.at(x,y,z);
        return b==null || b.isAir();
    }

    @Test void employeesHouseholdsAndVisitorsCanStandUpAtEveryBench(){
        var p=NetHouses.PLAN;
        var furniture=new java.util.HashSet<BlockPos>();
        int benches=0,tables=0;
        for(var h:Berth.LOTS){
            int places=0;
            for(int y=1;y<=1+h.high();y+=8)for(int x=h.x()-7;x<=h.x()+7;x++)for(int v=-7;v<=11;v++){
                int z=h.Z(v);
                var chair=p.at(x,y,z);
                if(chair==null || !chair.is(OAK_STAIRS))continue;
                var face=StreetSeat.Place.facing(chair);
                assertNotNull(face);
                int dx=face.getStepX(),dz=face.getStepZ();
                var left=p.at(x+dz,y,z-dx);
                var right=p.at(x-dz,y,z+dx);
                assertTrue(left!=null && StreetSeat.Place.row(chair,left) ||
                        right!=null && StreetSeat.Place.row(chair,right));
                var back=p.at(x-dx,y+1,z-dz);
                assertFalse(back!=null && face==StreetSeat.Place.facing(back));
                assertTrue(p.at(x,y-1,z).isSolidRender());
                assertTrue(p.at(x+dx,y-1,z+dz).isSolidRender());
                for(int j=0;j<2;j++){
                    assertTrue(open(x,y+1+j,z));
                    assertTrue(open(x+dx,y+j,z+dz));
                }
                furniture.add(new BlockPos(x,y,z));
                // The employee seats and balcony face the room.
                if(v!=11 && !(y==1 && Math.abs(x-h.x())==7)){
                    assertTrue(p.at(x+2*dx,y,z+2*dz).isSolidRender());
                    furniture.add(new BlockPos(x+2*dx,y,z+2*dz));
                    tables++;
                }
                places++;
            }
            assertEquals(6+2*h.rise(),places);
            benches+=places;
            var smock=p.at(h.X(-h.side()*7),5,h.Z(-5));
            assertTrue(smock.getBlock() instanceof WallBannerBlock);
            assertEquals(h.side()*h.turn(),smock.getValue(WallBannerBlock.FACING).getStepX());
            int display=h.X(h.side()*6);
            assertTrue(p.at(display,2,h.Z(8)).is(RoyalMasonry.PEARL));
            assertTrue(!open(display,2,h.Z(7)) && p.at(display,2,h.Z(7)).getFluidState().isEmpty());
        }
        assertEquals(288,benches);
        assertEquals(164,tables);
        for(var resident:CivicRoads.all()){
            for(var route:java.util.List.of(resident.dinner,resident.sleep,resident.leisure,resident.wash,resident.visit)){
                for(int i=0;i<=route.last();i++){
                    int s=route.step(i);
                    if(CivicRoads.x(s)<483 || Math.abs(CivicRoads.z(s))<222 || Math.abs(CivicRoads.z(s))>288)continue;
                    var at=CivicRoads.local(s);
                    assertFalse(furniture.contains(at) || furniture.contains(at.below()) || furniture.contains(at.above()),
                        ()->"blocked route at "+at);
                }
            }
        }
    }

    @Test void everySignFitsTheOriginalClothAndClearsTheRigging(){
        assertEquals(9,Berth.LOTS.stream().map(Berth::job).distinct().count());
        var p=NetHouses.PLAN;
        for(var h:Berth.LOTS){
            int x=h.X(-3),z=h.Z(12);
            assertTrue(p.at(x,5,z).is(WOOL.white()));
            assertTrue(p.at(x,2,z).is(LANTERN) && p.at(x,1,z).is(BARREL));
            for(int dx=-1;dx<=1;dx++)assertTrue(open(x+dx,3,z) && open(x+dx,4,z));
            var eye=new Vec3(x+.5,2.62,h.Z(16)+.5);
            for(int i=-3;i<=3;i++)for(int j=-2;j<=2;j++){
                var mark=new Vec3(x+.5+h.turn()*(.2+.24*i),3.9+.25*j,z+.5+h.turn()*.15);
                // Clip the entire ray against the actual block shapes in
                // this narrow strip, including posts, flowers and lamps.
                for(int u=x-1;u<=x+1;u++)for(int v=12;v<=16;v++)for(int y=2;y<=4;y++){
                    var state=p.at(u,y,h.Z(v));
                    if(state==null || state.isAir())continue;
                    var hit=state.getShape(EmptyBlockGetter.INSTANCE,new BlockPos(u,y,h.Z(v)))
                        .clip(eye,mark,new BlockPos(u,y,h.Z(v)));
                    assertNull(hit,()->"obscured "+h+" from "+eye+" at "+hit);
                }
            }
        }
    }
}
