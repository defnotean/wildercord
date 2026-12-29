package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.lore.LoreJournalScreen;
import dev.wildercord.client.SpeakingPace;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.sites.oathhold.*;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.StreetPerformance.*;

/** Real clocks, no freeze. Wait for the east crossing, overhear the
 * exchange from the pavement, offer to bring string, come back to
 * find a different person covering the till, then reopen the world. */
public class AStitchedSleeveTest extends FourTradesTest {
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 57;}
    @Override protected int delay(boolean first){return first?63:12;}
    protected final int[] ids=new int[3];
    protected final UUID[] people=new UUID[3];
    private int count;
    private final Set<String> lines=new LinkedHashSet<>(),playing=new LinkedHashSet<>();
    protected void reveal(){
        client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
    }
    protected String look(){return client.computeOnClient(this::look);}
    protected String look(net.minecraft.client.Minecraft mc){
            var page=new StringBuilder();
            for(int id:ids){
                var pose=StreetVoices.status(id);
                if(pose==null)continue;
                if(lines.add(pose.key()))System.out.println("SLEEVE started "+pose+" tick="+mc.level.getGameTime());
                if(pose.playing())playing.add(pose.key());
                if(!page.isEmpty())page.append(",");
                page.append(pose.key()).append("/").append(pose.ms());
            }
            return page.toString();
    }
    protected void exposure(StreetSoundRoll roll){
        String tag=String.format(java.util.Locale.ROOT,"east_%04d",count++);
        if(roll.enabled()){
            client.runOnClient(mc->roll.render(mc,tag,look(mc)));
            roll.throttle();
        }else client.takeScreenshot(TestScreenshotOptions.of(tag).disableCounterPrefix());
    }
    protected void names(){
        for(int i=0;i<3;i++){
            var a=cast(level,i+10);
            check(a!=null && a.isAlive(),"missing role "+(i+10));
            ids[i]=a.getId();people[i]=a.getUUID();
            System.out.println("SLEEVE cast "+a.getId()+" "+a.getName().getString()+" "+a.position());
        }
    }
    private void checkBag(int i,int n){
        var item=user().getInventory().getItem(i);
        check(n==0?item.isEmpty():item.is(Items.STRING) && item.getCount()==n,"string in "+i+" "+item);
    }
    protected void openStreet(){
        street("cast",-192,96,-81,207,true);
        time(7024);
        view("window",-136.754,2.624,158.454,-139.098,2.435,157.691);
        loaded(-139,1,157);
        server(()->{
            names();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            var named=new ItemStack(Items.STRING);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Grandmother's thread"));
            p.getInventory().setItem(4,named);
        });
        reveal();
        // Select through the game. Changing only the server's index leaves
        // an empty hand on one side when the first gift fills slot zero.
        client.getInput().pressKey(o->o.keyHotbarSlots[8]);
        client.waitTicks(5);
        check(client.computeOnClient(mc->mc.player.getInventory().getSelectedSlot()==8),"hotbar before visit");
        server(()->check(user().getInventory().getSelectedSlot()==8,"empty hand before visit"));
        time(8341);
        world.getServer().waitFor(s->turn(level)>=0,714);
        client.waitTicks(2);
        reveal();
    }
    private void logKey(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(3);
    }
    private void heard(){
        var recent=client.computeOnClient(mc->SpeakingPace.recent().stream().map(Component::getString).toList());
        int previous=-1;
        for(var key:lines){
            var line=Speech.get(key);
            String expected=line.speaker()+"   "+line.words();
            int index=recent.indexOf(expected);
            check(index>previous && index==recent.lastIndexOf(expected),"missing, repeated or reordered caption "+key);
            previous=index;
        }
        System.out.println("SLEEVE recorded "+lines.size()+" visible turns in order, once each");
    }
    private void journal(){
        var recent=client.computeOnClient(mc->SpeakingPace.recent().stream().map(Component::getString).toList());
        logKey(InputConstants.KEY_H);
        client.waitForScreen(LoreJournalScreen.class);
        logKey(InputConstants.KEY_L);
        client.runOnClient(mc->{
            var paper=(LoreJournalScreen)mc.gui.screen();
            var words=paper.text("talk");
            check(paper.tab().equals("talk") && words.size()>=recent.size()
                && words.subList(words.size()-recent.size(),words.size()).equals(recent),"overheard lines missing from Talk");
            check(paper.getNarrationMessage().getString().contains(recent.getLast()),"latest speaker missing from narration");
        });
        picture("east_journal");
        logKey(InputConstants.KEY_HOME);
        logKey(InputConstants.KEY_END);
        logKey(InputConstants.KEY_H);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"could not close Talk");
        System.out.println("SLEEVE local history readable before greeting anyone");
    }
    private void transcript(){
        long offer=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        logKey(InputConstants.KEY_L);
        logKey(InputConstants.KEY_PAGEUP);
        picture("east_overheard");
        logKey(InputConstants.KEY_L);
        check(offer==client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer()),"reading chose a reply");
    }
    private void carryDirections(){
        // Hua speaks the opening sentence. Her deadline is printed on
        // the same page. Tuck the offer before her voice reaches the end.
        String line=Speech.get("hua/want").words();
        var before=client.computeOnClient(mc->SpeakingPace.recent().stream().map(Component::getString)
            .filter(message->message.contains(line)).toList());
        check(!before.isEmpty() && before.getLast().contains("By lunch tomorrow"),"missing Hua's directions");
        long offer=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        logKey(InputConstants.KEY_APOSTROPHE);
        client.waitFor(mc->mc.gui.screen()==null && StreetVoices.captioning(ids[1])
            && StreetVoices.status(ids[1])!=null && StreetVoices.status(ids[1]).key().equals("hua/want"),20);
        picture("east_carry_directions");
        logKey(InputConstants.KEY_APOSTROPHE);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen book
            && book.offer()==offer && SpeakingPace.recent().stream().map(Component::getString)
            .filter(message->message.contains(line)).toList().equals(before)),"repeated Hua's line or lost her deadline");
        System.out.println("SLEEVE private deadline kept once through live speech and stow");
    }
    @Override protected void record(){
        openStreet();
        try(var roll=new StreetSoundRoll(client)){
        boolean film=roll.enabled();
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        int last=-2;
        for(int n=0;n<1420;n++){
            int step=world.getServer().computeOnServer(s->turn(level));
            if(step!=last){
                server(()->System.out.println("SLEEVE turn="+turn(level)+" valo="+cast(level,10).position()+
                    " hua="+cast(level,11).position()+" esme="+cast(level,12).position()+" sky="+level.getOverworldClockTime()));
                last=step;
            }
            if(film)exposure(roll);
            else {
                String spoke=look();
                if(!spoke.isEmpty() && n%13==0)exposure(roll);
            }
            if(step>=12 && lines.contains("hua/want") && look().isEmpty())break;
            if(world.getServer().computeOnServer(s->level.getGameTime())-start>1150)break;
            client.waitTicks(film?1:2);
        }
        }
        System.out.println("SLEEVE entire conversation "+count+" frames heard="+lines+" sound engine="+playing);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"ambient dialogue took over");
        check(lines.size()==12 && lines.contains("valo/shop") && lines.contains("hua/finger"),"cast "+lines);
        check(playing.containsAll(lines),"unplayed lines "+playing);
        heard();
        journal();
        server(()->{
            check(Life.history(user()).last(people[1],LifeHistory.Event.CONFIDENCE)!=null,"never heard Hua");
            check(Life.history(cast(level,10)).last(people[2],LifeHistory.Event.CONFIDENCE)!=null,"Valo didn't hear the story");
        });
        meet("Hua Pei","private",a->a.atSill()==SillFolk.get(11));
        transcript();
        pick(3);picture("burn");
        pick(1);picture("help");
        carryDirections();
        pick(1);picture("promise");
        server(()->check(ready(level,user()),"promise "+state(level)));
        leave();
        time(25691);
        view("next",-139.912,2.64,159.62,-139.12,2.41,156.136);
        for(int i=0;i<18;i++){
            if(world.getServer().computeOnServer(s->state(level).cover())==1)break;
            server(()->System.out.println("SLEEVE relief hua="+cast(level,11).position()+" esme="+cast(level,12).position()));
            client.waitTicks(27);
        }
        world.getServer().waitFor(s->state(level).cover()==1,88);
        picture("holding_the_till");
        server(()->{
            var a=cast(level,11);
            check(a.distanceTo(cast(level,12))>1,"space behind counter");
            check(!a.lighting() && ready(level,user()),"morning commitment");
            checkBag(4,1);
        });
        meet("Hua Pei","rest",a->a.atSill()==SillFolk.get(11));
        pick(3);pick(0);picture("named");
        server(()->{
            check(ready(level,user()),"accepted a named item");
            checkBag(4,1);user().getInventory().setItem(6,new ItemStack(Items.STRING,2));
        });
        pick(0);pick(0);picture("delivered");
        server(()->{
            checkBag(4,1);checkBag(6,1);
            check(!ready(level,user()),"did not deliver");
        });
        leave();
        view("away",-168,2.62,147,-166,2.25,144);
        time(76113);
        client.waitTicks(59);
        server(()->{
            check(settled(level,user()),"not settled "+state(level));
            System.out.println("SLEEVE outcome "+state(level));
        });
        view("return",-139.837,2.67,159.411,-139,2.437,156.003);
        meet("Hua Pei","returning",a->a.atSill()==SillFolk.get(11));
        pick(3);picture("word");
        leave();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var restored=save.open()){
            var server=restored.getServer();
            server.runOnServer(s->level=s.overworld());
            server.waitFor(s->cast(level,11)!=null && cast(level,12)!=null,609);
            server.runOnServer(s->{
                check(settled(level,user()),"lost outcome "+state(level));
                checkBag(4,1);checkBag(6,1);
                for(int i=1;i<3;i++){
                    var a=cast(level,10+i);
                    check(a.getUUID().equals(people[i]),"replacement");
                    var link=Life.toward(a,user().getUUID());
                    check(link.open(),"didn't remember me "+link);
                    System.out.println("SLEEVE reopened "+a.getName().getString()+" "+link);
                }
                check(Life.history(cast(level,11)).last(user().getUUID(),LifeHistory.Event.KEPT).cost()==1,"missing cost");
            });
            client.waitTicks(22);
            check(client.computeOnClient(mc->SpeakingPace.recent().stream()
                .noneMatch(s->s.getString().contains(Speech.get("hua/finger").words()))),"private transcript survived disconnect");
            picture("east_after");
        }
    }
}
