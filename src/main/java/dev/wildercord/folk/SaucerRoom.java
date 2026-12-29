package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerTable.*;

/** Choose what to make before travelling. Choosing who should be
 * invited comes later and can change until someone has eaten. */
record SaucerRoom(OathholdCitizen actor,ServerPlayer p,Seat seat){
    static final int OPEN=32100,MAIL=32160;
    private static final int SHOW=OPEN+1,HIDE=OPEN+2,FIRST=OPEN+3,SECOND=OPEN+4,
        HANDS=OPEN+5,PRACTICE=OPEN+6,REPORT=OPEN+7,RECIPE=OPEN+8,BOWL=OPEN+9,
        FEED=OPEN+10,ASK=OPEN+11,AGREE=OPEN+12,WAIT=OPEN+13,TAKE=OPEN+14,
        LAST=OPEN+15,FOUR=OPEN+16,BRING=MAIL+1;
    private static final Choice HOME=option("cloth",0),BACK=option("more",OPEN),HOW=option("hands",HANDS),
        CARD=option("recipe",RECIPE),HEAT=option("stove",BOWL);
    private String own(String suffix){return key(seat,suffix);}
    private Page say(Component text){return new Page(text,0,BACK,HOME);}
    private Page reply(String key,Object...args){return say(words(key,args));}
    private Page mine(String suffix,Object...args){return reply(own(suffix),args);}
    private boolean free(){
        var tray=SaucerTray.frame(p);
        return !RoadCompany.booked(p) && (tray==null || tray.end()>=0);
    }
    private Page offer(int route){
        boolean turned=Quilt.read(p).turned(seat.gift);
        if(route==SHOW || route==HIDE){
            boolean second=route==HIDE;
            return new Page(words(own(second?"dark":"pale"),SaucerPantry.name(seat,second)),
                0,option("choose",second?SECOND:FIRST),BACK,HOME);
        }
        if(route!=FIRST && route!=SECOND)return new Page(words(own(turned?"reverse":"front")),0,
            option("select",SHOW,SaucerPantry.name(seat,false)),option("select",HIDE,SaucerPantry.name(seat,true)),HOME);
        if(!free())return reply("changed");
        var note=Visit.ask(Life.identity(actor),city(actor),turned,route==SECOND);
        save(p,seat,note);
        recall(actor,p,CONFIDENCE,own(note.second()?"other":"one"));
        p.sendSystemMessage(words(own("witness")));
        return begin(note);
    }
    private Page begin(Visit note){
        return new Page(words(own("request"),Postbag.name(seat.gift),SaucerPantry.fee(seat).getDefaultInstance().getHoverName()),
            0,HOW,option("other",PRACTICE),HOME);
    }
    private Page report(Visit note){
        var found=note.met().orElseThrow();
        if(!free())return reply("changed");
        save(p,seat,note.teach());
        recall(actor,p,TRAINED,own(found.kind()==Guest.REHEARSAL?"practice":"returned"));
        var key=switch(found.kind()){
            case OWN->"companion";
            case GUARDIAN->"guardian";
            case REHEARSAL->"substitute";
        };
        p.sendSystemMessage(lesson(seat,note));
        return new Page(words(own(key),SaucerTeacher.role(seat).call(found.who())),
            0,CARD,HEAT,BACK,HOME);
    }
    private Page taught(int route,Visit note){
        var dish=SaucerPantry.name(seat,note.second());
        if(note.cooked().isPresent()){
            if(route==ASK)return new Page(words(own("permission")),0,option("yes",AGREE),BACK,HOME);
            if(route==AGREE){
                save(p,seat,note.permit(true));
                recall(actor,p,PROMISE,own("permission"));
                return mine("address",dish);
            }
            if(route==FEED)return new Page(words("alone",dish),0,option("taste",TAKE),BACK,HOME);
            if(route==TAKE)return serve(seat,note,true);
            return new Page(words(own("invite")),0,option("private",FEED),option(own("send"),ASK),CARD,HEAT,HOME);
        }
        return new Page(lesson(seat,note),0,HEAT,HOW,HOME);
    }
    private Page serve(Seat from,Visit note,boolean alone){
        if(!free() || note!=read(p).at(from) || !earned(p,from))return reply("changed");
        var recipient=Life.identity(actor);
        var next=note.serve(recipient,day(p));
        if(next==note || alone!=note.host().equals(recipient))return reply("changed");
        var food=SaucerPantry.dish(from,note.second());
        var cost=SaucerPantry.single(p,food);
        if(cost==null || !cost.commit(p))
            return new Page(words("bring",SaucerPantry.name(from,note.second())),0,HOME);
        save(p,from,next);
        SaucerPantry.give(p,Items.BOWL,1);
        recall(actor,p,SHARED,key(from,alone?"private":"given"));
        if(!alone)Life.remember(actor,note.host(),GIFT,"saucer."+key(from,"dish"),p,1);
        actor.heal(1);
        actor.level().playSound(null,actor.blockPosition(),SoundEvents.DECORATED_POT_PLACE,SoundSource.NEUTRAL,.44F,.91F);
        if(alone){
            p.sendSystemMessage(words("seconds"));
            return mine("alone");
        }
        return new Page(words(key(from,"thanks")),0,HOME);
    }
    private Page known(int route,Visit v){
        var last=v.cooked().orElseThrow();
        if(route==LAST && !last.told()){
            save(p,seat,v.tell());
            recall(actor,p,RETURN,own("place"));
            return mine(last.count()==2?"double":"single",last.at().getX(),last.at().getZ());
        }
        if(route==FOUR && read(p).supper())return mine("feast");
        var choices=new ArrayList<Choice>();
        if(!last.told())choices.add(option("tell",LAST));
        if(read(p).supper())choices.add(option("all",FOUR));
        choices.add(CARD);
        choices.add(HEAT);
        choices.add(HOME);
        boolean later=day(p)>v.replyDay();
        return new Page(words(later?own(v.privateMeal()?"later":"neighbours"):"seconds"),choices,0);
    }
    Page page(int route,@Nullable Visit note){
        if(note==null)return offer(route);
        if(route==HANDS)return new Page(words(own("hands")),0,option("place",PRACTICE),BACK,HOME);
        if(route==PRACTICE)return new Page(words(own("alt")),0,BACK,HOME);
        if(note.taught()){
            if(route==RECIPE)return new Page(lesson(seat,note),0,HEAT,HOW,BACK,HOME);
            if(route==BOWL)return new Page(words(note.step()==Step.TWO?"second.bowl":"heat.how",Postbag.name(seat.gift)),
                    0,CARD,HOW,BACK,HOME);
        }
        return switch(note.step()){
            case ASKED->begin(note);
            case SEEN->{
                if(route==REPORT)yield report(note);
                var met=note.met().orElseThrow();
                String who=met.kind()==Guest.REHEARSAL?"worker.tale":met.rain()?"shower":"sighting";
                yield new Page(words(own("waiting")),0,option(who,REPORT),HOME);
            }
            case TAUGHT->taught(route,note);
            case CARRY->{
                if(route==WAIT){
                    save(p,seat,note.permit(false));
                    recall(actor,p,CONFIDENCE,own("changed"));
                    yield reply("keep");
                }
                yield new Page(words(own("address"),SaucerPantry.name(seat,note.second())),0,
                    option("reconsider",WAIT),CARD,HEAT,HOME);
            }
            case REPLY->{
                if(route!=REPORT)yield new Page(words(own("knock")),0,option("answer",REPORT),HOME);
                save(p,seat,note.answerBack());
                recall(actor,p,KEPT,own("back"));
                Life.remember(actor,note.answer().orElseThrow(),SHARED,"saucer."+own("reply"),p,0);
                p.sendSystemMessage(words("seconds"));
                yield mine("relief");
            }
            case TWO->known(route,note);
        };
    }
    Page mail(int route,Visit other){
        var from=seat.from();
        if(other.step()!=Step.CARRY){
            return new Page(words(key(from,day(p)>other.replyDay()?"follow":"remember")),0,HOME);
        }
        if(route==BRING)return serve(from,other,false);
        return new Page(words(key(from,"arrive"),SaucerPantry.name(from,other.second())),
            0,option("deliver",BRING),HOME);
    }
}
