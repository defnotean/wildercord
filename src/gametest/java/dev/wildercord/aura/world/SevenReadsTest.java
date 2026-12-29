package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.AuraStep;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static java.lang.Math.*;

/**
 * Seven repeatable responses to live, unscripted Masters. Eight separate
 * rings at once. Controlled survival opponents supply footwork, gaze and
 * item-use decisions. No move is selected, clock changed, or damage forced
 * for a Master. No repositioning after a bout begins. A larger health
 * reserve allows the comparisons to continue past the first twenty HP.
 */
public final class SevenReadsTest implements FabricClientGameTest {
    private static final int TIME=442;
    private static final int RINGS=8;
    private enum Reply {CIRCLE, STEP, YIELD, HUG, SHIELD, BOW, READ}
    private static final class Guest extends FakePlayer {
        Vec3 intent=Vec3.ZERO;
        Guest(ServerLevel l,int mark){
            super(l,new GameProfile(new UUID(4628937012L,46057L+mark),"TrialGuest"+mark));
        }
        @Override public Vec3 getLastClientMoveIntent(){return intent==null?Vec3.ZERO:intent;}
        @Override public boolean isInvulnerableTo(ServerLevel l, DamageSource why){return false;}
        @Override public void tick(){
            // FakePlayer.tick is empty. Run the normal player's clocks,
            // equipment, effects and motion once, as a connection would.
            doTick();
        }
    }
    private static volatile SevenReadsTest current;
    static {
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var here=current;
            if(here!=null && here.level.getServer()==s && here.running && here.fail==null)try{
                for(Bout duel:here.tests)duel.turn();
                if(++here.ticks>=TIME)here.running=false;
            }catch(RuntimeException|AssertionError e){here.fail=e;}
        });
    }
    private ServerLevel level;
    private ServerPlayer eye;
    private Vec3 base;
    private final Bout[] tests=new Bout[RINGS];
    private boolean running;
    private Throwable fail;
    private int ticks,catches,approaches,blocks,adjusted,changed,clean,claims,reads;
    private Vec3 ring(int slot){return base.add((slot%4-1.5)*44,0,slot<4?-22:22);}
    private final class Bout {
        final SwordMaster master;
        final Guest guest;
        final Reply reply;
        final Vec3 origin;
        final int id;
        int drawings,recognized,contributors;
        int start=-1,finished=-1,offence=-1,retorts,shieldRest;
        MasterPressure.Result ledger=MasterPressure.Result.NONE;
        MasterFootwork.Counts stepsRead=MasterFootwork.Counts.NONE;
        int guardTicks,fullSwings,attacks,chains,repeats,hits,threshold=-1,opportunities,escapes,
            punished,counters,shots,steps,attempts,rollAt,beatAt=-1,lastMove,swings,age,nextSwing,under;
        long began=-1,first=-1;
        float before=512,drain,taken;
        boolean ended,cut;
        StringBuilder history=new StringBuilder();
        Bout(int slot,int school,Reply how){
            origin=ring(slot);
            reply=how;
            id=school;
            int sample=school*Reply.values().length+how.ordinal();
            guest=new Guest(level,sample);
            guest.setGameMode(GameType.SURVIVAL);
            guest.getAttribute(Attributes.MAX_HEALTH).setBaseValue(512);
            guest.setHealth(512);
            guest.snapTo(origin.x,origin.y,origin.z+4,180,0);
            guest.setYHeadRot(180);guest.setYBodyRot(180);
            guest.getRandom().setSeed(32151+sample);
            guest.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
            guest.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(how==Reply.BOW?Items.BOW:Items.DIAMOND_SWORD));
            guest.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
            guest.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",AuraRules.SOVEREIGN,
                AuraRules.threshold(AuraRules.SOVEREIGN),100,0));
            // Without the ordinary profile packet the observer drops the
            // spawn, leaving an invisible opponent in the screen captures.
            eye.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(guest)));
            level.addNewPlayer(guest);
            master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            if(master==null)throw new AssertionError("no Master");
            master.setUUID(new UUID(77983158571L,714960217L+sample));
            master.getRandom().setSeed(21097312+sample);
            if(MethodsBMasters.owns(school))master.setPackSchool(school);
            else master.setDiscipline(school);
            master.snapTo(origin.x,origin.y,origin.z,0,0);
            level.addFreshEntity(master);
            master.mobInteract(guest,InteractionHand.MAIN_HAND);
            master.mobInteract(guest,InteractionHand.MAIN_HAND);
            if(SwordMaster.ready(guest)!=1)throw new AssertionError("enrolment "+school+" "+how);
            master.setTarget(guest);
        }
        void turn(){
            if(ended)return;
            // Once a challenger dies the encounter can release their
            // record. Read each live total once, before the next tick.
            var observed=master.trialNotes(guest);
            if(observed!=MasterPressure.Result.NONE){
                ledger=observed;
                stepsRead=master.departures(guest);
            }
            if(guest.getCooldowns().isOnCooldown(guest.getOffhandItem()))shieldRest++;
            float loss=before-guest.getHealth();
            before=guest.getHealth();
            if(loss>.001){
                hits++;cut=true;drain+=loss;
                if(threshold<0 && drain>=20)threshold=ticks;
                if(ticks-under<12 && under!=0){
                    punished++;
                    if(offence!=under){offence=under;retorts++;}
                }
            }
            if(!guest.isAlive() || !master.isAlive()){finished=ticks;ended=true;return;}
            age++;
            if(guest.isBlocking())guardTicks++;
            if(!master.started())return;
            if(first<0)first=level.getGameTime();
            int motion=master.attackAnimation();
            int ago=(int)master.attackElapsed(0);
            int beat=master.edgeTick();
            if(master.falseDraw()!=0){
                drawings++;
                if(beat!=0 || motion!=0 || master.state(AuraFighter.WINDUP))
                    throw new AssertionError("armed feint "+master.method()+" "+ticks+" "+beat);
                if(master.chamber(0)<0 || master.chamber(0)>1)throw new AssertionError("invalid chamber");
            }
            var read=master.habit(guest);
            if(read!=SecondIntention.Habit.NONE){contributors|=1<<read.ordinal();recognized++;}
            boolean announced=motion!=0 && master.state(AuraFighter.WINDUP);
            long stamp=level.getGameTime()-ago;
            if(motion!=0 && stamp!=began){
                if(start<0)start=ticks;
                began=stamp;chains++;
                int kind=master.technique()!=0?master.technique():-motion;
                if(lastMove==kind)repeats++;
                lastMove=kind;
                history.append(kind).append('@').append(ticks).append(',');
                beatAt=-1;
            }
            int remaining=(beat>0?beat:master.attackTellTicks())-ago;
            if(announced && beatAt!=beat){
                if(attacks>0 && !cut)escapes++;
                attacks++;beatAt=beat;cut=false;
            }
            Vec3 v=master.position().subtract(guest.position()).multiply(1,0,1);
            double range=v.length();
            var in=range>.01?v.normalize():new Vec3(0,0,1);
            var left=new Vec3(-in.z,0,in.x);
            float yaw=(float)toDegrees(atan2(-in.x,in.z));
            guest.setYRot(yaw);guest.setYBodyRot(yaw);guest.setYHeadRot(yaw);
            var recovery=motion!=0 && ago>master.attackTellTicks() && ago<master.attackTellTicks()+master.attackRecoveryTicks();
            boolean timing=reply==Reply.READ;
            double stride=switch(reply){
                case HUG->range>.66?.278:0;
                case CIRCLE,STEP->clamp((range-2.67)*.094,-.148,.168);
                case YIELD->range<9.2?-.216:0;
                case SHIELD->range>2.62?.102:0;
                case BOW->range<10?-.186:range>13?.195:0;
                case READ->recovery?.243:announced?-.099:clamp((range-3.457)*.111,-.184,.241);
            };
            double slide=switch(reply){
                case CIRCLE->.215;
                case STEP->.159;
                case BOW->.112;
                case READ->announced && remaining<=7?((chains&1)==0?.249:-.249):.061;
                default->0;
            };
            Vec3 delta=in.scale(stride).add(left.scale(slide));
            var offset=guest.position().subtract(origin).multiply(1,0,1);
            if(offset.length()>13 && delta.dot(offset)>0)delta=offset.normalize().scale(-.232);
            if((reply==Reply.STEP && ticks%23==10 || timing && announced && 1<=remaining &&
                remaining<=3 && range<5 && ticks>=rollAt+17) && offset.length()<12){
                attempts++;
                guest.intent=left.scale(timing && (chains&1)==1?-1:1);
                if(AuraStep.step(guest)){rollAt=ticks;steps++;}
            }
            if(rollAt==0 || ticks-rollAt>6){
                guest.intent=delta;
                var old=guest.position();
                guest.move(MoverType.PLAYER,delta);
                guest.setKnownMovement(guest.position().subtract(old));
            }
            if(reply==Reply.SHIELD && !guest.isUsingItem() && !guest.getCooldowns().isOnCooldown(guest.getOffhandItem()))
                guest.startUsingItem(InteractionHand.OFF_HAND);
            if(reply==Reply.BOW && ticks%31==22 && range>4 && guest.hasLineOfSight(master)){
                var arrow=new Arrow(level,guest,new ItemStack(Items.ARROW),guest.getMainHandItem());
                var dir=master.getBoundingBox().getCenter().subtract(guest.getEyePosition()).normalize();
                arrow.shoot(dir.x,dir.y+.021,dir.z,2.96F,0);
                level.addFreshEntity(arrow);shots++;under=ticks;
            }
            if((reply==Reply.HUG || timing && recovery) && guest.distanceToSqr(master)<8.62 &&
                    ticks>=nextSwing && guest.hasLineOfSight(master)){
                float m=master.getHealth();
                if(guest.getAttackStrengthScale(.5F)>.89)fullSwings++;
                guest.attack(master);swings++;
                under=ticks;nextSwing=ticks+14;
                if(recovery)opportunities++;
                if(master.getHealth()<m){
                    taken+=m-master.getHealth();
                    if(recovery)counters++;
                }
            }
        }
        void finish(){
            if(!cut && attacks>0 && !master.state(AuraFighter.WINDUP))escapes++;
            System.out.println("SEVEN "+id+" "+MastersRules.schoolId(id)+" "+reply+
                " ticks="+age+" chains="+chains+" consecutive="+repeats+" threats="+attacks+
                " untouched="+escapes+" losses="+hits+" hp="+drain+" first20="+threshold+
                " step="+steps+"/"+attempts+" shield="+guest.isBlocking()+
                " raised="+guardTicks+" full="+fullSwings+" arrow="+shots+" swings="+swings+" returned="+counters+"/"+opportunities+
                " punished="+punished+" dealt="+taken+" probes="+master.probes(guest)+" offering="+drawings+
                " recognized="+recognized+" habits="+contributors+" sequence="+history);
            if(ledger.wounds()>ledger.contacts() || ledger.contacts()>ledger.beats()
                || ledger.catches()>ledger.binds() || ledger.catches()>ledger.blocks()
                || ledger.catches()>0 && (shieldRest==0 || reply!=Reply.SHIELD)
                || retorts>shots+swings)
                throw new AssertionError("contradictory pressure counts "+id+" "+reply+" "+ledger);
            String end=!guest.isAlive()?"guest":!master.isAlive()?"master":"time";
            System.out.println("PRESSURE "+id+" "+MastersRules.schoolId(id)+" "+reply+
                " beats="+ledger.beats()+" contacts="+ledger.contacts()+" wounds="+ledger.wounds()+
                " blocks="+ledger.blocks()+" catches="+ledger.catches()+" binds="+ledger.binds()+
                " shieldRest="+shieldRest+" approaches="+ledger.approaches()+" adjusted="+ledger.adjusted()+
                " changed="+ledger.changed()+" retorts="+retorts+" start="+start+" stopped="+finished+" end="+end);
            if(stepsRead.longest()>stepsRead.turns() || stepsRead.correct()+stepsRead.wrong()>stepsRead.attempts()
                    || stepsRead.attempts()>0 && stepsRead.longest()<4)
                throw new AssertionError("invalid observations "+id+" "+reply+" "+stepsRead);
            System.out.println("FOOTWORK "+id+" "+MastersRules.schoolId(id)+" "+reply+
                " turns="+stepsRead.turns()+" longest="+stepsRead.longest()+" attempts="+stepsRead.attempts()+
                " correct="+stepsRead.correct()+" wrong="+stepsRead.wrong());
            if(reply==Reply.READ)reads+=stepsRead.attempts();
            catches+=ledger.catches();
            blocks+=ledger.blocks();
            approaches+=ledger.approaches();
            adjusted+=ledger.adjusted();
            changed+=ledger.changed();
            if(reply==Reply.READ && hits==0)clean++;
            if(reply==Reply.READ)claims+=counters;
            master.discard();guest.discard();
            eye.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(guest.getUUID())));
            if(reply==Reply.SHIELD && guardTicks==0 || reply==Reply.HUG && fullSwings==0)
                throw new AssertionError("player clocks "+id+" "+reply+" raised="+guardTicks+" swings="+fullSwings);
            if(first<0 || chains==0 || attacks==0)throw new AssertionError("did not fight "+id+" "+reply);
        }
    }
    private void look(int slot){
        var p=ring(slot);
        var from=p.add(8.1,2.169,10.231);
        var d=p.add(0,1,2.04).subtract(from.add(0,eye.getEyeHeight(),0));
        eye.teleportTo(level,from.x,from.y,from.z,Set.of(),(float)toDegrees(atan2(-d.x,d.z)),
            (float)-toDegrees(atan2(d.y,d.horizontalDistance())),false);
    }
    @Override public void runTest(ClientGameTestContext c){
        var saved=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var rig=new MasterLens(c);var w=c.worldBuilder().create()){
            c.waitTicks(30);
            for(String cmd:List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                w.getServer().runCommand(cmd);
            w.getServer().runOnServer(s->{
                level=s.overworld();
                eye=s.getPlayerList().getPlayers().getFirst();
                base=new Vec3(eye.getBlockX()+.5,185,eye.getBlockZ()+.5);
                eye.setGameMode(GameType.SPECTATOR);
                look(0);
                current=this;
            });
            c.runOnClient(mc->{
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            for(int i=0;i<RINGS;i++){
                int r=i;
                w.getServer().runOnServer(s->{
                    var o=BlockPos.containing(ring(r));
                    for(int dx=-21;dx<=21;dx++)for(int dz=-21;dz<=21;dz++)
                        level.setBlock(o.offset(dx,-1,dz),(dx%4==0 || dz%4==0?
                            Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState(),2);
                });
            }
            for(var how:Reply.values())for(int batch=0;batch<2;batch++){
                int start=batch*RINGS;
                w.getServer().runOnServer(s->{
                    for(int i=0;i<RINGS;i++)tests[i]=new Bout(i,start+i,how);
                    ticks=0;running=true;
                });
                if(how==Reply.CIRCLE || how==Reply.READ)for(int n=0;n<RINGS;n++){
                    int school=start+n;
                    int r=n;
                    w.getServer().runOnServer(s->look(r));
                    c.waitTicks(23);
                    int guestId=w.getServer().computeOnServer(s->tests[r].guest.getId());
                    if(w.getServer().computeOnServer(s->tests[r].guest.isAlive()))
                        c.waitFor(mc->mc.level.getEntity(guestId) instanceof net.minecraft.world.entity.player.Player,16);
                    c.takeScreenshot(TestScreenshotOptions.of("school_"+school+"_"+how.name().toLowerCase(java.util.Locale.ROOT)).disableCounterPrefix());
                }
                w.getServer().waitFor(s->fail!=null || !running,TIME+130);
                w.getServer().runOnServer(s->{
                    if(fail!=null)throw new AssertionError("bout "+start+" "+how,fail);
                    for(var b:tests)b.finish();
                });
                c.waitTicks(7);
            }
            if(reads==0)throw new AssertionError("No alternating departure was recognized in sixteen timing controls");
            if(blocks==0 || catches==0 || approaches==0 || adjusted+changed==0 || clean==0 || claims==0)
                throw new AssertionError("pressure totals blocks="+blocks+" catches="+catches+
                    " approaches="+approaches+" adjusted="+adjusted+" changed="+changed+" clean="+clean+" returns="+claims);
        }finally{
            current=null;
            c.runOnClient(mc->saved.restore(mc));
        }
    }
}
