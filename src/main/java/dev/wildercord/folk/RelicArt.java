package dev.wildercord.folk;

import dev.wildercord.cast.Fx;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RelicBook.Family.*;
import static dev.wildercord.folk.RelicPress.*;
import static dev.wildercord.folk.RelicStudy.Cue;

/** Small private rehearsal marks. Keep other visitors' readings
 * separate even when they practise on adjacent pylons. */
final class RelicArt {
    private RelicArt(){}
    private static void grain(ServerPlayer p,Vec3 pos,int color,float scale){
        Fx.sendParticles(p.level(),p,new DustParticleOptions(color,scale),true,false,pos.x,pos.y,pos.z,1,0,0,0,0);
    }
    private static void loop(ServerPlayer p,Vec3 base,double t,double r,int color){
        for(int i=0;i<5;i++){
            double a=t+2*Math.PI*i/5;
            grain(p,base.add(Math.cos(a)*r,0,Math.sin(a)*r),color,.88F);
        }
    }
    private static void boot(ServerPlayer p,RelicStudy study,Vec3 pos){
        var foot=Vec3.atBottomCenterOf(study.pillar().below());
        var nose=foot.subtract(pos).normalize();
        if(study.step()==2)nose=nose.yRot(study.reverse?.49F:-.49F);
        var side=new Vec3(-nose.z,0,nose.x);
        var toe=pos.add(0,.09,0).add(nose.scale(.19));
        for(int i=-1;i<=1;i++)grain(p,toe.add(side.scale(i*.082)),0xfee488,.78F);
        grain(p,pos.add(0,.09,0),0xd890fc,.8F);
        for(int i:new int[]{1,-1})grain(p,pos.add(0,.09,0).subtract(nose.scale(.18)).add(side.scale(i*.052)),
                0xa860d7,.72F);
    }
    static void draw(ServerPlayer p,RelicStudy s,long now){
        long age=now-s.began;
        var goal=s.target();
        if(s.family==HANA){
            if(age%3!=0)return;
            var lip=goal.add(0,.4,0);
            if(s.breath() && now-s.cue()>=3 && age%9==0)p.sendOverlayMessage(text("press"));
            if(s.cue()>now){
                double tight=Math.min(1,(s.cue()-now)/35.);
                loop(p,lip,age*.11,.61+tight*.28,0xef8e34);
            }else{
                loop(p,lip.add(0,.39,0),age*.22,.74,s.breath()?0x66e4eb:0xfff3aa);
                Fx.sendParticles(p.level(),p,ParticleTypes.WHITE_SMOKE,false,false,
                    lip.x,lip.y+1.08,lip.z,3,.12,.08,.12,.014);
            }
            return;
        }
        if(age%6!=0)return;
        if(s.family==NIKO)boot(p,s,goal);
        else if(s.destination()<0)loop(p,goal.add(0,.11,0),age*.054,1.22,0xf5c676);
        else{
            loop(p,goal.add(0,1.64,0),age*.048,.82,0x81f0fa);
            for(int i=0;i<=s.step();i++)grain(p,goal.add(0,1.91+i*.44,0),0xffda72,1.35F);
        }
    }
    static void cue(ServerPlayer p,RelicStudy s,Cue state){
        var goal=s.target();
        switch(state){
            case BREATHE->{
                p.sendOverlayMessage(text("release"));
                Fx.sound(p.level(),goal,SoundEvents.COPPER_BULB_TURN_ON,.66F,1.33F);
            }
            case ANSWER->{
                p.sendOverlayMessage(text("hold",s.step(),s.length()));
                Fx.sound(p.level(),goal,SoundEvents.AMETHYST_BLOCK_CHIME,.34F,.74F+s.step()*.14F);
            }
            case STEP->{
                p.sendOverlayMessage(text("step",s.step()+1,s.length()));
                Fx.sound(p.level(),p.position(),SoundEvents.WOOL_STEP,.42F,.81F+s.step()*.07F);
            }
            case REST->p.sendOverlayMessage(text("bow",where(s.center)));
            case WRONG,TOUCH->p.sendOverlayMessage(s.destination()<0?text("bow",where(s.center)):
                text("next",where(RelicStudy.post(s.center,s.destination()))));
            default->{}
        }
    }
}
