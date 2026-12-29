package dev.wildercord.aura.world;

import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.OathForm.House.*;

/** A repeatable target on a fixed mark, including marks on the
 * wrong side of the grip. Do not move or rotate the attacker once
 * the tell starts. Report a miss as a miss. */
public final class InTheGuardTest extends CombatGallery {
    private long start;
    private int first,tell,end,touches,seen;
    private float hp;
    private String label;
    private Vec3 mark;

    static net.minecraft.world.entity.Mob create(net.minecraft.server.level.ServerLevel level,OathForm.House h){
        net.minecraft.world.entity.Mob actor=switch(h){
            case BASTION -> AuraWorld.OATHBOUND_BASTION.create(level,EntitySpawnReason.COMMAND);
            case CHAMPION -> AuraWorld.OATHBOUND_BLADE_CHAMPION.create(level,EntitySpawnReason.COMMAND);
            case FALCON -> AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.COMMAND);
            case MARSHAL -> AuraWorld.OATHBOUND_BANNER_MARSHAL.create(level,EntitySpawnReason.COMMAND);
        };
        check(actor!=null,"Missing "+h);
        return actor;
    }
    static void commit(net.minecraft.server.level.ServerLevel level,net.minecraft.world.entity.Mob actor,int id){
        switch(actor){
            case OathboundBastion a -> a.startMove(level,id,null);
            case OathboundBladeChampion a -> a.startMove(level,id,null);
            case OathboundHalberdier a -> a.startMove(level,id,null);
            case OathboundBannerMarshal a -> a.startMove(level,id,null);
            default -> throw new AssertionError("Wrong knight");
        }
    }
    private void ready(OathForm.House h,int id,double x,double z){
        clear();
        mark=origin.add(x,0,z);
        challenger(mark);
        actor=create(level,h);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);actor.setYHeadRot(0);actor.setOnGround(true);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),"Spawn "+h);
        actor.setTarget(target);
        commit(level,actor,id);
        start=level.getGameTime();
        var k=(OathForm.Knight)actor;
        tell=k.tell();
        end=k.form().through(tell);
        first=-1;touches=0;hp=target.getHealth();
        camera(-4.927,.344,2.961,0,1.21,.978);
    }
    @Override protected void verifyTick(){
        long age=level.getGameTime()-start;
        if(target.getHealth()<hp){
            hp=target.getHealth();
            var hit=WeaponPath.contact(actor,target);
            check(hit!=null,"damage without a surface "+label);
            System.out.println("SURFACE "+label+" frame="+age+" at="+hit.point().subtract(origin)+
                " grip="+hit.socket().subtract(origin)+" fraction="+hit.t()+" hp="+hp);
            if(first<0)first=(int)age;
            touches++;
            check(age>tell && age<=end && touches==1,"wrong damage frame "+label+" at "+age);
        }
        if(first<0 && age<end)moveTarget(mark);
    }
    private void run(OathForm.House h,int id,String key,double x,double z){
        label=h+"_"+key;
        server(()->ready(h,id,x,z));
        until(()->level.getGameTime()-start>=tell-5,139);
        shot("loading_"+label);
        until(()->first>=0 || level.getGameTime()-start>=(tell+end+1)/2,92);
        shot("meeting_"+label);
        until(()->level.getGameTime()-start>=end+4,97);
        server(()->{
            System.out.println("REACH "+label+" move="+id+" z="+z+" tell="+tell+" through="+end+
                " hit="+first+" damage="+(HEALTH-hp)+" x="+x+" attacker="+actor.position().subtract(origin));
            if(!key.equals("clear"))check(first>0,"missing ordinary contact "+label);
            if(key.equals("clear"))check(first==-1,"false reach "+label);
            seen++;
            clear();
        });
    }
    @Override protected void record(){
        for(var h:OathForm.House.values()){
            int blade=switch(h){case BASTION->5;case CHAMPION->2;case FALCON->1;case MARSHAL->3;};
            int close=switch(h){case BASTION->12;case CHAMPION->3;case FALCON->7;case MARSHAL->12;};
            run(h,blade,"lane",0,2.9);
            run(h,blade,"inside",0,.85);
            run(h,blade,"clear",0,8.45);
            run(h,close,"short",0,.85);
            run(h,close,"pinned",0,.49);
        }
        check(seen==20,"coverage");
    }
}
