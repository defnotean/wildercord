package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LastVerse.*;
import static org.junit.jupiter.api.Assertions.*;

class ShowStreetTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void fourHighEverywhereIncludingAtTheSailBrackets(){
        var plan=SilkFair.plan();
        var seen=new HashSet<BlockPos>();
        for(var q:ShowStreet.ALL){
            assertEquals(new BlockPos(q.x(0,0),q.floor(),q.z(0,0)),stage(q.play(),new BlockPos(q.x(0,0),0,q.z(0,0))));
            if(!q.ring())continue;
            for(int u=-21;u<=21;u++)for(int v=-3;v<=3;v++)for(int y=1;y<=4;y++){
                int x=q.x(u,v),z=q.z(u,v);
                assertNull(plan.at(x,y,z),x+" "+y+" "+z);
                assertTrue(seen.add(new BlockPos(x,y,z)));
            }
            for(int hand:new int[]{-1,1})for(int sign:new int[]{-1,1})
                assertNotNull(plan.at(q.x(13*hand,4*sign),1,q.z(13*hand,4*sign)));
        }
    }
    @Test void allEightRoutesAcceptTheSameAlternativesAsTheReader(){
        var lines=new HashSet<String>();
        int ink=0,paid=0;
        for(var f:PennyPlayer.ALL)if(f.street().index()<8){
            assertTrue(lines.add(PennyVoice.call(f)));
            assertTrue(lines.add(PennyVoice.aside(f)));
        }
        for(int j=0;j<8;j++){
            for(int way=0;way<3;way++)assertTrue(lines.add(PennyVoice.ending(j,way)));
            assertTrue(lines.add(clue(j)));
            if(j<7)assertSame(Keepsake.at(j),ship(j).proof);
            else assertNull(ship(j));
            ink=take(ink,j,0);
            assertFalse(told(ink,j));
            assertEquals(j,selected(ink));
            for(var gift:Keepsake.values()){
                if(gift.letter!=j)continue;
                for(boolean version:Set.of(false,true)){
                    long mail=Keepsake.answer(gift.bit,j,version);
                    int score=take(ink,j,mail);
                    assertTrue(told(score,j));
                    assertEquals(score,take(score,j,mail));
                    assertEquals(0,prize(score,score));
                }
            }
            int after=take(ink,j,Keepsake.answer(Keepsake.at(j).bit,j,true));
            paid+=prize(ink,after);
            ink=after;
        }
        assertEquals(8,count(ink));
        assertEquals(990,paid);
        assertEquals(65535,pick(ink,-1));
        assertEquals(-1,selected(pick(ink,-1)));
        for(int j=0;j<8;j++)assertEquals(j,selected(pick(ink,j)));
        for(int j:new int[]{-58,-1,8,970})assertEquals(ink,take(ink,j,-1));
        assertEquals(-1,selected(-1));
        assertEquals(0,pick(0,5));
    }
}
