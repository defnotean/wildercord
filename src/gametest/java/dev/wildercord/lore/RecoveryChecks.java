package dev.wildercord.lore;

import dev.wildercord.aura.world.MasterVictories;
import dev.wildercord.aura.world.MasterVictoryRules;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.trials.CoopTrialContent;
import dev.wildercord.trials.TrialTreasuryBlockEntity;
import dev.wildercord.wildlife.ShrineCatContent;
import dev.wildercord.wildlife.ShrineCatRules;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import static dev.wildercord.lore.Keepsake.*;

public final class RecoveryChecks {
    private RecoveryChecks(){}
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static boolean has(ServerPlayer p,Keepsake item){return item.earned(Postbag.record(p));}

    public static void field(ServerPlayer p){
        var level=p.level();
        p.teleportTo(level,.5,169,.5,Set.<Relative>of(),0,0,false);
        check(!Postbag.grant(p,KEY),"spectator gained credit");
        p.setGameMode(GameType.SURVIVAL);
        check(Postbag.record(p)==0,"new traveller");
        check(!Postbag.carry(p,-1) && !Postbag.carry(p,800),"invalid selection");
        var stolen=Postbag.icon(STONE);
        p.setItemSlot(EquipmentSlot.MAINHAND,stolen);
        check(Postbag.CASE.use(level,p,InteractionHand.MAIN_HAND)==InteractionResult.FAIL
            && !p.hasEffect(MobEffects.ABSORPTION),"traded ability");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        for(var item:Keepsake.values()){
            if(item.slot<24){
                check(BuiltInRegistries.ENTITY_TYPE.containsKey(dev.wildercord.Wildercord.id(item.source)),
                    "unknown source "+item);
            }
        }
        for(boolean inactive:new boolean[]{true,false}){
            var bear=MonsterContent.TIMBERMAUL_BEAR.create(level,EntitySpawnReason.COMMAND);
            bear.snapTo(.5,169,5.5);
            bear.setNoAi(inactive);
            level.addFreshEntity(bear);
            bear.setHealth(1);
            bear.hurtServer(level,level.damageSources().playerAttack(p),500);
            check(!bear.isAlive() && has(p,PAW)!=inactive,"field credit "+inactive+" "+bear.getHealth());
            bear.discard();
        }
        check(p.getInventory().countItem(Postbag.CASE)==1 && Postbag.held(Postbag.find(p))==PAW,"first gift");
        check(!Postbag.grant(p,PAW),"repeat");
        var bear=MonsterContent.TIMBERMAUL_BEAR.create(level,EntitySpawnReason.COMMAND);
        bear.snapTo(.5,169,5.5);
        level.addFreshEntity(bear);
        bear.hurtServer(level,level.damageSources().playerAttack(p),20);
        check(bear.isAlive(),"survived");
        Postbag.write(p,0);
        bear.hurtServer(level,level.damageSources().generic(),5000);
        check(has(p,PAW),"contributor lost credit to terrain");
        bear.discard();
        System.out.println("POST first clear, credit, duplicate, spectators, traded ability");
    }

