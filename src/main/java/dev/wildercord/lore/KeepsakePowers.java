package dev.wildercord.lore;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.Aura;
import dev.wildercord.aura.arts.ArtKit;
import dev.wildercord.cast.Fx;
import dev.wildercord.party.Parties;
import dev.wildercord.player.Mana;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.effect.MobEffects.*;

/** A single short action from the owner's satchel. Never alters terrain.
 * Offensive uses check targets and visibility at the time of the cast. */
public final class KeepsakePowers {
    private static final AttachmentType<GlobalPos> SCHOOL=AttachmentRegistry.create(Wildercord.id("last_school"),
        b->b.persistent(GlobalPos.CODEC).copyOnDeath());
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Keepsake gift;
    private final Vec3 foot,forward,side;
    private final DustParticleOptions light;
    private int marks,hits;

    private KeepsakePowers(ServerPlayer actor,Keepsake item){
        player=actor;
        level=actor.level();
        gift=item;
        foot=actor.position().add(0,.13,0);
        forward=ArtKit.flat(actor);
        side=new Vec3(-forward.z,0,forward.x);
        light=new DustParticleOptions(item.rgb,1.15F);
    }

    static void init(){java.util.Objects.requireNonNull(SCHOOL);}

    public static void remember(ServerPlayer player,net.minecraft.core.BlockPos at){
        GlobalPos next=GlobalPos.of(player.level().dimension(),at.immutable());
        if(!next.equals(player.getAttached(SCHOOL)))player.setAttached(SCHOOL,next);
    }

    public static boolean release(ServerPlayer owner,Keepsake gift){
        if(!owner.isAlive() || owner.isSpectator() || !gift.earned(Postbag.record(owner)))return false;
        var use=new KeepsakePowers(owner,gift);
        if(!use.act())return false;
        use.sign();
        return true;
    }

    private static void buff(LivingEntity entity,Holder<MobEffect> effect,int seconds,int rank){
        entity.addEffect(new MobEffectInstance(effect,seconds*20,rank-1,false,false,true));
    }

    private void gain(Holder<MobEffect> effect,int seconds,int rank){buff(player,effect,seconds,rank);}
    private void focus(ServerPlayer p,int mana,int aura){
        Mana.restore(p,mana);
        Aura.gain(p,aura,"keepsake");
    }

    private void company(double r,Consumer<ServerPlayer> each){
        for(var friend:level.players()){
            if(!friend.isAlive() || friend.isSpectator() || friend.distanceToSqr(player)>r*r)continue;
            if(friend!=player && (!Parties.sameParty(player,friend) || !ArtKit.helpable(player,friend)))continue;
            each.accept(friend);
            dust(friend.position().add(0,1.6,0),5);
        }
    }

