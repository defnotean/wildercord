"""Returning school friends. Each tuple is the four turns heard in the
yard followed by the two speakers' own accounts of the same conversation.
The opening for reply_NAME is in sect_dialogue.PAIRS[NAME]."""

import sect_company

FOLLOWUP={
    "novice":(
        "Look. One pull and the knot comes loose.",
        "With your left hand too?",
        "Here. Hold the sash. Count to three.",
        "One, tw… Oh. You can keep the whole bun.",
        "I got that knot loose before the count of three.",
        "I barely got to two. With the left hand, too."
    ),
    "copyist":(
        "I did the plum in snow, like you said.",
        "Where did the red flower go?",
        "I left a space for you to put it in.",
        "Hand me that little brush, then.",
        "I drew the branch. I left one flower for a friend.",
        "I got to paint the first flower of spring."
    ),
    "orchard":(
        "Close your eyes. Which sleeve?",
        "Both. You’ve been up in that pear tree.",
        "How did you know?",
        "You’ve still got a twig in your ear.",
        "I thought the pear blossom would give me away.",
        "There was a whole twig behind one ear."
    ),
    "sprinter":(
        "Did you hear the bell at the gate today?",
        "No. Did you take the bend too fast?",
        "I took the bell off. Made the turn clean.",
        "Put it back. I like knowing it’s you.",
        "I can take the turn now. I might keep the bell.",
        "I missed hearing that little bell at the gate."
    ),
    "votary":(
        "I’m sorry I asked about the stone.",
        "You can ask. I just need a minute.",
        "All right. I’ll sit here.",
        "It’s easier when you do.",
        "I let the question about the stone wait.",
        "We sat for a while. That helped more than I said."
    ),
    "runner":(
        "Did the mirror flash reach the far steps?",
        "Three, two, one. Then three again.",
        "I only sent it once.",
        "Someone on the far side answered you.",
        "My bridge signal crossed the water both ways.",
        "I saw an answering flash beyond the steps."
    ),
    "sleeper":(
        "I found the leak in the beam.",
        "Tell me you waited for the ladder.",
        "I lay down. Waited for the drop.",
        "You’ve a gift for working lying down.",
        "I found the leak by lying still under the beam.",
        "We’ve found an excellent use for a long nap."
    ),
    "dancer":(
        "Give me the other hand this time.",
        "You promised I could lead.",
        "Then turn me before my next step.",
        "Wait. That was the step, wasn’t it?",
        "I think my partner wanted a slower dance.",
        "I missed the turn. I did get to lead."
    ),
    "herbalist":(
        "Have you got my little brass cup?",
        "Yes. I put two roots in this time.",
        "That sounds like rain on the gate.",
        "Good. I was going for hail.",
        "With two roots the cup makes a lovely rain.",
        "Next time I’ll try three roots. I want hail."
    ),
    "wanderer":(
        "You really did leave the kettle on.",
        "You really did come back for tea.",
        "You doubted me?",
        "I put out one cup. Then another.",
        "There were two cups waiting when I came back.",
        "I’m glad I put that second cup out."
    ),
    "angler":(
        "I went back for that gold scale.",
        "Was it still under the jetty?",
        "I put my hand out. The fish nudged it.",
        "Sounds like it’s decided to keep you.",
        "I went looking for a scale. I found a friend.",
        "I think that fish knows a familiar hand."
    ),
    "reader":(
        "I worked out what the light was.",
        "Under the sea? Don’t tell me.",
        "You begged me to read the next line.",
        "I want one more night to guess.",
        "I promised to keep the next line till tomorrow.",
        "I’ve one night left to guess what made the light."
    ),
    "intermediate":(
        "I put a wedge under that board.",
        "You think I needed the whistle?",
        "All right. Which foot moved?",
        "Neither. I heard you holding your breath.",
        "I stopped the board whistling. My breath gave me away.",
        "I heard the pause between breaths that time."
    ),
    "inner":(
        "I’ve got the old linen tied at last.",
        "Can you bend the arm?",
        "All the way. Want to see the knot?",
        "Show me slowly. I’ve only got one hand free.",
        "I can tie the old strip without help now.",
        "I got a very slow lesson in tying a bandage."
    ),
    "ringer":(
        "Still feel that note in your finger?",
        "I felt it all through supper.",
        "You could have told me to stop.",
        "I liked it. My spoon rang against the bowl.",
        "I worried I’d rung the bell too hard.",
        "I had music with supper. My spoon kept time."
    ),
    "sentinel":(
        "You left the stool at the gate.",
        "Did the salt wagon get through?",
        "Just before morning. I knew the axle.",
        "Keep the stool for the next late one.",
        "I knew the wagon by the axle this time.",
        "The stool can stay there for the late watch."
    ),
    "instructor":(
        "The cup stayed on my head this time.",
        "And the class?",
        "Silent. Waiting for the splash.",
        "Next lesson, try putting water in it.",
        "Nobody laughed when the cup stayed put. I missed it.",
        "I suspect the cup was empty."
    ),
    "elder":(
        "I found her name under the bird’s wing.",
        "The girl who carved it?",
        "Three crooked letters. Just like the pin.",
        "Leave them crooked when you make the copy.",
        "The carving and the pin have the same little signature.",
        "I like the crooked letters under the wing."
    ),
    "archivist":(
        "I wrote the net mender’s name too large.",
        "Did you run out of space?",
        "Three more people want to add a line.",
        "Turn the page. Give her the whole back.",
        "One name has brought three more stories.",
        "I suggested a whole page for the net mender."
    ),
    "sweeper":(
        "How are those two stools holding up?",
        "One’s perfect. The other tips me over.",
        "Did you give it three legs?",
        "Yes. Should they all go on the same side?",
        "I’ve been had. Those stools are perfectly sound.",
        "You should’ve seen the look I got about the legs."
    ),
    "gardener":(
        "You’ve come through the gate three times.",
        "You said the flowers were for everyone.",
        "They are. Why do you keep going out?",
        "I want to see them again.",
        "Someone crossed the gate three times for my flowers.",
        "I took the long way round just for those flowers."
    ),
}

