package dev.wildercord.world.sites;

import static net.minecraft.world.level.block.Blocks.*;

public final class InnerFleetTest extends FleetWalk {
    private void routes(){
        var route=new CityFootpath(level,169,557,-109,819,109).from(558,1,0);
        for(int x=558;x<=814;x+=7){
            int j=Math.min(Math.abs(x-729),Math.abs(x-798));
            route.steps(x,Math.max(1,Math.min(7,14-j)),-1);
        }
        vessel(route,626,58,-1,13,8,16,13);
        vessel(route,626,-58,-1,12,8,16,13);
        vessel(route,760,-58,1,10,7,14,12);
        vessel(route,760,58,1,14,8,14,12);
        check(at(758,18,-58).is(DARK_OAK_LOG),"mainmast");
        check(at(760,-1,0).is(WATER) && at(760,-2,0).is(WATER),"deep basin");
        channel(729);
        channel(798);
    }

    @Override protected void record(){
        place("fleet",554,-127,820,127,this::basin);
        server(this::routes);
        view("quay",570,20,11,644,18,-8);
        loaded(628,18,58);
        view("gate",553,10,2,620,11,0);
        view("pan",556,49,2,631,29,0);
        view("mast",617,12,5,627,24,60);
        view("boarding",620,3,12,620,11,51);
        view("crown_sign",620,4.13,1,620,8.3,18);
        view("kite_sign",620,3.884,1,620,7.389,-18);
        view("kites",606,5.133,-7,619,7.42,-18);
        view("up",619,5,29,621,12,51);
        view("water",739,2,-22,724,1,20);
        view("bridge",708,5,-1,738,7,1);
        view("landing",707,10,13,678,12,3);
        view("board",618,11,46,631,12,58);
        view("crane",715,13,21,694,15,9);
        crown();
        kite();
        hart();
        cog();
        view("hart_sign",766,3.784,-11,766,8.771,-27);
        view("bell_sign",766,4.175,12,766,8.507,27);
        view("bell_under",766,3.14,20,766,6.642,27);
        time(18000);
        view("moon",637,13,1,556,12,-1);
        sun("lights",-64,17,36,-30,17,0);
        junk("silk",46,14,-67,0,20,0);
        junk("tiles",-49,24,-30,-30,26,-4);
        hart("prow",68,13,-23,39,19,0);
        green("ore",-61,14,19,-22,12,3);
        view("lantern_line",620,4.109,3,620,7.383,-18);
        view("night",552,18,4,636,15,2);
    }

    private void sun(String n,double x,double y,double z,double a,double b,double c){
        ship("crown_"+n,626,58,-1,x,y,z,a,b,c);
    }
    private void junk(String n,double x,double y,double z,double a,double b,double c){
        ship("kite_"+n,626,-58,-1,x,y,z,a,b,c);
    }
    private void hart(String n,double x,double y,double z,double a,double b,double c){
        ship("hart_"+n,760,-58,1,x,y,z,a,b,c);
    }
    private void green(String n,double x,double y,double z,double a,double b,double c){
        ship("bell_"+n,760,58,1,x,y,z,a,b,c);
    }

    private void crown(){
        sun("pride",78,26,75,0,31,0);
        sun("face",81,19,24,4,29,0);
        sun("east",58,23,-87,4,34,0);
        sun("broad",13,21,89,0,29,0);
        sun("lion",68,21,19,47,18,1);
        sun("prow",58,13,-22,40,19,0);
        sun("poop",-79,18,-24,-32,22,0);
        sun("aft",-61,14,0,-39,21,0);
        sun("long",16,12,3,-21,15,0);
        sun("doors",-6,11,2,-20,12,0);
        sun("bunks",-18,4,-1,1,3,1);
        sun("cargo",11,4,0,17,3,2);
        sun("cabin",-19,10,-1,-27,11,1);
        sun("chart",-30,19,1,-38,19,0);
        sun("deck",-14,19,-7,20,9,0);
        sun("canvas",23,38,3,-1,34,0);
        sun("high",53,82,73,1,29,0);
    }
    private void kite(){
        junk("fan",36,27,-81,0,27,0);
        junk("isles",46,17,81,0,27,0);
        junk("silhouette",74,16,-53,0,28,0);
        junk("rig",-16,74,-61,-3,25,0);
        junk("red",7,12,2,-31,20,0);
        junk("pagoda",-13,20,5,-32,24,0);
        junk("inside",-24,19,1,-33,20,0);
        junk("sail",-3,19,-16,-13,34,12);
    }
    private void hart(){
        hart("race",51,16,79,4,27,0);
        hart("foam",71,15,-64,1,28,0);
        hart("white",4,14,88,1,25,0);
        hart("horns",71,23,17,44,24,0);
        hart("green",-59,9,-61,-10,14,0);
        hart("wind",-31,18,-2,31,21,0);
        hart("journal",-8,11,4,-13,9,1);
    }
    private void cog(){
        green("tree",78,21,19,3,24,0);
        green("grain",76,19,-53,1,24,0);
        green("weigh",-64,17,68,0,20,0);
        green("brass",-53,10,-5,-34,8,0);
        green("load",-14,20,-15,-28,21,-1);
        green("cargo",9,4,-1,18,3,3);
        green("sail",28,17,-16,2,31,-5);
        green("entire",-19,72,71,0,22,0);
    }
}
