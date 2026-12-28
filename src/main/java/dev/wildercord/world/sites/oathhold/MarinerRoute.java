package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Postbag;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;

/** The chart reuses the same addresses and private records as the
 * people in the streets. Nothing here starts a quest or grants credit.
 * Codes are saved. Keep them stable when changing the tray order. */
public enum MarinerRoute {
    VOYAGES(1,"voyages","Seven voyages",7),
    CHAIN(2,"chain","The Cut Chain",13),
    SLEEVE(3,"sleeve","By a Sleeve",7),
    SAND(4,"sand","Three circles",16),
    CATS(5,"cats","The washing lines",8),
    GARDENS(6,"gardens","The Returning Gardens",8),
    MOTH(7,"moth","A House of Wings",3),
    BRASS(8,"brass","Two in Brass",4),
    MAIL(9,"mail","The Unposted",8),
    SAIL(10,"sail","One Sail Up",4),
    CARTS(11,"carts","Last on the Cart",31),
    TABLE(12,"table","The Long Table",20),
    COURT(13,"court","Two Names on the Cloth",10),
    WARDS(14,"wards","A Quilt for the Road",13),
    BOAT(15,"boat","The Twelfth Boat",17),
    BASKET(16,"basket","The Last Basket",12),
    SUPPER(17,"supper","Second Helpings",16),
    POST(18,"post","First Post",8),
    BELLS(19,"bells","The Fifth Bell",13),
    CREWS(20,"crews","Muster Yard",5),
    FEATHER(21,"feather","Borrowed Legs",3),
    WINDOWS(22,"cranes","Two Windows",4),
    KOI(23,"koi","The Moon Thief",5),
    TILT(24,"tilt","Seven under the Rim",9),
    WILD(25,"prints","Under the Stars",6),
    GLOVES(26,"glove","The Ferryman’s Gloves",5),
    DOGS(27,"dogs","The Rope Dogs",7);

    public static final List<MarinerRoute> ALL=List.of(values());
    /** The same sixteen spaces have little plates on the reverse. */
    public static final List<MarinerRoute> COINS=ALL.stream().filter(r->r.code<=16).toList();
    public static final List<MarinerRoute> STREET=List.of(BELLS,CREWS,FEATHER,WINDOWS,KOI,TILT,GLOVES,DOGS);
    public final int code,size;
    public final String key,title;
    MarinerRoute(int code,String key,String title,int size){
        this.code=code;
        this.key=key;
        this.title=title;
        this.size=size;
    }
    public static MarinerRoute byCode(int n){
        for(var r:ALL)if(r.code==n)return r;
        return null;
    }
    public record Stop(BlockPos local,String name,String hint,boolean done){}

    /** Count the accomplishments, not the number of places where the
     * same task can be turned in. All eight drums take the same bell. */
    public String tally(long ink){
        int n=(int)ink;
        return switch(this){
            case BELLS -> (FifthBell.voices(n)+(FifthBell.open(n)?1:0))+" / 5";
            case CREWS -> {
                int knots=0;
                for(var g:Outfit.ALL)knots+=MusterBook.knots(n,g);
                yield knots+" / 9";
            }
            case WILD -> (Integer.bitCount(n&63)+Integer.bitCount(n>>8&63))+" / 12";
            case GLOVES -> StreetGuide.thread(n)+" / 6";
            case DOGS -> FiveCalls.read(n).count()+" / 8";
            case TILT -> (LionShield.count(n)+(LionShield.asked(n)?1:0)+(LionShield.forged(n)?1:0))+" / 8";
            case KOI -> StreetGuide.scales(n)+" / 8";
            case WINDOWS -> TwinWindows.lit(n)?TwinWindows.answers(n)+" / 16":Integer.bitCount(n&7)+" / 4";
            case FEATHER -> Integer.bitCount(n&(FestivalStage.GAME|FestivalStage.LION|FestivalStage.TOLD))+" / 3";
            default -> throw new IllegalArgumentException(key);
        };
    }