# Observations between classmates, never a claim that these two fenced.
SCHOOLS={
    "ember":(
        "My sleeve smells of smoke again.",
        "Do you pull the sword back to your chest?",
        "Only when I’m afraid of losing the heat.",
        "Let it go. You’ve got another breath.",
        "I keep bringing the heat back against my sleeve.",
        "We tried breathing out with the cut."
    ),
    "gale":(
        "The wind caught me on the turn today.",
        "Which way were your toes pointing?",
        "At the place I’d just left.",
        "There’s your trouble. Turn the foot first.",
        "My sword’s already round and my toes are still behind.",
        "We looked down and found the missing turn."
    ),
    "stone":(
        "Can you feel that through your heels?",
        "I can. Were you trying to move me?",
        "Trying to stop. I keep landing hard.",
        "Sink before the foot comes down. Like this.",
        "I’m learning to stop without rattling the paving.",
        "I showed how to sink before the foot comes down."
    ),
    "rime":(
        "Why do your fingers never stiffen?",
        "I open the last two between cuts.",
        "While the frost’s on the guard?",
        "Especially then. Here, feel the warmth.",
        "I learnt to loosen two fingers in the frost.",
        "A warm hand is a much steadier one."
    ),
    "thunder":(
        "I keep flinching at my own thunder.",
        "Do you know when the crack is coming?",
        "I ought to. I’m making it.",
        "Try humming through it. I still do.",
        "I might try humming over my own thunder.",
        "I let slip that I still hum on the hard cuts."
    ),
    "verdant":(
        "I lost the turn halfway up the vine.",
        "Did you try to pull it straight?",
        "Only for a moment.",
        "Trace the curl with your thumb. It helps.",
        "The turn fits the curl of a vine.",
        "I showed where to follow the curl with a thumb."
    ),
    "hollow":(
        "Which step can you hear?",
        "The one you’re trying to hide.",
        "I put my heel down as softly as I could.",
        "You held your breath. I heard it start again.",
        "It’s my breathing that gives the step away.",
        "I heard the breath after the silent step."
    ),
    "starlit":(
        "I can find the high guard in the dark.",
        "What do you do at noon?",
        "Pick a knot in the rafters. Same height.",
        "My star’s a nail above the door.",
        "My daytime star is a knot in the rafters.",
        "I use a nail to find the high guard at noon."
    ),
    "hourglass":(
        "Do you count while the blade hangs there?",
        "I used to. Then I started rushing three.",
        "I rush two.",
        "Try waiting for the sand to settle.",
        "I rush the second beat. We’re trying a longer wait.",
        "Apparently I’m slow. I only rush the third beat."
    ),
    "crimson":(
        "Can you see a pulse from here?",
        "Just there. Under your ear.",
        "That means you know when I’ll cut.",
        "I know when you want to. Make me wait.",
        "A little pulse under my ear gives me away.",
        "I can see the urge to strike before the hand moves."
    ),
    "tide":(
        "I know when to go in. Coming out’s hard.",
        "How far did the wave carry you?",
        "One stone beyond my mark.",
        "Then turn your heel one stone sooner.",
        "I’m trying the turn a stone earlier.",
        "We counted paving stones as the wave went out."
    ),
    "iron":(
        "Shake my sword. Hear the rattle?",
        "I do. Open your hand a little.",
        "There. It’s gone.",
        "The guard’s fine. You’re squeezing too hard.",
        "I thought my sword was coming apart.",
        "We cured a rattling guard with a looser hand."
    ),
    "dune":(
        "Where do you put your weight in sand?",
        "On the foot I want to take out.",
        "That sounds backwards.",
        "It is. I keep getting stuck.",
        "I asked the wrong person about moving in sand.",
        "I had to admit I’m stuck on the same step."
    ),
    "echo":(
        "I can hear three cuts. I only made two.",
        "Try them a little further apart.",
        "There. The last one’s from the wall.",
        "Can you make it sound like four?",
        "We caught the wall making an extra cut.",
        "We tried to get a second answer from the wall."
    ),
    "dawn":(
        "Can my shadow tell you when I’ll step?",
        "I can see daylight under your heel.",
        "But my foot’s still on the ground.",
        "Your toes are. The sun found the gap.",
        "There was a thread of dawn under my heel.",
        "I spotted a strip of light under the back foot."
    ),
    "venom":(
        "You always see my second point coming.",
        "Your little finger lifts off the wrap.",
        "You can see that from over there?",
        "I can now. You just checked it.",
        "Apparently I tell on myself by checking my hand.",
        "I guessed about the finger. Then I saw it move."
    ),
}

