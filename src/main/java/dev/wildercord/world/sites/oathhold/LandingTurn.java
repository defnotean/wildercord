package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import com.mojang.serialization.Codec;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.LandingNote.*;

/** Only the completed sewing and a packet actually in transit are
 * public. The road and the song procession are disjoint occupations.
 * A runner can use the normal gesture clock without becoming a singer. */
public final class LandingTurn {
    private LandingTurn(){}
    public static final int GIVE=1,RECEIVE=2,LISTEN=3,SPEAK=4,PAUSE=5;
    public static final int BUNDLE=1,CLOTH=2,MINT=3,WOOD=4;
    public static final int AT=29;
    private static final int STRIKE=8;
    private static final class Data {
        static final AttachmentType<LandingNote> RECORD=AttachmentRegistry.create(Wildercord.id("west_stair"),
            b->b.persistent(LandingNote.CODEC));
        static final AttachmentType<Integer> STITCH=AttachmentRegistry.create(Wildercord.id("late_place"),
            b->b.persistent(Codec.intRange(1,WOOD)).syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<UUID> LISTENER=AttachmentRegistry.create(Wildercord.id("stair_guest"));
        static final AttachmentType<GuestTurn> QUESTION=AttachmentRegistry.create(Wildercord.id("stair_question"));
        static final AttachmentType<LandingSpeech> SPEECH=AttachmentRegistry.create(Wildercord.id("stair_call"));
        static void init(){}
    }
    static void init(){Data.init();}
    public static boolean on(BowlRoad leg){return leg.number()>=PEAR && leg.number()<=LADY;}
    static @Nullable LandingNote read(OathholdCitizen a){return a.getAttached(Data.RECORD);}
    static int stitch(LandingNote n){
        if(n.stage()==HELD && n.way()!=TAP)return BUNDLE;
        if(n.stage()==TABLE)return CLOTH;
        if(n.stage()>=BACK)return n.way()==TAP?WOOD:MINT;
        return 0;
    }
    static void write(OathholdCitizen a,LandingNote note){
        if(a.runner()==null || !note.at(a.runner().number(),a.getUUID()) || !note.valid())
            throw new IllegalArgumentException("Wrong stair for this message");
        a.setAttached(Data.RECORD,note);
        int value=stitch(note);
        if(value!=seam(a)){
            if(value==0)a.removeAttached(Data.STITCH);
            else a.setAttached(Data.STITCH,value);
        }
    }
    public static int seam(OathholdCitizen a){return a.getAttachedOrElse(Data.STITCH,0);}
    static GuestTurn turn(OathholdCitizen a){return a.getAttachedOrElse(Data.QUESTION,GuestTurn.free(0));}
    static void replace(OathholdCitizen a,GuestTurn q){a.setAttached(Data.QUESTION,q);}
    static long cue(long t,int role,boolean knock){return (t<<4)|role|(knock?STRIKE:0);}
    public static int role(long cue){return cue<0?0:(int)(cue&7);}
    public static long at(long cue){return cue>>4;}
    public static boolean knock(long cue){return cue>=0 && (cue&STRIKE)!=0;}
    public static boolean hit(int t){return t==4 || t==9 || t==18;}
    public static double tap(double t){
        double d=Math.min(Math.abs(t-4),Math.min(Math.abs(t-9),Math.abs(t-18)));
        return Math.max(0,1-d/2.4);
    }
    static @Nullable LandingSpeech speech(OathholdCitizen a){return a.getAttached(Data.SPEECH);}
    static void say(OathholdCitizen a,LandingSpeech call){a.setAttached(Data.SPEECH,call);}
    static void hush(OathholdCitizen a){
        var old=a.getAttached(Data.SPEECH);
        if(old==null)return;
        if(old.recorded())Utterance.stop(a);
        a.removeAttached(Data.SPEECH);
    }
    static void greet(OathholdCitizen actor,ServerPlayer p,boolean done){
        if(!on(actor.runner()))return;
        if(done){
            if(!p.getUUID().equals(actor.getAttached(Data.LISTENER)))return;
            actor.removeAttached(Data.LISTENER);
            var q=turn(actor);
            if(p.getUUID().equals(q.player()))replace(actor,q.release());
            var call=speech(actor);
            if(call!=null && call.line().personal)hush(actor);
            if(role(actor.chorusTime())==PAUSE)actor.verse(-1);
        }else if(actor.willing(p) && actor.onBowlRoad())actor.setAttached(Data.LISTENER,p.getUUID());
    }
    static boolean talking(OathholdCitizen a){
        var who=a.getAttached(Data.LISTENER);
        return who!=null && a.onBowlRoad() && a.level() instanceof ServerLevel level
            && level.getEntity(who) instanceof ServerPlayer p && a.willing(p) && FolkTalk.listening(p,a)
            && Knock.peaceful(a) && Knock.peaceful(p) && p.distanceToSqr(a)<=36 && p.hasLineOfSight(a);
    }
    static void stop(OathholdCitizen a){
        var who=a.getAttached(Data.LISTENER);
        if(who!=null && a.level() instanceof ServerLevel level && level.getEntity(who) instanceof ServerPlayer p)
            greet(a,p,true);
        a.removeAttached(Data.LISTENER);
        hush(a);
        if(a.chorusTime()>=0)a.verse(-1);
    }
}
