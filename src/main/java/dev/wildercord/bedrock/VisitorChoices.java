package dev.wildercord.bedrock;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Bedrock simple-form buttons have no API for measuring the visitor's
 * font or visible width. Keep long replies in the scrollable content
 * with their exact button number. Chat and the server use the originals. */
record VisitorChoices(String title,String body,List<String> buttons) {
    private static final int BUDGET=26;

    static VisitorChoices arrange(String title,String content,List<String> choices){
        String header=brief(title);
        var paper=new StringBuilder();
        if(!header.equals(title))paper.append(title).append('\n');
        paper.append(content);
        var buttons=new ArrayList<String>();
        boolean numbered=false;
        for(int i=0;i<choices.size();i++){
            String reply=choices.get(i),label=brief(reply);
            buttons.add(label);
            if(reply.equals(label))continue;
            paper.append(numbered?"\n":"\n\n").append(i+1).append(". ").append(reply);
            numbered=true;
        }
        if(numbered)for(int i=0;i<buttons.size();i++)buttons.set(i,(i+1)+". "+buttons.get(i));
        return new VisitorChoices(header,paper.toString(),List.copyOf(buttons));
    }

    /** A conservative preview only. Do not split an accented letter, a
     * surrogate pair or a joined emoji at the abbreviation boundary. */
    private static String brief(String original){
        String line=original.replaceAll("\\R+"," ").replace('\t',' ').strip();
        var breaks=BreakIterator.getCharacterInstance(Locale.ROOT);
        breaks.setText(line);
        int at=breaks.first(),end=at,space=0,used=0;
        for(int next=breaks.next();next!=BreakIterator.DONE;at=next,next=breaks.next()){
            int cp=line.codePointAt(at);
            used+=cp>=0x1100?2:1;
            if(used>BUDGET){
                int cut=space>end/2?space:end;
                return line.substring(0,cut).stripTrailing()+"…";
            }
            if(Character.isWhitespace(cp))space=at;
            end=next;
        }
        return line;
    }
}