# Both pupils must have completed this particular exchange with one another.
CROSSINGS={
    "press":(
        "Remember how small the boards felt?",
        "I could feel the edge through my heel.",
        "We both kept going straight.",
        "Next time I’m taking the side with the post.",
        "We were both looking down the length of the boards.",
        "I want the side by the post next time."
    ),
    "counter":(
        "I’ve been thinking about that return.",
        "Which part?",
        "There’s a pause when the back hand opens.",
        "Try keeping the elbow against your ribs.",
        "We found a pause just before the return.",
        "I’ve a feeling the elbow explains that pause."
    ),
    "rise":(
        "I can still feel the lift in that catch.",
        "It came all the way up from the knee.",
        "I thought it was the hand doing it.",
        "Put your palm on mine. Now straighten up.",
        "The strength in that low catch came from the knee.",
        "We worked through the rise without swords."
    ),
    "let_pass":(
        "When we turned, I lost sight of you.",
        "Did the sword go light first?",
        "Yes. A heartbeat before the step.",
        "There. That’s enough time to turn back.",
        "I felt the turn before I could see it.",
        "One heartbeat was enough warning for the turn."
    ),
    "false_return":(
        "That first return looked real to me.",
        "It nearly was. Did you see the heel?",
        "No. I was looking at the sleeve.",
        "I kept watching the wrong thing too.",
        "I was looking at the sleeve when the heel moved.",
        "We both missed the warning in the foot."
    ),
    "wrist":(
        "How small was that gap at the wrist?",
        "The width of my thumb. Here.",
        "All that blade through there?",
        "Just the point. That’s all it took.",
        "A thumb would have closed the gap at the wrist.",
        "The point found a space no wider than my thumb."
    ),
    "reset":(
        "I’m glad we stopped when we did.",
        "I couldn’t feel my last two fingers.",
        "Can you now?",
        "Yes. Let’s have a quiet minute anyway.",
        "I’m glad we stepped apart before someone got hurt.",
        "I can feel my fingers again. We took a minute."
    ),
}

