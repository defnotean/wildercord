package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.RailRubbing.*;

/** A visit between the carpenter and the patrician already in his
 * address book. The route, clocks, safety checks, gaze and right to
 * speak all belong to the ordinary doorstep encounter. Only the two
 * participants hear about a decision until they act on it. */
public final class LowBank {
    private static final class Data {
        // A pocketed sheet has no rendering cost. No names or player
        // outcomes are carried on this transient public prop.
        static final AttachmentType<Integer> PAPER=AttachmentRegistry.create(Wildercord.id("rail_sketch"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int paper(OathholdCitizen a){return a.getAttachedOrElse(Data.PAPER,0);}
    // Ordinary paper uses 1 or 2. The extra two poses are a 96 tick
    // graphite pass. Send its start once, never a progress stream.
    static final int STROKES=96;
    static int pass(long tick,boolean box){return ((int)tick&65535)<<3 | (box?4:3);}
    public static int elapsed(int mark,long now){
        if(mark<3 || (mark&7)<3 || (mark&7)>4)return -1;
        int since=(int)(now-(mark>>>3))&65535;
        return since<STROKES?since:-1;
    }
    public static boolean atWork(OathholdCitizen citizen){
        return citizen.archetype()==OathholdCitizenRules.Archetype.CARPENTER_MASON &&
            elapsed(paper(citizen),citizen.level().getGameTime())>=0;
    }
    static void paper(OathholdCitizen a,int drawing){
        if(paper(a)==drawing)return;
        if(drawing==0)a.removeAttached(Data.PAPER);else a.setAttached(Data.PAPER,drawing);
    }
    static final String CARPENTER="Matthias Aldric Ambercrest",FRIEND="Corin Valemont";
    static boolean isCrew(OathholdCitizen actor){
        var h=actor.day().home();
        return h!=null && (h.post==BOAT && actor.neighbourName().equals(CARPENTER) ||
            h.post==LANDING && actor.neighbourName().equals(FRIEND));
    }
    static boolean pair(OathholdCitizen guest,OathholdCitizen host){
        var home=guest.day().home();
        return home!=null && home.post==BOAT && isCrew(guest) && isCrew(host)
            && home.friend()==host.day().home() &&
            home.origin(guest.workplace()).equals(host.day().home().origin(host.workplace()));
    }
    static final int DECISION=7;
    static final String[] FOUND={"line","graphite","mine","height","crate","sly","secret"};
    // The second visit can happen without the adviser there. Keep
    // "either of you" for the case where two listeners are present.
    static String turn(boolean returning,boolean box,boolean company,int beat){
        if(!returning && beat<DECISION)return FOUND[beat];
        return switch(beat-(returning?0:DECISION)){
            case 0->returning?(box?"lid":"nail"):(box?"box":"leave");
            case 1->returning?(box?"yes":"grin"):(box?"push":"relief");
            case 2->returning?(box?"stand":"old"):"spare";
            case 3->returning?(company && box?"step":"shoe"):"bring";
            default->throw new IllegalArgumentException();
        };
    }
    static String words(String key){
        return switch(key){
            case "graphite"->"Those are on the wood. I rubbed the side of a pencil over it.";
            case "height"->"You were that tall?";
            case "sly"->"Then I'd better draw the box as well.";
            case "spare"->"I'll have a spare copy for you next time I come ashore.";
            case "lid"->"There you are. I put a little hinge on the lid.";
            case "nail"->"Every mark is in its place. Even that bent nail.";
            case "stand"->"Try standing on the drawing.";
            case "old"->"We could measure you again.";
            case "box"->"A very small box, low in the corner.";
            case "leave"->"The rail by itself, then.";
            case "thanks"->"Here, keep this one. You helped me with the drawing.";
            case "line"->"You've got a row of little cuts here. Did the paper tear?";
            case "mine"->"Oh. Those are heights. That one's mine, just under the bolt.";
            case "crate"->"I was standing on a box. Nobody thought to check.";
            case "secret"->"Oh, be fair. I've kept that quiet for years.";
            case "bring"->"Bring it here when you're done. Let me see it first.";
            case "yes"->"You even put the hinge on the wrong side. That's my box!";
            case "grin"->"You left the box out. Thank you.";
            case "step"->"I refuse to stand still for either of you.";
            case "shoe"->"Let me find my tall shoes first.";
            case "push"->"One little box. No arrows pointing to it.";
            case "relief"->"You've spared me a great deal of explaining.";
            case "unfold"->"I've got something for you. Go on, open it.";
            default->throw new IllegalArgumentException(key);
        };
    }
    static boolean carpenter(String key){
        return switch(key){
            case "graphite","height","sly","spare","box","leave","lid","nail","stand","old","thanks"->true;
            default->false;
        };
    }
    static int read(String id,OathholdCitizen actor,net.minecraft.world.entity.LivingEntity to,
                    @Nullable ServerPlayer friend,int reach){
        var line=Speech.get("tilt/"+id);
        if(line==null || !line.words().equals(words(id)) || !line.speaker().equals(actor.neighbourName()))return 0;
        return Utterance.begin(actor,to,friend,line.key(),reach);
    }

    final boolean returning;
    private final long ticket;
    private boolean box;
    private boolean settled;
    private LowBank(long ticket,boolean back,boolean box){
        this.ticket=ticket;this.box=box;returning=back;
    }
    static @Nullable LowBank begin(OathholdCitizen guest,OathholdCitizen host,long ticket,long sky){
        if(!canStart(sky) || !pair(guest,host))return null;
        var one=guest.day().call().rubbing;
        var two=host.day().call().rubbing;
        if(one==null && two==null)return new LowBank(ticket,false,false);
        return one!=null && one.display(guest.getUUID(),host.getUUID(),two,sky)?
            new LowBank(ticket,true,one.box()):null;
    }
    int length(){return returning?4:DECISION+4;}
    boolean question(int beat){return !returning && !settled && beat==DECISION;}
    String part(int beat,boolean here){return turn(returning,box,here,beat);}
    boolean prop(){return returning && box;}
    long stamp(){return settled?0x4d73d56aL:0L;}
    static boolean suggest(int playful,int pride,int trust){
        return playful+Math.clamp(trust,-8,12)>pride+3;
    }
    boolean commit(OathholdCitizen guest,OathholdCitizen host,@Nullable ServerPlayer visitor,boolean include){
        if(settled || returning || !pair(guest,host))return false;
        var artist=guest.day().call();
        var friend=host.day().call();
        if(artist.rubbing!=null || friend.rubbing!=null)return false;
        var tie=Life.toward(host,guest.getUUID());
        box=visitor!=null?include:suggest(Life.trait(guest,PLAYFULNESS),Life.trait(host,PRIDE),tie.trust());
        var record=new RailRubbing(guest.getUUID(),host.getUUID(),
            visitor==null?LifeHistory.NONE:visitor.getUUID(),ticket,
            Math.floorDiv(guest.level().getOverworldClockTime(),CityHours.DAY),box,AGREED);
        settled=true;
        artist.rubbing=record;
        friend.rubbing=record;
        Life.remember(guest,host,PROMISE,record.subject());
        Life.remember(host,guest,CONFIDENCE,record.subject());
        if(visitor!=null){
            Life.remember(guest,visitor,HELP,record.subject());
            Life.remember(host,visitor,box?SHARED:CONFIDENCE,record.subject());
            Life.remember(visitor,guest,SHARED,record.subject());
        }
        return true;
    }
    boolean deliver(OathholdCitizen guest,OathholdCitizen host){
        if(!returning || settled || !pair(guest,host))return false;
        var artist=guest.day().call();
        var friend=host.day().call();
        var page=artist.rubbing;
        if(page==null || !page.display(guest.getUUID(),host.getUUID(),friend.rubbing,
            guest.level().getOverworldClockTime()))return false;
        artist.rubbing=page.delivered(guest.getUUID());
        friend.rubbing=friend.rubbing.delivered(host.getUUID());
        settled=true;
        Life.remember(host,guest,KEPT,page.subject());
        Life.remember(guest,host,SHARED,page.subject());
        return true;
    }
    static @Nullable ServerPlayer witness(ServerLevel l,OathholdCitizen who){
        var page=who.day().call().rubbing;
        if(page==null || page.adviser().equals(LifeHistory.NONE) ||
            !(l.getEntity(page.adviser()) instanceof ServerPlayer p) || !Knock.peaceful(p) ||
            !who.hasLineOfSight(p) || p.isInvisible() || p.distanceToSqr(who)>36)return null;
        return p;
    }
}
