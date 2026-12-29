package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.CottonDay.*;
import static java.lang.Math.*;

/** At closing time a dancer brings a sleeve back to the east window.
 * Esme leads the conversation only while she and Hua are both here.
 * Valo must leave the west counter and actually come down the street
 * to hear them. Missing him removes his lines, not the whole exchange. */
final class BehindTheCurtain {
    private BehindTheCurtain(){}
    private static final String SLEEVE="sleeve";
    static boolean company(SillFolk f){return f!=null && f.id()>=WEST && f.id()<=DANCER;}
    static @Nullable OathholdCitizen as(ServerLevel level,BlockPos center,int who){
        var p=SillFolk.get(who).post();
        var spot=center.offset(p.lx(),p.ly(),p.lz());
        for(var actor:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(spot).inflate(23,5,19),
            a->a.isAlive() && a.atSill()==SillFolk.get(who) && a.workplace().equals(spot)))return actor;
        return null;
    }
    private static @Nullable OathholdCitizen actor(ServerLevel level,BlockPos center,int role){
        var result=as(level,center,role);
        return result!=null && result.freeForWork() && result.hurtTime==0 && !result.isInvisible()?result:null;
    }
    static boolean step(OathholdCitizen a,SillFolk f){
        if(!company(f) || !(a.level() instanceof ServerLevel level))return false;
        var city=ThreadBook.city(a);
        long sky=level.getOverworldClockTime(),now=level.getGameTime();
        var d=ThreadBook.find(level,city);
        if(d==null){
            int time=floorMod(sky,24000);
            if(f.id()!=DANCER || time<8000 || time>=10800 || f.visiting(now)!=1 || f.visit(now)<6
                || f.visit(now)>61 || a.tickCount%4!=0 || !f.together(a,now))return false;
            var hua=actor(level,city,EAST);
            if(hua==null || hua.distanceToSqr(a)>9)return false;
            d=ThreadBook.write(level,CottonDay.start(city,sky,now));
        }
        var reached=d.resolve(sky,now);
        if(d!=reached)d=ThreadBook.write(level,reached);
        if(f.id()!=WEST && !d.knows(f.id()) && d.outcome()!=WORK && !d.visitor().equals(dev.wildercord.folk.LifeHistory.NONE)
            && (d.outcome()==BROKEN || d.outcome()==GRANTED || d.outcome()==PRIVATE || d.outcome()==CORRECTED)){
            var event=d.outcome()==BROKEN?(d.choice()==LIE?LIED:FORGOT):KEPT;
            var last=Life.history(a).last(d.visitor(),event);
            if(last==null || !last.subject().equals(SLEEVE))
                Life.remember(a,d.visitor(),event,SLEEVE,null,0);
            d=ThreadBook.write(level,d.tell(f.id()));
        }
        if(d.onStage(now)){
            a.atLamp(false);
            var east=SillFolk.get(EAST).post();
            BlockPos post=city.offset(east.lx(),east.ly(),east.lz());
            // Valo has to walk round the sill. He does not acquire
            // knowledge until his own entrance check below.
            if(f.id()==WEST){
                if(!outside(a,a.workplace(),.589) || !walk(a,post.offset(-1,0,2),.514,.218))return true;
                face(a,Vec3.atCenterOf(post).add(0,.87,1.618));
                return true;
            }
            if(f.id()==EAST){
                if(walk(a,post,.382,.414))face(a,Vec3.atCenterOf(post).add(-.216,.84,2.311));
                return true;
            }
            if(!walk(a,post.offset(0,0,3),.355,.119))return true;
            face(a,Vec3.atCenterOf(post).add(d.turn()==8 || d.turn()==10?-1.117:0,.914,
                d.turn()==8 || d.turn()==10?2:0));
            if(d.after()<=now)next(a,level,d,now);
            return true;
        }
        if(d.timeOff(sky)){
            if(f.id()==EAST){
                a.atLamp(false);
                var place=a.workplace().offset(2,0,-3);
                if(walk(a,place,.39,.495))face(a,Vec3.atCenterOf(a.workplace()).add(0,.8,0));
                return true;
            }
            if(f.id()==DANCER){
                a.atLamp(false);
                var p=SillFolk.get(EAST).post();
                var post=city.offset(p.lx(),p.ly(),p.lz());
                if(inside(a,post,.543)){
                    face(a,Vec3.atCenterOf(post).add(0,.79,2.178));
                    if(d.cover()==0){
                        var hua=actor(level,city,EAST);
                        if(hua!=null && hua.distanceToSqr(a)<46 && hua.distanceToSqr(Vec3.atBottomCenterOf(post))>2){
                            Life.remember(hua,a,COVERED,"east_window");
                            Life.remember(a,hua,SHARED,"east_window");
                            ThreadBook.write(level,d.relief(1));
                        }
                    }
                }
                return true;
            }
        }
        if(f.id()==WEST && !inside(a,a.workplace(),.565)){
            a.atLamp(false);return true;
        }
        if(f.id()==DANCER){
            var p=SillFolk.get(EAST).post();
            if(!outside(a,city.offset(p.lx(),p.ly(),p.lz()),.547)){
                a.atLamp(false);return true;
            }
        }
        if(f.id()!=WEST && d.cover()==1 && !d.timeOff(sky) && sky>=d.deadline())
            ThreadBook.write(level,d.relief(2));
        return false;
    }

    // Doors have a three-block threshold next to the low display.
    // Lead with the middle of the doorway on both the in and out legs
    // so the shortest vanilla path can't vault the merchandise.
    static boolean outside(OathholdCitizen a,BlockPos post,double speed){
        if(a.getZ()>post.getZ()+2.28)return true;
        if(a.getX()<post.getX()+2.41 && a.getZ()<post.getZ()+1.1)
            return walk(a,post.offset(3,0,0),speed,.427);
        return walk(a,post.offset(3,0,2),speed,.186);
    }
    static boolean inside(OathholdCitizen a,BlockPos post,double speed){
        if(a.getZ()>post.getZ()+1.024){
            if(a.getX()<post.getX()+2.33 || a.getX()>post.getX()+4.68){
                walk(a,post.offset(3,0,2),speed,.388);return false;
            }
            walk(a,post.offset(3,0,0),speed,.193);return false;
        }
        return walk(a,post,speed,.363);
    }

    static boolean walk(OathholdCitizen a,BlockPos to,double speed,double tolerance){
        var v=Vec3.atBottomCenterOf(to);
        if(a.position().distanceToSqr(v)<=tolerance*tolerance){
            a.getNavigation().stop();
            a.setZza(0);a.setXxa(0);
            return true;
        }
        if(!a.level().hasChunkAt(to))return false;
        var nav=a.getNavigation();
        // The coordinate overload is allowed to finish a full block
        // short. A counter needs the actual standing tile. Settle the
        // last fraction on dry, unobstructed ground without snapping.
        Vec3 delta=v.subtract(a.position());
        double r=delta.horizontalDistance();
        if(abs(delta.y)<.09 && r<1.82 && r>.002){
            double scale=min(1.,speed*.207/r);
            var foot=delta.scale(scale);
            if(StreetStep.paved(a.level(),a.getX()+foot.x*1.83,v.y,a.getZ()+foot.z*1.83) &&
                a.level().noCollision(a,a.getBoundingBox().move(foot))){
                nav.stop();
                a.setXxa(0);a.setZza(0);
                float turn=(float)toDegrees(atan2(-delta.x,delta.z));
                float yaw=Mth.rotLerp(.29F,a.getYRot(),turn);
                a.setYRot(yaw);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
                a.move(net.minecraft.world.entity.MoverType.SELF,foot);
                return false;
            }
        }
        if(a.tickCount%22==0 || nav.isDone() && a.tickCount%6==0){
            var path=nav.createPath(to,0);
            if(path!=null)nav.moveTo(path,speed);
        }
        return false;
    }
    static void face(OathholdCitizen a,Vec3 v){
        a.getNavigation().stop();
        a.setXxa(0);a.setZza(0);
        float to=(float)toDegrees(atan2(a.getX()-v.x,v.z-a.getZ()));
        float yaw=Mth.rotLerp(.318F,a.getYRot(),to);
        a.setYRot(yaw);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
        a.getLookControl().setLookAt(v.x,v.y,v.z,23,16);
    }
    private static void next(OathholdCitizen esme,ServerLevel level,CottonDay d,long now){
        int step=d.turn();
        if(step==WAIT){
            ThreadBook.write(level,d.advance(FINISHED,now,0));return;
        }
        var hua=actor(level,d.street(),EAST);
        if(hua==null || !hua.hasLineOfSight(esme) || hua.distanceToSqr(esme)>12){
            ThreadBook.write(level,d.advance(step,now,18));return;
        }
        var valo=actor(level,d.street(),WEST);
        if(valo!=null && (valo.distanceToSqr(esme)>21 || !valo.hasLineOfSight(esme) || !valo.hasLineOfSight(hua)))valo=null;
        String key=SCRIPT[step];
        var speaker=switch(role(key)){case EAST->hua;case WEST->valo;default->esme;};
        LivingEntity to=speaker==esme?hua:esme;
        if(speaker!=null){
            if(step==7 && valo!=null && Life.history(valo).last(esme.getUUID(),CONFIDENCE)==null){
                ThreadBook.write(level,d.advance(step+1,now,5));return;
            }
            if(step==5 && valo!=null)Life.remember(valo,esme.getUUID(),CONFIDENCE,"single_shoe",hua,0);
            if(step==3 || step==8){
                for(var p:level.players()){
                    if(!p.isAlive() || p.isSpectator() || p.distanceToSqr(hua)>36 || !p.hasLineOfSight(hua))continue;
                    Life.remember(p,hua,CONFIDENCE,SLEEVE);
                    if(p.distanceToSqr(esme)<36 && p.hasLineOfSight(esme))Life.remember(p,esme,CONFIDENCE,SLEEVE);
                }
            }
            if(step==4){
                Life.remember(hua,esme,CONFIDENCE,SLEEVE);
                Life.remember(esme,hua,CONFIDENCE,SLEEVE);
            }
            int gap=step==2 || step==7?12:step==6?4:7;
            int length=Utterance.begin(speaker,to,speaker==valo?hua:valo,
                key,step==3 || step==8?Utterance.QUIET:Utterance.STREET);
            if(length==0)length=52;
            ThreadBook.write(level,d.advance(step+1,now,length+(step+1==WAIT?239:gap)));
        }else ThreadBook.write(level,d.advance(step+1,now,4));
    }
}
