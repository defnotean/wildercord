package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.ClockworkHouse.*;
import static dev.wildercord.world.sites.oathhold.LittleFleet.*;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Give the first six replies and then visit each brass key. Repeat
 * in a separate world for the other six replies. The water tank is
 * a test fixture above the city. Never write a completed supper,
 * selected vessel or rescue timestamp into the player's save. */
public class LanternStageTest extends SupperJourneyTest {
    protected boolean other(){return false;}
    private void stages(){
        var path=new CityFootpath(level,169,-167,-106,-103,-9).from(-132,0,-11);
        var cast=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-149,-2,-102),pos(-115,24,-16)),
            c->c.crewSeat()!=null && c.crewSeat().job()==CrewSeat.Job.PUPPETEER);
        check(cast.size()==6,"players missing "+cast.size());
        for(var actor:cast){
            var r=actor.crewSeat();
            var a=r.post();
            int i=r.boat();
            path.steps(a.lx(),a.ly()-1,a.lz());
            path.steps(x(i)-side(i)*2,y(i),z(i));
            check(actor.getName().getString().contains(r.name()),"name "+i);
            check(at(x(i),y(i)+5,z(i)).is(SEA_LANTERN) && at(x(i)-side(i),y(i)+1,z(i)).is(GOLD_BLOCK),"key "+i);
        }
        for(int z=-96;z<=-53;z++)for(int k=-3;k<=3;k++)path.steps(-132+k,16,z);
        for(int z=-29;z<=-15;z++)for(int k=-3;k<=3;k++)path.steps(-132+k,0,z);
        path.steps(-162,16,-73);
    }

    private void arrive(){
        view("foyer",-132,19.03,-58,-132,22,-96);
        loaded(-138,21,-67);
        server(this::stages);
        view("aisle",-132,2.677,-11,-132,9.8,-37);
        view("from_below",-131,3.348,-25,-132,14.811,-51);
        view("arch",-131,19,-54,-132,22,-98);
        view("west",-131,19,-73,-167,21,-73);
        view("see",-132,19,-75,-126,21,-67);
        view("player",-134.85,18.92,-64.8,-137,18.3,-63);
        speak(29+1,"player");
        pick(0);
        picture("empty");
        leave();
        server(()->check(hull(user())==0,"ship before the ending"));
    }
    private void wind(int i){
        long[] start={0};
        server(()->{
            touch(x(i)-side(i),y(i)+1,z(i),side(i)<0?Direction.EAST:Direction.WEST);
            start[0]=winding(user());
            check((start[0]&7)==i+1 && (start[0]>>>3)==level.getGameTime(),"winding "+i+" "+start[0]);
            angle(level.getGameTime(),x(i)-side(i)*5.226,y(i)+3.462,z(i),x(i),y(i)+3.412,z(i));
        });
        client.waitFor(mc->winding(mc.player)==start[0],160);
        long begin=start[0]>>>3;
        client.waitFor(mc->mc.level.getGameTime()>=begin+55,150);
        picture("arrival"+i);
        client.waitFor(mc->mc.level.getGameTime()>=begin+199,274);
        picture("ending"+i);
        server(()->check(ending(FamilySupper.page(user()),i)==(other()?2:1),"missing answer "+i));
    }
    private void streetModel(int i){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,-131.5,170+y(i),z(i)+.5,Set.of(),180,18,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        client.waitTicks(13);
        picture("hull"+i);
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    private void command(String cmd,int expect){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer supper boats "+cmd));
        client.waitFor(mc->hull(mc.player)==expect,90);
        server(()->check(hull(user())==expect,"fleet "+cmd));
    }

    private void dive(){
        // A separate open-topped tank. On reload the vessel stays
        // selected but it must not generate a second breath.
        server(()->{
            for(int x=-117;x<=-109;x++)for(int z=-95;z<=-87;z++)for(int y=210;y<=215;y++){
                boolean wall=x==-117 || x==-109 || z==-95 || z==-87 || y==210;
                level.setBlockAndUpdate(new BlockPos(x,y,z),(y==210 && ((x+z)&1)==0?SEA_LANTERN:wall?GLASS:WATER).defaultBlockState());
            }
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,-112.5,211.01,-90.5,Set.of(),180,12,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(18);
        command("stow",-6);
        server(()->{
            check(user().isUnderWater(),"dry tank");
            user().setAirSupply(31);
        });
        client.waitTicks(10);
        server(()->{
            check(!user().hasEffect(MobEffects.WATER_BREATHING) && user().getAirSupply()<31,"stowed");
            user().setAirSupply(61);
        });
        command("launch",6);
        server(()->user().setAirSupply(31));
        client.waitTicks(10);
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.WATER_BREATHING) && p.getAirSupply()>262,"breath");
            check(level.getGameTime()-wake(p)<19,"wake");
        });
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        client.waitTicks(8);
        picture("breath");
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        server(()->{
            user().removeEffect(MobEffects.WATER_BREATHING);
            user().setAirSupply(31);
        });
        client.waitTicks(9);
        server(()->{
            check(user().getAirSupply()<31 && !user().hasEffect(MobEffects.WATER_BREATHING),"twice before dawn");
            user().setAirSupply(300);
        });
        world.getServer().runCommand("time add 24000");
        client.waitTicks(9);
        server(()->user().setAirSupply(30));
        client.waitTicks(10);
        server(()->{
            check(user().hasEffect(MobEffects.WATER_BREATHING) && user().getAirSupply()>262,"dawn");
            user().removeEffect(MobEffects.WATER_BREATHING);
            user().setAirSupply(user().getMaxAirSupply());
        });
        System.out.println("STAGE rescue, stow and launch, no second breath, refill at dawn");
    }
    @Override protected void record(){
        inn();
        view("ready",86,3,97,84,3,109);
        loaded(86,9,98);
        server(()->user().getInventory().clearContent());
        for(int i=0;i<6;i++)order(i);
        street("steps",-196,-187,-82,15);
        arrive();
        view("tables",-166,19,-68,-171,18.4,-79);
        loaded(-165,25,-61);
        for(int i=0;i<6;i++){
            speak(i+7,"give"+i);
            pick(0);
            pick(other()?1:0);
            leave();
        }
        server(()->check(served(FamilySupper.page(user()))==ALL,"finished portions"));
        for(int i=0;i<6;i++){
            view("near"+i,WALK,3.07+y(i),z(i)+3.82,x(i),y(i)+3.86,z(i));
            wind(i);
            speak(29+i,"wind"+i);
            pick(0);
            picture("sail"+i);
            leave();
            int which=i+1;
            client.waitFor(mc->hull(mc.player)==which,90);
            streetModel(i);
        }
        time(14100);
        view("twilight",-131.5,19,-59,-132,20,-88);
        view("night",-131.5,2.71,-13,-132,7,-38);
        System.out.println("STAGE "+(other()?"second":"first")+" answers, all six lamps, keys, players and vessels");
        time(5900);
        dive();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(41);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(hull(p)==6 && winding(p)==0,"retained selection, no replay");
                check(served(FamilySupper.page(p))==ALL,"all meals saved");
                for(int i=0;i<6;i++)check(ending(FamilySupper.page(p),i)==(other()?2:1),"restored "+i);
                check(p.isUnderWater(),"wet after reload");
                p.setAirSupply(32);
            });
            client.waitTicks(13);
            again.getServer().runOnServer(s->{
                var p=user();
                check(p.getAirSupply()<32 && !p.hasEffect(MobEffects.WATER_BREATHING),"repeated rescue after reload");
                p.setAirSupply(p.getMaxAirSupply());
            });
            check(client.computeOnClient(mc->hull(mc.player)==6),"client vessel on reload");
            System.out.println("STAGE six answers, boat and spent rescue restored");
        }
    }
}
