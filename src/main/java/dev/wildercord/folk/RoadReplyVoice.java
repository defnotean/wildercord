package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.SealedStory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.RoadReplies.*;
import static dev.wildercord.folk.RoadLetter.Step;

/** A private, paginated exchange. Re-read the guest’s live stamp,
 * branch and companion before every decision. The answer nonce and
 * the mapped route stay inside the existing FolkTalk conversation. */
record RoadReplyVoice(Mob person,ServerPlayer guest) {
    static final int OPEN=10000;
    private static final int FIRST=OPEN+20,WIDTH=32,ROWS=3;
    private enum Pick { READ, TRUST, WRITE, SEAL, KEEP, STAMP, RECEIVE, TELL, FORGET, CONFIRM, RECALL }
    private static final Choice BACK=new Choice(word("folder"),OPEN),POST=new Choice(RoadCompany.text("post"),0);

    private static Choice ask(String label,Pick action,LanternStory story,boolean other){
        return new Choice(word(label),code(action,story,other));
    }
    private static int code(Pick action,LanternStory story,boolean other){
        return FIRST+WIDTH*action.ordinal()+2*story.ordinal()+(other?1:0);
    }
    private static Choice action(String label,Pick pick,RoadLetter letter){
        return ask(label,pick,letter.story(),letter.other());
    }
    private static Page result(String label){return new Page(word(label),0,BACK,POST);}

    void greeting(List<Choice> menu){
        if(menu.size()>=6 || RoadCompany.trip(person)!=null || !mayShow(person,guest)
                || WayHall.involved(person) || RoadCall.wary(person,guest))return;
        String label="open";
        for(var letter:bag(guest).pages()){
            if(letter.claimable(Life.identity(person),now(guest),today(guest))){label="mail";break;}
            if(letter.step()==Step.SEALED && !own(letter,person))label="drop";
            else if(letter.open() && own(letter,person))label="together";
        }
        menu.add(new Choice(word(label),OPEN));
    }

    private boolean visible(RoadLetter draft){
        return own(draft,person) || draft.open() || draft.step()==Step.POSTED;
    }
    /** An unfinished confidence must still be recoverable if the
     * friend is away. The clerk sees neither the subject nor the name. */
    static final class Fold {
        private Fold(){}
        static boolean discreet(RoadLetter draft,boolean owner){
            return !owner && draft.privateWord() && draft.open();
        }
        static Component card(RoadLetter draft,boolean owner){
            return discreet(draft,owner)?Component.translatable("company.wildercord.reply.personal_card"):
                Component.translatable("company.wildercord.reply.card",draft.story().writer,
                    Component.translatable("company.wildercord.reply.step."+RoadTrip.id(draft.step())));
        }
        static Component address(RoadLetter draft){
            var at=draft.doorstep();
            return Component.translatable("company.wildercord.reply.personal_address",at.getX(),at.getZ());
        }
    }
    private Page index(int page){
        var cards=new ArrayList<Choice>();
        var sack=bag(guest);
        boolean available=sack.active()==null && friend(person,guest);
        for(var story:LanternStory.ALL){
            var letter=sack.find(story);
            if(letter!=null){
                if(visible(letter))cards.add(new Choice(
                    Fold.card(letter,own(letter,person)),
                    code(Pick.READ,story,letter.other())));
            }else if(available){
                var seal=SealedStory.read(guest,story);
                if(seal!=null)cards.add(new Choice(Component.literal(story.title),code(Pick.READ,story,seal.other())));
            }
        }
        if(cards.isEmpty())return result("closed");
        int from=page*ROWS;
        if(from<0 || from>=cards.size())return result("changed");
        var choices=new ArrayList<>(cards.subList(from,Math.min(from+ROWS,cards.size())));
        if(from>0)choices.add(new Choice(word("previous"),OPEN+page-1));
        if(from+ROWS<cards.size())choices.add(new Choice(word("next"),OPEN+page+1));
        choices.add(POST);
        return new Page(word(sack.active()==null?"shelf":"drafts",page+1,(cards.size()+ROWS-1)/ROWS),choices,0);
    }

    private Choice plan(RoadLetter letter){
        int next=switch(letter.story()){
            case WHEEL,RAIN,LINE,SILK -> RoadChoices.PATH;
            default -> RoadStories.VISIT;
        };
        return new Choice(word("visit"),next);
    }

