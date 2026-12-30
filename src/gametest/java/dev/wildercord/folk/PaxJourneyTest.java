package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.monster.GiantRules;
import dev.wildercord.monster.Giants;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.mine.CollapsedDelvePiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.PaxLedger.Kind;
import static dev.wildercord.folk.PaxLedger.Kind.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.DELVER;
import static dev.wildercord.folk.RoadTrip.Leg.*;
import static net.minecraft.world.InteractionHand.*;

/** Only the final blows are part of this check. The player transfers
 * between the rendered ward and a real delve with a shored-up passage.
 * The Delver walks to and from the visit sites without camera tricks. */
public final class PaxJourneyTest extends CrewWalkTest {
    private static final WardFolk PAX=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==Keepsake.BOOT).findFirst().orElseThrow();
    private static final BlockPos BED=PAX.house().at(0,16).offset(0,169,0);
    private UUID pax,helper;
    private BlockPos mine,fire;
    private PaxLedger stored;
    private Quilt quilt;
    private int pocket;
    private long proofs;
    private boolean reached;
    private PaxLedger state(){return PaxSteps.read(user());}
    private Villager worker(){return (Villager)level.getEntity(helper);}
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


    private void win(GiantRules.Kind kind,double x,boolean inactive){
        var p=user();
        var giant=Giants.make(level,kind,new Vec3(x,169,6.5),GiantRules.THREAT_MIN,true);
        check(giant!=null && Giants.is(giant),"no giant "+kind);
        giant.setNoAi(inactive);
        giant.setHealth(1);
        check(giant.hurtServer(level,level.damageSources().playerAttack(p),500) && !giant.isAlive(),"hit "+kind);
    }
    private void footprints(){
        square("pax_wood",16);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            var p=user();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
            move(new Vec3(.5,169,0),new Vec3(.5,170,6));
            win(GiantRules.Kind.COLOSSUS,-11.5,true);
            check(!PaxSteps.earned(p) && state().tracks().isEmpty(),"inactive giant");
            win(GiantRules.Kind.ELDER,-6.5,false);
            check(PaxSteps.earned(p) && Postbag.held(Postbag.find(p))==Keepsake.BOOT,"shared receipt");
            proofs=Postbag.record(p);
            var first=state().track(ROOT).orElseThrow();
            win(GiantRules.Kind.MATRIARCH,.5,false);
            win(GiantRules.Kind.COLOSSUS,6.5,false);
            win(GiantRules.Kind.ELDER,12.5,false);
            check(proofs==Postbag.record(p) && state().tracks().size()==3 && state().track(HEEL).isEmpty()
                && first.equals(state().track(ROOT).orElseThrow()) && state().mask()==0,"distinct tracks");
            p.setGameMode(GameType.SPECTATOR);
        });
        world.getServer().runCommand("difficulty peaceful");
    }
    private void ward(){
        int x=BED.getX(),z=BED.getZ();
        street("old_shoe",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->pax=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(BED).inflate(30),
            c->c.ward()==PAX).getFirst().getUUID());
    }
    private void wake(String name){
        returnTo(BED,pax);
        meet(PAX.name(),"pax_"+name,c->c.ward()==PAX);
    }
    private void commission(Kind kind){
        wake("door_"+kind.id());
        pick(0);pick(kind==FROST?1:0);
        pick(4);
        pick(0);
        picture("pax_order_"+kind.id());
        pick(0);
        server(()->{
            quilt=Quilt.read(user());
            var job=state().job().orElseThrow();
            check(job.kind()==kind && job.silver()==(kind==FROST) && !job.ready(),"commission "+job);
            check(quilt.done(Keepsake.BOOT) && Postbag.record(user())==proofs,"quilt ownership");
        });
        leave();
    }
    private void delve(){
        mount("pax_delve",new CollapsedDelvePiece(0,0,0,Direction.SOUTH),14);
        // An immediate visit can cross several hundred chunks. Wait for the
        // placed villager to join the entity index before asking for a name.
        world.getServer().waitFor(s->{
            var pocket=BlockPos.containing(pos(8,4,23));
            return !level.getEntitiesOfClass(Villager.class,new AABB(pocket).inflate(7),
                    a->RoadHand.look(a)==DELVER).isEmpty();
        },160);
        // Supply the safe passage a visitor would first have to excavate.
        server(()->{
            mine=BlockPos.containing(pos(8,4,23));
            var people=level.getEntitiesOfClass(Villager.class,new AABB(mine).inflate(7),
                a->RoadHand.look(a)==DELVER);
            check(people.size()==1,"Delver");
            helper=people.getFirst().getUUID();
            for(int z=19;z<=21;z++)for(int x=7;x<=9;x++){
                level.setBlock(BlockPos.containing(pos(x,7,z)),Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),2);
                for(int y=6;y>=4;y--){
                    var at=BlockPos.containing(pos(x,y,z));
                    if(level.getBlockState(at).is(Blocks.GRAVEL))level.setBlock(at,Blocks.AIR.defaultBlockState(),2);
                }
            }
            var table=BlockPos.containing(pos(10,4,22));
            check(level.getBlockState(table).isAir(),"table space "+level.getBlockState(table));
            level.setBlock(table,Blocks.CRAFTING_TABLE.defaultBlockState(),3);
            fire=BlockPos.containing(pos(-6,15,14));
        });
        client.waitTicks(12);
    }
    private void face(Villager m){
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

    private void talk(boolean here){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var miner=worker();
            check(miner!=null && !miner.isNoAi() && RoadHand.look(miner)==DELVER,"worker");
            face(miner);
            check(here?trip(miner).leg()==HERE:RoadReplies.freeToTalk(miner,p),"available "+trip(miner));
            check(FolkTalk.greet(p,miner),"visit");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(here?2:3);
    }
    private void follow(boolean home){
        reached=false;
        for(int i=0;i<162 && !reached;i++){
            server(()->{
                var miner=worker();
                var a=trip(miner);
                check(home || a!=null && a.leg()!=BACK,"left early "+a+" at "+miner.position());
                reached=home?a==null:a.leg()==HERE;
                if(user().distanceToSqr(miner)>10 || !user().hasLineOfSight(miner))face(miner);
            });
            if(!reached)client.waitTicks(4);
        }
        server(()->check(reached,"route through the fall "+worker().position()+" "+trip(worker())));
    }
    private void help(Kind kind){
        returnTo(mine,helper);
        server(()->{
            var bag=user().getInventory();
            bag.setItem(7,new ItemStack(Items.FEATHER));
            bag.setSelectedSlot(7);
            if(kind==CINDER){
                bag.setItem(14,new ItemStack(Items.COBBLESTONE,3));
                bag.setItem(15,new ItemStack(Items.STICK,2));
            }else if(kind==FROST){
                bag.setItem(14,new ItemStack(Items.APPLE));
                bag.setItem(15,new ItemStack(Items.BREAD));
            }
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(6);
        talk(false);
        if(kind==ROOT){
            pick(2);picture("pax_broken_spoon");pick(0);
        }
        pick(kind==CINDER?1:0);
        server(()->{
            var a=trip(worker());
            check(a!=null && a.activity()==kind.act && a.quiet()==(kind==CINDER),
                "visit "+kind+" "+worker().position()+" "+a);
        });
        closePage();
        follow(false);
        talk(true);
        if(kind==ROOT){
            pick(0);pick(0);pick(0);
        }else pick(0);
        closePage();
        if(kind!=ROOT){
            client.waitTicks(26);
            server(()->check(!state().job().orElseThrow().ready(),"credited before meal or work"));
            picture("pax_visit_"+kind.id());
        }
        follow(true);
        server(()->{
            var order=state().job().orElseThrow();
            check(order.ready() && order.visitor().orElseThrow().worker().equals(Life.identity(worker())),"signature");
            var bag=user().getInventory();
            if(kind!=ROOT)check(bag.getItem(14).isEmpty() && bag.getItem(15).isEmpty(),"ingredients");
            if(kind==CINDER)check(RoadCraft.forHand(DELVER).recognizes(bag,DELVER,
                RoadCompany.name(worker(),DELVER),user().getGameProfile().name()),"kept pick");
            check(!booked(user()) && !worker().getOffers().isEmpty(),"ordinary merchant");
            user().setGameMode(GameType.SPECTATOR);
        });
    }

    private boolean reward(Kind type){
        var key=switch(type){
            case ROOT -> Enchantments.UNBREAKING;
            case CINDER -> Enchantments.FIRE_PROTECTION;
            case FROST -> Enchantments.FROST_WALKER;
            case HEEL -> Enchantments.FEATHER_FALLING;
        };
        var enchant=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        int copies=0;
        for(var stack:user().getInventory().getNonEquipmentItems()){
            if(!stack.is(Items.ENCHANTED_BOOK))continue;
            var book=stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY);
            if(book.getLevel(enchant)==enchant.value().getMaxLevel())copies+=stack.getCount();
        }
        return copies==1;
    }
    private void stitch(Kind kind){
        wake("return_"+kind.id());
        pick(4);
        server(()->{
            var gift=new ItemStack(PaxSteps.need(kind));
            gift.set(DataComponents.CUSTOM_NAME,Component.literal("Family stock"));
            user().getInventory().setItem(26,gift);
        });
        pick(0);
        server(()->{
            check(state().track(kind).orElseThrow().open() && !reward(kind),"spent a keepsake");
            user().getInventory().setItem(22+kind.ordinal(),new ItemStack(PaxSteps.need(kind)));
        });
        pick(0);pick(0);
        picture("pax_stitch_"+kind.id());
        server(()->{
            check(state().job().isEmpty() && !state().track(kind).orElseThrow().open(),"unfinished room");
            check(user().getInventory().getItem(26).has(DataComponents.CUSTOM_NAME) && reward(kind),"book "+kind);
            check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"other history");
            stored=state();
        });
        leave();
    }
    private void equip(net.minecraft.world.item.Item item){
        var bag=user().getInventory();
        for(int i=0;i<36;i++)if(bag.getItem(i).is(item)){
            if(i>=9){
                var old=bag.getItem(4);
                bag.setItem(4,bag.getItem(i));
                bag.setItem(i,old);
                i=4;
            }
            pocket=i;
            bag.setSelectedSlot(i);
            return;
        }
        throw new AssertionError("missing "+item);
    }
    private void use(BlockPos tile){
        var hit=new BlockHitResult(Vec3.atCenterOf(tile).add(0,.47,0),Direction.UP,tile,false);
        var result=user().getMainHandItem().useOn(new UseOnContext(user(),MAIN_HAND,hit));
        check(result.consumesAction(),"use failed "+tile+" "+result);
    }

    private void scene(){
        returnTo(mine,helper);
        server(()->{
            var p=user();
            check(state().mask()==14 && state().silver()==FROST.bit && state().quiet()==CINDER.bit,"motifs");
            check(QuiltFire.floor(level,fire),"camp ground "+fire);
            p.setGameMode(GameType.SURVIVAL);
            move(Vec3.atBottomCenterOf(fire.south(2)),Vec3.atCenterOf(fire).add(-.43,-.16,0));
            equip(Items.CAMPFIRE);
            use(fire.below());
            equip(Postbag.CASE);
            use(fire);
            check(QuiltFire.at(p)!=null && PaxNest.frame(p)!=null,"occupied boot");
            var armour=new ItemStack(Items.IRON_BOOTS);
            armour.setDamageValue(33);
            p.setItemSlot(EquipmentSlot.FEET,armour);
            var offer=new ItemStack(Items.WHEAT_SEEDS,3);
            offer.set(DataComponents.CUSTOM_NAME,Component.literal("Seed stock"));
            // Keep the satchel and its active power in the pack.
            var bag=p.getInventory();
            pocket=0;
            while(pocket<9 && !bag.getItem(pocket).isEmpty())pocket++;
            check(pocket<9,"seed slot");
            bag.setItem(pocket,offer);
            bag.setSelectedSlot(pocket);
            p.setItemInHand(OFF_HAND,new ItemStack(Items.DIAMOND_PICKAXE));
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(pocket));
        client.waitFor(mc->PaxNest.frame(mc.player)!=null,100);
        client.waitTicks(74);
        picture("pax_boot");
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(6);
            server(()->{
                var p=user();
                check(p.isSecondaryUseActive(),"crouch");
                feed();
                check(p.getMainHandItem().getCount()==3 && stored.equals(state()),"named seed spent");
                p.setItemInHand(MAIN_HAND,new ItemStack(Items.WHEAT_SEEDS,3));
                feed();
                check(p.getMainHandItem().getCount()==3 && stored.equals(state()),"wrong equipment");
                var boots=new ItemStack(Items.DIAMOND_BOOTS);
                boots.set(DataComponents.CUSTOM_NAME,Component.literal("Flood shoes"));
                boots.setDamageValue(332);
                int fix=state().repair(boots.getMaxDamage(),boots.getDamageValue());
                p.setItemInHand(OFF_HAND,boots);
                feed();
                feed();
                check(state().last().orElseThrow().repair()==fix && p.getMainHandItem().getCount()==2
                    && boots.getDamageValue()==332-fix && boots.has(DataComponents.CUSTOM_NAME),"repair");
                check(p.getItemBySlot(EquipmentSlot.FEET).getDamageValue()==33,"changed worn shoes");
                check(Postbag.held(Postbag.find(p))==Keepsake.BOOT,"lost satchel");
            });
            client.waitTicks(32);
            picture("pax_seed");
        }finally{keys.releaseKey(o->o.keyShift);}
        server(()->{
            var p=user();
            var bag=p.getInventory();
            bag.setItem(28,p.getOffhandItem());
            p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->PaxNest.frame(mc.player)==null,64);
    }
    private void feed(){
        var p=user();
        var ray=level.clip(new ClipContext(p.getEyePosition(),Vec3.atBottomCenterOf(fire).add(0,.21,0),
            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
        check(ray.getType()==HitResult.Type.BLOCK && ray.getBlockPos().equals(fire),"blocked "+ray);
        check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,ray)==InteractionResult.SUCCESS,"offer");
    }
    private void news(){
        world.getServer().runCommand("time add 48000");
        wake("supper");
        pick(4);pick(0);pick(0);
        picture("pax_memory");
        server(()->{
            check(state().last().orElseThrow().read(),"unread camp story");
            for(var t:state().tracks())check(!t.hand().orElseThrow().heard(),"Delver somehow knew");
        });
        leave();
        returnTo(mine,helper);
        server(()->user().getInventory().setSelectedSlot(7));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(3);
        talk(false);
        for(int i=0;i<3;i++){
            pick(0);
            if(i<2)pick(0);
        }
        picture("pax_delver");
        closePage();
        server(()->{
            stored=state();
            for(var track:stored.tracks())check(track.hand().orElseThrow().heard(),"news "+track);
            check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"changed old story");
            System.out.println("PAX 3 giants, Delver walk, shared picnic, actual pick, 3 books, invitation, mending "+stored);
        });
    }
    @Override protected void record(){
        footprints();
        ward();
        for(var type:new Kind[]{ROOT,FROST,CINDER}){
            commission(type);
            if(type==ROOT)delve();
            help(type);
            stitch(type);
        }
        scene();
        news();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.BOOT),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(state().equals(stored) && PaxNest.frame(user())==null,"house reload");
                check(worker()!=null && Life.history(worker()).memories().stream()
                    .anyMatch(a->a.subject().startsWith("pax.thanks.")),"clerk forgot");
                check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"lost gift");
                for(var type:new Kind[]{ROOT,FROST,CINDER})check(reward(type),"lost book "+type);
            });
        }
    }
}
