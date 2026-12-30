package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.OfferedHand;
import dev.wildercord.pet.RuskBell;
import dev.wildercord.pet.RuskBond;
import dev.wildercord.pet.RuskHound;
import dev.wildercord.pet.RuskGreeting;
import dev.wildercord.client.oathhold.MasquePose;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

/** The bell's Creative path lets us test recalls independently of
 * earning it at the hearing. The meetings themselves are in Survival. */
public final class UnderRedSilkTest extends AtTheFourthPole<RuskHound> {
    private void ring(boolean goHome){
        var p=user();
        p.setGameMode(GameType.CREATIVE);
        p.setItemInHand(MAIN_HAND,new ItemStack(RuskBell.BELL));
        p.setShiftKeyDown(goHome);
        try{RuskBell.BELL.use(level,p,MAIN_HAND);}
        finally{
            p.setShiftKeyDown(false);
            p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            p.setGameMode(GameType.SURVIVAL);
        }
        if(goHome){
            check(RuskBond.live(p)==null && !RuskBond.onRoad(p),"the pier");
        }else{
            dog=RuskBond.live(p);
            check(dog!=null && dog.belongsTo(p) && RuskBond.onRoad(p),"the road");
        }
    }
    @Override protected void create(){
        actor=cast(DancersBow.REMI);
        keeper=user().getUUID();
        ring(false);
    }
    private dev.wildercord.folk.LifeHistory.Memory lastCall(){
        return Life.history(actor).last(Life.identity(dog),dev.wildercord.folk.LifeHistory.Event.INVITED);
    }
    @Override protected void exercise(boolean back){
        try(var roll=startRoll(false)){acrossTheStreet(roll);}
        var old=dog;
        var name=Life.identity(old);
        server(()->ring(true));
        client.waitTicks(18);
        server(()->{
            check(old.isRemoved() && !OfferedHand.ready(old,user()),"old body retained");
            ring(false);
            check(dog!=old && !dog.getUUID().equals(old.getUUID()) && Life.identity(dog).equals(name),"recall");
            check(memory()==DogAtTheDance.Before.SHOES && RuskBond.of(user()).rescues()==0,"mistaken identity");
        });
        until(211,"second entrance",()->actor.distanceToSqr(dog)<23 && actor.freeForWork()
            && actor.day().stage().working() && OfferedHand.ready(dog,user()) && actor.hasLineOfSight(dog));
        // Advance one day on the isolated test clock.
        // Keep the player quiet through at least one complete scan.
        server(()->{
            Knock.frequency(user(),Knock.NEVER);
            ((net.minecraft.world.level.storage.ServerLevelData)level.getLevelData()).setGameTime(level.getGameTime()+24000);
        });
        time(25920);
        client.waitTicks(112);
        server(()->{
            check(!actor.day().stage().dog().calling() && lastCall()==null,"ignored quiet setting");
            Knock.frequency(user(),Knock.NEIGHBOURS);
        });
        until(517,"no recognition",()->actor.day().stage().dog().calling());
        server(()->check(lastCall()!=null && !actor.day().stage().dog().busy()
            && !dev.wildercord.folk.FolkTalk.inConversation(user()) && dog.act()!=RuskHound.GREET,
            "a passing hello should not take control"));
        System.out.println("PAW recognized on the street");
        try(var roll=startRoll(true)){
            for(int i=0;i<27;i++){
                capture(roll,"quiet");
                client.waitTicks(1);
            }
            picture("on_the_street");
            check(capture(roll,"quiet"),"could not hear the passing greeting");
            visit("under_the_silk");listen(roll,"after");
            picture("small_steps");
            server(()->check(!actor.day().stage().dog().busy() && dog.act()==RuskHound.GREET,
                "recognition granted permission or the dog lost attention "+detail()));
            pick(0);listen(roll,"offer");
            pick(0);listen(roll,"hand");
            closeWindow();standBack(roll);
            int id=dog.getId(),dancer=actor.getId(),samples=0;
            double closest=Double.POSITIVE_INFINITY;
            for(int i=0;i<136;i++){
                double gap=client.computeOnClient(mc->{
                    if(!(mc.level.getEntity(dancer) instanceof OathholdCitizen d)
                        || !(mc.level.getEntity(id) instanceof RuskHound pet)
                        || pet.greetingAmount(1)<.99)return -1.;
                    var state=new LivingEntityRenderState();
                    MasquePose.capture(d,state,1);
                    var pose=MasquePose.read(state);
                    if(pose==null || DancersBow.bow(d.poleState(),pose.time())<.99)return -1.;
                    var palm=DancersBow.fingers(d.position(),pose.yaw(),pose.size(),d.poleState());
                    return RuskGreeting.nose(pet).distanceTo(palm);
                });
                if(gap>=0){
                    closest=Math.min(closest,gap);
                    if(++samples==34)picture("hello");
                }
                capture(roll,"");
                if(world.getServer().computeOnServer(s->dev.wildercord.folk.Utterance.speaking(actor)))break;
                client.waitTicks(1);
            }
            var result=world.getServer().computeOnServer(s->memory());
            System.out.println("PAW Rusk "+samples+" closest "+closest+" result "+result);
            check(samples>=23 && (result==DogAtTheDance.Before.PALM && closest<.123 ||
                result==DogAtTheDance.Before.SHOES && closest>.17),"Rusk's actual choice "+result+" gap "+closest);
            listen(roll,result==DogAtTheDance.Before.PALM?"cold":"far");
            until(28,"stale turn",()->!actor.day().stage().dog().busy());
        }
        server(()->check(dog.belongsTo(user()) && !dog.leading() && !actor.day().stage().dog().busy(),
            "visit did not finish"));
    }
}
