package dev.wildercord.aura.world;

import java.util.Locale;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The private clock of a resident. Food, rest and progress use fixed
 * point units. Public whole numbers change infrequently on the wire.
 * Hunger and exhaustion change priorities. They never kill an unloaded
 * pupil or erase training because the player left the area.
 */
public final class DiscipleLife {
    public enum Mood {
        CONTENT, FAMISHED, TIRED, PROUD, GLAD, LONELY;
        public String id(){return name().toLowerCase(Locale.ROOT);}
    }
    public static final int MEAL=20, REST=100, MAX=100;
    private int food,rest,skill;
    private int work,lessons,meals,nights;
    private long lastSleep=Long.MIN_VALUE,lastMeal=Long.MIN_VALUE,lastWork=Long.MIN_VALUE;
    private long cheerfulUntil,proudUntil;
    private long leftBed=Long.MIN_VALUE;
    private final int start;
    private boolean asleep;

    public DiscipleLife(SectCast pupil,int seed){
        start=initial(pupil);
        skill=start*100;
        food=(13+Math.floorMod(seed+pupil.ordinal()*3,7))*1000;
        rest=(71+Math.floorMod(seed*7+pupil.ordinal()*11,26))*100;
    }

    public static int initial(SectCast pupil){
        return switch(pupil){
            case NOVICE -> 9;
            case COPYIST -> 15;
            case ORCHARD -> 11;
            case SPRINTER -> 21;
            case VOTARY -> 25;
            case RUNNER -> 14;
            case SLEEPER -> 18;
            case DANCER -> 13;
            case HERBALIST -> 10;
            case WANDERER -> 26;
            case ANGLER -> 12;
            case READER -> 17;
            case INTERMEDIATE -> 35;
            case INNER -> 52;
            case RINGER -> 39;
            case SENTINEL -> 57;
            case INSTRUCTOR -> 76;
            case ELDER -> 89;
            case ARCHIVIST -> 44;
            case SWEEPER -> 31;
            case GARDENER -> 29;
        };
    }

    public int food(){return food/1000;}
    public int rest(){return rest/100;}
    public int strength(){return skill/100;}
    public int growth(){return strength()-start;}
    public int lessons(){return lessons;}
    public int meals(){return meals;}
    public int nights(){return nights;}
    public boolean hungry(){return food()<6;}
    public boolean tired(){return rest()<19;}
    public boolean full(){return food>=19000;}
    public boolean rested(){return rest>=9400;}
    public boolean ateRecently(long now){return lastMeal!=Long.MIN_VALUE && now-lastMeal<1200;}
    public boolean upEarly(long now){return leftBed!=Long.MIN_VALUE && now-leftBed<300;}
    public int effective(){
        int ready=55+Math.min(20,food()*2)+Math.min(25,rest()/2);
        return Math.max(1,strength()*ready/100);
    }
    public Mood mood(long now){
        if(hungry())return Mood.FAMISHED;
        if(tired())return Mood.TIRED;
        if(now<proudUntil)return Mood.PROUD;
        if(now<cheerfulUntil)return Mood.GLAD;
        return Mood.CONTENT;
    }
    void catchBreath(int points){rest=Math.clamp((long)rest+Math.max(0,points)*100L,0,REST*100);}
    public void brighten(long now){cheerfulUntil=now+4800;}
    public boolean feed(int nutrition,long now){
        if(nutrition<=0 || full())return false;
        food=Math.min(MEAL*1000,food+Math.min(20,nutrition)*1000);
        rest=Math.min(10000,rest+260);
        lastMeal=now;
        meals++;
        return true;
    }
    public int improve(int amount,long now){
        if(amount<=0)return 0;
        int old=strength();
        skill=Math.min(MAX*100,skill+Math.min(1000,amount));
        if(strength()>old)proudUntil=now+3600;
        return strength()-old;
    }
    /** A lighter load leaves enough breath for practice later. The
     * partner still has to finish the errand before any progress counts. */
    void together(Friendship.Outing kind,long now){
        switch(kind){
            case FIELD -> { catchBreath(6); improve(24,now); }
            case BROOM, COOK -> catchBreath(4);
            case TABLE -> catchBreath(2);
            case SKY -> catchBreath(8);
        }
        brighten(now);
    }
    public void lesson(long now){
        lessons++;
        improve(125,now);
        rest=Math.max(0,rest-380);
        food=Math.max(0,food-750);
    }

