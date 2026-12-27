package dev.wildercord.world.sites;

import dev.wildercord.compat.McWorldgen;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import static dev.wildercord.world.sites.oathhold.LostSoundings.*;
import static dev.wildercord.world.sites.oathhold.SoundingBook.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.levelgen.structure.BuiltinStructures.SHIPWRECK;

/** Natural Overworld. Travel between finds is by camera transfer.
 * Real use input for all six pearls and both pairs of bells. Enter
 * the water in survival and climb out using the movement keys. */
public final class CutChainTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private TestWorldSave save;
    private ServerPlayer player;
    private BlockPos city;
    private UUID keeper;
    private final Map<Integer,Vec3> last=new HashMap<>();
    private final Set<Integer> walking=new HashSet<>();
    private static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    private void run(Runnable job){world.getServer().runOnServer(server->job.run());}
    private int x(int u){return city.getX()+u;}
    private int y(int h){return city.getY()+h;}
    private int z(int v){return city.getZ()+v;}

    private void feet(){
        var l=player.level();
        var way=new CityFootpath(l,y(0),x(917),z(-104),x(949),z(104)).from(x(939),1,z(0));
        for(var f:BellCrew.ALL){
            if(f.rescue())continue;
            var p=f.post();
            for(int i=0;i<=Math.abs(f.dx())+Math.abs(f.dz());i++){
                way.steps(x(p.lx()+Integer.signum(f.dx())*i),p.ly()-1,z(p.lz()+Integer.signum(f.dz())*i));
            }
        }
        for(int s:new int[]{-1,1}){
            way.near(x(934),1,z(60*s-5));
            way.near(x(941),8,z(60*s+6));
            way.near(x(925),1,z(87*s));
            for(boolean outer:new boolean[]{false,true}){
                var b=key(s,outer).offset(city);
                way.near(b.getX(),1,b.getZ());
                check(l.getBlockState(b).is(control(s)),"bell "+b);
                for(int i:new int[]{-1,1})for(int k=2;k<=5;k++)way.steps(x(919),0,b.getZ()+k*i);
            }
            for(int u=865;u<=915;u++)for(int v=43;v<=105;v++){
                var head=city.offset(u,-3,s*v);
                check(!l.getBlockState(head).is(SEA_LANTERN),"floating light "+head);
            }
            for(int u=942;u<=971;u++)for(int v=-2;v<=2;v++){
                for(int h=-2;h<=-1;h++)check(l.getFluidState(city.offset(u,h,s*120+v)).is(FluidTags.WATER),"gate depth");
                for(int h=0;h<=3;h++)check(l.getBlockState(city.offset(u,h,s*120+v)).isAir(),"gate height");
            }
        }
        for(var f:FINDS){
            var at=f.at().offset(city);
            check(l.getBlockState(at).is(PEARLESCENT_FROGLIGHT),"pearl "+at);
            check(l.getFluidState(at.above()).is(FluidTags.WATER),"submerged "+at);
        }
        System.out.println("CUT CHAIN reached all 36 work rounds, four landings and six pearls in generated water");
    }

    private void people(int side){
        var box=new AABB(x(916),y(0),z(side*19),x(948),y(14),z(side*101));
        var crew=player.level().getEntitiesOfClass(OathholdCitizen.class,box,m->m.bellCrew()!=null);
        var seen=new HashSet<Integer>();
        for(var actor:crew){
            var f=actor.bellCrew();
            check(f.side()==side && seen.add(f.id()),"double casting "+f);
            check(actor.isAlive() && actor.getName().getString().equals(f.name()),"wrong worker "+f);
            var old=last.putIfAbsent(f.id(),actor.position());
            if(old!=null && old.distanceToSqr(actor.position())>.25)walking.add(f.id());
            if(f.name().equals("Nell Alder"))keeper=actor.getUUID();
        }
        check(seen.size()==18,"hands "+side+" "+seen);
    }
    private void view(String name,int u,int h,int v,int tx,int ty,int tz,int distance,int fov){
        run(()->player.setGameMode(GameType.SPECTATOR));
        lookAt(c,world,x(u),y(h),z(v),x(tx),y(ty),z(tz),distance,fov);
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
    private void ring(int s,boolean outer){
        var b=key(s,outer).offset(city);
        run(()->MakingWingsTest.stepIn(player,b,Direction.WEST));
        c.waitTicks(11);
        c.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        c.waitTicks(3);
        click(b);
        c.waitFor(mc->outer?(log(mc.player)&shore(s))!=0:settled(log(mc.player),s),91);
        c.waitTicks(7);
        shot(c,"bell_"+(s>0?"crane":"glass")+(outer?"_air":"_home"));
        run(()->{
            check(player.hasEffect(MobEffects.WATER_BREATHING) && player.hasEffect(MobEffects.NIGHT_VISION),"air");
            if(!outer){
                int item=player.getInventory().countItem(Items.NAUTILUS_SHELL);
                int xp=player.totalExperience;
                check(item==(s>0?4:8),"shells "+item);
                check(MakingWingsTest.use(player,b,Direction.WEST)==InteractionResult.SUCCESS_SERVER,"again");
                check(player.getInventory().countItem(Items.NAUTILUS_SHELL)==item && xp==player.totalExperience,"duplicate reward");
            }
        });
    }
    private void climb(int s,boolean outer){
        var mark=key(s,outer);
        int v=mark.getZ()+3;
        run(()->{
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(player.level(),x(917)+.259,y(-1)+.177,z(v)+.5,Set.of(),-90,0,false);
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
        });
        c.waitTicks(9);
        run(()->check(player.isInWater(),"before swim "+player.position()));
        try{
            // pressKey releases before the next movement sample.
            c.runOnClient(mc->{mc.player.setYRot(-90);mc.player.setXRot(0);});
            c.getInput().holdKey(o->o.keyUp);
            c.getInput().holdKey(o->o.keyJump);
            c.waitFor(mc->mc.player.getX()>=x(921) && mc.player.getY()>=y(2)-.01,108);
        }catch(AssertionError err){
            shot(c,"haul_out");
            throw new AssertionError("climbing at "+c.computeOnClient(mc->mc.player.position())+" near "+mark,err);
        }finally{
            c.getInput().releaseKey(o->o.keyJump);c.getInput().releaseKey(o->o.keyUp);
        }
        c.waitTicks(20);
        run(()->{
            check(player.isAlive() && !player.isInWater() && player.onGround() && player.getY()>=y(2)-.01,"out "+player.position());
            System.out.println("CUT CHAIN landed at "+player.position().subtract(city.getX(),city.getY(),city.getZ()));
        });
    }
    private void pearl(Find f){
        var b=f.at().offset(city);
        run(()->{
            player.setGameMode(GameType.SURVIVAL);
            check(player.getMainHandItem().isEmpty(),"empty hand on dive");
            player.teleportTo(player.level(),b.getX()+.5,b.getY()+2.006,b.getZ()+.5,Set.of(),0,90,false);
            player.resetFallDistance();
            player.setDeltaMovement(Vec3.ZERO);
        });
        c.waitTicks(8);
        click(b);
        c.waitFor(mc->(log(mc.player)&f.mask())!=0,95);
        run(()->{
            check(player.isAlive() && player.isInWater(),"dive "+f);
            int n=log(player),xp=player.totalExperience;
            check(MakingWingsTest.use(player,b,Direction.UP)==InteractionResult.SUCCESS_SERVER,"same pearl");
            check(n==log(player) && player.totalExperience==xp,"paid on a duplicate");
        });
        shot(c,"pearl_"+f.mask());
    }
    private void dive(int s){
        view(s<0?"grinding":"riveting",915,6,63*s,935,4,55*s,9,63);
        run(()->people(s));
        climb(s,true);
        ring(s,true);
        for(var f:FINDS)if(f.side()==s){
            if(Math.abs(f.z())==69){
                var q=f.at().offset(city);
                run(()->{
                    player.teleportTo(player.level(),q.getX()+6.5,q.getY()+2.417,q.getZ()+s*7+.5,Set.of(),
                        s>0?139.3F:40.7F,16,false);
                    player.setDeltaMovement(Vec3.ZERO);
                });
                c.waitTicks(13);
                shot(c,s<0?"page_below":"chain_below");
            }
            pearl(f);
        }
        climb(s,false);
        ring(s,false);
        run(()->people(s));
    }
    private void course(){
        run(()->{
            check(free(log(player)) && player.totalExperience>=310,"completed");
            check(walking.size()>=12,"moving "+walking);
            System.out.println("CUT CHAIN moving "+walking.size()+" of "+last.size());
            player.level().getServer().getCommands().performPrefixedCommand(
                player.createCommandSourceStack(),"adventurer dive wreck");
            check(searching(player) || bearing(player)!=null,"no sounding");
        });
        world.getServer().waitFor(server->!searching(player),785);
        run(()->{
            var b=bearing(player);
            check(b!=null,"no wreck found");
            var l=player.level();
            var ship=l.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(SHIPWRECK);
            int u=b.getX()>>4,v=b.getZ()>>4;
            l.getChunk(u,v);
            var starts=McWorldgen.startsForStructure(l.structureManager(),u,v,st->st==ship.value());
            check(!starts.isEmpty() && starts.getFirst().isValid(),"wrong wreck "+b);
            System.out.println("CUT CHAIN located a generated wreck "+b);
        });
        c.waitFor(mc->bearing(mc.player)!=null,105);
        run(()->{
            player.level().getServer().getCommands().performPrefixedCommand(
                player.createCommandSourceStack(),"adventurer dive clear");
            check(bearing(player)==null && !searching(player),"stopped");
        });
        c.waitFor(mc->bearing(mc.player)==null,100);
    }
    @Override public void runTest(ClientGameTestContext ctx){
        c=ctx;
        visit(c,(w,x,y,z)->{
            world=w;
            city=new BlockPos(x,y,z);
            w.getServer().runCommand("gamerule spawn_mobs false");
            w.getServer().runOnServer(s->player=s.getPlayerList().getPlayers().getFirst());
            view("avenue_17_gate",860,15,76,962,12,122,12,74);
            view("chain_house",871,11,109,937,10,61,10,67);
            c.waitFor(mc->Playbill.watching(mc.player)!=null,209);
            run(()->{
                feet();
                check(log(player)==0,"fresh diver");
                player.getInventory().clearContent();
            });
            dive(1);
            view("divers_at_work",913,3,72,932,4,59,9,66);
            view("glass_house",878,11,-30,938,12,-71,10,69);
            view("the_lens",917,17,-99,939,19,-84,10,60);
            dive(-1);
            course();
            world.getServer().runCommand("time set 13890");
            view("lamp_lit",899,6,-117,936,12,-72,10,68);
            view("the_keep",925,3,-81,935,4,-84,10,64);
            check(keeper!=null,"Nell");
            save=world.getWorldSave();
        });
        try(var w=save.open()){
            c.waitFor(mc->mc.player!=null && log(mc.player)==1023,417);
            w.getServer().waitFor(s->s.overworld().getEntity(keeper) instanceof OathholdCitizen,357);
            w.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var f=(OathholdCitizen)s.overworld().getEntity(keeper);
                check(f.bellCrew()!=null && f.bellCrew().name().equals("Nell Alder"),"keeper on reload");
                check(log(p)==1023 && p.getInventory().countItem(Items.NAUTILUS_SHELL)==8,"salvage on reload");
                check(bearing(p)==null && !searching(p),"stale course");
                System.out.println("CUT CHAIN retained both settlements, eight shells and the same keeper after reload");
            });
        }
    }
}
