package dev.wildercord.aura.world;

import dev.wildercord.aura.world.SectOuting.Job;
import dev.wildercord.aura.world.SectPantry.Dish;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Each offered route names the job the visitor actually saw. If the
 * bell goes before they answer, they cannot accept a different task. */
final class SectOutingTalk {
    private SectOutingTalk(){}
    static final int TOPIC=60, ROTA=61, TOMORROW=62, MEMORY=63, START=64, SILENT=80;
    private static final Job[] JOBS=Job.values();
    private static Choice say(String line,int next){return new Choice(Component.literal(line),next);}
    static Choice topic(){return say("Join in or check the rota.",TOPIC);}
    private static Choice back(){return SectVisits.ask("back",0);}

    static boolean accepts(int route){
        return route>=TOPIC && route<START+JOBS.length || route>=SILENT && route<SILENT+JOBS.length;
    }
    static Page page(SectMember m,ServerPlayer p,int route){
        if(route==ROTA || route==TOMORROW){
            boolean tomorrow=route==TOMORROW;
            String line=m.gathering().grounds()?rota(m.campus(),Friendship.day(m)+(tomorrow?1:0),tomorrow):
                "Our school has no hunting grounds. You can still work with the cook or help sweep the court.";
            return new Page(Component.literal(line),0,say(tomorrow?"Today":"Tomorrow",tomorrow?ROTA:TOMORROW),topic(),back());
        }
        String memory=recall(m,p);
        if(route==MEMORY)return new Page(Component.literal(memory.isEmpty()?"Tell me again when we've done more together.":memory),0,topic(),back());
        if(route>=START){
            boolean silent=route>=SILENT;
            Job task=JOBS[route-(silent?SILENT:START)];
            String reason=m.outing.begin(m,p,task,silent);
            if(!reason.isEmpty())return new Page(Component.literal(reason),0,topic(),back());
            return new Page(Component.literal("Close this page and follow me. "+cue(task)+" Use on me again to leave."),0);
        }
        var options=new ArrayList<Choice>();
        Job current=SectOuting.work(m);
        if(current!=null)options.add(say(current.title,START+current.ordinal()));
        long clock=m.level().getOverworldClockTime();
        Job sky=SectDay.sunset(clock)?Job.DUSK:Job.NIGHT;
        if(SectOuting.enoughTime(sky,clock)){
            options.add(say(sky.title,START+sky.ordinal()));
            options.add(say("Watch quietly together.",SILENT+sky.ordinal()));
        }
        options.add(say("Who's out gathering?",ROTA));
        if(!memory.isEmpty())options.add(say("Remember last time?",MEMORY));
        options.add(back());
        String line=current!=null?invitation(current):SectOuting.enoughTime(sky,clock)?invitation(sky):
            "We head out at midday. The cooks need hands at dawn and in the afternoon. For a walk, try a clear evening.";
        return new Page(Component.literal(line),options,0);
    }

    static String rota(int campus,long day,boolean tomorrow){
        int first=SectErrand.hunter(day,campus);
        String[] crew=new String[5];
        for(int i=0;i<16;i++){
            var who=SectCast.at((first+i)%16);
            var task=SectErrand.duty(who,day,campus);
            if(task!=SectErrand.NONE)crew[task.ordinal()]=who.nameIn(campus);
        }
        return (tomorrow?"Tomorrow":"Today")+" at midday, find "+crew[SectErrand.GAME.ordinal()]+" by the wood, "+
            crew[SectErrand.FISHING.ordinal()]+" at the pond, "+crew[SectErrand.WATERCOURSE.ordinal()]+" by the spring and "+
            crew[SectErrand.HARVEST.ordinal()]+" in the fields.";
    }

    static String invitation(Job task){
        return switch(task){
            case TRACK->"Two sets of eyes see more. Point out a rabbit in the school wood and I'll make the cut.";
            case POND->"I can work the line if you hold the net. Will you come down to the jetty?";
            case SPRING->"One end of that pole will be digging into my shoulder all morning. Take the other end at the spring?";
            case FIELD->"Can you catch the stalks as I cut? We lose half the grain to the path if I tie them myself.";
            case SWEEP_UP->"The wind keeps throwing the leaves back at me. Hold the sack down for a minute?";
            case POT->"I'll show you where to cut. If we're both hungry when the bell goes, we'll split the first bowl.";
            case BOWL->"There's room at the table. Let's eat from the same bowl and leave the next one for a late arrival.";
            case DUSK->"The sun's about to drop behind the roofs. Come out for a moment?";
            case NIGHT->"See that gap in the roofs? You can see right out to the edge of the sky from there.";
        };
    }

