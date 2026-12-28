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

/** Work the copper spindles on both banks. Film the hauling crew
 * and the sling against real masonry. Check the personal line and
 * the emergency breath on a bent dive in the harbour. */
public final class RopewalkTest extends CrewWalkTest {
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private final UUID[] cast=new UUID[24];
    private int xp;
    private BlockPos water;
    @Override protected int delay(boolean first){return first?70:15;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}
    private OathholdCitizen body(int i){return (OathholdCitizen)level.getEntity(cast[i-1]);}
    private void wheel(int s,int i,boolean back){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        var a=CITY.offset(KnotBook.station(s,i));
        check(level.getBlockState(a).is(Blocks.CHISELED_COPPER.waxed().oxidized()),"drum "+s+"/"+i);
        p.teleportTo(level,a.getX()-1.744,a.getY(),a.getZ()+.5,Set.of(),-90,26,false);
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
        p.getInventory().setSelectedSlot(8);
        check(p.getMainHandItem().isEmpty(),"hand");
        p.setShiftKeyDown(back);
        try{check(use(p,a,Direction.WEST).consumesAction(),"ignored spindle "+a);}
        finally{p.setShiftKeyDown(false);}
        p.setGameMode(GameType.SPECTATOR);
    }
    private int tally(){
        int n=0;
        var bag=user().getInventory();
        for(int i=0;i<36;i++)if(bag.getItem(i).is(Items.SEA_LANTERN))n+=bag.getItem(i).getCount();
        return n;
    }
    private void listen(int i,String name,int answer){
        var f=FogHand.get(i);
        meet(f.name(),name,a->a.rig()==f);
        pick(answer);
        picture(name+"_voice");
        leave();
    }
    private void banks(int s){
        String label=s>0?"amber":"blue";
        street(label,865,s*231-85,964,s*231+85,true);
        time(2347);
        view("road",944,2.62,s*226,964,3.02,s*226);
        loaded(949,1,s*226);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,228);
        view("tower",942,6.9,s*217,952,6.838,s*222);
        view("wall",945,4.54,s*225,949,4.541,s*265);
        view("plan",943,36,s*261,948,0,s*256);
        server(()->{
            if(s>0){
                xp=user().totalExperience;
                check(tally()==0 && KnotBook.read(user())==0,"another diver");
            }
            for(var f:FogHand.ALL)if(f.side()==s){
                var b=f.post();var mark=CITY.offset(b.lx(),b.ly(),b.lz());
                var found=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(15,4,15),a->a.rig()==f);
                check(found.size()==1,"post "+f.id()+" count "+found.size());
                var a=found.getFirst();
                check(a.getName().getString().contains(f.name()) && mark.equals(a.workplace()),f.name());
                cast[f.id()-1]=a.getUUID();
            }
            if(s>0){
                plate(14,true);
                check(BlankFare.sign(BlankFare.read(user()))==0,"painting without consent");
            }
            wheel(s,3,false);
            check(!KnotBook.raised(KnotBook.read(user()),s),"no early launch");
            System.out.println("FOG "+label+" 12 riggers, wheel locked");
        });
        listen(s>0?15:3,"song_"+label,0);
        view("stalls",945.23,3.612,s*251,950,3.22,s*259);
        for(int i=0;i<3;i++){
            int j=i;
            int z=(254+i*12)*s;
            view("before_"+i,946.288,3.696,z+.231,950,3.014,z);
            server(()->{
                int t=KnotBook.target(s,j);
                if(t==3)wheel(s,j,true);
                else for(int k=0;k<t;k++)wheel(s,j,false);
                check(KnotBook.match(KnotBook.read(user()),s,j),"knot "+s+" "+j);
            });
            client.waitFor(mc->KnotBook.match(KnotBook.read(mc.player),s,j),90);
            view("lit_"+i,946.665,3.165,z+.24,950,2.97,z);
        }
        view("weights",944.79,3.615,s*283,950,4.26,s*286);
        listen(s>0?24:8,"ferry_"+label,0);
        view("tied",943.318,4.243,s*223.86,950,4.887,s*226);
        server(()->{
            wheel(s,3,false);
            check(KnotBook.raised(KnotBook.read(user()),s),"unlit");
            wheel(s,3,false);
            check(tally()==(s>0?3:9) && user().totalExperience==xp+(s>0?90:300),"double issue "+tally());
        });
        client.waitFor(mc->KnotBook.raised(KnotBook.read(mc.player),s),120);
        view("raised",944,2.62,s*226,964,3.02,s*226);
        time(17940);
        view("amberlight",945,3.67,s*243,951,3.754,s*269);
        view("winch",943.033,4.042,s*221.645,949.619,4.86,s*226);
    }
    private void plate(int i,boolean crouch){
        var p=user();
        var at=CITY.offset(BlankFare.plaque(i));
        check(level.getBlockState(at).is(Blocks.CHISELED_TUFF),"no sill "+i);
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,at.getX()-2.382,at.getY(),at.getZ()+.5,Set.of(),-90,21,false);
        p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        p.getInventory().setSelectedSlot(8);
        var bag=p.getInventory();
        if(!bag.getItem(8).isEmpty()){
            int j=9;
            while(j<36 && !bag.getItem(j).isEmpty())j++;
            check(j<36,"hands full");
            bag.setItem(j,bag.removeItem(8,bag.getItem(8).getCount()));
        }
        p.setShiftKeyDown(crouch);
        try{check(use(p,at,Direction.WEST).consumesAction(),"ignored glass "+i);}
        finally{p.setShiftKeyDown(false);}
        p.setGameMode(GameType.SPECTATOR);
    }
    private void gallery(int side){
        String code=side<0?"north_":"south_";
        time(side<0?3619:17227);
        view(code+"row",948.806,3.134,side*218,952,4,side*191);
        loaded(953,1,side*215);
        view(code+"crown",943.2,6.9,side*209,953,8.641,side*216);
        int start=side<0?1:8;
        view(code+"glass",948.935,4.765,side*157,953,5,side*155);
        var f=ShoreFolk.get(start);
        meet(f.name(),code+"hello",a->a.glass()==f);
        pick(0);picture(code+"tale");leave();
        server(()->{
            check(BlankFare.lit(BlankFare.read(user()),start),"missing testimony "+start);
            for(int i=start;i<start+7;i++){
                var w=ShoreFolk.get(i);
                var zone=new AABB(CITY.offset(BlankFare.plaque(i))).inflate(10,4,10);
                check(level.getEntitiesOfClass(OathholdCitizen.class,zone,c->c.glass()==w).size()==1,"visitor "+i);
                if(i<14){
                    plate(i,false);
                    check(BlankFare.lit(BlankFare.read(user()),i),"unlit "+i);
                }
            }
        });
        for(int i=start;i<start+7;i++){
            int z=BlankFare.plaque(i).getZ();
            view("portrait"+i,948.814,4.701,z+.663,953,5.182,z);
        }
        if(side>0){
            server(()->{
                check(BlankFare.count(BlankFare.read(user()))==13 && user().totalExperience==xp+480,"fare roll");
                plate(14,false);
                check(BlankFare.sign(BlankFare.read(user()))==1,"no oar "+BlankFare.read(user()));
            });
            client.waitFor(mc->BlankFare.sign(BlankFare.read(mc.player))==1,100);
            view("oar",948.41,4.157,214,953,5.12,215);
            server(()->{
                plate(14,true);
                plate(14,true);
                check(BlankFare.sign(BlankFare.read(user()))==2 && user().totalExperience==xp+620,"repeated boat");
            });
            client.waitFor(mc->BlankFare.sign(BlankFare.read(mc.player))==2,100);
            view("ferry",946.882,3.917,218,953,5,215);
            view("mother",945.141,2.579,285,949,2.51,286);
            loaded(950,1,286);
            listen(24,"kept",0);
        }
    }
    private void film(){
        time(3260);
        view("hands",945.72,2.428,-226,948,2.324,-226);
        var host=world.getServer();
        host.waitFor(a->FogHand.clock(-1,level.getGameTime())%192<=3,241);
        double[] travel={0};
        Vec3[] last={null};
        roll("haul",156,(i,t)->{
            double v=i/155.,s=.5-.5*cos(PI*v),z=-226+1.334*cos(PI*v);
            var a=body(5);
            if(last[0]!=null)travel[0]+=a.position().distanceTo(last[0]);
            last[0]=a.position();
            angle(t,945.365-2.533*s,2.39+1.148*s,z,948.67,2.553+1.667*s,-226+.449*cos(v*PI));
        });
        server(()->{
            check(travel[0]>2.55,"no lamp round "+travel[0]);
            System.out.println("FOG Wick Carrier walked "+travel[0]+" blocks beside the blue tower");
        });
        time(16630);
        view("look",945,2.538,-253,947,5.185,-232);
        host.waitFor(a->FogHand.clock(-1,level.getGameTime())>=113 && FogHand.clock(-1,level.getGameTime())<117,1094);
        roll("manta",194,(i,t)->{
            double u=FogHand.run(-1,t),a=i/193.,h=FogHand.drop(u)-3.1;
            double gap=5.455-1.877*sin(a*PI);
            angle(t,944.221+1.675*sin(a*PI),2.772+.49*sin(a*PI),-226-u-gap,946.213,h-.21,-226-u);
        });
        view("lower",945.255,2.233,-257,948,4.652,-271);
        view("chorus",944.093,2.743,-227,948,2.339,-226);
        listen(3,"answer",3);
    }
    private void locate(){
        // Choose an existing clear patch. No tank or dry air under the waves.
        for(int x=885;x<918;x++)for(int z=-206;z<-188;z++){
            boolean clear=true;
            check:for(int i=0;i<10;i++)for(int j=0;j<9;j++)for(int y=-6;y<=1;y++){
                var b=at(x+i,y,z+j);
                if(y>=0?!b.isAir():!b.is(Blocks.WATER)){clear=false;break check;}
            }
            if(clear){water=CITY.offset(x,0,z);return;}
        }
        throw new AssertionError("Harbour channel obstructed");
    }
    private void swim(int x,int y,int z,float yaw){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setNoGravity(true);
            p.teleportTo(level,water.getX()+x+.5,water.getY()+y+.54-p.getEyeHeight(),water.getZ()+z+.5,
                Set.of(),yaw,0,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(5);
    }
    private net.minecraft.server.level.ServerPlayer second;
    private void dive(){
        time(5204);
        view("basin",903,3.52,-204,903,1.481,-188);
        server(this::locate);
        swim(1,1,1,-90);
        for(int y=0;y>=-4;y--)swim(1,y,1,-90);
        for(int x=2;x<=8;x++)swim(x,-4,1,-90);
        for(int z=2;z<=7;z++)swim(8,-4,z,0);
        swim(8,-4,7,180);
        client.waitFor(mc->ReturnCord.see(mc.player)!=null && ReturnCord.see(mc.player).turns().size()>=14,66);
        picture("light");
        server(()->{
            check(user().isUnderWater(),"dry");
            var v=ReturnCord.see(user());
            check(v!=null && v.turns().size()>=14,"home turns");
            second=HarbourGuest.visit(level,"Clement",user().position().add(-2.832,0,-3.79));
            // No network client is attached to the second inventory.
            // Run its own fluid update before trying the recovery.
            second.doTick();second.doTick();
            check(second.isUnderWater(),"guest above water "+second.position());
            second.setAirSupply(50);
            user().setAirSupply(91);
            System.out.println("FOG dive "+water+" turn "+v.turns().size());
        });
        for(int z=6;z>=2;z--)swim(8,-4,z,180);
        server(()->{
            check(user().getAirSupply()>134,"missed the breath "+user().getAirSupply());
            check(second.getAirSupply()>112,"guest did not share a breath "+second.getAirSupply());
            System.out.println("FOG two swimmers "+user().getAirSupply()+" and "+second.getAirSupply());
            second.discard();
            user().setAirSupply(92);
        });
        swim(8,-4,1,90);
        picture("fold");
        for(int x=7;x>=4;x--)swim(x,-4,1,90);
        server(()->{
            check(user().getAirSupply()<92,"second breath");
            user().setNoGravity(false);
            user().setGameMode(GameType.SPECTATOR);
        });
        view("return",944.5,3.719,-226,951,4.537,-226);
        client.waitFor(mc->ReturnCord.see(mc.player)==null,113);
    }
    @Override protected void record(){
        banks(1);
        banks(-1);
        gallery(-1);
        gallery(1);
        time(5210);
        view("from_gallery",944,3.631,-227,949,4.671,-225);
        loaded(949,1,-226);
        film();
        dive();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var world=save.open()){
            client.waitFor(mc->mc.player!=null && KnotBook.both(KnotBook.read(mc.player)),480);
            var host=world.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(1)!=null,418);
            host.runOnServer(s->{
                check(tally()==9 && user().totalExperience==xp+620 && body(1).rig()==FogHand.get(1),"ropewalk restart");
                check(BlankFare.count(BlankFare.read(user()))==13 && BlankFare.sign(BlankFare.read(user()))==2,"ferry restart");
                check(ReturnCord.see(user())==null,"no course from another dive");
                System.out.println("FOG two rays, six spindles, nine lanterns, one breath and both crews' knots across restart");
            });
        }
    }
}
