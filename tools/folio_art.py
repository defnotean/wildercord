"""The library: paired school insignia, books, loose pages and teaching scrolls."""
from math import sin, cos, pi
from pixel_tools import (
    Tile, WHITE, INK, CLEAR, WOOD, MOSS, AZURE, VIOLET, RED, ROSE, STEEL, BONE,
    GOLD, ICE, BLUE, JADE, EBONY, FLAME, COPPER,
)
from plate_armor import NAVY, PEARL, ASH, ROCK, OLIVE, moss, blaze
from provision_art import cap, morsel, TAN
from staff_art import mint

NAMES=set((
    'keeper_testament last_oath nursery_journal reed_roof_notes '
    'sporeback_journal tideward_notes three_bows tome_of_the_fifth_page '
    'air_step_lesson battlefield_broken_line battlefield_last_shelter battlefield_returned_step '
    'breathmark_air breathmark_roots cinder_lunge_lesson drainhouse_alcove '
    'drainhouse_garden drainhouse_threshold ember_riposte_lesson excise_lesson '
    'gale_shove_lesson plunge_lesson reed_slip_lesson relay_lesson '
    'reweave_lesson spell_cut_lesson stone_break_lesson stone_hinge_lesson '
    'wall_turn_lesson ridgeback_deed sacred_pig_map sacred_pig_left_nipple '
    'spell_scroll torn_page'
).split())

COVERS = {'ember':RED,'gale':JADE,'stone':ROCK,'rime':BLUE,
          'thunder':NAVY,'verdant':MOSS,'hollow':EBONY,'starlit':NAVY,
          'hourglass':WOOD,'crimson':RED,'tide':AZURE,'iron':STEEL,
          'dune':COPPER,'echo':AZURE,'dawn':BONE,'venom':MOSS,'unknown':EBONY}

BOOKS={'keeper_testament':NAVY,'last_oath':EBONY,'nursery_journal':OLIVE,'reed_roof_notes':WOOD,
       'sporeback_journal':PEARL,'tideward_notes':BLUE,'three_bows':RED,'tome_of_the_fifth_page':VIOLET}

PAPERS={'air_step_lesson':ICE,'battlefield_broken_line':RED,'battlefield_last_shelter':OLIVE,
        'battlefield_returned_step':BLUE,'breathmark_air':STEEL,'breathmark_roots':WOOD,
        'cinder_lunge_lesson':COPPER,'drainhouse_alcove':AZURE,'drainhouse_garden':JADE,
        'drainhouse_threshold':STEEL,'ember_riposte_lesson':ASH,'excise_lesson':VIOLET,
        'gale_shove_lesson':JADE,'plunge_lesson':NAVY,'reed_slip_lesson':OLIVE,
        'relay_lesson':GOLD,'reweave_lesson':VIOLET,'spell_cut_lesson':VIOLET,
        'stone_break_lesson':ROCK,'stone_hinge_lesson':WOOD,'wall_turn_lesson':ICE}


def cover(p,mat,trim,tab=True):
    p.fill(mat[0],2,7,6,3,24,2,29,6,29,27,25,29,5,29,2,25)
    p.bar(mat[1],4,6,27,27)
    p.bar(BONE[2],7,21,26,27)
    p.line(BONE[4],7,26,26,26,w=2)
    p.line(BONE[5],14,25,21,25)
    p.bar(mat[0],4,3,28,24)
    p.bar(mat[2],5,4,27,23)
    p.fill(mat[3],6,4,24,4,8,22,5,21)
    p.line(mat[4],6,4,23,4)
    p.line(mat[1],9,4,9,23)
    p.line(mat[3],7,22,26,22)
    p.cord(mat,5,5,5,24)
    for y in (5,11,18,23):
        p.line(trim[0],2,y+1,5,y,9,y,w=3)
        p.line(trim[3],2,y,5,y-1,9,y-1,w=2)
        p.spot(trim[5],4,y-1,5,y-1)
    for y,k in ((3,1),(24,-1)):
        p.fill(trim[1],21,y,28,y,28,y+7*k)
        p.fill(trim[3],21,y,27,y,27,y+5*k)
        p.line(trim[5],22,y,27,y)
        p.spot(trim[5],25,y+2*k)
    if tab:
        p.fill(mat[0],8,24,13,24,13,31,10,29,8,30)
        p.fill(mat[3],9,24,12,24,12,29,10,28,9,29)
        p.bar(trim[0],25,11,30,16)
        p.bar(trim[3],26,12,30,15)
        p.dot(trim,26,13,2)


