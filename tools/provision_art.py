"""Recipe icons. Each vessel has an elliptical rim over a stepped side.
The servings are drawn last so their silhouettes can break the rim."""
from pixel_tools import (
    Tile, INK, WHITE, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME, ROSE,
    VIOLET, BLUE, ICE, AZURE, JADE, MOSS, CLEAR, ramp,
)
from plate_armor import PEARL, OLIVE
from staff_art import mint, vortex
from cooking_art import MEALS

NAMES = set(MEALS) | {'kelp_wrapped_sashimi','sea_salt_ramen','bastion_poultice',
                      'fungal_poultice','bottled_gale'}
BERRY = ramp('43091d 740425 9c0630 bd0931 e32038 ffad9c')
TAN = ramp('612222 92472a b55e36 df8b4b ffbd6b ffe9ad')


def vessel(p, body, rim, broth, x=15, y=14, w=13,h=7,foot=8,depth=8,handles=False):
    left,right,bottom=x-w,x+w,y+h+depth
    if handles:
        for a in (left,right):
            p.rim(body[0],a-4,y-2,a+4,y+7,w=4)
            p.rim(body[3],a-3,y-1,a+3,y+6,w=2)
    p.fill(body[0],left,y,right,y,right-1,y+8,x+foot,bottom,x-foot,bottom,left+1,y+8)
    p.oval(body[1],x-foot,bottom-3,x+foot,bottom)
    p.fill(body[2],left+1,y,x+w-2,y,x+foot-1,bottom-2,x-foot+1,bottom-1,left+2,y+8)
    p.fill(body[3],left+2,y+4,x,y+5,x-2,bottom-2,x-foot+1,bottom-2)
    p.line(body[4],left+3,y+6,x-foot+1,bottom-4,w=2)
    p.oval(rim[0],left-1,y-h-2,right+1,y+h+1)
    p.oval(rim[3],left,y-h-1,right,y+h)
    p.oval(rim[1],left+1,y-h,right-1,y+h-1)
    p.oval(broth,left+2,y-h+2,right-2,y+h-1)
    p.line(rim[5],left+1,y-3,left+4,y-h+1,x-4,y-h-1,x+2,y-h-1)
    p.line(rim[4],left+1,y+2,left+5,y+h-1,x-4,y+h,x+4,y+h,right-4,y+h-1)
    p.line(rim[5],x-5,y+h,x,y+h)


def morsel(p,mat,x,y,r=3):
    p.fill(mat[0],x-r,y-1,x,y-r,x+r,y-1,x+r,y+2,x+1,y+r,x-r,y+2)
    p.fill(mat[2],x-r+1,y-1,x,y-r+1,x+r-1,y-1,x+1,y+r-1,x-r+1,y+2)
    p.fill(mat[4],x-r+1,y,x,y-r+1,x+r-1,y-1,x,y+1)
    p.spot(mat[5],x-1,y-1)


def cap(p,mat,x,y):
    p.bar(BONE[2],x-1,y,x+1,y+5)
    p.line(BONE[5],x-1,y,x-1,y+4)
    p.fill(mat[0],x-5,y+1,x-4,y-2,x-1,y-4,x+2,y-4,x+5,y-1,x+5,y+1)
    p.fill(mat[3],x-4,y,x-2,y-3,x+2,y-3,x+4,y)
    p.spot(WHITE,x-2,y-1,x,y-2,x+2,y-1)


def yolk(p,x,y):
    p.oval(BONE[2],x-6,y-4,x+6,y+4)
    p.oval(BONE[5],x-5,y-4,x+5,y+3)
    p.oval(FLAME[3],x-3,y-3,x+3,y+1)
    p.oval(FLAME[4],x-2,y-3,x+2,y)
    p.spot(WHITE,x-2,y-2,x-1,y-2)


def meat(p, titan):
    mat = RED if titan else COPPER
    if titan:
        vessel(p,GOLD,GOLD,WOOD[2],y=18,h=6,depth=4)
    p.cord(BONE,19,11,26,4,w=5)
    p.dot(BONE,25,3,2)
    p.dot(BONE,28,5,2)
    p.fill(mat[0],3,18,10,10,18,6,22,8,26,13,25,20,18,25,11,28,5,26)
    p.fill(mat[2],4,18,11,10,18,7,22,9,25,15,22,21,14,25,7,25)
    p.fill(mat[3],5,19,10,13,19,8,23,12,17,21,11,24)
    for x,y in ((9,14),(14,10),(19,7)):
        p.line(WOOD[0],x,y,x+6,y+7)
        p.line(mat[5],x-2,y+2,x+1,y+2)
    p.line(mat[1],11,23,23,12)
    p.oval(mat[0],3,16,18,28)
    p.oval(RED[2] if titan else BONE[3],4,17,17,27)
    p.oval(RED[1] if titan else ROSE[2],6,18,15,25)
    p.line(RED[3] if titan else BONE[5],8,18,12,25)
    if titan:
        mint(p,12,12)
        p.line(BONE[4],11,15,16,12,20,12)


