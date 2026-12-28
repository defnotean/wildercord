package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.QuiltFire.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Lay one warm square at a school. Choose a real practice place and
 * a free patch of ground beside it. Supply eight familiarity points
 * and Mojito's post. Let the member keep their regular AI throughout. */
public final class CampFriendsTest extends QuiltWalk {
    private SectMember pupil;
    private int portions;
    private boolean clear(BlockPos cell){
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)
            if(!floor(level,cell.offset(x,0,z)) || !level.getBlockState(cell.offset(x,1,z)).isAir())return false;
        return true;
    }

    private void nearby(BlockPos gate){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(0);
        CampBales.bring(p,1,false);
        var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(66,15,66),
            m->m.isAlive() && m.address()==gate.asLong() && m.duty()==SectDuty.DRILL && m.matchStart()==0 &&
                m.food()<18 && !m.life().ateRecently(level.getGameTime()));
        for(var a:group){
            for(var side:Direction.Plane.HORIZONTAL){
                var candidate=a.blockPosition().relative(side,2);
                if(!clear(candidate))continue;
                var welcome=candidate.relative(side,2);
                if(!floor(level,welcome) || !floor(level,welcome.relative(side)))continue;
                var v=Vec3.atBottomCenterOf(welcome).add(.73*side.getStepX(),0,.73*side.getStepZ());
                var box=p.getBoundingBox().move(v.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                p.teleportTo(level,v.x,v.y,v.z,Set.of(),side.getOpposite().toYRot(),24,false);
                p.setDeltaMovement(Vec3.ZERO);
                p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                check(!a.shareFire(p,Quilt.read(p)),"stranger");
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                if(!a.readyForSnack(p))continue;
                fire=candidate;
                level.setBlockAndUpdate(fire,SOUL_CAMPFIRE.defaultBlockState());
                pupil=a;
                portions=a.food();
                p.getFoodData().setFoodLevel(8);
                System.out.println("BLANKET "+a.person()+" "+a.position()+" "+fire+" "+p.position());
                return;
            }
        }
        throw new AssertionError("no dry ground for camp");
    }
    @Override protected void record(){
        time(2181);
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),420);
        client.waitTicks(65);
        server(()->nearby(gate));
        client.waitTicks(4);
        unfold(1,false);
        world.getServer().waitFor(s->Friendship.of(user(),pupil).affinity()>8,148);
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.RESISTANCE) && p.getFoodData().getFoodLevel()==11,"warmth");
            check(pupil.food()>portions && pupil.hasEffect(MobEffects.RESISTANCE),"shared supper");
            check(Friendship.of(p,pupil).affinity()==10 && Friendship.of(p,pupil).shared(Friendship.Part.CAMP),"first bond");
            check(pupil.speechEnd()>level.getGameTime(),"forgot to speak");
            System.out.println("BLANKET supper "+pupil.getName().getString()+" "+portions+" -> "+pupil.food()+" 8 -> 10 "+pupil.words().getString());
        });
        picture("camp_speak");
        world.getServer().waitFor(s->pupil.duty()==SectDuty.EAT,109);
        picture("camp_supper");
        client.waitTicks(75);
        server(()->{
            check(Friendship.of(user(),pupil).affinity()==10,"one point of contact");
            check(pupil.duty()!=SectDuty.EAT && pupil.speechEnd()<=level.getGameTime(),"did not return to school");
            check(QuiltFire.at(user())!=null,"unexpected interruption");
        });
        picture("camp_lesson");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).size()==1,340);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(QuiltFire.at(user())==null && QuiltFire.ready(user())==deadline,"no stranded camp");
                check(Friendship.of(user(),pupil).affinity()==10,"remembered supper");
            });
        }
    }
}
