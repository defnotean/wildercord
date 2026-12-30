package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static dev.wildercord.world.sites.oathhold.CivicRoads.pack;
import static java.lang.Math.floorDiv;
import static java.lang.Math.floorMod;

/** The two neighbours keep separate notes. Only the artist has seen
 * the finished drawing until he walks it over and shows his friend.
 * Only the friend who took delivery can give the traveller the spare. */
record RailRubbing(UUID artist,UUID owner,UUID adviser,long ticket,long date,boolean box,int stage){
    static final int AGREED=1,READY=2,SEEN=3,GIVEN=4;
    static final int FIRST=10900,LAST=12900;
    static final int BOAT=pack(6,1,90),LANDING=pack(14,1,100);
    static final Codec<RailRubbing> CODEC=RecordCodecBuilder.create(b->b.group(
        UUIDUtil.CODEC.fieldOf("artist").forGetter(RailRubbing::artist),
        UUIDUtil.CODEC.fieldOf("owner").forGetter(RailRubbing::owner),
        UUIDUtil.CODEC.fieldOf("adviser").forGetter(RailRubbing::adviser),
        Codec.LONG.fieldOf("dateMark").forGetter(RailRubbing::ticket),
        Codec.LONG.fieldOf("day").forGetter(RailRubbing::date),
        Codec.BOOL.fieldOf("box").forGetter(RailRubbing::box),
        Codec.intRange(AGREED,GIVEN).fieldOf("stage").forGetter(RailRubbing::stage)
    ).apply(b,RailRubbing::new));

    boolean work(UUID who,CityHours.Task task,int fatigue,int hunger){
        if(stage!=AGREED || !belongs(BOAT,who) || hunger>=78 || fatigue>78)return false;
        // An afternoon off can include a few minutes with a pencil.
        // Keep sleep, meals, customers, sickness and heavy fatigue first.
        return task==CityHours.Task.DUTY || task==CityHours.Task.RECOVER ||
            task==CityHours.Task.STROLL || task==CityHours.Task.SHOP || task==CityHours.Task.VISIT;
    }
    // A visitor coming from the deck stands one block inland. The
    // host can still be on his way back along the same stretch of rail.
    static boolean room(double dx,double dy,double dz){
        return Math.abs(dy)<.242 && dx*dx+dz*dz<=.19*.19;
    }
    static boolean address(int post){return post==BOAT || post==LANDING;}
    static boolean hour(long sky){int t=floorMod(sky,DAY);return t>=FIRST && t<LAST;}
    static boolean canStart(long sky){return hour(sky) && floorMod(sky,DAY)<LAST-540;}
    boolean nextVisit(long sky){return stage<SEEN && floorDiv(sky,DAY)>date;}
    boolean belongs(int post,UUID id){
        if(artist.equals(owner) || artist.equals(LifeHistory.NONE) || owner.equals(LifeHistory.NONE)
            || adviser.equals(artist) || adviser.equals(owner))return false;
        return post==BOAT && id.equals(artist) && stage!=GIVEN ||
            post==LANDING && id.equals(owner) && stage!=READY;
    }
    boolean matches(@Nullable RailRubbing peer){
        return peer!=null && artist.equals(peer.artist) && owner.equals(peer.owner) &&
            adviser.equals(peer.adviser) && ticket==peer.ticket && date==peer.date && box==peer.box;
    }
    boolean display(UUID maker,UUID friend,@Nullable RailRubbing byDoor,long sky){
        return belongs(BOAT,maker) && stage==READY && matches(byDoor) && byDoor.stage==AGREED
            && byDoor.belongs(LANDING,friend) && nextVisit(sky);
    }
    boolean helped(UUID player){return !adviser.equals(LifeHistory.NONE) && adviser.equals(player);}
    /** One uninterrupted piece of work on the deck can finish while
     * its chunk sleeps. Count server ticks since the last actual stroke.
     * An overnight jump on the sky clock is never evidence of work. */
    int continued(UUID actor,int strokes,long last,long now){
        if(stage!=AGREED || !belongs(BOAT,actor) || strokes<1 || strokes>=LowBank.STROKES ||
            last<1 || last>=now)return 0;
        return strokes+(int)Math.min(now-last-1,LowBank.STROKES-1-strokes);
    }
    boolean offer(UUID resident,UUID player){
        return stage==SEEN && belongs(LANDING,resident) && helped(player);
    }
    RailRubbing drawn(UUID who){return stage==AGREED && artist.equals(who)?advance(READY):this;}
    RailRubbing delivered(UUID who){
        return (stage==READY && artist.equals(who) || stage==AGREED && owner.equals(who))?advance(SEEN):this;
    }
    RailRubbing given(UUID resident,UUID visitor){return offer(resident,visitor)?advance(GIVEN):this;}
    private RailRubbing advance(int to){return new RailRubbing(artist,owner,adviser,ticket,date,box,to);}
    String subject(){return box?"the little hinge":"marks on the rail";}
    String news(UUID who){
        if(stage>=SEEN)return box?
            "He even drew the hinge on the wrong side. That's how you know it's the real box.":
            "All three marks, the bolt and that crooked nail. Just as they were.";
        return owner.equals(who)?
            "I'm waiting for the rubbing. Come back to this landing an hour before sunset.":
            stage==READY?"It's finished. I'll show it to Corin on my next trip ashore.":
            "I need a quiet minute on deck to finish the rubbing.";
    }
}
