package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;
import static java.lang.Math.*;

/** The Unposted. Eight errands, sixteen consequences. The two people
 * on a beat have heard one another's stories. Ask either for a letter,
 * then find a real, named person further along the same street. */
public record CourierVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Story(String offer,String question,String a,String b,String first,String second){}
    private static final Story[] CASES={
        new Story("An old pilot wants his first chart delivered to a woman who can no longer see. What good would it do her rolled up in a tube?",
            "That's his writing. She points to the old landing every time I take her down to the shore. How do we show her the rest of his chart?",
            "Sew the coastline in thread.","Walk the route together.",
            "She ran a finger along the thread and stopped at a gap in the cliffs. We found his little boat there on Sunday.",
            "We went as far as the east lamp. She put my hand on the stone where the pilot had carved her name."),
        new Story("This is the last seed packet from a kitchen garden at the docks. There's a whole family waiting to hear where it can go.",
            "This is the mint from our old house. My brother brought a dish of it upstairs the night the lower rooms went under. Where should we put it?",
            "In every window on the quay.","Let the cook grow it for supper.",
            "There's a pot on every sill now. When the air blows in off the water the whole road smells of home.",
            "The cook puts a little sprig on every bowl. My brother sat through supper with his nose in the steam."),
        new Story("A baker has been buying back the debts of the south market. This is the very last page of the book. Would you bring it to the family?",
            "You can see where my mother tried to pay in apricots. The last line just says settled. What shall I send back?",
            "The recipe in the margin.","The wooden spoon she used.",
            "On the baker's counter this morning there was a tray of little round cakes. On the card was a name I hadn't seen for years.",
            "You can hear the old spoon knocking against the side of the bowl all the way down the steps."),
        new Story("A page of music turned up under a seat after the wedding. I think it belongs to someone who used to sing here.",
            "I know the tune. I wrote it when my hands could still hold a bow. I'd love to hear how it comes out.",
            "Try it on the bells.","Teach it to the runners.",
            "It took the ringers all morning to find the last note. An old woman came out in her slippers and sang it for them.",
            "Now the tune gets from one end of the street to the other a little faster than the post."),
        new Story("An apprentice wrote to the guild to say he was afraid of the hammer. Somebody has to take the answer back to the shop.",
            "They've offered him a new place and told him he can choose. He thought he was going to be dismissed. What should I tell him?",
            "Try the fine work at the forge.","Learn to hang the bridge chains.",
            "He came by with a hinge as small as an eyelash. One of the brass birds has two good wings again.",
            "I saw him on the bridge this morning. He says he can hear a single loose pin in a hundred yards of chain."),
        new Story("They've found the name of the carpenter who gave up the roof over her head to build a raft. It ought to go in the book somewhere.",
            "She said every board belonged to a different hand. How do I put her name on something she thought belonged to the whole street?",
            "Sign a plank for each hand.","Leave room for the next name.",
            "The names run the length of the new roof. Her son has been up there reading them to his little girl.",
            "The first person to write in the gap was a woman who had been on the raft. She signed with her child's name."),
        new Story("There's a letter for a teacher in my bag. Somebody still owes an apology after all these years. Will you find the reader for me?",
            "The old teacher's gone. The children still meet on the steps where he taught them their stars. What do I do with this?",
            "Ask the writer to come back.","Send a map to the writer.",
            "Two people sat on the steps last night until the frost set in. They were trying to remember the name of a very small star.",
            "A new chart came back with the old teacher's name over a group of little lights. The children have hung it up on the stair."),
        new Story("These scraps came off the signal kite on the night the river broke through. The family at the far desk put it up. Would they like them back?",
            "We thought we'd lost all of it. A girl on the last boat told us she saw the red tail over the rooftops. How do we get it up again?",
            "Tie it to a new kite.","Lend it to the brass birds.",
            "The new kite casts a shadow big enough to cover the yard. At the end of the tail is a piece of red no bigger than my hand.",
            "The smith made a little loop behind each bird's foot so the silk could trail out behind. They look like falling stars.")
    };
    private static final class Data {
        static final AttachmentType<Integer> INK=AttachmentRegistry.create(Wildercord.id("unposted_letters"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
    }
    static void init(){java.util.Objects.requireNonNull(Data.INK);}
    public static int ink(Player p){return p.getAttachedOrElse(Data.INK,0);}
    public static PostFolk from(int ink){return PostFolk.get(ink>>>16);}
    public static int count(int ink){return Integer.bitCount(ink&255);}
    public static boolean done(int ink,int road){return (ink&(1<<road))!=0;}
    public static boolean alternate(int ink,int road){return (ink&(256<<road))!=0;}
    // Go at least three stops. Turn around in the second half of
    // the street. The other person's post is directly opposite.
    public static PostFolk to(int ink){
        var sender=from(ink);
        if(sender==null)return null;
        var row=sender.road();
        int step=row.station()*2<row.length()?1:-1;
        return PostFolk.get(sender.partner().id()+step*2*(3+row.wind()%3));
    }
    static int take(int ink,PostFolk hand){
        if(from(ink)!=null || done(ink,hand.road().road()))return ink;
        return (ink&65535)|(hand.id()<<16);
    }
    static int give(int ink,PostFolk hand,boolean b){
        int k=hand.road().road();
        if(done(ink,k) || hand!=to(ink))return ink;
        return (ink&65535)|(1<<k)|(b?256<<k:0);
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("rounds").executes(c->directions(c.getSource().getPlayerOrException()))
            .then(literal("return").executes(c->{
                var p=c.getSource().getPlayerOrException();
                if(from(ink(p))!=null){
                    p.setAttached(Data.INK,ink(p)&65535);
                    say(p,"The letter goes back in the box. A runner will keep it for you.");
                }
                return directions(p);
            }));
    }
    private static int directions(ServerPlayer p){
        int n=ink(p);
        var play=Playbill.watching(p);
        var next=to(n);
        String head="The Unposted   ·   "+count(n)+" of 8";
        if(play==null){
            say(p,head+"   ·   Find the postal streets just outside the ring canal in Oathhold.");
            return 1;
        }
        var home=play.origin();
        if(next!=null){
            var a=next.post();
            var there=home.offset(a.lx(),a.ly(),a.lz());
            var d=there.subtract(p.blockPosition());
            String face=abs(d.getX())>abs(d.getZ())?d.getX()>0?"east":"west":d.getZ()>0?"south":"north";
            say(p,head+"   ·   From "+from(n).name()+" to "+next.name()+"   ·   "+next.road().name()+
                ". Look "+face+" near "+there.toShortString()+".   ·   /adventurer rounds return");
            return 1;
        }
        if(count(n)==8){
            say(p,head+"   ·   The pages are home. Find the wing makers in front of the Great Forge at "+
                home.offset(-164,1,114).toShortString()+".");
            return 1;
        }
        double best=Double.MAX_VALUE;
        PostRoad choice=null;
        for(var f:PostRoad.ALL)if(!done(n,f.road())){
            double d=f.local(0,1,0).offset(home).distSqr(p.blockPosition());
            if(d<best){best=d;choice=f;}
        }
        if(choice!=null)say(p,head+"   ·   Ask a runner on "+choice.name()+" for the next letter. Look near "+
            choice.local(0,1,0).offset(home).toShortString()+".");
        return 1;
    }

    @Override public String key(){return "rounds/"+actor.courierPost().id();}
    @Override public Component place(){
        var f=actor.courierPost();
        return Component.literal(f.road().name()+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook book){
        return next(PostOffice.story(actor.courierPost().id()),1);
    }
    @Override public Page page(ServerPlayer p,int route,VisitorBook book){
        var f=actor.courierPost();
        if(f==null || !actor.willing(p) || !SeventhPane.valid(p) || p.level()!=actor.level()
            || !p.hasLineOfSight(actor) || p.distanceToSqr(actor)>36)return next("Meet me by the press.",1);
        var scene=Playbill.watching(p);
        int n=ink(p);
        int k=f.road().road();
        if(route==6 || route==7 || route==8){
            if(scene==null || !actor.workplace().equals(scene.origin().offset(f.post().lx(),1,f.post().lz())))
                return next("I can take that on the postal road.",1);
            int result=route==6?take(n,f):give(n,f,route==8);
            if(result!=n){
                p.setAttached(Data.INK,result);
                if(route!=6){
                    p.giveExperiencePoints(count(result)==8?160:40);
                    p.level().playSound(null,actor.blockPosition(),SoundEvents.NOTE_BLOCK_CHIME.value(),
                        SoundSource.PLAYERS,.82F,1.16F);
                    p.level().sendParticles(ParticleTypes.WAX_OFF,actor.getX(),actor.getY()+1.59,actor.getZ(),16,.3,.14,.3,.09);
                }
                directions(p);
            }
            n=result;
        }
        if(route==9)directions(p);
        if(route==5 && scene!=null)say(p,"Great Forge   ·   "+scene.origin().offset(-164,1,114).toShortString());
        return letter(f,route,n,book.find(key()));
    }
    static Page letter(PostFolk f,int route,int ink,int mark){
        int k=f.road().road();
        var s=CASES[k];
        boolean over=done(ink,k);
        var target=to(ink);
        String after=alternate(ink,k)?s.second:s.first;
        if(route==1)return next(PostOffice.story(f.id()),mark|1);
        if(route==3){
            var other=f.partner();
            return next("Ask "+other.name()+", the "+other.job().title.toLowerCase(java.util.Locale.ROOT)+
                " across the street. We'll both be here when you get back.",mark|1);
        }
        if(route==5)return next("At the Great Forge they can make two little wings that know how to find one another. The wing makers work in the open yard, south of the hammer.",mark|1);
        if(route==2 || route>=6){
            if(over)return next(after,mark|3);
            if(target==f)return new Page(Component.literal(s.question),mark|1,
                ask(s.a,7),ask(s.b,8),ask("Let me think it over.",0));
            if(target!=null)return next("The letter in your bag goes to "+target.name()+" on "+target.road().name()+
                ". Look for the brass swallow.   /adventurer rounds",mark|1);
            return new Page(Component.literal(s.offer),mark|1,ask("I'll carry it.",6),ask("Maybe later.",0));
        }
        String open=PostOffice.story(f.id());
        if(over && (mark&2)==0)open=after;
        if(target==f)open="You brought a letter from "+from(ink).name()+"? Come a little closer.";
        return new Page(Component.literal(open),mark|1,
            ask(target==f?"A letter for you.":over?"What became of the letter?":target==null?"Any post going out?":"Who needs this letter?",target!=null?9:2),
            ask("Your own story?",1),ask("Who works with you?",3),ask("Where are the wings made?",5));
    }
}
