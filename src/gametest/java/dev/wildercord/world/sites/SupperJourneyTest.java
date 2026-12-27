package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.world.sites.oathhold.CrewSeat.KITCHEN_X;
import static dev.wildercord.world.sites.oathhold.CrewSeat.KITCHEN_Z;
import static dev.wildercord.world.sites.oathhold.CrewSeat.row;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;

/** Use the normal close, answer, dish and hunger paths. The pans use
 * the block callback. Transfer between districts by camera. */
public final class SupperJourneyTest extends CrewWalkTest {
    private int before;
    private int done;
    private int startXp;
    private int page(){return FamilySupper.page(user());}
    private void speak(int id,String shot){
        var r=CrewSeat.get(id);
        meet(r.name(),shot,c->c.crewSeat()!=null && c.crewSeat().id()==id);
    }
    private void pan(int i,int key){
        int sign=CrewSeat.get(i+1).side();
        touch(KITCHEN_X+6*sign,1,KITCHEN_Z+(key==3?9:row(key)),sign>0?Direction.WEST:Direction.EAST);
    }
    private void order(int i){
        speak(i+1,"cook"+i);
        pick(0);
        if(i==0)picture("recipe");
        leave();
        server(()->{
            check(open(page())==i && steps(page())==0,"order "+i+" ink "+page());
            int waiting=page();
            pan(i,(FamilySupper.pan(i,0)+1)%3);
            pan(i,3);
            check(page()==waiting,"wrong pan changed order");
            for(int step=0;step<4;step++){
                check(steps(page())==step && open(page())==i,"step "+step);
                pan(i,FamilySupper.pan(i,step));
            }
            before|=1<<i;
            check(basket(page())==before && open(page())==-1,"basket "+page());
        });
        client.waitTicks(4);
        check(client.computeOnClient(mc->basket(FamilySupper.page(mc.player))==before),"basket synced "+i);
    }
    private void service(int i){
        speak(i+7,"guest"+i);
        pick(0);
        picture("choice"+i);
        if(i==3){
            leave();
            server(()->check(served(page())==done && (basket(page())&1<<i)!=0,"left before giving"));
            speak(i+7,"again"+i);
            pick(0);
        }
        pick(i&1);
        picture("reply"+i);
        server(()->{
            done|=1<<i;
            check(served(page())==done && second(page(),i)==((i&1)==1),"service "+i);
            check(basket(page())==(ALL^done),"extra portion");
            check(user().totalExperience==startXp+Integer.bitCount(done)*48+(done==ALL?120:0),"experience "+user().totalExperience);
            check(FolkTalk.book(user()).find("table/"+(i+7))==(i%2==0?2:3),"choice recorded");
        });
        leave();
        server(()->{
            var near=new AABB(pos(-178,16,-90),pos(-151,21,-59));
            var answers=level.getEntitiesOfClass(OathholdCitizen.class,near,
                c->c.crewSeat()!=null && c.crewSeat().boat()==i && c.toastTime()>=level.getGameTime()-21);
            check(answers.size()==2,"two sides of the oar "+answers.size()+" at "+i);
        });
        if(i==3 || i==0){
            var s=CrewSeat.get(i+7);
            view("toast"+i,-165+s.side()*1.24,18.71,-74+row(i)+2.556,-165+5.91*s.side(),18.526,-74+row(i));
            speak(17+i,"mate"+i);
            leave();
        }
    }

    @Override protected void record(){
        inn();
        view("from_owl",86,3.33,95,86,5.3,123);
        loaded(86,9,98);
        server(()->{
            user().getInventory().clearContent();
            user().getInventory().setSelectedSlot(8);
            startXp=user().totalExperience;
            check(page()==0,"fresh basket");
            pan(0,0);
            check(page()==0,"no order");
        });
        for(int i:new int[]{0,3,5,2,1,4})order(i);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer supper boats"));
        client.waitTicks(8);
        server(()->check(bread(page())==0 && basket(page())==ALL && served(page())==0,"fresh six"));
        view("packed",86,2.93,119,82,3.64,110);
        oven();
        view("bake",-27,2.8,24,-32,2.49,21);
        loaded(-32,6,21);
        speak(23,"timber");
        pick(0);
        picture("bread");
        leave();
        server(()->check(bread(page())==ALL,"loaves"));
        hall();
        view("long",-165,19.2,-54,-165,21.4,-84);
        loaded(-165,25,-61);
        for(int i:new int[]{3,0,4,2,1,5})service(i);
        server(()->check(served(page())==ALL && basket(page())==0,"at the Hall"));
        speak(7,"return");
        pick(0);
        picture("night");
        pick(1);
        picture("road");
        leave();
        speak(8,"return2");
        pick(0);
        picture("later");
        leave();
        server(()->{
            check(user().totalExperience==startXp+408,"second visit");
            check(user().getInventory().countItem(Items.GOLDEN_CARROT)==6,"single daily gift");
        });
        world.getServer().runCommand("time add 24000");
        client.waitTicks(7);
        server(()->user().getFoodData().setFoodLevel(3));
        speak(9,"return3");
        pick(0);
        pick(0);
        picture("stay");
        leave();
        server(()->{
            check(user().getFoodData().getFoodLevel()>=19 && user().hasEffect(MobEffects.REGENERATION)
                && user().hasEffect(MobEffects.ABSORPTION),"daily meal");
            check(user().getInventory().countItem(Items.GOLDEN_CARROT)==6,"no double gift");
        });
        view("rest",-166,19.7,-74,-171,18.77,-77);
        System.out.println("SIX KEELS six recipes, wrong pans and early exits, six loaves, six paired toasts, 408 XP, two rewards across dawn");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(77);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(served(page())==ALL && basket(page())==0 && bread(page())==ALL,"served on reload");
                for(int i=0;i<6;i++){
                    check(second(page(),i)==(i%2==1),"remembered side");
                    check(FolkTalk.book(user()).find("table/"+(i+7))==(i%2==0?2:3),"remembered conversation "+i);
                }
                check(user().totalExperience==startXp+408,"no repeated XP");
            });
            check(client.computeOnClient(mc->served(FamilySupper.page(mc.player))==ALL),"synced on reload");
            System.out.println("SIX KEELS six choices restored");
        }
    }
}
