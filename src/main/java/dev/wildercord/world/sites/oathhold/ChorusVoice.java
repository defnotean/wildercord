package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Forty parts. Talk to the rest of the company to hear the other
 * side of each little disagreement. The invitation, route, sealed
 * letter and reply all come from the player's own Lantern Register. */
public record ChorusVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final String[] GOSSIP={
        "The bride wants the sun down off my pole for the table. I told her she could have it for one hour. Ted has offered her the moon.",
        "They've asked me to play quietly until the last guest turns up. I haven't the nerve to tell them the last guest is me.",
        "Vera made the ribbons out of everything we cut off the dress. She left a piece of the hem in mine. Feel the weight where it turns.",
        "Yes, I know where the moon is. Ted won it at cards. It's still painted on the ceiling of the room he won it in.",

        "My dad made the lion grin with the last piece of silver in his shop. Walt insists a proper lion never shows its teeth.",
        "April's lion grins from ear to ear. I'm on my third set of drum skins. There is a connection.",
        "They put me between two men in armour at the lists. I ducked when the horn blew and both men saluted each other for the first time in years.",
        "I walk at the back because I know the way to the glassworks in the dark. They blow the owl's eyes at night.",

        "Peta thinks the bell is too quiet. I tell her the bell's for people still asleep. If they hear it, we've done it wrong.",
        "Every time I hit the drum, someone opens a shutter and shouts 'What hour?' I shout back 'Yours!' and run for the next house.",
        "My little brother used to walk backwards in front of us all the way to the abbey. He's on the boats now. I keep the space.",
        "See the mark where I put the lamp down? A black dog lifts a paw every time I pass. I think he's trying to join.",

        "I sold the copper cup for a map of the drowned street. Shell flipped it over. It was a bill for six pounds of onions.",
        "Pavel thinks the map's a fake. I know that cook. He used to write his bills on the back of anything that floated.",
        "Two sails at arm's length. I learned this turn on a deck in a gale. The captain said if I lived I could do it again on land.",
        "The lamps burn green by the sea wall. The old folk say it's the light of the gardens down there coming up to meet ours.",

        "Nim gave the fish a pair of boots. One fell into the crowd on our very first lap. Look for a child with a red hand.",
        "I promised a little girl a ride on the fish. Took all afternoon to teach her how to be light as a wish.",
        "My first kite dived straight through a bakery window. Now I can turn it between two chimneys. I'm still paying off the pies.",
        "I caught the boot. It's just the right size for a lamp. If you see Anna looking for it tell her I'm giving it a good home.",

        "Hedda gave us the old wheel. Each little cage still smells of the last person who sat in it. Try that one. Peppermint.",
        "I play a slow roll for the ladies getting off the wheel. Once, one of them came over and asked me to play it backwards.",
        "My hands shake at the top of the ride. I unwind all this silk just to see it touch the ground.",
        "That peppermint smell? We had a parcel of sweets in each car for opening day. June ate them all before the gates opened.",

        "It rained here once without raining anywhere else. A girl in the crowd drew a line round the puddle. I still dance inside it.",
        "Every drop on the drum made its own little sound. I sat out in it for an hour and came home with something to teach my teacher.",
        "I bought these ribbons white. A single plum from the garden up there gave me enough purple for both.",
        "They asked for a light to hang in a cloud. I made two. One of them has to show the other one the way back.",

        "Iona sewed a marigold inside my sleeve for luck. Last week it went to seed. Now we have to carry the thing on a pole.",
        "Halfway round I hear another pair of sticks keeping time. When I stop to listen they stop too. Lark says it's my heart.",
        "I borrowed this turn from the silk dancers. You have to look over your shoulder as if you've just heard your name in a crowd.",
        "Holly hasn't found the two little spoons in my lantern yet. I'm beginning to feel quite guilty.",

