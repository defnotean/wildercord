package dev.wildercord.world.sites;

import dev.wildercord.duel.Duels;
import dev.wildercord.duel.DuelRules;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;

/** Raise a cutting in each garden. Earn the corresponding keepsakes
 * through the satchel's grant route. Real boss fights are tested separately.
 * Test the shape of a travelling shade on both sides of its reach. */
public final class TravellingShadeTest extends ReturningGardensTest {
    @Override protected int distance(){return 9;}
    private void collect(GardenStreet a){
        var g=a.road.tokens.getLast();
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        check(Postbag.grant(p,g),"gift "+g.id);
        p.getInventory().setSelectedSlot(8);
        check(p.getMainHandItem().isEmpty(),"empty hand");
        p.setGameMode(GameType.SPECTATOR);
    }

    private void flower(GardenStreet a,int step){
        bed(a,false);
        var f=a.bed(0);
        var who=keeper(f).other();
        boolean early=(step&1)==0;
        if(early)server(()->collect(a));
        meet(who.name(),"carrier"+step,c->c.gardener()==who);
        pick(1);
        picture("story"+step);
        pick(0);
        pick(0);
        pick(step%2);
        leave();
        server(()->{
            check(state(page(user()),a)==step%2+1,"choice "+step);
            int x=f.x(9,4),z=f.z(9,4);
            var dir=f.outward();
            touch(x,1,z,dir.getOpposite());
            check(!roots(state(page(user()),a)),"needs water");
            touch(f.x(-9,-4),1,f.z(-9,-4),dir);
            check(water(page(user()),a),"cup");
            if(!early){
                touch(x,1,z,dir.getOpposite());
                check(roots(state(page(user()),a)) && !bloom(state(page(user()),a)),"early bloom");
                collect(a);
            }
            int xp=user().totalExperience;
            long record=Postbag.record(user());
            touch(x,1,z,dir.getOpposite());
            check(count(page(user()))==step+1,"flower "+a.name);
            check(user().totalExperience==xp+70,"earned "+(user().totalExperience-xp));
            touch(x,1,z,dir.getOpposite());
            check(user().totalExperience==xp+70,"repeated");
            check(record==Postbag.record(user()) && Keepsake.found(record)==step+1,"lost keepsake");
        });
        client.waitFor(mc->count(page(mc.player))==step+1 &&
            GardenShade.street(GardenShade.stem(mc.player))==a,112);
        client.waitTicks(41);
        int u=a.middle(0);
        eye("main",u+10.083,3.684,584.143,u+9,3.363,588.1);
        eye("street",u-14.846,2.969,583.712,u+9,5.1,586.76);
        meet(who.name(),"returned"+step,c->c.gardener()==who);
        pick(1);
        picture("change"+step);
        pick(0);pick(0);pick(1-step%2);
        leave();
        client.waitFor(mc->GardenShade.rain(GardenShade.stem(mc.player))==early,93);
        eye("cross",u+7.779,3.815,584.491,u+9,3.412,588.15);
        System.out.println("SHADE "+a.name+" both cuttings, 70 XP, kept "+a.road.title);
    }

