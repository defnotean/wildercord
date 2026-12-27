package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.PaperFleet.current;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;
import static dev.wildercord.world.sites.oathhold.Season.*;
import static java.lang.Math.*;

/** Start each heat with Use on the gold. Steer with ordinary movement
 * keys. No position corrections or score writes between the two bells. */
public class ClubRunTest extends RainGateTest {
    protected boolean lights(){return true;}
    protected boolean perfect(){return true;}
    protected void stand(Season g,double x,double z,float pitch){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.teleportTo(level,g.x+.5+x*g.face,170,g.z+.5+z*g.face,Set.of(),g.face>0?180:0,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    protected void switchBank(Season g){
        server(()->user().setGameMode(GameType.SPECTATOR));
        lens(g,"arrival",2,4.82,28,0,10,0);
        loaded(g.x,CROWN,g.z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,158);
    }
    protected FoldRace start(Season g){
        server(()->stand(g,0,26.5,32.94F));
        client.waitTicks(13);
        client.getInput().pressKey(o->o.keyUse);
        client.waitFor(mc->current(mc.player)!=null,55);
        client.runOnClient(mc->mc.player.setXRot(6.3F));
        return client.computeOnClient(mc->current(mc.player));
    }
    protected void steer(FoldRace race,double target){
        double at=client.computeOnClient(mc->race.helm(mc.player.getX()));
        if(abs(at-target)<.39)return;
        int s=target>at?1:-1;
        var in=client.getInput();
        if(s>0)in.holdKey(o->o.keyRight);else in.holdKey(o->o.keyLeft);
        try{
            client.waitFor(mc->(target-race.helm(mc.player.getX()))*s<.33,33);
        }finally{
            if(s>0)in.releaseKey(o->o.keyRight);else in.releaseKey(o->o.keyLeft);
        }
    }

    protected void sail(Season gate){
        var host=world.getServer();
        int xp=host.computeOnServer(s->user().totalExperience);
        FoldRace race=start(gate);
        check(race.gate()==gate,"heat");
        String title=gate.token.toLowerCase(java.util.Locale.ROOT);
        boolean[] watch={false};
        int n=perfect()?8:6;
        client.waitTicks(7);
        picture(title+"_signal");
        for(int i=0;i<8;i++){
            double u=race.u(i);
            if(i>=n)u=u==0?2.19:0;
            steer(race,u);
            int at=i,when=race.cross(i);
            if(i==3 || i==6){
                client.waitTicks(3);
                picture(title+(i==3?"_bend":"_home"));
            }
            host.waitFor(s->level.getGameTime()>=race.start()+when+2,139);
            server(()->{
                var heat=current(user());
                check(heat!=null && heat.score()==min(n,at+1),"pass "+at+" "+heat+" at "+user().position());
                if(!watch[0])watch[0]=level.getEntitiesOfClass(OathholdCitizen.class,
                    new AABB(gate.at(home,0,0,12)).inflate(18,6,19),f->f.atBoats() && f.spectator()!=0).size()>=3;
            });
        }
        check(watch[0],"spectators");
        host.waitFor(s->level.getGameTime()>race.start()+race.finish()+7,133);
        server(()->{
            check(best(card(user()),gate)==n,"mark");
            check(user().totalExperience-xp==(perfect()?150:100),"new score "+user().totalExperience);
        });
        client.waitTicks(13);
        picture(title+"_finish");
        host.waitFor(s->current(user())==null,81);
        System.out.println("FOLDED "+gate+" "+n+" lights at the gold bell, normal inputs, applause from the bank");
    }

    protected void talk(Season gate,String name,String label){
        lens(gate,"queue",0,3.62,24,7,2,18);
        loaded(gate.x,CROWN,gate.z);
        meet(name,label,c->c.getName().getString().contains(name));
    }
    private void finish(){
        talk(LEAF,"Nett Kettle","opponent");
        leave();
        talk(LEAF,"Ada Hole","ada");
        pick(3);
        picture("punched");
        pick(0);
        picture("twenty_eight");
        pick(lights()?0:1);
        picture("launch_name");
        server(()->{
            int bits=card(user());
            check(wins(bits)==4 && survivors(bits)==27,"windows");
            check((bits&NAME)==(lights()?LIGHTS:RESCUE),"inscription");
            check(gilded(bits)==(perfect()?4:0),"crown");
            check(user().totalExperience==(perfect()?900:700),"fleet XP "+user().totalExperience);
        });
        leave();
    }

    protected void order(){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer boats sail"));
        client.waitTicks(8);
    }
    protected void camera(CameraType type,String label){
        client.runOnClient(mc->mc.options.setCameraType(type));
        client.waitTicks(9);
        picture(label);
    }
    private net.minecraft.server.level.ServerPlayer guest;

    /** Fabric's FakePlayer unconditionally declines every vehicle.
     * Use a detached ordinary player and a local packet sink in this
     * disposable server. No connection to the outside or second client. */
    private void visitor(){
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"BoatGuest");
        guest=new net.minecraft.server.level.ServerPlayer(level.getServer(),level,profile,user().clientInformation());
        var sink=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        guest.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),sink,guest,
            net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false));
    }

    private void embark(){
        server(()->stand(LEAF,0,27,89));
        client.waitTicks(15);
        order();
        server(()->check(!user().isPassenger(),"no boat on land"));
        server(()->stand(LEAF,0,24,38.75F));
        client.waitTicks(19);
        order();
        client.waitFor(mc->mc.player.getVehicle() instanceof PaperLaunch,79);
        var start=world.getServer().computeOnServer(s->{
            var boat=(PaperLaunch)user().getVehicle();
            check(boat!=null && boat.night()==lights() && boat.oars()==(perfect()?4:0),"trim");
            check(user().hasEffect(lights()?MobEffects.NIGHT_VISION:MobEffects.WATER_BREATHING),"blessing");
            return boat.position();
        });
        try{
            client.runOnClient(mc->mc.player.setXRot(6.6F));
            camera(CameraType.FIRST_PERSON,"paper_pilot");
            camera(CameraType.THIRD_PERSON_BACK,"paper_stern");
            var in=client.getInput();
            in.holdKeyFor(o->o.keyUp,35);
            client.waitTicks(3);
            picture("paper_wake");
            camera(CameraType.THIRD_PERSON_FRONT,"paper_bow");
            client.runOnClient(mc->mc.player.setYRot(mc.player.getYRot()+75));
            client.waitTicks(9);
            picture("paper_broadside");
            server(()->check(user().getVehicle() instanceof PaperLaunch boat
                && boat.getZ()<start.z-2.5,"rowing "+start+" "+user().position()));
        }finally{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        }
        server(()->{
            visitor();
            var boat=(PaperLaunch)user().getVehicle();
            guest.setPos(boat.position().add(1,0,0));
            boat.interact(guest,InteractionHand.MAIN_HAND,Vec3.ZERO);
            check(guest.getVehicle()==boat && boat.getFirstPassenger()==user(),"second seat");
        });
        client.waitTicks(46);
        server(()->{
            check(guest.hasEffect(lights()?MobEffects.NIGHT_VISION:MobEffects.WATER_BREATHING),"passenger blessing");
        });
        client.getInput().holdKeyFor(o->o.keyShift,4);
        client.waitTicks(14);
        server(()->{
            check(!guest.isPassenger(),"visitor released");
            check(!user().isPassenger() && level.getEntitiesOfClass(PaperLaunch.class,
                user().getBoundingBox().inflate(41)).isEmpty(),"fold");
            stand(LEAF,6,16,0);
        });
    }

    @Override protected void record(){
        row(-1);
        switchBank(Season.SNOW);
        server(()->stand(Season.SNOW,0,24,38.75F));
        client.waitTicks(13);
        order();
        server(()->check(!user().isPassenger(),"no early boat"));
        sail(Season.SNOW);
        switchBank(BUD);
        sail(BUD);
        server(()->user().setGameMode(GameType.SPECTATOR));
        row(1);
        switchBank(SUN);
        sail(SUN);
        switchBank(LEAF);
        sail(LEAF);
        finish();
        embark();
        System.out.println("FOLDED passenger boarded, shared blessing and was released when pilot left");
        System.out.println("FOLDED crew "+(lights()?"Watchlight":"All Aboard")+" claimed, denied early and dry launch, rowed and folded");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,178);
            again.getServer().waitFor(s->!s.getPlayerList().getPlayers().isEmpty(),140);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                int bits=card(user());
                check(current(user())==null && !user().isPassenger(),"no running heat");
                check((bits&NAME)==(lights()?LIGHTS:RESCUE),"permanent");
                for(var g:PORTS)check(best(bits,g)==(perfect()?8:6),"four bests");
            });
            again.getServer().waitFor(s->!s.overworld().getEntitiesOfClass(OathholdCitizen.class,
                new AABB(LEAF.at(home,0,0,12)).inflate(17,6,18),c->c.atBoats() &&
                    c.getName().getString().contains("Ada Hole")).isEmpty(),177);
            System.out.println("FOLDED four personal bests, name and Ada's post survived reload");
        }
    }
}
