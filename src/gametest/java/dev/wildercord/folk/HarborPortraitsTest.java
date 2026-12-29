package dev.wildercord.folk;

import dev.wildercord.ocean.OceanEntities;
import dev.wildercord.ocean.OceanRules.MerchantProfession;
import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.wildlife.ShrineCatContent;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** The game sends the role and the UUID. Check both sides after reopening.
 * Shoot the three families together, morning, rear views and night lights. */
public final class HarborPortraitsTest extends BuildingGallery {
    private final Map<String,UUID> ids=new LinkedHashMap<>();
    private final Map<String,Integer> live=new LinkedHashMap<>();

    @Override protected int fieldOfView(){return 38;}
    @Override protected int delay(boolean first){return first?44:13;}

    @Override protected void record(){
        square("harbor",54);
        server(()->{
            for(var role:HarborPerson.values())for(int v=0;v<3;v++){
                Mob e;
                if(role.ordinal()<SakuraVillager.ROLE_COUNT){
                    var host=ShrineCatContent.SAKURA_VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
                    host.configure(role.ordinal());
                    e=host;
                }else{
                    var host=OceanEntities.BRINE_MERCHANT.create(level,EntitySpawnReason.STRUCTURE);
                    host.setMerchantProfession(MerchantProfession.fromId(role.ordinal()-SakuraVillager.ROLE_COUNT));
                    e=host;
                }
                e.setPersistenceRequired();
                e.setNoAi(true);
                e.setCustomNameVisible(false);
                var at=pos(column(role)+v*2.87,0,0);
                e.snapTo(at.x,at.y,at.z,0,0);
                e.setYBodyRot(0);
                e.setYHeadRot(0);
                e.setUUID(new UUID(0,3*(251+role.ordinal())+v));
                String expected=role.id+(v==0?"":"_"+v);
                check(level.addFreshEntity(e),"spawn "+expected);
                ids.put(expected,e.getUUID());
                track(expected,e);
            }
        });
        view("line",0,2,12,0,1.01,0);
        inspect();
        for(var who:HarborPerson.values()){
            int x=column(who);
            duringPause(who);
            view(who.id,x+(who==HarborPerson.MAIDEN?1.16:-.96),1.47,4.04,x,1.1,0);
            view(who.id+"_back",x-1.78,1.54,-3.87,x,1.1,0);
            view(who.id+"_family",x+2.85,1.41,7.52,x+2.85,1.08,0);
            for(int i=1;i<3;i++){
                double at=x+i*2.87;
                view(who.id+"_cut_"+i,at-1.28,1.44,3.98,at,1.13,0);
            }
            duringWork(who);
            view(who.id+"_work",x+1.61,1.36,4.09,x,1.14,0);
        }
        time(18000);
        for(var who:new HarborPerson[]{HarborPerson.LANTERN_MAKER,HarborPerson.PEARL_JEWELER,HarborPerson.KELP_ALCHEMIST}){
            int x=column(who);
            view(who.id+"_night",x-.82,1.42,4.12,x,1.11,0);
        }
    }

    private void duringWork(HarborPerson person){
        int n=live.get(person.id);
        int wait=client.computeOnClient(mc->{
            int elapsed=mc.level.getEntity(n).tickCount+Math.floorMod(n*71,239)+delay(false);
            float period=(person.seconds+2.9F)*20;
            float remaining=person.seconds*10-elapsed%period;
            return (int)Math.ceil(remaining<0?remaining+period:remaining);
        });
        if(wait>0)client.waitTicks(wait);
    }

    // Wait for the actual break between jobs to see an unobscured face.
    private void duringPause(HarborPerson person){
        int n=live.get(person.id);
        int wait=client.computeOnClient(mc->{
            int elapsed=mc.level.getEntity(n).tickCount+Math.floorMod(n*71,239)+delay(false);
            float period=(person.seconds+2.9F)*20;
            float remaining=person.seconds*20+15-elapsed%period;
            return (int)Math.ceil(remaining<0?remaining+period:remaining);
        });
        if(wait>0)client.waitTicks(wait);
    }

    private static int column(HarborPerson role){return (role.ordinal()-4)*9-3;}

    private static String outfit(LivingEntity e){
        HarborPerson role=HarborPerson.look(e);
        return role==null?"":role.rig(e.getUUID());
    }

    private void track(String who,LivingEntity e){
        check(outfit(e).equals(who),"server "+who+" "+outfit(e));
        live.put(who,e.getId());
    }

    private void inspect(){
        client.runOnClient(mc->live.forEach((role,entity)->{
            var person=mc.level.getEntity(entity);
            check(person instanceof LivingEntity,"untracked "+role);
            check(outfit((LivingEntity)person).equals(role),"unsynced "+role);
        }));
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var next=save.open()){
            client.waitTicks(51);
            next.getServer().runOnServer(s->ids.forEach((role,uuid)->{
                var person=s.overworld().getEntity(uuid);
                check(person instanceof LivingEntity,"lost "+role);
                track(role,(LivingEntity)person);
            }));
            client.waitTicks(20);
            inspect();
            System.out.println("HARBOR CAST "+live.size()+" client and server identities survived reload");
        }
    }
}
