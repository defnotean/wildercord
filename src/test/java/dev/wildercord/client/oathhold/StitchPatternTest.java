package dev.wildercord.client.oathhold;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.FourPillows;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.*;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.client.oathhold.CampCanvas.*;
import static org.junit.jupiter.api.Assertions.*;

class StitchPatternTest {
    @Test void eachAnswerIsAnOriginalPicture(){
        var all=new HashSet<String>();
        for(var a:FourPillows.ALL)for(boolean back:new boolean[]{false,true}){
            var art=StitchPattern.of(a.gift(),back);
            assertEquals(a.patch(back),art.title());
            var form=new BitSet();
            for(var row:art.rows()){
                assertTrue(row.from()>=0 && row.to()<=9 && row.to()>row.from());
                assertTrue(row.z()>=0 && row.z()<9);
                for(int x=row.from();x<row.to();x++){
                    assertFalse(form.get(row.z()*9+x));
                    form.set(row.z()*9+x);
                }
            }
            assertTrue(all.add(form.toString()),a.gift().name());
            assertTrue(form.cardinality()>=10 && form.cardinality()<70,art.title());
        }
        assertEquals(90,all.size());
    }
    @Test void clothAvoidsTheFireAndPlacesTheLastPictureBesideItsOwner(){
        for(int side=0;side<4;side++){
            var markers=new HashSet<BlockPos>();
            for(var s:WALK){
                var p=s.at(BlockPos.ZERO,side);
                assertNotEquals(BlockPos.ZERO,p);
                assertTrue(markers.add(p));
                assertEquals(Math.max(Math.abs(p.getX()),Math.abs(p.getZ())),s.ring());
            }
            assertEquals(48,markers.size());
        }
        long sewn=0;
        var chosen=new HashSet<StitchPattern>();
        for(var a:FourPillows.ALL){
            var g=a.gift();
            sewn|=g.bit;
            var b=new Quilt(sewn,sewn,0,0,g.slot);
            long dry=0;
            for(var s:WALK)if(s.ring()<=extent(b.size()))dry|=s.bit();
            var cloth=cut(b,dry);
            var top=StitchPattern.of(g,false);
            chosen.add(top);
            assertEquals(new Square(0,1),cloth.getFirst().s());
            assertSame(top,cloth.getFirst().image());
            assertEquals(Long.bitCount(dry),cloth.size());
            assertTrue(cloth.stream().map(Tile::image).toList().containsAll(chosen),g.name());
            var rng=new Random(g.slot);
            for(int i=0;i<49;i++){
                var rock=dry&rng.nextLong();
                var pattern=cut(b,rock);
                assertEquals(Long.bitCount(rock),pattern.size());
                assertEquals(Math.min(b.size(),pattern.size()),pattern.stream().filter(t->chosen.contains(t.image())).count());
                if(rock!=0)assertSame(top,pattern.getFirst().image());
            }
        }
    }
}
