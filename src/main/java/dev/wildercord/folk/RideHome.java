package dev.wildercord.folk;

import dev.wildercord.wildlife.DelverMole;
import dev.wildercord.wildlife.RidgebackStag;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.TRAINED;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A keeper can invite their mount to take the lead on foot. All
 * movement belongs to the ordinary idle goal, never to a rider input,
 * passenger controller or a parallel pathfinding task. */
final class RideHome {
    private RideHome(){}
    static boolean eligible(Mob m){
        return m instanceof AbstractHorse h && h.isTamed() && !h.isBaby() &&
            (m.getType()==EntityTypes.HORSE || m.getType()==EntityTypes.DONKEY ||
             m.getType()==EntityTypes.MULE || m.getClass()==RidgebackStag.class || m.getClass()==DelverMole.class);
    }
    static Bridleway.Ride begin(ServerLevel l,Mob m,ServerPlayer p){
        return eligible(m) && Everyday.owner(m).equals(p.getUUID())?new Bridleway.Ride(l.dimension()):null;
    }
    static void observe(Bridleway.Ride trail,ServerLevel l,Mob m,boolean last){
        if(trail==null)return;
        boolean dry=m.onGround() && !m.isInWater() && !m.isInLava() && m.hurtTime==0 && !m.isOnFire()
                && !m.isPassenger() && !m.isLeashed() && !m.isNoAi() && !m.isRemoved()
                && Pasture.dry(l,m.blockPosition(),m);
        var before=trail.previous();
        boolean clear=dry && (before==null || before.equals(m.blockPosition()) ||
                Bridleway.link(before,m.blockPosition()) && Pasture.lane(l,m,Vec3.atBottomCenterOf(before)));
        trail.see(l.dimension(),m.blockPosition(),l.getGameTime(),dry,clear,last);
    }
    static void dismount(Bridleway.Ride trail,ServerLevel l,Mob m,ServerPlayer p,int rides){
        if(trail==null || !eligible(m) || m.isVehicle() || p.isPassenger() || !Everyday.owner(m).equals(p.getUUID()))return;
        observe(trail,l,m,true);
        var before=Everyday.trail(m);
        int span=Bridleway.capacity(Life.trait(m,INTELLIGENCE),rides);
        var route=trail.finish(p.getUUID(),span,before);
        if(route==null)return;
        Everyday.trail(m,route);
        if(before==null && m.hasLineOfSight(p))
            Aside.to(p,m,m.getName().getString(),
                "A look back down the track. Crouch and use a feather with a plain compass in your other hand to follow on foot.",true);
    }
    static boolean compass(ServerPlayer p){
        var off=p.getOffhandItem();
        return off.is(Items.COMPASS) && ItemStack.isSameItemSameComponents(off,new ItemStack(Items.COMPASS));
    }
    static boolean request(Mob m,ServerPlayer p){return eligible(m) && compass(p);}
    static String check(Mob m,ServerPlayer p,FamiliarGround home){
        if(home.energy()<24)return "The head droops. A little rest first.";
        var route=Everyday.trail(m);
        if(route==null || !route.fits(p.getUUID(),m.level().dimension()))
            return "No familiar trail here. Ride together across a long, level stretch of dry ground first.";
        if(route.direction(p.getUUID(),m.level().dimension(),m.position())==0)
            return "No turn of the head. Try showing the compass where the last ride began or ended.";
        return "";
    }

    enum Style { TEST_GROUND, BOUND, SHOULDER, CHECK_BACK, SCOUT }
    static Style manner(boolean mole,boolean stag,boolean burden,int caution,int courage,int trust){
        if(mole)return Style.TEST_GROUND;
        if(burden)return Style.SHOULDER;
        if(caution>courage+Math.min(15,trust))return Style.CHECK_BACK;
        return stag?Style.BOUND:Style.SCOUT;
    }
    static int pause(Style style,int patience,int practice,boolean bend){
        int wait=switch(style){
            case TEST_GROUND->bend?27:9;
            case BOUND->bend?10:0;
            case SHOULDER->bend?21:3;
            case CHECK_BACK->bend?22:6;
            case SCOUT->bend?13:0;
        };
        return wait==0?0:Math.max(2,wait+patience/17-practice);
    }
    static double space(Style style,int loyalty){
        return switch(style){
            case TEST_GROUND,CHECK_BACK->3.9;
            case SHOULDER->3.0;
            case BOUND->5.35;
            case SCOUT->4.7;
        }-loyalty*.005;
    }
    static boolean corner(Vec3 a,Vec3 b,Vec3 c){
        return b.subtract(a).normalize().dot(c.subtract(b).normalize())<.83;
    }
    static boolean reached(double mount,double guest,long quiet){
        return mount>=7 && guest>=5 && quiet>=12;
    }
    private static String arrival(Style style,boolean again){
        return switch(style){
            case TEST_GROUND->again?"A pink nose presses the same patch of earth twice. The turn is yours now.":
                    "The last patch of earth gets a long sniff. The nose swings back towards your boots.";
            case BOUND->again?"A familiar toss of the antlers at the end of the track.":
                    "The stag turns side on, one ear still tipped towards you.";
            case SHOULDER->"One last step as you draw level, then the soft sound of a jaw working.";
            case CHECK_BACK->"That last look over a shoulder. You are both here.";
            case SCOUT->again?"Straight to the old stopping place. A warm breath brushes your sleeve.":
                    "The hoofprints end. A breath warms your hand.";
        };
    }
    static Walk start(Mob m,ServerPlayer guest){
        var route=Everyday.trail(m);
        if(route==null || !request(m,guest) || !Everyday.owner(m).equals(guest.getUUID()))return null;
        int direction=route.direction(guest.getUUID(),m.level().dimension(),m.position());
        return direction==0?null:new Walk(m,guest,route,direction);
    }

