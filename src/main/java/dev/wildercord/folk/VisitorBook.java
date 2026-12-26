package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;

/** A player remembers the last page reached and the answer they gave.
 * Writing a new page never mutates another player's notes. The oldest
 * meetings are set aside first on very long-lived servers. */
public record VisitorBook(List<String> notes) {
    public static final int LIMIT=1024;
    public static final VisitorBook EMPTY=new VisitorBook(List.of());
    public static final Codec<VisitorBook> CODEC=Codec.STRING.listOf().xmap(VisitorBook::new,VisitorBook::notes);

    public VisitorBook {
        notes=List.copyOf(notes.subList(Math.max(0,notes.size()-LIMIT),notes.size()));
    }

    public int find(String key){
        String start=key+"=";
        for(int i=notes.size()-1;i>=0;i--){
            String line=notes.get(i);
            if(line.startsWith(start) && line.length()==start.length()+1){
                return Math.max(0,Character.digit(line.charAt(start.length()),10));
            }
        }
        return 0;
    }

    public VisitorBook with(String key,int page){
        if(key.isBlank() || key.indexOf('=')>=0 || page<1 || page>9)throw new IllegalArgumentException();
        var next=new ArrayList<>(notes);
        String prefix=key+"=";
        next.removeIf(s->s.startsWith(prefix));
        next.add(prefix+page);
        return new VisitorBook(next);
    }
}
