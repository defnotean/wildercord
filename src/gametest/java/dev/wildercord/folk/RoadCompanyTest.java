package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.runesmith.Runesmith;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadTrip.Activity;
import static dev.wildercord.folk.RoadTrip.Leg;

/** A single real worker. Only the test visitor is staged for the camera.
 * Keep the worker's normal villager brain and merchant inventory running. */
public final class RoadCompanyTest extends BuildingGallery {
    private Villager miller,local;
    private UUID original;
    private RoadCall meeting;
    private String memory;
    private Vec3 before;
    private double travelled;
    private int frames;
    private boolean arrived;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int wheat(){return user().getInventory().countItem(Items.WHEAT);}
    private boolean marked(){return RoadCraft.forHand(MILLER).recognizes(user().getInventory(),MILLER,
            name(miller,MILLER),user().getGameProfile().name());}
    private LifeHistory.Memory latest(LifeHistory.Event event){
        return Life.history(miller).last(Life.identity(user()),event);
    }
    private void sameWorker(){
        check(level.getEntity(original)==miller && miller.isAlive() && !miller.isNoAi()
                && RoadHand.look(miller)==MILLER,"worker identity or AI changed");
        check(level.getEntitiesOfClass(Villager.class,miller.getBoundingBox().inflate(20),
            v->RoadHand.look(v)==MILLER).size()==1,"duplicated worker");
    }

