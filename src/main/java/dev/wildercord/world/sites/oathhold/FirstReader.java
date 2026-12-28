package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.GlassVoice.*;
import static dev.wildercord.world.sites.oathhold.ReaderCard.*;
import static net.minecraft.commands.Commands.literal;

/** The last name on Merrin's list. LeafVoices keeps the two neighbours'
 * stories independent from the visits to the opposite side of the road. */
public final class FirstReader {
    private FirstReader(){}
    private static final class Data {
        static final AttachmentType<ReaderCard> CARD=AttachmentRegistry.create(Wildercord.id("first_reader"),
            b->b.persistent(SAVE).copyOnDeath().syncWith(WIRE,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static ReaderCard card(Player p){return p==null?BLANK:p.getAttachedOrElse(Data.CARD,BLANK);}
    private static boolean valid(ServerPlayer p,OathholdCitizen actor,FeatherFolk f){
        if(actor.level()!=p.level() || !actor.isAlive() || p.distanceToSqr(actor)>36
                || !p.hasLineOfSight(actor) || !SeventhPane.valid(p))return false;
        var h=WingForge.city(p);
        var q=f.post();
        return h!=null && actor.workplace().equals(h.offset(q.lx(),q.ly(),q.lz()));
    }
    private static FeatherFolk seat(int row){return FeatherFolk.get(11+2*row);}
    private static FeatherFolk seller(int row){return FeatherFolk.get(5+2*row);}
    private static String first(FeatherFolk f){return f.name().split(" ")[0];}
    private static String note(ReaderCard old,int row){
        return switch(old.loan(row)){
            case UNMET->"Ask "+seat(row).name()+" on the bench.";
            case ASKED,RETURNED->"Ask "+seller(row).name()+" for a book for "+first(seat(row))+".";
            case FIRST,SECOND->"Read "+BlueBinding.volume(row).sample(old.loan(row).book()).title()+" to "+seat(row).name()+".";
            case LOVED->first(seat(row))+" kept "+BlueBinding.volume(row).sample(old.favourite(row)).title()+".";
        };
    }
    private static void change(ServerPlayer p,ReaderCard before,ReaderCard after,int row){
        if(before.equals(after))return;
        p.setAttached(Data.CARD,after);
        int xp=after.award(before);
        if(xp>0)p.giveExperiencePoints(xp);
        if(after.bound()){
            var book=BlueBinding.bind(after.ending(),p.getGameProfile().name());
            McEntities.placeItemBackInInventory(p,book);
        }
        String update=after.bound()?BlueBinding.TITLE:after.settled()==3?
            "Three books found. Help Ives at the peacock write the last page.":note(after,row);
        say(p,update+(xp>0?"   +"+xp+" XP":"   /adventurer pages"));
        FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.51F,after.bound()?1.941F:.79F+.219F*after.settled());
    }
    private static boolean atCounter(FeatherFolk f){return f.id()==5 || f.id()==7 || f.id()==9;}
    private record Turn(Page page,ReaderCard after){}
    static Page talk(ServerPlayer p,OathholdCitizen actor,int n,VisitorBook b){
        var f=actor.atFairDesk();
        var old=card(p);
        if((n>=4 || n==1 && f.seated()) && !valid(p,actor,f))
            return n==1?LeafVoices.scene(f,n,b):next("Let's talk when we can hear each other.",0);
        var turn=leaf(old,f,n,b);
        change(p,old,turn.after,f.row());
        return turn.page;
    }
    static Page menu(ReaderCard old,FeatherFolk f,int n,VisitorBook b){return leaf(old,f,n,b).page;}
    private static Turn leaf(ReaderCard old,FeatherFolk f,int n,VisitorBook b){
        int r=f.row();
        var base=LeafVoices.scene(f,n,b);
        if(n==1 && f.seated())return new Turn(base,old.ask(r));
        if(n<4){
            if(n!=0)return new Turn(base,old);
            String line=null;
            if(f.id()==1)line=old.bound()?"What did your mother say?":
                old.settled()==3?"I have your last page.":"Who's on your mother's list?";
            if(f.id()==2)line=old.bound()?"Did you like the book?":"Can I help with the list?";
            if(atCounter(f) && old.loan(r)!=Loan.UNMET)line="A book for "+first(seat(r))+"?";
            if(f.seated() && old.loan(r)!=Loan.UNMET)line=old.loan(r).book()>0?
                "Read "+BlueBinding.volume(r).sample(old.loan(r).book()).title()+".":
                old.loan(r)==Loan.LOVED?"How's the book?":"Who sells that kind of book?";
            if(line==null)return new Turn(base,old);
            var list=new ArrayList<>(base.menu());
            list.add(ask(line,4));
            return new Turn(new Page(base.words(),list,base.remember()),old);
        }
        int mark=b.find(LeafVoices.key(f.id()))|1;
        if(f.id()==1 || f.id()==2)return last(old,f,n,mark);
        if(!atCounter(f) && !f.seated())return new Turn(base,old);
        var loan=old.loan(r);
        var v=BlueBinding.volume(r);
        if(loan==Loan.LOVED)return new Turn(next(f.seated()?v.again():v.thanks(),mark),old);
        if(f.seated()){
            if(loan.book()==0)return new Turn(next(seller(r).name()+" sells them, right across from me. "+v.request(),mark),old);
            if(n==9){
                var result=old.recite(r);
                var reply=result.loan(r)==Loan.LOVED?v.yes():v.no();
                return new Turn(next(reply,mark),result);
            }
            var s=v.sample(loan.book());
            return new Turn(new Page(Component.literal(s.title()+"\n"+s.page()),mark,
                ask("Read it aloud.",9),ask("Save my place.",0)),old);
        }
        if(!loan.choose())return new Turn(next(note(old,r),mark),old);
        if(n==5 || n==6){
            var s=v.sample(n-4);
            return new Turn(new Page(Component.literal(s.title()+"\n"+s.page()),mark,
                ask("I'll take it across.",n+2),ask("Open the other one.",11-n),ask("Set it down.",0)),old);
        }
        if(n==7 || n==8)return new Turn(next("Read the first page out loud. You'll know by the end of it.",mark),old.choose(r,n-6));
        return new Turn(new Page(Component.literal(first(seat(r))+" says, “"+v.request()+"” Try the first page of either."),mark,
            ask(v.a().title(),5),ask(v.b().title(),6),ask("I'll come back.",0)),old);
    }
    private static Turn last(ReaderCard old,FeatherFolk f,int n,int mark){
        if(old.bound()){
            boolean moon=old.ending()==Ending.BUTTON;
            return new Turn(next(f.id()==1?(moon?
                "She wanted to know whether I'd left her a needle big enough. I've put the whole fair to work on it.":
                "She took us up the hill in reverse. Said she wanted the bird to see where we'd been."):(moon?
                "He remembered. I'd been saving him that button. Now I've got to go and borrow a ladder.":
                "He left out the bit where I backed us into a pear tree. We had pie all week."),mark),old);
        }
        if(f.id()==2)return new Turn(next(old.settled()==3?
            "I'd like him to read me the last page first, just this once. Ives is by the wheel. Tell him how you'd end it.":
            "Ives is the last name. Find books for the three people on the benches. Start by asking what they like. And bring him their stories.",mark),old);
        if(old.settled()!=3)return new Turn(next(old.settled()==0?
            "Me. I've got the start of a book. Would you find a middle? Ask the readers on the three benches what they like, then try the stalls across the road.":
            "That's "+old.settled()+" of the three. "+note(old,missing(old))+" I'm trying to get the last page to come out right.",mark),old);
        if(n==10 || n==11){
            var result=old.bind(n==10?Ending.BUTTON:Ending.WHEELS);
            return new Turn(next(BlueBinding.last(result.ending()),mark),result);
        }
        return new Turn(new Page(Component.literal("She'll ask me to read it twice. Should I tell her how the moon got loose, or what happened the day we took the wheels off the fair?"),mark,
            ask("Sew the moon back on.",10),ask("Give her the reins.",11),ask("Let me think.",0)),old);
    }
    private static int missing(ReaderCard c){
        for(int r=0;r<3;r++)if(c.loan(r)!=Loan.LOVED)return r;
        return -1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("pages").executes(c->{
            var p=c.getSource().getPlayerOrException();
            var card=card(p);
            var h=WingForge.city(p);
            say(p,"Feather Fair   ·   "+card.settled()+" / 3   ·   "+(card.bound()?BlueBinding.TITLE:"The last name"));
            for(int r=0;r<3;r++){
                var loan=card.loan(r);
                var q=(loan.choose()?seller(r):seat(r)).post();
                say(p,note(card,r)+(loan==Loan.LOVED || h==null?"":"   "+h.offset(q.lx(),q.ly(),q.lz()).toShortString()));
            }
            if(card.settled()==3 && !card.bound())say(p,"Choose a last page with Ives Page."+(h==null?"":"   "+h.offset(483,1,-256).toShortString()));
            return 1;
        });
    }
}
