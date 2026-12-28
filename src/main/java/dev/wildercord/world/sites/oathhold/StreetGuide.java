package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.FestivalStage.*;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;
import static dev.wildercord.world.sites.oathhold.Outfit.WAKE;

/** Loose leaves behind the city chart. Only the printed stop numbers
 * persist. The same read-only snapshot drives the open page and the
 * swallow. An active job belongs to a particular guild and city. */
final class StreetGuide {
    private StreetGuide(){}

    static long bells(ServerPlayer p,BlockPos home){
        var here=home==null?BlockPos.ZERO:p.blockPosition().subtract(home);
        return bells(FifthBell.score(p),Postbag.record(p),here);
    }
    static long bells(int n,long ledger,BlockPos here){
        long ink=n&0x3ffff;
        for(var b:BellMould.ALL)if(b.proof.earned(ledger))ink|=1L<<(18+b.slot);
        if(ready(ink)!=null)ink|=(long)GateLivery.ALL.indexOf(BellMould.closest(here))<<22;
        return ink;
    }
    private static boolean heard(BellMould b,long ink){return (ink&(1L<<(18+b.slot)))!=0;}
    private static BellMould ready(long ink){
        for(var b:BellMould.ALL)
            if(b.started((int)ink) && !b.active((int)ink) && heard(b,ink))return b;
        return null;
    }
    static int nextBell(long ink){
        int n=(int)ink;
        if(ready(ink)!=null)return 4+(n>>>22&7);
        for(var b:BellMould.ALL)if(!b.started(n) && heard(b,ink))return b.slot;
        for(var b:BellMould.ALL)if(b.started(n) && !b.active(n))return b.slot;
        for(var b:BellMould.ALL)if(!b.active(n))return b.slot;
        return 12;
    }
    static Stop bell(int i,long ink){
        int n=(int)ink;
        if(i<4){
            var b=BellMould.ALL.get(i);
            String hint=b.active(n)?b.benefit+". Crouch and use a bell, or /adventurer bells call.":
                !b.started(n)?"Under the "+b.corner()+" palace stair. Crouch and touch the lodestone with an empty hand. "+
                    (heard(b,ink)?"Your satchel already holds the sound.":"Listen for the "+b.boss+"."):
                heard(b,ink)?"The wax is ready. Take the sound to the gold drum on any gate bridge. "+
                    "Use /adventurer bells "+b.slug()+" for directions.":
                    b.boss+" · "+b.site+". /adventurer bells "+b.slug()+" for a bearing. "+b.entrance();
            return new Stop(b.die(),b.house.title,hint,b.active(n));
        }
        if(i==12){
            var q=DawnWitness.NESSA;
            return new Stop(new BlockPos(q.x,q.y,q.z),q.name,FifthBell.open(n)?
                FifthBell.after(n):FifthBell.voices(n)<4?
                "The keeper waits on the Exchange balcony. Bring one sound back from each foundry road. The watch needs all four.":
                "Above the supper tables, on the Exchange balcony. Tell Nessa you heard the fifth bell. Whose hand should get the key?",FifthBell.open(n));
        }
        var gate=GateLivery.ALL.get(i-4);
        var b=ready(ink);
        return new Stop(BellMould.face(gate),GateRoad.values()[(i-4)/2].badge+(gate.outer()?" · Outer drum":" · Inner drum"),
            b!=null?"Climb the tower to the bridge between the riggers and the rope loft. Touch the gold centre with an empty hand to cast "+b.house.title+".":
            FifthBell.voices(n)>0?"Touch the gold centre with an empty hand to see the little boat again. Every gate can play the voices you have cast.":
            "Take an impression from a foundry under the palace stairs. Bring back a sound from that road. All eight gate drums work.",
            FifthBell.voices(n)==4);
    }

