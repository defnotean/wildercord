package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.Aura;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.world.*;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.compat.McBlocksAndItems;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.player.Heart;
import dev.wildercord.world.dungeons.OldBattlefieldPiece;
import dev.wildercord.world.dungeons.SwordTombPiece;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.travel.WayfarerInnPiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.TamiRecord.*;
import static dev.wildercord.folk.TamiRecord.Kind.LINE;
import static dev.wildercord.folk.RoadCompany.*;
import static net.minecraft.world.InteractionHand.*;

/** A generated memorial, the keeper's final blow and reliquary, Tami's
 * actual ward and a generated inn. Camera transfers between locations.
 * The two sides are tested on the rendered doors, with their real clip. */
public final class TamiJourneyTest extends CrewWalkTest {
    private static final WardFolk TAMI=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==Keepsake.KEY).findFirst().orElseThrow();
    private static final BlockPos BED=TAMI.house().at(0,16).offset(0,169,0);
    private UUID tami,clerk,courier;
    private BlockPos door;
    private Direction in;
    private long proofs;
    private Quilt quilt;
    private TamiRecord stored;
    private RoadBook letters;
    private int choice;

    private TamiRecord state(){return TamiLatch.read(user());}
    private Mob worker(UUID id){return (Mob)level.getEntity(id);}
    private int count(Item item){
        int total=0;
        var bag=user().getInventory();
        for(int i=0;i<36;i++)if(bag.getItem(i).is(item))total+=bag.getItem(i).getCount();
        return total;
    }
    private void move(Vec3 at,Vec3 see){
        var p=user();
        var look=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
            (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
    }
    private void returnTo(BlockPos at,UUID whom){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(3).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->level.getEntity(whom)!=null,180);
        client.waitTicks(17);
    }
    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }


    private void face(Mob m){
        var p=user();
        var mid=m.position();
        var a=trip(m);
        int start=a==null?0:2+(int)Math.round(Math.atan2(a.stop().getX()+.5-mid.x,
            a.stop().getZ()+.5-mid.z)*4/Math.PI);
        // A person can be standing in a doorway on a path block.
        // Pick a separate, supported and unobstructed visitor position.
        for(int r:new int[]{2,3,1})for(int i:new int[]{0,4,-1,1,-2,2,3,5}){
            double angle=(i+start)*Math.PI/4;
            var see=mid.add(r*Math.sin(angle),0,r*Math.cos(angle));
            for(double y:new double[]{Math.rint(mid.y),Math.floor(mid.y),Math.floor(mid.y)+1,
                    Math.rint(mid.y)-1,Math.rint(mid.y)-.0625,mid.y}){
                var feet=new Vec3(see.x,y,see.z);
                var box=p.getBoundingBox().move(feet.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.16,0)))continue;
                if(level.getBlockState(BlockPos.containing(feet.add(0,-.14,0))).is(Blocks.CAMPFIRE))continue;
                move(feet,mid.add(0,1.13,0));
                if(near(p,m))return;
            }
        }
        throw new AssertionError("no view of "+mid);
    }

    private void ward(){
        int x=BED.getX(),z=BED.getZ();
        street("small_key",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->tami=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(BED).inflate(30),
            c->c.ward()==TAMI).getFirst().getUUID());
    }
    private void wake(String name){
        returnTo(BED,tami);
        meet(TAMI.name(),"tami_"+name,c->c.ward()==TAMI);
    }

    private void remember(){
        mount("latch_marker",new OldBattlefieldPiece(0,0,0,Direction.SOUTH),0);
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.options.toggleCrouch().set(false);
        });
        var marker=BlockPos.containing(pos(15,1,15));
        server(()->{
            var p=user();
            check(level.getBlockEntity(marker) instanceof BattlefieldMemoryEntity m && m.oldGround() &&
                m.getBlockState().getValue(BattlefieldMemorial.KIND)==LINE.memorial,"old road");
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("stone",AuraRules.GLOW,0,20,0));
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.IRON_SWORD));
            move(Vec3.atBottomCenterOf(marker.north(2)),Vec3.atCenterOf(marker));
        });
        client.waitTicks(20);
        client.runOnClient(mc->mc.options.keyShift.setDown(true));
        try{
            client.waitTicks(50);
            server(()->{
                check(Aura.state(user()).breathing(),"not breathing");
                Battlefields.begin(user(),marker);
            });
            client.waitTicks(172);
            server(()->{
                check(Heart.discovered(user(),BattlefieldRules.memory(0).key()) &&
                    !Heart.discovered(user(),"aura:sword_tomb") && !TamiLatch.proof(user(),LINE),"memorial alone");
                user().setGameMode(GameType.SPECTATOR);
            });
        }finally{client.runOnClient(mc->mc.options.keyShift.setDown(false));}
    }
    private int scrolls(){
        int total=0;
        for(int i=0;i<36;i++)if(user().getInventory().getItem(i).has(TechniqueScrollItem.PART))total++;
        return total;
    }
    private void keeper(){
        mount("latch_tomb",new SwordTombPiece(0,0,0,Direction.SOUTH),12);
        world.getServer().runCommand("difficulty normal");
        var altar=BlockPos.containing(pos(20,1,44));
        client.waitTicks(15);
        server(()->{
            var p=user();
            var tomb=(TombReliquaryEntity)level.getBlockEntity(altar);
            check(tomb.authentic() && !tomb.cleared(),"unsealed tomb");
            p.setGameMode(GameType.SURVIVAL);
            p.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("stone",AuraRules.EDGE,0,70,0));
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.IRON_SWORD));
            move(pos(20,1,42),Vec3.atCenterOf(altar));
            tomb.use(p);
            check(tomb.guardian()!=null,"no keeper");
            var foe=(Gravekeeper)level.getEntity(tomb.guardian());
            move(Vec3.atBottomCenterOf(tomb.arena().south(2)),foe.position().add(0,1.2,0));
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.IRON_AXE));
            foe.setHealth(1);
            check(foe.hurtServer(level,level.damageSources().playerAttack(p),75) && tomb.cleared(),"last blow");
            proofs=Postbag.record(p);
            check(Keepsake.KEY.earned(proofs) && !TamiLatch.proof(p,LINE),"tomb without testament");
            int shards=count(AuraWorld.AURA_SHARD),old=scrolls();
            move(pos(20,1,42),Vec3.atCenterOf(altar));
            tomb.use(p);
            tomb.use(p);
            check(TamiLatch.proof(p,LINE) && !TamiLatch.proof(p,Kind.STEP) && !TamiLatch.proof(p,Kind.SHELTER)
                && count(AuraWorld.AURA_SHARD)==shards+3 && scrolls()==old+2,"one authentic claim");
            p.setGameMode(GameType.SPECTATOR);
        });
        world.getServer().runCommand("difficulty peaceful");
    }
    private void order(){
        ward();
        wake("pattern");
        pick(0);pick(1);pick(4);
        pick(0);
        picture("tami_pattern");
        pick(0);
        server(()->{
            quilt=Quilt.read(user());
            check(quilt.done(Keepsake.KEY) && quilt.turned(Keepsake.KEY) && state().ribbon() &&
                state().pattern()==LINE && state().inn().isEmpty(),"trace "+state());
        });
        leave();
    }
    private void checkRoom(Direction facing){
        mount("latch_inn_"+facing,new WayfarerInnPiece(0,0,0,facing),0);
        client.waitTicks(14);
        server(()->{
            door=BlockPos.containing(pos(11,1,6));
            in=TamiDoor.into(level,door);
            check(in!=null,"door "+door);
            var group=level.getEntitiesOfClass(Mob.class,new AABB(door).inflate(15,5,15));
            var messenger=group.stream().filter(m->RoadHand.look(m)==RoadHand.COURIER).findFirst().orElseThrow();
            check(door.equals(TamiDoor.by(messenger,level)),"courier origin "+messenger.getHomePosition());
            courier=messenger.getUUID();
            for(var job:new WayRole[]{WayRole.COOK,WayRole.STABLEMASTER,WayRole.EMISSARY}){
                var worker=group.stream().filter(m->WayRole.of(m)==job).findFirst().orElseThrow();
                check(TamiDoor.staff(worker,job,level,door),"staff "+job+" "+worker.getHomePosition());
                if(job==WayRole.EMISSARY)clerk=worker.getUUID();
            }
        });
    }
    private void lodge(){
        // Arrive before the staff's lunch conversations begin. Each site
        // uses its own generated room, residents and spawn-based homes.
        time(3480);
        for(var facing:new Direction[]{Direction.NORTH,Direction.EAST,Direction.WEST,Direction.SOUTH})checkRoom(facing);
        server(()->{
            var p=user();
            p.getInventory().setSelectedSlot(7);
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.FEATHER));
            p.setItemInHand(OFF_HAND,new ItemStack(Items.WOOL.pink(),2));
            var iron=new ItemStack(Items.IRON_INGOT);
            iron.set(DataComponents.CUSTOM_NAME,Component.literal("Unspent"));
            p.getInventory().setItem(14,iron);
            p.getInventory().setItem(15,new ItemStack(Items.PAPER,3));
            p.getInventory().setItem(16,new ItemStack(Items.GUNPOWDER,3));
            letters=RoadBook.of(p);
            for(var kit:Supply.values()){
                var order=draw(BED,kit.kind,false).witness(door,new Friend(courier,"Courier"))
                    .tap(door,1,40).tap(door,2,75).fit(door,new Friend(clerk,"Friend"),0,105)
                    .issue(clerk,kit,true,1,200);
                var parcel=TamiService.bundle(order);
                var items=McBlocksAndItems.bundleItems(parcel.get(DataComponents.BUNDLE_CONTENTS));
                check(items.size()==3 && items.stream().anyMatch(item->item.has(DataComponents.LORE)),"packed "+kit);
                var stock=TamiService.make(kit);
                check(switch(kit){
                    case FLARES -> stock.one()==Items.PAPER && stock.two()==Items.GUNPOWDER &&
                        stock.pack().is(Items.FIREWORK_ROCKET) && stock.pack().getCount()==12 &&
                        stock.pack().get(DataComponents.FIREWORKS).flightDuration()==3 &&
                        stock.pack().get(DataComponents.FIREWORKS).explosions().isEmpty();
                    case APPLE -> stock.one()==Items.APPLE && stock.two()==Items.SWEET_BERRIES &&
                        stock.pack().is(Items.GOLDEN_APPLE) && stock.pack().getCount()==1;
                    case REINS -> stock.one()==Items.WHEAT && stock.two()==Items.CARROT &&
                        stock.pack().is(Items.GOLDEN_CARROT) && stock.pack().getCount()==6;
                    case COMPASS -> stock.one()==Items.COMPASS && stock.two()==Items.ECHO_SHARD &&
                        stock.pack().is(Items.RECOVERY_COMPASS) && stock.pack().getCount()==1;
                },"recipe "+kit);
            }
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(5);
    }
    private void talk(UUID person){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var m=worker(person);
            check(m!=null && m.isAlive() && !m.isNoAi(),"absent "+person);
            face(m);
            check(RoadReplies.freeToTalk(m,p),"occupied "+m.getUUID()+" "+WayHall.involved(m));
            var voice=RoadVoice.find(m);
            var options=voice.page(p,0,FolkTalk.book(p)).menu();
            choice=-1;
            for(int i=0;i<options.size();i++)if(options.get(i).next()==TamiInn.OPEN)choice=i;
            check(choice>=0 && choice<6,"latch menu "+options);
            check(FolkTalk.greet(p,m),"greeting");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
        pick(choice);
    }

    private BlockHitResult doorRay(){
        var p=user();
        var shape=level.getBlockState(door).getShape(level,door).bounds();
        var center=Vec3.atLowerCornerOf(door).add(shape.getCenter());
        var ray=level.clip(new ClipContext(p.getEyePosition(),center,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
        check(ray.getType()==HitResult.Type.BLOCK && ray.getBlockPos().equals(door),"sight "+ray+" "+p.position());
        return ray;
    }
    private void regular(boolean open){
        var p=user();
        var block=level.getBlockState(door);
        var hit=doorRay();
        check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit)==InteractionResult.PASS,"normal use taken");
        if(block.getValue(DoorBlock.OPEN)!=open)
            check(block.useWithoutItem(level,p,hit).consumesAction(),"normal opening");
        check(level.getBlockState(door).getValue(DoorBlock.OPEN)==open,"leaf");
    }
    private void rub(int mask){
        client.runOnClient(mc->mc.options.keyShift.setDown(true));
        try{
            client.waitTicks(5);
            server(()->{
                var p=user();
                var hit=doorRay();
                check(TamiDoor.tools(p) && p.onGround(),"measuring "+p.position()+" "+p.getOffhandItem());
                check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit)==InteractionResult.SUCCESS,"rub");
                var sketch=state();
                check(sketch.inn().orElseThrow().measured()==mask,"sides "+sketch+" "+p.position());
                UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit);
                check(sketch.equals(state()) && p.getOffhandItem().getCount()==2,"duplicate or charged");
            });
            picture("tami_door_"+mask);
        }finally{client.runOnClient(mc->mc.options.keyShift.setDown(false));}
        client.waitTicks(5);
    }
    private void crossing(){
        talk(courier);
        pick(0);
        server(()->check(state().inn().orElseThrow().door().equals(door),"witness"));
        closePage();
        // Allow the courier to step aside before approaching the latch.
        world.getServer().waitFor(s->!TamiDoor.obstructs(in,worker(courier).position(),door),72);
        server(()->move(Vec3.atBottomCenterOf(door.relative(in.getOpposite(),2)),Vec3.atCenterOf(door).add(0,.22,0)));
        client.waitTicks(9);
        server(()->regular(false));
        rub(1);
        server(()->regular(true));
        // Walk through the open frame on the actual street and runner.
        // pressKey releases before the next client tick. Keep forward
        // held while walking through the actual open doorway.
        client.waitFor(mc->mc.level.getBlockState(door).getValue(DoorBlock.OPEN),60);
        client.getInput().holdKey(o->o.keyUp);
        try{
            for(int step=0;step<42;step++){
                if(client.computeOnClient(mc->TamiDoor.side(in,mc.player.position(),door)==2))break;
                client.runOnClient(mc->{
                    // Aim back toward the middle of the gap after brushing
                    // a passing guest. The open leaf occupies one side.
                    var delta=Vec3.atBottomCenterOf(door.relative(in,1)).subtract(mc.player.position());
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
                });
                client.waitTicks(1);
            }
        }finally{client.getInput().releaseKey(o->o.keyUp);}
        client.waitTicks(8);
        server(()->{
            var p=user();
            check(TamiDoor.side(in,p.position(),door)==2,"crossing "+p.position()+" at "+door+" "+in);
            move(p.position(),Vec3.atCenterOf(door).add(0,.22,0));
            regular(false);
        });
        rub(3);
    }

    private void buy(){
        talk(clerk);
        picture("tami_keeper");
        pick(0);
        server(()->{
            check(!state().live() && count(Items.IRON_INGOT)==1 && user().getOffhandItem().getCount()==2,"decorated iron");
            user().getInventory().setItem(18,new ItemStack(Items.IRON_INGOT));
        });
        pick(0);pick(0);
        server(()->check(state().live() && count(Items.IRON_INGOT)==1 && user().getOffhandItem().getCount()==1 &&
            user().getInventory().getItem(14).has(DataComponents.CUSTOM_NAME),"payment "+state()));
        pick(0);pick(0);
        picture("tami_order");
        var pending=world.getServer().computeOnServer(s->state());
        pick(1);
        server(()->{
            TamiService.pack(user(),worker(clerk),pending,Supply.FLARES,false);
            check(state().parcel().isPresent() && !state().parcel().orElseThrow().received() &&
                count(Items.PAPER)==2 && count(Items.GUNPOWDER)==2 && count(Items.FIREWORK_ROCKET)==0,"prepaid "+state());
            var old=state();
            TamiService.pack(user(),worker(clerk),old,Supply.FLARES,false);
            TamiService.open(user(),worker(courier),old);
            check(state().equals(old) && count(Items.PAPER)==2 && count(Items.DYED_BUNDLE.pink())==0,"same-day reuse");
            check(Postbag.record(user())==proofs && quilt.equals(Quilt.read(user())) && letters.equals(RoadBook.of(user())),
                "shared post altered");
        });
        leave();
    }
    private void message(){
        wake("reply");
        pick(4);pick(0);
        picture("tami_home");
        server(()->check(state().reported() && !state().parcel().orElseThrow().received(),"report"));
        leave();
        world.getServer().runCommand("time add 48000");
        long due=world.getServer().computeOnServer(s->state().last().orElseThrow().tick()+1201);
        // Keep the inn unloaded. Sunrise cannot bypass the real elapsed-time rule.
        world.getServer().runCommand("tick sprint 1202t");
        world.getServer().waitFor(s->level.getGameTime()>=due,1350);
        world.getServer().runCommand("tick sprint stop");
        returnTo(door,courier);
        server(()->{
            check(state().due(RoadTale.day(user()),level.getGameTime()),"late");
            user().getInventory().setSelectedSlot(7);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(5);
        talk(courier);
        var awaiting=world.getServer().computeOnServer(s->state());
        pick(0);
        picture("tami_bundle");
        server(()->{
            check(state().parcel().orElseThrow().received() && count(Items.DYED_BUNDLE.pink())==1,"parcel");
            TamiService.open(user(),worker(courier),awaiting);
            TamiService.open(user(),worker(courier),state());
            check(count(Items.DYED_BUNDLE.pink())==1,"double return");
        });
        closePage();
        talk(clerk);
        pick(0);pick(0);
        picture("tami_flight");
        closePage();
        server(()->{
            stored=state();
            check(count(Items.FIREWORK_ROCKET)==12 && count(Items.PAPER)==1 && count(Items.GUNPOWDER)==1,"second day "+stored);
            check(stored.last().orElseThrow().day()>stored.parcel().orElseThrow().gift().day(),"payment date");
            System.out.println("TAMI one authentic claim, real March rite, two sides, same inn, deferred share "+stored);
        });
    }
    @Override protected void record(){
        remember();
        keeper();
        order();
        lodge();
        crossing();
        buy();
        message();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && stored.equals(TamiLatch.read(mc.player)),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(stored.equals(state()) && state().reported(),"latch reload");
                check(count(Items.DYED_BUNDLE.pink())==1 && count(Items.FIREWORK_ROCKET)==12,"items reload");
                check(proofs==Postbag.record(user()) && quilt.equals(Quilt.read(user())) && letters.equals(RoadBook.of(user())),
                    "other account changed");
                check(worker(courier)!=null && Life.history(worker(courier)).memories().stream()
                    .anyMatch(a->a.subject().equals("latch.parcel.flares")),"courier forgot");
                check(worker(clerk)!=null && state().inn().orElseThrow().stands(Life.identity(worker(clerk))),"wrong staff");
            });
        }
    }
}