        "I rowed in the race last year. They let me take the oar home. It was quite a shock when the light came through it.",
        "I can keep eight oars together in a headwind. Can I get three grown people to put the same foot down at once? Watch.",
        "One white tail for each bank of the river. Bring them together and for half a breath you've got yourself a bridge.",
        "Ada asked me for a light small enough to go on a paper boat. I gave her the spark from the end of my wick.",

        "The loop on my pole is just long enough to reach the bell in the first car. It used to be longer. Ask Thom.",
        "I cut off the frayed bit for a pair of drum straps. Mardell's convinced I've made the whole harbour shorter.",
        "Hold a ribbon out of the car at the top of the line. It points straight to the house where Hett drew her first chart.",
        "When the last car leaves I stand here and swing my lamp twice. There's a man in the back who always swings his hat."
    };
    static String aside(StreetChorus r){return GOSSIP[r.id()-1];}
    @Override public String key(){return "chorus/"+actor.chorus().id();}
    @Override public Component place(){
        var r=actor.chorus();
        return Component.literal(r.street().road+"   ·   "+r.banner());
    }
    @Override public long context(){
        var d=GroundEnd.read(actor);
        return d==null?0:d.stamp();
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(done && GroundDance.actor(actor.chorus()))GroundEnd.close(actor,p);
        if(done)actor.beginSong(p);
        actor.listenAtWindow(p,first,done);
    }
    static boolean atShow(OathholdCitizen who,ServerPlayer p){
        var r=who.chorus();
        if(r==null || !SeventhPane.valid(p) || !who.willing(p) || who.level()!=p.level() ||
           !who.isAlive() || who.distanceToSqr(p)>36 || !p.hasLineOfSight(who))return false;
        var a=who.workplace();
        var h=OathholdLaw.chart(p.level(),a).orElse(null);
        return h!=null && a.closerToCenterThan(who.position(),r.post().tether()+1)
            && a.equals(new BlockPos(h.originX()+r.post().lx(),h.baseY()+1,h.originZ()+r.post().lz()));
    }
    @Override public Page page(int n,VisitorBook b){return menu(actor.chorus(),n,false,false,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!atShow(actor,p))return new Page(Component.literal("Find us where the road opens out."),0);
        var r=actor.chorus();
        var s=r.story();
        int ink=s.page(p);
        if(n==1)actor.promiseSong(p);
        if(n==3)LanternRegister.follow(p,s.ordinal());
        var standard=menu(r,n,s.finished(ink),s.in(LanternRegister.letters(p)),s.other(ink));
        return GroundDance.actor(r)?GroundTalk.offer(actor,p,n,standard):standard;
    }
    static Page menu(StreetChorus r,int n,boolean ready,boolean stamped,boolean other){
        var s=r.story();
        if(n==1)return new Page(Component.literal("Take a step back when we say goodbye. Watch the four of us come together on the gold.\n\n"+Boulevards.verse(r.street()).replace("\n\n","\n")),2);
        if(n==2){
            String line=stamped?s.writer+" wrote to you. Here, I've kept a copy.":ready?
                "A letter from "+s.writer+" is waiting at the gold desk by the Lamp Bearer. Shall I have it put on top?":s.invitation;
            return new Page(Component.literal(s.title+"\n"+line),1,ask("Send the brass swallow.",3),
                stamped?ask("Read it to me.",4):ask("Back to the street.",0));
        }
        if(n==3)return next("The swallow knows how far you've come. Follow it to your next stop. You can change its course in /adventurer register.",2);
        if(n==4 && stamped)return new Page(Component.literal(s.writer+"\n"+s.reply(other)),2,
            ask("What came of it?",6),ask("Back to the street.",0));
        if(n==6 && stamped)return next(s.gift,2);
        if(n==5)return next(Boulevards.call(r.street()),1);
        return new Page(Component.literal(aside(r)),1,ask("Answer the chorus.",1),
            ask("Who is "+s.writer+"?",2),ask("How did the verse begin?",5));
    }
}
