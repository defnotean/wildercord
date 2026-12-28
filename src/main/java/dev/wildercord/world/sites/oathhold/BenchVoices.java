package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** One beat at a time, so a traveller can overhear an actual answer.
 * Keep both sides on the same continuous game clock across chunk loads. */
public final class BenchVoices {
    private BenchVoices(){}
    private record Trio(String first,String second,String last){}
    private record Call(String first,String second){}
    private static final List<Trio> CRAFT=List.of(
        new Trio("That's a crooked nail.","A good hook, though.","Hang your hat on it."),
        new Trio("Was that the whistle?","One more breath.","I'll fetch the bread."),
        new Trio("The minute hand's stuck.","Time for lunch, then.","I'll put the kettle on."),
        new Trio("That's the thinnest lamp!","Feel my pulse through it.","I can count it."),
        new Trio("That dent looks familiar.","Your first day on watch?","My first ten minutes."),
        new Trio("Which key for the pantry?","The fish.","And this little moon?"),
        new Trio("Why the extra sandbags?","Our mail's soaked.","Hang it out to dry!"),
        new Trio("The boiler's still hot.","Fetch the wet coats.","And my socks, please."),
        new Trio("What's that little star?","A dog. Or a ship.","Is that a paw print?"),
        new Trio("A recipe in a library?","Page forty. Bring salt.","I'll fetch the pot."),
        new Trio("Smells like sawdust.","Try a second drop.","Oh, now I smell tea."),
        new Trio("Is that a sail?","A gull on the lens.","Tell it to move."),
        new Trio("Whose name is that?","Little Thunder.","I knew his mother."),
        new Trio("One copper over.","Count again with me.","I'll fetch the chalk."),
        new Trio("There's a bud on it!","Don't breathe on it.","Go and get a scarf."),
        new Trio("How many moons tonight?","One, if it stays dry.","I like it when it rains."),
        new Trio("There's red in the warp.","Just one thread.","Leave it in."),
        new Trio("Save me a slice.","You get the peel.","I'll make some jam."),
        new Trio("Any room for one more?","Pull up a stool.","Make that two."),
        new Trio("Does the tiger bite?","Only when I pull this.","Mind my fingers!"),
        new Trio("Is that my old house?","Next bend in the river.","There's the door!"),
        new Trio("Is that a letter?","Try the middle fold.","I know that hand."),
        new Trio("Who cut the icing?","I fixed the spelling.","I'll eat the evidence."),
        new Trio("Who's playing that tune?","The wind's come round.","Fetch the washing!"),
        new Trio("A mark on the plank?","My height at seven.","You haven't grown far."),
        new Trio("Give the sails a rest.","More washing to dry?","Just a few shirts."),
        new Trio("A pearl with a thread?","It's grown on a button.","Is it off my coat?"),
        new Trio("Did you hear the calf?","Quiet now. She's near.","I'll hold the ferry."),
        new Trio("That trap's empty.","Look under the weed.","That's quite a claw!"),
        new Trio("Are we running straight?","Feel the top spoke.","I can feel the knot."),
        new Trio("Is the light too bright?","Only on the land side.","Try a little hood."),
        new Trio("Who's in that net?","Six ducks and a scarf.","Where's the seventh?"));
    private static final List<Trio> NEWS=List.of(
        new Trio("Save a seat for me.","I'll sit by the door.","Take my good chair."),
        new Trio("Your lunch is here.","Didn't order any.","Your sister sent it."),
        new Trio("Have we missed the bell?","Hear that small one?","That's the pie cart."),
        new Trio("Someone left a glove.","On the north step?","The other one's here."),
        new Trio("You smell of oranges.","Spent my last copper.","Split it three ways?"),
        new Trio("Race you home tonight.","You know a shortcut.","I'll take the long way."),
        new Trio("Still have your ticket?","The ferry's full.","Try the little boats."),
        new Trio("You were here at dawn!","Somebody fed the cat.","She never let us sleep."),
        new Trio("How's your little boy?","He's learnt to whistle.","I know. We live above."),
        new Trio("Is that rain I hear?","It's next door again.","They're sorting grain."),
        new Trio("Where's the old broom?","Look up in the eaves.","Another nest in it?"),
        new Trio("The south gate's clear.","Time for a walk?","I'll watch the stand."),
        new Trio("Whose turn to close?","We played for it.","I lost. Twice."),
        new Trio("Can you read this?","Meet me at First Light.","That's in three hours."),
        new Trio("Who taught you that?","My aunt on Ring Street.","She taught me too!"),
        new Trio("How was the dance?","I stepped on his toes.","He stepped on mine."));
    private static final List<Call> QUAY=List.of(
        new Call("Double the last seam!","I saved you the chalk."),
        new Call("Three bowls across!","Room for a fourth!"),
        new Call("Any sign of blue?","By the last boat."),
        new Call("Fold on the high note.","Ready? Now."),
        new Call("I need some peel.","Take the whole lemon."),
        new Call("Where's the torn net?","Under the green light."),
        new Call("Mark the shoal in red.","I can see it from here!"),
        new Call("How's the soup today?","You had two bowls!"),
        new Call("Hold it up to the light.","There's the far wall."),
        new Call("What comes after that?","Everybody sings."),
        new Call("Shoes off at the door.","Even the dry ones?"),
        new Call("Has the ferry gone?","Just the mail boat."));

    public record Line(String words,float alpha,int radius){}
    private static Line say(String words,double t,double from,double to,int period,int radius){
        return new Line(words,(float)Math.clamp(Math.min(t-from,to-t)*period/4,0,1),radius);
    }
    public static boolean partners(BenchWork f,Procession g){
        if(f instanceof GuildHand a && g instanceof GuildHand b){
            // Both visitors address the artisan between them.
            return a.square()==b.square() && a.side()==b.side() && a.bench()!=b.bench();
        }
        return f instanceof GateCrew a && a.mate()==g;
    }
    public static Line line(BenchWork f,double time){
        if(!f.speaking(time))return null;
        double t=f.local(time);
        if(f instanceof GuildHand a && t<.5){
            int n=a.square().number(),s=a.side()<0?1:0;
            int round=(int)Math.floor((time+n*97+s*143)/a.period());
            int phase=round+n+s;
            var words=(phase&1)==0 ? CRAFT.get(a.craft().ordinal())
                : NEWS.get(Math.floorMod(Math.floorDiv(phase,2)+n*5+s*7,NEWS.size()));
            if(a.bench())return say(words.second,t,.361,.426,a.period(),5);
            if(a.duty()%2==0)return say(words.first,t,.305,.361,a.period(),5);
            return say(words.last,t,.426,.484,a.period(),5);
        }
        if(f instanceof GateCrew a){
            int pair=(a.id()-1)/2;
            int round=(int)Math.floor((time+139*pair)/a.period());
            var words=QUAY.get(pair+6*(round&1));
            // The four workers at the street counters call across the arch.
            int reach=a.id()<=4?15:5;
            if(a.id()%2==1)return say(words.first,t,.481,.554,a.period(),reach);
            return say(words.second,t,.554,.625,a.period(),reach);
        }
        return null;
    }
}
