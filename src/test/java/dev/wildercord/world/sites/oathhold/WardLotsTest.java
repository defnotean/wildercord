package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WardLotsTest {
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


    @Test void allWholeHousesAndAllPostsFitTheirLots(){
        var byPlace=new java.util.HashMap<Long,java.util.List<OathholdPopulation.PlannedSpawn>>();
        int kerbs=0,road=0,actors=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Roundsman.at(p.lx(),p.ly(),p.lz(),p.archetype())!=null){kerbs++;continue;}
            var actor=PennyPlayer.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(actor!=null){
                var street=actor.street();
                int u=p.lx()*street.road().x(1,0)+p.lz()*street.road().z(1,0);
                int v=p.lx()*street.road().x(0,1)+p.lz()*street.road().z(0,1);
                assertEquals(street.floor(),p.ly());
                assertTrue(Math.abs(u-street.block())<=18);
                assertTrue(Math.abs(v-street.depth())<=3);
                assertTrue(street.ring() || street.quay() || Math.abs(p.lx())<94 &&
                    (Math.abs(p.lz())>=528 && Math.abs(p.lz())<=533 || Math.abs(p.lz())>=715 && Math.abs(p.lz())<=720));
                actors++;
                continue;
            }
            var visitor=BellFoundry.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(visitor!=null && visitor.job().road()){
                // These public roads run on grade along a lot edge.
                // Never treat a new household post as a road worker.
                assertEquals(1,p.ly());
                assertTrue(Math.abs(p.lx())==286 || Math.abs(p.lx())==288);
                assertTrue(Math.abs(p.lz())<=67);
                road++;
                continue;
            }
            int cx=48*Math.floorDiv(p.lx(),48)+24;
            int cz=48*Math.floorDiv(p.lz(),48)+24;
            byPlace.computeIfAbsent((long)cx*4096+cz,k->new java.util.ArrayList<>()).add(p);
        }
        int count=0,residents=0,houses=0,beds=0;
        int[] layouts=new int[4];
        var original=new java.util.HashSet<Integer>();
        for(int cx=-888;cx<=888;cx+=48)for(int cz=-888;cz<=888;cz+=48){
            if(OathholdOrigin.overlapsMajorFeature(cx-20,cz-20,cx+20,cz+20))continue;
            var block=WardPlan.at(cx-20,cz-20);
            var yard=WardStreets.yard(block);
            var bounds=yard.bounds();
            assertTrue(bounds[0]>=-21 && bounds[1]>=-21 && bounds[2]<=21 && bounds[3]<=21,
                block+" "+java.util.Arrays.toString(bounds));
            var street=WardStreets.addresses(block);
            var here=byPlace.get((long)cx*4096+cz);
            assertNotNull(here);
            assertEquals(GuildSquare.at(cx,cz)!=null?10:block.householder()?5:4,here.size(),block.toString());
            var occupied=new java.util.HashSet<Integer>();
            int a=block.left(),b=block.back(),r=block.mainWidth();
            if(block.layout()==WardPlan.Layout.HOUSE){
                original.add(2*block.rotation()+(block.copper()?1:0));
                assertTrue(a>=cx-20 && b>=cz-20 && a+r<=cx+21 && b+r<=cz+21);
                for(int x=a;x<a+r;x++)for(int z=b;z<b+r;z++)occupied.add(x*4096+z);
            }
            for(var site:street){
                var home=site.house();
                int u=site.x(),v=site.z();
                for(int x=u-8;x<=u+8;x++)for(int z=v-home.d()-1;z<=v+home.d()+1;z++){
                    assertTrue(occupied.add(x*4096+z),()->"overlap "+block);
                    assertTrue(Math.abs(x-cx)<=20 && Math.abs(z-cz)<=20);
                }
                houses++;
                beds+=home.floors()-1;
            }
            for(var p:here){
                int x=p.lx()-cx,z=p.lz()-cz;
                assertEquals(2,p.ly(),p.toString());
                assertFalse(occupied.contains(p.lx()*4096+p.lz()),block+" "+p);
                clear(yard,x,0,z);
                for(var address:street){
                    var home=address.house();
                    int u=p.lx()-address.x(),v=p.lz()-address.z();
                    clear(home.plan(),u,0,v);
                    clear(new Shop(home.r(),home.d(),address.trade(),home.front()).plan(),u,0,v);
                }
                residents++;
            }
            layouts[block.layout().ordinal()]++;
            count++;
        }
        System.out.println("STREET SURVEY "+count+" blocks, "+residents+" residents, "+houses+" new shops, "
            +beds+" upstairs bedrooms, and "+layouts[1]+" full old houses");
        assertArrayEquals(new int[]{173,289,291,169},layouts);
        assertEquals(8,original.size());
        assertEquals(922,count);
        assertEquals(4247+4*157,residents);
        assertEquals(176,actors);
        assertEquals(1622,kerbs);
        assertEquals(16,road);
        assertEquals(2418,houses);
        assertEquals(4842,beds);
    }

    @Test void ringIsClearOnAllSidesAndOutsideCornersHaveStreets(){
        for(int x=-912;x<=864;x+=48)for(int z=-912;z<=864;z+=48){
            int u=Math.abs(x+24),v=Math.abs(z+24);
            int r=Math.max(u,v);
            if(r==600||r==648)assertTrue(OathholdOrigin.overlapsMajorFeature(x+4,z+4,x+44,z+44));
        }
        for(int a:new int[]{-1,1})for(int b:new int[]{-1,1}){
            assertFalse(OathholdOrigin.overlapsMajorFeature(a*600-20,b*744-20,a*600+20,b*744+20));
        }
    }

    private static void mark(it.unimi.dsi.fastutil.ints.IntSet busy,CivicPlan p,int x,int z,int height){
        var b=p.bounds();
        for(int u=b[0];u<=b[2];u++)for(int v=b[1];v<=b[3];v++)for(int h=1;h<=height;h++){
            var state=p.at(u,h,v);
            if(state!=null && !state.isAir())busy.add(CivicRoads.pack(x+u,h+1,z+v));
        }
    }

    @Test void serviceWindowsAndWellsMissExistingDoorsSleepersAndErrands(){
        var busy=new it.unimi.dsi.fastutil.ints.IntOpenHashSet();
        var tools=java.util.EnumSet.noneOf(Trade.class);
        var fountains=new java.util.HashMap<String,CivicPlan>();
        int fronts=0,wells=0,courts=0;
        for(int cx=-888;cx<=888;cx+=48)for(int cz=-888;cz<=888;cz+=48){
            if(OathholdOrigin.overlapsMajorFeature(cx-20,cz-20,cx+20,cz+20))continue;
            var b=WardPlan.at(cx-20,cz-20);
            if(b.layout()!=WardPlan.Layout.STREET)continue;
            var street=WardStreets.addresses(b);
            int seats=0;
            for(int i=0;i<street.length;i++){
                var home=street[i];
                var w=ServiceWindow.at(b,home,i);
                var p=w.plan();
                int x=w.u(4*w.hand())-home.x(),f=w.face();
                assertTrue(p.at(x,1,0).is(ServiceWindow.tool(home.trade()).getBlock()));
                assertTrue(home.house().plan().at(x,1,(home.house().d()+1)*f).is(SPRUCE_SLAB));
                assertTrue(p.at(x,1,f).isAir(),"clear the working sill");
                clear(p,x,0,f);
                clear(p,x,0,2*f);
                for(int u=-6;u<=6;u++)for(int v=0;v<=2;v++){
                    for(int y=1;y<=5;y++){
                        var set=p.at(u,y,v*f);
                        if(Math.abs(u)<2)assertNull(set,"door");
                        if(set==null || set.isAir() || y>3)continue;
                        var was=home.house().plan().at(u,y,(home.house().d()+v)*f);
                        assertTrue(was!=null && !was.isAir(),"new footprint at "+home+" "+u+","+y+","+v);
                    }
                }
                if(w.home()==0){
                    var seat=p.at(-x,1,f);
                    assertEquals(f<0?Direction.NORTH:Direction.SOUTH,StreetSeat.Place.facing(seat));
                    assertTrue(StreetSeat.Place.row(seat,p.at(-x+f,1,f)));
                    clear(p,-x,0,2*f);
                    clear(p,-x+f,0,2*f);
                    seats++;
                }
                mark(busy,p,w.x(),w.z(),5);
                tools.add(home.trade());
                fronts++;
            }
            assertEquals(1,seats);
            courts++;
            int trim=b.roll()/3%3;
            if(trim==0)continue;
            var theme=WardStreets.theme(b);
            var fixture=fountains.computeIfAbsent(theme.name()+trim,k->{
                var drawing=new CivicPlan(p->SmallGardens.fountain(p,theme,trim==2));
                ShipyardTest.together(k,drawing);
                return drawing;
            });
            var p=WardStreets.yard(b);
            int side=trim==2?-1:1;
            assertEquals(3,p.at(side,3,0).getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL));
            assertTrue(p.at(side,3,0).is(WATER_CAULDRON));
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
                if(Math.max(Math.abs(x),Math.abs(z))<2){
                    if(trim==2 || x!=0 || z!=0)assertTrue(p.at(x,1,z).is(WATER));
                }else if(trim==1 || z!=0)clear(p,x,1,z);
            }
            mark(busy,fixture,cx,cz,12);
            wells++;
        }
        assertEquals(291,courts);
        assertEquals(1164,fronts);
        assertEquals(199,wells);
        assertEquals(8,fountains.size());
        assertEquals(java.util.EnumSet.allOf(Trade.class),tools);
        assertFalse(CivicRoads.all().isEmpty());
        for(var h:CivicRoads.all()){
            var head=CivicRoads.local(h.pillow);
            var foot=head.relative(h.head.getOpposite());
            assertFalse(busy.contains(h.pillow));
            assertFalse(busy.contains(CivicRoads.pack(foot.getX(),foot.getY(),foot.getZ())));
            for(var path:java.util.List.of(h.sleep,h.wash,h.dinner,h.leisure,h.visit))
                for(int j=0;j<=path.last();j++){
                    int p=path.step(j);
                    if(CivicRoads.y(p)>13)continue;
                    if(busy.contains(p)||busy.contains(p+1)||busy.contains(p+2))
                        fail("route to "+path.place+" at "+CivicRoads.local(p));
                }
        }
    }
}
