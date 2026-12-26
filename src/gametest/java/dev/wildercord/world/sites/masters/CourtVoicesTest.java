package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.aura.world.SectCompany;
import dev.wildercord.aura.world.CourtHistories;
import dev.wildercord.aura.world.RoadForm;
import dev.wildercord.aura.world.SectVoice;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.LoreJournal;

/** The same incident from three sides, a change of mind, three safe
 * passes of the chosen form and the remaining testimony after a relog. */
public final class CourtVoicesTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private AABB bounds;
    private SectMember friend;

    @Override protected int fieldOfView(){return 74;}
    @Override protected int distance(){return 10;}
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private Friendship.Memory memory(){return Friendship.of(user(),friend);}
    private CourtHistories.Sheet sheet(){return CourtHistories.read(user(),friend);}

    @Override protected void verify(){
        bounds=new AABB(pos(-82,-1,-31),pos(82,13,33));
        discover();
    }

    private void discover(){
        roll.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds))roll.put(m.person(),m);
        check(roll.size()==21,"class "+roll.size());
        friend=roll.get(SectCast.NOVICE);
    }

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("testimony",SchoolCourtPiece.campus(upper,-6),-6);
        scale(4);
        client.waitTicks(70);
        meet(SectCast.NOVICE);
        read("bread","breakfast buns");
        key(1);
        read("older","inner ranks");
        leave();
        server(()->{
            check(sheet().heard()==1 && sheet().ending()==0,"first account");
            check(memory().shared(Part.HISTORY),"first shared memory");
        });
        meet(SectCast.INTERMEDIATE);
        read("grate","lifted it");
        key(1);
        read("teacher","teachers");
        leave();
        scale(2);
        meet(SectCast.ARCHIVIST);
        read("archive","hundredth winter");
        key(1);
        read("choice","the kiln went cold");
        key(2);
        read("other","Passing the Coal");
        key(2);
        server(()->check(sheet().ending()==0,"preview must be reversible"));
        key(1);
        read("answer","Strike the Flint");
        key(1);
        read("morning","first day");
        key(1);
        read("referral","any pupil");
        leave();
        server(()->{
            check(sheet().heard()==3 && sheet().ending()==1,"answer");
            check(Friendship.of(user(),roll.get(SectCast.ARCHIVIST)).shared(Part.VERDICT),"joint decision");
            check(LoreJournal.data(user()).has("learned:court_ember_a") &&
                !LoreJournal.data(user()).has("learned:court_ember_b"),"written in journal");
        });
        practice();
    }

    private void practice(){
        scale(3);
        meet(SectCast.NOVICE);
        key(2);
        read("recital","Strike the Flint");
        key(1);
        read("ready","sidestep");
        leave();
        var sequence=new RoadForm.Cut[]{RoadForm.Cut.ASCEND,RoadForm.Cut.HEW,RoadForm.Cut.SCYTHE};
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        for(int i=0;i<3;i++){
            int turn=i;
            long start=0;
            for(int j=0;j<96 && start==0;j++){
                client.waitTicks(1);
                start=world.getServer().computeOnServer(s->friend.company().round()==turn
                    && SectCompany.lesson(friend.matchCode())?friend.matchStart():0L);
            }
            check(start>0,"no turn "+turn);
            var form=world.getServer().computeOnServer(s->SectCompany.move(friend,friend.matchCode()));
            check(form.cut==sequence[turn],"cut "+form.cut);
            long cue=start+form.launch-5;
            world.getServer().waitFor(s->level.getGameTime()>=cue,60);
            if(i!=1)client.getInput().holdKey(o->o.keyShift);
            try{
                client.waitTicks(3);
                client.takeScreenshot(TestScreenshotOptions.of("history_pass_"+turn).disableCounterPrefix());
            }finally{
                if(i!=1)client.getInput().releaseKey(o->o.keyShift);
            }
            client.waitTicks(6);
            client.takeScreenshot(TestScreenshotOptions.of("history_touch_"+turn).disableCounterPrefix());
        }
        client.waitTicks(62);
        client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        server(()->{
            System.out.println("RECITAL "+memory()+" "+friend.strength());
            check(memory().practices()==1 && memory().defences()==2,"practice "+memory());
            check(!friend.company().busy() && friend.matchStart()==0,"activity remained");
            check(user().getHealth()==user().getMaxHealth() && friend.getHealth()==friend.getMaxHealth(),"training damage");
            check(memory().affinity()==21,"one introduction, one witness and one practice "+memory());
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(45);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                discover();
                check(sheet().heard()==3 && sheet().ending()==1 && memory().practices()==1,"saved form");
                check(LoreJournal.data(user()).has("learned:court_ember_a"),"saved journal");
                for(var m:roll.values()){
                    var speaker=new SectVoice(m);
                    var book=FolkTalk.book(user());
                    int route=speaker.page(user(),8,book).menu().get(1).next();
                    var reading=speaker.page(user(),route,book);
                    check(!reading.words().getString().contains("sect.wildercord"),"untranslated");
                    check(CourtHistories.read(user(),m).heard(m.person()),"account "+m.person());
                }
                check(sheet().heard()==21 && sheet().ending()==1,"complete");
            });
            meet(SectCast.NOVICE);
            key(3);
            read("blanket","tiny red sun");
            key(1);
            read("return","first day");
            leave();
            System.out.println("COURT HISTORIES 21 Ember accounts, 3 circles, changed mind, journal, fencing, restart and coda");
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
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,m.getX(),m.getY(),m.getZ()+2.21,Set.<Relative>of(),180,7,false);
        });
        client.waitTicks(9);
        server(()->check(FolkTalk.greet(user(),roll.get(who)),"meet "+who));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(8);
        key(4);
        key(2);
    }

    private void read(String snap,String phrase){
        String message=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen book?
            book.getNarrationMessage().getString():"closed");
        check(message.contains(phrase),snap+" "+message);
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("history_"+snap).disableCounterPrefix());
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

}
