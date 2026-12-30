"""Small, optional business between customers in the city galleries.

The illustrated sitter keeps the exact portrait pose. The three neighbours
have their own way of tending the same tools. Each gesture returns to rest
before the loop ends. Hands stay in chest space, except for the two baskets,
which still have one shared support under both palms.
"""
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,SWEEP,MARKET,NOBLE,FIRST)
from folk_street_motion import hand_pose,continuous,interpolate,shift


# Each time is a fraction of the 4.6-second idle. Leave quiet intervals
# around the short regrip, longer inspection and hesitant second look.
LIFT=((.123,0),(.238,1),(.316,.91),(.423,.73),(.553,0))
STUDY=((.211,0),(.457,.896),(.594,1),(.742,.931),(.913,0))
TWICE=((.098,0),(.246,.728),(.383,.394),(.48,1),(.573,.946),(.738,0))

# Side of the prop, timing, head movement, palm translation and rotation.
# The same trade can look towards the work or out towards the square.
LEFT,RIGHT,BOTH=-1,1,0
BUSINESS={
    # Quill up for a name, inspect the nib or indicate two entries.
    DESK:(
        (LEFT,LIFT,(-3,7,1),(-.792,2.077,-.817),(7,4,9)),
        (LEFT,STUDY,(-9,12,5),(.723,1.442,-1.136),(-14,-9,-8)),
        (LEFT,TWICE,(-6,-11,2),(.897,.428,-1.256),(-9,4,-12))),
    # Keep the heavy key planted as the free elbow opens or folds in.
    MASTER:(
        (LEFT,STUDY,(2,-11,4),(-1.673,1.783,-1.179),(-8,13,-6)),
        (LEFT,TWICE,(-9,5,2),(-.378,.963,-1.217),(5,-15,-9)),
        (LEFT,LIFT,(-5,9,-6),(.493,1.414,-1.876),(-3,-11,6))),
    # A little heft at the shoulder or an open invitation to approach.
    SMITH:(
        (RIGHT,TWICE,(3,-7,-4),(.862,.962,-.473),(5,6,4)),
        (LEFT,LIFT,(1,13,-4),(-1.144,1.917,-1.498),(7,16,6)),
        (RIGHT,STUDY,(-5,-7,2),(1.253,-.537,-1.016),(-4,2,-7))),
    # Bring the blossom in to smell, settle the mortar or shake a sprig.
    HERB:(
        (LEFT,STUDY,(-6,11,-4),(1.139,-1.191,-1.737),(3,9,-9)),
        (RIGHT,LIFT,(-8,-5,3),(.58,.739,-.447),(1,4,1)),
        (LEFT,TWICE,(4,8,-3),(-.942,.824,-.861),(5,-6,7))),
    # Offer a loaf, gather the load on the left, check the lower row.
    BAKER:(
        (BOTH,LIFT,(4,9,2),(0,1.021,-.471),(5,0,0)),
        (BOTH,TWICE,(-5,-8,-3),(-.231,.594,-.473),(1,1,-1)),
        (BOTH,STUDY,(-8,5,2),(.264,.781,-.318),(-4,-3,1))),
    # Turn a shear into the light, check the pin cushion or point upstreet.
    TAILOR:(
        (LEFT,STUDY,(-4,8,4),(-.861,.749,-.717),(6,-13,8)),
        (RIGHT,TWICE,(-11,-12,-4),(-1.122,.719,-1.103),(8,13,6)),
        (LEFT,LIFT,(3,9,3),(-1.377,.556,-.473),(-5,5,11))),
    # Tap the pen, angle it to the page or look past the books.
    SCHOLAR:(
        (LEFT,TWICE,(-6,9,-3),(-.637,.433,-1.018),(-8,-7,-8)),
        (LEFT,STUDY,(-11,-7,5),(.764,-.781,-1.531),(-9,8,-7)),
        (LEFT,LIFT,(4,11,1),(-1.261,.84,-.682),(8,3,7))),
    # The ledger stays tucked. Turn the coin on its edge or show the stamp.
    BANKER:(
        (LEFT,LIFT,(-3,8,-3),(-1.019,.786,-1.136),(0,-16,4)),
        (LEFT,TWICE,(-7,13,3),(.384,-1.233,-1.267),(-7,19,-9)),
        (LEFT,STUDY,(4,9,4),(-.633,1.159,-1.061),(6,32,3))),
    # A palm down to hush the near rows, two calls or a lead to the gate.
    HERALD:(
        (RIGHT,STUDY,(-8,-11,-3),(-1.387,-2.312,-2.491),(14,11,-16)),
        (RIGHT,TWICE,(6,-9,5),(-.716,2.137,-.362),(-9,-7,14)),
        (RIGHT,LIFT,(-2,-6,-5),(-1.982,.418,-2.679),(-3,12,-11))),
    # Ease the free hand off the belt. Leave the stone's weight on the road.
    MASON:(
        (LEFT,LIFT,(1,9,-3),(-1.431,.866,-.934),(-3,6,14)),
        (LEFT,STUDY,(-6,-9,3),(-1.213,-1.102,-1.279),(8,-11,-12)),
        (LEFT,TWICE,(-3,8,-1),(-1.821,.476,-1.119),(11,-2,-7))),
    # The chains swing independently as a blessing gathers in the other palm.
    CLERIC:(
        (RIGHT,TWICE,(-7,6,-6),(-.866,.753,-1.344),(-7,6,12)),
        (RIGHT,LIFT,(-4,-8,2),(-.559,.287,-1.348),(11,-13,-4)),
        (RIGHT,STUDY,(-11,-9,-2),(-.792,-1.177,-1.638),(7,-8,17))),
    # Clear the instep and hold the bucket upright as the handle shifts.
    SWEEP:(
        (RIGHT,STUDY,(-6,-9,3),(.823,.911,-1.491),(0,11,0)),
        (RIGHT,TWICE,(-8,-12,-4),(.719,1.327,-.372),(1,-6,-2)),
        (RIGHT,LIFT,(4,7,4),(.626,1.589,-.829),(0,4,3))),
    # A small offer across the lane, an impatient regrip, a look at the fruit.
    MARKET:(
        (BOTH,STUDY,(-2,6,3),(-.286,.684,-.366),(2,4,1)),
        (BOTH,LIFT,(1,-6,-2),(.372,1.012,-.29),(-2,-3,1)),
        (BOTH,TWICE,(-7,6,2),(.06,.836,-.512),(-4,0,-2))),
    # Fold the free arm across the mantle without lifting the cane.
    NOBLE:(
        (RIGHT,TWICE,(-6,-9,-4),(-.628,.897,-1.161),(4,-5,14)),
        (RIGHT,STUDY,(5,9,3),(-1.394,1.428,-.73),(3,4,9)),
        (RIGHT,LIFT,(-5,7,2),(-.513,.571,-.918),(-7,4,-11))),
}