    /** Per active second. An ordinary day costs about one hot meal.
     * Sleep, sitting, still work, travel and exercise cost different amounts. */
    public void live(SectDuty duty,long now,long day){
        int drain=7,fatigue=7;
        boolean sleeping=duty==SectDuty.SLEEP;
        if(sleeping){
            if(!asleep && day!=lastSleep){
                nights++;
                lastSleep=day;
            }
            drain=2;
            fatigue=-39;
        }else if(duty==SectDuty.SNOOZE || duty==SectDuty.VIGIL){
            fatigue=duty==SectDuty.SNOOZE?-26:-5;
            drain=4;
        }else if(duty==SectDuty.HUNT || duty==SectDuty.CREEL || duty==SectDuty.HAUL || duty==SectDuty.PROVISIONS || duty==SectDuty.WATER || duty==SectDuty.FETCH){
            drain=17;
            fatigue=13;
        }else if(duty==SectDuty.TRAVEL){
            drain=13;
            fatigue=10;
        }else if(duty==SectDuty.DRILL){
            drain=19;
            fatigue=16;
        }else if(duty==SectDuty.GARDEN || duty==SectDuty.SWEEP || duty==SectDuty.DELIVER){
            drain=11;
            fatigue=9;
        }
        if(asleep && !sleeping)leftBed=now;
        asleep=sleeping;
        food=Math.max(0,food-drain);
        rest=Math.clamp(rest-fatigue,0,10000);
        if(lastWork!=day){work=0;lastWork=day;}
        if(duty==SectDuty.DRILL && !tired() && !hungry() && work<60){
            work++;
            improve(1,now);
        }
    }

    /** Complete a skipped night for someone actually in bed. */
    public void sleptThroughDawn(){if(asleep)rest=10000;}

    public void write(ValueOutput out){
        out.putInt("Nutrition",food);
        out.putInt("Rested",rest);
        out.putInt("Practice",skill);
        out.putInt("Lessons",lessons);
        out.putInt("Nights",nights);
        out.putInt("Dinners",meals);
        out.putInt("DailyDrill",work);
        out.putLong("LastSleep",lastSleep);
        out.putLong("LastMeal",lastMeal);
        out.putLong("WorkDay",lastWork);
        out.putLong("GladUntil",cheerfulUntil);
        out.putLong("ProudUntil",proudUntil);
        out.putLong("RoseAt",leftBed);
        out.putBoolean("InBed",asleep);
    }

    public void read(ValueInput in){
        food=Math.clamp(in.getIntOr("Nutrition",food),0,20000);
        rest=Math.clamp(in.getIntOr("Rested",rest),0,10000);
        skill=Math.clamp(in.getIntOr("Practice",skill),start*100,10000);
        lessons=Math.max(0,in.getIntOr("Lessons",0));
        nights=Math.max(0,in.getIntOr("Nights",0));
        meals=Math.max(0,in.getIntOr("Dinners",0));
        work=Math.clamp(in.getIntOr("DailyDrill",0),0,60);
        lastSleep=in.getLongOr("LastSleep",Long.MIN_VALUE);
        lastMeal=in.getLongOr("LastMeal",Long.MIN_VALUE);
        lastWork=in.getLongOr("WorkDay",Long.MIN_VALUE);
        cheerfulUntil=in.getLongOr("GladUntil",0);
        proudUntil=in.getLongOr("ProudUntil",0);
        leftBed=in.getLongOr("RoseAt",Long.MIN_VALUE);
        asleep=in.getBooleanOr("InBed",false);
    }
}