# Only a returning worker opens a conversation about their own shift.
CHORES={
    "watercourse":(
        "How do you stop the pails knocking?",
        "I take shorter steps on the way back.",
        "I did. It took forever.",
        "And how much water did you spill?",
        "The short steps do help. My cuffs stayed dry.",
        "I’d rather carry the water once than walk twice."
    ),
    "game":(
        "I can still hear the leaves in the wood.",
        "A rabbit?",
        "This time it was my own feet.",
        "At least you knew which way you’d gone.",
        "I heard my own rustling and followed it.",
        "I’m glad our hunter came back with a story."
    ),
    "fishing":(
        "Know what made the float go under?",
        "A tug on the line?",
        "My foot. I stood on the loose end.",
        "I did that once. I pulled off my shoe.",
        "I spent some time fishing for my own foot.",
        "I know the feeling. I nearly lost a shoe."
    ),
    "harvest":(
        "I tied the sheaves too tight again.",
        "Leave room for two fingers.",
        "My hand will come out then?",
        "Yes. You can stop carrying the last one.",
        "I got my hand caught tying the sheaves.",
        "I showed how much room to leave in the loop."
    ),
}

TURNING={
    "heels":(
        "How many times did your heel knock?",
        "Once. I heard yours too.",
        "Did you hear my second turn?",
        "No. That was the point, wasn’t it?",
        "My second turn went so quietly they missed it.",
        "We each heard the other’s heel knock once."
    ),
    "wrists":(
        "Show me your palm.",
        "See? No mark from the wrap this time.",
        "Mine’s still red. I held on too long.",
        "Mine was too, until I tried it again.",
        "My hand was sore until I eased my grip.",
        "I showed them where the wrap used to bite."
    ),
    "repair":(
        "About the platform. I should’ve listened.",
        "And I could have come to find you.",
        "Can we start over?",
        "Yes. This time we’ll walk up together.",
        "I apologised. We’re on speaking terms again.",
        "We made up. I could have gone looking sooner."
    ),
    "rest":(
        "Stay with me a minute?",
        "Of course. Do you want to talk?",
        "I think I’d just like to listen.",
        "Let’s hear how far the wind carries.",
        "We took a quiet minute. I needed it.",
        "I’m glad I didn’t try to fill the silence."
    ),
    "lantern":(
        "I worked out why the lantern moved.",
        "On the steps?",
        "Someone was carrying it under a cloak.",
        "I liked it better when it walked by itself.",
        "A cloak hid the person under the lantern.",
        "I still like the idea of a walking lantern."
    ),
    "home":(
        "When you saw my bag, why didn’t you ask?",
        "Would you have told me?",
        "No. I was afraid you’d offer to carry it.",
        "I’d have carried it back to your bed.",
        "I finally asked about that day at the gate.",
        "I would have carried that bag all the way back."
    ),
}

