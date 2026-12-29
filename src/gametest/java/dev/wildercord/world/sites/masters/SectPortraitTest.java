package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectRole;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;

public final class SectPortraitTest extends BuildingGallery {
    private final List<SectMember> classList=new ArrayList<>();

    @Override protected int fieldOfView(){return 39;}
    @Override protected int delay(boolean initial){return initial?54:10;}

    @Override protected void record(){
        square("disciples",68);
        time(6400);
        server(()->{
            for(int x=-68;x<=68;x++)for(int y=0;y<=5;y++){
                level.setBlock(BlockPos.containing(pos(x,y,-6)),
                    net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ.defaultBlockState(),2);
            }
            for(var person:SectCast.ROLL){
                var apprentice=resident("ember",person.rank,person.ordinal()*6-60,0,person.ordinal());
                classList.add(apprentice);
            }
            for(int i=0;i<MastersRules.SCHOOLS;i++)
                resident(MastersRules.schoolId(i),SectRole.INTERMEDIATE,i*6-48,9,i);
        });
        view("assembly",-4,3,20,-4,1,0);
        client.runOnClient(mc->mc.options.fov().set(30));
        view("novice_study",-59.21,1.033,4.19,-60,1.014,0);
        view("novice_straight",-60,1.124,4.28,-60,1.015,0);
        view("novice_profile",-55.82,1.14,1.016,-60,1.009,0);
        view("novice_turn",-62.44,1.22,3.71,-60,1.016,0);
        view("novice_detail",-59.46,1.66,1.79,-60,1.596,0);
        for(int seat=1;seat<SectCast.ROLL.size();seat++){
            var person=SectCast.at(seat);
            double x=seat*6-60;
            double d=4.83*person.height;
            double y=(seat==12?15.77:18.06)*person.height/16;
            view(person.rig()+"_straight",x,1.061,d,x,y,0);
            view(person.rig()+"_angle",x+(seat>=12?-1.21:1.21),1.21,d,x,y,0);
            view(person.rig()+"_profile",x-4.84,1.49,1.02,x,y,0);
        }
        client.runOnClient(mc->mc.options.fov().set(fieldOfView()));
        for(var person:SectCast.ROLL){
            double x=person.ordinal()*6-60;
            face(person.rig(),x,0);
            view(person.rig()+"_back",x-2,1.44,-3.36,x,1.07,0);
        }
        server(()->{
            for(var m:classList){
                check(m.action()==SectMember.STILL,
                    "study period "+m.rank());
            }
            var user=level.getServer().getPlayerList().getPlayers().getFirst();
            user.setGameMode(GameType.CREATIVE);
            for(var m:classList){
                user.snapTo(m.getX(),m.getY(),m.getZ()+2,180,0);
                check(m.mobInteract(user,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction(),"conversation");
                check(m.action()==SectMember.BOW,"first bow");
            }
            user.setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(5);
        client.runOnClient(mc->{
            if(mc.gui.screen() instanceof dev.wildercord.client.ConversationScreen s)s.onClose();
        });
        for(int i=0;i<MastersRules.SCHOOLS;i+=4){
            double x=i*6-39;
            view("silks"+i,x,1.46,25,x,1.23,9);
        }
        time(2300);
        client.waitTicks(36);
        for(var person:SectCast.ROLL)face(person.rig()+"_work",person.ordinal()*6-60,0);
        for(int i=0;i<6;i++)view("wood"+i,-59.41,1.33,4.61,-60,1.05,0);
        for(int i=0;i<8;i++)view("form"+i,12.3,1.6,4.56,12,1.12,0);
        server(()->{
            for(var m:classList)check(m.action()==SectMember.WORK,"drill period "+m.rank());
        });
        time(16500);
        client.waitTicks(14);
        server(()->{
            for(var m:classList)check(m.action()==SectMember.REST,"vigil "+m.rank());
        });
        view("vigil",18,1.13,4.26,18,.85,0);
        System.out.println("SECT PORTRAITS twenty-one people, eight ranks, sixteen schools, three periods, bows");
    }

    private void face(String id,double x,double z){
        // Give tall hats and the working side of the pole room in frame.
        boolean cut=id.endsWith("_work");
        double bearing=id.startsWith("runner") || id.startsWith("instructor") || id.startsWith("intermediate")
                || id.startsWith("inner") || id.startsWith("elder") ? -.57 : .55;
        double step=cut ? 4.21 : 3.47;
        if (id.startsWith("angler") || id.startsWith("runner"))step+=.24;
        if(id.startsWith("elder") || id.startsWith("archivist") || id.startsWith("sweeper"))step+=.26;
        view(id,x+bearing,1.13,z+step,x,1.075,z);
    }

    private SectMember resident(String school,SectRole role,int x,int z,int seat){
        BlockPos point=BlockPos.containing(pos(x,0,z));
        var m=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
        check(m!=null,"create member");
        m.assign(school,role,seat,SectCast.at(seat).nameIn(14331),0,point,point,point,point);
        check(m.rank()==role && MastersRules.schoolId(m.school()).equals(school),"assignment");
        check(level.addFreshEntity(m),"add member");
        return m;
    }
}
