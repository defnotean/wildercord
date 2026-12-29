package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.monster.Tempering;
import dev.wildercord.monster.TemperingRules;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Local Form challenger, one simulated Sovereign visitor. Nothing changes
 * the master's attributes or the server's roster outside normal admission.
 * Resolve each case before the first strike, while health is still full. */
public final class MasterBellsTest implements FabricClientGameTest {
    private enum Visit { ALONE, WATCH, LATE, LEAVE, DIE, WITHDRAW }
    private ServerPlayer local;
    private ServerLevel level;
    private Vec3 at;
    private Guest visitor;
    private SwordMaster master;

    private static void need(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}

    private static final class Guest extends FakePlayer {
        Guest(ServerLevel world,Visit test){
            super(world,new GameProfile(new UUID(23811742L,536991L+test.ordinal()),"Bell"+test));
        }
        @Override public void tick(){doTick();}
        // Fabric's default fake player refuses even generic kill damage.
        @Override public boolean isInvulnerableTo(ServerLevel level,DamageSource source){return false;}

        SwordMaster sourceMaster;
        ServerPlayer neighbour;
        DamageSource cut;
        int armour,protection;

        void equip(ServerLevel level){
            var enchant=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
            for(var slot:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET)){
                var plate=new ItemStack(switch(slot){
                    case HEAD->Items.NETHERITE_HELMET;
                    case CHEST->Items.NETHERITE_CHESTPLATE;
                    case LEGS->Items.NETHERITE_LEGGINGS;
                    case FEET->Items.NETHERITE_BOOTS;
                    default->throw new AssertionError();
                });
                plate.enchant(enchant,4);
                setItemSlot(slot,plate);
            }
        }

        // One controlled projection through the same wrappers as a live cut.
        // Record the inputs to each operation separately from final HP loss.
        void testDefence(SwordMaster master,ServerPlayer other){
            need(getArmorValue()==20 && isAlive(),"test armour did not settle");
            sourceMaster=master;
            neighbour=other;
            float before=getHealth(),loss=master.projected(this,8);
            sourceMaster=null;
            need(isAlive() && loss>0 && before>getHealth(),"controlled wound "+loss);
            need(armour==1 && protection==1 && cut!=null,"defence counts "+armour+" "+protection);
            need(!MasterHitReceipt.pierces(this,cut) && BossDamage.pierce(this,cut,10,0)==4F,"lingering claim");
        }

        private void checkPass(DamageSource source,String pass,float raw,float vanilla,float paid){
            if(cut==null)cut=source;
            need(cut==source && MasterHitReceipt.pierces(this,source),"missing exact cut "+pass);
            // Same owner and same victim, but a different source. Then
            // same source, other player. Only the general boss floor applies.
            var other=damageSources().mobAttack(sourceMaster);
            need(BossDamage.pierce(this,other,10,0)==4F && BossDamage.pierce(neighbour,source,10,0)==4F,
                "nested source inherited a cut");
            float single=MastersRules.pierced(raw,vanilla);
            float twice=single+(raw-single)*(float)BossDamageRules.PIERCE;
            System.out.println("MASTER_PLATE "+pass+" raw="+raw+" vanilla="+vanilla+
                " single="+single+" stacked="+twice+" actual="+paid);
            need(raw>vanilla && Math.abs(single-paid)<.0001 && Math.abs(twice-paid)>.01,
                "incorrect penetration "+pass+" "+paid);
        }

        @Override protected float getDamageAfterArmorAbsorb(DamageSource source,float raw){
            float paid=super.getDamageAfterArmorAbsorb(source,raw);
            if(sourceMaster!=null && source.getEntity()==sourceMaster){
                armour++;
                float plain=CombatRules.getDamageAfterAbsorb(this,raw,source,getArmorValue(),
                    (float)getAttributeValue(Attributes.ARMOR_TOUGHNESS));
                checkPass(source,"armour",raw,plain,paid);
            }
            return paid;
        }

