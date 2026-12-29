package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Two real paths. Give the follower a few steps to catch up after a
 * corner. A stationary visitor, a shove or a teleport earns no walk. */
final class CourtWalk {
    enum Place {
        STONES("the practice stones","I used to count the feet behind me. There were never as many as I thought."),
        STEPS("the steps by the hall","I always take the long way here when I need to think."),
        WEST("the west rooms","I can tell who's up by the sound of the doors."),
        EAST("the east rooms","The best news always gets here just ahead of supper."),
        TABLE("the kitchen path","If we wander in now they'll hand us a knife and a sack of roots."),
        WATER("the pond","Give the surface a moment. You can see a second sky in there."),
        BELL("the bell walk","Right here you can feel the last note in your ribs."),
        GARDEN("the garden path","I like to leave the weeds with little white flowers. Don't tell."),
        GATE("the gate","All those roads, and here we are taking the same one.");
        final String name,thought;
        Place(String name,String thought){this.name=name;this.thought=thought;}
        static Place at(int x,int z){
            if(x>=46 && z<=0)return TABLE;
            if(x>=46)return EAST;
            if(x<=-46)return WEST;
            if(x>=25 && z<=-20)return WATER;
            if(Math.abs(x)>=16 && z<=-19)return GARDEN;
            if(x>=7 && x<=20 && z>=19)return BELL;
            if(z<=-13)return GATE;
            return z>=12?STEPS:STONES;
        }
    }
    enum Moment {RAIN, QUIET, SUNSET, RETURN, STROLL}
    record Visit(Place place,Moment moment){
        String key(){return "walk/"+place.name()+"/"+moment.name();}
        static Visit parse(String subject){
            if(!subject.startsWith("walk/"))return null;
            String[] p=subject.split("/",-1);
            if(p.length!=3)return null;
            try{return new Visit(Place.valueOf(p[1]),Moment.valueOf(p[2]));}
            catch(IllegalArgumentException ex){return null;}
        }
        String recall(){
            return switch(moment){
                case RAIN->"Remember the walk in the rain by "+place.name+"? My cuffs took forever to dry.";
                case QUIET->"That quiet minute by "+place.name+" did me some good.";
                case SUNSET->"I keep thinking about the colour of the sky by "+place.name+".";
                case RETURN->"I like our little stretch by "+place.name+".";
                case STROLL->"I keep thinking about our walk by "+place.name+". Shall we go that way again?";
            };
        }
    }
    static Visit last(SectMember m,ServerPlayer guest){
        var book=Life.history(m).memories();
        var id=Life.identity(guest);
        for(int i=book.size()-1;i>=0;i--){
            var tale=book.get(i);
            if(tale.what()!=LifeHistory.Event.TRIP || !tale.other().equals(id))continue;
            var found=Visit.parse(tale.subject());
            if(found!=null)return found;
        }
        return null;
    }

    static final class Steps {
        private double path,following,total;
        double count(double walker,double host,double gap,boolean visible){
            if(!visible || gap>81 || !(walker>=0 && walker<=1.25 && host>=0 && host<=.9)){
                path=following=0;
                return total;
            }
            path=Math.min(3.25,path+walker);
            following=Math.min(3.25,following+host);
            double crossed=Math.min(.42,Math.min(path,following));
            path-=crossed;
            following-=crossed;
            return total+=crossed;
        }
    }
    private final Steps steps=new Steps();
    private final Visit earlier;
    private final int turns;
    private Vec3 leader,follower;
    private Place here;
    private boolean raining,dusk,quiet;
    private int stopped;
    CourtWalk(SectMember m,ServerPlayer guest){
        earlier=last(m,guest);
        turns=Friendship.of(guest,m).walks();
        pause(m,guest);
    }
    void pause(SectMember m,ServerPlayer p){
        leader=p.position();
        follower=m.position();
    }
    double advance(SectMember m,ServerPlayer p,long now,int line){
        double gap=p.distanceToSqr(m);
        boolean seen=gap<=81 && Math.abs(p.getY()-m.getY())<=3 && m.hasLineOfSight(p);
        double walker=leader.subtract(p.position()).horizontalDistance();
        double host=follower.subtract(m.position()).horizontalDistance();
        double total=steps.count(walker,host,gap,seen);
        if(seen && total>5){
            var spot=m.blockPosition().subtract(BlockPos.of(m.address()));
            here=Place.at(m.across(spot),m.inward(spot));
            raining|=m.level().isRainingAt(m.blockPosition());
            dusk|=SectDay.sunset(m.level().getOverworldClockTime()) && m.level().canSeeSky(m.blockPosition());
        }
        if(line>=2 && !quiet && p.isShiftKeyDown() && seen && gap<15 && walker<.045 && host<.06){
            if(++stopped>=14){
                quiet=true;
                m.getLookControl().setLookAt(p,20,15);
                p.sendOverlayMessage(Component.literal("You stay a little while together."));
                m.life().brighten(now);
            }
        }else stopped=0;
        pause(m,p);
        return total;
    }
    private static Component old(String name,Object... args){
        return Component.translatable("sect.wildercord.company."+name,args);
    }

