package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.client.mixin.BossHealthOverlayAccessor;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.BossEvent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static dev.wildercord.aura.world.MastersRules.EMBER;
import static dev.wildercord.aura.world.MastersRules.GALE;
import static dev.wildercord.aura.world.SecondIntention.Habit.BRACE;

/**
 * Teach an Ember Master with a real local Survival client's shield.
 * No record, action or damage is injected. Reopen the independent test
 * save, change habits, call Gale, add a second simulated participant,
 * die, respawn and ask a fresh Ember Master to recognize the visitor.
 */
public final class MasterRecallTest implements FabricClientGameTest {
    private static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    private ClientGameTestContext client;
    private TestSingleplayerContext world;
    private ServerLevel level;
    private Vec3 base;
    private ServerPlayer pupil;
    private SwordMaster teacher;
    private Guest guest;
    private int visit;
    private MasterRematch.Ledger saved;
    private MasterLesson.Book journal;

    /** Listen on the actual client. Do not retain any world, player or component. */
    private static final class Messages {
        private static volatile String received;
        static {
            ClientReceiveMessageEvents.GAME.register((line,overlay)->{
                if(!overlay && line.getContents() instanceof TranslatableContents title
                        && title.getKey().startsWith("message.wildercord.master.lesson."))
                    received=line.getString();
            });
        }
        static void reset(){received=null;}
    }

    private void checkReview(String label){
        var note=journal.find(EMBER,Long.MAX_VALUE).orElseThrow();
        var form=SchoolForms.byId(note.form());
        client.waitFor(mc->Messages.received!=null,30);
        client.runOnClient(mc->{
            var lesson=Messages.received;
            require(!lesson.contains("wildercord."),"untranslated review "+lesson);
            for(var key:List.of(note.line(),form.combo().translationKey(),form.hintKey()))
                require(lesson.contains(Component.translatable(key).getString()),label+" missed "+key+" in "+lesson);
            System.out.println("MASTER_LESSON "+label+" "+note+" "+lesson.replace('\n',' '));
        });
        photo("review_"+label);
    }

    private void ask(){
        var before=MasterLesson.book(pupil);
        var weapon=pupil.getMainHandItem();
        pupil.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        pupil.setShiftKeyDown(true);
        try{
            teacher.mobInteract(pupil,InteractionHand.MAIN_HAND);
            require(teacher.challengers().isEmpty() && !teacher.started(),"question joined the trial");
            require(before.equals(MasterLesson.book(pupil)),"question fabricated a lesson");
        }finally{
            pupil.setShiftKeyDown(false);
            pupil.setItemSlot(EquipmentSlot.MAINHAND,weapon);
        }
    }

    private static final class Guest extends FakePlayer {
        Guest(ServerLevel level){
            super(level,new GameProfile(new UUID(Long.MAX_VALUE,Long.MAX_VALUE),"OtherPupil"));
        }
        @Override public Vec3 getLastClientMoveIntent(){return Vec3.ZERO;}
        @Override public void tick(){doTick();}
        @Override public boolean isInvulnerableTo(ServerLevel level,DamageSource source){return false;}
    }

