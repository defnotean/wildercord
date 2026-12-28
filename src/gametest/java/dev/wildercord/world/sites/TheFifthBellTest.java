package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.MakingWingsTest.*;
import static dev.wildercord.world.sites.oathhold.BellMould.*;
import static java.lang.Math.*;

/** Use real doors, benches and inventory. Camera transport between
 * streets. This test supplies the boss records through Postbag.grant.
 * The separate expedition follows bearings in a generated world. */
public final class TheFifthBellTest extends CrewWalkTest {
    private static final GateLivery SUN=new GateLivery(Direction.SOUTH,false);
    private static final BlockPos GOLD=CITY.offset(face(SUN));
    private int score;
    private long evidence;
    @Override protected int delay(boolean first){return first?49:12;}
    @Override protected int fieldOfView(){return 61;}
    @Override protected int distance(){return 7;}

    private void aim(BlockPos key,double x,int floor,double z){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        for(int i=8;i>=0;i--)if(p.getInventory().getItem(i).isEmpty()){
            p.getInventory().setSelectedSlot(i);
            break;
        }
        check(p.getMainHandItem().isEmpty(),"no empty hand");
        var from=new Vec3(key.getX()+.5+x,169+floor+.006,key.getZ()+.5+z);
        var look=Vec3.atCenterOf(key).subtract(from.add(0,p.getEyeHeight(),0));
        float yaw=(float)toDegrees(atan2(-look.x,look.z));
        float pitch=(float)-toDegrees(atan2(look.y,look.horizontalDistance()));
        p.teleportTo(level,from.x,from.y,from.z,Set.of(),yaw,pitch,false);
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
        check(look.length()<4.39 && !level.getBlockState(p.blockPosition().below()).isAir(),"reach "+p.position());
    }
    private void press(BlockPos key){
        client.waitTicks(7);
        String missed=client.computeOnClient(mc->{
            var target=mc.hitResult;
            if(target instanceof BlockHitResult r && r.getBlockPos().equals(key) &&
                    r.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)return "";
            return mc.player.position()+" facing "+mc.player.getViewVector(1)+" aiming at "+
                (target instanceof net.minecraft.world.phys.EntityHitResult entity?
                entity.getEntity().getName().getString():String.valueOf(target));
        });
        if(!missed.isEmpty())picture("blocked");
        check(missed.isEmpty(),"cannot touch "+key+" "+missed);
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
    }
    private void free(){user().setGameMode(GameType.SPECTATOR);}
    private void checkBook(){
        check(FifthBell.score(user())==score,"bell record "+FifthBell.score(user())+" wanted "+score);
        check((Postbag.record(user())&evidence)==evidence,"spent keepsakes");
    }
    private void again(){
        int xp=user().totalExperience;
        check(use(user(),GOLD,Direction.NORTH)==InteractionResult.SUCCESS_SERVER,"use winding drum");
        check(xp==user().totalExperience,"double dip");
        checkBook();
    }
    private void command(String verb){
        var p=user();
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer bells "+verb);
    }
    private void heard(int number,int index,String name){
        var f=BellFoundry.get(number);
        meet(f.name(),name,c->c.founder()==f);
        pick(index);
        picture(name+"_reply");
        leave();
    }

