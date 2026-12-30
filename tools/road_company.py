"""Private visits, promises and joint craft marks for the sixteen road workers."""

import pax_boot
import tami_latch
import ida_rain
import esra_signal
import saucer_table
import jory_graft
import relic_press
import moss_sleeve
import number_nine
import road_replies
import way_station

PREFIX = "company.wildercord."
LINES = {
    "visit": "Have a little time?",
    "post": "About the mail",
    "back": "Back to our visit",
    "walk": "Walk with me",
    "picnic": "Share a picnic",
    "lesson_button": "Make something together",
    "remember": "Remember our last afternoon?",
    "tomorrow": "Meet tomorrow?",
    "company": "About our outing",
    "here": "Now that we’re here…",
    "plans": "Our morning plans",
    "missed": "About yesterday…",
    "leave": "I need to leave",
    "return": "Let’s head back",
    "story": "What are you thinking about?",
    "question": "How did that turn out?",
    "listen": "Stay quiet beside them",
    "quiet_reply": "You give me room to finish a thought. I like that.",
    "chat": "Tell me something on the way",
    "quiet": "Just a quiet walk",
    "meet": "I’ll be there",
    "notice_button": "I can’t come after all",
    "sorry": "I’m sorry I left you waiting",
    "take_food": "Let’s find a dry spot",
    "workshop": "Let’s find a bench",
    "build": "Use %s",
    "split": "Share one loaf and one apple",
    "makers": "Made together by %s and %s",
    "observe": "Come in survival if you’d like to take a walk, share lunch or work at my bench.",
    "busy": "I can’t get away just now. Come back when things have quietened down.",
    "late": "That’s a walk for daylight. I want to be back before the lamps come out.",
    "space": "I remember what happened. I’d rather have some space.",
    "search": "Give me a moment to look.",
    "missing": "We’re missing something. Check your pack. I’ll leave anything named or altered alone.",
    "no_table": "I need a clear side of a workbench. Could you put a crafting table nearby?",
    "no_patch": "I can’t find dry ground for the cloth. Let’s try when the weather turns.",
    "blocked": "I can’t get through that way. Let’s leave it for another day.",
    "changed": "We lost our place. Keep your things. We can start again later.",
    "home": "Here we are. Thanks for walking back with me.",
    "back_now": "All right. I’ll make my way back. Come by again.",
    "safe": "Get somewhere safe. I’ll see you when this is over.",
    "weather": "We’d better head back while we can. Let’s pick this up another day.",
    "unpack": "Here. The cups are out. Ask me with your feather when you’re ready to split the loaf.",
    "lay": "You have the crisp end. I’ve got my eye on the apple. Stay close while we eat.",
    "table": "Here’s our bench. Bring out your feather when you’re ready for the first step.",
    "agree": "We’ll go to %s, near X %s, Z %s. Close this and walk beside me. Bring out your feather again when we stop.",
    "onway": "The way to %s is clear. Near X %s, Z %s. Close this and come along.",
    "picnic_offer": "Bring one plain apple and a loaf of bread. I’ve got a cloth and two cups. We’ll pick a dry spot and share them there.",
    "lesson": "We can make %s × %s together. Bring %s. I’ll show you the first step at a nearby bench. I only use plain materials.",
    "remember.walk": "Remember our walk to %s? I still take the turn near X %s, Z %s.",
    "remember.picnic": "I shook out that picnic cloth after our lunch at %s. Apple pips everywhere. Near X %s, Z %s, wasn’t it?",
    "remember.bench": "I thought of you when I passed %s, near X %s, Z %s. We ought to make something together again.",
    "booked": "One morning at a time. There’s already a promise to keep.",
    "morning": "Could we walk again tomorrow? I’ll be near my usual spot from dawn to noon. If I spot you, I’ll come over.",
    "promised": "Tomorrow, between dawn and noon. Meet me here and we’ll walk together.",
    "dawn": "There you are. I saved the morning for us. Got time for that walk now?",
    "waited": "I kept looking up from my work until noon. I thought you were coming.",
    "peace": "Thanks for saying so. Come along for a bit now, if you have time.",
    "notice": "Thanks for telling me. I’ll put the morning to good use.",
}