    static final BlockPos BOARD=new BlockPos(136,1,50),ANVIL=new BlockPos(115,1,41);
    static long crews(ServerPlayer p,BlockPos home){
        long bits=read(p)&0x1fffff;
        var job=OathholdQuests.profile(p).activeJob().orElse(null);
        if(job!=null && home!=null && home.getX()==job.originX() && home.getZ()==job.originZ()){
            int active=switch(job.jobId()){
                case "shift_horseshoes" -> 1;
                case "clean_canal_cobwebs" -> 2;
                case "herb_poppies" -> 3;
                default -> 0;
            };
            bits|=(long)active<<21;
        }
        return bits;
    }
    static int nextCrew(long ink){
        int n=(int)ink;
        int task=n>>>21&3;
        if(task!=0)return task==1?4:3;
        for(var g:Outfit.ALL)if(partner(n,g)!=null && knots(n,g)==0)return g.ordinal();
        for(var g:Outfit.ALL)if(partner(n,g)==null)return g.ordinal();
        for(var g:Outfit.ALL)if(knots(n,g)<3)return g.ordinal();
        return 0;
    }
    static Stop crew(int i,long ink){
        int n=(int)ink;
        if(i==3){
            int jobs=0;
            for(var g:Outfit.ALL)if(knots(n,g)>0)jobs++;
            return new Stop(BOARD,"Hall of Adventurers",switch(n>>>21&3){
                case 2 -> "Find six cobwebs round this board. Sweep or break them for the Dandelions. Look above the doors too.";
                case 3 -> "Bring eight poppies for the infirmary to this board. The Briar Rose crew will pack a field dressing when you turn them in.";
                default -> "Choose work here, or ask a crewmate directly. Deliveries and shifts for Reedwake, cleaning and hunts for Dandelions, herbs and bouts for Briar Rose.";
            },jobs==3);
        }
        if(i==4)return new Stop(ANVIL,"The horseshoe anvil",
            (n>>>21&3)==1?"Six blows, with a short pause between them. Use the anvil under the blue roof. Ask a crewmate to walk with you.":
            "The blue awning. Sign with someone from Reedwake and ask for work. Their horses need shoes. One job buys passage to the Last Crossing.",knots(n,WAKE)>0);
        var group=Outfit.ALL.get(i);
        var f=partner(n,group);
        int k=knots(n,group);
        String hint=f==null?"Behind the adventurers' hall, under the "+switch(group){
            case WAKE -> "blue";case DANDELION -> "yellow";case ROSE -> "rose";
        }+" roof. Hear a story, sign with someone and ask for work. There are six people to choose from.":
            k==0?"Ask "+f.name()+" for work. "+UnderCanvas.work(group):
            f.name()+" · "+k+"/3. "+benefit(group,n);
        return new Stop(group.desk(),group.name,hint,k>0);
    }

    static int nextGame(int n){
        if((n&GAME)==0)return 0;
        if((n&LION)==0)return 1;
        if((n&TOLD)==0)return 2;
        if((n&STAR)==0)return 0;
        if((n&MOON)==0)return 1;
        return 2;
    }
    static Stop game(int i,int n){
        if(i==2){
            var p=SunTroupe.get(actor(true,0)).post();
            return new Stop(new BlockPos(p.lx(),p.ly(),p.lz()),"Ivy & Ash",
                (n&TOLD)!=0?(FeatherGame.sun(n)?"Scarlet":"Blue")+" ankle bells. /adventurer feather leap gives you "+
                    (gold(n)?"a minute of high jumps.":"30 seconds of high jumps. Two perfect scores double that.")+" Land softly for six more seconds.":
                complete(n)?"Talk to the two dancers inside the lion. Hear a story, then choose scarlet or blue ankle bells.":
                "Win both games by the Sovereign Sun fountains. The lion dancers trade a story for a pair of ankle bells.",(n&TOLD)!=0);
        }
        boolean lion=i==1,won=(n&(lion?LION:GAME))!=0,perfect=(n&(lion?MOON:STAR))!=0;
        return new Stop(copper(lion,0),lion?"Wake the lion":"The blue feather",
            (perfect?"Perfect! ":won?"Won. ":"")+"Touch a copper tile with an empty hand. Face the "+(lion?
            "lion. Tap crouch on the bright tile on the low drum. Four of six wins.":
            "fountain. Tap crouch on the bright tile when the feathers land. Five of eight wins."),won);
    }

    static long windows(ServerPlayer p){
        int n=TwinWindows.score(p);
        if(!TwinWindows.lit(n))return n;
        var h=CranePassage.guest(p);
        var f=h!=null?h:TwinWindows.selected(p);
        return windows(n,f,h!=null);
    }
    static long windows(int n,CourtRoll.Host f,boolean guest){
        return f==null?n:(n&0xffffffffL)|((long)(f.school()+1)<<32)|(guest?1L<<37:0);
    }
    static int nextWindow(long ink){
        int n=(int)ink;
        if((n&1)==0)return 0;
        if((n&2)==0)return 1;
        return (n&4)==0?2:3;
    }
    static Stop window(int i,long ink){
        int n=(int)ink,id=(int)(ink>>>32&31)-1;
        boolean trip=(ink&1L<<37)!=0;
        boolean lit=TwinWindows.lit(n);
        String paper=TwinWindows.blue(n)?"Blue memory":"Red wish";
        if(i<2){
            var f=LanternFamily.get(i==0?1:9);
            var p=f.post();
            return new Stop(new BlockPos(p.lx(),p.ly(),p.lz()),f.name(),i==0?
                "Find Willa at the west fountain outside High Bell. Ask her why the bird on her window has one wing.":
                "Meet Bryn at the east fountain. She makes lanterns. Ask what she can see in her sister's window.",(n&1<<i)!=0);
        }
        if(i==2)return new Stop(TwinWindows.FOLD,lit?"Choose a name":"Fold the wings",lit?
            paper+". Touch the west inlay to change friends. Crouch to change paper. Talk to a disciple at 8 affinity to learn their address.":
            "After meeting the sisters, touch the gold flecked stone with an empty hand. Stand for red paper or crouch for blue.",(n&4)!=0);
        String name=id<0 || id>=16?"":dev.wildercord.cooking.SchoolDish.of(id).hall();
        return new Stop(TwinWindows.LIGHT,lit?"Fly to school":"Light the windows",!lit?
            "Fold some paper at the west fountain, then touch the east inlay with an empty hand. Look up past the eaves.":
            trip?"Find your friend at "+name+". Crouch and greet them with an empty hand. /adventurer cranes home brings you back.":
            name.isEmpty()?"Make a friend at school. Speak at 8 affinity to leave an address. Crouch and touch this stone with an empty hand to fly.":
            paper+" for "+name+". Crouch and touch the east inlay with an empty hand to fly. Stand still for takeoff.",lit);
    }

