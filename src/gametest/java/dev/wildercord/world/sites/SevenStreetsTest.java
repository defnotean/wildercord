package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.SevenStreets.*;
import static dev.wildercord.world.sites.oathhold.BlueThread.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

/** The four districts keep their real positions. Drive the conversation
 * screen, loom and scales, then carry the actual reward out onto the road. */
public class SevenStreetsTest extends FairWalk {
    private int state,invited,xp;
    protected boolean quiet(){return false;}
    protected boolean peel(){return false;}
    @Override protected int fieldOfView(){return 67;}
    @Override protected int delay(boolean first){return first?73:13;}

    private void has(int flag){
        server(()->check((pages(user())&flag)==flag,"expected "+flag+" got "+pages(user())));
    }
    private void parcel(){
        square(LOOM);
        server(()->{
            var p=user();
            p.getInventory().clearContent();
            touch(x,13,z-2,Direction.SOUTH);
            check(pages(p)==0,"cannot skip invitation");
        });
        meet("Vera","invite");
        pick(2);picture("guest");
        pick(quiet()?1:0);picture("decision");leave();
        has(ASKED);
        server(()->{
            check(((pages(user())&PRIVATE)!=0)==quiet(),"privacy");
            touch(x+3,13,z-2,Direction.SOUTH);
            check((pages(user())&WOVEN)==0,"trim before blue");
            touch(x,13,z-2,Direction.SOUTH);
            touch(x+(quiet()?-3:3),13,z-2,Direction.SOUTH);
        });
        has(BLUE|WOVEN);
        shot("ribbon",.722,13.53,.386,0,13.62,-2);
        square(SPICE);
        shot("goods",0,3.61,9,0,5,-1);
        witness("Bala","old_pan",2);
        has(SCALE);
        server(()->{
            touch(x+2,3,z+3,Direction.SOUTH);
            touch(x+2,3,z+3,Direction.SOUTH);
            check(weight(pages(user()))==0,"overload");
            touch(x-2,3,z+3,Direction.SOUTH);
            check(weight(pages(user()))==1,"peel");
        });
        shot("one",-.39,6.337,7.681,0,4.611,0);
        server(()->{
            if(quiet()){
                for(int j=0;j<3;j++)touch(x,3,z+3,Direction.SOUTH);
            }else{
                touch(x+2,3,z+3,Direction.SOUTH);
                if(peel()){
                    touch(x-2,3,z+3,Direction.SOUTH);
                    touch(x-2,3,z+3,Direction.SOUTH);
                }else touch(x,3,z+3,Direction.SOUTH);
            }
            check(weight(pages(user()))==7 && filling(pages(user())).equals(quiet()?"cinnamon pear":peel()?"candied peel":"orange blossom honey"),"balanced");
        });
        has(BALANCED);
        shot("equal",.294,6.337,7.681,0,4.611,0);
        square(CAKE);
        shot("shop",1,3.61,11,-4,4,6);
        witness("June","slice",2);
        has(BAKER);
        server(()->touch(x,27,z+2,Direction.SOUTH));
        has(SWANS);
        shot("hidden",.721,28.763,3.469,0,28.418,2);
    }
    private void party(){
        square(ORCHARD);
        time(13900);
        shot("road",1,3.61,13,-3,4,6);
        witness("Ivo","letters",2);
        has(TREE);
        server(()->{
            invited=seats(user());
            check(guests(invited).size()==7,"seats");
            touch(x,13,z+1,Direction.SOUTH);
            check(start(user())>level.getGameTime(),"wedding running");
        });
        client.waitFor(mc->start(mc.player)>0 && seats(mc.player)==invited,30);
        show();
        has(MARRIED);
        shot("return",0,3.61,11,-4,3,6);
        server(()->xp=user().totalExperience);
        witness("Ivo","reward",2);
        has(KEEPSAKE);
        witness("Ivo","again",2);
        server(()->{
            var p=user();
            check(p.getInventory().countItem(FeastLantern.LAMP)==1 && p.totalExperience==xp+365,"one reward");
            state=pages(p);
            System.out.println("SEVEN STREETS "+filling(state)+" "+edge(state)+" private "+quiet()+" guests "+invited);
        });
    }
    protected void show(){
        shot("stand",0,14.61,10,0,14.5,3);
        client.waitTicks(41);
        shot("approach",0,14.51,10.8,0,14.2,4);
        shot("meet",1.617,14.259,8.934,.174,14.367,4.895);
        shot("sides",-2.4,14.81,9.225,-.2,14.57,5);
        shot("bow",0,14.162,8.241,0,14.226,5);
        shot("hand",1.544,14.442,7.197,0,14.17,5);
        shot("witness",.283,15.71,11.713,0,14.241,4);
        client.waitTicks(28);
        shot("turn",0,16.571,8.87,.151,14.333,5);
        shot("together",1.346,14.342,9.118,0,14.294,5);
        client.waitTicks(34);
        shot("twirl",0,14.187,9.674,0,14.257,5);
        shot("veil",2.734,14.281,8.199,0,14.333,5);
        shot("pin",1,14.316,8,0,14.333,5);
        client.waitTicks(34);
        shot("laugh",-1.36,14.637,7.782,0,14.463,5);
        shot("show",0,14.427,7.637,0,14.36,5);
        shot("heart",-.361,14.676,7.782,0,14.326,5);
        client.waitTicks(34);
        shot("close",2,14.361,9,0,14.339,5);
        shot("open",0,16.11,10,0,14,5);
        client.waitTicks(75);
        shot("wish",-.147,14.113,10,0,15.231,5);
        shot("air",1.338,14.621,9.557,0,14.64,5);
        shot("married",0,14.586,8.139,0,14.175,5);
        client.waitTicks(77);
    }
    private void picnic(){
        time(2500);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var bag=p.getInventory();
            bag.setSelectedSlot(0);
            for(int i=0;i<bag.getContainerSize();i++)if(bag.getItem(i).is(FeastLantern.LAMP)){
                var reward=bag.removeItem(i,1);
                p.setItemInHand(InteractionHand.MAIN_HAND,reward);
                break;
            }
            check(p.getMainHandItem().is(FeastLantern.LAMP),"held");
            p.teleportTo(level,x+.5,170,z+27.5,Set.of(),180,14,false);
            p.getFoodData().setFoodLevel(10);
            var at=new BlockPos(x,169,z+24);
            var on=new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false);
            var context=new UseOnContext(p,InteractionHand.MAIN_HAND,on);
            check(FeastLantern.LAMP.useOn(context)==InteractionResult.SUCCESS,"lantern");
            var v=FeastLantern.visit(p);
            check(v!=null && v.guest()==Company.VERA,"daylight guest on "+level.getBlockState(at));
        });
        client.waitFor(mc->FeastLantern.visit(mc.player)!=null,26);
        client.waitTicks(25);
        shot("blanket",.24,2.62,27.77,0,2.011,24);
        shot("cup",1.671,2.62,26.013,.271,2.061,23.971);
        shot("guest",.416,2.62,26.241,-.071,2.262,23.561);
        client.waitTicks(74);
        shot("sip",-.421,2.62,26.337,-.169,2.259,23.345);
        client.waitTicks(18);
        server(()->{
            var p=user();
            check(FeastLantern.album(p)==1,"journey");
            check(p.hasEffect(MobEffects.HASTE) && p.getEffect(MobEffects.HASTE).getDuration()>2900,"long meal");
            check(p.getFoodData().getFoodLevel()>=15 && p.totalExperience==xp+410,"supper");
            p.setShiftKeyDown(true);
            FeastLantern.LAMP.use(level,p,InteractionHand.MAIN_HAND);
            p.setShiftKeyDown(false);
            check(FeastLantern.choice(p)==Company.PERRIN,"invite second");
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("SEVEN STREETS picnic "+p.getFoodData().getFoodLevel()+" hunger. Album "+FeastLantern.album(p));
        });
        shot("thanks",-.917,2.421,25.581,.142,2.233,23.518);
        // The loom is still there. Cross the city and talk to the same
        // woman again without rebuilding her shop.
        x=LOOM.x;z=LOOM.z;
        shot("home",0,3.624,13,-4,3,6);
        loaded(x-7,2,z+15);
        client.waitTicks(24);
        witness("Vera","home",2);
    }
    @Override protected void record(){parcel();party();picnic();}
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && pages(mc.player)==state && seats(mc.player)==invited && FeastLantern.album(mc.player)==1,128);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                var p=user();
                check(pages(p)==state && seats(p)==invited && ((state&PRIVATE)!=0)==quiet(),"wedding saved");
                check(FeastLantern.album(p)==1 && FeastLantern.choice(p)==Company.PERRIN,"travel saved");
                check(FeastLantern.visit(p)==null && p.getInventory().countItem(FeastLantern.LAMP)==1,"no duplicate feast");
            });
        }
    }
}