    /** Verify actual bound item components in the launched game. */
    private void provisions(){
        for(var role:RoadHand.values()){
            var lesson=RoadCraft.forHand(role);
            var bag=new SimpleContainer(36);
            int slot=0;
            for(var part:lesson.parts()){
                bag.setItem(slot++,new ItemStack(part.material()));
                if(part.cost()>1)bag.setItem(slot++,new ItemStack(part.material(),part.cost()-1));
            }
            check(RoadCraft.supplies(bag,lesson.parts(),false) && RoadCraft.supplies(bag,lesson.parts(),true) &&
                bag.isEmpty() && !RoadCraft.supplies(bag,lesson.parts(),true),"double spend "+role);
            var result=lesson.finish(role,"Rue Pike","Reed");
            check(lesson.count()==result.getCount(),"yield "+role);
            bag.setItem(3,result);
            check(lesson.recognizes(bag,role,"Rue Pike","Reed") && !lesson.recognizes(bag,role,"Wynn Banks","Reed") &&
                !lesson.recognizes(bag,role,"Rue Pike","Finch"),"personal mark "+role);
        }
        var bag=new SimpleContainer(41);
        bag.setItem(1,new ItemStack(Items.APPLE));
        var loaf=RoadCraft.forHand(MILLER).finish(MILLER,"Rue Pike","Reed");
        bag.setItem(2,loaf);
        var named=new ItemStack(Items.BREAD);
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Last slice"));
        bag.setItem(3,named);
        bag.setItem(40,new ItemStack(Items.BREAD));
        check(!RoadCraft.supplies(bag,RoadCraft.FOOD,true) && bag.countItem(Items.APPLE)==1,"marked provisions");
        var apple=new RoadCraft.Part(Items.APPLE,1);
        check(!RoadCraft.supplies(bag,List.of(apple,apple),true),"apple counted twice");
        bag.setItem(35,new ItemStack(Items.BREAD,2));
        check(RoadCraft.supplies(bag,RoadCraft.FOOD,true) && bag.countItem(Items.APPLE)==0 &&
            bag.getItem(35).getCount()==1 && bag.getItem(2)==loaf && bag.getItem(3)==named &&
            bag.getItem(40).getCount()==1,"wrong meal");
        System.out.println("COMPANY supplies 16 workshops + lunch");
    }
    @Override protected void record(){
        square("company",22);
        server(this::provisions);
        client.waitTicks(28);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            // A short real bank with a workbench and an unobstructed path
            // on the other side. Ordinary villagers can choose any route.
            for(int x=-4;x<=4;x++)level.setBlock(BlockPos.containing(pos(x,-1,8)),
                    Blocks.WATER.defaultBlockState(),2);
            var at=BlockPos.containing(pos(0,0,0));
            MILLER.place(level,new BoundingBox(at),at);
            miller=level.getEntitiesOfClass(Villager.class,new AABB(at)).getFirst();
            original=miller.getUUID();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            sameWorker();
            check(!miller.getOffers().isEmpty() && RoadBook.of(p).equals(RoadBook.EMPTY),"shop or post");
            face(false);
        });
        client.runOnClient(mc->{mc.options.guiScale().set(3);mc.resizeGui();});
        client.waitTicks(5);
        talk(false);
        pick(2);
        picture("offer");
        pick(0);
        pick(0);
        server(()->{
            var a=trip(miller);
            check(a!=null && a.leg()==Leg.OUT && a.activity()==Activity.WALK && booked(user()),"walk");
            check(start(miller,MILLER,user(),Activity.WALK,false).equals("busy"),"double booking");
            check(confirm(miller,MILLER,user(),Activity.WALK).equals("changed"),"skipped journey");
            memory=a.memory();
        });
        key(InputConstants.KEY_ESCAPE);
        follow(false,true);
        server(()->{
            check(memory.equals(latest(TRIP).subject()),"worker remembers actual view");
            check(memory.equals(Life.history(user()).last(Life.identity(miller),TRIP).subject()),"visitor remembers");
            check(travelled>2.2 && frames>2,"walked "+travelled+" in "+frames);
            face(false);
        });
        talk(true);
        pick(2);
        pick(0);
        picture("story");
        pick(0);
        picture("reply");
        pick(0);
        key(InputConstants.KEY_ESCAPE);
        follow(true,false);
        server(()->{
            check(memory.equals(latest(CONFIDENCE).subject()) && !booked(user()),"shared story");
            check(RoadBook.of(user()).equals(RoadBook.EMPTY),"private time changed trade mail");
        });
        craft();
        picnic();
        server(()->{
            face(false);
            check(RoadCall.promise(miller,MILLER,user()).equals("promised"),"meeting");
            check(RoadCall.promise(miller,MILLER,user()).equals("booked"),"second meeting");
            meeting=RoadCall.check(miller,MILLER,user());
            check(meeting!=null && meeting.worker().equals(original),"host");
        });
    }

    private void craft(){
        client.waitTicks(26);
        server(()->{
            var bench=miller.blockPosition().east(4);
            level.setBlock(bench,Blocks.CRAFTING_TABLE.defaultBlockState(),3);
            face(false);
            check(start(miller,MILLER,user(),Activity.BENCH,false).equals("missing"),"free lesson");
            user().getInventory().setItem(4,new ItemStack(Items.WHEAT,3));
            begin(Activity.BENCH);
            check(trip(miller).feature().equals(bench),"wrong bench");
        });
        follow(false,false);
        server(()->{
            check(confirm(miller,MILLER,user(),Activity.BENCH).equals("miller.step"),"interrupted lesson");
            check(making(miller)>=0 && wheat()==3,"paid early");
            level.setBlock(trip(miller).feature(),Blocks.AIR.defaultBlockState(),3);
        });
        follow(true,false);
        server(()->check(wheat()==3 && !marked() && making(miller)<0,"bench lost the ingredients"));
        client.waitTicks(26);
        server(()->{
            level.setBlock(miller.blockPosition().east(4),Blocks.CRAFTING_TABLE.defaultBlockState(),3);
            begin(Activity.BENCH);
        });
        follow(false,false);
        server(()->{
            face(true);
            check(confirm(miller,MILLER,user(),Activity.BENCH).equals("miller.step"),"lesson");
            check(confirm(miller,MILLER,user(),Activity.BENCH).equals("changed"),"duplicate lesson");
        });
        client.waitTicks(26);
        server(()->check(wheat()==3 && !marked() && making(miller)>=0,"lesson prepayment"));
        server(()->check(miller.position().distanceTo(Vec3.atBottomCenterOf(trip(miller).feature()))<=1.22,
            "bench out of reach"));
        picture("lesson");
        client.waitTicks(69);
        follow(true,false);
        server(()->{
            check(making(miller)<0 && wheat()==0 && marked(),"missing or unmarked loaf");
            check(latest(TRAINED).cost()==3 && latest(TRAINED).subject().equals("road.miller.bench.table"),
                "work memory");
        });
    }

    private void picnic(){
        client.waitTicks(26);
        server(()->{
            var p=user();
            face(false);
            p.getInventory().setItem(5,new ItemStack(Items.APPLE));
            check(start(miller,MILLER,p,Activity.PICNIC,false).equals("missing"),"offered the marked loaf");
            p.getFoodData().setFoodLevel(9);
            p.getInventory().setItem(6,new ItemStack(Items.BREAD));
            begin(Activity.PICNIC);
        });
        follow(false,false);
        server(()->{
            check(lunch(miller)!=null && lunch(miller).served()<0,"cloth");
            check(miller.position().distanceTo(Vec3.atBottomCenterOf(lunch(miller).patch()))>.89,"boots on cloth");
            face(true);
        });
        client.waitTicks(6);
        picture("cloth");
        server(()->{
            check(confirm(miller,MILLER,user(),Activity.PICNIC).equals("lay"),"share");
            check(lunch(miller).served()>=0,"meal clock");
        });
        client.waitTicks(17);
        picture("apple");
        client.waitTicks(35);
        picture("bread");
        client.waitTicks(61);
        follow(true,false);
        server(()->{
            var p=user();
            check(lunch(miller)==null && p.getInventory().countItem(Items.APPLE)==0 && marked()
                && p.getInventory().countItem(Items.BREAD)==1 && p.getFoodData().getFoodLevel()>=12,
                "meal or pack-up");
            check(latest(SHARED).cost()==2 && RoadCall.memory(miller,p,MILLER).what()==SHARED,"meal memory");
        });
    }

    private void begin(Activity activity){
        face(false);
        String reply=start(miller,MILLER,user(),activity,activity==Activity.WALK);
        check(reply.equals("agreed"),activity+" "+reply+" "+miller.position());
    }

    private void follow(boolean back,boolean capture){
        arrived=false;
        frames=0;
        travelled=0;
        before=null;
        boolean shot=false;
        for(int i=0;i<120 && !arrived;i++){
            server(()->{
                sameWorker();
                var p=user();
                var a=trip(miller);
                arrived=back?a==null:a!=null && a.leg()==Leg.HERE;
                check(back || a!=null && a.leg()!=Leg.BACK,"unexpected departure "+a+" "+miller.position());
                if(before!=null){
                    double step=miller.position().distanceTo(before);
                    travelled+=step;
                    if(step>.015)frames++;
                    check(step<3,"jump in route "+step);
                }
                before=miller.position();
                if(p.distanceToSqr(miller)>10 || !p.hasLineOfSight(miller))face(false);
            });
            if(!shot && capture && !arrived && travelled>1.7){
                server(()->face(false));
                picture("walk");
                shot=true;
            }
            if(!arrived)client.waitTicks(5);
        }
        server(()->{
            check(arrived,"no arrival at "+miller.position()+" "+trip(miller)+" after "+travelled);
            System.out.println("ROAD COMPANY "+original+" "+(back?"home":trip(miller).activity())+
                " distance "+travelled+" samples "+frames+" "+miller.position());
        });
    }

    private void face(boolean includeMeal){
        // Offset the test visitor across the path to keep the worker's
        // feet, their destination and the grounded cloth in frame.
        var a=trip(miller);
        var mid=miller.position();
        var target=mid.add(0,1.08,0);
        double radius=includeMeal?3.3:2.56;
        if(includeMeal && a!=null){
            var table=Vec3.atBottomCenterOf(a.feature());
            target=mid.lerp(table,.37).add(0,a.activity()==Activity.PICNIC?.75:1.01,0);
        }
        int turn=0;
        if(a!=null){
            var goal=a.leg()==Leg.BACK?a.door():includeMeal?a.feature():a.stop();
            double x=goal.getX()+.5-mid.x,z=goal.getZ()+.5-mid.z;
            // See both the face and the space under the hands.
            turn=(int)Math.round(Math.atan2(x,z)*4/Math.PI)+(includeMeal?-1:2);
        }
        for(int angle:new int[]{0,4,1,3,-1,5,2,6}){
            double heading=(turn+angle)*Math.PI/4.;
            var at=mid.add(radius*Math.sin(heading),0,radius*Math.cos(heading));
            if(!RoadSurvey.clear(level,BlockPos.containing(at)))continue;
            var look=target.subtract(at.add(0,user().getEyeHeight(),0));
            float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
            user().teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),yaw,pitch,false);
            if(user().hasLineOfSight(miller))return;
        }
        throw new AssertionError("No view "+mid);
    }

    private void talk(boolean feather){
        if(feather){
            client.waitTicks(7);
            client.getInput().pressKey(o->o.keyUse);
        }else server(()->check(FolkTalk.greet(user(),miller),"conversation"));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
    }

    private void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+index);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }

    private void picture(String name){
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("company_"+name).disableCounterPrefix());
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(35);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                miller=(Villager)level.getEntity(original);
                check(miller!=null,"lost worker");
                sameWorker();
                face(false);
                check(meeting.equals(RoadCall.check(miller,MILLER,user())),"missing meeting");
                check(marked() && latest(TRIP).subject().equals(memory) && latest(SHARED).cost()==2,"lost story");
            });
            next.getServer().runCommand("time add 24000");
            client.waitTicks(10);
            server(()->{
                face(false);
                RoadCall.nearby(user());
                check(latest(INVITED).subject().equals("road.dawn."+meeting.dawn()),"no greeting");
            });
            picture("welcome");
            next.getServer().runCommand("time add 24000");
            client.waitTicks(4);
            server(()->{
                face(false);
                check(RoadCall.check(miller,MILLER,user())==null && RoadCall.unresolved(miller,user()),"missed");
                check(RoadCall.promise(miller,MILLER,user()).equals("changed"),"ignored missed meeting");
                check(RoadCall.repair(miller,user()).equals("peace"),"apology");
                check(RoadCall.repair(miller,user()).equals("changed"),"repeated apology");
                check(RoadCall.promise(miller,MILLER,user()).equals("promised"),"second chance");
            });
            next.getServer().runCommand("time add 24000");
            client.waitTicks(5);
            server(()->begin(Activity.WALK));
            follow(false,false);
            server(()->{
                check(latest(KEPT)!=null && RoadCall.check(miller,MILLER,user())==null,"met after missed plans");
                check(stop(miller,user()) && !booked(user()),"parting");
            });
            follow(true,false);
            client.waitTicks(25);
            server(()->{
                check(marked() && miller.getOffers().size()>0,"ordinary trade after walk");
                changeOfWork();
            });
            client.waitTicks(7);
            server(()->{
                var p=user();
                p.teleportTo(level,local.getX(),local.getY(),local.getZ()+2,Set.<Relative>of(),180,12,false);
                String reply=start(local,RoadHand.RUNESMITH,p,Activity.WALK,true);
                check(reply.equals("agreed"),"smith visit "+reply+" "+local.position()+" ground="+local.onGround());
                local.setVillagerData(local.getVillagerData().withProfession(level.registryAccess(),VillagerProfession.NONE));
                check(RoadHand.look(local)==null && confirm(local,RoadHand.RUNESMITH,p,Activity.WALK).equals("changed"),
                    "stale job");
            });
            client.waitTicks(6);
            server(()->check(trip(local)==null && !booked(user()),"old profession still reserved"));
            System.out.println("ROAD COMPANY real walk and feather, lost and restored bench, two signatures, picnic,"+
                " restart, dawn, missed meeting, apology, return, Runesmith job change");
        }
    }

    private void changeOfWork(){
        var at=BlockPos.containing(pos(-10,0,1));
        local=net.minecraft.world.entity.EntityTypes.VILLAGER.create(level,
                net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        check(local!=null,"runeworker");
        local.snapTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
        local.setVillagerData(local.getVillagerData().withProfession(level.registryAccess(),Runesmith.PROFESSION).withLevel(2));
        local.setVillagerXp(10);
        check(level.addFreshEntity(local) && RoadHand.look(local)==RoadHand.RUNESMITH,"learned job");
    }
}
