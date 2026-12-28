package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.cooking.Meals;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.cooking.SchoolDish.EMBER;
import static java.lang.Math.*;

/** Take an actual order to Ember. Put two practising pupils one pace
 * apart at a clear spot on the school floor. Supply eight story points
 * after a stranger is refused. Do not assign a friend or a reply. */
public final class SecondHelpingTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 56;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?43:8;}
    private final StreetCook seller=StreetCook.serving(GuildSquare.get(15),EMBER);
    private final StreetCook returnTo=StreetCook.serving(GuildSquare.get(16),EMBER);
    private int count(){return user().getInventory().countItem(Meals.STREET.get(EMBER));}
    private UUID host,guest;
    private String name;
    private int affection,reply,skill;
    private Vec3 centre;
    private int dx,dz;
    private SecondHelping memory;
    private SectMember pupil(UUID id){return (SectMember)level.getEntity(id);}
    private void meet(StreetCook f,String label){
        int x=f.counterX(),z=f.counterZ(),s=f.side();
        view("approach_"+label,x,3.333,z+5*s,x,3.684,z);
        loaded(x,2,z);
        meet(f.name(),label,c->c.kitchen()==f);
    }
    private void out(){
        street("two",-608,-462,-483,-305,true);
        time(2181);
        meet(seller,"brazier");
        pick(0);
        picture("story");
        pick(1);
        picture("paper");
        leave();
        server(()->{
            var b=SecondHelping.read(user());
            check(count()==2 && b.source(EMBER)==seller && b.second(EMBER) && !b.answer(EMBER),"two portions in paper");
            check(CourtMap.read(user()).palace().orElseThrow().equals(new BlockPos(0,169,0)),"home town");
            check(KitchenMap.friend(user(),0)==null,"a free portion must not give away a school");
        });
        meet(returnTo,"elsewhere");
        pick(0);picture("directions");leave();
        server(()->check(count()==2 && SecondHelping.read(user()).completed()==0,"no duplicate at another shop"));
    }
    private boolean space(Vec3 v,SectMember actor){
        var area=actor.getBoundingBox().move(v.subtract(actor.position()));
        return level.noCollision(actor,area) && !level.noCollision(actor,area.move(0,-.123,0)) &&
            !level.containsAnyLiquid(area);
    }
    private void closePair(BlockPos gate){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        var bag=p.getInventory();
        int slot=0;
        while(slot<36 && !bag.getItem(slot).is(Meals.STREET.get(EMBER)))slot++;
        check(slot<36,"where are the skewers?");
        if(slot>8){
            check(bag.getItem(0).isEmpty(),"first slot");
            bag.setItem(0,bag.removeItem(slot,2));
            slot=0;
        }
        bag.setSelectedSlot(slot);
        var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(77,23,77),
            a->a.address()==gate.asLong() && a.isAlive() && a.duty()==SectDuty.DRILL &&
                a.matchStart()==0 && !a.inCircle() && a.food()<19 && a.speechEnd()<=level.getGameTime() &&
                !a.life().ateRecently(level.getGameTime()));
        for(var a:group)for(var side:Direction.Plane.HORIZONTAL){
            int u=side.getStepX(),v=side.getStepZ();
            var beside=a.position().add(2.41*u,0,2.41*v);
            if(!space(beside,a))continue;
            var middle=a.position().lerp(beside,.5);
            for(int sign:new int[]{-1,1}){
                var eye=middle.add(v*sign*3.256,0,-u*sign*3.256);
                var box=p.getBoundingBox().move(eye.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.124,0)))continue;
                p.teleportTo(level,eye.x,eye.y,eye.z,Set.of(),side.getClockWise().toYRot(),3,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                var b=group.stream().filter(other->other!=a).min(java.util.Comparator.comparingDouble(other->
                    other.distanceToSqr(beside))).orElse(null);
                if(b==null)continue;
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(count()==2 && a.plate()==0 && !SecondHelping.read(p).answer(EMBER),"stranger refusal");
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                if(!a.readyForSnack(p))continue;
                b.snapTo(beside.x,beside.y,beside.z,side.getOpposite().toYRot(),0);
                b.setDeltaMovement(Vec3.ZERO);
                if(!a.hasLineOfSight(b) || !p.hasLineOfSight(b))continue;
                var dining=level.getEntitiesOfClass(SectMember.class,a.getBoundingBox().inflate(5));
                var food=new java.util.HashMap<UUID,Integer>();
                var known=new java.util.HashMap<UUID,Integer>();
                var theirs=new java.util.HashMap<UUID,Integer>();
                for(var other:dining){
                    food.put(other.getUUID(),other.food());
                    known.put(other.getUUID(),a.friends().affinity(other.person()));
                    theirs.put(other.getUUID(),other.friends().affinity(a.person()));
                }
                CourtMap.visit(p,a);
                var diner=KitchenMap.friend(p,0);
                check(diner!=null && diner.here(a),"spoke to a new friend");
                pointToLunch();
                check(LanternRegister.guide(p)!=null && LanternRegister.guide(p).at().equals(a.blockPosition()),"school mark follows a loaded friend");
                int before=a.strength();
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(a.plate()!=0 && count()==1 && !SharedPlate.other(a.plate()),"join us "+a.person()+" "+a.duty()+" "+p.getMainHandItem());
                var peers=dining.stream().filter(other->other!=a && other.plate()!=0).toList();
                check(peers.size()==1 && SharedPlate.other(peers.getFirst().plate()),"only one friend "+peers);
                b=peers.getFirst();
                host=a.getUUID();guest=b.getUUID();skill=a.strength();
                check(skill==before+1 && a.food()==min(20,food.get(host)+5) && b.food()==min(20,food.get(guest)+5),"nutrition and growth");
                affection=a.friends().affinity(b.person());reply=b.friends().affinity(a.person());
                check(affection==min(100,known.get(guest)+3) && reply==min(100,theirs.get(guest)+3),"each other's memory");
                check(Friendship.of(p,a).affinity()==13 && Friendship.of(p,a).shared(Friendship.Part.KITCHEN),"friendship");
                var page=SecondHelping.read(p);
                name=page.pupil(EMBER);
                check(page.answer(EMBER) && !page.returned(EMBER) && name.equals(a.person().nameIn(a.campus())),"named reply");
                check(a.words().getString().contains("paper bird"),a.words().getString());
                b.mobInteract(p,InteractionHand.MAIN_HAND);
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(count()==1,"second bite was charged");
                // Clear only the transient refusal from the deliberate
                // second attempt. Both overhead remarks stay visible.
                p.sendOverlayMessage(Component.empty());
                pointToLunch();
                var at=LanternRegister.guide(p).at();
                check(StreetCook.people().stream().anyMatch(f->f.dish()==EMBER && at.equals(
                    new BlockPos(f.counterX(),171,f.counterZ()+f.side()))),"carry the answer back into town "+at);
                level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer register clear");
                p.setGameMode(GameType.SPECTATOR);
                centre=a.position().lerp(b.position(),.5);
                var forward=b.position().subtract(a.position()).normalize();
                dx=(int)round(-forward.z)*sign;
                dz=(int)round(forward.x)*sign;
                System.out.println("SECOND HELPING "+name+" and "+b.person().nameIn(b.campus())+" at "+centre+
                    " food "+food.get(host)+"/"+food.get(guest)+" -> "+a.food()+"/"+b.food()+" trust "+affection+"/"+reply+
                    " strength "+before+" -> "+skill+" "+a.words().getString());
                return;
            }
        }
        throw new AssertionError("No free pair in the drill yard from "+group.size());
    }

    private void pointToLunch(){
        level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),"adventurer register map supper 1");
    }

    private void school(){
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        server(()->{
            user().teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),420);
        client.waitTicks(73);
        server(()->closePair(gate));
        double x=centre.x-.5,y=centre.y-169,z=centre.z-.5;
        client.waitTicks(4);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{roll("lunch",107,(j,t)->{
            double a=j/106.;
            double r=4.113-.421*sin(a*PI);
            double slide=.92*(1-2*a);
            angle(t,x-r*dx+dz*slide,y+1.566+.289*a,z-r*dz-dx*slide,x,y+1.506,z);
            if(j==44)check(pupil(host).plate()!=0 && pupil(guest).plate()!=0,"interrupted meal");
            if(j==75)check(pupil(guest).speechEnd()>t,"no answer from friend");
        });}finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        client.waitTicks(21);
        server(()->{
            check(pupil(host).plate()==0 && pupil(guest).plate()==0,"meal release");
            check(pupil(host).duty()!=SectDuty.EAT && pupil(guest).duty()!=SectDuty.EAT,"back to lessons");
            check(SecondHelping.read(user()).answer(EMBER) && count()==1,"ride home");
        });
        picture("after_lunch");
    }
    private void home(){
        meet(returnTo,"message");
        pick(1);picture("reply");
        leave();
        server(()->check(!SecondHelping.read(user()).returned(EMBER) && count()==1,"read reply before handing over"));
        meet(returnTo,"news");
        pick(0);picture("hearth");
        leave();
        server(()->{
            memory=SecondHelping.read(user());
            check(memory.completed()==1 && memory.returned(EMBER) && count()==4 && user().totalExperience==45,"first payment");
            var named=new ItemStack(Items.COOKED_CHICKEN);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("For a friend"));
            user().getInventory().setItem(34,named);
        });
        meet(seller,"recognition");
        pick(1);picture("price");
        pick(0);picture("declined");
        leave();
        server(()->{
            var bag=user().getInventory();
            check(count()==4 && bag.getItem(34).has(DataComponents.CUSTOM_NAME),"named supplies");
            bag.setItem(35,new ItemStack(Items.COOKED_CHICKEN));
        });
        meet(seller,"refill");
        pick(1);pick(0);
        picture("trade");leave();
        view("bells",seller.counterX(),5.726,seller.counterZ()+6.841,seller.counterX(),7.177,seller.counterZ()+1.1);
        server(this::verifyBag);
    }
    private void verifyBag(){
        var bag=user().getInventory();
        check(count()==7 && bag.getItem(34).has(DataComponents.CUSTOM_NAME) && bag.getItem(35).isEmpty(),"plain chicken");
        check(memory.equals(SecondHelping.read(user())) && user().totalExperience==45 && memory.pupil(EMBER).equals(name),
            "recipe, message and experience");
    }
    @Override protected void record(){
        out();
        school();
        home();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && SecondHelping.read(mc.player).returned(EMBER),450);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                verifyBag();
                user().teleportTo(level,centre.x,centre.y+4,centre.z,Set.of(),0,60,false);
            });
            next.getServer().waitFor(s->pupil(host)!=null && pupil(guest)!=null,350);
            next.getServer().runOnServer(s->{
                var a=pupil(host);var b=pupil(guest);
                check(a.plate()==0 && b.plate()==0 && a.strength()>=skill,"saved school");
                check(KitchenMap.friend(user(),0).here(a),"saved friend for Ember");
                check(Friendship.of(user(),a).affinity()==13 && a.friends().affinity(b.person())==affection &&
                    b.friends().affinity(a.person())==reply,"remembered one another");
                System.out.println("SECOND HELPING saved "+name+" 7 portions, 45 experience, one recipe, friendship 13");
            });
        }
    }
}
