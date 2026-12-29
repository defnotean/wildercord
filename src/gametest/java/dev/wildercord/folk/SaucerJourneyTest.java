package dev.wildercord.folk;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.wildlife.ShrineCat;
import dev.wildercord.wildlife.ShrineCatRules;
import dev.wildercord.world.dungeons.CatSanctuaryPiece;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.oathhold.*;
import java.util.EnumMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerBook.Seat.*;
import static dev.wildercord.folk.SaucerBook.Step.*;
import static net.minecraft.world.InteractionHand.*;

/** Play one relay and one private meal. The second shard exercises
 * the other two movements. The player transfers between sets, with
 * scripted final hits, recipe supplies and real conversation presses.
 * All guardians are those spawned by the sanctuary, in their own rooms. */
public class SaucerJourneyTest extends CrewWalkTest {
    protected Seat sender(){return YUKI;}
    private Seat neighbour(){return sender().neighbour();}
    private final EnumMap<Seat,UUID> guardians=new EnumMap<>(Seat.class);
    private final EnumMap<Seat,UUID> patients=new EnumMap<>(Seat.class);
    private SaucerBook stored;
    private BlockPos kitchen,patch;
    private long proof;
    private Quilt quilt;
    private Vec3 rim;
    private ShrineCat cat(Seat seat){return (ShrineCat)level.getEntity(guardians.get(seat));}
    private Visit note(Seat seat){return SaucerTable.read(user()).at(seat);}
    private static WardFolk patient(Seat seat){
        return WardFolk.ALL.stream().filter(f->f.story()!=null && f.story().gift()==seat.gift).findFirst().orElseThrow();
    }
    private void move(Vec3 there,Vec3 to){
        var p=user();
        var v=to.subtract(there.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,there.x,there.y,there.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-v.x,v.z)),(float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())),false);
    }
    private void arrive(BlockPos at,UUID actor){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(2).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->actor==null?level.isLoaded(at):level.getEntity(actor)!=null,240);
        client.waitFor(mc->mc.level.hasChunkAt(at) && !mc.level.getBlockState(at.below()).isAir(),240);
        client.waitTicks(18);
    }
    private void sanctuary(){
        world.getServer().runCommand("difficulty peaceful");
        var building=new CatSanctuaryPiece(0,0,0,Direction.SOUTH);
        mount("saucer_"+sender().id(),building,CatSanctuaryPiece.F1);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            var cats=level.getEntitiesOfClass(ShrineCat.class,new AABB(building.getBoundingBox().getCenter()).inflate(46),
                c->c.getRole()==ShrineCatRules.ROLE_GUARDIAN);
            check(cats.size()==4,"guardians "+cats.size());
            for(var c:cats)guardians.put(Seat.forGift(Keepsake.from(c.variant().key)),c.getUUID());
            for(var seat:Seat.values()){
                var c=cat(seat);
                move(c.position().add(1.7,0,0),c.getEyePosition());
                check(!c.isNoAi() && !seat.gift.earned(Postbag.record(p)),"fresh "+seat);
                check(SaucerHost.kind(c,p,seat,c.blockPosition().east(),null)==null,"active trial "+seat);
                c.hurtServer(level,level.damageSources().playerAttack(p),c.getMaxHealth()*.85F);
                check(c.isAlive() && c.getRole()==ShrineCatRules.ROLE_CLEARED && seat.gift.earned(Postbag.record(p)),"yield "+seat);
            }
            proof=Postbag.record(p);
            var bag=p.getInventory();
            int ix=0;
            while(ix<36 && !bag.getItem(ix).is(Postbag.CASE))ix++;
            check(ix<36,"first satchel");
            p.setItemInHand(OFF_HAND,bag.removeItem(ix,1));
            for(var seat:Seat.values()){
                if(seat==ODIE)continue;
                var c=cat(seat);
                move(c.position().add(1.7,0,0),c.getEyePosition());
                p.setItemInHand(MAIN_HAND,new ItemStack(Items.SALMON));
                c.mobInteract(p,MAIN_HAND);
                check(c.isOwnedBy(p),"owned "+seat);
                check(SaucerHost.kind(c,p,seat,c.blockPosition().east(),null)==null,"not at rest");
                p.setShiftKeyDown(true);
                try{c.mobInteract(p,MAIN_HAND);}finally{p.setShiftKeyDown(false);}
                check(c.isLoafing() && c.isOrderedToSit(),"resting "+seat);
            }
            kitchen=building.localPosition(-9,CatSanctuaryPiece.F1+1,22);
            check(QuiltFire.floor(level,kitchen),"outside the gate "+kitchen);
            level.setBlock(kitchen.north(2),Blocks.CAMPFIRE.defaultBlockState(),2);
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private static BlockPos bed(Seat seat){
        return patient(seat).house().at(0,16).offset(0,169,0);
    }
    private void ward(Seat seat){
        var at=bed(seat);
        int x=at.getX(),z=at.getZ();
        street("saucer_"+seat.id(),x-26,z-26,x+26,z+26);
        time(4600);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,148);
        server(()->{
            for(var which:new Seat[]{sender(),neighbour()}){
                if(patient(which).house()==patient(seat).house())
                    patients.put(which,level.getEntitiesOfClass(OathholdCitizen.class,new AABB(at).inflate(30),
                        who->who.ward()==patient(which)).getFirst().getUUID());
            }
        });
    }
    private void ask(Seat who,String tag){
        arrive(bed(who),patients.get(who));
        var person=patient(who);
        meet(person.name(),"saucer_"+who.id()+"_"+tag,m->m.ward()==person);
    }
    private void invite(Seat seat){
        ask(seat,"cloth");
        pick(0);pick(seat==sender()?1:0);pick(4);
        pick(seat==sender()?0:1);
        picture("saucer_"+seat.id()+"_recipe");
        server(()->check(note(seat)==null,"preview left the choice open"));
        pick(0);
        server(()->check(note(seat).step()==ASKED && note(seat).second()==(seat!=sender())
            && note(seat).turned()==(seat==sender()),"chosen version "+note(seat)));
        leave();
    }

    private void shift(boolean pressed){client.runOnClient(mc->mc.options.keyShift.setDown(pressed));}
    private void aim(Vec3 point){
        client.runOnClient(mc->{
            var p=mc.player;
            var v=point.subtract(p.getEyePosition());
            p.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
            p.setXRot((float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())));
        });
        client.waitTicks(3);
    }
    private void stage(Seat seat,boolean cooking,int bowls){
        var mark=seat==KURO?40:42;
        var altar=new BlockPos(28,169+9*seat.ordinal(),mark);
        arrive(cooking?kitchen:altar,cooking?null:guardians.get(seat));
        world.getServer().waitFor(s->SaucerTray.frame(user())==null,80);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            p.setGameMode(GameType.SURVIVAL);
            if(cooking)patch=kitchen;
            else{
                var c=cat(seat);
                patch=c.blockPosition().east(2);
                check(c.isAlive() && (seat==ODIE || c.isLoafing()),"same cat at rest "+seat);
            }
            check(SaucerTray.floor(level,patch)>=0,"clear patch "+seat+" "+patch+" "+level.getBlockState(patch));
            rim=Vec3.atBottomCenterOf(patch).add(0,.17+SaucerTray.floor(level,patch),0);
            check(Postbag.carry(p,seat.gift.slot) && Postbag.held(p.getOffhandItem())==seat.gift,"selected attunement "+seat);
            bag.setSelectedSlot(7);
            bag.setItem(7,new ItemStack(Items.BOWL,bowls));
            if(!cooking)bag.setItem(21,new ItemStack(SaucerPantry.fee(seat),2));
            else{
                int i=23;
                for(var need:SaucerPantry.pack(seat,note(seat).second())){
                    Item item=BuiltInRegistries.ITEM.getValue(Identifier.parse(need.item()));
                    bag.setItem(i++,new ItemStack(item,need.count()));
                }
            }
            move(Vec3.atBottomCenterOf(patch).add(1.78,.105,seat==KURO?.68:0),rim);
            p.inventoryMenu.broadcastChanges();
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        shift(true);
        client.waitTicks(9);
        aim(rim);
    }
    private void placeBowl(){
        server(()->{
            var p=user();
            double h=SaucerTray.floor(level,patch);
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(patch).add(0,h,0),Direction.UP,h>0?patch:patch.below(),false);
            check(p.isSecondaryUseActive() && p.onGround() && !p.isSpectator(),"crouch "+p.position());
            check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit)==InteractionResult.SUCCESS,"tray callback");
        });
    }
    private void interrupt(Seat seat){
        server(()->user().getInventory().getItem(21).set(DataComponents.CUSTOM_NAME,Component.literal("A gift")));
        placeBowl();
        server(()->{
            check(SaucerTray.frame(user())==null && note(seat).step()==ASKED,"named keepsake stayed put");
            user().getInventory().setItem(21,new ItemStack(SaucerPantry.fee(seat),2));
        });
        client.waitTicks(26);
        placeBowl();
        server(()->check(SaucerTray.frame(user())!=null,"first tray"));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(6));
        client.waitTicks(6);
        server(()->check(SaucerTray.frame(user())==null && note(seat).step()==ASKED
            && user().getInventory().getItem(21).getCount()==2,"interrupted without payment"));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(26);
    }

    private void phase(Seat seat,int n){
        world.getServer().waitFor(s->{
            var f=SaucerTray.frame(user());
            check(f!=null && f.kind()==seat.ordinal(),"tray lost "+seat+" "+n+" at "+patch);
            return f.phase()>=n;
        },72);
    }
    private void make(Seat seat,boolean cook,int bowls){
        stage(seat,cook,bowls);
        String tag="saucer_"+seat.id()+"_"+(!cook?"visitor":bowls==2?"pair":"one");
        try{
            if(!cook && seat==sender())interrupt(seat);
            placeBowl();
            server(()->check(SaucerTray.frame(user())!=null,"no tray "+patch+" "+seat+" "+note(seat)
                    +" hands "+user().getMainHandItem()+" "+Postbag.held(user().getOffhandItem())));
            client.waitFor(mc->SaucerTray.frame(mc.player)!=null,48);
            client.waitTicks(9);
            picture(tag+"_before");
            switch(seat){
                case YUKI->phase(seat,1);
                case ODIE->{
                    aim(rim.add(0,0,.24));phase(seat,1);
                    aim(rim.add(0,0,-.24));phase(seat,2);
                    aim(rim);phase(seat,3);
                }
                case FREYA->{
                    shift(false);client.waitTicks(4);aim(rim);phase(seat,1);
                    shift(true);client.waitTicks(4);aim(rim);phase(seat,2);
                    shift(false);client.waitTicks(4);aim(rim);phase(seat,3);
                }
                case KURO->{
                    phase(seat,1);
                    client.runOnClient(mc->{
                        mc.player.setYRot(90);
                        mc.options.keyRight.setDown(true);
                    });
                    try{client.waitFor(mc->mc.player.getZ()<rim.z-.53,48);}
                    finally{client.runOnClient(mc->mc.options.keyRight.setDown(false));}
                    client.waitTicks(4);
                    aim(rim);phase(seat,2);
                }
            }
            picture(tag+"_ready");
            if(cook)aim(rim.add(0,2,0));
            else aim(world.getServer().computeOnServer(s->cat(seat).getEyePosition()));
            world.getServer().waitFor(s->{
                var f=SaucerTray.frame(user());
                check(f!=null,"tray packed "+seat);
                return f.end()>=0;
            },58);
            aim(rim);
            client.waitTicks(5);
            picture(tag+"_result");
            server(()->{
                var p=user();
                var v=note(seat);
                if(!cook){
                    check(v.step()==SEEN && v.met().orElseThrow().who().equals(Life.identity(cat(seat))),"meet "+v);
                    check(v.met().get().kind()==(seat==ODIE?Guest.GUARDIAN:Guest.OWN),"guest "+v);
                    var memory=Life.history(cat(seat)).last(Life.identity(p),LifeHistory.Event.SHARED);
                    check(memory!=null && memory.subject().equals("bedside."+seat.id()),"animal knows "+memory);
                    check(p.getInventory().getItem(21).getCount()==1 && p.getMainHandItem().getCount()==bowls,"material");
                }else{
                    check(v.cooked().orElseThrow().count()==bowls && p.getInventory().countItem(
                            SaucerPantry.dish(seat,v.second()))==bowls,"portions "+v);
                    check(p.getInventory().getItem(23).isEmpty(),"paid");
                }
                check(proof==Postbag.record(user()) && quilt.equals(Quilt.read(user())),"prior receipts and cloth");
            });
        }finally{
            shift(false);
            client.runOnClient(mc->mc.options.keyRight.setDown(false));
        }
    }

    private void learn(Seat seat){
        ask(seat,"return");pick(4);pick(0);
        picture("saucer_"+seat.id()+"_guest");
        server(()->check(note(seat).step()==TAUGHT,"teach "+seat));
        leave();
    }
    private void privatePlate(){
        var seat=neighbour();
        ask(seat,"own");
        pick(4);pick(0);pick(0);
        picture("saucer_"+seat.id()+"_quiet");
        server(()->{
            var v=note(seat);
            check(v.step()==TWO && v.privateMeal() && note(sender()).step()==TAUGHT,"only the host "+v);
            check(user().getInventory().countItem(SaucerPantry.dish(seat,v.second()))==0,"one portion");
        });
        leave();
    }
    private void letter(){
        Seat a=sender(),b=neighbour();
        ask(a,"permission");pick(4);pick(1);
        server(()->check(note(a).step()==TAUGHT && !note(a).privateMeal(),"permission preview"));
        picture("saucer_"+a.id()+"_permit");pick(0);
        server(()->check(note(a).step()==CARRY,"permission recorded"));
        leave();
        ask(b,"heard");pick(5);pick(0);
        picture("saucer_"+b.id()+"_answer");
        server(()->{
            var v=note(a);
            check(v.step()==REPLY && v.answer().get().equals(note(b).host()) && note(b).privateMeal(),"correct recipient");
            var m=Life.history((Mob)level.getEntity(patients.get(b))).last(v.host(),LifeHistory.Event.GIFT);
            check(m!=null && m.witness().equals(Life.identity(user())),"messenger "+m);
            check(user().getInventory().countItem(SaucerPantry.dish(a,v.second()))==0,"single gift");
        });
        leave();
        ask(a,"reply");pick(4);pick(0);
        server(()->check(note(a).step()==TWO && !note(a).privateMeal(),"reply returned"));
        leave();
    }
    private void later(){
        var finish=world.getServer().computeOnServer(s->level.getGameTime()+1201);
        world.getServer().runCommand("time add 24000");
        world.getServer().runCommand("tick sprint 1203t");
        try{world.getServer().waitFor(s->level.getGameTime()>=finish,1360);}
        finally{world.getServer().runCommand("tick sprint stop");}
        make(sender(),true,2);
        ask(sender(),"remember");pick(4);
        picture("saucer_"+sender().id()+"_later");
        pick(0);
        server(()->{
            stored=SaucerTable.read(user());
            check(note(sender()).cooked().get().told() && note(sender()).cooked().get().count()==2,"report");
            System.out.println("SAUCER "+sender()+" and "+neighbour()+" witnessed, private, carried, answered, cooked twice "+stored);
        });
        leave();
    }
    @Override protected void record(){
        sanctuary();
        ward(sender());
        if(patient(sender()).house()!=patient(neighbour()).house())ward(neighbour());
        invite(sender());
        invite(neighbour());
        server(()->quilt=Quilt.read(user()));
        make(sender(),false,1);
        make(neighbour(),false,1);
        learn(sender());
        learn(neighbour());
        make(sender(),true,1);
        make(neighbour(),true,1);
        privatePlate();
        letter();
        later();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(sender().gift),340);
            client.waitTicks(32);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(stored.equals(SaucerTable.read(user())),"both letters");
                check(Quilt.read(user()).equals(quilt) && Postbag.record(user())==proof,"other proofs");
                check(SaucerTray.frame(user())==null && user().getInventory().countItem(
                        SaucerPantry.dish(sender(),false))==2,"no ghost tray or extra food");
            });
        }
    }
}
