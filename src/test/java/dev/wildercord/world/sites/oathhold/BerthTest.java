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
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{237,242,244})for(int x=2;x<=3;x++)furniture.add(new BlockPos(540+x*s,1,z));
            for(int z=-244;z<=-238;z++){
                if(z!=-241)furniture.add(new BlockPos(862+7*s,1,z));
                if(z<=-242)furniture.add(new BlockPos(862+9*s,1,z));
            }
        }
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

    private static void bench(int x,int z,int dx,int dz){
        var p=NetHouses.PLAN;
        var b=p.at(x,1,z);
        assertTrue(b.is(SPRUCE_STAIRS));
        var f=StreetSeat.Place.facing(b);
        assertNotNull(f);
        assertEquals(dx,f.getStepX());
        assertEquals(dz,f.getStepZ());
        var left=p.at(x-dz,1,z+dx);
        var right=p.at(x+dz,1,z-dx);
        assertTrue(left!=null && StreetSeat.Place.row(b,left) || right!=null && StreetSeat.Place.row(b,right));
        assertTrue(p.at(x,0,z).isSolidRender() && open(x,2,z) && open(x,3,z));
        clear(p,x+dx,0,z+dz);
        assertTrue(p.at(x+2*dx,1,z+2*dz).isSolidRender());
    }

    private static void rig(Vec3 eye,Vec3 mark){
        int x0=(int)Math.floor(Math.min(eye.x,mark.x)),x1=(int)Math.floor(Math.max(eye.x,mark.x));
        int z0=(int)Math.floor(Math.min(eye.z,mark.z)),z1=(int)Math.floor(Math.max(eye.z,mark.z));
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=2;y<=mark.y;y++){
            var b=NetHouses.PLAN.at(x,y,z);
            if(b==null || b.isAir())continue;
            var q=new BlockPos(x,y,z);
            assertNull(b.getShape(EmptyBlockGetter.INSTANCE,q).clip(eye,mark,q),
                ()->"rigging hidden at "+q+" from "+eye+" to "+mark);
        }
    }

    @Test void bothYardsCanBeUsedFromTheQuay(){
        var p=NetHouses.PLAN;
        var road=new Vec3(540.5,2.62,230.5);
        assertTrue(p.at(540,11,239).is(GOLD_BLOCK));
        rig(road,new Vec3(540.5,11.5,238.77));
        for(int s:new int[]{-1,1}){
            for(int i=2;i<=3;i++)bench(540+s*i,244,0,-1);
            assertTrue(p.at(540+s*2,1,242).is(CRAFTING_TABLE));
            assertTrue(p.at(540+s*3,1,237).is(LOOM) && open(540+s*3,2,237));
            rig(road,new Vec3(540.5+3*s,2.42,237.5));
            for(int z=-244;z<=-242;z++)bench(862+s*9,z,-s,0);
            assertTrue(p.at(862+s*7,1,-243).is(LOOM));
            assertTrue(p.at(862+s*7,1,-240).is(WATER_CAULDRON));
            for(int u:new int[]{-4,4})assertTrue(p.at(862+s*8,7,-241+u).is(STRIPPED_SPRUCE_WOOD));
            var lane=new Vec3(862.5+s*12,2.62,-240.5);
            for(int k=-3;k<=3;k++)for(double h:new double[]{4.38,5.74})
                rig(lane,new Vec3(862.5+8*s,h,-240.5+k));
            for(int z=-247;z<=-235;z++)clear(p,862+s*6,0,z);
        }
        var pos=new BlockPos(862,4,-237);
        var bell=p.at(862,4,-237);
        assertTrue(bell.is(BELL));
        var hand=new Vec3(862.5,2.62,-233.5);
        var hit=bell.getShape(EmptyBlockGetter.INSTANCE,pos).clip(hand,hand.add(0,4*Math.tan(Math.toRadians(32)),-4),pos);
        assertTrue(hit!=null && hit.getDirection()==net.minecraft.core.Direction.SOUTH && hit.getLocation().y<4.8123);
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

    @Test void packingAndTallyTablesDoNotCloseAPathOrCoverASlip(){
        var p=HerringHall.PLAN;
        var feet=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{1,12}){
            int count=0;
            for(int x=651;x<=773;x++)for(int z=-277;z<=-231;z++){
                var b=p.at(x,y,z);
                if(b==null || !b.is(SPRUCE_STAIRS))continue;
                if(y==1 && Math.abs(x-712)==58)continue; // flights
                var f=StreetSeat.Place.facing(b);
                assertNotNull(f);
                int u=f.getStepX(),v=f.getStepZ();
                var left=p.at(x-v,y,z+u);
                var right=p.at(x+v,y,z-u);
                assertTrue(left!=null && StreetSeat.Place.row(b,left) || right!=null && StreetSeat.Place.row(b,right));
                var upper=p.at(x-u,y+1,z-v);
                assertTrue(upper==null || StreetSeat.Place.facing(upper)!=f);
                assertTrue(p.at(x,y-1,z).isSolidRender() && p.at(x+u,y-1,z+v).isSolidRender());
                if(y==12 || v!=0)assertTrue(p.at(x+2*u,y,z+2*v).isSolidRender());
                assertTrue(feet.add(new BlockPos(x+u,y,z+v)));
                for(int k=0;k<=1;k++){
                    var over=p.at(x,y+1+k,z);
                    var ahead=p.at(x+u,y+k,z+v);
                    assertTrue(over==null || over.isAir());
                    assertTrue(ahead==null || ahead.isAir());
                }
                count++;
            }
            assertEquals(y==1?52:54,count);
        }
        assertFalse(feet.contains(new BlockPos(725,12,-274)));
        assertFalse(feet.contains(new BlockPos(699,12,-234)));
        for(int x:new int[]{657,683,698,726,741,767})for(int s:new int[]{-1,1}){
            for(int h=1;h<=2;h++){
                var door=p.at(x,h,-254+s*16);
                assertTrue(door==null || door.isAir());
            }
        }
        for(var h:CivicRoads.all())for(var path:java.util.List.of(h.sleep,h.dinner,h.visit,h.wash,h.leisure)){
            for(int i=0;i<=path.last();i++){
                int a=path.step(i),x=CivicRoads.x(a),z=CivicRoads.z(a),y=CivicRoads.y(a);
                if(x<647 || x>777 || Math.abs(z+254)<15 || Math.abs(z+254)>23)continue;
                var floor=p.at(x,y-1,z);
                assertTrue(floor!=null && !floor.isAir());
                for(int n=0;n<=1;n++){
                    var body=p.at(x,y+n,z);
                    assertTrue(body==null || body.isAir(),()->"blocked Herring Hall route "+CivicRoads.local(a));
                }
            }
        }
    }

    @Test void oppositeLotsHaveTheirOwnStockAndTheWardenCanSeeTheRack(){
        var p=HerringHall.PLAN;
        for(int sign:new int[]{-1,1}){
            int counter=-254+sign*11,back=-254+sign*22;
            assertTrue(p.at(657+2,2,counter).is(sign<0?SPONGE:DRIED_KELP_BLOCK));
            assertTrue(p.at(683+2,2,counter).is(sign<0?RAW_COPPER_BLOCK:RAW_GOLD_BLOCK));
            assertTrue(p.at(698+2,2,counter).is(sign<0?PACKED_ICE:SEA_LANTERN));
            assertTrue(p.at(726+2,2,counter).is(sign<0?CARVED_PUMPKIN:MELON));
            assertTrue(p.at(741+2,2,counter).is(sign<0?RAW_IRON_BLOCK:HAY_BLOCK));
            assertTrue(p.at(683,1,back).is(sign<0?SMITHING_TABLE:LOOM));
            assertTrue(p.at(698,1,back).is(sign<0?WATER_CAULDRON:CARTOGRAPHY_TABLE));
            assertTrue(p.at(726,1,back).is(sign<0?SMOKER:COMPOSTER));
            assertTrue(p.at(741,1,back).is(sign<0?SMITHING_TABLE:LOOM));
        }
        assertTrue(p.at(725,13,-275).is(BOOKSHELF));
        var eye=new Vec3(725.5,13.62,-270.5);
        for(int i=-6;i<=6;i++)for(double h:new double[]{.18,.63,1.12}){
            var mark=new Vec3(725.5+.336*i,14+h,-274.5);
            for(int x=723;x<=727;x++)for(int z=-275;z<=-271;z++)for(int y=13;y<=15;y++){
                var b=p.at(x,y,z);
                if(b==null || b.isAir())continue;
                var q=new BlockPos(x,y,z);
                assertNull(b.getShape(EmptyBlockGetter.INSTANCE,q).clip(eye,mark,q),()->"rack hidden at "+q);
            }
        }
    }
}
