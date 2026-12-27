package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;

/** A shared story has two tellers. The names on the glass road are
 * actual travelling companions, or the source of a keepsake. */
public record GardenVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "canal/"+actor.gardener().id();}
    @Override public Component place(){
        var f=actor.gardener();
        return Component.literal(f.bed().street().name+(f.keeper()?"   ·   Seed keeper":"   ·   Water carrier"));
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return menu(actor.gardener(),n,0,0,"",false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!nearby(actor,p))return new Page(Component.literal("Wait for me at the tap beside the path."),0);
        var f=actor.gardener();
        long page=choose(p,f,n);
        var a=f.bed().street();
        int roads=roads(p);
        String who=knows(roads,a)?contact(p,a):"";
        return menu(f,n,page,roads,who,b.find(key())>0);
    }
    static String afterwards(GardenStreet a,boolean wet){
        return switch(a){
            case LILAC->wet?"Listen when the petals close. That's the alto part.":"Half the choir took a cutting. The other half are still singing to it.";
            case APRICOT->wet?"Our first bee slept in the cup all night.":"The breakfast queue starts at the step again. Nobody leaves hungry.";
            case CINDER->wet?"The apprentices made me a basket out of copper wire. It takes two of us to lift it.":"You should see it after dark. There's a little forge in every petal.";
            case STONE->wet?"We left a flower at every pit head. They go down singing again.":"We found them all along the old seam this morning.";
            case ASTER->wet?"The bell ringer takes his time now. The petals wake us just before dawn.":"Kids have been sleeping under the flowers. We bring blankets up at dusk.";
            case KESTREL->wet?"Last storm, the whole row opened at once. We had time to get the boats in.":"The little sails on the ridge are all that colour now.";
            case POOL->wet?"We've got little red cups all along the sea wall. Even the pilots can see them.":"When I close my eyes I can hear the falls again.";
            case MINT->wet?"The sap's bitter. A drop in the soup and even the captain can taste it.":"I sent a cutting home to the temple. It grew a whole new leaf in the post.";
        };
    }
    static Page menu(Gardener f,int n,long page,int roads,String who,boolean again){
        var a=f.bed().street();
        int k=state(page,a);
        boolean wet=wet(k);
        String other=f.other().name();
        String name=a.strain(wet);
        if(n==1 || n==2){
            String job=bloom(k)?"I've pinned one to your coat. Call the shade once a day. /adventurer garden shade":hint(page,a,roads);
            return next(name+". "+job+" You can change your mind any time.",2);
        }
        if(n==3){
            String reason=who.isEmpty()?
                "We lost the old soil in the flood. Bring back a pupil's name from "+a.road.title+" or a keepsake from that road.":
                "You've brought news of "+who+". That's enough to bring the whole street into flower.";
            return next(reason+" Talk to either of us for seeds. Touch the tap, then the pot on gold. Keep a hand free.",1);
        }
        if(n==4){
            return next(f.story()+" Ask "+other+" about that.",1);
        }
        if(n==5){
            String how=GardenShade.gift(a,false)+". The other gives you "+GardenShade.gift(a,true)+". Both heal your friends.";
            return new Page(Component.literal(a.sun+" gives you "+how+" Pick either. We'll keep the other for you."),
                1,ask(a.sun,1),ask(a.rain,2),ask("I'll think about it.",0));
        }
        if(n==6 && bloom(k))return next(afterwards(a,wet)+" Take "+name+" to your friends. /adventurer garden shade",2);
        String hello=!again?f.story():bloom(k)?"Oh, good. You're back. "+afterwards(a,wet):
            k==0?"Back for seeds? "+other+" left a packet for you.":name+"   ·   "+hint(page,a,roads);
        return new Page(Component.literal(hello),1,ask(bloom(k)?"Another cutting?":"May I grow something?",5),
            bloom(k)?ask("What changed here?",6):ask("What brings them into flower?",3),
            ask("Tell me about "+other+".",4));
    }
}
