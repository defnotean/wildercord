package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static java.lang.Math.*;

/** A neighbour acts on a memory of their own, never on the guest's
 * journal. Prefer a fresh reason to cross the road over mere familiarity. */
enum InPassing {
    LOAF, AFTERCARE, BAKER, GARDEN, JOKE, MISSED, PEACE, OLD_FRIEND;

    static @Nullable InPassing forGuest(LifeHistory life,UUID self,UUID guest,long now,
                                        int social,int sensitivity,int courage,boolean baker){
        var bond=life.toward(self,guest,now);
        if(bond.fear()>7 || bond.resentment()>12)return null;
        var prior=life.last(guest,INVITED);
        long last=prior==null?-1:prior.when();
        if(last>=0 && now-last<DAY*(social>=71?1:3))return null;
        for(var m:life.memories().reversed()){
            if(!guest.equals(m.other()) || m.what()==MET)continue;
            long age=now-m.when();
            if(age<0 || m.when()<=last)break;
            if(m.what()==REFUSED || m.what()==HARM || m.what()==DANGER || m.what()==REVEALED)return null;
            if(age>11L*DAY)continue;
            if(m.what()==HELP && m.subject().equals("paid bread"))return LOAF;
            if(m.what()==RESCUE && age>340)return AFTERCARE;
            if(m.what()==APOLOGY && age>1300 && bond.resentment()<=5)return PEACE;
            if(m.what()==GIFT && age>=1700 && bond.affection()>=5 && m.subject().equals("bread for supper"))
                return baker?BAKER:GARDEN;
            if(m.what()==SHARED && m.subject().equals("shared laugh") && age>=7200 && social>32)return JOKE;
            if(m.what()==TRIP && age>DAY*4L && bond.warm() && sensitivity>38)return MISSED;
        }
        if(!bond.warm() || bond.familiarity()<10 || social+courage<100 || last>=0 && now-last<6L*DAY)return null;
        var met=life.last(guest,MET);
        if(met==null || now-met.when()<DAY*2L || met.when()<=last)return null;
        return OLD_FRIEND;
    }

    static boolean room(CityHours.Rhythm rhythm,long sky,int steps,int hunger,int fatigue){
        if(rhythm.authored() || rhythm.watch() || rhythm.essential() || steps<=0 || steps>90 || hunger>=71 || fatigue>=76)return false;
        int span=allowance(steps,rhythm.speed());
        int phase=rhythm.phase(sky);
        if(phase<rhythm.work() || phase+span>=rhythm.wakeful()-672)return false;
        for(int t=0;t<=span;t+=90){
            var next=rhythm.plan(sky+t,false,false,hunger,fatigue);
            if(next.food() || next==CityHours.Task.VISIT || next==CityHours.Task.RELIEF ||
               next==CityHours.Task.SLEEP || next==CityHours.Task.GO_HOME)return false;
        }
        return true;
    }

    static int allowance(int steps,double speed){
        return 670+2*(int)ceil(steps/max(.045,min(.132,speed)));
    }
    static String there(CivicRoads.Place place){
        return switch(place){
            case GARDEN->"the garden";
            case LIBRARY->"the reading room";
            case WORKSHOP->"the workshop";
            case WATER->"the water";
            case KITCHEN,PANTRY->"the kitchen";
            case SQUARE->"the square";
            case WELL->"the well";
            default->"my usual corner";
        };
    }
    String hail(String name,boolean shy){
        if(shy && this!=AFTERCARE)return name+"? I almost let you go by.";
        return switch(this){
            case LOAF->name+"! I wanted to thank you for breakfast.";
            case AFTERCARE->name+"! You're up and about. How are you feeling?";
            case BAKER->"There you are, "+name+". Still have a taste for warm bread?";
            case GARDEN->"Look who it is! I was thinking about that loaf.";
            case JOKE->name+", wait! I finally thought of a good answer.";
            case MISSED->"I kept looking down the road for you.";
            case PEACE->name+"? Have you got a moment?";
            case OLD_FRIEND->"I've been saving half my break for you, "+name+".";
        };
    }
    String hello(String destination,String carrier){
        String reason=switch(this){
            case LOAF->carrier.isEmpty()?"You saved my breakfast.":"I keep thinking about how carefully "+carrier+
                " held that loaf. Two hands, as if it were a baby.";
            case AFTERCARE->"I remember pulling myself up on your arm. I never asked if you got hurt too.";
            case BAKER->"Every time a heel comes out of the oven, I think about the bread you gave me.";
            case GARDEN->"That bread you gave me lasted well into the evening. I wanted a chance to say thanks properly.";
            case JOKE->"I had a perfectly good comeback. Took me the whole night. Now I've forgotten the joke.";
            case MISSED->"I missed having you along. The short way back feels a lot longer on my own.";
            case PEACE->"I kept thinking about what you said. I'm ready to try again, if you are.";
            case OLD_FRIEND->"I've got a little time, and I'd rather spend it with you.";
        };
        return reason+" Walk with me to "+destination+"?";
    }
    static String at(CivicRoads.Place place,boolean quiet){
        if(quiet)return switch(place){
            case GARDEN->"Stand still a minute. You'll hear the bees before you see them.";
            case WATER,WELL->"I come here for the sound. No need to say anything.";
            case WORKSHOP->"Just listen for a while. I love the quiet between blows.";
            case LIBRARY->"We could just find a page each.";
            default->"Stay a little? We don't have to talk.";
        };
        return switch(place){
            case GARDEN->"I want a little plot like this. Peas along the back, mint by the step so it catches your boot.";
            case WATER->"I used to think I could tell how far a boat had come by the sound of the oars.";
            case WELL->"All the best news comes here first. Sometimes I bring the bucket back empty.";
            case WORKSHOP->"A good handle has a little hollow for your thumb. The ones I make are always too straight.";
            case LIBRARY->"I'm trying to read a whole shelf in order. Terrible idea. Three books about tax so far.";
            case KITCHEN,PANTRY->"I thought people came here for the smell. Half of us are waiting for a chance to lick the spoon.";
            default->"I like guessing who'll come round the corner by their footsteps. Try coming back softer next time.";
        };
    }
    String returnLine(){
        return switch(this){
            case LOAF->"How did a single loaf get us a walk together?";
            case AFTERCARE->"It was good to take a few steps together with nobody chasing us.";
            case BAKER,GARDEN->"You fed me and you kept me company. I think that puts me two behind.";
            case JOKE->"Next time, you're telling the joke.";
            case PEACE->"I'm glad we tried again.";
            case MISSED,OLD_FRIEND->"That was a good use of a break. Come find me again.";
        };
    }
}