def pots(p,name):
    if name=='hearty_stew':
        vessel(p,WOOD,TAN,WOOD[1])
        for x,y,mat in ((9,12,FLAME),(18,10,GOLD),(22,15,WOOD),(16,18,TAN),(8,17,COPPER)):
            morsel(p,mat,x,y)
        mint(p,14,14)
    elif name=='forager_soup':
        vessel(p,WOOD,BONE,WOOD[1],x=14,w=11,foot=10,depth=9,handles=True)
        for x in (6,11,18,22):
            p.line(WOOD[1],x,22,x-1,26,x,28)
        p.line(BONE[3],12,26,15,23,18,25,17,27,15,26)
        mint(p,20,14)
        cap(p,RED,11,12)
        cap(p,RED,18,16)
    elif name=='hunters_skewer':
        p.cord(TAN,3,28,28,3,w=2)
        for i in (21,12):
            y=29-i
            p.fill(WOOD[0],i-7,y,i-1,y-6,i+5,y-4,i+7,y+3,i+1,y+9,i-6,y+6)
            p.fill(WOOD[2],i-6,y,i-1,y-5,i+4,y-3,i+6,y+2,i+1,y+8,i-6,y+5)
            p.fill(TAN[3],i-6,y,i-1,y-5,i+4,y-3,i+1,y+3)
            for k in (-1,2):
                p.line(EBONY[0],i-3+k,y-2,i+k,y+1)
                p.line(EBONY[0],i-3+k,y+1,i+1+k,y-3)
            p.cord(RED if i==21 else MOSS,i-6,y+2,i,y+7)
    elif name=='salmon_chowder':
        vessel(p,BLUE,STEEL,BONE[5])
        p.fill(COPPER[2],9,16,14,10,20,9,25,12,20,13,14,18,10,18)
        p.line(COPPER[4],10,16,14,11,21,10,23,11,w=2)
        for i in (12,16,20):
            p.line(BONE[5],i,20-i//2,i+2,22-i//2)
        p.line(ICE[5],5,21,10,24,15,22,21,25,25,22)
        p.spot(MOSS[2],7,14,9,12,21,16,18,18,12,9,8,15)
    elif name=='pumpkin_porridge':
        p.oval(COPPER[1],2,6,29,29)
        for x in (7,23,15):
            p.oval(FLAME[2],x-6,7,x+6,28)
            p.oval(FLAME[3],x-5,9,x+4,26)
            p.line(FLAME[4],x-4,17,x-4,21,x-3,23,w=2)
        p.oval(GOLD[1],4,7,26,19)
        p.oval(FLAME[3],5,9,25,18)
        p.rim(GOLD[4],4,7,26,19)
        p.cord(OLIVE,14,10,16,4,20,2,22,4)
        for x,y in ((10,15),(16,14),(21,12)):
            p.dot(MOSS,x,y,1)
    elif name=='sweetberry_tart':
        vessel(p,TAN,GOLD,RED[1],y=15,foot=11,depth=5)
        for x in range(5,27,3):
            p.line(BONE[3],x,22,x+1,25)
        for x,y in ((9,12),(14,10),(18,12),(22,14),(8,16),(14,17),(19,17)):
            p.orb(BERRY,x,y,3)
        mint(p,20,10)
    elif name=='glowberry_broth':
        vessel(p,WOOD,WOOD,GOLD[2])
        p.line(GOLD[5],6,15,10,18,13,18)
        p.line(GOLD[4],24,13,21,17)
        mint(p,20,8)
        p.line(WOOD[1],12,15,21,5,25,3,w=2)
        for x,y in ((14,12),(19,12),(11,16),(16,17),(21,16)):
            p.orb(GOLD,x,y,2)
    elif name=='miners_hash':
        p.cord(EBONY,19,12,28,3,w=4)
        p.dot(STEEL,27,4,3)
        p.oval(CLEAR,26,3,28,5)
        vessel(p,EBONY,STEEL,WOOD[0],x=14,y=16,w=12,h=9,depth=3)
        for x,y in ((7,15),(14,10),(19,12),(11,13),(7,19),(13,21),(20,19),(22,15)):
            morsel(p,TAN if x%2 else GOLD,x,y)
        yolk(p,15,16)
        p.spot(MOSS[2],11,15,15,19,12,17)
    elif name=='emberroot_curry':
        vessel(p,COPPER,COPPER,FLAME[2],w=11,handles=True)
        for x,y in ((16,10),(20,12),(21,15),(18,16),(22,13)):
            p.oval(BONE[4],x-2,y-2,x+2,y+2)
            p.line(WHITE,x-2,y,x,y-2)
        for x,y in ((8,13),(13,16),(11,10)):
            morsel(p,FLAME,x,y)
        p.line(RED[1],6,16,11,14,15,10,w=4)
        p.line(RED[3],7,15,12,13,15,9,w=2)
        p.line(MOSS[2],15,10,16,7,18,8,w=2)
    elif name=='frostfin_soup':
        vessel(p,BLUE,STEEL,ICE[2])
        for x,y in ((9,13),(20,17),(24,14)):
            p.rim(MOSS[4],x-2,y-1,x+2,y+1)
        p.fill(STEEL[1],9,19,11,14,17,11,19,8,19,2,23,7,28,5,25,10,20,11,17,17)
        p.fill(STEEL[4],10,18,12,14,18,11,21,8,20,5,23,8,26,7,20,11,16,16)
        p.line(WHITE,11,17,14,13,18,12)
        p.line(BONE[5],10,24,15,22,19,25,24,22)
    elif name=='ruby_borscht':
        vessel(p,BONE,BONE,BERRY[2])
        for x,y in ((8,13),(22,16),(15,10)):
            morsel(p,BERRY,x,y)
        p.line(BONE[5],16,18,10,16,12,14,19,15,20,13,16,12,w=2)
        mint(p,19,12)
        p.jewel(ROSE,15,24,3,3)
    elif name=='scholars_tea':
        p.oval(GOLD[0],2,18,29,29)
        p.oval(PEARL[4],3,19,28,28)
        p.rim(GOLD[4],4,20,27,27)
        p.rim(GOLD[1],21,11,30,19,w=3)
        p.rim(GOLD[4],22,11,29,18)
        vessel(p,PEARL,GOLD,VIOLET[1],x=13,y=12,w=11,h=5,foot=5)
        for x in (10,16):
            p.glint(VIOLET,x,13,2)
        p.line(GOLD[3],9,20,13,23,18,20)
    elif name=='wanderers_stew':
        vessel(p,WOOD,TAN,WOOD[1],w=11,foot=9,handles=True)
        for x,y in ((10,11),(19,17),(11,15),(8,17)):
            morsel(p,TAN,x,y)
        p.oval(TAN[1],16,2,24,14)
        p.oval(BONE[4],17,3,23,13)
        p.spot(TAN[3],20,5,19,9,21,11,18,7)
        mint(p,12,14)
        p.line(BONE[3],11,23,15,26,19,23)
    elif name=='mutton_pottage':
        vessel(p,OLIVE,OLIVE,BONE[4],y=12,w=12,depth=11)
        p.cord(BONE,18,12,24,3,w=4)
        p.fill(WOOD[1],13,15,17,8,22,6,23,15)
        p.fill(WOOD[3],15,14,20,8,21,14)
        p.line(ROSE[4],16,14,19,11)
        mint(p,9,12)
        for x in (9,15,21):
            p.line(BONE[3],x-2,21,x,24,x+2,21)
            p.line(BONE[3],x,22,x,26)
    elif name=='fishers_bouillabaisse':
        vessel(p,COPPER,COPPER,RED[2],w=11,handles=True)
        p.fill(EBONY[0],6,10,12,11,16,17,11,18,7,16)
        p.line(FLAME[4],8,13,13,16,w=2)
        p.line(FLAME[1],19,16,22,12,18,7,19,4,24,3,w=5)
        p.line(FLAME[3],17,15,21,13,18,7,20,4,24,3,w=3)
        p.spot(INK,18,7)
        p.line(BONE[4],18,10,21,9)
        p.line(BONE[4],20,14,22,12)
    elif name=='mana_risotto':
        vessel(p,PEARL,VIOLET,BONE[4])
        for x,y in ((9,15),(13,11),(21,14),(16,17)):
            p.oval(BONE[5],x-3,y-2,x+3,y+2)
            p.spot(TAN[4],x+2,y,x-1,y-1)
        for x,y in ((11,15),(20,11)):
            p.line(BLUE[3],x-3,y,x+3,y,w=4)
            p.line(BLUE[3],x,y-3,x,y+3,w=4)
            p.glint(ICE,x,y)
        p.line(PEARL[5],12,23,15,26,18,23)
    elif name in ('starlit_consomme','starfall_bisque'):
        star = name=='starfall_bisque'
        if not star:
            p.rim(GOLD[3],20,9,30,18,w=3)
            p.cord(GOLD,8,28,20,28,w=2)
        vessel(p,BLUE if star else VIOLET,GOLD,VIOLET[0],x=15 if star else 13,w=13 if star else 11)
        for x,y in ((6,14),(10,11),(15,17),(20,10),(21,15),(11,17)):
            p.spot(PEARL[5],x,y)
        if star:
            p.fill(GOLD[3],15,6,18,11,24,11,19,14,20,19,15,16,10,19,11,14,6,11,13,11)
            p.glint(GOLD,15,13,5)
            p.line(GOLD[3],10,23,15,26,20,23,w=2)
        else:
            p.glint(PEARL,10,15,3)
            p.glint(PEARL,17,12,3)
            p.oval(GOLD[4],11,21,16,26)
            p.oval(VIOLET[2],13,21,18,25)
    elif name=='spiced_compote':
        p.fill(ROSE[0],5,9,26,9,28,14,28,25,24,29,7,29,3,25,3,14)
        p.bar(BERRY[2],5,12,26,26)
        for x,y in ((9,16),(15,21),(21,18),(8,24),(22,25)):
            morsel(p,RED,x,y,4)
        p.line(PEARL[4],6,11,4,16,4,24,7,27,23,27,27,24,27,15)
        p.fill(BONE[2],3,11,8,4,22,4,28,13,24,12,20,14,14,12,9,14,6,11)
        p.oval(BONE[4],6,2,24,10)
        p.line(WHITE,8,5,13,3,19,3)
        p.cord(WOOD,19,11,23,3,w=2)
        p.cord(WOOD,21,11,28,5,w=2)
        p.line(TAN[3],5,9,18,10,24,9,20,11,23,16,w=2)
        p.rim(TAN[4],16,10,20,15)
    elif name=='duelists_broth':
        vessel(p,RED,RED,GOLD[2])
        yolk(p,20,15)
        for x,y in ((8,13),(13,11),(11,16)):
            p.rim(MOSS[2],x-1,y-1,x+1,y+1)
        for k in (0,3):
            p.line(WOOD[0],7+k,17,22+k,3,w=3)
            p.line(RED[4],7+k,17,22+k,3)
            p.line(GOLD[5],7+k,17,10+k,14)
        p.glint(GOLD,15,25,2)
    elif name=='archmages_feast':
        p.orb(GOLD,15,16,14)
        p.oval(WOOD[0],3,5,27,27)
        p.oval(COPPER[2],12,8,26,21)
        for x,y in ((20,11),(16,13),(13,15)):
            p.oval(WOOD[0],x-1,y-1,x+6,y+7)
            p.oval(RED[4],x,y,x+5,y+6)
            p.line(BONE[4],x+1,y+1,x+4,y+1)
        for x,y in ((7,13),(11,10),(11,15),(6,18),(9,20)):
            p.orb(VIOLET,x,y,3)
        morsel(p,TAN,22,21,5)
        mint(p,13,20)
        p.jewel(GOLD,14,7,3,5)
        p.jewel(GOLD,15,23,4,5)
        p.dot(VIOLET,15,28,2)
    elif name=='everfrost_sorbet':
        p.oval(STEEL[1],6,25,24,30)
        p.oval(STEEL[4],8,25,22,28)
        p.cord(STEEL,15,22,15,27)
        vessel(p,STEEL,STEEL,ICE[2],y=13,h=5,foot=4,depth=6)
        for x,y in ((12,9),(21,12),(12,15)):
            p.orb(ICE,x,y,6)
            p.oval(ICE[4],x-4,y-4,x+4,y+4)
            p.oval(WHITE,x-4,y-4,x,y-1)
        mint(p,21,7)
        p.orb(BERRY,17,8,4)
    elif name=='wildbloom_salad':
        vessel(p,GOLD,GOLD,MOSS[0])
        for x,y in ((9,14),(15,11),(22,10),(20,16),(14,17)):
            mint(p,x,y)
        for x,y in ((16,10),(22,15),(9,16)):
            for dx,dy in ((-2,0),(2,0),(0,-2),(0,2)):
                p.oval(ROSE[4],x+dx-1,y+dy-1,x+dx+1,y+dy+1)
            p.spot(GOLD[4],x,y)
        p.jewel(GOLD,15,24,3,3)
    elif name=='sea_salt_ramen':
        vessel(p,BONE,BONE,GOLD[2])
        for x,y in ((17,12),(13,15),(20,16)):
            p.rim(BONE[5],x-5,y-2,x+5,y+2)
            p.rim(BONE[5],x-3,y-1,x+3,y+1)
        for x in (6,11):
            p.fill(MOSS[0],x,5,x+5,3,x+6,11,x+2,13)
            p.line(MOSS[2],x+1,6,x+5,4)
        yolk(p,9,16)
        for i in (0,3):
            p.line(EBONY[0],18+i,16,26+i,3,w=2)
            p.line(EBONY[3],18+i,15,26+i,2)
        p.line(RED[2],5,21,10,23,20,23,25,21)
        for x in (10,15,20):
            p.line(RED[2],x-2,24,x-2,26,x+1,26,x+1,24,x,24)
    elif name=='kelp_wrapped_sashimi':
        for x,y in ((15,7),(8,17),(23,17)):
            p.oval(MOSS[0],x-7,y+1,x+7,y+12)
            p.bar(MOSS[0],x-7,y,x+7,y+8)
            p.line(OLIVE[2],x-5,y+2,x-5,y+9,w=2)
            p.line(MOSS[1],x-2,y+3,x-2,y+10)
            p.oval(BONE[3],x-6,y-5,x+6,y+5)
            p.oval(BONE[5],x-5,y-4,x+5,y+4)
            p.oval(MOSS[3],x-4,y-2,x+4,y+2)
            p.oval(FLAME[3],x-3,y-3,x+1,y+2)
            p.line(BONE[4],x-2,y-2,x+1,y)


def remedy(p, name):
    if name=='bottled_gale':
        p.oval(STEEL[1],4,10,27,30)
        p.oval(STEEL[4],5,11,26,29)
        p.oval(AZURE[2],6,12,25,28)
        p.bar(STEEL[1],10,6,21,13)
        p.bar(STEEL[3],11,7,20,12)
        p.bar(STEEL[5],13,8,14,12)
        p.cord(STEEL,10,6,21,6,w=2)
        p.bar(WOOD[0],11,1,20,5)
        p.bar(TAN[3],12,2,19,4)
        p.line(BONE[4],12,2,19,2)
        vortex(p,16,20,JADE)
        p.line(WHITE,7,20,8,16,11,14,w=2)
        return
    herb = name=='bastion_poultice'
    p.oval(BONE[0],2,10,29,30)
    p.oval(BONE[3],3,10,28,29)
    p.oval(BONE[4],5,12,22,28)
    p.line(BONE[5],5,23,6,17,10,15,w=2)
    p.fill(BONE[1],9,15,4,6,8,2,14,5,18,2,27,6,21,15)
    p.fill(BONE[4],10,14,6,7,8,4,14,7,18,4,25,6,20,14)
    p.line(BONE[2],16,14,20,6,24,6,w=2)
    p.line(BONE[5],8,5,14,9,15,13,w=2)
    if herb:
        mint(p,8,11)
        mint(p,10,8)
        p.cord(WOOD,15,14,13,29,w=3)
        p.cord(WOOD,5,16,15,19,26,16)
        p.bar(STEEL[0],11,15,18,22)
        p.bar(STEEL[4],12,16,17,21)
        p.bar(STEEL[0],14,17,15,20)
    else:
        cap(p,BLUE,14,6)
        cap(p,ICE,21,9)
        p.fill(EBONY[2],9,22,12,18,17,18,20,22,16,22,16,26,13,26,13,22)
        p.line(BONE[5],13,20,16,20)
    p.cord(TAN,8,13,21,14,w=2)
    p.line(WOOD[2],19,13,24,18,24,23,w=2)


def draw(name):
    p = Tile()
    if name in ('honeyed_ham','titans_roast'):
        meat(p,name=='titans_roast')
    elif name.endswith('_poultice') or name=='bottled_gale':
        remedy(p,name)
    else:
        pots(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
