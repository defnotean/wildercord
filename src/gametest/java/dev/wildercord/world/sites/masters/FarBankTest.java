package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectErrand;
import dev.wildercord.aura.world.SectGather;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectPantry;
import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The only fish available to the student stays beyond the rod
 * until it takes the bait. Two residents of the same pond are pets. */
public final class FarBankTest extends BuildingGallery {
    private SectMember reader;
    private AbstractFish outside,named,bucket;
    private double first,closest;
    private boolean arrived,pulled,delivered;
    private int samples;

    @Override protected int distance(){return 12;}
    @Override protected int delay(boolean first){return first?44:8;}
    @Override protected void verify(){
        var site=new AABB(pos(-115,-3,-32),pos(115,18,32));
        reader=level.getEntitiesOfClass(SectMember.class,site,
            m->SectErrand.duty(m.person(),0,m.campus())==SectErrand.FISHING).getFirst();
        var fish=level.getEntitiesOfClass(AbstractFish.class,site);
        check(fish.size()==3 && !level.getGameRules().get(GameRules.SPAWN_MOBS),"stock");
        for(var f:fish){
            f.setNoAi(true);
            f.setNoGravity(true);
            f.setDeltaMovement(Vec3.ZERO);
        }
        outside=fish.get(0);
        // Keep its swimming physics. NoAI also disables travel from
        // external motion, including the draw of a fishing line.
        outside.removeAllGoals(g->true);
        outside.setNoAi(false);
        named=fish.get(1);
        bucket=fish.get(2);
        named.setCustomName(Component.literal("Nettle"));
        bucket.setFromBucket(true);
        named.snapTo(pos(30,-.4,-26));
        bucket.snapTo(pos(28,-.4,-26));
        outside.snapTo(pos(26,-.74,-29));
    }
    private void look(){
        long a=reader.address();
        check(named.isAlive() && bucket.isAlive() && !SectGather.eligible(named,a,true) &&
            !SectGather.eligible(bucket,a,true),"protected fish");
        if(!arrived && reader.duty()==SectDuty.FISH){
            arrived=true;
            check(SectGather.eligible(outside,a,true),"no school fish at the far end");
            check(outside.isInWater() && named.isInWater() && bucket.isInWater(),"pond");
            // Use the landward side of the real pier for a fixed cast
            // after the pupil has reached it under their own navigation.
            var peg=pos(29.364,1,-23.628);
            check(reader.position().distanceTo(peg)<1.48,"pier");
            reader.setPos(peg);
            reader.setDeltaMovement(Vec3.ZERO);
            first=outside.distanceToSqr(reader);
            closest=first;
            System.out.println("FAR BANK from "+reader.position()+" to "+outside.position()+" d2="+first);
            check(first>38 && named.distanceToSqr(reader)<16 && bucket.distanceToSqr(reader)<16,"far bank");
        }
        if(arrived && outside.isAlive()){
            if(samples++%12==0)System.out.println("FAR BANK "+reader.duty()+" at "+reader.position()+" line "+outside.position()+" velocity "+outside.getDeltaMovement()+" wet "+outside.isInWater());
            closest=Math.min(closest,reader.distanceToSqr(outside));
            if(closest<24) pulled=true;
        }
        var g=reader.gathering();
        delivered=g.deliveries()==1;
        if(delivered){
            var pantry=SectPantry.of(level).at(a);
            check(arrived && pulled && !outside.isAlive() && g.catches()==1 && pantry.fish()==1,"catch "+pantry);
            System.out.println("FAR BANK d2 "+first+" to "+closest+" named and bucket safe, fish "+pantry.fish());
        }
    }
    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->{
            var list=level.getServer().getPlayerList();
            list.setViewDistance(distance());
            list.setSimulationDistance(distance());
        });
        var start=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"verdant",-12);
        mount("farbank",SchoolCourtPiece.campus(start,-6),-6);
        view("water",28,6,-27,29,-1,-26);
        time(5410);
        boolean seen=false,tug=false;
        for(int i=0;i<1780 && !delivered;i+=5){
            client.waitTicks(5);
            server(this::look);
            if(arrived && !seen){
                seen=true;
                view("cast",24.4,3.79,-29,28,.26,-26.11);
            }
            if(pulled && !tug){
                tug=true;
                view("line",31.098,2.83,-27.5,28.3,.671,-25.31);
            }
        }
        check(delivered,"still on the edge d2="+closest+" arrived="+arrived+" pulled="+pulled);
        view("store",63,3,-17,67,2,-20);
    }
}
