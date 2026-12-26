"""A resident changes tools as the day changes. Each kit is attached to
one grip, so switching work never changes the rest of the model."""
from folk_art import HAND as X,S,roll
from sect_art import C,F,M,Y
from sect_class import basket


def kit(p,name,s=1):
    return p.grip[s].joint('kit_'+name,s*X,Y,-.24)


def book(p):
    b=kit(p,'book')
    for side in S:
        b.box(C,X+side*1.91,Y,-1.83,4.27,6.79,.62,ry=side*19,north='crest')
        b.box('paper',X+side*1.91,Y,-1.53,4.02,6.55,.63,ry=side*19)
        b.box(M,X+side*2.03,Y+2.77,-2.16,4.1,.31,.39,ry=side*19)
    b.box('belt',X,Y,-2.53,.82,7,.67)
    b.box(F,X+1.36,Y-3.13,-1.43,.51,1.89,.33)


def brush(p):
    b=kit(p,'brush')
    b.box('paper',X,Y,-1.72,5.2,7.05,.61,north='crest')
    for s in S:roll(b,X,Y+s*3.36,-1.72,5.63,.62,C)
    b=kit(p,'pen',-1)
    b.box('wood',-X,Y-.38,-.41,.79,10.68,.8)
    b.box('gold',-X,Y-4.63,-.39,1.13,1.13,1.12)
    b.box('white',-X,Y-5.92,-.45,1.05,1.77,1.22)
    b.box('ink',-X,Y-7.19,-.45,.61,1.12,.67)


def bowl(p):
    b=kit(p,'bowl')
    b.box('blue',X,Y+.98,-.54,3.92,1.21,3.91)
    b.box('white',X,Y+1.69,-.67,5.13,1.65,4.81)
    b.box('blue',X,Y+2.34,-.63,5.26,.42,5.01)
    b.box('paper',X,Y+2.83,-.63,4.34,1.32,4.17)
    b.box('moss',X+.8,Y+3.44,-1.31,1.28,.94,1.01)
    b.box('copper',X-.19,Y+3.33,-.71,1.41,.88,1.17,rz=-19)


def broom(p):
    a=kit(p,'broom',-1)
    a.box('wood',-X,Y-1.05,-.24,1.09,23.53,1.11)
    for i in (-10,-6,4,9):a.box('belt',-X,Y+i,-.24,1.41,.49,1.41)
    for i in (-2,-1,0,1,2):
        a.box('straw',-X+1.27*i,Y-12.29,-.21,1.63,6.33,3.94,rz=11*i)
    a.box('belt',-X,Y-10,-.24,5.49,.77,4.21)


def ladle(p):
    b=kit(p,'pan')
    for i in range(3):b.box('iron',X,Y+1.41+i,-.44,5.31+i,1.17,4.7+i)
    b.box('ochre',X,Y+3.73,-.49,6.81,.22,6.1)
    b.box('moss',X-.82,Y+3.82,-.47,1.87,.44,2.24)
    b.box('carmine',X+.87,Y+3.91,-1.61,1.61,.74,1.52)
    # Attached to the moving spoon in the opposite hand.
    a=kit(p,'spoon',-1)
    a.box('wood',-X,Y-1.51,-.47,1.16,11.77,1.17)
    a.box('wood',-X,Y-7.41,-.47,2.62,2.43,1.2)
    a.box('hide',-X,Y-7.41,-1.01,1.55,1.57,.44)


def chop(p):
    # A shallow maple tray. Daikon, chive stems and pepper halves sit
    # above its lip, clear of the thumb. The cleaver is on the other rig.
    b=kit(p,'board',-1)
    b.box('wood',-X,Y+.88,-.4,10.85,1.17,6.96)
    b.box('straw',-X,Y+1.51,-.4,10.47,.27,6.78)
    for s in S:
        b.box('belt',-X+4.97*s,Y+1.55,-.4,.42,.68,6.51)
    b.box('moss',-X-2.38,Y+1.91,-1.66,4.01,.79,.76,ry=13)
    b.box('jade',-X-2.43,Y+1.91,-.74,3.88,.68,.52,ry=6)
    b.box('paper',-X+.19,Y+2.18,.64,5.98,1.29,1.81,ry=-4)
    for i in range(3):
        b.box('ochre' if i==1 else 'carmine',-X+.58+i*1.29,Y+2.01,-1.59,.93,.89,1.23)
    a=kit(p,'cleaver')
    a.box('belt',X,Y+.91,-.34,1.07,5.54,1.04)
    a.box('gold',X,Y+2.87,-.34,1.39,.57,1.73)
    a.box('iron',X,Y+5.95,-1.74,.64,5.83,3.77)
    a.box('mist',X,Y+6.01,-3.65,.57,5.76,.62)


