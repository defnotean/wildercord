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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Display.BlockDisplay;
import static net.minecraft.world.level.block.Blocks.*;

public final class StarGardenWalkTest extends FleetWalk {
    private static final int[] X={77,85,88,85,77,69,66,69},Z={-195,-192,-184,-176,-173,-176,-184,-192};
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int experience;

    private void checkPaths(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var east=new CityFootpath(level,169,42,-213,183,-46).from(77,16,-163);
        var west=new CityFootpath(level,169,-184,-213,-40,-46).from(-101,16,-192);
        int n=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(p.ly()!=17)continue;
            if(p.lx()>=43 && p.lx()<=111 && p.lz()>=-210 && p.lz()<=-158){
                east.steps(p.lx(),16,p.lz());n++;
            }
            if(p.lx()>=-175 && p.lx()<=-45 && p.lz()>=-210 && p.lz()<=-192){
                west.steps(p.lx(),16,p.lz());n++;
            }
        }
        for(int z:new int[]{-198,-58}){
            east.steps(181,16,z);
            west.steps(-178,16,z);
        }
        east.steps(80,16,-130);
        for(int z=-151;z<-129;z++)east.steps(80,16,z);
        check(n>=14,"posts "+n);
        book(-104,17,-203,2);
        book(73,17,-164,3);
        book(103,17,-203,2);
        east.near(73,16,-164);
        east.near(103,16,-203);
        west.near(-104,16,-203);
        for(int i=0;i<8;i++){
            east.steps(X[i]+1,16,Z[i]);
            check(at(X[i],17,Z[i]).is(QUARTZ_PILLAR),"pedestal "+i);
        }
        System.out.println("STARGARDEN "+n+" reachable posts, three books, eight lenses");
    }

    private void tap(int i,boolean empty){
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,X[i]+1.5,186,Z[i]+.5,Set.of(),90,18,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,empty?ItemStack.EMPTY:new ItemStack(Items.STICK));
            var q=BlockPos.containing(pos(X[i],18,Z[i]));
            var click=new BlockHitResult(Vec3.atCenterOf(q),Direction.EAST,q,false);
            var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,click);
            check(result==(empty?InteractionResult.SUCCESS:InteractionResult.PASS),"lamp "+i+" "+result);
        });
        client.waitTicks(8);
    }

    private int id;
    private org.joml.Vector3f sample(){
        return client.computeOnClient(mc->{
            var e=mc.level.getEntity(id);
            check(e instanceof BlockDisplay,"missing stone "+id);
            var state=((BlockDisplay)e).renderState();
            check(state!=null,"circle untracked");
            return new org.joml.Vector3f(state.transformation().get(1).translation());
        });
    }

    private void orbit(){
        server(()->{
            var c=pos(77,25,-184);
            var list=level.getEntitiesOfClass(BlockDisplay.class,new AABB(c,c).inflate(1));
            check(list.size()==52,"armillary "+list.size());
            id=list.stream().filter(e->e.entityTags().contains("wildercord.rose.42")).findFirst().orElseThrow().getId();
        });
        var before=sample();
        client.waitTicks(29);
        var distance=before.distance(sample());
        check(distance>.25,"stationary stone "+distance);
        System.out.println("STARGARDEN 52 moving parts, east glass displaced "+distance);
    }

    private void puzzle(){
        server(()->experience=reader().totalExperience);
        tap(0,false);
        tap(0,true);
        tap(2,true);
        for(int i=1;i<8;i++)tap(i,true);
        server(()->check(EarlyBell.pages(reader())==0 && reader().totalExperience==experience,"wrong order"));
        for(int i=0;i<8;i++)tap(i,true);
        server(()->{
            var p=reader();
            check(EarlyBell.pages(p)==1 && p.totalExperience==experience+72,"first bell");
            check(p.hasEffect(MobEffects.NIGHT_VISION),"sight");
            p.removeEffect(MobEffects.NIGHT_VISION);
            p.setNoGravity(true);
            p.getAbilities().mayfly=true;
            p.getAbilities().flying=true;
            p.onUpdateAbilities();
        });
        view("beam",68,21,-196,77,24,-184);
        view("halo",66,23,-197,77,26,-184);
        client.waitTicks(30);
        for(int i=0;i<8;i++)tap(i,true);
        server(()->{
            var p=reader();
            check(p.totalExperience==experience+72 && p.hasEffect(MobEffects.NIGHT_VISION),"repeat");
            System.out.println("STARGARDEN restored night vision and kept XP at "+p.totalExperience);
            p.setNoGravity(false);
            p.setGameMode(GameType.SPECTATOR);
        });
    }

    @Override protected void record(){
        place("rose",-210,-255,209,-46,c->{
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdGreatHall.build(c);
            OathholdAcropolisHalls.build(c);
            OathholdPopulation.build(c);
        });
        server(this::checkPaths);
        view("court",77,59,-189,77,16,-183);
        loaded(73,17,-164);
        view("dial",77,74,-179,77,16,-184);
        view("bell",58,23,-161,102,35,-185);
        view("path",115,19,-146,115,21,-171);
        view("south",76,20,-167,77,24,-185);
        view("clock",68,21,-175,77,25,-184);
        orbit();
        view("turn",68,21,-175,77,25,-184);
        view("water",83,18.8,-166,103,23,-199);
        view("stacks",80,19,-139,77,21,-180);
        view("porch",90,19,-188,103,24,-202);
        view("arches",90,19,-206,65,21,-206);
        view("tea",-94,38,-188,-110,23,-201);
        loaded(-104,17,-203);
        view("chair",-102,19,-201,-111,18,-201);
        view("trees",-125,19,-201,-164,20,-201);
        view("alley",-152,20,-204,-106,22,-198);
        time(17500);
        view("lights",77,48,-154,77,18,-187);
        view("dusk",65,19,-166,85,24,-192);
        puzzle();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(EarlyBell.pages(p)==1 && p.totalExperience==experience+72,"saved reading");
                System.out.println("STARGARDEN reopened hours");
            });
        }
    }
}
