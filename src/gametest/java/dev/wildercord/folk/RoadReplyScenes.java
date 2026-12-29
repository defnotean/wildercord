package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.LanternStory;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadLetter.Step;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadHand.MILLER;

abstract class RoadReplyScenes extends RoadReplyGallery {
    protected void startDay(boolean other){
        prepare();
        acquaintance();
        server(()->{
            seals(LampBook.SENT,other);
            // Four pages, including a short final page. Counting all
            // entries catches dropped letters and hidden options.
            var folder=new RoadReplyVoice(companion,guest());
            for(int i=0;i<4;i++){
                var page=folder.page(RoadReplyVoice.OPEN+i);
                check(page.menu().size()==switch(i){case 0->5;case 3->3;default->6;},"shelf "+i+" "+page);
            }
        });
    }

    protected void read(LanternStory story){
        client.waitTicks(25);
        server(()->{
            face(companion);
            String begun=RoadReplies.begin(companion,guest(),story,true);
            check(begun.equals("agreed"),"open "+story+" "+begun);
            check(RoadReplies.bag(guest()).active().step()==Step.PLANNED,"older memory used for "+story);
        });
    }

    protected void saw(LanternStory story,Moment event){
        server(()->{
            var draft=RoadReplies.bag(guest()).find(story);
            check(draft!=null && draft.step()==Step.SHARED && draft.memory().orElseThrow().event()==event,
                "no real "+event+" "+draft+" "+trip(companion));
        });
        System.out.println("ROAD REPLY watched "+event+" for "+story.writer);
    }

    protected void keep(LanternStory story){
        leave();
        server(()->{
            var p=guest();
            var draft=RoadReplies.bag(p).find(story);
            check(RoadReplies.finish(companion,p,draft,true).equals("ours"),"finish "+draft);
            check(RoadReplies.bag(p).find(story).step()==Step.PRIVATE && !RoadReplies.mayShow(keeper,p),
                "private letter appeared at second post "+story);
            check(RoadHand.look(companion)==MILLER && !booked(p),"lost role or stale company");
        });
    }
}
