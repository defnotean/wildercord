package dev.wildercord.aura.world;

import dev.wildercord.aura.Aura;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraGuard;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.Crescents;
import dev.wildercord.aura.Stance;
import dev.wildercord.aura.StanceRules;
import dev.wildercord.config.Config;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * One local Survival player, real crouch key and server Aura Guard action.
 * Re-run Ember's first chop at the same mark, vary only timing and facing.
 * The ranged control launches a real returning crescent during the initial
 * pause. Extra hearts keep the same client alive through the control hits.
 */
public final class MasterParryTest implements FabricClientGameTest {
    private enum Case { TURN, EARLY, BACK, WAVE }
    private static volatile MasterParryTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var t=active;
            if(t==null || t.level.getServer()!=server || t.master==null || t.done || t.fail!=null)return;
            try{t.tick();}
            catch(RuntimeException|AssertionError e){t.fail=e;}
        });
    }

    private static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    private ServerLevel level;
    private ServerPlayer pupil;
    private SwordMaster master;
    private Vec3 base;
    private Case how;
    private long raised;
    private float before;
    private volatile boolean done;
    private volatile Throwable fail;
    private boolean flown,reflected;
    private float earlyLoss;
    private MasterLesson.Book prior;

    private void raise(long now){
        require(Stance.eligible(pupil,master),"ineligible pupil "+how);
        require(pupil.isShiftKeyDown() && Aura.holdsWeapon(pupil),"lost crouch or blade "+how);
        require(AuraGuard.raise(pupil) && AuraGuard.perfectNow(pupil),"guard refused "+how);
        raised=now;
        before=pupil.getHealth();
    }

    private void wave(long now){
        if(raised<0){
            raise(now);
            Vec3 from=master.position().add(0,1.04,0);
            Crescents.launch(master,from,pupil.getBoundingBox().getCenter().subtract(from),master.auraColor(),
                15,1,1.0,9,.7,1,false,actor->actor==pupil,(flight,target)->{
                    require(target==pupil && flight.caster()==master,"wrong flight participant");
                    flown=true;
                    float lost=master.projected(pupil,flight.damage());
                    reflected=Crescents.inFlight().stream().anyMatch(f->f.caster()==pupil &&
                        f.aim().dot(master.position().subtract(pupil.position()))>0);
                    return lost;
                });
        }
        if(!flown){
            require(now-raised<=8,"crescent missed");
            return;
        }
        var caught=AuraGuard.caught(pupil);
        require(reflected && caught!=null && caught.at()>=raised && caught.attacker()==master,"crescent not returned");
        require(Stance.state(master)==null && before==pupil.getHealth(),"crescent borrowed blade contact");
        require(prior.equals(MasterLesson.book(pupil)),"remote aura reflection manufactured a blade lesson");
        System.out.println("EDGE WAVE flight="+(caught.at()-raised)+" reflected=true loss=0 wear=0");
        done=true;
    }

    private void tick(){
        if(!master.started())return;
        long now=level.getGameTime();
        if(how==Case.WAVE){wave(now);return;}
        var notes=master.trialNotes(pupil);
        if(notes.beats()==0){
            if(master.edgeTick()<=0)return;
            require(master.technique()==1200,"unexpected opener "+master.technique());
            int left=master.edgeTick()-(int)master.attackElapsed(0);
            if(raised<0 && left==(how==Case.EARLY?10:3))raise(now);
            return;
        }
        require(raised>=0 && AuraGuard.guarding(pupil),"no held guard "+how);
        require(notes.beats()==1 && notes.contacts()==1 && notes.blocks()==0,"shield or miss "+how+" "+notes);
        var contact=WeaponPath.contact(master,pupil);
        require(contact!=null,"no actual sweep "+how);
        var caught=AuraGuard.caught(pupil);
        var stance=Stance.state(master);
        double wear=stance==null?0:stance.wornAt(now);
        float lost=before-pupil.getHealth();
        boolean timely=how==Case.TURN;
        require((caught!=null && caught.at()==now && caught.attacker()==master)==timely,"mistimed catch "+how);
        var lesson=MasterLesson.book(pupil).find(MastersRules.EMBER,now).orElseThrow();
        var event=timely?MasterLesson.Outcome.PARRY:MasterLesson.Outcome.WOUND;
        require(lesson.equals(new MasterLesson.Note(1200,1,event,now)),"wrong personal recall "+how+" "+lesson);
        System.out.println("MASTER_LESSON "+how+" "+lesson);
        if(timely){
            require(now-raised==3 && lost==0 && !AuraGuard.perfectNow(pupil),"failed turn or reusable guard");
            require(stance!=null && stance.kindOf()==StanceRules.Kind.BOSS && !stance.opened(now),"missing stance wear");
            double expected=StanceRules.guardBreak(stance.kindOf(),stance.pool(),
                Config.get().aura().momentum().stanceDamage());
            require(Math.abs(wear-expected)<.001,"guard wore "+wear+" of "+expected);
            require(master.state(AuraFighter.WINDUP) && master.technique()==1200,"one catch cancelled the whole form");
        }else{
            require(lost>0 && wear==0,"unearned turn "+how);
            if(how==Case.EARLY){
                require(now-raised>AuraRules.PERFECT_TICKS,"early rise fell inside the parry window");
                earlyLoss=lost;
            }else require(lost>earlyLoss && earlyLoss>0,"a rear attack got the held reduction");
        }
        System.out.println("EDGE "+how+" at="+now+" held="+(now-raised)+" touched="+contact.point()+
            " loss="+lost+" wear="+wear+" perfect="+timely+" follow="+master.edgeTick());
        done=true;
    }

    private void play(ClientGameTestContext client,TestSingleplayerContext world,Case mode){
        var server=world.getServer();
        server.runOnServer(s->{
            how=mode;raised=-1;done=flown=reflected=false;
            prior=MasterLesson.book(pupil);
            pupil.setGameMode(GameType.SURVIVAL);
            pupil.removeAllEffects();
            pupil.getAttribute(Attributes.MAX_HEALTH).setBaseValue(128);
            pupil.setHealth(128);
            pupil.setDeltaMovement(Vec3.ZERO);
            pupil.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            pupil.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",AuraRules.SOVEREIGN,
                AuraRules.threshold(AuraRules.SOVEREIGN),100,0));
            pupil.teleportTo(level,base.x,base.y,base.z+2.61,Set.of(),mode==Case.BACK?0:180,5,false);
            master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            require(master!=null,"Sword Master registration");
            master.setUUID(new UUID(7162441132L,200810L+mode.ordinal()));
            master.getRandom().setSeed(1719282L);
            master.setDiscipline(MastersRules.EMBER);
            master.setLeftHanded(false);
            master.snapTo(base.x,base.y,base.z,0,0);
            require(level.addFreshEntity(master),"Ember spawn");
            master.mobInteract(pupil,InteractionHand.MAIN_HAND);
            master.mobInteract(pupil,InteractionHand.MAIN_HAND);
        });
        try{
            client.waitFor(mc->mc.player.getMainHandItem().is(Items.DIAMOND_SWORD) && mc.gui.screen()==null,40);
            client.getInput().holdKey(o->o.keyShift);
            server.waitFor(s->pupil.isShiftKeyDown(),25);
            client.runOnClient(mc->mc.gui.hud.getChat().clearMessages(false));
            server.runOnServer(s->{
                require(SwordMaster.ready(pupil)==1,"ready "+mode);
                master.setTarget(pupil);
            });
            server.waitFor(s->done || fail!=null,78);
            if(fail!=null)throw new AssertionError("guard case "+how,fail);
            client.takeScreenshot(TestScreenshotOptions.of("edge_"+mode.name().toLowerCase(Locale.ROOT)).disableCounterPrefix());
        }finally{
            client.getInput().releaseKey(o->o.keyShift);
            server.runOnServer(s->{
                master.discard();
                master=null;
            });
            client.waitTicks(AuraRules.GUARD_REST+7);
        }
    }

    @Override public void runTest(ClientGameTestContext client){
        var prefs=client.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(31);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                server.runCommand(command);
            server.runOnServer(s->{
                pupil=s.getPlayerList().getPlayers().getFirst();
                level=pupil.level();
                base=new Vec3(pupil.getBlockX()+.5,181,pupil.getBlockZ()+.5);
                var o=BlockPos.containing(base);
                for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++)
                    level.setBlock(o.offset(x,-1,z),((x+z)%4==0?Blocks.DEEPSLATE_TILES:
                        Blocks.POLISHED_DEEPSLATE).defaultBlockState(),2);
                active=this;
            });
            client.runOnClient(mc->{MastersNpcCaptureProbe.configure(mc);mc.options.fov().set(78);});
            world.getConnection().waitForChunksRender();
            for(var mode:Case.values())play(client,world,mode);
        }finally{
            active=null;
            client.runOnClient(mc->{MastersNpcCaptureProbe.end();prefs.restore(mc);});
        }
    }
}
