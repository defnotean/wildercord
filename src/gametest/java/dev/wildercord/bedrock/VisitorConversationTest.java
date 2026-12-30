package dev.wildercord.bedrock;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.SpeakingPace;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.ConversationEnd;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OathboundHalberdierRules;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.oathhold.SillFolk;
import dev.wildercord.world.sites.oathhold.SmallKindnesses;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.ArrayList;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

/** Server-side visitor transport inside a real integrated world. These two
 * simulated listeners do not exercise a Geyser proxy or a physical controller. */
public final class VisitorConversationTest extends BuildingGallery {
    private static final class Visitor extends FakePlayer {
        final ArrayList<String> pages=new ArrayList<>(),recaps=new ArrayList<>();
        Visitor(ServerLevel level,String name,double x){
            this(level,new GameProfile(UUID.randomUUID(),name),x);
        }
        Visitor(ServerLevel level,GameProfile profile,double x){
            super(level,profile);
            snapTo(x,169,2.5,180,0);
        }
        @Override public void sendSystemMessage(Component message){
            if(pages!=null && message.getString().contains("/wc reply "))pages.add(message.getString());
            if(recaps!=null && message.getString().startsWith("Recent conversations  "))recaps.add(message.getString());
        }
        String words(){return pages.getLast();}
        String recent(){
            int count=recaps.size();
            command("talk recent");
            if(recaps.size()!=count+1)throw new AssertionError("missing private recap");
            return recaps.getLast();
        }
        String ticket(){return words().split("/wc reply ")[1].split(" ")[0];}
        void command(String text){
            level().getServer().getCommands().performPrefixedCommand(createCommandSourceStack(),"wc "+text);
        }
        void choose(String ticket,int n){command("reply "+ticket+" "+n);}
    }

    private OathholdCitizen resident(Archetype role,int x,int z,int at){
        var actor=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        actor.configure(role,x,1,z,new BlockPos(at,169,0),4);
        actor.snapTo(at+.5,169,.5,0,0);
        actor.setNoAi(true);
        check(level.addFreshEntity(actor) && actor.personalVoice()!=null,"missing resident");
        return actor;
    }

    private void signals(Visitor guest){
        for(var kind:BedrockConversation.Material.values()){
            var id=net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(kind.sound());
            check(id!=null && id.getNamespace().equals("minecraft"),"unregistered fallback "+kind);
        }
        var knight=AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
        knight.snapTo(.5,169,-2.5,0,0);
        knight.setNoAi(true);
        check(level.addFreshEntity(knight),"knight");
        check(BedrockVfxBridge.officerPackets(guest).isEmpty(),"idle knight warning");
        knight.startMove(level,OathboundHalberdierRules.SHADOWSTEP_THRUST,guest);
        var visible=BedrockVfxBridge.officerPackets(guest);
        check(!visible.isEmpty() && visible.size()<=12,"missing weapon at draw");
        var wall=new BlockPos(0,170,1);
        level.setBlock(wall,Blocks.STONE.defaultBlockState(),3);
        check(BedrockVfxBridge.officerPackets(guest).isEmpty(),"warning through a wall");
        level.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
        knight.discard();
    }

