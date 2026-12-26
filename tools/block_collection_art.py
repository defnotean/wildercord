"""Miniature item art for placeable blocks. The original world model remains
the fallback so the held form, placement state and hitbox stay independent."""
import json
import court_glazes
from pixel_tools import (
    Tile, WHITE, INK, CLEAR, GOLD, BLUE, AZURE, ICE, VIOLET, WOOD, MOSS,
    BONE, STEEL, EBONY, FLAME, ROSE, JADE, COPPER, RED,
)
from plate_armor import ROCK, NAVY, ASH, PEARL, OLIVE, frost, moss
from provision_art import TAN
from staff_art import mint, vortex
from lapidary_art import dial
from reagent_art import gems

NAMES = set((
    'archive_lectern arena_stone astral_prism bearers_lantern bell_shard bounty_board caldera_slag_vent '
    'camp_pot cinder_antler cinder_fern coilroot crucible_vent dungeon_altar fungal_nursery '
    'fusion_altar glowcap guild_request_board kiln_heartstone leybloom_cluster leyline_conduit listening_belfry '
    'rabbit_hole_portal reed_refuge rimescale rune_seal runic_hearth scribing_desk siren_pearl_lantern '
    'sovereign_altar survey_astrolabe trench_anvil trial_gate trial_treasury weavers_silk wellstone '
).split()) | court_glazes.NAMES


