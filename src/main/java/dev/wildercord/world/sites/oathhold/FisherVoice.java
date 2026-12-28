package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Twelve independent accounts of one crossing. Ask another survivor
 * where to find anyone you missed. Keep this roll outside the recent
 * conversations so that a second telling can never pay twice. */
public record FisherVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Child(String now,String memory,String after){}
    private static final List<Child> CHILDREN=List.of(
        new Child(
            "Stand here. See the twelve lines in the blue? Each one is a child's height. Mine's the short one under the gull.",
            "I drew the way home on the bottom of my bowl. My brother said I'd put the water on the wrong side. He'd never seen the walls from outside either.",
            "You could feel the deck tip every time all twelve of us went to look out on the same side."),
        new Child(
            "Pass me the chalk. I've got a sail to cut and the wind's trying to read my pattern.",
            "A corner of the school sail tore loose. I caught it on my coat button. For a moment I thought the wind would take me up with it.",
            "My first patch was a piece of my uniform. My teacher had to pretend not to see the hole in my sleeve."),
        new Child(
            "A hinge that has to open in bad weather ought to work with one cold hand. Try it with a mitten on.",
            "The rowlock on the little boat broke. The baker asked for a spoon, slid the handle into the hole and pulled us alongside.",
            "One spoon short at supper. I made her a new one when I was old enough to take the hammer."),
        new Child(
            "The pot's full. I've been keeping it hot for the last person on the quay. That might be you.",
            "One of us wouldn't eat. The baker sat down on the wet boards, told us the soup needed a critic and handed the child the spoon. Three helpings.",
            "There's always room for someone who wants to tell me what the soup needs. I keep a spare spoon in my boot."),
        new Child(
            "I know a boat can have wings. I saw two blue ones spread above a pot of soup when I was eight.",
            "The fog split open. A kingfisher hung quite still above the baker's head. I was sure those wings belonged to the boat until it dived.",
            "Now I know how the trick works. I'd still like to see a little boat take off."),
        new Child(
            "Look through this end. There's the lamp on the last boat, close enough to pinch between two fingers.",
            "I wore glasses thick as the bottom of a bottle. The baker wiped them on the dry side of her apron. First thing I saw clearly was her grin.",
            "I make the little lens in the front of the lamp. Somebody out there will spot a grin because of it."),
        new Child(
            "Fold along the yellow. If the paper has to tear, let it tear at my seam and spare the rest.",
            "I folded our lesson paper into twelve boats. We set them in the soup pot lid and made up a little town to come home to.",
            "The paper town's still in a box under my bed. When I move house I move it first."),
        new Child(
            "Hear the high note when the wire's pulled tight? Give it another turn and it snaps.",
            "The other children thought I was brave for singing. I was trying to hear the end of the line come back from the harbour wall.",
            "The first voice to join in was so bad we all stopped being afraid. I've never told the singer."),
        new Child(
            "Keep walking to stay warm. I can have a dry blanket down here before you reach those steps.",
            "We'd all been told to keep our boots on at sea. The baker took hers off, tipped the water out and waited for us to follow suit.",
            "Twelve pairs of wet boots and no two the same size. We found that out in the morning."),
        new Child(
            "The cook wants one lemon. The nurse wants the peel. And I want to keep this street smelling like summer.",
            "I was the one who wouldn't eat. I told the baker her soup needed lemon and she produced one from behind my ear.",
            "I've learnt the trick. Little ones will eat almost anything if you can get a lemon out of an ear."),
        new Child(
            "Mind the net. That hole looks big from here but it's the width of a child's wrist.",
            "I put my hand through a mesh to catch the painter. The knot swelled. The baker sawed it open with a bread knife and never stopped rowing.",
            "That knife is still in Herring Hall. The blade's almost smooth where it sawed through the rope."),
        new Child(
            "On a clear day I look for boats. In fog I listen for a pot lid and a spoon.",
            "I rang the lid too hard. The handle came off and the lid spun all the way round the deck. That's when the last boat heard us.",
            "The boat came to guide us in. People ashore thought we had twelve little bells aboard. We had one very nervous cook.")
    );
    private static final class Data{
        static final AttachmentType<Integer> SEATS=AttachmentRegistry.create(Wildercord.id("twelve_bowls"),
            b->b.persistent(Codec.INT).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();}
    public static int heard(ServerPlayer p){return p.getAttachedOrElse(Data.SEATS,0)&4095;}
    private static int bit(GateCrew f){return 1<<(f.id()-1);}
    @Override public String key(){return "bowls/"+actor.gateCrew().id();}
    @Override public Component place(){return Component.literal("Kingfisher Gate   ·   "+actor.gateCrew().title());}
    @Override public Page page(int route,VisitorBook b){return words(actor.gateCrew(),0,route);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    static boolean nearby(ServerPlayer p,OathholdCitizen actor){
        var f=actor.gateCrew();
        if(f==null || !SeventhPane.valid(p) || !actor.willing(p) || actor.level()!=p.level()
            || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return false;
        var origin=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        var post=f.post();
        return origin!=null && actor.workplace().equals(new BlockPos(origin.originX()+post.lx(),
            origin.baseY()+post.ly(),origin.originZ()+post.lz()));
    }
    @Override public Page page(ServerPlayer p,int route,VisitorBook b){
        if(!nearby(p,actor))return new Page(Component.literal("Come and talk to me at the gate."),0);
        var f=actor.gateCrew();
        int mark=heard(p);
        if(route==1 && (mark&bit(f))==0){
            mark|=bit(f);
            p.setAttached(Data.SEATS,mark);
            int n=Integer.bitCount(mark);
            int reward=n==12?108:18;
            p.giveExperiencePoints(reward);
            if(n==3 || n==12)McEntities.placeItemBackInInventory(p,new ItemStack(Items.RABBIT_STEW));
            p.sendSystemMessage(Component.literal("A pot of soup   ·   "+n+" of 12 voices   ·   "+reward+" XP"+
                (n==3 || n==12?"   ·   A bowl to take with you":"")).withStyle(ChatFormatting.GOLD));
        }
        if(route==7){
            LanternRegister.point(p,new MarinerChart.Pin(MarinerRoute.BOAT,-1));
            return next("The bird on your chart will follow your progress. You can change your mind about the workshop. Any of the big displays in the same quarter will do.",(mark&bit(f))==0?1:2);
        }
        return words(f,mark,route);
    }
    static String where(int id){
        return switch(id){
            case 1 -> "at the map counter under the gate, north west";
            case 2 -> "at the loom under the gate, north east";
            case 3 -> "under the gate, opposite the soup cook";
            case 4 -> "by the soup pot under the gate, south east";
            case 5,6 -> "up either stair from the quay, by the open end of the loft";
            case 7,8 -> "upstairs on the far side of the sail table";
            case 9,10 -> "on the quay between the two stairways";
            default -> "down by the canal, under the hanging soup boat";
        };
    }
    static String missing(GateCrew who,int heard){
        if(heard==4095)return "All twelve of us. If you want to see the knife, follow the red path into Herring Hall. The warden wrote about it in the book on the north gallery.";
        for(int j=0;j<12;j++){
            int i=1+(who.id()+j)%12;
            if((heard&(1<<(i-1)))==0){
                if(i==who.id())return "Only my story left. Do you have a moment?";
                return Integer.bitCount(heard)+" of 12. Ask "+GateCrew.get(i).name()+" "+where(i)+".";
            }
        }
        throw new IllegalStateException();
    }
    static Page words(GateCrew f,int heard,int route){
        var c=CHILDREN.get(f.id()-1);
        int page=(heard&bit(f))==0?1:2;
        if(route==1)return new Page(Component.literal(c.memory),2,ask("And afterwards?",2),ask("Who else was there?",3),ask("Back.",0));
        if(route==2)return next(c.after,2);
        if(route==3)return next(missing(f,heard),page);
        if(route==6)return new Page(Component.literal("Three of us must vouch for the boat. Hear us out. Answer a letter and learn a craft in each of the four quarters. Bring it all upstairs. I've kept the last seat for you."),page,
            ask("Mark my chart.",7),ask("Who was on the ship?",3),ask("Back.",0));
        if(route==4)return next("The bread knife on the rack in Herring Hall came from a baker's boat. Her pot of soup fed twelve children on a school ship. We all grew up and took this corner of the quay.",page);
        if(route==5)return next("I work with "+f.mate().name()+". You'll find us "+where(f.id())+". Speak to us with an empty hand. If I sell something, crouch to trade.",page);
        return new Page(Component.literal(c.now),page,
            ask(page==2?"Tell me again.":"You were on the ship?",1),ask("Who else was there?",3),
            ask("Why a bread knife?",4),ask("Your shift?",5),ask("Could we build one?",6));
    }
}
