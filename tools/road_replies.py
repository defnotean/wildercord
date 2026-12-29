"""A return letter from each sealed Lantern Register story.

Each pair follows LanternStory.other. The field observation comes from
the actual outing, separately from the ending chosen in Oathhold.
"""

WORDS = {
    "open": "Show a letter from Oathhold",
    "mail": "Has anything come for me?",
    "drop": "Send a sealed letter",
    "together": "About our letter…",
    "folder": "My letters",
    "card": "%1$s   ·   %2$s",
    "step.planned": "Plans",
    "step.shared": "A day to remember",
    "step.sealed": "Ready to post",
    "step.posted": "In the post",
    "step.received": "An answer",
    "step.told": "Read together",
    "step.private": "Between us",
    "previous": "Earlier letters",
    "next": "More letters",
    "shelf": "Choose a letter to read. You decide what to say out loud.   %1$s / %2$s",
    "drafts": "There’s an unfinished letter in your pocket.   %1$s / %2$s",
    "closed": "I’ve nothing in your name. If you’ve sent a lantern up, a friend on the road might like to hear about it.",
    "changed": "Give me a moment. This isn’t the page I thought we were looking at.",
    "busy": "Let’s find a quieter moment for this.",
    "private": "I think that’s a conversation for somebody else.",
    "different": "Your account of that day has changed. Put this draft away if you’d like to begin again.",
    "address": "You last met %1$s near X %2$s, Z %3$s. They’re the only person who can finish this with you.",
    "note": "%1$s wrote to you. “%2$s”",
    "trust": "Read it together. Keep it between us.",
    "write": "Read it together and plan an answer.",
    "visit": "Let’s spend some time together.",
    "withdraw": "Put this draft away",
    "certain": "The person who heard the story will still remember. You can start fresh with this letter later.",
    "yes": "Put it away for now.",
    "away": "The draft stays in your pocket. No mail went out.",
    "noticed": "%1$s will remember this. Ask about your letter when you get back.",
    "day": "%1$s %2$s",
    "place": "Remember where we were?",
    "remember": "Near X %1$s, Z %2$s. %3$s",
    "seal": "Sign our reply together.",
    "keep": "Let’s keep it between us.",
    "sealed": "I’ve signed beside you. Take the draft to a different post with one plain sheet of paper for the envelope.",
    "price": "A letter for %1$s, signed by %2$s and you. I can seal it for one plain sheet of paper. I won’t read it.",
    "stamp": "Use 1 paper and send it.",
    "paper": "Save your special paper. A single plain sheet will do.",
    "posted": "I’ll get it on its way. Ask here or with the friend who wrote it with you after two dawns.",
    "return": "The reply will come after two dawns. Ask %1$s or %2$s for it.",
    "elsewhere": "Try %1$s or %2$s. Five dawns after you posted, any other post can forward the reply.",
    "delivered": "There’s a letter for you from %1$s. You’ll need a free space to tuck it away.",
    "take": "Take the sealed book.",
    "full": "I’ll keep this safe until you’ve room in your pack.",
    "share": "Read the answer aloud to my friend.",
    "signed": "%1$s added a note.\n\n%2$s",
}

# These are things the two people witnessed, independent of any story
# branches. A guest may be flying a different sail or carrying a new shell.
MOMENTS = {
    "dawnlight": "We took the morning walk in silence. I could hear both our steps.",
    "sun_carp": "The sun carp lifted you right off your feet. I nearly followed.",
    "river_carp": "The blue carp caught the wind. I lost sight of the string before I lost sight of you.",
    "inn": "We stopped at the inn together. There were three of us there for a moment.",
    "wagon": "We called on the caravan and found room for one more voice.",
    "deep_conch": "You held out the deepwater shell. I watched the light move round the lip.",
    "sky_conch": "You held up the skywake shell. I could see a little sky curled up inside.",
    "picnic": "We split an apple and a loaf on the cloth. I took the heel.",
    "shelter": "We waited under cover until we could hear each other over the rain.",
    "wet_boots": "The rain came with us. Our boots made quite a pair of instruments.",
    "waypoint": "We put our feet on the same stretch of road you’d marked earlier.",
    "craft": "We made something together. I put my name beside yours.",
    "watchlight": "I watched the paper swan open on the water. Watchlight suits it.",
    "all_aboard": "You launched All Aboard. For a little paper bird she sits beautifully in the water.",
    "marigold": "We ate together on the road. Marigold watched from your shoulder.",
    "raincoat": "We shared a meal with a small blue dragon looking on. Raincoat has excellent table manners.",
}

