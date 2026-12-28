package dev.wildercord.world.sites;

import dev.wildercord.cooking.Meals;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Buy the opening pair from all sixteen cooks. Study their signs,
 * the bite-sized versions in the bag, and their actual work cycle.
 * Use the four outer corners of a common in each district. */
public final class KitchenWalkTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 67;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?45:7;}
    private final HashMap<Integer,UUID> homes=new HashMap<>();
    private final HashSet<Integer> fire=new HashSet<>(),wrap=new HashSet<>(),call=new HashSet<>();
    private void watch(GuildSquare g){
        int x=g.x(),z=g.z();
        var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(x-22,1,z-22),pos(x+22,6,z+22)),
            citizen->citizen.kitchen()!=null && citizen.kitchen().square()==g);
        check(people.size()==4,"cooks "+g+" "+people.size());
        double now=level.getGameTime();
        for(var actor:people){
            var f=actor.kitchen();
            int id=f.id();
            var first=homes.putIfAbsent(id,actor.getUUID());
            check(first==null || first.equals(actor.getUUID()),"someone else working at "+f.name());
            check(actor.getName().getString().equals(f.name()),"name "+f);
            check(at(f.counterX(),2,f.counterZ()).is(net.minecraft.world.level.block.Blocks.STRIPPED_MANGROVE_WOOD),"surface "+f);
            check(at(f.counterX(),6,f.post().lz()).is(net.minecraft.world.level.block.Blocks.SEA_LANTERN),"light "+f);
            double along=(actor.getX()-f.post().lx()-.5)*f.side();
            if(!actor.lighting())continue;
            if(f.prepare(now)>.8 && along<-1.59)fire.add(id);
            if(f.finish(now)>.8 && along>1.59)wrap.add(id);
            if(f.calls(now) && abs(along)<.542)call.add(id);
        }
    }
    private void study(GuildSquare g){
        int x=g.x(),z=g.z();
        String town="road"+g.number();
        street(town,x-72,z-70,x+72,z+70,true);
        time(2530);
        view("start",x,12,z+25,x,5,z);
        var c=StreetCook.at(g,0);
        loaded(c.counterX(),2,c.counterZ());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,120);
        view("south",x-19,2.642,z+24,x+23,4.14,z+22);
        view("north",x+17,2.64,z-24,x-27,4.291,z-22);
        view("arms",x+2,7.242,z+33,x,5.243,z+16);
        view("inside",x-5,4,z-10,x+14,3.628,z-9);
        view("oblique",x-25,2.94,z+23,x-7,5,z+17);
        if(g.number()==15){
            view("town",-550,2.62,-384,-502,4.21,-380);
            view("east",-546,3.242,-384,-526,4.196,-385);
        }
        // Leave all four clerks on the clock throughout a full circuit.
        for(int i=0;i<43;i++){
            server(()->watch(g));
            client.waitTicks(12);
        }
        server(()->{
            for(int i=0;i<4;i++){
                var f=StreetCook.at(g,i);
                int k=f.id();
                check(fire.contains(k) && wrap.contains(k) && call.contains(k),
                    f+" cook="+fire.contains(k)+" wrap="+wrap.contains(k)+" call="+call.contains(k));
            }
        });
        for(int i=0;i<4;i++){
            var f=StreetCook.at(g,i);
            var dish=f.dish();
            var label=dish.id();
            int u=f.counterX(),v=f.counterZ(),s=f.side();
            view(label,u-.327*s,4.551,v+6.135*s,u,5.167,v);
            view("sign_"+label,u+.441*s,7.548,v+5.219*s,u,7.381,v+2.046*s);
            world.getServer().waitFor(server->f.prepare(level.getGameTime())>.87,f.period()+64);
            view("stove_"+label,u-3.097*s,4.187,v+2.446*s,u-1.921*s,3.238,v-.562*s);
            meet(f.name(),"ask_"+label,p->p.kitchen()==f);
            pick(0);
            if(i==0)picture("story_"+label);
            pick(i%2);
            if(i==1)picture("wrap_"+label);
            leave();
            server(()->{
                var b=SecondHelping.read(user());
                check(b.source(dish)==f && b.second(dish)==(f.corner()%2==1) && !b.answer(dish),"choice "+dish);
                check(user().getInventory().countItem(Meals.STREET.get(dish))==2,"portions "+dish);
            });
        }
        if(g.number()==15)follow(StreetCook.serving(g,SchoolDish.EMBER));
        time(17800);
        for(int side:new int[]{-1,1}){
            view("blue_"+(side+1),x-14,3.171,z+24*side,x-15,5.374,z+18*side);
            view("night_"+(side+1),x+22,2.69,z+24*side,x-9,4.042,z+21*side);
        }
    }
    private void follow(StreetCook f){
        double x=f.counterX(),z=f.counterZ(),s=f.side();
        view("fire",x-s,3.693,z+3.832*s,x,3.634,z-s);
        client.runOnClient(mc->mc.options.fov().set(51));
        world.getServer().waitFor(server->f.local(level.getGameTime())<.025,530);
        roll("embers",f.period(),(j,t)->{
            double u=j/(double)f.period();
            if(u<.088){
                angle(t,x-2.439*s,6.69+9*u,z+6.545*s,x,7.326,z+1.992*s);
            }else if(u<.299){
                angle(t,x-(3.818-5*u)*s,4.51-.562*u,z+(1.762+.478*u)*s,x-1.841*s,3.204,z-.412*s);
            }else if(u<.429){
                angle(t,x,3.76,z+(5.88-5*u)*s,x,3.541,z-.717*s);
            }else if(u<.59){
                angle(t,x+(.867+u)*s,4.89-u,z+(1.431+u)*s,x+1.878*s,3.184,z-.616*s);
            }else if(u<.92){
                angle(t,x+(1.097-u*1.24)*s,3.48,z+(5.373-3.531*u)*s,x,3.394,z-.563*s);
            }else{
                angle(t,x-3.477*s,3.786,z+(5.28+u)*s,x,4.952,z);
            }
        });
        client.runOnClient(mc->mc.options.fov().set(fieldOfView()));
    }
    private void all(){
        var book=SecondHelping.read(user());
        for(var meal:SchoolDish.ALL){
            check(book.packed(meal) && !book.answer(meal),"packed "+meal);
            check(user().getInventory().countItem(Meals.STREET.get(meal))==2,"packed two "+meal);
        }
        check(book.completed()==0 && user().totalExperience==0,"no reward before return");
    }
    @Override protected void record(){
        for(int id:new int[]{15,56,119,148})study(GuildSquare.get(id));
        check(fire.size()==16 && wrap.size()==16 && call.size()==16,"all kitchen stations");
        server(()->{all();user().setGameMode(GameType.SURVIVAL);});
        client.waitTicks(5);
        client.runOnClient(mc->mc.gui.setScreen(new InventoryScreen(mc.player)));
        client.waitForScreen(InventoryScreen.class);
        client.waitTicks(9);
        picture("menu");
        client.runOnClient(mc->mc.gui.setScreen(null));
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && SecondHelping.read(mc.player).packed(SchoolDish.TIDE),470);
            client.waitTicks(65);
            again.getServer().runOnServer(server->{
                level=server.overworld();
                all();watch(GuildSquare.get(148));
                System.out.println("KITCHEN 16 cooking wrapping calling, 32 portions, 16 signed requests, saved");
            });
        }
    }
}
