package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import dev.wildercord.mixin.FishingHookAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;

import dev.wildercord.cast.Fishing;

/** Follow a moving target on the client, then fish in the open
 * harbour. The fixture changes the biome below the cast and shortens
 * the initial wait. The hook, approach, bite and reel all run in game. */
public final class MirrorPoolTest extends CrewWalkTest {
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private final UUID[] cast=new UUID[16];
    private BlockPos pier;
    private int xp,tries;
    @Override protected int delay(boolean first){return first?74:17;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}
    private OathholdCitizen body(int i){return (OathholdCitizen)level.getEntity(cast[i-1]);}
    private void people(int s){
        for(var f:Fishmonger.ALL)if(f.side()==s){
            var b=f.post();var mark=CITY.offset(b.lx(),b.ly(),b.lz());
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(8,4,8),a->a.pond()==f);
            check(group.size()==1,"post "+f.name()+" count "+group.size());
            var a=group.getFirst();
            check(a.getName().getString().contains(f.name()) && mark.equals(a.workplace()),f.name());
            cast[f.id()-1]=a.getUUID();
        }
        System.out.println("KOI bank "+s+" all eight posts");
    }
    private void talk(int i,String name,int index){
        var f=Fishmonger.get(i);
        meet(f.name(),name,a->a.pond()==f);
        pick(index);picture(name+"_word");leave();
    }
    private void touch(int s){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        var b=CITY.offset(MoonScale.cup(s));
        check(p.getMainHandItem().isEmpty(),"hand");
        check(level.getBlockState(b.offset(0,0,s)).is(Blocks.GOLD_BLOCK),"cup");
        p.teleportTo(level,b.getX()+.5,b.getY()+1.003,b.getZ()+s+.5,Set.of(),s<0?180:0,34,false);
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
        check(use(p,b,Direction.UP).consumesAction(),"silent cup");
    }
    private void follow(int s){
        server(()->touch(s));
        client.waitTicks(14);
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.runOnClient(mc->mc.player.setXRot(-64));
            client.waitTicks(29);
            server(()->check(user().onGround() && user().isShiftKeyDown() && !MoonThief.read(user()).heard(s),"not looking"));
            for(int i=0;i<160;i++){
                if(client.computeOnClient(mc->MoonThief.read(mc.player).heard(s)))break;
                client.runOnClient(mc->{
                    var target=MoonScale.point(s,MoonScale.fish(s,0,mc.level.getGameTime()));
                    WalkingVisitor.turn(mc,Vec3.atLowerCornerOf(CITY).add(target));
                });
                client.waitTicks(1);
                if(i==9)picture(s<0?"silver":"swift");
            }
        }finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(8);
        server(()->{
            var p=user();
            var a=MoonThief.read(p);
            check(a.heard(s),"missed fish "+s+" at "+p.position());
            check(p.totalExperience==xp+(s<0?75:220),"catch score");
            check(a.bonus()==(s<0?0:3),"reward");
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("KOI tracked "+s+" bonus "+a.bonus());
        });
    }
    private void pools(){
        street("pools",199,-95,330,95,true);
        time(3182);
        view("street",278,6.23,-52,268,4.833,-40);
        loaded(268,1,-44);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,236);
        server(()->{people(-1);xp=user().totalExperience;});
        view("finch",268,4.071,-49.34,268,4.111,-38);
        view("copper",265.483,3.911,-44.92,268.33,2.113,-40.205);
        view("chef",258.4,3.726,-44,257,3.491,-41);
        talk(1,"ivy",0);
        follow(-1);
        view("singers",278.394,3.699,-45,279,3.433,-41);
        view("watch",268,4.778,-48.816,268,3.548,-38.65);
        var host=world.getServer();
        host.waitFor(a->MoonScale.phase(-1,0,level.getGameTime())>=.47 &&
            MoonScale.phase(-1,0,level.getGameTime())<.51,226);
        double[] walk={0};
        Vec3[] last={null};
        roll("finch",184,(i,t)->{
            double u=i/183.,v=.5-.5*cos(PI*u);
            var a=body(6);
            if(last[0]!=null)walk[0]+=a.position().distanceTo(last[0]);
            last[0]=a.position();
            angle(t,264.294+6.178*v,4.087+1.809*sin(u*PI),-50.266+5.84*v,
                268,4.078-2.116*v,-39.34-1.627*v);
        });
        server(()->{
            System.out.println("KOI singer crossed "+walk[0]);
            check(walk[0]>.84,"no song round");
        });
        view("cross",257.237,8.177,53,268,4.515,40);
        loaded(268,1,44);
        server(()->people(1));
        view("peach",268,4.482,49.819,268,4.074,38);
        view("cook",255.126,3.695,45.229,257,3.694,41);
        talk(9,"hettie",1);
        follow(1);
        time(15827);
        view("both",268,4.164,48,268,4.089,38);
        server(()->{
            for(int s:new int[]{-1,-1,1}){
                touch(s);
                check(MoonThief.read(user()).side()==s && user().totalExperience==xp+220,"changing endings");
            }
            user().setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->MoonThief.read(mc.player).bonus()==3,128);
        view("night",268,3.619,49.038,268,3.822,38);
        roll("peach",160,(i,t)->{
            double u=i/159.,v=.5-.5*cos(PI*u);
            var f=MoonScale.fish(1,0,t);
            angle(t,268+.915*f.x,4.892+.413*cos(u*PI),46.127+2.879*v,
                268+f.x*.904*(1-v),f.y*.73*(1-v)+.71+3.61*v,41+f.z-1.04*v);
        });
    }
    private void locate(){
        // Find a long stretch of genuine water off the tower. Add
        // just the fishing step outside the approach to the float.
        search:for(int z=-212;z<-180;z++){
            for(int x=918;x>877;x--){
                boolean clear=true;
                outer:for(int dx=0;dx<17;dx++)for(int dz=-4;dz<=4;dz++)for(int y=-2;y<=4;y++){
                    var b=at(x-dx,y,z+dz);
                    if(y<0?!b.is(Blocks.WATER):!b.isAir()){clear=false;break outer;}
                }
                if(clear){
                    pier=CITY.offset(x,0,z);
                    level.setBlockAndUpdate(pier,Blocks.SPRUCE_PLANKS.defaultBlockState());
                    System.out.println("KOI fishing step "+pier);
                    break search;
                }
            }
        }
        check(pier!=null,"no open water");
        var p=user();
        p.teleportTo(level,pier.getX()+.5,pier.getY()+1.003,pier.getZ()+.5,Set.of(),90,22,false);
        p.setGameMode(GameType.SURVIVAL);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        p.getInventory().setItem(0,new ItemStack(Items.FISHING_ROD));
        p.getInventory().setSelectedSlot(0);
    }
    private void reel(){
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
    }
    private void bite(String water,int count,boolean last){
        var server=world.getServer();
        server(()->{
            var s=level.getServer();
            int x=pier.getX(),y=pier.getY(),z=pier.getZ();
            String cmd="fillbiome "+(x-21)+" "+(y-8)+" "+(z-9)+" "+(x+3)+" "+(y+6)+" "+(z+9)+" "+water;
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),cmd);
            check(user().onGround() && user().getMainHandItem().is(Items.FISHING_ROD),"pier "+user().position()+" ground="+user().onGround()+" held="+user().getMainHandItem());
        });
        client.runOnClient(mc->{mc.player.setYRot(90);mc.player.setXRot(22);});
        client.waitTicks(4);
        reel();
        client.waitFor(mc->mc.player.fishing!=null,95);
        client.waitTicks(24);
        server(()->{
            var p=user();var h=p.fishing;
            check(h!=null && h.isAlive() && h.getPlayerOwner()==p && h.getHookedIn()==null,"hook");
            check(level.getBiome(h.blockPosition()).unwrapKey().orElseThrow().identifier().getPath().equals(water),"biome "+h.position());
            var f=(FishingHookAccessor)(Object)h;
            if(f.wildercord$timeUntilLured()>11)f.wildercord$setTimeUntilLured(11);
            System.out.println("KOI float "+water+" "+h.position()+" bonus "+MoonThief.bonus(h));
        });
        client.runOnClient(mc->WalkingVisitor.turn(mc,mc.player.fishing.position().add(0,.09,0)));
        client.waitTicks(4);
        picture((last?"crown_":"water_")+water+(++tries));
        server.waitFor(s->user().fishing!=null &&
            ((FishingHookAccessor)(Object)user().fishing).wildercord$nibble()>0,855);
        server(()->{
            var h=user().fishing;
            check(h.isOpenWaterFishing(),"closed water "+h.position());
            check(MoonThief.read(user()).waters().size()==count,"water "+water);
            double value=Fishing.magicWatersChance(level,h.position(),h,1);
            check(value>=MoonThief.bonus(h)/100. && value<=.2 && Fishing.magicWatersChance(level,h.position(),h,0)==0,"chance "+value);
            System.out.println("KOI bite "+water+" "+MoonThief.read(user())+" odds "+value);
        });
        reel();
        client.waitFor(mc->mc.player.fishing==null,120);
        client.waitFor(mc->MoonThief.read(mc.player).waters().size()==count,120);
        client.waitTicks(19);
    }
    private void quay(){
        street("quay",850,-239,957,-136,true);
        time(5801);
        view("channel",912,5.57,-200,903,1,-194);
        loaded(949,1,-226);
        server(this::locate);
        client.waitFor(mc->mc.player.getInventory().getItem(0).is(Items.FISHING_ROD),133);
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(0));
        client.waitTicks(23);
        bite("river",1,false);
        bite("river",1,false);
        bite("swamp",2,false);
        bite("ocean",3,false);
        bite("lukewarm_ocean",4,false);
        server(()->{
            var p=user();var s=p.level().getServer();
            s.getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer koi hide");
            check(MoonThief.read(p).bonus()==0,"rest");
            s.getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer koi show");
            check(MoonThief.read(p).bonus()==7,"show");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    @Override protected void record(){
        pools();quay();
        view("home",257.129,3.971,45,257,3.439,41);
        loaded(268,1,44);
        world.getServer().waitFor(s->body(9)!=null,339);
        server(()->xp=user().totalExperience);
        talk(9,"sister",3);
        client.waitFor(mc->MoonThief.read(mc.player).sung(),100);
        view("across",257,4.05,-45,257,3.488,-41);
        loaded(268,1,-44);
        world.getServer().waitFor(s->body(1)!=null,339);
        talk(1,"chair",3);
        server(()->check(user().totalExperience==xp+180 && MoonThief.read(user()).duet() && MoonThief.read(user()).bonus()==8,"only one last verse"));
        view("last",911,4,-198,906,0,-198);
        loaded(pier.getX(),0,pier.getZ());
        server(()->{
            var p=user();
            // The conversation selected slot eight on the server.
            // The client may already show zero and send no change.
            check(p.getInventory().getItem(0).is(Items.FISHING_ROD),"rod missing from pack");
            p.getInventory().setSelectedSlot(0);
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,pier.getX()+.5,pier.getY()+1.003,pier.getZ()+.5,Set.of(),90,22,false);
            p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(0));
        client.waitTicks(14);
        world.getServer().waitFor(s->user().onGround() && user().getMainHandItem().is(Items.FISHING_ROD),70);
        client.waitFor(mc->MoonThief.read(mc.player).duet(),100);
        bite("ocean",4,true);
        server(()->user().setGameMode(GameType.SPECTATOR));
        view("again",268,4.693,-49,268,3.787,-39);
        loaded(268,1,-44);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var world=save.open()){
            client.waitFor(mc->mc.player!=null && MoonThief.read(mc.player).sung(),474);
            var host=world.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(1)!=null,415);
            host.runOnServer(s->{
                check(MoonThief.read(user()).duet() && MoonThief.read(user()).bonus()==8 && MoonThief.read(user()).side()==1,"song reset");
                check(body(1).pond()==Fishmonger.get(1),"no more cook");
                System.out.println("KOI two pools, two answers, four different bites, both cooks and a crown across restart");
            });
        }
    }
}
