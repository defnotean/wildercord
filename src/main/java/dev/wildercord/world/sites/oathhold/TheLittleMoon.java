package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament.Trait;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.MoonLine.*;

/** Persistent knowledge belongs to each performer. A passing witness
 * learns the story she hears, never the visitor's private arrangement. */
final class TheLittleMoon {
    static final Mummer KAVI=Mummer.of(-1,2), ELVA=Mummer.of(-1,3);
    static final int SEE=41,SUGGEST=42,PIN=43,PLAIT=44,PLEDGE=45,SUPPLY=46,
        MEND=47,BOOTS=48,STEPS=49,TUTOR=50,MEAL=51,ASK_FIRST=52;
    static final String DEAL="blue wool for the little moon", LATE="no blue wool at noon",
        DISCOVERY="a half moon caught in the wedding cuff", CUT="the unsteady hand that cut the little moon",
        AGAIN="one more turn for the man who marked the scale";
    private final OathholdCitizen actor;
    private @Nullable MoonStitch scale;
    private boolean found,lesson;
    TheLittleMoon(OathholdCitizen actor){this.actor=actor;}
    static boolean cast(@Nullable Mummer f){return f==KAVI || f==ELVA || f==DancersBow.REMI;}
    @Nullable MoonStitch scale(){return scale;}
    boolean lesson(){return lesson;}
    void load(ValueInput in){
        if(actor.company==ELVA)in.read("GorseMoon",MoonStitch.CODEC)
            .filter(MoonStitch::valid).ifPresent(this::stitch);
        if(actor.company==KAVI)found=in.getBooleanOr("WeddingCuff",false);
        if(actor.company==DancersBow.REMI)lesson=in.getBooleanOr("LastTurn",false);
    }
    void save(ValueOutput out){
        if(actor.company==ELVA && scale!=null)out.store("GorseMoon",MoonStitch.CODEC,scale);
        if(actor.company==KAVI && found)out.putBoolean("WeddingCuff",true);
        if(actor.company==DancersBow.REMI && lesson)out.putBoolean("LastTurn",true);
    }
    private long clock(){return actor.level().getOverworldClockTime();}
    private void stitch(MoonStitch value){
        scale=value;
        actor.showScale(resting());
    }
    int resting(){
        return scale==null?0:scale.wear()!=0?scale.wear():CuffStep.mark(true,-1);
    }
    long context(){
        if(scale!=null)return 64+scale.plan()+8*scale.wear();
        return found?48:lesson?49:0;
    }
    void settle(){
        var last=scale;
        if(last==null || last.wear()!=0)return;
        // Only the owner can finish the work. No visits, trades or
        // social exchanges are simulated in an unloaded chunk.
        long now=clock();
        if(!last.due(now))return;
        var next=last.settle(now,Life.trait(actor,Trait.PLAYFULNESS),Life.trait(actor,Trait.CAUTION));
        if(next==last)return;
        stitch(next);
        if(next.plan()==MoonStitch.MISSED)
            Life.remember(actor,next.guest(),FORGOT,LATE,null,0);
    }
    void recognise(OathholdCitizen kavi){
        if(scale!=null || actor.company!=ELVA || kavi.company!=KAVI)return;
        stitch(MoonStitch.foundBy(Life.identity(kavi),clock()));
        kavi.day().stage().moon().found=true;
        Life.remember(kavi,actor,SHARED,DISCOVERY);
        Life.remember(actor,kavi,HELP,DISCOVERY);
    }
    void confession(OathholdCitizen kavi,OathholdCitizen remi){
        if(scale==null || !scale.finder().equals(Life.identity(kavi)) || !scale.cutter().equals(LifeHistory.NONE))return;
        stitch(scale.toldBy(Life.identity(remi)));
        remi.day().stage().moon().lesson=true;
        Life.remember(actor,Life.identity(remi),CONFIDENCE,CUT,kavi,0);
        Life.remember(remi,Life.identity(actor),SHARED,CUT,kavi,0);
        Life.remember(kavi,Life.identity(remi),SHARED,CUT,actor,0);
    }
    void finish(OathholdCitizen kavi,@Nullable OathholdCitizen remi){
        if(scale==null)return;
        var next=scale.show(Life.identity(kavi));
        if(next==scale)return;
        stitch(next);
        Life.remember(actor,kavi,SHARED,AGAIN);
        Life.remember(kavi,actor,RETURN,AGAIN);
        if(remi==null || !scale.cutter().equals(Life.identity(remi)))return;
        Life.remember(remi,Life.identity(actor),RETURN,AGAIN,kavi,0);
        Life.remember(actor,Life.identity(remi),SHARED,AGAIN,kavi,0);
    }

