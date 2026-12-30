package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.*;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.world.phys.Vec3;

/** Stand beside the ordinary second pair in Gale's school. The lesson,
 * reading, answer and choice of initiative all belong to the residents.
 * Repeat one interruption from the player side after the agreement. */
public final class RingerLessonTest extends SparringTest {
    @Override protected String schoolName(){return "gale";}
    @Override protected int fieldOfView(){return 47;}
    private final List<String> heard=new ArrayList<>(),said=new ArrayList<>();
    private final HashSet<String> channels=new HashSet<>(),captions=new HashSet<>(),seen=new HashSet<>();
    private final int[] identities=new int[2];
    private int before,winner,learner,contact,frame,priorSpeaker=-1;
    private String photo;
    private long started,again;
    private boolean lift;
    private Vec3 centre;
    private int expected;
    private final List<String> impacts=new ArrayList<>();

    @Override protected void verify(){
        super.verify();
        var a=club[2];
        var b=club[3];
        before=a.sparring().rounds();
        contact=a.sparring().contacts();
        identities[0]=a.getId();identities[1]=b.getId();
        var left=Vec3.atBottomCenterOf(a.post(SectRole.Period.DRILL));
        var right=Vec3.atBottomCenterOf(b.post(SectRole.Period.DRILL));
        var mid=left.lerp(right,.5).add(0,1.146,0);
        centre=mid;
        var span=right.subtract(left).normalize();
        var side=new Vec3(-span.z,0,span.x);
        var first=Vec3.atBottomCenterOf(club[0].post(SectRole.Period.DRILL));
        if(first.subtract(mid).dot(side)>0)side=side.scale(-1);
        var from=mid.add(side.scale(3.94)).add(0,.442,0);
        var look=mid.subtract(from);
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        p.teleportTo(level,from.x,from.y-p.getEyeHeight(),from.z,Set.of(),yaw,pitch,false);
        System.out.println("RINGER view "+from+" marks "+left+" "+right+" actors "+
            a.getName().getString()+" and "+b.getName().getString());
    }

    private void take(String name){
        if(seen.add(name))photo=name;
    }
    private void watch(){
        pairs();
        var a=club[2];var b=club[3];
        var now=level.getGameTime();
        int rounds=a.sparring().rounds()-before;
        if(a.matchStart()!=0){
            priorSpeaker=-1;
            check(!a.betweenPasses() && !b.betweenPasses(),"gestured during exchange");
            var pass=a.sparring().observed(a);
            check(pass!=null,"no exchange");
            if(started==0){
                check(said.size()==2,"started without both speakers "+said);
                started=a.matchStart();
                System.out.println("RINGER opened "+started+" lead "+pass.leader());
                take("ready");
            }else if(rounds==1){
                check(said.size()==5 && pass.leader()==learner,"wrong initiative "+said+" lead "+pass.leader());
                again=a.matchStart();take("lead");
            }
            if(rounds==0 && a.sparring().contacts()>contact)take("meeting");
            return;
        }
        if(!a.sparring().reviewing())return;
        check(b.sparring().reviewing() && a.betweenPasses() && b.betweenPasses(),"review without peer");
        boolean one=a.speechEnd()>now,two=b.speechEnd()>now;
        check(!(one && two),"overlapping turns");
        if(!one && !two)return;
        var pupil=one?a:b;
        if(pupil.seat()==priorSpeaker)return;
        priorSpeaker=pupil.seat();
        String words=pupil.words().getString();
        check(!words.isBlank(),"empty words");
        if(rounds==1 && winner==0){
            winner=a.sparring().lastWinner();
            learner=winner==14?15:14;
            check(winner==14 || winner==15,"score was not settled");
            System.out.println("RINGER result "+a.sparring().lastTurn()+" winner "+winner);
        }
        if(rounds==1)check(pupil.seat()==(said.size()==3?learner:winner),"wrong response "+said);
        said.add(words);
        System.out.println("RINGER turn "+now+" "+pupil.seat()+" through "+pupil.speechEnd()+" "+words);
    }

