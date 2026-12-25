package dev.wildercord.aura.world;

import dev.wildercord.gametest.ScoreGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class WildGalleryTest extends ScoreGallery {
    private boolean glade, hot;
    private String event;
    private int warning,first,last;

    @Override protected void record() {
        for(int i=1;i<=12;i++){
            var form=WildDance.tomb(i,0);
            if(form!=null)runAction(i,form);
        }
        tryMove(SwordTombRules.HANDS,"hands",32,32,34);
        tryMove(SwordTombRules.LISTEN,"silence",38,38,40);
        tryMove(SwordTombRules.RAMPART,"rampart",18,18,36);
        glade=true;
        for(int i=1;i<21;i++){
            var form=WildDance.glade(i,false);
            if(form!=null)runAction(i,form);
        }
        tryMove(AshenStagRules.CHARGE,"charge",14,15,25);
        tryMove(AshenStagRules.LOCK,"lock",16,17,20);
        tryMove(AshenStagRules.RAKE,"rake",32,32,56);
        tryMove(AshenStagRules.SMOKE,"pall",12,23,29);
        tryMove(AshenStagRules.STAMPEDE,"runners",18,32,47);
        tryMove(AshenStagRules.KINDLE,"pyre",30,30,49);
        hot=true;
        tryMove(AshenStagRules.STAMPEDE,"returning",48,62,75);
        tryMove(AshenStagRules.RUSH,"rush",16,17,25);
        check(expected==26 && hits==expected && dodges==expected,"Wild coverage "+hits+"/"+dodges+" expected "+expected);
        System.out.println("Wild confirmed "+hits+" contacts and "+dodges+" escapes");
    }
    private void tryMove(int id,String name,int tell,int earliest,int stop){
        event=name;warning=tell;first=earliest;last=stop;
        runAction(id,null);
    }

    @Override protected void enter() {
        challenger(origin.add(0,0,4));
        if(glade){
            var deer=Guardians.ASHEN_STAG.create(level,EntitySpawnReason.COMMAND);
            actor=deer;
            deer.bind(center,0,BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19)));
            deer.setKindled(hot);
        }else{
            var keeper=SwordTombs.KEEPER.create(level,EntitySpawnReason.COMMAND);
            actor=keeper;
            keeper.bind(center,center);
        }
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        if(action==null && event.equals("rampart") && !damage) {
            wall(true);
            moveTarget(origin.add(0,0,8.5));
        }
        if(actor instanceof Gravekeeper keeper) keeper.begin(level,slot,target);
        if(actor instanceof AshenStag deer) deer.begin(level,slot==AshenStagRules.RUSH?AshenStagRules.CHARGE:slot,target,false);
        if(glade && slot==AshenStagRules.STAMPEDE) camera(-5.4,3.8,18.1,0,1.4,3);
        else camera(-7.7,4,glade&&slot==AshenStagRules.BUCK?-12:13,0,1.53,glade&&slot==AshenStagRules.BUCK?-1.4:1.8);
    }
    @Override protected int move() {
        return actor instanceof Gravekeeper keeper?keeper.move():((AshenStag)actor).move();
    }
    @Override protected void photograph() {
        until(() -> age()>=warning-4,96);
        shot("tell_"+event);
        if(event.equals("runners") || event.equals("returning")){
            until(() -> age()>=warning+9,48);
            shot("herd_"+event);
            server(()->camera(-6,.46,11,0,1.6,3));
        }
        until(() -> done || age()>=first,68);
        shot("hit_"+event);
    }
    @Override protected void reactive() {
        int t=age();
        if(event.equals("silence") && t==20)moveTarget(origin.add(0,0,5));
        if(event.equals("returning")){
            if(t==3)moveTarget(origin.add(0,0,6.5));
            if(t==48 && !damage)moveTarget(origin.add(0,0,4));
        }else if(!damage){
            switch(event){
                case "rampart" -> {}
                case "hands" -> { if(t==22)moveTarget(origin.add(0,0,8)); }
                case "silence" -> { if(t==27)moveTarget(origin.add(-5,0,5)); }
                case "pall" -> { if(t==16)moveTarget(origin.add(5,0,5)); }
                case "runners" -> { if(t==4)moveTarget(origin.add(0,0,6.5)); }
                case "rake" -> { if(t==29)moveTarget(origin.add(7,0,-6)); if(t==42)moveTarget(origin.add(-9,0,-3)); }
                case "pyre" -> { if(t==6)moveTarget(origin.add(12,0,-11)); }
                default -> { if(t==4)moveTarget(origin.add(5,0,4)); }
            }
        }
        if(target.getHealth()<HEALTH){
            check(t>=first,event+" early at "+t);
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,event+" attribution");
            confirmed(true,event+" at "+t);done=true;
        }else if(t>=last){
            confirmed(false,event+" at "+t+" state "+move());done=true;
        }
    }
    private void wall(boolean up) {
        for(int x=-2;x<=2;x++)for(int y=0;y<5;y++)
            level.setBlockAndUpdate(center.offset(x,y,6),(up?Blocks.STONE:Blocks.AIR).defaultBlockState());
    }
    @Override protected void leave() {
        if(action==null && event.equals("rampart") && !damage) {
            check(move()==SwordTombRules.WALLED,"Wall did not trap the keeper");
            wall(false);
        }
        System.out.println("WILD "+(action==null?event:action.clip())+" hit="+damage+" hp="+target.getHealth()+" age="+age());
    }
}
