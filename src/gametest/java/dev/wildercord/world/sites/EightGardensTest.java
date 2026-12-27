package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import static dev.wildercord.world.sites.oathhold.LoftWatch.*;

/** Grow all eight before coming to the choir. The last light is used
 * twice. No accidental second payment while a player is kneeling. */
public final class EightGardensTest extends HouseOfWingsTest {
    @Override protected void record(){
        for(var g:GardenStreet.ALL)raise(g);
        server(()->check(count(page(user()))==8,"eight gardens"));
        hall();
        int[] xp={0};
        server(()->xp[0]=user().totalExperience);
        for(int j=0;j<3;j++){
            light(j);
            kneel(j,"flight"+j);
            client.waitTicks(99);
        }
        server(()->check(verse(user())==3 && user().totalExperience==xp[0]+120,"should wait for a return"));
        light(2);
        kneel(3,"pipes");
        for(int j=0;j<5;j++){
            client.waitTicks(13);
            picture("eight_moths"+j);
        }
        client.waitTicks(157);
        touchPearl(2);
        client.waitTicks(61);
        server(()->check(verse(user())==4 && user().totalExperience==xp[0]+280,"ending repeated"));
        System.out.println("WINGS all eight in flower, return and no second payment");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && verse(mc.player)==4 && count(page(mc.player))==8,278);
            client.waitTicks(21);
            picture("eight_saved");
        }
    }
}
