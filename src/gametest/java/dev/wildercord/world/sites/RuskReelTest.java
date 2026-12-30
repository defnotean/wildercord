package dev.wildercord.world.sites;

import com.mojang.authlib.GameProfile;
import dev.wildercord.pet.*;
import dev.wildercord.world.sites.oathhold.*;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static java.lang.Math.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionResult.SUCCESS;

/** A spectator watches a bell carried by a server-side stand-in. Its
 * empty position on the street is outside the shot. Rusk's movement,
 * scent, feeding and gestures use their ordinary server interactions. */
public class RuskReelTest extends StreetFilm {
    private static final class Walker extends FakePlayer {
        Walker(ServerLevel level){super(level,new GameProfile(UUID.randomUUID(),"Breakfast"));}
    }
    private Walker handler;
    private RuskHound pet;

    private void here(double z){handler.snapTo(.5,170,z+.5,180,0);}
    private void touch(ItemStack treat){
        handler.setItemInHand(MAIN_HAND,treat);
        check(pet.mobInteract(handler,MAIN_HAND)==SUCCESS,"gesture");
    }
    private void bell(){
        handler.setItemInHand(MAIN_HAND,new ItemStack(RuskBell.BELL));
        check(RuskBell.BELL.use(level,handler,MAIN_HAND)==SUCCESS,"ring");
        handler.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
    }
    @Override protected void record(){
        // The placement callback receives whole chunks. The earlier
        // rectangle left the west dancer's post outside the floor. Keep
        // the original population and give their routes a paved margin.
        place("breakfast",-80,608,79,751,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            if(c.clipMinLx()>=-64 && c.clipMaxLx()<=63 && c.clipMinLz()>=624 && c.clipMaxLz()<=735)
                OathholdPopulation.build(c);
        });
        time(1217);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("empty",0,2.11,704,0,2.331,685);
        loaded(0,5,668);
        server(()->{
            handler=new Walker(level);
            handler.setGameMode(GameType.CREATIVE);
            here(701);
            bell();
            pet=RuskBond.live(handler);
            check(pet!=null,"dog");
            here(702.23);
        });
        client.waitFor(mc->mc.level.getEntity(pet.getId()) instanceof RuskHound,79);
        roll("offerpaw",87,(i,t)->{
            if(i==12)touch(ItemStack.EMPTY);
            double q=i/86.;
            angle(t,-1.357+1.741*q,2.023-.36*q,701.879+.136*sin(q*PI),0,1.493,700);
        });
        // Opposite three-quarter view, before the next treat. Check the
        // grounded paws and the spun fur along the back of the collar.
        client.waitTicks(12);
        var stand=world.getServer().computeOnServer(s->pet.position());
        double u=stand.x-.5,v=stand.z-.5;
        view("resting",u+.673,1.811,v+2.101,u,1.47,v);
        // The bell study shows both forepaws, the brow spots and
        // the tail to the right. Keep both sides for the wrap check.
        view("bellside",u-.742,1.733,v+1.467,u-.062,1.573,v+.018);
        view("pawside",u+.742,1.733,v+1.467,u+.062,1.573,v+.018);
        view("signal_house",u+.495,1.958,v+1.735,u+.048,1.587,v+.057);
        view("ear",u-1.88,1.72,v+1.202,u,1.53,v);
        view("distant",u+1.192,2.59,v+6.61,u,1.35,v);
        for(int k=0;k<2;k++){
            if(k!=0)world.getServer().runCommand("time add 1d");
            server(()->touch(new ItemStack(Items.COD)));
            client.waitTicks(16);
        }
        world.getServer().runCommand("time add 1d");
        client.waitTicks(41);
        roll("breakfast",68,(i,t)->{
            if(i==5)touch(new ItemStack(Items.SALMON));
            double q=i/67.;
            angle(t,2.298-.843*q,1.731-.223*sin(q*PI),700.286+1.327*q,0,1.459,700.399);
        });
        server(()->check(pet.trust()==3,"a ribbon"));
        for(int k=0;k<4;k++){
            world.getServer().runCommand("time add 1d");
            server(()->touch(new ItemStack(Items.COOKED_COD)));
            client.waitTicks(18);
        }
        client.waitTicks(37);
        server(()->check(pet.trust()==7,"family"));
        time(11600);
        roll("onthetrail",164,(i,t)->{
            if(i==4)bell();
            // The second ring asks for an unheard voice. As the market
            // changes he can choose a person in any direction. Call him
            // back with the bell before the walker heads up the street.
            if(i==51){
                System.out.println("RUSK before the walk "+pet.position()+" following a scent "+pet.leading());
                check(pet.distanceToSqr(handler)<15*15,"scent carried too far");
                if(pet.leading())bell();
                check(!pet.leading() && RuskBond.live(handler)==pet,"recall before walking");
            }
            double q=i/163.;
            double walk=clamp((q-.36)/.561,0.,1.);
            here(702.23-12.65*walk);
            double x=pet.getX()-.5,z=pet.getZ()-.5;
            angle(t,x+2.802+.249*cos(q*PI),1.793+.379*sin(q*PI),z+1.825-3.647*q,x,1.556,z-.035);
        });
        // Allow a short detour through the crowd. The walker stops on
        // the same paving without changing the hound's destination.
        server(()->System.out.println("RUSK walker stopped "+pet.position()+" gap "+pet.distanceTo(handler)));
        for(int tick=0;tick<60;tick++){
            if(world.getServer().computeOnServer(s->pet.getZ()<694 && pet.distanceToSqr(handler)<12))break;
            client.waitTicks(1);
        }
        server(()->{
            check(pet.isAlive() && !pet.leading() && pet.getZ()<694 && pet.distanceToSqr(handler)<12,"travel "+pet.position());
            System.out.println("RUSK film trailed to "+pet.blockPosition()+", trust "+pet.trust());
        });
    }
}
