package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.aura.world.SectFriends;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.world.sites.oathhold.TwinBook.Friend;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Talk about the school to show a brass bird. One active friend per
 * school. The right to make a flight belongs to this visitor. */
public record FeatherPost(ServerPlayer guest,SectMember pupil){
    private static final int HELLO=160,KEEP=161,RETURN=162,MAIL=163,SOLO=164,TOGETHER=165,
        LATER=166,SWAP=167;
    public static boolean accepts(int route){return route>=HELLO && route<=SWAP;}
    private static Choice ask(String label,int next){return new Choice(Component.literal(label),next);}
    static final Choice OUT=ask("Back to the school.",8),AGAIN=ask("About the swallow…",HELLO);
    static Page show(String s,Choice... items){return new Page(Component.literal(s),0,items);}
    public static Page offer(ServerPlayer p,SectMember actor,Page original){
        var book=TwinBook.read(p);
        if(!book.made() || original.menu().size()>=6)return original;
        var f=book.friend(actor.school());
        var choices=new ArrayList<>(original.menu());
        String label=f!=null && f.livesHere(actor)?
            f.due(Friendship.day(actor))?"A letter on our bird?":"Our brass swallow.":"Show the brass swallow.";
        choices.add(ask(label,HELLO));
        return new Page(original.words(),choices,original.remember());
    }
    private Friend address(){
        var home=BlockPos.of(pupil.address());
        if(!home.closerToCenterThan(pupil.position(),130))return null;
        for(int k=0;k<4;k++){
            var f=new Friend(pupil.school(),pupil.seat(),pupil.campus(),pupil.getUUID(),home,k,Friendship.day(pupil)+1,0,0);
            if(f.crest(guest.level()))return f;
        }
        return null;
    }
    private void reward(boolean begin,int path){
        var before=Friendship.of(guest,pupil);
        var after=before.share(begin?Part.WING:Part.HOMELETTER,begin?12:path==1?3:7,Friendship.day(pupil),0);
        if(before==after)return;
        Friendship.write(guest,after);
        long now=guest.level().getGameTime();
        pupil.life().brighten(now);
        if(begin || path==1)pupil.life().improve(begin?275:165,now);
        else SectFriends.shareLetter(pupil);
        pupil.updateFitness();
        guest.level().sendParticles(ParticleTypes.WAX_OFF,pupil.getX(),pupil.getY()+1.743,pupil.getZ(),22,.27,.16,.27,.025);
        guest.level().playSound(null,pupil.blockPosition(),SoundEvents.NOTE_BLOCK_CHIME.value(),
            SoundSource.PLAYERS,.71F,begin?1.383F:path==1?.99F:1.18F);
    }
    private Page bind(TwinBook book,int route,Friend prev){
        if(Friendship.of(guest,pupil).affinity()<8)
            return show("Is that for me? Stay a while first. I want to tell you what happened here.",ask("Tell me your story.",1),OUT);
        if(route!=KEEP && route!=SWAP){
            if(prev!=null)return show("The other swallow knows "+prev.name()+". It can come here instead, but it will leave their stand. Is that what you want?",
                ask("Move this school's perch here.",SWAP),ask("Keep the other address.",8));
            return show("Give me one and keep the other by the forge. When you're in town mine will know how to bring you here.",
                ask("Keep this bird for me.",KEEP),ask("Let me think.",8));
        }
        // The screen can outlive an address change. Never replace
        // somebody's bird in response to an initial invitation.
        if((prev!=null)!=(route==SWAP))return show("Which way would you like it to fly?",AGAIN,OUT);
        var f=address();
        if(f==null)return show("Bring it to me by the mosaic in the main court, where it can see the coloured stones.",OUT);
        book.perch(f).write(guest);
        reward(true,0);
        Daybreak.say(guest,WingForge.title(pupil.school())+"   ·   "+f.name()+"   ·   "+WingYard.plinth(f.school()).offset(book.town()).toShortString());
        return homePage(f,NotesOfHome.welcome(pupil.person()));
    }
    static String later(Friend f){
        if(f.letters()==0)return "The little one comes to the gate every morning. I'll tie a letter to its foot at dawn.";
        return NotesOfHome.read(f,f.letters()-1).outcome(f.answer(),
            dev.wildercord.aura.world.SectCast.at(f.seat()).friend().nameIn(f.campus()));
    }
    private Page homePage(Friend f,String message){
        var menu=new ArrayList<Choice>();
        if(f.due(Friendship.day(pupil)))menu.add(ask("Let's read it.",MAIL));
        if(f.letters()>0)menu.add(ask("How did that turn out?",LATER));
        menu.add(ask("Fly me to the Great Forge.",RETURN));
        menu.add(OUT);
        return new Page(Component.literal(message),menu,0);
    }

    public Page answer(int route){
        var b=TwinBook.read(guest);
        if(!b.made() || guest.level()!=pupil.level() || !pupil.isAlive() || !pupil.resident() ||
            guest.distanceToSqr(pupil)>36 || !guest.hasLineOfSight(pupil) ||
            !SeventhPane.valid(guest) || pupil.company().busy() || LetterFlight.flying(guest))
            return show("Come back to me when the road is quiet.",OUT);
        var f=b.friend(pupil.school());
        if(f==null || !f.livesHere(pupil))return bind(b,route,f);
        long day=Friendship.day(pupil);
        boolean due=f.due(day);
        if(route==RETURN){
            if(!LetterFlight.home(guest,pupil))return show("Rest a moment before you take the road.",AGAIN,OUT);
            return new Page(Component.literal("Close your eyes. Wait until you hear the hammer."),List.of(),0);
        }
        if(route==LATER || !due)return homePage(f,later(f));
        var note=NotesOfHome.read(f,f.letters());
        if(route==MAIL)return show(note.trouble(),ask(note.lesson(),SOLO),ask(note.friend(),TOGETHER),
            ask("I'll think it over.",HELLO));
        if(route==SOLO || route==TOGETHER){
            int path=route==SOLO?1:2;
            var answer=f.reply(day,path);
            if(f!=answer){
                b.perch(answer).write(guest);
                reward(false,path);
            }
            return homePage(answer,later(answer));
        }
        String msg=f.letters()>0?later(f)+" There's another note under its wing.":
            "So you heard it too? I've written something on the blue paper under its wing.";
        return homePage(f,msg);
    }
}
