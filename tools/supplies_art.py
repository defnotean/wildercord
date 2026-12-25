"""Portable tools and materials. Backpack cloth and fittings are distinct
layers in the item model. Only the cloth receives the Minecraft dye tint."""
from math import pi, cos, sin
from pixel_tools import (
    Tile, INK, CLEAR, WHITE, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    VIOLET, ROSE, BLUE, ICE, AZURE, JADE, MOSS, ramp, mix,
)
from plate_armor import NAVY, PEARL, OLIVE, side
from staff_art import mint
from provision_art import TAN

NAMES = set((
    'dewglass_brass dewglass_glass dewglass_grip dewglass_lens dewglass_thread dried_glowcap_gills '
    'rainshield_cloth rainshield_feather rainshield_pivot rainshield_reed rooks_rainshield draft_kite '
    'tideward_spool_brass tideward_spool_thread tideward_spool_wood bank_surveyors_line windreed_braid windreed '
    'moonreed_floss moonreed wayfarer_saffron lumen_antler blank_rune rune/silent '
    'backpack reinforced_backpack runewoven_backpack backpack_overlay reinforced_backpack_overlay runewoven_backpack_overlay '
    'cat_bell_charm leyline_bell_charm maras_empty_bell forgeheart_censer crossroads_incense marshlight '
    'cinnamon_bow cinnamon_grand_bow cinnamon_harness cinnamon_toy cinnamon_whistle skyray_bridle '
    'cave_breather reed_rattle ridge_whistle room_key tidecaller_conch training_dummy '
).split())
GREY = ramp('131313 585858 888888 bdbdbd dedede ffffff')


def spool(p,wood,thread=None):
    p.oval(wood[0],3,19,28,29)
    p.oval(wood[3],4,19,27,27)
    p.line(wood[5],5,23,10,26,20,26)
    mat=thread or wood
    p.bar(mat[0],7,6,24,23)
    p.bar(mat[2],8,7,23,23)
    p.bar(mat[3],9,7,19,23)
    p.bar(mat[4],10,7,15,23)
    p.line(mat[5],12,9,12,22)
    if thread:
        for y in range(10,23,3):
            p.line(mat[2],8,y,11,y+1,18,y,23,y-2)
            p.line(mat[5],10,y+2,17,y+1)
        p.line(mat[2],23,14,28,18,29,24,25,28,17,29,w=2)
        p.line(mat[4],26,27,18,28)
    elif wood==WOOD:
        p.line(TAN[5],9,23,20,12,w=2)
        for x,y in ((11,20),(14,17),(17,14)):
            p.line(TAN[3],x-2,y-3,x,y,x+4,y,w=2)
    p.oval(wood[0],3,2,28,11)
    p.oval(wood[3],4,3,27,9)
    p.oval(wood[0],12,4,19,7)
    p.line(wood[5],6,7,11,9,17,9)
    p.line(wood[4],8,4,12,3,22,3)


