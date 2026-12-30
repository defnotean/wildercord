package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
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
import static dev.wildercord.world.sites.oathhold.NineLives.*;
import static dev.wildercord.world.sites.MakingWingsTest.*;
import static java.lang.Math.*;

/** Eight homes at the canal. Camera transport between districts.
 * Each supper comes from a conversation, not a test attachment. */
public class BasketWalkTest extends ANewDay {
    protected int score;
    protected WashLane lane;
    protected UUID keeper;
    protected int ordinal;
    private int movement;
    @Override protected int fieldOfView(){return 66;}
    protected void watch(String s,double u,double y,double v,double tx,double ty,double tz){
        var f=lane.facing();
        int x=f.getStepX(),z=f.getStepZ();
        view(s,lane.x()+x*v+z*u,y,lane.z()+z*v-x*u,
            lane.x()+x*tz+z*tx,ty,lane.z()+z*tz-x*tx);
    }
    protected OathholdCitizen resident(WashDay w){
        var a=w.lane();
        var list=level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(a.x(),1,a.z()),40,20,40),n->n.washer()==w);
        check(list.size()==1,"residents "+w+" "+list.size());
        return list.getFirst();
    }
    protected void open(CatInTheBasket a){
        lane=a.lane();
        ordinal=a.ordinal();
        server(()->user().setGameMode(GameType.SPECTATOR));
        var other=WashLane.ALL.get(lane.id()-1);
        place("lines"+ordinal,min(lane.x(),other.x())-46,min(lane.z(),other.z())-46,
            max(lane.x(),other.x())+46,max(lane.z(),other.z())+46,c->{
                OathholdTerrain.prepareChunk(c);OathholdOuterLandmarks.build(c);
                OathholdOuterWards.build(c);OathholdPopulation.build(c);
            });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(new int[]{2208,5811,8122,10422,12760,23034,2041,7962}[ordinal]);
        watch("street",.264,2.691,11.731,-.416,3.659,-8.776);
        loaded(lane.x(),0,lane.z());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,277);
        var f=WashDay.ALL.get(lane.id());
        // The playbill and the streets are separate spawns. Wait explicitly
        // for this keeper, including the walk to and from their home.
        world.getServer().waitFor(s->!level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(lane.x(),1,lane.z()),40,20,40),n->n.washer()==f).isEmpty(),182);
        var prior=world.getServer().computeOnServer(s->{
            for(var q:List.of(lane,other)){
                for(int u=-2;u<=2;u++)for(int v=-9;v<=9;v++){
                    var p=q.local(u,170,v);
                    check(level.getBlockState(p.below()).isSolid(),"paving "+p);
                    for(int y=0;y<=3;y++)check(level.getBlockState(p.above(y)).isAir(),"clearance "+p.above(y));
                }
                check(level.getBlockState(CITY.offset(q.marker())).is(Blocks.CUT_COPPER.waxed().unaffected()),"spar "+q);
            }
            var who=resident(f);
            keeper=who.getUUID();
            check(who.getName().getString().equals(f.name()),"name "+who.getName());
            return who.position();
        });
        watch("out",-.562,2.687,-8.913,.52,4.512,3.124);
        watch("wares",-lane.hand()*1.916,2.859,-2.31,lane.hand()*3.5,2.609,1.223);
        server(()->{
            if(resident(f).position().distanceToSqr(prior)>.25)movement++;
        });
    }
    protected Direction face(){
        return lane.hand()>0?lane.facing().getClockWise():lane.facing().getCounterClockWise();
    }
    protected void focus(){
        var q=CITY.offset(lane.bowl());
        server(()->stepIn(user(),q,face()));
        client.waitFor(mc->mc.level.hasChunkAt(q) && mc.player.position().distanceToSqr(
            q.getX()+.5,q.getY(),q.getZ()+.5)<9,215);
        client.waitTicks(12);
    }
    protected void waitAt(CatInTheBasket a,int phase){
        world.getServer().waitFor(s->{
            int u=a.phase(level.getGameTime());
            return u>=phase && u<=phase+8;
        },415);
    }
    protected void supper(CatInTheBasket a,boolean otherBank,boolean first){
        var w=WashDay.ALL.get(lane.id()-(otherBank?1:0));
        if(otherBank){
            var b=w.lane();lane=b;
            watch("inside",-.38,2.711,8.625,.058,3.397,-4.113);
            lane=a.lane();
        }
        meet(w.name(),"wash"+ordinal,p->p.washer()==w);
        if(first){pick(2);picture("neighbour");pick(0);}
        pick(0);picture("story"+ordinal);pick(0);picture("meal"+ordinal);
        leave();
        client.waitFor(mc->meal(trust(mc.player),a),91);
        server(()->check(!knows(trust(user()),a),"served early"));
        if(otherBank)watch("back",.397,3.113,9.137,0,4,2);
    }
    protected void bowl(CatInTheBasket a,boolean first){
        var key=CITY.offset(lane.bowl());
        focus();
        if(first){
            waitAt(a,20);
            server(()->{
                var p=user();int m=trust(p);
                check(use(p,key,face())==InteractionResult.SUCCESS_SERVER,"early");
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
                use(p,key,face());
                check(trust(p)==m && meal(m,a),"lost meal");
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                p.setGameMode(GameType.SPECTATOR);
            });
            watch("above",.213,4.931,7.342,0,4.971,4.262);
            watch("lower",-.24*lane.hand(),4.273,6.909,lane.hand()*2.056,3.997,4.153);
        }else server(()->user().setGameMode(GameType.SPECTATOR));
        waitAt(a,132);
        watch("home",lane.hand()*.61,2.972,6.416,lane.hand()*2.385,2.848,4.073);
        focus();
        picture("bowl"+ordinal);
        var r=client.computeOnClient(mc->mc.hitResult);
        check(r instanceof BlockHitResult b && b.getBlockPos().equals(key),"counter "+r+" "+key);
        int before=world.getServer().computeOnServer(s->user().totalExperience);
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
        client.waitFor(mc->knows(trust(mc.player),a) && pet(mc.player)==a,91);
        client.waitTicks(8);
        score|=a.bit();
        server(()->{
            var p=user();
            check(trust(p)==score && pet(p)==a,"supper "+a);
            check(p.totalExperience==before+(score==255?125:25),"award "+p.totalExperience+" after "+before);
            System.out.println("WASH trusted "+a+" "+score+" with "+WashDay.ALL.get(lane.id()).name());
        });
        worn("new"+ordinal);
        server(()->user().setGameMode(GameType.SPECTATOR));
        if(first){
            var w=WashDay.ALL.get(lane.id());
            meet(w.name(),"homecoming",p->p.washer()==w);
            pick(0);picture("result");leave();
        }
    }
    protected void worn(String title){
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        server(()->{
            var p=user();var at=lane.local(0,170,-1);
            p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),lane.turn()*90+176,4,false);
        });
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        try{client.waitTicks(16);picture(title);}
        finally{client.runOnClient(mc->mc.options.setCameraType(old));}
    }
    protected void call(String what){
        server(()->level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),
            "adventurer cats "+what));
        client.waitTicks(7);
    }
    @Override protected void record(){
        for(var a:CatInTheBasket.ALL){
            open(a);
            boolean first=ordinal==0;
            if(first){
                focus();call(a.key());
                server(()->{
                    var p=user();
                    use(p,CITY.offset(lane.bowl()),face());
                    check(trust(p)==0 && pet(p)==null,"free cat");
                });
            }
            supper(a,ordinal%2==1,first);
            bowl(a,first);
        }
        check(movement>=5,"only "+movement+" moved");
        call("home");
        server(()->check(pet(user())==null && trust(user())==255,"away"));
        call("skip");
        server(()->{
            var p=user();
            check(pet(p)==CatInTheBasket.SKIP,"call");
            p.setGameMode(GameType.SURVIVAL);
            System.out.println("WASH full day "+movement+" of 8, both banks, 255");
        });
        worn("skip");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && trust(mc.player)==255 &&
                pet(mc.player)==CatInTheBasket.SKIP,382);
            client.waitTicks(65);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(pet(p)==CatInTheBasket.SKIP && trust(p)==255,"rescues");
                check(p.level().getEntity(keeper) instanceof OathholdCitizen c &&
                    c.washer()==WashDay.ALL.get(lane.id()),"keeper");
            });
        }
    }
}
