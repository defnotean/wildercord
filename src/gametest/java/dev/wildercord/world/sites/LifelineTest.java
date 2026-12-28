package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import dev.wildercord.cast.LessonPackState;
import dev.wildercord.spell.LessonPackRules;
import static dev.wildercord.world.sites.oathhold.Lifeline.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Survival throws and reels in an actual harbour. Transfer the player
 * between casting marks, never move a hook. Two tame wolves stand in
 * for swimmers on opposite sides of the rescue radius. */
public final class LifelineTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private TestWorldSave save;
    private ServerPlayer player;
    private BlockPos city;
    private UUID keeper;
    private long rescueTick,spellDeadline;
    private void clocks(ServerPlayer p){
        check(Lifeline.lastRescue(p)==rescueTick,"rescue time lost");
        check(p.getAttachedOrElse(LessonPackState.rest(LessonPackRules.Lesson.LIFELINE),0L)==spellDeadline,
            "spell deadline lost");
    }
    private final Map<Integer,Vec3> last=new HashMap<>();
    private final Set<Integer> walking=new HashSet<>();
    private static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    private void run(Runnable job){world.getServer().runOnServer(server->job.run());}
    private int x(int u){return city.getX()+u;}
    private int y(int h){return city.getY()+h;}
    private int z(int v){return city.getZ()+v;}

    private void feet(){
        var l=player.level();
        var way=new CityFootpath(l,y(0),x(917),z(137),x(949),z(219)).from(x(931),1,z(215));
        for(var f:BellCrew.ALL){
            if(!f.rescue())continue;
            var p=f.post();
            for(int i=0;i<=Math.abs(f.dx())+Math.abs(f.dz());i++){
                way.steps(x(p.lx()+Integer.signum(f.dx())*i),p.ly()-1,z(p.lz()+Integer.signum(f.dz())*i));
            }
        }
        way.near(x(927),1,z(198));
        way.near(x(937),1,z(166));
        way.near(x(936),10,z(171));
        way.near(x(926),1,z(144));
        way.near(x(924),1,z(165));
        check(l.getBlockState(BOX.offset(city)).is(GLAZED_TERRACOTTA.orange()),"rod box");
        check(l.getBlockState(city.offset(928,20,171)).is(SEA_LANTERN),"kingfisher");
        for(int i=0;i<3;i++){
            way.steps(x(921),1,z(station(i)));
            check(l.getBlockState(city.offset(921,1,station(i))).is(GOLD_BLOCK),"mark "+i);
            for(int j=0;j<9;j++){
                var p=BlockPos.containing(cork(i,j*31)).atY(-1).offset(city);
                check(l.getFluidState(p).is(FluidTags.WATER) && l.getBlockState(p.above()).isAir(),"drill water "+p);
            }
        }
        System.out.println("LIFELINE from south quay reached 18 rounds, four books and all three casting marks");
    }

    private void people(){
        // Nim reaches the head of the bridge at z=205.
        var box=new AABB(x(916),y(0),z(137),x(949),y(14),z(210));
        var crew=player.level().getEntitiesOfClass(OathholdCitizen.class,box,m->m.bellCrew()!=null);
        var seen=new HashSet<Integer>();
        for(var actor:crew){
            var f=actor.bellCrew();
            check(f.rescue() && seen.add(f.id()),"double casting "+f);
            check(actor.isAlive() && actor.getName().getString().equals(f.name()),"wrong worker "+f);
            var old=last.putIfAbsent(f.id(),actor.position());
            if(old!=null && old.distanceToSqr(actor.position())>.25)walking.add(f.id());
            if(old==null && f.id()==54)
                System.out.println("LIFELINE found Nim on watch "+actor.position().subtract(Vec3.atLowerCornerOf(city)));
            if(f.name().equals("Wren Stock"))keeper=actor.getUUID();
        }
        check(seen.size()==18,"hands "+seen);
    }
    private void view(String name,int u,int h,int v,int tx,int ty,int tz,int distance,int fov){
        run(()->player.setGameMode(GameType.SPECTATOR));
        lookAt(c,world,x(u),y(h),z(v),x(tx),y(ty),z(tz),distance,fov);
        if(name.equals("avenue_17_gate")){
            c.waitFor(mc->mc.level.hasChunkAt(city.offset(955,3,198)) &&
                mc.level.hasChunkAt(city.offset(932,2,227)),340);
            c.waitTicks(73);
        }
        shot(c,name);
    }
    private void click(BlockPos b){
        c.waitFor(mc->mc.level.hasChunkAt(b) && mc.player.blockPosition().distManhattan(b)<5,193);
        c.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(b)));
        try{
            c.waitFor(mc->mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(b),65);
        }catch(AssertionError err){
            shot(c,"aim");
            throw new AssertionError("aimed at "+b+" from "+c.computeOnClient(mc->mc.player.position())+
                ", found "+c.computeOnClient(mc->String.valueOf(mc.hitResult)),err);
        }
        try{c.getInput().pressKey(o->o.keyUse);c.waitTicks(1);}
        finally{c.getInput().releaseKey(o->o.keyUse);}
    }

    private void use(){
        try{c.getInput().pressKey(o->o.keyUse);c.waitTicks(1);}
        finally{c.getInput().releaseKey(o->o.keyUse);}
    }
    private void gear(){
        var pos=city.offset(BOX);
        run(()->MakingWingsTest.stepIn(player,pos,Direction.EAST));
        c.waitTicks(12);
        c.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        c.waitTicks(5);
        shot(c,"orange_tile");
        click(pos);
        c.waitFor(mc->Lifeline.record(mc.player)==8 && mc.player.getInventory().countItem(Items.FISHING_ROD)==1,155);
        int k=c.computeOnClient(mc->{
            for(int i=0;i<9;i++)if(mc.player.getInventory().getItem(i).is(Items.FISHING_ROD))return i;
            return -1;
        });
        check(k>=0,"rod hotbar");
        c.runOnClient(mc->mc.player.getInventory().setSelectedSlot((k+1)%9));
        c.waitTicks(7);
        click(pos);
        c.waitTicks(8);
        c.runOnClient(mc->mc.player.getInventory().setSelectedSlot(k));
        c.waitTicks(7);
        run(()->{
            check(player.getInventory().countItem(Items.FISHING_ROD)==1,"two rods");
            check(player.getMainHandItem().is(Items.FISHING_ROD),"rod in hand");
            people();
        });
    }
    private void stand(int i){
        run(()->{
            player.teleportTo(player.level(),x(921)+.5,y(2)+.003,z(station(i))+.5,Set.of(),90,13,false);
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
        });
        c.waitTicks(12);
        run(()->check(player.onGround() && !player.isInWater(),"gold stripe "+player.position()));
    }
    private void cast(int i,float pitch,float yaw){
        c.runOnClient(mc->{mc.player.setYRot(yaw);mc.player.setXRot(pitch);});
        c.waitTicks(4);
        use();
        c.waitFor(mc->mc.player.fishing!=null,83);
        c.waitTicks(26);
        run(()->{
            var hook=player.fishing;
            check(hook!=null && hook.getPlayerOwner()==player,"missing hook");
            var h=Vec3.atLowerCornerOf(city);
            var f=hook.position().subtract(h);
            int landed=inside(player.position().subtract(h),f,player.level().getGameTime());
            System.out.println("LIFELINE pier "+i+" float "+f+" hit "+landed+" pitch "+pitch+" yaw "+yaw);
            check(landed==i,"wrong belt at "+f+" expected "+i);
        });
    }
    private void reel(boolean crouch,int expected){
        if(crouch){
            c.getInput().holdKey(o->o.keyShift);
            c.waitTicks(8);
        }
        try{
            run(()->check(player.isShiftKeyDown()==crouch,"crouch"));
            use();
            c.waitFor(mc->mc.player.fishing==null,115);
            c.waitTicks(8);
        }finally{if(crouch)c.getInput().releaseKey(o->o.keyShift);}
        run(()->{
            check(player.fishing==null,"vanilla reel did not finish");
            check(Lifeline.record(player)==expected,"tally "+Lifeline.record(player)+" wanted "+expected);
            people();
        });
        c.waitFor(mc->Lifeline.record(mc.player)==expected,86);
        c.waitTicks(6);
    }
    private void score(int i,int tally){
        stand(i);
        cast(i,13,90);
        c.runOnClient(mc->WalkingVisitor.turn(mc,mc.player.fishing.position().add(0,.561,0)));
        c.waitTicks(4);
        shot(c,"shine_"+i);
        reel(false,tally);
        shot(c,"rope_"+i);
        c.waitTicks(21);
    }
    private Wolf dog(double distance){
        var at=player.fishing.position();
        var level=player.level();
        var wolf=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        wolf.tame(player);
        wolf.setNoAi(true);
        wolf.setNoGravity(true);
        wolf.snapTo(at.x,y(-3),at.z+distance,0,0);
        check(level.addFreshEntity(wolf),"wolf");
        return wolf;
    }
    private void lifeline(int before){
        stand(1);
        cast(1,13,90);
        reel(true,15); // Water, but no swimmer. Keep the charge.
        cast(1,13,90);
        var dogs=world.getServer().computeOnServer(s->new Wolf[]{dog(2.75),dog(10.25)});
        c.waitTicks(11);
        run(()->{
            for(var a:dogs){
                check(a.isTame() && a.isInWater(),"wet "+a.position());
                a.setAirSupply(119);
            }
        });
        reel(true,15);
        run(()->{
            rescueTick=Lifeline.lastRescue(player);
            check(rescueTick>0 && rescueTick<=player.level().getGameTime(),"rescue timer");
            spellDeadline=player.level().getGameTime()+200;
            player.setAttached(LessonPackState.rest(LessonPackRules.Lesson.LIFELINE),spellDeadline);
            clocks(player);
            var effect=dogs[0].getEffect(MobEffects.WATER_BREATHING);
            check(effect!=null && effect.getDuration()>397 && effect.getDuration()<=500,"near swimmer");
            check(dogs[0].getAirSupply()==dogs[0].getMaxAirSupply(),"breath");
            check(!dogs[1].hasEffect(MobEffects.WATER_BREATHING),"distant swimmer");
            check(player.totalExperience==before+160,"repeated XP "+player.totalExperience);
            dogs[0].removeEffect(MobEffects.WATER_BREATHING);
            check(player.isAlive() && !player.hasEffect(MobEffects.WATER_BREATHING),"walker above water");
        });
        cast(1,13,90);
        reel(true,15);
        run(()->{
            check(!dogs[0].hasEffect(MobEffects.WATER_BREATHING),"rescued twice inside rest");
            for(var a:dogs)a.discard();
            check(walking.size()>=11,"rounds "+walking);
            System.out.println("LIFELINE earned 160 XP, "+walking.size()+" hands moved, rescue on near swimmer only, cooldown held");
        });
    }

    @Override public void runTest(ClientGameTestContext ctx){
        c=ctx;
        visit(c,(w,x,y,z)->{
            world=w;
            city=new BlockPos(x,y,z);
            w.getServer().runCommand("gamerule spawn_mobs false");
            w.getServer().runOnServer(s->player=s.getPlayerList().getPlayers().getFirst());
            view("slips",892,12,131,936,15,170,12,67);
            view("avenue_17_gate",860,15,76,962,12,122,12,74);
            c.waitFor(mc->Playbill.watching(mc.player)!=null,209);
            view("watch",892,26,187,928,27,171,10,62);
            view("bridge",928,3,218,930,6,191,10,71);
            view("twine",921,4,189,933,4,189,10,61);
            run(()->{
                feet();
                check(Lifeline.record(player)==0,"fresh crew");
                player.getInventory().clearContent();
                people();
            });
            gear();
            int before=w.getServer().computeOnServer(s->player.totalExperience);
            stand(1);
            cast(-1,11,48);
            reel(false,8);
            score(2,12);
            cast(2,13,90);
            reel(false,12);
            score(0,13);
            run(()->check(player.totalExperience==before,"early XP"));
            score(1,15);
            lifeline(before);
            w.getServer().runCommand("time set 13662");
            view("hung",916,3,163,923,3,174,10,64);
            view("red_sleeve",898,9,182,927,15,164,11,70);
            view("lanterns",914,3,179,939,6,183,10,68);
            check(keeper!=null,"Wren");
            save=world.getWorldSave();
        });
        try(var w=save.open()){
            c.waitFor(mc->mc.player!=null && Lifeline.record(mc.player)==15,417);
            w.getServer().waitFor(s->s.overworld().getEntity(keeper) instanceof OathholdCitizen,366);
            w.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var f=(OathholdCitizen)s.overworld().getEntity(keeper);
                clocks(p);
                System.out.println("LIFELINE separate hook time "+rescueTick+" and spell deadline "+spellDeadline);
                check(f.bellCrew()!=null && f.bellCrew().name().equals("Wren Stock"),"Wren on reload");
                check(Lifeline.record(p)==15 && p.getInventory().countItem(Items.FISHING_ROD)==1,"gear on reload");
                System.out.println("LIFELINE retained three marks, one loan and the same crew chief on reload");
            });
        }
    }
}
