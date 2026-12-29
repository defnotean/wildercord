package dev.wildercord.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** A person quoted during someone else's visit. The addressed resident
 * still owns the menu and its replies. Use the entity tooltip on the
 * explicit byline so a short name can be expanded without consulting
 * a loaded client entity or guessing identities from punctuation. */
public record NamedTurn(UUID actor,Component name,Component words) {
    public record Scene(Component name,Component place,Component words,List<NamedTurn> turns){}

    public static Component line(LivingEntity who,String name,String words){
        return line(who.getType(),who.getUUID(),name,name,words);
    }
    public static Component line(EntityType<?> type,UUID id,String full,String shortName,String words){
        var speaker=new HoverEvent.EntityTooltipInfo(type,id,Component.literal(full));
        return Component.literal(shortName+" · ").withStyle(s->s.withColor(0xFAD193)
            .withHoverEvent(new HoverEvent.ShowEntity(speaker)))
            .append(Component.literal(words).withColor(0xFFFAEF));
    }
    public static MutableComponent join(Component... turns){
        var text=Component.empty();
        for(int i=0;i<turns.length;i++){
            if(i!=0)text.append("\n");
            text.append(turns[i]);
        }
        return text;
    }

    private static @Nullable NamedTurn quoted(Component part){
        if(!(part.getStyle().getHoverEvent() instanceof HoverEvent.ShowEntity tag)
            || tag.entity().name.isEmpty() || part.getSiblings().size()!=1
            || !part.plainCopy().getString().endsWith(" · "))return null;
        return new NamedTurn(tag.entity().uuid,tag.entity().name.get(),part.getSiblings().getFirst());
    }

    public static Scene scene(UUID host,Component title,Component where,Component body){
        var direct=quoted(body);
        if(direct!=null){
            var address=direct.actor.equals(host)?where:title.copy().append("   ·   ").append(where);
            return new Scene(direct.name,address,direct.words,List.of(direct));
        }
        if(!body.getSiblings().isEmpty() && body.plainCopy().getString().isEmpty()){
            var parts=new ArrayList<NamedTurn>();
            boolean group=false;
            for(var part:body.getSiblings()){
                var speaker=quoted(part);
                if(speaker!=null){group=true;parts.add(speaker);}
                else if(!part.getString().isBlank())parts.add(new NamedTurn(host,title,part));
            }
            if(group)return new Scene(title,where,body,List.copyOf(parts));
        }
        return new Scene(title,where,body,List.of(new NamedTurn(host,title,body)));
    }
}
