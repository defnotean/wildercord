package dev.wildercord.aura.world;

import com.google.gson.Gson;
import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.Aura;
import dev.wildercord.aura.AuraGuard;
import dev.wildercord.aura.BladeRules;
import dev.wildercord.aura.BladeSmithing;
import dev.wildercord.aura.BladeSmithingRules;
import dev.wildercord.aura.BondedBlades;
import dev.wildercord.aura.Stance;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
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
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static java.lang.Math.*;

/**
 * Separate from the seven fixed controls. Supply a late-game kit, then fight
 * from full health on both sides until the kill or the time limit. Eight
 * independent server-controlled Survival simulations and one local observer.
 * Timing reads use only visible guard, tell and recovery information.
 */
final class MasterEndurance {
    private static final int LIMIT=2160;
    private static final Gson JSON=new Gson();
    private static volatile MasterEndurance current;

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
            super(l,new GameProfile(new UUID(8827940719L,57192L+mark),"Veteran"+mark));
        }
        @Override public Vec3 getLastClientMoveIntent(){return intent==null?Vec3.ZERO:intent;}
        @Override public boolean isInvulnerableTo(ServerLevel l,DamageSource source){return false;}
        // Capture both native defence stages, including the cases where
        // a shield, a parry or immunity kept a stage from running (-1).
        private float beforePlate,afterPlate,afterMagic;
        private long began=-1;
        @Override protected float getDamageAfterArmorAbsorb(DamageSource source,float raw){
            beforePlate=raw;
            return afterPlate=super.getDamageAfterArmorAbsorb(source,raw);
        }
        @Override protected float getDamageAfterMagicAbsorb(DamageSource source,float raw){
            return afterMagic=super.getDamageAfterMagicAbsorb(source,raw);
        }
        @Override public boolean hurtServer(ServerLevel l,DamageSource source,float amount){
            beforePlate=afterPlate=afterMagic=-1;
            float hp=getHealth(),reserve=getAbsorptionAmount();
            boolean shield=isBlocking(),guard=AuraGuard.guarding(this);
            int armour=getArmorValue();
            long tick=l.getGameTime()-began;
            boolean accepted=super.hurtServer(l,source,amount);
            if(began>=0 && source.getEntity() instanceof SwordMaster m){
                int pose=m.attackAnimation();
                // A travelling crescent can outlive its release pose.
                // Keep amount and pose separate in the receipt.
                var pass=new Pass(m.school(),tick,pose,amount,shield,guard,armour,beforePlate,
                        afterPlate,afterMagic,hp,reserve,getHealth(),getAbsorptionAmount(),accepted);
                System.out.println("MASTER_PASS "+JSON.toJson(pass));
                if(pose>=1 && pose<=4 && hp==20 && reserve>=16 && armour==20
                        && amount>0 && amount<=23 && beforePlate>0){
                    check(getHealth()>0 && afterMagic<36,"a quick contact erased a fresh guard "+pass);
                }
            }
            return accepted;
        }
        @Override public void tick(){doTick();}
    }

    private record Pass(int school,long tick,int pose,float force,boolean blocking,boolean guarding,
                        int armour,float beforePlate,float afterPlate,float afterMagic,
                        float health,float shield,float endHealth,float endShield,boolean accepted){}
    private enum Opening { NONE, BRACE, STANCE, BREATH, RECOVERY }
    private record Swing(int tick,Opening at,int phase,float charge,double range,
                         float before,float after,boolean broke,int riposte){}
    private record Loss(int tick,float health,float shield){}
    private record Warning(int tick,int move,int phase){}
    private static final class Score {
        final int format=2, limit=LIMIT, index;
        final String strategy;
        final String school;
        final List<Integer> catches=new ArrayList<>();
        final List<Swing> attacks=new ArrayList<>();
        final List<Loss> hits=new ArrayList<>();
        final List<Warning> warnings=new ArrayList<>();
        MasterPressure.Result pressure=MasterPressure.Result.NONE;
        int taps,armour,ticks,steel,guardTicks,secondsOfStrength;
        int firstMiddle=-1,firstLate=-1;
        float max,hp,playerEnd,absorption,remaining,aura;
        boolean credited;
        String result;
        Score(int index,boolean last){
            this.index=index;
            school=MastersRules.schoolId(index);
            strategy=last?"last":"first";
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
    private final Trial[] round=new Trial[8];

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

    private void equip(Guest guest){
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
        var axe=AuraWorld.forged(AuraWorldRules.Forged.BULWARK_MAUL,true);
        axe.enchant(book.getOrThrow(Enchantments.SHARPNESS),5);
        guest.setItemSlot(EquipmentSlot.MAINHAND,axe);
        guest.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("crimson",AuraRules.SOVEREIGN,
            AuraRules.threshold(AuraRules.SOVEREIGN),AuraRules.capacity(AuraRules.SOVEREIGN),0));
        // Explicit fixture progression, never a claim that the hunt, bond
        // ceremony, trait choice or thirty steel drops happened in this run.
        check(BondedBlades.bond(guest,InteractionHand.MAIN_HAND,"training"),"could not bind the maul");
        check(BondedBlades.addHistory(guest,Map.of(BladeRules.BOSSES,1),Map.of()),"boss history");
        check(BondedBlades.setResonance(guest,BladeRules.threshold(BladeRules.SOULFORGED)),"tier");
        check(BondedBlades.forceTrait(guest,BladeRules.MOUNTAINFELLER),"trait");
        var steel=new ItemStack(BladeSmithing.MASTER_STEEL,BladeSmithingRules.totalSteel(BladeSmithingRules.MAX_TEMPER));
        for(int t=1;t<=BladeSmithingRules.MAX_TEMPER;t++){
            var temper=BladeSmithing.temper(guest.getMainHandItem(),steel,guest);
            check(temper!=null && BladeSmithing.temper(temper.out())==t,"illegal temper "+t);
            steel.shrink(temper.steel());
            guest.setItemSlot(EquipmentSlot.MAINHAND,temper.out());
        }
        check(steel.isEmpty() && Aura.coated(guest),"maul readiness");
        // Actual item use. Both buffs run on their normal clocks and expire.
        guest.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
        guest.startUsingItem(InteractionHand.OFF_HAND);
    }

    private final class Trial {
        final Score out;
        final Guest player;
        final Vec3 origin;
        final Component breath,open,broken;
        SwordMaster foe;
        long began=-1,lastStart=-1,drop=-1,lastBrace=-100;
        int swung=-100,entry;
        boolean done,drank,planned;
        Opening previous=Opening.NONE;
        float health,extra;

        Trial(int index,int slot){
            out=new Score(index,readLast);
            player=new Guest(level,index);
            origin=centre(slot);
            player.snapTo(origin.x,origin.y,origin.z+2.61,180,0);
            player.setYHeadRot(180);player.setYBodyRot(180);
            player.getRandom().setSeed(4739210L+index);
            eye.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)));
            level.addNewPlayer(player);
            equip(player);
            open=status("recover");
            breath=status("breathing");
            broken=status("broken");
        }

        Component status(String key){
            return Component.translatable("boss.wildercord.master.status",MasterVictories.schoolName(out.index),
                Component.translatable("boss.wildercord.master."+key));
        }

        private void prepare(){
            check(elapsed<126,"timed out using provisions "+out.school);
            if(player.isUsingItem())return;
            if(!drank){
                check(player.getAbsorptionAmount()>0,"apple not consumed");
                var dose=PotionContents.createItemStack(Items.POTION,Potions.STRONG_STRENGTH);
                player.setItemSlot(EquipmentSlot.OFFHAND,dose);
                player.startUsingItem(InteractionHand.OFF_HAND);
                drank=true;
                return;
            }
            check(player.hasEffect(MobEffects.STRENGTH),"potion not consumed");
            var shield=new ItemStack(Items.SHIELD);
            shield.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.UNBREAKING),3);
            player.setItemSlot(EquipmentSlot.OFFHAND,shield);
            foe=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            check(foe!=null,"master create");
            foe.setUUID(new UUID(911370205L,571928L+out.index));
            foe.getRandom().setSeed(723174L+out.index);
            if(MethodsBMasters.owns(out.index))foe.setPackSchool(out.index);
            else foe.setDiscipline(out.index);
            foe.snapTo(origin.x,origin.y,origin.z,0,0);
            check(level.addFreshEntity(foe),"spawn "+out.school);
            foe.mobInteract(player,InteractionHand.MAIN_HAND);
            foe.mobInteract(player,InteractionHand.MAIN_HAND);
            check(!MasterVictories.progress(player).cleared(out.index),"inherited credit");
            check(SwordMaster.ready(player)==1,"admission "+out.school);
            foe.setTarget(player);
        }

        private void start(long now){
            check(elapsed<158,"trial stalled "+out.school);
            if(!foe.started())return;
            began=now;
            player.began=now;
            out.max=foe.getMaxHealth();
            check(out.max>=1000 && foe.getHealth()==out.max,"wounded master");
            int solo=dev.wildercord.monster.TemperingRules.threat(0,AuraRules.SOVEREIGN);
            check(foe.challengerCount()==1 && dev.wildercord.monster.Tempering.threat(foe)==solo &&
                foe.getMaxHealth()==(float)(MastersRules.health(1)*dev.wildercord.monster.TemperingRules.health(solo)),
                "another lane affected admission "+out.school+" "+foe.getMaxHealth());
            out.armour=player.getArmorValue();
            out.hp=health=player.getHealth();
            out.absorption=extra=player.getAbsorptionAmount();
            check(out.armour==20 && out.hp==20 && extra>0,"loadout incomplete "+out.school);
            var strength=player.getEffect(MobEffects.STRENGTH);
            check(strength!=null && strength.getAmplifier()==1,"wrong potion");
            out.secondsOfStrength=strength.getDuration()/20;
            check(Aura.stage(player)==AuraRules.SOVEREIGN && BladeSmithing.temper(player.getMainHandItem())==5,
                "lost the bond");
        }

        private boolean ended(int tick,boolean timeout){
            float hp=player.getHealth(),absorb=player.getAbsorptionAmount();
            if(hp<health || absorb<extra)out.hits.add(new Loss(tick,max(0,health-hp),max(0,extra-absorb)));
            health=hp;extra=absorb;
            if(player.isAlive() && foe.isAlive() && !timeout)return false;
            check(player.isAlive()==(hp>0) && foe.isAlive()==(foe.getHealth()>0),"trial abandoned");
            out.credited=MasterVictories.progress(player).cleared(out.index);
            out.steel=player.getInventory().countItem(BladeSmithing.MASTER_STEEL);
            out.ticks=tick+1;
            out.result=hp<=0?foe.getHealth()<=0?"both":"guest":foe.getHealth()<=0?"master":"time";
            out.playerEnd=hp;
            out.remaining=foe.getHealth();
            out.aura=Aura.aura(player);
            check(out.credited==out.result.equals("master") && out.steel==(out.credited?BladeSmithingRules.FIRST_STEEL:0),
                "victory or steel mismatch "+out.school+" "+out.result+" "+out.steel);
            done=true;
            System.out.println("ENDURANCE "+JSON.toJson(out));
            return true;
        }

        private Opening opportunity(){
            if(out.warnings.isEmpty())return Opening.NONE;
            if(foe.guarding())return Opening.BRACE;
            var title=foe.announced();
            if(broken.equals(title))return Opening.STANCE;
            if(breath.equals(title))return Opening.BREATH;
            return open.equals(title)?Opening.RECOVERY:Opening.NONE;
        }

        private void faceAndStep(Opening chance){
            var delta=foe.position().subtract(player.position());
            var line=delta.multiply(1,0,1);
            double gap=line.length();
            var ahead=gap>.001?line.normalize():new Vec3(0,0,-1);
            float yaw=(float)toDegrees(atan2(-ahead.x,ahead.z));
            player.setYRot(yaw);player.setYBodyRot(yaw);player.setYHeadRot(yaw);
            player.setXRot((float)toDegrees(atan2(player.getEyeY()-foe.getBoundingBox().getCenter().y,gap)));
            var left=new Vec3(-ahead.z,0,ahead.x);
            var centre=origin.subtract(player.position()).multiply(1,0,1);
            double across=centre.length()>9?(left.dot(centre)>0?1:-1)*.16:0;
            double pace=clamp((gap-(chance==Opening.NONE?2.39:1.91))*.28,-.136,.222);
            var intent=ahead.scale(pace).add(left.scale(across));
            if(centre.length()>14 && intent.dot(centre)<0)intent=centre.normalize().scale(.2);
            if(intent.length()>.222)intent=intent.normalize().scale(.222);
            if(player.isUsingItem())intent=intent.scale(.2);
            if(player.isShiftKeyDown())intent=intent.scale(.3);
            player.intent=intent;
            var old=player.position();
            player.move(MoverType.PLAYER,intent);
            player.setKnownMovement(player.position().subtract(old));
        }

        private void defend(long now){
            if(now>=drop)player.setShiftKeyDown(false);
            int until=foe.edgeTick()-(int)foe.attackElapsed(0);
            // Both cues are public windup data. For a named sequence
            // hold the tap until the visible last edge. Ordinary cuts
            // use the same three-tick reaction in both strategies.
            boolean ready=!readLast || foe.technique()==0 || foe.edgeTick()>=foe.attackTellTicks();
            if(planned && ready && foe.state(AuraFighter.WINDUP) && until>=1 && until<=5 &&
                    player.distanceToSqr(foe)<22 && Aura.aura(player)>=AuraRules.GUARD_RAISE_COST){
                if(player.isUsingItem())player.stopUsingItem();
                if(until<=3){
                    planned=false;
                    player.setShiftKeyDown(true);
                    if(AuraGuard.raise(player)){
                        out.taps++;
                        lastBrace=now;
                        drop=now+until;
                    }else player.setShiftKeyDown(false);
                }
                return;
            }
            if(now>=drop && !player.isUsingItem() && player.getOffhandItem().is(Items.SHIELD) &&
                    !player.getCooldowns().isOnCooldown(player.getOffhandItem()))
                player.startUsingItem(InteractionHand.OFF_HAND);
        }

        private void attack(int tick,Opening at){
            player.setShiftKeyDown(false);
            if(player.isUsingItem()){
                player.stopUsingItem();
                return;
            }
            // Let the displayed opportunity persist before reacting. No
            // knowledge of recovery expiry, dodge focus or future input.
            float charge=player.getAttackStrengthScale(.5F);
            double gap=player.distanceTo(foe);
            if(tick<entry+2 || tick<swung+20 || charge<.99 || gap>2.88 || !player.hasLineOfSight(foe))return;
            float before=foe.getHealth();
            int phase=MastersRules.phase(before,out.max);
            player.attack(foe);
            dev.wildercord.compat.McEntities.swing(player,InteractionHand.MAIN_HAND,true);
            boolean broke=at==Opening.BRACE && foe.isAlive() && !foe.guarding() && foe.staggered();
            int turn=foe.returnRank(player);
            if(turn>0){
                check(turn<=3 && before>foe.getHealth() && at!=Opening.BRACE,"return without a wound");
                check(out.catches.stream().anyMatch(when->when<tick && tick-when<=MasterRiposte.WINDOW),
                    "return without an earlier perfect catch "+out.school+" "+tick+" "+out.catches);
                System.out.println("RETURN STROKE "+out.school+" "+tick+" rank="+turn+" at="+at+
                    " gap="+gap+" charge="+charge+" loss="+(before-foe.getHealth()));
            }
            out.attacks.add(new Swing(tick,at,phase,charge,gap,before,foe.getHealth(),broke,turn));
            swung=tick;
        }

        private void act(){
            if(done)return;
            long now=level.getGameTime();
            if(foe==null){prepare();return;}
            if(began<0){start(now);if(began<0)return;}
            int tick=Math.toIntExact(now-began);
            var notes=foe.trialNotes(player);
            if(notes!=MasterPressure.Result.NONE)out.pressure=notes;
            if(ended(tick,false))return;
            check(foe.canHarmParticipant(player),"participant left "+out.school+" "+tick);
            int phase=MastersRules.phase(foe.getHealth(),out.max);
            if(phase>=1 && out.firstMiddle<0)out.firstMiddle=tick;
            if(phase>=2 && out.firstLate<0)out.firstLate=tick;
            if(player.isBlocking())out.guardTicks++;
            var caught=AuraGuard.caught(player);
            if(caught!=null && caught.at()==now && caught.attacker()==foe)out.catches.add(tick);
            if(foe.attackAnimation()!=0 && now-(int)foe.attackElapsed(0)!=lastStart){
                lastStart=now-(int)foe.attackElapsed(0);
                int move=foe.technique()>0?foe.technique():-foe.attackAnimation();
                out.warnings.add(new Warning(tick,move,phase));
                planned=now-lastBrace>AuraRules.GUARD_REST+4;
            }
            var at=opportunity();
            if(at!=previous){entry=tick;previous=at;}
            faceAndStep(at);
            if(at==Opening.NONE)defend(now);else attack(tick,at);
            ended(tick,tick+1>=LIMIT);
        }

        void close(){
            check(done && !out.warnings.isEmpty(),"incomplete "+out.school);
            foe.discard();
            player.discard();
            eye.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
        }
    }

    private void watch(ClientGameTestContext client,TestSingleplayerContext world,int first){
        var server=world.getServer();
        server.runOnServer(s->{
            for(int i=0;i<round.length;i++)round[i]=new Trial(first+i,i);
            running=true;
        });
        int picture=0;
        for(int sample:new int[]{102,240,600,1100,1550,1990}){
            server.waitFor(s->fail!=null || !running || elapsed>=sample,LIMIT+200);
            if(fail!=null || !running)break;
            String label=server.computeOnServer(s->{
                Trial lead=null;
                for(var t:round)if(!t.done && t.began>=0 && (lead==null ||
                    t.foe.getHealth()/t.out.max<lead.foe.getHealth()/lead.out.max))lead=t;
                if(lead==null)return "";
                var mid=lead.foe.position().lerp(lead.player.position(),.5).add(0,1.08,0);
                var line=lead.foe.position().subtract(lead.player.position()).multiply(1,0,1);
                Vec3 side=line.horizontalDistance()>.1?new Vec3(line.z,0,-line.x).normalize():new Vec3(1,0,0);
                var view=mid.add(side.scale(5.47)).add(0,.12,0);
                var aim=mid.subtract(view.add(0,eye.getEyeHeight(),0));
                eye.teleportTo(level,view.x,view.y,view.z,Set.of(),(float)toDegrees(atan2(-aim.x,aim.z)),
                    (float)-toDegrees(atan2(aim.y,aim.horizontalDistance())),false);
                return lead.out.school;
            });
            if(!label.isEmpty()){
                client.waitTicks(5);
                client.takeScreenshot(TestScreenshotOptions.of("endurance_"+(++picture)+"_"+label).disableCounterPrefix());
            }
        }
        server.waitFor(s->fail!=null || !running,LIMIT+200);
        server.runOnServer(s->{
            if(fail!=null)throw new AssertionError("endurance "+first,fail);
            int blows=0;
            for(var trial:round){
                trial.close();
                blows+=trial.out.attacks.size();
            }
            check(blows>0,"no earned counter in eight matches");
        });
    }

    private boolean readLast;

    void run(ClientGameTestContext client,int first){
        run(client,first,false);
    }

    void run(ClientGameTestContext client,int first,boolean readLast){
        this.readLast=readLast;
        check(first==0 || first==8,"unsupported half");
        var options=client.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(30);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory true",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                server.runCommand(command);
            server.runOnServer(s->{
                eye=s.getPlayerList().getPlayers().getFirst();
                level=eye.level();
                base=new Vec3(eye.getBlockX()+.5,185,eye.getBlockZ()+.5);
                eye.setGameMode(GameType.SPECTATOR);
                var at=centre(first==0?2:6);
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
            for(int i=0;i<round.length;i++){
                int slot=i;
                server.runOnServer(s->build(slot));
            }
            world.getConnection().waitForChunksRender();
            watch(client,world,first);
        }finally{
            current=null;
            client.runOnClient(mc->{MastersNpcCaptureProbe.end();options.restore(mc);});
        }
    }
}
