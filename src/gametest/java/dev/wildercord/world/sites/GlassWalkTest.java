package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.GlassCourts.*;
import static net.minecraft.world.level.block.Blocks.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;

public class GlassWalkTest extends ANewDay {
    @Override protected int fieldOfView(){return 68;}
    @Override protected int distance(){return 10;}
    @Override protected int delay(boolean first){return first?121:17;}
    protected final BlockPos home=new BlockPos(0,169,0);
    protected void prepare(){
        place("glass",-151,-38,141,118,c->{
            OathholdInnerCore.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().getInventory().clearContent();
        });
        time(2437);
        view("kiln",-109,3.412,-3,-109,11,24);
        loaded(KILN_X+3,CHIMNEY,KILN_Z+2);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,145);
    }

    protected void routes(){
        check(at(KILN_X+3,CHIMNEY,KILN_Z+2).is(SEA_LANTERN),"flue");
        check(at(ATLAS_X,DOME,ATLAS_Z).is(SEA_LANTERN),"owl");
        var fire=new CityFootpath(level,169,-124,1,-94,41).from(-109,0,5);
        var atlas=new CityFootpath(level,169,61,65,110,92).from(65,0,80);
        book(KILN_X+9,1,KILN_Z-9,3);
        book(ATLAS_X+3,3,ATLAS_Z,3);
        fire.near(KILN_X+9,0,KILN_Z-9);
        atlas.near(ATLAS_X+3,2,ATLAS_Z);
        for(int s:new int[]{-1,1}){
            atlas.steps(85+s*12,0,80);
            atlas.steps(85,0,80+s*12);
            atlas.steps(85+5*s,2,80);
            atlas.steps(85,2,80+s*5);
            for(int j:new int[]{-1,1})atlas.near(85+j*17,0,80+s*8);
        }
        for(int i=-1;i<=1;i++){
            check(at(KILN_X+4*i,1,KILN_Z-9).is(i==0?LODESTONE:CHISELED_TUFF_BRICKS),"bar "+i);
            fire.near(KILN_X+4*i,0,KILN_Z-9);
            atlas.near(ATLAS_X-1,2,ATLAS_Z+i);
        }
        System.out.println("PANE all four steps, both lessons, four book stalls, three presses and three charts");
    }
    @Override protected void record(){
        prepare();
        view("wyrm",-109,5.13,2,-109,11.9,24);
        view("fire",-106,2.67,6,-109,10.76,24);
        view("east",-95,7.74,7,-109,11.6,24);
        view("ladle",-115,11.67,9,-110,14,23);
        view("face",-105,16.89,12,-112,18,21);
        view("coil",-124,14.093,42,-109,14,25);
        view("bellows",-107,2.81,12,-113,3,19);
        view("press",-109,3.135,13,-109,2.5,18);
        view("bazaar",-113,2.987,4,-119,2.512,6);
        view("bottles",-102,2.932,9,-98,2.3,6);
        view("roof",-113,27.819,3,-110,11.98,23);
        time(13417);
        view("red",-109,3.991,2,-109,11.471,24);
        time(8164);
        view("avenue",62,2.733,86,85,10.334,80);
        loaded(ATLAS_X,DOME,ATLAS_Z);
        view("owl",59,5.411,80,85,12.847,80);
        view("north",63,3.378,68,85,11.445,80);
        view("flight",65,10.361,80,85,14.841,80);
        view("eyes",70,21.489,78,85,21.786,80);
        view("atlas",72,4.136,81,85,6.981,80);
        view("aisle",75,3.511,80,85,5.883,80);
        view("inside",79,4.632,78,85,5.774,80);
        view("map",81,4.83,80,84,5,80);
        view("stand",83,4.763,75,85,5.026,81);
        view("bookshop",70.955,2.901,78.366,68,2.594,72);
        view("vendors",66,2.634,83,70,2.976,89);
        view("side",83,2.826,94,85,7.79,80);
        view("rear",105,6.69,92,85,12.941,80);
        time(13941);
        view("lamp",65,3.047,80,85,11.956,80);
        server(this::routes);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