    public static void records(ServerPlayer p){
        var level=p.level();
        p.setAttached(MasterVictories.RECORD,new MasterVictoryRules.Progress(65535));
        for(String fact:List.of("last_crossing","glass_cartographer","hollow_bell","kiln_widow"))
            LoreJournal.record(p,"learned:"+fact,false);
        for(int k=0;k<22;k++)Postbag.restore(p);
        check(found(Postbag.record(p))==21,"old save "+Long.toHexString(Postbag.record(p)));
        check(p.getInventory().countItem(Postbag.CASE)==1,"legacy case spam");
        for(var v:ShrineCatRules.Variant.values()){
            var cat=ShrineCatContent.SHRINE_CAT.create(level,EntitySpawnReason.COMMAND);
            cat.snapTo(.5,169,4.5);
            cat.configureGuardian(v,cat.blockPosition(),cat.blockPosition());
            level.addFreshEntity(cat);
            cat.hurtServer(level,level.damageSources().playerAttack(p),cat.getMaxHealth());
            check(cat.isAlive() && has(p,at(23+v.sanctuaryFloor)),"yield "+v);
            cat.discard();
        }
        var bin=p.blockPosition().east(2);
        level.setBlock(bin,CoopTrialContent.TRIAL_TREASURY.defaultBlockState(),3);
        var chest=(TrialTreasuryBlockEntity)level.getBlockEntity(bin);
        String[] trials={"crucible","eclipse","leyline"};
        for(int i=0;i<3;i++){
            var earned=at(18+i);
            chest.unlockFor(List.of(),null,trials[i],false);
            chest.claim(p);
            check(!has(p,earned),"ineligible looter");
            chest.unlockFor(List.of(p.getUUID()),null,trials[i],false);
            chest.claim(p);
            int count=p.getInventory().countItem(Items.DIAMOND);
            chest.claim(p);
            check(has(p,earned) && p.getInventory().countItem(Items.DIAMOND)==count,"claim "+trials[i]);
        }
        level.setBlock(bin,Blocks.AIR.defaultBlockState(),3);
        check(found(Postbag.record(p))==28,"cases "+Long.toHexString(Postbag.record(p)));
        p.getInventory().clearContent();
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Postbag.CASE));
        check(!Postbag.carry(p,LANTERN.slot),"locked");
        System.out.println("POST recovered twenty, four peaceful yields, three treasuries, replacement");
    }

    public static void powers(ServerPlayer p){
        var level=p.level();
        p.teleportTo(level,.5,169,.5,Set.<Relative>of(),0,0,false);
        var zombie=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
        zombie.setNoAi(true);
        zombie.snapTo(.5,169,4.5);
        level.addFreshEntity(zombie);
        var barrier=p.blockPosition().south(2);
        for(int i=0;i<3;i++)level.setBlock(barrier.above(i),Blocks.STONE.defaultBlockState(),3);
        float health=zombie.getHealth();
        check(!KeepsakePowers.release(p,THUNDER) && health==zombie.getHealth(),"through wall");
        for(int i=0;i<3;i++)level.setBlock(barrier.above(i),Blocks.AIR.defaultBlockState(),3);
        check(KeepsakePowers.release(p,THUNDER) && zombie.getHealth()<health,"missed lightning");
        zombie.discard();
        var axe=new ItemStack(Items.IRON_AXE);
        axe.setDamageValue(53);
        p.getInventory().add(axe);
        check(KeepsakePowers.release(p,IRON),"repair");
        check(p.getInventory().getNonEquipmentItems().stream().anyMatch(s->s.is(Items.IRON_AXE)
            && s.getDamageValue()==29),"damage");
        p.getFoodData().setFoodLevel(8);
        check(KeepsakePowers.release(p,MITT) && p.getFoodData().getFoodLevel()==14,"hunger");
        check(KeepsakePowers.release(p,BELLOWS) && p.hasEffect(MobEffects.FIRE_RESISTANCE),"party caster");
        check(!KeepsakePowers.release(p,MILEPOST),"lost road");
        p.removeAllEffects();
        System.out.println("POST obstruction, damage, mending, meal, self support");
    }

    public static void invoke(ServerPlayer p){
        check(Postbag.held(p.getMainHandItem())==STONE,"equipped");
        check(Postbag.CASE.use(p.level(),p,InteractionHand.MAIN_HAND)==InteractionResult.SUCCESS,"invoke");
        long time=p.getAttachedOrElse(Postbag.READY,0L);
        check(p.hasEffect(MobEffects.RESISTANCE) && time-p.level().getGameTime()==STONE.ticks(Postbag.record(p)),"duration");
        check(Postbag.CASE.use(p.level(),p,InteractionHand.MAIN_HAND)==InteractionResult.FAIL,"repeat");
    }

    public static void reload(ServerPlayer p){
        check(Postbag.held(p.getMainHandItem())==STONE,"item model after load");
        check(p.getAttachedOrElse(Postbag.READY,0L)>p.level().getGameTime(),"cooldown after load");
        p.setItemSlot(EquipmentSlot.MAINHAND,Postbag.icon(TIDE));
        check(Postbag.CASE.use(p.level(),p,InteractionHand.MAIN_HAND)==InteractionResult.FAIL,"second bag");
        check(KeepsakePowers.release(p,MILEPOST) && p.hasEffect(MobEffects.SPEED),"direction after reload");
    }
}