    // Two cups, four distinct bites, one song. Either cook can finish it.
    static int carp(MoonThief.Chart book){
        return (book.heard(-1)?1:0)|(book.heard(1)?2:0)|(book.part(-1)?4:0)|(book.part(1)?256:0)|
            (book.side()>0?8:0)|(book.active()?16:0)|(book.waters().size()<<5);
    }
    private static int waters(int n){return Math.min(4,n>>>5&7);}
    static int scales(int n){return Integer.bitCount(n&263)+waters(n);}
    static int nextCup(int n){
        if((n&1)==0)return 0;
        if((n&2)==0)return 1;
        if(waters(n)<4)return 2;
        if((n&260)==0)return (n&8)==0?3:4;
        if((n&260)!=260)return (n&4)==0?3:4;
        return (n&8)==0?1:0;
    }
    static Stop pool(int i,int n){
        boolean both=(n&3)==3,done=(n&(i==3?4:256))!=0;
        if(i<=1){
            int s=i==0?-1:1;
            return new Stop(MoonScale.cup(s),MoonThief.name(s),both?
                "Touch the copper cup with an empty hand to pick this ending. The little moon follows your rod. Choose again at either pond.":
                "Empty hand on the copper cup by the gold tile. Crouch on the gold and follow the white fish with your eyes until she sings.",(n&1<<i)!=0);
        }
        var person=Fishmonger.get(i==2?3:i==3?1:9);
        var post=person.post();
        var place=new BlockPos(post.lx(),post.ly(),post.lz());
        if(i==2)return new Stop(place,"Four waters",both && (n&16)==0?
            "Your companion is resting. Use /adventurer koi show to wake it. The fish remembers every water.":
            "Bo Wren keeps the pond. Take your carp out of town for a bite in four different Overworld biomes. Any open water. "+waters(n)+"/4. Use /adventurer koi.",waters(n)==4);
        return new Stop(place,person.name(),done?
            (n&260)==260?"The sisters saved you a seat. Cast your rod in open water to see both fish.":"Take the song to the other sister across the fountain. Your carp wears a crown.":
            (n&260)!=0?"Finish the song here. The sisters have been waiting for a reason to talk since the night the ship went down.":
            "After the four waters, hum the tune to either cook. Both sisters worked aboard the same ship the night the moon went missing.",done);
    }

    static int nextLion(int n){
        if(!LionShield.loan(n) && LionShield.count(n)==0)return 7;
        if(LionShield.count(n)<6)return LionShield.next(n);
        if(!LionShield.asked(n))return 6;
        return LionShield.kin(n)?7:LionShield.forged(n)?8:7;
    }
    static Stop rail(int i,int n){
        if(i<6){
            var tag=i<3?"Red. Shield in your other hand. ":"Blue. Face the grey. ";
            return new Stop(LanceClock.start(i),LionShield.NAMES[i],
                tag+"Stand on the lion. Touch it empty-handed. "+LionShield.action(i),LionShield.done(n,i));
        }
        var f=TiltFolk.get(i==6?16:i==7?1:9);
        var p=f.post();
        var b=new BlockPos(p.lx(),p.ly(),p.lz());
        if(i==6)return new Stop(b,f.name(),LionShield.asked(n)?
            "Show Kit the name after the smith has stamped the shield.":
            "After six clean passes ask the blue drummer about the dent. Listen for the hammer underneath the drum.",LionShield.asked(n));
        boolean yet=LionShield.forged(n);
        String name=i==7?"The heart. Block a monster to heal two hearts. Friends get one.":
            "The mantle. Block a monster to heal one heart. Friends get two.";
        String hint=!LionShield.loan(n) && LionShield.count(n)==0?
            "Ask the smith for a shield. Put it in your other hand. Wear it to the three black lions beside the red rail.":
            yet?name+" Change smiths any time. Use /adventurer tilt.":name+" Bring six names and the drummer's answer.";
        return new Stop(b,f.name(),hint,yet);
    }

