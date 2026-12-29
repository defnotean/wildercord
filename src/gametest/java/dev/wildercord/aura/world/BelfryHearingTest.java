package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.BelfrySound.Note;
import static dev.wildercord.aura.world.BellWardenRules.*;

/** No combat or sound bypass. Commit a real attack, position the
 * challenger on each advertised field, observe the actual server damage
 * and require the corresponding live channels at the spectator's ear. */
public final class BelfryHearingTest extends CombatGallery {
    private record Expected(int age,String key,Vec3 point) {}
    private final List<Expected> expected=new ArrayList<>();
    private final HashSet<String> relevant=new HashSet<>(List.of("matter_breath","yard_check",
        "minecraft:block.chain.hit","minecraft:block.anvil.land","minecraft:entity.zombie.attack_iron_door"));
    private DrownedBellWarden warden;
    private EncounterPattern form;
    private StrikeCue field;
    private int move,index,hits,misses,image;
    private boolean damage,interrupt;
    private float health;
    private long start;
    private volatile boolean done;
    private volatile String scene;

    @Override protected void record(){
        for(var note:Note.values())relevant.add(note.key);
        server(()->camera(-3.4,2.7,7.4,0,1.86,2.0));
        client.waitTicks(8);
        shot("bell_hearing");
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            for(boolean split:List.of(false,true))for(int id:List.of(SWING,HAMMER,LASH,PEAL)){
                listen(watch,film,id,split,true);
                listen(watch,film,id,split,false);
            }
            check(hits==22 && misses==22,"incomplete receipt "+hits+" "+misses);
            float open=hear(watch,0),thin=hear(watch,1),wall=hear(watch,2),floor=hear(watch,3);
            check(open>thin && thin>wall && wall>floor && floor>0,"room gain "+
                open+" "+thin+" "+wall+" "+floor);
            System.out.println("BELFRY HEARD "+hits+" hits "+misses+" misses, four cancelled hammers. "+
                "Open "+open+" panel "+thin+" wall "+wall+" floor "+floor);
        }
    }

    private void enter(int id,boolean split,boolean receive,boolean cancel){
        expected.clear();
        index=0;
        start=level.getGameTime();
        move=id;
        damage=receive;
        interrupt=cancel;
        done=false;
        form=Belfry.of(id,split);
        scene=form.clip()+" "+split+" "+receive;
        challenger(origin.add(0,0,4));
        health=target.getHealth();
        actor=warden=Guardians.BELL_WARDEN.create(level,EntitySpawnReason.COMMAND);
        warden.bind(center,0,BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19)));
        warden.setCracked(split);
        warden.snapTo(origin.x,origin.y,origin.z,0,0);
        warden.setYHeadRot(0);
        warden.setYBodyRot(0);
        check(level.addFreshEntity(warden),"spawn");
        warden.setTarget(target);
        warden.begin(level,move,target,false);
        check(warden.move()==move,"wrong opening");
        var opening=BelfrySound.note(move,-1);
        expected.add(new Expected(0,opening.key,origin.add(BelfrySound.offset(opening.part,"idle",0,0))));
        if(!cancel)place();
    }

    private void place(){
        var beat=form.beats().get(index);
        var at=beat.anchor()==EncounterPattern.Anchor.FOOT?warden.position():origin;
        field=new StrikeCue(at,new Vec3(0,0,1),beat.field());
        // Stand near the tested ring, in line of sight, with our whole
        // centre clear of the edge. Do not manipulate damage admission.
        Vec3 destination=null;
        double best=Double.POSITIVE_INFINITY;
        for(int x=-12;x<=12;x++)for(int z=-6;z<=20;z++){
            var p=origin.add(x*.5,0,z*.5);
            double cost=p.distanceToSqr(origin.add(0,0,4))+.25*p.distanceToSqr(target.position());
            if(cost>=best || p.distanceToSqr(warden.position())<5.6 ||
                p.distanceToSqr(origin.add(-3.4,3.5,7.4))>77)continue;
            var d=p.subtract(at);
            boolean ok=true;
            for(double dx:new double[]{-.16,.16})for(double dz:new double[]{-.16,.16})
                if(field.field().hits(-d.x+dx,d.z+dz,0,false)!=damage)ok=false;
            if(ok){destination=p;best=cost;}
        }
        check(destination!=null,scene+" no station "+index);
        moveTarget(destination);
        check(field.hits(target)==damage,scene+" wrong station "+index);
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int id,boolean split,boolean receive){
        watch.clear();
        server(()->enter(id,split,receive,false));
        for(int i=0;i<185 && !done;i++){
            client.waitTicks(1);
            client.runOnClient(mc->{
                watch.poll(mc);
                if(film.enabled())film.render(mc,String.format(Locale.ROOT,"bell_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(()->done,5);
        server(this::clear);
        client.waitTicks(3);
        var requests=watch.requested().stream().filter(relevant::contains).toList();
        var observed=watch.active().stream().filter(c->relevant.contains(c.key())).toList();
        check(requests.equals(expected.stream().map(Expected::key).toList()),
            scene+" repeated or missing "+requests+" expected "+expected);
        check(observed.size()==expected.size(),scene+" inactive "+observed+" expected "+expected);
        for(int i=0;i<expected.size();i++){
            var a=expected.get(i);
            var b=observed.get(i);
            check(a.key.equals(b.key()) && a.point.distanceTo(b.source())<.224,scene+" "+a+" heard "+b);
            System.out.println("BELFRY MATCH "+scene+" "+a+" "+b);
        }
    }

    private void expect(int t,Note note,String clip,float seconds,StrikeCue cue){
        var point=BelfrySound.source(note.part,warden.position(),warden.yBodyRot,clip,seconds,cue);
        expected.add(new Expected(t,note.key,point));
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=(int)(level.getGameTime()-start);
        scene=form.clip()+" "+(damage?"contact":"escape")+" "+t;
        if(interrupt){
            check(target.getHealth()==health,"early contact");
            if(t>=4){done=true;clear();}
            return;
        }
        if(move==SWING && t==BelfrySound.swing(form))expect(t,Note.AIR,form.clip(t),form.clipTime(t),null);
        if(index<form.beats().size() && t==form.contact(index)){
            check((target.getHealth()<health)==damage,scene+" wrong damage "+health+" -> "+target.getHealth());
            expect(t,BelfrySound.note(move,index),form.clip(t),form.clipTime(t),field);
            if(damage){
                hits++;
                expected.add(new Expected(t,move==PEAL && index==0?"matter_breath":"yard_check",
                    target.getBoundingBox().getCenter()));
                check(target.getLastDamageSource().getEntity()==warden,scene+" damage source");
            }else misses++;
            health=target.getHealth();
            if(++index<form.beats().size())place();
        }else check(target.getHealth()==health,scene+" early damage");
        // A cracked Warden may issue a new action at recovery. Stop
        // listening to the old action two ticks after its final release.
        if(move==HAMMER ? t<form.duration():t<form.contact(form.beats().size()-1)+2)return;
        check(index==form.beats().size(),scene+" missing contacts");
        if(move==HAMMER){
            int stuck=t-form.duration();
            var sound=BelfrySound.effort(stuck);
            if(sound!=null)expect(t,sound,"stuck",stuck/20F,null);
            if(stuck<STUCK_TICKS){
                check(warden.move()==STUCK,scene+" clapper came free early");
                return;
            }
        }
        done=true;
        clear();
    }

    /** A cancelled warning through a shutter, masonry and an upstairs
     * floor. The server discards the attacker before the first blow. */
    private float hear(SoundCheck watch,int room){
        server(()->{
            for(int x=-4;x<=4;x++)for(int y=0;y<=5;y++){
                var partition=switch(room){
                    case 1->Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING,Direction.NORTH)
                        .setValue(TrapDoorBlock.OPEN,true);
                    case 2->Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                    default->Blocks.AIR.defaultBlockState();
                };
                level.setBlock(center.offset(x,y,-3),partition,2);
            }
            if(room==3){
                for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)
                    level.setBlock(center.offset(x,5,z),Blocks.OAK_SLAB.defaultBlockState(),2);
                camera(0,5.6,-3.5,0,3,1);
            }else camera(0,1.6,-5.3,0,2,1);
        });
        client.waitTicks(6);
        watch.clear();
        server(()->enter(HAMMER,false,false,true));
        for(int i=0;i<23;i++){
            client.waitTicks(1);
            client.runOnClient(watch::poll);
        }
        until(()->done,2);
        check(watch.requested().stream().filter(relevant::contains).toList().equals(List.of(Note.LIFT.key)),
            "continued after interrupted hammer "+room+" "+watch.requested());
        var heard=watch.active().stream().filter(c->Note.LIFT.key.equals(c.key())).toList();
        check(heard.size()==1,"lost warning "+room);
        return heard.getFirst().volume();
    }
}
