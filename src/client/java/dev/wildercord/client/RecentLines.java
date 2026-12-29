package dev.wildercord.client;

import dev.wildercord.folk.Speech;
import dev.wildercord.folk.SpokenPage;
import dev.wildercord.folk.Utterance;
import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** A local, bounded reading history. No audio handles or world references
 * survive a turn. Names alone cannot identify two people at a counter. */
final class RecentLines {
    private record Entry(@Nullable UUID actor,long time,int spokenTicks,String words,Component printed){
        boolean heard(){return spokenTicks>0;}
        boolean samePage(Entry page){
            // The menu can arrive before the performance begins. Match
            // only this actor's own wording within the cue's clock.
            return heard() && !page.heard() && page.time>=time-24 && page.time<time+spokenTicks
                && SpokenPage.includes(page.words,words);
        }
    }
    private final ArrayDeque<Entry> pages=new ArrayDeque<>();

    void text(@Nullable UUID who,long now,Component name,Component words){
        add(who,now,0,name,words);
    }
    void voice(Utterance cue,int viewer,Speech.Line line,String speaker){
        if(cue.range()==0 || !cue.key().equals(line.key()) ||
            cue.volume()==Utterance.PRIVATE && cue.listener()!=viewer)return;
        add(cue.actor(),cue.start(),line.ticks(),Component.literal(speaker),Component.literal(line.words()));
    }
    private void add(@Nullable UUID who,long now,int ticks,Component name,Component words){
        var printed=name.copy().withStyle(ChatFormatting.GOLD).append(Component.literal("   "))
            .append(words.copy().withStyle(ChatFormatting.WHITE));
        var next=new Entry(who,now,ticks,words.getString().strip(),printed);
        if(who!=null){
            var entries=pages.descendingIterator();
            while(entries.hasNext()){
                var old=entries.next();
                if(!who.equals(old.actor))continue;
                if(next.heard() && old.heard() && old.time==now || next.samePage(old))return;
                if(old.samePage(next)){entries.remove();break;}
            }
        }
        if(pages.size()>=24)pages.removeFirst();
        pages.addLast(next);
    }
    List<Component> read(){return pages.stream().map(Entry::printed).toList();}
    void clear(){pages.clear();}
}