# A returning companion has an opinion in their own voice before a joint
# signature. The guest can still decide to leave the moment private.
THOUGHTS = {
    "miller": "I’d like to set that down before I forget the sound of it.",
    "netweaver": "Shall I leave a long tail on the knot so we can open it again?",
    "boatwright": "I’m glad we went at our own pace.",
    "tutor": "It’s good for me to have a day when I’m learning too.",
    "delver": "That’s one memory I can take down below.",
    "factor": "I keep the good things on the clean side of the ledger.",
    "runesmith": "I know a little mark that would fit beside your name.",
    "courier": "For once I’m in the letter I’m carrying.",
    "papermaker": "I’ve a bit of a deckle edge left on my side. Mind your thumb.",
    "beekeeper": "I could tell that one to the hives. I’ll wait for your say.",
    "shepherd": "I’m going to think about that when it’s my turn on the hill.",
    "herbalist": "I usually press a leaf in a page I want to find again.",
    "lightkeeper": "I’ll have something to think about on the last watch now.",
    "assayer": "There’s a bit of gold in that. I’d leave it just as it is.",
    "surveyor": "I can put my finger on the very spot.",
    "lookout": "I’m glad someone else was there to see it.",
}

# Each chapter has a real outing, two letters in the original writer's
# voice, two reactions after sharing the reply and two private alternatives.
LETTERS = {
    "morning": (
        "Kit’s letter made me want to hear the day begin. Ask for a quiet walk before noon. Stand beside me at the stop for a few breaths.",
        "We walked the pier the way you did. When the boards fell quiet I could hear the little dog breathing. I’m keeping that place in the music for Len.",
        "I tried your quiet walk before rehearsal. Now we stop for a breath after the sixth bell. You can hear Rusk’s paws all the way from the back.",
        "The cleanest bit of my boots is between the treads. I wonder how many names Kit’s got under that bench now.",
        "Six bells and a dog. I’d get up early to hear that.",
        "I’ll keep Len’s name here with us. The quiet was the part I wanted to hear.",
        "Rusk got his own place in the score. I’m smiling about that, even if we leave the rest unsaid.",
    ),
    "kite": (
        "Bring your carp kite on a walk. Once we stop under clear sky, let it carry you up where I can see it. Nim at the south loft can replace a lost kite.",
        "You flew it! I told Miri and she asked what sort of boots you had on. She’s drawing a second pair for the fish in case the first get wet.",
        "I read your letter up in the rigging. Tob says next time you give the blue fish a good run, leave half a yard free for a tail.",
        "Miri’s going to put boots on everything that comes through that loft.",
        "I’d give it the extra line. Might even tie a bow on the end.",
        "I can see why Nim draws boots on his fish. I thought yours would be up there all day.",
        "We’ll keep the flight to ourselves. Let the crew work out how to make a fish laugh.",
    ),
    "tickets": (
        "Let’s try Hedda’s trick of making room. Take the road to an inn or a caravan together. I’d like to meet the person at the other end.",
        "I thought of your visit on our last turn around the wheel. We went slowly again. This time he read three names I’d never noticed.",
        "I rang the bell once for each of you, including the person you went to see. There’s a third ticket tucked inside my coat now.",
        "Three names he’d passed before. Imagine how much we miss while we’re hurrying.",
        "She counted the person we visited. I like that about her.",
        "I can picture him holding her sleeve. I’ll make a little time for the next person who comes in.",
        "I’d have gone round twice for that bell too. It’s good to hear how happy she sounded.",
    ),
    "tide": (
        "Perrin’s roof has me curious. Take your conch on a walk. When we stop, hold it up in either hand beside me. Leave the calling for later.",
        "Your note gave me an idea. I put a shell on the new sill. When the sun comes in you can follow the spiral right up to the rafters.",
        "I went down again after reading about your shell. Somebody’s wedged a tiny pot in the old sill. I think the flowers are taking.",
        "I keep thinking of a house with two little windows exactly a whale’s stride apart.",
        "What I’d give to see a fish water a plant.",
        "The whale left a pair of windows behind her. I’d have kept those dents too.",
        "I like the idea of flowers growing down there. We can leave the address with the fish.",
    ),
    "wedding": (
        "Vera always leaves an extra place. Bring a plain apple and a loaf on a picnic. We can split them once the cloth is down.",
        "The spoon’s owner turned up at breakfast. She brought an apple to thank us. We cut it into so many pieces I could see through mine.",
        "We read your letter on the eighth morning, just as we sat down to write. There was a crumb inside the fold. I think it’s ours.",
        "That’s a large table. I’ll remember to bring a second apple.",
        "I checked both my sleeves for crumbs before I signed. I swear I did.",
        "We’ll leave Vera the mystery of the spoon. I’ll remember who shared their bread with me.",
        "Opening one letter each morning sounds lovely. I’m glad we saved one story just for us.",
    ),
    "rain": (
        "I’d like to tell Rei where the rain found us. Take the longer road in real rain and reach shelter or continue together with wet boots.",
        "I turned one of Tam’s empty pots upside down in the garden. On wet days I sit by the door and listen to the rain play it.",
        "Tam showed me how to keep my ears dry. Put the hat on backwards, apparently. I’ll lend it to you if the rain catches you again.",
        "We ought to try two pots, one big and one small.",
        "I’d like to see Tam demonstrate that hat before I try it.",
        "A whole orchard in somebody’s pockets. I’ll remember that the next time we get caught out.",
        "I know what I’d say to Tam if we met. Save me that window seat.",
    ),
    "line": (
        "Hett’s letter makes me want to check a distance for myself. Track a nearby waypoint and take the road to your mark with me.",
        "I measured the walk from the chart to the place where we shared that pear. Eighty steps if I’m alone. A hundred if Father comes too.",
        "The car came round with his name on it just as I read about your mark. I waved before I remembered it was a tram.",
        "Twenty extra steps with somebody you love. I’m glad Hett wrote that down.",
        "I think I’d wave too. It’s good to see a familiar name go by.",
        "I’m keeping the place we found off the chart. Just this once.",
        "You can mark the road without telling everybody who walked it. I’ll keep your part quiet.",
    ),
    "glass": (
        "Let’s give Nell something we’ve both had a hand in. Bring the materials for a lesson and finish a piece with me at a workbench.",
        "I copied your two signatures under a lamp. When I took it upstairs the light on the road looked a little less far away.",
        "I took the stool from the hearth to the workbench so I could read your letter there. There’s room for another pair of hands.",
        "Nell put us both under the same light. I’m glad I took care with my name.",
        "Mind you, that’s an invitation. We ought to go and warm that stool one day.",
        "Leave our names on the work. We don’t have to send Nell a word.",
        "I’m glad her hearth still feels like home. This bench is beginning to feel that way to me.",
    ),
    "boats": (
        "Walk to an open shore with me. When we stop, look down at clear water beside us and use /adventurer boats sail. Let me see your swan.",
        "I’ve started a second list for the people who wave from shore. I put your friend at the very top. I’m running out of paper again.",
        "We left a light in the end window for the two of you. You can see its reflection from almost halfway across the river.",
        "A list for people on the bank! I’d better practise my wave.",
        "When we go back to the water, remind me to look for that last window.",
        "Ada can keep her list. I know the name of the person who came out here with me.",
        "I’m glad I saw your swan from the bank. The way she held the light is going to stay with me.",
    ),
    "masque": (
        "Call your shoulder dragon with /adventurer masque call if it’s asleep. Take the road together and share a cooked dish while the little one watches.",
        "I found another petal on the bench by the organ. Tell Marigold we’ve left a place near the warm pipes for the next visit.",
        "We heard rain again during the lesson. I told the singers your little guest was out to supper and they all laughed at once.",
        "Marigold will be wanting a cushion by those pipes next.",
        "I wonder if Raincoat knows how many singers have heard about our supper.",
        "We’ll keep the meal between us. If you find a petal in your pocket, you know who left it.",
        "I won’t tell the singers. Raincoat can keep the secret of what we had for supper.",
    ),
}

LINES = {"reply." + key: line for key, line in WORDS.items()}
for _moment, _line in MOMENTS.items():
    LINES["reply.moment." + _moment] = _line
for _role, _line in THOUGHTS.items():
    LINES["reply.thought." + _role] = _line
for _key, _lines in LETTERS.items():
    for _part, _line in zip(("plan", "answer.a", "answer.b", "reaction.a", "reaction.b", "quiet.a", "quiet.b"),
                            _lines, strict=True):
        LINES[f"reply.{_key}.{_part}"] = _line
