package dev.wildercord.gametest;

/** Try a reactive move with a survival challenger, then repeat with an escape.
 * Keep checking the escape through the last possible impact. */
public abstract class TimedGallery extends ScoreGallery {
    protected String event;
    protected int warning,first,last;

    protected final void tryMove(int id,String name,int tell,int earliest,int stop) {
        event=name;warning=tell;first=earliest;last=stop;
        runAction(id,null);
    }

    @Override protected void photograph() {
        until(() -> age()>=warning-4,135);
        shot("tell_"+event);
        until(() -> done || age()>=first,135);
        shot("hit_"+event);
    }

    /** Countercheck selected moves from standing eye height. This is the
     * observer's view, independent of the server-side dodge path. */
    protected boolean eyeLevel() { return false; }

    @Override protected void survey() {
        if(!eyeLevel())return;
        server(() -> camera(.43,0,7.4,0,1.15,.8));
        if(action==null) {
            until(() -> done || age()>=warning-5,140);
            shot("sight_"+event);
        }else for(int i=0;i<action.beats().size();i++){
            int when=action.contact(i)-5;
            until(() -> done || age()>=when,140);
            shot("sight_"+action.clip()+"_"+i);
        }
    }

    protected abstract void step(int t);

    protected boolean attributed() {
        return target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor;
    }

    @Override protected final void reactive() {
        int t=age();
        step(t);
        if(done)return;
        if(target.getHealth()<HEALTH) {
            check(t>=first,event+" early at "+t);
            check(attributed(),event+" attribution");
            confirmed(true,event+" at "+t);done=true;
        }else if(t>=last) {
            confirmed(false,event+" at "+t+" state "+move());done=true;
        }
    }

    @Override protected void leave() {
        System.out.println(getClass().getSimpleName()+" "+(action==null?event:action.clip())+" hit="+damage+" hp="+target.getHealth()+" age="+age());
    }

    protected final void total(int count) {
        check(expected==count && hits==expected && dodges==expected,
            getClass().getSimpleName()+" coverage "+hits+"/"+dodges+" expected "+expected+" of "+count);
        System.out.println(getClass().getSimpleName()+" confirmed "+hits+" contacts and "+dodges+" escapes");
    }
}
