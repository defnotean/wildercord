package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.world.hollowbell.Peal;
import dev.wildercord.world.kilnwidow.Firing;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.ShrineSound.Part.*;

/** The first sound of each phrase belongs to the mechanism taking
 * its weight. Subsequent sounds follow the released pose or the real
 * frozen mark. None choose targets or participate in damage. */
public enum ShrineSound {
    BELL("hollow_bell",.94F,4.1F,"fall","matter_chime",Map.ofEntries(
        row("toll",v(YOKE,"frame",.92F),
            v(BRONZE,"toll",.89F),v(RIGHT_LOW,"rim",.97F)),
        row("clapper",v(LEFT_HIGH,"chain",1.08F),
            mark("knock",.91F),mark("rim",1.12F)),
        row("chord",v(RIGHT_HIGH,"chain",.84F),
            v(LEFT_LOW,"rim",.93F),v(RIGHT_HIGH,"knock",1.17F)),
        row("canon",v(LEFT_LOW,"chain",1.16F),
            mark("knock",.95F),mark("toll",1.09F),mark("rim",1.21F)),
        row("vesper_tongue",v(TONGUE,"frame",1.06F),
            v(TONGUE,"knock",.83F),v(RIGHT_LOW,"rim",1.05F)),
        row("closing_service",v(YOKE,"frame",.81F),
            v(BRONZE,"toll",.86F),v(TONGUE,"knock",.86F),v(BRONZE,"toll",1.03F)),
        row("octaves",v(RIGHT_LOW,"chain",.93F),
            v(BRONZE,"toll",.97F),v(LEFT_HIGH,"rim",1.23F),v(TONGUE,"knock",.84F)),
        row("answering_clapper",v(TONGUE,"frame",1.15F),
            mark("toll",1.08F),mark("rim",1.15F),mark("knock",.93F)),
        row("antiphon",v(LEFT_HIGH,"chain",.97F),
            v(RIGHT_LOW,"knock",1.11F),v(LEFT_HIGH,"rim",1.16F),v(RIGHT_HIGH,"toll",1.2F)),
        row("double_canon",v(RIGHT_HIGH,"chain",1.13F),
            mark("rim",1.14F),mark("knock",1.08F),mark("toll",1.02F),mark("rim",1.22F)),
        row("midnight_bell",v(YOKE,"frame",1.13F),
            v(LEFT_LOW,"rim",1.04F),v(TONGUE,"knock",.89F),v(RIGHT_HIGH,"toll",1.17F)),
        row("the_last_stroke",v(LEFT_LOW,"chain",.78F),
            v(BRONZE,"toll",.94F),v(LEFT_HIGH,"rim",1.14F),v(TONGUE,"knock",.81F),mark("rim",1.19F)))),
    WIDOW("kiln_widow",1.01F,3.27F,"out","matter_shard",Map.ofEntries(
        row("feed_the_flue",v(GATE,"draw",.91F),
            v(RIGHT_FLUE,"blast",.97F),v(LEFT_FLUE,"blast",1.12F)),
        row("molten_glaze",v(LID,"draw",1.02F),
            mark("slag",.93F),mark("sherd",1.09F)),
        row("turning_flue",v(LEFT_FLUE,"draw",1.14F),
            v(LEFT_FLUE,"blast",1.06F),v(RIGHT_FLUE,"blast",.88F)),
        row("potters_tongs",v(LEFT_SIDE,"claw",.8F),
            v(RIGHT_FRONT,"claw",1.1F),v(LEFT_BACK,"claw",.96F),v(GATE,"sherd",.85F)),
        row("broken_china",v(LEFT_BACK,"claw",.91F),
            v(LID,"sherd",1.1F),v(RIGHT_FLUE,"slag",1.15F)),
        row("boil_over",v(GATE,"draw",.82F),
            v(GATE,"slag",.89F),v(LEFT_FLUE,"blast",.92F),mark("slag",1.13F)),
        row("cross_draft",v(LEFT_FLUE,"draw",1.04F),
            v(LEFT_FLUE,"blast",1.12F),v(RIGHT_FLUE,"blast",.92F),v(GATE,"blast",1.18F)),
        row("runoff",v(RIGHT_FLUE,"draw",1.15F),
            mark("slag",1.12F),mark("slag",.91F),mark("sherd",1.16F)),
        row("down_draught",v(RIGHT_SIDE,"claw",.96F),
            v(RIGHT_FLUE,"blast",1.1F),v(LEFT_FLUE,"blast",.92F),v(GATE,"blast",.83F)),
        row("scissor_kiln",v(RIGHT_BACK,"claw",.82F),
            v(LEFT_FLUE,"blast",1.11F),v(RIGHT_FRONT,"claw",.89F),v(LEFT_FRONT,"claw",1.18F)),
        row("porcelain_rain",v(LID,"draw",1.17F),
            mark("sherd",.89F),mark("sherd",1.04F),mark("sherd",1.17F),mark("slag",.97F)),
        row("final_firing",v(GATE,"draw",.95F),
            v(RIGHT_FLUE,"blast",.94F),v(GATE,"slag",.87F),v(LEFT_FLUE,"slag",1.09F),v(LID,"sherd",1.16F))));