def crafts(p,name):
    if name=='dewglass_brass':
        p.fill(GOLD[0],3,18,20,3,28,5,30,11,24,17,30,18,19,28,4,27)
        p.fill(GOLD[3],6,19,23,5,29,10,24,15,10,25,19,26,28,19,19,28,6,26)
        p.fill(GOLD[2],7,23,12,22,27,17,20,25)
        p.line(GOLD[1],10,26,26,11,w=4)
        p.line(GOLD[5],3,19,20,4,25,4,w=3)
        p.line(GOLD[4],11,20,27,6)
        p.orb(GOLD,8,21,6)
        p.line(GOLD[1],5,25,4,20,8,17,12,19,12,23,9,24,7,22,9,20,w=2)
    elif name in ('dewglass_glass','blank_rune','rune/silent'):
        mat = JADE if name=='dewglass_glass' else PEARL if name=='blank_rune' else EBONY
        p.fill(mat[0],3,16,10,7,23,2,29,10,27,22,21,28,6,29,2,25)
        p.fill(mat[2],4,16,11,8,23,3,28,11,26,21,20,27,7,28,3,24)
        p.fill(mat[3],4,23,7,13,21,4,26,13,23,18,10,26)
        if name=='dewglass_glass':
            p.fill(AZURE[4],6,14,11,8,22,4,15,10)
            p.line(WHITE,5,14,15,10,24,3,27,10)
            p.line(JADE[5],5,26,15,22,25,15)
            p.line(JADE[4],11,13,8,25,20,26)
        else:
            p.line(mat[5],6,16,10,10,22,4)
            p.line(mat[4],8,27,13,27,24,19)
        if name=='rune/silent':
            p.line(PEARL[5],11,13,12,10,18,9,20,12,20,15,16,18,16,20,w=3)
            p.oval(WHITE,14,23,17,26)
    elif name in ('dewglass_lens','dewglass_grip'):
        p.cord(WOOD,4,27,18,13,w=6)
        p.cord(GOLD,10,17,14,21,w=2)
        if name=='dewglass_lens':
            p.orb(GOLD,19,12,11)
            p.orb(AZURE,19,12,9)
            p.line(ICE[5],14,9,16,7,19,6,w=2)
            p.line(WHITE,23,18,26,15)
        else:
            p.line(TAN[3],5,27,8,22,12,22,7,25,w=2)
            p.line(WOOD[5],11,16,15,12)
            p.cord(GOLD,16,15,22,9,w=7)
            p.orb(GOLD,23,8,7)
            p.oval(WOOD[0],19,4,27,12)
            p.line(TAN[4],19,8,21,5,25,5)
    elif name=='dewglass_thread':
        spool(p,WOOD,BONE)
    elif name=='dried_glowcap_gills':
        for x,y,w in ((14,11,12),(19,20,10)):
            p.fill(WOOD[0],x-w,y+3,x-w+2,y-3,x,y-8,x+w-3,y-4,x+w,y+1,
                   x+2,y+5,x,y+9,x-2,y+5)
            p.fill(TAN[2],x-w+1,y+1,x-w+3,y-3,x,y-7,x+w-4,y-4,x+w-1,y,x,y+4)
            for k in range(-w+3,w-2,3):
                p.line(BONE[4],x,y+5,x+k,y-4+abs(k)//2)
            p.line(TAN[4],x-w+2,y-2,x,y-7,x+w-3,y-3,w=2)
            p.line(BONE[4],x,y+4,x-1,y+8,w=2)
    elif name=='rainshield_cloth':
        for y in (7,1):
            p.fill(BONE[0],2,y+13,11,y+2,28,y+7,29,y+12,20,y+22,2,y+18)
            p.fill(BONE[2],3,y+14,28,y+8,27,y+12,20,y+21,3,y+17)
            p.fill(BONE[4],3,y+13,11,y+3,27,y+7,20,y+18)
            p.line(BONE[5],4,y+13,11,y+3,15,y+4,w=2)
            p.line(GOLD[3],4,y+12,18,y+16,24,y+7)
            p.line(WHITE,4,y+14,19,y+18,27,y+8)
    elif name=='rainshield_feather':
        p.fill(NAVY[0],6,25,3,18,7,13,9,15,10,9,21,3,28,2,27,9,22,13,28,12,17,21,12,22,14,25)
        p.fill(NAVY[3],7,24,5,18,11,20,12,10,25,4,20,14,25,13,15,20,10,24)
        for x,y in ((10,20),(14,16),(19,11)):
            p.line(GOLD[3],x-3,y-5,x,y,x+6,y+1,w=2)
            p.line(GOLD[5],x-2,y-4,x,y)
        p.line(BONE[4],2,29,24,6,w=2)
        p.line(WHITE,3,28,19,12)
    elif name=='rainshield_pivot':
        for x,y in ((27,5),(28,13),(22,20),(13,25),(5,27)):
            p.cord(GOLD,6,11,x,y,w=2)
        p.orb(GOLD,6,11,5)
        p.dot(COPPER,6,11)
        p.line(GOLD[3],17,26,28,26,w=2)
        p.cord(GOLD,28,24,28,28,w=2)
    elif name in ('rainshield_reed','windreed_braid'):
        reed = name=='rainshield_reed'
        for x in (0,4,8):
            p.cord(GOLD if reed else MOSS,3+x,21+x,21+x,3+x,w=4)
            p.dot(WOOD if reed else OLIVE,3+x,21+x,2)
        if not reed:
            for i in range(4):
                x=7+4*i
                p.cord(MOSS,x,23-x,x+5,24-x,x+7,29-x)
        for x in ((10,12) if reed else (6,9)):
            p.cord(TAN if reed else GOLD,x,23-x,x+8,31-x,w=2)
    elif name=='rooks_rainshield':
        p.fill(RED[0],1,15,5,7,12,4,23,2,29,9,26,17,13,23,3,22)
        for a,b,c,d in ((2,16,5,8),(6,7,13,5),(14,4,22,3),(23,4,28,9),
                        (28,10,24,17),(24,17,14,22),(13,22,4,21),(4,21,2,16)):
            p.fill(RED[3 if b<10 else 2],a,b,c,d,13,13)
            p.line(RED[0],13,13,a,b)
        for x,y in ((6,14),(12,8),(21,9),(18,15),(9,19)):
            p.glint(BONE,x,y,2)
        p.cord(WOOD,13,13,24,28,28,26,27,23,w=2)
        p.dot(RED,13,13)
    elif name=='draft_kite':
        for y in (23,27):
            p.line(RED[2],11,20,9,y,14,y+2,23,y-1,28,y+1,w=2)
        p.fill(GOLD[0],3,8,19,2,28,14,10,24)
        p.fill(BONE[5],4,8,19,3,15,12)
        p.fill(GOLD[3],19,3,27,14,15,12)
        p.fill(AZURE[3],4,8,14,12,10,23)
        p.fill(RED[3],16,13,27,14,11,23)
        p.line(GOLD[5],4,8,15,12,26,14)
        p.line(GOLD[4],19,3,10,23)
    elif name.startswith('tideward_spool_'):
        material=name.split('_')[-1]
        spool(p,GOLD if material=='brass' else WOOD,AZURE if material=='thread' else None)
    elif name=='bank_surveyors_line':
        p.cord(WOOD,3,27,13,12,21,6,27,3,w=2)
        p.line(AZURE[2],12,13,19,15,25,12,27,4,27,19)
        p.cord(GOLD,3,24,7,26,w=2)
        p.orb(GOLD,14,22,6)
        p.dot(TAN,14,22,3)
        p.oval(RED[3],24,16,30,24)
        p.bar(BONE[5],24,20,30,21)
        p.line(STEEL[4],27,24,27,27,25,28)
    elif name in ('windreed','moonreed'):
        mat=OLIVE if name=='windreed' else AZURE
        tip=BONE if name=='windreed' else ICE
        for x,y in ((6,18),(16,9),(23,12),(28,17)):
            p.line(mat[1],9,29,x-5,y+6,x,y,w=4)
            p.line(mat[3],9,29,x-5,y+6,x,y,w=2)
        for x,y in ((14,3),(25,6)):
            p.fill(tip[1],x-10,y+12,x-9,y+5,x-3,y,x+3,y-1,x+1,y+6)
            for k in range(4):
                u,v=x-8+2*k,y+8-2*k
                p.line(tip[4],u,v,u,v-3,u+4,v-4,w=2)
            p.line(tip[5],x-9,y+10,x+1,y)
    elif name=='moonreed_floss':
        for x,y in ((21,10),(12,17),(10,23)):
            p.orb(BONE,x,y,7)
            p.line(BONE[5],x-3,y+4,x-2,y-2,x+4,y-5,w=2)
        p.cord(GOLD,12,8,21,16,w=2)
        p.cord(GOLD,5,17,14,24,w=2)
    elif name=='wayfarer_saffron':
        for i in range(6):
            p.line(RED[2 if i%2 else 3],2,18+i*2,12,14+i*2,25,19+i,w=2)
            p.line(FLAME[3],6,17+i*2,17,16+i*2)
        for x,y in ((8,7),(18,3),(26,6),(26,15)):
            p.fill(VIOLET[1],19,18,x-4,y,x+1,y-2,x+3,y+2,x+2,y+6)
            p.fill(VIOLET[3],19,17,x-3,y,x,y-1,x+2,y+1)
            p.line(VIOLET[4],x-2,y+1,18,16)
        for x in (14,19,23):
            p.line(GOLD[4],x,10,19,17)
            p.dot(GOLD,x,10,1)
    elif name=='lumen_antler':
        for pts in ((3,26,9,19,17,15,25,7),(16,15,15,9,17,4),(12,17,21,18,27,14),
                    (8,20,6,15,7,11)):
            p.cord(BONE,*pts,w=4)
            p.line(WHITE,*pts)
            p.line(JADE[4],pts[-2],pts[-1],pts[-2]+1,pts[-1]-2,w=2)


def buckle(p,mat,x,y):
    p.bar(mat[0],x-2,y-2,x+2,y+2)
    p.bar(mat[4],x-2,y-2,x+1,y+1)
    p.bar(WOOD[0],x-1,y-1,x,y)
    p.line(mat[5],x-1,y-2,x+1,y-2)


def pack(p,name):
    knight, mage = name.startswith('reinforced'), name.startswith('runewoven')
    trim = STEEL if knight else GOLD
    mat = NAVY if knight else VIOLET if mage else RED
    strap = EBONY if mage or knight else WOOD
    if name.endswith('_overlay'):
        p.bar(mat[0],5,3,25,10)
        p.bar(mat[2],5,4,25,9)
        p.bar(mat[3],5,4,25,7)
        p.line(mat[4],6,4,24,4)
        p.oval(mat[0],20,2,29,11)
        p.oval(mat[3],21,3,28,10)
        p.line(mat[1],22,8,23,5,26,5,26,8,25,8,w=2)
        p.dot(mat,5,6,4)
        p.bar(mat[3],5,3,15,8)
        p.line(mat[4],5,3,17,3)
        p.line(strap[1],4,24,27,24,w=2)
        p.line(strap[4],4,24,27,24)
        for flip in (False,True):
            q=side(flip)
            p.line(strap[0],*q(9,4,8,11,6,25),w=3)
            p.line(strap[3],*q(9,4,8,11,6,25),w=2)
            p.line(trim[3],*q(11,3,10,7,11,10),w=2)
            if knight:
                p.fill(STEEL[1],*q(6,9,11,10,9,16,4,17,5,12))
                p.fill(STEEL[3],*q(7,10,10,10,9,15,5,16))
                p.line(STEEL[5],*q(5,15,7,10,9,10))
                p.dot(STEEL,*q(8,14),1)
            buckle(p,trim,*q(6,20))
        if mage:
            p.line(GOLD[2],5,10,15,15,26,10,w=2)
            p.line(GOLD[5],5,9,15,14,26,9)
            p.jewel(GOLD,15,12,5,6)
            p.jewel(VIOLET,15,12,4,5)
        else:
            buckle(p,trim,15,24)
    else:
        p.fill(GREY[0],4,12,8,6,22,6,27,12,29,24,25,29,6,29,2,25)
        p.fill(GREY[2],5,12,9,7,22,7,26,12,28,24,24,28,7,28,3,24)
        p.bar(GREY[4],8,10,22,27)
        p.line(GREY[5],8,14,15,17,21,14,w=2)
        p.line(GREY[1],9,16,15,19,21,16)
        p.line(GREY[5],10,26,22,26)
        p.line(GREY[5],10,11,13,11)
        for flip in (False,True):
            q=side(flip)
            p.fill(GREY[0],*q(2,19,8,17,9,26,4,26,2,24))
            p.fill(GREY[3],*q(3,20,7,18,8,25,4,25))
            p.line(GREY[4],*q(3,19,7,18))
            if mage:
                p.line(GREY[1],*q(3,21,5,23,7,21))
            if knight:
                p.line(GREY[5],*q(3,22,5,22))


def bell(p,name):
    cat=name=='cat_bell_charm'
    empty=name=='maras_empty_bell'
    mat = STEEL if cat else COPPER if empty else GOLD
    if cat:
        bow(p,False,True)
    else:
        p.rim(mat[0],10,1,21,11,w=3)
        p.rim(mat[4],11,2,20,10,w=2)
    p.fill(mat[0],3,23,7,16,8,11,12,7,20,7,24,11,26,19,29,23,26,27,7,27)
    p.fill(mat[2],5,22,8,16,9,11,12,8,19,8,23,11,25,19,28,23,19,20,10,21)
    p.fill(mat[3],6,21,10,12,13,9,17,9,14,21)
    p.line(mat[4],8,17,11,11,16,8,w=2)
    p.line(mat[5],10,14,12,11)
    p.oval(mat[0],3,20,29,27)
    p.line(mat[4],4,23,10,21,20,21,28,23,w=2)
    if cat:
        p.orb(STEEL,15,18,11)
        p.line(EBONY[0],5,18,9,16,19,16,25,18,w=2)
        p.line(STEEL[5],6,18,12,17,20,17)
        p.oval(INK,13,20,17,24)
        p.line(INK,15,22,15,29,w=2)
    elif empty:
        p.line(AZURE[2],11,12,15,11,12,15)
        p.line(INK,22,10,18,16,20,18,14,23,13,26,w=2)
        p.line(TAN[3],6,26,13,27)
    else:
        p.dot(GOLD,16,25,4)
        p.line(GOLD[5],8,15,13,12,21,13,24,15)
        p.jewel(GOLD,15,14,5,6)
        p.jewel(AZURE,15,14,4,5)


def bow(p, grand, small=False):
    y=8 if small else 12
    for flip in (False,True):
        q=side(flip)
        p.fill(ROSE[0],*q(12,y,16,y+2,10,y+17,7,y+14,2,y+15))
        p.fill(ROSE[3],*q(12,y+2,15,y+3,10,y+15,7,y+13,4,y+14))
        p.line(ROSE[4],*q(6,y+12,12,y+4),w=2)
        p.fill(ROSE[0],*q(1,y-1,3,y-5,7,y-6,16,y-1,15,y+4,5,y+5,1,y+4))
        p.fill(ROSE[3],*q(2,y-1,4,y-4,7,y-5,15,y,14,y+3,3,y+4))
        p.fill(ROSE[1],*q(2,y+3,6,y,12,y+2,7,y+4))
        p.line(ROSE[5],*q(3,y,5,y-4,9,y-3))
        if grand:
            p.line(GOLD[4],*q(1,y+4,2,y-2,6,y-6,13,y-4),w=2)
            p.line(GOLD[4],*q(3,y+14,7,y+12,10,y+16,15,y+6),w=2)
    if grand:
        mint(p,15,y+7)
        p.orb(GOLD,15,y,6)
        p.line(GOLD[2],12,y+3,11,y-1,15,y-3,18,y,16,y+2,14,y,15,y-1,w=2)
        p.spot(GOLD[5],13,y,17,y-2)
    else:
        p.dot(ROSE,15,y,3)


def charms(p,name):
    if name in ('cat_bell_charm','leyline_bell_charm','maras_empty_bell'):
        bell(p,name)
    elif name in ('crossroads_incense','forgeheart_censer'):
        incense=name=='crossroads_incense'
        smoke=PEARL if incense else STEEL
        for x in ((7,15,23) if incense else (14,19)):
            p.line(smoke[2],x,14,x-2,9,x+3,5,x+2,2,w=4)
            p.line(smoke[4],x-1,13,x-3,9,x+2,5,x+1,2)
            if incense:
                p.line(VIOLET[1],x,10,15+(x-15)//2,22,w=3)
                p.line(VIOLET[4],x,10,15+(x-15)//2,22)
        mat=GOLD if incense else EBONY
        for x in (7,23):
            p.dot(mat,x,27,2)
        p.fill(mat[0],2,19,29,19,25,26,18,29,10,28,5,25)
        p.fill(mat[2],3,20,28,20,24,25,15,28,6,25)
        if incense:
            p.cord(GOLD,4,20,27,20,w=2)
            p.glint(GOLD,15,24)
        else:
            p.fill(EBONY[1],2,20,7,15,13,13,13,10,19,10,19,14,24,15,29,20)
            p.line(EBONY[4],3,19,10,14,13,14)
            p.cord(STEEL,13,11,19,11,w=2)
            for x in (7,11,15,19,23):
                p.line(FLAME[3],x,21,x,24,w=2)
                p.spot(GOLD[5],x,22)
                p.line(FLAME[2],x,18,x+1,16,w=2)
            p.line(COPPER[4],3,20,28,20)
    elif name=='marshlight':
        p.rim(GOLD[2],11,1,20,9,w=3)
        p.fill(OLIVE[0],3,12,15,5,28,12,28,26,21,29,9,29,3,26)
        p.bar(OLIVE[2],5,13,26,26)
        p.orb(MOSS,16,19,8)
        p.oval(GOLD[5],11,15,20,23)
        p.line(INK,14,21,18,16,w=2)
        p.spot(WHITE,14,16,18,20)
        for x in (7,24):
            p.cord(GOLD,x,12,x,27,w=2)
        p.cord(OLIVE,4,13,15,6,27,13,w=2)
        p.line(GOLD[4],4,14,15,6,27,14,w=2)
        p.cord(GOLD,5,25,26,25,w=2)
    elif name in ('cinnamon_bow','cinnamon_grand_bow'):
        bow(p,name=='cinnamon_grand_bow')
    elif name in ('cinnamon_harness','skyray_bridle'):
        sky=name=='skyray_bridle'
        mat= NAVY if sky else WOOD
        trim=STEEL if sky else GOLD
        if sky:
            p.rim(NAVY[0],10,8,30,28,w=4)
            p.rim(NAVY[3],11,9,29,27)
        p.cord(mat,4,23,11,9,23,4,26,6,25,22,16,26,4,23,w=4)
        p.cord(mat,12,9,20,19,21,27,w=4)
        p.cord(mat,5,25,23,18,w=2)
        buckle(p,trim,11,9)
        buckle(p,trim,20,20)
        if sky:
            p.orb(STEEL,13,8,5)
            p.line(WHITE,10,11,15,5)
            p.line(ICE[4],11,7,14,8,16,7)
    elif name=='cinnamon_toy':
        p.cord(COPPER,6,20,24,11,w=8)
        for x,y in ((5,18),(8,24),(23,8),(26,14)):
            p.oval(WOOD[0],x-4,y-4,x+4,y+4)
            p.oval(COPPER[2],x-3,y-3,x+3,y+3)
            p.line(COPPER[4],x-2,y-1,x,y-3,x+2,y-2)
        p.line(COPPER[3],6,19,24,10,w=5)
        p.line(COPPER[5],6,17,21,10)
    elif name=='cinnamon_whistle':
        p.rim(GOLD[0],17,1,29,13,w=4)
        p.rim(GOLD[4],18,2,28,12,w=2)
        p.cord(RED,6,24,20,10,w=8)
        p.cord(GOLD,14,10,21,17,w=3)
        p.fill(INK,8,19,12,15,16,18,12,22)
        p.cord(GOLD,3,21,10,28,w=3)
        p.line(GOLD[0],3,23,9,29,w=2)
    elif name=='cave_breather':
        p.rim(NAVY[0],3,4,28,21,w=4)
        p.rim(STEEL[2],4,5,27,20)
        p.fill(NAVY[0],8,14,15,9,23,14,26,24,16,28,5,24)
        p.fill(STEEL[3],9,15,15,10,22,15,17,23,15,26)
        p.line(STEEL[5],10,16,15,11,15,17)
        for x in (6,25):
            p.oval(AZURE[0],x-5,15,x+5,27)
            p.rim(AZURE[3],x-4,16,x+4,26,w=2)
            p.line(AZURE[4],x-3,17,x,16,x+2,17)
            for i in (-2,0,2):
                p.line(AZURE[2],x+i,19,x+i,23)
        p.dot(EBONY,15,24,3)
    elif name=='reed_rattle':
        for x in (1,4,7):
            p.line(TAN[3],8,22,x,28,w=2)
        p.cord(WOOD,6,24,17,13,w=5)
        p.orb(WOOD,19,12,10)
        for pts in ((12,7,20,4,27,10,26,16,18,20,11,15,12,7),
                    (13,6,21,11,25,16),(11,14,18,12,24,4),(15,19,19,12,19,5)):
            p.line(GOLD[3],*pts,w=2)
            p.line(TAN[5],*pts)
        p.cord(GOLD,6,19,11,24,w=2)
    elif name=='ridge_whistle':
        p.cord(BONE,4,27,26,5,w=6)
        for x in (8,11,14,17):
            p.oval(WOOD[0],x-1,30-x,x+1,32-x)
        p.line(MOSS[1],20,8,24,12,28,22,26,25,21,24,23,17,25,12,w=2)
        p.cord(MOSS,18,9,22,13,w=2)
        p.jewel(JADE,26,24,3,5)
    elif name=='room_key':
        p.cord(GOLD,8,27,20,12)
        for x in (7,10):
            p.cord(GOLD,x,32-x,x-4,28-x,w=2)
        for x,y in ((16,8),(24,6),(24,14)):
            p.rim(GOLD[0],x-5,y-5,x+5,y+5,w=4)
            p.rim(GOLD[4],x-4,y-4,x+4,y+4,w=2)
            p.spot(WHITE,x-2,y-3,x-1,y-3)
        p.cord(GOLD,12,13,18,18,w=2)
    elif name=='tidecaller_conch':
        for x,y,r in ((26,5,4),(22,9,5),(19,13,7),(15,17,9),(11,21,10)):
            p.orb(TAN,x,y,r)
            p.fill(ROSE[4],x-r+1,y,x,y-r+1,x+r-1,y,x+2,y+2)
            p.line(BONE[5],x-r+1,y,x,y-r+1,x+1,y-r+2)
        p.oval(BONE[5],2,14,19,28)
        p.oval(WOOD[1],4,16,17,27)
        p.oval(COPPER[2],6,18,16,26)
        p.fill(ROSE[4],3,30,5,24,10,26,17,22,22,24,13,27)
        p.line(BONE[5],4,29,12,26,21,23)
    elif name=='training_dummy':
        p.cord(WOOD,15,3,15,27,w=6)
        p.cord(WOOD,6,28,25,28,w=3)
        p.cord(TAN,3,11,28,11,w=6)
        for x in (2,29):
            p.line(GOLD[4],x,8,15,12,x,14,w=2)
        p.bar(WOOD[0],6,6,25,22)
        p.bar(BONE[3],8,7,23,21)
        p.bar(TAN[4],9,8,20,19)
        p.rim(RED[2],9,8,22,20,w=2)
        p.oval(RED[2],13,12,18,16)


def draw(name):
    p = Tile()
    if 'backpack' in name:
        pack(p,name)
        if name.endswith('backpack'):
            return p.finish(GREY[0])
        return p.finish()
    crafts(p,name)
    charms(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
