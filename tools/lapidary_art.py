"""Cords, focuses, wayfinders and seals. All 25 are drawn for the slot grid."""
from math import cos, pi, sin
from pixel_tools import (
    Tile, WHITE, INK, CLEAR, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    VIOLET, ROSE, BLUE, ICE, AZURE, JADE, MOSS,
)
from staff_art import mint, vortex, wing


CORDS = {'twine_cord':BONE, 'amethyst_cord':GOLD, 'echo_cord':AZURE, 'copper_cord':COPPER}
FOCUSES = {'focus_of_echoes','focus_of_grounding','focus_of_haste','focus_of_reprieve',
           'focus_of_resolve','focus_of_the_deep_well','focus_of_thrift','leyline_sigil',
           'stormglass_relic','rootbound_relic'}
COMPASSES = {'high_meridian_compass','cooled_kiln_compass','quiet_bell_compass',
             'sanctum_wayfinder','astrolabe_dial'}
SEALS = {'crucible_seal':RED, 'eclipse_seal':VIOLET, 'leyline_seal':AZURE}
NAMES = set(CORDS) | FOCUSES | COMPASSES | set(SEALS) | {'knot','ritual_tablet','astral_lens'}


def links(p, name):
    mat = CORDS[name]
    p.bar(mat[0],10,1,21,4)
    p.line(mat[3],11,2,20,2)
    p.line(mat[4],13,2,18,2)
    for i in (12,15,18):
        p.line(mat[5],i,1,i+1,1)
        p.spot(mat[2],i,3)
    for s in (-1,1):
        def xx(d):
            return 16+d if s==1 else 15-d

        pts=[(4,2),(8,3),(11,6),(12,9),(11,12),(8,15),(4,17),(0,18)]
        line = [(xx(a),y) for a,y in pts]
        p.line(mat[0],*line,w=5)
        p.line(mat[2],*line,w=3)
        p.line(mat[4],*line)
        p.line(mat[3],*((x-1,y) for x,y in line))
        p.line(mat[1],*((x+1,y) for x,y in line))
        for i,(a,y) in enumerate(pts[:-1]):
            x = xx(a)
            if name=='copper_cord':
                if i<3:
                    p.line(mat[5],x-1,y-1,x,y-1)
                    continue
                if i>5:
                    continue
                p.line(GOLD[0],x-s,y-2,x+2*s,y+1,w=2)
                p.line(BONE[4],x-s,y-2,x+2*s,y+1)
                p.line(AZURE[2],x-2*s,y-1,x+s,y+2)
                p.spot(ICE[5],x-2*s,y-1)
            elif name=='echo_cord':
                p.dot(AZURE,x,y,2)
                p.spot(AZURE[1],x,y,x+1,y)
                p.spot(AZURE[5],x-1,y-1)
            else:
                # The pitch of the plait follows the tangent round the shoulder.
                if i<2:
                    p.line(mat[1],x,y-1,x-s,y+2)
                    p.line(mat[5],x+s,y-1,x,y+1)
                elif i<5:
                    p.line(mat[1],x-2*s,y,x+s,y+1)
                    p.line(mat[5],x-s,y-1,x+s,y)
                else:
                    p.line(mat[1],x-2*s,y-1,x+s,y+1)
                    p.line(mat[5],x-s,y-1,x+2*s,y+1)
        if name=='amethyst_cord':
            p.orb(VIOLET,xx(9),14,3)
            p.line(GOLD[5],xx(11),5,xx(10),6)
        if name=='echo_cord':
            p.dot(AZURE,xx(10),13)
    if name=='twine_cord':
        for x in (12,19):
            p.fill(BONE[0],x-1,21,x+1,21,x+4,29,x+2,30,x-4,29)
            p.fill(BONE[2],x-1,22,x+1,23,x+3,29,x-3,28)
            p.line(BONE[4],x,22,x-2,28)
            p.line(BONE[5],x+1,24,x+1,28)
        p.cord(BONE,12,19,16,22,19,19)
        p.cord(BONE,11,20,15,16,20,19)
        p.line(BONE[5],12,18,15,16)
    elif name=='amethyst_cord':
        p.dot(GOLD,15,17,3)
        p.fill(GOLD[0],15,16,20,21,21,26,18,30,13,30,9,27,10,22)
        p.fill(GOLD[4],15,17,19,22,20,26,17,29,13,29,10,26,11,22)
        p.fill(VIOLET[1],15,19,19,24,18,27,15,29,11,26,12,23)
        p.fill(VIOLET[3],15,20,18,24,16,26,12,24)
        p.line(VIOLET[4],17,24,18,26,15,28)
        p.line(VIOLET[5],12,24,15,20)
        p.line(VIOLET[2],13,25,16,27,18,24)
        p.spot(WHITE,13,23,14,23)
    elif name=='echo_cord':
        p.bar(STEEL[0],13,15,18,19)
        p.bar(STEEL[4],14,16,17,18)
        p.line(WHITE,14,16,16,16)
        p.fill(STEEL[0],15,17,23,21,21,26,16,30,10,27,8,21)
        p.line(STEEL[4],9,21,15,18,22,21,20,26,16,29,11,26,9,21)
        p.jewel(AZURE,15,24,6,6)
        p.line(STEEL[5],9,21,15,18,21,21)
        p.line(AZURE[4],15,19,15,28)
        p.glint(AZURE,14,22)
    elif name=='copper_cord':
        p.bar(COPPER[0],8,18,23,30)
        p.bar(COPPER[2],9,19,22,29)
        p.line(COPPER[5],9,28,9,19,21,19)
        p.line(COPPER[4],21,21,21,28,11,28)
        p.bar(JADE[0],11,20,20,27)
        p.bar(AZURE[2],12,21,19,26)
        p.line(AZURE[4],12,24,15,21,17,21)
        p.line(COPPER[2],13,26,14,24,16,25,19,22)
        p.spot(WHITE,13,22)
        p.bar(COPPER[0],13,14,18,20)
        p.bar(COPPER[3],14,15,17,19)
        p.line(COPPER[5],14,18,14,15,17,15)