    private OathholdCitizen performer(int seat,double x,double z){
        var shop=SillFolk.get(seat);
        var post=shop.post();
        var person=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        person.configure(post.archetype(),post.lx(),post.ly(),post.lz(),BlockPos.containing(x,169,z),post.tether());
        person.snapTo(x,169,z,0,0);
        person.setNoAi(true);
        check(level.addFreshEntity(person) && person.atSill()==shop,"missing performer "+shop.name());
        return person;
    }
    private void privateDirections(){
        // Simulate the chat-only recipient of a real registered line,
        // then exercise the visitor transport with the full page.
        var guest=new Visitor(level,"ThreadVisitor",.5);
        var hua=performer(11,.5,-.5);
        var line=Speech.get("hua/want");
        check(Utterance.fits(hua,line),"missing Hua");
        try{
            int other=b.pages.size();
            var cue=new Utterance(hua.getId(),hua.getUUID(),guest.getId(),-1,level.getGameTime()+3,line.key(),Utterance.PRIVATE);
            BedrockConversation.hear(guest,hua,cue,line);
            String note="One plain string would save the whole cuff. By lunch tomorrow, at the latest.";
            var page=new FolkTalk.Say(hua.getId(),301L,true,Component.literal("East window"),
                Component.literal(line.words()+" "+note),java.util.List.of(Component.literal("Here. Take one string.")),0);
            for(int repeat=0;repeat<2;repeat++){
                BedrockConversation.show(guest,hua,page,(v,r)->check(r.choice()==FolkTalk.CLOSE,"answered without asking"));
                check(guest.words().contains(note) && guest.words().contains("Here. Take one string."),"lost directions or choice");
                check(guest.words().contains(line.words())==(repeat==1),"repeated caption or incomplete replay");
                if(repeat==0){
                    String recap=guest.recent();
                    check(recap.contains(note) && recap.contains(line.words()) &&
                        recap.indexOf(line.words())==recap.lastIndexOf(line.words()),"lost instructions or repeated private line");
                    check(!recap.contains("/wc reply") && !recap.contains("Here. Take one string."),"replayed an unchosen reply");
                }
                BedrockConversation.dismiss(guest);
            }
            check(b.pages.size()==other,"another visitor saw the private page");
            System.out.println("Visitor private directions verified once with full replay");
        }finally{
            hua.discard();
        }
    }

