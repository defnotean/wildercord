package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.client.mixin.BossHealthOverlayAccessor;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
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
import java.util.Set;
import java.util.UUID;

import static java.lang.Math.*;

/**
 * Two independent checks. First the actual local Survival client uses
 * a shield with its crosshair on the master. Then simulated challengers
 * change direction against all sixteen masters. The late-round fixtures
 * set the master's health once at admission. Attacks, targets, timings
 * and contact remain live. Never add these to the 112 control bouts.
 */
public final class MasterReturnTest implements FabricClientGameTest {
    private static final int TIME=234;
    private static final int RINGS=4;
    private static volatile MasterReturnTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var test=active;
            if(test==null || test.level.getServer()!=server || !test.running || test.error!=null)return;
            try{
                for(var bout:test.bouts)bout.tick();
                if(++test.age==TIME)test.running=false;
                if(test.recording>=0)test.current=test.sample(test.recording);
            }catch(AssertionError|RuntimeException fault){test.error=fault;}
        });
    }

    private static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    private ServerLevel level;
    private Vec3 base;
    private ServerPlayer visitor;
    private SwordMaster host;
    private final Bout[] bouts=new Bout[RINGS];
    private final int[] middleReply=new int[MastersRules.SCHOOLS];
    private int age;
    private boolean running;
    private volatile Throwable error;
    private int recording=-1;
    private volatile Frame current;

    private SwordMaster challenger(int school,int seed,Vec3 at,ServerPlayer player){
        var master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        require(master!=null,"master registration");
        master.setUUID(new UUID(92315410331L,2114178L+seed));
        master.getRandom().setSeed(972061L+seed);
        if(MethodsBMasters.owns(school))master.setPackSchool(school);
        else master.setDiscipline(school);
        master.snapTo(at.x,at.y,at.z,0,0);
        level.addFreshEntity(master);
        master.mobInteract(player,InteractionHand.MAIN_HAND);
        master.mobInteract(player,InteractionHand.MAIN_HAND);
        require(SwordMaster.ready(player)==1,"enrolment "+school);
        master.setTarget(player);
        return master;
    }

    private void floor(Vec3 at,int radius){
        BlockPos o=BlockPos.containing(at);
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
            var material=x%4==0 || z%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE;
            level.setBlock(o.offset(x,-1,z),material.defaultBlockState(),2);
        }
    }

    private record State(long now,int technique,int edge,int remaining,boolean blocking,boolean disabled,
                         int accepted,int offered,int turned,float hp){}

    private State check(){
        var stats=host.trialNotes(visitor);
        return new State(level.getGameTime(),host.technique(),host.edgeTick(),
            host.edgeTick()-(int)host.attackElapsed(0),visitor.isBlocking(),
            visitor.getCooldowns().isOnCooldown(visitor.getOffhandItem()),
            stats.blocks(),stats.binds(),stats.catches(),visitor.getHealth());
    }

    private static boolean warned(Minecraft mc,int id,State frame){
        if(!(mc.level.getEntity(id) instanceof SwordMaster master) || master.technique()!=frame.technique ||
            frame.technique<=0 || master.edgeTick()!=frame.edge || master.attackElapsed(0)>=frame.edge)return false;
        var combo=MasterTechniques.byId(frame.technique);
        if(combo==null)return false;
        var title=Component.translatable("boss.wildercord.master.status",MasterVictories.schoolName(MastersRules.EMBER),
            Component.translatable(combo.translationKey())).getString();
        var overlay=(BossHealthOverlayAccessor)mc.gui.hud.getBossOverlay();
        return overlay.wildercord$events().values().stream().filter(BossEvent.class::isInstance)
            .map(BossEvent.class::cast).anyMatch(e->e.getName().getString().equals(title));
    }

    private void shield(ClientGameTestContext c,TestSingleplayerContext w,StreetSoundRoll film,boolean reset){
        var server=w.getServer();
        String label=reset?"release":"held";
        int id=server.computeOnServer(s->{
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.removeAllEffects();
            visitor.getAttribute(Attributes.MAX_HEALTH).setBaseValue(160);
            visitor.setHealth(160);
            visitor.setDeltaMovement(Vec3.ZERO);
            visitor.teleportTo(level,base.x,base.y,base.z+2.61,Set.of(),180,8,false);
            visitor.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            visitor.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
            visitor.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
            host=challenger(MastersRules.EMBER,350,base,visitor);
            return host.getId();
        });
        var input=c.getInput();
        try(var ear=new SoundCheck(c)){
            c.waitFor(mc->mc.crosshairPickEntity instanceof SwordMaster opponent && opponent.started()
                && opponent.getId()==id && mc.player.getOffhandItem().is(Items.SHIELD),32);
            input.holdKey(o->o.keyUse);
            server.waitFor(s->visitor.isBlocking(),16);
            State previous=server.computeOnServer(s->check());
            System.out.println("RIM "+label+" entered "+previous);
            // Leave the admission and recipe messages in the native log.
            // Keep both the boss bar and the actual player's shield on screen.
            c.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
            long called=-1,impact=-1;
            boolean tellShot=false,catchShot=false;
            boolean lowered=false,resumed=false,turned=false,heldFirst=false;
            int firstBlocks=0;
            for(int i=0;i<243;i++){
                c.waitTicks(1);
                c.runOnClient(ear::poll);
                State seen=server.computeOnServer(s->check());
                require(seen.hp>0,"challenger died before test "+seen);
                if(film.enabled()){
                    film.throttle();
                    var frame="rim_"+label+"_"+i;
                    c.runOnClient(mc->film.render(mc,frame,label+" "+seen));
                }
                if(seen.offered>0 && called<0){
                    called=seen.now;
                    firstBlocks=seen.accepted;
                    impact=seen.now+seen.remaining;
                    require(firstBlocks>=2 && seen.blocking && seen.remaining>=7,"unearned bind "+seen);
                    if(reset)input.releaseKey(o->o.keyUse);
                }
                if(reset && called>=0 && !lowered && !seen.blocking){
                    lowered=true;
                    input.holdKey(o->o.keyUse);
                }
                if(lowered && seen.blocking)resumed=true;
                // The server can announce a bind one render frame before
                // the projected body and the updated boss bar reach the
                // client. Record an actual visible draw, after the input.
                if(!tellShot && called>=0 && seen.now>=called+2 && seen.now<impact-1 &&
                        c.computeOnClient(mc->warned(mc,id,seen))){
                    c.takeScreenshot(TestScreenshotOptions.of("board_"+label+"_tell").disableCounterPrefix());
                    tellShot=true;
                    System.out.println("RIM_VIEW "+label+" draw="+seen);
                }
                if(called>=0 && seen.now>=impact && !heldFirst){
                    require(seen.accepted==firstBlocks+1 && seen.hp==previous.hp,
                        "first clash should still be a clean block "+label+" "+seen);
                    heldFirst=true;
                }
                if(seen.turned>0){
                    require(!reset,"bind followed a released shield "+seen);
                    if(!turned){
                        require(seen.disabled && !seen.blocking && seen.hp==previous.hp,"bad shield knock "+seen);
                        turned=true;
                    }
                }
                if(heldFirst && !catchShot && seen.now>=impact+1 && seen.now<=impact+5 &&
                        c.computeOnClient(mc->mc.player.isBlocking()==reset &&
                            mc.player.getCooldowns().isOnCooldown(mc.player.getOffhandItem())!=reset)){
                    c.takeScreenshot(TestScreenshotOptions.of("board_"+label+"_catch").disableCounterPrefix());
                    catchShot=true;
                    System.out.println("RIM_VIEW "+label+" contact="+seen);
                }
                if(reset && called>=0)require(!seen.disabled,"unexpected lock "+seen);
                if(seen.accepted!=previous.accepted || seen.blocking!=previous.blocking
                        || seen.disabled!=previous.disabled || seen.offered!=previous.offered || seen.hp!=previous.hp)
                    System.out.println("RIM "+label+" "+seen);
                previous=seen;
                if(called>=0 && seen.now-called>=28)break;
            }
            require(tellShot && catchShot,"missing visible warning or response "+label+" "+tellShot+" "+catchShot);
            require(heldFirst && (reset?lowered && resumed:turned),
                label+" did not see the expected answer "+previous);
            // A lowered shield still gets vanilla's ordinary block. Only
            // the held board that actually turned should add lever noise.
            String lever=MasterSound.Detail.LEVER.key;
            var sent=ear.requested();
            var heard=ear.active().stream().filter(cue->cue.key().equals(lever)).toList();
            int expected=reset?0:1;
            require(sent.stream().filter(lever::equals).count()==expected && heard.size()==expected,
                label+" shield turn requests "+sent+" active "+heard);
            require(!sent.contains("yard_shield") && !sent.contains("aura_stance_break"),
                label+" duplicate shield impact "+sent);
            System.out.println("RIM_AUDIO "+label+" turns="+heard);
            c.takeScreenshot(TestScreenshotOptions.of("board_"+label+"_answer").disableCounterPrefix());
        }finally{
            input.releaseKey(o->o.keyUse);
            server.runOnServer(s->host.discard());
            c.waitTicks(18);
        }
    }

    private static final class Guest extends FakePlayer {
        Guest(ServerLevel level,int school){
            super(level,new GameProfile(new UUID(29181491L,503823L+school),"Return"+school));
        }
        @Override public Vec3 getLastClientMoveIntent(){return Vec3.ZERO;}
        @Override public void tick(){doTick();}
        @Override public boolean isInvulnerableTo(ServerLevel level,DamageSource source){return false;}
    }

    private Vec3 ring(int r){return base.add((r%2-.5)*42,0,(r/2-.5)*42);}

    private final class Bout {
        final int school,phase;
        final SwordMaster master;
        final Guest player;
        final StringBuilder trace=new StringBuilder();
        boolean admitted;
        int inPhase,started,locks,flipped,turns;
        int opener,reply,orbits;
        SecondIntention.Habit read;
        long previous=-1;
        int previousBeat;
        float angle;
        Vec3 locked;
        Bout(int slot,int school,int phase){
            this.school=school;
            this.phase=phase;
            var at=ring(slot);
            player=new Guest(level,school);
            player.getRandom().setSeed(243632L+school);
            player.setGameMode(GameType.SURVIVAL);
            player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(512);
            player.setHealth(512);
            player.snapTo(at.x,at.y,at.z+4,180,0);
            player.setYHeadRot(180);player.setYBodyRot(180);
            player.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
            player.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            // A tracking client needs the remote profile before the spawn
            // packet. Otherwise the simulated visitor is invisible on film.
            visitor.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)));
            level.addNewPlayer(player);
            master=challenger(school,school,at,player);
        }
        void tick(){
            if(!player.isAlive() || !master.isAlive() || !master.started())return;
            if(!admitted){
                master.setHealth(master.getMaxHealth()*(phase==1?.41F:.11F));
                admitted=true;
            }
            int current=MastersRules.phase(master.getHealth(),master.getMaxHealth());
            if(current==phase)inPhase++;
            if(master.habit(player)==SecondIntention.Habit.ORBIT)orbits++;
            int motion=master.attackAnimation(),beat=master.edgeTick();
            long stamp=level.getGameTime()-(long)master.attackElapsed(0);
            if(motion!=0 && stamp!=previous){
                previous=stamp;previousBeat=0;
                if(current==phase)started++;
                if(current==phase && SchoolForms.byId(master.technique())!=null){
                    if(opener==0)opener=master.technique();
                    else if(reply==0){reply=master.technique();read=master.habit(player);}
                }
                trace.append(master.technique()!=0?master.technique():-motion).append('@').append(age).append(',');
            }
            if(motion!=0 && beat>0 && master.state(AuraFighter.WINDUP)){
                if(beat!=previousBeat){
                    previousBeat=beat;
                    locked=master.edgeFoot();
                    angle=master.edgeYaw();
                    locks++;
                }else{
                    require(abs(master.edgeYaw()-angle)<.002,"aim changed after commitment "+school+" "+age);
                    require(locked.distanceToSqr(master.edgeFoot())<.0025,"footprint changed "+school+" "+age);
                }
            }
            var to=master.position().subtract(player.position()).multiply(1,0,1);
            var n=to.normalize();
            float yaw=(float)toDegrees(atan2(-n.x,n.z));
            player.setYRot(yaw);player.setYBodyRot(yaw);player.setYHeadRot(yaw);
            // Reverse twice without examining the current attack.
            int hand=age>=97 && age<164?-1:1;
            if(age==97 || age==164)flipped++;
            var delta=n.scale(clamp((to.length()-3)*.114,-.142,.18))
                .add(-n.z*.21*hand,0,n.x*.21*hand);
            Vec3 from=player.position();
            player.move(MoverType.PLAYER,delta);
            player.setKnownMovement(player.position().subtract(from));
            if(player.position().distanceToSqr(from)>.008)turns++;
        }
        void end(){
            var result=master.trialNotes(player);
            System.out.println("RETURN "+school+" "+MastersRules.schoolId(school)+" phase="+phase+
                " observed="+inPhase+" started="+started+" locked="+locks+" flips="+flipped+
                " moving="+turns+" hp="+player.getHealth()+" pressure="+result+" sequence="+trace);
            master.discard();player.discard();
            visitor.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
            System.out.println("RETURN_TURN "+school+" "+MastersRules.schoolId(school)+" phase="+phase+
                " orbits="+orbits+" opener="+opener+" reply="+reply+" read="+read);
            switch(SchoolReading.of(school)){
                case GALE,STONE,HOURGLASS,DAWN -> {
                    // These four repeated their complete move lists at
                    // 41% and 11%. Compare actual choices, not timestamps.
                    require(opener==SchoolForms.FIRST+school*SchoolForms.PER_SCHOOL &&
                        orbits>=15 && reply!=0 && read==SecondIntention.Habit.ORBIT,
                        "no confirmed circuit "+school+" "+phase+" "+read+" "+trace);
                    if(phase==1)middleReply[school]=reply;
                    else require(middleReply[school]!=0 && middleReply[school]!=reply,
                        "same second form on both circuits "+school+" "+reply);
                }
                default -> {}
            }
            require(admitted && inPhase>=70 && started>=2 && locks>0 && turns>=70 && flipped>0,
                "incomplete later phase "+school+" "+phase+" "+trace);
        }
    }

    /** The first lens catches a natural opener. The second waits for a
     * later exchange. Never freeze the game or position either fighter.
     * Filming is gated by the suite's own wave device. There is no live
     * screen, microphone or machine audio capture. */
    private record View(int school,int phase,int host,int guest,String label){}
    private View watch(int slot){
        var bout=bouts[slot];
        var teacher=bout.master.position();
        var pupil=bout.player.position();
        var centre=teacher.lerp(pupil,.42).add(0,1.23,0);
        var axis=pupil.subtract(teacher).multiply(1,0,1).normalize();
        if(axis.lengthSqr()<.1)axis=new Vec3(0,0,1);
        var side=new Vec3(-axis.z,0,axis.x);
        // Keep some depth to read the hands and use a lower angle for
        // foot plants. Move only the uninvolved spectator.
        var eye=centre.add(side.scale(bout.school%2==0?6.04:-6.04)).add(axis.scale(2.38)).add(0,1.24,0);
        var toward=centre.subtract(eye);
        visitor.teleportTo(level,eye.x,eye.y-visitor.getEyeHeight(),eye.z,Set.of(),
            (float)toDegrees(atan2(-toward.x,toward.z)),
            (float)-toDegrees(atan2(toward.y,toward.horizontalDistance())),false);
        recording=slot;
        current=sample(slot);
        return new View(bout.school,bout.phase,bout.master.getId(),bout.player.getId(),MastersRules.schoolId(bout.school));
    }

    private record Frame(int age,long tick,int move,int form,int lock,int until,
                         int beats,int contacts,int wounds,float hp){}
    private Frame sample(int slot){
        var b=bouts[slot];
        var t=b.master;
        var notes=t.trialNotes(b.player);
        return new Frame(age,level.getGameTime(),t.attackAnimation(),t.technique(),t.edgeTick(),
            t.edgeTick()-(int)t.attackElapsed(0),notes.beats(),notes.contacts(),notes.wounds(),b.player.getHealth());
    }

    /** Aim from the observer's existing position at the moving pair.
     * No warps, actor repositioning or changes to authoritative time.
     * Pixel estimates describe the camera, not a measured body silhouette. */
    private static final class Framing {
        private static final int FOV=46;
        private Vec3 focus;
        private int tracked,minimum=Integer.MAX_VALUE;
        private long total;
        void follow(Minecraft mc,View view){
            if(!(mc.level.getEntity(view.host) instanceof SwordMaster teacher)
                || !(mc.level.getEntity(view.guest) instanceof net.minecraft.world.entity.player.Player pupil)
                || !mc.player.isSpectator())return;
            Vec3 next=teacher.position().lerp(pupil.position(),.42).add(0,1.23,0);
            focus=focus==null?next:focus.lerp(next,.32);
            Vec3 aim=focus.subtract(mc.player.getEyePosition());
            if(aim.horizontalDistance()<.1)return;
            mc.player.setYRot((float)toDegrees(atan2(-aim.x,aim.z)));
            mc.player.setXRot((float)-toDegrees(atan2(aim.y,aim.horizontalDistance())));
            double far=max(teacher.distanceTo(mc.player),pupil.distanceTo(mc.player));
            int pixels=(int)round(1.8*mc.getWindow().getHeight()/(2*max(1,far)*tan(toRadians(FOV*.5))));
            tracked++;minimum=min(minimum,pixels);total+=pixels;
        }
        void log(View view,int count){
            require(tracked>=count-3,"missing spectator or model "+view+" "+tracked+"/"+count);
            System.out.println("RETURN_FRAME "+view.label+" tracked="+tracked+" count="+count+
                " estimatedMinimum="+minimum+" estimatedMean="+Math.round(total/(double)tracked));
        }
    }

    private void film(ClientGameTestContext c,TestSingleplayerContext w,StreetSoundRoll roll,int slot,boolean first){
        var server=w.getServer();
        if(!first)server.waitFor(s->{
            var m=bouts[slot].master;
            return age>=146 || error!=null || m.attackAnimation()!=0 &&
                m.attackElapsed(0)>=m.attackTellTicks()+m.attackRecoveryTicks()-5;
        },150);
        View view=server.computeOnServer(s->watch(slot));
        c.waitTicks(5);
        c.waitFor(mc->mc.level.getEntity(view.host) instanceof SwordMaster &&
            mc.level.getEntity(view.guest) instanceof net.minecraft.world.entity.player.Player,23);
        Frame start=current;
        Frame last=start;
        var framing=new Framing();
        int count=view.school==MastersRules.EMBER?93:63;
        int frames=0;
        for(int i=0;i<count;i++){
            roll.throttle();
            if(error!=null)throw new AssertionError("filming "+view,error);
            Frame now=current;
            if(now.age>=TIME)break;
            String frame=String.format(java.util.Locale.ROOT,"return_%02d_%03d",view.school,i);
            c.runOnClient(mc->{
                framing.follow(mc,view);
                roll.render(mc,frame,view.label+" phase="+view.phase+" "+mc.level.getGameTime()+" "+now);
            });
            last=now;
            frames++;
            c.waitTicks(1);
        }
        framing.log(view,frames);
        System.out.println("RETURN_LENS "+view.school+" "+view.label+" phase="+view.phase+" frames="+frames+
            " beats="+(last.beats-start.beats)+" contacts="+(last.contacts-start.contacts)+
            " wounds="+(last.wounds-start.wounds)+" hpLost="+(start.hp-last.hp)+" ages="+start.age+"-"+last.age);
        require(frames>=40 && last.age>start.age,"incomplete real-time camera "+view+" "+start+" "+last);
    }

    @Override public void runTest(ClientGameTestContext c){
        var options=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var rig=new MasterLens(c);var w=c.worldBuilder().create();var roll=new StreetSoundRoll(c)){
            c.waitTicks(30);
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                w.getServer().runCommand(command);
            w.getServer().runOnServer(s->{
                visitor=s.getPlayerList().getPlayers().getFirst();
                level=visitor.level();
                base=new Vec3(visitor.getBlockX()+.5,184,visitor.getBlockZ()+.5);
                floor(base,16);
            });
            c.runOnClient(mc->{
                MastersNpcCaptureProbe.configure(mc);
                mc.options.fov().set(92);
            });
            w.getConnection().waitForChunksRender();
            shield(c,w,roll,false);
            shield(c,w,roll,true);
            w.getServer().runOnServer(s->{
                visitor.setGameMode(GameType.SPECTATOR);
                visitor.teleportTo(level,base.x,base.y+9,base.z,Set.of(),180,31,false);
                active=this;
            });
            c.runOnClient(mc->{
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
                mc.options.fov().set(Framing.FOV);
            });
            for(int i=0;i<RINGS;i++){
                int ring=i;
                w.getServer().runOnServer(s->floor(ring(ring),20));
            }
            for(int phase=1;phase<=2;phase++)for(int g=0;g<MastersRules.SCHOOLS/RINGS;g++){
                int stage=phase,start=g*RINGS;
                w.getServer().runOnServer(s->{
                    for(int i=0;i<RINGS;i++)bouts[i]=new Bout(i,start+i,stage);
                    recording=-1;age=0;running=true;
                });
                if(roll.enabled()){
                    int slot=(stage-1)*2;
                    film(c,w,roll,slot,true);
                    film(c,w,roll,slot+1,false);
                }
                w.getServer().waitFor(s->error!=null || !running,TIME+100);
                w.getServer().runOnServer(s->{
                    if(error!=null)throw new AssertionError("late trial "+start+" "+stage,error);
                    for(var bout:bouts)bout.end();
                });
                c.waitTicks(5);
            }
        }finally{
            active=null;
            c.runOnClient(mc->{MastersNpcCaptureProbe.end();options.restore(mc);});
        }
    }
}
