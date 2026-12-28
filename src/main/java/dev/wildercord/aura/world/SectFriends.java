package dev.wildercord.aura.world;

import java.util.Locale;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** These relationships belong to the people at one school. A visitor's
 * private friendship is deliberately kept in their own journal. */
public final class SectFriends {
    public enum Tie {
        UNEASY, ACQUAINTED, FRIENDS, CLOSE, KIN;
        public String id(){return name().toLowerCase(Locale.ROOT);}
    }
    private final SectCast owner;
    private final int[] trust=new int[SectCast.ROLL.size()];
    private final int[] meetings=new int[trust.length];
    private SectCast recent;
    // Old saves have counters but no transcript. Never invent a topic
    // for them, or for a conversation interrupted before its last line.
    private String discussed="";
    private boolean listener;
    private long lastSlot=Long.MIN_VALUE;
    private long lastScene=Long.MIN_VALUE;
    private int reunions;
    private long lastFix=Long.MIN_VALUE;

    public SectFriends(SectCast owner,int home){
        this.owner=owner;
        recent=owner.friend();
        for(var other:SectCast.ROLL){
            int a=Math.min(owner.ordinal(),other.ordinal());
            int b=Math.max(owner.ordinal(),other.ordinal());
            int seed=mix(home+a*443+b*983);
            int base=owner.friend()==other || other.friend()==owner?39:14;
            trust[other.ordinal()]=owner==other?0:base+Math.floorMod(seed,18);
        }
    }

    public int affinity(SectCast person){return trust[person.ordinal()];}
    public int meetings(SectCast person){return meetings[person.ordinal()];}
    public SectCast latest(){return recent;}
    public Tie tie(SectCast other){
        int n=affinity(other);
        return n<15?Tie.UNEASY:n<39?Tie.ACQUAINTED:n<61?Tie.FRIENDS:n<86?Tie.CLOSE:Tie.KIN;
    }
    public SectCast dearest(){
        var top=owner.friend();
        for(var next:SectCast.ROLL)if(affinity(next)>affinity(top))top=next;
        return top;
    }
    public int talks(){return reunions;}
    void adjust(SectCast person,int change){
        if(owner!=person)trust[person.ordinal()]=Math.clamp(affinity(person)+change,0,100);
    }

    /** A letter can bring together two people on the same roll, even
     * if they last met another classmate. The normal schedule still
     * decides when each is free to talk. */
    public static void shareLetter(SectMember a){
        var peer=a.person().friend();
        a.friends().adjust(peer,4);
        if(!(a.level() instanceof net.minecraft.server.level.ServerLevel l))return;
        var nearby=l.getEntitiesOfClass(SectMember.class,a.getBoundingBox().inflate(189,26,189),
            b->b.person()==peer && b.isAlive() && b.resident() && b.address()==a.address() &&
                b.campus()==a.campus() && b.school()==a.school());
        if(nearby.size()==1){
            var b=nearby.getFirst();
            b.friends().adjust(a.person(),4);
            b.life().brighten(l.getGameTime());
            b.updateFitness();
        }
    }

    static int mix(long input){
        int n=(int)(input^(input>>>32));
        n=(n^(n>>>15))*0x2c1b3c6d;
        n=(n^(n>>>12))*0x297a2d39;
        return n^(n>>>15);
    }

    /** Choose from people who are actually free now. Affinity makes
     * familiar company more likely but a new friend gets a chance.
     * Recent partners come back less often. */
    int preference(SectCast candidate,long slot,int campus){
        int choice=Math.floorMod(mix(slot*58831+campus+candidate.ordinal()*439L),123);
        return choice+affinity(candidate)*3/5+(meetings(candidate)==0?12:0)
            -(candidate==recent && reunions>0?36:0);
    }

    boolean free(long slot){return slot!=lastSlot;}
    static boolean exchange(SectFriends a,SectFriends b,long slot,int change){
        return exchange(a,b,slot,change,"");
    }
    static boolean exchange(SectFriends a,SectFriends b,long slot,int change,String subject){
        if(a.owner==b.owner || !a.free(slot) || !b.free(slot))return false;
        a.spoke(b.owner,slot,change);
        b.spoke(a.owner,slot,change);
        a.discussed=b.discussed=subject;
        a.listener=false;
        b.listener=true;
        return true;
    }
    /** Key in the visitor's language. This is the same exchange from
     * opposite sides of the table, even if one speaker later leaves. */
    public String recall(){
        if(recent==null || recent==owner || meetings(recent)==0 || discussed.isBlank())return "";
        if(!discussed.equals((listener?recent:owner).rig()) && !switch(discussed){
            case "quiet","quarrel","confide","news2","news3","news4","news5","news6" -> true;
            default -> false;
        })return "";
        return "heard."+discussed+"."+(listener?1:0);
    }
    private void spoke(SectCast other,long slot,int change){
        lastSlot=slot;
        recent=other;
        meetings[other.ordinal()]++;
        reunions++;
        adjust(other,change);
    }

    boolean resolve(SectCast other,long day,boolean repair){
        if((repair?lastFix:lastScene)==day)return false;
        if(repair)lastFix=day;
        else lastScene=day;
        adjust(other,repair?5:-3);
        return true;
    }

    void write(ValueOutput out){
        for(var next:SectCast.ROLL){
            out.putInt("Trust_"+next.rig(),affinity(next));
            out.putInt("Hours_"+next.rig(),meetings(next));
        }
        out.putInt("Companion",recent.ordinal());
        out.putString("LastSubject",discussed);
        out.putBoolean("Answered",listener);
        out.putLong("Conversation",lastSlot);
        out.putLong("Dispute",lastScene);
        out.putLong("Apology",lastFix);
        out.putInt("Talks",reunions);
    }
    void read(ValueInput in){
        for(var next:SectCast.ROLL){
            if(next==owner)continue;
            trust[next.ordinal()]=Math.clamp(in.getIntOr("Trust_"+next.rig(),affinity(next)),0,100);
            meetings[next.ordinal()]=Math.max(0,in.getIntOr("Hours_"+next.rig(),0));
        }
        recent=SectCast.at(in.getIntOr("Companion",owner.friend().ordinal()));
        discussed=in.getStringOr("LastSubject","");
        listener=in.getBooleanOr("Answered",false);
        lastSlot=in.getLongOr("Conversation",Long.MIN_VALUE);
        lastScene=in.getLongOr("Dispute",Long.MIN_VALUE);
        lastFix=in.getLongOr("Apology",Long.MIN_VALUE);
        reunions=Math.max(0,in.getIntOr("Talks",0));
    }
}