    void speak(SectMember m,ServerPlayer p,long now,int line){
        Component words;
        boolean privateLine=false;
        if(line==0 && earlier!=null){
            words=Component.literal(earlier.recall());
            privateLine=true;
        }else if(line==0){
            words=old("walk_open",p.getName());
        }else if(line==1){
            // The first confidence names a particular friend.
            privateLine=turns%3==0;
            words=switch(turns%3){
                case 0->old("walk."+m.person().rig(),m.person().friend().nameIn(m.campus()));
                case 1->Component.literal(school(SchoolCadence.of(MastersRules.schoolId(m.school()))));
                default->Component.literal(habit(m.person()));
            };
            p.sendOverlayMessage(Component.literal("Pause and crouch for quiet company."));
        }else if(quiet)return;
        else if(raining)words=Component.literal("I'm already wet through. We can take the long way.");
        else if(dusk)words=Component.literal("I always mean to look up before the light goes. I'm glad we stopped.");
        else if(here==null)words=old("walk_home");
        else if(earlier!=null && earlier.place==here)words=Component.literal("We keep coming back to the same patch of ground.");
        else words=Component.literal(here.thought);
        // Another visitor should not learn what these two shared.
        if(privateLine)p.sendSystemMessage(m.getName().copy().append("  ").append(words));
        else m.tell(words,now+84);
    }
    void remember(SectMember m,ServerPlayer p){
        if(here==null)return;
        var moment=quiet?Moment.QUIET:raining?Moment.RAIN:dusk?Moment.SUNSET:
            earlier!=null && earlier.place==here?Moment.RETURN:Moment.STROLL;
        Life.remember(m,p,LifeHistory.Event.TRIP,new Visit(here,moment).key());
    }

    static String school(SchoolCadence school){
        return switch(school){
            case EMBER->"I still smell the forge in my hair when I get into bed.";
            case GALE->"When the wind turns I start walking faster. Tell me if I do it again.";
            case STONE->"I wore the sole off my left shoe learning to stop. The right one still looks new.";
            case RIME->"In winter I can see how long I hold my breath. That's how I caught myself doing it.";
            case THUNDER->"Everyone likes the crack. Listen for the intake of breath just before it.";
            case VERDANT->"I learnt to turn my wrist by unwinding vines from the garden gate.";
            case HOLLOW->"I used to spend hours trying to make my steps silent. On gravel, of all things.";
            case STARLIT->"I used to think the high guard was for pointing out constellations.";
            case HOURGLASS->"Try leaving an extra beat between steps. I always feel like I've forgotten something.";
            case CRIMSON->"After a drill I can still hear my pulse under my collar.";
            case TIDE->"We count the space between waves here. I catch myself doing it with footsteps.";
            case IRON->"My first practice blade rattled. I thought it was the guard. It was my hand.";
            case DUNE->"My heel keeps a little pile of grit for me to find when I take my boots off.";
            case ECHO->"Every footfall gets an answer in the hall. Sometimes I change step to hear it.";
            case DAWN->"I'm always tired by supper. I still get up before first light.";
            case VENOM->"I keep wanting to show the second strike. That's exactly what gives it away.";
        };
    }

    static String habit(SectCast who){
        return switch(who){
            case NOVICE->"I say the names of the knots to myself when I walk. It's easier than counting.";
            case COPYIST->"I wish I could keep the little drawings people leave in the margins.";
            case ORCHARD->"If you find a bruised pear, bring it to me. They're perfect in porridge.";
            case SPRINTER->"I keep looking for a finish line. Walk on my outside so I can't run off.";
            case VOTARY->"I carry a wick in my pocket. It feels wrong to walk past an empty lamp.";
            case RUNNER->"I know whose letter it is by the fold. I've never had to open one.";
            case SLEEPER->"I can fall asleep anywhere except the moment somebody tells me to.";
            case DANCER->"You take three steps to my four. I could make a turn out of that.";
            case HERBALIST->"Rub a mint leaf over your fingers after sorting roots. It helps with the smell.";
            case WANDERER->"I used to take every road out. Lately I know the turns that bring me home.";
            case ANGLER->"Some days I don't bait the hook. I just want to sit there undisturbed.";
            case READER->"I keep finding pressed leaves in the books. I envy whoever had time to gather them.";
            case INTERMEDIATE->"I tie my sash twice. Once for practice and once for the walk back.";
            case INNER->"Do you ever wish people would ask what you still find difficult?";
            case RINGER->"Even on a day off, my fingers start reaching for the rope.";
            case SENTINEL->"If I walk on the inside I can let someone else watch the gate.";
            case INSTRUCTOR->"I can tell when the class is getting tired. Everyone starts watching the same foot.";
            case ELDER->"I used to know every name on the roll. Now I make them walk with me.";
            case ARCHIVIST->"I save the clean scraps of paper. People think I don't notice when they go missing.";
            case SWEEPER->"I leave one line of dust at the threshold. It tells me who's been through.";
            case GARDENER->"I grow one row just for the birds. They still prefer the other ones.";
        };
    }
}