    /** Local model pixels measured from each moving pivot. The chimes
     * hang at four different heights. Follow the cap of each casting,
     * the final iron toe and the open top of each chimney. */
    enum Part {
        YOKE("bell",0,0,0), TONGUE("bell",0,-29.04F,0), BRONZE("bell",0,-29.07F,-16.18F),
        LEFT_LOW("chime_left0",0,-15.71F,0), LEFT_HIGH("chime_left1",0,-16.75F,0),
        RIGHT_LOW("chime_right0",0,-19.75F,0), RIGHT_HIGH("chime_right1",0,-14.49F,0),
        GATE("gate",0,-5.22F,-1.96F), LID("lid",0,1.145F,-15.825F),
        LEFT_FLUE("flue_left",-4.5F,17.4F,.27F), RIGHT_FLUE("flue_right",4.5F,17.4F,.27F),
        LEFT_FRONT("iron_foot_left",1.86F,-10.208F,-1.789F), RIGHT_FRONT("iron_foot_right",-1.86F,-10.208F,-1.789F),
        LEFT_SIDE("iron_flank_left",-.338F,-11.17F,.765F), RIGHT_SIDE("iron_flank_right",.338F,-11.17F,.765F),
        LEFT_BACK("iron_heel_left",1.255F,-9.22F,1.557F), RIGHT_BACK("iron_heel_right",-1.255F,-9.22F,1.557F);

        final String joint;
        final float x,y,z;
        Part(String joint,float x,float y,float z){
            this.joint=joint;
            this.x=x;
            this.y=y;
            this.z=z;
        }
    }

    record Note(Part part,String role,float rate){}
    private static Note v(Part part,String role,float rate){return new Note(part,role,rate);}
    private static Note mark(String role,float rate){return new Note(null,role,rate);}
    private static Map.Entry<String,List<Note>> row(String form,Note... notes){
        return Map.entry(form,List.of(notes));
    }

    final String model,death,hurt;
    final float size,idle;
    final Map<String,List<Note>> rows;
    private volatile CreatureLandmarks rig;

    ShrineSound(String model,float size,float idle,String ending,String hurt,Map<String,List<Note>> rows){
        this.model=model;
        this.size=size;
        this.idle=idle;
        this.rows=rows;
        this.death=model+"_"+ending;
        this.hurt=hurt;
    }

    EncounterPattern form(int move,boolean phase){
        return this==BELL?Peal.of(move,phase):Firing.of(move,phase);
    }

    Note note(EncounterPattern form,int index){
        var notes=rows.get(form.clip());
        return notes!=null && index>=-1 && index+1<notes.size()?notes.get(index+1):null;
    }

    String key(Note note){return model+"_"+note.role;}