    long ink(ServerPlayer p,BlockPos home){
        return switch(this){
            case VOYAGES -> {
                int bits=PilotBook.notes(p)&65535;
                long proof=Postbag.record(p);
                for(var f:Manifest.ALL)if(f.proof.earned(proof))bits|=f.flag()<<16;
                yield bits;
            }
            case COURT -> CourtRoll.of(p).ink();
            case BOAT -> Tailwind.chart(p);
            case BASKET -> LastBasket.read(p).ink();
            case SUPPER -> KitchenMap.ink(p);
            case POST -> FirstPost.read(p).ink();
            case BELLS -> StreetGuide.bells(p,home);
            case CREWS -> StreetGuide.crews(p,home);
            case WINDOWS -> StreetGuide.windows(p);
            case TILT -> LionShield.book(p);
            case GLOVES -> StreetGuide.gloves(FerryKnot.book(p),WatchLights.record(p));
            case DOGS -> RopeDogs.chart(p).ink();
            case WILD -> SixPrints.read(p).chart();
            case KOI -> StreetGuide.carp(MoonThief.read(p));
            case FEATHER -> FeatherGame.flags(p);
            case WARDS -> Ward.chart(Quilt.read(p),Postbag.record(p));
            case CHAIN -> SoundingBook.log(p);
            case SLEEVE -> Lifeline.record(p)|(SoundingBook.free(SoundingBook.log(p))?16:0);
            case SAND -> SandCorner.read(p).value();
            case CATS -> NineLives.trust(p);
            case GARDENS -> (SeedBook.page(p)&0xfffffffffL)|((long)(SeedBook.roads(p)&255)<<36);
            case MOTH -> LoftWatch.verse(p);
            case BRASS -> TwinBook.read(p).step();
            case MAIL -> CourierVoice.ink(p);
            case SAIL -> {
                int n=SailBook.flags(p)&2047;
                var cast=SailBook.cast(p);
                if(cast!=null && !cast.over() && cast.home().equals(home) && !SailBook.watched(n,cast.bend()))
                    n|=(cast.bend()+1)<<12 | (cast.mark()+3)<<16;
                yield n;
            }
            case CARTS -> BarrowBook.book(p);
            case TABLE -> (FamilySupper.page(p)&0xffffffffL)|((long)HotRolls.tray(p)<<32);
        };
    }

    /** A fixed page stays open even after a delivery. A moving
     * bookmark advances only from recorded actions, never proximity. */
    public int suggest(long ink){
        int n=(int)ink;
        return switch(this){
            case COURT -> CourtMap.suggest(ink);
            case BOAT -> Tailwind.suggest(ink);
            case BASKET -> LastBasket.suggest(ink);
            case SUPPER -> KitchenMap.suggest(ink);
            case POST -> FirstPost.suggest(ink);
            case BELLS -> StreetGuide.nextBell(ink);
            case CREWS -> StreetGuide.nextCrew(ink);
            case FEATHER -> StreetGuide.nextGame(n);
            case WINDOWS -> StreetGuide.nextWindow(ink);
            case TILT -> StreetGuide.nextLion(n);
            case GLOVES -> StreetGuide.nextKnot(n);
            case DOGS -> FiveCalls.read(n).next();
            case WILD -> StreetGuide.nextPrint(n);
            case KOI -> StreetGuide.nextCup(n);
            case WARDS -> Ward.suggest(ink);
            case VOYAGES -> {
                for(var m:Manifest.ALL)
                    if(m.sent(n) && !m.paid(n) && (n&(m.flag()<<16))!=0)yield m.ordinal();
                yield firstClear(n>>>8,7);
            }
            case CHAIN -> {
                if(SoundingBook.free(n))yield 12;
                int side=SoundingBook.settled(n,-1) || (!SoundingBook.settled(n,1) &&
                    (n&LostSoundings.shore(1))!=0 && (n&LostSoundings.shore(-1))==0)?1:-1;
                int base=side<0?0:6;
                if((n&LostSoundings.shore(side))==0)yield base+1;
                for(int i=0;i<3;i++)if((n&(1<<(base/2+i)))==0)yield base+2+i;
                yield base+5;
            }
            case SLEEVE -> {
                if(Lifeline.qualified(n))yield 6;
                yield (n&8)==0 && (n&7)==0?2:3+firstClear(n,3);
            }
            case SAND -> {
                var b=new SandCorner(ink);
                for(var f:SandFighter.ALL)if(b.earned(f) && !b.taken(f))yield f.ordinal();
                var coach=b.coach();
                yield coach!=null && !b.taken(coach)?coach.ordinal():firstClear(n>>>16,16);
            }
            case CATS -> {
                for(var cat:CatInTheBasket.ALL)if(NineLives.meal(n,cat) && !NineLives.knows(n,cat))
                    yield cat.ordinal();
                yield firstClear(n,8);
            }
            case GARDENS -> {
                int waiting=-1;
                for(var a:GardenStreet.ALL){
                    int stage=SeedBook.state(ink,a);
                    if(SeedBook.bloom(stage))continue;
                    if(stage!=0 && (!SeedBook.roots(stage) || SeedBook.knows((int)(ink>>>36),a)))yield a.ordinal();
                    if(waiting<0)waiting=a.ordinal();
                }
                yield Math.max(0,waiting);
            }
            case MOTH -> Math.clamp(n,0,2);
            case BRASS -> n<=0?0:n==1?1:n<4?2:3;
            case MAIL -> {
                var target=CourierVoice.to(n);
                yield target!=null?target.road().road():firstClear(n,8);
            }
            case SAIL -> {
                if(SailBook.all(n))yield 1;
                int bend=((n>>>12)&7)-1;
                yield bend>=0 && bend<4?bend:firstClear(n>>>4,4);
            }
            case CARTS -> {
                int first=-1;
                for(int j=0;j<size;j++){
                    int stage=BarrowBook.state(ink,j);
                    if(stage==3)yield j;
                    if(stage==0 && first<0)first=j;
                }
                yield Math.max(0,first);
            }
            case TABLE -> {
                if(FamilySupper.open(n)>=0)yield FamilySupper.open(n);
                int basket=FamilySupper.basket(n);
                if(basket!=0)yield (basket&~FamilySupper.bread(n))!=0?12:6+Integer.numberOfTrailingZeros(basket);
                int ram=(int)(ink>>>32);
                if(!HotRolls.taught(ram) && (HotRolls.stage(ram)>0 || FamilySupper.served(n)==FamilySupper.ALL)){
                    if(HotRolls.stage(ram)<4)yield (ram&4096)==0?13:14;
                    if(HotRolls.paid(ram))yield 19;
                    yield 15+firstClear(ram>>>3,4);
                }
                yield firstClear(n,6);
            }
        };
    }

