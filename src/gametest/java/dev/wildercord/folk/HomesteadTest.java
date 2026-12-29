package dev.wildercord.folk;

import com.mojang.authlib.GameProfile;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;
import static dev.wildercord.folk.LifeHistory.Event.*;

public final class HomesteadTest extends BuildingGallery {
    private UUID field,keeper,mount,shade,steed;
    private int curiosity;
    private static final class Former extends FakePlayer {
        Former(ServerLevel l){super(l,new GameProfile(new UUID(195953,677635),"FirstKeeper"));}
    }
    private <T extends Mob> T create(EntityType<T> type,int x){
        T m=type.create(level,EntitySpawnReason.NATURAL);
        check(m!=null,"missing "+type);
        m.snapTo(x+.5,169,.5,0,0);
        m.setOnGround(true);
        return m;
    }
    private String encoded(Mob m){
        var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        m.saveWithoutId(out);
        return out.buildResult().toString();
    }
    private void idle(Mob cow){
        check(!cow.isPersistenceRequired(),"wild animal was claimed");
        var day=Everyday.begin(cow);
        check(!Everyday.hasHome(cow) && day.equals(Everyday.begin(cow)),"idle check was recorded");
        check(Life.history(cow).equals(LifeHistory.EMPTY),"invented memory");
        check(Life.trait(cow,Temperament.Trait.CURIOSITY)==curiosity,"wild personality changed");
        String nbt=encoded(cow);
        check(!nbt.contains("wildercord:familiar_ground") && !nbt.contains("wildercord:life_history")
                && !nbt.contains("wildercord:considering_ground"),"idle data leaked into save");
    }
    private void adopt(ServerPlayer p){
        var first=new Former(level);
        var horse=create(EntityTypes.HORSE,3);
        horse.setNoAi(true);
        horse.setTamed(true);horse.setOwner(first);
        check(level.addFreshEntity(horse),"horse");
        mount=horse.getUUID();
        var home=Everyday.begin(horse);
        Everyday.keep(horse,home.homecoming(first.getUUID(),FamiliarGround.here(horse)));
        Life.remember(horse,first,TRIP,"shelter");
        check(Everyday.ground(horse).rides()==1,"first ride");
        horse.setOwner(p);
        var now=Everyday.begin(horse);
        check(now.keeper().equals(keeper) && now.rides()==0 && now.landing().isEmpty(),"inherited permission");
        check(!YardCompany.familiar(now.keeper(),now.rider(),first.getUUID()),"former keeper still in charge");
        check(Life.history(horse).last(first.getUUID(),TRIP)!=null,"forgot who rode");
        check(Life.history(horse).last(keeper,TRIP)==null,"rewarded stranger");
        horse.setTamed(false);
        check(Everyday.owner(horse).equals(LifeHistory.NONE),"untamed mount retained permission");
        horse.setTamed(true);
        horse.setOwner(p);
        Life.remember(p,horse,MET,"new_home");
    }
    private void ephemeral(Mob spirit){
        spirit.setAttached(WildercordAttachments.SPIRIT_UNTIL,level.getGameTime()+31);
        check(level.addFreshEntity(spirit),"temporary animal");
        check(spirit.getGoalSelector().getAvailableGoals().stream().noneMatch(g->g.getGoal() instanceof AnimalDay),
                "summon has permanent pet goal");
        Everyday.keep(spirit,Everyday.begin(spirit));
        var p=level.getServer().getPlayerList().getPlayer(keeper);
        check(Life.remember(spirit,p,SHARED,"just_here"),"temporary memory");
        check(!Life.remember(p,spirit,SHARED,"new_pet"),"permanent pet awarded");
        String nbt=encoded(spirit);
        check(!Everyday.hasHome(spirit) && !nbt.contains("wildercord:life_history") &&
                !nbt.contains("wildercord:brief_history"),"temporary memories in save");
    }
    private void split(ServerPlayer p){
        var slime=create(EntityTypes.SLIME,-6);
        check(level.addFreshEntity(slime),"slime");
        Life.remember(slime,p,FRIGHT,"rain");
        var params=new ConversionParams(ConversionType.SPLIT_ON_DEATH,false,false,null);
        var part=slime.convertTo(EntityTypes.SLIME,params,m->{});
        check(part!=null && !Life.identity(part).equals(Life.identity(slime)),"shared identity after split");
        check(Life.history(part).equals(LifeHistory.EMPTY),"shared old fear after split");
        check(Life.history(slime).last(keeper,FRIGHT)!=null,"parent forgot");
        part.discard();slime.discard();
    }
    @Override protected void record(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            keeper=p.getUUID();
            for(int x=-9;x<=9;x++)for(int z=-4;z<=4;z++)
                level.setBlock(new BlockPos(x,168,z),Blocks.OAK_PLANKS.defaultBlockState(),2);
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(level,.5,169,3.5,Set.of(),180,0,false);
            var cow=create(EntityTypes.COW,-3);
            field=cow.getUUID();
            // Freeze decisions after the first real evaluation, so a
            // successful visit cannot mask an accidental idle write.
            cow.setNoAi(true);
            check(level.addFreshEntity(cow),"cow");
            curiosity=Life.trait(cow,Temperament.Trait.CURIOSITY);
            idle(cow);adopt(p);split(p);
            var wolf=create(EntityTypes.WOLF,1);
            wolf.setTame(true,false);wolf.setOwner(p);shade=wolf.getUUID();
            ephemeral(wolf);
            var horse=create(EntityTypes.SKELETON_HORSE,6);
            horse.setTamed(true);horse.setOwner(p);steed=horse.getUUID();
            ephemeral(horse);
        });
        world.getServer().waitFor(s->s.overworld().getEntity(shade)==null && s.overworld().getEntity(steed)==null,125);
        server(()->{
            var players=level.getServer().getPlayerList();
            var prior=players.getPlayer(keeper);
            prior.kill(level);
            prior.connection.handleClientCommand(new ServerboundClientCommandPacket(
                    ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
            var current=players.getPlayer(keeper);
            check(current!=null && current!=prior && current.isAlive(),"respawn");
            check(Life.history(current).last(mount,MET)!=null,"forgot adoption on death");
            current.setGameMode(GameType.CREATIVE);
            current.teleportTo(level,.5,169,3.5,Set.of(),180,0,false);
            System.out.println("HOMESTEAD expired wolf and steed, split journal independent, keeper survived death");
        });
        client.waitTicks(13);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var back=save.open()){
            var server=back.getServer();
            server.waitFor(s->s.overworld().getEntity(field)!=null && s.overworld().getEntity(mount)!=null,450);
            server.runOnServer(s->{
                level=s.overworld();
                idle((Mob)level.getEntity(field));
                check(level.getEntity(shade)==null && level.getEntity(steed)==null,"summon returned");
                var horse=(Mob)level.getEntity(mount);
                check(Everyday.ground(horse).keeper().equals(keeper),"lost keeper");
                check(Life.history(horse).last(new Former(level).getUUID(),TRIP)!=null,"lost former friend");
                check(Life.history(s.getPlayerList().getPlayer(keeper)).last(mount,MET)!=null,"player forgot");
                System.out.println("HOMESTEAD reloaded idle cow without entries, horse kept history and changed keeper");
            });
        }
    }
}
