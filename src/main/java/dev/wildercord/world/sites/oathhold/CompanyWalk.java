package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** One real member leaves the file. Keep the two ends of the invitation
 * on the participants. Losing either end frees the other without having
 * to look through all the residents of the city. */
final class CompanyWalk {
    private CompanyWalk(){}
    private record Invite(UUID actor,Outrider member){}
    private record Walk(UUID player,long until){}
    private static final class Data {
        static final AttachmentType<Invite> WITH=AttachmentRegistry.create(Wildercord.id("yard_company"),b->{});
        static final AttachmentType<Walk> LEFT=AttachmentRegistry.create(Wildercord.id("yard_walk"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    private static ServerPlayer owner(OathholdCitizen actor){
        var walk=actor.getAttached(Data.LEFT);
        if(walk==null || !(actor.level() instanceof ServerLevel level))return null;
        if(level.getGameTime()>=walk.until)return null;
        var p=level.getServer().getPlayerList().getPlayer(walk.player);
        if(p==null || p.level()!=level || !p.isAlive())return null;
        var ask=p.getAttached(Data.WITH);
        return ask!=null && ask.actor.equals(actor.getUUID())?p:null;
    }
    private static OathholdCitizen current(ServerPlayer p){
        var v=p.getAttached(Data.WITH);
        if(v==null)return null;
        if(p.level().getEntity(v.actor) instanceof OathholdCitizen a && a.isAlive() && owner(a)==p)return a;
        p.removeAttached(Data.WITH);
        return null;
    }
    static boolean together(ServerPlayer p,OathholdCitizen a){return current(p)==a;}
    static String start(ServerPlayer p,OathholdCitizen actor){
        var f=actor.rider();
        if(f==null || !f.road() || MusterBook.partner(MusterBook.read(p),f.team())!=f ||
                !SeventhPane.valid(p) || p.distanceToSqr(actor)>42.25)return "Ask one of our walkers to put a name next to yours first.";
        if(current(p)==actor){
            leave(p);
            return "I'll catch the others before they count heads.";
        }
        if(owner(actor)!=null)return "I'm walking with somebody just now. Catch me when I come back.";
        if(!actor.workplace().closerToCenterThan(p.position(),17))
            return "Walk with me back to the awning. I'm at the end of my round.";
        leave(p);
        p.setAttached(Data.WITH,new Invite(actor.getUUID(),f));
        actor.setAttached(Data.LEFT,new Walk(p.getUUID(),p.level().getGameTime()+6000));
        return "I'll walk with you round our pitch for five minutes. If you go down another street, I'll catch up with the others. Say goodbye here or use /adventurer crews leave.";
    }
    static void where(ServerPlayer p){
        var actor=current(p);
        if(actor!=null)say(p,actor.rider().name()+" is with you.   /adventurer crews leave");
    }
    static void release(ServerPlayer p,Outfit g){
        var v=p.getAttached(Data.WITH);
        if(v!=null && v.member.team()==g)leave(p);
    }
    static void finish(ServerPlayer p,Outfit g){
        var a=current(p);
        if(a==null || a.rider().team()!=g)return;
        if(p.distanceToSqr(a)<=49 && a.hasLineOfSight(p)){
            p.giveExperiencePoints(15);
            say(p,a.rider().first()+"   ·   "+UnderCanvas.of(a.rider()).thanks()+"   +15 XP");
        }
        leave(p);
    }
    static int leave(ServerPlayer p){
        var a=current(p);
        if(a==null)return 0;
        a.removeAttached(Data.LEFT);
        p.removeAttached(Data.WITH);
        a.getNavigation().stop();
        say(p,a.rider().first()+" went back to "+a.rider().team().name+".");
        return 1;
    }
    static boolean follow(OathholdCitizen a){
        if(!a.hasAttached(Data.LEFT))return false;
        var p=owner(a);
        if(p==null){
            a.removeAttached(Data.LEFT);
            return false;
        }
        var home=a.workplace();
        if(!SeventhPane.valid(p) || !home.closerToCenterThan(p.position(),17.7) ||
                Math.abs(p.getY()-home.getY())>1.4 || p.distanceToSqr(a)>17*17 ||
                p.isPassenger() || p.isSleeping() || ReedPassage.sailing(p)){
            leave(p);
            return false;
        }
        a.atLamp(false);
        var nav=a.getNavigation();
        double gap=a.distanceToSqr(p);
        if(gap<3.64)nav.stop();
        else if((nav.isDone() && a.tickCount%5==0) || a.tickCount%15==0)
            nav.moveTo(p,gap>30?.92:.626);
        a.getLookControl().setLookAt(p,32,24);
        return true;
    }
}
