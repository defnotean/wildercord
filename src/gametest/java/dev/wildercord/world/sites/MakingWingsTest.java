package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench.*;
import static java.lang.Math.*;

/** An avenue and the public forge drawn through the chunk clips.
 * Observe the workers from street level, use their desks through
 * the live callbacks, and return to the same place after a reload. */
public class MakingWingsTest extends ANewDay {
    protected static final BlockPos CITY=new BlockPos(0,169,0);
    @Override protected int fieldOfView(){return 63;}
    @Override protected int distance(){return 11;}
    private int before;
    private UUID smith;
    protected void road(){
        place("wings",-209,7,-3,157,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(2122);
        view("walk",-35,2.715,39,-43,6.583,59);
        loaded(-40,1,58);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,225);
    }
    private final Map<Integer,Vec3> positions=new HashMap<>();
    private final Set<Integer> moving=new HashSet<>();
    private List<OathholdCitizen> group(){
        return level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-210,0,12),pos(-20,8,151)),p->p.wingMaker()!=null);
    }
    private void census(){
        server(()->{
            var seen=new HashSet<Integer>();
            for(var p:group()){
                var f=p.wingMaker();
                int k=f.id();
                check(seen.add(k),"duplicate "+k);
                check(p.getName().getString().equals(f.name()),"wrong person "+f);
                var older=positions.putIfAbsent(k,p.position());
                if(older!=null && older.distanceToSqr(p.position())>.36)moving.add(k);
                if(k==61)smith=p.getUUID();
            }
        });
    }
    protected void walk(){
        road();
        census();
        server(()->{
            book(-39,1,61,5);
            for(var f:WingMaker.ALL){
                int n=abs(f.dx())+abs(f.dz());
                for(int j=0;j<=n;j++){
                    int x=f.post().lx()+j*f.dx()/n,z=f.post().lz()+j*f.dz()/n;
                    for(int y=1;y<=3;y++)check(at(x,y,z).isAir(),f.name()+" "+x+" "+y+" "+z+" "+at(x,y,z));
                    check(!at(x,0,z).isAir(),"paving "+f.name());
                }
            }
        });
        view("palace",-26,12.47,35,-43,9,58);
        view("roost",-32.527,2.877,58.396,-43,4.941,58);
        view("glass",-35.631,2.72,41.31,-29,3.55,44);
        view("spring",-35,2.717,69,-30,3.843,76);
        view("song",-37.927,2.713,58.175,-42,2.972,58);
        view("ring",-38.426,7.774,57.676,-43,8.374,58);
        view("braid",-37,2.347,91,-34,3.11,70);
        census();
        var f=WingMaker.get(9);
        meet(f.name(),"sela",m->m.wingMaker()==f);
        pick(0);picture("music");
        leave();
    }
    protected static InteractionResult use(ServerPlayer p,BlockPos at,Direction face){
        var hit=new BlockHitResult(Vec3.atCenterOf(at),face,at,false);
        return UseBlockCallback.EVENT.invoker().interact(p,p.level(),InteractionHand.MAIN_HAND,hit);
    }
    protected static void stepIn(ServerPlayer p,BlockPos key,Direction side){
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var u=key.relative(side,2);
        float yaw=(float)toDegrees(atan2(side.getStepX(),-side.getStepZ()));
        p.teleportTo(p.level(),u.getX()+.5,u.getY()+.007,u.getZ()+.5,Set.of(),yaw,28,false);
        p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
    }
    protected void approach(Bench a){
        server(()->stepIn(user(),a.at.offset(CITY),a==SONG?Direction.EAST:Direction.SOUTH));
        client.waitTicks(15);
    }
    protected void hit(Bench a,int expect){
        var p=user();
        var pos=CITY.offset(a.at);
        check(level.getBlockState(pos).is(a.button),"desk "+pos);
        var result=use(p,pos,a==SONG?Direction.EAST:Direction.SOUTH);
        check(result==InteractionResult.SUCCESS_SERVER && TwinBook.read(p).step()==expect,
            "control "+a+" "+expect+" "+result+" "+TwinBook.read(p)+" "+p.position());
    }
    protected void cut(){
        server(()->{
            check(TwinBook.read(user()).step()==0,"clean box");
            hit(SONG,1);
            hit(SONG,1);
        });
        picture("tune");
        server(()->user().setGameMode(GameType.SPECTATOR));
        view("lane",-38.322,2.693,116,-115,3.271,115);
        census();
        view("southeast",-116,4.73,115,-167,4.108,111);
        view("makers",-160,10.028,127,-168,5.071,108);
        loaded(-171,1,110);
        server(()->{
            book(-158,1,109,4);
            for(int i=0;i<16;i++)check(level.getBlockState(plinth(i).offset(CITY)).is(
                net.minecraft.world.level.block.Blocks.LODESTONE),"missing "+i);
        });
        approach(HAMMER);
        server(()->hit(HAMMER,1));
        approach(HEAT);
        server(()->{
            var p=user();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            use(p,HEAT.at.offset(CITY),Direction.SOUTH);
            check(TwinBook.read(p).step()==1,"occupied hand");
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            hit(HEAT,2);
        });
        picture("bellows");
        server(()->user().setGameMode(GameType.SPECTATOR));
        view("fire",-178.194,3.1,117.284,-181,3.517,112);
        view("forge",-164,2.673,121,-164,6.004,76);
        view("smith",-169.846,2.512,115.417,-171,4.373,110);
        census();
    }

    protected void press(int n){
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            if(floorMod(t,62)<n || floorMod(t,62)>n+7)return false;
            int expected=n==14?2:n==38?3:4;
            hit(HAMMER,expected);
            hit(HAMMER,expected);
            System.out.println("WINGS press "+t+" "+n+" step "+expected);
            return true;
        },159);
        client.waitTicks(3);
        picture("hammer"+n);
    }
    protected void quench(){
        approach(HAMMER);
        press(14);press(38);
        world.getServer().waitFor(s->floorMod(level.getGameTime(),62)<18,81);
        press(42);
        approach(BATH);
        server(()->{
            before=user().totalExperience;
            hit(BATH,5);
            hit(BATH,5);
            check(user().totalExperience==before+100,"one award");
            user().setGameMode(GameType.SPECTATOR);
        });
        view("breath",-146.846,4.004,113.27,-147.844,2.819,109);
        view("fly",-152.7,4.303,116,-148,5.761,109.3);
        client.waitFor(mc->TwinBook.read(mc.player).made(),48);
        census();
        view("plate",-148.982,2.766,113.317,-149.112,3.27,118);
        view("crests",-162,3.35,112.121,-146,3.913,118);
        time(13711);
        view("lamps",-134,4.715,115,-169,4.031,115);
        view("dusk",-164,13.4,132,-164,5.932,105);
        view("furnace",-170,3.62,115.842,-176,4.11,109);
        view("lane2",-126,3.017,108,-127,5.237,65);
        view("tools",-126,2.712,99,-132,3.768,97);
        view("gate",-127,3.067,73,-163,5.796,73);
        census();
        server(()->{
            check(positions.size()==72,"unseen posts "+positions.size()+" "+positions.keySet());
            check(moving.size()>=51,"moving "+moving.size());
            check(smith!=null,"Tin missing");
            System.out.println("WINGS people "+positions.size()+" active "+moving.size()+" and a pair at "+TwinBook.read(user()).town());
        });
    }
    @Override protected void record(){
        walk();approach(SONG);cut();quench();
        time(23144);
        view("return",-34,2.771,84,-43,8.731,58);
        view("swallows",-33.478,10.261,47,-43,9.287,58);
        view("steps",-37,2.818,54,-42,3.661,58);
        view("yard",-155,5.693,116,-170,4.997,113);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && TwinBook.read(mc.player).made(),253);
            client.waitTicks(45);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(TwinBook.read(p).made() && TwinBook.read(p).town().equals(CITY),"box lost");
                check(p.level().getEntity(smith) instanceof OathholdCitizen who &&
                    who.wingMaker()==WingMaker.get(61),"smith lost");
            });
        }
    }
}
