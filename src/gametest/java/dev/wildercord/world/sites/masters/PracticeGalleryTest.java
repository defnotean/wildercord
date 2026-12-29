package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.DiscipleForm;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import static dev.wildercord.aura.world.SectCast.*;

/** Real limbs and material transitions. Time shots to the same beat on
 * all sixteen pupils. The camera is a spectator and cannot drive a hit. */
public final class PracticeGalleryTest extends BuildingGallery {
    private final List<SectMember> rows=new ArrayList<>();
    @Override protected int fieldOfView(){return 44;}
    @Override protected int delay(boolean first){return first?54:10;}

    @Override protected void record(){
        square("apprentice",46);
        time(6480);
        server(()->{
            for(int i=0;i<16;i++)rows.add(student("ember",SectCast.at(i),i*5-38,0));
        });
        view("class",0,3.61,12,0,1,0);
        for(var who:List.of(NOVICE,COPYIST,INTERMEDIATE,INNER)){
            int x=who.ordinal()*5-38;
            view(who.rig()+"_steel",x-1.24,1.56,4.6,x+.3,1.53,0);
        }
        time(2600);
        client.waitTicks(17);
        for(int i=0;i<16;i++)strike(rows.get(i),i*5-38,0,"_",0);
        client.runOnClient(mc->{
            var m=(SectMember)mc.level.getEntity(rows.get(15).getId());
            check(m!=null && m.strength()==57,"senior strength");
        });
        time(6500);
        client.waitTicks(12);
        for(int j=0;j<4;j++){
            int added=new int[]{0,7,17,35}[j];
            server(()->{
                var m=rows.getFirst();
                int n=9+added;
                while(m.life().strength()<n)m.life().lesson(level.getGameTime());
                m.updateFitness();
            });
            view("progress"+j,-38.84,1.54,4.68,-37.7,1.5,0);
            int stage=j;
            client.runOnClient(mc->{
                var m=(SectMember)mc.level.getEntity(rows.getFirst().getId());
                check(m!=null && DiscipleForm.of(NOVICE).grade(m.strength())==stage,"steel on client "+stage);
            });
        }
        time(2600);
        client.waitTicks(19);
        for(int i=0;i<16;i++){
            var person=rows.get(i);
            server(()->{
                person.life().improve(1000,level.getGameTime());
                person.life().improve(1000,level.getGameTime());
                person.life().improve(1000,level.getGameTime());
                person.life().feed(20,level.getGameTime());
                person.updateFitness();
            });
            strike(person,i*5-38,0,"_senior_",0);
        }
        server(()->{
            for(var person:rows)person.discard();
            rows.clear();
            for(int i=0;i<16;i++){
                var m=student(MastersRules.schoolId(i),INNER,i*5-38,0);
                m.life().improve(1000,level.getGameTime());
                m.life().improve(1000,level.getGameTime());
                m.updateFitness();
                rows.add(m);
            }
        });
        client.waitTicks(18);
        for(int i=0;i<16;i++)strike(rows.get(i),i*5-38,0,"_"+MastersRules.schoolId(i)+"_",0);
        System.out.println("PRACTICE 16 personal forms at two levels, 16 schools, synced blades at four grades");
    }

    private void strike(SectMember m,int x,int z,String prefix,int cut){
        String id=prefix+m.person().rig();
        view("open"+id,x+1.49,1.48,z+5.14,x,.99,z);
        // A promotion changes rate on the next return to guard. Keep
        // the screenshot on the actual visible beat, including late joins.
        client.waitFor(mc->{
            if(!(mc.level.getEntity(m.getId()) instanceof SectMember actor)
                    || actor.action()!=SectMember.WORK)return false;
            var form=DiscipleForm.of(actor.person());
            var target=form.sample(mc.level.getGameTime(),0,actor.strength(),actor.power());
            var visible=actor.practice(0);
            return visible.accent()>=0 && visible.grade()==target.grade()
                    && Math.abs(visible.force()-target.force())<.002;
        },260);
        long delay=client.computeOnClient(mc->{
            var actor=(SectMember)mc.level.getEntity(m.getId());
            check(actor!=null && actor.action()==SectMember.WORK,"on mark "+id);
            var form=DiscipleForm.of(actor.person());
            var s=actor.practice(0);
            float delta=s.duration()*(form.hit(cut)-s.phase());
            return Math.round(delta<0?delta+s.duration():delta);
        });
        if(delay>0)client.waitTicks((int)delay);
        client.takeScreenshot(TestScreenshotOptions.of("build_apprentice_cut"+id).disableCounterPrefix());
    }

    private SectMember student(String school,SectCast who,int x,int z){
        BlockPos point=BlockPos.containing(pos(x,0,z));
        var m=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
        check(m!=null,"create");
        m.assign(school,who.rank,who.ordinal(),who.nameIn(11),0,point,point,point,point);
        check(level.addFreshEntity(m),"add");
        return m;
    }
}
