package dev.wildercord.aura.world;

import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.sites.masters.SparringTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.FencingPass.Cue;

/** Watch a complete Dune lesson in real time. Check the channels actually
 * allocated near this ring, including the other pupil taking the initiative.
 * The second pair and the rest of the school remain audible throughout. */
public final class PairedHearingTest extends SparringTest {
    private static volatile PairedHearingTest observer;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var sample=observer;
            if(sample!=null && sample.level.getServer()==server && !sample.done && sample.failure==null){
                try{sample.tick();}
                catch(AssertionError | RuntimeException e){sample.failure=e;}
            }
        });
    }

    private record Note(int age,String key,Vec3 source,float pitch) {}
    private final List<Note> expected=new ArrayList<>();
    private volatile Throwable failure;
    private volatile boolean done;
    private volatile String scene;
    private int startScore,initial,contacts,replies,slides,misses,frames,strokes,lessons;
    private long start;
    private Vec3 middle;

    @Override protected String schoolName(){return "dune";}
    @Override protected int fieldOfView(){return 48;}

    private void tick(){
        var pupil=club[0];
        var other=club[1];
        long now=level.getGameTime();
        if(start==0){
            if(pupil.matchStart()==0 || now!=pupil.matchStart())return;
            start=pupil.matchStart();
            initial=pupil.sparring().contacts()-contacts;
            startScore=pupil.sparring().rounds();
            middle=Vec3.atBottomCenterOf(pupil.matchMark()).lerp(Vec3.atBottomCenterOf(other.matchMark()),.5);
        }
        pairs();
        if(pupil.matchStart()==0){
            check(pupil.sparring().rounds()==startScore+1,"lesson stopped "+pupil.sparring().lastStop());
            // A clean early answer can end a bout before the passing
            // step. Wait for a later exchange, never force a specific read.
            lessons++;
            if(misses==0 && lessons<4){
                start=0;
                scene=null;
                return;
            }
            check(misses>0 && contacts>0 && replies>0 && strokes>replies && slides>0,
                "incomplete Dune exchange "+misses+" "+contacts+" "+replies+" "+strokes+" "+slides);
            done=true;
            return;
        }
        check(start==pupil.matchStart(),"switched lessons");
        int age=(int)(now-start);
        var pass=pupil.sparring().observed(pupil);
        var lead=pass.leader()==pupil.seat()?pupil:other;
        var reply=lead==pupil?other:pupil;
        var motion=pass.sample(age);
        var key=pass.cue(age);
        scene="school "+start+" "+age+" "+lead.seat()+" "+lead.matchCode()+" "+
            (key==null?"between":key.cue());
        if(age==0)expected.add(new Note(0,"yard_grip",lead.position().add(0,lead.getBbHeight()*.65,0),0));
        var air=FenceSound.air(motion,lead.school(),reply.school());
        if(air!=null){
            var actor=motion.initiator()?lead:reply;
            if(actor==reply)replies++;
            strokes++;
            var blade=SwordMesh.practice(actor.school(),DiscipleForm.of(actor.person()).grade(actor.strength()));
            var pose=PracticeLane.frame(motion,actor==lead,actor.matchCode(),actor.person().height,blade,
                actor.sparring().ground(actor));
            var point=pose.transformPosition(blade.centerline(blade.reach()*.67F));
            var source=Vec3.atBottomCenterOf(actor.matchMark()).add(point.x,point.y,point.z);
            expected.add(new Note(age,air.cut().event,source,air.rate()));
            System.out.println("DUNE EDGE "+age+" pupil "+actor.seat()+" "+source+" intent "+
                motion.intentTime()+" "+motion.to().cue()+" "+air);
        }
        var sliding=FenceSound.sliding(pass,motion);
        if(sliding!=null){
            slides++;
            var p=motion.from().meet();
            var q=motion.to().meet();
            var a=SectSparring.world(lead.matchMark(),lead.matchCode(),p.x(),p.y(),p.z());
            var b=SectSparring.world(lead.matchMark(),lead.matchCode(),q.x(),q.y(),q.z());
            expected.add(new Note(age,sliding.event,a.lerp(b,motion.amount()),0));
        }
        if(key!=null && key.cue()==Cue.CROSS){
            contacts++;
            var mark=key.meet();
            var where=SectSparring.world(lead.matchMark(),lead.matchCode(),mark.x(),mark.y(),mark.z());
            expected.add(new Note(age,"contact",where,0));
        }
        if(key!=null && key.cue()==Cue.MISS)misses++;
        check(pupil.sparring().contacts()==initial+contacts,"scored an empty pass at "+age);
    }

    private static boolean impact(String key){
        return key.equals("yard_tap") || key.equals("yard_stop") || key.equals("yard_glance");
    }

    private void verifyChannels(List<SoundCheck.Cue> heard){
        int index=0,first=-1;
        for(var note:expected){
            boolean found=false;
            while(index<heard.size()){
                var channel=heard.get(index++);
                if("contact".equals(note.key)?!impact(channel.key()):!note.key.equals(channel.key()))continue;
                // Packet positions are truncated to eighths of a block.
                if(channel.source().distanceTo(note.source)>.222)continue;
                if(note.pitch>0)check(Math.abs(channel.pitch()-note.pitch)<.001,"wrong pupil's pace "+channel+" "+note);
                if(first<0)first=index-1;
                System.out.println("DUNE MATCH "+note+" "+channel);
                found=true;
                break;
            }
            check(found,"no active channel for "+note);
        }
        long strikes=heard.subList(first,heard.size()).stream().filter(c->impact(c.key()) &&
            c.source().subtract(middle).horizontalDistance()<1.6).count();
        check(strikes==contacts,"extra contact on miss or repeated bind "+strikes+" vs "+contacts);
        System.out.println("DUNE HEARD "+lessons+" lessons "+strokes+" strokes "+replies+" counter-side "+contacts+
            " contacts "+slides+" moving binds "+misses+" real passes");
    }

    @Override protected boolean followAtSpeed(){
        view("dune_set",14.27,3.78,3.75,20,3.54,5.45);
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            watch.clear();
            server(()->observer=this);
            try{
                for(int i=0;i<1480 && !done && failure==null;i++){
                    client.waitTicks(1);
                    client.runOnClient(mc->{
                        watch.poll(mc);
                        String shot=scene;
                        if(film.enabled() && shot!=null)
                            film.render(mc,String.format(Locale.ROOT,"dune_hearing_%04d",frames++),shot);
                    });
                    film.throttle();
                }
            }finally{server(()->observer=null);}
            if(failure!=null)throw new AssertionError("observing "+scene,failure);
            check(done,"no complete class "+scene);
            client.waitTicks(3);
            verifyChannels(watch.active());
        }
        return true;
    }
}
