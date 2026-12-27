package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.SailBook.*;
import static java.lang.Math.*;

/** Move between flags by camera transfer. Stand on the actual path,
 * touch the actual lamp and follow the server's clock and menu. */
public class OneSailTest extends FourBellsTest {
    protected boolean crew(){return true;}
    private int xp;
    private BlockPos lamp(int m){return Towline.place(home,bend,m);}
    private void approach(int m){
        server(()->{
            var at=lamp(m);
            check(level.getBlockState(at).is(Blocks.SEA_LANTERN),"post "+m+" "+at+" "+level.getBlockState(at));
            var foot=at.offset(xOffset(m),170-at.getY(),zOffset(m));
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            float yaw=(float)toDegrees(atan2(foot.getX()-at.getX(),at.getZ()-foot.getZ()));
            p.teleportTo(level,foot.getX()+.5,foot.getY()+.01,foot.getZ()+.5,Set.of(),yaw,m==0?15:4,false);
        });
        client.waitTicks(11);
    }
    private int xOffset(int m){return RiverHand.x(bend,m==0?2:m>0?3:0,m==0?2:m<0?3:0);}
    private int zOffset(int m){return RiverHand.z(bend,m==0?2:m>0?3:0,m==0?2:m<0?3:0);}
    private InteractionResult strike(int m){
        var at=lamp(m);
        var front=Direction.getApproximateNearest(xOffset(m),0,zOffset(m));
        var hit=new BlockHitResult(Vec3.atCenterOf(at),front,at,false);
        var p=user();
        return UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
    }
    private void call(int m){
        var result=strike(m);
        check(result==InteractionResult.SUCCESS_SERVER,"call "+bend+" "+m+" "+result+" "+user().position()+
            " g "+user().onGround()+" f "+user().getAbilities().flying+" "+Playbill.watching(user()));
    }
    private void pass(){
        stand("tender",-9.422,2.724,40.157,-15,2.399,43.11);
        var who=RiverHand.get(bend*32+11);
        meet(who.name(),"guide"+bend,a->a.boatwatch()==who);
        pick(2);
        picture("directions"+bend);
        leave();
        approach(0);
        server(()->{
            check((flags(user())&(1<<bend))!=0,"invitation "+flags(user()));
            call(0);
            var r=cast(user());
            check(r!=null && r.bend()==bend && r.step()==0,"cast "+r);
            strike(3);
            check(cast(user()).equals(r),"remote");
        });
        client.waitFor(mc->cast(mc.player)!=null && cast(mc.player).bend()==bend,45);
        picture("pearl"+bend);
        int first=Towline.post(bend,0);
        approach(first);
        server(()->{
            var before=cast(user());
            check(level.getGameTime()-before.start()<ARRIVE,"early");
            call(first);
            check(cast(user()).equals(before),"too soon");
        });
        picture("pennant"+bend);
        approach(-first);
        server(()->{
            var before=cast(user());
            call(-first);
            check(cast(user()).equals(before),"wrong post");
        });
        for(int j=0;j<Towline.length(bend);j++){
            int m=Towline.post(bend,j),step=j;
            approach(m);
            world.getServer().waitFor(s->{
                var r=cast(user());
                return r!=null && level.getGameTime()>=r.start()+ARRIVE;
            },107);
            if(j==0 || j==Towline.length(bend)-1){
                int u=42-abs(m)*18;
                // Stand halfway between two lanterns then look along
                // the same embankment from one span away.
                int a=m>0?41:u+5,b=m>0?u+5:41;
                server(()->{
                    var p=user();
                    var at=here(a,1,b);
                    var look=here(m>0?31:u,2,m>0?u:31).subtract(at);
                    float yaw=(float)toDegrees(atan2(-look.getX(),look.getZ()));
                    p.teleportTo(level,at.getX()+.5,170,at.getZ()+.5,Set.of(),yaw,-2,false);
                });
                client.waitTicks(9);
                picture("profile"+bend+"_"+j);
                if(j==0){
                    server(()->{
                        var at=here(m>0?41:u+12,1,m>0?u+12:41);
                        var look=here(m>0?35:u,4,m>0?u:35).subtract(at);
                        float yaw=(float)toDegrees(atan2(-look.getX(),look.getZ()));
                        user().teleportTo(level,at.getX()+.5,170,at.getZ()+.5,Set.of(),yaw,-15,false);
                    });
                    client.waitTicks(9);
                    picture("flagship"+bend);
                }
                approach(m);
            }
            picture("flag"+bend+"_"+j);
            server(()->{
                var before=cast(user());
                check(before.mark()==m && !before.over() && before.next().equals(lamp(m)),"route "+before);
                call(m);
                var r=cast(user());
                check(r.step()==step+1,"advance "+r);
                call(m);
                check(cast(user()).equals(r),"replay");
            });
        }
        server(()->{
            check(cast(user()).over() && watched(flags(user()),bend),"finish "+bend);
            check(user().totalExperience==xp+50*raised(flags(user())),"payment");
            System.out.println("SAIL "+RiverHand.FISH[bend]+" flags "+flags(user())+" experience "+user().totalExperience);
            user().setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(16);
        int last=Towline.post(bend,Towline.length(bend)-1);
        double along=abs(last)==1?25.31:abs(last)==2?19.787:13.117;
        double reach=abs(last)==3?39:42.223;
        double target=abs(last)==3?10:along+.659;
        stand("pair",last>0?reach:along,3.673,last>0?along:reach,last>0?28:target,6.36,last>0?target:28);
    }
    private void ending(){
        stand("warehouse",-9.741,2.653,40.937,-15,2.116,43.17);
        var f=RiverHand.get(LOTA);
        meet(f.name(),"daughter",a->a.boatwatch()==f);
        pick(0);
        picture("ribbon");
        pick(crew()?1:0);
        picture("ending");
        leave();
        meet(f.name(),"daysLater",a->a.boatwatch()==f);
        pick(0);
        leave();
        server(()->{
            check((flags(user())&FINISH)==(crew()?LOOSE:HIGH),"ending "+flags(user()));
            check(user().totalExperience==xp+400,"once");
        });
    }
    private void sail(String arg){
        level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),"adventurer sail "+arg);
    }
    private Wolf pet;
    private void dive(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var at=here(4,-4,30);
            p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),90,0,false);
            pet=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
            pet.tame(p);
            pet.setNoAi(true);
            pet.snapTo(at.getX()-1.73,at.getY(),at.getZ()-1.63,0,0);
            level.addFreshEntity(pet);
            sail("rest");
            check((flags(p)&SLEEP)!=0,"rest");
            p.setAirSupply(36);
        });
        client.waitTicks(9);
        server(()->{
            var p=user();
            check(p.isUnderWater() && pet.isUnderWater(),"submerged "+p.position()+" "+pet.position());
            check(rescue(p)==0,"rested");
            sail("watch");
            check((flags(p)&SLEEP)==0,"watch");
        });
        client.waitFor(mc->rescue(mc.player)>mc.level.getGameTime(),42);
        server(()->{
            var p=user();
            check(p.getAirSupply()>263 && p.hasEffect(MobEffects.WATER_BREATHING) && p.hasEffect(MobEffects.NIGHT_VISION)
                && p.hasEffect(MobEffects.DOLPHINS_GRACE),"air");
            check(p.hasEffect(MobEffects.HASTE)!=crew(),"high");
            check(pet.hasEffect(MobEffects.WATER_BREATHING)==crew(),"loose");
            pet.discard();
        });
        for(int i=0;i<4;i++){
            picture("below"+i);
            client.waitTicks(4);
        }
        server(()->{
            var p=user();
            p.removeAllEffects();
            p.setAirSupply(33);
        });
        client.waitTicks(9);
        server(()->{
            var p=user();
            check(!p.hasEffect(MobEffects.WATER_BREATHING),"a second breath");
            p.setAirSupply(p.getMaxAirSupply());
            p.setGameMode(GameType.SPECTATOR);
        });
        stand("home",41.915,2.771,41.364,22,4.71,22);
    }
    @Override protected void record(){
        server(()->xp=user().totalExperience);
        for(int k:new int[]{0,2,3,1}){
            street(k);
            approach(0);
            server(()->{
                call(0);
                check(cast(user())==null,"too early "+bend);
                user().setGameMode(GameType.SPECTATOR);
            });
            pass();
        }
        ending();
        dive();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null && (flags(mc.player)&FINISH)!=0,295);
            client.waitTicks(33);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(raised(flags(p))==4 && (flags(p)&FINISH)==(crew()?LOOSE:HIGH),"lost ending");
                check(cast(p)==null && rescue(p)==0,"ghost");
                check(p.totalExperience==xp+400,"lost payment");
            });
        }
    }
}
