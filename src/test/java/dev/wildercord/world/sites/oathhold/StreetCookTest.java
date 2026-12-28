package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import java.util.HashSet;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class StreetCookTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void everyPitchHasAnIndividualAndEveryGuildCanFeedFourSchools(){
        var roster=OathholdPopulation.sampleAllPlannedCitizens().stream().collect(
            Collectors.groupingBy(p->p.lx()+" "+p.ly()+" "+p.lz(),Collectors.counting()));
        var names=new HashSet<String>();
        var found=new HashSet<SchoolDish>();
        assertEquals(628,StreetCook.people().size());
        for(var g:GuildSquare.ALL){
            var recipes=new HashSet<SchoolDish>();
            for(int i=0;i<4;i++){
                var f=StreetCook.at(g,i);
                var p=f.post();
                assertTrue(names.add(f.name()),"two cooks called "+f.name());
                assertEquals(1,roster.get(p.lx()+" "+p.ly()+" "+p.lz()).longValue());
                assertSame(f,StreetCook.get(f.id()));
                assertSame(f,StreetCook.serving(g,f.dish()));
                assertSame(f,StreetCook.read(f.id(),p.archetype()));
                assertNull(StreetCook.read(f.id(),null));
                assertSame(f,StreetCook.at(p.lx(),p.ly(),p.lz(),p.archetype()));
                assertNull(StreetCook.at(p.lx(),1,p.lz(),p.archetype()));
                assertNull(StreetCook.at(p.lx(),2,p.lz()+1,p.archetype()));
                assertTrue(recipes.add(f.dish()));
                assertEquals(g.quarter(),f.dish().ordinal()/4);
                assertTrue(f.id()<=SecondHelping.KITCHEN);
                found.add(f.dish());
            }
        }
        assertEquals(16,found.size());
    }

    @Test void theCooksStayBehindTheirOwnFrontAndOffTheThroughRoad(){
        for(var f:StreetCook.people()){
            var g=f.square();
            var room=CraftMarket.plan(g);
            int cx=f.counterX()-g.x(),cz=f.counterZ()-g.z();
            assertTrue(abs(cz)<=20);
            assertTrue(room.at(cx,1,cz).is(Blocks.STRIPPED_MANGROVE_WOOD));
            for(int i:new int[]{-2,-1,1,2}){
                var top=room.at(cx+i,1,cz);
                assertTrue(top.getBlock() instanceof net.minecraft.world.level.block.SlabBlock);
                assertEquals(net.minecraft.world.level.block.state.properties.SlabType.BOTTOM,
                    top.getValue(net.minecraft.world.level.block.SlabBlock.TYPE));
            }
            for(int i=-4;i<=4;i++){
                for(int j=1;j<=2;j++){
                    var a=room.at(cx+i,j,21*f.side());
                    assertTrue(a==null || a.isAir());
                }
            }
            // From either edge of the street, round the jamb and
            // walk the full width of the galley at the original level.
            for(int sign:new int[]{-1,1})for(int i=0;i<=5;i++){
                int x=cx+i*sign;
                for(int z=abs(cz)-1;z<=(i==5?20:abs(cz)-1);z++){
                    var ground=room.at(x,0,z*f.side());
                    assertNotNull(ground);
                    assertTrue(ground.isFaceSturdy(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,
                        net.minecraft.core.BlockPos.ZERO,net.minecraft.core.Direction.UP));
                    for(int j=1;j<=2;j++){
                        var a=room.at(x,j,z*f.side());
                        if(a!=null && !a.isAir())fail("blocked entrance "+f+" at "+x+", "+z+" by "+a);
                    }
                }
            }
            int work=0,offer=0,finish=0,idle=0;
            long start=3_000_000_007L;
            for(long t=start;t<start+f.period();t++){
                var a=f.step(t);
                var b=f.step(t+1);
                if(a.work()<0 || a.work()>1 || abs(a.dz())>.149 || !Double.isFinite(a.yaw()) ||
                    hypot(a.dx()-b.dx(),a.dz()-b.dz())>.147 || abs(a.yaw()-b.yaw())>8)
                    fail("unwalkable "+f+" at "+t+" "+a+" / "+b);
                if(f.prepare(t)>.84)work++;
                if(f.finish(t)>.84)finish++;
                if(f.calls(t))offer++;
                if(a.work()<.01)idle++;
                for(double side:new double[]{-.35,.35}){
                    int x=cx+(int)round(a.dx()+side);
                    int z=cz-f.side();
                    if(room.at(x,0,z)==null || room.at(x,0,z).isAir())fail("missing floor "+f);
                    for(int y=1;y<=2;y++){
                        var block=room.at(x,y,z);
                        if(block!=null && !block.isAir())fail("cook meets "+block+" at "+x+" "+z+" "+f);
                    }
                }
            }
            assertTrue(work>=65 && offer>=47 && finish>=38 && idle>=61);
        }
    }
}
