package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.wildercord.folk.FolkTalk;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import static dev.wildercord.world.sites.oathhold.CrossingBook.*;

/** Follow the sounding line. The camera transfers between districts.
 * Trips start at real ticket blocks and continue at world speed. */
public class SwanJourneyTest extends SwanWalkTest {
    protected boolean publicNames(){return true;}

    protected InteractionResult use(BlockPos pad){
        var face=Direction.WEST;
        var hit=new BlockHitResult(Vec3.atCenterOf(pad),face,pad,false);
        return UseBlockCallback.EVENT.invoker().interact(user(),level,InteractionHand.MAIN_HAND,hit);
    }
    protected void move(BlockPos at){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),0,0,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private void find(String name,String tag){
        meet(name,tag,c->c.getName().getString().contains(name));
    }
    private void booth(){
        find("Hett of the Line","hett");
        pick(2);
        picture("missing");
        leave();
        view("nets",516,4.79,-90,521,3,-89);
        find("Willow Ketch","willow");
        pick(2);
        picture("follow");
        leave();
        server(()->check((ink(user())&(ASKED|ROPE))==(ASKED|ROPE),"ropemaker"));
        place("twilight",807,-194,885,-110,this::basin);
        view("school",854,12,-148,855,10,-150);
        find("Pell Farrow","pell");
        pick(2);
        picture("count");
        leave();
        server(()->check((ink(user())&LESSON)!=0,"copy"));
        world.getServer().runCommand("execute as @p run adventurer line");
    }
    protected void boardAt(int i,boolean far){
        move(landing(home,i));
        check(use(counter(home,i,far))==InteractionResult.SUCCESS,"buy "+i);
        check(SwanRide.waiting(user()) || user().getVehicle() instanceof SwanRide,"booking "+i);
    }
    private void cancelled(int i){
        world.getServer().waitFor(s->in(level.getGameTime(),i)>120,GAP+10);
        server(()->{
            boardAt(i,false);
            check(SwanRide.waiting(user()),"expected queue");
            check(use(counter(home,i,true))==InteractionResult.SUCCESS && !SwanRide.waiting(user()),"repeat cancels");
            boardAt(i,false);
            move(home.offset(X,1,stop(i).z));
        });
        client.waitTicks(6);
        server(()->{
            check(!SwanRide.waiting(user()) && !user().isPassenger(),"walk away");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    protected void journey(int i,boolean far,boolean photograph){
        int end=(i+legs(i,far))%12;
        var pad=landing(home,end);
        int[] before={0};
        server(()->{
            before[0]=ink(user());
            boardAt(i,far);
        });
        world.getServer().waitFor(s->user().getVehicle() instanceof SwanRide,GAP+67);
        client.waitFor(mc->mc.player.getVehicle() instanceof SwanRide,62);
        if(photograph){
            client.waitTicks(16);
            picture("first_seat");
            world.getServer().waitFor(s->phase(level.getGameTime())>=HOLD+49,PACE);
            client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
            client.waitTicks(6);
            picture("slate");
            client.runOnClient(mc->{
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
                var seat=(SwanRide)mc.player.getVehicle();
                long t=mc.level.getGameTime();
                var frame=sample(t,0,seat.number());
                System.out.println("SWANS camera "+mc.player.position()+" seat "+seat.position()+
                    " berth "+seat.bench()+" cabin "+seat.number()+" scheduled "+frame.seat(home,seat.bench())+" clock "+t);
                check(mc.player.distanceToSqr(seat)<1,"camera left seat");
            });
            client.waitTicks(21);
            picture("window");
        }
        double[] meters={0};
        world.getServer().waitFor(s->{
            var p=user();
            if(p.getVehicle() instanceof SwanRide){
                meters[0]=max(meters[0],p.position().distanceTo(Vec3.atBottomCenterOf(landing(home,i))));
                check(p.getY()>home.getY()+Y && p.isAlive(),"height "+p.position());
                return false;
            }
            System.out.println("SWANS from "+i+" to "+end+" at "+p.position()+" travel "+meters[0]+" ink "+ink(p)+" XP "+p.totalExperience);
            check(pad.closerToCenterThan(p.position(),3.99),"bad arrival "+pad);
            int expected=before[0]|1<<index(i)|1<<index(end);
            if(photograph)expected|=MEASURED;
            check(ink(p)==expected && p.hasEffect(MobEffects.SLOW_FALLING),"wrong ink "+expected);
            p.setGameMode(GameType.SPECTATOR);
            return true;
        },PACE*legs(i,far)+74);
    }

    private void turn(int k){
        var tower=stair(home,k,false);
        int x=tower.getX(),z=tower.getZ();
        place("lead",x-28,z-28,x+28,z+28,OathholdOuterWards::build);
        view("bell"+k,x+7,2.8,z+2,x,4,z);
        loaded(x,1,z);
        server(()->{
            book(x,37,z,1);
            if(k==0)new CityFootpath(level,169,x-20,z-20,x+20,z+20).from(x+1,0,z).near(x,36,z);
            move(tower.east());
            check(use(tower)==InteractionResult.PASS,"read keeper's account");
            check((bells(user(),home)&1<<k)!=0,"bell number "+k);
            if(k==0){
                move(tower.east().above(36));
                check(use(tower.above(36))==InteractionResult.PASS && (ink(user())&LEAD)!=0,"lead recorded");
            }
            user().setGameMode(GameType.SPECTATOR);
        });
        if(k==0)view("lead",x+3,39.2,z+4,x,37,z);
    }
    private void decide(){
        view("return",487,3.222,-66,482,3.287,-66);
        loaded(482,14,-66);
        String end=publicNames()?"names":"silver";
        find("Hett of the Line","return");
        pick(2);picture("reckoning");
        pick(publicNames()?0:1);picture(end);
        leave();
        find("Hett of the Line","after");pick(2);leave();
        server(()->{
            check((ink(user())&ANSWER)==(publicNames()?NAMED:PRIVATE),"end");
            check(user().totalExperience==450,"reward "+user().totalExperience);
        });
        waitAt(2,0,26);
        view(end,482.261,18.358,-66.956,486,18.659,-66.925);
        client.runOnClient(mc->{
            long t=mc.level.getGameTime();
            System.out.println("SWANS door clock "+t+" direction "+car(t,2)+" phase "+phase(t)+" return "+mc.player.position()+
                " track "+mc.level.getBlockState(home.offset(487,22,-66)).getBlock());
        });
        view(end+"_oar",481.987,18.014,-68.491,486,18.843,-65.453);
    }
    private void lifts(){
        var a=stair(home,0,false);
        var b=stair(home,1,false);
        view("rope",600,3.48,603,600,4,600);
        loaded(600,3,600);
        server(()->{
            move(a.east());
            check(use(a.above(2))==InteractionResult.SUCCESS && user().blockPosition().equals(a.above(36).east()),"lift");
        });
        client.waitTicks(24);
        server(()->{
            user().setShiftKeyDown(true);
            check(use(a.above(36))==InteractionResult.SUCCESS && user().blockPosition().equals(a.east()),"down");
            user().setShiftKeyDown(false);
            user().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COMPASS));
        });
        client.waitTicks(24);
        server(()->{
            check(use(a.above(2))==InteractionResult.SUCCESS && user().blockPosition().equals(a.east()),"unvisited");
            user().setGameMode(GameType.SPECTATOR);
        });
        turn(1);
        server(()->{
            move(b.east());
            user().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COMPASS));
            check(use(b.above(2))==InteractionResult.SUCCESS && user().blockPosition().equals(a.east()),"cross by compass");
            check(bells(user(),home)==3,"two bells");
            user().setGameMode(GameType.SPECTATOR);
        });
        System.out.println("SWANS keeper's copy, lift, return, unvisited, two bells and compass");
    }

    private void share(){
        view("counter",488,3,-136,497,4,-136);
        var here=home.offset(496,1,-136);
        loaded(499,1,-136);
        int seller=world.getServer().computeOnServer(s->level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(here).inflate(8,4,8),c->c.byTram() && c.workplace().equals(here)).getFirst().getId());
        client.waitFor(mc->mc.level.getEntity(seller) instanceof OathholdCitizen,205);
        client.waitTicks(11);
        server(()->user().getFoodData().setFoodLevel(7));
        for(int j=0;j<2;j++){
            int turn=j;
            meet("lemon cart","lemons"+j,c->c.getId()==seller && c.archetype()==OathholdCitizenRules.Archetype.BAKER_COOK);
            pick(2);picture("zest"+j);leave();
            server(()->{
                var p=user();
                check(p.getFoodData().getFoodLevel()==(turn==0?13:7) && served(p) &&
                    p.hasEffect(MobEffects.SPEED),"one share");
                p.getFoodData().setFoodLevel(7);
            });
        }
    }
    @Override protected void record(){
        prepare();
        view("ticket",488,3.62,-65,482,3.61,-66);
        booth();
        int point=publicNames()?1:9;
        int z=stop(point).z;
        view("pass",490,16.11,z-4,platform(point),16.182,z);
        loaded(platform(point),14,z);
        cancelled(point);
        journey(point,false,true);
        turn(0);
        decide();
        lifts();
        if(publicNames()){
            view("end",490,16,-201,482,15,-204);
            loaded(482,14,-204);
            journey(0,false,false);
            journey(2,false,false);
            journey(3,true,false);
            journey(6,false,false);
            server(()->check((ink(user())&ALL)==ALL && user().totalExperience==550,"stamps"));
            share();
        }else{
            view("curve",490,16,202,482,15,204);
            loaded(482,14,204);
            journey(5,false,false);
            server(()->check(user().totalExperience==475,"one stamp on bend"));
        }
        System.out.println("SWANS finished "+(publicNames()?"named and breakfast":"private and bend"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,187);
            again.getServer().runOnServer(server->{
                level=server.overworld();
                check((ink(user())&ANSWER)==(publicNames()?NAMED:PRIVATE),"saved ending");
                check(bells(user(),home)==3 && !SwanRide.waiting(user()),"tower and queue");
                check(served(user())==publicNames(),"breakfast");
            });
            if(publicNames()){
                again.getServer().waitFor(s->level.getEntitiesOfClass(OathholdCitizen.class,
                    new AABB(pos(479,0,-221),pos(501,29,-39)),OathholdCitizen::byTram).size()>=28,201);
            }
            System.out.println("SWANS story, stamps, meal and bells kept on return");
        }
    }
}
