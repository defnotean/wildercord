package dev.wildercord.world.sites;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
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
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.HotRolls.*;

/** The terrace uses the real builders in clips. Trigger all four boards,
 * hear four different answers, feed friends at a Rime school, then reopen.
 * As in the other district walks the camera moves between addresses. */
public final class RedRamWalkTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 65;}
    @Override protected int distance(){return 8;}
    private final Map<Integer,Vec3> home=new HashMap<>();
    private final Set<Integer> moving=new HashSet<>();
    private static final BlockPos BASE=new BlockPos(0,169,0);
    private static final int[] PARTS={10,11,14,15};
    private int before;
    private UUID oldFriend;

    private void people(){
        var list=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(-111,184,-97,-43,190,-46),p->p.baker()!=null);
        var ids=new HashSet<Integer>();
        for(var a:list){
            var f=a.baker();
            check(f==a.procession() && ids.add(f.id()),"duplicate worker "+f.name());
            check(a.isAlive() && a.getName().getString().equals(f.name()),"identity "+f.name());
            check(a.getHealth()==a.getMaxHealth() && Math.abs(a.getY()-186)<.08,"worker at risk "+f.name()+" "+a.position());
            var was=home.putIfAbsent(f.id(),a.position());
            if(was!=null && a.position().distanceToSqr(was)>.49)moving.add(f.id());
        }
        check(ids.size()==16,"staff "+ids);
    }

    private void yard(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        street("redram",-144,-128,-17,-17);
        time(2692);
        view("daylight",-74,25,-26,-74,29.95,-56);
        loaded(-74,39,-51);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,183);
        view("front",-74,21.73,-29,-74,29.12,-56);
        server(()->{
            people();
            before=user().totalExperience;
            for(int x=-78;x<=-70;x++)for(int z=-66;z<=-47;z++)
                for(int y=17;y<=20;y++)check(at(x,y,z).isAir(),"under the arch "+x+" "+y+" "+z);
            for(int s:new int[]{-1,1})for(int i=0;i<4;i++){
                var a=BASE.offset(pad(s,i));
                check(level.getBlockState(a.below()).is(Blocks.GILDED_BLACKSTONE),"missing board "+a);
            }
        });
        view("court",-52,31.46,-26,-78,30,-56);
        view("horns",-74,30.32,-26,-74,30.31,-56);
        view("spiral",-54,40,-40,-74,36,-55);
        view("overview",-80,75,-27,-82,18,-71);
        view("oven",-91,18.84,-49,-94,19.48,-57);
        view("east",-57,18.85,-49,-54,19.98,-57);
        view("under",-94.42,19.48,-51.42,-94.1,18.45,-56);
        view("cross",-87.3,18.88,-47.62,-73,19.64,-51.8);
        view("laneway",-100.5,18.72,-55,-100.5,20.13,-87);
        server(this::people);
        view("quarters",-98,19.16,-61,-101,20.29,-88);
        view("hall",-97,19.86,-79,-104,20,-74);
        view("shield",-99,18.67,-92,-103,18.82,-91);
        view("dial",-74,36.18,-79,-74,35,-57);
        server(this::people);
        view("from_bench",-95,18.63,-49.76,-92,19.37,-57);
        time(14264);
        view("light",-88,23.76,-27,-73,29.94,-57);
        view("dusk",-74,20.14,-30,-74,29.47,-56);
        view("night",-74,31.71,-28,-74,30.02,-56);
        view("lanterns",-98,19.64,-60,-102,20.76,-92);
        server(()->{
            people();
            for(var f:RamHand.ALL)check(moving.contains(f.id()),"No movement from "+f.name());
            System.out.println("RAM 16 named people, clear arch, both ovens, all workers moved");
        });
        time(4005);
    }
    private void arrange(int i){
        var at=BASE.offset(pad(-1,i));
        server(()->MakingWingsTest.stepIn(user(),at,Direction.SOUTH));
        client.waitTicks(14);
        client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(at)));
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(at),85);
    }
    private void press(){
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
        client.waitTicks(5);
    }
    private void bake(){
        server(()->{
            var p=user();
            p.getInventory().clearContent();
            check(tray(p)==0,"fresh tray");
            var b=pad(-1,2);
            touch(b.getX(),b.getY(),b.getZ(),Direction.SOUTH);
            check(tray(p)==0,"red before blue");
        });
        for(int j=0;j<4;j++){
            int i=j;
            arrange(i);
            if(i==0)client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register map table 14"));
            client.waitFor(mc->{
                var bird=LanternRegister.guide(mc.player);
                return bird!=null && BASE.offset(pad(-1,i)).equals(bird.at());
            },111);
            if(i==1){
                world.getServer().waitFor(s->Math.floorMod(level.getGameTime()+31,72)==38,91);
                press();
                check(client.computeOnClient(mc->stage(tray(mc.player))==1),"early fold");
            }
            picture("dough"+i);
            world.getServer().waitFor(s->Math.floorMod(level.getGameTime()+i*31,72)<8,91);
            press();
            client.waitFor(mc->stage(tray(mc.player))==i+1,73);
        }
        picture("all_hot");
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register clear"));
        client.waitFor(mc->LanternRegister.guide(mc.player)==null,92);
        System.out.println("RAM the chart followed all four steps in the west oven");
    }
    private void talk(int id,String tag){
        var who=RamHand.get(id);
        meet(who.name(),tag,c->c.baker()==who);
    }
    private void distribute(){
        for(int i=0;i<4;i++){
            int id=PARTS[i],order=i;
            talk(id,"order_"+id);
            pick(0);
            picture("table_"+id);
            leave();
            server(()->check(chosen(tray(user()),order)==id && eaten(tray(user()))==(order+1)*4,"wrong table "+order));
        }
        talk(9,"neighbour");
        leave();
        view("after",-74,36.18,-79,-74,35,-57);
        talk(5,"perrin");
        pick(0);
        picture("settled");
        pick(0);
        picture("shares");
        leave();
        server(()->check(taught(tray(user())) && user().totalExperience==before+96 && user().getInventory().countItem(Items.BREAD)==4,"payment"));
        talk(5,"perrin_again");
        pick(0);leave();
        server(()->check(user().totalExperience==before+96 && user().getInventory().countItem(Items.BREAD)==4,"repeat payment"));
        System.out.println("RAM served four pairs by conversation, 96 XP and four loaves once");
    }

    private InteractionResult atFire(BlockPos fire){
        return UseBlockCallback.EVENT.invoker().interact(user(),level,InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(fire),Direction.UP,fire,false));
    }

    // The test puts down a fire and seats pupils from this actual
    // generated school. Supply the friendship records for four of them.
    private void fire(){
        var upper=new SchoolCourtPiece(new BlockPos(1824,184,56),Direction.EAST,"rime",-15);
        var school=SchoolCourtPiece.campus(upper,-6);
        var gate=school.localPosition(0,1,0);
        time(3422);
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            user().teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(school.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(school);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),398);
        client.waitTicks(54);
        server(()->{
            var players=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(132,25,132),
                a->a.isAlive() && a.resident() && a.address()==gate.asLong() && a.food()<18 &&
                    !a.life().ateRecently(level.getGameTime()));
            check(players.size()>=5,"school seating "+players.size());
            BlockPos flame=gate;
            for(int x=-4;x<=4;x++)for(int z=-3;z<=4;z++){
                level.setBlock(flame.offset(x,-1,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int y=0;y<=3;y++)level.setBlock(flame.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
            level.setBlock(flame,Blocks.CAMPFIRE.defaultBlockState(),3);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,flame.getX()+.5,flame.getY(),flame.getZ()+4.0625,Set.of(),180,17,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
            p.getFoodData().setFoodLevel(7);
            int bread=-1;
            for(int i=0;i<9;i++)if(p.getInventory().getItem(i).is(Items.BREAD))bread=i;
            check(bread>=0,"bread in the hotbar");
            p.getInventory().setSelectedSlot(bread);
            int[] original=new int[5];
            for(int i=0;i<5;i++){
                var f=players.get(i);
                original[i]=f.life().meals();
                f.snapTo(flame.getX()-2.5+i*1.5,flame.getY(),flame.getZ()+(i==2?-1.5:0),0,0);
                if(i>0)Friendship.write(p,Friendship.of(p,f).share(Friendship.Part.STORY,8,Friendship.day(f),0));
            }
            p.setShiftKeyDown(false);
            check(atFire(flame)==InteractionResult.PASS && p.getMainHandItem().getCount()==4,"ordinary click");
            p.setShiftKeyDown(true);
            level.setBlock(flame,Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,false),3);
            check(atFire(flame)==InteractionResult.PASS,"cold coals");
            level.setBlock(flame,Blocks.CAMPFIRE.defaultBlockState(),3);
            check(atFire(flame)==InteractionResult.SUCCESS,"light the fire");
            check(p.getFoodData().getFoodLevel()==12 && p.getMainHandItem().getCount()==3,"host ate once");
            int fed=0;
            for(int i=0;i<5;i++){
                var f=players.get(i);
                if(f.life().meals()==original[i])continue;
                check(i!=0 && f.life().meals()==original[i]+1,"wrong guest");
                check(f.food()==f.life().food() && Friendship.of(p,f).affinity()==8 &&
                    Friendship.of(p,f).available(Friendship.Part.MEAL,Friendship.day(f)),"food and favourite meal");
                fed++;
                oldFriend=f.getUUID();
            }
            check(fed==3,"three guests, one host "+fed);
            check(atFire(flame)==InteractionResult.SUCCESS && p.getMainHandItem().getCount()==3,"second loaf");
            p.setShiftKeyDown(false);
        });
        client.waitTicks(4);
        picture("bread_at_rime");
        System.out.println("RAM four at the fire, no stranger, no early second helping, favourite meals still available");
    }

    @Override protected void record(){yard();bake();distribute();fire();}

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && taught(tray(mc.player)),286);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                int n=tray(p);
                for(int i=0;i<4;i++){
                    check(chosen(n,i)==PARTS[i],"lost choice "+i);
                    check(FolkTalk.book(p).find("hot_rolls/"+PARTS[i])==2,"lost reply "+i);
                }
                check(taught(n) && p.totalExperience==before+96,"debt on reload");
                check(p.getInventory().countItem(Items.BREAD)==3,"lost bread");
                check(p.level().getEntity(oldFriend) instanceof SectMember f && f.life().meals()>0,
                    "student lost a meal after reload");
            });
            System.out.println("RAM returned to all four decisions with the same student and three loaves");
        }
    }
}
