package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Petition;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.aura.world.SectPantry.Supply;

/** A player carries a promise rather than a second inventory item.
 * Show the terms first. Only the actual friend may sign and host it. */
final class SchoolPledge {
    private SchoolPledge(){}
    static final int SHOW=180,SIGN=181,CALL=182;
    static boolean accepts(int route){return route>=SHOW && route<=CALL;}
    private static Choice ask(String words,int to){return new Choice(Component.literal(words),to);}
    private static final Choice BACK=ask("Back to the school.",8);
    private static Page say(String words,Choice... menu){return new Page(Component.literal(words),0,menu);}
    private static Petition road(SectMember member){return Petition.forSchool(MastersRules.schoolId(member.school()));}
    static Page offer(ServerPlayer p,SectMember friend,Page page){
        var b=CourtRoll.of(p);
        var r=road(friend);
        if(r==null || !b.offered(r) || page.menu().size()>=6)return page;
        var choices=new ArrayList<>(page.menu());
        var host=b.host(r);
        String text=host==null?"Show the palace cloth.":host.here(friend)?"Our grant from Oathhold.":"Who has the cloth?";
        choices.add(ask(text,SHOW));
        return new Page(page.words(),choices,page.remember());
    }

    static Supply food(Petition p){
        return switch(p){
            case FALLS,CHOIR -> Supply.FISH;
            case PASS,QUARRY,SKY -> Supply.GAME;
            default -> Supply.GREENS;
        };
    }
    static Page answer(ServerPlayer p,SectMember friend,int route){
        var roll=CourtRoll.of(p);
        var r=road(friend);
        if(r==null || !friend.resident() || !roll.offered(r) || !friend.holdingClass(p)
                || p.isSpectator() || friend.level()!=p.level() || !friend.isAlive() ||
                !p.isAlive() || p.distanceToSqr(friend)>36 || !p.hasLineOfSight(friend))
            return say("Give me a moment.",BACK);
        var q=r.claim(roll.drill(r));
        if(roll.delivered(r)){
            var h=roll.host(r);
            if(h==null)return say("Check the roll in Oathhold.",BACK);
            if(!h.here(friend))return say(h.name()+" signed. Look by the gate at X "+h.gate().getX()+" and Z "+h.gate().getZ()+".",BACK);
            if(!roll.filed(r))return say("I've signed for "+q.name()+". Take my answer to any clerk at the long tables past the charter. Come back with the seal.",BACK);
            if(h.day()>=Friendship.day(friend))
                return say("I can call everyone together again after dawn. "+q.outcome(),BACK);
            boolean drills=roll.drill(r);
            if(route==CALL){
                var cause=SchoolCircle.invite(friend,p,r,drills);
                if(cause!=null)return say(cause,BACK);
                return say(drills?"Step back and watch our hands. Bow on the bell.":"Leave some space for the bowls. Bow with us when the bell sounds.");
            }
            return say(q.outcome()+"   "+(drills?"Time to practise together?":"Will you eat with us?"),
                ask(drills?"Call a class.":"Call everyone to eat.",CALL),BACK);
        }
        if(Friendship.of(p,friend).affinity()<8)
            return say("A seal means putting my name beside yours. Let's get to know each other first. We need 8 bond.",BACK);
        if(!BlockPos.of(friend.address()).closerToCenterThan(friend.position(),130))
            return say("Take me home to sign it.",BACK);
        if(route!=SIGN){
            String what=roll.drill(r)?"a lesson and daily practice":"stores for the kitchen and a daily meal";
            return say(q.name()+" asks for "+what+". If I sign, I'll be your host here. This is our final choice.",
                ask("Sign for "+q.name()+".",SIGN),BACK);
        }
        var next=roll.give(r,CourtRoll.Host.of(friend));
        if(next==roll)return say("Check with the clerk first.",BACK);
        next.save(p);
        if(roll.drill(r))friend.life().improve(200,p.level().getGameTime());
        else SectPantry.of(p.level()).grant(friend.address(),food(r));
        Friendship.record(p,friend,Friendship.Part.PLEDGE,12,0);
        friend.updateFitness();
        return say(r.reply+"   Take my name back to a clerk at one of the long tables in the Great Hall.",BACK);
    }
}
