package dev.wildercord.folk;

import dev.wildercord.content.SacredPigQuest;
import dev.wildercord.wildlife.RidgebackStag;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static java.lang.Math.*;

/** The willing visitor does the walking. Its neighbour is free to
 * leave, eat, tend its young or answer a keeper at any time. */
enum BarnVisit {
    CATTLE("brushed_necks",46), EQUINE("shared_a_scratch",63), SHEEP("grazed_together",50),
    PIG("rooted_together",43), CHICKEN("scratched_together",34), GOAT("watched_the_gate",48);
    private final String memory;
    final int duration;
    BarnVisit(String memory,int duration){this.memory=memory;this.duration=duration;}
    static BarnVisit of(Mob m){
        var type=m.getType();
        if(type==EntityTypes.COW || type==EntityTypes.MOOSHROOM)return CATTLE;
        if(type==EntityTypes.HORSE || type==EntityTypes.DONKEY || type==EntityTypes.MULE
                || m instanceof RidgebackStag)return EQUINE;
        if(type==EntityTypes.SHEEP)return SHEEP;
        if(type==EntityTypes.PIG && !m.entityTags().contains(SacredPigQuest.PIG_TAG))return PIG;
        if(type==EntityTypes.CHICKEN)return CHICKEN;
        if(type==EntityTypes.GOAT)return GOAT;
        return null;
    }
    static double preference(LifeHistory.Tie bond){
        return min(29,(bond.affection()+bond.familiarity()+bond.trust())*.81)
                -max(0,bond.resentment()+bond.fear())*1.21;
    }
    static boolean interested(int company,int energy,LifeHistory.Tie bond,long last,long now){
        if(energy<20 || bond.fear()>max(5,bond.trust()) || bond.resentment()>12)return false;
        if(last>=0 && now-last<4200)return false;
        return company+min(22,bond.affection())+min(9,bond.familiarity())>=40;
    }
    boolean available(Mob a,Mob b){
        return b!=null && !a.isBaby() && !b.isBaby() && a.getType()==b.getType()
            && !AnimalDay.busy(b) && b.onGround() && !b.isInWater() && a.onGround() && !a.isInWater()
            && of(b)==this;
    }
    boolean visit(Mob a,Mob b,FamiliarGround home){
        if(!available(a,b) || !b.hasLineOfSight(a))return false;
        UUID neighbour=Life.identity(b);
        var bond=Life.toward(a,neighbour);
        var previous=Life.history(a).last(neighbour,SHARED);
        return interested(Life.trait(a,SOCIABILITY),home.energy(),bond,
                previous==null?-1:previous.when(),a.level().getGameTime());
    }
    double distance(Mob a,Mob b){
        double shoulder=.5*(a.getBbWidth()+b.getBbWidth());
        return shoulder+switch(this){
            case CATTLE,EQUINE->.44;
            case CHICKEN->.97;
            default->.72;
        };
    }
    private boolean findsFood(ServerLevel l,Mob a){
        if(this==SHEEP)return Pasture.allowed(l,a,a.blockPosition(),AnimalDay.Action.FORAGE);
        if(this!=PIG && this!=CHICKEN)return false;
        if(!Pasture.dry(l,a.blockPosition(),a))return false;
        var floor=l.getBlockState(a.blockPosition().below());
        return floor.is(Blocks.GRASS_BLOCK) || floor.is(Blocks.DIRT) || floor.is(Blocks.MOSS_BLOCK);
    }
    void beside(ServerLevel l,Mob a,Mob b,long elapsed){
        double beat=(elapsed+(Temperament.seed(Life.identity(a))&31))*.19;
        var eyes=a.getLookControl();
        if(this==CATTLE || this==EQUINE){
            var side=b.getLookAngle().multiply(1,0,1).normalize().scale(.28*cos(beat));
            var mark=b.position().add(side).add(0,b.getEyeHeight()*(.72+.17*sin(beat)),0);
            eyes.setLookAt(mark.x,mark.y,mark.z,28,31);
        }else if(this==GOAT){
            var away=a.position().subtract(b.position()).multiply(1,0,1).normalize().yRot((float)(.76*sin(beat*.4)));
            eyes.setLookAt(a.getX()+away.x*5,a.getEyeY()+.6*cos(beat),a.getZ()+away.z*5,16,16);
        }else if(findsFood(l,a)){
            double dip=sin(beat*(this==CHICKEN?3.1:this==PIG?1.42:.85));
            var head=a.getLookAngle().multiply(1,0,1).normalize()
                    .yRot((float)(this==PIG?.44*cos(beat):.08)).scale(a.getBbWidth()*.68+.17);
            double up=this==CHICKEN?.27+.26*dip:.12+.11*dip;
            eyes.setLookAt(a.getX()+head.x,a.getY()+up,a.getZ()+head.z,22,this==CHICKEN?42:24);
            if(elapsed%17==7 && this!=SHEEP){
                var floor=l.getBlockState(a.blockPosition().below());
                l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,floor),a.getX()+head.x,
                    a.getY()+.08,a.getZ()+head.z,2,.09,.02,.09,.046);
            }
        }
    }
    void finish(ServerLevel l,Mob a,Mob b){
        if(!available(a,b) || !b.hasLineOfSight(a) || a.distanceTo(b)>distance(a,b)+.69)return;
        var past=Life.history(a).last(Life.identity(b),SHARED);
        if(past!=null && l.getGameTime()-past.when()<4200)return;
        boolean fed=findsFood(l,a);
        String moment=!fed && (this==PIG || this==SHEEP || this==CHICKEN)?"stood_together":memory;
        Life.remember(a,b,SHARED,moment);
        Life.remember(b,a,SHARED,moment);
        if(fed)Everyday.keep(a,Everyday.ground(a).refresh(FamiliarGround.here(a),AnimalDay.Action.FORAGE,LifeHistory.NONE));
    }
}