    private FakePlayer partner;
    private Wolf inReach,outside;
    private void command(String action){
        var p=user();
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer garden "+action);
    }
    private Wolf wolf(double distance){
        Wolf a=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        a.tame(user());
        a.setNoAi(true);
        a.snapTo(584.5,170,-311.5-distance,0,0);
        a.setHealth(5);
        level.addFreshEntity(a);
        return a;
    }
    private void group(){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,584.5,170,-311.5,Set.of(),0,0,false);
        p.setDeltaMovement(0,0,0);
        p.resetFallDistance();
        p.getFoodData().setFoodLevel(13);
        p.setHealth(8);
        partner=new FakePlayer(level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"Starwell")){
            @Override public net.minecraft.world.scores.PlayerTeam getTeam(){
                return level().getScoreboard().getPlayersTeam(getScoreboardName());
            }
            @Override public boolean isInvulnerableTo(ServerLevel l,net.minecraft.world.damagesource.DamageSource src){
                return false;
            }
        };
        partner.snapTo(585.83,170,-308.5,169,0);
        p.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(partner)));
        level.addNewPlayer(partner);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("gardeners");
        team.setAllowFriendlyFire(false);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        board.addPlayerToTeam(partner.getScoreboardName(),team);
        partner.getFoodData().setFoodLevel(12);
        partner.setHealth(8);
        check(dev.wildercord.aura.WayBanner.ally(p,partner),"teammate");
        check(page(partner)==0 && GardenShade.stem(partner)==0,"separate plants");
        command("hide");
        check(GardenShade.stem(p)==0,"hidden");
        command("wear mint");
        check(GardenShade.street(GardenShade.stem(p))==GardenStreet.MINT && !GardenShade.rain(GardenShade.stem(p)),"mint sprig");
        Duels.startBout(p,partner,new DuelRules.Terms(18,52,1200,0,1,false),p.position(),null);
        try{
            check(Duels.inDuel(p),"duel fixture");
            command("shade");
            check(GardenShade.active(p)==0,"no outside aid in duel");
        }finally{
            Duels.callOff(p);
        }
        check(!Duels.inDuel(p),"duel over");
        inReach=wolf(6.6);
        outside=wolf(7.53);
        command("shade");
        check(GardenShade.beats(GardenShade.active(p))==13,"eight gardens");
    }
    private void testShade(){
        server(this::group);
        client.waitFor(mc->GardenShade.active(mc.player)>0,160);
        client.waitTicks(43);
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.RESISTANCE) && p.getHealth()>8,"healing owner");
            check(partner.hasEffect(MobEffects.RESISTANCE) && partner.getHealth()>8,"companion "+partner.getHealth());
            check(inReach.hasEffect(MobEffects.RESISTANCE) && inReach.getHealth()>5,"wolf near "+inReach.getHealth());
            check(!outside.hasEffect(MobEffects.RESISTANCE) && outside.getHealth()==5,"wolf outside");
        });
        client.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        client.waitTicks(7);
        picture("garden_party");
        client.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        client.waitFor(mc->GardenShade.active(mc.player)==0,300);
        server(()->{
            command("wear aster");
            command("shade");
            var p=user();
            check(GardenShade.active(p)==0 && GardenShade.rain(GardenShade.stem(p)),"one shared dawn");
            inReach.discard();
            outside.discard();
            inReach=wolf(3.781);
            outside=wolf(4.321);
        });
        world.getServer().runCommand("time add 24000");
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer garden shade"));
        client.waitFor(mc->GardenShade.active(mc.player)>0,120);
        client.waitTicks(36);
        server(()->{
            check(inReach.hasEffect(MobEffects.NIGHT_VISION) && inReach.getHealth()>5,"short radius");
            check(!outside.hasEffect(MobEffects.NIGHT_VISION) && outside.getHealth()==5,"outside short radius");
            check(user().getEffect(MobEffects.NIGHT_VISION).getDuration()>760,"longer blessing");
            check(page(partner)==0,"teammate did not inherit progress");
            partner.discard();
            inReach.discard();
            outside.discard();
        });
        System.out.println("SHADE walked 7 and 4 block edges with tamed wolves, friendly stand-in, duel and dawn");
    }
    @Override protected void record(){
        for(int i=0;i<GardenStreet.ALL.size();i++)flower(GardenStreet.ALL.get(i),i);
        testShade();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && count(page(mc.player))==8,286);
            client.waitTicks(33);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(GardenShade.street(GardenShade.stem(user()))==GardenStreet.ASTER,"lost cutting");
                check(count(page(user()))==8 && Keepsake.found(Postbag.record(user()))==8,"lost plants");
                check(GardenShade.active(user())==0,"carried effect");
                command("shade");
                check(GardenShade.active(user())==0,"second use after reload");
                System.out.println("SHADE eight gardens, eight gifts and dawn retained");
            });
        }
    }
}