def tassel(p):
    p.fill(RED[0],14,18,17,18,21,29,16,30,10,29)
    p.fill(RED[2],15,21,17,21,20,28,11,29)
    for x in (12,15,18):
        p.line(RED[4],15,22,x,29)
    for x0,y0,x1,y1 in [(9,1,16,11),(15,1,22,11),(2,7,15,17),(16,7,29,17),
                         (9,12,16,19),(15,12,22,19)]:
        p.rim(RED[0],x0-1,y0,x1+1,y1+1,w=4)
        p.rim(RED[2],x0,y0+1,x1,y1,w=2)
        p.line(RED[4],x0+1,y0+4,x0+3,y0+1,x0+5,y0+1)
    p.cord(GOLD,13,20,18,20,w=2)
    p.jewel(GOLD,15,11,6,6)
    p.jewel(ROSE,15,11,4,4)


def focus(p,name):
    if name=='focus_of_echoes':
        for d in (0,4):
            for x,s in ((2+d,1),(29-d,-1)):
                line = (x+3*s,8+d,x,13,x,18,x+3*s,23-d)
                p.line(EBONY[0],*line,w=4)
                p.line(STEEL[3],*line,w=2)
                p.line(STEEL[5],x+3*s,8+d,x,13,x,16)
        for y,k in ((3,-1),(28,1)):
            p.fill(STEEL[0],8,y-5*k,15,y,23,y-5*k,19,y-9*k,12,y-9*k)
            p.line(STEEL[4],9,y-4*k,15,y-1*k,22,y-4*k,w=2)
            p.line(WHITE,15,y,15,y-4*k)
        p.orb((VIOLET[0],VIOLET[1],ROSE[1],ROSE[2],ROSE[3],VIOLET[5]),15,16,8)
        p.line(VIOLET[4],10,21,13,23,17,23,20,21)
        p.line(ROSE[5],17,22,20,19)
    elif name=='focus_of_grounding':
        p.orb(JADE,15,14,8)
        for s in (-1,1):
            x=16 if s>0 else 15
            p.cord(COPPER,x+6*s,21,x+6*s,14,x+10*s,9,x+9*s,5)
            p.cord(COPPER,x+7*s,12,x+6*s,8,x+3*s,5,x+5*s,2,w=2)
        p.fill(STEEL[0],6,19,25,19,26,24,28,25,28,28,3,28,3,25,5,24)
        p.bar(STEEL[3],6,20,25,22)
        p.line(STEEL[5],8,20,16,20)
        p.bar(STEEL[2],4,25,27,27)
        p.line(STEEL[4],6,26,10,26,12,24,14,25,15,27,18,25,20,24,23,26,26,26)
    elif name=='focus_of_haste':
        wing(p,11,14,-1,STEEL)
        wing(p,20,14,1,STEEL)
        p.fill(GOLD[0],15,1,19,8,17,25,15,30,12,24,12,8)
        p.line(GOLD[4],15,3,15,28,w=2)
        p.fill(GOLD[0],15,6,23,12,23,19,15,26,8,20,8,12)
        p.line(GOLD[4],15,7,22,12,22,19,15,25,9,20,9,12,15,7)
        p.jewel(JADE,15,16,6,8)
        p.glint(JADE,14,13)
    elif name=='focus_of_reprieve':
        p.fill(VIOLET[0],9,5,22,5,22,11,17,16,22,21,22,26,9,26,9,21,14,16,9,11)
        for y,k in ((6,1),(25,-1)):
            p.fill(VIOLET[3],10,y,21,y,21,y+5*k,15,y+10*k,10,y+5*k)
            p.line(VIOLET[5],11,y+2*k,11,y+4*k,14,y+7*k)
            p.cord(STEEL,5,y-k,26,y-k,w=4)
            p.jewel(STEEL,15,y-k*2,4,3)
        for x in (6,25):
            p.cord(STEEL,x,7,x,24,w=2)
            p.dot(STEEL,x,16)
        p.fill(GOLD[3],11,11,20,11,15,15)
        p.line(GOLD[5],11,11,20,11)
        p.fill(GOLD[4],11,23,15,21,20,23)
        p.line(GOLD[4],15,15,15,22)
    elif name=='focus_of_resolve':
        p.fill(STEEL[0],15,1,28,6,27,18,23,25,16,30,8,25,4,18,3,6)
        p.fill(STEEL[3],15,2,27,7,26,18,22,24,16,29,9,24,5,18,4,7)
        p.line(STEEL[5],5,17,4,7,15,2,26,7)
        p.fill(WOOD[0],15,5,25,8,24,18,20,23,16,26,11,23,7,18,6,8)
        for i in range(12):
            a = i*pi/6
            p.line(GOLD[3],15,15,round(15+8*cos(a)),round(15+8*sin(a)),w=2)
            p.spot(GOLD[5],round(15+8*cos(a)),round(15+8*sin(a)))
        p.orb(GOLD,15,15,5)
        for x,y in ((5,8),(26,8),(15,3),(16,28)):
            p.dot(GOLD,x,y,1)
    elif name=='focus_of_the_deep_well':
        p.orb(STEEL,15,16,13)
        p.oval(EBONY[0],4,5,26,27)
        p.rim(STEEL[2],5,6,25,26)
        p.oval(BLUE[1],6,7,24,25)
        for x,y in ((15,4),(27,16),(15,28),(3,16)):
            p.dot(STEEL,x,y,3)
            p.line(STEEL[5],x-2,y,x-1,y-2,x+1,y-2,x+2,y)
        vortex(p,15,16,BLUE)
        p.line(ICE[3],7,15,8,11,12,8)
        p.line(ICE[3],24,15,23,20,19,24)
        p.line(ICE[5],13,16,13,15,16,12,19,12)
    elif name=='focus_of_thrift':
        p.orb(GOLD,15,16,14)
        p.oval(GOLD[1],4,5,26,27)
        p.oval(GOLD[2],5,6,25,26)
        p.rim(GOLD[5],3,4,27,28)
        for s in (-1,1):
            p.line(GOLD[0],15,25,15+6*s,21,15+9*s,15,15+8*s,10,w=2)
            p.line(GOLD[4],15,25,15+6*s,21,15+9*s,15,15+8*s,10)
            for a,y in ((2,22),(6,18),(7,13)):
                p.fill(GOLD[4],15+a*s,y+1,15+(a-2)*s,y-3,15+(a+1)*s,y-1)
                p.line(GOLD[5],15+a*s,y,15+(a-2)*s,y-3)
        p.jewel(JADE,15,15,5,6)
        p.line(GOLD[5],13,10,16,7)
    elif name=='leyline_sigil':
        p.orb(GOLD,15,15,12)
        p.oval(AZURE[1],5,5,25,25)
        p.rim(AZURE[3],6,6,24,24)
        for i in range(8):
            a = i*pi/4
            r = 12 if i%2 else 14
            x,y=round(15+r*cos(a)),round(15+r*sin(a))
            p.line(GOLD[0],15,15,x,y,w=4)
            p.line(GOLD[4],15,15,x,y,w=2)
            p.line(GOLD[5],15,15,x,y)
        p.jewel(AZURE,15,15,9,10)
        p.line(AZURE[5],15,7,15,23)
        p.line(AZURE[4],8,15,23,15)
        p.glint(AZURE,13,12)
    elif name=='stormglass_relic':
        p.orb(STEEL,16,18,12)
        p.oval(BLUE[1],6,8,26,28)
        p.oval(BLUE[2],7,9,25,27)
        p.fill(ICE[2],7,19,12,21,17,20,25,16,24,22,19,26,13,26,8,23)
        p.line(ICE[4],8,19,12,21,18,19,25,15)
        p.bar(STEEL[0],10,5,21,10)
        p.bar(STEEL[2],11,6,20,10)
        p.cord(STEEL,10,6,21,6)
        p.bar(WOOD[0],11,1,20,6)
        p.bar(WOOD[2],12,2,19,5)
        p.line(BONE[4],12,2,19,2)
        p.oval(ICE[5],9,12,12,15)
        p.fill(ICE[4],20,10,18,16,22,16,12,26,14,20,10,20)
        p.fill(WHITE,20,10,17,17,21,17,13,25,16,19,12,19)
        p.line(STEEL[4],5,22,9,27,17,28,22,27,27,22,w=2)
        p.line(STEEL[5],9,26,14,27,20,27)
    elif name=='rootbound_relic':
        p.orb(MOSS,16,14,12)
        p.oval(MOSS[1],5,5,26,25)
        for x,y in ((8,10),(23,10),(6,19),(23,19),(15,8)):
            mint(p,x,y)
        for s in (-1,1):
            for a in (3,8):
                x=16+s*a
                p.cord(WOOD,x,16,x-s,22,x+2*s,25,x+s,28,w=2)
        p.cord(WOOD,3,26,4,21,13,16,23,17,27,14,27,8,23,5,w=2)
        p.cord(WOOD,5,8,11,6,19,12,19,19,12,24,9,29,w=2)
        p.fill(MOSS[0],4,11,11,9,13,2,18,2,20,8,26,9,25,15,20,17,19,23,
               15,20,9,23,8,16,3,14)
        for pts in ((15,1,19,5,18,11,15,13,11,10,11,5),
                    (3,10,8,7,13,9,15,13,10,16,6,15),
                    (9,23,7,18,12,13,15,12,16,19),
                    (22,23,15,18,15,12,20,13,24,18),
                    (27,10,24,15,20,16,15,13,18,9,23,7)):
            p.pen.polygon(pts,BONE[4],BONE[0])
            p.line(BONE[5],*pts[:4])
        p.line(BONE[3],15,5,15,10)
        p.line(BONE[3],5,11,12,13)
        p.line(BONE[3],18,13,25,11)
        p.line(BONE[3],10,20,14,16)
        p.line(BONE[3],20,20,17,16)
        p.dot(GOLD,15,13,4)
        p.jewel(JADE,15,13,3,3)