    static final class Walk {
        private final Mob pet;
        private final ServerPlayer guest;
        private final Bridleway trail;
        private final Style style;
        private final Vec3 first,visitor;
        private final int direction,patience;
        private final double gap,pace;
        private int index;
        private long waiting,quiet=-1,started,blocked=-1;
        private boolean stay;
        Walk(Mob m,ServerPlayer guest,Bridleway trail,int direction){
            this.pet=m;this.guest=guest;this.trail=trail;this.direction=direction;
            first=m.position();visitor=guest.position();
            int courage=Life.trait(m,COURAGE);
            patience=Life.trait(m,PATIENCE);
            style=manner(m instanceof DelverMole,m instanceof RidgebackStag,
                    m.getType()==EntityTypes.MULE || m.getType()==EntityTypes.DONKEY,
                    Life.trait(m,CAUTION),courage,Life.toward(m,guest.getUUID()).trust());
            gap=space(style,Life.trait(m,LOYALTY));
            pace=switch(style){
                case BOUND->.98;
                case TEST_GROUND->.79;
                case SHOULDER->.68;
                case CHECK_BACK->.7;
                case SCOUT->.85;
            }+courage*.0019;
            index=direction<0?trail.size()-1:0;
            waiting=(started=m.level().getGameTime())+9;
        }
        boolean active(long elapsed){
            return elapsed<=146L+trail.size()*65L+patience && Everyday.trail(pet)==trail
                    && Everyday.owner(pet).equals(guest.getUUID()) && request(pet,guest)
                    && !pet.isVehicle() && !pet.isPassenger() && !pet.isLeashed() && !((AbstractHorse)pet).isInLove()
                    && !((AbstractHorse)pet).isStanding() && !((AbstractHorse)pet).isEating();
        }
        private Vec3 mark(int i){return Vec3.atBottomCenterOf(trail.at(i));}
        private boolean end(){return direction==1?index==trail.size()-1:index==0;}
        private void face(Vec3 at){
            pet.getLookControl().setLookAt(at.x,at.y+(style==Style.TEST_GROUND?.04:pet.getEyeHeight()*.83),at.z,25,21);
        }
        private void hold(boolean check){
            pet.getNavigation().stop();
            if(check)pet.getLookControl().setLookAt(guest,27,20);
            else face(mark(index));
        }
        /** Test the current segment again while walking, including the
         * leading hoof or paw on each side. An unsafe shortcut past a
         * fence or a missing floor is worse than forgetting a route. */
        private boolean footing(ServerLevel l,Vec3 to){
            if(!Pasture.lane(l,pet,to))return false;
            var delta=to.subtract(pet.position());
            var side=delta.normalize().yRot((float)Math.PI/2).scale(pet.getBbWidth()*.44);
            int steps=(int)Math.ceil(delta.length()*1.5);
            for(int i=0;i<=steps;i++){
                var place=pet.position().lerp(to,(double)i/Math.max(1,steps));
                if(!Pasture.dry(l,BlockPos.containing(place.add(side)),pet)
                    || !Pasture.dry(l,BlockPos.containing(place.subtract(side)),pet))return false;
            }
            return true;
        }
        boolean tick(ServerLevel l,long now,double apart){
            if(!pet.onGround() || now-started>158+patience)return true;
            if(apart>gap)stay=true;
            else if(apart<gap-.65)stay=false;
            var at=mark(index);
            if(stay || now<waiting){
                hold(stay || style!=Style.TEST_GROUND);
                return false;
            }
            if(pet.distanceToSqr(at)<=.86){
                if(end()){
                    hold(true);
                    if(!guest.onGround() || apart>2.65){quiet=-1;return false;}
                    if(quiet<0)quiet=now;
                    if(!reached(pet.position().distanceTo(first),guest.position().distanceTo(visitor),now-quiet))
                        return false;
                    var answer=trail.walked(now);
                    if(answer!=trail){
                        Everyday.trail(pet,answer);
                        String memory=YardCompany.lesson(AnimalDay.Action.LEAD_BACK);
                        Life.remember(pet,guest,TRAINED,memory);
                        Life.remember(guest,pet,TRAINED,memory);
                        Everyday.keep(pet,Everyday.ground(pet).refresh(FamiliarGround.here(pet),
                                AnimalDay.Action.LEAD_BACK,guest.getUUID()));
                    }
                    pet.playSound(SoundEvents.HORSE_BREATHE,.42F,style==Style.BOUND?1.12F:.91F);
                    Aside.to(guest,pet,pet.getName().getString(),arrival(style,trail.lessons()>0),true);
                    return true;
                }
                boolean bend=index!=0 && index!=trail.size()-1 &&
                        corner(mark(index-direction),at,mark(index+direction));
                waiting=now+pause(style,patience,trail.lessons(),bend);
                index+=direction;
                started=now;
                blocked=-1;
                hold(style!=Style.TEST_GROUND);
                return false;
            }
            face(at);
            if(!footing(l,at)){
                hold(false);
                if(blocked<0)blocked=now;
                if(now-blocked<16+patience/3)return false;
                Aside.to(guest,pet,pet.getName().getString(),
                        "A stubborn pause. The way ahead has changed.",true);
                return true;
            }
            blocked=-1;
            // Direct movement only on a continuously checked straight
            // segment. Never let the navigator find an unseen detour.
            pet.getMoveControl().setWantedPosition(at.x,at.y,at.z,pace);
            return false;
        }
    }
}