# A visitor can change the ending once. First six entries use the same
# order as a normal exchange. The next three are private replies to
# the visitor, then the last entry names a deliberate choice.
VISITOR={
    "loop":(
        "Leave a bigger loop, like our friend said.",
        "How big?",
        "Big enough for your smallest finger.",
        "Oh! That’s why it kept slipping.",
        "We made room for a little finger in the knot.",
        "The loose end stays put now.",
        "That trick with the loop saves me time every day.",
        "I still use the little loop you showed us.",
        "A finger’s width? Let’s try that.",
        "Leave a loop"
    ),
    "count":(
        "A race, then. Three counts.",
        "Both hands behind your back.",
        "That wasn’t part of the bargain.",
        "One… two… You’re already done!",
        "I can undo my sash with both hands behind me.",
        "I got to two. I still don’t know how it came loose.",
        "You started something with that counting game.",
        "I’m still trying to count faster than that knot.",
        "Count us in. We’ll try it together.",
        "Count them in"
    ),
    "heels":(
        "Was it my heel that made that knock?",
        "Yours? I thought it was mine.",
        "I’ll listen when we practise.",
        "So will I. Let’s compare afterwards.",
        "I said I’d listen to my heel on the turn.",
        "We both thought it was our own foot knocking.",
        "I’m going to try your step when we drill.",
        "Your advice about my heel? I’ll try it at practice.",
        "The heel? I’ll listen for it.",
        "Watch the heel"
    ),
    "wrists":(
        "Could it really be the way I hold the hilt?",
        "Try opening your fingers. Just the last two.",
        "In the middle of a turn?",
        "Let’s try it with the practice blades first.",
        "I promised I’d try opening my fingers on the turn.",
        "We agreed to try a new grip in the yard.",
        "I’ll try your grip when we drill.",
        "Will you watch when I try that turn?",
        "Let’s see if a looser grip helps.",
        "Loosen the grip"
    ),
    "share":(
        "Half the time each. Does that suit you?",
        "Only if you take the first half.",
        "I was ready to argue about that too.",
        "Then let’s stop while we agree.",
        "We found a fair way to share the platform.",
        "I gave up the first turn. I’m glad I did.",
        "Thanks for stepping in. We split the time evenly.",
        "I’m glad you let us work out who went first.",
        "Even shares, then. I can live with that.",
        "Split the turn"
    ),
    "first":(
        "There. Someone else thinks it was my turn.",
        "Did you tell them how long I waited?",
        "I told them I got here in time.",
        "Then I’d like a little time on my own.",
        "I kept my place. We didn’t walk home together.",
        "They never asked how long I waited.",
        "You stood up for me when I thought nobody would.",
        "You took a side before I’d finished speaking.",
        "You believe the place should have been held.",
        "Keep their turn"
    ),
    "late":(
        "So you both think I was too late.",
        "I think you owe me an answer.",
        "You got the whole platform. Isn’t that enough?",
        "It wasn’t the platform I wanted.",
        "I was late. I still wanted a fair hearing.",
        "I kept waiting for an apology.",
        "You judged me by the bell. I wish you’d asked why.",
        "Thank you for noticing I’d been waiting.",
        "You think the waiting should count. I see.",
        "Let the next go"
    ),
    "listen":(
        "We don’t have to finish this tonight.",
        "I know. Thank you for staying.",
        "Do you want to sit a little longer?",
        "Yes. It’s easier with company.",
        "We found a quiet place to stop.",
        "Someone gave me time. That meant a great deal.",
        "You knew when to let a silence last.",
        "It helps that you can sit quietly with me.",
        "Thank you. Let’s keep this between us.",
        "Stay and listen"
    ),
    "rest":(
        "We can spare a breath, can’t we?",
        "Tell me if the bell goes.",
        "You’ll hear it before I do.",
        "Then don’t say a word. Listen.",
        "We stopped for a rest and listened for the bell.",
        "I didn’t know how tired I was till we stopped.",
        "I needed the rest you suggested.",
        "I nearly fell asleep when you said we could stop.",
        "We’ve time for a little rest.",
        "Take a break"
    ),
    "hands":(
        "Here. Let me see your hands.",
        "Just a red patch. It’ll go down.",
        "All that carrying. Open the fingers slowly.",
        "That’s better. I can feel the tips again.",
        "I stretched my fingers after the trip back.",
        "A short pause did those hands some good.",
        "I’ve been resting my hands between trips.",
        "Good thing you suggested we check those hands.",
        "A moment to stretch our fingers? Yes, please.",
        "Rest your hands"
    ),
    "ask_both":(
        "I’ve been doing all the talking, haven’t I?",
        "I was hoping to get a word in.",
        "Go on, then. I’ll keep quiet.",
        "I was about to ask you to start again.",
        "I got quite a laugh for promising to keep quiet.",
        "I got a word in. Then I lost my place.",
        "I think you caught me talking too much.",
        "Thank you for making room for my side of it.",
        "You’re right. Let’s hear the other side.",
        "Hear both sides"
    ),
    "bread":(
        "Better?",
        "I hadn’t noticed I was hungry.",
        "I had. You kept watching the bread.",
        "You could have told me about the crumbs.",
        "There were crumbs all down that sash.",
        "I ate a piece of bread and felt much better.",
        "You shared your bread just when I needed it.",
        "I saw you share your bread. Thank you for that.",
        "Thank you. I’ll eat this here.",
        "Share bread"
    ),
}
# Two attempts, then a short comment in the yard. Only the guest
# who suggested a correction hears the last line in person.
CORRECTIONS={
    "heels.0":(
        "I’ll try it at my usual pace.",
        "Too fast. Let my heel settle first.",
        "There. Hardly a sound.",
        "I tried your step twice. The second turn was quiet."
    ),
    "heels.1":(
        "One quick step and round…",
        "That knocked. I’ll wait for the heel.",
        "I can turn without the little hop now.",
        "My heel knocked once. Next turn? Quiet as a cat."
    ),
    "wrists.0":(
        "Let the last two fingers open…",
        "Too far. Catch the wrap on the way back.",
        "There. The hilt came round by itself.",
        "I nearly lost the hilt. Now I turn it with ease."
    ),
    "wrists.1":(
        "A little more room in the hand.",
        "That stung. Close the fingers sooner.",
        "The wrap didn’t bite that time.",
        "Look. No red stripe on my palm. Your trick worked."
    ),
}
JOIN={
    "choice.ask":"May I join?",
    "choice.leave":"Carry on",
    "choice.about":"Say that again?",
    "choice.offer":"Offer bread",
    "choice.give":"Give one bread",
    "busy":"They’re listening to someone. Give them a moment.",
    "space":"We’d like a little time alone, please.",
    "leave":"Of course. We’ll carry on.",
    "gone":"We’ve had to stop. We can catch up another time.",
    "bread":"Give one plain loaf to %s from your hand?",
    "changed":"It’s all right. Keep what you have.",
    "heard":"%1$s just said “%2$s”",
    "welcome.knot":"%1$s and %2$s are testing a knot. Want to help?",
    "welcome.platform":"%1$s had the first turn. %2$s waited. What’s fair?",
    "welcome.training":"What did you notice about our form?",
    "welcome.private":"Stay, if you can keep this between us.",
    "welcome.work":"We’ve been out on the rota. Any advice?",
    "welcome.story":"Pull up beside us. What do you think?",
}

