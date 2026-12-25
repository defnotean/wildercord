"""Interactive trial mechanisms, centred on the actual pylon or refuge.

The authored horizontal refuge radius is 16 pixels. The renderer scales it
to the server radius. The floor and the changing parts start at different
heights to avoid z-fighting with one another or the masonry.
"""
from rig_art import Rig, ZERO, SIDES
from oath_forge import PALETTE


STYLES={'crucible':('iron','old','leather'), 'umbra':('navy','lunar','prism'),
        'belfry':('pine','gold','old')}


def model(kind,part):
    return Rig('trials/rite/'+kind+'_'+part, {**PALETTE,
        'prism':'201944 513d8b 8762b4 c197ea f8efff',
        'light':'76747e c5c5da ffffff'}, {'light':'glow'})


def refuge(kind):
    r=model(kind,'refuge')
    dark,trim,hue=STYLES[kind]
    hub=r.root.joint('heart',0,.33,0)
    hub.box(dark,0,.2,0,4.69,.22,4.69,ry=45)
    hub.box(trim,0,.32,0,3.66,.25,3.66,ry=45)
    if kind=='crucible':
        # A glowing grating, repeated in the radial hammer slots.
        for s in (-1,0,1):
            hub.box('light',s*.87,.51,0,.47,.29,2.21-abs(s)*.56,ry=0)
    elif kind=='umbra':
        hub.box('light',0,.46,0,2.68,.27,2.68,ry=45)
        hub.box(hue,0,.63,0,1.53,.23,1.53,ry=45)
        hub.box('light',0,.77,0,.51,.19,1.44,ry=45)
    else:
        for s,_ in SIDES:
            hub.box('light',s*.62,.51,0,.51,.27,2.17,ry=s*28)
        hub.box('light',0,.54,1.04,1.74,.28,.56)
        hub.box('light',0,.54,-.1,.57,.32,.57,ry=45)
    waiting=r.clip('open',1)
    occupied=r.clip('held',1)
    waiting.rot(hub,{0:ZERO,.5:(0,77,0),1:(0,169,0)})
    waiting.move(hub,{0:ZERO,.83:(0,.22,0),1:(0,.42,0)})
    occupied.rot(hub,{0:ZERO,1:(0,-31,0)})
    for j in range(12):
        # An individual keystone and a hinged vane. The pad finishes
        # precisely at sixteen pixels, even where the hinge is raised.
        turn=(0,30*j,0)
        root=r.root.joint('arch'+str(j),0,0,0)
        for c in (waiting,occupied):
            c.rot(root,{0:turn})
        root.box(dark,0,.22,-14.26,7.26,.31,2.79)
        root.box(trim,0,.44,-14.93,6.19,.23,1.21)
        root.box('light',0,.54,-15.69,6.21,.29,.56)
        if kind=='crucible':
            root.box(hue,0,.31,-11.39,4.72,.48,2.74)
            for s in (-1,0,1):
                root.box('light',s*1.21,.45,-11.47,.61,.42,1.97)
            root.box(dark,0,.31,-8.42,1.75,.48,3.22)
            root.box(trim,0,.51,-8.71,2.22,.42,.72)
            root.box('light',0,.52,-7.34,.69,.44,2.19)
        elif kind=='umbra':
            for s,_ in SIDES:
                root.box(hue,s*1.49,.31,-10.44,1.52,.48,4.13,ry=s*21)
                root.box('light',s*1.59,.51,-10.66,.47,.33,2.61,ry=s*21)
            root.box(trim,0,.28,-8.32,1.58,.33,1.52,ry=45)
            root.box('light',0,.34,-6.83,.69,.36,2.39)
        else:
            root.box(hue,0,.31,-11.72,4.72,.48,2.33,ry=19)
            root.box('light',0,.45,-10.46,.84,.42,2.48)
            for s,_ in SIDES:
                root.box(trim,s*.92,.28,-8.66,.93,.33,3.74,ry=-s*28)
            root.box('light',0,.34,-7.31,1.29,.36,1.29,ry=45)
        # Pairs of chiselled teeth point into the area to stand in.
        for s,_ in SIDES:
            root.box('light',s*1.13,.49,-4.69,.56,.37,2.33,ry=-s*43)
        vane=root.joint('vane'+str(j),0,.42,-14.02)
        height=1 if j%2==0 else .58
        if kind=='crucible':
            vane.box(dark,0,1.27,-14.11,3.26,1.77,2.56)
            vane.box(trim,0,2.2,-14.24,3.11,.54,2.66)
            vane.box('light',0,1.19,-12.84,1.44,1.16,.34)
            for s,_ in SIDES:
                end=2.22+height*3.43
                vane.beam(dark,(s*.62,1.91,-14.18),(s*1.51,end,-14.11),1.12,2.24)
                vane.beam('light',(s*.62,2.31,-13.11),(s*1.51,end,-13.03),.41,.57)
                vane.box(trim,s*1.19,end,-13.99,1.71,.81,2.43,rz=s*9)
        elif kind=='umbra':
            for s,_ in SIDES:
                vane.box(hue,s*.91,2.56*height,-14.17,1.52,height*4.56,1.62,rz=-s*23)
                vane.box(trim,s*1.36,3.49*height,-14.28,1.08,1.21,1.74,rz=45)
            vane.box('light',0,3.28*height,-13.77,1.13,4.61*height,1.23,ry=45)
            vane.box('light',0,5.68*height,-13.77,1.56,1.56,1.56,rz=45)
        else:
            vane.box(dark,0,2.76*height,-14.24,2.91,4.38*height,1.73)
            vane.box('light',0,3.11*height,-13.29,1.16,3.04*height,.52)
            for s,_ in SIDES:
                vane.box(trim,s*1.56,2.57*height,-14.18,.51,4.41*height,2.21)
                vane.box(trim,s*.86,5.54*height,-14.23,.78,2.69,2.23,rz=s*42)
            vane.box('light',0,6.46*height,-14.19,.82,.87,1.11,rz=45)
        start=(j%4)*.055
        waiting.rot(vane,{0:(62,0,0),start+.12:(49,0,0),start+.41:(11,0,0),
                           .75:(17,0,0),1:(-4,0,0)})
        # Filled stations fold flat toward the person standing inside.
        occupied.rot(vane,{0:(82,0,0),1:(82,0,0)})
        if j%2==0:
            guard=root.joint('crest'+str(j),0,.67,-8.94)
            guard.box('light',0,1,-8.97,.76,.46,1.03,ry=45)
            waiting.move(guard,{0:ZERO,1:(0,.37,0)})
            occupied.move(guard,{0:(0,.92,0),1:(0,1.94,0)})
    return r

