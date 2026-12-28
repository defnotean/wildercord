package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.pet.*;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionResult.SUCCESS;

/** Kitty first, the other carving, and the road to Ember. Use a test
 * bell in creative and eight points for knowing one real pupil.
 * All inventory, walking, feeding and the return are in survival. */
public final class SecondBellTest extends RopeDogsTest {
    @Override protected int carving(){return FiveCalls.BOY;}
    @Override protected boolean early(){return true;}
    private UUID pupil;
    private int food,xp;
    private Vec3 first;

    private SectMember atSchool(){return (SectMember)level.getEntity(pupil);}
    private RuskHound dog(){return RuskBond.live(user());}
    private void pair(BlockPos gate){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        var students=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(77,23,77),
            m->m.address()==gate.asLong() && m.isAlive() && m.duty()==SectDuty.DRILL &&
                m.food()<=15 && !m.life().ateRecently(level.getGameTime()));
        for(var m:students){
            check(!m.wantsBread(p),"a stranger");
            var before=Friendship.of(p,m);
            Friendship.write(p,before.share(Friendship.Part.STORY,8,Friendship.day(m),0));
            if(m.wantsBread(p))for(int length=11;length>=7;length--){
                double y=Math.rint(m.getY());
                for(int j=0;j<16;j++){
                    double angle=j*Math.PI/8;
                    double u=Math.sin(angle),v=-Math.cos(angle);
                    var q=new Vec3(m.getX()+length*u,y,m.getZ()+length*v);
                    boolean clear=true;
                    for(int i=2;i<=length;i++){
                        var a=q.add((i-length)*u,0,(i-length)*v);
                        var box=p.getBoundingBox().move(a.subtract(p.position()));
                        if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.134,0))
                            || level.containsAnyLiquid(box)){clear=false;break;}
                    }
                    if(!clear)continue;
                    p.teleportTo(level,q.x,q.y,q.z,Set.of(),(float)Math.toDegrees(angle),12,false);
                    p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                    if(!p.hasLineOfSight(m))continue;
                    pupil=m.getUUID();
                    food=m.food();
                    xp=p.totalExperience;
                    System.out.println("ROPE lunch for "+m.getName().getString()+" food "+food+
                        " at "+m.position()+" from "+p.position());
                    p.setGameMode(GameType.CREATIVE);
                    p.setItemInHand(MAIN_HAND,new ItemStack(RuskBell.BELL));
                    check(RuskBell.BELL.use(level,p,MAIN_HAND)==SUCCESS && dog()!=null,"bell");
                    p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
                    p.setGameMode(GameType.SURVIVAL);
                    return;
                }
            }
            Friendship.write(p,before);
        }
        throw new AssertionError("no clear line on court, students "+students.size());
    }
    private void offer(ItemStack stack,boolean moving){
        var p=user();
        p.setItemInHand(MAIN_HAND,stack);
        check(dog().mobInteract(p,MAIN_HAND)==SUCCESS && dog().delivering()==moving,
            "offer "+stack+" to "+dog().position()+" near "+atSchool().position()+" available "+atSchool().wantsBread(p));
    }
    @Override protected void onRoad(){
        time(2181);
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
        server(()->pair(gate));
        client.waitTicks(15);
        server(()->{
            var other=FakePlayer.get(level);
            other.setGameMode(GameType.SURVIVAL);
            other.snapTo(user().position(),180,0);
            other.setItemInHand(MAIN_HAND,new ItemStack(Items.BREAD));
            check(dog().mobInteract(other,MAIN_HAND)!=SUCCESS && !dog().delivering(),"stranger");
            check(other.getMainHandItem().getCount()==1,"somebody else's lunch");
            var named=new ItemStack(Items.BREAD,2);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("For later"));
            offer(named,false);
            check(named.getCount()==2,"custom stack");
        });
        client.waitTicks(14);
        server(()->{
            var bread=new ItemStack(Items.BREAD,3);
            offer(bread,true);
            user().setItemInHand(MAIN_HAND,bread.copy());
            check(bread.getCount()==3,"taken before arrival");
        });
        client.waitTicks(16);
        server(()->{
            check(!dog().delivering() && user().getMainHandItem().getCount()==3 && !RopeDogs.book(user()).shared(),
                "different stack");
            first=dog().position();
            offer(user().getMainHandItem(),true);
        });
        var host=world.getServer();
        host.waitFor(s->dog().distanceToSqr(first)>2 || !dog().delivering(),90);
        server(()->check(dog().act()==RuskHound.CARRY && user().getMainHandItem().getCount()==3,
            "dog should run first "+dog().act()));
        picture("brings_bread");
        host.waitFor(s->!dog().delivering(),257);
        client.waitTicks(6);
        server(()->{
            var p=user();
            var m=atSchool();
            check(RopeDogs.book(p).shared() && p.totalExperience-xp==50,"reward "+RopeDogs.book(p));
            check(p.getMainHandItem().getCount()==2 && m.food()>food && !m.wantsBread(p),"one loaf "+m.food());
            check(Friendship.of(p,m).affinity()==10 && Friendship.of(p,m).shared(Friendship.Part.RUSK),"receipt");
            check(dog().distanceToSqr(first)>15 && dog().distanceToSqr(m)<5,"genuine distance");
            check(m.duty()==SectDuty.EAT && m.speechEnd()>level.getGameTime(),"lunch and speech");
            System.out.println("ROPE carried "+dog().distanceToSqr(first)+" squared blocks. Food "+food+" to "+m.food()+
                " bond 8 to 10. "+m.words().getString());
        });
        picture("supper");
        client.waitTicks(69);
        server(()->check(atSchool().duty()!=SectDuty.EAT,"free to return to class"));
    }
    @Override protected void reloaded(net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext opened){
        client.waitFor(mc->RopeDogs.book(mc.player).shared(),122);
        client.waitTicks(45);
        opened.getServer().waitFor(s->atSchool()!=null,300);
        client.runOnClient(mc->check(mc.player.getMainHandItem().getCount()==2,"saved bread"));
        // The standard school visitor book owns the relationship.
        opened.getServer().runOnServer(s->{
            var m=atSchool();
            check(m!=null && Friendship.of(user(),m).shared(Friendship.Part.RUSK)
                && Friendship.of(user(),m).affinity()==10 && RopeDogs.book(user()).shared(),"after lunch");
            System.out.println("ROPE kept delivery, inventory and bond");
        });
    }
}