def produce(p):
    b=kit(p,'basket')
    basket(b,X,Y+2,-1.36,6.91)
    for i,hue in enumerate(('carmine','moss','ochre','carmine','ochre','carmine')):
        x,z=X+(i%3-1)*2.12,-1.57+(i//3-.5)*2.41
        b.box(hue,x,Y+4.64+(i%2)*.5,z,1.92,2.21,2.26,rz=11*i)
        b.box('jade',x+.47,Y+5.8+(i%2)*.53,z,.67,.87,1.13,rz=-46)
    b.box('paper',X+2.07,Y+2.02,-5,2.13,6.71,.55,rz=-9)


def homeward(p):
    # Willow fishing creel, linen lining, two scarlet fins and forked tail.
    b=kit(p,'creel')
    basket(b,X,Y+1.67,-1.32,7.42)
    b.box('paper',X,Y+3.57,-1.43,6.64,1.08,5.68)
    b.box('carmine',X+.11,Y+4.76,-1.32,7.88,2.79,2.48,rz=11)
    b.box('paper',X+.11,Y+4.03,-1.41,7.83,1,2.57,rz=11)
    b.box('moss',X+3.72,Y+5.32,-1.29,3.2,2.3,2.31,rz=8)
    b.box('ink',X+4.06,Y+5.63,-2.5,.56,.56,.44)
    b.box('carmine',X-.18,Y+6.34,-1.21,2.44,1.79,.68,rz=-14)
    for s in S:
        b.box('ochre',X-4.65,Y+3.81+.82*s,-1.28,3.68,1.69,.71,rz=-s*33+7)
    # A wrapped parcel bound in a double sling, carried against the chest.
    b=kit(p,'bundle')
    b.box('hide',X,Y+2.23,-1.5,9.09,4.51,5.11,rz=3)
    b.box('paper',X,Y+4.2,-1.6,7.06,2.2,4.32,rz=3)
    for s in S:
        b.box('belt',X+s*2.76,Y+2.35,-1.5,.77,5.08,5.36,rz=7*s)
        b.box(C,X+s*2.7,Y+4.16,-1.5,.92,2.53,4.59,rz=5*s)
        b.box('wood',X+s*1.51,Y+6.38,-1.51,.42,4.84,.54,rz=37*s)
        b.box('sage',X+s*2,Y+6.01,-1.29,1.17,2.18,.71,rz=-s*38)
    b.box('brass',X,Y+8.16,-1.53,3.13,.81,1.12)


def pail(p,full):
    b=kit(p,'water' if full else 'pail')
    b.box('wood',X,Y,-.24,6.59,.87,.84)
    for s in S:
        b.box('iron',X+s*2.84,Y-2.33,-.24,.5,5.41,.58)
        b.box('brass',X+s*3.46,Y-5.2,-.24,.76,1.12,1.52)
        b.box('wood',X+s*2.93,Y-6.34,-.24,.78,5.32,6.34)
        b.box('wood',X,Y-6.34,-.24+2.93*s,5.39,5.32,.76)
        for y in (-8.44,-4.47):
            b.box('iron',X+s*3.12,Y+y,-.24,.66,.63,6.59)
            b.box('iron',X,Y+y,-.24+3.03*s,6.59,.63,.76)
    b.box('hide',X,Y-8.95,-.24,6.27,.57,6.23)
    if full:
        b.box('blue',X,Y-4.49,-.24,5.6,.62,5.67)
        b.box('wisp',X+.81,Y-4.11,.69,2.73,.32,.65)
        b.box('mist',X-1.16,Y-4.14,-.94,1.79,.33,.49)


def pole(p):
    a=kit(p,'pole')
    a.path('wood',[(X,Y-6,0),(X,Y+6,0),(X,Y+15,-1),(X,Y+23,-3),(X,Y+29,-6)],.82)
    a.box('hide',X,Y+.42,0,1.16,8.77,1.24)
    for h in (-4,4,6):a.box('brass',X,Y+h,0,1.39,.61,1.36)
    a.box('brass',X+.87,Y+2.73,0,.61,2.33,2.41,rx=39)
    # The line has its own suspension at the flexible tip.
    a=a.joint('line',X,Y+29,-6)
    a.box('silver',X,Y+8,-6,.19,42,.19)
    a.box('carmine',X,Y-12,-6,1.43,2.14,1.42)
    a.box('white',X,Y-12.17,-6,1.54,.61,1.53)


def rake(p):
    a=kit(p,'trowel')
    a.box('wood',X,Y+.33,-.12,1.12,18.76,1.11)
    a.box('belt',X,Y-8.38,-.12,1.29,2.32,1.34)
    a.box('iron',X,Y-11,-.26,3.19,4.46,.92)
    a.box('silver',X,Y-13,-.25,2.23,2.26,.83,rz=45)


def fan(p):
    a=kit(p,'fan',-1)
    for j in range(-4,5):
        a.box('paper',-X,Y+5.79,0,1.63,5.71,.51,rz=j*14,pivot=(-X,Y,0))
        a.box(C,-X,Y+8.64,-.44,2.42,.71,.46,rz=j*14,pivot=(-X,Y,0))
        a.box('wood',-X,Y+2.59,-.37,.43,6.22,.47,rz=j*14,pivot=(-X,Y,0))
    a.box(M,-X,Y+1.18,0,1.46,1.24,1.32,rz=45)


def mallet(p):
    a=kit(p,'mallet')
    a.box('wood',X,Y+3.41,0,1.11,16,1.13)
    a.box('brass',X,Y+10,0,3.37,3.18,5.88)
    a.box('carmine',X,Y+10,0,3.58,3.46,3.56)


def quilt(p,i):
    # Y runs from toes to head, -Z toward the ceiling. The folded hem
    # and hanging skirts are all under the same sleeping-only joint.
    a=p.rig.root.joint('kit_quilt',0,9,-3)
    cloth=C if i%3 else F
    trim=F if i%3 else C
    a.box(cloth,0,10,-3.8,13.1,20.52,3.72)
    a.box(trim,0,2.44,-5.72,13.33,1.31,.48)
    a.box(M,0,4.05,-5.87,13.45,.61,.43)
    for s in S:
        a.box(cloth,s*7.11,10,-.59,2.28,20.52,7.11)
        a.box(trim,s*7.64,10,1.71,1.57,20.6,1.41)
        a.box(M,s*6.92,10,-4.4,.63,20.6,.41)
        a.box(trim,s*5.26,10,-5.7,.52,16.8,.54)
    a.box(M,0,10,-5.93,5.77,5.77,.4,rz=45)
    a.box(trim,0,10,-6.14,4.52,4.52,.42,rz=45)
    a.box(cloth,0,10,-6.41,4.54,4.54,.29,north='crest')
    a.box(trim,0,19.15,-4.16,14.16,2.51,3.48)
    a.box('paper',0,20.51,-4.12,14.48,1.04,3.51)
    a.box(M,0,18.06,-6.12,14.69,.45,.52)


def secret(p,i):
    a=kit(p,'secret')
    if i==0:
        # A bun pinched shut in six folds, peeking out behind the robe.
        a.box('paper',X,Y+1.61,-.32,4.91,2.37,4.67)
        a.box('white',X,Y+2.84,-.32,4.15,1.68,4.11)
        a.box('paper',X,Y+3.51,-.32,2.94,1.23,2.75,ry=45)
        for s in S:
            a.box('paper',X+1.41*s,Y+3,-.32,.72,1.71,4.44,rz=25*s)
        a.box('sage',X,Y+.23,-.44,5.47,.63,5.68,ry=29)
    else:
        a.box('paper',X,Y+1.15,0,6.28,6.72,.63)
        a.box(C,X,Y+4.42,-.28,6.81,.88,.96)
        a.box('ink',X+.72,Y+1.46,0,2.93,2.28,.72,rz=29)
        for i in range(3):
            a.box('ink',X-1.9+i*.41,Y-.58+i,0,.72,.75,.78,rz=-13)


def tools(p,i):
    if i in (0,1):secret(p,i)
    quilt(p,i)
    if i<18:book(p)
    if i in (1,11):brush(p)
    if i<16 or i in (19,20):produce(p)
    bowl(p)
    if i in (0,6,9,20):broom(p)
    if i in (2,8):ladle(p);chop(p)
    if i<16:
        pole(p)
        pail(p,False)
        pail(p,True)
        homeward(p)
    if i<16 or i==20:rake(p)
    if i==7:fan(p)
    if i==14:mallet(p)
