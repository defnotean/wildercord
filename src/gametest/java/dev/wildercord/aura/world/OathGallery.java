package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

/** Rehearse every injury separately, including late attacks in a combo.
 * The partner starts out of the way of any earlier blow, then crosses
 * a known point on this stroke or moves outside it for the repeat. */
abstract class OathGallery extends TimedGallery {
    protected final OathForm.House house;
    private int beat,trigger;
    private double x,z;
    private OathForm form;
    private boolean wall;

    OathGallery(OathForm.House house){this.house=house;}

    protected final void attempt(int id,int stroke,String name,double across,double along){
        x=across;z=along;beat=stroke;
        form=new OathForm(house,id);
        int tell=switch(house){
            case BASTION -> OathboundBastionRules.tellTicks(id,false);
            case CHAMPION -> OathboundBladeChampionRules.tellTicks(id,false);
            case FALCON -> OathboundHalberdierRules.tellTicks(id,false);
            case MARSHAL -> OathboundBannerMarshalRules.tellTicks(id,false);
        };
        trigger=form.counter()?tell+2:0;
        if(form.counter())tell=trigger+OathForm.ANSWER_TELL;
        int start=form.start(tell,beat);
        tryMove(id,name,start,form.bone(beat)==null?form.contact(tell,beat):start+1,form.through(tell)+5);
    }

    @Override protected void enter(){
        challenger(origin.add(0,0,form.counter()?3.2:12.47));
        actor=switch(house) {
            case BASTION -> AuraWorld.OATHBOUND_BASTION.create(level,EntitySpawnReason.COMMAND);
            case CHAMPION -> AuraWorld.OATHBOUND_BLADE_CHAMPION.create(level,EntitySpawnReason.COMMAND);
            case FALCON -> AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.COMMAND);
            case MARSHAL -> AuraWorld.OATHBOUND_BANNER_MARSHAL.create(level,EntitySpawnReason.COMMAND);
        };
        check(actor!=null,"Missing "+house);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);
        actor.setYHeadRot(0);
        actor.setOnGround(true);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),"Spawn failed");
        actor.setTarget(target);
        switch(actor) {
            case OathboundBastion b -> b.startMove(level,slot,null);
            case OathboundBladeChampion c -> c.startMove(level,slot,null);
            case OathboundHalberdier h -> h.startMove(level,slot,null);
            case OathboundBannerMarshal m -> m.startMove(level,slot,null);
            default -> throw new AssertionError("Wrong actor");
        }
        if(!damage && event.equals("behind_a_wall"))barrier(true);
        double travel=form.travel();
        camera(-4.84,2.64,7.66+Math.max(travel,0),0,1.38,1.4+travel*.5);
    }

    @Override protected int move(){return ((OathForm.Knight)actor).move();}

    private void barrier(boolean build){
        wall=build;
        for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)
            level.setBlockAndUpdate(center.offset(x,y,3),(build?Blocks.DEEPSLATE:Blocks.AIR).defaultBlockState());
    }

    @Override protected void step(int t){
        if(form.counter() && t==trigger){
            check(actor.hurtServer(level,level.damageSources().playerAttack(target),7),"Guard did not register");
            check(((OathForm.Knight)actor).answer(0)>=0,"Guard did not answer");
        }
        if(t==warning-4) {
            if(damage || wall) moveTarget(origin.add(x,0,z));
            else if(event.startsWith("tempest_whirl"))moveTarget(origin.add(0,0,-4.91));
            else if(event.equals("guillotine_slam"))moveTarget(origin.add(1.73,0,z));
            else if(event.startsWith("storm_jab_1"))moveTarget(origin.add(1.27,0,1.25));
            else if(event.equals("severing_arc"))moveTarget(origin.add(0,1.27,z));
            else if(event.equals("consecrated_ground"))moveTarget(origin.add(0,0,1.27));
            else moveTarget(origin.add(8.86,0,-2));
        }
        if(wall)check(actor.getZ()-origin.z<2.65,"Crossed the wall");
        int end=form.bone(beat)==null?first:warning+form.span();
        if(damage && t>end)throw new AssertionError(event+" missed its own beat at "+end);
        if(!damage && t>end)check(target.getHealth()==HEALTH,"Recovery hit");
    }

    @Override protected void photograph(){
        until(()->age()>=warning-(beat==0 && !form.counter()?8:4),145);
        shot("tell_"+event);
        until(()->done || age()>=warning+(form.span()+1)/2,110);
        shot("hit_"+event);
    }

    @Override protected void survey(){
        if(beat>0 || wall)return;
        server(()->camera(.23,0,4.8+Math.max(0,form.travel()),0,1.32,.87));
        until(()->done || age()>=warning-(form.counter()?4:7),130);
        shot("sight_"+event);
    }

    @Override protected void leave(){
        if(wall)barrier(false);
        super.leave();
    }
}
