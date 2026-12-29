package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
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

/** One real Survival observer in the master's room, one admitted simulated
 * fighter. The fighter lands one charged axe blow in the first recovery.
 * Compare continued pressure with the same room divided by solid cover. */
public final class MasterBreathTest implements FabricClientGameTest {
    private static volatile MasterBreathTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var test=active;
            if(test==null || test.level.getServer()!=server || test.round==null || test.failure!=null)return;
            try{test.round.sample();}
            catch(RuntimeException|AssertionError failure){test.failure=failure;}
        });
    }

    private static void require(boolean pass,String message){if(!pass)throw new AssertionError(message);}
    private static final class Guest extends FakePlayer {
        Guest(ServerLevel level,int test){
            super(level,new GameProfile(new UUID(4158924L,5596171L+test),"Breath"+test));
        }
        @Override public void tick(){doTick();}
        @Override public boolean isInvulnerableTo(ServerLevel level,DamageSource source){return false;}
    }

    private ServerLevel level;
    private ServerPlayer observer;
    private Vec3 at;
    private Round round;
    private volatile Throwable failure;

    private void partition(boolean closed){
        var stone=closed?Blocks.POLISHED_DEEPSLATE:Blocks.AIR;
        var o=BlockPos.containing(at);
        for(int x=-3;x<=3;x++)for(int y=0;y<5;y++)
            level.setBlock(o.offset(x,y,1),stone.defaultBlockState(),3);
    }

    private final class Round {
        final boolean divide;
        final Guest pupil;
        SwordMaster host;
        long wounded=-1;
        float start,hp;
        int first=-1,last,pressure,sight,witness;

        Round(boolean divide){
            this.divide=divide;
            partition(false);
            observer.teleportTo(level,at.x+2.32,at.y,at.z-.72,Set.of(),73,11,false);
            pupil=new Guest(level,divide?1:0);
            pupil.setGameMode(GameType.SURVIVAL);
            pupil.getAttribute(Attributes.MAX_HEALTH).setBaseValue(512);
            pupil.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            pupil.setHealth(512);
            pupil.snapTo(at.x,at.y,at.z+2.61,180,0);
            pupil.setYHeadRot(180);pupil.setYBodyRot(180);
            pupil.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_AXE));
            observer.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(pupil)));
            level.addNewPlayer(pupil);
        }

        void summon(){
            host=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            require(host!=null,"master creation");
            host.setUUID(new UUID(1373951L,62850L+(divide?1:0)));
            host.getRandom().setSeed(172618L);
            host.setDiscipline(MastersRules.EMBER);
            host.snapTo(at.x,at.y,at.z,0,0);
            require(level.addFreshEntity(host),"summon");
            host.mobInteract(pupil,InteractionHand.MAIN_HAND);
            host.mobInteract(pupil,InteractionHand.MAIN_HAND);
            require(SwordMaster.ready(pupil)==1,"ready");
            host.setTarget(pupil);
        }

        void wound(){
            require(pupil.getAttackStrengthScale(.5F)>.99 && pupil.distanceToSqr(host)<8.7 &&
                pupil.hasLineOfSight(host),"axe not ready");
            require(host.canHarmParticipant(pupil) && !host.canHarmParticipant(observer),"outsider admitted");
            float before=host.getHealth();
            pupil.attack(host);
            dev.wildercord.compat.McEntities.swing(pupil,InteractionHand.MAIN_HAND,true);
            start=hp=host.getHealth();
            require(start<before,"initial blow missed");
            wounded=level.getGameTime();
            if(divide)partition(true);
            System.out.println("BREATH cut wall="+divide+" tick="+wounded+" before="+before+" after="+start);
        }

        void sample(){
            if(wounded<0 || last>=78)return;
            int age=(int)(level.getGameTime()-wounded);
            if(age<=last)return;
            require(age==last+1,"missing server tick "+last+" to "+age);
            last=age;
            require(pupil.isAlive() && host.isAlive() && host.canHarmParticipant(pupil),"lost the pupil");
            if(host.hasLineOfSight(observer) && host.distanceToSqr(observer)<4.9*4.9)witness++;
            if(host.hasLineOfSight(pupil)){
                sight++;
                if(host.distanceToSqr(pupil)<=4.9*4.9 && Math.abs(pupil.getY()-host.getY())<=1.8)pressure++;
            }
            float next=host.getHealth();
            require(next>=hp,"unexpected second wound");
            if(next>hp && first<0){
                first=age;
                float step=host.getMaxHealth()*.015F/20;
                require(Math.abs(next-hp-step)<.002,"wrong recovery amount "+hp+" to "+next);
            }
            hp=next;
        }

        void check(){
            System.out.println("BREATH result wall="+divide+" observed="+last+" close="+pressure+" sight="+sight+
                " outsider="+witness+" start="+start+" end="+hp+" first="+first+" guest="+pupil.getHealth());
            require(last==78 && witness>=55,"insufficient observer exposure "+witness);
            if(divide){
                require(sight==0 && first>=60 && first<=61 && hp>start,"bad reset "+first+" "+hp+" sight="+sight);
            }else{
                require(pressure>=55 && host.trialNotes(pupil).beats()>0,"no active exchange "+pressure);
                require(first<0 && hp==start,"pressure erased a wound at "+first);
            }
        }

        void close(){
            if(host!=null)host.discard();
            pupil.discard();
            observer.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(pupil.getUUID())));
        }
    }

    private void watch(ClientGameTestContext client,TestSingleplayerContext world,boolean divide){
        var server=world.getServer();
        try{
            server.runOnServer(s->round=new Round(divide));
            client.waitTicks(26);
            server.runOnServer(s->round.summon());
            server.waitFor(s->round.host.started(),14);
            server.runOnServer(s->round.wound());
            server.waitFor(s->failure!=null || round.last>=78,112);
            if(failure!=null)throw new AssertionError("breathing interval",failure);
            server.runOnServer(s->round.check());
            client.takeScreenshot(TestScreenshotOptions.of(divide?"breath_cover":"breath_pressure").disableCounterPrefix());
        }finally{
            server.runOnServer(s->{if(round!=null)round.close();round=null;});
            client.waitTicks(6);
        }
    }

    @Override public void runTest(ClientGameTestContext client){
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(30);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory true",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000","weather clear"))
                server.runCommand(command);
            server.runOnServer(s->{
                observer=s.getPlayerList().getPlayers().getFirst();
                level=observer.level();
                observer.setGameMode(GameType.SURVIVAL);
                at=new Vec3(observer.getBlockX()+.5,183,observer.getBlockZ()+.5);
                var o=BlockPos.containing(at);
                for(int x=-4;x<=4;x++)for(int z=-3;z<=5;z++){
                    level.setBlock(o.offset(x,-1,z),Blocks.DEEPSLATE_TILES.defaultBlockState(),2);
                    if(Math.abs(x)==4 || z==-3 || z==5)for(int y=0;y<5;y++)
                        level.setBlock(o.offset(x,y,z),Blocks.DEEPSLATE_BRICKS.defaultBlockState(),2);
                }
                observer.teleportTo(level,at.x+2.32,at.y,at.z-.72,Set.of(),73,11,false);
                active=this;
            });
            world.getConnection().waitForChunksRender();
            watch(client,world,false);
            watch(client,world,true);
        }finally{active=null;}
    }
}
