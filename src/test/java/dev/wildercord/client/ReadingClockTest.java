package dev.wildercord.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ReadingClockTest {
    @Test void aHiddenPromptNeverRacesThroughUnreadWords(){
        var clock=new ReadingClock();
        var starts=new int[]{0,55,84,99};
        int dwell=ReadingClock.dwell(55,16);
        for(int i=0;i<dwell-1;i++)for(int frame=0;frame<8;frame++)
            assertEquals(0,clock.show(starts,1,i,16));
        for(int i=dwell;i<650;i++)assertEquals(-1,clock.show(starts,0,i,16));
        assertEquals(0,clock.show(starts,1,1256,16));
        assertEquals(1,clock.show(starts,1,1257,16));
        assertEquals(1,clock.show(starts,1,1257,16));
        assertEquals(1,clock.show(starts,1,4537,16));
    }
    @Test void neitherResizeNorASecondCaptionCanSkipTheVisiblePassage(){
        var clock=new ReadingClock();
        int[] wide={0,30,60,90,117},tight={0,17,33,50,66,85,102,117};
        clock.begin(60);
        assertEquals(2,clock.show(wide,2,0,30));
        assertEquals(3,clock.show(tight,2,1,30));
        assertEquals(3,clock.show(tight,1,2,30));
        int t=ReadingClock.dwell(16,30);
        for(int i=1;i<t;i++)assertEquals(3,clock.show(tight,1,i+2,30));
        assertEquals(4,clock.show(tight,1,t+2,30));
        assertEquals(2,clock.show(wide,2,t+3,30));
        clock.begin(0);
        assertEquals(0,clock.show(wide,2,t+4,30));
    }
    @Test void selectedSpeedAndWordCountDriveTheSameClockForAllPageSizes(){
        assertTrue(ReadingClock.dwell(60,16)>ReadingClock.dwell(60,30));
        assertTrue(ReadingClock.dwell(60,16)>ReadingClock.dwell(60,0));
        assertTrue(ReadingClock.dwell(130,52)>ReadingClock.dwell(45,52));
        for(int count=1;count<=98;count++)for(int rows=1;rows<=5;rows++){
            var clock=new ReadingClock();
            var offsets=new int[count+1];
            for(int i=1;i<=count;i++)offsets[i]=offsets[i-1]+17+i%8;
            int now=0;
            for(int i=0;i<count;i+=rows){
                int duration=ReadingClock.dwell(offsets[Math.min(count,i+rows)]-offsets[i],30);
                for(int n=0;n<duration;n++)assertEquals(i,clock.show(offsets,rows,now++,30));
            }
            assertEquals(0,clock.show(offsets,rows,now,30));
        }
    }
}
