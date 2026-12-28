package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.CranePassage;
import dev.wildercord.world.sites.oathhold.LampLetters;
import dev.wildercord.world.sites.oathhold.TwinWindows;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** A paper lantern folded together on campus. The player can still
 * have a normal conversation, even during a visit from High Bell.
 * Only the addressee can open this light. */
final class SchoolLantern {
    private ServerPlayer visitor;
    private long start;
    private boolean spoke,released;
    static boolean invite(SectMember m,ServerPlayer p){
        if(!p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() || !TwinWindows.invited(p,m))return false;
        if(m.lamp.visitor!=null)return true;
        if(!p.isAlive() || p.level()!=m.level() || p.isSpectator() || p.distanceToSqr(m)>32 ||
            !m.hasLineOfSight(p) || !p.hasLineOfSight(m) || CranePassage.flying(p))return true;
        if(!SchoolNews.free(m)){
            p.sendOverlayMessage(Component.literal("Let them finish first. Bring the light back when they're free."));
        }else if(Friendship.of(p,m).affinity()<8){
            p.sendOverlayMessage(Component.literal("Spend some time together first. A familiar face can light a lamp at 8 affinity."));
        }else{
            var a=m.lamp;
            a.visitor=p;
            a.spoke=a.released=false;
            a.start=m.level().getGameTime();
            m.lantern((a.start+1)*(TwinWindows.blue(TwinWindows.score(p))?-1:1));
            m.getNavigation().stop();
            m.attend(SectDuty.STUDY);
            m.playSound(SoundEvents.BOOK_PAGE_TURN,.7F,1.24F);
        }
        return true;
    }
    private void fold(SectMember m){
        visitor=null;
        m.lantern(0);
        m.quiet();
        m.attend(SectDuty.IDLE);
        m.reconsider();
    }
    boolean tick(SectMember m,long now){
        if(visitor==null)return false;
        long t=now-start;
        if(t<0 || t>=153 || visitor.level()!=m.level() || visitor.isRemoved() || visitor.isSpectator() ||
            !visitor.isAlive() || visitor.distanceToSqr(m)>49 || !m.hasLineOfSight(visitor) || m.isInWater() ||
            m.isPassenger() || m.isSleeping() || !TwinWindows.invited(visitor,m) || CranePassage.flying(visitor)){
            fold(m);
            return false;
        }
        m.getNavigation().stop();
        m.getLookControl().setLookAt(visitor,24,19);
        m.attend(t<36?SectDuty.STUDY:t<101?SectDuty.SOCIAL:SectDuty.LISTEN);
        if(!spoke && t>=34){
            spoke=true;
            var text=Component.literal(LampLetters.wish(m.person(),m.lantern()<0));
            m.tell(text,start+120);
        }
        if(!released && t>=92){
            released=true;
            m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,.71F,.99F);
            Friendship.record(visitor,m,Friendship.Part.LANTERN,4,0);
            TwinWindows.reply(visitor,m);
        }
        return true;
    }
}
