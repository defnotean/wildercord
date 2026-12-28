package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Tracked game ticks, including both turns of the pole. No entity
 * poses or clock values are assigned, only the visitor's camera. */
public final class SunRoadTest extends WalkWithStandards {
    private void greet(SunBearer f,String label){meet(f.name(),label,c->c.standard()==f);}
    private void remember(){
        var b=FolkTalk.book(user());
        check(b.find("sun/1")==3 && b.find("sun/2")==5,"rain of petals");
        check(b.find("sun/4")==2 && b.find("sun/3")==4,"the ladder");
        var pin=MarinerChart.pin(LanternRegister.letters(user()));
        check(pin!=null && pin.route()==MarinerRoute.SUPPER && pin.stop()==0,"Ember meal "+pin);
        check(SecondHelping.read(user()).completed()==0,"talking never buys food");
    }
    private void show(SunBearer f,boolean second){
        var a=citizen(f);var b=citizen(f.partner());
        long now=level.getGameTime(),start=a.chorusTime();
        check(start==b.chorusTime() && RoadSalute.age(start,now)>=0 && (start&1)==(second?1:0),"two signatures "+start+" "+b.chorusTime());
        check(a.lighting() && b.lighting(),"pair have the floor");
    }
    private void choose(SunBearer f,boolean second,String label){
        greet(f,label+"_first");
        pick(0);picture(label+"_choice");
        pick(second?1:0);picture(label+"_tell");
        leave();
        greet(f.partner(),label+"_other");
        pick(0);picture(label+"_reply");
        pick(0);picture(label+"_salute");
        server(()->check(citizen(f).chorusTime()<0 && citizen(f.partner()).chorusTime()<0,"wait for the visitor"));
        leave();
        client.waitTicks(2);
        server(()->show(f,second));
    }
    private void south(){
        var f=SunBearer.get(1);
        street("fruit",-54,139,54,263,true);
        time(2940);
        view("sun",1,2.572,207,13,5.47,165);
        loaded(0,0,204);
        checkPair(f);
        greet(f,"ember_early");
        pick(1);picture("ember_sun");
        pick(0);pick(2);picture("ember_chart");leave();
        server(()->{
            check(LanternRegister.guide(user())!=null,"mark kitchen");
            check(FolkTalk.book(user()).find("sun/1")==1,"still to choose");
        });
        checkPair(f);
        choose(f,true,"ember");
        var bird=f.partner();
        var subject=world.getServer().computeOnServer(s->citizen(bird).position());
        double x=subject.x-.5,z=subject.z-.5;
        roll("sunturn",121,(i,t)->{
            double r=i/120.;
            angle(t,x+1.674-2.361*r,2.514+.461*r,z-4.763-.596*sin(PI*r),x,2.521,z);
            if(i==89){
                show(f,true);
                check(subject.distanceTo(citizen(bird).position())<.19,"slipping foot");
            }
        });
        checkPair(f);
        greet(f,"ember_back");pick(1);picture("ember_response");leave();
        server(()->check(FolkTalk.book(user()).find("sun/1")==3,"still remembers my answer"));
    }
    private void north(){
        var f=SunBearer.get(3);
        street("sunward",-59,-279,59,-143,true);
        time(1620);
        view("approach",0,19,-216,0,22,-204);
        loaded(0,17,-204);
        checkPair(f);
        world.getServer().waitFor(s->f.local(level.getGameTime())<.5 && f.stop(level.getGameTime())>=-48
            && f.stop(level.getGameTime())< -39 && citizen(f).lighting() && citizen(f.partner()).lighting(),f.period()*2);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{roll("sunmeet",184,(i,t)->{
            double r=i/183.;
            angle(t,.932-1.864*r,18.591+1.044*pow(2*r-1,2),-215.87+3.943*sin(r*PI),0,19.121+2.1*pow(2*r-1,2),-207);
            if(i==86 || i==126){
                var a=citizen(f);var b=citizen(f.partner());
                check(a.lighting() && b.lighting() && abs(a.distanceTo(b)-4)<.238,"missing counterpart");
            }
        });}finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        view("birds",0,19,-216,0,22,-204);
        choose(f.partner(),false,"dawn");
        client.waitTicks(59);
        server(()->{show(f,false);remember();});
        checkPair(f);
        time(17655);
        view("vigil",0,19,-216,0,22,-204);
        check(roll.size()==4 && new HashSet<>(roll.values()).size()==4,"four named people");
    }
    @Override protected void record(){south();north();}
    @Override protected void afterClose(TestWorldSave save){
        try(var newDay=save.open()){
            var first=SunBearer.get(3);
            var partner=first.partner();
            client.waitFor(mc->mc.player!=null && mc.level!=null,367);
            newDay.getServer().runOnServer(s->{level=s.overworld();remember();});
            newDay.getServer().waitFor(s->citizen(first)!=null && citizen(partner)!=null,350);
            newDay.getServer().runOnServer(s->{
                var a=citizen(first);var b=citizen(partner);
                check(a.standard()==first && b.standard()==partner && a.chorusTime()<0 && b.chorusTime()<0,"reopen the road");
                check(a.workplace().equals(new BlockPos(-11,186,-207)) && b.workplace().equals(new BlockPos(11,186,-207)),"landing");
                System.out.println("SUN ROAD saved two choices and replies, four names, one meal pin, no stale performances");
            });
        }
    }
}
