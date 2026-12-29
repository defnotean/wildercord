package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.SingerWalkTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.GroundDance.*;
import static dev.wildercord.world.sites.oathhold.GroundEnd.*;
import static dev.wildercord.world.sites.oathhold.GroundDay.*;

/** Real Lists Road paving and the four registered performers. The
 * visitor and clock move between days. The dancers find their places
 * and perform under their own control. Two optional letter cases
 * start with a pre-existing Wheel ending, like LanternRegisterTest. */
public class GroundEndPlayTest extends SingerWalkTest {
    protected int branch(){return ANCHOR;}
    protected boolean miss(){return false;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?63:11;}
    @Override protected int fieldOfView(){return 65;}
    private BlockPos origin;
    private OathholdCitizen june,willow;
    private UUID standard,silk,owner;
    private GroundDay saved;
    private final int[] ids=new int[2];
    private final Set<String> heard=new LinkedHashSet<>(),playing=new LinkedHashSet<>();
    private String name(String scene){return "ground_"+(miss()?"miss":branch())+"_"+scene;}
    private GroundDay day(){return GroundEnd.find(level,origin);}
    private long beat(){return level.getGameTime()-start(frame(willow));}
    private String details(){
        return "at "+level.getOverworldClockTime()+" now "+level.getGameTime()+" "+day()+
            " Willow "+willow.position()+" "+willow.activity()+" "+frame(willow)+"/"+beat()+
            " June "+june.position()+" "+june.activity()+" "+frame(june)+" guest "+user().position();
    }
    private void until(String label,int ticks,Predicate<GroundDay> reached){
        for(int i=0;i<ticks;i+=2){
            if(world.getServer().computeOnServer(s->day()!=null && reached.test(day())))return;
            if(i%180==0)server(()->System.out.println("GROUND "+label+" "+details()));
            client.waitTicks(2);
        }
        server(()->check(false,label+" "+details()));
    }
    private void crossing(){
        build(5);
        view(name("company"),-704,2.62,7.83,-704,2.33,3);
        server(()->{
            origin=BlockPos.containing(pos(0,0,0));
            june=player(part(5,0));willow=player(part(5,2));
            standard=june.getUUID();silk=willow.getUUID();owner=user().getUUID();
            ids[0]=june.getId();ids[1]=willow.getId();
            check(city(june).equals(origin) && city(willow).equals(origin),"original company");
            check(at(-704,0,0).is(Blocks.SEA_LANTERN) && level.getBlockState(gold(origin)).is(Blocks.GOLD_BLOCK),
                "gold beside the lantern "+level.getBlockState(gold(origin)));
            check(day()==null,"story started at night");
            user().setGameMode(GameType.SURVIVAL);
            var bag=user().getInventory();
            bag.clearContent();bag.setSelectedSlot(8);
            var dye=new ItemStack(Items.DYE.red());
            dye.set(DataComponents.CUSTOM_NAME,Component.literal("My last sunset"));
            bag.setItem(4,dye);
            System.out.println("GROUND "+details());
        });
        client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
        client.getInput().pressKey(o->o.keyHotbarSlots[8]);
        client.waitTicks(6);
        time(3200);
    }
    private void opening(){
        if(branch()!=ANCHOR || miss()){
            until("talk",2300,d->d.turn()==LAST && level.getGameTime()>=d.next());
            return;
        }
        int previous=0;
        int[] frames={0};
        try(var roll=new StreetSoundRoll(client)){
            for(int k=0;k<2050;k++){
                int n=world.getServer().computeOnServer(s->day()==null?0:day().turn());
                if(n!=previous){
                    previous=n;
                    if(n==2 || n==6 || n==9)picture(name("turn_"+n));
                }
                boolean voice=client.computeOnClient(mc->{
                    var spoken=new StringBuilder();
                    for(int i=0;i<2;i++){
                        var state=StreetVoices.status(ids[i]);
                        if(state==null)continue;
                        check(state.key().startsWith(i==0?"june/":"willow/"),"wrong mouth "+state);
                        heard.add(state.key());
                        if(state.playing())playing.add(state.key());
                        spoken.append(state.key()).append('/').append(state.ms()).append(' ');
                    }
                    if(roll.enabled() && n>0)roll.render(mc,
                        String.format(java.util.Locale.ROOT,"ground_%04d",frames[0]++),spoken.toString());
                    return !spoken.isEmpty();
                });
                if(roll.enabled())roll.throttle();
                if(!voice && n==LAST && world.getServer().computeOnServer(s->level.getGameTime()>=day().next()))break;
                client.waitTicks(roll.enabled()?1:2);
            }
        }
        System.out.println("GROUND heard "+heard+" playing "+playing+" frames "+frames[0]);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"ambient conversation took control");
        if(Speech.get("june/torn")!=null && Speech.get("willow/start")!=null)
            check(heard.size()==LAST && playing.containsAll(heard),"partial exchange "+heard+" "+playing);
        server(()->{
            check(day().turn()==LAST,"missing exchange "+details());
            check(Life.history(willow).last(standard,Event.CONFIDENCE)!=null &&
                Life.history(june).last(silk,Event.CONFIDENCE)!=null,"not shared");
        });
    }
    // Stay in range and leave the current screen alone through the
    // recorded take. A new time command or Escape can cut off a reply.
    private void hearReply(String key){
        var clip=Speech.get(key);
        if(clip==null){client.waitTicks(81);return;}
        int id=ids[key.startsWith("june/")?0:1];
        client.waitFor(mc->{
            var v=StreetVoices.status(id);
            return v!=null && v.key().equals(key) && v.playing();
        },clip.ticks()+12);
        client.waitFor(mc->StreetVoices.status(id)==null,clip.ticks()+66);
        until("finished "+key,clip.ticks()+40,d->
            !dev.wildercord.folk.Utterance.speaking(id==ids[0]?june:willow));
        System.out.println("GROUND heard "+key+" "+clip.duration()+" ms");
    }
    private void ask(boolean hearWillow,String label){
        UUID id=hearWillow?silk:standard;
        meet(hearWillow?"Willow":"June",name(label),v->v.getUUID().equals(id));
        pick(3);picture(name(label+"_answer"));
        if(!hearWillow)hearReply("june/following");
        else if(branch()==QUIET && !label.equals("ask"))hearReply("willow/secret");
    }
    @SuppressWarnings("unchecked")
    private void receipt(Class<?> owner,String field,int value){
        try{
            var key=Class.forName(owner.getName()+"$Data").getDeclaredField(field);
            key.setAccessible(true);
            user().setAttached((net.fabricmc.fabric.api.attachment.v1.AttachmentType<Integer>)key.get(null),value);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private void decide(){
        if(branch()==OPEN)return;
        if(branch()==SLEEVE || branch()==CHIME)server(()->{
            receipt(PennyPost.class,"BOOK",PennyPost.PAID|(branch()==CHIME?PennyPost.LOUD:0));
            receipt(LanternRegister.class,"LETTERS",1024|LanternStory.WHEEL.bit());
            var page=SealedStory.read(user(),LanternStory.WHEEL);
            check(page!=null && page.other()==(branch()==CHIME),"wrong original letter");
            check(day().choice()==OPEN,"private letter chose for visitor");
        });
        ask(true,"ask");
        switch(branch()){
            case ANCHOR->{pick(0);picture(name("mark"));pick(0);}
            case RED->{
                pick(1);picture(name("keepsake"));
                server(()->{
                    var bag=user().getInventory();
                    check(day().choice()==OPEN && bag.getItem(4).has(DataComponents.CUSTOM_NAME),"used the keepsake");
                    bag.setItem(6,new ItemStack(Items.DYE.red(),2));
                });
                pick(0);pick(1);
                server(()->check(user().getInventory().getItem(6).getCount()==1,"red dye count"));
            }
            case QUIET->pick(2);
            case PUSH->{pick(3);picture(name("pressure"));pick(0);}
            case SLEEVE,CHIME->pick(4);
            default->throw new AssertionError("unknown visit");
        }
        picture(name("commit"));
        server(()->check(day().choice()==branch() && day().guest().equals(owner),"missing choice "+details()));
        leave();
    }
    private void attend(){
        time(34020);
        until("places",536,d->motion(frame(willow))==WAITING && motion(frame(june))==WAITING);
        view(name("empty"),-704,2.62,1,-704,2.21,3);
        client.waitTicks(45);
        server(()->{
            check(day().pledge()==WAIT,"spectator kept the promise");
            user().setGameMode(GameType.SURVIVAL);
        });
        client.waitTicks(14);
        server(()->check(day().pledge()==WAIT && onStud(user().position(),gold(origin).above()),
            "short stay "+details()+" grounded="+user().onGround()));
        until("kept",156,d->d.pledge()==HELD);
        picture(name("here"));
        hearReply("willow/here");
        server(()->{
            check(Life.history(willow).last(owner,Event.KEPT)!=null && Life.history(june).last(owner,Event.HELP)!=null,
                "forgot showing up");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void see(int part,String tag,int result){
        view(name(tag+"_street"),-704,2.73,7.68,-704,2.478,3);
        until(tag+" first foot",723,d->motion(frame(willow))==part && beat()>=32);
        server(()->{
            check(frame(willow)==frame(june) && willow.singing() && june.singing(),"two clocks "+details());
            check(player(this.part(5,1)).chorusTime()<0 && player(this.part(5,3)).chorusTime()<0,"forced the company");
        });
        picture(name(tag+"_early"));
        until(tag+" pass",167,d->motion(frame(willow))==part && beat()>=(colour(frame(willow))==HIGH?68:97));
        server(()->{
            check(june.hasLineOfSight(willow) && june.distanceToSqr(willow)>1.7,"partners overlapped");
            if(part==LEAD || part==ENCORE){
                check(willow.getX()>june.getX(),"nobody changed places "+details());
            }else check(willow.getX()<june.getX(),"no room left to stop");
            check(willow.distanceToSqr(pos(-706,1,3))>.19,"silk stopped "+details());
        });
        picture(name(tag+"_cross"));
        until(tag+" ending",236,d->motion(frame(willow))!=part && d.confidence()==result);
        server(()->{
            check(willow.distanceToSqr(pos(-706,1,3))<.37 && june.distanceToSqr(pos(-702,1,3))<.37,
                "unfinished pair "+details());
            if(result==LEARNING)check(Life.history(june).last(silk,Event.TRAINED)!=null,"did not learn together");
            if(result==LEADING)check(Life.history(june).last(silk,Event.SHARED)!=null &&
                Life.history(willow).last(standard,Event.FIRST_SUCCESS)!=null,"no first success");
            System.out.println("GROUND "+tag+" "+details());
        });
        picture(name(tag+"_rest"));
        if(part!=ENCORE){
            hearReply(result==STALLED?"june/wait":result==LEARNING?"june/turn":"willow/ready");
            until("last word "+tag,190,d->level.getGameTime()>=d.next());
        }
    }
    private void rehearsal(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        int day=1;
        if(branch()==ANCHOR && !miss())attend();
        else time(miss()?35520:34020);
        if(miss() || branch()==PUSH){
            see(BREAK,"stop",STALLED);
            server(()->{
                check(Life.history(june).last(silk,Event.CONFIDENCE)!=null &&
                    Life.history(willow).last(standard,Event.COVERED)!=null,"missed the signal");
                if(miss())check(day().pledge()==MISSED && Life.history(willow).last(owner,Event.FORGOT)!=null,
                    "no missed promise");
            });
            if(miss()){
                time(51160);
                ask(true,"apology");
                pick(0);picture(name("space"));hearReply("willow/apology");leave();
                server(()->check(day().sorry() && day().confidence()==STALLED,"instant forgiveness"));
                day=2;
            }else{
                time(58020);client.waitTicks(241);
                server(()->check(day().confidence()==STALLED && !moving(frame(willow)),"no time alone"));
                day=3;
            }
            time(24000*day+10020);
        }
        see(PRACTISE,"try",LEARNING);
        if(miss())server(()->check(Life.history(willow).last(owner,Event.REPAIR)!=null,"no apology aftercare"));
        time(24000*(day+1)+10020);
        see(LEAD,"lead",LEADING);
        if(branch()==OPEN)server(()->check(day().guest().equals(LifeHistory.NONE),"invented a visitor"));
        if(branch()==QUIET){
            ask(true,"secret");
            pick(0);picture(name("time"));leave();
            time(73000);
            see(ENCORE,"quiet",LEADING);
            client.waitTicks(LENGTH+43);
            server(()->check(!moving(frame(willow)) && day().last()==72000,"repeating between the bells"));
        }
    }
    @Override protected void record(){
        crossing();opening();decide();rehearsal();
        ask(false,"follow");leave();
        ask(true,"remember");leave();
        answer(5);
        client.waitTicks(58);
        picture(name("public"));
        server(()->{
            check(user().getInventory().getItem(4).has(DataComponents.CUSTOM_NAME),"spent a named item");
            check(willow.singing() && june.singing() && frame(willow)==0 && frame(june)==0,"overrode the public verse");
            saved=day();
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(63);
            again.getServer().runOnServer(s->{
                var l=s.overworld();
                var actual=GroundEnd.find(l,origin);
                check(saved.equals(actual),"lost calendar "+saved+" "+actual);
                var a=who(l,actual,false);var b=who(l,actual,true);
                check(a!=null && b!=null && a.getUUID().equals(standard) && b.getUUID().equals(silk),"new cast");
                check(Life.history(b).last(standard,Event.FIRST_SUCCESS)!=null,"forgot June");
                System.out.println("GROUND reopened "+saved);
            });
        }
    }
}
