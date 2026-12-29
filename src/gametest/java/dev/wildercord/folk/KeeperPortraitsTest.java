package dev.wildercord.folk;

import dev.wildercord.town.Town;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Server-created with their actual types and persistent site tags. The
 * observer sees the same job before and after a real save and restart. */
public final class KeeperPortraitsTest extends BuildingGallery {
    private final Map<LocalFolk,java.util.UUID> id=new EnumMap<>(LocalFolk.class);
    private final Map<LocalFolk,Integer> live=new EnumMap<>(LocalFolk.class);

    @Override protected int fieldOfView(){return 38;}
    @Override protected int delay(boolean first){return first?45:13;}

    @Override protected void record(){
        square("people",52);
        server(()->{
            for(var role:LocalFolk.values()){
                Mob e;
                if(role==LocalFolk.NONE || role.tag!=null){
                    e=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
                    e.addTag("wildercord.site_resident");
                    if(role.tag!=null)e.addTag(role.tag);
                }else{
                    var host=Town.KEEPER.create(level,EntitySpawnReason.STRUCTURE);
                    host.setRole(WayfarerKeeper.Role.valueOf(role.name()));
                    e=host;
                }
                e.setPersistenceRequired();
                e.setNoAi(true);
                var at=pos(column(role),0,0);
                e.snapTo(at.x,at.y,at.z,0,0);
                e.setYBodyRot(0);
                e.setYHeadRot(0);
                check(level.addFreshEntity(e),"spawn "+role);
                id.put(role,e.getUUID());
                track(role,e);
            }
        });
        view("line",0,2,12,0,1.01,0);
        inspect();
        for(var who:LocalFolk.values()){
            int x=column(who);
            pause(who,false);
            view(who.id,x+1.43,1.38,3.98,x,1.13,0);
            view(who.id+"_back",x-1.94,1.54,-3.84,x,1.13,0);
        }
        for(var who:LocalFolk.values()){
            if(who==LocalFolk.NONE)continue;
            int x=column(who);
            pause(who,true);
            view(who.id+"_work",x-1.21,1.36,4.11,x,1.13,0);
        }
    }

    private void pause(LocalFolk person,boolean work){
        if(person==LocalFolk.NONE)return;
        int id=live.get(person);
        int wait=client.computeOnClient(mc->{
            int age=mc.level.getEntity(id).tickCount+Math.floorMod(id*71,239)+delay(false);
            float period=(person.seconds+2.9F)*20;
            float peak=person==LocalFolk.STABLEMASTER?.385F:person==LocalFolk.COOK?.44F:.5F;
            float offset=(work?person.seconds*20*peak:person.seconds*20+15)-age%period;
            return (int)Math.ceil(offset<0?offset+period:offset);
        });
        if(wait>0)client.waitTicks(wait);
    }

    private static int column(LocalFolk role){return (role.ordinal()-4)*6;}

    private void track(LocalFolk who,LivingEntity e){
        check(LocalFolk.look(e)==who,"server "+who+" "+LocalFolk.look(e));
        live.put(who,e.getId());
    }

    private void inspect(){
        client.runOnClient(mc->live.forEach((role,entity)->{
            var person=mc.level.getEntity(entity);
            check(person instanceof LivingEntity,"untracked "+role);
            check(LocalFolk.look((LivingEntity)person)==role,"unsynced "+role);
        }));
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var next=save.open()){
            client.waitTicks(44);
            next.getServer().runOnServer(s->id.forEach((role,uuid)->{
                var person=s.overworld().getEntity(uuid);
                check(person instanceof LivingEntity,"lost "+role);
                track(role,(LivingEntity)person);
            }));
            client.waitTicks(20);
            inspect();
            System.out.println("LOCAL WARDROBES "+live.size()+" client and server identities survived reload");
        }
    }
}
