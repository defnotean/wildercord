package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.SilkRoad.*;
import static java.lang.Math.*;

class MasqueTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void twoCompanyWalksAndTheThreeStops(){
        BlockPos h=new BlockPos(34,120,-4794);
        for(int order:new int[]{1,-1}){
            int bits=0;
            for(int s:new int[]{order,-order}){
                assertEquals(bits,invite(bits,0));
                assertEquals(bits,cross(bits,s,0));
                bits=invite(bits,s);
                for(int i=0;i<5;i++){
                    var p=mark(h,s,i).subtract(h);
                    assertTrue(KingsExchange.PLAN.at(p.getX(),0,p.getZ()).is(SEA_LANTERN));
                    assertEquals(bits,cross(bits,s,i+1));
                    assertEquals(bits,play(bits,-1));
                    bits=cross(bits,s,i);
                    assertEquals(i+1,steps(bits,s));
                    assertEquals(bits,cross(bits,s,i));
                }
            }
            assertTrue(joined(bits));
            assertFalse(stage(bits));
            assertEquals(bits,play(bits,1));
            int start=invite(bits,0);
            assertEquals(start,play(start,0));
            assertTrue(stage(start));
            int picked=play(start,order);
            assertEquals(picked,play(play(start,-order),order));
            int gold=play(picked,0);
            assertTrue(knot(gold));
            assertEquals(picked,play(gold,order));
            int end=play(gold,-order);
            assertEquals(end,play(end,order));
            assertEquals(order,dragon(end));
            assertEquals(order,awake(end));
            assertEquals(0,awake(toggle(end)));
            assertEquals(end,toggle(toggle(end)));
        }
        assertFalse(ready(2960,561));
        assertTrue(ready(2961,561));
        assertTrue(ready(0,-REST));
        assertTrue(MasqueStreet.face().at(0,4,0).is(SEA_LANTERN));
    }
    @Test void roomForTheDanceAndEachPersonalStory(){
        var calls=new java.util.HashSet<String>();
        var plan=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        for(var f:Mummer.ALL){
            var p=f.home();
            assertTrue(plan.contains(p));
            assertSame(f,Mummer.part(f.id()));
            assertSame(f,Mummer.seat(p.lx(),1,p.lz(),p.archetype()));
            assertSame(f,Mummer.read(f.code(),p.archetype()));
            var line=MasqueLetters.row(f);
            for(var word:java.util.List.of(line.name(),line.ask(),line.hello(),line.reply(),line.later()))assertTrue(calls.add(word),word);
            var old=f.step(0);
            for(int j=1;j<=Mummer.CYCLE;j++){
                var current=f.step(j);
                assertTrue(hypot(current.x()-old.x(),current.z()-old.z())<.181,f.title());
                assertTrue(abs(current.x())<1.36 && abs(current.z())<3.29 && f.lift(j)>2.51);
                old=current;
                int x=p.lx()+(int)round(current.x()),z=p.lz()+(int)round(current.z());
                var drawing=f.choir()?MasqueStreet.face():KingsExchange.PLAN;
                for(int y=1;y<=3;y++){
                    var b=drawing.at(x,y,z-(f.choir()?MasqueStreet.ORGAN:0));
                    if(b!=null && !b.isAir())fail(f.title()+" at "+x+" "+y+" "+z+" "+b);
                }
            }
            assertEquals(f.step(0),old);
        }
        assertEquals(180,calls.size());
    }
}
