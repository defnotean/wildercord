package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

import dev.wildercord.world.sites.oathhold.OathholdLaw;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;

/** Lofts and bathhouse. Test the soak with an actual Survival player. */
public final class HarborTradesWalkTest extends FleetWalk {
    private ServerPlayer player(){
        return level.getServer().getPlayerList().getPlayers().getFirst();
    }

    private void workers(CityFootpath path,boolean bath){
        int count=0,far=0;
        int a=bath?491:786,b=bath?575:918,t=bath?-286:223,u=bath?-222:287;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(p.lx()<a || p.lx()>b || p.lz()<t || p.lz()>u)continue;
            far=Math.max(far,path.steps(p.lx(),p.ly()-1,p.lz()));
            count++;
        }
        check(count==(bath?18:38),"posts "+count);
        int staff=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(a-3,0,t-2),pos(b+3,20,u+2))).size();
        check(staff>=count,"workers "+staff);
        System.out.println("SHORE "+(bath?"baths":"loft")+" crew "+count+" far "+far);
    }

    private void loft(){
        var path=new CityFootpath(level,169,787,210,917,287).from(852,1,215);
        for(var b:new int[][]{{852,0,234},{894,11,255},{811,0,269}}){
            path.near(b[0],b[1],b[2]);
            book(b[0],b[1]+1,b[2],2);
        }
        for(int s:new int[]{-1,1})for(int y=1;y<=11;y++)for(int d=3;d<=7;d++)
            path.steps(852+s*(42-d),y,232+y);
        path.steps(852,11,275);
        workers(path,false);
    }

    private void baths(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,491,-286,575,-210).from(567,1,-215);
        for(var b:new int[][]{{-10,39},{11,2},{-30,20}}){
            path.near(533+b[0],0,-266+b[1]);
            book(533+b[0],1,-266+b[1],2);
        }
        for(int s:new int[]{-1,1})for(int z=-241;z<=-231;z++)path.steps(533+10*s,0,z);
        for(int d=-7;d<=7;d++){
            for(int s:new int[]{-1,1}){
                check(at(533+d,1,-266+s*8).getFluidState().isEmpty(),"cold overflow along z");
                check(at(533+s*8,1,-266+d).getFluidState().isEmpty(),"cold overflow along x");
            }
        }
        workers(path,true);
    }

    private void stand(int x,int y,int z){
        server(()->{
            var p=player();
            p.setGameMode(GameType.SURVIVAL);
            var a=pos(x,y,z);
            p.teleportTo(level,a.x,a.y,a.z,java.util.Set.of(),180,0,false);
        });
    }

    private void dry(){
        server(()->check(!player().hasEffect(MobEffects.WATER_BREATHING),"unexpected bath effect"));
    }

    private void breathe(){
        stand(537,-1,-266);
        client.waitTicks(130);
        dry();
        stand(533,-1,-236);
        client.waitTicks(57);
        dry();
        stand(533,1,-227);
        client.waitTicks(26);
        stand(533,-1,-236);
        client.waitTicks(66);
        dry();
        client.waitTicks(72);
        server(()->{
            var p=player();
            var breath=p.getEffect(MobEffects.WATER_BREATHING);
            check(breath!=null && breath.getDuration()>=4600 && breath.getDuration()<=4800,"long breath");
            check(p.hasEffect(MobEffects.REGENERATION),"no rest");
            p.removeEffect(MobEffects.WATER_BREATHING);
            System.out.println("SHORE indoor pool, interrupted visit, full visit, breathing and recovery");
        });
    }

    @Override protected void record(){
        place("loft",783,177,920,290,this::basin);
        server(this::loft);
        view("bay",858,18,147,852,23,253);
        loaded(852,0,255);
        view("three",806,17,155,848,25,249);
        view("dock",884,9,191,852,21,243);
        view("sail",852,7,213,852,17,255);
        view("cloth",828,5,218,813,9,245);
        view("thread",864,10,223,849,17,242);
        view("looms",815,4,251,802,5,258);
        view("high",825,16,239,800,16,265);
        view("cut",882,15,265,897,15,249);
        view("behind",850,16,277,855,18,237);
        view("tops",899,62,208,847,17,265);
        time(18000);
        view("lamps",829,11,197,857,18,242);
        time(2000);
        place("shell",488,-290,591,-190,this::basin);
        server(this::baths);
        view("first",537,16,-171,533,19,-266);
        loaded(533,45,-266);
        view("dome",564,20,-176,533,24,-257);
        view("court",535,6,-210,533,15,-256);
        view("pool",537,3,-226,534,10,-254);
        view("long",543,6,-224,511,7,-255);
        view("shell",531,13,-226,533,21,-248);
        view("cold",535,5,-254,529,8,-280);
        view("sky",534,7,-257,533,35,-266);
        view("furnace",555,4,-250,570,6,-262);
        view("arches",558,5,-232,559,5,-278);
        view("linen",510,4,-255,499,5,-244);
        time(18000);
        view("light",535,8,-212,533,16,-249);
        view("copper",565,40,-209,531,13,-262);
        view("embers",556,4,-238,566,6,-246);
        breathe();
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            world=again;
            again.getServer().runOnServer(s->level=s.overworld());
            client.waitTicks(34);
            stand(534,-1,-236);
            client.waitTicks(150);
            dry();
            server(()->check(player().isInWater() && OathholdLaw.findContainingCity(level,player().blockPosition()).isPresent(),
                "reopened inside the city pool"));
            System.out.println("SHORE wait persisted after reload");
        }
    }
}
