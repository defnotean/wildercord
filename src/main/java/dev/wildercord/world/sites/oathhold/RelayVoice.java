package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.RelayLetters.*;

/** Hear both people at a gate. The interview only records a witness.
 * Choosing the lead and running the press take place in the street. */
public record RelayVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int ACCOUNT=1,PERSONAL=2,PRESS=3,MAP=4,NEWS=5;
    @Override public String key(){return "postyard/"+actor.relay().id();}
    @Override public Component place(){
        var f=actor.relay();
        return Component.literal(f.house().sign+"   ·   "+(f.clerk()?"Night clerk":f.house().horse+"'s groom"));
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook history){return words(actor.relay(),FirstPost.EMPTY,n);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook history){
        if(actor.willing(p)){
            if(n==ACCOUNT)FirstPost.listen(p,actor.relay());
            if(n==MAP)LanternRegister.point(p,new MarinerChart.Pin(MarinerRoute.POST,-1));
        }
        return words(actor.relay(),FirstPost.read(p),n);
    }
    public static String call(RelayHand f,FirstPost b){
        var h=f.house();
        if(!b.printed(h))return of(f).call();
        return (b.proof(h)==1)==f.clerk()?of(f).later():of(f).call();
    }
    static Page words(RelayHand f,FirstPost b,int n){
        var h=f.house();
        var a=of(f);
        boolean inPrint=b.printed(h),heard=b.heard(f);
        int mark=inPrint?3:heard?2:1;
        if(n==ACCOUNT)return next(a.account(),mark);
        if(n==PERSONAL)return next(a.before(),mark);
        if(n==PRESS){
            if(b.count()==4)return next("Take First Post to a friend at school. Give them a moment to read. Touch the white envelope with a plain book and I'll put their replies in a fresh copy.",mark);
            if(inPrint)return next("You kept both voices on the page. There are four presses. One by each sun gate, one under the lion, one at the great bell. Keep all four and we'll bind a copy.",mark);
            if(!b.ready(h))return next("Ask us both about the flood. "+f.other().name()+" is just across the road by "+(f.clerk()?h.horse+".":"the scales. We both remember that night."),mark);
            return next("At the letter counter, touch red for the clerk or blue for the groom. Read the headline. Touch the white envelope to print. Once it dries it stays that way.",mark);
        }
        if(n==MAP)return next(b.count()==4?"The swallow knows the way to Ada's desk. Bring a plain book for a new copy.":
            "Follow the brass swallow. It looks for the other witness before it takes you to a new gate. The map has a Post tab for all eight of us.",mark);
        if(n>=NEWS && n<NEWS+4 && inPrint){
            int first=h.ordinal()*4;
            for(int i=n-NEWS;i<4;i++){
                var d=SchoolDish.ALL.get(first+i);
                if(b.who(d.school)==0)continue;
                String letter=b.reader(d.school)+" writes from "+d.hall()+". “"+MorningEdition.remark(b,d)+"”";
                for(int j=i+1;j<4;j++){
                    var other=SchoolDish.ALL.get(first+j);
                    if(b.who(other.school)==0)continue;
                    return new Page(Component.literal(letter),mark,
                        ask("Read the letter from "+other.hall()+".",NEWS+j),ask("Something else.",0));
                }
                return next(letter,mark);
            }
            return next(b.count()==4?"The first friend to read it from each school gets a page. No shortage of paper now.":
                "Wait till the whole story's out. I want to know what the sword schools make of it.",mark);
        }
        String line=inPrint?(b.proof(h)==1)==f.clerk()?a.won():a.margin():
            !heard?a.before():!b.ready(h)?f.other().name()+" was there too. Go across and ask. I'll be here.":
            b.proof(h)!=0?"You've set “"+lead(h,b.proof(h)).headline()+"”. Touch the white envelope to print, or the other seal to change your mind.":
            "Two voices, one headline. The other voice gets the margin. You can try the seals on the counter before you decide.";
        var story=ask(heard?"Tell me about that night again.":a.question(),ACCOUNT);
        var how=ask(b.count()==4?"How do I get a fresh copy?":"How does the press work?",PRESS);
        var pin=ask("Mark the next stop.",MAP);
        if(!heard)return new Page(Component.literal(line),mark,story,how,pin);
        var life=ask("Tell me about yourself.",PERSONAL);
        if(inPrint)return new Page(Component.literal(line),mark,story,life,how,ask("Any word from the schools?",NEWS),pin);
        return new Page(Component.literal(line),mark,story,life,how,pin);
    }
}
