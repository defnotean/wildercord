package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.world.sites.StreetSoundRoll;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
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

import static dev.wildercord.aura.world.MasterCrossing.Result;
import static java.lang.Math.*;

/**
 * Dawn guards naturally after Eastern Shutters. Attack with fully
 * charged vanilla weapons into that real guard, without draining evade
 * focus, selecting a move, commanding a hit or moving the master.
 * Simulated Survival clients have enlarged health and resist knockback
 * to keep their starting positions comparable. The guard recoil still
 * uses an actual player impulse. A local spectator films.
 */
public final class MasterGuardTest implements FabricClientGameTest {
    private enum Case {
        LEFT(1,2,Result.TURN), RIGHT(-1,2,Result.TURN), LEAVE(1,2,Result.TURN),
        LATE(0,AuraWorldRules.MOB_PERFECT_TICKS+2,Result.GIVE),
        AXE(0,2,Result.BREAK), REAR(0,2,Result.FLANK);
        final int side,delay;
        final Result expected;
        Case(int side,int delay,Result expected){this.side=side;this.delay=delay;this.expected=expected;}
        boolean answer(){return this==LEFT || this==RIGHT;}
        String label(){return name().toLowerCase(Locale.ROOT);}
    }
    private static final class Guest extends FakePlayer {
        Vec3 intent=Vec3.ZERO;
        Guest(ServerLevel l,int n){
            super(l,new GameProfile(new UUID(4918805146L,7777+n),"GuardPupil"+n));
        }
        @Override public Vec3 getLastClientMoveIntent(){return intent==null?Vec3.ZERO:intent;}
        @Override public boolean isInvulnerableTo(ServerLevel l,DamageSource why){return false;}
        @Override public void tick(){doTick();}
    }
    private static void require(boolean pass,String why){if(!pass)throw new AssertionError(why);}
    private static volatile MasterGuardTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var t=active;
            if(t==null || t.level.getServer()!=s || t.current==null || t.done || t.failure!=null)return;
            try{t.current.tick();}
            catch(RuntimeException|AssertionError e){t.failure=e;}
        });
    }
    private ServerLevel level;
    private ServerPlayer camera;
    private Vec3 base;
    private Round current;
    private volatile Throwable failure;
    private volatile boolean done;
    private volatile Frame frame;
    private float late;
    private int left;

    private Guest fighter(int index,double offset,boolean axe){
        var guest=new Guest(level,index);
        guest.setGameMode(GameType.SURVIVAL);
        guest.getAttribute(Attributes.MAX_HEALTH).setBaseValue(512);
        guest.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        guest.setHealth(512);
        float facing=offset>0?180:0;
        guest.snapTo(base.x,base.y,base.z+offset,facing,0);
        guest.setYHeadRot(facing);
        guest.setYBodyRot(facing);
        guest.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(axe?Items.DIAMOND_AXE:Items.DIAMOND_SWORD));
        camera.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(guest)));
        level.addNewPlayer(guest);
        return guest;
    }

    private record Frame(long tick,int age,int guard,int since,int turn,int move,int form,int lock,
                         float teacher,float guest,int contacts,int wounds){}

    private final class Round {
        final Case how;
        final SwordMaster host;
        final Guest attacker,partner;
        final long start;
        long brace=-1,strike=-1,answer=-1;
        int follow,contact=-1,expected;
        float damage;
        Vec3 facing;
        Guest firstTarget;
        MasterPressure.Result opening;
        float locked;
        int built;

        Round(Case how){
            this.how=how;
            int index=how.ordinal();
            start=level.getGameTime();
            attacker=fighter(index*2,2.61,how==Case.AXE);
            host=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            require(host!=null,"Sword Master registration");
            host.setUUID(new UUID(42407042124L,201717L+index));
            host.getRandom().setSeed(147204L);
            host.setPackSchool(MethodsBMasters.DAWN);
            host.setLeftHanded(how==Case.LEAVE);
            host.snapTo(base.x,base.y,base.z,0,0);
            require(level.addFreshEntity(host),"Dawn spawn");
            host.mobInteract(attacker,InteractionHand.MAIN_HAND);
            host.mobInteract(attacker,InteractionHand.MAIN_HAND);
            // The second actual enrollee is nearer and may draw the
            // opening. The first pupil can attack the exposed rear.
            partner=how==Case.REAR?fighter(index*2+1,-1.97,false):null;
            if(partner!=null)require(SwordMaster.join(partner)==1,"second enrolment");
            require(SwordMaster.ready(attacker)==1,"challenger enrolment");
            host.setTarget(attacker);

            boolean other=how==Case.RIGHT || how==Case.AXE;
            Vec3 from=base.add(other?-5.89:5.93,.43,how==Case.LEFT?3.87:1.8);
            Vec3 delta=base.add(0,1.21,1.18).subtract(from.add(0,camera.getEyeHeight(),0));
            camera.teleportTo(level,from.x,from.y,from.z,Set.of(),(float)toDegrees(atan2(-delta.x,delta.z)),
                (float)-toDegrees(atan2(delta.y,delta.horizontalDistance())),false);
        }

        private void step(double x,double z){
            var side=new Vec3(facing.z,0,-facing.x);
            attacker.intent=side.scale(x).add(facing.scale(z));
            var old=attacker.position();
            attacker.move(MoverType.PLAYER,attacker.intent);
            attacker.setKnownMovement(attacker.position().subtract(old));
        }

        private void announced(String key){
            var expected=Component.translatable("boss.wildercord.master.status",MasterVictories.schoolName(host.school()),
                Component.translatable("boss.wildercord.master."+key));
            require(host.announced().equals(expected),"stale boss bar "+how+" wanted "+expected+" got "+host.announced());
        }

        private void strike(long now){
            var delta=attacker.position().subtract(host.position());
            var toward=delta.scale(-1);
            float yaw=(float)toDegrees(atan2(-toward.x,toward.z));
            attacker.setYRot(yaw);attacker.setYHeadRot(yaw);attacker.setYBodyRot(yaw);
            require(delta.length()<2.96 && attacker.hasLineOfSight(host),"physical range "+how+" "+delta);
            require(host.guarding() && host.facing(attacker.position())==(how!=Case.REAR),"guard bearing "+how);
            require(attacker.getAttackStrengthScale(.5F)>.95F,"uncharged "+how);
            require(host.perfectNow()==(how!=Case.LATE),"guard timing "+how);
            int side=MasterCrossing.hand(host.flatLook(),delta);
            require(how.side==0 || how.side==side,"side "+how+" "+side+" "+delta);
            expected=side>0?1259:1258;
            strike=now;
            // The master's notes belong to the person the form targeted.
            // A pupil attacking the exposed rear may have seen neither beat.
            require(firstTarget!=null,"no committed opening "+how);
            var first=host.trialNotes(firstTarget);
            require(first.beats()==2,"incomplete first form "+how+" "+first);
            if(partner!=null){
                var other=host.trialNotes(firstTarget==attacker?partner:attacker);
                require(other.beats()==0,"the second pupil inherited an opening "+other);
            }
            System.out.println("BRACE_OPEN "+how+" target="+(firstTarget==attacker?"striker":"partner")+
                " beats="+first.beats()+" contacts="+first.contacts()+" wounds="+first.wounds());
            opening=host.trialNotes(attacker);
            float before=host.getHealth();
            var motion=attacker.getDeltaMovement();
            attacker.attack(host);
            dev.wildercord.compat.McEntities.swing(attacker,InteractionHand.MAIN_HAND,true);
            damage=before-host.getHealth();
            var event=host.guardContact();
            require(MasterCrossing.started(event)==now && MasterCrossing.result(event)==how.expected,
                "guard did not meet "+how+" hit="+damage+" signal="+event+" dash="+host.state(AuraFighter.DASH));
            require(!host.state(AuraFighter.DASH),"brace also evaded");
            if(how.expected==Result.TURN){
                require(damage==0 && !host.perfectNow() && host.guarding(),"lost perfect guard "+how);
                var weakness=attacker.getEffect(MobEffects.WEAKNESS);
                require(weakness!=null && weakness.getDuration()==MasterCrossing.REEL,"no parry reaction");
                var shove=attacker.getDeltaMovement().subtract(motion);
                require(shove.horizontalDistance()>.12 && shove.horizontalDistance()<.2 &&
                    shove.y>0 && shove.y<.05 && shove.dot(delta)>0,"recoil "+shove+" "+how);
            }else require(damage>0,"unearned immunity "+how);
            if(how==Case.AXE){
                require(host.staggered() && !host.guarding(),"axe did not break guard");
                announced("broken");
            }
            if(how==Case.LATE)late=damage;
            if(how==Case.REAR)require(damage>late && late>0,"rear blow was reduced "+late+" vs "+damage);
            System.out.println("BRACE "+how+" at="+now+" delay="+(now-brace)+" gap="+delta.length()+
                " hand="+side+" reaction="+how.expected+" damage="+damage+" guard="+host.guarding());
        }

        void tick(){
            long now=level.getGameTime();
            require(now-start<=155,"timeout "+how+" "+frame);
            if(brace<0 && host.state(AuraFighter.WINDUP) && host.attackAnimation()!=0){
                var chosen=host.getTarget();
                require(host.technique()==1256 && (chosen==attacker || partner!=null && chosen==partner),
                    "unexpected first draw "+how+" "+host.technique()+" "+chosen);
                if(firstTarget==null)firstTarget=(Guest)chosen;
                require(chosen==firstTarget,"committed opening changed pupils "+how);
            }
            if(host.guarding())announced("guard");
            if(brace<0 && host.guarding()){
                brace=now;
                facing=host.flatLook();
                require(host.getTarget()==(partner==null?attacker:partner),"wrong guard target");
            }
            if(brace>=0 && strike<0){
                if(how.side!=0 && now<brace+how.delay)step(.17*how.side,0);
                if(now==brace+how.delay)strike(now);
            }
            int since=strike<0?-1:(int)(now-strike);
            var notes=host.trialNotes(attacker);
            if(since>=0){
                if(how==Case.LEAVE && since>0 && since<=10){
                    if(since<MasterCrossing.REEL)step(.145,-.132);
                    else step(.19,-.164);
                    if(since==10){
                        var delta=attacker.position().subtract(host.position());
                        require(facing.dot(delta)*sqrt(2)<delta.horizontalDistance(),"did not slip the lane "+delta);
                    }
                }
                boolean warned=host.state(AuraFighter.WINDUP) && host.attackAnimation()!=0;
                if(how.answer()){
                    if(warned && answer<0){
                        answer=now;follow=host.technique();locked=host.edgeYaw();built=host.edgeTick();
                        require(since>=11 && since<=16 && follow==expected && built>=9,"turn "+how+" "+follow+" after "+since);
                        announced("technique."+MasterTechniques.byId(follow).key());
                        require(!attacker.hasEffect(MobEffects.WEAKNESS) && !attacker.hasEffect(MobEffects.SLOWNESS),
                            "return denied the chance to move "+how);
                        if(how==Case.LEFT)left=follow;
                        else require(follow!=left,"left and right returned the same way");
                    }
                    if(answer>=0 && notes.beats()==opening.beats()){
                        require(host.edgeTick()==built && host.edgeYaw()==locked,"changed the promised cut "+how);
                    }
                    if(contact<0 && notes.beats()>opening.beats()){
                        require(answer>=0 && now-answer==built,"attack clock disagrees "+how);
                        contact=since;
                    }
                    if(contact>=0 && since>=contact+3)done=true;
                }else{
                    int rest=switch(how){case AXE->29;case LEAVE->15;case LATE->7;default->10;};
                    if(since<rest)require(!warned,"a second warning arrived too early "+how+" "+since);
                    if(since>=rest)done=true;
                }
            }
            frame=new Frame(now,(int)(now-start),brace<0?-1:(int)(now-brace),since,expected,
                host.attackAnimation(),host.technique(),host.edgeTick(),host.getHealth(),attacker.getHealth(),
                notes.contacts(),notes.wounds());
        }

        void close(){
            var currentNotes=host.trialNotes(attacker);
            System.out.println("BRACE_END "+how+" next="+follow+" contactTick="+contact+
                " contacts="+(currentNotes.contacts()-opening.contacts())+
                " wounds="+(currentNotes.wounds()-opening.wounds())+" elapsed="+frame.since);
            host.discard();attacker.discard();
            if(partner!=null)partner.discard();
            camera.connection.send(new ClientboundPlayerInfoRemovePacket(partner==null?List.of(attacker.getUUID()):
                List.of(attacker.getUUID(),partner.getUUID())));
        }
    }

    private void view(ClientGameTestContext client,TestSingleplayerContext w,StreetSoundRoll roll,Case how){
        var server=w.getServer();
        var bout=server.computeOnServer(s->{
            frame=null;done=false;current=new Round(how);return current;
        });
        int teacher=bout.host.getId(),guest=bout.attacker.getId();
        client.waitFor(mc->mc.level.getEntity(teacher) instanceof SwordMaster &&
            mc.level.getEntity(guest) instanceof net.minecraft.world.entity.player.Player,38);
        server.waitFor(s->failure!=null || frame!=null && frame.age()>=35,60);
        boolean shot=false,high=false,reply=false;
        int frames=0;
        while(!done && failure==null){
            Frame point=frame;
            int seen=client.computeOnClient(mc->{
                var host=(SwordMaster)mc.level.getEntity(teacher);
                if(host==null || host.guardContact()<0)return -1;
                return (int)(mc.level.getGameTime()-MasterCrossing.started(host.guardContact()));
            });
            if(roll.enabled()){
                roll.throttle();
                String name=String.format(Locale.ROOT,"guard_%s_%03d",how.label(),frames++);
                client.runOnClient(mc->roll.render(mc,name,how+" seen="+seen+" "+point));
            }
            if(!shot && seen>=1 && seen<10){
                shot=true;
                client.takeScreenshot(TestScreenshotOptions.of("guard_"+how.label()).disableCounterPrefix());
            }else if(how.answer() && !high && seen>=5 && seen<11){
                high=true;
                client.takeScreenshot(TestScreenshotOptions.of("rise_"+how.label()).disableCounterPrefix());
            }else if(how.answer() && !reply && point.since()>=15 && point.form()==point.turn()){
                reply=true;
                client.takeScreenshot(TestScreenshotOptions.of("reply_"+how.label()).disableCounterPrefix());
            }
            client.waitTicks(1);
        }
        if(failure!=null)throw new AssertionError("guard case "+how,failure);
        require(shot && (!how.answer() || high && reply),"missed client gesture "+how+" "+shot+" "+high+" "+reply);
        server.runOnServer(s->{current.close();current=null;});
        client.waitTicks(5);
    }

    @Override public void runTest(ClientGameTestContext client){
        var prefs=client.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var rig=new MasterLens(client);var w=client.worldBuilder().create();var roll=new StreetSoundRoll(client)){
            client.waitTicks(30);
            var server=w.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                server.runCommand(command);
            server.runOnServer(s->{
                camera=s.getPlayerList().getPlayers().getFirst();level=camera.level();
                camera.setGameMode(GameType.SPECTATOR);
                base=new Vec3(camera.getBlockX()+.5,183,camera.getBlockZ()+.5);
                var o=BlockPos.containing(base);
                for(int x=-13;x<=13;x++)for(int z=-13;z<=13;z++)
                    level.setBlock(o.offset(x,-1,z),((x+z)%4==0?Blocks.DEEPSLATE_TILES:
                        Blocks.POLISHED_DEEPSLATE).defaultBlockState(),2);
                active=this;
            });
            client.runOnClient(mc->{
                MastersNpcCaptureProbe.configure(mc);
                mc.options.fov().set(58);
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            w.getConnection().waitForChunksRender();
            for(var how:Case.values())view(client,w,roll,how);
        }finally{
            active=null;
            client.runOnClient(mc->{MastersNpcCaptureProbe.end();prefs.restore(mc);});
        }
    }
}
