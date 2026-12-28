package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LongRound.*;

/** Walk the westbound leg from Orlo to Yve using the movement key.
 * Transfer between the stripes for the six other deliveries. The
 * seventh ends at the orchard. Save the return run half finished. */
public final class LongRoundTest extends CrewWalkTest {
    private static final BlockPos BASE=new BlockPos(0,169,0);
    private UUID keeper;
    private int initial,bestWalk;
    private Vec3 first;
    private double height;
    private double speed;
    private static BlockPos mark(int i){return BASE.offset(RingRunner.get(i).arch());}
    private static int x(int i){return mark(i).getX();}
    @Override protected int fieldOfView(){return 66;}
    @Override protected int distance(){return 10;}
    private void visit(int n,String tag){
        var f=RingRunner.get(n);
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            user().teleportTo(level,x(n)-4.5,174,943,Set.of(),178,10,false);
        });
        loaded(x(n),0,935);
        server(()->{
            var residents=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark(n)).inflate(35,6,26),
                c->c.ringRunner()==f);
            check(residents.size()==1,"runner "+n+" count "+residents.size());
            var a=residents.getFirst();
            check(a.getName().getString().equals(f.name()),"runner name");
            if(n==2 && keeper==null){
                keeper=a.getUUID();
                first=a.position();
            }
        });
        meet(f.name(),"round_"+tag,c->c.ringRunner()==f);
    }

    private void stand(int x,int z){
        server(()->{
            var player=user();
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(level,x+.5,170,z+.5,Set.of(),90,-8,false);
        });
    }
    private void take(int i,boolean west){
        visit(i,"parcel_"+i);
        pick(0);
        if(i==2)picture("round_choice");
        pick(west && RingRunner.get(i).ahead(3)!=null?1:0);
        if(i==2 || i==8)picture("round_outward_"+i);
        leave();
        stand(x(i)+(west?6:-6),933);
        client.waitFor(mc->mark(i).equals(goal(mc.player)) && Math.abs(mc.player.getZ()-933.5)<.1,96);
        client.waitTicks(5);
    }
    private void firstRun(){
        take(2,true);
        var start=mark(2);
        var finish=mark(5);
        check(start.distManhattan(finish)==144,"course length");
        picture("round_gate");
        // A parallel line beside the post must not ring the bell.
        stand(x(2)+1,930);
        client.waitTicks(7);
        server(()->check(start.equals(goal(user())),"off the mat"));
        stand(x(2)+6,933);
        client.waitFor(mc->Math.abs(mc.player.getX()-x(2)-6.5)<.11 && Math.abs(mc.player.getZ()-933.5)<.11,63);
        client.waitTicks(6);
        var view=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            for(int i=0;i<42;i++){
                client.getInput().holdKeyFor(o->o.keyUp,21);
                if(i==0 || i==8 || i==19)picture("round_foot_"+i);
                if(client.computeOnClient(mc->goal(mc.player)==null))break;
                if(i%6==0 || i>36)server(()->System.out.println("RELAY walking "+user().position()+" at "+goal(user())));
            }
        }finally{client.runOnClient(mc->mc.options.setCameraType(view));}
        server(()->{
            check(visited(user(),5) && signs(user())==1,"missed cup at "+user().position()+" next "+goal(user()));
            check(user().totalExperience==initial+45,"first stamp");
            bestWalk=best(user());
            check(bestWalk>400,"walked time "+bestWalk);
            System.out.println("RELAY real walk "+bestWalk+" ticks");
            check(user().getInventory().countItem(Items.STRING)==1,"running thread");
            if(level.getEntity(keeper) instanceof OathholdCitizen a)
                check(a.position().distanceToSqr(first)>.45,"Orlo didn't move");
            System.out.println("RELAY walked from Bell to Cup "+user().position()+" one grant");
        });
        visit(5,"answer");
        pick(2);picture("round_before");
        pick(0);picture("round_after");
        leave();
    }
    private void stripe(int here,int next){
        stand(x(here),933);
        if(next>0)client.waitFor(mc->mark(next).equals(goal(mc.player)),89);
        else client.waitFor(mc->goal(mc.player)==null,89);
    }
    private void shorter(int n,int expected){
        take(n,true);
        if(n==5){
            stand(x(n+2),933);
            client.waitTicks(8);
            server(()->check(mark(5).equals(goal(user())),"skipped start"));
        }
        for(int j=0;j<=3;j++)stripe(n+j,j==3?0:n+j+1);
        server(()->check(visited(user(),n+3) && signs(user())==expected,"receiver "+(n+3)));
    }
    private void wear(int marks){
        server(()->{
            if(user().getOffhandItem().isEmpty())user().setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.STRING));
        });
        client.waitFor(mc->Wayfarer.worn(mc.player)==marks,46);
        server(()->{
            check(user().getAttributeValue(Attributes.STEP_HEIGHT)>height+.39,"full step");
            double gain=user().getAttributeValue(Attributes.MOVEMENT_SPEED)-speed;
            check(Math.abs(gain-(marks<3?0:marks<7?.01:.02))<.00001,"stride "+gain);
        });
    }
    private void lesson(){
        wear(7);
        var view=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            stand(x(10)+19,933);
            client.waitTicks(6);
            client.getInput().holdKeyFor(o->o.keyUp,28);
            picture("round_colours");
        }finally{client.runOnClient(mc->mc.options.setCameraType(view));}
        server(()->user().setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY));
        client.waitFor(mc->Wayfarer.worn(mc.player)==0,46);
        server(()->{
            check(Math.abs(user().getAttributeValue(Attributes.STEP_HEIGHT)-height)<.00001,"height after stowing");
            check(Math.abs(user().getAttributeValue(Attributes.MOVEMENT_SPEED)-speed)<.00001,"speed after stowing");
            check(user().totalExperience==initial+490,"all seven XP "+user().totalExperience);
            check(best(user())==bestWalk,"a transfer beat the walk");
        });
        visit(10,"honey");
        pick(1);picture("round_book");
        pick(0);picture("round_step");
        leave();
        take(8,false);
        stripe(8,7);stripe(7,6);
        System.out.println("RELAY seven signs, travel tiers and an unfinished return");
    }

    @Override protected void record(){
        time(5863);
        street("longround",-576,896,-33,975);
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            initial=user().totalExperience;
            height=user().getAttributeValue(Attributes.STEP_HEIGHT);
            speed=user().getAttributeValue(Attributes.MOVEMENT_SPEED);
        });
        view("lane",-182,4,936,-81,9,939);
        view("walking",-144,2.64,934,-79,6.17,937);
        view("horseshoe",-163.46,3.07,935.69,-147,9.68,935.21);
        view("forge",-69.24,3.52,934.89,-51,10.39,935.38);
        view("flight",-211,3.07,935.69,-195,9.88,935.21);
        view("clinics",-284,6,936,-211,7.02,935);
        firstRun();
        stand(x(5)+7,933);
        wear(1);
        shorter(5,2);shorter(8,3);
        wear(3);
        shorter(1,4);shorter(3,5);shorter(4,6);shorter(7,7);
        lesson();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mark(6).equals(goal(mc.player)),389);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(visited(p,5) && visited(p,10) && signs(p)==7,"seven on reload");
                check(p.totalExperience==initial+490,"XP after reload");
                p.teleportTo(s.overworld(),x(6)+.5,170,933.5,Set.of(),-90,0,false);
            });
            client.waitFor(mc->mark(5).equals(goal(mc.player)),106);
            again.getServer().runOnServer(s->s.getPlayerList().getPlayers().getFirst().teleportTo(
                s.overworld(),x(5)+.5,170,933.5,Set.of(),-90,0,false));
            client.waitFor(mc->goal(mc.player)==null,118);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(p.totalExperience==initial+490 && signs(p)==7,"duplicate pay");
                check(best(p)==bestWalk,"best time changed across reload");
            });
            System.out.println("RELAY resumed the eastbound run after reload without a second reward");
        }
    }
}
