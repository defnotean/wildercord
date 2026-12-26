package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.Lane.Use;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import static dev.wildercord.world.sites.oathhold.Lane.Use.*;
import static net.minecraft.world.item.Items.*;

/** Something one trade can do for another. Pick a place to set the table
 * or a person to include. The reply changes what happened while away. */
public record TableStory(Use need,String question,Ending first,Ending second){
    public record Ending(String answer,String news,String later,Item present,int count){
        public ItemStack gift(){return new ItemStack(present,count);}
    }
    public Ending ending(boolean two){return two?second:first;}
    private static Ending end(String answer,String news,String later,Item present,int count){
        return new Ending(answer,news,later,present,count);
    }
    public static TableStory of(Use work){
        return switch(work){
            case ANVILS->new TableStory(COPPERSMITHS,
                "The new lad made a spoon. He wants to quench it with everyone watching. His hands shake when he has an audience. Shall we clear the room?",
                end("Give him the floor","He put the hot end in first. Dead quiet until it hissed. Then somebody started banging a ladle on the hearth.",
                    "He's made a whole row now. You can hear them knocking about in my pocket.",IRON_INGOT,9),
                end("Stay after closing","He leaned over the bucket so long his reflection grew a moustache of steam. Look at that curve. Fits a child's mouth.",
                    "The small spoons have gone to the sickroom. He carries the soup himself.",GOLDEN_APPLE,2));
            case COOPERS->new TableStory(LOCKS,
                "There was a barrel in the flood with a dry mouse inside. We've built it a house in the stave shed. Where do we put the little brass latch?",
                end("Latch the grain bin","I fitted it. Saw a pair of whiskers having a good look at my work. We'll be negotiating for crumbs.",
                    "The children leave crumbs by the latch. There's a sparrow in on it now.",GOLDEN_CARROT,12),
                end("Latch the cat flap","That's the first night the old mouser has slept indoors since the flood. He's taken the best chair.",
                    "You can hear two little snores if you listen. One in the stave shed, one by my knee.",SCAFFOLDING,32));
            case COPPERSMITHS->new TableStory(COOPERS,
                "I was ten when I made my first basin. If it rained you'd hear the drops all down the street. I want to make a drum of the old thing.",
                end("A dancing drum","The cooper stretched a skin over your barrel. We played through two pairs of shoes.",
                    "The little ones march to the well behind me. Nobody ever asks them.",JUKEBOX,1),
                end("A fog drum","We rolled it to the river. Three beats from here and the ferryman found the steps blind.",
                    "Every boat knows our sound now. Two low, one high. Listen at the river.",BELL,1));
            case LOCKS->new TableStory(ANVILS,
                "The fire door jammed on flood night. There's a brass name under a foot of slag. I can lift the stone with a good pick. What do we tell the family?",
                end("Bring them here","Old Bess brought her glasses. It was her own name. She took a rubbing on the back of her shopping list.",
                    "She still calls once a week to polish that bit of brass.",GOLD_INGOT,8),
                end("Take them a rubbing","The paper tore over the S. Bess ran her finger through the hole and said she'd know her father's lettering anywhere.",
                    "The family have hung that torn sheet in the good room. They framed the hole too.",DIAMOND,1));
            case BOOKBINDERS->new TableStory(HERBS,
                "My neighbour can't see the page any more. She's halfway through a murder and furious about it. There's a plant ink she can just make out.",
                end("Read aloud too","She made me do the voices. There were six people under the bed when I left. I have to go back tonight.",
                    "We read on the step now. Half the street knows the voices.",BOOKSHELF,6),
                end("Print the letters big","The berries gave us just enough ink to write the last chapter on the wall. You'll know who did it from the doorway.",
                    "She's writing her own ending. We need another wall.",GLOW_INK_SAC,12));
            case HERBS->new TableStory(DRAUGHTS,
                "My sister's leaving the city. I want to send her a map. Where exactly would you start a map of home?",
                end("The kitchen","Got a drop of broth on the page. I drew a table round it. She'll know which chair I sit in.",
                    "A letter came. There's a matching stain from her kitchen.",PUMPKIN_PIE,9),
                end("The wild garden","I glued a flower at every bend. By the time she gets there she'll have a little packet of seeds.",
                    "The first letter smelled of mint. She found the packet.",BEE_NEST,1));
            case GLOBES->new TableStory(BOOKBINDERS,
                "I can draw every star from here to the roof post. My father could find north with his eyes closed. I want to put his way in a book.",
                end("Start with a sound","He said there was a loose shutter on the north face of the tower. Forty years of navigation by one bad hinge.",
                    "We heard it last night. There was a whole row of us on the roof, eyes shut.",COMPASS,2),
                end("Start with a smell","He said the north wind smelt of apple peel. We've pressed one long curl in the binding.",
                    "He goes round with an apple in his pocket now. In case anybody asks.",GOLDEN_APPLE,2));
            case DRAUGHTS->new TableStory(GLOBES,
                "A boy says he's seen two suns over the lamp house. Laughed him out of here on Monday. Today I saw them too. Lend me a good lens?",
                end("Take him along","He held the glass steady for me. One light came off the peach house. I apologised all the way down the stairs.",
                    "He's taking visitors up there. One button a head. Made his first coat already.",AMETHYST_SHARD,20),
                end("Invite the class","Twenty noses at the window. He made me say it twice. Yes, you were right. Yes, I was wrong.",
                    "I've a room full of small astronomers every Monday now.",ENDER_PEARL,4));
            case RUGS->new TableStory(SILKS,
                "Grandfather wore a hole through the rug pacing beside my cradle. I'm about to put the cradle there again. What should I do with the hole?",
                end("Sew a moon over it","A white moon, in the dark blue. Thought the baby had fallen asleep. She was trying to catch it.",
                    "Every visitor has to see the moon before they're allowed to see the baby.",GLOWSTONE,8),
                end("Bind the edges","You can still see the floor through it. I put my own foot in. A perfect fit.",
                    "I'm wearing a path at the other end. I know what to do with the next hole.",RABBIT_HIDE,6));
            case SPICES->new TableStory(BAKERS,
                "I just found the tin of cinnamon my mother hid in the chimney. I've invited all six of her sisters to taste the first pie. How much shall I use?",
                end("Just a pinch","They ate in complete silence. When I lifted the cloth all six had scraped the crumbs into little piles to take home.",
                    "We have an extra chair on baking days. Come and sit by me.",GOLDEN_CARROT,12),
                end("The whole tin","Somebody sneezed and set off the others. We were wiping our eyes for ten minutes. Tasted exactly like hers.",
                    "They call me Chimney now. I can live with that.",FIRE_CHARGE,12));
            case BAKERS->new TableStory(RUGS,
                "The queue for bread starts forming at dawn. Old Rin stands on cold stone for an hour to be first. I've been thinking about a strip of carpet.",
                end("Roll it to her door","She walked down it waving to both sides like a queen. We charged her the usual. She insisted.",
                    "Rin's lending us the royal umbrella on wet days.",EMERALD,7),
                end("Pad the bench","She invited three people to sit with her. Someone else got the first loaf. She had quite forgotten to mind.",
                    "Rin and the other three come early now. They play cards till the shutters go up.",HAY_BLOCK,9));
            case SILKS->new TableStory(SPICES,
                "The loom sings on the high notes. I've promised to sing the low ones at my brother's wedding. Hear that squeak? I need honey. And advice.",
                end("Sing beside him","He came in a whole verse early. I followed. The loom finished on its own to tremendous applause.",
                    "He's asking for a copy of the tune. How do you write down a loom?",GOLD_INGOT,5),
                end("Teach the guests","We passed the spoon round. It was the loudest wedding in our street since the bell maker married the drummer.",
                    "There are spoons on strings outside the door. My brother keeps adding more.",NOTE_BLOCK,8));
            case NETS->new TableStory(Use.SALMON,
                "There's a seal by the ropes. She dropped a boot at my feet and waited. I think she expects payment.",
                end("Trade for the other","She brought back a red one. Different foot, different size. I'm beginning to suspect there's a whole shop down there.",
                    "A tiny slipper today. I'm hanging up the ones I can't match.",LEATHER,12),
                end("Let her keep it","She swam off with the fish. Next tide she came by with a little seal, asleep in that boot.",
                    "The little one knows your step. Come down with me after tea.",NAUTILUS_SHELL,3));
            case TACKLE->new TableStory(STEVEDORES,
                "My first mate has been afraid of open water since we capsized. Today he brought down his hat. A small boat would get him started.",
                end("Stay by the pier","We tied up at both ends. He sat there for an hour, hat on, naming the ships for me.",
                    "We're down to one rope now. He says we can try a turn next week.",SEA_LANTERN,8),
                end("Let him steer","We went round the nearest pile once. He kept steering long after I'd hauled us up on the shingle.",
                    "He wears the hat to bed on sailing days.",PRISMARINE_SHARD,18));
            case SALMON->new TableStory(TACKLE,
                "I haven't thrown a line since my daughter beat me in the harbour match. She says I can have a return bout. She's taken my good rod.",
                end("Fish together","We both struck at once. Spent the afternoon picking our hooks apart. Best afternoon I've had in years.",
                    "She put the two hooks on one chain. Presents them to the worst pair every spring.",PUFFERFISH,3),
                end("Go for the cup","I landed a beauty. She landed its mother. She's offered me the use of the cup on Tuesdays.",
                    "It's Tuesday somewhere. Shall I get the cup down?",GOLD_INGOT,6));
            case STEVEDORES->new TableStory(NETS,
                "A dog waited on the quay all night for a man who came in by the east road. We've got a lead coming. Who should we fetch first?",
                end("Take the dog home","It hauled me up three flights, turned round and hauled the man straight down again. They wanted to see the tide.",
                    "They both walk me now. An hour every evening.",BONE,24),
                end("Fetch the man","He came running in his stocking feet. The dog waited until he knelt, then knocked him flat.",
                    "He's stopped wearing his good stockings to the quay. A sensible man.",HONEY_BLOCK,6));
        };
    }
}
