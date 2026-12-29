package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.GuildLane.ALL;
import static java.lang.Math.*;

/** Unlock through actual runner dialogue, walk with a compass, try each
 * light in survival, and close and reopen the save while the wick cools. */
public class FourLightsTest extends FourTradesTest {
    protected void talk(GuildLane l,int seat,String tag,int... choices){
        var f=BenchHand.get(l.id()*6+seat+1);
        meet(f.name(),tag,a->a.atBench()==f);
        for(int i=0;i<choices.length;i++){
            pick(choices[i]);
            if(i==choices.length-1)picture(tag+"_answer");
        }
        leave();
    }
    protected void lamp(int slot){
        client.waitFor(mc->GuildOrders.book(mc.player).light()==slot &&
            GuildLight.lit(mc.player)==(slot==0?0:slot+8),171);
    }
    protected void call(String word,int slot){
        world.getServer().runCommand("execute as @p run adventurer orders light "+word);
        lamp(slot);
    }
    protected void stand(GuildLane l,double a,float pitch,boolean compass){
        server(()->{
            var p=user();
            p.teleportTo(level,l.east(a,0),170,l.south(a,0),Set.of(),
                (float)toDegrees(atan2(-l.ax(),l.az())),pitch,false);
            p.setGameMode(GameType.SURVIVAL);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
            p.getInventory().setSelectedSlot(8);
            p.setItemInHand(InteractionHand.MAIN_HAND,compass?new ItemStack(Items.COMPASS):ItemStack.EMPTY);
        });
        // Meeting a runner used the ninth hotbar slot on the server.
        // Select that same slot on the real client before following.
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitFor(mc->mc.player.isHolding(Items.COMPASS)==compass && !mc.player.isSpectator(),77);
        client.waitTicks(14);
    }
    protected void settle(int r,String tag){
        var l=ALL.get(14*r);
        prepare(l,tag);
        shot(l,"arrive",14,2.61,.14,21,3.47,0);
        talk(l,0,tag+"_a",0);
        talk(l,1,tag+"_b",0);
        talk(l,4,tag+"_word",2,r%2,0,0);
        if(r==0)lamp(1);
        else{
            talk(l,5,tag+"_ask",3,r,0);
            lamp(r+1);
        }
        server(()->{
            var b=GuildOrders.book(user());
            check(b.choice(l)==1+r%2 && b.rank(r)==1 && b.light()==r+1,"light "+r);
            System.out.println("LIGHT signed "+GuildOrders.street(l)+" called "+GuildLight.at(r+1).name);
        });
    }
    private void stroll(){
        var l=ALL.getFirst();
        stand(l,13,-7,true);
        picture("compass");
        var key=client.getInput();
        try{
            key.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                check(p.onGround() && p.isAlive() && !p.isSpectator(),"survival guide");
                return p.getX()>31.96;
            },143);
        }finally{key.releaseKey(o->o.keyUp);}
        client.waitTicks(9);
        picture("guide");
        server(()->{
            var p=user();
            var turn=LanternRoute.next(GuildOrders.book(p),p.getX(),p.getZ(),level.getGameTime(),null);
            check(turn.atBench() && turn.contact().lane()==l && turn.contact().seat()>=2 &&
                !turn.contact().runner(),"find the other two "+turn);
        });
        try{
            key.holdKey(o->o.keyShift);
            client.waitTicks(22);
            picture("call_back");
        }finally{key.releaseKey(o->o.keyShift);}
        stand(l,18,-4,false);
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            client.waitTicks(19);
            picture("by_my_side");
        }finally{client.runOnClient(mc->mc.options.setCameraType(old));}
        server(()->user().setGameMode(GameType.SPECTATOR));
        talk(l,5,"lanterns",3);
        talk(l,4,"rest",3,4);
        lamp(0);
        call("keel",0);
        server(()->check(GuildLight.lit(user())==0,"locked harbour"));
        call("bobbin",1);
    }
    private void later(){
        // Only advance the disposable test world's shared clock.
        server(()->((ServerLevelData)level.getLevelData()).setGameTime(level.getGameTime()+1802));
    }
    private static final int X=337,Z=25,Y=222;
    private void room(){
        // One stone floor, a small diving tank and a light-tight room,
        // high above the occupied street in the same loaded chunks.
        for(int x=-3;x<=12;x++)for(int z=-4;z<=4;z++)for(int y=-1;y<=5;y++){
            boolean closet=x>=8 && abs(z)<=2;
            boolean wall=closet && (abs(x-10)==2 || abs(z)==2 || y==4);
            boolean tank=x>=3 && x<=6 && abs(z)<=2 && y<3;
            boolean glass=tank && (x==3 || x==6 || abs(z)==2);
            var block=y<0 || wall?Blocks.STONE:glass?Blocks.GLASS:tank?Blocks.WATER:Blocks.AIR;
            level.setBlockAndUpdate(new BlockPos(X+x,Y+y,Z+z),block.defaultBlockState());
        }
    }
    private void station(int dx,int dy){
        server(()->{
            var p=user();
            p.teleportTo(level,X+.5+dx,Y+dy,Z+.5,Set.of(),180,3,false);
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        });
    }
    private void gift(GuildLight light,Holder<MobEffect> effect,int limit){
        world.getServer().waitFor(s->user().hasEffect(effect),limit);
        server(()->{
            var p=user();
            double age=GuildLight.age(p,level.getGameTime());
            int life=p.getEffect(effect).getDuration();
            check(p.isAlive() && !p.isSpectator() && age>=0 && age<=8 &&
                abs(life+age-light.seconds(1)*20)<=2,"gift "+light+" "+life+" age "+age);
            System.out.println("LIGHT "+light+" "+life+" ticks, age "+age);
        });
        client.waitFor(mc->mc.player.hasEffect(effect) && GuildLight.age(mc.player,mc.level.getGameTime())>=0,79);
        picture("help_"+light.name);
    }
    private void survival(){
        server(this::room);
        call("bobbin",1);
        station(0,14);
        gift(GuildLight.BOBBIN,MobEffects.SLOW_FALLING,51);
        world.getServer().waitFor(s->user().onGround(),148);
        call("flint",2);
        server(()->user().igniteForTicks(26));
        client.waitTicks(8);
        server(()->{
            check(!user().hasEffect(MobEffects.FIRE_RESISTANCE),"switch must not refill wick");
            user().clearFire();
        });
        later();
        server(()->user().igniteForTicks(118));
        gift(GuildLight.FLINT,MobEffects.FIRE_RESISTANCE,12);
        server(()->check(!user().isOnFire(),"cooled"));
        call("aster",3);
        later();
        station(10,0);
        client.waitTicks(13);
        server(()->check(level.getMaxLocalRawBrightness(user().blockPosition())<=5 &&
            !user().hasEffect(MobEffects.NIGHT_VISION),"unasked"));
        var key=client.getInput();
        try{
            key.holdKey(o->o.keyShift);
            gift(GuildLight.ASTER,MobEffects.NIGHT_VISION,33);
        }finally{key.releaseKey(o->o.keyShift);}
        call("keel",4);
        later();
        station(4,0);
        world.getServer().waitFor(s->user().isUnderWater(),46);
        server(()->user().setAirSupply(71));
        gift(GuildLight.KEEL,MobEffects.WATER_BREATHING,16);
        server(()->check(user().getAirSupply()==user().getMaxAirSupply(),"filled lungs"));
        station(0,0);
        call("rest",0);
        call("keel",4);
    }
    @Override protected void record(){
        settle(0,"bird");
        stroll();
        settle(1,"cub");
        settle(2,"owl");
        settle(3,"horse");
        survival();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && GuildLight.lit(mc.player)==12,438);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                double age=GuildLight.age(p,p.level().getGameTime());
                check(GuildOrders.book(p).done(-1)==4 && GuildLight.lit(p)==12 && age>=0 && age<900,
                    "lantern after reload "+age);
                System.out.println("LIGHT shared wick saved, age "+age+" ticks");
            });
        }
    }
}
