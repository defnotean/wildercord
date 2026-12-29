package dev.wildercord.world.sites.oathhold;

import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.Meals;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.NamedTurn;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.world.sites.oathhold.Lane.Use;
import dev.wildercord.world.sites.oathhold.SupperBook.Seat;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** The feather and satchel open a conversation alongside the normal
 * trade. Offers belong to a specific visit. Check the person, goods and
 * day again when the chosen reply comes back from the client. */
public record WindowVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    private static final int START=0,PAST=1,ASK=2,ONE=3,TWO=4,PIN=5,GIVE=6,FORGET=7,
        SHARE=8,RECALL=9,ROUTE=10,CANCEL=11,WORK=12,JOB=13,GIFT=15;
    private Use work(){return SupperBook.work(resident.errand());}
    private static Choice say(String line,int next){return new Choice(Component.literal(line),next);}
    private static final Choice BACK=say("Something else",START);
    private static Page tell(String line,Choice... choices){return new Page(Component.literal(line),0,choices);}
    @Override public String key(){return "neighbour/"+resident.getUUID();}
    @Override public Component place(){return Component.literal(LaneTrade.at(work()).sign());}
    @Override public Page page(int route,VisitorBook history){return tell(Pavement.hello(resident)+" "+Pavement.past(resident,false));}
    @Override public boolean admits(ServerPlayer p){
        var call=WindowCall.of(resident);
        return resident.willing(p) && (call==null || call.admits(p,resident));
    }
    @Override public long context(){
        var call=WindowCall.of(resident);
        return call==null?WindowOrder.of(resident).hashCode():call.context();
    }
    @Override public void listen(ServerPlayer visitor,boolean first,boolean done){
        var call=WindowCall.of(resident);
        if(call==null)resident.listenAtWindow(visitor,first,done);
        else if(done)call.leave(visitor,resident);
    }
    private String food(Use trade){
        return switch(trade){
            case ANVILS->"miners_hash";
            case COOPERS->"hearty_stew";
            case COPPERSMITHS->"mutton_pottage";
            case LOCKS->"hunters_skewer";
            case BOOKBINDERS->"scholars_tea";
            case HERBS->"forager_soup";
            case GLOBES->"glowberry_broth";
            case DRAUGHTS->"wanderers_stew";
            case RUGS->"pumpkin_porridge";
            case SPICES->"emberroot_curry";
            case BAKERS->"sweetberry_tart";
            case SILKS->"honeyed_ham";
            case NETS->"fishers_bouillabaisse";
            case TACKLE->"frostfin_soup";
            case SALMON->"salmon_chowder";
            case STEVEDORES->"ruby_borscht";
        };
    }
    private boolean here(Seat s){return s!=null && s.person().equals(resident.getUUID()) && s.craft()==work();}
    private static String token(Seat s){return LaneTrade.at(s.tale().need()).goods().getDefaultInstance().getHoverName().getString();}
    private static String present(TableStory.Ending route){
        var prize=route.gift();
        return prize.getCount()+" × "+prize.getHoverName().getString();
    }

    private Page plan(Seat seat){
        String next=here(seat)?"I'll be here. Speak to me again with your feather or satchel.":
            "That's across town. Return it to the person who asked.";
        return tell("Bring "+seat.supply()+". "+next+"\n"+seat.delivery()+"\n/adventurer supper will keep the address.",
            say("Let someone else go",FORGET),BACK);
    }
    private Page finish(ServerPlayer p,SupperBook book,Seat seat){
        if(!here(seat))return tell("I think you've got me mixed up with someone else.",BACK);
        if(p.isCreative())return tell("Bring that back in Survival. I want the real thing.",BACK);
        var want=new ItemStack(LaneTrade.at(seat.tale().need()).goods());
        var bag=p.getInventory();
        int slot=-1;
        for(int i=0;i<36;i++){
            var held=bag.getItem(i);
            if(!held.isEmpty() && ItemStack.isSameItemSameComponents(held,want)){slot=i;break;}
        }
        if(slot<0)return tell("I'd like a plain "+token(seat)+". Keep anything named, worn or enchanted.\n"+seat.supply(),BACK);
        var next=book.returnTo(resident.getUUID(),work());
        if(next==book)return tell("You've done enough already.",BACK);
        var ending=seat.tale().ending(seat.second());
        bag.removeItem(slot,1);
        next.keep(p);
        p.giveExperiencePoints(next.count(work().ward())==4?110:34);
        McEntities.placeItemBackInInventory(p,ending.gift());
        p.level().playSound(null,resident.blockPosition(),SoundEvents.VILLAGER_YES,SoundSource.NEUTRAL,.7F,1.13F);
        return tell(ending.news()+"\nFor you, "+present(ending)+". You've a place with us for supper. Bring your appetite.",
            say("Stay for supper",SHARE),BACK);
    }
    private Page dinner(ServerPlayer p,SupperBook book,Seat host){
        if(host==null || p.isCreative())return tell("We're still setting the table.",BACK);
        long day=Math.floorDiv(p.level().getServer().overworld().getOverworldClockTime(),24000);
        var next=book.eat(work(),day);
        if(next==book)return tell("You've already eaten in this ward today. I'll save some for you tomorrow.",BACK);
        int n=book.count(work().ward());
        var dish=new ItemStack(Meals.MEALS.get(food(work())),n==4?2:1);
        next.keep(p);
        p.getFoodData().eat(5+n,.84F);
        String name=dish.getHoverName().getString();
        McEntities.placeItemBackInInventory(p,dish);
        p.level().playSound(null,resident.blockPosition(),SoundEvents.VILLAGER_CELEBRATE,SoundSource.NEUTRAL,.7F,1.17F);
        return tell((here(host)?"Sit beside me. ":host.name()+" asked us to leave you a chair. ")+
            "There's bread on the board. I've packed "+(n==4?"two helpings":"a helping")+" of "+name+
            " for your journey.\n"+n+" of 4 tables here. Come back tomorrow.",BACK);
    }

    private Page orders(ServerPlayer p,int route){
        var jobs=WindowOrder.of(resident);
        if(jobs.isEmpty())return tell("We're between orders.",BACK);
        if(route==WORK && jobs.size()>1)return tell("Which window?",
            say(jobs.getFirst().address(),JOB),say(jobs.getLast().address(),JOB+1),BACK);
        boolean collect=route>=GIFT;
        int n=route==WORK?0:route-(collect?GIFT:JOB);
        if(n<0 || n>=jobs.size())return tell("Which window did you mean?",BACK);
        var job=jobs.get(n);
        long today=WindowOrder.day(p.level().getOverworldClockTime());
        boolean guest=job.visitor().equals(resident.getUUID());
        boolean known=job.helped(p.getUUID());
        var plan=job.plan();
        String where=job.address();
        String name=guest?job.makerName():job.visitorName();
        if(collect){
            if(job.give(resident,p,today))return tell("There. I kept my word. "+plan.title()+".",BACK);
            return tell("I can't put that in your hands just now.",BACK);
        }
        if(job.stage()==WindowOrder.WAITING){
            long wait=job.due()-today;
            String time=wait>1?"in "+wait+" days":wait==1?"tomorrow":"next time we both get there";
            String opening=!known?"":job.pushed()?"We're sorting this out on our own. ":
                "We went with your idea. "+(guest?plan.agree():plan.promise())+" ";
            return tell(opening+"I'm meeting "+name+" "+time+".\n"+where,BACK);
        }
        if(job.stage()==WindowOrder.GIVEN){
            long left=job.week()-today;
            String when=left>1?"in "+left+" days":left==1?"tomorrow":"next time we meet";
            return tell((guest?"I took the parcel from ":"I gave the parcel to ")+name+
                ". We'll compare notes "+when+".\n"+where,BACK);
        }
        if(!known)return tell("That's settled. "+name+" and I have a good story about it.\n"+where,BACK);
        var type=resident.getType();
        String buyer=job.visitorName(),maker=job.makerName();
        var one=NamedTurn.line(type,job.visitor(),buyer,buyer,plan.later().one());
        var two=NamedTurn.line(type,job.maker(),maker,maker,plan.later().two());
        var three=NamedTurn.line(type,job.visitor(),buyer,buyer,plan.later().three());
        var four=NamedTurn.line(type,job.maker(),maker,maker,plan.later().four());
        if(job.pushed())return new Page(NamedTurn.join(Component.literal(
            "We did it together in the end. Next time, let us talk it through."),one,two,three,four),0,BACK);
        if(job.redeemable(resident.getUUID(),p.getUUID()))
            return new Page(NamedTurn.join(one,two,three,four,Component.literal("I've kept something for you.")),
                0,say("Take the sample · "+plan.title(),GIFT+n),BACK);
        var last=Component.literal(guest?"How's that sample holding up?":name+" kept the sample. Ask them about it.");
        return new Page(NamedTurn.join(one,two,three,four,last),0,BACK);
    }

    private Page greeting(SupperBook book,VisitorBook memory){
        var choices=new ArrayList<Choice>();
        String line;
        var host=book.host(work());
        var promise=book.promise().orElse(null);
        if(host!=null){
            choices.add(say("Stay for supper",SHARE));
            if(here(host)){
                line=host.tale().ending(host.second()).later();
                choices.add(say("Tell that story again",RECALL));
            }else line="I know who you are. "+host.name()+" saved you a seat at our table.";
        }else if(here(promise)){
            line="You've come back. Did you bring it? A plain "+token(promise)+" from "+LaneTrade.at(promise.tale().need()).sign()+" will do.";
            choices.add(say("Give 1 × "+token(promise),GIVE));
        }else{
            line=Pavement.hello(resident);
            if(promise==null)choices.add(say("Can I lend a hand?",ASK));
        }
        choices.add(say(memory.find(key())==1?"What happened next?":"Tell me about yourself",PAST));
        if(promise!=null)choices.add(say("My promise",PIN));
        choices.add(say("Where do you work?",ROUTE));
        if(!WindowOrder.of(resident).isEmpty())choices.add(say("How did the window job turn out?",WORK));
        return new Page(Component.literal(line),choices,0);
    }
    @Override public Page page(ServerPlayer p,int route,VisitorBook memory){
        if(!resident.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))
            return tell("The Watch has asked me to close up. You'll have to come back.");
        var call=WindowCall.of(resident);
        if(call!=null){
            if(route==WindowCall.ORDINARY)call.end();
            else return call.page(p,resident,route);
        }
        if(route>=WORK && route<GIFT+2)return orders(p,route);
        var book=SupperBook.of(p);
        var invite=book.promise().orElse(null);
        var tale=TableStory.of(work());
        if(route==PAST){
            boolean again=memory.find(key())==1;
            return new Page(Component.literal(Pavement.past(resident,again)),again?2:1,
                say(again?"From the beginning":"Go on",PAST),BACK);
        }
        if(route==ROUTE){
            var h=SupperBook.offer(resident,false);
            var trip=resident.errand();
            String doors="";
            for(var l:trip.shops())doors+="\n"+LaneTrade.at(l.trade()).sign()+" "+
                SupperBook.address(trip.spot(h.home(),l,1,0));
            return tell("I start from "+SupperBook.address(h.home())+". These are my stops. Find the coloured awning or the little green price plate."+doors,BACK);
        }
        if(route==RECALL){
            var seat=book.host(work());
            if(here(seat))return tell(seat.tale().ending(seat.second()).news(),BACK);
        }
        if(route==PIN && invite!=null)return plan(invite);
        if(route==FORGET && invite!=null)return tell("Give up the errand for "+invite.name()+"? You can always ask again. Nothing will leave your pack.",
            say("Give it up",CANCEL),say("Keep my word",START));
        if(route==CANCEL && invite!=null){
            book.decline().keep(p);
            return tell("I'll pass the word along.",BACK);
        }
        if(route==SHARE)return dinner(p,book,book.host(work()));
        if(route==GIVE)return finish(p,book,invite);
        if(invite==null && book.host(work())==null){
            if(route==ASK){
                var receipt=SupperBook.offer(resident,false);
                return tell(tale.question()+"\nI'll need "+receipt.supply()+".",
                    say(tale.first().answer(),ONE),say(tale.second().answer(),TWO),BACK);
            }
            if(route==ONE || route==TWO){
                var h=SupperBook.offer(resident,route==TWO);
                var next=book.accept(h);
                if(next!=book){
                    next.keep(p);
                    return plan(h);
                }
            }
        }
        return greeting(book,memory);
    }
}
