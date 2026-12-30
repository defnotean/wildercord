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
            String words=turn.getString();
            text.append(words);
            var lines=font.splitIgnoringLanguage(turn,width);
            if(lines.size()==2 && font.width(lines.getLast())*5<width*2){
                int at=sentenceBreak(words);
                if(at>0){
                    // Keep styling, bilingual runs and the original bookmark.
                    // A plain prefix estimates a width, it never replaces the text.
                    String prefix=words.substring(0,at);
                    var split=font.splitIgnoringLanguage(turn,font.width(prefix)+1);
                    if(split.size()==2 && split.getFirst().getString().stripTrailing().equals(prefix)
                            && font.width(split.getLast())>font.width(lines.getLast())
                            && font.width(split.getLast())<=width && font.width(split.getFirst())<=width)
                        lines=split;
                }
            }
            logical.addAll(lines);
        }
        source=text.toString();
        marks=positions(source,logical);
        lines=Language.getInstance().getVisualOrder(logical);
        starts=SpeakingPace.starts(lines);
    }

    /** Try a natural breath near the middle. Respect intentional line breaks. */
    static int sentenceBreak(String words){
        if(words.indexOf('\n')>=0 || words.indexOf('\r')>=0)return -1;
        int best=-1,n=words.length();
        for(int i=Math.max(1,n/3);i<=n*2/3;i++){
            if(".!?。！？".indexOf(words.charAt(i-1))<0 || !Character.isWhitespace(words.charAt(i)))continue;
            if(best<0 || Math.abs(i-n/2)<Math.abs(best-n/2))best=i;
        }
        return best;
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
