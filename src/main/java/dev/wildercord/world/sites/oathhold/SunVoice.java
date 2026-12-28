package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Carry a suggestion to the other marcher. Only an explicit request
 * changes the guide or starts a performance. The answers and school
 * memories belong to the visitor. A performance is public. */
public record SunVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int STORY=1,ONE=2,TWO=3,ANSWER=4,MAP=5,SUN=6,SHOW=7;
    private SunBearer part(){return actor.standard();}
    static String key(SunBearer f){return "sun/"+f.id();}
    @Override public String key(){return key(part());}
    @Override public Component place(){
        var f=part();
        return Component.literal(f.dish().hall()+"   ·   "+(f.lantern()?"The winged flame":"The silk swallow"));
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(done)actor.finishSalute(p);
        actor.listenAtWindow(p,first,done);
    }
    @Override public Page page(int n,VisitorBook h){return words(part(),h,SecondHelping.EMPTY,n);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook h){
        var f=part();
        if(n==MAP && actor.willing(p))
            LanternRegister.point(p,new MarinerChart.Pin(MarinerRoute.SUPPER,f.dish().ordinal()));
        int choice=completed(f,h);
        if(n==SHOW && choice!=0 && actor.willing(p))actor.requestSalute(p,choice==5);
        return words(f,h,SecondHelping.read(p),n);
    }
    public static String call(SunBearer f,SecondHelping b){
        var d=f.dish();
        var story=HouseChants.of(d);
        if(b.returned(d))return f.lantern()?"A light for "+b.pupil(d)+"!":"Under the north sun!";
        return f.lantern()?story.fire():story.flight();
    }
    // 1 met, 2 or 3 proposed, 4 or 5 heard the partner's answer.
    static int completed(SunBearer f,VisitorBook h){
        int a=h.find(key(f)),b=h.find(key(f.partner()));
        return a==4 || a==5?a:b==4 || b==5?b:0;
    }
    static Page words(SunBearer f,VisitorBook h,SecondHelping book,int n){
        var d=f.dish();
        var tale=HouseChants.of(d);
        var other=f.partner();
        String name=other.name();
        String flag=other.lantern()?"orange lantern":"green swallow";
        int self=h.find(key(f)),mark=Math.max(1,self),prior=h.find(key(other)),complete=completed(f,h);
        boolean receive=complete==0 && (prior==2 || prior==3);
        boolean sending=complete==0 && (self==2 || self==3);
        String mine=f.lantern()?tale.lampStory():tale.wingStory();
        if(n==SUN){
            String line=book.returned(d)?book.pupil(d)+" sent word back. Look for the new light above the swallows at the north stair.":
                book.answer(d)?"Take "+book.pupil(d)+"'s answer to a "+d.title+" counter. A lamp above the north stair will burn for them.":
                "The swallows at the north stair have sixteen little lamps. Bring a cook news of a friend at "+d.hall()+" to light one.";
            return next(line,mark);
        }
        if(n==MAP)return next("Look for the swallow. It can lead you to "+d.title+
            " or, if you have a portion for a friend you've met at "+d.hall()+", to their school.",mark);
        if(n==SHOW && complete!=0)return new Page(Component.literal("Step back a little and let us try it. Wait until the wings open!"),mark);
        if(n==STORY && (complete!=0 || receive || sending))return next(mine,mark);
        if((n==ONE || n==TWO) && complete==0 && !receive && !sending){
            return next("Tell "+name+". Look for the "+flag+" across from me. I'd love to know what my partner thinks.",n);
        }
        if(n==ANSWER && (complete!=0 || receive)){
            int choice=receive?prior+2:complete;
            return new Page(Component.literal(choice==4?tale.replyOne():tale.replyTwo()),receive?choice:mark,
                ask("Show me your turn.",SHOW),ask("Something else.",0));
        }
        if(n==STORY)return new Page(Component.literal(mine+" "+tale.question()),mark,
            ask(tale.one(),ONE),ask(tale.two(),TWO),ask("I'll think about it.",0));
        var menu=new ArrayList<FolkTalk.Choice>();
        String line;
        if(receive){
            line="You've been talking to "+name+"! "+mine;
            menu.add(ask(prior==2?tale.one():tale.two(),ANSWER));
        }else if(sending){
            line="What does "+name+" think? Look for the "+flag+" on this stretch of road.";
            menu.add(ask("Tell the story again.",STORY));
        }else if(complete!=0){
            line="We still do your turn. Remember? “"+(complete==4?tale.one():tale.two())+"” "+mine;
            menu.add(ask("Let's see it.",SHOW));
            menu.add(ask("What was the answer?",ANSWER));
        }else{
            line=call(f,book)+" I march for "+d.hall()+". "+name+" and I could use a little advice.";
            menu.add(ask("What happened?",STORY));
        }
        menu.add(ask("What's above the stair?",SUN));
        menu.add(ask("Mark the "+d.hall()+" meal.",MAP));
        return new Page(Component.literal(line),menu,mark);
    }
}
