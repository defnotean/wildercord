package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.OuterWorkshop.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Check the four workshops against their actual neighbors. */
public final class HighStreetWalkTest extends FleetWalk {
    private OuterWorkshop q;
    private int x(int u){return q.x(u);}
    private int z(int v){return q.z(v);}

    static void build(OathholdCanvas c){
        OathholdOuterLandmarks.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }

    private void route(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,x(0)-26,z(0)-26,x(0)+26,z(0)+26)
            .from(x(0),0,z(24));
        int count=0;
        for(var r:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(r.lx()-x(0))>23 || Math.abs(r.lz()-z(0))>24)continue;
            path.steps(r.lx(),r.ly()-1,r.lz());count++;
        }
        check(count==(q==WEIGHHOUSE?17:16),"staff "+q+" "+count);
        for(int i=-23;i<=23;i++){
            path.steps(x(i),0,z(16));
            for(int j=-24;j<=-20;j++)path.steps(x(i),0,z(j));
        }
        for(int u:new int[]{-19,19})for(int v=-24;v<=24;v++)path.steps(x(u),0,z(v));
        book(x(-4),1,z(14),2);
        book(x(5),1,z(-18),1);
        path.near(x(-4),0,z(14));
        path.near(x(4),0,z(14));
        path.near(x(5),0,z(-18));
        check(at(x(4),1,z(14)).is(GILDED_BLACKSTONE),"marker");
        switch(q){
            case BREADHOUSE -> {
                path.steps(x(0),11,z(0));
                path.steps(x(0),11,z(-16));
                path.steps(x(0),0,z(-4));
            }
            case GLASSHOUSE -> {
                for(int i:new int[]{-1,1}){
                    path.steps(x(i*8),0,z(-2));
                    for(int u=6;u<=14;u++)check(at(x(i*u),0,z(13)).is(WATER),"pool");
                }
            }
            case BELLHOUSE -> {
                for(int v=-18;v<=17;v++)path.steps(x(0),0,z(v));
                check(at(x(4),2,z(14)).is(BELL),"sister");
            }
            case WEIGHHOUSE -> {
                for(int i:new int[]{-1,1})path.steps(x(i*10),0,z(-5));
            }
        }
        System.out.println("WINTER "+q+" reached "+count+" posts, book, control, rear ledger and four through streets");
    }

    private void scene(String name,int u,double h,int v,int a,double ty,int b){
        String tag=q.name().toLowerCase(java.util.Locale.ROOT)+"_"+name;
        if(name.equals("street") || name.equals("gallery")){
            // These are working pavements. Move the observer if someone's
            // face is at the camera, leaving every resident on their route.
            var spot=world.getServer().computeOnServer(s->{
                for(int delta:new int[]{0,-1,1,-2,2,-3,3})for(double offset:new double[]{0,.72,-.39}){
                    var p=pos(x(u+delta),h+offset,z(v));
                    var box=new net.minecraft.world.phys.AABB(p,p).inflate(.84,.91,.84);
                    if(!level.noCollision(new net.minecraft.world.phys.AABB(p,p).inflate(.14)) ||
                        !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,box,e->!e.isSpectator()).isEmpty())continue;
                    return new double[]{x(u+delta),h+offset,z(v)};
                }
                throw new AssertionError("no sightline on "+tag);
            });
            view(tag,spot[0],spot[1],spot[2],x(a),ty,z(b));
        }else view(tag,x(u),h,z(v),x(a),ty,z(b));
    }

    private void district(OuterWorkshop site){
        q=site;
        server(this::route);
        scene("perch",-21,43,34,2,9,0);
        loaded(x(4),2,z(14));
        client.waitFor(mc->WorkshopDay.current(mc.player)!=null,45);
        scene("front",0,3.48,25,0,q==BREADHOUSE?16:12,1);
        scene("tile",0,5.84,29,0,14,3);
        scene("side",-12,3.62,26,2,9,4);
        scene("right",11,10.13,27,-3,12,-1);
        scene("street",0,2.615,19,-3,4,3);
        scene("book",-5,3,16,-4,2,14);
        scene("behind",16,4,-22,0,7,-10);
        switch(q){
            case BELLHOUSE -> {
                scene("coals",-9,3,11,-12,4,4);
                scene("hook",5,5,17,14,5,8);
                scene("rope",0,3,-12,0,14,5);
            }
            case GLASSHOUSE -> {
                scene("flowers",1,3,5,-1,11,-6);
                scene("leaves",7,3,-4,0,9,0);
                scene("pool",-16,3,15,-5,4,12);
                scene("cuttings",14,3,12,13,3,6);
            }
            case BREADHOUSE -> {
                scene("stairs",1,3,-2,4,5,-8);
                scene("gallery",0,14.018,-2,8,5,10);
                scene("crust",6,3.14,13,12,3,6);
                scene("east",11,4,25,0,19,-1);
            }
            case WEIGHHOUSE -> {
                scene("papers",3,3,-3,12,4,-12);
                scene("ingots",0,4,21,0,11,6);
                scene("first",5,3,13,11,3,9);
            }
        }
        time(16100);
        scene("dark",-5,4,24,0,13,-1);
        time(1860);
    }

    @Override protected void record(){
        place("north",-139,-750,139,-556,HighStreetWalkTest::build);
        district(BELLHOUSE);
        district(GLASSHOUSE);
        view("winter",0,52,-722,0,0,-662);
        place("south",-139,538,139,750,HighStreetWalkTest::build);
        district(BREADHOUSE);
        district(WEIGHHOUSE);
        view("summer",3,57,741,0,0,657);
    }
}