    private void animals(int points){
        for(var pet:level.getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(16),
                mob->mob.isAlive() && mob instanceof OwnableEntity own && own.getOwner()==player)){
            pet.heal(points);
            buff(pet,RESISTANCE,15,1);
            buff(pet,SPEED,15,2);
            dust(pet.position(),6);
        }
    }

    private boolean enemy(Mob mob){
        return mob instanceof Enemy && !(mob instanceof OwnableEntity pet && pet.getOwner()!=null)
            && ArtKit.harmable(player,mob);
    }

    /** Half-angle encoded as a dot threshold. A lunging or thrown art
     * cannot reach through a solid wall even when the victim glows. */
    private List<Mob> near(int radius,double cone,int count){
        var list=level.getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(radius),
                mob->mob.distanceToSqr(player)<=radius*radius && enemy(mob)
                    && (cone<=-1 || mob.position().subtract(foot).multiply(1,0,1).normalize().dot(forward)>=cone)
                    && player.hasLineOfSight(mob));
        var targets=new ArrayList<>(list);
        targets.sort(Comparator.comparingDouble(m->m.distanceToSqr(player)));
        return targets.subList(0,Math.min(count,targets.size()));
    }

    private boolean strike(int radius,double cone,int count,float damage,Consumer<Mob> action){
        var targets=near(radius,cone,count);
        if(targets.isEmpty()){
            player.sendOverlayMessage(Postbag.text("absent"));
            return false;
        }
        for(var m:targets){
            if(!m.isAlive() || !enemy(m))continue;
            if(damage>0 && !m.hurtServer(level,level.damageSources().indirectMagic(player,player),damage))continue;
            hits++;
            if(m.isAlive())action.accept(m);
            dust(m.position().add(0,m.getBbHeight()/2,0),8);
        }
        return true;
    }

    private void move(Mob mob,double force,double lift){
        if(ArtKit.boss(mob))return;
        Vec3 away=mob.position().subtract(foot).multiply(1,0,1).normalize().scale(force);
        mob.push(away.x,lift,away.z);
    }

    private void show(int radius,int seconds){
        // Scouting marks have no damage, movement, block or inventory effect.
        int left=24;
        for(var mob:level.getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(radius),
                m->m.distanceToSqr(player)<=radius*radius && enemy(m))){
            buff(mob,GLOWING,seconds,1);
            if(--left<=0)break;
        }
    }

    private void ward(){
        int left=16;
        for(var shot:level.getEntitiesOfClass(Projectile.class,player.getBoundingBox().inflate(8),
                p->p.getOwner() instanceof Mob m && enemy(m) && player.hasLineOfSight(p))){
            if(!(shot instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow)
                    && !(shot instanceof net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball))continue;
            dust(shot.position(),7);
            shot.discard();
            if(--left<=0)break;
        }
    }

    private boolean mend(){
        int repaired=0;
        for(ItemStack item:player.getInventory().getNonEquipmentItems()){
            if(!item.isDamaged())continue;
            int amount=Math.min(item.getDamageValue(),Math.min(24,48-repaired));
            item.setDamageValue(item.getDamageValue()-amount);
            repaired+=amount;
            if(repaired>=48)break;
        }
        if(repaired==0){
            player.sendOverlayMessage(Postbag.text("tools"));
            return false;
        }
        player.getInventory().setChanged();
        player.sendOverlayMessage(Postbag.text("mended",repaired));
        return true;
    }

    private boolean guide(){
        var school=player.getAttached(SCHOOL);
        if(school==null || !school.dimension().equals(level.dimension())){
            player.sendOverlayMessage(Postbag.text("nowhere"));
            return false;
        }
        Vec3 d=Vec3.atCenterOf(school.pos()).subtract(player.position());
        Vec3 line=d.multiply(1,0,1).normalize();
        for(int i=0;i<27;i++)dust(foot.add(line.scale(i*.44)).add(0,.9+.3*Math.sin(.24*i),0),1);
        player.sendOverlayMessage(Postbag.text("heading",school.pos().getX(),school.pos().getZ(),(int)d.length()));
        company(14,p->{buff(p,SPEED,33,3);buff(p,JUMP_BOOST,33,2);});
        return true;
    }

    private boolean act(){
        return switch(gift){
            case TORC -> strike(8,-1,8,8,m->{move(m,-.85,.1);ArtKit.slow(player,m,90,2);});
            case LANTERN -> {show(28,15);gain(NIGHT_VISION,48,1);player.removeEffect(DARKNESS);yield true;}
            case SPOOL -> strike(14,.52,5,6,m->{
                ArtKit.hold(player,m,45);
                buff(m,WEAKNESS,9,2);
                strand(foot.add(0,1,0),m.position().add(0,.8,0),8);
            });
            case ANTLERS -> {
                gain(STRENGTH,12,2);gain(SPEED,12,2);
                for(var m:near(5,.25,4)){move(m,1.35,.45);dust(m.position(),4);}
                yield true;
            }
            case FLUTE -> strike(12,.28,10,12,m->{ArtKit.slow(player,m,130,3);m.clearFire();});
            case COLLAR -> {
                animals(16);gain(SPEED,22,2);gain(REGENERATION,7,1);
                yield true;
            }
            case BELL -> {
                company(12,p->{buff(p,WATER_BREATHING,90,1);buff(p,NIGHT_VISION,80,1);});
                for(var m:near(10,-1,8))move(m,1.5,.4);
                yield true;
            }
            case KEY -> {gain(HASTE,24,2);show(16,9);player.removeEffect(MINING_FATIGUE);yield true;}
            case SKIFF -> {
                company(10,p->{buff(p,DOLPHINS_GRACE,30,1);buff(p,WATER_BREATHING,40,1);});
                yield true;
            }
            case DIVIDER -> {
                gain(SLOW_FALLING,23,1);gain(JUMP_BOOST,19,4);gain(NIGHT_VISION,35,1);
                yield true;
            }
            case FORKS -> {
                show(16,9);
                for(var mob:near(10,-1,8))buff(mob,WEAKNESS,10,2);
                gain(RESISTANCE,8,1);
                yield true;
            }
            case BELLOWS -> {
                company(12,p->{p.clearFire();buff(p,FIRE_RESISTANCE,50,1);buff(p,HASTE,18,2);});
                yield true;
            }
            case LEDGER -> {company(10,p->focus(p,90,45));gain(LUCK,45,2);yield true;}
            case CUP -> strike(10,.48,8,22,m->{if(!ArtKit.boss(m))m.igniteForSeconds(5);});
            case QUILL -> {
                player.setAirSupply(player.getMaxAirSupply());
                gain(CONDUIT_POWER,60,1);focus(player,60,20);
                yield true;
            }
            case RODS -> strike(16,.18,5,16,m->{
                strand(m.position(),m.position().add(0,4,0),10);
                ArtKit.slow(player,m,45,2);
            });
            case ECLIPSE -> strike(13,.72,1,42,m->{
                buff(m,GLOWING,6,1);
                strand(player.getEyePosition(),m.getEyePosition(),15);
            });
            case CANTEEN -> {
                company(12,p->{p.heal(8);buff(p,REGENERATION,10,1);p.removeEffect(POISON);});
                yield true;
            }
            case GAUNTLET -> strike(6,.05,6,27,m->{move(m,1.6,.55);if(!ArtKit.boss(m))m.igniteForSeconds(4);});
            case MASK -> {
                gain(INVISIBILITY,18,1);gain(SPEED,18,2);
                for(var mob:near(9,-1,6))if(!ArtKit.boss(mob) && mob.getTarget()==player)mob.setTarget(null);
                yield true;
            }
            case SHIELD -> {
                ward();company(12,p->{buff(p,RESISTANCE,10,2);buff(p,ABSORPTION,18,2);});
                yield true;
            }
            case HORN -> {
                company(16,p->{buff(p,CONDUIT_POWER,80,1);buff(p,DOLPHINS_GRACE,45,1);});
                for(var mob:near(12,-1,10))if(mob.isInWater())move(mob,1.6,.18);
                yield true;
            }
            case PAW -> strike(5,.25,3,18,m->{move(m,.5,.6);buff(m,WEAKNESS,6,1);});
            case WHORL -> strike(7,-1,7,10,m->{move(m,.72,.5);ArtKit.slow(player,m,80,2);});
            case PORCELAIN -> {player.removeEffect(POISON);player.removeEffect(WITHER);player.heal(7);yield true;}
            case MITT -> {player.getFoodData().eat(6,.7F);gain(ABSORPTION,30,1);yield true;}
            case FAN -> {ward();animals(10);gain(SLOW_FALLING,14,1);yield true;}
            case CRESCENT -> {gain(INVISIBILITY,13,1);gain(NIGHT_VISION,55,1);show(18,8);yield true;}
            case BOOT -> {
                gain(JUMP_BOOST,18,3);gain(RESISTANCE,12,1);
                for(var m:near(5,-1,6))move(m,.8,.55);
                yield true;
            }
            case SATCHEL -> false;
            case FIREFLIES -> {
                company(14,p->{buff(p,NIGHT_VISION,55,1);buff(p,REGENERATION,12,1);});
                animals(8);
                yield true;
            }
            case MILEPOST -> guide();

            case EMBER -> {
                gain(FIRE_RESISTANCE,35,1);player.clearFire();
                for(var m:near(7,.38,6)){
                    if(!ArtKit.boss(m))m.igniteForSeconds(7);
                    strand(foot,m.position().add(0,1,0),6);
                }
                yield true;
            }
            case RIME -> strike(12,.3,6,10,m->{
                ArtKit.hold(player,m,60);
                if(!ArtKit.boss(m))m.setTicksFrozen(Math.max(m.getTicksFrozen(),m.getTicksRequiredToFreeze()));
                frost(m.position());
            });
            case THUNDER -> {
                Vec3[] prev={player.getEyePosition()};
                yield strike(13,-.12,5,19,m->{
                    Vec3 end=m.getEyePosition(),bend=prev[0].lerp(end,.56).add(side.scale(.65)).add(0,.6,0);
                    strand(prev[0],bend,6);
                    strand(bend,end,6);
                    prev[0]=end;
                });
            }
            case GALE -> {
                step(1.18,.92);gain(SLOW_FALLING,11,1);gain(SPEED,8,2);
                yield true;
            }
            case STONE -> {
                gain(RESISTANCE,13,2);gain(ABSORPTION,30,3);
                for(var m:near(4,-1,5))move(m,.85,.15);
                yield true;
            }
            case VERDANT -> {
                company(15,p->{
                    p.removeEffect(WITHER);p.removeEffect(WEAKNESS);p.removeEffect(POISON);
                    p.removeEffect(SLOWNESS);p.removeEffect(HUNGER);
                    buff(p,REGENERATION,9,2);
                });
                yield true;
            }
            case HOLLOW -> {
                if(!strike(11,.20,6,13,m->{
                    move(m,-1.12,.2);
                    strand(m.getEyePosition(),foot.add(0,.4,0),9);
                }))yield false;
                focus(player,20*hits,7*hits);
                yield true;
            }
            case STARLIT -> {show(30,18);focus(player,130,70);gain(NIGHT_VISION,45,1);yield true;}
            case HOURGLASS -> {
                ward();
                for(var m:near(11,-1,12))ArtKit.slow(player,m,110,4);
                gain(HASTE,15,3);gain(SPEED,10,3);
                yield true;
            }
            case CRIMSON -> {
                if(!strike(9,.81,1,26,m->strand(m.getEyePosition(),player.getEyePosition(),16)))yield false;
                if(hits>0){player.heal(9);gain(STRENGTH,8,2);}
                yield true;
            }
            case TIDE -> {
                player.setAirSupply(player.getMaxAirSupply());
                player.removeEffect(HUNGER);player.removeEffect(MINING_FATIGUE);
                gain(DOLPHINS_GRACE,45,1);gain(CONDUIT_POWER,45,1);
                yield true;
            }
            case IRON -> mend();
            case DUNE -> {
                step(1.52,.18);gain(SPEED,14,3);gain(SLOW_FALLING,4,1);
                for(var m:near(6,-1,7))if(!ArtKit.boss(m)){buff(m,WEAKNESS,6,2);move(m,.45,0);}
                yield true;
            }
            case ECHO -> strike(6,-1,10,21,m->{
                buff(m,GLOWING,9,1);move(m,.85,.28);
                strand(m.getEyePosition(),m.position(),6);
            });
            case DAWN -> {
                company(16,p->{
                    p.removeEffect(DARKNESS);p.removeEffect(BLINDNESS);
                    buff(p,ABSORPTION,33,2);buff(p,STRENGTH,17,2);
                });
                show(22,12);
                yield true;
            }
            case VENOM -> strike(15,.56,7,14,m->{
                if(!ArtKit.boss(m))buff(m,POISON,11,2);
                buff(m,WEAKNESS,10,1);
            });
        };
    }

    private void step(double speed,double lift){
        if(player.isPassenger() || player.isFallFlying())return;
        player.setDeltaMovement(forward.scale(speed).add(0,lift,0));
        player.needsSync=true;
    }

    private void dust(Vec3 p,int count){
        if(marks++>=88)return;
        double w=count==1?.018:.22;
        Fx.sendParticles(level,light,p.x,p.y,p.z,count,w,w,w,.007);
    }

    private void strand(Vec3 a,Vec3 b,int n){
        for(int i=0;i<n;i++)dust(a.lerp(b,(i+.5)/n),1);
    }

    private void frost(Vec3 floor){
        for(int i=-1;i<=1;i++)
            strand(floor,floor.add(side.scale(i*.55)).add(0,1.6-.55*Math.abs(i),0),3);
    }

    /** The postmark opens in the air. The eight hands of the courier
     * route leave distinct strokes, in the pigment of the recovered piece. */
    private void sign(){
        int mark=gift.letter<0?0:gift.letter;
        Fx.sound(level,foot,switch(mark){
            case 0 -> SoundEvents.AZALEA_LEAVES_STEP;
            case 1 -> SoundEvents.BELL_BLOCK;
            case 2 -> SoundEvents.BOOK_PAGE_TURN;
            case 3 -> SoundEvents.ANVIL_LAND;
            case 4 -> SoundEvents.PLAYER_SPLASH;
            case 5 -> SoundEvents.SHIELD_BLOCK.value();
            case 6 -> SoundEvents.ENCHANTMENT_TABLE_USE;
            default -> SoundEvents.AMETHYST_BLOCK_CHIME;
        },.52F,1.1F+gift.slot%5*.12F);
        for(int i=0;i<=20;i++){
            double t=i/20.,u=t*2-1,a=t*Math.PI*2;
            double w=Math.sin(a),h=Math.cos(a);
            Vec3 offset=switch(mark){
                case 0 -> side.scale(.72*w).add(forward.scale(1.4*h)).add(0,.3+.34*w*w,0);
                case 1 -> side.scale(1.45*u).add(forward.scale(.7)).add(0,.5+.35*Math.abs(Math.sin(3*a)),0);
                case 2 -> side.scale(1.3*h).add(forward.scale(w)).add(0,1.8*t,0);
                case 3 -> side.scale(u).add(forward.scale(1.3-u*u)).add(0,.15+1.5*(1-Math.abs(u)),0);
                case 4 -> side.scale(w*1.65).add(forward.scale(h*1.3)).add(0,.3+.24*Math.sin(3*a),0);
                case 5 -> side.scale(w).add(forward.scale(1)).add(0,.95+.93*h,0);
                case 6 -> side.scale(Math.sin(2*a)*1.6).add(forward.scale(h*1.2)).add(0,.74+w*.5,0);
                default -> side.scale(h*2).add(forward.scale(w*1.7)).add(0,1.6-.72*w*w,0);
            };
            dust(foot.add(offset),1);
        }
    }
}
