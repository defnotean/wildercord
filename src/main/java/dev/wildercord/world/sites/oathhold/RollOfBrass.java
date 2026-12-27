package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.WingMaker.Job.*;

/** Stable positions in the guild roll, from the market doors to the press. */
final class RollOfBrass {
    private RollOfBrass(){}
    interface Register {
        void add(int x,int z,int dx,int dz,float yaw,float end,WingMaker.Job job,String name,String story);
    }
    static void each(Register r){
        r.add(-38,32,0,10,90,-90,COIL,"Birket Loom",
            "My mother's walking stick had a spring in the heel. I took it out to make my first bird. Mind, she could still catch me.");
        r.add(-32,33,0,11,-90,-90,GLASS,"Cail Crane",
            "I leave a tiny patch of clear glass in the eyes. Hold one up to the light and you can see the world the way a swallow does.");
        r.add(-41,46,-8,0,180,0,LACER,"Yewa Plume",
            "Cail lets me see the canal through a piece of blue glass. I've spent the whole week trying to dye this thread that colour.");
        r.add(-31,42,0,4,-90,-90,DRAFT,"Sari Cornet",
            "See the hole in the middle of every pattern? That's where I wore the paper through, turning it and turning it till the two sides matched.");
        r.add(-37,45,0,10,-90,90,GRAIN,"Bast Wint",
            "The wild birds get their breakfast here too. The first time I filled the tray, the brass ones stood back to let them eat.");
        r.add(-31,47,0,9,-90,0,FILE,"Cass Pillar",
            "Bast thinks the birds have manners. I happen to know the little brass feet were stuck in a crack in the paving.");
        r.add(-48,50,9,0,0,0,NOTE,"Brin Mire",
            "I earned my first loaf imitating a kettle. I can do every kettle on this street except Sela's. Hers goes up at the end.");
        r.add(-50,54,0,9,-90,-90,GRAIN,"Wava Salt",
            "There are thirteen real swallows up in the roof. Come winter, every one of them knows which pocket I keep the millet in.");
        r.add(-38,52,0,3,90,90,TENDER,"Sela Wren",
            "I made the first music box. My little girl wrote back from the school to say the lock at home had never sounded anything like that.");
        r.add(-37,61,0,12,90,90,TENDER,"Culm Vine",
            "Sela's daughter sent us three pages on the sound of a door. We got the creak right last winter. Now we're working on the latch.");
        r.add(-32,58,0,10,-90,0,LANTERN,"Kori Rill",
            "When my lantern goes out the birds fly a little lower. Last night one lit the way to my door and waited until I got in.");
        r.add(-28,63,0,9,180,90,TOOL,"Tup Bronzebow",
            "I drive the little pin that lets the wing fold. Too much force and you've made a beautiful paperweight.");
        r.add(-39,66,-9,0,180,180,LACER,"Iden Peel",
            "When a swallow goes to a school, we work their colours into the tail. Look for the stitch in the middle. That's mine.");
        r.add(-44,69,0,7,0,0,NOTE,"Timmon Finch",
            "The note that carries furthest came off a broken roof tile. Brin offered me a whole kettle for it.");
        r.add(-31,74,0,4,-90,-90,GLASS,"Kito Bottle",
            "I used to paint the eyes wide open. Then one of the school cooks told me how it felt to be watched all the way through supper.");
        r.add(-32,81,0,11,-90,90,COIL,"Tam Star",
            "A boy at the canal asked how many turns there are in a flight. I let him unwind a spring on the bridge. He was there till tea.");
        r.add(-38,78,0,11,90,0,LANTERN,"Ayla Inkwood",
            "You can read a letter by the light of a bird's breast. Whoever thought of that must have had to share a room.");
        r.add(-48,89,9,0,90,0,GRAIN,"Willa Knot",
            "The day the water came in, I put the seed in my boots and went barefoot. The lane was bright with grass the next spring.");
        r.add(-45,93,0,9,-90,-90,DRAFT,"Fenna Clock",
            "I've drawn wings for three sizes of bird. My son's done a fourth. We may need a bigger street.");
        r.add(-33,95,0,9,90,-90,FILE,"Mara Fair",
            "I tried making the joints silent for a lady who works nights. She brought it back. She missed hearing it come down the chimney.");
        r.add(-37,93,0,9,90,90,TOOL,"Renny Clay",
            "Do you see the little circle inside a rivet? My daughter punches those. Her hands are steadier than mine already.");
        r.add(-30,107,0,9,-90,90,NOTE,"Dot Tenbells",
            "Every market has a note. Here it's that long low whistle when the wind gets into the cloth stalls. Listen for it as you turn.");
        r.add(-37,106,0,7,90,90,LACER,"Paz Aven",
            "I braid a scrap from each stall into the market birds. The baker tried to give me a strip of pastry.");
        r.add(-41,118,-11,0,0,0,TENDER,"Avi Shore",
            "I once tried to teach an old bird the way to my new house. It kept bringing me things from the old one. First a nail, then a key.");
        r.add(-49,111,-12,0,180,0,FILE,"Mika Orris",
            "Avi's bird came here with a key too big for its claws. I gave it a hook under its chin. I never did ask what the key opened.");
        r.add(-63,117,-11,0,90,180,GRAIN,"Osric River",
            "These sacks have to be light enough to fly. I take a handful out of each and put it in a pan for the pigeons.");
        r.add(-64,112,-11,0,180,180,COIL,"Nesi Kelp",
            "I was taught to wind a spring around my smallest finger. That was fifty years ago. I keep a brass copy of the finger now.");
        r.add(-76,115,-16,0,90,90,TENDER,"Brial Rye",
            "The market bird comes to me for a rest at noon. Half the stallholders set their clocks by it. Don't tell them it slept in today.");
        r.add(-92,118,-12,0,-90,0,LANTERN,"Jo Dusk",
            "See that line of light by your feet? It used to run all the way to the forge. The new market was built right across the middle.");
        r.add(-97,112,-14,0,180,180,LACER,"Shai Nettle",
            "My sister sends a strip of new cloth every year. When I see the pattern I know what the children at her school will be wearing.");
        r.add(-107,117,-11,0,0,0,TOOL,"Adair Step",
            "I used to set horseshoes. A bird takes rather more nails and has rather less to say about the whole business.");
        r.add(-112,113,-11,0,180,90,NOTE,"Kitt Beam",
            "I can call a bird from the forge with two notes. The third note brings my dog, so I have to be careful.");
        r.add(-120,117,-10,0,0,0,GLASS,"Vane Holland",
            "I put silver behind the pupils. Looking in, you'll see the last face that bent over the bird. Usually it's your own.");
        r.add(-123,111,0,-12,-90,-90,DRAFT,"Elby Wain",
            "When the forge takes a new apprentice I ask for a sketch of a bird. The ones with room for a heart go on the wall.");
        r.add(-129,108,0,-9,0,90,GRAIN,"Loh Quay",
            "Kite's been borrowing my measuring cup again. I can tell by the little piles of seed on the stone.");
        r.add(-130,99,0,-4,90,90,BLADE,"Tamra Seal",
            "I leave the edge dull. Last time someone asked for a sharp wing I showed them the scars on my apron.");
        r.add(-124,96,0,-11,-90,90,LANTERN,"Brun Piper",
            "My father used to carry the lights up this lane on a pole. I keep one of his old wicks in the heel of mine.");
        r.add(-128,93,0,-13,90,-90,TOOL,"Dora Moor",
            "I lent a jeweller my smallest hammer. He returned a smaller one. We've been at it most of the summer.");
        r.add(-122,84,0,-11,-90,180,COIL,"Inna Peach",
            "I wind wire for the singing part. My husband can tell what sort of day I've had by listening to a new bird.");
        r.add(-128,77,0,-11,0,90,GRAIN,"Kite Sparrow",
            "Loh claims this cup belongs to him. I'd have more time for that story if my initials weren't on the bottom.");
        r.add(-130,62,0,4,90,90,TOOL,"Issa Bow",
            "The tiny holes along a feather let the air whistle through. I make them in groups of five so I can count by touch.");
        r.add(-125,54,0,12,90,0,BLADE,"Wren Hooks",
            "I made a wing from a ploughshare once. It kept turning for the fields. My uncle still uses it to find his way home.");
        r.add(-134,74,-12,0,180,0,COIL,"Sum Rook",
            "The heat here opens the wire like a flower. Stand back when it cools. I've lost two buttons to one spring.");
        r.add(-144,70,-11,0,0,180,GLASS,"Gil Frost",
            "When I first came here I thought the men at the fire were crying. Then I tried looking straight at the glass.");
        r.add(-152,74,-12,0,180,0,DRAFT,"Pera Row",
            "See the bird above the big kids' drawings? My eldest drew it with feet like my boots. I have a proper pair on order.");
        r.add(-167,71,-11,0,180,180,BLADE,"Atta Day",
            "The first warm feather goes in my sleeve until I can feel my fingers. After that I can get through a hundred before noon.");
        r.add(-173,74,-12,0,0,0,FILE,"Urwin Horn",
            "I fit the wing to the body by ear. If you hear two clicks, that's a journey out and a journey home.");
        r.add(-183,70,-9,0,0,180,LANTERN,"Kevi Knell",
            "I carry the light past the hammer and watch the shadows. The first sign of a loose tooth is always on the wall.");
        r.add(-192,77,0,15,-90,90,GRAIN,"Ulma Bell",
            "When the carts come in I spread seed well away from the wheels. That's how Dell found me a job out here.");
        r.add(-189,94,0,14,-90,0,COIL,"Dell Antler",
            "Ulma saved a nest under the last iron cart. By evening I had a spring tucked under the axle to lift it clear.");
        r.add(-192,100,0,14,90,-90,LACER,"Masha Knott",
            "When the wind catches these ribbons even the horses look up. I made a little one for the old grey mare.");
        r.add(-189,112,0,10,-90,-90,LANTERN,"Giri Field",
            "Two lights on a bird means someone's still waiting. My sister's has been shining for three years. I keep mine lit too.");
        r.add(-186,117,10,0,0,0,NOTE,"Jago Vale",
            "I set the song of the homeward bird a shade lower. You can tell who's come back before you get to the door.");
        r.add(-184,113,6,0,180,180,TOOL,"Fenn Billow",
            "On my first day the bellows blew the hat right off my head. Sol still calls it our first successful flight.");
        r.add(-177,113,10,0,180,180,BLADE,"Sol Rivet",
            "Fenn's hat landed in the cooling water. I hammered a little brass feather for it while we waited for it to dry.");
        r.add(-175,117,8,0,0,0,TENDER,"Nolle Lent",
            "All sixteen stands were empty once. Then a bird came home wearing a red ribbon and the school bells rang till dark.");
        r.add(-174,111,0,-9,90,-90,FILE,"Pip Wray",
            "Each time the hammer comes down I try to tap my file with it. You get the best sound a heartbeat after the blow.");
        r.add(-167,107,0,-13,90,0,COIL,"Nima Long",
            "There used to be room under that arch for a whole choir. Now there's a hammer. I miss the choir every morning but payday.");
        r.add(-167,93,0,-8,0,180,BLADE,"Glenn Ashpit",
            "I put a little more metal on the left side of this wing. Its owner lost a foot and kept flying round in circles.");
        r.add(-161,86,0,12,180,-90,TOOL,"Kitty Cord",
            "There's a dent in the big hammer shaped like a brass beak. Please leave my name out of it.");
        r.add(-161,100,0,12,-90,-90,TENDER,"Tin Nur",
            "I wrote the book on this bench. I left out the bit where both birds chose the same person. We had to fetch a second chair.");
        r.add(-160,113,13,0,180,180,LACER,"Bim Cloud",
            "My wife writes with her left hand. The first bird brought a whole page of wet ink back on its tail. These ties dry it on the way.");
        r.add(-156,111,11,0,90,180,GLASS,"Efa Loomer",
            "I dip the eyes before I dip the wings. That way the first thing a bird sees is its own reflection in the water.");
        r.add(-142,112,7,0,180,0,GRAIN,"Sidra Knocker",
            "My orders used to arrive on foot. Now the little box of grain empties faster than I can fill it. The post is eating its wages.");
        r.add(-138,117,-10,0,180,0,LANTERN,"Arni Slate",
            "I put the first lamp above a stand so a visitor could read her friend's name at night. The other fifteen followed by popular demand.");
        r.add(-149,117,-11,0,0,0,BLADE,"Hui Quince",
            "My master said a good feather ought to fall slowly. We threw them off the arch all afternoon. Only one came back up.");
        r.add(-143,107,9,0,90,180,DRAFT,"Orlo Chimes",
            "Hui brought me a feather that could climb. We spent a month trying to draw the wind that got under it.");
        r.add(-141,124,-12,0,180,180,NOTE,"Tansa Veil",
            "At supper I ask everyone for a noise from home. Best one yet was a spoon going round the bottom of an empty jam pot.");
        r.add(-155,125,-12,0,0,180,COIL,"Cinn Tie",
            "When these springs are tired I wind them into rings. If two fit together I give them to the last couple off the canal boat.");
        r.add(-171,124,-15,0,180,180,TOOL,"Kai Watt",
            "There's a trick to the second strike. Give the iron a moment to breathe. Listen for the head to rise before you touch it again.");
        r.add(-177,128,-12,0,0,180,GLASS,"Uma Cast",
            "I make the small green eyes for the birds that go to the deep woods. One came back with moss on the eyelids.");
        r.add(-131,121,0,8,180,90,FILE,"Fen Hooke",
            "I work beside the road because the children bring me things to mend. Today it's a wheel, a tin fish and a very cross little bird.");
    }
}
