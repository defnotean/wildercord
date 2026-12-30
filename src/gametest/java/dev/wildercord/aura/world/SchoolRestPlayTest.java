package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import dev.wildercord.client.auraworld.SchoolRest;
import dev.wildercord.client.render.FolkPortrait;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import org.joml.Vector3f;

import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.SectDuty.*;

/** A staged daylight fitting in fresh chunks. Drive the ordinary synced
 * duty on the server. The client draws the NPCs with their own outfits.
 * This checks the poses, independently of who picks a task each day. */
public final class SchoolRestPlayTest extends BuildingGallery {
    private static final List<SectCast> ROW=List.of(SLEEPER,VOTARY,NOVICE,INNER,DANCER,ELDER,HERBALIST,READER,ARCHIVIST);
    private final EnumMap<SectCast,Integer> actors=new EnumMap<>(SectCast.class);

    @Override protected int fieldOfView(){return 39;}
    @Override protected int delay(boolean first){return first?49:9;}

    private int column(SectCast pupil){return 4*(ROW.indexOf(pupil)-4);}

    private void stand(){
        for(var pupil:ROW){
            var tile=BlockPos.containing(pos(column(pupil),0,0));
            var m=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
            check(m!=null,"no pupil "+pupil);
            m.setNoAi(true);
            String school=pupil==READER?"tide":pupil==DANCER?"gale":"ember";
            m.assign(school,pupil.rank,pupil.ordinal(),pupil.nameIn(141),0,tile,tile,tile,tile);
            m.attend(WATCH);
            check(level.addFreshEntity(m),"could not mount "+pupil);
            actors.put(pupil,m.getId());
        }
    }

    private void turn(SectDuty duty,SectCast subject){
        server(()->actors.forEach((who,id)->{
            var member=(SectMember)level.getEntity(id);
            member.attend(duty==STALK && !who.rank.sword()?WATCH:duty);
        }));
        int id=actors.get(subject);
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember m && m.duty()==duty,83);
    }

    private void mark(String picture,SectCast pupil,String clip){
        int id=actors.get(pupil);
        client.runOnClient(mc->{
            var m=(SectMember)mc.level.getEntity(id);
            check(m.person()==pupil && Math.abs(m.getY()-pos(column(pupil),0,0).y)<.025,"wrong pupil or floating "+pupil);
            var state=new LivingEntityRenderState();
            state.x=m.getX();
            state.y=m.getY();
            state.z=m.getZ();
            state.ageInTicks=m.tickCount;
            FolkPortrait.extract(m,state,0);
            check(clip.equals(SchoolRest.selected(m)),
                    "expected "+clip+" during "+picture+" got "+SchoolRest.selected(m)+" at "+
                    (m.level().getGameTime()-m.changed()));
            System.out.println("SCHOOL REST "+picture+" "+pupil+" "+m.duty()+" clip="+clip+" elapsed="+
                (m.level().getGameTime()-m.changed())+" at "+m.position());
        });
        client.takeScreenshot(TestScreenshotOptions.of("build_footing_"+picture).disableCounterPrefix());
    }

    private void angle(SectCast pupil,String label,double side,double height){
        int x=column(pupil);
        view(pupil.rig()+"_"+label,x+side,height+.21,Math.sqrt(3.39*3.39-side*side),x,height,0);
    }

    private void inspect(){
        client.runOnClient(mc->actors.forEach((pupil,id)->{
            var m=(SectMember)mc.level.getEntity(id);
            check(m.person()==pupil && m.duty()==VIGIL,"no vigil "+pupil);
            var state=new LivingEntityRenderState();
            state.x=m.getX();
            state.y=m.getY();
            state.z=m.getZ();
            FolkPortrait.extract(m,state,0);
            check(FolkPortrait.present(state),"not rendered "+pupil);
            check("vigil".equals(SchoolRest.selected(m)),"failed to settle "+pupil);
            String role=pupil.rig();
            var mesh=BedrockGeoRig.load(Wildercord.id("models/entity/folk/"+role+".geo.json"),
                Wildercord.id("animations/entity/folk/"+role+".animation.json"));
            String prefix="animation."+role+".";
            for(String side:List.of("left","right")){
                for(String pose:List.of("fold","sit")){
                    String after=pose.equals("fold")?"vigil":"doze";
                    for(float t:new float[]{0,.12F,.27F,.391F,.51F,.6F}){
                        var hip=joint(mesh,prefix,"leg_"+side,pose,t);
                        var knee=joint(mesh,prefix,"shin_"+side,pose,t);
                        var heel=joint(mesh,prefix,"foot_"+side,pose,t);
                        check(Math.abs(hip.distance(knee)-7.35)<.02 &&
                            Math.abs(knee.distance(heel)-5.73)<.02,"separated leg "+role+" "+pose+" "+t);
                        check(heel.y>1.1F && knee.y>1.08F,"underground joint "+role+" "+pose+" "+t);
                        if(t==.6F){
                            check(heel.distance(joint(mesh,prefix,"foot_"+side,after,0))<.022F,
                                "heel jumps on handoff "+role+" "+pose);
                            check(pose.equals("fold")?hip.y<8.5F && heel.z-knee.z>4.48F:
                                hip.y<7.6F && heel.z< -7.9F,"unseated "+role+" "+pose);
                        }
                    }
                }
                if(pupil.rank.sword()){
                    var boot=joint(mesh,prefix,"foot_"+side,"stalk",.31F);
                    check(Math.abs(boot.y-1.46F)<.01F,"hunt shoe "+role+" "+boot);
                }
            }
        }));
    }

    private static Vector3f joint(BedrockGeoRig model,String prefix,String name,String action,float seconds){
        return model.socket(name,prefix+"idle",.14F,prefix+action,seconds,1)
            .transformPosition(new Vector3f());
    }

    @Override protected void record(){
        square("footing",23);
        time(3130);
        server(this::stand);
        angle(INNER,"standing",1.37,1.03);
        turn(VIGIL,INNER);
        client.waitTicks(5);
        mark("fold",INNER,"fold");
        client.waitTicks(11);
        inspect();
        angle(INNER,"vigil",2.79,.73);
        angle(VOTARY,"vigil",1.85,.76);
        angle(ELDER,"vigil",-1.81,.77);
        angle(DANCER,"vigil",1.98,.77);
        turn(WATCH,DANCER);
        client.waitTicks(4);
        mark("rise",DANCER,"fold");
        angle(SLEEPER,"awake",1.71,1.02);
        turn(SNOOZE,SLEEPER);
        client.waitTicks(5);
        mark("sit",SLEEPER,"sit");
        client.waitTicks(10);
        angle(SLEEPER,"doze",2.93,.58);
        angle(HERBALIST,"doze",-.81,.57);
        angle(READER,"doze",1.74,.58);
        angle(ARCHIVIST,"doze",-2.231,.64);
        turn(WATCH,NOVICE);
        client.waitTicks(17);
        turn(STALK,NOVICE);
        angle(NOVICE,"stalk",2.41,.91);
        angle(INNER,"stalk",-1.27,.94);
    }
}
