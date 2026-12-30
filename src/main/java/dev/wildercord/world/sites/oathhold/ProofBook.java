package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;

/** A printed page lives on the residents who actually saw it. The
 * walk uses a signed waypoint only while the sweep is away from work.
 * No city-wide list or unloaded resident tick is required. */
final class ProofBook {
    private ProofBook(){}
    private static final class Data {
        static final AttachmentType<ProofSheet> SHEET=AttachmentRegistry.create(Wildercord.id("guild_proof"),
            b->b.persistent(ProofSheet.CODEC));
        static final AttachmentType<ProofPromise> GUEST=AttachmentRegistry.create(Wildercord.id("guild_witness"),
            b->b.persistent(ProofPromise.CODEC));
        static final AttachmentType<Integer> STEP=AttachmentRegistry.create(Wildercord.id("guild_crossing"),
            b->b.persistent(Codec.intRange(-7,7)));
        static final AttachmentType<Long> RETRY=AttachmentRegistry.create(Wildercord.id("guild_retry"),
            b->b.persistent(Codec.LONG));
        static final AttachmentType<Integer> MARK=AttachmentRegistry.create(Wildercord.id("guild_imprint"),
            b->b.persistent(Codec.intRange(1,4)).syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<ProofCircle> TABLE=AttachmentRegistry.create(Wildercord.id("guild_circle"));
        static final AttachmentType<ProofWalk> CARRIER=AttachmentRegistry.create(Wildercord.id("guild_walk"));
        static final AttachmentType<ProofCall> VISIT=AttachmentRegistry.create(Wildercord.id("guild_visit"));
        static final AttachmentType<GuestTurn> QUOTE=AttachmentRegistry.create(Wildercord.id("guild_copy_turn"));
        static void init(){}
    }
    static void init(){Data.init();}
    static @Nullable ProofSheet sheet(OathholdCitizen a){return a.getAttached(Data.SHEET);}
    static @Nullable ProofPromise guest(OathholdCitizen a){return a.getAttached(Data.GUEST);}
    static @Nullable ProofCircle gathered(OathholdCitizen a){return a.getAttached(Data.TABLE);}
    static @Nullable ProofWalk walking(OathholdCitizen a){return a.getAttached(Data.CARRIER);}
    static GuestTurn quote(OathholdCitizen a){return a.getAttachedOrElse(Data.QUOTE,GuestTurn.free(0));}
    static int mark(OathholdCitizen a){return a.getAttachedOrElse(Data.MARK,0);}
    static int point(OathholdCitizen a){return a.getAttachedOrElse(Data.STEP,0);}
    static boolean rests(OathholdCitizen a,long now){return a.getAttachedOrElse(Data.RETRY,0L)>now;}
    static void retry(OathholdCitizen a,long when){
        if(when==0)a.removeAttached(Data.RETRY);else a.setAttached(Data.RETRY,when);
    }
    static void note(OathholdCitizen a,ProofPromise guest){a.setAttached(Data.GUEST,guest);}
    static void point(OathholdCitizen a,int point){
        if(point==0)a.removeAttached(Data.STEP);else a.setAttached(Data.STEP,point);
    }
    static void quote(OathholdCitizen a,GuestTurn r){a.setAttached(Data.QUOTE,r);}
    static void join(OathholdCitizen a,@Nullable ProofCircle circle){
        if(circle==null)a.removeAttached(Data.TABLE);else a.setAttached(Data.TABLE,circle);
    }
    static void carry(OathholdCitizen a,@Nullable ProofWalk route){
        if(route==null)a.removeAttached(Data.CARRIER);else a.setAttached(Data.CARRIER,route);
    }
    static void save(OathholdCitizen a,ProofSheet page){
        var f=a.guildHand();
        if(f==null || !page.owns(f,a.getUUID()))throw new IllegalArgumentException("Wrong workshop recipient");
        a.setAttached(Data.SHEET,page);
        if(page.stage()>=SIGNED){
            int badge=page.pattern()+(page.stage()>=PRINTED?2:0);
            if(mark(a)!=badge)a.setAttached(Data.MARK,badge);
        }
    }
    static boolean free(OathholdCitizen a){
        return a.isAlive() && !a.isRemoved() && !a.isInvisible() && !a.isBaby() && a.getTarget()==null &&
            a.freeForWork() && Knock.peaceful(a) && Math.abs(a.getY()-a.workplace().getY())<.04;
    }
    static @Nullable ProofCall visiting(OathholdCitizen a){return a.getAttached(Data.VISIT);}
    static void visit(OathholdCitizen a,@Nullable ProofCall call){
        if(call==null)a.removeAttached(Data.VISIT);else a.setAttached(Data.VISIT,call);
    }
    static boolean busy(OathholdCitizen a){return walking(a)!=null || gathered(a)!=null || visiting(a)!=null;}
    static boolean step(OathholdCitizen a,GuildHand f){
        if(!(a.level() instanceof ServerLevel l))return false;
        long t=l.getGameTime();
        var table=gathered(a);
        if(table!=null)return table.tick(a,t);
        if(f.duty()==4 || f.duty()==2){
            var road=walking(a);
            if(road!=null)return road.tick(a,t);
            if(f.duty()==4){
                var call=visiting(a);
                if(call!=null)return call.tick(l,a,f,t);
                if(Math.floorMod(t+f.id(),27)==0 && ProofCall.tryStart(l,a,f,t))return true;
            }
            if(f.duty()==4 && (point(a)!=0 || Math.floorMod(t+f.id(),9)==0) && ProofWalk.tryStart(l,a,f,t))return true;
        }
        return f.bench() && Math.floorMod(t+f.id(),13)==0 && ProofCircle.tryStart(l,a,f,t);
    }
    static void stop(OathholdCitizen a){
        var table=gathered(a);
        if(table!=null)table.end();
        var road=walking(a);
        if(road!=null)road.end();
        var call=visiting(a);
        if(call!=null)call.stop(a);
    }
}
