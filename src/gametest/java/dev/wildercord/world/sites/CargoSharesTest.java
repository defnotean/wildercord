package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import static dev.wildercord.world.sites.oathhold.PilotBook.*;
import dev.wildercord.lore.Postbag;
import net.minecraft.world.inventory.ChestMenu;
import com.mojang.blaze3d.platform.InputConstants;
import static dev.wildercord.world.sites.MakingWingsTest.*;
import static java.lang.Math.*;

/** The seven hook keys through the ordinary client. Supply each boss's
 * existing keepsake through the reward service. The separate pilot
 * journey follows one chart to a generated lair for a real award. */
public class CargoSharesTest extends ANewDay {
    protected Manifest a;
    protected BlockPos key;
    private int progress,movers;
    private UUID id;
    private DockHand clerk;
    @Override protected int fieldOfView(){return 62;}
    protected void pier(int r){
        server(()->user().setGameMode(GameType.SPECTATOR));
        place("pier"+(r+120),533,r-48,718,r+48,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(r==0?4782:r>0?10449:2146);
        view("gate",557,4.237,r,571,7.231,r);
        loaded(566,1,r);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,223);
        view("hall",603,4.193,r,615,5.237,r);
        view("signal",654,4.931,r,679,7.134,r);
    }
    protected void look(String word,double u,double y,double v,double tx,double ty,double tz){
        int s=a.side;
        view(a.slug()+"_"+word,a.x+u*s,y,a.pier+v*s,a.x+tx*s,ty,a.pier+tz*s);
    }
    protected void aim(){
        server(()->stepIn(user(),key,a.side>0?Direction.NORTH:Direction.SOUTH));
        client.waitFor(mc->mc.level.hasChunkAt(key) && mc.player.blockPosition().distManhattan(key)<4,243);
        client.waitTicks(11);
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(key),81);
    }
    protected void useKey(){
        check(client.computeOnClient(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(key)),"aim "+key);
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
    }
    protected void start(Manifest ship){
        a=ship;key=CITY.offset(a.key());
        server(()->user().setGameMode(GameType.SPECTATOR));
        look("approach",-6.79,4.532,-1.995,0,5.421,4.933);
        loaded(a.x,2,a.key().getZ());
        look("side",7.997,4.99,14.873,0,3.621,10);
        look("lamp",.257,3.526,.132,0,4.531,5);
    }
    private void talk(){
        int x=a.x==679?669:a.x-6,z=a.pier+3*a.side;
        clerk=DockHand.ALL.stream().filter(f->f.post().lx()==x && f.post().lz()==z).findFirst().orElseThrow();
        check(clerk.vessel()==a,"ship "+clerk);
        var actors=new HashMap<UUID,net.minecraft.world.phys.Vec3>();
        server(()->{
            for(var actor:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(key).inflate(30,7,15))){
                if(actor.stevedore()==clerk)id=actor.getUUID();
                if(actor.stevedore()!=null)actors.put(actor.getUUID(),actor.position());
            }
            check(actors.containsKey(id) && actors.size()>4,"crew "+actors.size()+" at "+key);
        });
        meet(clerk.name(),"meet_"+a.slug(),p->p.stevedore()==clerk);
        pick(0);picture(a.slug()+"_account");pick(0);picture(a.slug()+"_task");leave();
        server(()->{
            int moving=0;
            for(var e:actors.entrySet())if(level.getEntity(e.getKey()) instanceof OathholdCitizen f &&
                f.position().distanceToSqr(e.getValue())>.16)moving++;
            check(moving>0,"people standing "+a);
            movers+=moving;
        });
    }
    protected void ready(){
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            return a.green(t) && a.green(t+10);
        },233);
    }
    protected void load(){
        aim();
        if(a==Manifest.KITE){
            server(()->{
                var p=user();
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
                use(p,key,Direction.SOUTH);
                check(notes(p)==0,"hand");
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            });
            world.getServer().waitFor(s->{
                long t=level.getGameTime();
                return !a.green(t-6) && !a.green(t) && !a.green(t+18);
            },192);
            useKey();client.waitTicks(8);
            server(()->check(notes(user())==0,"mistimed"));
            picture("wait");
        }
        ready();
        useKey();
        client.waitFor(mc->a.sent(notes(mc.player)),83);
        client.waitTicks(6);
        picture("drop_"+a.slug());
        server(()->{
            check(!a.paid(notes(user())),"double on load");
            check(last(user())>=0,"drop");
            user().setGameMode(GameType.SPECTATOR);
        });
        look("afloat",4.938,2.736,16.91,.28,1.956,12);
        double x=world.getServer().computeOnServer(s->a.boat(level.getGameTime()+18));
        look("cross",-.428,3.492,6.971,x,1.46,12);
    }
    private void collect(boolean old){
        aim();
        int before=world.getServer().computeOnServer(s->{
            if(!old){
                check(use(user(),key,Direction.UP)==InteractionResult.SUCCESS_SERVER,"press");
                check(!a.paid(notes(user())),"no trophy");
                check(Postbag.grant(user(),a.proof),"grant");
            }
            return user().getInventory().countItem(fee(a).item());
        });
        client.waitTicks(7);
        useKey();
        client.waitFor(mc->a.paid(notes(mc.player)),122);
        client.waitTicks(4);
        progress|=a.flag()|a.flag()<<8;
        server(()->{
            var p=user();
            check(notes(p)==progress,"book "+notes(p)+" expected "+progress);
            check(p.getInventory().countItem(fee(a).item())==before+fee(a).count(),"pay "+fee(a));
            System.out.println("WHARF "+a+" "+key+" book "+progress+" earned "+fee(a)+" calls "+left(p));
        });
        picture("settled_"+a.slug());
    }
    protected void command(String action){
        server(()->level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),
            "adventurer cargo "+action));
        client.waitTicks(7);
    }
    private void chest(boolean atPier){
        int before=world.getServer().computeOnServer(s->user().totalExperience);
        if(atPier)useKey();else command("locker");
        client.waitFor(mc->mc.player.containerMenu instanceof ChestMenu,122);
        client.waitTicks(8);
        server(()->{
            var p=user();
            check(p.containerMenu instanceof ChestMenu menu && menu.getSlot(11).getItem()==p.getEnderChestInventory().getItem(11)
                && menu.getSlot(11).getItem().getCount()==3,"shared locker");
            check(p.totalExperience==before,"second payment");
        });
        picture((atPier?"ashore_":"aboard_")+a.slug());
        try{client.getInput().pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(1);}
        finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(9);
        server(()->check(user().containerMenu==user().inventoryMenu,"shut"));
    }
    @Override protected void record(){
        int row=-999;
        for(var ship:List.of(Manifest.KITE,Manifest.HART,Manifest.BELLHOUSE,Manifest.SALT,
                Manifest.SCHOOL,Manifest.CROWN,Manifest.TENDER)){
            if(row!=ship.pier){row=ship.pier;pier(row);}
            start(ship);
            talk();
            boolean old=ship.ordinal()%2==1;
            if(old){
                aim();
                server(()->check(Postbag.grant(user(),a.proof),"previous victory"));
            }
            if(a==Manifest.KITE){
                aim();command("locker");
                server(()->check(user().containerMenu==user().inventoryMenu,"unearned locker"));
            }
            load();
            collect(old);
            if(a==Manifest.KITE){
                server(()->user().getEnderChestInventory().setItem(11,new ItemStack(Items.BOOK,3)));
                chest(true);chest(false);
                command("locker");
                server(()->check(left(user())==0 && user().containerMenu==user().inventoryMenu,"debited"));
                chest(true);
                meet(clerk.name(),"after",p->p.stevedore()==clerk);
                pick(0);picture("after_pay");leave();
            }
        }
        chest(false);chest(false);
        server(()->{
            check(left(user())==Integer.MAX_VALUE,"unlimited");
            System.out.println("WHARF seven jobs, "+progress+", "+movers+" moving observations and three books in the locker");
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && notes(mc.player)==0x7f7f,417);
            client.waitTicks(65);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(left(p)==Integer.MAX_VALUE && p.getEnderChestInventory().getItem(11).getCount()==3,"return visit");
                check(p.level().getEntity(id) instanceof OathholdCitizen f && f.stevedore()==clerk,"named winch tender");
            });
        }
    }
}
