package dev.wildercord.trials;

import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Real attacks in the same controlled arena as the co-op fields.
 * Observe the server health every tick, including windup and recovery.
 * Only the challenger, camera and wall are moved by this fixture. */
public final class TrialSteelGalleryTest extends TrialStage {
    private enum Route { STAND, FAR, SIDE, INSIDE, BLOCKED, FAULT, JUMP, CORNER }
    private TrialStroke arm;
    private Route route;
    private Vec3 start;
    private float hp,drive;
    private long began;
    private boolean started,done;
    private int blows,waves,completed;

    @Override protected void record(){
        for(var guardian:List.of(TrialScore.KHARVOK,TrialScore.VAELKHOR)){
            for(var pass:Route.values()){
                if(guardian==TrialScore.KHARVOK && pass==Route.INSIDE) continue;
                if(guardian==TrialScore.VAELKHOR && (pass==Route.FAULT || pass==Route.JUMP || pass==Route.CORNER))continue;
                server(()->stage(guardian,pass));
                until(()->started,56);
                String key=arm.clip+"_"+pass.name().toLowerCase(java.util.Locale.ROOT);
                until(()->age()>=arm.tell*.52,35);
                shot(key+"_intent");
                if(pass==Route.STAND || pass==Route.FAR){
                    until(()->age()>=arm.tell-1,27);
                    shot(key+"_brace");
                }
                until(()->age()>=arm.tell+4,26);
                shot(key+"_edge");
                if(guardian==TrialScore.KHARVOK && (pass==Route.JUMP || pass==Route.FAULT || pass==Route.CORNER)){
                    until(()->age()>=arm.through+8,30);
                    shot(key+"_cracks");
                }
                until(()->done,65);
                server(()->{
                    clear();
                    if(pass==Route.BLOCKED)wall(false);
                });
            }
        }
        check(completed==12,"Trial melee routes "+completed);
        System.out.println("Trial steel confirmed "+completed+" paths with two walls and independent ground reaction");
    }

    private long age(){return level.getGameTime()-began;}
    private boolean forge(){return arm==TrialStroke.HAMMER;}
    private boolean longStep(){return route==Route.FAR || route==Route.BLOCKED;}

    private void stage(TrialScore boss,Route pass){
        arm=boss==TrialScore.KHARVOK?TrialStroke.HAMMER:TrialStroke.HALBERD;
        route=pass;
        hp=HEALTH;
        blows=waves=0;
        started=done=false;
        guardian(boss,2,pass==Route.FAR);
        if(longStep())moveTarget(origin.add(0,0,6.41));
        if(pass==Route.SIDE || pass==Route.INSIDE)camera(.23,.06,6.74,0,1.94,0);
        else if(pass==Route.CORNER || pass==Route.JUMP)camera(-6.9,7.8,9.33,0,.4,3.16);
        else if(pass==Route.FAR || pass==Route.BLOCKED)camera(-10.46,1.03,8.65,0,1.96,3.11);
        else camera(-6.46,2.71,9.94,0,1.93,1.41);
    }

    private void wall(boolean present){
        for(int h=0;h<7;h++) for(int x=-5;x<=5;x++)level.setBlockAndUpdate(
            center.offset(x,h,4),(present?Blocks.STONE_BRICKS:Blocks.AIR).defaultBlockState());
    }

    @Override protected void verifyTick(){
        if(done)return;
        check(target.isAlive() && actor.isAlive(),arm+" lost participant");
        if(!started){
            if(move()<2)return;
            check(move()==2,arm+" started "+move());
            started=true;
            began=level.getGameTime();
            start=actor.position();
            drive=actor instanceof VaelkhorBoss v?v.drive():((KharvokBoss)actor).drive();
            if(longStep())check(drive>.84,arm+" no lunge "+drive);
            if(route==Route.BLOCKED)wall(true);
        }
        int t=(int)age();
        String label=arm+" "+route+" age "+t;
        if(t==arm.tell-2){
            int last=actor instanceof KharvokBoss k?k.strokeLimit():((VaelkhorBoss)actor).strokeLimit();
            Vec3 anchor=actor instanceof KharvokBoss k?k.strokeStart():((VaelkhorBoss)actor).strokeStart();
            check(start.distanceToSqr(anchor)<.0001,label+" lost launch point");
            check((last<arm.through)==(route==Route.BLOCKED),label+" rehearsal limit "+last);
        }
        if(t==4)switch(route){
            case SIDE -> moveTarget(start.add(forge()?1.78:4.86,0,2.71));
            case INSIDE -> moveTarget(start.add(0,0,1.86));
            case JUMP, FAULT -> moveTarget(start.add(0,0,6.35));
            case CORNER -> moveTarget(start.add(2.63,0,4.6));
            default -> {}
        }
        int fracture=arm.through+KharvokRules.FRACTURE_TELL_TICKS;
        if(t==fracture-1 && route==Route.JUMP)moveTarget(start.add(0,.96,6.35));
        if(t==arm.through+1 && (route==Route.STAND || route==Route.FAR || route==Route.SIDE))
            moveTarget(actor.position().add(5.21,0,1.4));
        if(target.getHealth()<hp){
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,label+" attribution");
            if(arm.armed(t))blows++;
            else if(forge() && t==fracture)waves++;
            else throw new AssertionError(label+" damage outside window");
            hp=target.getHealth();
        }
        if(t<arm.duration){
            check(move()==2,label+" stopped");
            if(t>0)check(Math.abs(actor.getYRot())<.5,label+" retargeted "+actor.getYRot());
            return;
        }
        check(move()==0,label+" recovery");
        int hit=(route==Route.STAND || route==Route.FAR)?1:0;
        int wave=route==Route.FAULT?1:0;
        check(blows==hit && waves==wave,label+" metal "+blows+"/"+hit+" fracture "+waves+"/"+wave
            +" step "+drive+" offset "+actor.position().subtract(start)+" health "+hp);
        double actual=actor.position().subtract(start).horizontalDistance();
        if(route==Route.FAR)check(Math.abs(actual-drive)<.12,label+" did not travel "+actual+" vs "+drive);
        if(route==Route.BLOCKED)check(actual<drive-.1,label+" passed through wall");
        System.out.println("TrialSteel "+label+" steel "+blows+", fracture "+waves+", step "+actual);
        done=true;
        completed++;
    }
}