SCENES={
    **{"guest_"+k:v[:6] for k,v in VISITOR.items()},
    **{"reply_"+k:v for k,v in FOLLOWUP.items()},
    **{"art_"+k:v for k,v in SCHOOLS.items()},
    **{"bout_"+k:v for k,v in CROSSINGS.items()},
    **{"job_"+k:v for k,v in CHORES.items()},
    **{"after_"+k:v for k,v in TURNING.items()},
}
LANG={
    **sect_company.LANG,
    **{f"sect.wildercord.coach.{key}.{part}":line for key,v in CORRECTIONS.items()
       for part,line in zip(("attempt","retry","done","result"),v)},
    **{"sect.wildercord.join."+k:v for k,v in JOIN.items()},
    **{f"sect.wildercord.join.choice.{k}":v[9] for k,v in VISITOR.items()},
    **{f"sect.wildercord.join.answer.{k}":v[8] for k,v in VISITOR.items()},
    **{f"sect.wildercord.join.remember.{k}.{i}":line
       for k,v in VISITOR.items() for i,line in enumerate(v[6:8])},
    **{f"sect.wildercord.live.pair.{key}.{i}":line
       for key,turns in SCENES.items() for i,line in enumerate(turns[:4])},
    **{f"sect.wildercord.company.heard.{key}.{i}":line
       for key,turns in SCENES.items() for i,line in enumerate(turns[4:])},
}