    private static int firstClear(int bits,int size){
        int unfinished=~bits&((1<<size)-1);
        return unfinished==0?0:Integer.numberOfTrailingZeros(unfinished);
    }
    private static BlockPos at(PlannedSpawn p){return new BlockPos(p.lx(),p.ly(),p.lz());}

    public Stop stop(int index,long ink){
        if(index<0 || index>=size)throw new IndexOutOfBoundsException(index);
        int n=(int)ink;
        return switch(this){
            case VOYAGES -> voyage(index,n);
            case COURT -> CourtMap.stop(index,ink);
            case BOAT -> Tailwind.stop(index,ink);
            case BASKET -> LastBasket.stop(index,ink);
            case SUPPER -> KitchenMap.stop(index,ink,null);
            case POST -> FirstPost.stop(index,ink);
            case BELLS -> StreetGuide.bell(index,ink);
            case CREWS -> StreetGuide.crew(index,ink);
            case FEATHER -> StreetGuide.game(index,n);
            case WINDOWS -> StreetGuide.window(index,ink);
            case TILT -> StreetGuide.rail(index,n);
            case GLOVES -> StreetGuide.slip(index,n);
            case DOGS -> RopeDogs.stop(index,n);
            case WILD -> StreetGuide.naturalist(index,n);
            case KOI -> StreetGuide.pool(index,n);
            case WARDS -> Ward.stop(index,ink);
            case CHAIN -> chain(index,n);
            case SLEEVE -> sleeve(index,n);
            case SAND -> fighter(index,new SandCorner(ink));
            case CATS -> cat(index,n);
            case GARDENS -> garden(index,ink);
            case MOTH -> moth(index,n);
            case BRASS -> forge(index,n);
            case MAIL -> letter(index,n);
            case SAIL -> sail(index,n);
            case CARTS -> cart(index,ink);
            case TABLE -> index<13?supper(index,n):bakery(index,(int)(ink>>>32));
        };
    }

