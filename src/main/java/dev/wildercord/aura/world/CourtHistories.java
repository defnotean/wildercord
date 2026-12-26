package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/** The people a visitor has heard from, and the advice they gave.
 * An account belongs to a home, not to a loaded entity. Two halls
 * of the same school can keep different endings for the same visitor. */
public record CourtHistories(List<Sheet> sheets){
    static final int LIMIT=128;
    static final CourtHistories EMPTY=new CourtHistories(List.of());

    public CourtHistories{
        sheets=List.copyOf(sheets.subList(Math.max(0,sheets.size()-LIMIT),sheets.size()));
    }

    public record Sheet(String home,int witnesses,int ending){
        static final int ALL=(1<<21)-1;
        static final Codec<Sheet> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.STRING.fieldOf("home").forGetter(Sheet::home),
            Codec.intRange(0,ALL).fieldOf("voices").forGetter(Sheet::witnesses),
            Codec.intRange(0,2).fieldOf("reply").forGetter(Sheet::ending)
        ).apply(i,Sheet::new));

        public int heard(){return Integer.bitCount(witnesses);}
        public boolean heard(SectCast who){return (witnesses&(1<<who.ordinal()))!=0;}
        public Sheet listen(SectCast who){
            if(heard(who))return this;
            return new Sheet(home,witnesses|1<<who.ordinal(),ending);
        }
        public Sheet choose(int path){
            return path<1||path>2||ending!=0||missing()!=-1?this:new Sheet(home,witnesses,path);
        }
        public int missing(){
            int circles=0;
            for(var person:SectCast.ROLL)if(heard(person))circles|=1<<circle(person);
            for(int g=0;g<3;g++)if((circles&(1<<g))==0)return g;
            return -1;
        }

        /** Any resident in the missing circle will do. Suggest a specific
         * person who actually lives at this school. Keep a stable target. */
        public SectCast suggest(int seed){
            int group=missing();
            if(witnesses==ALL)return SectCast.ELDER;
            int start=Math.floorMod(seed+heard()*11,SectCast.ROLL.size());
            for(int i=0;i<SectCast.ROLL.size();i++){
                var who=SectCast.at((start+i)%SectCast.ROLL.size());
                if(!heard(who) && (group<0||circle(who)==group))return who;
            }
            throw new IllegalStateException("incomplete roll");
        }
    }

    static int circle(SectCast person){
        return person.rank.student()?0:person.rank.sword()?1:2;
    }
    static final Codec<CourtHistories> CODEC=Sheet.CODEC.listOf().xmap(CourtHistories::new,CourtHistories::sheets);
    private static final class Saved {
        static final AttachmentType<CourtHistories> TALES=AttachmentRegistry.create(
            Wildercord.id("court_histories"),b->b.persistent(CODEC).copyOnDeath());
    }
    static void init(){java.util.Objects.requireNonNull(Saved.TALES);}

    Sheet in(String home){
        for(int i=sheets.size()-1;i>=0;i--){
            Sheet s=sheets.get(i);
            if(s.home.equals(home))return s;
        }
        return new Sheet(home,0,0);
    }
    CourtHistories with(Sheet sheet){
        var next=new ArrayList<>(sheets);
        next.removeIf(s->s.home.equals(sheet.home));
        next.add(sheet);
        return new CourtHistories(next);
    }
    private static CourtHistories book(ServerPlayer visitor){
        return visitor.getAttachedOrElse(Saved.TALES,EMPTY);
    }
    public static Sheet read(ServerPlayer visitor,SectMember student){
        return book(visitor).in(student.level().dimension().identifier()+"/"+student.school()+"/"+student.address());
    }
    static void write(ServerPlayer visitor,Sheet sheet){
        visitor.setAttached(Saved.TALES,book(visitor).with(sheet));
    }
}