    public synchronized boolean prepare(){
        if(rig==null){
            var manifest=new LinkedHashMap<String,List<String>>();
            for(int move=1;move<=6;move++)for(boolean phase:List.of(false,true)){
                var form=form(move,phase);
                if(form==null)continue;
                for(int i=-1;i<form.beats().size();i++){
                    var note=note(form,i);
                    if(note==null || note.part==null)continue;
                    String clip=i<0?"idle":form.clip(form.contact(i));
                    var joints=manifest.computeIfAbsent(clip,k->new ArrayList<>());
                    if(!joints.contains(note.part.joint))joints.add(note.part.joint);
                }
            }
            rig=new CreatureLandmarks(model,size,idle,manifest);
        }
        return rig.ready();
    }

    /** Use the released cue, never the pending warning. In the second
     * phase several new marks have already moved by the time we hear
     * the old one. A returning ring must sound outside its safe eye. */
    static Vec3 atMark(StrikeCue cue){
        var sector=cue.field().areas().getFirst();
        double h=sector.height()==StrikeField.Height.HIGH?1.58:.17;
        if(sector instanceof StrikeField.Band band){
            double r=band.inner()>0?band.inner()+.21*(band.outer()-band.inner()):0;
            return cue.point(band.x(),band.z()+r,h);
        }
        if(sector instanceof StrikeField.Lane lane){
            double t=.46;
            return cue.point(lane.x()+t*(lane.endX()-lane.x()),lane.z()+t*(lane.endZ()-lane.z()),h);
        }
        return cue.origin().add(0,h,0);
    }

    Vec3 source(Note note,Vec3 base,float aim,int ticks,EncounterPattern form,int i,StrikeCue cue){
        if(note.part==null)return cue==null?base.add(0,1,0):atMark(cue);
        if(rig==null)prepare();
        String clip=i<0?"idle":form.clip(form.contact(i));
        float seconds=i<0?rig.idle(ticks):form.clipTime(form.contact(i));
        var p=note.part;
        // The renderer locks yaw to the announced bearing, even on
        // retarget. The AI's later body rotation is not the rig's yaw.
        float yaw=-(float)Math.toDegrees(aim);
        var at=base.add(rig.point(clip,p.joint,seconds,yaw,p.x,p.y,p.z));
        return at.y<base.y+.09?new Vec3(at.x,base.y+.09,at.z):at;
    }

    private static float voice(Mob owner){
        return 1+((owner.getUUID().hashCode()&31)-15.5F)*.002F;
    }

    public void open(ServerLevel level,Mob owner,float aim,EncounterPattern form){
        var note=note(form,-1);
        if(note==null)return;
        var at=source(note,owner.position(),aim,owner.tickCount,form,-1,null);
        EncounterHearing.play(level,owner,at,key(note),1.08F,voice(owner)*note.rate);
    }

    public void release(ServerLevel level,Mob owner,float aim,EncounterPattern form,EncounterExchange.Contact contact){
        var note=note(form,contact.index());
        if(note==null)return;
        var at=source(note,owner.position(),aim,owner.tickCount,form,contact.index(),contact.cue());
        float force=(float)Math.min(1,contact.beat().share());
        EncounterHearing.play(level,owner,at,key(note),.79F+.31F*force,voice(owner)*note.rate);
    }

    /** One response per stroke, only for an actual admitted victim.
     * Throwing an empty field never produces armour or body contact. */
    public void received(ServerLevel level,Mob owner,LivingEntity target,EncounterExchange.Contact contact){
        float force=(float)Math.min(1,contact.beat().share());
        EncounterHearing.play(level,owner,target.getBoundingBox().getCenter(),
            target.getArmorValue()>=8?"yard_plates":"yard_check",.31F+.27F*force,1.08F-.19F*force);
    }

    public void react(ServerLevel level,Mob owner,boolean end){
        EncounterHearing.play(level,owner,owner.getBoundingBox().getCenter(),
            end?death:hurt,end?1.12F:.46F,voice(owner)*(end?1:.86F));
    }
}
