package dev.wildercord.wildlife;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

/** Two floors per native run. Rehearse all 32 sequences against a
 * survival partner and verify the handoff back to the companion body. */
abstract class ShrineDuelGallery extends TimedGallery {
    private final ShrineCatRules.Variant[] floors;
    private ShrineCatRules.Variant house;
    private boolean wall, trialEnded;
    private double startWidth;
    private int didYield;
    protected ShrineDuelGallery(ShrineCatRules.Variant... floors){this.floors=floors;}

    @Override protected void record(){
        int extras=0;
        for(var floor:floors){
            house=floor;
            for(int slot=1;slot<=8;slot++)runAction(slot,ShrineKata.of(house,slot));
            var first=ShrineKata.of(house,1);
            tryMove(1,house.key+"_yield",first.contact(0),first.contact(0),first.duration());
            extras++;
            if(house==ShrineCatRules.Variant.KURO){
                var chase=ShrineKata.of(house,3);
                tryMove(3,"covered",chase.contact(0),chase.contact(0),chase.duration());
                extras++;
            }
        }
        total(20*floors.length+extras);
        check(didYield==floors.length,"No return to the companion model");
    }

    @Override protected void enter(){
        double range=action==null && event.equals("covered")?7.92:action==null?3.91:5.82;
        challenger(origin.add(0,0,range));
        var cat=ShrineCatContent.SHRINE_CAT.create(level,EntitySpawnReason.COMMAND);
        check(cat!=null,"Missing guardian");
        trialEnded=false;
        actor=cat;
        startWidth=cat.getBbWidth();
        cat.snapTo(origin.x,origin.y,origin.z,0,0);
        cat.configureGuardian(house,center,center);
        check(cat.getBbWidth()>startWidth*1.66 && cat.getBbHeight()>=1.35F,"Trial silhouette lost");
        cat.setYRot(0);cat.setYBodyRot(0);cat.setYHeadRot(0);cat.setOnGround(true);
        if(ShrineKata.late(slot))cat.setHealth(cat.getMaxHealth()*.4F);
        check(level.addFreshEntity(cat),"Guardian spawn failed");
        cat.setTarget(target);
        cat.challenge(level,target,slot);
        camera(-5.3,2.88,9.52,0,1.04,2.47);
        if(action==null && !damage && event.equals("covered"))barrier(true);
        if(action==null && house==ShrineCatRules.Variant.KURO && slot==1)
            moveTarget(origin.add(0,0,3.12));
    }

    private void barrier(boolean build){
        wall=build;
        for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)
            level.setBlockAndUpdate(center.offset(x,y,3),(build?Blocks.DEEPSLATE:Blocks.AIR).defaultBlockState());
    }

    @Override protected boolean eyeLevel(){return slot>=5;}
    @Override protected int move(){return ((ShrineCat)actor).kata();}

    @Override protected void step(int age){
        if(damage)return;
        if(event.equals("covered")) {
            check(actor.getZ()-origin.z<2.92,"Ran through a wall");
            return;
        }
        if(age==warning-5) {
            ShrineCat cat=(ShrineCat)actor;
            check(cat.hurtServer(level,level.damageSources().playerAttack(target),cat.getMaxHealth()),"Failed yield");
            check(cat.getRole()==ShrineCatRules.ROLE_CLEARED && cat.isAlive() && move()==0,"Guardian did not yield");
            check(Math.abs(cat.getBbWidth()-startWidth)<.01,"Companion did not regain original width");
            didYield++;
            trialEnded=true;
        }
        if(age>=warning)check(trialEnded && move()==0,"Struck after yield");
    }

    @Override protected void leave(){
        if(wall)barrier(false);
        super.leave();
    }
}