PLACES = {
    "river": ("the water", "Give it a moment. Once you stop hearing your own footsteps, you can hear the water."),
    "fire": ("the fire", "My hands always find their way towards a fire, even in summer."),
    "tree": ("the canopy", "Look up. In a breeze you can see which leaves catch the light first."),
    "flowers": ("the flowers", "Careful of the flowers. We’ve got room for both pairs of boots over here."),
    "stone": ("the stone floor", "I can hear the difference between your tread and mine on this stone."),
    "sky": ("the open ground", "There’s the sky. I forget how much of the day I spend looking down."),
    "eaves": ("the sheltered corner", "A good place to talk. The wind can’t steal the ends of your sentences here."),
    "table": ("our workbench", "There’s room for two at this bench."),
}
for place, (name, note) in PLACES.items():
    LINES["place." + place] = name
    LINES["arrived." + place] = note

# One thread per worker. The answer follows the passing remark, and the
# inscription belongs to the specific useful item they make with a guest.
PARTS = ("opening", "aside", "answer", "invite", "meal", "step", "finish", "mark", "recognize")
PEOPLE = {
    "miller": (
        "I was going to sweep up. If I go out with flour on my cuffs my sister will know I dodged it.",
        "My sister said six children could empty a flour sack faster than I could fill it.",
        "She was right. I put six little scoops in the sack and took bets. My money was on the wrong child.",
        "Can you spare a few steps? I’ve had the wheel in my ears since dawn.",
        "My sister gets the crust that crisp by brushing it with water. I may have to ask for lessons.",
        "Three heads of wheat. Rub the grain loose. I’ll mind the flour while you shape the loaf.",
        "Ah, that split down the middle. That’s how you know you gave it room to rise.",
        "The little judges’ loaf",
        "You kept our loaf? We’d better eat it before the little judges find us.",
    ),
    "netweaver": (
        "I can finish this last row later. My daughter wants me to come home with a story for once.",
        "My daughter drew a fish on my door to remind me to leave a gap in each net.",
        "She put the gap in the drawing too. Right where its tail should be. Said the rest had already got away.",
        "There’s a knot I can undo if I stop looking at it for a while. Walk?",
        "Save a pip for me. There’s a gap in the garden I promised someone I’d fill.",
        "Lay four strands across one another. Hold the near two while I work the far ends back through.",
        "Try pulling a corner. The other three come with it. Good.",
        "Four strands, one square",
        "There’s our little square. You kept the corners straight.",
    ),
    "boatwright": (
        "I’ll lay down this hammer for a moment. Sometimes the ringing carries on without it.",
        "A fellow once ordered two oars and asked if I’d cut one shorter.",
        "He rows with his boy. The first time they made it round the bend I heard the cheering from my shop.",
        "Come look at the light with me. I want to see how far I’d get before I’d need a lantern.",
        "That apple nearly rolled away. I can make a boat sit level. A picnic’s a different matter.",
        "Five oak planks. Keep the long edges flush while I draw the sides up around the bottom.",
        "Give her an easy first crossing. Listen for a creak when you take your seat.",
        "First crossing",
        "I’d know that little bow anywhere. Had our boat out yet?",
    ),
    "tutor": (
        "You’ve arrived in the space between lessons. Let’s see how long we can make it last.",
        "My quiet pupil counted my breaths before every practice cut.",
        "I changed the rhythm. They watched my shoulders instead. I had to sit down and reconsider my whole lesson.",
        "Walk with me. I want to try a lesson that leaves both hands free.",
        "So that’s how you split an apple evenly. I usually let my pupil choose first.",
        "Two planks along the grain. Seat the stick at the base. Now turn your wrist and feel where the weight falls.",
        "It should come to rest where you mean it to. Try a slow cut when you’ve got space.",
        "A patient edge",
        "You brought the practice blade. Show me where you put your thumb now.",
    ),
    "delver": (
        "I’m counting knocks again. Some fresh company might break the habit.",
        "Old Ket used to tap the same little tune every time he wanted tea.",
        "I learned the answer and tapped it back through the wall. He sent an empty cup down on a string.",
        "Come on. We’ll walk far enough that I can’t hear a pick for a minute.",
        "Listen to that crunch. Down below I’d have sworn someone was working a new seam.",
        "Two sticks for the haft, three pieces of cobble across it. Brace the end while I set the head.",
        "One good tap before each shift. If the head shifts, bring it straight back.",
        "Ket’s knocking pick",
        "I can see the grip on that pick we made. How’s it holding?",
    ),
    "factor": (
        "You’ve picked a fine moment. I’ve just balanced the account for the third time and it’s still wrong.",
        "My brother asked if a goat counted as luggage.",
        "I weighed her. She ate the ticket. I put her down as an expense.",
        "I owe my eyes a rest from figures. Care to collect on their behalf?",
        "One apple. Two shares. No disputed charges at all. We should send for my brother.",
        "Fold the leather towards you. Thread the string through both corners and leave the mouth wide.",
        "Give that string a tug. Everything inside stays yours, even at a gallop.",
        "One place on the cart",
        "There’s the bundle we tied. Still room for one more thing?",
    ),
    "runesmith": (
        "I’ve been writing backwards all morning. It’s a relief to look at a face the right way round.",
        "Mother can read my old spoon marks in a bowl of soup.",
        "She taught me by holding up a second spoon. The first straight letter I cut was her initial.",
        "Can we get away from the desk for a little while? I’ve a line in my head that won’t sit still.",
        "I’m writing your half of the apple into the margin as payment in full.",
        "Lay the book open. I’ll set the ink while you trim the feather to a point.",
        "That first blank page is yours. Try writing something you’ll want to find in a year.",
        "A page facing forward",
        "There’s our book. I won’t peek. Have you found a first line?",
    ),
    "courier": (
        "I can spare a little time before the next bag goes out. Nobody’s waiting on this pocket.",
        "Lio put a little fold inside my safest pocket. I thought it was a mistake.",
        "There was a note in it. Two words. ‘Come home.’ I carry it on every run.",
        "Would you walk a stretch with me? It’s good to have someone who can answer back.",
        "It’s strange to eat the whole meal in one place. Usually I’ve gone a field by the second bite.",
        "Stack three pages with their short ends even. Fold the leather over them. Hold still while I bind the spine.",
        "That cover will take a fair bit of rain. Carry it high in your pack.",
        "The pocket binding",
        "Oh, the binding we made. I still want to tuck a note in there.",
    ),
    "papermaker": (
        "There’s a sheet drying that ought to be left alone. I’m very bad at leaving things alone.",
        "I told a pupil the brown sheets were for mistakes. She asked for a whole stack.",
        "She filled both sides before noon. Last page, one perfect moth. She wanted that one on brown paper too.",
        "Come out with me. I need to wait for a sheet to dry and I’m tempted to prod it.",
        "You see those little threads in the apple skin? That’s what I want my paper to do when you bend it.",
        "Three canes. Crush the fibres, draw the screen up level and let me press out the water.",
        "Three sheets, each with a little wing at the corner. Hold one up to the light.",
        "Wing at the corner",
        "That little wing in your paper. I’d know your first pull anywhere.",
    ),
    "beekeeper": (
        "The veil comes off as soon as I’m out of reach of the curious ones. Which way are you going?",
        "One of my girls followed me all the way back from the mill.",
        "I’d got white flour on my sleeve. She spent a long time trying to pack it onto her legs.",
        "Walk with me? I’d like to find out what’s flowering before the girls bring it home.",
        "Now I see why they favour apple blossom.",
        "Twist the string tight. Roll the comb around it with a little wick showing above your thumb.",
        "One candle. Let the wax settle before you light it or you’ll get a very short evening.",
        "Late blossom",
        "Our candle still smells faintly of the hive. I thought that would wear off.",
    ),
    "shepherd": (
        "I can spare a few minutes. If I start counting things, interrupt me.",
        "Father used to hang his red mitten on the gate so I’d know he was home.",
        "The first lamb of spring took it down and slept on it. Father knitted a second pair just for the gate.",
        "My feet keep wanting to take the long way home. Have you got a little time?",
        "I left the peel in one long curl. Father used to wear it like a ring.",
        "One square of white wool. Work the red dye right through to the centre while I hold the edge.",
        "There. Even in the mist, that shade says home.",
        "The gate mitten red",
        "That red’s still bright. Good choice for a marker where the path divides.",
    ),
    "herbalist": (
        "I’ve ground the same handful twice. I could use a little air.",
        "I used to hide my left hand in my sleeve before I went near a hive.",
        "A friend put a warm cup in it one day. It shakes a little still. I just let people see it now.",
        "Walk a little way with me? I’d like to hear someone else’s footsteps.",
        "It’s easier to hold this cup when I have someone to talk to.",
        "A brown cap for depth, a red one for colour. Pass me the bowl while I work them together.",
        "Try the first spoonful while it’s warm. You’ll taste the brown cap last.",
        "Two caps by the bank",
        "I remember that bowl. You held it very still for me.",
    ),
    "lightkeeper": (
        "I keep seeing a bright circle wherever I look. Let’s get a little distance from the glass.",
        "I nearly gave back this coat once. Had the whole thing washed and folded.",
        "She made me put it on, then turned the cuffs up herself. Said she’d come back for it when I’d grown into it.",
        "You’ve caught me between rounds. Walk a little way? I’d like a second pair of eyes.",
        "I’ve a clean sleeve somewhere. Ah. You’ve brought a cloth.",
        "Eight nuggets round a torch. Keep the gaps even. I’ll bend the little loop over the top.",
        "Hang it where someone coming home can see the light through the door.",
        "The return light",
        "Our lantern. I remember trying to keep those bars straight.",
    ),
    "assayer": (
        "You’ve good timing. I need to let my eyes rest before every yellow stone starts looking like gold.",
        "A man brought in a lump of glitter and asked me to say it was gold just once.",
        "I said I could do better. Showed him how the little cubes fitted together. He took it back to show his boy.",
        "I’d like to look at something bigger than my thumbnail. Come with me?",
        "Two bites and I’m inspecting the seeds. Take this apple back before I weigh them.",
        "Nine nuggets. Line them up three across while I check the colour. We’ll press them into one ingot.",
        "Good colour all the way to the edge. I’ll put both our names to that.",
        "The honest weight",
        "You’ve still got the bar we pressed. I remember checking that last corner twice.",
    ),
    "surveyor": (
        "I need to see the path at boot height for a change. Want to come?",
        "I put a little mark on my map for every fence I clambered over.",
        "Someone drew gates beside half the marks. They’d been there all along, just round the corner.",
        "There’s a turn I’d like to walk again. I keep drawing it too sharp.",
        "I’ll put this spot on my next map. A small apple in the margin.",
        "Put the redstone in the centre. Four iron ingots around it. Give the needle room to swing.",
        "Hold it level and turn yourself around. See how it finds its bearing?",
        "Needle at the turn",
        "You’ve got our compass. Has it kept you from climbing any fences?",
    ),
    "lookout": (
        "My eyes are tired. If I walk for a while I can count the chimneys again with a clear head.",
        "I thought a chimney had gone cold. I’d counted nine twice.",
        "A washing line had blown across my view. I’ve been paying close attention to other people’s sheets ever since.",
        "Come a little way with me. I could do with a change of view.",
        "I have to say it. You look a great deal friendlier from this distance.",
        "Keep the stick steady while I break the charcoal. Leave enough bare wood to grip.",
        "Four lights. Save one to mark the way out.",
        "The fourth light",
        "I see our torches in your pack. You remembered to keep a light for the way home.",
    ),
}
for role, lines in PEOPLE.items():
    if len(lines) != len(PARTS):
        raise ValueError(role)
    for label, line in zip(PARTS, lines):
        LINES[role + "." + label] = line