def parchment(p,mat):
    p.fill(BONE[1],3,8,9,2,28,2,28,5,26,8,27,12,25,14,27,18,25,26,18,28,
           15,26,12,28,2,29,4,23,2,20,4,16,2,12,4,11)
    p.fill(BONE[3],4,8,10,3,27,3,25,8,26,12,23,14,26,18,24,25,19,27,
           15,25,12,27,3,28,5,23,3,20,6,16,3,12,5,11)
    p.fill(BONE[4],7,6,17,4,25,5,23,8,25,12,22,14,23,23,16,24,12,26,
           5,26,7,23,6,19,8,16,5,12)
    p.fill(BONE[1],3,9,10,2,9,10)
    p.fill(BONE[5],4,8,10,3,8,8)
    p.line(BONE[5],6,21,11,17,12,17)
    p.spot(BONE[2],24,6,23,7,24,7,8,23,7,24)
    if mat:
        p.orb(mat,23,24,5)
        p.rim(mat[2],20,21,26,27)
        p.line(mat[4],20,24,22,21,24,21)


def insignia(p,name):
    f,l=p.fill,p.line
    if name=='ember':
        f(FLAME[2],16,21,10,17,11,11,13,13,16,6,18,11,19,14,21,10,23,16,20,20)
        f(FLAME[4],16,20,12,16,14,14,15,16,17,10,21,17,19,20)
        l(GOLD[5],15,19,17,15,18,19,w=2)
    elif name=='gale':
        f(STEEL[1],10,20,10,15,14,9,23,6,21,13,18,14,18,16)
        f(STEEL[4],11,19,12,13,16,9,22,7,19,12,15,14)
        l(STEEL[5],11,17,16,10,21,7,w=2)
        l(EBONY[1],9,21,21,9)
    elif name in ('stone','stone_break_lesson'):
        for x,y in ((17,10),(13,16),(20,16)):
            morsel(p,ROCK,x,y,4)
        if name=='stone_break_lesson':
            l(RED[2],22,8,15,15,18,16,11,22,w=2)
            l(FLAME[4],20,10,15,15,18,16,11,22)
    elif name=='rime':
        for mat,w in ((BLUE[2],3),(ICE[5],1)):
            for pts in ((16,6,16,21),(10,10,22,17),(10,17,22,10),
                        (13,7,16,10,19,7),(13,20,16,17,19,20)):
                l(mat,*pts,w=w)
        p.glint(ICE,16,13,2)
    elif name=='thunder':
        f(GOLD[1],17,6,24,6,18,12,23,12,11,22,15,15,10,15)
        f(GOLD[4],17,7,22,7,16,13,21,13,13,20,16,14,12,14)
        l(GOLD[5],12,14,17,7,21,7)
    elif name=='verdant':
        f(MOSS[0],10,18,12,11,22,6,22,14,17,19)
        f(MOSS[3],11,16,13,11,21,7,21,13,17,18)
        l(MOSS[4],12,14,16,10,20,8)
        l(MOSS[1],9,21,21,8,w=2)
        l(MOSS[5],13,15,19,9)
    elif name=='hollow':
        f(VIOLET[1],11,19,13,10,23,6,20,14)
        f(VIOLET[3],11,18,14,10,22,7,18,13)
        l(VIOLET[5],13,13,15,10,22,7)
        l(VIOLET[2],17,19,21,16,w=2)
        p.jewel(VIOLET,11,21,2,2)
    elif name=='starlit':
        f(GOLD[2],9,14,14,12,16,6,18,12,24,14,18,16,16,21,14,16)
        l(GOLD[3],11,9,21,19)
        l(GOLD[3],21,9,11,19)
        p.glint(GOLD,16,14,6)
    elif name=='hourglass':
        f(STEEL[2],10,7,22,7,17,14,22,20,10,20,15,14)
        f(BONE[4],12,9,20,9,16,14)
        f(GOLD[4],13,11,19,11,16,14)
        f(GOLD[3],12,19,16,15,20,19)
        p.cord(GOLD,11,7,21,7,w=1)
        p.cord(GOLD,11,20,21,20,w=1)
    elif name=='crimson':
        f(RED[0],16,5,22,15,21,19,18,21,14,21,10,17,11,13)
        f(RED[2],16,7,21,15,18,19,14,19,11,16)
        f(RED[3],16,8,19,13,16,18,12,16)
        l(ROSE[5],13,15,15,11)
    elif name=='tide':
        f(AZURE[1],8,20,10,14,14,8,20,7,23,10,22,13,18,11,16,14,18,17,24,19)
        f(AZURE[3],9,19,13,11,17,8,22,11,16,11,14,15,17,18)
        l(ICE[5],11,15,14,10,18,8,22,11,w=2)
        l(AZURE[4],13,13,12,17,16,19,21,19)
    elif name=='iron':
        l(WOOD[1],10,21,15,16,w=3)
        f(STEEL[1],13,15,20,6,23,6,22,10,16,18)
        l(STEEL[5],13,15,21,7,w=2)
        p.cord(GOLD,10,13,18,19,w=1)
    elif name in ('dune','dawn'):
        p.orb(GOLD,16,14,5)
        if name=='dune':
            f(GOLD[1],7,20,14,13,22,16,26,20)
            f(GOLD[3],8,19,14,14,19,17)
            l(GOLD[5],9,18,14,14,23,17)
            l(GOLD[2],10,20,19,17,24,19,w=2)
        else:
            for i in range(5):
                a=(i+1)*pi/6
                l(GOLD[3],round(16+6*cos(a)),round(15-6*sin(a)),round(16+9*cos(a)),round(15-9*sin(a)))
            p.bar(BONE[4],10,16,22,20)
            l(GOLD[2],8,16,23,16,w=2)
    elif name=='echo':
        l(STEEL[0],12,7,12,13,16,16,20,13,20,7,w=4)
        l(STEEL[5],12,7,12,13,16,16,20,13,20,7,w=2)
        p.cord(STEEL,16,15,16,20,w=2)
    elif name=='venom':
        f(MOSS[0],11,21,10,15,14,9,20,7,23,10,21,15,15,15)
        f(BONE[3],11,20,12,13,16,9,21,8,21,13,15,14)
        l(BONE[5],11,18,14,12,19,9,w=2)
        l(MOSS[4],17,15,20,13,20,18)
    elif name=='unknown':
        p.orb(STEEL,16,14,7)
        l(EBONY[0],13,12,15,10,18,10,19,13,16,15,16,16,w=2)
        p.spot(INK,16,18,17,18)


