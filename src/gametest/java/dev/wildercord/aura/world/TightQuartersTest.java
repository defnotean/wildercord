package dev.wildercord.aura.world;

import dev.wildercord.gametest.CombatGallery;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.OathForm.House.*;

/** Ordinary AI at the wall, plus controlled releases with exact
 * space, time and obstructions. Bodies are set on marks. We never
 * touch the attacker's position, choice or angle after the bell. */
public final class TightQuartersTest extends CombatGallery {
    private enum Drill { WALL, OPEN, GOLEM, STAIRS, RUSH, SLIP, BARRIER, BEHIND }
    private final ArrayList<BlockPos> scenery=new ArrayList<>();
    private LivingEntity body;
    private int age,tell,end,hits,move,records;
    private float hp,yaw;
    private Drill drill;
    private String key;
    private boolean done;
    private Vec3 mark;

    private void brick(int x,int y,int z){
        var at=center.offset(x,y,z);
        scenery.add(at);
        level.setBlockAndUpdate(at,Blocks.STONE_BRICKS.defaultBlockState());
    }

    private void begin(OathForm.House h,Drill d){
        drill=d;
        key=h+"_"+d;
        done=false;
        age=tell=end=hits=move=0;
        if(d==Drill.WALL){
            for(int y=0;y<3;y++){
                brick(0,y,-1);brick(1,y,-1);brick(1,y,0);brick(1,y,1);
            }
            for(int z=-1;z<=1;z++)brick(0,3,z);
        }
        if(d==Drill.BARRIER)for(int y=0;y<3;y++)brick(0,y,1);
        if(d==Drill.STAIRS){
            var step=center.offset(0,0,1);
            scenery.add(step);
            level.setBlockAndUpdate(step,Blocks.STONE_BRICK_STAIRS.defaultBlockState());
        }
        mark=switch(d){
            case WALL -> origin.add(0,0,.48);
            case OPEN -> origin;
            case GOLEM -> origin.add(0,0,1.26);
            case STAIRS -> origin.add(0,.5,.86);
            case RUSH -> origin.add(0,0,2.72);
            case BARRIER -> origin.add(0,0,2.07);
            case SLIP -> origin.add(0,0,1.27);
            case BEHIND -> origin.add(0,0,-1.96);
        };
        if(d==Drill.GOLEM){
            var mob=EntityTypes.IRON_GOLEM.create(level,EntitySpawnReason.COMMAND);
            mob.setNoAi(true);
            mob.snapTo(mark.x,mark.y,mark.z,180,0);
            check(level.addFreshEntity(mob),"second actor");
            body=mob;
        }else{
            challenger(mark);
            body=target;
        }
        hp=body.getHealth();
        actor=InTheGuardTest.create(level,h);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);actor.setYHeadRot(0);actor.setOnGround(true);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),"knight");
        actor.setTarget(body);
        if(d!=Drill.WALL && d!=Drill.OPEN && d!=Drill.GOLEM){
            InTheGuardTest.commit(level,actor,d==Drill.BARRIER?2:OathForm.CHECK);
        }
        camera(-4.27,.14,2.15,0,1.24,.65);
    }
    @Override protected void verifyTick(){
        if(done)return;
        var k=(OathForm.Knight)actor;
        if(move==0){
            if(k.move()==0)return;
            move=k.move();
            yaw=actor.getYRot();
            tell=k.tell();
            end=k.form().through(tell);
            System.out.println("CHOICE "+key+" move="+move+" tell="+tell+" end="+end+" z="+actor.getZ());
            if(drill==Drill.WALL)check(move==OathForm.CHECK,key+" cannot retreat");
            if(drill==Drill.OPEN || drill==Drill.GOLEM)check(k.form().closeWork(),key+" long swing "+move);
        }
        age=(int)k.elapsed(0);
        check(Math.abs(net.minecraft.util.Mth.wrapDegrees(actor.getYRot()-yaw))<.1,"turned after loading "+key);
        if(body.getHealth()<hp){
            var witness=WeaponPath.contact(actor,body);
            check(witness!=null && hits==0 && age>tell && age<=end,"inadmissible damage "+key+" "+age);
            ++hits;
            System.out.println("MEETING "+key+" age="+age+" damage="+(hp-body.getHealth())+
                " grip="+witness.socket().subtract(origin)+" point="+witness.point().subtract(origin)+
                " u="+witness.t()+" feet="+body.position().subtract(origin));
            hp=body.getHealth();
        }
        if(hits==0 && target!=null){
            if(drill==Drill.RUSH && age>=tell-3)mark=origin.add(0,0,Math.max(.52,2.72-(age-tell+4)*.58));
            if(drill==Drill.SLIP && age>=tell-8){
                double rad=Math.min(2.9,(age-tell+9)*.3);
                mark=origin.add(1.84*Math.sin(rad),0,1.84*Math.cos(rad));
            }
            moveTarget(mark);
        }
        done=age>=end+3;
    }

    private void run(OathForm.House h,Drill d){
        server(()->begin(h,d));
        until(()->move!=0 && age>=tell-5,109);
        shot("chamber_"+key);
        until(()->hits!=0 || age>=tell+3,60);
        shot("drive_"+key);
        until(()->done,78);
        shot("settle_"+key);
        server(()->{
            System.out.println("CLOSE "+key+" count="+hits+" choice="+move+" feet="+actor.position().subtract(origin));
            boolean safe=d==Drill.BEHIND || d==Drill.SLIP || d==Drill.BARRIER;
            check(hits==(safe?0:1),"contact mismatch "+key+" "+hits);
            if(body!=target)body.discard();
            clear();
            for(var block:scenery)level.setBlockAndUpdate(block,Blocks.AIR.defaultBlockState());
            scenery.clear();
            records++;
        });
    }
    @Override protected void record(){
        for(var h:OathForm.House.values()){
            run(h,Drill.WALL);
            run(h,Drill.OPEN);
            run(h,Drill.GOLEM);
        }
        run(CHAMPION,Drill.BARRIER);
        run(CHAMPION,Drill.BEHIND);
        run(BASTION,Drill.STAIRS);
        run(FALCON,Drill.RUSH);
        run(MARSHAL,Drill.SLIP);
        check(records==17,"coverage");
    }
}
