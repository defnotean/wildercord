package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** On the sixteen public slips, the people who lent their boats
 * remember who borrowed them and what floated home. */
final class OarBook {
    private OarBook(){}
    private record Skiff(String name,String log){}
    private static Skiff log(WillowBank q){
        int i=4*q.side().ordinal()+switch(q.along()){
            case -168 -> 0;
            case -72 -> 1;
            case 72 -> 2;
            case 168 -> 3;
            default -> throw new IllegalArgumentException("No slip here");
        };
        return switch(i){
            case 0 -> new Skiff("Crumb","Dad said a fishing boat was a foolish place to sleep. He woke in it with the water level with his windowsill. I hadn't stopped rowing since dark.");
            case 1 -> new Skiff("Hungry Anne","The first thing through the arch was a chair. The second was a tablecloth. I rowed straight up to the inn to see who had left the windows open.");
            case 2 -> new Skiff("Pearskin","Anne came back with five cooks. I took the sixth, a quiet lad with his thumb in the neck of a bottle. He had put his wages inside to keep them dry.");
            case 3 -> new Skiff("Mrs Pike","They told us to take the flour uphill. We took the miller instead. He still gives me a loaf every week and every week says this makes us even.");
            case 4 -> new Skiff("Five Knots","Look at the thwart. The champion broke it with the butt of her spear, trying to fend off a barrel. She came by with a plane and fixed it herself.");
            case 5 -> new Skiff("Lark","Whoever took my boat the night of the early bell, I hope your dog is better. He left a little yellow paw print in my varnish. I painted around it.");
            case 6 -> new Skiff("Apology","To the owner of Lark. His leg has healed. He growls at running water, but a bath was always a fight. Meet me by the red flags on Lists Road.");
            case 7 -> new Skiff("Splinter","On the return trip I found a bright new oar under the south arch. The sawyer says the marks are his. He made six that night, all from one door.");
            case 8 -> new Skiff("Half Page","I was going to wrap my feet in all those papers. Then the miller held one to the light. The watermark showed a little bird with a key in its beak.");
            case 9 -> new Skiff("West Wind","The girl who rang the abbey bell rode here in a tub with two handles. I tied it on behind. She insists that made her the captain.");
            case 10 -> new Skiff("Solemn Vow","I told the gate watch that the bell girl could have my dry stockings. I was very moved by her tears. The stockings on the line were my wife's.");
            case 11 -> new Skiff("Lampwick","Our youngest had gone out after a lantern. He came back with a stranger's coat and a story about a second sun. The coat was grey and very heavy.");
            case 12 -> new Skiff("Thimble","I took the blanket maker across. She cut every one of her good white blankets into halves. I will never forget the sound of those shears.");
            case 13 -> new Skiff("Small Mercy","If you find a brass key, return it to the lamp keeper. I have fished up eleven keys since the flood and each of the eleven has opened somebody else's door.");
            case 14 -> new Skiff("Rain Check","The rescue crews went out to sea. Those of us with little boats came here to pass food and news under the bridges. It is easy to forget the distance on foot.");
            default -> new Skiff("Turn Again","The last thing I picked up was a pair of stockings. Someone had sewn a gold star inside each heel. I left them drying on the north guard's chair.");
        };
    }
    static String name(WillowBank q){return log(q).name();}

    static void read(OathholdCanvas c,WillowBank q){
        var ship=log(q);
        c.lecternBook(q.x(-3,16),1,q.z(-3,16),q.side().face,ship.name(),"The boat book",
            List.of(ship.log(),"Borrow a boat. Follow the lamps under the bridges. At the corners look for bread southeast, planks southwest, paper northwest and wool northeast. Bring three wheat seeds to someone casting from a slip for a share of the catch."));
    }

    static void mill(OathholdCanvas c,WillowBank q){
        var trade=MillTrade.at(q.side());
        String memory=switch(q.side()){
            case SOUTH -> "Early that winter I marked a small debt on the wall here. After the flood a woman came to collect it. I gave her a loaf. She gave me a hug. I have stopped counting.";
            case WEST -> "My best oak door made six good oars. I wedged the lock open with a knife and left it on the doorstep. We had nothing left to shut out.";
            case NORTH -> "The stranger in grey asked for blank ledger paper. I held a sheet by the lamp and his face changed at the bird in the corner. He took the whole pile.";
            case EAST -> "A quiet boy washed up with a key on a cord around his neck. The cord was cutting his throat. I had my shears. He has been trying to find that key for months.";
        };
        c.lecternBook(q.x(2,6),1,q.z(2,6),q.side().face.getOpposite(),trade.name(),"Mill accounts",
            List.of(memory,"Use the iron plate beside this book. "+trade.instructions()));
    }
}
