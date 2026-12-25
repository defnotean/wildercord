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

    protected abstract void step(int t);

    @Override protected final void reactive() {
        int t=age();
        step(t);
        if(target.getHealth()<HEALTH) {
            check(t>=first,event+" early at "+t);
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,event+" attribution");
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
