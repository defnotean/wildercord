package dev.wildercord.aura.world;

import com.google.gson.Gson;
import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.AuraStep;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.gametest.NativeSingleplayerClose;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static java.lang.Math.*;

/**
 * Two schools per launch. Seven fresh trials in parallel with ordinary
 * health, identical equipment and no healing. The eighth lane uses the
 * shield and close riposte against a wounded master. Keep those results
 * separate. All timing is in real server ticks from trial admission.
 *
 * The server controls every master. Simulated Survival guests supply
 * steps, turns, item use and ordinary attacks. The local client watches.
 * See tools/master_outcomes.py for event definitions and comparisons.
 */
final class MasterOutcomePair {
    private static final int LIMIT=1080;
    private enum Style {CIRCLE, STEP, YIELD, HUG, SHIELD, BOW, READ, FINISH}
    private static final Style[] LANES=Style.values();
    private static final Gson JSON=new Gson();
    private static volatile MasterOutcomePair current;
    private static int worldNumber;

    static {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var pair=current;
            if(pair==null || pair.level.getServer()!=server || !pair.running || pair.fail!=null)return;
            try{
                boolean live=false;
                for(var trial:pair.round){
                    trial.act();
                    live|=!trial.done;
                }
                pair.elapsed++;
                if(!live)pair.running=false;
            }catch(RuntimeException|AssertionError error){pair.fail=error;}
        });
    }

    private static final class Guest extends FakePlayer {
        Vec3 intent=Vec3.ZERO;
        Guest(ServerLevel l,int mark){
            super(l,new GameProfile(new UUID(4628937012L,46057L+mark),"TrialGuest"+mark));
        }
        @Override public Vec3 getLastClientMoveIntent(){return intent==null?Vec3.ZERO:intent;}
        @Override public boolean isInvulnerableTo(ServerLevel l,DamageSource source){return false;}
        @Override public void tick(){doTick();}
    }

    /** One declared technique or ordinary move. `open` and `close`
     * delimit a single visible recovery. Multiple swings cannot create
     * extra openings. A negative tick means no such frame was observed. */
    private static final class Chain {
        final int at,move,phase;
        int warnings,open=-1,close=-1,available=-1;
        Chain(int tick,SwordMaster foe){
            at=tick;
            move=foe.technique()==0?-foe.attackAnimation():foe.technique();
            phase=MastersRules.phase(foe.getHealth(),foe.getMaxHealth());
        }
        void end(int tick){
            if(open>=0 && close<0)close=tick;
        }
    }
    private record Blow(int tick,boolean arrow,float charge,float dealt){}
    private record Loss(int tick,float amount){}
    private static final class Score {
        final int format,limit=LIMIT;
        final int index,mark;
        final String school;
        final Style mode;
        String result;
        boolean credited;
        float hpStart,hpEnd,masterStart,masterMax,masterEnd;
        double masterLoss,restored;
        int ticks,attempts,steps,held,raised,feint,observed;
        MasterPressure.Result pressure=MasterPressure.Result.NONE;
        final List<Blow> attacks=new ArrayList<>();
        final List<Loss> losses=new ArrayList<>();
        final List<Chain> chains=new ArrayList<>();
        Score(int school,Style mode){
            index=school;
            this.school=MastersRules.schoolId(school);
            this.mode=mode;
            // Only the independent six-HP exercise changed. Full-health
            // controls retain the original steps, equipment, marks and IDs.
            format=mode==Style.FINISH?2:1;
            // Keep the identities and random seeds of SevenReadsTest.
            mark=mode==Style.FINISH?900+index:index*7+mode.ordinal();
        }
    }
    private static void check(boolean pass,String detail){
        if(!pass)throw new AssertionError(detail);
    }

    private ServerLevel level;
    private ServerPlayer eye;
    private Vec3 base;
    private int elapsed;
    private boolean running;
    private volatile Throwable fail;
    private final Trial[] round=new Trial[LANES.length];

    private Vec3 centre(int i){return base.add((i%4-1.5)*44,0,i<4?-22:22);}
    private void build(int slot){
        var o=BlockPos.containing(centre(slot));
        for(int dx=-21;dx<=21;dx++)for(int dz=-21;dz<=21;dz++){
            var p=o.offset(dx,-1,dz);
            level.setBlock(p,(dx%4==0 || dz%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState(),2);
            // Keep a missed shot from reaching another trial.
            if(abs(dx)==21 || abs(dz)==21)for(int h=1;h<=5;h++)
                level.setBlock(p.above(h),Blocks.DEEPSLATE_BRICKS.defaultBlockState(),2);
        }
    }

    private void equip(Guest guest,boolean ranged){
        guest.setGameMode(GameType.SURVIVAL);
        check(guest.getMaxHealth()==20 && guest.getHealth()==20,"unexpected starting health");
        var book=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for(var piece:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET)){
            var stack=new ItemStack(switch(piece){
                case HEAD->Items.NETHERITE_HELMET;
                case CHEST->Items.NETHERITE_CHESTPLATE;
                case LEGS->Items.NETHERITE_LEGGINGS;
                case FEET->Items.NETHERITE_BOOTS;
                default->throw new AssertionError();
            });
            stack.enchant(book.getOrThrow(Enchantments.PROTECTION),4);
            guest.setItemSlot(piece,stack);
        }
        var sword=new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(book.getOrThrow(Enchantments.SHARPNESS),5);
        var bow=new ItemStack(Items.BOW);
        bow.enchant(book.getOrThrow(Enchantments.POWER),5);
        guest.setItemSlot(EquipmentSlot.MAINHAND,ranged?bow:sword);
        guest.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        guest.getInventory().setItem(1,ranged?sword:bow);
        guest.getInventory().setItem(2,new ItemStack(Items.ARROW,64));
        guest.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",AuraRules.SOVEREIGN,
            AuraRules.threshold(AuraRules.SOVEREIGN),100,0));
    }

    private final class Trial {
        final Score out;
        final Guest player;
        final SwordMaster foe;
        final Vec3 origin;
        boolean done;
        long joined=-1,began=-1;
        int rollAt=-50,nextSwing;
        float hp,boss;
        Chain chain;

        Trial(int school,Style style){
            out=new Score(school,style);
            origin=centre(style.ordinal());
            player=new Guest(level,out.mark);
            equip(player,style==Style.BOW);
            player.snapTo(origin.x,origin.y,origin.z+4,180,0);
            player.setYHeadRot(180);player.setYBodyRot(180);
            player.getRandom().setSeed(32151L+out.mark);
            eye.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)));
            level.addNewPlayer(player);
            foe=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            check(foe!=null,"missing Sword Master");
            foe.setUUID(new UUID(77983158571L,714960217L+out.mark));
            foe.getRandom().setSeed(21097312L+out.mark);
            if(MethodsBMasters.owns(school))foe.setPackSchool(school);
            else foe.setDiscipline(school);
            foe.snapTo(origin.x,origin.y,origin.z,0,0);
            check(level.addFreshEntity(foe),"master spawn");
            foe.mobInteract(player,InteractionHand.MAIN_HAND);
            foe.mobInteract(player,InteractionHand.MAIN_HAND);
            check(!MasterVictories.progress(player).cleared(school),"inherited victory");
            check(MasterLesson.book(player).notes().isEmpty() && MasterRematch.ledger(player).notes().isEmpty(),
                "inherited guest history "+school+" "+style);
            check(SwordMaster.ready(player)==1,"admission "+school+" "+style);
            foe.setTarget(player);
        }

        /** Sample once after server movement and once after the guest's
         * own action. A projectile can land on a later tick. */
        private void health(int tick){
            float p=player.getHealth(),m=foe.getHealth();
            if(p<hp)out.losses.add(new Loss(tick,hp-p));
            if(m<boss)out.masterLoss+=boss-m;
            if(m>boss)out.restored+=m-boss;
            check(p<=hp,"unexpected healing "+out.school+" "+out.mode);
            hp=p;boss=m;
        }

        private boolean ended(int tick,boolean timeout){
            if(player.getHealth()>0 && foe.getHealth()>0 && !timeout)return false;
            if(chain!=null)chain.end(tick+1);
            out.ticks=tick+1;
            out.hpEnd=hp;
            out.masterEnd=boss;
            out.result=hp<=0?(boss<=0?"both":"guest"):boss<=0?"master":"time";
            out.credited=MasterVictories.progress(player).cleared(out.index);
            check(out.credited==out.result.equals("master"),"victory record disagrees with outcome "+out.mode);
            done=true;
            return true;
        }

        private void shoot(int tick){
            // Consume an actual arrow and draw the bow to full power.
            if(!player.isUsingItem()){
                if(tick%31==1 && player.hasLineOfSight(foe) && !player.getInventory().getItem(2).isEmpty())
                    player.startUsingItem(InteractionHand.MAIN_HAND);
                return;
            }
            if(player.getTicksUsingItem()<20 || !player.hasLineOfSight(foe))return;
            var aim=foe.getBoundingBox().getCenter().subtract(player.getEyePosition());
            player.setXRot((float)-toDegrees(atan2(aim.y,aim.horizontalDistance())+.021));
            int arrows=player.getInventory().getItem(2).getCount();
            player.releaseUsingItem();
            if(player.getInventory().getItem(2).getCount()<arrows)
                out.attacks.add(new Blow(tick,true,1,0));
        }

        private void act(){
            if(done)return;
            long now=level.getGameTime();
            if(joined<0){
                check(elapsed<18,"trial did not begin");
                if(!foe.started())return;
                joined=now;
                out.masterMax=foe.getMaxHealth();
                check(foe.getHealth()==out.masterMax && out.masterMax>=1000,"master did not start at full health");
                int solo=dev.wildercord.monster.TemperingRules.threat(0,AuraRules.SOVEREIGN);
                check(foe.challengerCount()==1 && dev.wildercord.monster.Tempering.threat(foe)==solo &&
                    foe.getMaxHealth()==(float)(MastersRules.health(1)*dev.wildercord.monster.TemperingRules.health(solo)),
                    "another lane affected admission "+out.school+" "+foe.getMaxHealth());
                if(out.mode==Style.FINISH)foe.setHealth(6);
                out.masterStart=boss=foe.getHealth();
                out.hpStart=hp=player.getHealth();
                check(hp==20,"wrong starting health "+out.mode);
            }
            int tick=Math.toIntExact(now-joined);
            if(tick==10)check(player.getArmorValue()==20,"gear did not settle "+out.mode);
            var notes=foe.trialNotes(player);
            if(notes!=MasterPressure.Result.NONE)out.pressure=notes;
            health(tick);
            if(ended(tick,false))return;
            check(player.isAlive() && foe.isAlive() && foe.canHarmParticipant(player),
                "living trial lost a participant "+out.school+" "+out.mode+" "+tick);

            int motion=foe.attackAnimation();
            int ago=(int)foe.attackElapsed(0);
            long stamp=now-ago;
            if(motion!=0 && stamp!=began){
                if(chain!=null)chain.end(tick);
                began=stamp;
                chain=new Chain(tick,foe);
                out.chains.add(chain);
            }
            boolean warned=motion!=0 && foe.state(AuraFighter.WINDUP);
            if(warned)chain.warnings++;
            if(foe.falseDraw()!=0){
                check(!warned && foe.edgeTick()==0,"an armed feint");
                out.feint++;
            }
            if(foe.habit(player)!=SecondIntention.Habit.NONE)out.observed++;
            if(player.isBlocking())out.held++;
            if(foe.guarding())out.raised++;

            // Start only after the last visible beat. A blocked lane,
            // unpaid feint, held defence or cancelled move cannot earn
            // a recovery. Do not inspect private AI timers or decisions.
            int tell=foe.attackTellTicks(),edge=foe.edgeTick();
            int remaining=(edge>0?edge:tell)-ago;
            boolean recovery=motion!=0 && !warned && !foe.guarding() && !foe.staggered() &&
                !foe.state(AuraFighter.DASH) && ago>tell && ago<tell+foe.attackRecoveryTicks();
            if(chain!=null){
                if(!recovery)chain.end(tick);
                else if(chain.open<0)chain.open=tick;
            }

            var toward=foe.position().subtract(player.position()).multiply(1,0,1);
            double range=toward.length();
            var in=range>.01?toward.normalize():new Vec3(0,0,1);
            var left=new Vec3(-in.z,0,in.x);
            float yaw=(float)toDegrees(atan2(-in.x,in.z));
            player.setYRot(yaw);player.setYBodyRot(yaw);player.setYHeadRot(yaw);
            boolean timing=out.mode==Style.READ || out.mode==Style.FINISH;
            boolean finish=out.mode==Style.FINISH;
            if(finish){
                // Turn into the visible draw, settle behind a real shield
                // and drop it once the last stroke has passed. A disable,
                // broken item or failure to face the cut still matters.
                player.setXRot((float)toDegrees(atan2(player.getEyeY()-foe.getBoundingBox().getCenter().y,range)));
                if(recovery && player.isUsingItem())player.stopUsingItem();
                if(!recovery && warned && !player.isUsingItem() && player.getOffhandItem().is(Items.SHIELD)
                    && !player.getCooldowns().isOnCooldown(player.getOffhandItem()))player.startUsingItem(InteractionHand.OFF_HAND);
            }
            int side=(out.chains.size()&1)==1?-1:1;
            double stride=switch(out.mode){
                case HUG->range>.66?.278:0;
                case CIRCLE,STEP->clamp((range-2.67)*.094,-.148,.168);
                case YIELD->range<9.2?-.216:0;
                case SHIELD->range>2.62?.06:0;
                case BOW->range<10?-.186:range>13?.195:0;
                case READ->recovery?.243:warned?-.099:clamp((range-3.457)*.111,-.184,.241);
                case FINISH->clamp((range-2.16)*.25,-.13,.216);
            };
            double slide=switch(out.mode){
                case CIRCLE->.215;
                case STEP->.159;
                case BOW->.112;
                case READ->warned && remaining<=7?side*.249:.061;
                default->0;
            };
            var delta=in.scale(stride).add(left.scale(slide));
            // Keep the bow's movement penalty while drawing.
            if(out.mode==Style.BOW && player.isUsingItem())delta=delta.scale(.30);
            var offset=player.position().subtract(origin).multiply(1,0,1);
            if(offset.length()>13 && delta.dot(offset)>0)delta=offset.normalize().scale(-.232);
            if(finish && player.isUsingItem())delta=delta.scale(.2);
            if((out.mode==Style.STEP && tick%23==10 || out.mode==Style.READ && warned && 1<=remaining &&
                remaining<=3 && range<5 && tick>=rollAt+17) && offset.length()<12){
                out.attempts++;
                player.intent=left.scale(timing?side:1);
                if(AuraStep.step(player)){rollAt=tick;out.steps++;}
            }
            if(tick-rollAt>6){
                player.intent=delta;
                var old=player.position();
                player.move(MoverType.PLAYER,delta);
                player.setKnownMovement(player.position().subtract(old));
            }
            if(out.mode==Style.SHIELD && !player.isUsingItem() && !player.getCooldowns().isOnCooldown(player.getOffhandItem()))
                player.startUsingItem(InteractionHand.OFF_HAND);
            if(out.mode==Style.BOW)shoot(tick);

            float power=player.getAttackStrengthScale(.5F);
            boolean ready=player.getMainHandItem().is(Items.NETHERITE_SWORD) && !player.isUsingItem() &&
                tick>=nextSwing && power>.89 && tick-rollAt>6 &&
                player.distanceToSqr(foe)<8.62 && player.hasLineOfSight(foe);
            if(ready && recovery && chain.available<0 && chain.close<0)chain.available=tick;
            // Give the finishing visitor two ticks to recognize the opening.
            boolean sawRecovery=!finish || chain!=null && chain.open>=0 && tick>=chain.open+2;
            if(ready && (out.mode==Style.HUG || timing && recovery && sawRecovery)){
                float prior=foe.getHealth();
                player.attack(foe);
                dev.wildercord.compat.McEntities.swing(player,InteractionHand.MAIN_HAND,true);
                out.attacks.add(new Blow(tick,false,power,max(0,prior-foe.getHealth())));
                nextSwing=tick+14;
            }
            health(tick);
            ended(tick,tick+1>=LIMIT);
        }

        void close(){
            check(done && !out.chains.isEmpty(),"incomplete trial "+out.school+" "+out.mode);
            check(out.mode!=Style.SHIELD || out.held>0,"no functional shield");
            check(out.mode!=Style.FINISH || out.held>0 && out.attempts==0,"missing close guard "+out.school);
            check(out.mode!=Style.BOW || !out.attacks.isEmpty(),"no bow release");
            check(out.mode!=Style.HUG || !out.attacks.isEmpty(),"no close swings");
            check(out.mode!=Style.STEP || out.steps>0,"no legal Aura Step");
            check(out.pressure.wounds()<=out.pressure.contacts() && out.pressure.contacts()<=out.pressure.beats(),
                "impossible pressure totals");
            System.out.println("COURT "+JSON.toJson(out));
            foe.discard();
            player.discard();
            eye.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
        }
    }

    private record View(int master,int player,String school){}
    private View start(int school){
        for(var mode:LANES)round[mode.ordinal()]=new Trial(school,mode);
        elapsed=0;
        running=true;
        var bout=round[Style.FINISH.ordinal()];
        return new View(bout.foe.getId(),bout.player.getId(),bout.out.school);
    }

    private void watch(ClientGameTestContext client,TestSingleplayerContext world,int school){
        var server=world.getServer();
        var view=server.computeOnServer(s->start(school));
        client.waitFor(mc->mc.level.getEntity(view.master) instanceof SwordMaster &&
            mc.level.getEntity(view.player) instanceof net.minecraft.world.entity.player.Player,24);
        int finish=Style.FINISH.ordinal();
        server.waitFor(s->fail!=null || elapsed>=48 || !round[finish].out.chains.isEmpty(),65);
        if(fail==null){
            client.takeScreenshot(TestScreenshotOptions.of("finish_"+view.school+"_tell").disableCounterPrefix());
            // The second image may be a miss, a counter, a defeat, or a
            // withdrawal. Only the server receipt determines the outcome.
            server.waitFor(s->fail!=null || elapsed>=76 || round[finish].done ||
                !round[finish].out.attacks.isEmpty() || !round[finish].out.losses.isEmpty(),95);
            client.takeScreenshot(TestScreenshotOptions.of("finish_"+view.school+"_later").disableCounterPrefix());
        }
        server.waitFor(s->fail!=null || !running,LIMIT+100);
        server.runOnServer(s->{
            if(fail!=null)throw new AssertionError("master outcomes "+view.school,fail);
            for(var trial:round)trial.close();
        });
        client.waitTicks(8);
    }

    void run(ClientGameTestContext client,int first){
        check(first>=0 && first%2==0 && first+1<MastersRules.SCHOOLS,"school pair "+first);
        check(current==null && !NativeSingleplayerClose.isActive(),"a previous outcome world is still live");
        check(client.computeOnClient(mc->mc.level==null && mc.getSingleplayerServer()==null),
            "starting a pair in another test's world");
        int session=++worldNumber;
        var previousClose=NativeSingleplayerClose.lastReceipt();
        var previousRig=System.getProperty("wildercord.masterRig");
        var options=client.computeOnClient(MastersNpcCaptureProbe.Options::save);
        Thread serverThread;
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(30);
            var server=world.getServer();
            serverThread=server.computeOnServer(s->Thread.currentThread());
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory true",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                server.runCommand(command);
            server.runOnServer(s->{
                check(s.getPlayerList().getPlayers().size()==1,"unexpected actor from another pair");
                eye=s.getPlayerList().getPlayers().getFirst();
                level=eye.level();
                base=new Vec3(eye.getBlockX()+.5,185,eye.getBlockZ()+.5);
                eye.setGameMode(GameType.SPECTATOR);
                var at=centre(Style.FINISH.ordinal());
                var from=at.add(6.23,1.14,5.23);
                var aim=at.add(0,1.08,2.17).subtract(from.add(0,eye.getEyeHeight(),0));
                eye.teleportTo(level,from.x,from.y,from.z,Set.of(),(float)toDegrees(atan2(-aim.x,aim.z)),
                    (float)-toDegrees(atan2(aim.y,aim.horizontalDistance())),false);
                current=this;
            });
            client.runOnClient(mc->{
                MastersNpcCaptureProbe.configure(mc);
                mc.options.fov().set(66);
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            for(int i=0;i<LANES.length;i++){
                int slot=i;
                server.runOnServer(s->build(slot));
            }
            world.getConnection().waitForChunksRender();
            watch(client,world,first);
            watch(client,world,first+1);
            server.runOnServer(s->{
                check(!running && fail==null,"pair ended before its guests");
                for(var trial:round)
                    check(trial.done && trial.foe.isRemoved() && trial.player.isRemoved(),"live actor after pair");
            });
        }finally{
            current=null;
            client.runOnClient(mc->{MastersNpcCaptureProbe.end();options.restore(mc);});
        }
        // A grouped launch can share the client process only. Each pair
        // must have shut down its own world before another may start.
        var server=level.getServer();
        client.waitFor(mc->!serverThread.isAlive() && mc.level==null && mc.getSingleplayerServer()==null,200);
        var receipt=NativeSingleplayerClose.lastReceipt();
        check(!server.isRunning() && server.isShutdown() && !NativeSingleplayerClose.isActive()
            && receipt!=null && receipt!=previousClose && receipt.submissions()==1 && receipt.completed(),
            "missing independent shutdown for "+first);
        check(java.util.Objects.equals(previousRig,System.getProperty("wildercord.masterRig")),"master rig leaked");
        client.waitFor(mc->options.equals(MastersNpcCaptureProbe.Options.save(mc)),40);
        System.out.println("COURT_CLOSED first="+first+" session="+session);
    }
}