def beacon(kind):
    # The centre, from radius 0 to 11 and from y=16 to y=32, houses
    # the actual usable block. Do not build a shell over its hit face.
    r=model(kind,'beacon')
    dark,trim,hue=STYLES[kind]
    c=r.clip('call',2.95,True)
    spire=r.root.joint('summit',0,48,0)
    c.sway(spire,(0,2.31,0),move=True)
    c.sway(spire,(2,18,3),.18)
    if kind=='crucible':
        # An iron shackle suspended in a bed of sparks.
        spire.hoop(dark,0,48,0,7.56,2.44,3.16,10)
        spire.hoop(trim,0,48,-1.59,7.63,1.27,.92,10)
        spire.hoop('light',0,48,0,6.21,1.24,3.31,10)
        spire.box(dark,0,40.47,0,9.34,6.45,6.06)
        spire.box('light',0,40.61,-.01,3.34,3.34,6.55,rz=45)
        spire.box('light',0,47.77,0,3.25,3.25,3.51,rz=45)
    elif kind=='umbra':
        # A split moth at the apex, silver wings folding inward.
        spire.box('light',0,48,0,2.18,11.6,2.18,ry=45)
        for s,n in SIDES:
            wing=spire.joint(n,0,48,0)
            wing.box(hue,s*7,52,0,7.61,13.41,2.71,rz=-s*45)
            wing.box(trim,s*7,52,0,6.91,10.58,3.11,rz=-s*45)
            wing.box(hue,s*6,44,0,5.91,9.44,2.36,rz=s*36)
            wing.box('light',s*7,52,0,4.23,8.57,3.48,rz=-s*45)
            wing.box('light',s*6,44,0,3.41,6.69,2.78,rz=s*36)
            c.sway(wing,(7,-s*41,s*16),cycles=3)
    else:
        # A tilting bell, with an actual moving clapper.
        for y,w,d in [(54,6,3),(51,10,4),(47,12,5),(43,15,3),(41,19,2)]:
            spire.box(trim,0,y,0,w,d,w,ry=45)
            spire.box(dark,0,y-.06,0,w+.29,d*.47,w+.29,ry=45)
        spire.box('light',0,42,0,18.82,1.42,18.82,ry=45)
        knocker=spire.joint('tongue',0,46,0)
        knocker.box(hue,0,42,0,1.87,8,1.88)
        knocker.box('light',0,37.32,0,4.54,4.5,4.49,ry=45)
        c.sway(knocker,(23,1,31),.26,cycles=2)
    for j in range(8):
        axis=r.root.joint('base'+str(j),0,0,0)
        c.rot(axis,{0:(0,j*45,0)})
        axis.box(dark,0,1,-19,13,1.66,5.33)
        axis.box(trim,0,2.09,-19,10.61,1.12,4.53)
        axis.box('light',0,2.99,-19,7.88,.93,2.75)
        if j%2==0:
            for s,_ in SIDES:
                axis.box('light',s*2.69,.99,-27,1.83,1.21,9.76,ry=s*36)
            continue
        part=axis.joint('spire'+str(j),0,2.36,-21.79)
        if kind=='crucible':
            part.box(dark,0,13,-21,5,21,5,rx=-6)
            part.box(hue,0,20,-22,6.47,5.77,6.71)
            part.box('light',0,26,-21.8,3.41,7.8,4.1,rz=13)
            part.box('light',2,29,-21.8,1.79,6.21,2.11,rz=-21)
        elif kind=='umbra':
            part.box(hue,0,14,-22,6.71,21,6.71,ry=45,rx=-17)
            part.box('light',0,13.7,-22,7,18,3.47,ry=45,rx=-17)
            part.box('light',0,25,-25,5.11,5.11,5.1,rz=45)
        else:
            part.box(dark,0,11,-22,5.71,18,4.73)
            part.box('light',0,12,-22,2.61,14.47,5.37)
            for s,_ in SIDES:
                part.box(trim,s*2.37,20.26,-22,2.29,7.44,4.91,rz=s*47)
        c.sway(part,(7,5,3),j/8,cycles=2)
        c.sway(part,(0,1.22,.61),j/8,move=True)
    return r