    static String cue(Job task){
        return switch(task){
            case TRACK->"Crouch empty-handed beside me and look at a rabbit in the wood.";
            case POND->"Crouch empty-handed beside me at the float.";
            case SPRING->"Crouch empty-handed beside me as I draw water.";
            case FIELD->"Crouch empty-handed beside me in the ripe row.";
            case SWEEP_UP->"Crouch empty-handed beside the broom. Stay until the path is clear.";
            case POT->"Crouch empty-handed beside me at the board or stove, then follow the pot.";
            case BOWL->"Crouch empty-handed beside me at my seat to share the bowl.";
            case DUSK,NIGHT->"Walk with me. Stay close under the open sky.";
        };
    }
    static String support(Job task){
        return switch(task){
            case TRACK->"There. I see it. Stay back from the blade.";
            case POND->"Lower. Let the line pass over your wrist.";
            case SPRING->"There we go. Up with the other end!";
            case FIELD->"A thumb's width below the ears. Hold them there.";
            case SWEEP_UP->"Good. Put a foot on that corner.";
            case POT->"Keep that rhythm. The last bit cooks faster than the first.";
            default->throw new IllegalArgumentException(task.name());
        };
    }
    static String returned(Job task){
        return switch(task){
            case TRACK->"That's supper on the shelf. You saw it well before I did.";
            case POND->"Straight into the basket. My sleeves are dry for once!";
            case SPRING->"Look at the waterline. All that way and hardly a drop spilled.";
            case FIELD->"Hear that rattle in the crate? That's tomorrow's bread.";
            case SWEEP_UP->"That's the last leaf. I'm going to enjoy this for as long as the wind lets me.";
            default->throw new IllegalArgumentException(task.name());
        };
    }
    static String food(Dish dish){
        return switch(dish){
            case BROTH->"broth";
            case DUMPLINGS->"dumplings";
            case FLATBREAD->"flatbread";
            case FISH_CAKES->"fish cakes";
            case HOTPOT->"hotpot";
            case NONE->throw new IllegalArgumentException("Empty dish");
        };
    }
    static String taste(Dish dish){
        return switch(dish){
            case BROTH->"Take the first sip. I like the greens that collect at the bottom.";
            case DUMPLINGS->"Bite the corner. If you try it all at once the broth goes down your shirt.";
            case FLATBREAD->"You take the soft middle. I like the burnt edges.";
            case FISH_CAKES->"Break it in two. You can still see the pink through the crust.";
            case HOTPOT->"There. I fished out a good piece for you. Mind the steam.";
            case NONE->throw new IllegalArgumentException("Empty dish");
        };
    }

    private static String recall(SectMember m,ServerPlayer p){
        var book=Life.history(m).memories();
        var who=Life.identity(p);
        for(int i=book.size()-1;i>=0;i--){
            var memory=book.get(i);
            if(!memory.other().equals(who) || !memory.subject().startsWith("school."))continue;
            String reply=reply(memory.subject());
            if(!reply.isEmpty())return reply;
        }
        return "";
    }
    static String reply(String subject){
        for(var dish:Dish.values()){
            if(dish==Dish.NONE)continue;
            if(subject.equals(Job.BOWL.id()+"."+dish.id()))return "I was thinking about the "+food(dish)+" we split. Sit by me next time?";
            if(subject.equals(Job.POT.id()+"."+dish.id()))return "Remember the "+food(dish)+" we made? When you stir, you can feel the first bubbles through the handle.";
        }
        return switch(subject){
            case "school.track"->"I keep looking where you pointed in the wood. A rabbit can disappear in a handspan of grass.";
            case "school.pond"->"I can still feel the tug of that salmon. Let's try your side of the jetty next time.";
            case "school.spring"->"I miss having you on the other end of the pole. The pails keep knocking my knees.";
            case "school.field"->"How did you grip those sheaves without dropping a grain? You must show me again.";
            case "school.sweep_up"->"Every time the wind blows across the court, I remember us chasing that last leaf.";
            case "school.dusk"->"Think of how the light climbed the walls that evening. Which roof do you think it reached last?";
            case "school.night"->"I keep thinking of the stars over our spot. Shall we go back one clear night?";
            default->"";
        };
    }

    static String wish(SectCast person){
        return switch(person){
            case NOVICE->"If we left now, we'd reach the ferry just in time to knead the morning dough.";
            case COPYIST->"I want a letter for myself one day. A long one, with awful handwriting.";
            case ORCHARD->"I'd take my brothers out here. We'd have a good laugh about those three nights in the frost.";
            case SPRINTER->"One day I'll go back to that bend in the pass. I want to see what those mules were looking at.";
            case VOTARY->"I'd like to bring Father up here. I wonder if he'd leave a stone for me.";
            case RUNNER->"I want to build a second crossing. Even when the river rises, the letters should get home.";
            case SLEEPER->"I think I'll put a window in the roof. A small one. I've had enough practice keeping the rain out.";
            case DANCER->"If my aunt were here, we'd be halfway through the second dance. There's plenty of room.";
            case HERBALIST->"At home I could hear the mortar all night. I still catch myself waiting for the next tap.";
            case WANDERER->"I used to make for the road at this hour. Now I wonder who'd come down to see me off.";
            case ANGLER->"My grandmother could thread a net in light like this. I still need a lamp.";
            case READER->"I want to paint a name on a boat one day. Make my brother be the first to read it.";
            case INTERMEDIATE->"If we ever build a second platform, I'd like to choose the wood myself.";
            case INNER->"Someday I'll learn to tie this sash one-handed. I want to teach the others, too.";
            case RINGER->"Grandfather could tell the hour without looking. I cheat and watch the shadow under the eaves.";
            case SENTINEL->"I used to hate this hour. Somebody was always on the wrong side of the gate.";
            case INSTRUCTOR->"I owe my old teacher three dry shirts. I should send them before I forget again.";
            case ELDER->"I want to find the girl who lent me that collar pin. She'd barely recognize the place.";
            case ARCHIVIST->"I'm leaving space for the cooks in the next register. Right at the top.";
            case SWEEPER->"I'd like to make a bench for this spot. Wide enough for two.";
            case GARDENER->"I never found a flower quite the colour of the sky here. I'll keep looking.";
        };
    }
}
