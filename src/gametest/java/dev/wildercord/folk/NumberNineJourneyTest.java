package dev.wildercord.folk;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.monster.SandmawRules;
import dev.wildercord.monster.SandmawWyrm;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.farm.ApiaryPiece;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.travel.CartographerHutPiece;
import dev.wildercord.world.sites.wilds.DuneTemplePiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.RoadHand.SURVEYOR;
import static net.minecraft.world.InteractionHand.*;

/** Full journey through production pieces. Transfer the camera between
 * regions. The encounter proof comes from a real surfaced Sandmaw's
 * final hit, with no balance or full-fight claim. */
public final class NumberNineJourneyTest extends CrewWalkTest {
    private static final WardFolk KETTI=WardFolk.ALL.stream().filter(f->f.story()!=null
        && f.story().gift()==Keepsake.WHORL).findFirst().orElseThrow();
    private static final BlockPos WARD=KETTI.house().at(0,16).offset(0,169,0);
    private SandmawWyrm wyrm;
    private UUID writer,ketti;
    private BlockPos desk,step,hive;
    private NumberNineMap saved;
    private long firstProof;
    private Quilt quilt;
    private NumberNineMap map(){return NumberNine.survey(user());}

    private void move(Vec3 at,Vec3 see){
        var p=user();
        var dir=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-dir.x,dir.z)),
            (float)-Math.toDegrees(Math.atan2(dir.y,dir.horizontalDistance())),false);
    }
    private void takeUp(BlockPos at,UUID whom){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(3).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->level.getEntity(whom)!=null,180);
        client.waitTicks(23);
    }

    private void proof(){
        square("nine_dunes",15);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            for(int x=-9;x<=9;x++)for(int z=-6;z<=9;z++){
                level.setBlock(new BlockPos(x,167,z),Blocks.SANDSTONE.defaultBlockState(),2);
                level.setBlock(new BlockPos(x,168,z),Blocks.SAND.defaultBlockState(),2);
            }
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            move(new Vec3(.5,169,.5),new Vec3(.5,170,3.5));
            p.setItemInHand(MAIN_HAND,Postbag.icon(Keepsake.WHORL));
            check(!NumberNine.visitor(p),"borrowed rose counted");
            p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            wyrm=MonsterContent.SANDMAW_WYRM.create(level,EntitySpawnReason.COMMAND);
            // The hunt can stop outside UNDER when navigation reaches its
            // target node. Put the first footsteps on the actual rise line.
            wyrm.snapTo(.5,169,1.5);
            check(level.addFreshEntity(wyrm),"no Sandmaw");
            wyrm.setTarget(p);
            check(wyrm.burrowed() && !wyrm.hurtServer(level,level.damageSources().playerAttack(p),20),"unearned hit");
        });
        // A real hunt can take the full MAX_BURROW before the first tell.
        // Leave a target-acquisition interval, then require the tell itself.
        world.getServer().waitFor(s->wyrm.move()==SandmawRules.RUMBLE ||
            wyrm.tickCount>=SandmawRules.MAX_BURROW+40 || !wyrm.isAlive(),SandmawRules.MAX_BURROW+100);
        server(()->check(wyrm.move()==SandmawRules.RUMBLE && wyrm.burrowed(),
            "missing tell tick="+wyrm.tickCount+" move="+wyrm.move()+" hunter="+wyrm.position()+
            " target="+wyrm.getTarget()+" guest="+user().position()+" grounded="+user().onGround()));
        server(()->move(new Vec3(.5,169,-5.5),wyrm.position().add(0,1.6,0)));
        world.getServer().waitFor(s->!wyrm.burrowed(),75);
        server(()->{
            var p=user();
            move(wyrm.position().add(0,0,-2),wyrm.position().add(0,1.6,0));
            wyrm.setHealth(1);
            check(wyrm.hurtServer(level,level.damageSources().playerAttack(p),50) && !wyrm.isAlive(),"last hit");
            firstProof=Postbag.record(p);
            check(Keepsake.WHORL.earned(firstProof) && Postbag.held(Postbag.find(p))==Keepsake.WHORL,"no Dune Rose");
            check(map()==null,"unvisited quilt");
            p.setGameMode(GameType.SPECTATOR);
        });
    }

    private void patient(String name){
        meet(KETTI.name(),"nine_"+name,c->c.ward()==KETTI);
    }
    private void ask(){
        int x=WARD.getX(),z=WARD.getZ();
        street("number_nine",x-26,z-26,x+26,z+26);
        time(5800);
        loaded(x,0,z);
        // The camera is still a spectator. Check elapsed time since combat,
        // not player age or Knock.peaceful(), which excludes spectators.
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,145);
        server(()->ketti=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(WARD).inflate(30),
                c->c.ward()==KETTI).getFirst().getUUID());
        patient("door");
        pick(0);pick(1);
        server(()->{
            quilt=Quilt.read(user());
            check(quilt.done(Keepsake.WHORL) && quilt.turned(Keepsake.WHORL) && map()==null,"sewing alone");
        });
        pick(4);picture("nine_ask");
        pick(0);
        server(()->check(map().step()==Step.ASK && map().numeral(),"request"));
        leave();
        patient("change");
        pick(0);pick(0);
        server(()->{
            quilt=Quilt.read(user());
            check(!quilt.turned(Keepsake.WHORL) && map().numeral(),"rewrote first patch");
        });
        leave();
    }

    private Villager friend(){return (Villager)level.getEntity(writer);}
    private void desk(){
        takeUp(desk,writer);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var m=friend();
            check(m.isAlive() && RoadHand.look(m)==SURVEYOR,"clerk");
            for(int ring:new int[]{2,3,1})for(int j=0;j<12;j++){
                var a=m.position().add(Math.sin(j*Math.PI/6)*ring,0,Math.cos(j*Math.PI/6)*ring);
                var at=BlockPos.containing(a);
                var foot=new Vec3(a.x,RoadHand.feet(level,at),a.z);
                var box=p.getBoundingBox().move(foot.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                move(foot,m.position().add(0,1.16,0));
                if(!RoadCompany.near(p,m))continue;
                check(RoadReplies.freeToTalk(m,p),"clerk unavailable");
                check(FolkTalk.greet(p,m),"survey conversation");
                return;
            }
            throw new AssertionError("no stand near "+m.position());
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(3);
    }
    private void fit(){
        mount("nine_hut",new CartographerHutPiece(0,0,0,Direction.SOUTH),0);
        client.waitTicks(20);
        server(()->{
            desk=BlockPos.containing(pos(5,1,2));
            writer=level.getEntitiesOfClass(Villager.class,new AABB(desk).inflate(16),
                m->RoadHand.look(m)==SURVEYOR).getFirst().getUUID();
            var bag=user().getInventory();
            var vintage=new ItemStack(Items.COMPASS);
            vintage.set(DataComponents.CUSTOM_NAME,Component.literal("Heirloom"));
            bag.setItem(5,vintage);
            bag.setItem(6,new ItemStack(Items.COMPASS,2));
            bag.setItem(7,new ItemStack(Items.FEATHER));
        });
        desk();
        picture("nine_fit");
        pick(0);
        server(()->{
            check(map().step()==Step.FIELD && map().own(writer),"fit "+map());
            var bag=user().getInventory();
            check(bag.getItem(5).has(DataComponents.CUSTOM_NAME) && bag.getItem(6).getCount()==1,"wrong input");
            check(!NumberNineCompass.find(user(),map()).isEmpty(),"needle lost");
            check(!NumberNineCompass.matches(map().refit(2345),NumberNineCompass.find(user(),map())),"stale needle");
        });
        leave();
    }

    private void equip(){
        var bag=user().getInventory();
        for(int i=0;i<36;i++)if(NumberNineCompass.matches(map(),bag.getItem(i))){
            if(i!=4){
                var prior=bag.getItem(4);
                bag.setItem(4,bag.getItem(i));
                bag.setItem(i,prior);
            }
            bag.setSelectedSlot(4);
            return;
        }
        throw new AssertionError("missing survey needle");
    }
    private BlockHitResult sight(BlockPos at){
        return level.clip(new ClipContext(user().getEyePosition(),Vec3.atCenterOf(at),
            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,user()));
    }
    private void frame(BlockPos site,Sign sign){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        equip();
        check(NumberNineCompass.impression(level,site)==sign,"site "+site+" "+level.getBlockState(site));
        for(int ring:new int[]{2,3,1})for(var d:Direction.Plane.HORIZONTAL)for(int dy:new int[]{0,1,-1}){
            var at=site.relative(d,ring).offset(0,dy,0);
            var sim=Vec3.atBottomCenterOf(at);
            var box=p.getBoundingBox().move(sim.subtract(p.position()));
            if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
            move(sim,Vec3.atCenterOf(site));
            if(NumberNineCompass.reachable(p,sight(site)) && site.equals(sight(site).getBlockPos()))return;
        }
        throw new AssertionError("no clear face at "+site);
    }
    private void crouch(Runnable job){
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitTicks(6);
            server(()->{
                check(user().isSecondaryUseActive(),"need crouch");
                job.run();
            });
        }finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(11);
    }
    private void press(BlockPos at){
        var hit=sight(at);
        check(hit.getType()==HitResult.Type.BLOCK && at.equals(hit.getBlockPos()),"blocked "+hit);
        check(UseBlockCallback.EVENT.invoker().interact(user(),level,MAIN_HAND,hit)==InteractionResult.SUCCESS,"field use");
    }
    private void station(BlockPos at,Sign sign){
        server(()->frame(at,sign));
        client.runOnClient(mc->{mc.player.getInventory().setSelectedSlot(4);if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(10);
        server(()->{
            var diary=new ItemStack(Items.PAPER);
            diary.set(DataComponents.CUSTOM_NAME,Component.literal("An old account"));
            user().setItemInHand(OFF_HAND,diary);
        });
        crouch(()->{
            var state=map();
            press(at);
            check(state.equals(map()) && user().getOffhandItem().getCount()==1,"ate marked paper");
            user().setItemInHand(OFF_HAND,new ItemStack(Items.PAPER,2));
        });
        picture("nine_"+RoadTrip.id(sign));
        crouch(()->{
            press(at);
            press(at);
            check(user().getOffhandItem().getCount()==1 && (sign==Sign.TEMPLE?
                map().step()==Step.TRACE:map().copy().orElseThrow().equals(at)),"press "+map());
            check(NumberNineCompass.impression(level,at)==sign,"site was changed");
            user().setItemInHand(OFF_HAND,ItemStack.EMPTY);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void trace(){
        mount("nine_temple",new DuneTemplePiece(0,0,Direction.SOUTH),0,Blocks.SAND);
        view("gate",10,2.91,-5,10,2.68,2);
        step=BlockPos.containing(pos(8,1,2));
        station(step,Sign.TEMPLE);
    }

    private void nextDay(){
        world.getServer().runCommand("time add 24000");
        world.getServer().waitFor(s->level.getGameTime()-saved.tick()>=200,290);
    }
    private void ink(){
        desk();
        picture("nine_decision");
        pick(1);
        server(()->{
            saved=map();
            check(saved.step()==Step.DRY && !saved.lettered() && saved.door().orElseThrow().at().equals(step),"drawing");
        });
        leave();
        desk();
        server(()->check(map().equals(saved),"collected too soon"));
        leave();
        nextDay();
        desk();
        pick(0);
        server(()->check(map().step()==Step.SEALED && map().own(writer),"writer"));
        leave();
    }
    private void returnHome(){
        takeUp(WARD,ketti);
        patient("home");
        pick(4);pick(0);
        picture("nine_homecoming");
        server(()->{
            saved=map();
            check(map().step()==Step.READ && map().told()==-1 && !map().lettered(),"missing first reply");
            check(quilt.equals(Quilt.read(user())) && firstProof==Postbag.record(user()),"changed old history");
            check(Life.history(user()).memories().stream().anyMatch(a->a.subject().equals("nine.picture")),"forgot letter");
        });
        leave();
        desk();pick(0);
        server(()->check(map().told()==0,"clerk never learnt what happened"));
        leave();
        nextDay();
        takeUp(WARD,ketti);
        patient("again");
        pick(4);pick(0);
        picture("nine_sill");
        pick(0);
        server(()->check(map().requested().orElseThrow()==Sign.BELL,"corner"));
        pick(0);pick(0);
        server(()->check(map().requested().isEmpty(),"changed plans"));
        pick(0);pick(3);
        server(()->check(map().requested().orElseThrow()==Sign.HIVE,"actual invitation"));
        leave();
    }
    private void picturePost(){
        mount("nine_apiary",new ApiaryPiece(0,0,Direction.SOUTH),0);
        view("bees",9,5.5,-4,7,2,8);
        hive=BlockPos.containing(pos(6,2,8));
        server(()->frame(hive,Sign.HIVE));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(4));
        client.waitTicks(9);
        crouch(()->{
            check(user().getOffhandItem().isEmpty(),"free hand");
            press(hive);
            check(map().pin().orElseThrow().equals(hive) && map().copy().isEmpty(),"mark");
        });
        crouch(()->{
            var use=UseItemCallback.EVENT.invoker().interact(user(),level,MAIN_HAND);
            var to=user().getMainHandItem().get(DataComponents.LODESTONE_TRACKER);
            check(use==InteractionResult.SUCCESS && to.target().orElseThrow().pos().equals(map().hut().desk()),"turn");
        });
        station(hive,Sign.HIVE);
        takeUp(WARD,ketti);
        patient("return");
        pick(4);pick(0);
        picture("nine_hive");
        server(()->check(map().visits()==1 && map().told()==0 && map().requested().isEmpty(),"new picture"));
        leave();
        desk();
        pick(0);
        picture("nine_callback");
        server(()->{
            check(map().told()==1 && Life.history(friend()).memories().stream().anyMatch(
                a->a.subject().equals("nine.thanks.hive")),"wrong clerk callback");
            saved=map();
        });
        leave();
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            System.out.println("NUMBER NINE sandmaw, original patch, desk, temple, overnight, Ketti, apiary and return "+saved);
        });
    }
    @Override protected void record(){
        proof();
        ask();
        fit();
        trace();
        ink();
        returnHome();
        picturePost();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var game=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.WHORL),340);
            client.waitTicks(28);
            game.getServer().runOnServer(s->{
                level=s.overworld();
                check(saved.equals(map()) && quilt.equals(Quilt.read(user())),"survey reload "+map());
                check(NumberNineCompass.find(user(),saved).getCount()==1 && map().visits()==1,"lost or doubled compass");
                check(firstProof==Postbag.record(user()),"changed boss proof");
                check(friend()!=null && Life.history(friend()).memories().stream()
                    .anyMatch(a->a.subject().equals("nine.thanks.hive")),"lost friend on reload");
            });
        }
    }
}