    private OathholdCitizen tenant,baker;
    private Visitor a,b;
    private ServerPlayer visitor;
    private long offer(){
        client.waitForScreen(ConversationScreen.class);
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
    }
    private void delayed(long old){
        client.runOnClient(mc->ClientPlayNetworking.send(new FolkTalk.Reply(old,0)));
        client.waitTicks(6);
    }
    private void switchWhileWalking(){
        // A real Java client, two independent simulated visitors and
        // two claimable residents. Keep the old offer open while walking.
        server(()->{
            visitor=level.getServer().getPlayerList().getPlayers().getFirst();
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
            visitor.resetFallDistance();
        });
        client.waitTicks(8);
        server(()->check(FolkTalk.greet(visitor,tenant),"Java greeting failed"));
        long first=offer();
        try{client.getInput().pressKey(InputConstants.KEY_APOSTROPHE);client.waitTicks(3);}
        finally{client.getInput().releaseKey(InputConstants.KEY_APOSTROPHE);}
        check(client.computeOnClient(mc->mc.gui.screen()==null),"could not walk away from the first menu");
        server(()->{
            check(FolkTalk.listening(visitor,tenant) && !FolkTalk.greet(a,tenant),"private visit lost while walking");
            check(FolkTalk.greet(visitor,baker) && FolkTalk.listening(visitor,baker),"could not switch speakers");
            // Same tick. No goal or timeout has had time to repair an
            // abandoned lock on the first resident's personal business.
            check(FolkTalk.greet(a,tenant),"first speaker never heard the visitor leave");
            check(!FolkTalk.greet(b,baker),"second visitor stole the fresh offer");
        });
        long next=offer();
        check(first!=next,"offer reused");
        delayed(first);
        check(next==offer(),"old reply replaced the live conversation");
        server(()->{
            check(FolkTalk.listening(visitor,baker) && FolkTalk.listening(a,tenant),"late close crossed visits");
            check(baker.hurtServer(level,level.damageSources().generic(),1),"injury rejected");
            check(!FolkTalk.listening(visitor,baker) && !FolkTalk.inConversation(visitor),"server retained injured speaker");
            check(!FolkTalk.greet(b,baker),"distressed baker admitted another visitor");
        });
        client.waitFor(mc->mc.gui.screen()==null,40);
        client.waitTicks(14);
        server(()->check(FolkTalk.greet(b,baker),"recovered speaker's old visitor lock remained"));
        delayed(next);
        server(()->{
            check(FolkTalk.listening(b,baker) && FolkTalk.listening(a,tenant),"stale answer consumed a different visit");
            a.choose(a.ticket(),0);
            b.choose(b.ticket(),0);
            check(!FolkTalk.inConversation(a) && !FolkTalk.inConversation(b),"dangling visitors");
            visitor.setGameMode(GameType.SPECTATOR);
            System.out.println("Visitor handover verified: same-tick release, injured speaker, two stale Java answers, independent guests");
        });
    }
    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(3);
    }
    private void barrier(boolean shut){
        var block=(shut?Blocks.STONE:Blocks.AIR).defaultBlockState();
        for(int x=0;x<=1;x++)level.setBlock(new BlockPos(x,170,1),block,3);
        check(visitor.hasLineOfSight(tenant)!=shut,"test doorway did not change sight");
    }
    private void withdrawn(){
        server(()->{
            check(visitor.isSpectator() && !FolkTalk.greet(visitor,tenant),"spectator acquired a turn");
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
            visitor.resetFallDistance();
        });
        client.waitTicks(8);
        server(()->{
            check(FolkTalk.greet(b,baker),"second visit");
            check(FolkTalk.greet(visitor,tenant),"first visit");
        });
        var first=offer();
        var history=client.computeOnClient(mc->SpeakingPace.recent());
        server(()->{
            barrier(true);
            check(FolkTalk.listening(visitor,tenant),"brief loss of sight already closed the visit");
        });
        key(InputConstants.KEY_1);
        client.waitFor(mc->mc.gui.screen()==null,24);
        check(client.computeOnClient(mc->SpeakingPace.recent().equals(history)),"rejected answer was transcribed");
        server(()->{
            barrier(false);
            check(!FolkTalk.listening(visitor,tenant) && FolkTalk.listening(b,baker),"withdrawal leaked to a neighbour");
            check(FolkTalk.greet(visitor,tenant),"seat did not reopen");
        });
        long next=offer();
        check(first!=next,"reused offer");
        server(()->{
            // Three late deliveries. The live screen must survive all three.
            var id=visitor.getUUID();
            var who=tenant.getUUID();
            int seat=tenant.getId();
            ServerPlayNetworking.send(visitor,new ConversationEnd(id,who,seat,first));
            ServerPlayNetworking.send(visitor,new ConversationEnd(b.getUUID(),who,seat,next));
            ServerPlayNetworking.send(visitor,new ConversationEnd(id,baker.getUUID(),seat,next));
        });
        client.waitTicks(6);
        check(offer()==next,"stale withdrawal cancelled another page");
        key(InputConstants.KEY_APOSTROPHE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"did not stow the fresh turn");
        server(()->barrier(true));
        delayed(next); // an answer already in transit before the door shut
        server(()->{
            barrier(false);
            check(!FolkTalk.listening(visitor,tenant) && FolkTalk.listening(b,baker),"held turn survived rejection");
            b.choose(b.ticket(),0);
        });
        key(InputConstants.KEY_APOSTROPHE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"walk key restored a withdrawn offer");
        server(()->visitor.setGameMode(GameType.SPECTATOR));
        System.out.println("Visitor door verified in open and held visits, spectator denied, old withdrawals ignored");
    }
    private void changeOfDesk(){
        // Keep the actual entity number and UUID while changing the
        // authored post. Both customers have route 1 and context 0.
        var post=new OathholdCitizen[1];
        server(()->{
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
            visitor.resetFallDistance();
            post[0]=performer(33,1.5,.5);
        });
        try{
            int id=post[0].getId();
            client.waitFor(mc->!mc.player.isSpectator() && mc.level.getEntity(id)!=null,50);
            server(()->check(FolkTalk.greet(visitor,post[0]),"first window"));
            long stale=offer();
            var recent=client.computeOnClient(mc->SpeakingPace.recent());
            server(()->{
                var guest=new Visitor(level,"ThirdWindow",.5);
                check(FolkTalk.greet(guest,post[0]) && guest.words().contains("I'll help you choose."),"first fallback visit");
                var asked=guest.recent();
                String ticket=guest.ticket();
                var next=SillFolk.get(36);
                var job=next.post();
                post[0].configure(job.archetype(),job.lx(),job.ly(),job.lz(),new BlockPos(1,169,0),job.tether());
                check(post[0].atSill()==next && post[0].getId()==id,"fixture replaced entity");
                guest.choose(ticket,1);
                check(!FolkTalk.listening(guest,post[0]) && guest.pages.size()==1 && guest.recent().equals(asked)
                    && SmallKindnesses.list(guest).page(next.pair())==0,"fallback accepted the old desk's decision");
                check(FolkTalk.listening(visitor,post[0]),"other listener's offer was cancelled");
            });
            key(InputConstants.KEY_1);
            client.waitFor(mc->mc.gui.screen()==null,24);
            check(client.computeOnClient(mc->SpeakingPace.recent().equals(recent)),"the rejected reply entered the journal");
            server(()->{
                check(!FolkTalk.listening(visitor,post[0]) && SmallKindnesses.list(visitor).page(SillFolk.get(36).pair())==0,
                    "Java accepted the old desk's decision");
                check(FolkTalk.greet(visitor,post[0]),"fresh greeting was blocked");
            });
            long fresh=offer();
            delayed(stale);
            check(stale!=fresh && offer()==fresh,"withdrawn ticket consumed a new visit");
            var input=client.getInput();
            try{
                input.pressKey(InputConstants.KEY_1);
                client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen s && s.offer()!=fresh,25);
                long next=offer();
                // Force the same SDL repeat that arrives while a key is held,
                // after the server has already sent the next question.
                client.runOnClient(mc->mc.keyboardHandler.keyPress(mc.getWindow().handle(),InputConstants.REPEAT,
                    new net.minecraft.client.input.KeyEvent(InputConstants.KEY_1,0,0)));
                client.waitTicks(7);
                check(offer()==next,"one held key answered two questions");
            }finally{input.releaseKey(InputConstants.KEY_1);}
            long again=offer();
            key(InputConstants.KEY_1);
            client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen s && s.offer()!=again,25);
            server(()->check(SmallKindnesses.list(visitor).page(SillFolk.get(36).pair())==1,"fresh decision refused"));
            key(InputConstants.KEY_ESCAPE);
            System.out.println("Visitor changed desk, old Java and simulated chat answers withdrew, new visitor decision accepted");
        }finally{
            server(()->{
                post[0].discard();
                visitor.setGameMode(GameType.SPECTATOR);
            });
        }
    }
    private void competingVoices(){
        // Real registered performances, deliberately staged together to
        // exercise admission when the public speaker is much nearer.
        var cast=new OathholdCitizen[3];
        var ids=new int[3];
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        client.runOnClient(mc->{if(hidden)mc.gui.hud.toggle();});
        String missed="I put the short red spool back in its drawer.";
        String seen="I still have the long one.";
        try{
            server(()->{
                visitor.setGameMode(GameType.SURVIVAL);
                visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
                visitor.resetFallDistance();
                cast[0]=performer(11,-2,-1);
                cast[1]=performer(12,1.8,1.51);
                cast[2]=performer(10,3,1.8);
                for(int i=0;i<3;i++)ids[i]=cast[i].getId();
            });
            client.waitFor(mc->mc.player!=null && !mc.player.isSpectator()
                && mc.level.getEntity(ids[0])!=null && mc.level.getEntity(ids[1])!=null && mc.level.getEntity(ids[2])!=null,60);
            server(()->check(FolkTalk.greet(visitor,tenant),"busy reader"));
            offer();
            server(()->Aside.to(visitor,cast[1],"Esme",missed,false));
            client.waitFor(mc->StreetVoices.remark().equals(missed),20);
            check(client.computeOnClient(mc->!StreetVoices.captioning(ids[1]) && SpeakingPace.recent().stream()
                .noneMatch(c->c.getString().contains(missed))),"recorded text behind another conversation");
            server(()->Aside.to(visitor,cast[1],"Esme",seen,false));
            client.waitFor(mc->StreetVoices.remark().equals(seen),20);
            key(InputConstants.KEY_ESCAPE);
            client.waitFor(mc->StreetVoices.captioning(ids[1]),20);
            check(client.computeOnClient(mc->SpeakingPace.recent().stream()
                .filter(c->c.getString().contains(seen)).count()==1),"visible remark missing or repeated");
            server(()->{
                check(visitor.distanceToSqr(cast[1])<.21*visitor.distanceToSqr(cast[0]),"street voice is not nearer");
                check(Utterance.begin(cast[0],visitor,null,"hua/want",Utterance.PRIVATE)>0,"quiet line missing");
                check(Utterance.begin(cast[1],cast[2],null,"esme/cover",Utterance.STREET)>0,"public line missing");
            });
            client.waitFor(mc->StreetVoices.status(ids[0])!=null && StreetVoices.status(ids[1])!=null,35);
            client.waitTicks(4);
            check(client.computeOnClient(mc->StreetVoices.captioning(ids[0])
                && StreetVoices.status(ids[1])!=null && SpeakingPace.recent().stream()
                .noneMatch(c->c.getString().contains(missed))),"a nearer voice covered a private reply");
            server(()->Utterance.stop(cast[0]));
            client.waitFor(mc->StreetVoices.captioning(ids[1]) && StreetVoices.status(ids[1])!=null,20);
            System.out.println("Visitor heard Hua over nearby Esme, then Esme resumed. Only visible text in history.");
            arriveMidSentence(cast[1],cast[2]);
            spectator(cast[1],cast[2]);
        }finally{
            server(()->{
                for(var person:cast)if(person!=null){Utterance.stop(person);person.discard();}
                visitor.setGameMode(GameType.SPECTATOR);
            });
            client.runOnClient(mc->{if(mc.gui.hud.isHidden()!=hidden)mc.gui.hud.toggle();});
        }
    }
    private void arriveMidSentence(OathholdCitizen speaker,OathholdCitizen companion){
        boolean before=client.computeOnClient(mc->mc.options.showSubtitles().get());
        var label=new java.util.concurrent.atomic.AtomicReference<String>();
        var line=Speech.get("esme/fish");
        net.minecraft.client.sounds.SoundEventListener capture=(sound,event,range)->{
            if(sound.getIdentifier().equals(dev.wildercord.Wildercord.id(line.event())) && event.getSubtitle()!=null)
                label.set(event==sound.getSoundEvent()?event.getSubtitle().getString():"inconsistent repeat cue");
        };
        client.runOnClient(mc->{
            mc.options.showSubtitles().set(true);
            mc.getSoundManager().addListener(capture);
        });
        try{
            // Let the previous text-only aside finish. If two voices
            // compete, the background speaker still needs the full text.
            client.waitFor(mc->StreetVoices.remark().isEmpty(),120);
            lateVoice(speaker,companion,label);
        }finally{
            client.runOnClient(mc->{
                mc.getSoundManager().removeListener(capture);
                mc.options.showSubtitles().set(before);
            });
        }
    }
    private void lateVoice(OathholdCitizen speaker,OathholdCitizen companion,
                           java.util.concurrent.atomic.AtomicReference<String> label){
        // A genuine late arrival through Utterance.emit on the next
        // seven-tick hearing check. The server never resends the opening.
        int id=speaker.getId();
        server(()->{
            Utterance.stop(speaker);
            visitor.teleportTo(level,1.5,169,8.5,java.util.Set.of(),180,0,false);
            check(visitor.distanceToSqr(speaker)>36,"visitor never left earshot");
            check(Utterance.begin(speaker,companion,null,"esme/fish",Utterance.QUIET)>65,"missing fishing line");
        });
        client.waitTicks(17);
        check(client.computeOnClient(mc->StreetVoices.status(id)==null),"heard a quiet speaker from outside");
        server(()->{
            visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
            check(Utterance.speaking(speaker) && visitor.hasLineOfSight(speaker),"no line to join");
        });
        client.waitFor(mc->{
            var cue=StreetVoices.status(id);
            return cue!=null && cue.key().equals("esme/fish") && StreetVoices.captioning(id)
                && (!cue.channel() || cue.resumedAt()>0);
        },42);
        client.runOnClient(mc->{
            var cue=StreetVoices.status(id);
            check(cue!=null && cue.submitted() && cue.ms()>=400,"late arrival did not submit the voice");
            if(cue.channel())check(cue.resumedAt()>=400 && cue.resumedAt()<=cue.ms()+5,
                "mixer played the opening instead of the current syllable "+cue);
            if(cue.channel() || label.get()!=null)
                check("Esme Tal".equals(label.get()),"missing or repeated directional speech "+label.get());
            System.out.println("Visitor reentered earshot mid-line "+cue+" directional subtitle "+label.get());
        });
        server(()->Utterance.stop(speaker));
        client.waitFor(mc->StreetVoices.status(id)==null,20);
    }
    private void spectator(OathholdCitizen speaker,OathholdCitizen companion){
        int id=speaker.getId();
        server(()->check(Utterance.begin(speaker,visitor,null,"esme/trust",Utterance.PRIVATE)>0,"private voice"));
        client.waitFor(mc->{
            var voice=StreetVoices.status(id);
            return voice!=null && voice.key().equals("esme/trust");
        },30);
        server(()->visitor.setGameMode(GameType.SPECTATOR));
        client.waitFor(mc->mc.player.isSpectator() && StreetVoices.status(id)==null,20);
        client.waitTicks(3);
        server(()->{
            check(!Utterance.speaking(speaker),"a private speaker continued after the listener left");
            check(Utterance.begin(speaker,companion,null,"esme/shoes",Utterance.STREET)>0,"public speech");
            check(Utterance.begin(speaker,visitor,null,"esme/trust",Utterance.PRIVATE)==0,
                "a spectator acquired another private line");
        });
        client.waitFor(mc->{
            var voice=StreetVoices.status(id);
            return voice!=null && voice.key().equals("esme/shoes");
        },30);
        System.out.println("Visitor spectator change withdrew Esme's private line and preserved her public one");
    }
    private void translatedReply(){
        var guest=new Visitor(level,"FoldedLetter",.5);
        String west="I can bring the missing bread to the western counter before supper.";
        String east="I can bring the missing bread to the eastern counter after the market closes.";
        String wide="¿Podemos vernos en el muelle después de la última barca?";
        var labels=java.util.List.of(west,"Show me.",east,wide);
        var form=VisitorChoices.arrange(tenant.getName().getString(),"The missing loaf",labels);
        check(form.buttons().size()==4 && form.body().contains("1. "+west) && form.body().contains("3. "+east)
            && form.body().contains("4. "+wide),"a wrapped form lost the end of a reply");
        var page=new FolkTalk.Say(tenant.getId(),344L,true,Component.literal("The missing loaf"),
            Component.literal("Which counter?"),labels.stream().<Component>map(Component::literal).toList(),0);
        BedrockConversation.show(guest,tenant,page,(person,answer)->check(answer.choice()==FolkTalk.CLOSE,
            "reading the long replies spent the offer"));
        String message=guest.words();
        for(int i=0;i<labels.size();i++){
            String full=(i+1)+". "+labels.get(i);
            check(message.contains(full) && message.indexOf(full)==message.lastIndexOf(full),
                "ordinary chat shortened or repeated a choice");
        }
        guest.choose(guest.ticket(),0);
        System.out.println("Visitor private chat and scrollable form content agree on the four reply numbers");
    }
    private void recentLetters(){
        var owner=new Visitor(level,"LinenVisitor",.5);
        var second=new Visitor(level,"DeskVisitor",1.5);
        check(FolkTalk.greet(owner,tenant),"private recap greeting");
        var ticket=owner.ticket();
        String prompt=owner.recent();
        owner.command("talk");
        check(owner.recent().equals(prompt) && owner.ticket().equals(ticket),"rereading duplicated or spent a turn");
        owner.choose(ticket,1);
        String branch=owner.recent();
        check(branch.contains("How's your day?") && !branch.contains("When can I find you?") &&
            !branch.contains("/wc reply"),"private recap lost or answered the branch");
        check(FolkTalk.listening(owner,tenant),"recap consumed current choices");
        var active=owner.ticket();
        owner.choose(ticket,1);
        check(owner.recent().equals(branch) && owner.ticket().equals(active),"stale reply changed the recap");
        owner.choose(active,0);
        check(owner.recent().equals(branch) && !FolkTalk.inConversation(owner),"recap reopened the visit");
        for(int i=0;i<5;i++)Aside.to(owner,tenant,"At the window","Mind spool "+i+".",true);
        String latest=owner.recent();
        check(latest.contains("Mind spool 4.") && !latest.contains("Mind spool 0.") &&
            latest.contains("/wc talk recent 2"),"recent aside paging");
        owner.command("talk recent 2");
        check(owner.recaps.getLast().contains("Mind spool 0."),"missing older asides");
        second.command("talk recent");
        var back=new Visitor(level,owner.getGameProfile(),.5);
        back.command("talk recent");
        check(second.recaps.isEmpty() && back.recaps.isEmpty(),"recap crossed a visitor or a new connection");
        System.out.println("Visitor recap verified for chat, prior turns and five asides, no transfer or new offer");
    }
    private void reconnect(){
        // Model quick re-entry on two connection objects. Neither
        // simulated visitor registers a duplicate name in PlayerList.
        var back=new Visitor(level,a.getGameProfile(),.5);
        check(FolkTalk.greet(a,tenant) && FolkTalk.greet(back,tenant),"rejoining visitor refused");
        check(!FolkTalk.listening(a,tenant) && FolkTalk.listening(back,tenant),"two sessions for the same guest");
        a.choose(a.ticket(),0);
        check(!FolkTalk.greet(b,tenant),"old disconnect released the returning guest's seat");
        back.choose(back.ticket(),1);
        check(back.words().contains("When can I find you?"),"rejoined guest lost their first reply");
        back.choose(back.ticket(),0);
        check(FolkTalk.greet(b,tenant),"returning guest could not release the seat");
        b.choose(b.ticket(),0);
        System.out.println("Visitor reconnect verified with simulated old and new connection objects");
    }
    @Override protected void record(){
        square("visitors",9);
        server(()->{
            tenant=resident(Archetype.TOWNSFOLK,643,-943,0);
            baker=resident(Archetype.BAKER_COOK,652,-949,3);
            a=new Visitor(level,"SageVisitor",.5);
            b=new Visitor(level,"CoveVisitor",3.5);
            check(FolkTalk.greet(a,tenant) && a.pages.size()==1 && b.pages.isEmpty(),"greeting delivery");
            check(!FolkTalk.greet(b,tenant),"claimed somebody else's private visit");
            check(FolkTalk.greet(b,baker) && b.pages.size()==1,"parallel teller");
            check(a.words().contains("How's your day?"),"missing personal choices "+a.words());
            String one=a.ticket(),two=b.ticket();
            b.choose(one,1);
            check(b.pages.size()==1 && b.ticket().equals(two) && FolkTalk.listening(b,baker),"foreign ticket");
            a.command("talk");
            check(a.pages.size()==2 && one.equals(a.ticket()),"resume changed turn");
            a.choose(one,1);
            check(a.pages.size()==3 && !a.ticket().equals(one) && a.words().contains("When can I find you?"),
                "did not follow the actual resident branch");
            a.choose(one,1);
            check(a.pages.size()==3,"replay accepted");
            a.choose(a.ticket(),0);
            check(!FolkTalk.inConversation(a) && FolkTalk.inConversation(b),"leave crossed visitors");
            check(FolkTalk.greet(a,tenant),"could not return");
            var wall=new BlockPos(0,170,1);
            level.setBlock(wall,Blocks.STONE.defaultBlockState(),3);
            a.choose(a.ticket(),1);
            check(!FolkTalk.listening(a,tenant) && a.pages.size()==4,"answered through wall");
            level.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
            check(FolkTalk.greet(a,tenant),"speaker stayed occupied");
            a.snapTo(.5,169,9.5,180,0);
            a.choose(a.ticket(),1);
            check(!FolkTalk.listening(a,tenant) && a.pages.size()==5,"answered after leaving");
            check(FolkTalk.greet(b,tenant) && !FolkTalk.listening(b,baker),"switch retained previous speaker");
            b.choose(two,1);
            check(b.pages.size()==2 && FolkTalk.listening(b,tenant),"previous speaker replay");
            b.choose(b.ticket(),0);
            check(!FolkTalk.inConversation(b),"did not leave second visit");
            a.snapTo(.5,169,2.5,180,0);
            signals(a);
            privateDirections();
            recentLetters();
            translatedReply();
            System.out.println("Visitor fallback verified in a Java test world with two simulated visitors");
        });
        switchWhileWalking();
        server(this::reconnect);
        withdrawn();
        changeOfDesk();
        competingVoices();
    }
}