# A continuation of the letter circuits, voiced by the same workers.
# The walking observations don't assume that a letter has arrived yet.
ROAD_TALK = {
    "miller": (
        "I always walk faster with my hands empty. Give me a nudge if I start getting ahead.",
        "There’s a pock in my kneading board the size of a little thumb. The board was new that morning.",
        "Six hands pressed in. Only the smallest one left a mark. I start every batch on that corner now."),
    "netweaver": (
        "A net will tell you which shoulder you favour. Mine leans left even when I’ve left the rope at home.",
        "I’ve got a length of blue thread I can’t bring myself to cut.",
        "My daughter spun it. She wants it in a net. I’m trying to learn how to mend one without using up all the blue."),
    "boatwright": (
        "One long step, one short. That’s what happens when you spend all morning braced against the same plank.",
        "I once painted the bottom of a little boat bright yellow. The man who ordered it was furious.",
        "His boy had asked for it. Wanted to be sure the fish could see him coming."),
    "tutor": (
        "Listen to my heel for three steps. Now the toe. Which warning would you trust in a duel?",
        "The day I learned to keep my head still, I walked straight into a hanging pan.",
        "My teacher rang the pan every morning after that. I still duck when I hear one."),
    "delver": (
        "It takes me a while to stop counting how many paces I am from the door.",
        "Somewhere in my pack there’s half a spoon. I know exactly where the other half is.",
        "Stuck in a crack, holding a little door open for a mouse. We shared our crumbs with her for a winter."),
    "factor": (
        "Do me a kindness. If I start guessing the price of your boots, change the subject.",
        "My brother paid for two places on a cart. I sat in neither of them.",
        "I got the roof. You can see all the way to the back of the line from up there. Best seat I’ve ever had."),
    "runesmith": (
        "When a line is giving me trouble I have to walk the length of it. It looks a bit odd from a window.",
        "I keep a little brass plate with a perfect A on one side. My mother checks on it every visit.",
        "Turn it over and you’ll find the other twenty attempts. She likes that side best."),
    "courier": (
        "My pocket’s on the inside. I pat the outside every few steps anyway.",
        "Lio says I’m the only courier who can’t manage to post a letter.",
        "I can carry anyone else’s. My own have to be perfect. I’ve had the same one in my bag since spring."),
    "papermaker": (
        "If I start looking for rags, remind me what we came out for.",
        "I tried to make paper quiet enough to write on while somebody was sleeping.",
        "Got the paper right in the end. Then I had to do something about the pen."),
    "beekeeper": (
        "I give the girls a little time to follow me before I turn. You can usually hear who’s coming.",
        "I used to leave two cups out every morning. One of mine would fill up with bees.",
        "The herbalist showed me how to float a twig in it. Gave the girls a little landing stage."),
    "shepherd": (
        "If I whistle, ignore it. That’s usually for somebody with four legs.",
        "I can call each ewe by name. Father could tell who was missing by listening.",
        "I’m getting there. There’s one I know by the way she takes a breath between bites."),
    "herbalist": (
        "Let’s go slowly for a stretch. I find the best things when I stop looking too far ahead.",
        "I always came back from a visit to the hives with sticky elbows. Everybody blamed the bees.",
        "I used to rest my arms on the lid of the honey crock to get a good look inside."),
    "lightkeeper": (
        "I like having company on a walk. It stops me turning round to count the lights.",
        "I know every stitch in the cuffs of this coat. There’s a green one right at the end of the seam.",
        "It came from a kite. We ran out of blue thread. I’d know that kite anywhere."),
    "assayer": (
        "That little rattle’s the scale pan. I tried leaving it behind once. Kept checking my bag.",
        "Do you know what’s on the other side of my smallest weight?",
        "A sleeping fox, no bigger than a nail paring. The maker knew who’d be looking through a lens."),
    "surveyor": (
        "Stop me if I take a shortcut. I once added a whole afternoon to a walk that way.",
        "I leave a little blank space in the corner of every map I sell.",
        "People draw their own way home there. A child once brought one back with a drawing of a dog."),
    "lookout": (
        "Every time I head out, I try to find one thing I couldn’t see from above.",
        "Somebody once lit a lantern for me in the middle of a clear day. I climbed all the way down to ask why.",
        "They’d just finished making it. Wanted me to be the first to see."),
}
if ROAD_TALK.keys() != PEOPLE.keys():
    raise ValueError("The road stories and the workers must agree")