def rose(p,x,y,r,metal):
    for i in range(8):
        a=i*pi/4
        radius = (r*2//3 if i%2 else r)
        u,v=round(x+radius*cos(a)),round(y+radius*sin(a))
        left=(round(x+2*cos(a+1.57)),round(y+2*sin(a+1.57)))
        right=(round(x-2*cos(a+1.57)),round(y-2*sin(a+1.57)))
        p.fill(metal[2],(u,v),left,right)
        p.fill(metal[3],(u,v),left,(x,y))


def dial(p, name):
    if name=='astrolabe_dial':
        p.orb(GOLD,15,15,13)
        p.oval(VIOLET[0],4,4,26,26)
        p.oval(VIOLET[1],6,6,23,24)
        p.rim(GOLD[2],7,4,24,26)
        p.rim(GOLD[1],3,11,28,21)
        p.line(GOLD[0],3,27,9,24,22,12,26,4,w=3)
        p.line(GOLD[4],3,27,9,24,22,12,26,4,w=2)
        p.line(GOLD[5],2,18,15,18,29,14)
        for x,y in ((3,27),(26,4),(3,18),(28,14),(15,3)):
            p.dot(GOLD,x,y,2)
        p.glint(GOLD,15,13,3)
        p.glint(VIOLET,9,9,1)
        p.spot(WHITE,21,9,19,22,13,11,8,16,14,6,24,17)
        p.cord(GOLD,11,28,19,28,w=2)
        return
    fire = name=='cooled_kiln_compass'
    bell = name=='quiet_bell_compass'
    high = name=='high_meridian_compass'
    rim = COPPER if fire else AZURE if bell else STEEL if high else GOLD
    mat = FLAME if fire else AZURE if bell else BLUE
    needle = AZURE
    if bell:
        rim = ((10,30,35),(24,69,65),(48,100,83),(76,131,102),(150,194,136),(230,244,191))
    if fire:
        p.fill(EBONY[0],3,10,10,3,21,3,28,10,28,23,21,30,10,30,3,23)
        p.fill(EBONY[3],4,10,10,4,21,4,27,10,27,22,21,29,10,29,4,23)
        for line in ((4,10,10,4),(21,4,27,10),(4,23,10,29),(21,29,27,23)):
            p.cord(COPPER,*line,w=3)
            for a,b in zip(line[::2],line[1::2]):
                p.spot(BONE[4],a,b)
    else:
        p.rim(rim[0],10,1,21,9,w=3)
        p.rim(GOLD[4],11,2,20,8)
        p.orb(rim,15,17,13 if not high else 11)
        p.rim(rim[5],4,6,26,28)
    p.oval(rim[0],5,7,25,27)
    p.oval(mat[0],6,8,24,26)
    p.oval(mat[1],8,10,22,24)
    p.rim(GOLD[2] if not bell else rim[4],5,7,25,27)
    for i in range(12):
        a=pi*i/6
        p.spot(rim[4],round(15+9*cos(a)),round(17+9*sin(a)))
    rose(p,15,17,8,rim if bell else GOLD)
    if high:
        wing(p,10,21,-1,STEEL)
        wing(p,21,21,1,STEEL)
        p.jewel(GOLD,15,5,4,4)
        p.jewel(GOLD,15,28,3,3)
    if bell:
        p.fill(AZURE[0],4,20,8,22,16,25,24,22,27,20,30,28,1,28)
        p.line(rim[2],2,27,5,23,8,22,16,26,23,22,26,23,29,27,w=3)
        p.line(rim[5],3,26,6,23,9,23,16,26,23,22,26,23,28,26)
        p.line(GOLD[4],2,28,29,28)
        p.line(GOLD[3],14,30,18,30)
    if name=='sanctum_wayfinder':
        p.fill(INK,15,6,19,17,15,28,11,17)
        p.fill(ICE[4],12,16,15,8,18,16)
        p.line(ICE[5],15,8,15,16)
        p.fill(RED[3],12,18,15,26,18,18)
        p.line(RED[5],14,18,15,25)
        p.dot(GOLD,15,17)
        return
    if fire:
        p.fill(INK,5,7,18,14,25,27,12,20)
        p.fill(GOLD[4],7,9,17,15,13,19)
        p.line(WHITE,7,9,16,15)
        p.fill(FLAME[3],14,19,18,16,23,25)
        p.line(FLAME[5],18,17,23,25)
        p.dot(GOLD,15,17)
        return
    p.fill(INK,5,27,12,14,25,7,18,20)
    p.fill(needle[3],15,19,12,16,23,9,17,19)
    p.line(needle[4],15,17,22,10,w=2)
    p.line(needle[5],13,16,23,9)
    p.fill(ICE[5],7,25,13,16,17,19)
    p.line(AZURE[4],7,25,17,19)
    p.dot(GOLD,15,17)

def seal(p,name,mat):
    for s in (-1,1):
        def hem(*coords):
            return tuple(15+s*v if i%2==0 else v for i,v in enumerate(coords))
        p.fill(mat[0],*hem(1,16,10,17,14,29,8,27,5,30))
        p.fill(GOLD[4],*hem(2,18,10,18,13,28,8,26,6,29))
        p.fill(mat[2],*hem(3,18,9,18,12,26,8,24,6,27))
        p.line(mat[3],*hem(7,21,8,24))
    for i in range(10):
        a=i*pi/5
        x=round(15+9*cos(a))
        y=round(13+9*sin(a))
        p.oval(mat[1],x-4,y-3,x+4,y+3)
        p.oval(mat[3],x-3,y-3,x+3,y+2)
    p.oval(mat[0],4,2,26,24)
    p.oval(mat[2],5,3,25,23)
    p.oval(mat[1],6,4,24,22)
    p.rim(mat[4],5,3,25,23)
    p.line(mat[5],5,9,9,5,15,3)
    p.line(mat[4],16,24,21,23,26,18)
    p.spot(WHITE,7,7,8,7,11,4)
    if name=='crucible_seal':
        p.fill(GOLD[3],14,20,9,16,9,13,12,9,12,13,15,10,17,6,
               18,9,16,15,20,11,21,16,17,20,18,15)
        p.line(GOLD[5],11,16,15,12,17,7)
        p.line(GOLD[4],17,19,20,15)
        p.line(GOLD[5],17,18,20,14)
        p.line(mat[1],14,19,14,17,16,15)
    elif name=='eclipse_seal':
        p.orb(GOLD,15,13,6)
        p.oval(mat[1],13,8,21,17)
        p.line(GOLD[5],11,15,11,11,14,8,17,8)
        for x,y in ((15,6),(15,20),(8,13),(22,13),(10,8),(20,18),(10,18),(20,8)):
            p.spot(GOLD[4],x,y)
    else:
        p.jewel(GOLD,15,13,7,8)
        p.jewel(AZURE,15,13,3,4)
        p.spot(WHITE,15,12)


def relic(p,name):
    if name=='astral_lens':
        p.orb(GOLD,15,16,13)
        p.orb(VIOLET,15,16,11)
        p.oval(VIOLET[0],6,8,24,26)
        p.fill(VIOLET[2],6,15,9,10,14,7,20,7,18,11,10,18)
        p.line(VIOLET[4],8,13,11,10,16,8,w=2)
        p.line(VIOLET[5],9,13,12,10)
        p.line(VIOLET[3],16,25,20,24,24,20,w=2)
        for x,y in ((15,3),(2,16),(28,16),(15,28)):
            p.jewel(GOLD,x,y,3,3)
        p.glint(VIOLET,18,15,4)
        p.glint(ICE,10,20,1)
        p.spot(VIOLET[4],14,22,20,19,23,14,8,17,12,14,17,10)
    elif name=='ritual_tablet':
        p.fill(EBONY[0],4,29,6,11,18,1,24,4,27,29)
        p.fill(EBONY[3],5,28,7,11,18,2,23,5,26,28)
        p.fill(EBONY[2],10,23,12,10,18,4,22,7,24,22,14,27)
        p.line(EBONY[4],6,21,12,10,18,3,23,6)
        p.line(EBONY[5],8,11,16,4)
        p.line(EBONY[4],11,26,15,28,25,21)
        for points in ((17,6,16,23),(13,11,20,15),(20,10,13,17,20,22),(16,6,19,9),(13,22,20,16)):
            p.line(VIOLET[2],*points,w=3)
            p.line(VIOLET[5],*points)
        p.glint(VIOLET,16,14)


def draw(name,phase):
    p = Tile()
    if name in CORDS:
        links(p,name)
        p.shimmer(phase,15,24,AZURE)
    elif name=='knot':
        tassel(p)
        p.shimmer(phase,15,11,ROSE)
    elif name in FOCUSES:
        focus(p,name)
        p.shimmer(phase,15,16,ROSE)
    elif name in COMPASSES:
        dial(p,name)
    elif name in SEALS:
        seal(p,name,SEALS[name])
    else:
        relic(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
