package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.BarrowBook.*;
import static dev.wildercord.world.sites.oathhold.BarrowFolk.*;
import static java.lang.Math.*;

/** The four shop streets at their actual coordinates. Use dialogue to
 * decline, return and deliver a real reserve. Open a merchant window
 * at the same keeper. The cart at the far end of each block must honour
 * the same daily benefit. Keep one spare pending through a world save. */
public class MarketCartsTest extends ANewDay {
    private final Set<Integer> kinds=new HashSet<>(),actors=new HashSet<>();
    private int xp;
    protected Direction out;
    protected double x(double u,double v){return out.getStepZ()*u+out.getStepX()*v;}
    protected double z(double u,double v){return -out.getStepX()*u+out.getStepZ()*v;}
    @Override protected int distance(){return 12;}
    @Override protected int delay(boolean initial){return initial?80:18;}
    protected void eye(String name,double u,double y,double v,double a,double b,double d){
        view(name,x(u,v),y,z(u,v),x(a,d),b,z(a,d));
    }
    protected static BarrowFolk cart(int i){return BarrowFolk.get(i*3+1);}
    protected void district(Direction side,int low,int high){
        out=side;
        String name=out.getName()+(low>600?"outer":"inner");
        int a=(int)x(-46,low),b=(int)x(46,high),c=(int)z(-46,low),d=(int)z(46,high);
        int x0=min(a,b),x1=max(a,b),z0=min(c,d),z1=max(c,d);
        place(name,x0,z0,x1,z1,canvas->{
            OathholdFortifications.build(canvas);
            OathholdOuterLandmarks.build(canvas);
            OathholdOuterWards.build(canvas);
            OathholdPopulation.build(canvas);
        });
        int v=(low+high)/2;
        eye("first",.15,2.748,v,.02,4.868,low);
        loaded((int)x(0,v),0,(int)z(0,v));
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var path=new CityFootpath(level,169,x0,z0,x1,z1).from((int)x(0,v),0,(int)z(0,v));
            for(int at=low+1;at<high;at++)for(int u=-5;u<=5;u++)
                path.steps((int)x(u,at),0,(int)z(u,at));
            for(var f:ALL){
                var p=f.post();
                if(p.lx()<x0 || p.lx()>x1 || p.lz()<z0 || p.lz()>z1)continue;
                path.steps(p.lx(),0,p.lz());
                var actor=find(f);
                check(actor.getName().getString().contains(f.name()) && actors.add(f.id()),"name "+f);
                if(f.seller()){
                    check(matching(actor,f),"wrong stock "+f);
                    kinds.add(f.cargo());
                }
            }
            System.out.println("CARTS "+name+" "+actors.size()+" market people "+kinds.size()+" kinds");
        });
    }
    private boolean matching(OathholdCitizen who,BarrowFolk f){
        var offers=who.localOffers(OathholdQuestRules.Rank.F);
        return !offers.isEmpty() && f.offers(offers.getFirst().getResult());
    }
    protected OathholdCitizen find(BarrowFolk r){
        var p=r.post();
        var actors=level.getEntitiesOfClass(OathholdCitizen.class,
            AABB.ofSize(pos(p.lx(),1,p.lz()),53,8,53),c->c.barrow()==r);
        check(actors.size()==1,"missing or duplicate "+r.name()+" "+actors.size());
        return actors.getFirst();
    }
    protected void speak(BarrowFolk r,String label){
        meet(r.name(),label,c->c.barrow()==r);
    }
    private void stock(BarrowFolk v){
        server(()->{
            var p=user();
            var who=find(v);
            p.setGameMode(GameType.SURVIVAL);
            double u=(who.getX()-.5)*out.getStepZ()-(who.getZ()-.5)*out.getStepX();
            double a=who.getX()-signum(u)*1.65*out.getStepZ(),b=who.getZ()+signum(u)*1.65*out.getStepX();
            p.teleportTo(level,a,170,b,Set.of(),0,0,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.setShiftKeyDown(true);
            try{who.mobInteract(p,InteractionHand.MAIN_HAND);}finally{p.setShiftKeyDown(false);}
            check(p.containerMenu instanceof MerchantMenu && who.isTrading(),"trade "+v);
            check(v.offers(who.getOffers().getFirst().getResult()),"seller "+v);
        });
        client.waitTicks(7);
        picture("trade"+v.ward());
        server(()->{user().closeContainer();user().setGameMode(GameType.SPECTATOR);});
        client.waitTicks(6);
    }
    private void confirm(BarrowFolk r,int code,int count){
        server(()->{
            long page=BarrowBook.book(user());
            check(state(page,r.block())==code && helped(page,-1)==count,"gift "+r+" state "+page);
            check(user().totalExperience==xp+count*24,"credit "+user().totalExperience);
        });
        client.waitFor(mc->state(BarrowBook.book(mc.player),r.block())==code,110);
    }
    private void choice(int block,int part,int done){
        var f=cart(block);
        var whom=f.person(part);
        var second=f.person(3-part);
        eye("arrive",0,2.682,298,1,3.014,337);
        stock(f);
        speak(f,"ask"+done);
        pick(0);
        picture("held"+done);
        leave();
        confirm(f,3,done-1);
        if(done==1){
            speak(f,"return");
            pick(0);
            leave();
            confirm(f,0,0);
            speak(f,"again");
            pick(0);
            leave();
            confirm(f,3,0);
        }
        speak(second,"alternative"+done);
        pick(0);
        pick(1);
        leave();
        confirm(f,3,done-1);
        speak(whom,"request"+done);
        pick(0);
        picture("decide"+done);
        pick(0);
        picture("answer"+done);
        leave();
        confirm(f,part,done);
        speak(second,"next"+done);
        pick(0);
        leave();
        confirm(f,part,done);
        speak(f,"home"+done);
        pick(0);
        picture("favor"+done);
        leave();
        server(()->{
            var power=switch(f.ward()){
                case 0->MobEffects.SPEED;
                case 1->MobEffects.HASTE;
                case 2->MobEffects.NIGHT_VISION;
                default->MobEffects.DOLPHINS_GRACE;
            };
            var effect=user().getEffect(power);
            check(effect!=null && effect.getDuration()>3513 && effect.getAmplifier()==(done<=2?1:0),"benefit "+done);
            check(!available(user(),f.ward()),"daily benefit");
        });
        eye("second",0,3.477,351,0,3.86,366);
        var other=cart(block+1);
        speak(other,"sold"+done);
        server(()->check(!available(user(),other.ward()),"repeated on another cart"));
        if(done==4)pick(0);
        leave();
        confirm(other,done==4?3:0,done);
    }
    protected final Direction[] roads={Direction.SOUTH,Direction.WEST,Direction.NORTH,Direction.EAST};
    @Override protected void record(){
        server(()->{xp=user().totalExperience;user().getInventory().clearContent();});
        for(int i=0;i<4;i++){
            district(roads[i],279,i==3?476:531);
            eye("paving",2.8,2.812,289,-.78,5.411,321);
            eye("city",-.577,3.088,380,.335,4.373,307);
            choice(9*i,i%2+1,1+i);
            System.out.println("CARTS "+roads[i]+" spoke to both, gift "+(i%2+1)+", trade and daily benefit");
        }
        check(actors.size()==57 && kinds.size()==16,"inside "+actors.size()+" types "+kinds.size());
        for(int i=0;i<3;i++)district(roads[i],715,914);
        check(actors.size()==93 && kinds.size()==16,"outside "+actors.size()+" types "+kinds.size());
        time(14800);
        eye("evening",2.83,2.761,771,.212,4.577,821);
        eye("lane",-.31,3.471,823,3.1,4.223,784);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer carts"));
        client.waitTicks(12);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().teleportTo(level,.5,170,-814.5,Set.of(),0,0,false);
        });
        client.waitTicks(12);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && helped(BarrowBook.book(mc.player),-1)==4,240);
            client.waitTicks(57);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                long story=BarrowBook.book(p);
                for(int i=0;i<4;i++)check(state(story,9*i)==1+i%2 && !available(p,i),"repeat "+i);
                check(state(story,28)==3,"missing spare");
                var r=cart(25);
                check(matching(find(r),r),"missing stock after reload");
                System.out.println("CARTS four choices, four spent benefits, one pending and real seller restored");
            });
            again.getServer().runCommand("time add 24000");
            client.waitTicks(9);
            again.getServer().runOnServer(s->{
                for(int i=0;i<4;i++)check(available(user(),i),"at dawn "+i);
            });
        }
    }
}
