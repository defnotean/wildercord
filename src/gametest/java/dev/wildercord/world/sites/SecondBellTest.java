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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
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
    private Entity stand;
    private int cameraSide,leaving,metAt,reaching;
    private Vec3 rail,offset,lens;
    private boolean carried,passed;

    // A parallel sightline three blocks out from the run. Reject paths
    // with a column between camera and runner, even if the path is clear.
    private int side(Vec3 from,Vec3 to){
        var way=to.subtract(from).normalize();
        var normal=new Vec3(way.z,0,-way.x);
        for(int s:new int[]{-1,1}){
            boolean ok=true;
            for(int n=0;n<=14 && ok;n++){
                var aim=from.lerp(to,n/14.).add(0,.886,0);
                for(int j=1;j<=7;j++){
                    var q=aim.add(normal.scale(.427*s*j));
                    if(!level.noCollision(new AABB(q,q).inflate(.18,.483,.18))){
                        ok=false;break;
                    }
                }
            }
            if(ok)return s;
        }
        return 0;
    }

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
                    cameraSide=side(q,m.position());
                    if(cameraSide==0)continue;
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
            rail=atSchool().position().subtract(user().position()).normalize();
            offset=new Vec3(rail.z*cameraSide,0,-rail.x*cameraSide);
            lens=first;
            stand=EntityTypes.TEXT_DISPLAY.create(level,EntitySpawnReason.COMMAND);
            stand.snapTo(first,0,0);
            check(level.addFreshEntity(stand),"camera");
        });
        client.waitTicks(6);
        boolean shown=client.computeOnClient(mc->!mc.gui.hud.isHidden());
        try{
            client.runOnClient(mc->{
                var eye=mc.level.getEntity(stand.getId());
                check(eye!=null,"delivery camera");
                mc.setCameraEntity(eye);
                if(shown)mc.gui.hud.toggle();
            });
            roll("delivery",125,(j,t)->{
                var pet=dog();
                if(j==9)offer(user().getMainHandItem(),true);
                if(pet.delivering() && pet.distanceToSqr(first)>2 && pet.act()==RuskHound.CARRY){
                    check(user().getMainHandItem().getCount()==3,"loaf left the hand too early");
                    carried=true;
                }
                if(pet.act()==RuskHound.PRESENT){
                    leaving++;
                    var student=atSchool();
                    if(student.crust()<0 && !RopeDogs.book(user()).shared()){
                        double angle=Math.toDegrees(Math.atan2(student.getX()-pet.getX(),pet.getZ()-student.getZ()));
                        check(Math.abs(net.minecraft.util.Mth.wrapDegrees(angle-student.breadYaw()))<6,"the hands face Rusk");
                        reaching++;
                    }
                }
                if(!passed && RopeDogs.book(user()).shared()){
                    passed=true;
                    metAt=j;
                    double gap=pet.position().subtract(atSchool().position()).horizontalDistance();
                    System.out.println("ROPE stopped "+gap+" from the pupil on tick "+j);
                    check(gap>1.275 && gap<=1.7,"muzzle crossed the wrists "+gap);
                }
                if(passed && j==metAt+5)received();
                var frame=pet.position();
                if(passed && j-metAt>=22)frame=atSchool().position().subtract(rail.scale(.571));
                else if(passed || frame.distanceToSqr(atSchool().position())<5)
                    frame=frame.lerp(atSchool().position(),.415);
                lens=lens.lerp(frame,.449);
                user().connection.send(new ClientboundSetTimePacket(t,java.util.Map.of()));
            });
        }finally{
            client.runOnClient(mc->{
                mc.setCameraEntity(mc.player);
                if(shown && mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            server(()->stand.discard());
        }
        check(carried && passed && reaching>=6 && leaving>=6 && metAt<90,"missing carry or handoff "+leaving+" ticks at "+metAt);
        client.waitTicks(63);
        server(()->check(atSchool().crust()==0 && atSchool().duty()!=SectDuty.EAT,"free to return to class"));
    }

    @Override protected void exposure(String title,int j,long t){
        if(!title.equals("delivery"))return;
        var look=lens.add(rail.scale(.418)).add(0,.634+.458*Math.clamp((j-29.)/31,0,1),0);
        var eye=lens.add(offset.scale(2.711+.244*Math.cos(j*.061)))
            .add(rail.scale(.654-.021*j)).add(0,1.074+.147*Math.cos(j*.079),0);
        var aim=look.subtract(eye);
        client.runOnClient(mc->{
            var camera=mc.getCameraEntity();
            check(camera!=null && camera!=mc.player,"observer changed");
            camera.snapTo(eye.x,eye.y-camera.getEyeHeight(),eye.z,
                (float)Math.toDegrees(Math.atan2(-aim.x,aim.z)),
                (float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
            camera.setOldPosAndRot();
        });
    }
    private void received(){
        var p=user();
        var m=atSchool();
        check(RopeDogs.book(p).shared() && p.totalExperience-xp==50,"reward "+RopeDogs.book(p));
        check(p.getMainHandItem().getCount()==2 && m.food()>food && !m.wantsBread(p),"one loaf "+m.food());
        check(Friendship.of(p,m).affinity()==10 && Friendship.of(p,m).shared(Friendship.Part.RUSK),"receipt");
        check(dog().distanceToSqr(first)>15 && dog().distanceToSqr(m)<5,"genuine distance");
        check(m.crust()>0 && m.duty()==SectDuty.EAT && m.speechEnd()>level.getGameTime(),"lunch and speech");
        System.out.println("ROPE carried "+dog().distanceToSqr(first)+" squared blocks. Food "+food+" to "+m.food()+
            " bond 8 to 10. "+m.words().getString());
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
