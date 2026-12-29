package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;
import static dev.wildercord.world.sites.oathhold.MarketHand.by;

/** All twelve sales use the visitor's real choices in Survival.
 * Transfer the test camera between neighbours. The sale, portions,
 * receipts and their effects on the boat require no scripted flags. */
public final class FishAuctionTest extends CrewWalkTest {
    private LastBasket book=LastBasket.EMPTY;
    private int paid;
    private UUID pet;
    @Override protected int fieldOfView(){return 57;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?37:7;}
    private void talk(int i,MarketHand.Role job,String tag){
        var f=by(i,job);
        meet(f.name(),tag,p->p.atMarket()==f);
    }
    private void attend(int i,MarketHand.Role role){
        var actor=by(i,role);
        talk(i,role,"claim_"+i+"_"+role.name());
        pick(0);
        if(i==0 || i==11)picture("story_"+role.name()+"_"+i);
        leave();
        server(()->{
            check(FolkTalk.book(user()).find("basket/"+actor.id())==2,"heard "+actor);
            check(LastBasket.read(user()).decision(i)==0 && user().totalExperience==paid,"no early bell");
        });
    }
    // Each kind below is distinct on this route. Check all earlier
    // awards as well, including those put in the active hotbar slot.
    private void cargo(int n){
        var bag=user().getInventory();
        var kinds=new net.minecraft.world.item.Item[]{Items.HONEY_BOTTLE,Items.COPPER_BLOCK.waxed().unaffected(),
            Items.GLISTERING_MELON_SLICE,Items.PUMPKIN_PIE,Items.LEAD,Items.COOKED_COD,Items.SEA_PICKLE,
            Items.GOLD_INGOT,Items.GLOW_INK_SAC,Items.MELON,Items.HAY_BLOCK,Items.NAME_TAG};
        int[] amounts={4,2,6,7,3,10,6,4,9,5,5,1};
        for(int i=0;i<n;i++)check(bag.countItem(kinds[i])==amounts[i],
            "lot "+(i+1)+" after "+n+": "+kinds[i]+" got "+bag.countItem(kinds[i]));
    }
    private void settle(int i,int side){
        int before=book.count();
        var partner=by(i,SCALES);
        int x=partner.centre(),s=partner.side();
        view("start_"+i,x-1,3.394,-254-2.17*s,x,3.66,-254+6.719*s);
        attend(i,WEST);
        if(i==0){
            talk(i,SCALES,"one_claim");
            pick(0);picture("directions");leave();
            server(()->check(LastBasket.read(user()).count()==0,"one story cannot sell"));
        }
        attend(i,EAST);
        if(side==3){
            view("stairs_"+i,x-3.735,13.754,-254+17.783*s,x,13.384,-254+16*s);
            attend(i,CLERK);
        }
        view("ring_"+i,x+1.674,3.45,-254+2.779*s,x,3.3,-254+6.771*s);
        talk(i,SCALES,"terms_"+i);
        pick(side-1);
        if(i==0){
            picture("two_swims");
            pick(1);
            server(()->check(user().totalExperience==paid && LastBasket.read(user()).count()==0,"declined a sale"));
            pick(side-1);
        }
        pick(0);
        if(i==0 || i==11)picture("decision_"+i);
        leave();
        server(()->{
            book=LastBasket.read(user());
            check(book.count()==before+1 && book.decision(i)==side,"sale "+i+" "+book);
            cargo(before+1);
            paid+=before==11?148:28;
            check(user().totalExperience==paid,"payment "+i+" "+user().totalExperience+" expected "+paid);
            check(FolkTalk.book(user()).find("basket/"+partner.id())==3,"weigher's book "+i);
        });
        client.waitFor(mc->LastBasket.read(mc.player).equals(book),64);
        if(i<3 || i==11){
            for(var job:new MarketHand.Role[]{WEST,EAST}){
                talk(i,job,"after_"+job.name()+"_"+i);
                leave();
                server(()->check(FolkTalk.book(user()).find("basket/"+by(i,job).id())==3,"after "+i));
            }
            view("flags_"+i,x+1.267,2.889,-254-s*2.873,x,3.667,-254+s*7);
        }
    }
    private void meal(){
        int bread=world.getServer().computeOnServer(s->user().getInventory().countItem(Items.BREAD));
        int fish=world.getServer().computeOnServer(s->user().getInventory().countItem(Items.COOKED_SALMON));
        for(int i:new int[]{11,8}){
            int x=by(i,SCALES).centre();
            view("meal_"+i,x,2.981,-254,x,3,-247);
            talk(i,SCALES,"take_"+i);pick(0);picture("meal_"+i);leave();
            server(()->{
                check(user().getInventory().countItem(Items.BREAD)==bread+4 &&
                    user().getInventory().countItem(Items.COOKED_SALMON)==fish+4,"one meal for four across the street");
                check(user().totalExperience==paid,"no new payment");
                book=LastBasket.read(user());
                check(book.count()==12 && book.waitTicks(level.getGameTime())>23000,"kitchen closed");
            });
        }
    }
    private void rack(int sold){
        server(()->{
            check(at(725,13,-275).is(net.minecraft.world.level.block.Blocks.BOOKSHELF)
                && at(725,12,-274).is(net.minecraft.world.level.block.Blocks.LECTERN),"tally support");
            for(int x=723;x<=727;x++)for(int y=14;y<=15;y++)check(at(x,y,-275).isAir(),"tally covered");
            var ledger=LastBasket.read(user());
            check(ledger.count()==sold && ledger.decision(11)==(sold==12?3:0),"bread knife "+sold);
        });
        client.waitFor(mc->LastBasket.read(mc.player).count()==sold,70);
        view("knives_"+sold,725,13.62,-271,725,14.8,-275);
    }

