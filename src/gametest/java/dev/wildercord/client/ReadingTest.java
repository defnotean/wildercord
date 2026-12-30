package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.player.Spellbooks;
import dev.wildercord.content.WildercordItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.components.Button;
import dev.wildercord.world.sites.FourTradesTest;
import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.GameType;

public final class ReadingTest extends FourTradesTest {
    private int actor;
    private void key(int code){
        var input=client.getInput();
        try{input.pressKey(code);client.waitTicks(2);}
        finally{input.releaseKey(code);}
        client.waitTicks(5);
    }
    private void sizes(String tag,int w,int h,int scale,boolean large){
        client.runOnClient(mc->{
            SpeakingPace.large=large;
            mc.getWindow().setWindowed(w,h);
            mc.options.guiScale().set(scale);
            mc.resizeGui();
            var ui=mc.gui.screen();
            if(ui!=null)ui.resize(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        });
        client.waitTicks(13);
        client.runOnClient(mc->{
            var screen=(ConversationScreen)mc.gui.screen();
            double p=1.*screen.panelHeight()/screen.height;
            check(p<=(large?.45:.30),"coverage "+tag+" "+p);
            if(screen.answerCount()==6)check(screen.readableMeters(),"clipped meter in "+tag);
            System.out.println("READING "+tag+" "+screen.width+" x "+screen.height+" panel "+screen.panelHeight()+" fraction "+p);
        });
        picture(tag);
    }
    private void marigold(long offer,boolean legacy){
        // Actual pre- and post-edit wording against the live GUI font.
        // Only the client layout is exercised. No fake route is submitted.
        String first=legacy?"Let me wind one plain string round it.":"Tie on one plain string.";
        String second=legacy?"Fold the cuff of the torn glove over it.":"Fold over your old cuff.";
        var words=Component.literal("That nail held the ferry rope. Six of us clung to it. I need to feel it under my thumb, "+
            "but I’m through my last glove. How would you wrap it?");
        var labels=List.<Component>of(Component.literal(first),Component.literal(second),Component.literal("You and Nash decide."));
        server(()->ServerPlayNetworking.send(user(),new FolkTalk.Say(actor,offer,false,
            Component.literal("Marigold   ·   Pole 5"),words,labels,0)));
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen b && b.children().stream()
            .anyMatch(child->child instanceof Button button && button.getMessage().getString().equals(first)));
        String name=legacy?"original":"current";
        for(int i=0;i<3;i++){
            String tag="marigold_"+name+"_"+i;
            if(i==0)sizes(tag,1280,720,3,false);
            else if(i==1)sizes(tag,854,480,2,false);
            else sizes(tag,960,720,3,true);
            client.runOnClient(mc->{
                var screen=(ConversationScreen)mc.gui.screen();
                check(screen.answerCount()==labels.size() && screen.offer()==offer,"lost reply "+tag);
                for(int j=0;j<labels.size();j++)check(!screen.abbreviated(j),"truncated "+tag+" "+labels.get(j));
                System.out.println("READING "+tag+" full replies "+labels.stream().map(mc.font::width).toList()
                    +" contrast "+mc.options.highContrast().get());
            });
        }
    }
    private void loaves(long offer){
        var choices=List.<Component>of(Component.literal("Send the loaf in my hand."),Component.literal("Agree on the time."),
            Component.literal("Let each look after their own."),Component.literal("I'll leave you to it."));
        var words=Component.literal("I can bring the bread. Who's going to mind the counter?");
        server(()->ServerPlayNetworking.send(user(),new FolkTalk.Say(actor,offer,false,
            Component.literal("At the door"),words,choices,0)));
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen b && b.answerCount()==4);
        sizes("loaves_enlarged",960,720,3,true);
        client.runOnClient(mc->{
            var b=(ConversationScreen)mc.gui.screen();
            for(int i=0;i<4;i++)check(!b.abbreviated(i),"loaf reply "+i);
        });
    }
    private void briefTurn(long offer){
        var line=Component.literal("Walk with me?");
        server(()->ServerPlayNetworking.send(user(),new FolkTalk.Say(actor,offer,false,
            Component.literal("Copyist"),line,List.of(Component.literal("Of course."),Component.literal("Not today.")),0)));
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen s && s.words().equals(line));
        sizes("short_large",960,720,3,true);
        client.runOnClient(mc->{
            var screen=(ConversationScreen)mc.gui.screen();
            check(screen.panelHeight()<=55 && screen.answerCount()==2 && screen.offer()==offer,"unused second row");
        });
    }
    private static String spoken(ConversationScreen screen,String label){
        var button=screen.children().stream().filter(child->child instanceof Button b
            && b.getMessage().getString().startsWith(label)).map(child->(Button)child).findFirst().orElseThrow();
        var narration=new net.minecraft.client.gui.narration.ScreenNarrationCollector();
        narration.update(button::updateNarration,net.minecraft.client.gui.narration.NarrationTrigger.KEYBOARD);
        return narration.collectNarrationText(false);
    }
    private void focus(long offer){
        client.runOnClient(mc->mc.gui.screen().clearFocus());
        key(InputConstants.KEY_TAB);
        client.runOnClient(mc->{
            var screen=(ConversationScreen)mc.gui.screen();
            check(screen.focusedAnswer()==0 && screen.showingReply()==0,"first translation is not readable via Tab");
            var speech=spoken(screen,"The very long name");
            check(speech.contains("1. The very long name") && speech.contains("end of the grand avenue"),
                "narrator lost the number or end of the answer "+speech);
            check(spoken(screen,"×").contains(SpeakingPace.text("close_hint").getString()) &&
                spoken(screen,"···").contains(SpeakingPace.text("settings").getString()) &&
                spoken(screen,">").contains(SpeakingPace.text("next").getString()),"narrator read a symbol");
            System.out.println("READING narrator "+speech);
        });
        picture("focus");
        key(InputConstants.KEY_RIGHT);
        client.runOnClient(mc->{
            var screen=(ConversationScreen)mc.gui.screen();
            check(screen.focusedAnswer()==1 && screen.offer()==offer,"directional focus submitted or skipped a reply");
            screen.clearFocus();
        });
        double[] at=client.computeOnClient(mc->{
            var button=mc.gui.screen().children().stream().filter(c->c instanceof Button b &&
                b.getMessage().getString().startsWith("The very long name")).map(c->(Button)c).findFirst().orElseThrow();
            var scale=mc.getWindow().getGuiScale();
            return new double[]{(button.getX()+button.getWidth()*.5)*scale,(button.getY()+button.getHeight()*.5)*scale,scale};
        });
        client.getInput().setCursorPos(at[0],at[1]);
        client.waitTicks(5);
        client.runOnClient(mc->{
            var screen=(ConversationScreen)mc.gui.screen();
            var window=mc.getWindow();
            var mx=mc.mouseHandler.getScaledXPos(window);
            var my=mc.mouseHandler.getScaledYPos(window);
            System.out.println("READING hover at "+mx+", "+my+" active "+mc.isWindowActive()+" reply "+screen.showingReply());
            check(screen.showingReply()==0 && screen.offer()==offer,"mouse preview");
        });
        picture("hover");
        key(InputConstants.KEY_PAGEDOWN);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen s
            && s.lineIndex()>0 && s.showingReply()<0),"reading control hidden behind the preview");
        client.getInput().setCursorPos(at[0]+at[2],at[1]);
        client.waitTicks(5);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen s
            && s.lineIndex()>0 && s.showingReply()==0 && s.offer()==offer),"hover did not resume on pointer movement");
        client.getInput().setCursorPos(12,12);
    }
    private void preserved(long offer,int at,String stage){
        client.runOnClient(mc->{
            var s=(ConversationScreen)mc.gui.screen();
            check(s.displays(at) && s.offer()==offer && s.answerCount()==6,"lost the reading position "+stage);
            System.out.println("READING "+stage+" mark "+at+" on row "+s.lineIndex()+" of the same offer");
        });
    }
    private void continuity(long offer){
        key(InputConstants.KEY_PAGEDOWN);
        key(InputConstants.KEY_PAGEDOWN);
        int at=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).readingStart());
        check(at>0,"expected a noninitial page");
        key(InputConstants.KEY_L);
        key(InputConstants.KEY_PAGEUP);
        int history=client.computeOnClient(mc->{
            var s=(ConversationScreen)mc.gui.screen();
            check(s.getNarrationMessage().getString().startsWith(SpeakingPace.text("history").getString()),"log reads the live question");
            return s.readingStart();
        });
        sizes("log_reflow",960,720,3,true);
        check(client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).displays(history)),"log jumped to the last page");
        key(InputConstants.KEY_L);
        preserved(offer,at,"back from log");
        client.clickScreenButton("···");
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen().getNarrationMessage().getString()
            .startsWith(SpeakingPace.text("settings").getString())),"options read the live question");
        key(InputConstants.KEY_BACKSPACE);
        preserved(offer,at,"back from settings");
        key(InputConstants.KEY_APOSTROPHE);
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"stowed turn held the mouse");
        key(InputConstants.KEY_APOSTROPHE);
        client.waitForScreen(ConversationScreen.class);
        preserved(offer,at,"after walking");
        sizes("enlarged",800,480,2,true);
        preserved(offer,at,"larger");
        sizes("meter_minimum",960,720,3,true);
        preserved(offer,at,"minimum");
        sizes("wide",1680,720,2,false);
        preserved(offer,at,"wide");
        key(InputConstants.KEY_L);
        client.clickScreenButton(client.computeOnClient(mc->SpeakingPace.text("replay").getString()));
        client.waitTicks(4);
        preserved(offer,0,"deliberate replay");
    }
    private void subtitleStack(){
        client.runOnClient(mc->{
            SpeakingPace.large=true;
            mc.options.showSubtitles().set(true);
            mc.getWindow().setWindowed(960,720);
            mc.options.guiScale().set(3);
            mc.resizeGui();
        });
        client.waitTicks(12);
        String warning="¡El caballo se ha asustado! Quédate detrás del poste. El carro todavía no ha doblado la esquina.";
        server(()->{
            var person=(OathholdCitizen)level.getEntity(actor);
            check(FolkTalk.listening(user(),person),"resizing while walking ended the visit");
            var at=person.blockPosition();
            level.playSound(null,at,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.45F,1);
            level.playSound(null,at,SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,.5F,1);
            level.playSound(null,at,SoundEvents.HORSE_STEP_WOOD,SoundSource.NEUTRAL,.6F,1);
            Aside.to(user(),person,person.getName().getString(),warning,true);
        });
        client.waitFor(mc->StreetVoices.captioning(actor) && StreetVoices.remark().equals(warning),40);
        picture("walking_subtitles");
        client.runOnClient(mc->{
            int h=mc.getWindow().getGuiScaledHeight();
            int top=StreetVoices.walkingEdge(mc,h)+3;
            check(mc.gui.screen()==null && SpeakingPace.textScale()>1 && mc.options.highContrast().get()
                && mc.options.showSubtitles().get(),"lost accessibility settings");
            check(top>=h/2+6 && top<h-74,"warning obscured the crosshair or subtitle stack at "+top);
            System.out.println("READING enlarged warning starts at "+top+" of "+h+" with subtitles enabled");
        });
        client.waitTicks(59);
        picture("walking_subtitles_next");
    }
    private void crowded(){
        // A raised spell panel moves the vanilla subtitle stack into
        // the same strip the warning would otherwise use.
        var saved=new ItemStack[]{ItemStack.EMPTY};
        String shout="El caballo sigue aquí. ¡Espera a que pase!";
        server(()->{
            var person=(OathholdCitizen)level.getEntity(actor);
            check(FolkTalk.listening(user(),person),"lost offer before the tool warning");
            saved[0]=Spellbooks.cord(user()).copy();
            Spellbooks.setCord(user(),new ItemStack(WildercordItems.ECHO_CORD));
            user().sendOverlayMessage(Component.literal("Mind the reins."));
            level.playSound(null,person.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.55F,1);
            level.playSound(null,person.blockPosition(),SoundEvents.HORSE_STEP_WOOD,SoundSource.NEUTRAL,.6F,1);
            Aside.to(user(),person,person.getName().getString(),shout,true);
        });
        try{
            client.waitFor(mc->StreetVoices.captioning(actor) && StreetVoices.remark().equals(shout)
                && ReadingArea.panelTop()>0 && ReadingArea.subtitleBottom()>0,45);
            client.runOnClient(mc->{
                int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();
                var area=ReadingArea.available(mc,w,h,52);
                check(mc.gui.screen()==null && area.bottom()<=h-76,"action bar obscured");
                check(area.width()<ReadingArea.panelLeft() || area.bottom()<ReadingArea.panelTop(),"covered the Cord");
                check(ReadingArea.subtitleBottom()<ReadingArea.panelTop(),"bottom subtitle on the Cord");
                System.out.println("READING clear "+area+" panel "+ReadingArea.panelLeft()+", "+ReadingArea.panelTop()
                    +" subtitle ends at "+ReadingArea.subtitleBottom());
            });
            picture("walking_cord");
            key(InputConstants.KEY_APOSTROPHE);
            client.waitForScreen(ConversationScreen.class);
            server(()->level.playSound(null,user().blockPosition(),SoundEvents.WOODEN_DOOR_OPEN,SoundSource.BLOCKS,.5F,1));
            client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen s
                && ReadingArea.subtitleBottom()>0 && ReadingArea.subtitleBottom()<s.panelTop(),35);
            check(client.computeOnClient(mc->!StreetVoices.captioning(actor)),"ambient text hid a private choice");
            picture("book_subtitles");
            key(InputConstants.KEY_APOSTROPHE);
            check(client.computeOnClient(mc->mc.gui.screen()==null),"held controls still captured after subtitles");
        }finally{
            server(()->Spellbooks.setCord(user(),saved[0]));
        }
    }
    private void danger(){
        // Only the actor's real offer is held. The local warning takes
        // precedence over it, then actual damage must clear both ends.
        key(InputConstants.KEY_APOSTROPHE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"walking controls still captured");
        server(()->{
            var person=(OathholdCitizen)level.getEntity(actor);
            check(FolkTalk.listening(user(),person),"offer lost before warning");
            Aside.to(user(),person,person.getName().getString(),
                "¡Cuidado con el carro! Ponte junto a la pared hasta que pase.",true);
        });
        client.waitFor(mc->StreetVoices.captioning(actor),40);
        picture("walking_warning");
        subtitleStack();
        crowded();
        server(()->{
            check(user().hurtServer(level,level.damageSources().generic(),1),"hit rejected");
            check(!FolkTalk.listening(user(),(OathholdCitizen)level.getEntity(actor))
                && !FolkTalk.inConversation(user()),"server waited for a client close after damage");
        });
        client.waitTicks(12);
        key(InputConstants.KEY_APOSTROPHE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"wounded visitor resumed a stale turn");
        server(()->check(!FolkTalk.listening(user(),(OathholdCitizen)level.getEntity(actor)),"danger left an offer live"));
        System.out.println("READING warning during walk, injury dismissed the original turn");
    }
    private void stress(){
        // Keep the speaker in an actual conversation across the
        // translation test. The only reply here is Escape.
        long offer=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        marigold(offer,true);
        marigold(offer,false);
        loaves(offer);
        briefTurn(offer);
        server(()->{
            var body=Component.literal(("Hay que guardar las cartas antes de que llegue la primera barca. "+
                "La tinta tarda en secarse y el patrón siempre salpica en el último peldaño. "+
                "On the quay, two friends put their coats over the letters. ").repeat(4));
            var label=Component.literal("The very long name of a household beyond the western end of the grand avenue");
            List<Component> answers=List.of(label,Component.literal("Naar de brug"),Component.literal("Tomorrow"),
                Component.literal("Ask about the landing"),Component.literal("¿Podemos vernos en el muelle?"),Component.literal("Wait"));
            ServerPlayNetworking.send(user(),new FolkTalk.Say(actor,offer,false,label,body,answers,
                17|(62<<7)|(84<<14)|(41<<21)));
        });
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen page && page.words().getString().startsWith("Hay que"));
        sizes("narrow",800,480,2,false);
        key(InputConstants.KEY_PAGEDOWN);
        check(client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).lineIndex()>0),"next lines");
        key(InputConstants.KEY_PAGEUP);
        check(client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).lineIndex()==0),"first lines");
        focus(offer);
        continuity(offer);
        key(InputConstants.KEY_ESCAPE);
    }
    @Override protected void record(){
        street("readers",-96,-16,-17,63,true);
        time(3487);
        var f=SillFolk.get(33);
        int x=f.post().lx(),z=f.post().lz();
        view("work",x+.137,2.61,z-4.221,x,2.43,z);
        loaded(x,0,z);
        server(()->actor=level.getEntitiesOfClass(OathholdCitizen.class,user().getBoundingBox().inflate(32),a->a.atSill()==f).getFirst().getId());
        int scale=client.computeOnClient(mc->mc.options.guiScale().get());
        boolean high=client.computeOnClient(mc->mc.options.highContrast().get());
        boolean subtitles=client.computeOnClient(mc->mc.options.showSubtitles().get());
        boolean large=client.computeOnClient(mc->SpeakingPace.large);
        boolean auto=client.computeOnClient(mc->SpeakingPace.auto);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        try{
            client.runOnClient(mc->SpeakingPace.auto=false);
            meet(f.name(),"short",a->a.atSill()==f);
            sizes("regular",1280,720,3,false);
            key(InputConstants.KEY_L);
            picture("log");
            key(InputConstants.KEY_L);
            client.runOnClient(mc->{if(hidden)mc.gui.hud.toggle();});
            key(InputConstants.KEY_APOSTROPHE);
            check(client.computeOnClient(mc->mc.gui.screen()==null),"mouse released");
            var pos=client.computeOnClient(mc->mc.player.position());
            var k=client.getInput();
            try{k.holdKey(o->o.keyDown);client.waitTicks(6);}
            finally{k.releaseKey(o->o.keyDown);}
            picture("walking");
            double distance=client.computeOnClient(mc->mc.player.position().distanceTo(pos));
            check(distance>.12,"walked "+distance);
            key(InputConstants.KEY_APOSTROPHE);
            client.waitForScreen(ConversationScreen.class);
            pick(0);
            server(()->check(SmallKindnesses.list(user()).page(f.pair())==1,"original offer survived"));
            sizes("second",1280,720,2,false);
            key(InputConstants.KEY_ESCAPE);
            server(()->check(!FolkTalk.listening(user(),(OathholdCitizen)level.getEntity(actor)),"closed"));
            client.runOnClient(mc->mc.options.highContrast().set(true));
            // Contrast swaps a resource pack. The screen can receive input
            // several seconds before the loading overlay fades out.
            client.waitTicks(5);
            for(int i=0;i<120 && client.computeOnClient(mc->mc.gui.overlay()!=null);i++)client.waitTicks(3);
            check(client.computeOnClient(mc->mc.gui.overlay()==null),"pack still loading");
            meet(f.name(),"after_reload",a->a.atSill()==f);
            stress();
            server(()->check(!FolkTalk.listening(user(),(OathholdCitizen)level.getEntity(actor)),"large page closed"));
            meet(f.name(),"before_warning",a->a.atSill()==f);
            danger();
            System.out.println("READING walked "+distance+" and kept the original reply");
        }finally{
            client.runOnClient(mc->{
                mc.gui.setScreen(null);
                SpeakingPace.large=large;
                SpeakingPace.auto=auto;
                if(mc.gui.hud.isHidden()!=hidden)mc.gui.hud.toggle();
                mc.options.showSubtitles().set(subtitles);
                mc.options.highContrast().set(high);
                mc.options.guiScale().set(scale);
                mc.getWindow().setWindowed(1280,720);
                mc.resizeGui();
            });
            server(()->user().setGameMode(GameType.SPECTATOR));
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