        @Override protected float getDamageAfterMagicAbsorb(DamageSource source,float raw){
            float paid=super.getDamageAfterMagicAbsorb(source,raw);
            if(sourceMaster!=null && source.getEntity()==sourceMaster){
                protection++;
                float points=EnchantmentHelper.getDamageProtection(level(),this,source);
                need(points==16,"Protection IV "+points);
                checkPass(source,"protection",raw,CombatRules.getDamageAfterMagicAbsorb(raw,points),paid);
            }
            return paid;
        }
    }

    private static void stage(ServerPlayer player,int stage){
        player.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",stage,AuraRules.threshold(stage),100,0));
    }

    private void arrive(Visit test){
        visitor=new Guest(level,test);
        visitor.setGameMode(GameType.SURVIVAL);
        stage(visitor,AuraRules.SOVEREIGN);
        if(test==Visit.LEAVE)visitor.equip(level);
        visitor.snapTo(at.x+1.9,at.y,at.z+2.1,135,0);
        local.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(visitor)));
        level.addNewPlayer(visitor);
    }

    private void begin(Visit test){
        local.teleportTo(level,at.x,at.y,at.z+4,Set.of(),180,7,false);
        if(test==Visit.WATCH)arrive(test);
        master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        need(master!=null,"master creation");
        master.setDiscipline(MastersRules.EMBER);
        master.snapTo(at.x,at.y,at.z,0,0);
        need(level.addFreshEntity(master),"master spawn");
        need(!master.entityTags().contains(Tempering.TAG) && master.getMaxHealth()==MastersRules.HEALTH,
            "spawn counted an onlooker before admission "+test+" "+master.getMaxHealth());
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        if(test==Visit.DIE || test==Visit.LEAVE || test==Visit.WITHDRAW){
            arrive(test);
            need(SwordMaster.join(visitor)==1,"partner could not opt in "+test);
            if(test==Visit.WITHDRAW)visitor.discard();
        }
        need(SwordMaster.ready(local)==1,"bell "+test);
    }

    private void measure(Visit test,boolean after){
        boolean pair=test==Visit.LEAVE || test==Visit.DIE;
        int threat=TemperingRules.threat(0,pair?AuraRules.SOVEREIGN:AuraRules.FORM);
        int party=pair?2:1;
        var present=pair && !after ? Set.of(local.getUUID(),visitor.getUUID()) : Set.of(local.getUUID());
        double expected=MastersRules.health(party)*TemperingRules.health(threat);
        double base=master.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
        need(master.started() && master.challengers().equals(present) && master.challengerCount()==party,
            "changed roster "+test+" "+after+" "+master.challengers());
        need(master.entityTags().contains(Tempering.TAG) && Tempering.threat(master)==threat,
            "wrong threat "+test+" "+Tempering.threat(master));
        need(Math.abs(base-MastersRules.health(party))<.01 && Math.abs(master.getMaxHealth()-expected)<.01 &&
            master.getHealth()==master.getMaxHealth(),"health "+test+" "+base+" "+master.getMaxHealth()+" expected "+expected);
        float blow=Tempering.onPlayer(master.damageSources().mobAttack(master),20);
        need(Math.abs(blow-20*TemperingRules.damage(threat))<.001,"damage moved "+test+" "+blow);
        System.out.println("BELLS "+test+" after="+after+" present="+present.size()+" locked="+master.challengerCount()
            +" threat="+Tempering.threat(master)+" base="+base+" max="+master.getMaxHealth()+" scaled20="+blow);
    }

    private void perform(ClientGameTestContext client,TestSingleplayerContext world,Visit test){
        var server=world.getServer();
        try{
            server.runOnServer(s->begin(test));
            server.waitFor(s->master.started() && (test!=Visit.LEAVE || visitor.getArmorValue()==20),12);
            server.runOnServer(s->{
                measure(test,false);
                if(test==Visit.LATE){
                    arrive(test);
                    need(SwordMaster.join(visitor)==0 && !master.canHarmParticipant(visitor),"late admission");
                }
                if(test==Visit.WATCH)need(!master.canHarmParticipant(visitor),"bystander exposed");
                if(test==Visit.LEAVE){
                    visitor.testDefence(master,local);
                    visitor.discard();
                }
                if(test==Visit.DIE){
                    visitor.kill(level);
                    need(!visitor.isAlive() && visitor.getHealth()<=0,"death did not occur "+visitor.getHealth());
                }
            });
            client.waitTicks(4);
            server.runOnServer(s->measure(test,true));
            if(test==Visit.WATCH || test==Visit.LEAVE)
                client.takeScreenshot(TestScreenshotOptions.of(test==Visit.WATCH?"bell_observer":"bell_departure").disableCounterPrefix());
        }finally{
            server.runOnServer(s->{
                if(master!=null)master.discard();
                if(visitor!=null){
                    if(!visitor.isRemoved())visitor.discard();
                    local.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(visitor.getUUID())));
                }
                master=null;visitor=null;
            });
            client.waitTicks(3);
        }
    }

    @Override public void runTest(ClientGameTestContext client){
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(30);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory true",
                "gamerule advance_time false","time set 3000","weather clear"))server.runCommand(command);
            server.runOnServer(s->{
                local=s.getPlayerList().getPlayers().getFirst();
                level=local.level();
                local.setGameMode(GameType.SURVIVAL);
                stage(local,AuraRules.FORM);
                at=new Vec3(local.getBlockX()+.5,185,local.getBlockZ()+.5);
                var origin=BlockPos.containing(at);
                for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++)
                    level.setBlock(origin.offset(x,-1,z),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),2);
                local.teleportTo(level,at.x,at.y,at.z+4,Set.of(),180,7,false);
            });
            world.getConnection().waitForChunksRender();
            for(var test:Visit.values())perform(client,world,test);
        }
    }
}
