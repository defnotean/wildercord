package dev.wildercord.bedrock;

import dev.wildercord.folk.SpokenPage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;

/** Text already sent to a single chat or form visitor. No saved state,
 * speaker objects, commands, callbacks or live choices in the recap. */
final class VisitorTranscript {
    static final int LIMIT=24;
    private static final int ROWS=3,WIDTH=660;
    private final UUID owner;
    private final ArrayDeque<Line> heard=new ArrayDeque<>();
    private Object open;
    private List<List<Line>> displayed=List.of();

    record Line(UUID actor,long privateStart,String name,String words){}

    VisitorTranscript(UUID owner){this.owner=owner;}

    // A busy street may add lines between clicks. Keep a single
    // frozen copy for the open form and retire its callback on close.
    Object hold(List<List<Line>> pages){
        displayed=pages;
        return open=new Object();
    }

    List<List<Line>> take(UUID viewer,Object claim){
        if(open==null || claim!=open || !owner.equals(viewer))return List.of();
        var pages=displayed;
        close();
        return pages;
    }

    void close(){
        open=null;
        displayed=List.of();
    }

    private static String plain(String text,int limit){
        String flat=ChatFormatting.stripFormatting(text).replace('\r',' ').replace('\n',' ').strip();
        if(flat.length()<=limit)return flat;
        int at=limit-1;
        if(Character.isHighSurrogate(flat.charAt(at-1)))at--;
        return flat.substring(0,at)+"…";
    }

    void sent(UUID actor,long privateStart,String name,String words){
        String text=plain(words,1024);
        if(text.isEmpty())return;
        if(heard.size()>=LIMIT)heard.removeFirst();
        heard.addLast(new Line(actor,privateStart,plain(name,84),text));
    }

    void page(UUID actor,long now,String name,String words,String answer){
        // A caption can precede directions on the same turn. Keep one
        // complete entry, with the visitor's accepted reply before it.
        var previous=heard.peekLast();
        if(previous!=null && actor.equals(previous.actor) && previous.privateStart==now+3
                && SpokenPage.includes(words,previous.words))heard.removeLast();
        sent(owner,-1,"You",answer);
        sent(actor,-1,name,words);
    }

    /** Latest page first. Each page reads from oldest to newest. A
     * long letter gets its own page and never splits the next line. */
    List<List<Line>> pages(UUID viewer){
        if(!owner.equals(viewer) || heard.isEmpty())return List.of();
        var turns=List.copyOf(heard);
        var pages=new ArrayList<List<Line>>();
        int end=turns.size();
        while(end>0){
            int at=end,used=0;
            while(at>0 && end-at<ROWS){
                var turn=turns.get(at-1);
                int count=turn.name.length()+turn.words.length()+6;
                if(at<end && used+count>WIDTH)break;
                used+=count;
                at--;
            }
            pages.add(turns.subList(at,end));
            end=at;
        }
        return List.copyOf(pages);
    }
}
