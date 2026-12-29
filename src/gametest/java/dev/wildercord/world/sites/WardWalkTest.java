package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.WardSurvey;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.Blocks.*;

public final class WardWalkTest extends OathholdWalk {
    private void streets(){
        var route=new CityFootpath(level,169,-89,7,105,201).from(8,0,104);
        int fromFoundry=0,beds=0,people=0,kerbs=0,shops=0,doors=0,attics=0,links=0;
        for(var point:WardSurvey.route()){
            int x=point.x(),y=point.y(),z=point.z();
            switch(point.kind()){
                case BED -> {
                    check(at(x,y,z).getBlock() instanceof BedBlock,"bed in "+point);
                    route.near(x,y-1,z);
                    beds++;
                }
                case SHOP -> {
                    route.steps(x,y-1,z);
                    shops++;
                }
                case LINK -> {
                    route.steps(x,y-1,z);
                    links++;
                }
                case ATTIC -> {
                    route.steps(x,y-1,z);
                    attics++;
                }
                case KERB -> {
                    route.steps(x,0,z);
                    kerbs++;
                }
                case FOUNDRY -> {
                    route.steps(x,y-1,z);
                    var address=net.minecraft.core.BlockPos.containing(pos(x,y,z));
                    var path=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(address).inflate(14),
                        a->a.founder()!=null && a.workplace().equals(address));
                    check(path.size()==1,"missing bell worker "+point);
                    fromFoundry++;
                }
                case PERSON -> {
                    route.steps(x,y-1,z);
                    people++;
                }
                case DOOR -> {
                    check(at(x,y,z).getBlock() instanceof DoorBlock,"lost original entrance "+point);
                    route.near(x,y-1,z);
                    doors++;
                }
            }
        }
        var all=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-90,0,5),pos(107,41,202)));
        int n=all.size();
        check(kerbs==24 && all.stream().filter(p->p.delivery()!=null).count()==kerbs,"street carriers "+kerbs);
        check(all.stream().filter(p->p.kitchen()!=null).count()==16,"four kitchens per workshop");
        check(shops==40 && doors==4 && people==82+16 && beds>=62,"incomplete district "+shops+" / "+doors+" / "+people+" / "+beds);
        check(attics>10 && links>=13,"lost roof or link");
        check(fromFoundry==1 && all.stream().filter(a->a.founder()!=null).count()==fromFoundry,
            "bell workers in the street "+fromFoundry);
        check(n==people+kerbs+fromFoundry,"census "+people+" and "+kerbs+" plus "+fromFoundry+" found "+n);
        System.out.println("WARD WALK 16 blocks, "+shops+" shops with "+beds+" loft beds, "+doors+" original entrances, "+n+" people, "+attics+" roof rooms and "+links/13+" crossings");
    }

    private void courtyards(){
        var path=new CityFootpath(level,169,152,8,343,103).from(200,0,56);
        int seats=0;
        var trades=new java.util.HashSet<String>();
        for(var w:WardSurvey.sills()){
            int x=w.x(),z=w.z(),f=w.face();
            check(at(x,2,z).is(w.work()),"wrong work at "+w);
            path.steps(x,1,z+f);
            path.steps(x,1,z+2*f);
            trades.add(w.trade());
            if(w.bench()!=0)for(int i=0;i<2;i++){
                int u=w.bench()+i*f;
                check(at(u,2,z+f).is(SPRUCE_STAIRS),"window seat "+w);
                path.steps(u,1,z+2*f);
                seats++;
            }
        }
        check(trades.size()==9 && seats==16,"missing work or seating "+trades+" / "+seats);
        for(var q:WardSurvey.wells()){
            int x=q.x(),z=q.z();
            check(at(x+q.bucket(),4,z).is(WATER_CAULDRON),"empty tray "+q);
            for(int i=-1;i<=1;i++)for(int j:new int[]{-1,1}){
                check(at(x+i,2,z+j).is(WATER),"source "+q);
                path.steps(x+i,1,z+3*j);
                path.steps(x+3*j,1,z+i);
            }
        }
        System.out.println("WARD WINDOWS walked to 32 household counters, 16 seats, eight wells and "+trades);
    }

    private void press(int x,int z,int approach,int height,float pitch,ItemStack held){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.setGameMode(GameType.SURVIVAL);
            if(held.is(Items.BUCKET)){
                p.getInventory().clearContent();
                p.getInventory().setSelectedSlot(0);
                p.setItemInHand(MAIN_HAND,held);
            }else if(held.isEmpty())p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            else check(p.getMainHandItem().is(held.getItem()),"keep the water from the well");
            var v=pos(x,2,z+approach);
            p.teleportTo(level,v.x,v.y,v.z,java.util.Set.of(),approach>0?180:0,pitch,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(17);
        var target=BlockPos.containing(pos(x,height,z));
        client.waitFor(mc->mc.player.onGround() && mc.hitResult instanceof BlockHitResult h
            && h.getBlockPos().equals(target) && (held.isEmpty()?mc.player.getMainHandItem().isEmpty():
            mc.player.getMainHandItem().is(held.getItem())),60);
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void drawWater(){
        var q=WardSurvey.wells().getFirst();
        int x=q.x()+q.bucket();
        press(x,q.z(),3,4,-16,new ItemStack(Items.BUCKET));
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.WATER_BUCKET),65);
        server(()->check(at(x,4,q.z()).is(CAULDRON),"the well gave up a bucket"));
        press(x,q.z(),3,4,-16,new ItemStack(Items.WATER_BUCKET));
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET),65);
        server(()->check(at(x,4,q.z()).is(WATER_CAULDRON),"well refilled"));
        var sawyer=WardSurvey.sills().stream().filter(s->s.work()==CRAFTING_TABLE).findFirst().orElseThrow();
        press(sawyer.x(),sawyer.z(),sawyer.face()*2,2,29,ItemStack.EMPTY);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof CraftingMenu,65);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,65);
        System.out.println("WARD WINDOWS drew and returned a bucket and opened the sawyer's table from the lane");
    }

    private void visitLanes(){
        time(3850);
        place("courtyards",152,8,343,103,WardSurvey::courtyards);
        server(this::courtyards);
        for(var q:WardSurvey.wells()){
            view(q.name(),q.x()-5.67,3.62,q.z()+3.55,q.x(),5.82,q.z());
        }
        var shown=new java.util.HashSet<String>();
        for(var w:WardSurvey.sills())if(shown.add(w.trade()))
            view(w.trade(),w.x()-.82,3.62,w.z()+w.face()*4.87,w.x(),3.16,w.z());
        drawWater();
    }

    @Override protected void record(){
        place("wards",-92,0,108,204,WardSurvey::draw);
        server(this::streets);
        view("whole",-49,63,194,1,9,95);
        loaded(80,5,176);
        view("many",2,68,174,3,4,109);
        view("ship",78,10,192,77,10,176);
        view("shipyard",61,11,181,76,10,176);
        view("keel",73,4,186,82,4,176);
        view("canopy",43,26,201,30,13,176);
        view("cedar",33,5,186,33,6,171);
        view("east",56,7,182,55,11,110);
        view("lodge",18,4,128,42,6,128);
        view("shingles",21,39,99,48,13,131);
        view("ward",-36,28,189,-67,9,174);
        view("cloth",-61,5,193,-65,10,172);
        view("loom",-63,4,177,-70,3,172);
        view("drapers",-45,8,174,-67,6,175);
        view("sunny",-26,34,169,-15,12,185);
        view("yard",-16,7,168,-24,5,187);
        view("street",4,9,104,-77,10,104);
        view("wash",-64,6,102,-64,11,88);
        view("light",80,4,100,80,9,92);
        view("spice",-9,3,104,-50,4,104);
        view("goods",49,4,103,21,4,102);
        view("middle",-82,7,128,-63,6,128);
        view("passage",-21,8,104,-16,11,125);
        view("well",99,7,80,80,6,80);
        view("garden",20,8,36,36,9,24);
        view("family",46,7,20,32,8,20);
        view("court",32,4,39,32,7,21);
        view("sky",80,10,52,80,14,32);
        view("orbit",65,13,44,80,15,32);
        view("reader",93,4,38,93,3,46);
        view("ridge",2,19,80,-16,5,80);
        view("workers",-17,10,39,-16,7,18);
        view("porch",-16,3,35,-16,3,25);
        view("gate",-30,5,22,-40,5,21);
        view("kitchen",-43,4,8,-50,4,13);
        view("kitchenend",-44,3,13,-53,3,13);
        view("hammer",-64,9,53,-65,11,32);
        view("strike",-78,5,39,-70,7,32);
        view("bellows",-72,18,47,-64,11,30);
        view("steel",-77,4,39,-77,3,46);
        view("lamp",-72,5,80,-60,6,80);
        time(18000);
        view("dark",-62,13,54,-62,10,30);
        view("spokes",70,15,44,80,14,32);
        view("night",7,30,102,85,6,97);
        view("sails",70,11,191,81,13,174);
        view("silk",-72,9,196,-65,6,176);
        visitLanes();
    }
}
