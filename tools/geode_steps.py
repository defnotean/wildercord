"""Set the Gulp inside its footprint and seat the grit fan on its real outlet."""
from math import cos, radians, sin
from rig_art import ZERO

UNIT=.91/16
CHAIN=('foot','waist','neck','cowl')
HINGES=((11,3),(13,-2),(13,-3))
# The nozzle is just inside the ring of smaller teeth. The bite is
# measured across the front rim, between the two hooks.
NOZZLE=14.0
LIP=22.4


def aim(turns,depth,height,advance):
    """Solve the translation at the trunk, leaving the four hinges intact."""
    y=z=theta=0
    for angle,(rise,run) in zip(turns,(*HINGES,(9.25,2-depth))):
        theta+=radians(angle)
        y+=rise*cos(theta)-run*sin(theta)
        z+=run*cos(theta)+rise*sin(theta)
    return 0,height-y,-advance-z


def settle(c,pose,lead,*,depth=LIP):
    bends,height,reach=pose
    hold=(.56,.62)
    turn=aim(bends,depth,height,reach)
    for name in CHAIN:
        c.tracks[name].pop('rotation')
        if name=='foot':c.tracks[name].pop('position')
    for name,angle,before in zip(CHAIN,bends,lead):
        c.rot(name,{0:ZERO,.34:(before,0,0),.46:(before,0,0),
                    hold[0]:(angle,0,0),hold[1]:(angle,0,0),.79:(.64*angle,0,0),1:ZERO})
    c.move('foot',{0:ZERO,.44:(0,-1.84,0),hold[0]:turn,hold[1]:turn,
                   .79:tuple(v*.61 for v in turn),1:ZERO})


def seat(c,move):
    if move=='m5':
        settle(c,((-24,-30,-22,-8),7.9,35.4),(4,7,4,18))
    elif move=='m6':
        settle(c,((-28,-29,-20,-9),6.8,36.1),(-6,-22,-14,17))
    elif move=='m8':
        # The advancing second slam uses the same four jaws. It must
        # stay out in front of its feet, unlike the vertical Gulp.
        settle(c,((-25,-32,-16,-11),8.04,37.2),(7,5,3,9))
    elif move=='plunge':
        settle(c,((-21,-33,-25,-11),8.37,0),(6,5,-3,1))
    elif move in ('m9','m10'):
        # A caught victim is pulled half way to maw() each tick.
        # Carry above that point and let the four tusks knead around it.
        hold=move=='m9'
        bends=(2,-9,2,2) if hold else (-5,5,7,12)
        target=aim(bends,20,(2.73 if hold else 3.0855)/UNIT,(1.42 if hold else 1.12)/UNIT)
        for name,angle in zip(CHAIN,bends):
            c.tracks[name].pop('rotation')
            c.rot(name,{0:ZERO,.41:(angle,0,0),.65:(angle,0,0),1:ZERO})
        c.tracks['foot'].pop('position')
        c.move('foot',{0:ZERO,.41:target,.65:target,1:ZERO})
    elif move=='m15':
        settle(c,((-21,-16,-19,-12),13.9,38),(-18,-21,-8,-2))


def grit(r,flare):
    # A directional track addressed by the locked pitch. The soft
    # palate and trailing arch keep their normal animation.
    c=r.clip('grit',.5)
    trunk={}
    hinge={}
    rise={}
    for i in range(73):
        t=i/72
        pitch=180*t-90
        turns=(0,0,-16,16+pitch)
        _,y,z=aim(turns,NOZZLE,3.0855/UNIT,1.12/UNIT)
        bias=min(4.67,max(0,y/5))
        rise[t]=(0,bias,0)
        trunk[t]=(0,y-2*bias,z)
        hinge[t]=(turns[-1],0,0)
    c.move('foot',trunk)
    c.move('waist',rise)
    c.move('neck',rise)
    c.rot('foot',{0:ZERO})
    c.rot('waist',{0:ZERO})
    c.rot('neck',{0:(-16,0,0)})
    c.rot('cowl',hinge)
    for j in range(4):
        c.rot('jaw_'+str(j),{0:flare(j,17+2*(j%2))})
        c.rot('tusk_'+str(j),{0:flare(j,8-2*(j%2))})