def drift(kind):
    r=model(kind,'drift')
    c=r.clip('travel',1,True)
    if kind=='crucible':
        # An oblong flattened link, rolled on its long axis.
        for s,_ in SIDES:
            r.root.box('iron',s*3.42,0,0,1.66,7.27,1.91)
            r.root.box('old',0,s*4.21,0,6.84,1.93,1.98)
            r.root.box('light',s*3.42,0,0,1.87,2.6,2.2)
        c.sway('root',(4,22,3))
    elif kind=='umbra':
        for s,_ in SIDES:
            r.root.box('prism',s*2.21,1.67,0,2.87,6.27,1.31,rz=-s*33)
            r.root.box('light',s*2.21,1.67,0,1.78,4.31,1.6,rz=-s*33)
            r.root.box('lunar',s*2,-1.65,0,2.22,3.64,1.25,rz=s*39)
        c.sway('root',(7,19,19),cycles=2)
    else:
        r.root.box('gold',0,0,0,6.88,6.88,1.92,rz=45)
        r.root.box('pine',0,0,0,5.67,5.67,2.07,rz=45)
        r.root.box('light',0,0,0,3.71,3.71,2.31,rz=45)
        c.sway('root',(11,36,5))
    return r


def write(g):
    for kind in STYLES:
        for part in (refuge,beacon,drift):
            rig=part(kind)
            # Keep only a little metal beneath the tinted luminous tiles.
            # A white underpainting washes the warning out in daylight.
            rig.skin.textures['skin'].paste((29,28,47,255),(0,0),rig.skin.textures['glow'])
            rig.write(g)
