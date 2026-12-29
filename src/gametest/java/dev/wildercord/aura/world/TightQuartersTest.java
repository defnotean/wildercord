package dev.wildercord.aura.world;

import dev.wildercord.gametest.CombatGallery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static dev.wildercord.aura.world.OathForm.House.*;

/** Ordinary AI at the wall, plus controlled releases with exact
 * space, time and obstructions. Bodies are set on marks. We never
 * touch the attacker's position, choice or angle after the bell. */
public final class TightQuartersTest extends CombatGallery {
    private enum Drill { WALL, OPEN, GOLEM, STAIRS, RISER, LOFT, RUSH, HILT, SLIP, BARRIER, BEHIND }
    private final ArrayList<BlockPos> scenery=new ArrayList<>();
    private LivingEntity body;
    private int age,tell,end,hits,move,records;
    private float hp,yaw;
    private Drill drill;
    private String key;
    private boolean done;
    private Vec3 mark;
    private AABB before,after;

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
        if(d==Drill.RISER || d==Drill.LOFT)brick(0,0,1);
        if(d==Drill.LOFT)brick(0,1,1);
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
            case RISER -> origin.add(0,1,.92);
            case LOFT -> origin.add(0,2,.92);
            case HILT -> origin.add(-2.02,0,.37);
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
            if(drill==Drill.HILT){
                check(age==tell+1 && witness.t()>0 && witness.t()<1,"wrong crossing tick "+key);
                var motion=after.getCenter().subtract(before.getCenter());
                var instant=before.move(motion.scale(witness.t()));
                check(instant.inflate(.00001).contains(witness.point()),"body never met the hilt");
                check(!before.contains(witness.point()) && !after.contains(witness.point()),
                    "the crossing did not require both observations");
            }
            ++hits;
            System.out.println("MEETING "+key+" age="+age+" damage="+(hp-body.getHealth())+
                " grip="+witness.socket().subtract(origin)+" point="+witness.point().subtract(origin)+
                " u="+witness.t()+" feet="+body.position().subtract(origin));
            hp=body.getHealth();
        }
        if(hits==0 && target!=null){
            if(drill==Drill.HILT && age==tell){
                // Dash across the loaded pommel in one tick. Neither
                // body at rest reaches this opening stroke on its own.
                before=body.getBoundingBox();
                mark=mark.add(3.2,0,0);
                after=before.move(3.2,0,0);
                var blade=OathSteel.forHouse(k.house()).sweep(k.form(),tell,0,tell+1,yaw,Vec3.ZERO);
                check(!blade.hits(actor.position(),before) && !blade.hits(actor.position(),after),"static hilt control");
                System.out.println("DASH "+key+" before="+before+" after="+after);
            }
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
            boolean safe=d==Drill.LOFT || d==Drill.BEHIND || d==Drill.SLIP || d==Drill.BARRIER;
            check(hits==(safe?0:1),"contact mismatch "+key+" "+hits);
            if(body!=target)body.discard();
            clear();
            for(var block:scenery)level.setBlockAndUpdate(block,Blocks.AIR.defaultBlockState());
            scenery.clear();
            records++;
        });
    }
    // These controls exercise the server's admission query directly.
    // Both eyes see across the parapet. Only the high strip passes it.
    private BladeSweep strip(float height){
        float[] metal={0,-.04F,0, 0,.04F,0, 0,.04F,2, 0,-.04F,2};
        return new BladeSweep(metal,new int[]{0,3,6,9},
                List.of(new Matrix4f().translation(0,height,.14F)),4);
    }
    private void parapet(){
        var visitor=origin.add(0,0,2.1);
        challenger(visitor);
        actor=InTheGuardTest.create(level,CHAMPION);
        actor.setNoAi(true);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        check(level.addFreshEntity(actor),"parapet knight");
        var wall=center.offset(0,0,1);
        try{
            check(WeaponPath.meet(actor,strip(.74F),origin,target)!=null,"low path before the wall");
            level.setBlockAndUpdate(wall,Blocks.STONE_BRICKS.defaultBlockState());
            check(actor.hasLineOfSight(target),"parapet blocks the eyes");
            check(WeaponPath.meet(actor,strip(.74F),origin,target)==null,"cut through parapet");
            check(WeaponPath.meet(actor,strip(1.24F),origin,target)!=null,"miss above parapet");
            level.setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
            check(WeaponPath.meet(actor,strip(.74F),origin,target)!=null,"blocked after removal");
            check(target.getHealth()==HEALTH,"geometric probe did damage");
            System.out.println("PARAPET server admission low=open, low=blocked, high=open, removed=open");
        }finally{
            clear();
            level.setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
        }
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
        run(BASTION,Drill.RISER);
        run(BASTION,Drill.LOFT);
        run(CHAMPION,Drill.HILT);
        run(FALCON,Drill.RUSH);
        run(MARSHAL,Drill.SLIP);
        check(records==20,"coverage");
        server(this::parapet);
    }
}
