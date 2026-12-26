package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.Direction;

/** Keep both sides of a small dispute within a street or two of one
 * another. The children wrote the endings in their own words. */
record Fairbook(String title,String note){
    static Fairbook at(FairPitch q){
        boolean east=q.east();
        return switch(q.use()){
            case BOAT -> new Fairbook("Six in a Bucket",
                "In our first play, a girl in a wash tub orders a great big ferryman about. We thought the ferryman would mind. He brought his own hat. It has been in every performance since.");
            case BELL -> new Fairbook("The Last Pull",
                "Her brother is still out there. The town has asked her to put the rope down. If you had to choose between the order and a chance of waking the boatmen, how long would you take?");
            case POTTERY -> q.face()==Direction.NORTH?new Fairbook("Two of Everything",
                "The slip house bought twenty bowls in a hurry and sent ten back. The bottoms are still warm. I would like to meet the cook who fed forty people out of ten bowls."):
                new Fairbook("Stacks of Blue",
                "Somebody carried the bowls out to the blue ferry after midnight. Dad thinks they were after his good cobalt. Nobody has told him our neighbors were eating off his tiles.");
            case GLASS -> east?new Fairbook("A Second Moon",
                "When you finish a lamp, turn it upside down. There should be one moon in the glass. If you see two, you have made the same mistake the man at the west kiln made."):
                new Fairbook("Two Moons",
                "The young lady at the south end of the fair would like you to believe I made a mistake. The second moon tells me how full the basin is. I will tell her next year.");
            case TEAHOUSE -> east?new Fairbook("Late Service",
                "I charge one copper for a seat in dry weather. In rain the seats are free and the tea is twice as dear. Last winter six people slept here and I forgot to charge for either."):
                new Fairbook("The Good Cup",
                "A watchman stopped to give me the news. He held my good cup in both hands and forgot to drink. We waited until morning for his little boy. When he came, I dropped it.");
            case KITES -> q.face()==Direction.NORTH?new Fairbook("Wind from the East",
                "No one believed the roofs had a current of their own until my red swallow came back with a fishhook and a note in poor handwriting."):
                new Fairbook("A Very Long Line",
                "Whoever caught my hook, keep it. Tell your red swallow to stop calling at the bait stall. The man has started keeping an account in my name.");
            case RIBBON -> q.face()==Direction.NORTH?new Fairbook("Blue Thread",
                "Someone ordered six lengths of ledger thread. I know it was six because I bit through each one and my teeth were blue for a week."):
                new Fairbook("A Tailor’s Receipt",
                "I charged the man in grey for his silk. The blue cotton was for mending a porter's book. It was only later I wondered why he knew the width of every page.");
            case ORANGE -> !east?new Fairbook("A Fruitless Search",
                "I planted a pip that came out of the quartermaster's pocket. This tree has never borne an orange I have been allowed to keep. I blame the girls at the tea house."):
                q.face()==Direction.NORTH?new Fairbook("Sweet Peels",
                "A small boy tried to buy an orange with a brass key. I let him have the orange and sent him down to the bath to warm up. I did not take the key."):
                new Fairbook("Oranges for Three",
                "We had two. A man on the road cut his in half so the little one could have some. I had forgotten anyone could be that hungry.");
            case SUGAR -> east?new Fairbook("Window Sugar",
                "Mum says hot sugar will take the shape of anything. I tried the key I found by the gate. It took us an hour to get it out and all afternoon to eat the evidence."):
                new Fairbook("A Test of Courage",
                "I sent a bag of sweets to the tilt. It came back full. One of the riders thought the dragon on the label meant I had used peppers again. Sensible fellow.");
            case SAFFRON -> new Fairbook("The Last Ten Bowls",
                "Turn a dish over and there is another smaller dish under it. It is an old kitchen trick. If the potters ask, I have no idea what happened to their glaze.");
            case ARCH -> q.face()!=Direction.NORTH?new Fairbook("One Pace",
                "At the top of the stair the last of the boats was passing under the arch. At the foot of it the water was already round my ankles. I took one more pace and it was over my knees."):
                east?new Fairbook("The East Program",
                "Walk east from here to the little stage. The ferryman has lent us his hat and promised to laugh in all the right places. By the far corner the paper lights go up."):
                new Fairbook("The West Program",
                "The watch has asked us to put the bell girl back in the play. She has asked if she can play her brother. If you get the cue right, look at her face.");
        };
    }

    static void put(OathholdCanvas c,FairPitch q){
        var script=at(q);
        int u=q.stage()?10:0;
        var note=q.stage()?List.of(script.note,
            "Ring the little bell at the left of the stage when the player in red lifts a lamp. Use your empty hand. You have a part in the play too."):List.of(script.note);
        c.lecternBook(q.x(u,9),1,q.z(u,9),q.face(),script.title,"Fair committee",note);
    }

    static void corner(OathholdCanvas c,int s){
        c.lecternBook(s*206,1,198,Direction.NORTH,s>0?"The First Light":"Light for a Stranger","Lantern makers",
            List.of(s>0?"I used to write my own name on every light that went up. Then I lost my brother in the harbor. Now I write his. He says that is going too far. He was only missing for a day.":
                "When we sent the first one up, there were two people standing here. By the time it passed the tower, there were forty. Next year we made enough for the whole street.",
                "At dusk we hoist the paper lights above both south corners. Use plain paper on the low lamp. There is a surprise for anyone who has played both parts."));
    }
}
