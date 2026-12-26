package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PennyRowTest {
    @Test void splitTheWindowsByTrade(){
        int audience=0,vendors=0;
        var jobs=new HashSet<FairPitch.Use>();
        for(var p:FairPitch.ALL){
            var ticket=PennyRow.at(p.lx(),p.ly(),p.lz());
            var window=FairPitch.counter(p.lx(),p.ly(),p.lz(),p.archetype());
            if(ticket!=null){
                assertNull(window);
                assertEquals(p.lx()>0,ticket.boat());
                var center=new BlockPos(p.lx(),1,p.lz()).offset(ticket.u(),0,0);
                assertEquals(new BlockPos(ticket.boat()?80:-80,1,202),center);
                audience++;
            }
            if(window!=null){
                assertTrue(p.archetype().merchant);
                jobs.add(window);vendors++;
            }
        }
        assertEquals(8,audience);
        assertEquals(8,jobs.size());
        assertEquals(32,vendors);
    }
    @Test void respondToTheRescueAndKeepAnAisle(){
        var cues=new HashSet<Long>();
        for(int t=0;t<520;t++){
            var occupied=new HashSet<BlockPos>();
            for(int u:new int[]{-9,-3,4,9}){
                var seat=PennyRow.at(80-u,1,202);
                var pos=seat.spot(new BlockPos(80-u,1,202),t);
                assertTrue(occupied.add(pos));
                assertTrue(Math.abs(pos.getX()-80)>=2 && pos.getX()<=87);
                if(t==264){
                    long cue=seat.beat(7800,t,24);
                    assertTrue(cues.add(cue>>>2));
                    assertEquals(Math.abs(u)==9?2:3,cue&3);
                    assertEquals(1,seat.beat(7800,t,-1)&3);
                }
            }
        }
    }
}
