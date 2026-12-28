package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.RailLesson;
import static java.lang.Math.*;

/** The continuous clock is shared across spectators and visitors. */
public final class FerrymanReelTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 61;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?72:19;}
    private void moves(int s,String tag){
        view(tag,-537+2.42*s,3.3,s*49.734,-537,2.98,s*55.3);
        loaded(-537,0,s*53);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,236);
        int total=4*RailLesson.LENGTH;
        world.getServer().waitFor(host->{
            var f=RailLesson.frame(s,level.getGameTime());
            return f.age()>=54 && f.age()<=57 && f.form()==RailLesson.act(s,3);
        },total+24);
        roll(tag,total,(i,t)->{
            double v=i/(total-1.0);
            double a=2*PI*v;
            var motion=RailLesson.frame(s,t);
            double up=sin(a)*sin(a);
            double x=3.168*cos(a);
            double z=52.32-3.068*up;
            angle(t,-537+x*s,2.626+1.266*up+.434*sin(a),s*z,-537+.237*x*s,
                2.387+.375*up+.178*(s+1),s*55.161);
            if(i%32==0)System.out.println("GLOVES "+tag+" "+i+" "+motion);
        });
    }
    @Override protected void record(){
        street("lessons",-577,-86,-495,86,true);
        time(3856);
        view("slip",-524,5.44,-45,-537,6,-54);
        moves(-1,"boom");
        time(14329);
        moves(1,"keel");
        street("curios",-14,43,79,120,true);
        view("window",26.162,3.156,71.44,34,3.48,78);
        loaded(34,1,78);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,236);
        roll("loach",210,(i,t)->{
            double v=i/209.;
            double a=v*2*PI;
            double offset=-cos(v*PI);
            angle(t,29.907+1.058*cos(a),2.542+.649*sin(a)*sin(a)+.166*sin(a),78+offset*6.581,
                34,2.584+.233*sin(a*2),78+offset*6.018);
        });
    }
    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && Playbill.watching(mc.player)!=null,434);
            again.getServer().waitFor(s->{
                var town=s.overworld();
                var box=new net.minecraft.world.phys.AABB(26,168,70,39,176,92);
                return town.getEntitiesOfClass(dev.wildercord.world.sites.oathhold.OathholdCitizen.class,box,
                    a->a.curio()!=null && a.curio().side()==0).size()==2;
            },333);
        }
    }
}
