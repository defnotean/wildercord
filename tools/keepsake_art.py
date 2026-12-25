"""Wearable versions of the inventory suits, in vanilla 2x equipment UV space.

The inner layer covers hips and legs only, and the outer boot stops below the
knee, so mixed outfits keep the selected greaves. Extra player-only fittings
are independent of the standard equipment renderer used by stands and mobs.
"""
from PIL import Image
from world_art import box
from pixel_tools import (
    Tile, WHITE, CLEAR, INK, GOLD, BONE, STEEL, JADE, WOOD, COPPER, MOSS,
    AZURE, ICE, RED, EBONY, FLAME,
)
from plate_armor import ASH, NAVY, ROCK, OLIVE, PEARL, moss, frost

MATERIALS = {
    'emberweave':(ASH,GOLD,FLAME),
    'rimebound':(STEEL,ICE,ICE),
    'stonebound':(ROCK,WOOD,MOSS),
    'mirror_thread':(PEARL,BONE,ICE),
    'mossveil':(OLIVE,MOSS,BONE),
    'sovereign':(NAVY,GOLD,AZURE),
    'abyssal_diving':(AZURE,GOLD,ICE),
    'dewglass':(AZURE,GOLD,JADE),
    'reedwater':(OLIVE,BONE,GOLD),
    'rootbound':(WOOD,OLIVE,COPPER),
}
PARTS = {
    'helm': (0,0,8,8,8), 'body': (16,16,8,12,4),
    'arm': (40,16,4,12,4), 'leg': (0,16,4,12,4),
}


