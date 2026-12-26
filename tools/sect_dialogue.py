"""Short exchanges overheard in person. Even lines belong to the
person who invited the other. No dialogue is posted to global chat."""

PAIRS={
    "novice":(
        "Trade you a sesame bun for a knot.",
        "A knot?",
        "One that comes loose when I pull it.",
        "Give me your sash. And half the bun."
    ),
    "copyist":(
        "How would you draw a plum in winter?",
        "One twig and a lot of snow.",
        "You’d still know it was a plum?",
        "Leave one red flower. I’d know."
    ),
    "orchard":(
        "Come smell my sleeve, %s.",
        "Is that wood smoke?",
        "Underneath. The first pear blossom!",
        "Oh! Wait. Let me try again."
    ),
    "sprinter":(
        "Hear my bell on that last lap?",
        "Only when you came round the gate.",
        "That’s where I lose a step.",
        "Or where I start listening."
    ),
    "votary":(
        "May I borrow that little stone?",
        "I’ve been carrying it since winter.",
        "Keep it, then. Who’s it for?",
        "I’ll tell you on the way back."
    ),
    "runner":(
        "Three flashes. Two. Then one.",
        "Is that the bridge signal?",
        "Yes. Now I can send it with a mirror.",
        "Try it again from the far steps."
    ),
    "sleeper":(
        "Did it leak last night?",
        "One drop. Right on my nose.",
        "Show me which beam after supper.",
        "Only if I get to hold the ladder."
    ),
    "dancer":(
        "Left. Left. Now give me your hand.",
        "Which hand?",
        "The one that isn’t holding a sword!",
        "You’re going to have to lead."
    ),
    "herbalist":(
        "Close your eyes. What’s that sound?",
        "Rain on a wooden roof?",
        "A dried root in a little brass cup.",
        "May I have a turn?"
    ),
    "wanderer":(
        "My old boots still fit.",
        "Going somewhere?",
        "Just up the hill. Back for tea.",
        "I’ll leave the kettle on."
    ),
    "angler":(
        "Something gold under the jetty!",
        "Your ring?",
        "A scale. Big as my thumbnail.",
        "That fish knows we’re looking."
    ),
    "reader":(
        "I got another line from the sea.",
        "Read it, %s.",
        "“At last, a light under the water.”",
        "And we have to wait a year?"
    ),
    "intermediate":(
        "Which foot did I move that time?",
        "Your right. The board whistled.",
        "Eyes shut this time.",
        "They were shut the first time."
    ),
    "inner":(
        "Could you tie this a little tighter?",
        "This old strip? I have fresh linen.",
        "I know. This one stays.",
        "There. Try bending your arm."
    ),
    "ringer":(
        "Hold your hand out flat like this.",
        "It’s still ringing!",
        "Now try it with just one finger.",
        "It goes all the way up my arm."
    ),
    "sentinel":(
        "One lantern still out on the road.",
        "The salt wagon. Listen to the axle.",
        "Will you wait up with me?",
        "Of course. I’ll fetch a stool."
    ),
    "instructor":(
        "I tried the cup trick again.",
        "You’ve got a wet collar.",
        "I laughed this time.",
        "That must have startled the class."
    ),
    "elder":(
        "Does this pin look familiar?",
        "The bird over the library door!",
        "She carved that when she was twelve.",
        "Show me where she signed it."
    ),
    "archivist":(
        "I have a name for the bottom line.",
        "Another challenger?",
        "The woman who mended all the nets.",
        "Write it large. She earned the space."
    ),
    "sweeper":(
        "There’s a trick to a three-legged stool.",
        "It never rocks?",
        "Exactly. How did you know?",
        "You told me. I’ve made two already."
    ),
    "gardener":(
        "I have a whole row of yellow flowers.",
        "Who are they for?",
        "Anyone who comes through the gate.",
        "May I go out and come back in?"
    ),
    "quiet":(
        "I can barely hold my head up.",
        "Put it here for a minute.",
        "Wake me before the bell.",
        "I will. Mind the buckle."
    ),
    "quarrel":(
        "That was my turn on the platform.",
        "You were late again.",
        "I was waiting for you to call me.",
        "I did. Twice."
    ),
    "confide":(
        "I nearly went home last spring.",
        "I know. I saw your bag by the gate.",
        "You never said a word.",
        "I thought you might want company."
    ),
    "news2":(
        "Someone left a lantern on the stairs.",
        "I saw it from the library.",
        "It went up a step all by itself.",
        "Let’s go look before it gets away."
    ),
    "news3":(
        "A traveler asked after the Master.",
        "Did you tell them about the sword?",
        "I told them to watch the shoulders.",
        "Good. And leave room for the point."
    ),
    "news4":(
        "There’s a cart outside the walls.",
        "Please say it’s the pickle seller.",
        "Two green jars under a blue cloth.",
        "Save my place!"
    ),
    "news5":(
        "I’ve been practicing my signature.",
        "That looks like a duck.",
        "A very fast duck.",
        "Keep it. Everyone will remember it."
    ),
    "news6":(
        "Did you see that last cut?",
        "The one that caught the light?",
        "I felt it all the way back here.",
        "Try planting your heel a beat sooner."
    )
}

# Witness, pupil, witness, pupil. The last two lines are spoken only
# if both actually reach the place where the damage is being put right.
EPISODES={
    "dumpling":("Your sleeve is steaming.", "I can explain!", "That’s the last crumb.", "I saved you half the new one."),
    "fishing":("My seedlings, %s!", "Oh. I didn’t look down.", "Tuck the roots in gently.", "This one will make it."),
    "sleeper":("You missed your count again.", "Has the sun moved?", "Start at the far end.", "I’ll have it clean by supper."),
    "ink":("Quick, pass me the sand.", "It ran through both pages.", "You missed a name here.", "Wait. It’s missing on the old page too."),
    "bell_rope":("Two peals means fire!", "I heard a second note.", "There. Hear the hinge?", "The cook’s coming through."),
    "kite":("Where are its wings?", "I saved the letters.", "Another knot, right here.", "Hold on. The wind’s picking up."),
    "pages":("Where did you find that?", "The footwork’s backwards.", "Look at my left heel.", "Stay there. I’ve almost got it."),
    "bout":("Did you hear the stone crack?", "Just a chip. I’ll get it.", "Anything else down there?", "Two coins. Bean cakes on me.")
}

LANG={
    f"sect.wildercord.live.{group}.{name}.{i}":line
    for group,collection in (("pair",PAIRS),("episode",EPISODES)) for name,lines in collection.items()
    for i,line in enumerate(lines)
}
