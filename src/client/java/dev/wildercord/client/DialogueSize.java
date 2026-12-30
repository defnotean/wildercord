package dev.wildercord.client;

import java.util.ArrayList;
import java.util.List;

/** GUI pixels. Never shrink the text or reorder the server's replies.
 * Each of at most six choices may begin a new row. This leaves just
 * 32 possible arrangements, computed on a page change or resize. */
record DialogueSize(int width,int height,int rows,int lines,int header,int step,
                    int reply,int meter,int textWidth,int inset,boolean pages,List<Cell> cells) {
    record Cell(int x,int row,int span){}
    private static final int GAP=3,MIN=66;

    /** Ordinary city names may already carry their job after a dash. */
    static String speaker(String name,String place){
        String tail=" — "+place;
        return !place.isBlank() && name.length()>tail.length() && name.endsWith(tail)
            ?name.substring(0,name.length()-tail.length()):name;
    }
    private static int width(int window,boolean large){
        return Math.max(96,Math.min(large?662:556,window-(window<400?8:16)));
    }
    static int textWidth(int window,boolean large){return width(window,large)-14;}

    static DialogueSize fit(int window,int height,int[] labels,int words,boolean bars,boolean large){
        int n=labels.length;
        if(n>6)throw new IllegalArgumentException("Unexpected replies");
        int w=width(window,large),full=w-12,inset=large?23:20;
        int head=large?19:15,step=large?13:10,reply=large?18:14,meter=bars?(large?15:12):0;
        int limit=(int)Math.floor(height*(large?.445:.30));
        int across=Math.min(4,(full+GAP)/(MIN+GAP));
        int budget=limit-head-meter-5-step;
        // At 320×240, four enlarged replies fit on independent rows
        // with three pixels of padding on each side of the glyphs.
        int compact=large?17:reply;
        int room=Math.max((n+across-1)/across,budget/compact);
        int rows=0;
        var cells=List.<Cell>of();
        long best=Long.MAX_VALUE;
        int[] widths=new int[n];
        // A bit after reply i starts the next row. Prefer a complete
        // label, then the smallest loss of text, then fewer even rows.
        for(int mask=(1<<Math.max(0,n-1))-1;mask>=0 && n>0;mask--){
            int count=1+Integer.bitCount(mask);
            if(count>room)continue;
            long cost=count*256L;
            int start=0;
            for(int i=0;i<n;i++){
                if(i+1<n && (mask&(1<<i))==0)continue;
                int size=i+1-start;
                if(size>across){cost=Long.MAX_VALUE;break;}
                share(labels,widths,start,i+1,full-GAP*(size-1),inset,MIN);
                cost+=size*size;
                for(int j=start;j<=i;j++){
                    int cut=labels[j]-(widths[j]-inset);
                    if(cut>0)cost+=1_000_000_000L+64L*cut;
                }
                start=i+1;
            }
            if(cost>=best)continue;
            best=cost;
            rows=count;
            var shape=new ArrayList<Cell>(n);
            for(int j=0,x=6,row=0;j<n;j++){
                shape.add(new Cell(x,row,widths[j]));
                if((mask&(1<<j))!=0){x=6;row++;}
                else x+=widths[j]+GAP;
            }
            cells=List.copyOf(shape);
        }
        if(rows*reply>budget)reply=compact;
        // Keep a two-line spoken turn together even above three rows
        // of replies. Borrow padding only, keeping the font, every choice,
        // and the same 30% ceiling. Leave enlarged controls alone.
        if(!large && !bars && rows==3 && words>=2 && head+rows*reply+5+2*step>limit && limit>=72){
            reply=12;
            step=9;
            head=Math.min(head,limit-rows*reply-5-2*step);
        }
        int fixed=head+rows*reply+meter+5;
        // A short turn should not cover the actor's hands with an empty
        // second line. Keep room for a translated preview if it needs it.
        int minimum=1;
        if(!bars)for(int i=0;i<n;i++)if(labels[i]>cells.get(i).span-inset)minimum=2;
        int lines=Math.max(1,Math.min(Math.max(minimum,words),(limit-fixed)/step));
        return new DialogueSize(w,fixed+step*lines,rows,lines,head,step,reply,meter,full-2,inset,lines<words,cells);
    }

    /** Give short answers only the width they need before sharing the
     * rest. Similar-sized buttons stay aligned if they all fit. */
    private static void share(int[] labels,int[] widths,int from,int to,int available,int inset,int minimum){
        int remaining=available,longest=0;
        for(int i=from;i<to;i++)longest=Math.max(longest,labels[i]);
        int base=longest<=available/(to-from)-inset?available/(to-from):minimum;
        for(int i=from;i<to;i++){widths[i]=base;remaining-=base;}
        while(remaining>0){
            int need=0;
            for(int i=from;i<to;i++)if(labels[i]>widths[i]-inset)need++;
            if(need==0){
                for(int i=from;i<to;i++){
                    int extra=remaining/(to-i);
                    widths[i]+=extra;
                    remaining-=extra;
                }
                break;
            }
            int slice=Math.max(1,remaining/need);
            for(int i=from;i<to && remaining>0;i++){
                int extra=Math.min(remaining,Math.min(slice,labels[i]-(widths[i]-inset)));
                if(extra>0){widths[i]+=extra;remaining-=extra;}
            }
        }
    }
    record Meter(int x,int label,int valueX,int barStart,int barEnd,boolean below){}
    /** Preserve every digit and let shorter translations lend their
     * unused width to longer ones. If necessary put the bars under
     * the text in the existing meter strip, without growing the panel. */
    static List<Meter> meters(int width,int[] labels,int[] values){
        if(labels.length!=4 || values.length!=4)throw new IllegalArgumentException("Four meters required");
        int free=width-3*4,wanted=0;
        for(int i=0;i<4;i++){free-=values[i];wanted+=labels[i];}
        boolean below=free<wanted+4*18;
        int[] spans=labels.clone();
        if(free<wanted+4*4)share(labels,spans,0,4,Math.max(0,free-4*4),0,0);
        for(int span:spans)free-=span;
        var slots=new ArrayList<Meter>(4);
        for(int i=0,x=0;i<4;i++){
            int gap=free/(4-i);
            int end=x+spans[i]+gap,edge=end+values[i];
            slots.add(new Meter(x,spans[i],end,below?x:x+spans[i]+3,below?edge:end-3,below));
            free-=gap;
            x=edge+4;
        }
        return List.copyOf(slots);
    }
    int x(int i){return cells.get(i).x;}
    int y(int i){return height-3-(rows-cells.get(i).row)*reply;}
    int cell(int i){return cells.get(i).span;}
    int label(int i){return cell(i)-inset;}
    int previewRows(){return lines+meter/step;}
    /** A stowed prompt must not cover the crosshair, a warning or
     * the action bar. Yield its wording first, then the whole prompt. */
    static int walkingRows(ReadingArea area,float scale,boolean sameVoice,int lines){
        int room=(int)Math.floor((area.bottom()-area.below())/scale);
        if(room<17)return -1;
        return sameVoice?0:Math.min(Math.min(2,lines),(room-17)/10);
    }
}
