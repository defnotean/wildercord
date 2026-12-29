package dev.wildercord.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/** Keep the reader's place in the message before wrapping or bidi
 * reordering. The reveal clock still counts visible glyphs only. */
final class ReadingPassage {
    final List<FormattedCharSequence> lines;
    final int[] starts,marks;
    private final String source;

    ReadingPassage(Font font,List<Component> turns,int width){
        var text=new StringBuilder();
        var logical=new ArrayList<FormattedText>();
        for(var turn:turns){
            if(!text.isEmpty())text.append('\n');
            text.append(turn.getString());
            logical.addAll(font.splitIgnoringLanguage(turn,width));
        }
        source=text.toString();
        marks=positions(source,logical);
        lines=Language.getInstance().getVisualOrder(logical);
        starts=SpeakingPace.starts(lines);
    }

    static int[] positions(String source,List<FormattedText> logical){
        int[] offsets=new int[logical.size()+1];
        int next=0;
        for(int i=0;i<logical.size();i++){
            var words=logical.get(i).getString();
            // Splitting can discard a separator. A hard wrap inside a
            // long word consumes no space. Do not guess one per row.
            int pos=source.indexOf(words,next);
            offsets[i]=pos<0?next:pos;
            next=Math.min(source.length(),offsets[i]+words.length());
            if(next<source.length() && source.charAt(next)=='\n')next++;
        }
        offsets[logical.size()]=source.length();
        return offsets;
    }

    /** Speech opens at the beginning. The log opens on a full final
     * page. Either way, page up is the inverse of page down, even at
     * a partial page or when only a single row fits. */
    record Window(int first,int end){}
    static Window window(int[] marks,int rows,int anchor,boolean history){
        int count=marks.length-1;
        if(count==0)return new Window(0,0);
        int row=ReadingClock.row(marks,anchor);
        if(history){
            int end=count-(count-1-row)/rows*rows;
            return new Window(Math.max(0,end-rows),end);
        }
        int first=row/rows*rows;
        return new Window(first,Math.min(first+rows,count));
    }

    Component narration(int first,int end){
        return Component.literal(source.substring(marks[first],marks[end]).strip());
    }
}
