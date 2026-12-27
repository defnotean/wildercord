package dev.wildercord.world.sites;

import dev.wildercord.lore.Postbag;
import dev.wildercord.wildlife.Glimmerwing;
import dev.wildercord.wildlife.MoonreedBlock;
import dev.wildercord.wildlife.WetlandGarden;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import static dev.wildercord.world.sites.oathhold.LoftWatch.*;

/** One complete trip. Use the real crouch key, let go, try a different
 * lamp, use the bare-hand route. Visit an open, planted bank elsewhere. */
public class HouseOfWingsTest extends ReturningGardensTest {
    @Override protected int distance(){return 9;}
    protected void raise(GardenStreet g){
        bed(g,false);
        var b=g.bed(0);
        var who=keeper(b);
        meet(who.name(),"loft"+g.key(),c->c.gardener()==who);
        pick(0);pick(g.ordinal()%2);leave();
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            check(Postbag.grant(p,g.road.tokens.getLast()),"keepsake "+g);
            p.getInventory().setSelectedSlot(8);
            touch(b.x(-9,-4),1,b.z(-9,-4),b.outward());
            touch(b.x(9,4),1,b.z(9,4),b.outward().getOpposite());
            check(bloom(state(page(p),g)),"no flower "+g);
        });
        client.waitFor(mc->GardenShade.street(GardenShade.stem(mc.player))==g,140);
    }
    protected void hall(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        place("choir",119,-201,183,-74,c->{highCity(c);OathholdPopulation.build(c);});
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(14526);
        view("door",150,18.62,-92.41,150,24.32,-133);
        loaded(150,16,altar(0));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,160);
    }
    protected void light(int i){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,150.5,186,altar(i)+.5,Set.of(),180,-19,false);
            p.getInventory().setSelectedSlot(8);
            check(at(150,16,altar(i)).is(Blocks.PEARLESCENT_FROGLIGHT),"altar "+i);
        });
        client.waitTicks(13);
        server(()->check(user().onGround() && !user().isSpectator(),"feet at "+i+" "+user().position()));
    }
    protected void kneel(int from,String title){
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitFor(mc->(flight(mc.player)&511)==from+1,106);
            client.waitTicks(13);
            picture(title+"_glide");
            client.waitFor(mc->verse(mc.player)==from+1,99);
            picture(title+"_wings");
        }finally{
            client.getInput().releaseKey(o->o.keyShift);
        }
        client.waitTicks(33);
        picture(title+"_choir");
    }
    protected void touchPearl(int i){
        server(()->{
            var p=user();
            var at=new BlockPos(150,185,altar(i));
            var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false);
            var ok=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
            check(ok==InteractionResult.SUCCESS_SERVER && flight(p)!=0,"bare hand "+ok);
        });
    }
    private void pause(){
        client.getInput().holdKey(o->o.keyShift);
        try{client.waitTicks(14);}
        finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(10);
    }
    private void call(){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer loft call"));
        client.waitTicks(6);
    }
    private static final BlockPos BANK=new BlockPos(1490,170,119);
    private java.util.List<Glimmerwing> visitors(){
        return level.getEntitiesOfClass(Glimmerwing.class,new AABB(BANK).inflate(14),
            g->g.withGardener(user()) && g.isAlive());
    }
    private int growth(){return level.getBlockState(BANK).getValue(MoonreedBlock.AGE);}
    private void river(){
        // New chunks outside Oathhold. Make one covered bud, one
        // workable bud, one dry bud and a leading strip of open water.
        server(()->user().setGameMode(GameType.SPECTATOR));
        place("reeds",1474,101,1505,134,c->{});
        server(()->{
            for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++){
                var q=BANK.offset(x,-1,z);
                boolean stream=x<=-1 && x>=-4;
                level.setBlock(q,(stream?Blocks.WATER:x%3==0?Blocks.MUD:Blocks.GRASS_BLOCK).defaultBlockState(),2);
                if(x>2 && z<0 && Math.floorMod(x*z+z,11)==0)
                    level.setBlock(q.above(),Blocks.AZURE_BLUET.defaultBlockState(),2);
            }
            for(var at:new BlockPos[]{BANK,BANK.south(2),BANK.east(2)})
                level.setBlock(at,WetlandGarden.REED.defaultBlockState().setValue(MoonreedBlock.AGE,1),2);
            level.setBlock(BANK.south(2).above(3),Blocks.OAK_LEAVES.defaultBlockState(),2);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,1491.5,170,122.43,Set.of(),160,22,false);
        });
        loaded(1490,1,119);
        time(5601);
        call();
        server(()->check(visitors().isEmpty(),"daylight call"));
        time(16086);
        call();
        server(()->{
            var v=visitors();
            check(v.size()==1,"no visitor "+v.size());
            check(!v.getFirst().canBeLeashed() && !v.getFirst().canUsePortal(false)
                && !v.getFirst().shouldDropExperience(),"visitor rules");
            check(user().hasEffect(MobEffects.NIGHT_VISION),"night sight");
            check(growth()==1,"instant bloom");
        });
        picture("moth_river");
        call();
        world.getServer().waitFor(s->growth()==2,236);
        server(()->{
            check(visitors().size()==1,"repeated call");
            check(level.getBlockState(BANK.south(2)).getValue(MoonreedBlock.AGE)==1,"roof");
            check(level.getBlockState(BANK.east(2)).getValue(MoonreedBlock.AGE)==1,"dry");
            var g=visitors().getFirst();
            System.out.println("WINGS bud opened after flight at "+g.position()+" with "+g.tickCount+" ticks");
        });
        client.waitTicks(6);
        picture("moth_reed");
        server(()->{
            var p=user();
            var hit=new BlockHitResult(Vec3.atCenterOf(BANK),Direction.UP,BANK,false);
            check(level.getBlockState(BANK).useWithoutItem(level,p,hit)==InteractionResult.SUCCESS,"harvest");
            check(growth()==0 && level.getEntitiesOfClass(ItemEntity.class,new AABB(BANK).inflate(2),
                it->it.getItem().is(WetlandGarden.FLOSS)).size()==1,"no floss");
        });
    }
    @Override protected void record(){
        raise(GardenStreet.LILAC);
        hall();
        light(2);
        pause();
        server(()->check(flight(user())==0,"skipped a window"));
        light(0);
        pause();
        server(()->check(verse(user())==0 && (flight(user())&511)>8,"missed retreat "+flight(user())));
        client.waitTicks(23);
        kneel(0,"first");
        client.waitTicks(78);
        light(1);
        touchPearl(1);
        client.waitFor(mc->verse(mc.player)==2,101);
        picture("middle");
        client.waitTicks(97);
        light(2);
        int[] xp={0};
        server(()->xp[0]=user().totalExperience);
        kneel(2,"last");
        client.waitTicks(31);
        pause();
        server(()->check(user().totalExperience==xp[0]+120 && verse(user())==3,"completion reward"));
        river();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && verse(mc.player)==3,289);
            client.waitTicks(29);
            call();
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var v=p.level().getEntitiesOfClass(Glimmerwing.class,new AABB(BANK).inflate(18),g->g.withGardener(p));
                check(v.size()==1 && v.getFirst().tickCount>13,"moth lost or duplicated on reload");
            });
            again.getServer().runCommand("time set 23050");
            client.waitTicks(18);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(p.level().getEntitiesOfClass(Glimmerwing.class,new AABB(BANK).inflate(18),
                    g->g.withGardener(p)).isEmpty(),"lingered into morning");
                System.out.println("WINGS one visitor through restart, gone by day");
            });
        }
    }
}
