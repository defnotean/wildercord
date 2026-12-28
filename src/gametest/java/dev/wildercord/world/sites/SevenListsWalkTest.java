package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;

/** Draw both ends of the west fountain, call the moving target
 * and meet it with the client's own shield or a step on the keys.
 * A wolf outside of town comes for the second part of the lesson. */
public final class SevenListsWalkTest extends CrewWalkTest {
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private final UUID[] cast=new UUID[16];
    private int xp;
    private long bell;
    @Override protected int delay(boolean first){return first?74:17;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}
    private OathholdCitizen body(int i){return (OathholdCitizen)level.getEntity(cast[i-1]);}
    private void people(int s){
        for(var f:TiltFolk.ALL)if(f.side()==s){
            var b=f.post();var mark=CITY.offset(b.lx(),b.ly(),b.lz());
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(8,4,8),a->a.tilt()==f);
            check(group.size()==1,"post "+f.name()+" count "+group.size());
            var a=group.getFirst();
            check(a.getName().getString().contains(f.name()) && mark.equals(a.workplace()),f.name());
            cast[f.id()-1]=a.getUUID();
        }
        System.out.println("TILT rail "+s+" all eight posts");
    }
    private void talk(int i,String name,int index){
        var f=TiltFolk.get(i);
        meet(f.name(),name,a->a.tilt()==f);
        pick(index);picture(name+"_word");leave();
    }
    private void buy(){
        talk(1,"loan",2);
        server(()->{
            var p=user();var inv=p.getInventory();
            check(inv.countItem(Items.SHIELD)==1,"no shield from Corin");
            for(int i=0;i<36;i++)if(inv.getItem(i).is(Items.SHIELD)){
                p.setItemInHand(InteractionHand.OFF_HAND,inv.removeItem(i,1));
                break;
            }
            check(p.getOffhandItem().is(Items.SHIELD),"other hand");
            inv.setSelectedSlot(8);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitFor(mc->mc.player.getOffhandItem().is(Items.SHIELD),90);
    }
    private void call(int n){
        int s=LanceClock.side(n);
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        var mark=LanceClock.start(n).offset(CITY);
        check(p.getMainHandItem().isEmpty() && p.getOffhandItem().is(Items.SHIELD),"hands");
        p.teleportTo(level,mark.getX()+.5,mark.getY()+1.003,mark.getZ()+.5,Set.of(),s<0?-31:161,-5,false);
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
        check(use(p,mark,Direction.UP).consumesAction(),"lion "+n);
        var m=LionShield.match(p);
        check(m!=null && m.lane()==n && m.state()==LionShield.OPEN,"start "+n+" "+m);
        check(use(p,mark,Direction.UP).consumesAction() && m.equals(LionShield.match(p)),"second click");
    }
    private void lift(){
        client.runOnClient(mc->{
            mc.options.keyUse.setDown(true);
            mc.gameMode.useItem(mc.player,InteractionHand.OFF_HAND);
        });
    }
    private void lower(){
        client.runOnClient(mc->mc.options.keyUse.setDown(false));
        client.waitTicks(4);
    }
    private int result(){
        var m=LionShield.match(user());
        return m==null?-1:m.state();
    }
    private void pass(int n,boolean good){
        var host=world.getServer();
        server(()->call(n));
        client.waitTicks(10);
        if(!good && n==2)lift();
        host.waitFor(s->result()!=LionShield.OPEN,275);
        server(()->check(result()==LionShield.SET,"early "+n+" "+LionShield.match(user())+" "+user().position()));
        boolean move=n>=3 && good;
        boolean left=n==4;
        if(n<3 && good)lift();
        if(n==3 && !good)picture("intent_3");
        if(move)client.getInput().holdKey(o->left?o.keyLeft:o.keyRight);
        try{
            if(good && !move){
                picture("intent_"+n);
                client.waitTicks(4);
            }else client.waitTicks(8);
            if(n<3)server(()->check(user().isBlocking(),"shield down "+n));
        }finally{
            if(move)client.getInput().releaseKey(o->left?o.keyLeft:o.keyRight);
        }
        if(good)picture("guard_"+n);
        host.waitFor(s->result()!=LionShield.SET,54);
        try{
            server(()->{
                var p=user();var m=LionShield.match(p);
                System.out.println("TILT "+n+" wanted "+good+" result "+result()+" at "+p.position()+
                    " ticks "+p.getTicksUsingItem()+" names "+LionShield.count(LionShield.book(p)));
                check(m!=null && m.state()==(good?LionShield.WON:LionShield.MISS),"pass "+n+" "+m);
                check(LionShield.done(LionShield.book(p),n)==good,"mark "+n);
            });
            if(good && (n==2 || n==5))picture("cleared_"+n);
        }finally{if(n<3)lower();}
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    private void movie(int s){
        int p=LanceClock.period(s);
        int key=s<0?6:14;
        Vec3[] last={null};
        double[] walk={0};
        world.getServer().waitFor(a->Math.floorMod(level.getGameTime(),p)>p*.687 &&
            Math.floorMod(level.getGameTime(),p)<p*.733,p+15);
        roll(s<0?"charger":"courser",p,(i,t)->{
            var body=body(key);
            if(last[0]!=null)walk[0]+=body.position().distanceTo(last[0]);
            last[0]=body.position();
            double u=i/(p-1.),v=sin(PI*u),corner=cos(2*PI*u);
            var r=LanceClock.ride(s,t);
            double here=r.x();
            double ahead=s<0?3.48*corner:2.732*corner;
            double rise=s<0?4.37+3.781*v*v:4.633+2.672*v*v;
            double back=s<0?7.732+2.186*v:6.434+2.771*v;
            angle(t,-268+s*(here*.496+ahead),rise,s*(41+back),
                    -268+s*(here*.91+.467*sin(r.yaw())),3.792+.211*v,s*(41+r.z()*.8));
        });
        server(()->{
            check(walk[0]>.78,"silent crier");
            System.out.println("TILT lap "+s+" crier "+walk[0]);
        });
    }
    private void field(boolean mantle){
        // A high, dry patch of stone in the test world beyond the wall.
        var step=new BlockPos(-1608,216,13);
        server(()->{
            var p=user();
            p.teleportTo(level,step.getX()+.5,step.getY()+6,step.getZ()+.5,Set.of(),0,18,false);
            for(int x=-10;x<=10;x++)for(int z=-4;z<=8;z++)
                level.setBlock(step.offset(x,0,z),Blocks.STONE.defaultBlockState(),2);
        });
        client.waitFor(mc->mc.level.getBlockState(step).is(Blocks.STONE),320);
        client.waitTicks(14);
        server(()->{
            var p=user();
            p.getInventory().setSelectedSlot(8);
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,step.getX()+.5,step.getY()+1.003,step.getZ()+.5,Set.of(),0,18,false);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(16);
        world.getServer().waitFor(s->level.getGameTime()>=LionShield.ready(user()),300);
        lift();
        client.waitTicks(9);
        var dogs=new Wolf[3];
        try{
            server(()->{
                var p=user();
                check(p.isBlocking(),"field guard");
                check(LionShield.kin(LionShield.book(p))==mantle && LionShield.active(LionShield.book(p)),"smith");
                p.getFoodData().setFoodLevel(13);
                p.setHealth(8);
                var source=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
                source.setNoAi(true);
                source.snapTo(p.getX(),p.getY(),p.getZ()+2,180,0);
                check(level.addFreshEntity(source),"attacker");
                for(int i=0;i<3;i++){
                    var a=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
                    if(i!=2)a.tame(p);
                    a.setNoAi(true);
                    a.snapTo(p.getX()+(i==0?1.25:i==1?7.824:-1.25),p.getY(),p.getZ()+3.21,180,0);
                    a.setHealth(4);
                    check(level.addFreshEntity(a),"hound "+i);dogs[i]=a;
                }
                for(int i=0;i<2;i++){
                    p.setInvulnerableTime(0);
                    source.snapTo(p.getX(),p.getY(),p.getZ()+2,180,0);
                    p.hurtServer(level,level.damageSources().mobAttack(source),4);
                    System.out.println("TILT field "+mantle+" block "+i+" health "+p.getHealth()+" hound "+
                        dogs[0].getHealth()+" outsider "+dogs[2].getHealth()+" rest "+(LionShield.ready(p)-level.getGameTime()));
                    check(p.getHealth()==(mantle?10:12) && dogs[0].getHealth()==(mantle?8:6),"one call");
                    check(dogs[1].getHealth()==4 && dogs[2].getHealth()==4,"other dogs");
                }
                source.discard();
                bell=LionShield.ready(p);
                check(bell==level.getGameTime()+LionShield.REST,"recovery");
            });
            client.waitFor(mc->LionShield.ready(mc.player)==bell,65);
            picture(mantle?"mantle":"heart");
        }finally{
            lower();
            server(()->{
                for(var a:dogs)if(a!=null)a.discard();
                user().setGameMode(GameType.SPECTATOR);
            });
        }
    }
    @Override protected void record(){
        street("lists",-333,-99,-198,99,true);
        time(3348);
        view("street",-274.239,5.616,-50.156,-268,4.44,-41);
        loaded(-268,1,-45);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,236);
        server(()->{people(-1);xp=user().totalExperience;});
        view("red",-268,4.732,-50.846,-268,4.107,-40);
        view("shield",-270.78,3.65,-45.76,-268,4.606,-40.314);
        view("forge",-280.916,3.893,-44.204,-281,3.509,-40.58);
        buy();
        pass(0,true);pass(1,true);pass(2,false);pass(2,true);
        server(()->check(user().totalExperience==xp+120,"red"));
        view("banner",-274.454,5.831,-48,-267,4.767,-40);
        movie(-1);
        view("across",-250.141,6.134,54.436,-267,4.582,41);
        loaded(-268,1,45);
        server(()->people(1));
        view("blue",-268,4.723,49.539,-268,4.287,40);
        view("kit",-261.36,3.663,47.192,-260,3.395,44);
        talk(16,"kit",0);
        pass(3,false);pass(3,true);pass(4,true);pass(5,true);
        server(()->check(user().totalExperience==xp+240 && !LionShield.asked(LionShield.book(user())),"six"));
        time(14821);
        view("lanterns",-274.732,4.496,51,-268.199,4.199,40.991);
        movie(1);
        talk(16,"seventh",2);
        client.waitFor(mc->LionShield.asked(LionShield.book(mc.player)),94);
        talk(9,"asha",2);
        client.waitFor(mc->LionShield.forged(LionShield.book(mc.player)),94);
        talk(16,"show",2);
        server(()->check(user().totalExperience==xp+450,"first stamp"));
        time(3172);
        field(true);
        view("return",-277,3.905,-46,-281,3.171,-41);
        loaded(-268,1,-45);
        world.getServer().waitFor(s->body(1)!=null,394);
        talk(1,"corin",2);
        server(()->check(user().totalExperience==xp+450,"second stamp"));
        field(false);
        view("home",-268,4.681,-49,-268,4.126,-40);
        loaded(-268,1,-45);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && LionShield.forged(LionShield.book(mc.player)),474);
            var host=opened.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(1)!=null,414);
            host.runOnServer(s->{
                int book=LionShield.book(user());
                check(LionShield.count(book)==6 && LionShield.asked(book) && LionShield.active(book) &&
                    !LionShield.kin(book) && LionShield.match(user())==null,"lost a name");
                check(LionShield.ready(user())==bell,"bell");
                check(body(1).tilt()==TiltFolk.get(1),"smith post");
                System.out.println("TILT six passes, Kit, two smiths and both shields across restart");
            });
        }
    }
}
