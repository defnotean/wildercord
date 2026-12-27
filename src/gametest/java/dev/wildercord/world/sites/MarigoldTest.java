package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.RunningSilk.*;
import static dev.wildercord.world.sites.oathhold.SilkRoad.*;
import static java.lang.Math.*;

/** Camera transfers cover the gap between districts. Each of the ten
 * lights on the market dance is crossed using the movement keys. */
public class MarigoldTest extends MasqueWalkTest {
    protected int choice(){return -1;}
    private long struck;
    private void position(double x,double z,float yaw,float pitch){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.teleportTo(level,x+.5,170,z+.5,Set.of(),yaw,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private void stepTo(int s,int i){
        var point=mark(home,s,i);
        double x=point.getX()+.5,z=point.getZ()+.5;
        client.runOnClient(mc->{
            mc.player.setYRot((float)toDegrees(atan2(mc.player.getX()-x,z-mc.player.getZ())));
            mc.player.setXRot(16);
        });
        var keys=client.getInput();
        keys.holdKey(o->o.keyUp);
        try{
            client.waitFor(mc->{
                double dx=x-mc.player.getX(),dz=z-mc.player.getZ();
                mc.player.setYRot((float)toDegrees(atan2(-dx,dz)));
                return hypot(dx,dz)<.616;
            },148);
        }finally{
            keys.releaseKey(o->o.keyUp);
        }
        client.waitTicks(7);
        server(()->check(SilkRoad.steps(page(user()),s)==i+1,"crossing "+s+" "+i+" at "+user().position()));
    }
    private void join(int s,int i,String label){
        String name=Mummer.of(s,i).title();
        meet(name,label,c->c.getName().getString().equals(name));
        pick(2);
        picture(label+"_call");
        leave();
    }
    private void company(int s){
        square(s);
        String name=s<0?"marigold":"raincoat";
        server(()->position(24*s,628+4*s,-90*s,21));
        client.waitTicks(12);
        server(()->check(!invited(page(user()),s) && SilkRoad.steps(page(user()),s)==0,"premature"));
        join(s,11,name);
        server(()->{
            check(invited(page(user()),s),"invitation");
            position(19*s,628,-90*s,0);
        });
        client.waitTicks(14);
        picture(name+"_start");
        for(int i=0;i<5;i++){
            stepTo(s,i);
            if(i==2 || i==4){
                client.runOnClient(mc->{
                    mc.player.setYRot(-s*90);
                    mc.player.setXRot(-8);
                });
                client.waitTicks(4);
                picture(name+"_step_"+i);
            }
        }
        server(()->{
            check(SilkRoad.steps(page(user()),s)==5,"five");
            user().setGameMode(GameType.SPECTATOR);
        });
        System.out.println("STITCH "+s+" five footlights on keys");
    }

    private void stop(int s){
        // Use the exposed front face from just to the side of a singer.
        float yaw=(float)toDegrees(atan2(1.06,1.434));
        float down=(float)toDegrees(atan2(1.12,hypot(1.06,1.434)));
        server(()->position(s*3+1.06,-672.434,yaw,down));
        client.waitTicks(10);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(8);
    }
    private void name(){
        square(0);
        stop(0);
        server(()->{
            check(joined(page(user())) && !stage(page(user())),"not yet");
            user().setGameMode(GameType.SPECTATOR);
        });
        join(0,5,"iona");
        server(()->check(stage(page(user())),"voice"));
        stop(0);
        server(()->check(first(page(user()))==0,"gold ahead"));
        stop(-choice());
        server(()->check(first(page(user()))==-choice(),"first voice"));
        stop(choice());
        server(()->check(first(page(user()))==choice(),"correction"));
        stop(0);
        server(()->check(knot(page(user())),"stitch"));
        picture("gold");
        stop(-choice());
        server(()->check(dragon(page(user()))==choice() && pet(user())==choice(),"dragon"));
        client.waitFor(mc->pet(mc.player)==choice(),37);
        stop(0);
        server(()->check(user().totalExperience==600,"reward once "+user().totalExperience));
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer masque call"));
        client.waitFor(mc->pet(mc.player)==0,41);
        server(()->check(dragon(page(user()))==choice(),"kept"));
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer masque call"));
        client.waitFor(mc->pet(mc.player)==choice(),41);
    }
    private void aid(){
        server(()->position(0,-677,180,6));
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        client.waitTicks(14);
        picture("companion");
        var input=client.getInput();
        input.holdKey(o->o.keyUp);
        try{client.waitTicks(14);}finally{input.releaseKey(o->o.keyUp);}
        client.waitTicks(6);
        picture("walking");
        server(()->{
            var p=user();
            var z=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            check(z!=null,"husk");
            z.setPos(p.position().add(2,0,-1));
            z.setNoAi(true);
            level.addFreshEntity(z);
            try{
                p.setHealth(p.getMaxHealth());
                p.hurtServer(level,level.damageSources().mobAttack(z),2);
                check(last(p)<0,"high health");
                p.setHealth(p.getMaxHealth()*.5F);
                dev.wildercord.compat.McEntities.clearHurtCooldown(p);
                p.hurtServer(level,level.damageSources().generic(),1);
                check(last(p)<0,"not an enemy");
                dev.wildercord.compat.McEntities.clearHurtCooldown(p);
                p.hurtServer(level,level.damageSources().mobAttack(z),1);
                struck=last(p);
                check(struck==level.getGameTime(),"aid");
                check(choice()<0?p.hasEffect(MobEffects.FIRE_RESISTANCE) && p.hasEffect(MobEffects.ABSORPTION):
                    p.hasEffect(MobEffects.SPEED) && p.hasEffect(MobEffects.REGENERATION),"effect");
            }finally{z.discard();}
        });
        client.waitTicks(13);
        picture("guard");
        client.waitTicks(28);
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        System.out.println("STITCH chosen "+choice()+" paid once, called twice, guarded a low health enemy hit");
    }

    @Override protected void record(){
        row(1);
        company(choice());
        company(-choice());
        server(()->check(user().totalExperience==240,"dances "+user().totalExperience));
        row(-1);
        name();
        aid();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && pet(mc.player)==choice(),195);
            var server=reopened.getServer();
            server.waitFor(s->!s.getPlayerList().getPlayers().isEmpty(),134);
            server.runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(joined(page(p)) && dragon(page(p))==choice(),"stitches");
                check(last(p)==struck && !ready(level.getGameTime(),last(p)),"rest");
                var z=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
                z.setPos(p.position().add(2,0,-1));
                p.setHealth(p.getMaxHealth()*.5F);
                p.removeEffect(MobEffects.ABSORPTION);
                dev.wildercord.compat.McEntities.clearHurtCooldown(p);
                p.hurtServer(level,level.damageSources().mobAttack(z),1);
                check(last(p)==struck,"cooldown");
            });
            server.waitFor(s->s.overworld().getEntitiesOfClass(OathholdCitizen.class,
                new AABB(home.offset(0,1,-673)).inflate(26,5,5),a->a.mask()!=null && a.mask().choir()).size()==12,183);
            System.out.println("STITCH twelve voices and companion returned, cooldown retained");
        }
    }
}
