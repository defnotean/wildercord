package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.WardSurvey;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;

public final class WardWalkTest extends OathholdWalk {
    private void streets(){
        var route=new CityFootpath(level,169,-89,7,105,201).from(8,0,104);
        int beds=0,people=0,shops=0,doors=0;
        for(var point:WardSurvey.route()){
            int x=point.x(),y=point.y(),z=point.z();
            switch(point.kind()){
                case BED -> {
                    check(at(x,y,z).getBlock() instanceof BedBlock,"bed in "+point);
                    route.near(x,y-1,z);
                    beds++;
                }
                case SHOP -> {
                    route.steps(x,y-1,z);
                    shops++;
                }
                case PERSON -> {
                    route.steps(x,y-1,z);
                    people++;
                }
                case DOOR -> {
                    check(at(x,y,z).getBlock() instanceof DoorBlock,"lost original entrance "+point);
                    route.near(x,y-1,z);
                    doors++;
                }
            }
        }
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-90,0,5),pos(107,41,202))).size();
        check(shops==40 && doors==4 && people==74 && beds>=62,"incomplete district "+shops+" / "+doors+" / "+people+" / "+beds);
        check(n==people,"census "+people+" found "+n);
        System.out.println("WARD WALK 16 blocks, "+shops+" shops with "+beds+" loft beds, "+doors+" original entrances, "+n+" people");
    }

    @Override protected void record(){
        place("wards",-92,0,108,204,WardSurvey::draw);
        server(this::streets);
        view("whole",-49,63,194,1,9,95);
        loaded(80,5,176);
        view("many",2,68,174,3,4,109);
        view("ship",78,10,192,77,10,176);
        view("shipyard",58,6,186,80,8,174);
        view("keel",73,4,186,82,4,176);
        view("canopy",33,15,184,19,5,175);
        view("cedar",33,5,186,33,6,171);
        view("east",56,7,182,55,11,110);
        view("lodge",18,4,128,42,6,128);
        view("shingles",19,26,107,48,13,131);
        view("ward",-36,28,189,-67,9,174);
        view("cloth",-61,5,193,-65,10,172);
        view("loom",-63,4,177,-70,3,172);
        view("drapers",-51,8,162,-67,6,180);
        view("sunny",-32,14,181,-14,7,181);
        view("yard",-16,7,168,-24,5,187);
        view("street",4,9,104,-77,10,104);
        view("middle",-66,13,133,-63,6,128);
        view("passage",-21,8,104,-16,11,125);
        view("well",99,7,80,80,6,80);
        view("garden",20,8,36,36,9,24);
        view("family",46,7,20,32,8,20);
        view("court",32,4,39,32,7,21);
        view("sky",80,10,52,80,14,32);
        view("orbit",65,13,44,80,15,32);
        view("reader",93,4,38,93,3,46);
        view("ridge",-4,18,71,-16,5,80);
        view("workers",-17,10,39,-16,7,18);
        view("porch",-16,4,32,-16,4,25);
        view("gate",-28,7,29,-34,6,18);
        view("hammer",-64,9,53,-65,11,32);
        view("strike",-78,5,39,-70,7,32);
        view("bellows",-72,18,47,-64,11,30);
        view("steel",-77,4,39,-77,3,46);
        view("lamp",-69,7,76,-62,6,82);
        time(18000);
        view("dark",-62,13,54,-62,10,30);
        view("spokes",70,15,44,80,14,32);
        view("night",7,30,102,85,6,97);
        view("sails",70,11,191,81,13,174);
        view("silk",-72,9,196,-65,6,176);
    }
}