    @Override protected void record(){
        street("baskets",608,-305,798,-200,true);
        time(1272);
        view("entry",687,4,-254,697,4.452,-254);
        loaded(712,0,-254);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,84);
        server(()->{
            check(LastBasket.read(user()).equals(LastBasket.EMPTY),"new visitor");
            user().getInventory().clearContent();
            paid=user().totalExperience;
        });
        rack(0);
        for(int i=0;i<12;i++){
            settle(i,i==0 || i==11 || i==6?3:i%2+1);
            if(i==5 || i==11)rack(i+1);
        }
        server(()->cargo(12));
        meal();
        view("last",712,3,-254,694,3,-255);
        System.out.println("LAST BASKET 12 decisions "+book+" with daily share, XP "+paid);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,395);
            client.waitTicks(54);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(LastBasket.read(p).equals(book) && p.totalExperience==paid,"kept decisions and pay");
                cargo(12);
                // Supply just the four fittings tested separately in WingLessonTest.
                TwelfthBoatTest.equip(p);
                p.setGameMode(GameType.SURVIVAL);
                p.teleportTo(level,712.5,265,-254.5,Set.of(),88,0,false);
                p.setDeltaMovement(Vec3.ZERO);
                p.setOnGround(false);
                var wolf=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
                wolf.tame(p);
                wolf.setHealth(wolf.getMaxHealth()-12);
                wolf.setNoAi(true);
                wolf.snapTo(713.5,265.55,-254.5,0,0);
                wolf.setDeltaMovement(0,-.271,0);
                wolf.fallDistance=1;
                check(level.addFreshEntity(wolf),"animal");
                pet=wolf.getUUID();
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
                p.fallDistance=1;
                check(UseItemCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND)==InteractionResult.SUCCESS,"launch");
                check(p.getVehicle() instanceof RescueWing wing && wing.colour()>>>17==3 && wolf.getVehicle()==wing,"gold baskets");
            });
            client.waitFor(mc->mc.player.getVehicle() instanceof RescueWing wing && wing.colour()>>>17==3,63);
            var view=client.computeOnClient(mc->mc.options.getCameraType());
            try{
                client.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
                client.waitTicks(27);picture("hamper");
                client.waitTicks(19);
            }finally{client.runOnClient(mc->mc.options.setCameraType(view));}
            again.getServer().runOnServer(s->{
                var dog=(Wolf)level.getEntity(pet);
                check(dog!=null && dog.isPassenger() && dog.getHealth()==dog.getMaxHealth()-4,"one serving in the sky");
                check(LastBasket.read(user()).equals(book),"flight keeps market promise");
                System.out.println("LAST BASKET flying supper for "+pet+" at "+dog.getHealth());
                dog.setNoAi(false);
                user().stopRiding();
            });
        }
    }
}
