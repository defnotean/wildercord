package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.VisitorBook;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** A server-side second visitor for exclusion checks only. The actual
 * suggestion and the later inquiry come from the connected player. */
public final class SchoolTurnProbe {
    private SchoolTurnProbe(){}
    private static final class Other extends FakePlayer {
        Other(ServerLevel l){super(l,new GameProfile(new UUID(9136,867001),"CourtWitness"));}
    }
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }
    private static Other beside(ServerPlayer guest){
        var other=new Other(guest.level());
        other.snapTo(guest.getX(),guest.getY(),guest.getZ(),guest.getYRot(),guest.getXRot());
        return other;
    }
    private static void rejected(SectVoice actor,ServerPlayer guest,int reply){
        var page=actor.page(guest,reply,VisitorBook.EMPTY);
        check(page.words().equals(SchoolVisit.gone().words()) && page.menu().isEmpty(),"accepted stale reply "+reply);
    }

    public static void excluded(ServerPlayer guest,SectMember left,SectMember right){
        var speaker=new SectVoice(left);
        var listener=new SectVoice(right);
        var other=beside(guest);
        long context=speaker.context();
        check(context!=0 && listener.context()==0 && speaker.admits(guest),"wrong visitor");
        check(!speaker.admits(other) && !listener.admits(other) && !listener.admits(guest),"unclaimed second seat");
        rejected(speaker,other,SchoolVisit.Answer.WRISTS.route());
        rejected(listener,guest,SchoolVisit.Answer.HEELS.route());
        rejected(speaker,guest,SchoolVisit.ASK);
        rejected(speaker,guest,SchoolVisit.GIVE);
        check(speaker.context()==context && !left.coach.waiting() && !right.coach.waiting(),
            "foreign reply disturbed the visit");
        for(var member:new SectMember[]{left,right}){
            var pending=member.exchange().bookmark(member);
            check(pending==null || !pending.topic().startsWith("guest_"),"unused choice turned into an answer");
        }
    }

    private static SectFriends saved(SectMember actor){
        var level=actor.level();
        var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        actor.saveWithoutId(out);
        var data=TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),out.buildResult());
        var book=new SectFriends(actor.person(),actor.campus());
        book.read(data);
        return book;
    }

    public static void signed(ServerPlayer guest,SectMember left,SectMember right){
        var speaker=new SectVoice(left);
        rejected(speaker,guest,SchoolVisit.Answer.WRISTS.route());
        rejected(speaker,beside(guest),SchoolVisit.Answer.HEELS.route());
        var a=saved(left);
        var b=saved(right);
        var first=a.interrupted(right.person());
        var second=b.interrupted(left.person());
        check(first!=null && first.matches(left.person(),second,first.slot()+8),"one-sided save");
        check(first.turns()==0 && first.topic().equals("guest_heels") && Life.identity(guest).equals(first.advisor()),
            "first response already lost before speech");
        check(!a.free(first.slot()) && !b.free(first.slot()),"another visit in the same window");
        check(left.friends().free(first.slot()) && right.friends().free(first.slot()),"autosave spent the live visit");
        var reply=CourtPeers.pick(a,b,first.slot()+8,5,false,true,SchoolCadence.DAWN,
            SectErrand.NONE,SectErrand.NONE,0,0);
        check(reply.topic().equals(first.topic()) && reply.advisor().equals(first.advisor()) && reply.resume()==0,
            "wrong resumed suggestion");
        check(!left.coach.waiting() && !right.coach.waiting(),"autosave awarded training");
        System.out.println("CLASSMATES signed decision restored before first answer, live seats preserved");
    }

    public static void privateReport(ServerPlayer guest,SectMember pupil){
        var other=beside(guest);
        var words=new SectVoice(pupil).page(other,SectVisits.COMPANY,VisitorBook.EMPTY).words().getString();
        check(!words.contains("Quiet as a cat") && !words.contains("advice about my heel"),"private report leaked");
        check(Life.history(pupil).memories().stream().noneMatch(note->note.other().equals(Life.identity(other))
            && (note.subject().startsWith("form/") || note.subject().startsWith("seat/"))),"bystander got credit");
        rejected(new SectVoice(pupil),guest,SchoolVisit.Answer.WRISTS.route());
    }
}
