package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;

public record OutriderVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int STORY=1,SIGN=2,ROAD=3,INVITE=4,JOB=5,YES=6,RETURN=7;
    static String key(Outrider f){return "yard/"+f.id();}
    public static String call(Outrider f){return UnderCanvas.of(f).call();}
    @Override public String key(){return key(actor.rider());}
    @Override public Component place(){
        var f=actor.rider();
        return Component.literal(f.team().name+"   ·   "+f.kit().office);
    }
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook book){return words(actor.rider(),n,book,0,false);}
    static OathholdQuestRules.JobSpec work(Outfit g){
        return OathholdQuestRules.byId(switch(g){
            case WAKE -> "shift_horseshoes";
            case DANDELION -> "clean_canal_cobwebs";
            case ROSE -> "herb_poppies";
        });
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        var f=actor.rider();
        int score=read(p);
        if(book.find(key(f))!=0){
            if(n==SIGN)return next(sign(p,f),0);
            if(n==INVITE)return next(CompanyWalk.start(p,actor),0);
            if(n==YES && partner(score,f.team())==f && SeventhPane.valid(p)){
                var active=OathholdQuests.profile(p).activeJob();
                if(active.isPresent())return next("You're spoken for. Finish your current request or visit the board to set it aside.",0);
                var home=WingForge.city(p);
                if(home==null)return next("Ask me in Muster Yard behind the guild.",0);
                var board=home.offset(136,1,50);
                var world=p.level();
                if(!world.hasChunkAt(board) || !(world.getBlockState(board).getBlock() instanceof GuildRequestBoardBlock))
                    return next("I can't see the request board from here. Ask again by the awning or take a job at any guild board.",0);
                var job=work(f.team());
                if(!OathholdQuests.acceptJob(p,board,job))return next("The clerk's sent it back. Check the board inside.",0);
                return next(switch(f.team()){
                    case WAKE -> "Six blows at the anvil on the left under our blue roof. Leave a moment between them. You can ask me to walk along.";
                    case DANDELION -> "Six cobwebs. Look round the board inside the hall. Brush or break the webs, then come back here.";
                    case ROSE -> "Eight poppies for the infirmary. Take them to a guild board to have the job signed off.";
                },0);
            }
        }
        return words(f,n,book,score,CompanyWalk.together(p,actor));
    }
    static Page words(Outrider f,int n,VisitorBook book,int score,boolean walking){
        var g=f.team();
        var a=UnderCanvas.of(f);
        int met=book.find(key(f));
        var companion=partner(score,g);
        int k=knots(score,g);
        if(n==STORY)return next(a.story(),met==0?1:0);
        if(n==RETURN && met!=0 && k>0)return next(a.later(),2);
        if(n==ROAD)return next(k>0?UnderCanvas.help(g):UnderCanvas.work(g),0);
        if(n==JOB && met!=0 && companion==f){
            var j=work(g);
            return new Page(Component.literal(j.client()+"   ·   "+j.description()+"   "+j.needed()+
                " in all. Pays "+j.emeralds()+" emeralds. Shall I put you down?"),0,
                ask("Take this request.",YES),ask("Leave it for now.",0));
        }
        var menu=new ArrayList<FolkTalk.Choice>();
        if(met!=0 && k>0)menu.add(ask("How have things been?",RETURN));
        menu.add(ask(met==0?a.ask():"Tell me that story again.",STORY));
        if(companion==f && met>0){
            if(f.road())menu.add(ask(walking?"I'll let you get back.":"Walk with me a little?",INVITE));
            menu.add(ask("Got a job for me?",JOB));
        }else if(met>0){
            menu.add(ask(companion==null?"Put my name beside yours.":"Work with you instead of "+companion.first()+"?",SIGN));
        }
        menu.add(ask(k>0?"How do I use our supplies?":"What work does the crew take?",ROAD));
        String line=met==0?a.opening():walking?"I'm with you. Which way are we going?":
            k>0 && companion==f?a.thanks():companion!=null && companion!=f?companion.first()+" told me you were coming. "+a.opening():
            companion==f?"Good. There you are. They're still taking names at the big board inside.":a.opening();
        return new Page(Component.literal(line),java.util.List.copyOf(menu),0);
    }
}