def school(name,page):
    p=Tile()
    mat=COVERS[name]
    if page:
        parchment(p,mat)
    else:
        cover(p,mat,GOLD if name!='unknown' else STEEL)
    stamp=Tile()
    insignia(stamp,name)
    mark=stamp.finish()
    p.image.paste(mark,(0,0),mark)
    return p.finish()


def roll(p,name):
    mat = {'intent':GOLD,'release':AZURE,'stroke':RED,'unknown':STEEL,'spell_scroll':VIOLET}[name]
    p.fill(BONE[0],2,19,19,2,25,2,29,6,29,12,11,29,5,28,2,24)
    p.fill(BONE[3],3,19,20,3,25,3,28,7,28,12,11,28,6,26)
    p.fill(BONE[4],4,20,20,3,24,4,26,7,9,24)
    p.line(BONE[5],5,20,21,4,w=2)
    p.orb(TAN,8,23,6)
    p.rim(BONE[4],3,18,12,28)
    p.line(WOOD[0],5,24,5,21,9,21,10,25,8,26)
    p.fill(mat[0],10,12,20,11,25,27,21,26,18,30,16,20)
    p.line(mat[3],16,15,19,27,21,23,24,25,w=2)
    p.orb(mat,17,15,6)
    p.rim(mat[1],13,11,21,19)
    if name=='intent':
        p.glint(GOLD,17,15,4)
    elif name=='release':
        for a,b in ((14,12),(20,12)):
            p.line(AZURE[5],a,b,34-a,30-b)
        p.glint(AZURE,17,15,4)
    elif name=='stroke':
        p.line(RED[5],14,17,18,12)
        p.line(RED[4],16,18,20,13)
    elif name=='spell_scroll':
        p.rim(GOLD[3],11,9,23,21)
        p.jewel(VIOLET,17,15,5,5)


