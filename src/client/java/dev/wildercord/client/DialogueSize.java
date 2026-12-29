package dev.wildercord.client;

/** Sizes in GUI pixels. Keep room for the speaker above the panel,
 * including the six-reply student pages. Never shrink the font to
 * make a paragraph fit. The reader can turn the text independently. */
record DialogueSize(int width,int height,int columns,int rows,int lines,int header,int step,
                    int reply,int meter,int textWidth,int cell,boolean pages) {
    /** Ordinary city names may already carry their job after a dash. */
    static String speaker(String name,String place){
        String tail=" — "+place;
        return !place.isBlank() && name.length()>tail.length() && name.endsWith(tail)
            ?name.substring(0,name.length()-tail.length()):name;
    }

    static DialogueSize fit(int width,int height,int choices,int longest,int words,boolean bars,boolean large){
        if(choices<0 || choices>6)throw new IllegalArgumentException("Unexpected replies");
        int w=Math.max(144,Math.min(large?662:556,width-(width<400?8:16)));
        int head=large?19:16,step=large?13:10,reply=large?18:14,meter=bars?(large?15:12):0;
        int full=w-12;
        int minimum=(choices+1)/2;
        int cols=choices==0?1:Math.clamp((full+3)/Math.max(1,longest+(large?26:22)),Math.max(1,minimum),Math.min(4,choices));
        int rows=(choices+cols-1)/cols;
        int fixed=head+rows*reply+meter+5;
        int limit=(int)Math.floor(height*(large?.445:.30));
        int n=Math.max(1,Math.min(Math.max(2,words),(limit-fixed)/step));
        int h=fixed+step*n;
        return new DialogueSize(w,h,cols,rows,n,head,step,reply,meter,full-2,(full+3)/cols-3,n<words);
    }
    int x(int i){return 6+(i%columns)*(cell+3);}
    int y(int i){return height-4-(rows-i/columns)*reply;}
    int offset(int off,int count){return Math.clamp(off,0,Math.max(0,count-lines));}
}