    private void wax(BellMould b){
        int x=b.die().getX(),z=b.die().getZ();
        int s=b.house.side;
        var key=CITY.offset(b.die());
        var side=s<0?Direction.WEST:Direction.EAST;
        view(b.slug()+"_hall",x+s*4.522,2.612,z+2.224,x,2.817,z);
        loaded(x,1,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,180);
        if(b==WREN){
            heard(1,3,"asked");
            heard(1,0,"notch");
            heard(2,0,"lock");
            heard(1,1,"quiet");
            server(()->check(FolkTalk.book(user()).find("bronze/0")==5,"heard both sides"));
        }
        server(()->{
            aim(key,2.487*s,1,-.796);
            if(b==LILY){
                check(Postbag.grant(user(),b.proof),"earlier victory");
                evidence|=b.proof.bit;
            }
            checkBook();
            command(b.slug());
            check(key.equals(FifthBell.mark(user())),"bench mark "+b);
        });
        if(b==WREN){
            world.getServer().waitFor(h->!b.hot(level.getGameTime()) && b.due(level.getGameTime())>26,183);
            server(()->{
                var p=user();
                check(use(p,key,side)==InteractionResult.SUCCESS_SERVER,"cold wax");
                check(!FifthBell.waiting(p),"cold press");
                checkBook();
                p.setShiftKeyDown(true);
                try{use(p,key,side);}finally{p.setShiftKeyDown(false);}
                check(FifthBell.waiting(p),"latched");
                command("clear");
                check(!FifthBell.waiting(p) && FifthBell.mark(p)==null,"cancel");
                p.setShiftKeyDown(true);
                try{use(p,key,side);}finally{p.setShiftKeyDown(false);}
            });
        }else{
            world.getServer().waitFor(h->b.hot(level.getGameTime()) && b.since(level.getGameTime())<16,450);
            if(b==MOTH){
                server(()->aim(key,2.487*s,1,-.796));
                press(key);
            }
            else server(()->check(use(user(),key,side)==InteractionResult.SUCCESS_SERVER,"warm wax "+b));
        }
        world.getServer().waitFor(h->b.started(FifthBell.score(user())),487);
        score|=b.cut();
        client.waitFor(mc->FifthBell.score(mc.player)==score,85);
        picture(b.slug()+"_taken");
        server(()->{
            checkBook();
            check(!FifthBell.waiting(user()) && FifthBell.mark(user())==null,"free after strike");
            int before=user().totalExperience;
            use(user(),key,side);
            check(before==user().totalExperience,"double stamp");
            if(b!=LILY && b!=HERON){
                check(Postbag.grant(user(),b.proof),"recognise "+b);
                evidence|=b.proof.bit;
            }
            if(b==LILY){
                command(b.slug());
                check(FifthBell.mark(user())!=null && !FifthBell.looking(user()),"go to drum");
                command("clear");
            }
            free();
        });
    }