for role, (walk, camp, reply) in ROAD_TALK.items():
    LINES[role + ".walk"] = walk
    LINES[role + ".camp"] = camp
    LINES[role + ".reply"] = reply

LINES.update({
    "take_road": "Where else could we go?",
    "choose_destination": "I can spare an hour. There might be a fire or a place to buy supper nearby. Or show me a mark on your map.",
    "choose_fire": "Find a campfire",
    "choose_host": "Call on the inn or caravan",
    "choose_mark": "Visit my tracked waypoint",
    "another_day": "Let’s start with a short walk. I’d like to know who I’m travelling with.",
    "set_out": "I know a way to %s, near X %s, Z %s. Close this and keep me in sight. Ask with your feather if we stop.",
    "destination.fire": "the campfire",
    "destination.inn": "the inn",
    "destination.wagon": "the caravan",
    "destination.mark": "your map mark",
    "unavailable.fire": "I need a lit campfire with room beside it. Try one within eleven blocks, or track a waypoint beside one nearby.",
    "unavailable.inn": "I don’t see an inn cook or a caravan trader we could reach on foot. I need to stay within 28 blocks of here.",
    "unavailable.wagon": "The wagons are out of reach. We can try when they come closer.",
    "unavailable.mark": "Track a waypoint on clear ground between five and 28 blocks from here. We need a way there on foot.",
    "rain": "My collar’s filling up. Ask me with your feather. Shall we look for a roof or go on?",
    "find_roof": "Let’s find shelter",
    "keep_walking": "Think we can go on?",
    "no_roof": "No dry roof I can get to. We could head back or wait here for a break.",
    "found_roof": "This way. There’s a dry patch over here.",
    "take_cover": "That’s better. Let’s listen to the rain for a bit. We can go on once it eases.",
    "rain_over": "The rain’s let up. Ready? Let’s go.",
    "refuse_storm": "I’m going to sit this one out. You can wait with me if you like.",
    "carry_on": "All right. We’ll keep close and see how far we get.",
    "wait.host": "I can’t catch their eye. We can wait a little or give them some space.",
    "wait.coals": "I can’t see the flame. Check the fire. If it’s out, a spark might be enough.",
    "stay_button": "I’ll wait with you",
    "wait_again": "Give it another moment. Put the feather away and watch with me.",
    "check_again": "How are you doing?",
    "miss.host": "We missed them. Let’s get back while it’s light.",
    "miss.coals": "Let it go. There’ll be another fire.",
    "welcome.inn": "%s! There’s room for two by the hearth. Come over to the counter if you want a hot bowl.",
    "welcome.wagon": "%s, good to see you. Keep your bags together or we’ll be taking them along with us.",
    "reach.wagon": "We caught the caravan. Have a look at the stock if you like. I’ll wait here.",
    "reach.inn": "We made it. I’ll wait here if you’d like to buy a bowl from the cook. Come back with your feather to share it.",
    "reach.pot": "A hot pot. Cook with a bowl as usual. Ask me with your feather when you’re ready to share.",
    "reach.fire": "A fire at last. Set your Camp Pot over it if you’d like to cook. I’ll stay a while.",
    "see.quilt": "You’ve been sewing on the road. Come closer, I want to see how you turned that corner.",
    "see.sketch": "There. In the smoke. I thought I was the only one who saw it.",
    "road_story": "Tell me about yourself",
    "ask_more": "I’m listening. Go on.",
    "share_bowl": "Share a hot meal",
    "one_bowl": "Share one %s",
    "offer_dish": "One bowl between us. You’ll get half the food and your bowl back. Save the whole dish if you need its magic.",
    "no_dish": "I can’t see a plain Camp Pot meal in your pack. Bring a cooked bowl, or we can sit and talk.",
    "lost_dish": "I can’t find that dish. Let’s keep our hands out of the pack for now.",
    "pour": "I’ll hold the bowl. Have the first spoonful and save me a little.",
    "come_closer": "Come over here a moment so we can hear each other.",
    "home_button": "Let’s head home",
    "space_button": "Can we talk about it?",
    "make_right": "I’m sorry I hurt you",
    "still_space": "I heard you. I need more time before I’m ready to walk with you.",
    "cautious": "I’ll try a little walk. Please give me room.",
    "make_breakfast": "Apologize and give a loaf",
    "packed": "My pack’s full. Keep it. I’d rather hear what you came to say.",
    "breakfast": "Thank you. I missed breakfast looking out for you. I’ll take this back with me.",
    "after.met": "Remember who greeted us at %1$s? You turned round just as I heard my name.",
    "after.arrived": "I took the long way back from %1$s in my head last night. That turn at X %2$s, Z %3$s is still clear.",
    "after.wet": "My boots are finally dry after that wet walk towards %1$s. How did yours fare?",
    "after.shelter": "I’d forgotten how good rain can sound once there’s a roof between you and it. Remember that stop near X %2$s, Z %3$s?",
    "after.left": "I keep thinking about the visit we missed at %1$s. I’d like to catch them a little earlier next time.",
    "after.dark": "I’ve tucked away a little dry tinder since our last trip to %1$s. No more cold fingers if I can help it.",
    "after.danger": "I keep looking over my shoulder since we had to turn back on the way to %1$s. I’m glad you got home.",
    "after.help": "I’m walking a little easier now. Thank you for checking on me after that scare on the way to %1$s.",
    "after.supper": "You know what I’ve been hungry for? That %4$s we shared at %1$s. I was scraping the bowl.",
    "after.quilt": "I tried that stitch you showed me beside %1$s. I’ve got a little way to go yet.",
    "after.sketch": "I keep seeing that shape from the smoke when I shut my eyes. Do you remember it too?",
})

LINES.update(way_station.LINES)
LINES.update(road_replies.LINES)
LINES.update(number_nine.LINES)
LINES.update(moss_sleeve.LINES)
LINES.update(pax_boot.LINES)
LINES.update(tami_latch.LINES)
LINES.update(ida_rain.LINES)
LINES.update(esra_signal.LINES)
LINES.update(saucer_table.LINES)
LINES.update(jory_graft.LINES)
LINES.update(relic_press.LINES)
LANG = {PREFIX + key: line for key, line in LINES.items()}