    private static Page extra(Page base,String request,int route,boolean first){
        var rows=new ArrayList<>(base.menu());
        if(first)rows.addFirst(ask(request,route));else rows.add(ask(request,route));
        return new Page(base.words(),List.copyOf(rows),base.remember());
    }
    Page visit(ServerPlayer p,Page base,boolean known){
        if(actor.company==DancersBow.REMI)return lesson?extra(base,"Who taught you that turn?",TUTOR,false):base;
        if(actor.company==KAVI){
            var reply=(known?WHITE:BIRD).over(base);
            if(!found)return reply;
            return extra(extra(reply,"Did you know her dad?",BOOTS,true),"May I see the scale?",ASK_FIRST,false);
        }
        if(actor.company!=ELVA)return base;
        settle();
        Page ordinary=(known?FOUR:GOLD).over(base);
        var saved=scale;
        if(saved==null)return ordinary;
        if(saved.wear()==0 && saved.plan()==MoonStitch.OPEN && actor.day().stage().turn()!=null)
            return extra(LET.over(ordinary),"May I make a suggestion?",SUGGEST,true);
        if(saved.personal(p.getUUID())){
            if(saved.plan()==MoonStitch.MISSED)return extra(AWAY.over(ordinary),"I'm sorry I left you waiting.",MEND,true);
            if(saved.plan()==MoonStitch.PROMISE)return extra(DUE.over(ordinary),"Hand over one plain blue wool.",SUPPLY,true);
            if(saved.wear()==MoonStitch.BLUE)ordinary=WIND.over(ordinary);
        }
        return extra(ordinary,saved.wear()!=0?"Where did the little moon end up?":"May I see the scale?",SEE,true);
    }
    Page answer(ServerPlayer p,int route){
        if(!actor.willing(p) || !actor.day().stage().working() || !Knock.peaceful(p)
                || p.isSpectator() || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))
            return next("I need to catch up. Find me when we stop.",0);
        if(actor.company==KAVI){
            if(route==1)return BANDAGE.say(ask("What did you save?",STEPS));
            if(route==STEPS)return WHITE.say();
            if(route==BOOTS && found)return BOOKS.say(ask("Was he trying to annoy you?",MEAL));
            if(route==MEAL && found)return DANCE.say();
            return WAIT.say();
        }
        if(actor.company==DancersBow.REMI && lesson){
            return route==TUTOR?LESSON.say(ask("How long did that take?",MEAL)):SUPPER.say();
        }
        if(actor.company!=ELVA)return next("A moment, please.",0);
        if(route==1)return WALL.say();
        settle();
        var old=scale;
        if(old==null)return MINE.say();
        var who=p.getUUID();
        if(route==MEND){
            var repaired=old.apologise(who);
            if(repaired==old)return MINE.say();
            stitch(repaired);
            Life.remember(actor,p,APOLOGY,LATE);
            Life.remember(p,actor,REPAIR,LATE);
            return PEACE.say(ask("Show me.",SEE));
        }
        if(old.wear()!=0)return display(old.wear()).say();
        if(route==SUPPLY){
            var paid=old.paid(who,clock());
            if(paid==old)return MINE.say();
            if(!wool(p))return ONLY.say();
            stitch(paid);
            Life.remember(actor,Life.identity(p),KEPT,DEAL,null,1);
            Life.remember(p,actor,GIFT,DEAL);
            return DYE.say();
        }
        if(old.plan()!=MoonStitch.OPEN)return old.personal(who)?READY.say():MINE.say();
        if(route==SEE)return LET.say(ask("Where will you put it?",SUGGEST),ask("Thank you.",0));
        if(route==SUGGEST)return WHERE.say(ask("Pin it to your sleeve.",PIN),ask("Wear it in your hair.",PLAIT),
            ask("I'll bring one blue wool for a ribbon by noon tomorrow.",PLEDGE),
            ask("I’ll leave that up to you.",0));
        if(route<PIN || route>PLEDGE)return MINE.say();
        var agreed=old.offer(who,route-PIN+1,clock());
        if(agreed==old)return MINE.say();
        stitch(agreed);
        if(route==PLEDGE){
            Life.remember(actor,p,PROMISE,DEAL);
            Life.remember(p,actor,PROMISE,DEAL);
            return POOL.say(ask("I have it with me. Give one blue wool.",SUPPLY),ask("See you tomorrow.",0));
        }
        var idea=route==PIN?"a flash of gold on the sleeve":"a scale braided into her hair";
        Life.remember(actor,p,HELP,idea);
        Life.remember(p,actor,SHARED,idea);
        return (route==PIN?WRIST:BRAID).say();
    }
    static MoonLine display(int wear){
        return switch(wear){
            case MoonStitch.SLEEVE->SLEEVE;
            case MoonStitch.BRAID->HAIR;
            case MoonStitch.BLUE->BLUE;
            default->throw new IllegalArgumentException("unmade");
        };
    }
    static boolean plain(ItemStack item){
        return !item.isEmpty() && ItemStack.isSameItemSameComponents(item,new ItemStack(Items.WOOL.blue()));
    }
    private static boolean wool(ServerPlayer p){
        var bag=p.getInventory();
        for(int i=0;i<36;i++){
            var wool=bag.getItem(i);
            if(!plain(wool))continue;
            wool.shrink(1);bag.setChanged();
            return true;
        }
        return false;
    }
}
