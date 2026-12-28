package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Outfit.*;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;

/** Visit all three crews, listen to a return from the road and
 * accompany one particular person on a paid job. The camera moves
 * between locations. The eighteen residents make their own way. */
public final class MusterStreetTest extends CrewWalkTest {
    private final HashMap<Outrider,UUID> roll=new HashMap<>();
    private static final BlockPos BOARD=new BlockPos(136,170,50);
    private static final Outrider SENNA=WAKE.member(2),BESS=DANDELION.member(2),WILF=ROSE.member(3);
    @Override protected int delay(boolean first){return first?63:13;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 64;}
    private OathholdCitizen member(Outrider f){return (OathholdCitizen)level.getEntity(roll.get(f));}

    private void census(){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(93,0,26),pos(171,8,46)),a->a.rider()!=null);
        check(crowd.size()==18,"MUSTER expected 18, found "+crowd.size());
        for(var a:crowd){
            var f=a.rider();
            var post=f.post();
            check(a.workplace().equals(BlockPos.containing(pos(post.lx(),post.ly(),post.lz()))),"home "+f);
            check(a.getName().getString().contains(f.name()),"name "+f);
            var old=roll.putIfAbsent(f,a.getUUID());
            check(old==null || a.getUUID().equals(old),"crew changed "+f);
        }
        check(roll.size()==18,"incomplete crews");
    }
    private void parade(){
        var from=new Vec3[19];
        var distance=new double[19];
        var arrived=new boolean[19];
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            for(var f:Outrider.ALL){
                var a=member(f);
                int i=f.id();
                var pos=a.position();
                if(from[i]!=null)distance[i]+=pos.distanceTo(from[i]);
                from[i]=pos;
                if(a.lighting() && f.stop(t)>.95)arrived[i]=true;
            }
            return t-start>=Outrider.CYCLE;
        },1180);
        server(()->{
            for(var f:Outrider.ALL){
                System.out.println("MUSTER "+f.name()+" travelled "+distance[f.id()]+" assembled "+arrived[f.id()]);
                check(arrived[f.id()] && distance[f.id()]>(f.road()?11:3),"street blocked "+f+" "+member(f).position());
            }
        });
    }
    private void assembled(Outrider f,int at){
        world.getServer().waitFor(s->{
            double i=f.beat(level.getGameTime());
            return member(f).lighting() && i>=at && i<at+36;
        },1010);
    }
    private void film(){
        assembled(BESS,165);
        roll("muster",411,(i,t)->{
            double u=i/410.;
            double v=Math.min(1,u*2.36);
            v=v*v*(3-2*v);
            double h=Math.min(1,Math.max(0,(u-.331)*2.452));
            h=h*h*(3-2*h);
            // The shop beams reach the edge of block 31. Follow
            // the rear rank from the road side of that eave.
            angle(t,129.81+v*6.69,4.394-.691*v-1.089*h,32.144+v*.318+h*3.917,
                133.16+3.34*v,2.177+.02*v,34.727+3.961*v);
        });
    }

    private int heard(Outrider f){return FolkTalk.book(user()).find("yard/"+f.id());}
    private void talk(Outrider f,String title){meet(f.name(),title,a->a.rider()==f);}
    private void take(Outrider f,String job){
        assembled(f,320);
        var title=f.first().toLowerCase(java.util.Locale.ROOT);
        talk(f,title);
        pick(0);picture(title+"_story");
        pick(0);pick(1);
        server(()->check(heard(f)==1 && partner(read(user()),f.team())==f && knots(read(user()),f.team())==0,
            "met "+f));
        pick(0);pick(2);picture(title+"_offer");pick(0);
        server(()->check(OathholdQuests.profile(user()).activeJob().orElseThrow().jobId().equals(job),"request "+f));
        if(f==SENNA){
            pick(0);pick(1);picture("walk");
        }
        try{client.getInput().pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(2);}
        finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(5);
    }
    private void stand(double x,double z,float yaw){
        var p=user();
        p.teleportTo(level,x,170.015,z,Set.of(),yaw,21,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private void forge(){
        take(SENNA,"shift_horseshoes");
        int before=world.getServer().computeOnServer(s->user().totalExperience);
        server(()->stand(113.813,41.45,-90));
        world.getServer().waitFor(s->{
            var a=member(SENNA);
            return a.distanceToSqr(user())<9 && !a.lighting() && a.hasLineOfSight(user());
        },265);
        picture("at_the_anvil");
        for(int i=0;i<6;i++){
            server(()->check(use(user(),new BlockPos(115,170,41),Direction.WEST).consumesAction(),"swing"));
            client.waitTicks(11);
        }
        server(()->{
            check(knots(read(user()),WAKE)==1 && user().totalExperience>=before+15,"anvil or witness");
            user().setGameMode(GameType.SPECTATOR);
        });
        assembled(SENNA,334);
        talk(SENNA,"signed");pick(0);picture("memory");leave();
        server(()->check(heard(SENNA)==2,"remember the shift"));
    }
    private void drill(){
        take(BESS,"clean_canal_cobwebs");
        server(()->{
            var spots=BlockPos.betweenClosedStream(BOARD.offset(-12,-2,-12),BOARD.offset(12,2,12))
                .filter(at->level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.COBWEB))
                .map(BlockPos::immutable).toList();
            check(spots.size()>=6,"short cleaning round "+spots.size());
            for(var at:spots){
                user().teleportTo(level,at.getX()+.5,at.getY()+.02,at.getZ()+.5,Set.of(),0,70,false);
                check(use(user(),at,Direction.UP).consumesAction(),"sweep "+at);
                if(OathholdQuests.profile(user()).activeJob().isEmpty())break;
            }
            check(knots(read(user()),DANDELION)==1 && charges(read(user()),DANDELION)==1,"rally");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void order(String order){
        level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),"adventurer crews "+order);
    }
    private void flowers(){
        take(WILF,"herb_poppies");
        server(()->{
            var p=user();
            p.getInventory().add(new ItemStack(Items.POPPY,8));
            OathholdQuests.tryTurnInOrReport(p,BOARD);
            check(OathholdQuests.countRequiredGoods(p,"minecraft:poppy")==0 && charges(read(p),ROSE)==1,"bandages");
            p.addEffect(new MobEffectInstance(MobEffects.POISON,247,0));
            order("aid");
            check(!p.hasEffect(MobEffects.POISON) && p.hasEffect(MobEffects.REGENERATION) &&
                charges(read(p),ROSE)==0,"clean dressing");
            order("rally");
            check(charges(read(p),DANDELION)==1,"shared rest");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void saved(){
        census();
        int n=read(user());
        for(var f:new Outrider[]{SENNA,BESS,WILF})
            check(knots(n,f.team())==1 && partner(n,f.team())==f && heard(f)==(f==SENNA?2:1),"record "+f);
        check(charges(n,DANDELION)==1 && charges(n,ROSE)==0,"supplies");
    }
    @Override protected void record(){
        street("muster",84,-12,190,102,true);
        time(3102);
        view("west",146,2.62,34,113,3,34);
        loaded(136,0,34);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,180);
        server(this::census);
        parade();
        view("east",98,2.932,34.658,144,3.36,34.923);
        view("signs",132.69,6.84,32.45,144,5.266,38.573);
        film();
        view("boats",117.581,2.751,35.924,120.52,2.544,40.428);
        forge();
        drill();
        flowers();
        time(13820);
        view("ribbons",149.643,3.25,31.708,152.431,4.09,39.771);
        view("lamps",133.4,2.617,34.48,153,3.361,35.92);
        server(this::saved);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,510);
            next.getServer().runOnServer(s->level=s.overworld());
            next.getServer().waitFor(s->roll.values().stream().allMatch(id->level.getEntity(id)!=null),350);
            next.getServer().runOnServer(s->{
                saved();
                user().setGameMode(GameType.SURVIVAL);
            });
            next.getServer().waitFor(s->!user().hasEffect(MobEffects.REGENERATION),252);
            client.waitTicks(403);
            next.getServer().runOnServer(s->{
                order("rally");
                check(user().hasEffect(MobEffects.RESISTANCE) && charges(read(user()),DANDELION)==0,"shields");
            });
        }
    }
}
