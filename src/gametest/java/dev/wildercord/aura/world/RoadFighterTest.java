package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraGuard;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.BreathingMethods;
import dev.wildercord.monster.MageHunter;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Screen test of all travelling coats followed by live AI-driven attacks.
 * The first two targets are golems. The last duel uses the local player. */
public final class RoadFighterTest extends BuildingGallery {
    @Override protected int fieldOfView(){return 43;}
    @Override protected int delay(boolean initial){return initial?43:9;}

    private PathfinderMob fighter;
    private IronGolem dummy;
    private RoadCombat road;
    private long previous;
    private boolean touched;
    private float hp;
    private int seen;
    private int mark;
    private boolean freed;

    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void put(PathfinderMob mob,double x,double z,float yaw){
        var foot=pos(x,0,z);
        mob.snapTo(foot.x,foot.y,foot.z,yaw,0);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        check(level.addFreshEntity(mob),"spawn "+mob);
    }

    private void teacher(int id,boolean drawn){
        var d=AuraWorld.DUELIST.create(level,EntitySpawnReason.EVENT);
        d.setMethod(BreathingMethods.byId(MastersRules.schoolId(id)).orElseThrow());
        d.holdPose(drawn?AuraFighter.DRAWN:0);
        put(d,0,-2,19);
        fighter=d;
        road=d.crossing();
    }

    private void gallery(){
        for(int i=0;i<16;i++){
            int id=i;
            server(()->teacher(id,true));
            var pose=new RoadForm.Figure(RoadForm.Kind.TEACHER,id).waiting();
            boolean high=pose.incline()>36;
            view("coat_"+MastersRules.schoolId(id),.34,high?2.36:1.63,high?3.97:2.26,0,high?2.12:1.36,-2);
            if(i==0){
                view("grip_teacher",-1.91,1.24,-.16,-.46,1.02,-1.75);
                server(()->((Duelist)fighter).holdPose(0));
                view("travelling",3.21,1.71,.12,0,1.1,-2);
                server(()->((Duelist)fighter).holdPose(AuraFighter.SIT));
                view("rest",-1.82,1.16,.56,0,.83,-2);
            }
            server(()->fighter.discard());
        }
    }

