package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.OwlBook;
import dev.wildercord.compat.McWorldgen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.masters.MasterSites;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.SeventhPane.*;

/** From a natural Oathhold to an unmodified Star Terrace on the
 * same seed and back. Camera transfer replaces the long walk. No
 * teleported or summoned student, preset witness bit or trophy. */
public final class OwlRoadTest implements FabricClientGameTest {
    private static final GlassRoad ROAD=GlassRoad.SKY;
    private static void check(boolean good,String note){if(!good)throw new AssertionError("ATLAS "+note);}
    private static ServerPlayer guest(MinecraftServer s){return s.getPlayerList().getPlayers().getFirst();}
    private static void near(ServerPlayer p,BlockPos at,float yaw,float pitch){
        p.teleportTo(p.level(),at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),yaw,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private static void press(ServerPlayer p,BlockPos home){
        p.setGameMode(GameType.SURVIVAL);
        int xp=p.totalExperience;
        for(int j=0;j<4;j++){
            var key=hammer(home,due(j));
            near(p,key.north(2),0,25);
            var hit=new BlockHitResult(Vec3.atCenterOf(key),Direction.NORTH,key,false);
            check(UseBlockCallback.EVENT.invoker().interact(p,p.level(),InteractionHand.MAIN_HAND,hit)==InteractionResult.SUCCESS,"press "+j);
            check(stage(ink(p))==j+1,"order");
            check(p.totalExperience==xp+(j==3?50:0),"payment at strike "+j);
        }
        p.setGameMode(GameType.SPECTATOR);
    }
    private static void read(ClientGameTestContext c,TestSingleplayerContext world,BlockPos home,boolean returning){
        var table=table(home);
        var host=world.getServer();
        host.runOnServer(s->{
            var p=guest(s);
            p.setGameMode(GameType.SURVIVAL);
            near(p,table.west(2),-90,-6);
        });
        c.waitTicks(21);
        // Discovery advancements (including the school) have their own rewards.
        int xp=host.computeOnServer(s->guest(s).totalExperience);
        c.getInput().pressKey(o->o.keyUse);
        c.waitForScreen(OwlBook.class);
        c.waitTicks(7);
        if(!returning)c.getInput().pressKey(InputConstants.KEY_7);
        c.waitTicks(12);
        check(c.computeOnClient(mc->mc.gui.screen() instanceof OwlBook book && book.selection()==ROAD.slot &&
            book.listening(ROAD.slot)==returning && book.lit()==(returning?ROAD.bit:0)),"school on page");
        OathholdMegacityTest.shot(c,returning?"owl_signed":"owl_destination");
        c.getInput().pressKey(returning?InputConstants.KEY_ESCAPE:InputConstants.KEY_M);
        c.waitTicks(9);
        host.runOnServer(s->check(guest(s).totalExperience==xp+(returning?50:0),"payment at chart"));
    }

    private static SchoolCourtPiece campus(ServerPlayer p){
        var level=p.level();
        var pos=OwlCompass.target(p);
        check(pos!=null && OwlCompass.pin(p)==ROAD.slot,"missing pin");
        var registry=level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var target=registry.getOrThrow(ResourceKey.create(Registries.STRUCTURE,Wildercord.id(MasterSites.IDS.get(ROAD.slot))));
        int cx=pos.getX()>>4,cz=pos.getZ()>>4;
        level.getChunk(cx,cz);
        var starts=McWorldgen.startsForStructure(level.structureManager(),cx,cz,st->st==target.value());
        check(!starts.isEmpty(),"empty school "+pos);
        for(var part:starts.getFirst().getPieces())if(part instanceof SchoolCourtPiece site){
            var center=site.localPosition(0,0,0);
            if(Math.hypot(center.getX()-pos.getX(),center.getZ()-pos.getZ())<55)continue;
            check(GlassRoad.school(site.school())==ROAD,"misaddressed "+site.school());
            System.out.println("ATLAS found "+site.school()+" target "+pos+" campus "+center);
            return site;
        }
        throw new AssertionError("No campus at "+pos);
    }

    static String introduce(ServerPlayer p,BlockPos campus){
        var level=p.level();
        var students=level.getEntitiesOfClass(SectMember.class,new AABB(campus).inflate(123,31,123),
            m->m.resident() && m.isAlive() && !m.isSleeping());
        p.setGameMode(GameType.CREATIVE);
        for(var m:students){
            if(!m.isAlive() || m.isSleeping())continue;
            double floor=Math.rint(m.getY());
            for(int i=0;i<8;i++){
                double angle=i*Math.PI/4;
                var spot=new Vec3(m.getX()+2.04*Math.sin(angle),floor,m.getZ()-2.04*Math.cos(angle));
                var box=p.getBoundingBox().move(spot.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                p.teleportTo(level,spot.x,spot.y,spot.z,Set.of(),(float)Math.toDegrees(angle),9,false);
                if(!p.hasLineOfSight(m))continue;
                p.setGameMode(GameType.SURVIVAL);
                m.mobInteract(p,InteractionHand.MAIN_HAND);
                if(FolkTalk.listening(p,m))return m.getName().getString();
            }
        }
        throw new AssertionError("No one to talk to among "+students.size());
    }
    /** Returning with a pupil's name should also grow a flower.
     * This one uses the real school on the map and a naturally
     * generated street. Never grant an item or manufacture a visit. */
    private static void garden(ClientGameTestContext c,TestSingleplayerContext world,BlockPos home,String name){
        var bank=GardenStreet.ASTER;
        var f=bank.bed(0);
        var role=Gardener.get(f.id()*2+1);
        var spot=f.at(home,0,1,0);
        var host=world.getServer();
        int x=spot.getX(),y=spot.getY(),z=spot.getZ();
        OathholdMegacityTest.lookAt(c,world,x-19,y+1,z,x+17,y+3,z,9,64);
        host.waitFor(s->!s.overworld().getEntitiesOfClass(OathholdCitizen.class,new AABB(spot).inflate(30),
            a->a.gardener()==role).isEmpty(),290);
        host.runOnServer(s->{
            var p=guest(s);
            var l=p.level();
            var m=l.getEntitiesOfClass(OathholdCitizen.class,new AABB(spot).inflate(30),
                a->a.gardener()==role).getFirst();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.setItemInHand(InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
            near(p,new BlockPos(m.getBlockX(),spot.getY(),z),0,0);
            m.mobInteract(p,InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(p,m),"at the potting table "+m.getName().getString());
            check(SeedBook.page(p)==0,"unexpected seed "+SeedBook.page(p));
        });
        c.waitForScreen(ConversationScreen.class);
        c.waitTicks(8);
        for(int i:new int[]{InputConstants.KEY_2,InputConstants.KEY_1,InputConstants.KEY_1,InputConstants.KEY_2}){
            c.getInput().pressKey(i);
            c.waitTicks(6);
            if(i==InputConstants.KEY_2 && c.computeOnClient(mc->SeedBook.page(mc.player)==0))
                OathholdMegacityTest.shot(c,"owl_news");
        }
        c.getInput().pressKey(InputConstants.KEY_ESCAPE);
        c.waitTicks(5);
        host.runOnServer(s->{
            var p=guest(s);
            check(SeedBook.state(SeedBook.page(p),bank)==2,"morning star seeds");
            int xp=p.totalExperience;
            for(var key:new BlockPos[]{f.well(home),f.pot(home)}){
                var front=key.equals(f.well(home))?Direction.NORTH:Direction.SOUTH;
                near(p,key.relative(front,2),front==Direction.NORTH?0:180,18);
                var use=new BlockHitResult(Vec3.atCenterOf(key),front,key,false);
                check(UseBlockCallback.EVENT.invoker().interact(p,p.level(),InteractionHand.MAIN_HAND,use)==InteractionResult.SUCCESS,
                    "planting "+key);
            }
            check(SeedBook.count(SeedBook.page(p))==1 && p.totalExperience==xp+70 && Postbag.record(p)==0,
                "first-hand bloom");
            check(GardenShade.street(GardenShade.stem(p))==bank && GardenShade.rain(GardenShade.stem(p)),"flower on coat");
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("ATLAS "+name+" came home to Starwell. Morning Star, 70 XP, no keepsake");
        });
        c.waitTicks(57);
        var at=f.pot(home);
        OathholdMegacityTest.lookAt(c,world,at.getX()+1,at.getY()+2,at.getZ()-3,
            at.getX(),at.getY()+2,at.getZ(),9,56);
        OathholdMegacityTest.shot(c,"owl_starwell");
        c.runOnClient(mc->mc.player.connection.sendCommand("adventurer garden"));
        c.waitForScreen(dev.wildercord.client.oathhold.GardenBook.class);
        c.waitTicks(8);
        check(c.computeOnClient(mc->mc.gui.screen() instanceof dev.wildercord.client.oathhold.GardenBook book &&
            book.street()==bank && book.stage()==4 && book.witness().equals(name)),"signed garden book");
        OathholdMegacityTest.shot(c,"owl_garden_book");
        c.getInput().pressKey(InputConstants.KEY_ESCAPE);
        c.waitTicks(7);
    }
    static BlockPos visitStarTerrace(ClientGameTestContext c,TestSingleplayerContext world,BlockPos home){
        int ox=home.getX(),by=home.getY(),oz=home.getZ();
        var host=world.getServer();
        OathholdMegacityTest.lookAt(c,world,ox-109,by+2,oz+1,ox-109,by+12,oz+23,8,67);
        OathholdMegacityTest.shot(c,"owl_furnace");
        host.runOnServer(s->press(guest(s),home));
        OathholdMegacityTest.lookAt(c,world,ox+61,by+2,oz+80,ox+85,by+13,oz+80,8,67);
        OathholdMegacityTest.shot(c,"owl_hall");
        read(c,world,home,false);
        host.waitFor(s->OwlCompass.target(guest(s))!=null || !OwlCompass.searching(guest(s)),780);
        var field=host.computeOnServer(s->{
            var p=guest(s);
            p.setGameMode(GameType.SPECTATOR);
            return campus(p);
        });
        var at=field.localPosition(0,2,0);
        var view=field.localPosition(-13,8,-17);
        OathholdMegacityTest.lookAt(c,world,view.getX(),view.getY(),view.getZ(),at.getX(),at.getY(),at.getZ(),10,74);
        OathholdMegacityTest.shot(c,"owl_school");
        host.waitFor(s->!s.overworld().getEntitiesOfClass(SectMember.class,new AABB(at).inflate(83,31,83),
            SectMember::resident).isEmpty(),364);
        return at;
    }
    @Override public void runTest(ClientGameTestContext c){
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            var home=new BlockPos(ox,by,oz);
            var host=world.getServer();
            var at=visitStarTerrace(c,world,home);
            String name=host.computeOnServer(s->introduce(guest(s),at));
            c.waitForScreen(ConversationScreen.class);
            c.waitTicks(11);
            c.getInput().pressKey(InputConstants.KEY_4);
            c.waitTicks(13);
            OathholdMegacityTest.shot(c,"owl_teacher");
            host.runOnServer(s->{
                var p=guest(s);
                check((ink(p)&ALL)==ROAD.bit && lamps(ink(p))==0 && Postbag.record(p)==0,"only a first-hand story");
                check(OwlCompass.pin(p)<0,"arrived");
                p.setGameMode(GameType.SPECTATOR);
            });
            c.getInput().pressKey(InputConstants.KEY_ESCAPE);
            OathholdMegacityTest.lookAt(c,world,ox+70,by+1,oz+80,ox+85,by+7,oz+80,8,68);
            read(c,world,home,true);
            host.runOnServer(s->check(lamps(ink(guest(s)))==ROAD.bit,"one lamp"));
            garden(c,world,home,name);
            System.out.println("ATLAS heard "+name+" at a natural school, lit one lamp at a natural city, no keepsakes");
        });
    }
}
