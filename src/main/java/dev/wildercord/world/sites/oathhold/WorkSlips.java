package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** One page by the tool, one at the cart entrance. The person who
 * did the work seldom agrees with the person sending the bill. */
record WorkSlips(String title,String voice,String front,String directions,String reply,String sender,String back){
    static WorkSlips notes(OuterWorkshop shop){
        return switch(shop){
            case BELLHOUSE -> new WorkSlips("The Sister Bell","Bellfounder Naia",
                "My father cast the great bell and its little sister from one pot. He said you could strike one and make the other tremble. For years I told him it was a draught in the shop.",
                "Strike the little bell on the black stone with a bare hand. When the big one swings, watch what falls out of the mouth. My father has been waiting a long time for an apology.",
                "A Blanket for Bronze","Sen, infirmarian",
                "A guard came asking how many times we heard the child ring. Nobody in the infirmary could agree. We had wrapped the small bell in the blankets from the beds and still it kept answering.");
            case GLASSHOUSE -> new WorkSlips("How to Take a Cutting","Sen, infirmarian",
                "They brought us seventy people that night and there were fourteen beds. We carried the youngest up to the winter garden. A girl made a roof out of her coat and the lowest branch.",
                "Take a poppy to the green stone. We can put a second root on that stem. Bring your friends close if they need a little looking after.",
                "On Waking","Kit",
                "I kept my teeth tight on the key so it would not sink. It was still there when I woke up. The girl told me I had been biting the stem of a flower for an hour. Both of us were right.");
            case BREADHOUSE -> new WorkSlips("Eight White Sails","Hill, night baker",
                "Before my daughter was tall enough to see over this counter she saw the mill turn backwards. She ran in shouting that we had eight sails. I told her to go to bed.",
                "Bring three wheat to the bale on the black stone. We will bake for you while you climb. Through the tower door, take the stair by the bookcase.",
                "The Bread Book","A baker's daughter",
                "I was looking into a puddle. The real mill had stopped. The other one went on turning when the moon came out. They hid a book in our flour sacks that night. I put it behind the chimney at the Leaping Marlin.");
            case WEIGHHOUSE -> new WorkSlips("Six Missing Hours","Collector Fen",
                "The scales are honest. A full day on this side, half a day and a purse of six hours on that. I sat here till the close and the arm did not move once.",
                "Try the two rough blocks with a bare hand. Gold adds three on the left, iron five on the right. Each takes four weights. Touch again to clear that pan. I will open the account when they balance.",
                "Where a Penny Goes","South porter",
                "He walked away for dinner. I put the girl's purse on the scales and the arm went all the way down to the floor. Nobody owes that much. See if there is another leaf stuck to the back of the account.");
        };
    }

    static void put(OathholdCanvas c,OuterWorkshop lot){
        var a=notes(lot);
        c.lecternBook(lot.x(-4),1,lot.z(14),lot.face(),a.title,a.voice,List.of(a.front,a.directions));
        c.lecternBook(lot.x(5),1,lot.z(-18),lot.face().getOpposite(),a.reply,a.sender,List.of(a.back));
    }
}
