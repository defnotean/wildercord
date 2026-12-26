package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

/** Follow one uninterrupted cast a tick at a time, then keep a count of
 * the catch as the same resident goes to market and returns to the pier. */
public final class AnglingTest extends FleetWalk {
    private OathholdCitizen angler;
    private long previous;
    private UUID person;
    private int saved;
    private ServerPlayer visitor(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void reel(){
        long line=0;
        for(int t=0;t<1280;t+=3){
            client.waitTicks(3);
            line=world.getServer().computeOnServer(s->{
                long code=angler.line();
                long age=level.getGameTime()-QuayAngler.start(code);
                if(code==0 || age>5 || QuayAngler.fish(code)==0)return 0L;
                s.tickRateManager().setFrozen(true);
                return code;
            });
            if(line!=0)break;
        }
        check(line!=0,"no live bite");
        final long cast=line;
        try{
            client.waitTicks(4);
            int count=world.getServer().computeOnServer(s->angler.basket());
            int frames=0;
            for(int j=0;j<=QuayAngler.CAST;j++){
                long tick=next();
                int t=(int)(tick-QuayAngler.start(cast));
                if(t>=QuayAngler.CAST)break;
                server(()->{
                    check(angler.line()==cast,"interrupted at "+t);
                    check(angler.basket()==count+(t<QuayAngler.LAND?0:1),"stock on "+t+" = "+angler.basket());
                    visitor().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                });
                client.waitFor(mc->mc.level.getGameTime()==tick
                    && mc.level.getEntity(angler.getId()) instanceof OathholdCitizen person && person.line()==cast,20);
                client.takeScreenshot(TestScreenshotOptions.of("rod_"+String.format(Locale.ROOT,"%03d",t)).disableCounterPrefix());
                frames++;
            }
            check(frames>=176,"short cast "+frames);
            System.out.println("OSIER cast "+frames+" frames, one landed at "+QuayAngler.LAND);
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
    }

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

    private void trace(){
        server(()->System.out.println("OSIER walk "+angler.position()+" target "+angler.getNavigation().getTargetPos()+
            " trips "+angler.marketTrips()+" basket "+angler.basket()+" casting "+(angler.line()!=0)));
    }

    private void trade(){
        var p=visitor();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,71.5,170,245.5,Set.of(),90,13,false);
        var hand=InteractionHand.MAIN_HAND;
        p.setItemInHand(hand,new ItemStack(Items.WHEAT_SEEDS,2));
        int count=angler.basket();
        check(count>0,"no fish");
        angler.mobInteract(p,hand);
        check(count==angler.basket() && p.getMainHandItem().getCount()==2,"short payment");
        p.setItemInHand(hand,new ItemStack(Items.WHEAT_SEEDS,5));
        var inv=p.getInventory();
        int n=inv.countItem(Items.SALMON)+inv.countItem(Items.COD)+inv.countItem(Items.COOKED_COD);
        angler.mobInteract(p,hand);
        check(angler.basket()==count-1 && p.getMainHandItem().getCount()==2,"spent");
        check(inv.countItem(Items.SALMON)+inv.countItem(Items.COD)+inv.countItem(Items.COOKED_COD)==n+1,"portion");
        p.setGameMode(GameType.SPECTATOR);
    }

    @Override protected void record(){
        place("angling",20,192,163,311,WillowWalkTest::build);
        view("dawn",56,5,239,75,5,246);
        loaded(75,1,252);
        server(()->{
            angler=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(46,-4,232),pos(96,10,269)))
                .stream().filter(p->p.basket()>=0 && p.workplace().getX()==70).findFirst().orElseThrow();
            person=angler.getUUID();
            System.out.println("OSIER following "+angler.getName().getString()+" "+angler.position());
        });
        view("rod",75.3,2.88,241.3,70,2.36,242.5);
        reel();
        view("wharf",74,4,239,71,3,246);
        boolean delivered=false;
        int prior=world.getServer().computeOnServer(s->angler.marketTrips());
        for(int i=0;i<1000;i+=5){
            client.waitTicks(5);
            if(i%80==0)trace();
            delivered=world.getServer().computeOnServer(s->angler.distanceToSqr(82.5,170,256.5)<.85);
            if(delivered)break;
        }
        server(()->System.out.println("OSIER delivery "+angler.position()+" "+angler.basket()));
        check(delivered,"missed market");
        view("stall",80,3.1,259,83,2,255);
        boolean returned=false;
        for(int i=0;i<435;i+=5){
            client.waitTicks(5);
            if(i%40==0)trace();
            returned=world.getServer().computeOnServer(s->angler.marketTrips()>prior &&
                angler.line()!=0 && angler.distanceToSqr(70.5,170,245.5)<1);
            if(returned)break;
        }
        check(returned,"did not return");
        server(this::trade);
        time(14300);
        client.waitTicks(15);
        server(()->{
            check(angler.line()==0,"working through curfew");
            saved=angler.basket();
            check(saved>0,"lost second catch");
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(45);
            again.getServer().runOnServer(s->{
                var e=s.overworld().getEntity(person);
                check(e instanceof OathholdCitizen p && p.line()==0 && p.basket()==saved,"stock on reopen "+e);
                System.out.println("OSIER reopened stock "+saved);
            });
        }
    }
}
