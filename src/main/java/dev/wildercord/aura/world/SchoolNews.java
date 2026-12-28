package dev.wildercord.aura.world;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.FirstPost;
import dev.wildercord.world.sites.oathhold.MorningEdition;
import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/** A short reading in place, with a reply from a free classmate.
 * The printed copy stays with the player. Only the two people who
 * actually stayed for the reading can become closer. */
final class SchoolNews {
    private ServerPlayer host;
    private SectMember other;
    private long began;
    private boolean reader,spoke,finished,receipt;
    boolean active(){return host!=null;}
    private static boolean free(SectMember m){
        return m.isAlive() && m.resident() && !m.busy() && !m.onDuty(m.level().getOverworldClockTime())
            && !m.isPassenger() && !m.isSleeping() && !m.isInWater()
            && m.speechEnd()<=m.level().getGameTime() && m.duty()!=SectDuty.EAT &&
            m.duty()!=SectDuty.SLEEP && m.duty()!=SectDuty.SNOOZE;
    }
    private static SectMember invite(SectMember m){
        return m.level().getEntitiesOfClass(SectMember.class,m.getBoundingBox().inflate(4.25,1.6,4.25),
            q->q!=m && q.address()==m.address() && q.school()==m.school() && q.campus()==m.campus()
                && q.person()!=m.person() && free(q) && q.distanceToSqr(m)<16 && q.hasLineOfSight(m)).stream()
            .max(Comparator.comparingDouble(q->m.friends().affinity(q.person())-.81*m.distanceToSqr(q))).orElse(null);
    }
    static void read(SectMember m,ServerPlayer p,ItemStack held){
        if(!p.isAlive() || p.isSpectator() || p.level()!=m.level() || held!=p.getMainHandItem()
                || p.distanceToSqr(m)>36 || !p.hasLineOfSight(m) || m.news.active())return;
        if(!MorningEdition.own(FirstPost.read(p),held)){
            p.sendOverlayMessage(Component.literal("Bring the edition you printed at Oathhold's four gates."));
        }else if(!free(m)){
            p.sendOverlayMessage(Component.literal("Come back when they have time to read."));
        }else if(Friendship.of(p,m).affinity()<8){
            p.sendOverlayMessage(Component.literal("Talk a little first. A familiar face can read with you at 8 affinity."));
        }else{
            var mate=invite(m);
            m.news.start(m,p,mate,true);
            if(mate!=null)mate.news.start(mate,p,m,false);
            m.playSound(SoundEvents.BOOK_PAGE_TURN,.8F,.96F);
        }
    }
    private void start(SectMember m,ServerPlayer p,SectMember companion,boolean lead){
        host=p;other=companion;reader=lead;
        spoke=finished=receipt=false;
        began=m.level().getGameTime();
        m.pages(lead?began+1:-1-began);
        m.getNavigation().stop();
        m.attend(lead?SectDuty.STUDY:SectDuty.LISTEN);
    }
    private boolean together(SectMember m){
        return other!=null && other.isAlive() && other.level()==m.level() && !other.isRemoved()
            && other.news.host==host && other.news.other==m && other.news.began==began
            && other.distanceToSqr(m)<25 && m.hasLineOfSight(other);
    }
    private void acknowledge(SectMember m){
        if(receipt && !host.isRemoved())FirstPost.receipt(host,m);
        receipt=false;
    }
    private void end(SectMember m){
        acknowledge(m);
        other=null;host=null;
        m.pages(0);
        m.quiet();m.reconsider();m.attend(SectDuty.IDLE);
    }
    boolean tick(SectMember m,long now){
        if(host==null)return false;
        long t=now-began;
        boolean pair=together(m);
        if(t>=156 || t<0 || host.isRemoved() || !host.isAlive() || host.isSpectator() ||
            host.level()!=m.level() || host.distanceToSqr(m)>(reader?49:121) || m.isSleeping() ||
            m.isPassenger() || m.isInWater() || (!reader && !pair) ||
            reader && (!host.hasLineOfSight(m) || !MorningEdition.own(FirstPost.read(host),host.getMainHandItem()))){
            end(m);
            return false;
        }
        m.getNavigation().stop();
        m.getLookControl().setLookAt(pair && (!reader || t>=52)?other:host,23,17);
        boolean myTurn=reader?t>=38 && (t<98 || !pair):t>=98;
        m.attend(myTurn?SectDuty.SOCIAL:reader && t<38?SectDuty.STUDY:SectDuty.LISTEN);
        if(reader && t==30)m.playSound(SoundEvents.BOOK_PAGE_TURN,.61F,1.19F);
        if(myTurn && !spoke){
            spoke=true;
            var b=FirstPost.read(host);
            String line=reader?MorningEdition.remark(b,SchoolDish.of(m.school())):MorningEdition.comment(m.person());
            var text=Component.literal(line);
            m.tell(text,began+(reader && pair?97:154));
            host.sendSystemMessage(m.getName().copy().append("   ").append(text));
        }
        if(reader && !finished && t>=108){
            finished=true;
            if(MorningEdition.own(FirstPost.read(host),host.getMainHandItem())){
                if(Friendship.record(host,m,Friendship.Part.PRESS,3,0) && pair)
                    SectFriends.exchange(m.friends(),other.friends(),-2-now,2);
                dev.wildercord.world.sites.oathhold.CourtMap.visit(host,m);
                receipt=FirstPost.addNote(host,m);
                if(receipt)m.playSound(SoundEvents.BOOK_PAGE_TURN,.76F,1.28F);
                if(!pair)host.sendSystemMessage(m.getName().copy().append("   ").append(MorningEdition.comment(m.person())));
            }
        }
        // Keep the acknowledgement out of the classmate's line.
        if(receipt && t>=151)acknowledge(m);
        return true;
    }
}
