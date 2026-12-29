package dev.wildercord.client;

/** Elapsed time on a fully visible page, independent of the server's
 * turn lifetime. No catch-up after a warning or a hidden HUD. */
final class ReadingClock {
    private int anchor,visible,tick,first=-1,end=-1;

    void begin(int glyph){
        anchor=Math.max(0,glyph);
        visible=0;
        first=end=-1;
    }
    static int dwell(int letters,int rate){
        // Instant reveal still needs reading time. Long replies and
        // the slow setting get longer than a single short choice.
        int speed=rate==0?20:Math.min(32,rate);
        return Math.max(64,53+(20*letters+speed-1)/speed);
    }
    int anchor(){return anchor;}
    static int row(int[] starts,int glyph){
        int lo=0,hi=starts.length-1;
        while(hi-lo>1){
            int mid=(lo+hi)>>>1;
            if(starts[mid]<=glyph)lo=mid;
            else hi=mid;
        }
        return lo;
    }
    /** A glyph anchor keeps the same passage in view when another HUD
     * occupies part of the width, or one of two rows has to yield. */
    int show(int[] starts,int rows,int now,int rate){
        return show(starts,starts,rows,now,rate);
    }
    int show(int[] starts,int[] marks,int rows,int now,int rate){
        int count=starts.length-1;
        if(rows<=0 || count==0)return -1;
        int at=row(marks,anchor),to=Math.min(count,at+rows);
        if(starts[at]!=first || starts[to]!=end)visible=0;
        else if(now!=tick && ++visible>=dwell(end-first,rate)){
            visible=0;
            at=to==count?0:to;
            to=Math.min(count,at+rows);
            anchor=marks[at];
        }
        tick=now;
        first=starts[at];
        end=starts[to];
        return at;
    }
}
