package dev.wildercord.world.sites;

import dev.wildercord.aura.world.KnightPass;
import dev.wildercord.aura.world.OrderDrill;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.OathForm.House;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import java.util.EnumMap;

public final class OrderDrillTest extends FleetWalk {
    private ServerPlayer viewer(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private long previous;
    private Mob alarm;
    private final AABB yard=new AABB(-90,184,-125,-54,193,-74);
    private final EnumMap<House,Mob> people=new EnumMap<>(House.class);
    @Override protected int delay(boolean first){return first?103:21;}
    @Override protected int fieldOfView(){return 55;}
    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }



    private void find(){
        people.clear();
        for(Mob m:level.getEntitiesOfClass(Mob.class,yard)){
            if(m instanceof OathForm.Knight k)people.put(k.house(),m);
        }
        check(people.size()==4,"four patrols "+people);
    }

    private boolean busy(){
        return people.values().stream().allMatch(m->OrderDrill.current(m)!=null);
    }

    private void alarm(){
        world.getServer().waitFor(s->busy(),204);
        server(()->{
            alarm=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
            alarm.setNoAi(true);
            alarm.setPos(-73.5,186,-101.5);
            check(level.addFreshEntity(alarm),"alarm");
        });
        world.getServer().waitFor(s->people.values().stream().anyMatch(m->m.getTarget()==alarm)
            && people.values().stream().allMatch(m->OrderDrill.current(m)==null),124);
        server(()->{
            System.out.println("DRILL Both pairs broke off to defend the yard");
            alarm.discard();
        });
    }

    private void watch(House lead){
        var pass=KnightPass.of(lead);
        int z=lead==House.CHAMPION?-105:-95;
        String name=lead==House.CHAMPION?"door":"heron";
        var first=people.get(lead);
        var second=people.get(pass.reply());
        view(name,-74.51,18.74,z+8.33,-74.51,18.58,z);
        loaded(-74,16,z);
        world.getServer().waitFor(s->{
            var drill=OrderDrill.current(first);
            if(level.getGameTime()%83==0)for(var m:people.values())
                System.out.println("DRILL "+((OathForm.Knight)m).house()+" "+m.position()+" ground "+m.onGround()+
                    " move "+((OathForm.Knight)m).move()+" target "+m.getTarget()+" session "+OrderDrill.current(m));
            if(drill==null || drill.start()<=level.getGameTime())return false;
            s.tickRateManager().setFrozen(true);
            return true;
        },510);
        int[] reacting={0};
        double[] travelled={0,0};
        try{
            client.waitTicks(5);
            var bout=world.getServer().computeOnServer(s->OrderDrill.current(first));
            int one=first.getId(),two=second.getId();
            client.waitFor(mc->mc.level.getEntity(one) instanceof Mob a && bout.equals(OrderDrill.current(a))
                && mc.level.getEntity(two) instanceof Mob b && OrderDrill.current(b)!=null,28);
            for(int i=0;i<=pass.duration();){
                long tick=next();
                if(tick<bout.start())continue;
                int phase=(int)(tick-bout.start());
                check(phase==i,"phase "+phase+" expected "+i);
                server(()->{
                    var other=OrderDrill.current(second);
                    check(bout.equals(OrderDrill.current(first)) && other!=null && other.start()==bout.start()
                        && other.partner()==one && bout.partner()==two,"separated "+phase+" "+first.position()+" "+second.position());
                    for(int n=0;n<2;n++){
                        var m=n==0?first:second;
                        var house=n==0?lead:pass.reply();
                        var expected=pass.mark(house,phase).in(bout.court());
                        check(m.distanceToSqr(expected)<.035,house+" tick "+phase+" "+m.position()+" "+expected);
                        check(m.getHealth()==m.getMaxHealth(),house+" took damage");
                        travelled[n]+=expected.distanceTo(pass.mark(house,phase-1).in(bout.court()));
                    }
                    for(var hit:pass.touches())if(hit.ring() && hit.tick()==phase){
                        int crowd=level.getEntitiesOfClass(OathholdCitizen.class,yard,m->m.spectator()!=0).size();
                        reacting[0]=Math.max(reacting[0],crowd);
                    }
                    viewer().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                });
                client.waitFor(mc->mc.level.getGameTime()==tick,20);
                client.takeScreenshot(TestScreenshotOptions.of(name+"_"+String.format(java.util.Locale.ROOT,"%03d",phase))
                    .disableCounterPrefix());
                if(i%90==0)System.out.println("DRILL "+lead+" "+phase+" watching "+reacting[0]);
                i++;
            }
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
        check(reacting[0]>=6 && Math.min(travelled[0],travelled[1])>8,"audience or feet");
        System.out.println("DRILL "+lead+" "+pass.duration()+" ticks. Crowd "+reacting[0]+" strides "+travelled[0]+" "+travelled[1]);
    }

    @Override protected void record(){
        place("steel",-141,-192,-32,-50,c->{
            highCity(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            find();
        });
        view("arena",-75,22.3,-84,-74,18.51,-102);
        alarm();
        watch(House.CHAMPION);
        watch(House.FALCON);
        view("left",-82,19,-100,-74,18.34,-95);
        view("stands",-77,19,-100,-87,20,-109);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(34);
            again.getServer().runOnServer(s->{level=s.overworld();find();});
            again.getServer().waitFor(s->busy(),180);
            System.out.println("DRILL All four resumed after save and reopen");
        }
    }
}