    private static final int BOAT_LOG=1<<11,MEASURE=1<<12;
    static int gloves(SecondHand b,int watch){
        return b.ink()|(WatchLights.read(watch,CanalCrew.STONE_LOACH.ordinal())?BOAT_LOG:0)|
            (WatchLights.met(watch,4) || WatchLights.met(watch,10)?MEASURE:0);
    }
    static int thread(int n){
        var b=SecondHand.read(n);
        return (b.north()>=3?1:0)+(b.south()>=3?1:0)+(b.tie()!=0?1:0)+
            Integer.bitCount(n&(BOAT_LOG|MEASURE))+(b.letter()?1:0);
    }
    static int nextKnot(int n){
        var b=SecondHand.read(n);
        if(b.north()<3)return 0;
        if(b.south()<3)return 1;
        if(b.tie()==0 || b.letter())return 2;
        if((n&BOAT_LOG)==0)return 3;
        if((n&MEASURE)==0)return 4;
        return 2;
    }
    static Stop slip(int i,int n){
        var b=SecondHand.read(n);
        if(i<2){
            int s=i==0?-1:1;
            String hint="Touch the flower empty-handed. Face "+(i==0?"north under the boat. Duck high cuts and jump low ones.":
                "south under the crane. Step sideways as the brass weight drops.")+" Return for every pass. Keep three ribbons.";
            return new Stop(RailLesson.print(BlockPos.ZERO,s),i==0?"North slip":"South slip",hint,b.best(s)>=3);
        }
        if(i==2){
            var f=CurioHands.get(2);var p=f.post();
            var hint=b.letter()?b.path():b.tie()==0?"Find the orange awning. Bring Ollie three ribbons from each slip. Choose a knot for yourself or your friends.":
                nextKnot(n)==2?"Tell Ollie about the boy and the notch in the broken rail.":
                    "Read the log on the Stone Loach. Ask Gerrit or Pavel in the west barracks. Bring the boy’s news to Ollie.";
            return new Stop(new BlockPos(p.lx(),p.ly(),p.lz()),f.name(),hint,b.letter());
        }
        if(i==3)return new Stop(WatchLights.logAt(BlockPos.ZERO,CanalCrew.STONE_LOACH.ordinal()),"Stone Loach",
            "Read the ship’s log on deck. One half of the broken rail went into this boat.",(n&BOAT_LOG)!=0);
        var f=RailWatch.get(4);var p=f.post();
        return new Stop(new BlockPos(p.lx(),p.ly(),p.lz()),f.name(),
            "Find Gerrit at the west barracks. Ask what became of the other half. Pavel on the upper floor can tell you too.",(n&MEASURE)!=0);
    }

    static int nextPrint(int n){
        int drawn=n>>8&63;
        int waiting=drawn&~n;
        if(waiting!=0)return Integer.numberOfTrailingZeros(waiting);
        int first=(n>>16&7)%6;
        for(int j=0;j<6;j++){
            int slot=(first+j)%6;
            if((n&(1<<slot))==0)return slot;
        }
        return first;
    }
    static Stop naturalist(int i,int n){
        var c=WildCamp.ALL.get(i);
        var actor=FieldHand.guide(c);
        var p=actor.post();
        var at=new BlockPos(p.lx(),p.ly(),p.lz());
        boolean done=(n&c.mark())!=0;
        String gate=c.gate()+" gate. ";
        String hint;
        if((n&CampBook.STARTED)==0)hint=gate+"Ask "+actor.name()+" or another worker at the wagon for a book. Look beyond the walls for a "+c.kind.toLowerCase(java.util.Locale.ROOT)+".";
        else if((n&CampBook.FOLDED)!=0)hint="Your sketchbook is closed. Use /adventurer prints open before you watch an animal or make camp.";
        else if(done)hint="Invite the "+c.kind.toLowerCase(java.util.Locale.ROOT)+" to lead for "+c.gift+". Crouch and touch a lit campfire empty-handed.";
        else if((n>>8&c.mark())!=0)hint=gate+"Bring the drawing to "+actor.name()+" at the desk in "+c.house+". Watch the animals beside the print.";
        else hint="Crouch and watch. "+c.study();
        return new Stop(at,c.kind+" · "+actor.name(),hint,done);
    }
}