    private void prepare(TestSingleplayerContext w){
        world=w;
        client.waitTicks(32);
        for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory false",
                "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
            w.getServer().runCommand(command);
        w.getServer().runOnServer(s->{
            pupil=s.getPlayerList().getPlayers().getFirst();
            level=pupil.level();
            if(base!=null)return;
            base=new Vec3(pupil.getBlockX()+.5,182,pupil.getBlockZ()+.5);
            var o=BlockPos.containing(base);
            for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++){
                var material=x%4==0 || z%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE;
                level.setBlock(o.offset(x,-1,z),material.defaultBlockState(),2);
            }
        });
        client.runOnClient(mc->{
            MastersNpcCaptureProbe.configure(mc);
            mc.options.fov().set(78);
            mc.gui.hud.getChat().clearMessages(false);
        });
        w.getConnection().waitForChunksRender();
    }

    private void equip(ServerPlayer player){
        player.setGameMode(GameType.SURVIVAL);
        player.removeAllEffects();
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(512);
        player.setHealth(512);
        player.setDeltaMovement(Vec3.ZERO);
        player.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
        player.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        player.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
    }

    private void start(int school,boolean raised,boolean shared){
        var server=world.getServer();
        boolean review=visit==1 && school==EMBER && journal!=null;
        Messages.reset();
        server.runOnServer(s->{
            equip(pupil);
            // The crosshair is clear of the Master during the invitation.
            pupil.teleportTo(level,base.x,base.y,base.z+2.61,Set.of(),162,7,false);
            teacher=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            require(teacher!=null,"Sword Master registration");
            teacher.setUUID(new UUID(91274202193L,883042L+school+17L*visit++));
            teacher.getRandom().setSeed(1719282L+school);
            if(MethodsBMasters.owns(school))teacher.setPackSchool(school);
            else teacher.setDiscipline(school);
            teacher.snapTo(base.x,base.y,base.z,0,0);
            require(level.addFreshEntity(teacher),"Master spawn");
            if(visit==1)ask(); // A question before any invitation.
            teacher.mobInteract(pupil,InteractionHand.MAIN_HAND);
            require(teacher.challengers().isEmpty(),"first greeting enrolled a challenger");
            if(review)ask(); // A pending invitation must survive the question.
            teacher.mobInteract(pupil,InteractionHand.MAIN_HAND);
            require(teacher.challengers().equals(Set.of(pupil.getUUID())),"two ordinary greetings must still admit");
            if(shared){
                guest=new Guest(level);
                require(pupil.getUUID().compareTo(guest.getUUID())<0,"shared order");
                equip(guest);
                guest.snapTo(base.x+2.3,base.y,base.z+2.8,142,0);
                guest.setYBodyRot(142);guest.setYHeadRot(142);
                pupil.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(guest)));
                level.addNewPlayer(guest);
                require(MasterRematch.ledger(guest).notes().isEmpty(),"other pupil already known");
                require(MasterLesson.book(guest).notes().isEmpty(),"other pupil inherited a personal review");
                require(SwordMaster.join(guest)==1,"mixed trial admission");
                guest.startUsingItem(InteractionHand.OFF_HAND);
            }
        });
        client.waitTicks(5);
        client.waitFor(mc->mc.player.getOffhandItem().is(Items.SHIELD) && mc.gui.screen()==null,40);
        if(review)checkReview("asked");
        if(raised){
            client.getInput().holdKey(o->o.keyUse);
            server.waitFor(s->pupil.isBlocking(),23);
        }
        server.runOnServer(s->{
            require(pupil.isBlocking()==raised,"input control");
            require(SwordMaster.ready(pupil)==1,"trial ready");
            teacher.setTarget(pupil);
        });
        server.waitFor(s->teacher.technique()!=0 && teacher.edgeTick()>0,60);
    }

    private void stop(){
        client.getInput().releaseKey(o->o.keyUse);
        world.getServer().runOnServer(s->{
            if(teacher!=null)teacher.discard();
            if(guest!=null){
                guest.discard();
                pupil.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(guest.getUUID())));
            }
            teacher=null;guest=null;
        });
        client.waitTicks(16);
    }

    private void photo(String key){photo(key,0);}

    private void photo(String key,int warned){
        Component expected=warned==0?null:world.getServer().computeOnServer(s->{
            var actual=teacher.announced();
            var title=Component.translatable("boss.wildercord.master.status",MasterVictories.schoolName(teacher.school()),
                Component.translatable(MasterTechniques.byId(warned).translationKey()));
            require(actual.equals(title),"server bar "+key+" expected "+title+" got "+actual);
            return title;
        });
        client.waitTicks(2);
        if(expected!=null)client.runOnClient(mc->{
            var overlay=(BossHealthOverlayAccessor)mc.gui.hud.getBossOverlay();
            var visible=overlay.wildercord$events().values().stream().filter(BossEvent.class::isInstance)
                .map(BossEvent.class::cast).map(e->e.getName().getString()).toList();
            require(visible.contains(expected.getString()),"client bar "+key+" expected "+expected.getString()+" got "+visible);
            System.out.println("RECALL display "+key+" "+expected.getString());
        });
        client.takeScreenshot(TestScreenshotOptions.of("lesson_"+key).disableCounterPrefix());
    }

    private void opener(String label,int expected,boolean recalled){
        world.getServer().runOnServer(s->{
            var habit=teacher.habit(pupil);
            var totals=teacher.trialNotes(pupil);
            var tested=teacher.rememberedExchanges(pupil,false);
            System.out.println("RECALL "+label+" form="+teacher.technique()+" habit="+habit+" responses="+tested+
                " paid="+totals+" records="+MasterRematch.ledger(pupil).notes());
            require(teacher.technique()==expected,label+" form "+teacher.technique());
            require(tested==(recalled?1:0),label+" recognition");
            require(totals.blocks()==0 && totals.binds()==0 && totals.beats()==0,label+" carried prior contact");
            require(!MasterVictories.progress(pupil).cleared(EMBER),"lesson awarded a clear");
        });
        photo(label,expected);
    }

    private void learn(){
        var server=world.getServer();
        try{
            start(EMBER,true,false);
            opener("first",1200,false);
            server.waitFor(s->MasterRematch.ledger(pupil).find(EMBER,level.getGameTime()).isPresent(),345);
            server.runOnServer(s->{
                saved=MasterRematch.ledger(pupil);
                journal=MasterLesson.book(pupil);
                var note=journal.find(EMBER,level.getGameTime()).orElseThrow();
                var result=teacher.trialNotes(pupil);
                require(note.outcome()==MasterLesson.Outcome.BLOCK && result.blocks()>0 ||
                    note.outcome()==MasterLesson.Outcome.WOUND && result.wounds()>0 ||
                    note.outcome()==MasterLesson.Outcome.CLEAR && result.beats()>result.contacts(),
                    "review had no evidence "+note+" "+result);
                require(journal.notes().size()==1,"learned another school");
                System.out.println("MASTER_LESSON first "+note+" "+result);
                var entry=saved.find(EMBER,level.getGameTime()).orElseThrow();
                require(entry.habit()==BRACE && entry.meetings()==1,"wrong first record "+entry);
                require(teacher.rememberedExchanges(pupil,false)==0,"learned from this very fight");
                require(pupil.isAlive(),"lost first challenger");
                System.out.println("RECALL learned "+entry+" "+teacher.trialNotes(pupil));
            });
        }finally{stop();}
    }

    private void repeat(){
        var server=world.getServer();
        Messages.reset();
        server.runOnServer(s->{
            require(saved.equals(MasterRematch.ledger(pupil)),"record lost on rejoin");
            require(journal.equals(MasterLesson.book(pupil)),"personal review lost on rejoin");
            s.getCommands().performPrefixedCommand(pupil.createCommandSourceStack(),"master lesson ember");
        });
        checkReview("after_rejoin");
        client.runOnClient(mc->mc.gui.hud.getChat().clearMessages(false));
        try{
            start(EMBER,false,false);
            opener("changed",1200,false);
        }finally{stop();}
        try{
            start(GALE,true,false);
            opener("gale",1204,false);
        }finally{stop();}
        try{
            start(EMBER,true,true);
            opener("together",1201,true);
            server.waitFor(s->teacher.getTarget()==guest && teacher.state(AuraFighter.WINDUP)
                && teacher.attackAnimation()!=0 && teacher.technique()!=1201,140);
            server.runOnServer(s->{
                require(teacher.rememberedExchanges(guest,false)==0 && teacher.rememberedExchanges(guest,true)==0,
                    "a visitor inherited another visitor's reply");
                require(MasterRematch.ledger(guest).notes().isEmpty(),"a guest inherited a record");
                require(saved.equals(MasterRematch.ledger(pupil)),"an interrupted encounter reinforced the lesson");
                System.out.println("RECALL second pupil form="+teacher.technique()+" independent");
            });
            photo("other");
        }finally{stop();}
        server.runOnServer(s->{
            var old=pupil;
            var before=MasterLesson.book(old);
            require(before.find(EMBER,level.getGameTime()).isPresent(),"missing pre-death note");
            old.kill(old.level());
            old.connection.handleClientCommand(new ServerboundClientCommandPacket(
                ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
            pupil=s.getPlayerList().getPlayers().getFirst();
            level=pupil.level();
            require(pupil!=old && saved.equals(MasterRematch.ledger(pupil)),"lost lesson on death");
            require(before.equals(MasterLesson.book(pupil)),"lost personal review on death");
            System.out.println("MASTER_LESSON respawn "+before.notes());
        });
        client.waitTicks(16);
        try{
            start(EMBER,true,false);
            opener("returned",1201,true);
            server.waitFor(s->teacher.rememberedExchanges(pupil,true)>0,150);
            server.runOnServer(s->{
                var notes=teacher.trialNotes(pupil);
                int expected=notes.wounds()>0?1203:notes.contacts()>0?1202:1200;
                require(notes.beats()==2 && teacher.technique()==expected,"response "+teacher.technique()+" "+notes);
                if(notes.wounds()>0 || notes.blocks()==2 || notes.contacts()==0){
                    var result=notes.wounds()>0?MasterLesson.Outcome.WOUND:
                        notes.blocks()==2?MasterLesson.Outcome.BLOCK:MasterLesson.Outcome.CLEAR;
                    var fresh=MasterLesson.book(pupil).find(EMBER,level.getGameTime()).orElseThrow();
                    require(fresh.outcome()==result && fresh.form()==1201,"review disagreed with contact "+notes+" "+fresh);
                    System.out.println("MASTER_LESSON returned "+fresh+" "+notes);
                }
                require(teacher.rememberedExchanges(pupil,false)==1,"charged opening twice");
                System.out.println("RECALL reply="+expected+" preceding="+notes+" survivor="+pupil.getHealth());
            });
            photo("reply");
        }finally{stop();}
    }

    private void signature(int school,int id){
        var server=world.getServer();
        try{
            // Hold the same spot while the client braces. This isolates
            // committed selection and does not alter the master's reach.
            server.runOnServer(s->pupil.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1));
            start(school,true,false);
            opener(MastersRules.schoolId(school),SchoolForms.FIRST+school*SchoolForms.PER_SCHOOL,false);
            server.waitFor(s->teacher.technique()==id && teacher.state(AuraFighter.WINDUP),365);
            var prior=server.computeOnServer(s->{
                var notes=teacher.trialNotes(pupil);
                require(notes.beats()>=2 && pupil.isAlive(),"lost before signature "+id);
                require(teacher.rememberedExchanges(pupil,false)==0,"read from a different school");
                System.out.println("RECALL "+MastersRules.schoolId(school)+" signature="+id+
                    " habit="+teacher.habit(pupil)+" gap="+teacher.distanceTo(pupil)+" prior="+notes);
                return notes;
            });
            photo(MasterTechniques.byId(id).key(),id);
            server.waitFor(s->teacher.trialNotes(pupil).beats()>=prior.beats()+2,66);
            server.runOnServer(s->System.out.println("RECALL completed "+id+" "+teacher.trialNotes(pupil)));
        }finally{
            stop();
            server.runOnServer(s->pupil.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0));
        }
    }

    @Override public void runTest(ClientGameTestContext c){
        client=c;
        var options=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        TestWorldSave save;
        try(var rig=new MasterLens(c)){
            try(var w=c.worldBuilder().create()){
                prepare(w);
                learn();
                save=w.getWorldSave();
            }
            try(var w=save.open()){
                prepare(w);
                repeat();
                signature(MethodsBMasters.ECHO,371);
                signature(MethodsBMasters.DAWN,394);
                signature(MethodsBMasters.VENOM,417);
            }
        }finally{
            c.runOnClient(mc->{MastersNpcCaptureProbe.end();options.restore(mc);});
        }
    }
}
