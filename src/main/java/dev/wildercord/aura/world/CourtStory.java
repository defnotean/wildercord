package dev.wildercord.aura.world;

import dev.wildercord.aura.world.CourtHistories.Sheet;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.LoreJournal;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Each pupil can tell the part of the incident they saw. The three
 * circles give independent accounts. An answer stays with this guest
 * and unlocks a lesson here without replacing ordinary practice. */
final class CourtStory {
    static final int ACCOUNT=120;
    private static final int NEXT=121, DECIDE=122, A=123, B=124, LESSON=125, BEGIN=126, AFTER=127,
        PROMISE_A=128, PROMISE_B=129;
    private static final Choice BACK=SectVisits.ask("back",0);
    private final ServerPlayer visitor;
    private final SectMember who;
    private final String house;
    private Sheet sheet;

    CourtStory(ServerPlayer guest,SectMember member){
        visitor=guest;
        who=member;
        house=MastersRules.schoolId(who.school());
        sheet=CourtHistories.read(visitor,member);
    }

    static Choice topic(String id){
        return new Choice(text(id+".title"),ACCOUNT);
    }

    static boolean accepts(int route){return route>=ACCOUNT && route<=PROMISE_B;}
    private static Component text(String key,Object... args){
        return Component.translatable("sect.wildercord.history."+key,args);
    }
    private Component local(String key){
        return text(house+"."+key);
    }
    private Choice ask(String key,int route){return new Choice(text("ask."+key),route);}
    private void save(Sheet next){
        if(next==sheet)return;
        sheet=next;
        CourtHistories.write(visitor,sheet);
    }

    private Page witness(){
        var cast=who.person();
        save(sheet.listen(cast));
        Friendship.record(visitor,who,Friendship.Part.HISTORY,4,0);
        var account=local("saw."+cast.rig());
        var progress=ask("next",NEXT);
        if(sheet.ending()>0)return new Page(account,0,ask("outcome",AFTER),ask("practice",LESSON),progress,BACK);
        if(sheet.missing()<0)return new Page(account,0,ask("weigh",DECIDE),progress,BACK);
        return new Page(account,0,progress,BACK);
    }

    private Page lead(){
        if(sheet.heard()==SectCast.ROLL.size()){
            return new Page(local("last"),0,sheet.ending()==0?ask("weigh",DECIDE):ask("outcome",AFTER),BACK);
        }
        var friend=sheet.suggest(who.campus());
        var name=friend.nameIn(who.campus());
        var note=text("lead."+(sheet.missing()<0?"more":sheet.missing()),name,friend.rank.title(),sheet.heard());
        if(sheet.ending()!=0)return new Page(note,0,ask("outcome",AFTER),BACK);
        if(sheet.missing()<0)return new Page(note,0,ask("weigh",DECIDE),BACK);
        return new Page(note,0,BACK);
    }

    private Page remember(){
        var words=local(sheet.ending()==1?"a":"b");
        return new Page(words,0,ask("practice",LESSON),ask("next",NEXT),BACK);
    }

    private Page lesson(boolean begin){
        var title=local(sheet.ending()==1?"first":"second");
        if(!who.rank().sword()){
            return new Page(text("partner",title,SectCast.INTERMEDIATE.nameIn(who.campus())),0,BACK);
        }
        if(!begin)return new Page(text("practice",title),0,ask("start",BEGIN),BACK);
        if(!who.company().reserve(who,visitor,SectCompany.Activity.RECITAL))
            return new Page(Component.translatable("sect.wildercord.company.busy"),0,BACK);
        return new Page(text("begin",title),List.of(),0);
    }

    Page reply(int route){
        if(route==ACCOUNT)return witness();
        if(route==NEXT || sheet.missing()!=-1)return lead();
        if(sheet.ending()>0){
            if(route==LESSON || route==BEGIN)return lesson(route==BEGIN);
            return remember();
        }
        if(route==PROMISE_A || route==PROMISE_B){
            boolean left=route==PROMISE_A;
            return new Page(text("confirm",local(left?"left":"right"),local(left?"first":"second")),0,
                ask("keep",left?A:B),ask("reconsider",DECIDE),BACK);
        }
        if(route==A || route==B){
            save(sheet.choose(route==A?1:2));
            LoreJournal.record(visitor,"learned:court_"+house+(route==A?"_a":"_b"),true);
            Friendship.record(visitor,who,Friendship.Part.VERDICT,9,0);
            return remember();
        }
        return new Page(local("question"),0,new Choice(local("left"),PROMISE_A),
            new Choice(local("right"),PROMISE_B),BACK);
    }
}
