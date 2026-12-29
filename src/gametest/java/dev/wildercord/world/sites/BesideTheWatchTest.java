package dev.wildercord.world.sites;

import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OathboundHalberdier;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.KnightBeat;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** One controlled, flat section of Clock Road. A connected visitor
 * walks with the keyboard. A second server-side actor tests exclusion
 * only. All contacts use the normal interaction methods. */
public final class BesideTheWatchTest extends BuildingGallery {
    private static final class Other extends FakePlayer {
        Other(ServerLevel l){super(l,new GameProfile(new UUID(5324770,375572),"OtherWalker"));}
    }
    private ServerPlayer p;
    private Other other;
    private OathboundHalberdier lead;
    private OathholdCitizen neighbour;
    private float hurt;
    private boolean done;
    private double distance;
    @Override protected int delay(boolean init){return init?26:5;}
    @Override protected int fieldOfView(){return 71;}
    private void face(Vec3 at){
        client.runOnClient(mc->{
            var d=at.subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)toDegrees(atan2(-d.x,d.z)));
            mc.player.setXRot((float)toDegrees(atan2(-d.y,d.horizontalDistance())));
        });
    }
    private void move(double x,double z){
        var to=pos(x,0,z);
        var prev=client.computeOnClient(mc->mc.player.position());
        face(to.add(0,1.2,0));
        var keys=client.getInput();
        try{
            keys.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var d=to.subtract(mc.player.position());
                mc.player.setYRot((float)toDegrees(atan2(-d.x,d.z)));
                return d.horizontalDistance()<.52;
            },135);
        }finally{keys.releaseKey(o->o.keyUp);}
        client.waitTicks(5);
        distance+=client.computeOnClient(mc->mc.player.position()).distanceTo(prev);
    }
    private void snap(String title){
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("along_"+title).disableCounterPrefix());
        server(()->System.out.println("LANTERN "+title+" knight "+lead.position()+" player "+p.position()+" witness "
                +neighbour.getHealth()+" known "+Life.history(lead).memories()));
    }
    private void caption(String expected){
        client.waitFor(mc->dev.wildercord.client.oathhold.StreetVoices.remark().contains(expected)
                && mc.gui.screen()==null && !mc.gui.hud.isHidden(),22);
    }
    private void post(){
        lead=AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
        KnightBeat.assign(lead,new BlockPos(0,168,-386),-4,1,360);
        lead.snapTo(-.5,169,-3.5,0,0);
        lead.setPersistenceRequired();
        lead.setOnGround(true);
        check(level.addFreshEntity(lead),"guard");
        neighbour=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        neighbour.configure(OathholdCitizenRules.Archetype.TOWNSFOLK,2005,1,396,new BlockPos(3,169,10),4);
        neighbour.snapTo(3.5,169,10.5,106,0);
        neighbour.setNoAi(true);
        neighbour.setHealth(neighbour.getMaxHealth()-6);
        hurt=neighbour.getHealth();
        check(level.addFreshEntity(neighbour),"witness");
        other=new Other(level);
        other.snapTo(-2.5,169,-3.5,0,0);
    }
    @Override protected void record(){
        square("watch",25);
        // The whole four-stop beat must be walkable, including the far
        // pair of posts behind the gallery backdrop.
        server(()->{
            for(int x=-6;x<=6;x++)for(int z=-40;z<=21;z++){
                var footing=new BlockPos(x,168,z);
                if(z< -14 || z>14)level.setBlock(footing,net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(),2);
                if(z== -7)for(int i=1;i<=6;i++)level.setBlock(footing.above(i),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
            }
        });
        world.getServer().runCommand("difficulty normal");
        time(2410);
        view("road",2,1.6,-4,0,1.3,0);
        server(()->{
            p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,1.5,169,-3.5,Set.of(),80,-3,false);
            p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        });
        client.waitTicks(12);
        client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
        server(this::post);
        client.waitTicks(7);
        server(()->check(lead.mobInteract(p,MAIN_HAND)==InteractionResult.SUCCESS,"invitation"));
        caption("Empty hand");
        face(pos(-1,1.6,-2));
        client.waitTicks(34);
        snap("offer");
        client.waitTicks(8);
        server(()->{
            check(lead.mobInteract(p,MAIN_HAND)==InteractionResult.SUCCESS,"accept at "+lead.position()+" "+p.position());
            check(Life.history(lead).last(p.getUUID(),MET)!=null,"did not accept");
            other.snapTo(lead.getX()-1.6,169,lead.getZ(),-89,0);
            lead.mobInteract(other,MAIN_HAND);
            check(Life.history(lead).last(other.getUUID(),MET)==null,"double booking");
        });
        caption("shop side");
        snap("invite");
        move(1,6);
        face(pos(-1,1.3,10));
        snap("toward");
        move(1,9);
        for(int i=0;i<22 && !done;i++){
            client.waitTicks(5);
            server(()->done=Life.history(neighbour).last(lead.getUUID(),MET)!=null);
        }
        face(pos(3,1.32,10));
        caption("Crouch and ask");
        snap("witness");
        check(done,"no interview");
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitTicks(4);
            server(()->{
                check(p.isSecondaryUseActive(),"crouch");
                p.setItemInHand(MAIN_HAND,new ItemStack(Items.BREAD,2));
                check(neighbour.mobInteract(p,MAIN_HAND)==InteractionResult.SUCCESS,"interview");
                check(neighbour.getHealth()==hurt+3 && p.getMainHandItem().getCount()==1,"single loaf");
                check(Life.history(neighbour).last(p.getUUID(),FED)!=null,"neighbour forgot");
                p.getInventory().setSelectedSlot(7);
            });
        }finally{client.getInput().releaseKey(o->o.keyShift);}
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(8);
        caption("supper");
        snap("supper");
        face(pos(-1,1.5,10));
        server(()->{
            check(p.getMainHandItem().isEmpty() && !p.isSecondaryUseActive(),"report");
            check(lead.mobInteract(p,MAIN_HAND)==InteractionResult.SUCCESS,"bring word");
        });
        caption("check back");
        snap("report");
        client.waitTicks(66);
        move(0,-3);
        face(pos(-2,1.4,-3));
        client.waitTicks(70);
        snap("return");
        server(()->{
            var trip=Life.history(lead).last(p.getUUID(),TRIP);
            check(trip!=null && trip.subject().equals("watch_meal"),"incomplete walk");
            check(Life.history(p).last(lead.getUUID(),TRIP)!=null,"missing return");
            check(Life.history(other).last(lead.getUUID(),TRIP)==null,"private result");
            check(distance>21,"short walk "+distance);
            check(Life.history(lead).last(neighbour.getUUID(),PROMISE)!=null,"no promise");
            System.out.println("LANTERN walked "+distance+" blocks and shared one loaf");
        });
        // Stand back while the patrol completes its circuit.
        move(1,17);
        face(pos(1,1.4,10));
        done=false;
        for(int i=0;i<56 && !done;i++){
            client.waitTicks(25);
            server(()->done=Life.history(neighbour).last(lead.getUUID(),HELP)!=null);
        }
        check(done,"watch never came back");
        server(()->{
            var promise=Life.history(lead).last(neighbour.getUUID(),PROMISE);
            var kept=Life.history(lead).last(neighbour.getUUID(),KEPT);
            check(kept!=null && kept.subject().equals("watch_checked")
                && kept.when()>=promise.when()+196,"check-in");
            System.out.println("LANTERN checked on "+neighbour.getName().getString()+" "+(kept.when()-promise.when())+" ticks later");
        });
        snap("checked");
    }
}