    private static Stop voyage(int i,int n){
        var s=Manifest.ALL.get(i);
        String order=s.water()+" pier. Send the "+s.cargo+" on the little boat. Touch the green winch at the gold flash. Empty hand.";
        return new Stop(s.key(),s.ship,s.paid(n)?
            "The pilot kept your berth. Touch a settled winch to open your Ender Chest for free.":
            !s.sent(n)?order:(n&(s.flag()<<16))==0?
            "You need news of "+s.boss+". Ask for a course with /adventurer cargo "+s.slug()+".":
            "The crew can sign for it now. Give the boat time to pass the derrick, then touch the winch again for your share.",s.paid(n));
    }

    private static Stop chain(int i,int n){
        if(i==12)return new Stop(new BlockPos(924,2,-33),"Linn and the ray",
            SoundingBook.free(n)?"Choose a destination with /adventurer dive wreck, ruins or monument. Swim or sail after the spotted ray.":
                "Linn remembers the light on the water. Settle both banks to borrow her guide.",SoundingBook.free(n));
        boolean north=i<6;
        int j=i%6,s=north?-1:1;
        boolean paid=SoundingBook.settled(n,s);
        boolean wet=(n&LostSoundings.shore(s))!=0;
        if(j==0)return new Stop(new BlockPos(north?935:937,2,s*88),north?"Nell's glass house":"Cail's chain crane",
            "From the middle pier, take the "+(north?"north bridge. Find Nell by the glass signal and ask about the lost page.":
                "south bridge. Look for Cail under the crane. Who gave the order to cut the chain?"),paid);
        if(j==1 || j==5)return new Stop(LostSoundings.key(s,j==1),(north?"Blue bell":"Red bell")+
            (j==1?"   ·   Outer stair":"   ·   Inner stair"),
            !paid && SoundingBook.count(n,s)==3?
            "You found all three pieces. Touch the tile below either bell on this bank. There's more on the other side of the pier.":
            "Touch the tile with an empty hand for three minutes of air and night sight. Follow the lights below the surface.",
            j==1?wet:paid);
        var find=LostSoundings.FINDS.get(j-2+(north?0:3));
        return new Stop(find.at(),find.title(),!wet?"Get air at the "+(north?"blue":"red")+" bell before this dive.":
            (n&find.mask())!=0?find.memory():"Touch the pearl over the gold square with your hand empty. Follow the lamps back to the steps for air.",
            (n&find.mask())!=0);
    }
    private static Stop sleeve(int i,int n){
        if(i==0)return new Stop(new BlockPos(930,2,206),"The orange arch",
            "Go east along the south quay. Turn left where the gold stripe runs out over the water. Look for a copper bird.",n!=0);
        if(i==1)return new Stop(at(BellCrew.get(51).post()),"Wren Stock",
            "Find Wren below the copper bird. Ask about the sleeve. Why does the coxswain keep one place free?",Lifeline.qualified(n));
        if(i==2)return new Stop(Lifeline.BOX,"Borrow a rod",
            "Use the orange tile by the middle pier with an empty hand. One loan per person. You can use your own fishing rod.",(n&8)!=0);
        if(i==6)return new Stop(at(BellCrew.get(44).post()),"Issa Kett",
            Lifeline.qualified(n)?"Cast into water. Crouch as you reel to give swimmers within eight blocks of the hook "+
                ((n&16)!=0?"45":"25")+" seconds of air. Ready again in 90 seconds.":
                "Find Issa on the lower walk. Reel in all three belts and the crew will teach you to share your breath.",Lifeline.qualified(n));
        int station=i-3;
        String name=switch(station){case 0->"Kitchen";case 1->"Watch";default->"Carpentry";};
        boolean done=(n&(1<<station))!=0;
        return new Stop(new BlockPos(921,2,Lifeline.station(station)),name+" pier",done?
            "Your belt hangs beside the pier. Ask the crew about the child who gave away the line.":
            "Stand on gold and cast west, just below the horizon. Reel when the ring turns gold. Aim lower if the hook sails past.",done);
    }
    private static Stop fighter(int i,SandCorner book){
        var f=SandFighter.ALL.get(i);
        return new Stop(at(f.post),f.name+"   ·   "+f.banner(),book.taken(f)?
            "Six people in the stands know how "+f.name+" came here. Ask all six, then ask the fighter.":
            book.earned(f)?"Your fighter saved your colours. Return and ask for the banner.":book.coach()==f?
            "Stay near the sand until the bow. Look at your fighter and tap crouch at the first clash.":
            f.colour()+" corner. Ask to be a second. Watch the feet before choosing whether to lead or wait.",book.taken(f));
    }
    private static Stop cat(int i,int n){
        var cat=CatInTheBasket.ALL.get(i);
        var lane=cat.lane();
        return new Stop(lane.bowl(),cat.name+"   ·   "+lane.district().name,NineLives.knows(n,cat)?
            "Call your friend with /adventurer cats "+cat.key()+". Sleep through to dawn together and look under your pillow.":
            NineLives.meal(n,cat)?"Wait for the basket to come down. Touch the yellow bowl when the paw lights up.":
            "Look for "+WashDay.ALL.get(lane.id()).name()+" by the washing line. Ask about supper for "+cat.name+".",NineLives.knows(n,cat));
    }
    private static Stop garden(int i,long ink){
        var a=GardenStreet.ALL.get(i);
        var bed=a.bed(a.length()/2);
        int stage=SeedBook.state(ink,a);
        String hint=stage==0?"Ask "+GardenPair.lives(bed).keeper()+" or "+GardenPair.lives(bed).carrier()+
            " for seeds. Fill the cup at the tap, then water the pot on gold.":SeedBook.hint(ink,a,(int)(ink>>>36));
        return new Stop(Herbarium.target(bed,BlockPos.ZERO,ink),a.name,hint,SeedBook.bloom(stage));
    }
    private static Stop moth(int i,int n){
        var name=switch(i){case 0->"The south doors";case 1->"Under the wings";default->"At the organ";};
        return new Stop(new BlockPos(150,17,LoftWatch.altar(i)),name,n>=3?
            "Wear a flower at night in the open. Use /adventurer loft call and show the Glimmerwing a damp Moonreed bud.":
            "Wear a flower from the Returning Gardens. Enter the upper cathedral from the south and crouch on each pearl for two seconds.",n>i);
    }
    private static Stop forge(int i,int n){
        var bench=WingYard.Bench.ALL.get(i);
        String name=switch(i){case 0->"Borrow the tune";case 1->"Heat the brass";case 2->"Two blows";default->"Cool the birds";};
        return new Stop(bench.at,name,switch(i){
            case 0->"In the glass loft, touch the blue music box below the bird. Follow the brass feathers through the market.";
            case 1->"Carry the tune into the forge and work the copper bellows by the furnace chutes.";
            case 2->n==3?"Wait for a second stroke of the hammer. Touch the iron at the gold flash.":
                "Touch the iron key at the gold flash. Let the hammer rise, then repeat on another stroke.";
            default->"Touch the shining bath. Ask a disciple with at least eight bond to share the birds for a way home.";
        },n>(i>=2?i+1:i));
    }