def add(original,delta,weight):
    return tuple(x+weight*d for x,d in zip(original,delta))


def look(a,gesture,turn):
    # Attention leads the movement. Retain the underlying breathing
    # rhythm between glances and close exactly on the original key.
    gaze=[(0,0),*((t-.061,w) for t,w in gesture),(1,0)]
    clock={i/8 for i in range(9)} | {t for t,w in gaze}
    continuous(a,'head',{t:add(shift(a,'head',t),turn,interpolate(t,gaze)[0]) for t in clock})


def basket(a,load,gesture,move,tip):
    motion=[(0,0),*gesture,(1,0)]
    clock={i/16 for i in range(17)} | {t for t,w in motion}
    lift={t:interpolate(t,motion)[0] for t in clock}
    positions={t:add(shift(a,load,t,'position'),move,w) for t,w in lift.items()}
    continuous(a,load,{t:add(shift(a,load,t),tip,w) for t,w in lift.items()})
    a.tracks[load].pop('position',None)
    a.move(load,positions)


def business(a,f):
    if f.first or f.job not in BUSINESS:return {}
    neighbour=(f.v-FIRST[f.job])%4-1
    side,gesture,turn,move,tip=BUSINESS[f.job][neighbour]
    look(a,gesture,turn)
    if side==BOTH:
        basket(a,'loaves' if f.job==BAKER else 'apples',gesture,move,tip)
        return {}
    point,_,angle=hand_pose(f,side)
    return {side:[(t,*add(point,move,w),*add(angle,tip,w)) for t,w in gesture]}