    private void listen(Minecraft mc,StreetSoundRoll tape){
        String key="pass";
        int live=0,offset=0;
        for(int i=0;i<2;i++){
            var voice=StreetVoices.status(identities[i]);
            if(voice==null)continue;
            live++;
            key=voice.key();offset=voice.ms();
            var line=Speech.get(key);
            check(line!=null && PracticeVoice.belongs(MastersRules.GALE,i+14,key),"borrowed voice "+key);
            check(voice.ms()>=0 && voice.ms()<line.duration(),"late cue");
            if(!heard.contains(line.words())){
                heard.add(line.words());
                System.out.println("RINGER hearing "+key+" at "+voice.ms()+" frame "+frame);
            }
            if(voice.playing() && voice.channel())channels.add(key);
            if(voice.ms()>=line.duration()*.43)take("voice_"+key.substring(key.indexOf('/')+1));
            if(mc.level.getEntity(voice.id()) instanceof SectMember pupil && pupil.betweenPasses())lift=true;
        }
        check(live<=1,"two mouths on one turn");
        tape.render(mc,"bench_"+(++frame),live==0?"pass":key+"/"+offset);
        var caption=StreetVoices.spokenCaption();
        if(caption!=null && caption.key().startsWith("yard_gale_"))captions.add(caption.key());
    }

    @Override protected boolean followAtSpeed(){
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        SoundEventListener ear=(clip,set,range)->{
            var id=clip.getIdentifier();
            if(!id.getNamespace().equals("wildercord") || !id.getPath().startsWith("yard_steel_"))return;
            var q=new Vec3(clip.getX(),clip.getY(),clip.getZ());
            // A different pair fencing across the floor has its own voice.
            if(centre==null || q.distanceToSqr(centre)>4*4)return;
            String stem=id.getPath().substring("yard_steel_".length());
            if(!stem.startsWith("pressure_") && !stem.startsWith("bind_"))impacts.add(stem);
            System.out.println("RINGER steel "+stem+" at "+q+" frame "+frame+" pitch "+clip.getPitch());
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var tape=new StreetSoundRoll(client,true)){
            for(int n=0;n<1150 && again==0;n++){
                server(this::watch);
                tape.throttle();
                client.runOnClient(mc->listen(mc,tape));
                if(photo!=null){
                    client.takeScreenshot(TestScreenshotOptions.of("yard_"+photo).disableCounterPrefix());
                    photo=null;
                }
                client.waitTicks(1);
            }
            server(()->{
                expected=club[2].sparring().contacts()-contact;
                check(again>0 && started>0 && expected>0,"missing meeting or rematch "+seen);
                var viewer=level.getServer().getPlayerList().getPlayers().getFirst();
                club[3].speak(viewer,true,false);
                check(club[2].matchStart()==0 && club[3].matchStart()==0,"ignored bystander");
                club[3].speak(viewer,false,true);
            });
            client.waitTicks(4);
            System.out.println("RINGER heard "+heard+" channels "+channels+" captions "+captions);
            check(said.size()==5 && said.equals(heard) && lift,"listener missed a turn "+said+" "+heard);
            check(captions.size()>=4,"missing caption "+captions);
            if(tape.enabled()){
                check(channels.size()==5,"missing mixer channel "+channels);
                check(impacts.size()==expected,"heard "+impacts+" expected "+expected+" contacts");
                var previous=new HashMap<String,String>();
                for(String stem:impacts){
                    String action=stem.substring(0,stem.lastIndexOf('_'));
                    check(!stem.equals(previous.put(action,stem)),"repeated take "+impacts);
                }
                System.out.println("RINGER steel count "+expected+" heard "+impacts);
            }
        }finally{
            client.runOnClient(mc->{
                mc.getSoundManager().removeListener(ear);
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
        }
        return true;
    }
}
