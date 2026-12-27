package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.GardenBook;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;

/** Two partners tell their stories in a real conversation. Meet them
 * in the opposite order in the book. Plant first. Only earn the road
 * after the sapling has survived and the guide has flown away. */
public final class GardenBookTest extends ReturningGardensTest {
    private static final GardenStreet WALK=GardenStreet.LILAC;
    @Override protected int distance(){return 8;}
    private void turnPage(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(5);
    }
    private void open(int v,String label){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer garden"));
        client.waitForScreen(GardenBook.class);
        client.waitTicks(6);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof GardenBook b &&
            b.street()==WALK && b.stage()==v),"unexpected page at "+label);
        picture("garden_"+label);
    }
    private void voice(Gardener f){
        check(client.computeOnClient(mc->mc.gui.screen() instanceof GardenBook b && b.voice().equals(f.name())),
            "wrong memory "+f.name());
    }
    @Override protected void record(){
        var f=WALK.bed(0);
        var pair=keeper(f);
        bed(WALK,false);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,f.cx()+18.45,170,f.cz()+.5,Set.of(),90,1,false);
        });
        client.waitTicks(19);
        open(0,"empty");
        for(var a:GardenStreet.ALL){
            turnPage(InputConstants.KEY_1+a.ordinal());
            check(client.computeOnClient(mc->mc.gui.screen() instanceof GardenBook b && b.street()==a),"select "+a.name);
        }
        turnPage(InputConstants.KEY_1);
        turnPage(InputConstants.KEY_V);
        picture("garden_unheard");
        turnPage(InputConstants.KEY_V);
        turnPage(InputConstants.KEY_M);
        client.waitFor(mc->mc.gui.screen()==null && Herbarium.pin(mc.player)==f,100);
        picture("garden_guide");
        meet(pair.name(),"meetKeeper",c->c.gardener()==pair);
        pick(0);pick(0);leave();
        meet(pair.other().name(),"meetPartner",c->c.gardener()==pair.other());
        leave();
        open(1,"packet");
        turnPage(InputConstants.KEY_V);
        voice(pair.other());
        picture("garden_partner");
        turnPage(InputConstants.KEY_LEFT);
        voice(pair);
        picture("garden_keeper");
        turnPage(InputConstants.KEY_ESCAPE);
        server(()->touch(f.x(-9,-4),1,f.z(-9,-4),f.outward()));
        open(2,"water");
        turnPage(InputConstants.KEY_ESCAPE);
        server(()->touch(f.x(9,4),1,f.z(9,4),f.outward().getOpposite()));
        open(3,"roots");
        turnPage(InputConstants.KEY_ESCAPE);
        server(()->{
            var p=user();
            check(Herbarium.pin(p)==null,"pin");
            p.setGameMode(GameType.SURVIVAL);
            check(Postbag.grant(p,WALK.road.tokens.getLast()),"no keepsake");
            p.getInventory().setSelectedSlot(8);
            check(!bloom(state(page(p),WALK)),"should need a trip home");
            touch(f.x(9,4),1,f.z(9,4),f.outward().getOpposite());
        });
        client.waitTicks(62);
        open(4,"flower");
        turnPage(InputConstants.KEY_ESCAPE);
        System.out.println("HERBARIUM two voices, eight leaves, guide and all five phases");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && count(page(mc.player))==1,300);
            client.waitTicks(61);
            open(4,"saved");
            turnPage(InputConstants.KEY_V);
            voice(keeper(WALK.bed(0)).other());
            turnPage(InputConstants.KEY_ESCAPE);
            System.out.println("HERBARIUM returned after restart, last neighbour first");
        }
    }
}