def lore(p,name,t):
    mat = BOOKS[name]
    cover(p,mat,GOLD if name not in ('last_oath','sporeback_journal') else mat,False)
    if name=='keeper_testament':
        for x in range(4,28,4):
            p.rim(GOLD[3],x-2,17-x//5,x+3,21-x//5)
        for x,y in ((15,11),(19,8),(22,12)):
            p.rim(GOLD[0],x-4,y-4,x+4,y+4,w=3)
            p.rim(GOLD[4],x-3,y-3,x+3,y+3,w=2)
        p.cord(GOLD,19,12,13,24,w=2)
        p.line(GOLD[4],15,21,18,22,w=2)
    elif name=='last_oath':
        p.fill(CLEAR,9,1,25,1,14,5,11,3)
        p.line(INK,27,5,22,9,15,10,14,15)
        p.cord(STEEL,14,18,20,11,w=4)
        p.line(INK,10,16,16,20,w=2)
        p.line(STEEL[5],10,23,13,20,w=3)
        p.cord(WOOD,20,11,24,6,w=2)
        p.cord(STEEL,15,8,24,14,w=2)
        p.fill(RED[1],15,30,18,21,29,14,24,21,20,29,21,24)
        p.line(RED[4],16,28,19,21,29,15,w=2)
    elif name=='nursery_journal':
        p.oval(WOOD[0],10,12,26,22)
        p.oval(BONE[4],14,9,21,18)
        p.line(WHITE,15,14,17,10,19,10)
        p.line(TAN[3],10,14,16,18,22,17,26,14,w=2)
        p.line(TAN[2],12,19,18,20,24,18)
        p.spot(OLIVE[4],17,6,20,9,14,7)
    elif name=='reed_roof_notes':
        p.cord(MOSS,3,13,15,3,28,13,w=4)
        p.line(MOSS[4],4,12,15,2,23,8)
        p.line(GOLD[4],11,21,22,10,w=2)
        for x in (13,16,19):
            p.line(GOLD[4],x-2,27-x,x,32-x,x+5,32-x,w=2)
            p.spot(WHITE,x-2,28-x)
    elif name=='sporeback_journal':
        for x,y in ((12,6),(19,7),(23,18),(12,20)):
            p.oval(VIOLET[1],x-2,y-2,x+2,y+2)
        cap(p,RED,17,14)
        p.bar(PEARL[2],23,16,29,20)
        p.dot(GOLD,24,18)
    elif name=='tideward_notes':
        p.rim(GOLD[0],9,6,25,22,w=4)
        p.rim(GOLD[3],10,7,24,21,w=2)
        for i in range(8):
            a=pi*i/4
            p.line(GOLD[4],17,14,17+round(9*cos(a)),14+round(9*sin(a)),w=2)
        p.dot(GOLD,17,14,3)
    elif name=='three_bows':
        p.fill(BONE[4],9,4,21,1,21,4,26,2,26,4)
        for y in (8,14,20):
            for x in (15,21):
                p.rim(GOLD[3],x-3,y-2,x+3,y+2,w=2)
            p.dot(GOLD,18,y)
            p.line(GOLD[5],13,y-1,17,y-2)
    elif name=='tome_of_the_fifth_page':
        p.oval(NAVY[0],9,5,26,22)
        p.rim(AZURE[3],10,6,25,21)
        p.line(ICE[3],17,5,22,20,10,11,25,11,13,20,17,5,w=2)
        p.line(ICE[5],17,5,22,20,10,11,25,11,13,20,17,5)
        p.glint(ICE,17,13,1)
        p.shimmer(t,17,13,AZURE,12)


def lesson(p,name):
    mat=PAPERS[name]
    if name.startswith('drainhouse_'):
        p.fill(mat[0],3,7,8,2,23,2,28,7,28,25,24,29,5,29,2,24)
        p.fill(mat[2],4,8,10,3,22,3,26,8,26,24,23,27,4,25)
        p.line(mat[4],5,17,5,8,10,4,21,4)
        p.line(mat[1],25,8,20,9,17,6)
    elif name.startswith('breathmark_'):
        p.bar(WOOD[0],2,2,29,29)
        p.bar(BONE[5] if mat==STEEL else mat[2],4,4,27,27)
        trim = GOLD if mat==STEEL else COPPER
        for x in (5,26):
            for y in (5,26):
                p.bar(trim[2],x-3,y-3,x+3,y+3)
                p.dot(trim,x,y,2)
    elif name.startswith('battlefield_'):
        p.fill(mat[0],2,2,12,5,25,2,29,5,26,13,29,21,25,28,21,26,15,29,9,26,3,29,4,19,2,16,5,11)
        p.fill(mat[2],4,4,15,6,24,3,28,6,25,14,27,21,24,26,20,24,14,27,9,25,4,27,6,19,4,16,7,12)
        p.line(mat[3],5,6,15,7,23,5)
    else:
        trim = GOLD if name in ('air_step_lesson','ember_riposte_lesson') else mat
        p.fill(mat[0],3,4,28,4,26,14,28,26,3,26,5,15)
        p.fill(mat[2],5,5,26,6,25,14,26,25,5,24,7,15)
        p.line(mat[3],6,14,9,8,24,8,w=2)
        for y in (5,26):
            p.cord(mat,4,y,27,y,w=4)
            for x in (4,27):
                p.dot(trim,x,y,3)
                p.spot(trim[0],x,y)
    if name=='air_step_lesson':
        p.fill(ICE[0],6,21,9,17,12,17,15,12,24,8,21,14,23,14,18,18,15,22)
        p.fill(WHITE,7,20,10,18,13,19,16,13,23,9,19,15,15,17,14,21)
        p.line(STEEL[3],8,21,15,21,20,15)
    elif name=='battlefield_broken_line':
        p.line(CLEAR,16,3,18,12,14,16,17,22,15,30,w=2)
        p.line(GOLD[3],5,20,12,17,w=5)
        p.line(GOLD[5],5,18,12,15)
        p.line(GOLD[3],19,16,26,13,w=5)
        p.line(GOLD[5],19,14,26,11)
    elif name=='battlefield_last_shelter':
        p.fill(GOLD[1],6,11,16,7,25,11,23,19,16,25,8,19)
        p.fill(GOLD[3],7,12,16,8,24,12,22,18,16,23,9,18)
        p.fill(GOLD[4],8,12,15,9,15,22,10,18)
        p.line(GOLD[5],8,14,8,11,16,8,24,11)
        moss(p,6,5)
        moss(p,8,23)
    elif name=='battlefield_returned_step':
        p.line(BONE[5],13,13,21,13,24,17,22,21,15,21,w=4)
        p.fill(WHITE,6,13,14,7,14,19)
    elif name=='breathmark_air' or name=='gale_shove_lesson':
        mat=JADE if name.startswith('breath') else ICE
        p.line(mat[3],6,16,10,13,21,16,24,11,21,8,18,10,w=3)
        p.line(mat[4],6,16,10,13,21,16,24,11,21,8,18,10)
        p.line(mat[4],22,20,12,18,9,21,13,23,w=2)
        if name.startswith('gale'):
            p.fill(WHITE,19,12,26,16,19,20)
    elif name=='breathmark_roots':
        p.line(GOLD[4],15,5,15,15,10,18,8,24,w=3)
        p.line(GOLD[3],15,15,20,18,23,23,w=2)
        p.line(GOLD[5],15,15,15,24,19,21)
        p.line(GOLD[4],15,12,9,12,6,16)
        p.line(GOLD[4],15,13,21,11,25,16)
    elif name=='cinder_lunge_lesson':
        p.fill(FLAME[3],6,22,10,13,12,16,16,9,18,13,25,8,22,17,13,21)
        p.line(GOLD[5],9,22,23,10,w=2)
        p.fill(GOLD[4],14,13,23,10,18,18)
    elif name=='drainhouse_alcove':
        p.bar(GOLD[1],10,11,21,23)
        p.bar(GOLD[4],12,14,19,21)
        p.line(GOLD[1],15,11,15,23)
        p.glint(GOLD,15,17)
        p.cord(GOLD,10,12,16,7,21,12,w=2)
    elif name=='drainhouse_garden':
        p.oval(WOOD[1],7,19,23,25)
        p.line(MOSS[0],15,22,15,14,w=2)
        p.fill(MOSS[4],15,15,9,13,6,8,11,8,16,13,19,8,26,7,23,13)
        p.line(MOSS[1],15,15,22,10)
    elif name=='drainhouse_threshold':
        p.oval(NAVY[1],7,6,23,23)
        p.oval(BONE[4],11,10,19,20)
        p.bar(BONE[4],11,14,19,23)
        p.line(WHITE,12,15,12,20)
        for x in (8,23):
            for y in (12,17,22):
                p.bar(STEEL[4],x-2,y-2,x+1,y+1)
        p.cord(STEEL,6,25,25,25)
    elif name=='ember_riposte_lesson':
        p.fill(FLAME[2],6,21,11,18,14,13,15,17,19,12,16,8,22,10,24,15,20,20)
        p.line(FLAME[4],6,21,15,20,21,16,22,12,18,9,w=2)
    elif name=='excise_lesson':
        p.line(STEEL[5],8,9,20,19,w=3)
        p.line(STEEL[4],8,22,20,12,w=3)
        for y in (11,20):
            p.rim(STEEL[5],17,y-3,24,y+3,w=2)
        p.dot(STEEL,15,16)
    elif name=='plunge_lesson':
        p.line(ICE[5],15,8,15,18,w=3)
        p.line(WHITE,15,8,15,18)
        p.fill(ICE[5],10,16,20,16,15,22)
        p.line(ICE[3],9,12,9,17)
        p.line(ICE[3],21,10,21,15)
        p.line(WHITE,9,20,12,23,19,23,23,19)
    elif name=='reed_slip_lesson':
        for x in (9,22):
            p.line(BONE[4],31-x,22,x,10,w=2)
            p.oval(BONE[5],x-2,9,x+2,13)
    elif name=='relay_lesson':
        for x,y in ((12,18),(20,12)):
            p.rim(GOLD[0],x-6,y-4,x+6,y+4,w=4)
            p.rim(GOLD[4],x-5,y-3,x+5,y+3,w=2)
        p.cord(GOLD,12,18,20,12,w=2)
    elif name=='reweave_lesson':
        p.rim(ROSE[4],6,11,25,20,w=2)
        p.line(STEEL[5],10,23,20,10,w=2)
        p.rim(WHITE,18,8,22,12)
    elif name=='spell_cut_lesson':
        p.rim(GOLD[4],8,10,23,23,w=3)
        p.bar(mat[2],12,9,19,12)
        p.line(STEEL[4],15,12,15,19,w=3)
        p.line(GOLD[3],10,12,20,12,w=2)
        p.line(GOLD[5],15,8,15,12,w=2)
    elif name=='stone_break_lesson':
        insignia(p,name)
    elif name=='stone_hinge_lesson':
        p.bar(WOOD[0],6,9,25,22)
        p.bar(COPPER[3],7,10,24,21)
        p.cord(STEEL,15,10,15,21)
        for x in (10,21):
            for y in (13,18):
                p.dot(STEEL,x,y)
    elif name=='wall_turn_lesson':
        for y in (10,15,20):
            p.bar(STEEL[1],20,y-2,26,y+2)
            p.bar(STEEL[4],21,y-2,25,y+1)
        p.line(WOOD[0],7,13,15,21,22,14,w=4)
        p.line(GOLD[4],7,13,15,21,22,14,w=2)
        p.fill(GOLD[4],6,11,13,12,7,17)


def prize(p,name):
    if name=='ridgeback_deed':
        parchment(p,None)
        p.fill(RED[1],10,16,21,16,23,30,16,26,10,29)
        p.orb(RED,16,15,9)
        p.rim(RED[2],10,9,22,21)
        for x,s in ((15,-1),(17,1)):
            p.line(BONE[5],x,19,x+s*4,13,x+s*4,11)
            p.line(BONE[4],x+s*2,16,x+s*2,13)
    elif name=='sacred_pig_map':
        p.fill(OLIVE[0],2,4,11,2,20,5,28,3,30,27,20,29,11,26,2,29)
        p.fill(OLIVE[3],3,5,11,3,20,6,27,4,29,26,20,28,11,25,3,28)
        p.fill(BONE[4],5,6,11,4,20,7,26,5,27,24,20,27,11,24,5,26)
        p.fill(BONE[3],11,4,20,7,20,27,11,24)
        p.line(RED[2],18,8,24,14,w=2)
        p.line(RED[2],24,8,18,14,w=2)
        p.line(RED[3],10,21,8,17,11,15,16,15)
        p.fill(MOSS[2],4,12,7,7,11,12)
        p.bar(ROSE[4],14,19,24,23)
        p.bar(ROSE[4],13,18,17,22)
        p.spot(INK,14,19,16,24,22,24)
    elif name=='sacred_pig_left_nipple':
        for x in (6,24):
            p.orb(ROSE,x,11,4)
        p.orb(ROSE,15,18,12)
        p.oval(ROSE[4],5,9,25,27)
        p.oval(ROSE[2],12,12,19,16)
        p.oval(ROSE[1],10,16,21,27)
        p.oval(RED[4],11,17,20,26)
        p.line(BONE[4],12,21,14,18,17,18)
        p.line(INK,8,12,10,11,11,12)
        p.line(INK,20,12,21,11,23,12)
        p.spot(INK,14,14,17,14)
        p.rim(GOLD[1],7,1,24,7,w=3)
        p.rim(GOLD[4],8,2,23,6,w=2)
        p.glint(GOLD,10,4)


def draw(name,phase):
    group,_,key=name.rpartition('/')
    if group in ('manual_page','breathing_manual'):
        return school(key,group=='manual_page')
    p=Tile()
    if group=='technique_scroll' or name=='spell_scroll':
        roll(p,key)
    elif name=='torn_page':
        parchment(p,None)
        p.fill(CLEAR,0,0,23,0,18,6,15,6,15,10,11,9,10,15,6,14,6,19,0,23)
        p.line(BONE[2],9,22,21,20)
        p.line(BONE[2],14,17,23,15)
    elif name in BOOKS:
        lore(p,name,phase)
    elif name in PAPERS:
        lesson(p,name)
    else:
        prize(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
