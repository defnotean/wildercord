package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.BowlRoad.*;

/** A continuous city clip from the inn to the Hall. Each shot starts
 * before an actual neighbouring pair arrives. No actor is positioned,
 * given a dish, moved or posed by the camera. */
public final class CoveredBowlFilmTest extends SupperJourneyTest {
    @Override protected int fieldOfView(){return 60;}
    @Override protected int distance(){return 10;}
    private static double ease(double j,double from,double to){
        double v=clamp((j-from)/(to-from),0,1);
        return v*v*(3-2*v);
    }
    private void exchange(int id,String title,int length,Shot shot){
        var leg=link(id);
        var next=link(id+1);
        var pair=new AABB(pos(leg.to().x()-3,leg.to().deck(),leg.to().z()-3),
            pos(leg.to().x()+3,leg.to().deck()+4,leg.to().z()+3));
        // Start 32 ticks before the rest, with the actors approaching.
        world.getServer().waitFor(s->{
            var at=leg.beat(level.getGameTime());
            return at.up() && at.local()>=HALF-32 && at.local()<=HALF-26;
        },540);
        boolean[] seen={false};
        roll(title,length,(j,t)->{
            var mark=leg.beat(t);
            if(!mark.up() && mark.local()==31){
                int count=level.getEntitiesOfClass(OathholdCitizen.class,pair,a->a.onBowlRoad() &&
                    (a.runner()==leg || a.runner()==next) && a.lastExchange()==t-15).size();
                check(count==2,"missed "+title+" "+id+" at "+t);
                seen[0]=true;
            }
            shot.pose(j,t);
        });
        check(seen[0],"missed the change "+title);
        System.out.println("FILM passed from "+leg.name()+" to "+next.name());
    }

    private void fromKitchen(){
        view("arch",86,2.79,126,86,4.72,105);
        loaded(86,9,124);
        roll("ward1_oven",116,(i,t)->{
            double a=ease(i,-23,127),b=ease(i,17,104);
            angle(t,86.48-2.533*b,3.18-.502*a,125-14.64*a,86-5.33*b,
                5.25-2.923*b,99+7.43*a);
        });
        view("red",81.3,2.684,103,81.93,2.157,106.2);
        roll("ward2_chop",57,(i,t)->{
            double r=i/56.;
            angle(t,80.786+1.127*r,2.814-.203*r,103.695-.287*r,81.57,2.271,106.453);
        });
        order(0);
    }

    private void river(){
        view("turn",28.8,2.81,57,32,2.284,54);
        client.waitTicks(181);
        exchange(5,"ward3_turn",94,(i,t)->{
            double zoom=ease(i,-11,68),follow=ease(i,60,107);
            angle(t,28.416+1.523*zoom,2.874-.541*zoom,57.78-1.617*zoom+1.29*follow,
                31.61-.777*follow,2.202,54.372);
        });
        view("bridge",0,6.89,57,-3,6.47,54);
        exchange(7,"ward4_crown",116,(i,t)->{
            double cut=ease(i,-22,64),leave=ease(i,77,131);
            angle(t,.731-.986*cut-1.97*leave,6.959-.454*cut+.417*leave,
                57.226-.824*cut+.914*leave,-.083-5.112*leave,6.278,54);
        });
        view("bread",-27,2.874,24,-32,2.404,21);
        roll("ward5_loaf",68,(i,t)->{
            double r=ease(i,-8,79);
            angle(t,-26.301-2.686*r,3.01-.387*r,23.137-2.415*r,-32,3.055-.701*r,21.2-1.881*r);
        });
        speak(23,"bread");
        pick(0);
        leave();
        server(()->check(FamilySupper.bread(FamilySupper.page(user()))==1,"loaf"));
    }

    private void hill(){
        view("stair",-132,3.19,-12,-132,13,-42);
        client.waitTicks(151);
        roll("ward6_climb",117,(i,t)->{
            double r=ease(i,-19,146);
            angle(t,-132.712+1.435*r,2.87+3.231*r,-11-17.72*r,-132,12.23+6.551*r,-43);
        });
        view("landing",-133,10.735,-39.4,-130,10.3,-40);
        exchange(21,"ward7_steps",91,(i,t)->{
            double m=ease(i,-17,88);
            angle(t,-133.774+1.183*m,11.215-.681*m,-38.456-1.958*m,-130,10.242,-40);
        });
        view("rose",-132.5,19.7,-61,-132,21.2,-86);
        roll("ward8_curios",102,(i,t)->{
            double u=ease(i,-23,133),p=ease(i,46,115);
            angle(t,-132+.363*cos(PI*u),19.152+.694*sin(PI*u),-57.68-u*17.01,
                -132-18.172*p,22-2.112*p,-85.3+11*p);
        });
    }

    private void atTable(){
        time(13100);
        view("garden",-151,19.13,-74,-171,21,-74);
        roll("ward9_tables",88,(i,t)->{
            double m=ease(i,-14,112);
            angle(t,-150.976-m*14.87,19.117+.512*sin(PI*m),-74.414+.489*m,
                -175+6.07*m,21-2.673*m,-74-11.73*m);
        });
        speak(7,"supper");
        pick(0);
        pick(0);
        leave();
        server(()->{
            int ink=FamilySupper.page(user());
            check(FamilySupper.served(ink)==1 && !FamilySupper.second(ink,0),"missing ending");
        });
        roll("warda_friends",58,(i,t)->{
            double m=i/57.;
            angle(t,-171.977+1.997*m,19.777-.442*m,-80.43-.373*m,-171.024,18.267,-84.131);
        });
        time(14400);
        view("stage",-132,3.22,-22,-138,4.03,-24);
        server(()->touch(-137,1,-24,Direction.EAST));
        roll("wardb_hens",234,(i,t)->{
            double m=ease(i,0,48)-ease(i,193,258);
            angle(t,-130.163-3.362*m,4.869-.626*m,-22.414-1.811*m,-138,3.121,-24);
        });
    }

    @Override protected void record(){
        street("covered",-211,-161,116,143);
        fromKitchen();
        river();
        hill();
        atTable();
    }
    @Override protected void afterClose(TestWorldSave save){}
}
