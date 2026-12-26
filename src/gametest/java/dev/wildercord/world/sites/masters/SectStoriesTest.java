package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectVoice;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

/** Speak to classmates using the normal use binding, make a choice,
 * hear the other side, save the school and return to the same person. */
public final class SectStoriesTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private String first,second;
    private int seed;
    private AABB bounds;

    @Override protected int fieldOfView(){return 58;}
    @Override protected int distance(){return 10;}

    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    @Override protected void verify(){
        bounds=new AABB(pos(-76,-1,-31),pos(76,13,31));
        discover();
        first=roll.get(SectCast.NOVICE).visitorKey(SectCast.NOVICE);
        second=roll.get(SectCast.RUNNER).visitorKey(SectCast.RUNNER);
        seed=roll.get(SectCast.NOVICE).campus();
        for(var m:roll.values()){
            var voice=new SectVoice(m);
            var book=VisitorBook.EMPTY;
            check(voice.key().equals(m.visitorKey(m.person())),"speaker");
            check(voice.page(0,book).menu().size()==4,"topics");
            for(int step=1;step<=3;step++){
                var page=voice.page(step,book);
                check(page.remember()==step,"continue "+step);
                book=book.with(voice.key(),page.remember());
                check(voice.page(0,book).menu().getFirst().next()==step,"return to page");
            }
            for(int path:List.of(4,5)){
                var ending=voice.page(path,book);
                check(ending.remember()==path,"answer");
                var memory=book.with(voice.key(),ending.remember());
                check(voice.page(0,memory).menu().getFirst().next()==9,"revisit");
            }
        }
    }

    private void discover(){
        roll.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds))roll.put(m.person(),m);
        check(roll.size()==21,"population after load "+roll.size());
    }

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("letters",SchoolCourtPiece.campus(upper,-6),-6);
        scale(2);
        client.waitTicks(70);
        meet(SectCast.NOVICE);
        read("greeting","breakfast");
        mouse("Tell me your story");
        read("ferry","ferry");
        key(1);
        read("rescue","rope");
        leave();
        server(()->{
            check(FolkTalk.book(user()).find(first)==2,"remember chapter");
            check(roll.get(SectCast.NOVICE).duty()==SectDuty.DRILL,"back to work");
        });
        meet(SectCast.NOVICE);
        key(1);
        read("return","rope");
        key(1);
        read("question","footrace");
        client.runOnClient(mc->ClientPlayNetworking.send(new FolkTalk.Reply(-101,2)));
        client.waitTicks(3);
        server(()->check(FolkTalk.book(user()).find(first)==3,"refuse an unknown offer"));
        key(2);
        read("answer","kitchen");
        key(1);
        read("friend",SectCast.RUNNER.nameIn(seed));
        leave();
        scale(4);
        meet(SectCast.RUNNER);
        read("runner","bridge");
        key(3);
        read("other_side",SectCast.NOVICE.nameIn(seed));
        key(1);
        read("kitchen","flour");
        key(2);
        key(4);
        read("home","Hessa");
        key(1);
        read("challenge","duelist");
        leave();
        server(()->{
            check(FolkTalk.book(user()).find(first)==5,"kept offer");
            check(FolkTalk.book(user()).find(second)==0,"friend independent");
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(45);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                discover();
                var m=roll.get(SectCast.NOVICE);
                check(m.resident() && m.campus()==seed && first.equals(m.visitorKey(m.person())),"same home");
                check(FolkTalk.book(user()).find(first)==5,"saved visitor");
                check(FolkTalk.book(user()).find(second)==0,"separate visitor");
            });
            meet(SectCast.NOVICE);
            read("reunion","copper");
            leave();
            System.out.println("SCHOOL STORIES 21 residents, 42 endings, mouse, keys, continue, other side, saved choice");
        }
    }

    private void scale(int n){
        client.runOnClient(mc->{mc.options.guiScale().set(n);mc.resizeGui();});
        client.waitTicks(7);
    }

    private void meet(SectCast who){
        server(()->{
            var m=roll.get(who);
            var p=user();
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(level,m.getX(),m.getY(),m.getZ()+2.65,Set.<Relative>of(),180,7,false);
        });
        client.waitTicks(20);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(12);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"speak to "+who);
    }

    private void read(String snap,String phrase){
        String message=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen book?
            book.getNarrationMessage().getString():"closed");
        check(message.contains(phrase),snap+" "+message);
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("story_"+snap).disableCounterPrefix());
    }

    private void key(int choice){
        client.getInput().pressKey(InputConstants.KEY_1+choice-1);
        client.waitTicks(7);
    }

    private void leave(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(15);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"closed");
    }

    private void mouse(String text){
        var xy=client.computeOnClient(mc->{
            for(var widget:mc.gui.screen().children())if(widget instanceof Button button &&
                    button.getMessage().getString().equals(text)){
                double scale=mc.getWindow().getGuiScale();
                return new double[]{(button.getX()+10)*scale,(button.getY()+9)*scale};
            }
            return new double[]{-1,-1};
        });
        check(xy[0]>0,"mouse "+text);
        client.getInput().setCursorPos(xy[0],xy[1]);
        client.waitTicks(2);
        client.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        client.waitTicks(8);
    }
}
