package dev.wildercord.world.sites.oathhold;

/** A personal note follows each spare bowl. The last runner sends a
 * portion back to the landing where the trays are being collected. */
record TrayStory(String intro,String detail,String request,String answer){
    static TrayStory forPost(int n){
        return switch(n){
            case 1->new TrayStory("I can carry a bowl on my head. Ansa says I can try with cold porridge first.",
                "She let me practise on a hat stand yesterday. It belongs to the guild. We still haven't got the oats out.",
                "Tell Nim I passed my test.","On a hat stand? I said it had to be something with knees. All right, she's hired.");
            case 2->new TrayStory("My apron came off a ship. I can tell you which one by the way it smells after rain.",
                "Only the Kite carried cloves. There's still a little brown star in the hem.",
                "Ask Beryl to guess the spice.","Cloves. I packed that hold. I sneezed for three whole tides.");
            case 3->new TrayStory("See the little brass feet? There's one for every time I burnt the table.",
                "Four feet are one too many on a ship. I file a little off one so it rocks. Makes the sailors feel at home.",
                "Tell Finch the foot is short on purpose.","I folded half a menu to wedge it up. Now I know why it keeps falling out.");
            case 4->new TrayStory("Every time the owl turns round I hear somebody whisper a name.",
                "My brother used to sit up there and shout mine through a tube. He's grown up and gone to sea. I still hear it.",
                "Ask Moss if the owl knows me.","Finch! I can make it say his name with a blade of grass. Don't tell him.");
            case 5->new TrayStory("I grow everything in this bowl except the salt.",
                "These little onions went to sea with my aunt. They came back sprouting in a woollen sock.",
                "Tell Heba what the green ends are.","Sea onions. I won't eat the sock. I've put it by the fire for her aunt.");
            case 6->new TrayStory("There's a blind turn by the bridge. We sing the names of the dishes before we go round.",
                "Three of us came round singing the same dish. Spilt the lot. Now we add a high note for a hot pan.",
                "Give May the high note.","You got the note exactly right. The gulls think there's a whole fish in there.");
            case 7->new TrayStory("I've been minding this bridge since I could see between the rails.",
                "There was a little bell for the boatman. When he stopped coming back, I kept on ringing it anyway.",
                "Tell Light there's a bell under the deck.","I can hear it. For ten years I've been leaving a coin on that rail for the boatman.");
            case 8->new TrayStory("Take one step towards me. Hear that? One of the boards is hollow.",
                "Every year I put a coin down there. When they open up the bridge, somebody can pay the fare.",
                "Ask Opal what the old crossing cost.","Two pennies and a button. Here, take mine. I can hold this coat shut till we get home.");
            case 9->new TrayStory("This is the only part of town where I still get lost. Too many reflections.",
                "When I was little I waved to myself across the water. One day I waved with both hands and she kept one down.",
                "Ask Rin which hand she waved with.","Left. The other one was holding the rope. I thought she'd never notice me.");
            case 10->new TrayStory("Mind the bottom step. It goes green as a lime whenever a big ship gets in.",
                "The whole canal rises a finger. I keep a pencil line under the step, just to tell if the tide is making promises.",
                "Ask Nai if the line is wet yet.","Dry as a biscuit. Good. I've hung my best coat under the bridge.");
            case 11->new TrayStory("I take the morning shift. My sister takes the afternoon. We trade aprons at noon.",
                "She usually leaves me a peach stone. I plant one a year in the old yard. We're up to five trees.",
                "Remind Kes to save the stone.","Already in the pocket. Tell Nai this one grew in the yard.");
            case 12->new TrayStory("Pick a number under ten. That's how many slices my sister thinks there are in a loaf.",
                "If you can see the sun through your slice, they gave you the summer loaf. Ask for winter.",
                "Take Farth the winter slice.","At last! I can make a doorstop with it while I eat the rest.");
            case 13->new TrayStory("Nobody has knocked on my office door since the flood.",
                "We took it off the hinges and carried six people to safety on it. Rose turned it into a bench.",
                "Ask Rose where my door went.","Under the cherry tree. Everyone who sat on it that night carved their name underneath.");
            case 14->new TrayStory("The trick is to look at the far end of the street. Never look at the soup.",
                "First time I tried, I walked straight into a soldier. He stood very still till I'd wiped the carrots off him.",
                "Tell Bay I'm still working on the trick.","I gave the soldier a spoon. He's been on this beat ever since.");
            case 15->new TrayStory("People clap whenever I pass the little theatre. It's very encouraging.",
                "I was a great sea monster last winter. You can still see the tail if you look behind the curtain.",
                "Ask Tove for the other half of the monster.","That would be me. I was the front half. They paid us one wage.");
            case 16->new TrayStory("If you look sideways at the lid you'll see the whole parade, upside down.",
                "My father polished it like this so he could watch the actors while he stirred. Never missed a scene.",
                "Ask West what play is on.","The girl with the wooden horse. The horse gets the last word.");
            case 17->new TrayStory("Stand here a moment. Even in summer there's a cold wind from the west.",
                "I keep an extra scarf behind the green shutters. In winter somebody puts it on the statue.",
                "Tell Vesta I've found my scarf.","Has it still got both tassels? The little birds like the red wool for nests.");
            case 18->new TrayStory("I used to charge a penny for a spoon and give the soup away.",
                "Then Lute came along with a heel of bread. Six good mouthfuls and he ate the spoon as well.",
                "Tell Lute he owes me a penny.","A penny for a spoon I never got? Fine. Look in the bread for the change.");
            case 19->new TrayStory("I can play a jig on the lids. Nobody lets me do it when they're full.",
                "I wrote one for the captain. He called it a very good way of getting people out of bed.",
                "Ask Beck what the captain calls the tune.","Reveille with dumplings. He had me write it in the watch book.");
            case 20->new TrayStory("The first time we came up these steps we carried a whole boat.",
                "I was at the back. I couldn't see what was ahead of us, so I counted every step aloud.",
                "Ask Pear how many steps there are.","Sixteen up and sixteen down. Beck counted seventeen. I think he counted my foot.");
            case 21->new TrayStory("I'm quite happy here on the first flight. I used to be frightened of heights.",
                "Sorrel stuck a sweet on every step. I made it to the landing before I thought to look down.",
                "Ask Sorrel about the sweets.","Mint drops. There were sixteen when we started. I ate the top eight waiting for Pear.");
            case 22->new TrayStory("If I hold this up to my ear I can tell what's inside.",
                "Pumpkin makes a soft slap. Beet knocks twice. Leek never tells you anything at all.",
                "Test Fox. Don't lift the lid.","Leek! I saw Sorrel holding it up to his ear and frowning.");
            case 23->new TrayStory("My mother had a garden up here. She named every rose after somebody in the watch.",
                "Every time a knight came home, she cut a flower for them. Some of those bushes grew very tall.",
                "Tell Mina there's a rose for her father.","I've been looking for it all morning. We'll take it to him after his shift.");
            case 24->new TrayStory("Can you hear somebody tapping? That's my father counting the boats at the table.",
                "He counted them twice every evening for years. He says if anyone comes in late we'll need another place.",
                "Ask Lady Gorse to keep a seat.","Every night. A clean cloth and a warm bowl by the door.");
            case 25->new TrayStory("When the kitchen chimney fell they made me keeper of the last spoon.",
                "I wore it on a chain beside the key to the city. It drew longer queues than the key.",
                "Take this one back to Mina for the watch.","For my father? She remembered. He'll want to bring the spoon back himself.");
            default->throw new IllegalArgumentException("Unmarked stretch "+n);
        };
    }
}
