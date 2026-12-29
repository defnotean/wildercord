package dev.wildercord.client.lore;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The Talk tab's client-only paper. The saved journal still owns the
 * teacher entries. The following turns only last for this connection. */
final class JournalTranscript {
    record Row(int source,FormattedCharSequence text){}
    final List<Component> words;
    final List<Row> rows;
    final int step,visible;
    final float scale;

    static List<Component> combine(List<Component> teachers,List<Component> recent){
        if(recent.isEmpty())return List.copyOf(teachers);
        var page=new ArrayList<>(teachers);
        if(!page.isEmpty())page.add(Component.empty());
        page.add(Component.translatable("talk.wildercord.history").withStyle(ChatFormatting.GOLD));
        page.addAll(recent);
        return List.copyOf(page);
    }

    JournalTranscript(List<Component> content,int width,int height,float size,
            BiFunction<Component,Integer,List<FormattedCharSequence>> split){
        words=List.copyOf(content);
        scale=size;
        step=(int)Math.ceil(11*scale);
        visible=Math.max(1,height/step);
        int wrap=Math.max(1,(int)(width/scale));
        var paper=new ArrayList<Row>();
        for(int i=0;i<words.size();i++){
            var parts=split.apply(words.get(i),wrap);
            if(parts.isEmpty())paper.add(new Row(i,FormattedCharSequence.EMPTY));
            else for(var part:parts)paper.add(new Row(i,part));
        }
        rows=List.copyOf(paper);
    }
    int maximum(){return Math.max(0,rows.size()-visible);}
    static int move(int first,int by){
        return Math.clamp((long)first+by,0,Integer.MAX_VALUE);
    }

    /** Narrate source text in reading order. A wrapped sentence is
     * spoken once, including for right-to-left languages. */
    Component narration(int first){
        int top=Math.clamp(first,0,maximum());
        var page=Component.translatable("screen.wildercord.lore_journal.tab.talk");
        int last=-1;
        for(int row=top;row<Math.min(rows.size(),top+visible);row++){
            int source=rows.get(row).source();
            if(source!=last && !words.get(source).getString().isBlank())page.append(". ").append(words.get(source));
            last=source;
        }
        return page;
    }
}
