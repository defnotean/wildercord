package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static dev.wildercord.world.sites.oathhold.NavePage.*;
import static dev.wildercord.world.sites.oathhold.NaveRelay.ASK_ALL;
import static dev.wildercord.world.sites.oathhold.NaveRelay.ASK_NAME;
import static dev.wildercord.world.sites.oathhold.NaveStory.Line.*;

/** Leave every garden and moth option at its normal address. A regular
 * visitor may ask about the new marker. Only the confidant can ask the
 * singer how they feel about the change. */
final class NaveInvite {
    private NaveInvite(){}
    private static final int ASK=31,BACK=32,LEAVE=33,TRY=34,YES=37,NOTICE=40,REMEMBER=41;
    private static Choice ask(String label,int route){return new Choice(Component.literal(label),route);}
    private static final Choice EXIT=ask("I'll leave you to it.",LEAVE);
    private static final Choice RETURN=ask("Back to the gardens.",FolkTalk.INTRO);
    private static Page reply(String words,Choice... options){return new Page(Component.literal(words),0,options);}
    static boolean known(OathholdCitizen singer,ServerPlayer p){
        var trust=confidence(singer);
        return trust!=null && trust.belongs(p.getUUID());
    }
    static long context(OathholdCitizen a){
        var talk=visit(a);
        return talk==null?0:talk.context();
    }
    static void listen(OathholdCitizen a,ServerPlayer p,boolean first,boolean done){
        var talk=visit(a);
        if(done){
            NaveSpeech.close(a,p);
            if(talk!=null && a==talk.partner)talk.leave(p);
        }
        if(talk==null)a.listenAtWindow(p,first,done);
    }
    private static Page menu(NaveStory story,boolean denied){
        var reader=story.shortName(READER);
        String words=denied?"Please don't put my name on this.":story.text(SECRET);
        var all=ask("Ask for a change for everyone. No names.",TRY+ASK_ALL);
        if(denied)return reply(words,all,EXIT);
        return reply(words,all,ask("May "+reader+" know your name? I'll keep the rest private.",TRY+ASK_NAME),EXIT);
    }
    static Page offer(OathholdCitizen a,ServerPlayer p,int n,Page usual){
        var f=a.lamplighter();
        if(!f.nave() || n!=FolkTalk.INTRO && n<ASK)return usual;
        var relay=visit(a);
        boolean singer=f.trade()==CHOIR;
        int badge=mark(a);
        var story=NaveStory.of(f);
        boolean mine=singer && known(a,p);
        if(n==FolkTalk.INTRO){
            var options=new ArrayList<>(usual.menu());
            if(singer && relay!=null && relay.opening())
                options.add(ask("May I sit in on this?",ASK));
            if(badge!=PLAIN){
                options.add(ask("What's that mark beside the words?",NOTICE));
                if(mine)options.add(ask("Did I keep my word?",REMEMBER));
            }
            return options.size()==usual.menu().size()?usual:new Page(usual.words(),List.copyOf(options),usual.remember());
        }
        if(n==NOTICE && badge!=PLAIN){
            String text=story.text(badge==MARGIN_MARK?COMMON:PERSONAL);
            return reply((singer?story.shortName(READER)+" wrote this down for us. ":"")+text,RETURN);
        }
        if(n==REMEMBER && mine && badge!=PLAIN){
            if(relay!=null)return reply("After we finish, please. Stay a moment.",RETURN);
            NaveSpeech.privateReply(a,p,story,THANKS);
            return reply(story.text(THANKS),RETURN);
        }
        if(!singer || relay==null || !relay.opening() || !relay.near(p))
            return reply("Let me finish putting this away.",RETURN);
        if(n==LEAVE){
            relay.leave(p);
            return reply("All right. We'll decide between us.",RETURN);
        }
        if(n==ASK){
            if(!relay.welcomes(p))return reply("I'd like a little space, please.",RETURN);
            if(!relay.ready())return reply("Just a moment. Let me hear the answer first.",
                ask("Is this a good time?",ASK),EXIT);
            if(!relay.ask(p))return reply("We're in the middle of something. Give us a moment.",RETURN);
            return menu(story,false);
        }
        if(!relay.holds(p))return reply("That moment's gone. We'll take it from here.",RETURN);
        if(n==BACK){
            relay.propose(p,0);
            return menu(story,false);
        }
        if(n==TRY+ASK_ALL || n==TRY+ASK_NAME){
            int way=n-TRY;
            if(!relay.propose(p,way))return menu(story,true);
            var request=way==ASK_ALL?UNSIGNED:INTRODUCTION;
            String what=way==ASK_ALL?"Leave it unsigned.":"Just my name and the request. Nothing more.";
            return reply(what+"\n"+story.shortName(BEARER)+" will ask, “"+story.text(request)+"”",
                ask("That's what I'd send.",YES+way),ask("Let's think again.",BACK),EXIT);
        }
        if(n==YES+ASK_ALL || n==YES+ASK_NAME){
            if(!relay.agree(p,n-YES))return reply("Wait. Check that with me again.",EXIT);
            return reply("Look across the aisle at tomorrow's service, then come back here the day after. "
                +story.shortName(BEARER)+" will bring me the answer.",RETURN);
        }
        return usual;
    }
}
