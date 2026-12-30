package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.QuayVisit.*;

/** Two actual clients, one dedicated test server, two clipped parts of
 * Oathhold. Only the host starts the server. Both reply through the UI.
 * The completed glove is a starting condition from FerrymanTest. */
public final class SharedCounter implements FabricClientGameTest {
    static final BlockPos HOME=new BlockPos(0,169,0);
    static final BlockPos PIN=HOME.offset(LoachRoom.X,9,LoachRoom.Z+3);
    static final SecondHand RETURNED=new SecondHand(4,4,SecondHand.BRASS,false,false,true);
    private QuayVisit visit;
    private TestDedicatedServerContext world;
    private final GuildSquare square=GuildSquare.get(5);
    private UUID pupil,sweep;
    private ServerPlayer firstGuest;

    @Override public void runTest(ClientGameTestContext client){
        visit=new QuayVisit(client);
        if(visit.owner)host();
        else peer();
        visit.terminal(visit.role+"-quay-passed");
    }

    private void peer(){
        int port=Math.toIntExact(visit.await("listen"));
        visit.join(port);
        visit.observe("two_readers",visit.await("shop"),null);
        visit.mark("guest-at-shop",1);

        visit.await("table");
        visit.ready(5);
        visit.mark("guest-in-menu",1);
        visit.await("occupied");
        // Respond to the offer from before the other visitor spoke.
        // We must see the changed situation, never the owner's choices.
        visit.choice(4,1);
        visit.mark("guest-caught-up",1);
        visit.observe("one_promise",visit.await("claimed"),OWNER);
        visit.closePage();
        visit.mark("guest-answered",1);
        visit.await("depart");
        visit.leave();
        visit.mark("guest-left",1);
        visit.await("rejoin");
        visit.join(port);
        visit.observe("return_to_curios",visit.await("returned"),OWNER);
        visit.mark("guest-returned",2);
        visit.await("end");
        visit.leave();
        visit.terminal("peer-disconnected");
    }

    private void host(){
        Properties config=new Properties();
        config.setProperty("server-ip",LOOP);
        // Vanilla stores the configured port, even when asked to bind
        // port zero. Give both clients the same OS-selected local port.
        try(var slot=new java.net.ServerSocket(0,2,java.net.InetAddress.getByName(LOOP))){
            config.setProperty("server-port",Integer.toString(slot.getLocalPort()));
        }catch(java.io.IOException ex){throw new java.io.UncheckedIOException(ex);}
        config.setProperty("level-seed","20261121");
        config.setProperty("level-type","minecraft:flat");
        config.setProperty("max-players","2");
        config.setProperty("view-distance","5");
        config.setProperty("simulation-distance","4");
        config.setProperty("difficulty","peaceful");
        config.setProperty("enforce-secure-profile","false");
        config.setProperty("enable-query","false");
        config.setProperty("enable-rcon","false");
        try(var dedicated=visit.client.worldBuilder().createServer(config)){
            world=dedicated;
            int port=world.computeOnServer(server->{
                check(server.isDedicatedServer() && LOOP.equals(server.getLocalIp()),"not loopback "+server.getLocalIp());
                check(server.getPort()>1023 && server.getPort()<=65535,"wrong port "+server.getPort());
                return server.getPort();
            });
            for(String rule:List.of("gamerule spawn_mobs false","gamerule advance_time false",
                "gamerule advance_weather false","weather clear","time set 225"))world.runCommand(rule);
            try(var link=world.connect()){
                visit.connected();
                // Fabric whitelists its own test client when connect()
                // returns. Admit only our second offline profile beside it.
                world.runOnServer(s->{
                    var players=s.getPlayerList();
                    var profile=new net.minecraft.server.players.NameAndId(GUEST,"WCAuraPeer");
                    check(players.isUsingWhitelist() && players.getWhiteList().add(
                        new net.minecraft.server.players.UserWhiteListEntry(profile))
                        && players.isWhiteListed(profile) && players.getWhiteListNames().length==2,
                        "expected only the two test profiles");
                });
                visit.mark("listen",port);
                world.waitFor(s->player(s,OWNER)!=null && player(s,GUEST)!=null,2500);
                world.runOnServer(s->{
                    var level=s.overworld();
                    firstGuest=player(s,GUEST);
                    check(FerryKnot.book(firstGuest).equals(SecondHand.NEW)
                        && FerryKnot.book(player(s,OWNER)).equals(SecondHand.NEW),"stale test world");
                    shop(s,true);
                    district(level,32,64,63,95);
                    OathholdLaw.registerCityNow(level,HOME.getX(),HOME.getY(),HOME.getZ());
                    FerryKnot.save(player(s,OWNER),RETURNED);
                });
                visit.client.waitTicks(21);
                long entered=pair(false);
                visit.mark("shop",entered);
                visit.observe("two_readers",entered,null);
                visit.await("guest-at-shop");
                workshop();
                visit.mark("depart",1);
                visit.await("guest-left");
                world.waitFor(s->player(s,GUEST)==null,520);
                world.runOnServer(s->check(ticket(s).owns(OWNER) && firstGuest.isRemoved(),
                    "previous connection survived"));
                visit.mark("rejoin",1);
                world.waitFor(s->player(s,GUEST)!=null && player(s,GUEST)!=firstGuest,1800);
                world.runOnServer(s->{
                    check(ticket(s).owns(OWNER) && ticket(s).waiting(),"rejoin stole the meeting");
                    check(!FolkTalk.inConversation(player(s,GUEST)),"stale reply on reconnect");
                    shop(s,false);
                });
                visit.client.waitTicks(28);
                var back=pair(true);
                visit.mark("returned",back);
                visit.observe("return_to_curios",back,OWNER);
                check(visit.await("guest-returned")==2,"no second connection");
                pair(true);
                visit.mark("end",1);
                world.waitFor(s->player(s,GUEST)==null,650);
            }
        }
    }

