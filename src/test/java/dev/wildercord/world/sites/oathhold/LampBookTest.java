package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class LampBookTest {
    @Test void pinsNeverGrantOrResetLight(){
        for(int sent=0;sent<=SENT;sent++){
            int b=sent|SEEN;
            assertEquals(-1,focus(b));
            for(int i=-1;i<COUNT;++i){
                int p=mark(b,i);
                assertEquals(i,focus(p));
                assertEquals(b,mark(p,-1));
                assertEquals(sent,p&SENT);
                assertEquals(p,turn(turn(p)));
                assertEquals(number(p),number(turn(p)));
                assertEquals(i,focus(turn(p)));
                assertEquals(-1,sendable(p,sent));
                assertEquals(p,seal(p,i,0));
                if(i<0)continue;
                int q=seal(p,i,SENT);
                assertEquals(-1,focus(q));
                assertEquals(sent|1<<i,q&SENT);
                if((sent&1<<i)==0)assertEquals(i,sendable(p,SENT));
            }
            assertEquals(b,mark(b,10));
            assertEquals(b,seal(b,40,SENT));
            assertEquals(b,seal(b,-1,SENT));
            int n=Integer.bitCount(sent);
            assertEquals(n>=10?3:n>=6?2:n>=3?1:0,wind(b));
        }
        assertEquals(9,step(0,-1));
        assertEquals(0,step(9,1));
        assertEquals(0,delay(51,52));
        assertEquals(1,delay(1+FLIGHT-1,1));
        assertEquals(0,delay(1+FLIGHT,1));
    }

    @Test void routesReadTheSameSaveAsTheWorker(){
        int[] ends={Daybreak.PAID,FirstLaugh.GIFT,PennyPost.PAID,Sounding.GIFT,SevenStreets.KEEPSAKE,
            RainLog.CAN,CrossingBook.PRIVATE,SeventhPane.TRAVELLER,RiverNames.RESCUE,2048};
        int[] other={Daybreak.OPEN,FirstLaugh.WAVE,PennyPost.LOUD,Sounding.DIVING,SevenStreets.PRIVATE,
            RainLog.HOME,CrossingBook.NAMED,SeventhPane.HEARTH,RiverNames.LIGHTS,4096};
        var names=new HashSet<String>();
        var positions=new HashSet<BlockPos>();
        var replies=new HashSet<String>();
        assertEquals(COUNT,ALL.size());
        for(var s:ALL){
            int i=s.ordinal();
            assertTrue(names.add(s.key));
            assertFalse(s.finished(0));
            assertTrue(s.finished(ends[i]));
            assertFalse(s.other(ends[i]));
            assertTrue(s.other(s==SILK?other[i]:ends[i]|other[i]));
            assertTrue(replies.add(s.reply(false)));
            assertTrue(replies.add(s.reply(true)));
            var first=s.note(0,2,0,0,0);
            assertTrue(positions.add(first.at(BlockPos.ZERO)));
            assertFalse(first.line().isBlank());
            assertTrue(first.line().length()<190);
            assertEquals(new BlockPos(931,-10,-27).offset(first.at(BlockPos.ZERO)),first.at(new BlockPos(931,-10,-27)));
        }
        assertEquals(20,replies.size());
        assertTrue(GLASS.finished(SeventhPane.HEARTH));
        assertTrue(LINE.finished(CrossingBook.NAMED));
        assertTrue(OARS.finished(RiverNames.LIGHTS));
        assertTrue(SILK.finished(4096));
    }

    @Test void lampsFollowCluesEvenIfThePlayerChangesSides(){
        for(var g:Season.PORTS){
            var th=g.at(BlockPos.ZERO,0,0,Season.LINE);
            assertEquals(th,OARS.note(0,0,g.x,1,g.z).at(BlockPos.ZERO));
            assertNotEquals(th,OARS.note(8<<4*g.ordinal(),0,g.x,1,g.z).at(BlockPos.ZERO));
        }
        assertEquals(Season.LEAF.at(BlockPos.ZERO,5,1,18),OARS.note(0x6687,0,-84,0,-664).at(BlockPos.ZERO));
        for(int s:new int[]{1,-1}){
            assertEquals(20*s,SILK.note(0,0,147*s,0,550).x());
            for(int i=0;i<5;i++){
                int bits=s>0?SilkRoad.BLUE|i<<3:SilkRoad.RED|i;
                assertEquals(SilkRoad.mark(BlockPos.ZERO,s,i).above(),SILK.note(bits,0,-317*s,0,440).at(BlockPos.ZERO));
            }
        }
        assertEquals(-673,SILK.note(45,0,0,0,0).z());
        int bits=45|SilkRoad.VOICE;
        int gold=SilkRoad.play(SilkRoad.play(bits,-1),0);
        assertEquals(3,SILK.note(gold,0,0,0,0).x());
        assertEquals(8,DAWN.note(Daybreak.CALL|Daybreak.WAKE|Daybreak.PATCH|Daybreak.MEND|Daybreak.PROOF,0,0,0,0).y());
        for(int i=0;i<4;i++){
            assertEquals(SeventhPane.hammer(BlockPos.ZERO,SeventhPane.due(i)),GLASS.note(i<<16,0,0,0,0).at(BlockPos.ZERO));
        }
    }
}
