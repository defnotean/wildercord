package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.GroundDay.*;
import static dev.wildercord.world.sites.oathhold.GroundEnd.*;

/** Willow decides what she can do. The player can volunteer a
 * memory of Hedda, but the company cannot read a private letter. */
final class GroundTalk {
    private GroundTalk(){}
    private static final int ASK=20, STAND=21, KEEP=22, GIVE=23, HUSH=24, GO=25, PRESS=26,
        RING=27, COAT=28, APOLOGISE=29, VISIT=30;
    static Component line(String key){return Component.translatable("dialogue.wildercord.ground."+key);}
    static Component voice(String k){return line("voice."+k.replace('/','.'));}
    private static Choice choice(String key,int route){return new Choice(line("ask."+key),route);}
    private static Choice back(){return choice("back",0);}
    private static Page answer(String line){return new Page(line(line),1,back());}
    private static Page privateLine(OathholdCitizen a,ServerPlayer p,String key,Choice... choices){
        whisper(a,p,key);
        return new Page(voice(key),1,choices);
    }
    private static Page point(GroundDay d,long sky,boolean commit){
        boolean today=sky>=d.tomorrow();
        var where=gold(d.city()).above();
        Component words=Component.translatable("dialogue.wildercord.ground."+(today?"stand_today":"stand"),where.getX(),where.getY(),where.getZ());
        return commit?new Page(words,1,choice(today?"yes_today":"yes",KEEP),choice("back_to_me",ASK),back()):
            new Page(words,1,back());
    }
    private static boolean scarlet(ServerPlayer p){
        var item=new ItemStack(Items.DYE.red());
        var bag=p.getInventory();
        for(int i=0;i<bag.getNonEquipmentItems().size();i++){
            var held=bag.getItem(i);
            if(!held.isEmpty() && ItemStack.isSameItemSameComponents(held,item)){
                return !bag.removeItem(i,1).isEmpty();
            }
        }
        return false;
    }
    private static Page menu(ServerPlayer p){
        var choices=new ArrayList<Choice>();
        choices.add(choice("stand",STAND));
        choices.add(choice("scarlet",GIVE));
        choices.add(choice("hush",HUSH));
        choices.add(choice("lead",GO));
        var letter=SealedStory.read(p,LanternStory.WHEEL);
        if(letter!=null)choices.add(letter.other()?choice("bell",RING):choice("sleeve",COAT));
        choices.add(back());
        return new Page(line("wait"),List.copyOf(choices),1);
    }

    static Page offer(OathholdCitizen a,ServerPlayer p,int n,Page usual){
        close(a,p);
        if(n!=0 && n<ASK)return usual;
        var d=read(a);
        if(d==null || d.turn()<4 || !ChorusVoice.atShow(a,p))return n==0?usual:answer("later");
        long sky=p.level().getOverworldClockTime(),now=p.level().getGameTime();
        boolean silk=a.chorus().id()==GroundDance.WILLOW;
        boolean mine=d.owns(p.getUUID());
        if(d.choice()==QUIET && !mine)return n==0?usual:answer("later");
        if(n==0){
            String key=mine && d.confidence()==STALLED?"hurt":mine && d.pledge()==WAIT?"gold":
                d.confidence()==LEADING?"end":"ask";
            var choices=new ArrayList<>(usual.menu());
            if(choices.size()<6)choices.add(choice(key,ASK));
            return new Page(usual.words(),List.copyOf(choices),usual.remember());
        }
        if(n==ASK){
            if(d.open(sky))return silk?menu(p):answer("ask_her");
            if(d.confidence()==STALLED){
                if(!mine || !silk)return answer("space");
                if(d.sorry())return answer("tomorrow");
                return new Page(line(d.pledge()==MISSED?"miss":"pressure"),1,choice("sorry",APOLOGISE),back());
            }
            if(d.confidence()==LEARNING){
                if(!silk)return answer(d.choice()==RED?"june_red":"june");
                if(!mine)return answer("practice");
                return answer(d.strained()?"hers":d.pledge()==HELD?"held":d.choice()==RED?"red":"practice");
            }
            if(d.confidence()==LEADING){
                if(!silk)return privateLine(a,p,"june/following",back());
                if(mine && d.choice()==QUIET)return privateLine(a,p,"willow/secret",choice("dawn",VISIT),back());
                if(!mine)return answer("finished");
                return answer(switch(d.choice()){
                    case ANCHOR->d.pledge()==HELD?"stood":d.sorry()?"new":"alone";
                    case RED->"colour";
                    case CHIME->"chime";
                    case SLEEVE->"cuff";
                    case PUSH->d.sorry()?"new":"alone";
                    default->"finished";
                });
            }
            if(mine && d.pledge()==WAIT)return point(d,sky,false);
            return answer(mine && d.pledge()==MISSED?"missed":sky>=d.tomorrow()?"soon":"evening");
        }
        if(n==VISIT && silk && mine && d.choice()==QUIET && d.confidence()==LEADING)return answer("dawn");
        if(n==APOLOGISE && silk){
            var repaired=d.apology(p.getUUID());
            if(repaired==d)return answer("later");
            write(p.level(),repaired);
            Life.remember(a,p,Event.APOLOGY,"lists/not_ready");
            Life.remember(p,a,Event.APOLOGY,"lists/not_ready");
            return privateLine(a,p,"willow/apology",back());
        }
        if(!silk || !d.open(sky))return answer("later");
        if(n==STAND)return point(d,sky,true);
        if(n==GO)return new Page(line("rush"),1,choice("go",PRESS),choice("back_to_me",ASK),back());
        int route=switch(n){
            case KEEP->ANCHOR;
            case GIVE->RED;
            case HUSH->QUIET;
            case PRESS->PUSH;
            case RING->CHIME;
            case COAT->SLEEVE;
            default->OPEN;
        };
        if(route==SLEEVE || route==CHIME){
            var letter=SealedStory.read(p,LanternStory.WHEEL);
            if(letter==null || letter.other()!=(route==CHIME))return answer("later");
        }
        var next=d.choose(route,p.getUUID(),sky,now);
        if(next==d || !Knock.peaceful(a) || !Knock.peaceful(p))return answer("later");
        if(route==RED && !scarlet(p))return new Page(line("dye"),1,choice("back_to_me",ASK),back());
        write(p.level(),next);
        Utterance.stop(a);
        var june=who(p.level(),d,false);
        if(together(a,june))Utterance.stop(june);
        var kind=switch(route){
            case ANCHOR->Event.PROMISE;
            case RED->Event.GIFT;
            case PUSH->Event.REFUSED;
            default->Event.CONFIDENCE;
        };
        Life.remember(a,p.getUUID(),kind,"lists/gold_stud",null,route==RED?1:0);
        Life.remember(p,a,kind,"lists/gold_stud");
        if(route==ANCHOR)return point(next,sky,false);
        return answer(switch(route){
            case RED->"paint";
            case PUSH->"reluctant";
            case QUIET->"trust";
            case SLEEVE->"hand";
            default->"bell";
        });
    }
}
