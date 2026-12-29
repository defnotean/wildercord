package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

/** Same clock as the counter motions and the original market chat.
 * Only a filled order continues into the 48 tick parcel animation. */
enum WindowScene {
    PASSING,QUESTION,AGREE,ADAPT,BRING,REMADE,WEEK,RESULT;
    private static final WindowScene[] SCENES=values();
    static final int CONTACT=TURNS*LaneTrip.CHANGE+24;
    static WindowScene of(long data){return SCENES[(int)(data>>>SCENE)&7];}
    long beginAt(long now,Lane.Use trade,boolean keeper){
        return cue(now,Act.CHAT,trade,0,keeper)|((long)ordinal()<<SCENE);
    }
    int spoken(){return (this==AGREE || this==ADAPT?2:TURNS)*LaneTrip.CHANGE;}
    boolean delivery(){return this==BRING || this==REMADE;}
    int end(){return spoken()+(delivery() || this==PASSING?48:0);}
    String line(Lane.Use trade,int turn){
        var story=WindowStory.at(trade);
        var plan=story.plan(this==ADAPT || this==REMADE || this==RESULT);
        return switch(this){
            case PASSING->"";
            case QUESTION->story.trouble().at(turn);
            case AGREE,ADAPT->turn==0?plan.agree():plan.promise();
            case BRING,REMADE->plan.ready().at(turn);
            case WEEK,RESULT->plan.later().at(turn);
        };
    }
}