def plinth(p,x,y,half,drop,mat,trim):
    # Upper front corner at x,y. Enough top surface to set props upon.
    h=max(2,half//3)
    a,b=x-half,x+half
    p.fill(mat[0],a,y-h,x,y-2*h,b,y-h,b,y+drop-h,x,y+drop,a,y+drop-h)
    p.fill(mat[1],a+1,y-h,x,y-2*h+1,b-1,y-h,b-1,y+drop-h-1,x,y+drop-1,a+1,y+drop-h-1)
    p.fill(mat[2],a+1,y-h,x,y,x,y+drop-1,a+1,y+drop-h-1)
    p.fill(mat[3],a+1,y-h,x,y-2*h+1,b-1,y-h,x,y)
    p.line(trim[3],a,y-h,x,y,b,y-h)
    p.line(mat[4],a+1,y-h,x,y-2*h)
    p.line(trim[4],x,y,x,y+drop-2)
    p.spot(trim[5],x,y,a+1,y-h)


def mushroom(p,x,y,h):
    p.fill(JADE[0],x-2,y,x-3,y-h,x+2,y-h,x+3,y)
    p.line(JADE[4],x,y-1,x,y-h,w=3)
    w=h//2+2
    p.fill(JADE[0],x-w,y-h+1,x-w+2,y-h-4,x,y-2*h,x+w-2,y-h-3,x+w,y-h+1,x,y-h+3)
    p.fill(JADE[3],x-w+1,y-h,x-w+3,y-h-3,x,y-2*h+1,x+w-1,y-h,x,y-h-1)
    p.line(JADE[5],x-w+2,y-h-2,x,y-2*h+2,w=2)
    p.line(AZURE[4],x-w+1,y-h+1,x,y-h,x+w-1,y-h+1)
    p.spot(WHITE,x+1,y-h-2,x+2,y-h-3)


def natural(p,name):
    if name=='bearers_lantern':
        p.rim(AZURE[0],10,1,21,10,w=3)
        p.rim(AZURE[3],11,2,20,9)
        p.bar(AZURE[0],6,11,25,26)
        p.bar(INK,8,12,23,23)
        for x in (6,25):
            p.line(AZURE[3],x,12,x,24)
        plinth(p,15,26,13,4,AZURE,AZURE)
        plinth(p,15,13,13,3,AZURE,AZURE)
        p.line(AZURE[5],3,9,15,5,26,9)
        p.line(AZURE[4],3,23,15,27,26,23)
        p.line(AZURE[1],4,10,15,13,25,10,w=2)
        p.fill(AZURE[3],9,22,10,16,13,19,16,13,19,18,21,16,22,22,17,25,13,24)
        p.fill(AZURE[5],12,22,16,16,19,22,17,24,13,24)
        p.glint(ICE,15,21)
    elif name=='bell_shard':
        p.rim(GOLD[2],17,2,24,10,w=3)
        p.fill(WOOD[0],2,19,9,11,12,5,21,5,26,10,26,18,29,25,22,29,16,24,13,25,9,20)
        p.fill(COPPER[2],3,18,10,11,12,6,21,6,25,10,25,17,27,23,18,20,11,17)
        p.fill(BONE[2],5,17,12,7,17,6,19,10,14,18)
        p.line(GOLD[4],3,18,10,17,13,20,16,19,22,24,28,23,w=2)

        p.fill(WOOD[0],2,18,8,15,14,17,17,21,13,24,10,23)
        p.fill(INK,4,19,8,17,12,18,15,21,12,22)
        p.line(GOLD[4],3,18,8,15,14,17,17,20)
        p.line(GOLD[5],8,14,12,7,16,6,w=2)
        p.line(GOLD[3],10,9,17,8,25,13)
        p.line(COPPER[4],18,23,25,25,29,24)
        p.line(AZURE[2],21,8,16,14,18,17,14,21,17,24,w=2)
        p.line(AZURE[4],21,8,16,14,18,17)
    elif name=='cinder_antler':
        for pts in ((7,28,13,20,22,17,26,7),(13,21,7,16,6,8),(6,14,13,8),
                    (22,17,20,10,16,6),(13,21,15,15)):
            p.cord(ASH,*pts)
            x,y=pts[-2:]
            p.line(FLAME[2],x,y+4,x,y-3,w=3)
            p.line(GOLD[4],x,y+1,x,y-4)
            p.spot(WHITE,x,y-3)
        p.line(FLAME[3],8,24,15,19,22,17,24,13)
    elif name=='cinder_fern':
        for x,y in ((3,10),(21,3),(28,13)):
            p.line(WOOD[0],15,28,x,y,w=4)
            p.line(COPPER[3],15,28,x,y,w=2)
            for i in range(5):
                a = round(x+(15-x)*i*.18)
                b = round(y+(28-y)*i*.18)
                p.line(FLAME[2],max(1,a-5),b-2,a,b+1,min(30,a+4),b-2,w=3)
                p.line(GOLD[4] if i<2 else FLAME[3],max(1,a-4),b-3,a,b,min(30,a+4),b-3)
    elif name=='coilroot':
        p.cord(WOOD,23,28,20,25,11,27,6,23,10,18,22,14,23,10,11,7,9,10,17,15,w=4)
        mint(p,9,8)
        mint(p,20,7)
        mint(p,7,19)
        mint(p,24,24)
    elif name=='glowcap':
        p.oval(MOSS[1],4,22,26,29)
        p.oval(MOSS[2],5,22,23,27)
        for x,y in ((6,24),(11,28),(21,26)):
            p.dot(OLIVE,x,y)
        p.fill(JADE[0],9,26,13,18,12,12,19,12,18,19,21,25,15,28)
        p.fill(JADE[3],11,26,14,18,14,14,18,14,17,19,19,25,15,27)
        p.line(JADE[5],13,25,15,18,14,15,w=2)
        p.fill(JADE[0],2,14,4,9,13,3,19,2,25,5,28,15,25,18,16,16,6,18)
        p.fill(JADE[2],3,14,6,9,14,4,19,3,24,6,27,15,25,17,16,15,6,17)
        p.fill(JADE[3],3,14,6,9,14,4,19,3,24,6,26,14,17,11,11,11)
        p.line(JADE[4],5,12,11,6,18,4,14,9,w=3)
        p.line(JADE[5],6,11,12,6,16,4,w=2)
        p.line(JADE[5],4,15,12,12,18,12,26,15,w=2)
        p.glint(JADE,21,9,2)
    elif name=='leybloom_cluster':
        for x,y in ((8,18),(16,10),(24,17)):
            p.cord(VIOLET,16,27,x,y,w=2)
            for dx,dy in ((-4,0),(4,0),(0,4),(0,-4)):
                p.jewel(VIOLET,x+dx,y+dy,3,4)
            p.orb(VIOLET,x,y,4)
            p.glint(VIOLET,x,y,4)
    elif name=='rimescale':
        for x,y in ((8,23),(15,21),(23,19),(8,15),(16,14),(24,11),(15,7)):
            p.fill(ICE[0],x-6,y+6,x-6,y-1,x,y-5,x+5,y,x+1,y+4)
            p.fill(ICE[3],x-5,y+5,x-5,y,x,y-4,x+4,y)
            p.line(ICE[5],x-5,y+5,x-3,y,x+2,y-2,w=2)
            p.line(ICE[4],x,y-3,x+3,y)
    elif name=='siren_pearl_lantern':
        p.rim(GOLD[3],11,1,20,8,w=3)
        gems(p,'leviathan_heart_pearl')
        p.orb(JADE,15,19,6)
        p.glint(ICE,14,18,3)
        p.line(PEARL[4],5,13,9,16,14,13,21,16,26,12,w=2)
    elif name=='weavers_silk':
        p.orb(PEARL,15,15,13)
        for x in (4,9,14,19):
            p.line(PEARL[3],x,23,x-1,12,x+3,6,w=3)
            p.line(PEARL[5],x,23,x-1,12,x+3,6)
        for start,end in ((10,120),(140,220),(250,330)):
            p.pen.arc((4,4,28,26),start,end,PEARL[5],2)
        p.line(ROSE[5],5,21,14,18,24,8,26,14,19,23,17,30,w=2)
        p.line(WHITE,3,17,13,13,20,5)
        for i in range(3):
            p.line(EBONY[3],4+i*3,19+i*3,17+i*4,12+i,21+i*2,6+i*3,w=3)
            p.line(ROSE[5],4+i*3,19+i*3,17+i*4,12+i,21+i*2,6+i*3,w=2)
        p.line(EBONY[3],6,8,13,10,19,18,21,28,w=4)
        p.line(ROSE[5],6,8,13,10,19,18,21,28,w=2)


def book(p,x,y):
    p.fill(WOOD[0],x-10,y-4,x-2,y-7,x+1,y-5,x+9,y-8,x+11,y+2,x+1,y+6,x-10,y+4)
    p.fill(BONE[4],x-9,y-4,x-3,y-6,x,y-4,x+8,y-7,x+10,y+1,x+1,y+4,x-9,y+2)
    for dy in (-2,0,2):
        p.line(BONE[2],x-7,y+dy,x-3,y+dy-1,x-1,y+dy)
        p.line(BONE[2],x+3,y+dy,x+7,y+dy-2)
    p.line(BONE[1],x,y-4,x+1,y+4)
    p.line(BONE[5],x+1,y-4,x+9,y-7)


def furniture(p,name):
    if name in ('archive_lectern','scribing_desk','fungal_nursery'):
        plinth(p,15,20,13,10,WOOD,TAN)
        if name=='fungal_nursery':
            for x in (4,26):
                p.cord(STEEL,x,17,x,24,w=2)
            for x,y,h in ((7,15,6),(15,14,6),(23,16,6),(14,19,4)):
                mushroom(p,x,y,h)
        elif name=='archive_lectern':
            p.fill(AZURE[2],14,17,20,17,19,27,16,24,13,27)
            book(p,15,12)
            p.fill(AZURE[3],7,8,12,7,14,9,15,14,8,13)
            p.fill(AZURE[2],16,8,22,6,24,12,17,15)
            p.line(WHITE,9,10,12,9,14,12)
            p.line(AZURE[5],17,11,21,9)
        else:
            p.fill(VIOLET[2],6,16,16,20,16,28,11,24,6,25)
            p.line(GOLD[4],6,25,11,24,16,28)
            book(p,11,13)
            p.orb(VIOLET,22,15,4)
            p.fill(STEEL[2],19,16,20,6,29,1,27,8)
            p.line(BONE[5],21,11,28,2,w=3)
            p.line(GOLD[3],18,18,26,6)
    elif name in ('bounty_board','guild_request_board'):
        guild=name=='guild_request_board'
        for x in (6,25):
            p.cord(WOOD,x,5,x,28,w=4)
        p.bar(WOOD[0],2,6,29,23)
        p.bar(WOOD[2],3,7,28,21)
        for x in range(6,27,5):
            p.line(WOOD[1],x,7,x,21)
        p.cord(WOOD,3,22,28,22,w=2)
        if guild:
            p.fill(JADE[0],1,10,6,3,25,3,30,10)
            p.fill(JADE[2],3,9,7,4,24,4,28,9)
            for x in (7,13,19,23):
                p.line(JADE[4],x,4,x+2,9)
            for x,y in ((6,11),(12,14),(17,10),(21,13)):
                p.bar(BONE[4],x,y,x+5,y+6)
                p.line(BONE[2],x+1,y+3,x+4,y+3)
                p.spot(RED[3],x+2,y)
        else:
            p.fill(BONE[4],7,9,23,6,24,19,9,21)
            p.oval(WOOD[1],11,10,20,17)
            p.bar(WOOD[1],14,17,18,18)
            for x in (13,17):
                p.bar(BONE[4],x,13,x+1,14)
            p.spot(INK,10,10,21,9,4,22,27,22)
    elif name=='camp_pot':
        for pts in ((3,26,7,5),(24,4,28,26),(3,6,28,4)):
            p.cord(WOOD,*pts,w=2)
        p.line(EBONY[1],7,14,15,6,24,14,w=2)
        p.oval(EBONY[0],4,12,27,26)
        p.oval(EBONY[2],6,14,25,23)
        p.oval(EBONY[0],4,11,27,19)
        p.oval(FLAME[3],7,13,24,17)
        p.line(GOLD[4],11,15,14,14,18,15)
        p.fill(FLAME[2],7,28,8,23,12,25,15,21,18,25,24,22,22,28)
        p.glint(FLAME,15,26,3)
        for x in (6,11,20,25):
            p.dot(ROCK,x,28,2)
    elif name=='reed_refuge':
        p.fill(OLIVE[0],1,26,5,16,3,14,13,5,19,5,29,16,27,16,30,26,25,29,4,29)
        for x in range(3,30,3):
            dx=(15-x)//4
            p.cord(TAN,x,26,x+dx,16,w=2)
            p.cord(TAN,x+dx,15,15+(x-15)//4,6,w=2)
        p.line(OLIVE[1],4,15,14,17,27,15,w=3)
        p.line(GOLD[4],4,14,14,16,27,14)
        for x in (11,16,20):
            p.cord(TAN,15,7,x,3,w=2)
        p.bar(WOOD[0],12,19,19,29)
        p.bar(INK,13,20,18,29)


def industrial(p,name):
    if name=='arena_stone':
        plinth(p,16,21,14,8,ROCK,STEEL)
        for x in (9,23):
            for y in (15,22):
                p.line(ROCK[0],x,y,x+7,y-2)
        for x in (9,23):
            p.line(ROCK[1],x,19,x,25)
        p.line(EBONY[2],5,17,16,13,27,17,16,21,5,17,w=4)
        p.line(VIOLET[3],4,17,16,12,28,17,16,21,4,17,w=2)
        p.line(VIOLET[4],8,17,16,14,24,17,16,20,8,17)
        p.jewel(VIOLET,16,16,5,4)
        for x,y in [(5,17),(27,17),(16,12),(16,21)]:
            p.glint(VIOLET,x,y)
    elif name=='astral_prism':
        for x in (5,16,27):
            p.cord(GOLD,x,28,x,22,16,18,w=2)
        plinth(p,16,24,11,2,WOOD,GOLD)
        p.fill(VIOLET[0],7,10,16,1,24,10,24,19,16,26,7,18)
        p.fill(VIOLET[2],8,10,16,2,23,10,23,18,16,25,8,18)
        p.fill(VIOLET[3],8,10,15,14,16,24,8,18)
        p.fill(VIOLET[4],8,10,16,2,16,14)
        p.line(VIOLET[5],8,10,16,15,23,10)
        p.line(VIOLET[4],16,15,16,24,22,18)
        p.line(WHITE,8,10,16,2,14,9,w=2)
        p.glint(VIOLET,11,13,3)
    elif name=='caldera_slag_vent':
        p.fill(ROCK[0],2,25,9,12,23,11,29,25,20,29,10,29)
        for i,x in enumerate((5,12,18,24)):
            p.fill(ROCK[1],x-2,25,x+(15-x)//2,12,x+4+(15-x)//2,12,x+3,27)
            p.line(ROCK[3],x,23,x+(15-x)//2,13,w=2)
        p.line(FLAME[2],12,13,12,19,9,22,10,28,w=2)
        p.line(FLAME[3],20,12,18,19,21,22,22,26)
        p.oval(FLAME[1],9,10,23,15)
        p.fill(FLAME[2],10,13,5,6,13,7,15,3,23,1,29,6,24,10,23,14,16,15)
        p.fill(FLAME[3],10,13,10,9,16,8,19,4,26,5,20,9,22,13,17,15)
        p.fill(FLAME[4],10,13,17,11,20,7,19,13,22,14,16,15)
        p.line(FLAME[5],11,13,17,13,18,11,w=2)
    elif name in ('crucible_vent','trench_anvil'):
        h=18 if name=='crucible_vent' else 8
        plinth(p,16,26,14,3,ROCK,STEEL)
        plinth(p,16,25-h+5,12,h-3,EBONY,ROCK)
        for side in (-1,1):
            for j in (4,7,10):
                x,y=16+side*j,24-j//3
                p.bar(INK,x-1,y-4,x+1,y+1)
                p.bar(FLAME[2],x,y-3,x+1,y)
                p.line(FLAME[4],x,y-1,x,y)
        plinth(p,16,26-h+4,14,3,ROCK,STEEL)
        if name=='crucible_vent':
            for x in (7,12,17):
                p.line(INK,x,8,x+7,5,w=4)
                p.line(FLAME[2],x,8,x+7,5,w=2)
                p.line(FLAME[4],x,8,x+7,5)
        else:
            p.fill(NAVY[0],1,9,8,8,11,5,26,2,30,5,29,11,22,14,21,16,25,17,15,21,7,18,12,16,11,14,6,13)
            p.fill(NAVY[2],3,10,10,8,12,6,26,3,29,6,28,10,21,13,18,15,20,18,16,19,11,18,14,15,13,12,6,12)
            p.fill(ICE[2],3,10,11,8,13,6,26,3,29,5,16,10,12,9,9,11)
            p.line(AZURE[1],17,12,24,9,27,8,w=3)
            p.line(AZURE[4],2,10,10,8,13,6,25,3,28,4)
            p.line(ICE[4],16,11,21,9,27,7)
            p.line(AZURE[3],13,14,16,17,21,16)
    elif name=='kiln_heartstone':
        plinth(p,16,11,13,18,RED,FLAME)
        p.line(FLAME[3],5,6,15,8,22,5,27,7)
        p.line(FLAME[4],26,8,25,18,27,21,25,24)
        p.fill(FLAME[1],4,14,5,9,11,9,15,13,19,10,25,10,26,16,16,27)
        p.fill(FLAME[3],5,14,6,10,11,10,15,15,19,11,24,11,25,15,16,25)
        p.fill(RED[3],6,14,8,11,10,11,15,16,20,12,23,12,24,15,16,23)
        p.line(FLAME[4],5,14,16,26,25,15)
        p.line(FLAME[5],8,10,11,10,15,14,19,11)
        p.glint(FLAME,16,25,2)
    elif name=='leyline_conduit':
        plinth(p,16,19,13,10,ROCK,GOLD)
        plinth(p,16,15,11,7,AZURE,AZURE)
        p.line(AZURE[5],5,15,16,19,27,15,w=2)
        plinth(p,16,11,13,7,ROCK,GOLD)
        for x in (5,16,27):
            for y in (13,24):
                p.dot(GOLD,x,y-abs(16-x)//3,3)
        p.line(GOLD[2],8,4,23,8)
        p.line(GOLD[4],8,8,23,4)


def altars(p,name):
    if name in ('dungeon_altar','fusion_altar','sovereign_altar','runic_hearth'):
        mat,trim,fire={
            'dungeon_altar':(ROCK,ASH,RED), 'fusion_altar':(EBONY,VIOLET,ROSE),
            'sovereign_altar':(BLUE,GOLD,ICE), 'runic_hearth':(EBONY,ROCK,ROSE),
        }[name]
        plinth(p,16,25,14,4,mat,trim)
        plinth(p,16,17,11,9,mat,trim)
        for x in (6,23):
            p.bar(mat[1],x,14,x+3,22)
            p.line(mat[3],x+1,15,x+1,21)
            p.spot(trim[4],x+1,15,x+1,20)
        plinth(p,16,15,14,4,mat,trim)
        if name=='dungeon_altar':
            p.fill(RED[0],8,13,15,15,15,29,11,25,8,27)
            p.fill(RED[3],9,13,14,15,14,26,11,24,9,25)
            p.line(GOLD[3],9,14,9,23)
            p.oval(RED[0],8,2,22,12)
            p.oval(RED[3],9,3,21,12)
            p.bar(RED[2],12,10,18,14)
            p.line(RED[4],10,7,13,4,17,4,w=2)
            for x in (10,17):
                p.bar(INK,x,8,x+2,10)
            p.line(RED[4],10,10,12,11,12,13,18,13,19,11)
            p.line(RED[5],10,6,13,4,16,4)
            p.spot(INK,15,11,14,12,13,14,16,14,14,13,17,13)
            p.line(RED[4],9,14,9,22)
            p.line(GOLD[3],9,24,11,22,14,25)
        elif name=='fusion_altar':
            for x,sign,flame in ((6,1,ROSE),(25,-1,BLUE)):
                p.cord(mat,x,16,x,9,w=4)
                p.dot(trim,x,10,3)
                p.cord(flame,x,9,x+sign,6,x+5*sign,3,x+10*sign,6,w=4)
            p.glint(VIOLET,16,6,3)
            p.jewel(GOLD,16,19,6,8)
            p.jewel(VIOLET,16,19,4,6)
        elif name=='runic_hearth':
            p.bar(mat[0],9,2,22,10)
            p.bar(mat[2],10,4,20,9)
            p.cord(ROCK,8,2,23,2,w=2)
            p.fill(INK,9,23,9,17,16,12,22,17,22,24)
            p.fill(fire[2],10,23,10,18,14,20,16,15,19,20,21,17,21,23)
            p.fill(fire[4],12,23,14,21,16,17,18,22,20,21,19,23)
            p.line(fire[5],14,23,16,20,17,23)
            p.jewel(fire,16,10,4,5)
        else:
            p.fill(GOLD[1],4,5,11,9,16,2,21,9,28,5,24,14,16,17,7,14)
            p.fill(GOLD[3],4,5,11,10,16,3,21,10,27,6,24,13,16,16,8,13)
            p.fill(BLUE[2],8,10,12,12,16,7,21,12,24,10,23,13,16,15,10,13)
            for x,y in ((5,5),(16,3),(26,5)):
                p.dot(GOLD,x,y,2)
            p.jewel(fire,16,11,3,4)
            p.jewel(GOLD,16,22,5,6)
            p.jewel(fire,16,22,3,4)
    elif name=='rune_seal':
        plinth(p,16,11,13,18,VIOLET,GOLD)
        p.line(GOLD[3],5,20,16,24,28,20)
        p.line(GOLD[1],9,9,9,25)
        p.line(GOLD[1],23,9,23,25)
        p.line(GOLD[3],11,7,16,4,21,7,16,9,11,7)
        p.jewel(GOLD,16,17,9,9)
        p.jewel(VIOLET,16,17,7,7)
        p.glint(GOLD,16,17,4)
    elif name=='trial_treasury':
        p.fill(WOOD[0],2,25,2,11,5,5,11,2,24,2,29,6,30,24,21,29)
        p.fill(VIOLET[2],3,24,3,10,7,5,12,3,23,3,28,7,29,23,20,28)
        p.fill(VIOLET[1],20,9,28,6,29,23,20,28)
        p.line(VIOLET[4],4,10,9,5,17,5,w=2)
        for x in (5,18):
            p.cord(GOLD,x,24,x,10,x+3,5,x+6,3,w=2)
        p.cord(GOLD,3,23,20,27,28,23,w=2)
        p.cord(GOLD,3,13,20,17,29,13,w=2)
        p.jewel(GOLD,11,16,6,8)
        p.jewel(VIOLET,11,16,4,5)
        p.glint(VIOLET,11,15)


def monuments(p,name):
    if name=='listening_belfry':
        plinth(p,16,26,13,3,ROCK,GOLD)
        for x in (5,11,21,27):
            p.cord(ROCK,x,23,x,9,w=3)
            p.line(GOLD[3],x-1,21,x+1,21)
        p.line(GOLD[2],16,8,16,14,w=2)
        p.orb(GOLD,16,20,2)
        p.fill(GOLD[1],10,19,12,17,12,14,16,11,20,14,20,17,22,19)
        p.fill(GOLD[3],12,18,13,14,16,12,18,14,19,18)
        p.line(GOLD[5],13,16,15,14,w=2)
        p.cord(GOLD,11,19,21,19,w=2)
        p.fill(JADE[0],2,9,16,2,29,9,24,12,8,12)
        p.fill(JADE[2],3,9,16,3,28,9,23,11,8,11)
        for x in (6,12,18,24):
            p.line(AZURE[4],x,10,16+(x-16)//3,4)
        p.line(GOLD[3],3,9,16,2,28,9)
        p.dot(GOLD,16,3)
    elif name in ('trial_gate','rabbit_hole_portal'):
        wild=name=='rabbit_hole_portal'
        mat,trim,fire=(WOOD,OLIVE,ROSE) if wild else (ROCK,GOLD,AZURE)
        p.oval(fire[1],5,6,26,29)
        vortex(p,16,19,fire)
        p.line(fire[2],9,23,15,29,22,23,w=2)
        p.line(fire[4],9,23,15,28,21,23)
        if wild:
            p.oval(ROSE[4],11,18,20,26)
            for x in (13,18):
                p.oval(ROSE[5],x-1,12,x+1,20)
            p.oval(WHITE,12,19,19,25)
            for sign in (-1,1):
                p.cord(WOOD,16+11*sign,27,16+8*sign,20,16+11*sign,14,16+7*sign,7,16-sign,5,16+4*sign,2,w=4)
                for x,y in ((11,22),(10,9),(5,6),(8,17)):
                    mint(p,16+sign*x,y)
            p.line(WOOD[4],6,27,11,26,14,29)
        else:
            for x in (6,25):
                p.cord(mat,x,26,x,12,16,5,w=6)
                p.line(mat[4],x-2,25,x-2,11,14,4)
                p.line(mat[1],x-3,18,x+3,18,w=2)
                p.cord(trim,x-3,12,x+3,12,w=2)
                p.cord(mat,x-4,27,x+4,27,w=4)
            p.jewel(trim,16,6,4,5)
            p.glint(AZURE,14,20)
    elif name=='survey_astrolabe':
        plinth(p,16,27,8,3,NAVY,GOLD)
        p.cord(GOLD,16,25,16,21,w=3)
        p.orb(AZURE,16,12,10)
        for x0,y0,x1,y1 in ((5,1,27,23),(2,8,30,19)):
            p.rim(WOOD[0],x0-1,y0,x1,y1+1,w=4)
            p.rim(GOLD[3],x0,y0,x1,y1,w=2)
            p.rim(GOLD[5],x0,y0,x1-1,y1-1)
        p.cord(GOLD,8,21,23,4,w=2)
        p.glint(AZURE,12,9,3)
    elif name=='wellstone':
        p.oval(ROCK[0],2,13,29,29)
        p.bar(ROCK[1],2,11,29,21)
        for y in (21,14):
            for x in (5,12,19,26):
                v=y-abs(16-x)//3
                p.bar(ROCK[3],x-2,v,x+3,v+6)
                p.line(ROCK[1],x+2,v+6,x-2,v+6,x-2,v+3)
                p.line(OLIVE[2],x+1,v,x+2,v+3)
        p.oval(ROCK[0],1,3,30,19)
        p.oval(ROCK[3],2,4,29,18)
        p.rim(ROCK[5],2,3,29,17)
        for x in (7,16,25):
            p.line(ROCK[1],x,5,x,16)
        p.oval(AZURE[0],6,6,25,15)
        p.oval(AZURE[3],7,9,24,15)
        p.line(AZURE[4],10,13,16,10,21,11)
        p.glint(AZURE,15,12)
        moss(p,4,17)
        moss(p,26,23)


def draw(name,phase=0):
    name=name.removeprefix('placed/')
    if name in court_glazes.NAMES:
        return court_glazes.draw(name)
    p=Tile()
    natural(p,name)
    furniture(p,name)
    industrial(p,name)
    altars(p,name)
    monuments(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()


def write(g):
    for name in sorted(NAMES):
        image=draw(name)
        path = 'placed/'+name
        g.save(image,g.ASSETS/('textures/item/'+path+'.png'))
        g.item_model(path,path)
        definition = g.ASSETS/('items/'+name+'.json')
        original = json.loads(definition.read_text())
        assert original['model']['type']=='minecraft:model', name
        icon = {'type':'minecraft:model','model':'wildercord:item/'+path}
        original['model'] = {
            'type':'minecraft:select','property':'minecraft:display_context',
            'cases':[{'when':['gui','fixed','on_shelf','none'],'model':icon}],
            'fallback':original['model'],
        }
        g.write_json(definition,original)