    private void arm(boolean hook){
        if(hook){
            var hunter=MonsterContent.MAGE_HUNTER.create(level,EntitySpawnReason.EVENT);
            hunter.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_AXE));
            fighter=hunter;
            road=hunter.crossing();
        }else{
            var knight=AuraWorld.FALLEN_KNIGHT.create(level,EntitySpawnReason.EVENT);
            knight.setRank(3);
            knight.setMethod(BreathingMethods.GALE);
            knight.holdPose(AuraFighter.DRAWN);
            fighter=knight;
            road=knight.crossing();
        }
        put(fighter,-1.39,-1.92,-90);
    }

    private void enemy(boolean hook){
        arm(hook);
        dummy=EntityTypes.IRON_GOLEM.create(level,EntitySpawnReason.EVENT);
        put(dummy,1.24,-1.92,90);
        hp=dummy.getHealth();
    }

    /** A same-tick movement callback can invalidate the planned contact.
     * Use real entities and block shapes. No damage callback is injected. */
    private void gate(){
        server(()->{
            enemy(false);
            try{
                var move=new RoadForm(road.figure(),RoadForm.Cut.HEW,3,false,0);
                for(int t=1;t<=move.finish;t++){
                    var prev=move.sample(t-1);
                    var now=move.sample(t);
                    var step=new Vec3((now.x(true)-prev.x(true))/16,0,(now.z(true)-prev.z(true))/16)
                        .yRot(270*FighterRig.RAD);
                    if(!move.dangerous(t)){
                        fighter.move(MoverType.SELF,step);
                        continue;
                    }
                    var blade=move.stride(t,-90,step);
                    var clear=new WeaponPath.Landing(fighter,dummy,blade,step);
                    if(!clear.stopped()){
                        fighter.move(MoverType.SELF,step);
                        continue;
                    }
                    var early=new WeaponPath.Landing(fighter,dummy,blade,step);
                    var wrong=new WeaponPath.Landing(fighter,dummy,blade,step);
                    var wall=new WeaponPath.Landing(fighter,dummy,blade,step);
                    check(clear.step.lengthSqr()>1.e-6 && clear.step.length()<step.length(),"no fractional step");
                    check(early.admit(fighter,dummy)==null && WeaponPath.contact(fighter,dummy)==null,"premature hit");
                    fighter.move(MoverType.SELF,clear.step);
                    check(wrong.admit(fighter,player())==null && wrong.admit(fighter,dummy)==null,
                        "replacement used somebody else's point");
                    var cell=BlockPos.containing(fighter.position().lerp(dummy.position(),.5));
                    for(int i=0;i<4;i++)check(level.isEmptyBlock(cell.above(i)),"wall fixture "+cell);
                    try{
                        for(int i=0;i<4;i++)level.setBlockAndUpdate(cell.above(i),Blocks.STONE.defaultBlockState());
                        check(wall.admit(fighter,dummy)==null && WeaponPath.contact(fighter,dummy)==null,
                            "an intervening wall admitted a counter");
                    }finally{
                        for(int i=0;i<4;i++)level.setBlockAndUpdate(cell.above(i),Blocks.AIR.defaultBlockState());
                    }
                    check(wall.admit(fighter,dummy)==null && early.admit(fighter,dummy)==null,"retried a rejected contact");
                    var hit=clear.admit(fighter,dummy);
                    check(hit!=null && clear.admit(fighter,dummy)==null && WeaponPath.contact(fighter,dummy)==hit,
                        "admission was not single use");
                    check(hp==dummy.getHealth(),"preview dealt damage");
                    System.out.println("ROAD GATE step "+clear.step+" of "+step+" t "+hit.t());
                    return;
                }
                throw new AssertionError("no physical HEW candidate");
            }finally{
                fighter.discard();
                dummy.discard();
            }
        });
    }

    private void arrest(String name,int tick,LivingEntity target){
        var hit=WeaponPath.contact(fighter,target);
        check(hit!=null && mark==0,"no first contact "+name);
        mark=road.reaction();
        var motion=road.recovery();
        check(mark!=0 && motion!=null,"no recovery "+name);
        double at=tick-1+hit.t();
        check(motion.time()<=at && at-motion.time()<1./128,"wrong clock "+at+" "+motion.time());
        var frame=LessonGuard.frame(road.current(),motion.time(),road.yaw());
        double drift=fighter.position().add(frame.m30(),frame.m31(),frame.m32()).distanceTo(hit.socket());
        check(drift<.045,"checked grip overshot the contact "+name+" "+drift);
        System.out.println("ROAD LANDING "+name+" socket drift "+drift);
        if(target instanceof IronGolem)
            check(RoadRecovery.kind(mark)==RoadRecovery.Stop.PLATE,"iron should resist the edge");
        System.out.println("ROAD ARREST "+name+" "+motion.time()+" "+RoadRecovery.kind(mark)+" at "+hit.point());
    }

    private void pulledClear(String name,int t){
        if(mark==0 || freed || t<road.recovery().time()+4)return;
        var who=road.current().actor;
        var weapon=road.recovery().frame(t).weapon();
        var matrix=new Matrix4f().rotationY((180-road.yaw())*FighterRig.RAD).scale(who.scale()/16).mul(weapon);
        if(!new BladeSweep(who.weapon(),List.of(matrix),who.scale()).hits(fighter.position(),dummy.getBoundingBox())){
            System.out.println("ROAD CLEAR "+name+" "+t);
            freed=true;
        }
    }

    /** Let the knight find the gap himself. Read the walk clock on the
     * tracked client before either participant has entered a weapon pass. */
    private void approach(){
        server(()->{
            arm(false);
            dummy=EntityTypes.IRON_GOLEM.create(level,EntitySpawnReason.EVENT);
            put(dummy,10.2,-1.92,90);
            hp=dummy.getHealth();
        });
        view("approach",2.38,1.52,4.82,2.38,1.37,-1.92);
        int id=fighter.getId();
        freeze(true);
        try{
            server(()->{
                fighter.setNoAi(false);
                fighter.setTarget(dummy);
                ((FallenKnight)fighter).nextSlashAt=Long.MAX_VALUE;
            });
            boolean right=false,left=false;
            int moving=0;
            for(int i=0;i<100;i++){
                next();
                double distance=world.getServer().computeOnServer(s->{
                    check(dummy.getHealth()==hp && !road.struck(),"injury before reaching the golem");
                    return road.busy()?-1.0:(double)fighter.distanceTo(dummy);
                });
                if(distance<0)break;
                int stance=client.computeOnClient(mc->{
                    if(!(mc.level.getEntity(id) instanceof FallenKnight knight))return 0;
                    var gait=knight.walkAnimation;
                    if(gait.speed()<.35F || knight.crossing().busy())return 0;
                    var heading=RoadStride.Heading.from(knight.getX()-knight.xo,knight.getZ()-knight.zo,knight.yBodyRot);
                    var who=knight.crossing().figure();
                    var step=RoadStride.step(who,who.waiting(),true,heading,knight.tickCount,
                        gait.position(),gait.speed(),knight.getScale()*who.scale());
                    var pose=FighterRig.pose(RoadForm.rest(step.ready(),step.ready(),0),true,
                        who.scale(),who.weapon(),true);
                    step.plant(pose,0);
                    var a=RoadRecovery.footprint(pose,1);
                    var b=RoadRecovery.footprint(pose,-1);
                    check(Math.min(a.y(),b.y())<1.64F,"both boots above the road");
                    return a.y()>2.09F?1:b.y()>2.09F?-1:0;
                });
                if(stance!=0){
                    moving++;
                    if(stance>0 && !right || stance<0 && !left){
                        client.takeScreenshot(TestScreenshotOptions.of(stance>0?"road_stride_right":"road_stride_left")
                            .disableCounterPrefix());
                        if(stance>0)right=true;
                        else left=true;
                    }
                }
                if(right && left && distance<6){
                    System.out.println("ROAD STRIDE both boots, "+moving+" moving poses, "+distance+" remaining");
                    return;
                }
            }
            throw new AssertionError("missing travelling step right="+right+" left="+left+" poses="+moving);
        }finally{
            server(()->{fighter.discard();dummy.discard();});
            freeze(false);
        }
    }

    private void recordEnemy(String name,boolean hook,boolean dodge){
        server(()->enemy(hook));
        if(!dodge){
            view(name,1.99,1.52,1.04,-1.3,1.27,-1.92);
            view("grip_"+name,.09,1.21,-.29,-1.21,.98,-1.64);
        }
        view(name+"_ready",-1.19,1.92,4.55,0,1.67,-1.93);
        freeze(true);
        try{
            server(()->{
                fighter.setNoAi(false);
                fighter.setTarget(dummy);
                if(!hook)((FallenKnight)fighter).nextSlashAt=Long.MAX_VALUE;
            });
            boolean started=false;
            seen=mark=0;
            touched=freed=false;
            for(int i=0;i<130;i++){
                long tick=next();
                int t=world.getServer().computeOnServer(s->road.busy()?(int)(tick-road.start()):-1);
                if(t<0){if(started)break;continue;}
                started=true;
                int n=seen++;
                server(()->{
                    var form=road.current();
                    if(n==0){
                        check(t==0,"missing beginning "+t);
                        System.out.println("ROAD OPEN "+name+" "+form.cut+" "+form.launch+" "+form.contact+" "+form.finish);
                    }
                    if(dodge && t==form.launch-2){
                        var p=dummy.position();
                        dummy.snapTo(p.x,p.y,p.z+4,90,0);
                    }
                    if(dummy.getHealth()<hp){
                        check(!dodge && !touched && form.dangerous(t) && road.struck(),"invalid hit "+name+" "+t);
                        arrest(name,t,dummy);
                        System.out.println("ROAD HIT "+name+" "+t+" "+(hp-dummy.getHealth()));
                        touched=true;
                        hp=dummy.getHealth();
                    }
                    check(road.reaction()==mark,"premature or repeated stop "+name);
                    check(road.effect(dummy)==null && road.effect(player())==null,"stale impact point "+name);
                    if(!dodge)pulledClear(name,t);
                    if(t==form.length && dodge)check(!road.struck(),"dodge reached by steel");
                });
                if(!dodge){
                    photo(name,tick,t);
                    if(!hook && world.getServer().computeOnServer(s->t==road.current().launch-1))
                        grip(fighter.getId(),t);
                }else if(!hook && world.getServer().computeOnServer(s->Math.abs(t-road.current().contact)<=1)){
                    // A real sidestep gives the arm room to carry the
                    // whole release without an early impact hiding it.
                    photo("balance",tick,t);
                    int id=fighter.getId();
                    client.runOnClient(mc->{
                        var actor=(FallenKnight)mc.level.getEntity(id);
                        var move=actor.crossing().current();
                        check(move!=null && move.dangerous(t) && actor.crossing().reaction()==0,"premature arrest");
                        var last=RoadGrip.fit(move.frame(t-1,true),move,t-1,null);
                        for(float age=t-.875F;age<=t;age+=.125F){
                            var now=RoadGrip.fit(move.frame(age,true),move,age,null);
                            for(String joint:List.of("arm_left","fore_left"))
                                check(Math.abs(now.get(joint).dot(last.get(joint)))>.94F,
                                    "free arm flipped during "+move.cut+" "+joint+" "+age);
                            last=now;
                        }
                        System.out.println("ROAD BALANCE "+move.cut+" tick "+t+" actor "+id);
                    });
                }else if(hook && world.getServer().computeOnServer(s->{
                    var move=road.current();
                    int exit=t-move.finish;
                    int length=move.length-move.finish;
                    if(exit<0)return false;
                    check(!road.struck() && road.reaction()==0,"miss switched to a hit reaction");
                    return exit==0 || exit==length/3 || exit==length*2/3 || exit==length;
                })){
                    photo("axe_return",tick,t);
                }
                if(world.getServer().computeOnServer(s->t==road.current().length))break;
            }
            check(dodge?mark==0:freed,"wrong withdrawal "+name);
            check(started && seen>15 && touched!=dodge,"no actual exchange "+name+" frames "+seen+" struck "+touched);
            System.out.println("ROAD DONE "+name+" "+seen+" "+touched);
            server(()->{
                fighter.discard();
                dummy.discard();
            });
        }finally{freeze(false);}
        client.waitTicks(4);
    }

    private void grip(int id,int age){
        client.runOnClient(mc->{
            var actor=(FallenKnight)mc.level.getEntity(id);
            var arm=actor.crossing();
            var form=arm.current();
            check(form!=null && form.launch==age+1 && arm.reaction()==0,"missed the raised hilt");
            for(float frame=age-1;frame<=age;frame+=.25F){
                var raw=form.frame(frame,true);
                var pose=new FighterRig.Pose(raw.lift(),RoadGrip.fit(raw,form,frame,null),raw.weapon());
                check(LowBrace.secure(pose),"rear hand left the grip at "+frame);
            }
            System.out.println("ROAD PALMS "+form.actor.rig()+" "+form.cut+" both hands at "+age);
        });
    }

    private enum Defence {
        LATE, TIMED, SIDE_STEP, REPLACEMENT, BEHIND, SHIELD, BACK_OF_SHIELD;
        boolean timed(){return this==TIMED || this==SIDE_STEP || this==REPLACEMENT;}
    }
    private PathfinderMob defender;
    private boolean ready;
    private long receive;
    private int receiver;

    private void faceGuard(Defence test){
        boolean item=test==Defence.SHIELD || test==Defence.BACK_OF_SHIELD;
        boolean rear=test==Defence.BEHIND || test==Defence.BACK_OF_SHIELD;
        server(()->{
            arm(item);
            if(item){
                defender=EntityTypes.HUSK.create(level,EntitySpawnReason.EVENT);
                defender.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
            }else{
                var knight=AuraWorld.FALLEN_KNIGHT.create(level,EntitySpawnReason.EVENT);
                knight.setRank(test==Defence.TIMED?3:test==Defence.SIDE_STEP?2:1);
                knight.setMethod(BreathingMethods.EMBER);
                knight.holdPose(AuraFighter.DRAWN);
                knight.nextSlashAt=Long.MAX_VALUE;
                defender=knight;
            }
            put(defender,1.24,-1.92,rear?-90:90);
            receiver=defender.getId();
            hp=defender.getHealth();
        });
        view("guard_"+test.name().toLowerCase(Locale.ROOT),-1.19,1.92,4.55,0,1.67,-1.93);
        freeze(true);
        try{
            server(()->{
                fighter.setNoAi(false);
                fighter.setTarget(defender);
                if(fighter instanceof FallenKnight f){
                    f.nextSlashAt=Long.MAX_VALUE;
                    // Isolate plate contact from a second random guard.
                    if(test.timed())f.guardReadyAt=Long.MAX_VALUE;
                }
                if(item)defender.startUsingItem(InteractionHand.OFF_HAND);
                else if(test==Defence.LATE)check(((FallenKnight)defender).raiseGuard(),"late guard");
                check(road.open(defender),"could not open "+test);
                mark=0;
                ready=false;
                receive=0;
            });
            for(int i=0;i<36 && mark==0;i++){
                long tick=next();
                server(()->{
                    int age=(int)(tick-road.start());
                    check(road.busy(),"guard encounter stopped "+test);
                    if(age==road.current().launch && !item && test!=Defence.LATE){
                        check(((FallenKnight)defender).raiseGuard(),"timed guard");
                        if(test.timed()){
                            defender.setTarget(fighter);
                            defender.setNoAi(false);
                        }
                    }
                    mark=road.reaction();
                    if(mark==0){
                        ready=item?defender.isBlocking():((FallenKnight)defender).guarding();
                        return;
                    }
                    var contact=WeaponPath.contact(fighter,defender);
                    check(ready && contact!=null && road.struck(),"no physical guard encounter "+test);
                    var stop=RoadRecovery.kind(mark);
                    check((stop==RoadRecovery.Stop.BLOCK)==!rear,"incorrect admission "+test+" "+stop);
                    check((road.recoil()==tick)==!rear,"false defence cue "+test);
                    check((defender.getHealth()<hp)==(rear || test==Defence.LATE),"wrong damage "+test);
                    if(!item){
                        var guard=((FallenKnight)defender).crossing();
                        receive=guard.guardContact();
                        check((receive<0)==!rear,"defender reacted through their back "+test);
                        if(!rear){
                            check(RoadGuard.parry(receive)==test.timed(),"parry timing");
                            check(Math.abs(RoadRecovery.time(mark)-(age-RoadGuard.advance(receive)))<.016,
                                "different guard clocks");
                        }
                    }
                    System.out.println("ROAD GUARD "+test+" age "+age+" at "+contact.point()+
                        " verdict "+stop+" loss "+(hp-defender.getHealth()));
                });
                if(mark!=0){
                    if(receive<0)client.waitFor(mc->mc.level.getEntity(receiver) instanceof FallenKnight f
                        && f.crossing().guardContact()==receive,16);
                    photo("contact_"+test.name().toLowerCase(Locale.ROOT),tick,i+1);
                }
            }
            check(mark!=0,"blade missed "+test);
            if(test==Defence.REPLACEMENT)replacement();
            else if(test.timed())riposte(test==Defence.SIDE_STEP);
        }finally{
            server(()->{fighter.discard();defender.discard();});
            freeze(false);
        }
    }

    /** Keep both AIs live through recovery, reset and the actual counter.
     * The first knight either takes a step or tries a legal follow-up. */
    private void riposte(boolean evade){
        var knight=(FallenKnight)defender;
        var counter=knight.crossing();
        long when=RoadGuard.time(receive);
        int settle=RoadReply.settle(knight.rank());
        String name=evade?"read_reply":"earned_reply";
        float before=world.getServer().computeOnServer(s->fighter.getHealth());
        float angle=0;
        int stop=0;
        for(int i=1;i<=settle+32;i++){
            long tick=next();
            int beat=i;
            int t=world.getServer().computeOnServer(s->{
                check(tick==when+beat,"lost exchange clock");
                check(!defender.isNoAi() && !fighter.isNoAi(),"disabled opponent");
                if(beat<settle){
                    check(knight.guarding() && !counter.busy() && road.reaction()==mark,
                        "guard or recovery broken early "+beat);
                    return -1;
                }
                check(!knight.guarding() && counter.busy() && counter.current().cut==RoadForm.Cut.RIPOSTE,
                    "lost reply "+beat+" guard "+knight.guarding()+" target "+knight.getTarget()+
                        " range "+knight.distanceTo(fighter)+" ground "+knight.onGround());
                check(counter.start()==when+settle && counter.count()==1,"restarted or late reply");
                return (int)(tick-counter.start());
            });
            if(t<0){
                if(i==3)photo(name+"_carry",tick,(int)(tick-road.start()));
                continue;
            }
            if(t==0)angle=world.getServer().computeOnServer(s->counter.yaw());
            float locked=angle;
            int prior=stop;
            stop=world.getServer().computeOnServer(s->{
                check(counter.yaw()==locked,"tracked after commitment");
                var move=counter.current();
                if(!evade && t==move.launch){
                    if(!road.busy())check(road.open(knight),"could not start the follow-up");
                    check(road.count()==2 && road.reaction()==0 && !road.struck(),"missing second preparation");
                }
                if(evade && t<move.launch){
                    var across=new net.minecraft.world.phys.Vec3(.225,0,0).yRot(-locked*FighterRig.RAD);
                    fighter.move(net.minecraft.world.entity.MoverType.SELF,across);
                }
                int signal=counter.reaction();
                if(signal!=0 && prior==0){
                    var hit=WeaponPath.contact(knight,fighter);
                    check(!evade && move.dangerous(t) && counter.struck() && hit!=null,"fabricated return");
                    check(RoadRecovery.kind(signal)==RoadRecovery.Stop.PLATE && fighter.getHealth()<before,
                        "missed the attacker's plate");
                    double impact=t-1+hit.t();
                    check(Math.abs(RoadRecovery.time(signal)-impact)<.008,"return clock "+impact);
                    mark=road.reaction();
                    check(RoadRecovery.interrupted(mark) && !road.struck(),"loaded strike did not give way");
                    double injury=road.start()+RoadRecovery.time(mark);
                    check(Math.abs(injury-counter.start()-impact)<.008,"opposite impact clocks");
                    hp=fighter.getHealth();
                    System.out.println("ROAD RETURN rank "+knight.rank()+" settle "+settle+
                        " contact "+impact+" at "+hit.point()+" damage "+(before-hp));
                }else{
                    check(signal==prior && fighter.getHealth()==(prior==0?before:hp),"repeated or early injury");
                }
                if(t==move.finish){
                    check(evade==(signal==0) && counter.struck()!=evade,"wrong return result "+name);
                    check(counter.effect(fighter)==null,"reused contact");
                }
                return signal;
            });
            var phase=world.getServer().computeOnServer(s->counter.current());
            if(t==0 || t==phase.launch || stop!=prior || t==phase.finish)
                photo(name,tick,t,receiver,counter,stop);
            if(t==phase.finish){
                if(evade)System.out.println("ROAD RETURN rank "+knight.rank()+" early step cleared the locked cut");
                else withdrawal(knight);
                return;
            }
        }
        throw new AssertionError("unfinished return");
    }

    /** Follow the initially attacking blade until it returns to guard.
     * Its former release must not occur through the incoming wound. */
    private void withdrawal(FallenKnight knight){
        var start=world.getServer().computeOnServer(s->road.start());
        float release=world.getServer().computeOnServer(s->RoadRecovery.end(road.current(),mark));
        float safe=world.getServer().computeOnServer(s->knight.getHealth());
        for(int i=0;i<18;i++){
            long tick=next();
            int age=(int)(tick-start);
            boolean active=world.getServer().computeOnServer(s->{
                check(!road.struck() && road.count()==2 && fighter.getHealth()==hp && knight.getHealth()==safe,
                    "interrupted blade dealt or repeated damage");
                if(!road.busy()){
                    check(age>release && age<=release+1,"abrupt or delayed release "+age+" "+release);
                    check(!road.open(knight),"interruption refunded attack cooldown");
                    return false;
                }
                check(road.reaction()==mark && road.start()==start,"lost the injury clock");
                return true;
            });
            if(!active){
                System.out.println("ROAD INTERRUPTION contact "+RoadRecovery.time(mark)+" settled "+release+" free "+age);
                return;
            }
            if(i==2){
                // The return has already scored. Watch the blade, and
                // the wounded partner, while the hilt changes sides.
                var counter=knight.crossing();
                int beat=world.getServer().computeOnServer(s->{
                    var stop=counter.recovery();
                    var move=counter.current();
                    int at=(int)(tick-counter.start());
                    check(move!=null && move.cut==RoadForm.Cut.RIPOSTE && stop!=null &&
                        at>stop.time()+4,"missing the checked answer");
                    var actor=move.actor;
                    var blade=new Matrix4f().rotationY((180-counter.yaw())*FighterRig.RAD)
                        .scale(actor.scale()/16).mul(stop.frame(at).weapon());
                    check(!new BladeSweep(actor.weapon(),List.of(blade),actor.scale()).hits(
                        knight.position(),fighter.getBoundingBox().deflate(.06)),"return passed through the wounded fighter");
                    System.out.println("ROAD DISENGAGE "+at+" after "+stop.time()+" gap "+knight.distanceTo(fighter));
                    return at;
                });
                int contact=world.getServer().computeOnServer(s->counter.reaction());
                photo("disengage",tick,beat,knight.getId(),counter,contact);
            }
            if(i==0 || i==4 || age==(int)release)photo("interrupted",tick,age);
        }
        throw new AssertionError("never left the interrupted wind-up");
    }

    private void replacement(){
        var knight=(FallenKnight)defender;
        server(()->{
            dummy=EntityTypes.IRON_GOLEM.create(level,EntitySpawnReason.EVENT);
            put(dummy,-.39,-.45,-90);
            knight.setTarget(dummy);
            fighter.discard();
        });
        try{
            for(int i=0;i<42;i++){
                long tick=next();
                var counter=knight.crossing();
                boolean open=world.getServer().computeOnServer(s->{
                    check(knight.getTarget()==dummy,"lost replacement");
                    if(!counter.busy())return false;
                    check(tick-RoadGuard.time(receive)>18 && counter.current().cut!=RoadForm.Cut.RIPOSTE,
                        "inherited a reply from a different attacker");
                    System.out.println("ROAD REPLACEMENT "+counter.current().cut+" after "+(tick-RoadGuard.time(receive)));
                    return true;
                });
                if(open){
                    photo("new_opponent",tick,(int)(tick-counter.start()),receiver,counter,0);
                    return;
                }
            }
            throw new AssertionError("never addressed the new opponent");
        }finally{server(()->dummy.discard());}
    }

    private void live(){
        server(()->{
            teacher(0,false);
            var d=(Duelist)fighter;
            d.setNoAi(false);
            var p=player();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            var feet=pos(0,0,.65);
            p.teleportTo(level,feet.x,feet.y,feet.z,Set.<Relative>of(),180,7,false);
            hp=p.getHealth();
            DuelistDuels.use(p,d);
            DuelistDuels.use(p,d);
            check(d.inDuel(),"challenge rejected");
        });
        client.waitTicks(24);
        server(()->check(!road.busy() && player().getHealth()==hp,"countdown hit"));
        freeze(true);
        try{
            touched=false;
            seen=mark=0;
            for(int i=0;i<164;i++){
                long tick=next();
                int t=world.getServer().computeOnServer(s->road.busy()?(int)(tick-road.start()):-1);
                if(t<0){if(seen>0)break;continue;}
                seen++;
                server(()->{
                    check(DuelistDuels.fighting((Duelist)fighter),"uninvited attack");
                    if(player().getHealth()<hp){
                        check(!touched && road.struck() && road.current().dangerous(t),"early or repeated damage");
                        arrest("player",t,player());
                        System.out.println("ROAD PLAYER "+road.current().cut+" "+t+" "+(hp-player().getHealth()));
                        hp=player().getHealth();
                        touched=true;
                    }
                    check(road.reaction()==mark,"lost duel contact");
                    check(road.effect(player())==null,"stale player impact");
                });
                photo("player",tick,t);
                if(world.getServer().computeOnServer(s->t==road.current().length))break;
            }
            check(seen>=15 && touched,"no duel damage "+seen);
            server(()->{
                var p=player();
                var d=(Duelist)fighter;
                d.hurtServer(level,p.damageSources().playerAttack(p),500);
                check(d.isAlive() && !road.busy(),"did not yield");
            });
        }finally{freeze(false);}
        client.waitTicks(15);
        server(()->check(((Duelist)fighter).state(AuraFighter.YIELD) && !((Duelist)fighter).state(AuraFighter.BOW),"kneel"));
        client.takeScreenshot(TestScreenshotOptions.of("road_yield").disableCounterPrefix());
        client.waitTicks(22);
        server(()->check(!((Duelist)fighter).state(AuraFighter.YIELD) && ((Duelist)fighter).state(AuraFighter.BOW),"bow"));
        client.takeScreenshot(TestScreenshotOptions.of("road_bow").disableCounterPrefix());
        client.waitTicks(66);
        server(()->check(!DuelistDuels.inDuel(player()) && player().isAlive(),"duel failed to resolve"));
    }

    /** The local player supplies the crouch. Start the actual technique
     * one beat into the knight's release and let the game resolve damage. */
    private void playerGuard(){
        server(()->{
            fighter.discard();
            var p=player();
            p.setHealth(p.getMaxHealth());
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.DIAMOND_SWORD));
            p.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",AuraRules.SOVEREIGN,
                AuraRules.threshold(AuraRules.SOVEREIGN),100,0));
            var point=pos(1.24,0,-1.92);
            p.teleportTo(level,point.x,point.y,point.z,Set.<Relative>of(),90,5,false);
            arm(false);
        });
        client.waitTicks(8);
        client.getInput().holdKey(o->o.keyShift);
        try{
            world.getServer().waitFor(s->player().isShiftKeyDown(),26);
            freeze(true);
            server(()->{
                fighter.setNoAi(false);
                fighter.setTarget(player());
                ((FallenKnight)fighter).nextSlashAt=Long.MAX_VALUE;
                check(road.open(player()),"no opening for player parry");
                mark=0;
                hp=player().getHealth();
            });
            for(int i=0;i<36;i++){
                long tick=next();
                int age=world.getServer().computeOnServer(s->{
                    var p=player();
                    check(road.busy(),"lost knight before player parry");
                    int t=(int)(tick-road.start());
                    if(t==road.current().launch+1)
                        check(AuraGuard.raise(p) && AuraGuard.perfectNow(p),"player guard did not rise");
                    mark=road.reaction();
                    if(mark!=0){
                        var caught=AuraGuard.caught(p);
                        var touch=WeaponPath.contact(fighter,p);
                        check(touch!=null && caught!=null && caught.attacker()==fighter && caught.at()==tick,
                            "wrong impact behind player guard");
                        check(road.struck() && RoadRecovery.kind(mark)==RoadRecovery.Stop.BLOCK &&
                            p.getHealth()==hp && !AuraGuard.perfectNow(p),"parry cost health or remained available");
                        System.out.println("ROAD PARRY PLAYER "+road.current().cut+" "+touch.point()+" at "+tick);
                    }
                    return t;
                });
                if(mark!=0){
                    photo("player_parry",tick,age);
                    return;
                }
            }
            throw new AssertionError("no player parry");
        }finally{
            client.getInput().releaseKey(o->o.keyShift);
            server(()->fighter.discard());
            freeze(false);
        }
    }

    private void freeze(boolean frozen){
        server(()->level.getServer().tickRateManager().setFrozen(frozen));
        client.waitTicks(4);
    }

    record Frame(long tick,boolean frozen,boolean present,long start,int signal,float impact) {
        boolean matches(long stamp,long expected,int contact){
            return frozen && present && tick==stamp && start==expected && signal==contact
                && (contact==0 || impact==RoadRecovery.time(contact));
        }
    }

    private Frame observe(int id){
        return client.computeOnClient(mc->{
            var actor=mc.level.getEntity(id);
            var observed=actor instanceof AuraFighter f?f.crossing():
                actor instanceof MageHunter h?h.crossing():null;
            var recovery=observed==null?null:observed.recovery();
            var rate=mc.level.tickRateManager();
            return new Frame(mc.level.getGameTime(),!rate.runsNormally() && !rate.isSteppingForward(),
                observed!=null,observed==null?-1:observed.start(),observed==null?-1:observed.reaction(),
                recovery==null?-1:recovery.time());
        });
    }

    /** A periodic level-time packet and the end of a one-step freeze
     * can cross. Re-announce only the unchanged server clock. Actor
     * identity, launch and contact must arrive through normal tracking. */
    private void photo(String name,long tick,int t){
        photo(name,tick,t,fighter.getId(),road,mark);
    }

    private void photo(String name,long tick,int t,int id,RoadCombat owner,int signal){
        long expected=tick-t;
        Frame frame=null;
        for(int poll=0;poll<16;poll++){
            if(poll==0 || poll%4==0 && frame.tick()!=tick){
                server(()->{
                    check(level.getGameTime()==tick && owner.start()==expected && owner.reaction()==signal,
                        "server changed during capture "+name+" "+t);
                    player().connection.send(new ClientboundSetTimePacket(level.getGameTime(),java.util.Map.of()));
                });
                if(poll!=0)System.out.println("ROAD CLOCK "+name+" "+t+" want "+tick+" saw "+frame);
            }
            client.waitTicks(1);
            frame=observe(id);
            if(frame.matches(tick,expected,signal)){
                client.takeScreenshot(TestScreenshotOptions.of("road_"+name+"_"+String.format(Locale.ROOT,"%03d",t))
                    .disableCounterPrefix());
                return;
            }
        }
        throw new AssertionError("ROAD FRAME "+name+" age "+t+" actor "+id+" tick "+tick+
            " start "+expected+" signal "+signal+" observed "+frame);
    }

    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }

    @Override protected void record(){
        square("road",17);
        gallery();
        gate();
        approach();
        recordEnemy("crown",false,false);
        recordEnemy("sidestep",false,true);
        recordEnemy("hook",true,false);
        recordEnemy("escape",true,true);
        for(var test:Defence.values())faceGuard(test);
        live();
        playerGuard();
    }
}
