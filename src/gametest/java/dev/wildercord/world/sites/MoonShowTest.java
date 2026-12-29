package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

public final class MoonShowTest extends FleetWalk {
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void await(boolean boat,int start){
        world.getServer().waitFor(server->{
            int phase=Playbill.phase(boat,level.getGameTime());
            return phase>=start && phase<start+12;
        },600);
    }

    private void click(int x,int y,boolean plain,boolean consume){
        var p=reader();
        var block=BlockPos.containing(pos(x,y,y==2?203:202));
        var hand=InteractionHand.MAIN_HAND;
        var hit=new BlockHitResult(Vec3.atCenterOf(block),Direction.NORTH,block,false);
        if(y==2 && plain)p.setItemInHand(hand,ItemStack.EMPTY);
        if(y==2 && !plain)p.setItemInHand(hand,new ItemStack(Items.STICK));
        int n=p.getInventory().countItem(Items.PAPER);
        var r=UseBlockCallback.EVENT.invoker().interact(p,level,hand,hit);
        check(r==(!plain && y==2?InteractionResult.PASS:InteractionResult.SUCCESS),"click "+r);
        if(y==3)check(p.getInventory().countItem(Items.PAPER)==n-(consume?1:0),"wrong payment");
    }

    private void gallery(boolean boat,boolean answered){
        int x=boat?80:-80;
        var box=new net.minecraft.world.phys.AABB(x-11,169,197,x+12,175,205);
        int hush=0,surprise=0,cheer=0,n=0,heads=0;
        for(var e:level.getEntitiesOfClass(OathholdCitizen.class,box)){
            if(e.workplace().getZ()!=202 || e.spectator()==0)continue;
            n++;
            int what=(int)(e.spectator()&3);
            if(what==1)hush++;
            if(what==2)surprise++;
            if(what==3)cheer++;
            if(Math.cos(Math.toRadians(e.getYRot()))>.207)heads++;
        }
        System.out.println("TROUPE "+x+" phase "+Playbill.phase(boat,level.getGameTime())+
            " audience "+n+" facing "+heads+" hush "+hush+" gasp "+surprise+" cheer "+cheer);
        if(n!=4)for(var e:level.getEntitiesOfClass(OathholdCitizen.class,box.inflate(30))){
            var post=e.workplace();
            if(post!=null && post.getZ()==202 && Math.abs(post.getX()-x)<=9)
                System.out.println("TROUPE guest "+e.getName().getString()+" "+post+" -> "+e.position()+
                    " "+e.activity()+" beat "+e.spectator());
        }
        check(n==4 && (answered?surprise==2 && cheer==2:hush==4),"response "+n);
        check(heads>=3,"gaze "+heads);
    }

    private void ring(boolean boat){
        int x=boat?90:-70;
        int before=boat?0:1;
        int bit=boat?1:3;
        String name=boat?"boat":"bell";
        view(name+"House",x-10,4,193,x-10,8,207);
        loaded(x,2,203);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,35);
        await(boat,84);
        view(name+"Down",x-10,4.2,197,x-10,6.3,208);
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,x+.5,170,201.5,Set.of(),0,0,false);
            click(x,2,false,false);
            click(x,2,true,false);
            check(Playbill.parts(p)==before,"miss");
        });
        await(boat,191);
        view(name+"Now",x,2.83,200,x-6.7,5.5,207);
        server(()->{
            var p=reader();
            gallery(boat,false);
            check(Playbill.cue(Playbill.phase(boat,level.getGameTime())),"outside cue");
            click(x,2,true,false);
            check(Playbill.parts(p)==bit && p.totalExperience==(boat?42:84),"reward");
            if(boat)click(x,2,true,false);
            check(p.totalExperience==(boat?42:84),"repeat");
            check(Playbill.watching(p).since(boat,level.getGameTime())==0,"answer");
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->Playbill.watching(mc.player).since(boat,mc.level.getGameTime())>=0,30);
        view(name+"Lift",x-10,2.798,195.5,x-10,6.681,207);
        server(()->gallery(boat,true));
        view(name+"All",x-10,4,193,x-10,8.4,207);
        view(name+"Home",x-10,5.4,198,x-10,5.86,207);
        server(()->System.out.println("TROUPE "+name+" player "+Playbill.parts(reader())+" xp "+reader().totalExperience));
    }

    private void lantern(){
        view("day",192,3.6,199,203,7,202);
        loaded(202,3,202);
        server(()->{
            var p=reader();
            check(p.getInventory().countItem(Items.PAPER)==3,"paper");
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,202.5,170,199.5,Set.of(),0,-15,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER,3));
            click(202,3,true,false);
            check(Playbill.parts(p)==3 && !p.hasEffect(MobEffects.SLOW_FALLING),"day");
        });
        time(12700);
        server(()->{
            var p=reader();
            var hand=p.getMainHandItem();
            hand.set(DataComponents.CUSTOM_NAME,Component.literal("A family souvenir"));
            click(202,3,false,false);
            hand.remove(DataComponents.CUSTOM_NAME);
            click(202,3,true,true);
            click(202,3,true,false);
            check(Playbill.parts(p)==7 && p.totalExperience==144,"award");
            check(p.getInventory().countItem(Items.WIND_CHARGE)==16,"wind");
            check(p.hasEffect(MobEffects.SLOW_FALLING),"fall");
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->Playbill.watching(mc.player).ascent(true,mc.level.getGameTime())>=0,35);
        view("lift",195,3.14,189,202,10,204);
        view("rising",198,3.1,192,197,10.44,202);
        time(17300);
        view("rise",182,14,198,195,26,199);
        view("fly",179,9.81,198,202,17,206);
        view("avenue",198,3.2,141,198,8,199);
        view("sky",187,44,149,199,16,202);
    }

    @Override protected void record(){
        place("play",-122,130,234,237,WillowWalkTest::build);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(12400);
        ring(true);
        time(16900);
        ring(false);
        time(5400);
        lantern();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(Playbill.parts(p)==7 && p.totalExperience==144 && p.getInventory().countItem(Items.WIND_CHARGE)==16,"ledger");
                System.out.println("TROUPE both plays, lamp and wind saved");
            });
        }
    }
}