    private static final List<PostRoad> DOORS=PostRoad.ALL.stream().filter(p->p.station()==0).toList();
    private static Stop letter(int i,int n){
        var street=DOORS.get(i);
        var to=CourierVoice.to(n);
        boolean done=CourierVoice.done(n,i);
        if(to!=null && to.road().road()==i)
            return new Stop(at(to.post()),to.name()+"   ·   "+street.name(),"A letter from "+CourierVoice.from(n).name()+
                ". Look for the brass swallow above "+to.name()+". Ask before deciding what to do with it.",false);
        return new Stop(street.local(0,1,0),street.name(),done?
            "The reply is in. Return to either writer to hear how the news went down. Eight deliveries open the postal presses.":
            to!=null?"You have a letter for "+to.name()+" on "+to.road().name()+". Finish that delivery first.":
            "Find the pair working under the arch. Ask about the letter they kept. You can carry one letter at a time.",done);
    }
    private static Stop sail(int i,int n){
        boolean watched=SailBook.watched(n,i);
        if(i==1 && SailBook.all(n)){
            var lota=RiverHand.get(SailBook.LOTA);
            return new Stop(at(lota.post()),"Lota Coil   ·   Bell of Salt",(n&SailBook.FINISH)==0?
                "Four watches. Take the ribbon to Lota near the western warehouses. She wants your advice on the last sail.":
                "Go back to Lota to hear how your decision turned out. Check your next watch with /adventurer sail.",true);
        }
        boolean here=((n>>>12)&7)==i+1;
        int mark=here?Math.clamp(((n>>>16)&7)-3,-3,3):0;
        var fish=RiverHand.FISH[i];
        return new Stop(Towline.place(BlockPos.ZERO,i,mark),"Bell of "+RiverHand.BELLS[i]+"   ·   "+fish,
            here?"Wait for "+fish+" to reach the pole. Touch the light with an empty hand and follow to the next flag.":
            watched?"The bell keeps your mark. Follow the outer bank to the next tower. At four, go to the Bell of Salt for Lota.":
            (n&(1<<i))==0?"Find a river hand at the outside corner of the canal. Ask what caught on the rope.":
            "Stand on the towpath and touch the pearl with your empty hand. Follow "+fish+" to the flags.",watched);
    }
    private static Stop cart(int i,long ink){
        var f=BarrowFolk.ALL.get(3*i);
        int n=BarrowBook.state(ink,i);
        String choice=f.person(1).name()+" or "+f.person(2).name();
        return new Stop(at(f.post()),f.name()+"   ·   "+f.street(),n==0?
            "Ask for the last piece on the cart. Two people want it. Hear them both before you decide.":
            n==3?"The "+f.tale().item()+" can go to "+choice+". Return to the cart to give it back instead.":
            "You chose "+f.person(n).name()+". Ask how things turned out, then visit a cart on this road for "+BarrowBook.reward(f.ward())+".",
            BarrowBook.delivered(n));
    }
    private static Stop bakery(int i,int tray){
        if(i<=14){
            int step=HotRolls.stage(tray);
            return new Stop(HotRolls.pad(i==13?-1:1,Math.min(3,step)),i==13?"The Red Ram   ·   West oven":"The Red Ram   ·   East oven",
                HotRolls.hint(tray),step>=4);
        }
        if(i==19)return new Stop(at(RamHand.get(5).post()),"Perrin Dal   ·   The page",
            HotRolls.paid(tray)?HotRolls.hint(tray):"A page turned a master's shield. Bake his winnings at the Red Ram. Four rolls for each order.",HotRolls.taught(tray));
        int k=i-15;
        var keeper=RamHand.get(9+2*k);
        var runner=RamHand.get(10+2*k);
        int sent=HotRolls.chosen(tray,k);
        String pair=keeper.name()+" or "+runner.name();
        return new Stop(at(keeper.post()),keeper.job(),sent!=0?
            "You gave four to "+RamHand.get(sent).name()+". Ask the other person at their stall how the rolls went down.":
            HotRolls.stage(tray)==4?"Both workers have a table to feed. Give four rolls to "+pair+".":
            "Bake the rolls first, then come back to "+pair+". Find either oven under the red ram.",sent!=0);
    }
    private static Stop supper(int i,int n){
        if(i==12){
            var oven=CrewSeat.get(23);
            return new Stop(at(oven.post()),oven.name()+"   ·   The oven",
                "Bread is optional. With a finished dish, ask Timber west of the canal to pack a loaf. Take the west stairs to the rose garden.",
                FamilySupper.bread(n)!=0);
        }
        int meal=i%6;
        var cook=CrewSeat.get(meal+1);
        var guest=CrewSeat.get(meal+7);
        boolean served=(FamilySupper.served(n)&(1<<meal))!=0;
        boolean prepared=(n&(1<<meal))!=0;
        if(i>=6)return new Stop(at(guest.post()),guest.name()+"   ·   Rose garden",served?
            "Ask "+guest.name()+" how they remember that meal. Six plates earn a place for you at the table.":
            !prepared?"Ask "+cook.name()+" at the kitchen to help you make this dish.":
            "Climb the west stairs to the Hall of the Oathbound. Find "+guest.name()+" in the rose garden. Choose a place for the meal.",served);
        if(FamilySupper.open(n)==i)
            return new Stop(FamilySupper.pot(BlockPos.ZERO,cook.side(),FamilySupper.next(n)),cook.name()+"   ·   In the kitchen",
                FamilySupper.target(n)+" Empty hand, either side of the aisle.",false);
        return new Stop(at(cook.post()),cook.name()+"   ·   The kitchen",prepared?
            (served?"A place for "+guest.name()+". Ask the cook what happened after supper.":
            "Your dish is packed. Bring it to "+guest.name()+" in the rose garden. Timber can add bread at the oven on the way."):
            FamilySupper.open(n)>=0?"Finish the dish for "+CrewSeat.get(FamilySupper.open(n)+7).name()+" before starting another.":
            "Ask about the meal for "+guest.name()+". Touch the three pans in order and finish at the gold kettle.",prepared);
    }
}