def shade(p,w,h,face,material):
    light = 1 if face in ('top','front') else 0
    for x in range(w):
        d=min(x,w-1-x)
        col=1+light+(d>0)+(d in (2,3) and x<w//2)
        p.line(material[col],x,0,x,h-1)
    p.line(material[1],0,h-1,w-1,h-1)
    p.line(material[0],w-1,0,w-1,h-1)
    p.line(material[light+3],0,0,w-2,0)


def piping(p,w,y,metal):
    p.bar(metal[0],0,y-1,w-1,y+2)
    p.line(metal[2],0,y+1,w-1,y+1)
    p.line(metal[4],0,y,w-1,y)
    p.line(metal[5],1,y,w//3,y)


def vent(p,x,y,r):
    p.orb(GOLD,x,y,r)
    p.orb(AZURE,x,y,r-2)
    for offset in (-1,2):
        p.line(GOLD[1],x+offset,y-r+2,x+offset,y+r-2)
        p.line(GOLD[4],x-r+2,y+offset,x+r-2,y+offset)
    p.spot(WHITE,x-2,y-2)


def glasses(p,face):
    p.bar(CLEAR,0,0,15,15)
    if face=='front':
        p.line(GOLD[3],6,8,9,8)
        for x in (0,9):
            p.rim(GOLD[1],x,6,x+6,12,w=2)
            p.rim(GOLD[4],x,5,x+6,11)
            p.line(AZURE[4],x+1,8,x+3,6)
            p.spot(WHITE,x+2,7)
    elif face in ('left','right'):
        a,b=(0,11) if face=='left' else (15,4)
        p.line(GOLD[2],a,9,b,9,b,11,w=2)
        p.line(GOLD[5],a,8,b,8)


def head(p,style,face,mat,metal,gem):
    if style=='dewglass':
        glasses(p,face)
    elif style=='sovereign':
        p.bar(CLEAR,0,0,15,15)
        if face in ('top','bottom'):
            return
        for x in (0,4,8,12,15):
            p.fill(GOLD[2],x-3,4,x,0 if x==8 else 1,x+3,4)
            p.line(GOLD[5],x-2,3,x,1)
        piping(p,16,4,metal)
        if face=='front':
            p.jewel(GOLD,7,3,4,4)
            p.jewel(AZURE,7,3,2,3)
    elif face=='bottom':
        p.bar(CLEAR,1,1,14,14)
    elif style=='mossveil':
        for x in range(1,16,4):
            p.line(MOSS[2],x,-1,x+2,6,x,12,x+1,15)
        if face=='front':
            p.fill(CLEAR,1,10,2,6,7,2,13,6,14,10)
            p.line(OLIVE[4],0,11,2,6,7,2,13,6,15,11,w=2)
            p.fill(OLIVE[1],1,10,7,9,14,10,12,15,5,15)
            p.line(BONE[3],2,11,7,10,13,11)
            p.line(OLIVE[2],4,13,7,12,12,13)
        elif face!='top':
            moss(p,7,6)
            p.line(OLIVE[5],3,11,8,7,12,5)
    elif style=='abyssal_diving':
        if face=='front':
            p.bar(CLEAR,2,3,13,12)
            p.rim(GOLD[3],1,1,14,14,w=2)
            p.rim(GOLD[5],2,2,13,13)
        else:
            piping(p,16,12,GOLD)
            if face in ('right','left'):
                vent(p,8,7,4)
    elif face=='front':
        # Recessed eye openings between the crown and cheek plates.
        p.fill(CLEAR,1,6,7,8,14,6,14,10,8,11,1,10)
        p.line(metal[0],0,5,7,8,15,5,w=3)
        p.line(metal[4],0,5,7,8,15,5)
        p.line(metal[5],0,5,5,7)
        p.fill(metal[1],6,8,9,8,8,15,7,15)
        p.line(metal[4],7,8,7,14)
        for x in (2,4,11,13):
            p.line(mat[0],x,11,x,14)
        if style=='emberweave':
            p.fill(FLAME[2],2,0,6,4,8,0,9,4,13,1,10,5,7,7,4,3)
            p.line(FLAME[5],4,2,7,5,10,3)
            for x in (2,4,11,13):
                p.line(FLAME[3],x,12,x,14)
        elif style=='rimebound':
            frost(p,7,0,5,8)
            p.fill(ICE[4],0,1,4,5,0,4)
            p.fill(ICE[4],15,1,12,5,15,4)
        else:
            p.line(ROCK[5],7,0,7,5)
            for x in (1,13):
                moss(p,x,-1)
            p.dot(GOLD,7,4,2)
    elif face=='top':
        p.line(metal[2],7,0,7,15,w=3)
        p.line(metal[4],7,0,7,15)
    else:
        piping(p,16,5,metal)
        piping(p,16,13,mat)
        p.jewel(metal,7,6,5,5)
        p.jewel(gem,7,6,3,4)
        if style=='stonebound':
            moss(p,5,1)
            moss(p,12,0)
        elif style=='rimebound':
            for x in (1,12):
                frost(p,x,3,2,9)
        else:
            for x in (2,13):
                p.line(FLAME[3],x,10,x,6,x+2,3)


def breastplate(p,style,face,w,h,mat,metal,gem):
    if face=='bottom':
        p.bar(mat[0],0,0,w-1,h-1)
        return
    if face=='top':
        p.bar(mat[0],2,1,13,6)
        p.rim(metal[3],2,0,13,7,w=2)
        return
    if face in ('right','left'):
        for y in (4,10,16):
            p.line(mat[0],0,y,5,y+3,7,y+3,w=2)
            p.line(metal[3],0,y,4,y+2,7,y+2)
        piping(p,w,20,metal)
        return
    if face=='back' and style not in ('mirror_thread','sovereign'):
        for y in (2,7,12,17):
            p.line(mat[1],0,y,8,y+3,15,y,w=2)
            p.line(mat[4],0,y+1,8,y+4,15,y+1)
        if style=='abyssal_diving':
            for x in (3,11):
                p.cord(GOLD,x,3,x,16,w=4)
                p.line(STEEL[3],x-2,6,x+2,6,w=2)
                p.line(STEEL[3],x-2,13,x+2,13,w=2)
        elif style=='emberweave':
            for start,end in [(1,12),(14,3)]:
                p.cord(ASH,start,1,end,19,w=2)
            p.jewel(GOLD,7,9,5,6)
            p.jewel(ASH,7,9,4,5)
            p.jewel(FLAME,7,9,2,3)
        elif style=='rimebound':
            p.line(ICE[1],7,0,7,17,w=4)
            for y in (1,6,11):
                frost(p,7,y,3,7)
        else:
            p.cord(WOOD,2,0,12,17,w=3)
            for x in (2,10):
                moss(p,x,1)
            p.dot(GOLD,7,10)
        piping(p,16,20,metal)
        return
    if style in ('mirror_thread','sovereign'):
        p.bar(mat[1],2,1,13,23)
        for side in (-1,1):
            x=7 if side==-1 else 8
            for k in (0,2,4):
                edge=x+side*k
                p.fill(mat[2+k//2],edge,5,edge+side*4,0,edge+side*7,22,edge+side*3,23)
                p.line(mat[1],edge,7,edge+side*2,21)
            p.line(metal[4],x,5,x+side*4,21,x+side*7,20,w=2)
            p.line(metal[5],x+side,8,x+side*4,21)
            p.line(metal[2],x,5,x+side*7,3,w=2)
            p.line(metal[4],x,4,x+side*7,2)
        if face=='back':
            p.line(mat[3],7,7,7,22,w=2)
            p.jewel(metal,7,11,5,9)
            p.jewel(mat,7,11,4,8)
            p.glint(gem,7,11,4)
        else:
            p.jewel(metal,7,5,4,5)
            p.jewel(gem,7,5,2,3)
    elif style=='abyssal_diving':
        for x in (1,14):
            for y in (2,9,16):
                p.dot(GOLD,x,y,2)
        vent(p,7,9,6)
        piping(p,w,18,metal)
        p.bar(WOOD[1],0,21,15,23)
    else:
        # Overlapping lames, lit at the upper edge with a deep undercut.
        for y in (1,7,13):
            p.fill(mat[2],0,y,8,y+3,15,y,15,y+4,8,y+9,0,y+4)
            p.fill(mat[3],0,y,7,y+4,7,y+8,0,y+3)
            p.line(mat[0],0,y+3,7,y+8,15,y+3,w=2)
            p.line(metal[3],0,y+2,7,y+7,15,y+2)
            p.line(metal[5],1,y+3,6,y+6)
        p.fill(mat[0],2,0,7,5,13,0)
        p.line(metal[4],2,0,7,5,13,0)
        piping(p,w,20,WOOD if style=='stonebound' else metal)
        if style=='emberweave':
            p.fill(RED[2],2,6,5,9,8,5,10,9,13,5,13,11,7,17,2,11)
            p.line(FLAME[3],3,7,7,13,12,8,w=3)
            p.line(FLAME[4],2,6,7,12,12,6)
            p.line(FLAME[4],7,6,7,15)
            p.glint(FLAME,7,11,2)
        elif style=='rimebound':
            frost(p,7,4,7,12)
            p.glint(ICE,6,8,3)
        else:
            p.fill(ROCK[3],0,5,7,9,15,5,15,9,8,13,0,9)
            p.line(ROCK[5],0,6,7,10,15,6)
            p.line(ROCK[1],7,11,7,17)
            for x in (2,13):
                moss(p,x,1)
                p.dot(GOLD,x,6,2)
        p.dot(GOLD if style!='rimebound' else ICE,7,20,2)


def sleeve(p,style,face,mat,metal,gem):
    if face in ('top','bottom'):
        if face=='top':
            p.jewel(metal,3,3,4,4)
        return
    if style in ('sovereign','mirror_thread'):
        p.fill(mat[4],0,0,7,0,7,2,4,7,0,9)
        p.line(metal[3],0,8,5,5,7,2,w=2)
        p.line(metal[5],0,7,5,4,7,1)
        for x in (2,5):
            p.line(mat[1],x,9,x-1,22)
        piping(p,8,20,metal)
        p.jewel(gem,4,20,2,3)
    else:
        p.fill(metal[1],0,0,7,0,7,5,4,10,0,8)
        p.fill(mat[3],0,0,7,0,7,4,4,8,0,6)
        p.line(metal[5],0,7,4,9,7,5)
        for y in (10,14):
            p.line(mat[0],0,y,4,y+3,7,y,w=2)
            p.line(mat[4],0,y,4,y+2,7,y)
        piping(p,8,18,metal)
        p.bar(mat[0],0,21,7,23)
        if style=='stonebound':
            moss(p,3,0)
            p.dot(GOLD,3,6,2)
        elif style=='rimebound':
            frost(p,3,0,4,8)
        elif style=='emberweave':
            p.fill(FLAME[2],0,6,4,2,7,5,4,7)
            p.line(FLAME[4],0,6,4,3,7,6)
            p.line(RED[2],1,19,5,14)
        else:
            p.orb(GOLD,4,4,3)


def greaves(p,style,face,mat,metal,gem):
    if face in ('top','bottom'):
        return
    piping(p,8,1,metal)
    piping(p,8,18,metal)
    if face=='back':
        for y in (4,12):
            piping(p,8,y,WOOD)
            p.bar(metal[4],2,y,4,y+1)
        return
    if style=='abyssal_diving':
        for y in (2,8,14):
            p.fill(OLIVE[1],0,y,7,y,7,y+2,2,y+10)
            p.line(OLIVE[3],6,y+1,1,y+8,w=2)
            p.line(MOSS[4],5,y+1,3,y+4)
        p.dot(GOLD,3,11,2)
    else:
        for y in (3,10):
            p.fill(mat[2],0,y,7,y,7,y+5,4,y+8,0,y+5)
            p.line(metal[4],0,y+3,4,y+6,7,y+3)
        if style=='stonebound':
            moss(p,4,4)
            p.orb(ROCK,3,13,4)
            p.dot(GOLD,3,12,2)
        elif style=='rimebound':
            frost(p,3,6,4,11)
        else:
            p.jewel(metal,3,12,4,6)
            p.jewel(gem,3,12,2,4)


def boot(p,style,face):
    if face=='top':
        p.bar(CLEAR,0,0,7,7)
        return
    if face=='bottom':
        p.bar(EBONY[1],0,0,7,7)
        for y in (1,3,6):
            p.line(EBONY[0],0,y,7,y)
        return
    if style=='reedwater':
        piping(p,8,0,BONE)
        p.bar(BONE[3],0,2,7,5)
        p.line(BONE[4],0,5,2,7,5,4,7,6,w=2)
        piping(p,8,14,WOOD)
        p.dot(GOLD,3,14,2)
    elif style=='rootbound':
        p.bar(CLEAR,0,0,7,10)
        for dx in (0,3,6):
            p.cord(WOOD,dx,11,dx+1,16,dx,22,w=2)
        p.line(OLIVE[3],0,12,7,19,w=2)
        p.line(OLIVE[4],7,12,0,19)
        p.line(COPPER[3],0,22,4,20,7,22)
    else:
        mat,metal,gem=MATERIALS[style]
        if style=='abyssal_diving':
            mat=WOOD
        p.bar(CLEAR,0,0,7,10)
        piping(p,8,11,metal)
        if face=='back':
            p.bar(mat[1],2,14,5,21)
            p.line(metal[3],0,18,7,18)
        elif style=='stonebound':
            moss(p,4,12)
            p.dot(GOLD,3,16,2)
        elif style=='rimebound':
            frost(p,3,11,4,9)
        elif style=='emberweave':
            p.line(FLAME[2],1,19,5,16,3,14,6,12,w=2)
            p.line(FLAME[5],2,18,5,16)
        elif style=='abyssal_diving':
            piping(p,8,16,WOOD)
            p.dot(GOLD,3,16,2)
        p.fill(mat[3],0,22,1,19,6,19,7,22)
        p.line(mat[4],1,21,3,19,6,19)
    p.line(INK,0,23,7,23)
    p.line(EBONY[2],0,22,7,22)


def wardrobe(style,inner):
    out = Image.new('RGBA',(128,64))
    for part,uv in PARTS.items():
        if inner and part not in ('body','leg'):
            continue
        if style in ('mossveil','dewglass') and part!='helm':
            continue
        if style in ('reedwater','rootbound') and part!='leg':
            continue
        mat,metal,gem=MATERIALS[style]
        if style=='abyssal_diving':
            if part=='helm':
                mat=GOLD
            elif part=='leg':
                mat=OLIVE if inner else WOOD
        for face,(x,y,width,height) in box(*uv).items():
            p=Tile()
            w,h=width*2,height*2
            shade(p,w,h,face,mat)
            if inner and part=='body':
                p.bar(CLEAR,0,0,15,23)
                if face not in ('top','bottom'):
                    p.bar(mat[1],0,18,w-1,23)
                    piping(p,w,20,metal)
                    if face=='front':
                        p.dot(metal,7,20,3)
            elif part=='helm':
                head(p,style,face,mat,metal,gem)
            elif part=='body':
                breastplate(p,style,face,w,h,mat,metal,gem)
            elif part=='arm':
                sleeve(p,style,face,mat,metal,gem)
            elif inner:
                greaves(p,style,face,mat,metal,gem)
            else:
                boot(p,style,face)
            out.paste(p.image.crop((0,0,w,h)),(2*x,2*y))
    return out


def equipment(g):
    for path in sorted((g.ASSETS/'textures/entity/equipment').rglob('*.png')):
        if path.stem in MATERIALS:
            wardrobe(path.stem,path.parent.name=='humanoid_leggings').save(path)
