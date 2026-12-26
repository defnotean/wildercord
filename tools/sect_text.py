"""Address, rank and unprompted topics in the residential courts."""
import court_history
import sect_letters
import sect_visits
import sect_dialogue
from sect_art import HOUSES,ORDER

TITLES=('Student','Outer Disciple','Intermediate Disciple','Inner Disciple',
        'Drill Instructor','Keeper of Scriptures','Courtyard Attendant','Sect Elder')
WORDS=(
    ("Third row today. Tomorrow, if I can stay upright, second.",
     "I used to look at the sword. Watch the instructor’s front foot.",
     "It’s my first season at %s. That wooden blade has already given me two blisters."),
    ("The bell sends us to study. Supper comes after the second drill.",
     "Once you get the form right, they give you a new partner.",
     "I bound the hilt myself. It keeps turning when my palms get wet."),
    ("Catch the flat of my blade, then let my step carry me past.",
     "My place is on the platform now. I used to sweep under it.",
     "At %s we learn the guard before the cut. Have you met my partner?"),
    ("I keep the inside line. My partner has to move me before the point can pass.",
     "Wait until the other foot plants. That’s when I can no longer turn.",
     "The rank on my sash means I’m responsible for everyone on this platform."),
    ("Count with the class. Draw. Set the heel. Cut. And breathe.",
     "Two classes a day. Come in the morning or late afternoon to see the full form.",
     "A pupil who can stop a cut at will can join the platform."),
    ("I’ll find you the old copy. Look for the master’s notes at the lectern uphill.",
     "The seals in the high hall answer to the school’s element.",
     "All these pages and the most useful advice is pencilled into a margin."),
    ("Today the wind is winning. Would you mind stepping off that leaf?",
     "The kitchen keeps a place for latecomers. Follow the smell of rice.",
     "I know every footfall on this stone. I can tell an inner disciple with my eyes shut."),
    ("You stand in the outer court of %s. Walk up the middle stair for the old trial.",
     "The master answers a wandering duelist. Reach Aura Form or Heart Circle VIII first.",
     "My students can tell who’s coming by the sound of a scabbard on the steps.")
)
LANG={
    **court_history.LANG,
    **sect_letters.LANG,
    **sect_visits.LANG,
    **sect_dialogue.LANG,
    'entity.wildercord.sect_member':'Sect Member',
    'sect.wildercord.name':'%1$s · %2$s',
    **{'sect.wildercord.school.'+key:key.title()+' School' for key in HOUSES},
    **{'sect.wildercord.rank.'+role:title for role,title in zip(ORDER,TITLES)},
    **{f'sect.wildercord.say.{role}.{n}':line for role,lines in zip(ORDER,WORDS)
       for n,line in enumerate(lines)}
}
