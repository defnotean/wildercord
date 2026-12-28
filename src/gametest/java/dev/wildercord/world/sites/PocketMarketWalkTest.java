package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;

/** Visit the four lanes. Follow a real tray from the weaver to the
 * pastry cook. Settle Pip's last pie at the moving cart, then unfold
 * the signed counter in a side lane and check both accounts on reload. */
public final class PocketMarketWalkTest extends CrewWalkTest {
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private static final BlockPos TABLE=CITY.offset(-57,2,311);
    private static final YardHand BAKER=YardHand.get(3);
    private static final YardHand RUNNER=BAKER.runner();
    private static final BarrowFolk PIP=BarrowFolk.get(1);
    private final UUID[] cast=new UUID[8];
    private int xp;
    private long due;

    @Override protected int delay(boolean first){return first?72:12;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 64;}
    private OathholdCitizen body(int i){return (OathholdCitizen)level.getEntity(cast[i]);}

    private void district(int b,int dx,int dz){
        int u=dx==0?61:108,v=dx==0?108:61;
        street("lane"+b,dx*335-u,dz*335-v,dx*335+u,dz*335+v,true);
        time(2310);
        int bx=312*dx-45*dz,bz=312*dz+45*dx;
        view("lane",bx-18*dx,3.659,bz-18*dz,bx+11*dx,4.141,bz+11*dz);
        loaded(bx,1,bz);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,210);
        server(()->{
            for(int i=0;i<8;i++){
                var f=YardHand.get(b*8+i+1);
                var p=f.post();
                var start=CITY.offset(p.lx(),p.ly(),p.lz());
                var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(start).inflate(17,3,17),a->a.yard()==f);
                check(group.size()==1,"yard "+f.id()+" count "+group.size());
                var actor=group.getFirst();
                check(actor.workplace().equals(start) && actor.getName().getString().contains(f.name()),"workplace "+f.id());
                if(f.maker()){
                    var g=f.yard();
                    check(at(g.x(5,-15),2,g.z(5,-15)).is(Blocks.CRAFTING_TABLE),"table "+f.id());
                    check(at(g.x(2,-16),6,g.z(2,-16)).is(Blocks.DARK_OAK_LOG),"line "+f.id());
                    check(at(g.x(0,-16),5,g.z(0,-16)).is(Blocks.LANTERN),"overhead light "+f.id());
                }
                cast[i]=actor.getUUID();
            }
        });
        for(int i=1;i<=7;i+=2){
            var f=YardHand.get(b*8+i);
            var g=f.yard();
            view("door"+f.shop(),g.x(-2,-23),4.62,g.z(-2,-23),g.x(0,-15),5.862,g.z(0,-15));
            view("work"+f.shop(),g.x(4,-17),3.931,g.z(4,-17),g.x(5,-14),3.244,g.z(5,-14));
        }
        time(17008);
        view("night",bx+13*dx,3.577,bz+13*dz,bx-7*dx+4*dz,4.12,bz-7*dz-4*dx);
        System.out.println("YARDS block "+b+" eight posts, four occupied benches");
    }

    private void trade(){
        time(3076);
        view("waiting",-45,3.667,322,-44.5,3.471,302);
        var host=world.getServer();
        host.waitFor(s->RUNNER.tick(level.getGameTime())<3,818);
        host.waitFor(s->RUNNER.tick(level.getGameTime())>=174,298);
        roll("trays",225,(i,t)->{
            var a=body(1);var b=body(3);
            double drift=i/224.,z=312+1.294*cos(drift*PI);
            double back=max(0,abs(a.getZ()-b.getZ())*.75-1.415);
            angle(t,-47.212-back*.624,3.397+.367*sin(drift*PI),z,-44.63,3.036+.116*drift,312);
        });
        server(()->{
            for(int i:new int[]{1,3})check(body(i).parcel(),"missing exchange "+i+" at "+body(i).position());
            check(body(1).distanceToSqr(body(3))<4,"exchanged out of reach");
        });
        double[] path=new double[2];
        Vec3[] prev=new Vec3[2];
        host.waitFor(s->{
            for(int j=0;j<2;j++){
                var a=body(2*j+1);
                if(prev[j]!=null)path[j]+=a.position().distanceTo(prev[j]);
                prev[j]=a.position();
            }
            return RUNNER.tick(level.getGameTime())>=632;
        },317);
        server(()->{
            for(int j=0;j<2;j++){
                check(path[j]>16.8 && !body(2*j+1).parcel() && body(j*2).parcel(),
                    "receipt "+j+" at "+body(2*j+1).position()+" travelled "+path[j]);
            }
            System.out.println("YARDS delivered "+java.util.Arrays.toString(path));
        });
    }
    private void letters(){
        view("cart",1,2.693,301,1,2.928,323);
        server(()->xp=user().totalExperience);
        meet(PIP.name(),"last_pie",a->a.barrow()==PIP);
        pick(0);leave();
        var bell=PIP.person(1);
        meet(bell.name(),"lemon",a->a.barrow()==bell);
        pick(0);pick(0);picture("chimney");leave();
        server(()->check(BarrowBook.state(BarrowBook.book(user()),0)==1 && user().totalExperience==xp+24,"cart handoff"));
        view("gate",-45.91,3.61,320,-41.01,4.77,322);
        meet(BAKER.name(),"oven",a->a.yard()==BAKER);
        pick(0);picture("shoes");leave();
        meet(BAKER.name(),"order",a->a.yard()==BAKER);
        pick(3);picture("receipt");leave();
        server(()->check(PocketMarket.read(user()).maker()==BAKER && user().totalExperience==xp+66,"signed"));
        client.waitFor(mc->PocketMarket.read(mc.player).maker()==BAKER,160);
        meet(BAKER.name(),"repeat",a->a.yard()==BAKER);
        pick(3);leave();
        server(()->check(user().totalExperience==xp+66,"duplicate signature"));
    }

    private void player(boolean paper){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,TABLE.getX()+.5,TABLE.getY()+.013,TABLE.getZ()+2.413,Set.of(),180,24,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,paper?new ItemStack(Items.PAPER):ItemStack.EMPTY);
    }
    private void take(){
        var p=user();
        p.setShiftKeyDown(true);
        try{check(use(p,TABLE,Direction.UP).consumesAction(),"counter ignored");}
        finally{p.setShiftKeyDown(false);}
    }
    private int pies(){return pies(user());}
    private static int pies(net.minecraft.server.level.ServerPlayer p){
        var bag=p.getInventory();
        int n=0;
        for(int i=0;i<36;i++)if(bag.getItem(i).is(Items.PUMPKIN_PIE))n+=bag.getItem(i).getCount();
        return n;
    }
    private void guest(){
        var visitor=HarbourGuest.visit(level,"Starling",Vec3.atBottomCenterOf(TABLE).add(-1.78,0,.44));
        try{
            check(visitor.getMainHandItem().isEmpty() && visitor.isAlive() && !visitor.isSpectator(),"guest");
            visitor.setShiftKeyDown(true);
            check(use(visitor,TABLE,Direction.UP).consumesAction(),"second customer");
            long wait=PocketMarket.read(visitor).next();
            check(wait>level.getGameTime() && pies(visitor)==2 && PocketMarket.read(visitor).count()==0,"guest parcel");
            use(visitor,TABLE,Direction.UP);
            check(pies(visitor)==2 && PocketMarket.read(visitor).next()==wait,"guest repeated");
            check(PocketMarket.read(user()).next()==due && pies()==2 && PocketMarket.read(user()).count()==1,"owner order");
            System.out.println("YARDS guest took two pies, private restock, no ownership transfer");
        }finally{visitor.discard();}
    }
    private void paper(){
        server(()->{
            var contents=new HashSet<>();
            for(int i=0;i<16;i++){
                var stack=PocketMarket.stock(i,3);
                check(!stack.isEmpty() && stack.getCount()<=stack.getMaxStackSize(),"unbound stack "+i);
                contents.add(stack.getItem());
            }
            check(contents.size()==16,"catalogue");
            check(level.getBlockState(TABLE).isAir() && level.getBlockState(TABLE.above()).isAir(),"table site");
            level.setBlockAndUpdate(TABLE,Blocks.CRAFTING_TABLE.defaultBlockState());
            var p=user();
            var source=p.createCommandSourceStack();
            level.getServer().getCommands().performPrefixedCommand(source,"adventurer market 3");
            check(PocketMarket.read(p).maker().shop()==2,"choose watch");
            level.getServer().getCommands().performPrefixedCommand(source,"adventurer market 10");
            check(PocketMarket.read(p).maker().shop()==2,"unauthorised stock");
            level.getServer().getCommands().performPrefixedCommand(source,"adventurer market 2");
            check(PocketMarket.read(p).maker()==BAKER,"order pies");
        });
        view("paper",-57,3.67,312.72,-57,3.382,311);
        roll("foldout",122,(i,t)->{
            if(i==0){
                player(true);
                take();
                check(user().getMainHandItem().getCount()==1 && PocketMarket.model(user(),t)!=null,"offer");
                user().setGameMode(GameType.SPECTATOR);
            }
            double a=i/121.,b=pow(sin(a*PI),2),s=1.231*a-.626;
            angle(t,-57+(1.552-.504*b)*sin(s),3.716+.323*cos(a*PI),311+(1.55-.504*b)*cos(s),
                -57,3.314+.137*b,311);
        });
        client.waitFor(mc->PocketMarket.model(mc.player,mc.level.getGameTime())!=null,110);
        server(()->{
            player(false);
            int before=pies();
            take();
            check(pies()==before+2,"delivery "+pies()+" was "+before);
            due=PocketMarket.read(user()).next();
            take();
            check(pies()==before+2 && due==PocketMarket.read(user()).next(),"second delivery");
            guest();
            user().setGameMode(GameType.SPECTATOR);
        });
        view("stall",-56.31,3.811,312.133,-57,3.37,311);
        view("home",-40.314,3.539,316.038,-40.996,3.034,317.531);
    }

    @Override protected void record(){
        district(9,-1,0);
        district(18,0,-1);
        district(27,1,0);
        district(0,0,1);
        trade();
        letters();
        paper();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && PocketMarket.read(mc.player).maker()==BAKER,518);
            var host=next.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(2)!=null,395);
            host.runOnServer(s->{
                var p=user();
                check(body(2).yard()==BAKER && body(2).parcel(),"workshop after restart");
                check(PocketMarket.model(p,level.getGameTime())==null,"displays must close");
                check(BarrowBook.state(BarrowBook.book(p),0)==1 && PocketMarket.read(p).next()==due &&
                    PocketMarket.read(p).count()==1 && p.totalExperience==xp+66 && pies()==2,"restart");
                System.out.println("YARDS Pocket Market. All sixteen stacks, one seal, two pies, paper kept, no double order after restart.");
            });
        }
    }
}