    private static ServerPlayer player(MinecraftServer server,UUID id){return server.getPlayerList().getPlayer(id);}
    private long pair(boolean returned){
        return world.computeOnServer(s->{
            var a=player(s,OWNER);var b=player(s,GUEST);
            check(s.getPlayerList().getPlayers().size()==2 && a!=null && b!=null && a!=b
                && (b!=firstGuest)==returned && a.level()==s.overworld() && b.level()==s.overworld()
                && a.distanceToSqr(b)<20,"expected two nearby players");
            check(FerryKnot.book(a).equals(RETURNED) && FerryKnot.book(b).equals(SecondHand.NEW),
                "ledger crossed connections");
            return s.overworld().getGameTime();
        });
    }

    private void shop(MinecraftServer s,boolean first){
        for(var id:List.of(OWNER,GUEST)){
            var p=player(s,id);
            p.setGameMode(GameType.CREATIVE);
            var x=45.5+(id.equals(OWNER)?-.922:.922);
            p.teleportTo(s.overworld(),x,170.01,first?87.7:86.9,Set.of(),id.equals(OWNER)?188:172,first?-27:-32,false);
        }
    }

    private static void district(ServerLevel level,int x0,int z0,int x1,int z1){
        for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++){
            level.getChunk(x,z);
            var clip=new BoundingBox(x*16,145,z*16,x*16+15,302,z*16+15);
            var c=new OathholdCanvas(level,clip,HOME.getX(),HOME.getY(),HOME.getZ(),RandomSource.create(101));
            c.fill(x0,-1,z0,x1,0,z1,OathholdCanvas.STONE_BRICKS);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdGreatHall.build(c);
            OathholdAcropolisHalls.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
            OathholdPopulation.build(c);
        }
    }

    private UUID worker(ServerLevel level,int duty){
        var hand=GuildHand.assigned(square,duty);
        var area=new AABB(new BlockPos(square.x(),171,square.z())).inflate(23,5,23);
        var staff=level.getEntitiesOfClass(OathholdCitizen.class,area,a->a.guildHand()==hand);
        check(staff.size()==1,"expected one "+hand.name()+" got "+staff.size());
        return staff.getFirst().getUUID();
    }
    private OathholdCitizen worker(MinecraftServer server,UUID id){
        var entity=server.overworld().getEntity(id);
        check(entity instanceof OathholdCitizen,"missing "+id);
        return (OathholdCitizen)entity;
    }
    private ProofPromise ticket(MinecraftServer s){return guest(worker(s,sweep));}

    private void workshop(){
        world.runOnServer(s->{
            int x=square.x(),z=square.z();
            for(var id:List.of(OWNER,GUEST)){
                var p=player(s,id);
                p.setGameMode(GameType.SPECTATOR);
                p.teleportTo(s.overworld(),x+.5+(id.equals(OWNER)?-2.06:2.06),171.012,z-14.06,
                    Set.of(),id.equals(OWNER)?-85:85,8,false);
            }
            district(s.overworld(),x-24,z-24,x+23,z+23);
            pupil=worker(s.overworld(),1);
            sweep=worker(s.overworld(),4);
        });
        visit.client.waitTicks(47);
        world.runCommand("time set "+(ProofStreet.opens(square)+3));
        world.waitFor(s->{
            var a=worker(s,pupil);var circle=gathered(a);
            return circle!=null && circle.ready();
        },1840);
        world.runOnServer(s->{
            var a=worker(s,pupil);
            for(var id:List.of(OWNER,GUEST)){
                var p=player(s,id);
                p.setGameMode(GameType.SURVIVAL);
                for(int role:new int[]{1,4,5}){
                    var hand=worker(s,worker(s.overworld(),role));
                    var tie=dev.wildercord.folk.Life.toward(hand,id);
                    System.out.println("QUAY standing "+p.position()+" at "+role+" "+hand.position()+
                        " distance "+hand.distanceTo(p)+" rapport "+tie);
                    check(ProofInvite.close(hand,p),"outside circle "+role+" "+hand.willing(p)+" "+
                        hand.hasLineOfSight(p)+" "+p.hasLineOfSight(hand)+" "+Knock.peaceful(p)+" "+Knock.peaceful(hand));
                }
                check(FolkTalk.greet(p,a) && FolkTalk.listening(p,a),"cannot speak to "+pupil+" "+a.position()+" from "+p.position());
            }
        });
        visit.mark("table",1);
        visit.ready(5);
        visit.await("guest-in-menu");
        visit.choice(4,4);
        world.runOnServer(s->{
            var a=worker(s,pupil);var circle=gathered(a);
            check(circle!=null && circle.holds(a,player(s,OWNER)) && !circle.holds(a,player(s,GUEST))
                && FolkTalk.listening(player(s,GUEST),a),"lost the second listener");
        });
        visit.mark("occupied",1);
        visit.await("guest-caught-up");
        world.runOnServer(s->{
            var a=worker(s,pupil);var circle=gathered(a);
            check(circle!=null && circle.holds(a,player(s,OWNER)) && !circle.holds(a,player(s,GUEST))
                && FolkTalk.listening(player(s,OWNER),a),"second reply displaced first visitor");
        });
        visit.choice(0,4);
        visit.choice(1,1);
        world.runOnServer(s->{
            var promise=ticket(s);var a=worker(s,pupil);
            check(promise!=null && promise.owns(OWNER) && !promise.owns(GUEST) && promise.waiting()
                && guest(a)==null && sheet(a).pattern()==1 && sheet(a).equals(sheet(worker(s,sweep))),
                "shared personal promise "+promise);
        });
        var now=pair(false);
        visit.mark("claimed",now);
        visit.observe("one_promise",now,OWNER);
        visit.await("guest-answered");
        visit.closePage();
        world.waitFor(s->!FolkTalk.inConversation(player(s,OWNER)) && !FolkTalk.inConversation(player(s,GUEST)),240);
    }
}