    private void show(BellMould b){
        world.getServer().waitFor(h->{
            long a=FifthBell.turn(user());
            return a<0 || level.getGameTime()-(a>>2)>=FifthBell.ACT;
        },194);
        int before=world.getServer().computeOnServer(s->user().totalExperience);
        server(()->{
            aim(GOLD,.805,26,-2.863);
            if(b==HERON){
                again();
                free();
            }
        });
        if(b==HERON){
            world.getServer().waitFor(h->level.getGameTime()-(FifthBell.turn(user())>>2)>=FifthBell.ACT,204);
            server(()->{
                aim(GOLD,.805,26,-2.863);
                check(Postbag.grant(user(),b.proof),"last boss");
                evidence|=b.proof.bit;
            });
        }
        if(b==WREN){
            client.waitTicks(5);
            press(GOLD);
        }else server(()->check(use(user(),GOLD,Direction.NORTH)==InteractionResult.SUCCESS_SERVER,"drum"));
        score=b.cast(score,evidence,b==WREN?5:0);
        client.waitFor(mc->FifthBell.score(mc.player)==score,85);
        server(()->{
            checkBook();
            check(user().totalExperience==before+135,"paid once "+b);
            check(user().getInventory().countItem(Items.BELL)==1,"first bell");
            aim(GOLD,.808,26,-2.761);
            again();
            free();
        });
        roll("wheel"+b.slot,152,(i,t)->{
            double u=i/151.;
            double p=clamp(min((u-.04)/.337,(.99-u)/.266),0.,1.);
            double push=p*p*(3-2*p);
            double pan=.337*cos(PI*u);
            double age=FifthBell.age(FifthBell.turn(user()),t,b.slot);
            double v=clamp(min(age-6,142-age)/25,0.,1.);
            double hoist=2.328*v*v*(3-2*v);
            double y=29.294-1.725*push+hoist,z=219.619+2.091*push;
            angle(t,pan,y,z,-.148+.652*push*sin(u*PI*2),29.244-2.103*push+hoist,225.141);
            var camera=new net.minecraft.world.phys.AABB(
                CITY.getX()+pan-.1,CITY.getY()+y-.31,CITY.getZ()+z-.1,
                CITY.getX()+pan+1.1,CITY.getY()+y+.31,CITY.getZ()+z+1.1);
            check(level.getEntitiesOfClass(OathholdCitizen.class,camera).isEmpty(),"blocked lens "+i);
            if(i==38){
                check(age>30 && age<83,"shutter "+age);
                System.out.println("THE FIFTH BELL "+b+" at "+age+" book "+score);
            }
        });
    }
    private void gate(){
        street("drum",-47,192,47,257,true);
        time(3030);
        view("stage",1.205,28.671,219.473,0,29.4,225.9);
        loaded(0,29,226);
        client.waitFor(mc->Playbill.gateView(mc.player)!=null,192);
        view("still",.088,29.375,219.509,0,29.3,225.71);
        view("inside",-4.057,28.291,220.683,.547,29.34,226.097);
        server(()->{
            check(!HERON.proof.earned(Postbag.record(user())),"unexpected proof");
            aim(GOLD,.78,26,-2.877);
            command("wren");
            check(GOLD.equals(FifthBell.mark(user())),"drum sign");
            free();
        });
        for(var b:ALL)show(b);
        server(()->{
            check(WREN.mark(score)==2 && MOTH.mark(score)==0,"workshop voices");
            check(FifthBell.voices(score)==4 && !FifthBell.open(score),"waiting for Nessa");
            check(FifthBell.mark(user())==null,"fold on casting");
        });
        view("key",.644,29.472,219.599,0,29.363,225.61);
    }
    private void door(){
        exchange();
        view("landing",3.972,10.08,667.32,0,9.232,670);
        loaded(0,7,670);
        meet("Nessa Plover","door");
        pick(3);picture("door_latch");
        pick(1);picture("door_reply");
        score|=FifthBell.LATCH;
        server(this::checkBook);
        leave();
        int paid=world.getServer().computeOnServer(s->user().totalExperience);
        meet("Nessa Plover","return");
        pick(3);picture("return_latch");
        server(()->{
            check(paid==user().totalExperience,"second key");
            check(Daybreak.pages(user())==0,"independent hearing");
        });
        leave();
    }
    private void field(){
        server(()->{
            var p=user();
            p.teleportTo(level,2.5,209,1300.5,Set.of(),0,0,false);
            level.setBlock(p.blockPosition().below(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
            p.setGameMode(GameType.SURVIVAL);
            p.resetFallDistance();
            check(!OathholdLaw.isInsideCityFootprint(level,p.blockPosition()),"field");
            for(int i=0;i<9;i++)if(p.getInventory().getItem(i).is(Items.BELL))p.getInventory().setSelectedSlot(i);
            check(p.getMainHandItem().is(Items.BELL),"carry the bell");
            p.setAirSupply(15);
            p.igniteForTicks(141);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,601));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,601));
            p.setShiftKeyDown(true);
            var r=UseItemCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND);
            p.setShiftKeyDown(false);
            check(r.consumesAction() && WatchCall.left(p)==2400,"first call "+r);
            check(!p.isOnFire() && p.getAirSupply()==p.getMaxAirSupply(),"put out the fire");
            check(!p.hasEffect(MobEffects.BLINDNESS) && !p.hasEffect(MobEffects.DARKNESS),"sight");
            check(p.hasEffect(MobEffects.FIRE_RESISTANCE) && p.hasEffect(MobEffects.WATER_BREATHING) &&
                p.hasEffect(MobEffects.NIGHT_VISION) && p.hasEffect(MobEffects.SLOW_FALLING) &&
                p.hasEffect(MobEffects.REGENERATION),"the five notes");
            p.removeEffect(MobEffects.SLOW_FALLING);
            command("call");
            check(!p.hasEffect(MobEffects.SLOW_FALLING),"used twice");
        });
        client.waitTicks(20);
        server(this::checkBook);
    }
    @Override protected void record(){
        street("wren",-241,-235,-153,-23,true);
        wax(WREN);wax(MOTH);
        street("lily",153,-235,241,-23,true);
        wax(LILY);wax(HERON);
        gate();
        door();
        field();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && FifthBell.score(mc.player)==score,421);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                checkBook();
                var p=user();
                check(WatchCall.left(p)>2020 && WatchCall.left(p)<2400,"survived a restart");
                check(FolkTalk.book(p).find("bronze/0")==5,"quiet Wren");
            });
        }
    }
}
