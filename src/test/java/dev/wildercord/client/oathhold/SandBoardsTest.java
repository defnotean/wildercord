package dev.wildercord.client.oathhold;

import dev.wildercord.client.oathhold.SandPaint.Mark;
import dev.wildercord.world.sites.oathhold.SandCard;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SandBoardsTest {
    @Test void theBoardBehindALiveBoutShouldNeverReadIdle(){
        for(int mask=0;mask<8;mask++){
            var now=new Mark[3];
            for(int k=0;k<3;k++){
                var q=SandCard.draw(k,5,451,0,0,0,0);
                if((mask&1<<k)!=0)now[k]=Mark.of(q,470);
            }
            for(int gate=0;gate<4;gate++)for(int h:new int[]{3,18}){
                var pick=SandWatch.board(gate,now,12,h,27);
                assertEquals(mask==0,pick==null);
                if(pick!=null)assertSame(pick,now[pick.bout().lane()]);
            }
            for(int k=0;k<3;k++)if(now[k]!=null){
                int row=SandCard.row(k);
                for(int gate=0;gate<4;gate++){
                    int sx=gate==1?-1:gate==3?1:0;
                    int sz=gate==0?-1:gate==2?1:0;
                    assertSame(now[k],SandWatch.board(gate,now,-sx*7,4,row-sz*7));
                }
            }
        }
    }
    @Test void pearlTurnsAsThePointIsAwarded(){
        for(int call=0;call<192;call++){
            var q=SandCard.draw(call,5,451,0,0,0,0);
            long moment=q.start()+1+SandPaint.timeToYield(q);
            int best=q.pass().winner();
            var before=Mark.of(q,moment);
            var after=Mark.of(q,moment+2);
            assertEquals(1,before.score(best));
            assertEquals(2,after.score(best));
            assertEquals(1,after.score(1-best));
            assertNull(Mark.of(q,q.start()+q.pass().duration()+6));
        }
    }
}