    private Page discuss(RoadLetter draft){
        boolean owner=own(draft,person);
        if(!owner && !visible(draft))return result("private");
        var writer=draft.story().writer;
        var worker=draft.job().name(draft.friend());
        var home=draft.doorstep();
        var cancel=action("withdraw",Pick.FORGET,draft);
        if(Fold.discreet(draft,owner))return new Page(Fold.address(draft),0,cancel,BACK,POST);
        if(!owner && (draft.step()==Step.PLANNED || draft.step()==Step.SHARED))
            return new Page(word("address",worker,home.getX(),home.getZ()),0,cancel,BACK,POST);
        return switch(draft.step()){
            case PLANNED -> {
                if(!draft.matches(SealedStory.read(guest,draft.story())))
                    yield new Page(word("different"),0,cancel,BACK,POST);
                yield new Page(word(draft.story().key+".plan"),0,plan(draft),cancel,BACK,POST);
            }
            case SHARED -> {
                var options=new ArrayList<Choice>();
                if(!draft.privateWord())options.add(action("seal",Pick.SEAL,draft));
                options.add(action("keep",Pick.KEEP,draft));
                options.add(BACK);
                options.add(POST);
                yield new Page(word("day",detail(draft),word("thought."+draft.job().id)),options,0);
            }
            case SEALED -> owner?new Page(word("sealed"),0,cancel,BACK,POST)
                    :new Page(word("price",writer,worker),0,action("stamp",Pick.STAMP,draft),cancel,BACK,POST);
            case POSTED -> {
                var mark=draft.sent().orElseThrow();
                if(draft.claimable(Life.identity(person),now(guest),today(guest)))
                    yield new Page(word("delivered",writer),0,action("take",Pick.RECEIVE,draft),BACK,POST);
                if(mark.arrived(now(guest),today(guest)))
                    yield new Page(word("elsewhere",worker,mark.name()),0,BACK,POST);
                yield new Page(word("return",worker,mark.name()),0,BACK,POST);
            }
            case RECEIVED -> new Page(chapter(draft,"answer"),0,
                    action("share",Pick.TELL,draft),action("place",Pick.RECALL,draft),BACK,POST);
            case TOLD -> new Page(chapter(draft,"reaction"),0,action("place",Pick.RECALL,draft),BACK,POST);
            case PRIVATE -> new Page(chapter(draft,"quiet"),0,action("place",Pick.RECALL,draft),BACK,POST);
        };
    }

    private Page first(Pick intent,LanternStory story,boolean other){
        if(!friend(person,guest) || bag(guest).active()!=null)return result("changed");
        var source=SealedStory.read(guest,story);
        if(source==null || source.other()!=other)return result("changed");
        if(intent==Pick.READ)return new Page(word("note",story.writer,story.reply(other)),0,
                ask("trust",Pick.TRUST,story,other),ask("write",Pick.WRITE,story,other),BACK,POST);
        if(intent!=Pick.TRUST && intent!=Pick.WRITE)return result("changed");
        String answer=begin(person,guest,story,intent==Pick.TRUST);
        return answer.equals("agreed")?discuss(bag(guest).find(story)):result(answer);
    }

    Page page(int route){
        if(!freeToTalk(person,guest))return result("busy");
        if(route>=OPEN && route<FIRST)return index(route-OPEN);
        var actions=Pick.values();
        int offset=route-FIRST;
        if(offset<0 || offset/WIDTH>=actions.length || (offset%WIDTH)/2>=LanternStory.ALL.size())
            return result("changed");
        var action=actions[offset/WIDTH];
        var story=LanternStory.ALL.get((offset%WIDTH)/2);
        boolean other=(offset&1)!=0;
        var draft=bag(guest).find(story);
        if(draft==null)return first(action,story,other);
        if(other!=draft.other() || !visible(draft))return result("changed");
        return switch(action){
            case READ -> discuss(draft);
            case SEAL,KEEP -> {
                String answer=finish(person,guest,draft,action==Pick.KEEP);
                if(answer.equals("ours"))yield new Page(chapter(draft,"quiet"),0,BACK,POST);
                yield result(answer);
            }
            case STAMP -> result(post(person,guest,draft));
            case RECEIVE -> {
                String answer=receive(person,guest,draft);
                if(answer.equals("received"))yield new Page(chapter(draft,"answer"),0,BACK,POST);
                yield result(answer);
            }
            case TELL -> {
                String answer=tellFriend(person,guest,draft);
                if(answer.equals("told"))yield new Page(chapter(draft,"reaction"),0,BACK,POST);
                yield result(answer);
            }
            case RECALL -> {
                if(!own(draft,person) || draft.memory().isEmpty())yield result("private");
                var where=draft.memory().get().where();
                yield new Page(word("remember",where.getX(),where.getZ(),detail(draft)),0,BACK,POST);
            }
            case FORGET -> draft.open()?new Page(word("certain"),0,action("yes",Pick.CONFIRM,draft),BACK,POST):
                    result("changed");
            case CONFIRM -> result(withdraw(person,guest,draft));
            default -> result("changed");
        };
    }
}
