"""Loot and crafting components. Separate silhouettes for pearls, reagents,
carvings and drops that share recipes or come from the same region."""
from pixel_tools import (
    Tile, INK, CLEAR, WHITE, GOLD, STEEL, COPPER, BONE, WOOD, EBONY, RED, FLAME,
    VIOLET, ROSE, BLUE, ICE, AZURE, JADE, MOSS,
)
from plate_armor import PEARL, OLIVE, ROCK, NAVY, frost, moss
from staff_art import mint
from provision_art import cap, morsel, TAN

NAMES = set((
    'abyssal_pearl dusk_pearl leviathan_heart_pearl sanguine_bead mana_gel bog_gland '
    'voltaic_jelly_sac mycelial_dew star_barnacle_ambergris caldera_slag_core living_seedpod living_bramble '
    'astral_ley_shard aura_shard everfrost_shard fulgurite_shard master_steel coral_edge_fang '
    'ember_tuft wildbloom_petal galeclaw_plume sky_feather storm_feather drowned_quill '
    'cinder_ash geode_grit glimmer_dust hollow_dust hourglass_sand star_dust '
    'abyssal_iron_plate stonehorn_plate mossback_scute shadow_pelt rime_fur skyray_membrane '
).split())


def gems(p,name):
    if name in ('abyssal_pearl','dusk_pearl','sanguine_bead'):
        abyss = name=='abyssal_pearl'
        blood = name=='sanguine_bead'
        mat = NAVY if abyss else RED if blood else BONE
        tint = VIOLET if abyss else RED if blood else MOSS
        x,y,r = (14,18,11) if blood else (15,16,13)
        p.orb(mat,x,y,r)
        p.fill(mat[2] if not abyss else mat[1],x-r+2,y+2,x-1,y,x+r-2,y-7,x+r-2,y+4,x,y+r-4,x-r+4,y+6)
        p.fill(mat[3],x-r+3,y+6,x-2,y+7,x+5,y+3,x+r-3,y-4,x+r-2,y+1,x+5,y+8,x,y+9)
        p.line(tint[3],x-6,y+r-5,x+1,y+r-3,x+7,y+6,x+r-2,y+1,w=2)
        p.line(tint[4],x+1,y+r-3,x+7,y+6)
        p.line(mat[5],x-8,y-4,x-5,y-7,x-2,y-7,w=2)
        p.oval(WHITE,x-7,y-7,x-4,y-4)
        if blood:
            p.rim(GOLD[0],18,1,29,12,w=4)
            p.rim(GOLD[3],19,2,28,11,w=2)
            p.line(GOLD[5],19,6,22,2,26,2)
        elif abyss:
            p.line(ICE[3],x-4,y-9,x+3,y-10)
            p.line(ICE[3],x+2,y+5,x+8,y)
        else:
            p.line(GOLD[5],7,22,8,24,13,26)
    elif name=='leviathan_heart_pearl':
        for x,y in ((6,12),(9,8),(15,7),(21,8),(25,12)):
            p.oval(GOLD[1],x-5,y-5,x+5,y+6)
            p.oval(AZURE[1],x-4,y-4,x+4,y+5)
            p.line(GOLD[5],x-4,y-2,x-1,y-5,x+3,y-4)
            p.line(AZURE[3],x,y-2,15,20,w=2)
        p.fill(GOLD[0],2,18,13,15,28,17,28,23,20,29,11,29,3,24)
        p.fill(GOLD[2],2,19,27,19,26,23,20,28,11,28,4,23)
        p.oval(AZURE[0],3,17,27,23)
        p.orb(ICE,15,18,7)
        p.oval(ICE[5],11,14,15,17)
        p.line(GOLD[5],2,20,7,23,12,22,16,25,22,22,25,23,29,19,w=2)
        p.line(GOLD[4],12,23,13,27)
    elif name in ('mana_gel','voltaic_jelly_sac'):
        electric = name=='voltaic_jelly_sac'
        mat = ROSE if electric else VIOLET
        p.fill(mat[0],2,23,6,17,6,11,11,6,20,5,25,11,28,13,28,19,30,26,23,29,13,26,6,28,2,27)
        p.fill(mat[2],3,24,7,17,7,11,12,7,19,6,24,11,27,13,26,19,29,25,23,28,13,25,5,27)
        p.fill(mat[1],6,24,10,21,23,16,26,14,25,20,22,24,15,23,12,22)
        p.line(mat[3],3,24,10,21,15,23,24,20,27,15,w=2)
        p.line(mat[4],4,22,7,16,8,11,13,7,20,6)
        p.line(mat[5],10,12,14,8,w=3)
        p.line(mat[4],18,27,24,27,28,24)
        if electric:
            p.cord(ROSE,13,9,10,5,14,3,18,7,22,4,26,6,w=2)
            p.line(VIOLET[5],18,9,17,14,11,16,15,19,10,24,w=2)
            p.line(WHITE,16,14,11,16,15,19)
        else:
            for x,y in ((16,18),(10,16),(19,11),(22,21)):
                p.glint(ICE,x,y)
    elif name=='bog_gland':
        for x,y in ((11,16),(20,17),(15,21)):
            p.orb(OLIVE,x,y,8)
        p.cord(OLIVE,13,15,18,6,22,3,28,6,27,11,23,9,w=2)
        p.cord(OLIVE,20,5,14,4,9,6,9,9,w=2)
        p.line(MOSS[4],7,14,13,10,17,8)
        p.line(MOSS[2],9,25,9,19,17,11,20,6)
        p.glint(BONE,13,18)
    elif name=='mycelial_dew':
        p.oval(MOSS[1],3,18,28,28)
        p.oval(MOSS[2],6,19,26,27)
        for x,y in ((7,10),(24,10),(5,17),(25,17)):
            cap(p,TAN,x,y)
        p.fill(JADE[1],15,1,23,14,22,19,19,23,12,23,8,18,9,12)
        p.fill(JADE[3],15,3,22,14,21,18,18,22,12,21,9,17,11,11)
        p.fill(JADE[4],15,4,17,10,12,16,10,15)
        p.line(WHITE,11,15,12,11,15,6)
        p.line(JADE[5],13,20,17,21,21,17,w=2)
        cap(p,BONE,14,22)
    elif name=='star_barnacle_ambergris':
        p.fill(NAVY[0],2,14,5,7,13,4,21,6,28,10,26,19,29,23,23,26,16,29,6,26)
        p.fill(STEEL[2],3,14,6,8,13,5,22,7,27,12,24,17,27,22,20,26,12,27,5,24)
        p.fill(ICE[2],3,13,15,8,24,9,26,12,16,19,12,18,9,23,5,19)
        p.line(ICE[4],4,15,9,10,15,9,19,10,w=2)
        p.line(ICE[4],5,20,11,16,15,18,23,12,w=2)
        for x,y in ((8,12),(18,7),(22,21)):
            p.fill(GOLD[2],x-5,y-1,x-1,y-1,x,y-5,x+2,y-1,x+5,y-1,x+2,y+1,x+3,y+5,x,y+2,x-3,y+4,x-2,y+1)
            p.glint(GOLD,x,y,3)
    elif name=='caldera_slag_core':
        p.orb(EBONY,15,16,13)
        for x,y in ((15,6),(9,14),(22,10),(11,23),(21,22)):
            morsel(p,EBONY,x,y,6)
        for pts in ((7,8,15,10,20,16,28,14),(3,20,12,18,16,22,20,16),(16,22,17,28)):
            p.line(FLAME[1],*pts,w=4)
            p.line(FLAME[3],*pts,w=2)
            p.line(FLAME[5],*pts)
    elif name=='living_seedpod':
        p.orb(OLIVE,15,16,13)
        p.fill(MOSS[1],5,24,9,11,16,6,26,3,21,14,20,20,11,29)
        p.fill(WOOD[0],9,28,12,14,18,8,24,4,22,14,16,21)
        p.line(GOLD[2],12,22,15,15,20,11,w=4)
        p.line(GOLD[5],12,21,15,15,19,11)
        p.line(MOSS[4],6,18,10,10,17,6,24,4,w=2)
        p.line(MOSS[5],9,25,12,13,18,7,24,4)
        p.line(MOSS[3],10,27,19,20,23,13,24,5,w=2)
    elif name=='living_bramble':
        p.cord(WOOD,14,28,6,24,5,15,11,7,22,5,27,11,25,18,19,20,16,16,19,13,22,15)
        for x,y,dx,dy in ((6,20,-5,3),(8,11,-5,-3),(14,7,-2,-5),(22,6,3,-4),(26,13,4,-1),(21,19,2,5)):
            p.fill(WOOD[2],x-2,y+1,x+dx,y+dy,x+2,y-1)
            p.line(BONE[3],x,y,x+dx,y+dy)
        mint(p,15,27)


def shards(p,name):
    if name=='astral_ley_shard':
        p.rim(GOLD[2],1,10,30,22,w=2)
        p.fill(AZURE[0],8,29,9,10,21,1,23,18)
        p.fill(AZURE[2],9,27,10,11,20,3,21,18)
        p.fill(AZURE[4],10,26,10,11,20,3,15,12)
        p.fill(AZURE[1],16,12,20,4,21,17)
        p.line(WHITE,11,10,20,3,15,12,12,10)
        p.line(GOLD[4],2,18,3,21,11,21,22,17,29,12,w=2)
        p.dot(GOLD,6,21)
        p.dot(GOLD,25,15)
    elif name=='aura_shard':
        p.fill(VIOLET[0],2,28,6,11,25,2,29,8,24,23,13,29)
        p.fill(VIOLET[2],3,27,7,11,25,3,28,8,23,22,12,28)
        p.fill(VIOLET[3],4,25,10,17,7,11,25,4,21,12,24,14,12,25)
        p.line(VIOLET[5],6,12,25,3,17,13)
        p.line(VIOLET[4],4,25,26,9,w=4)
        p.line(WHITE,4,25,26,9,w=2)
        p.glint(VIOLET,13,19,4)
    elif name=='everfrost_shard':
        frost(p,16,2,6,26)
        for s in (-1,1):
            x = 15 if s<0 else 16
            p.fill(ICE[1],x,27,x+s*11,19,x+s*13,10,x+s*9,9,x+s*5,16)
            p.fill(ICE[3],x,27,x+s*9,19,x+s*12,11,x+s*8,12)
            p.line(ICE[5],x,25,x+s*10,10)
            p.line(ICE[4],x+s*3,27,x+s*11,23,w=4)
            p.line(WHITE,x+s*4,26,x+s*12,21)
        frost(p,13,18,4,12)
    elif name=='fulgurite_shard':
        p.fill(PEARL[1],1,29,7,19,5,13,20,2,12,15,20,13,25,6,29,4,25,18,15,20,10,27)
        p.fill(PEARL[3],3,28,9,19,6,13,18,4,11,15,19,15,28,6,24,17,14,19,10,25)
        p.line(PEARL[5],4,26,11,17,8,13,18,5,w=2)
        p.line(VIOLET[5],11,17,23,16,28,6,w=2)
        p.glint(PEARL,11,17)
    elif name=='master_steel':
        p.fill(NAVY[0],2,21,17,4,27,7,30,14,15,29,1,26)
        p.fill(STEEL[2],2,21,18,5,27,8,29,14,15,28,2,25)
        p.fill(ICE[4],2,21,17,5,27,8,14,24)
        p.fill(BLUE[2],14,24,27,8,28,14,15,27)
        p.line(WHITE,2,21,14,24,15,28)
        p.line(WHITE,4,19,17,5,26,7)
        p.jewel(BLUE,15,14,4,5)
        p.glint(ICE,15,14,3)
    elif name=='coral_edge_fang':
        for pts in ((15,12,13,5),(18,11,20,3),(20,12,26,5),(20,14,28,13)):
            p.cord(RED,*pts)
        p.fill(BONE[0],3,30,3,19,9,11,16,8,22,10,20,16,9,23)
        p.fill(BONE[3],4,28,5,18,11,11,16,9,21,11,19,16,9,21)
        p.fill(BONE[4],4,27,6,16,12,11,18,10,11,17)
        p.line(WHITE,5,23,9,15,16,11,w=2)


def plumes(p,name):
    if name=='ember_tuft':
        p.fill(COPPER[0],2,25,5,17,1,19,5,10,12,6,20,8,18,2,26,7,29,13,
               25,18,29,26,25,23,23,28,20,21,14,24,13,30,8,27,9,21)
        for x,y,w in ((1,21,3),(3,25,5),(11,28,6),(20,25,3)):
            p.line(FLAME[2],x,y,x+3,y-6,x+6,y-8,23,11,23,8,w=w)
            p.line(FLAME[3],x,y,x+3,y-6,x+6,y-8,23,11)
        p.line(FLAME[3],19,3,25,9,26,13,19,17,w=3)
        p.line(GOLD[4],7,21,13,14,20,12,23,9)
        p.line(GOLD[5],11,16,15,13)
    elif name=='wildbloom_petal':
        p.fill(ROSE[0],3,29,5,22,4,15,8,9,15,5,26,3,28,11,25,21,18,25,10,25)
        p.fill(ROSE[2],4,28,6,22,5,16,9,10,16,6,25,4,27,12,24,20,18,24,10,24)
        p.fill(ROSE[3],6,25,9,17,15,12,17,14,25,6,26,15,14,23)
        p.fill(ROSE[4],6,25,7,19,13,15,15,17,23,12,20,19,14,22)
        p.line(BONE[4],4,28,12,20,w=3)
        p.line(ROSE[5],4,28,22,10)
        p.line(ROSE[4],6,14,13,7,24,5)
    elif name in ('galeclaw_plume','sky_feather','storm_feather','drowned_quill'):
        gale=name=='galeclaw_plume'
        sky=name=='sky_feather'
        storm=name=='storm_feather'
        mat=PEARL if gale else ICE if sky else EBONY if storm else AZURE
        p.fill(mat[0],4,27,3,18,6,12,8,16,10,8,16,5,16,8,22,3,29,2,28,9,25,12,29,11,
               23,18,26,18,21,22,16,22,17,25,9,25)
        p.fill(mat[2],5,26,4,17,6,14,8,19,12,9,15,7,15,10,23,4,28,3,26,9,21,14,26,13,
               20,18,23,19,16,21,12,20,15,24,8,23)
        p.fill(mat[3],5,25,6,17,8,21,11,13,14,11,14,14,22,6,27,4,20,13,15,16)
        p.line(mat[4],7,22,12,12,15,9)
        p.line(mat[3],10,21,20,20)
        p.line(BONE[3] if gale else mat[4],2,29,25,6,w=2)
        p.line(mat[5],2,29,22,9)
        if storm:
            p.fill(GOLD[3],24,5,19,13,23,12,9,23,15,16,10,17)
            p.line(GOLD[4],23,7,14,15,20,14,10,22)
        elif gale:
            p.fill(WHITE,4,14,8,19,11,7,13,13,21,4,18,12,24,11,14,19,21,23,10,21,7,18)
            p.line(BONE[3],20,6,27,3,26,7)
            p.line(STEEL[3],12,17,18,16,21,14)
            p.line(WOOD[3],2,28,6,24,11,27,w=2)
        elif sky:
            p.line(WHITE,4,25,1,21,7,24,4,17,9,23,16,24,w=2)
            p.line(ICE[5],8,23,25,6)
        else:
            p.fill(ICE[1],24,15,28,24,26,27,22,27,20,24)
            p.fill(ICE[3],24,17,27,24,25,26,22,25)
            p.line(ICE[5],24,21,23,25,25,25)


DUSTS = {'cinder_ash':EBONY,'geode_grit':TAN,'glimmer_dust':ICE,'hollow_dust':VIOLET,
         'hourglass_sand':GOLD,'star_dust':ROSE}


def heap(p,name,mat):
    shadow = name in ('cinder_ash','hollow_dust')
    p.fill(mat[0],1,24,5,17,9,16,11,12,16,9,20,10,24,16,28,18,30,24,23,27,12,28)
    p.fill(mat[1] if shadow else mat[2],2,23,8,17,11,16,15,10,20,12,23,17,29,22,24,25,14,27)
    p.fill(mat[2] if shadow else mat[3],3,23,9,18,16,10,19,12,15,18,13,24,7,25)
    p.line(mat[3] if shadow else mat[4],5,22,12,16,15,11,19,10,w=2)
    for i,(x,y) in enumerate(((7,22),(15,16),(20,14),(12,20),(19,20),(14,24),(5,24),(24,22),(21,25))):
        p.spot(mat[1] if i%2 else mat[2],x-1,y+1)
        p.spot(mat[3 if shadow else 5],x+1,y,x,y)
        if name=='cinder_ash':
            p.spot(FLAME[2],x,y+1,x-1,y)
            if i%3==0:
                p.spot(FLAME[4],x,y)
        if name in ('star_dust','glimmer_dust'):
            p.line(mat[4],x+1,y-2,x+2,y-2)
    if name=='geode_grit':
        for x,y,r in ((9,14,4),(17,11,6),(19,21,5),(26,17,3),(7,22,3)):
            morsel(p,GOLD,x,y,r)
            p.line(BONE[5],x-r+1,y,x,y-r+1)
    elif name=='star_dust':
        p.jewel(ROSE,16,15,6,9)
        p.glint(BONE,16,15,7)
        p.fill(WHITE,10,15,15,14,16,9,17,14,22,15,17,16,16,21,15,16)
    elif name=='hollow_dust':
        p.line(VIOLET[2],11,17,21,12,22,8,19,6,15,8,w=3)
        p.line(VIOLET[3],7,22,15,17,21,19,w=2)
        p.line(VIOLET[2],17,24,21,22,28,24,w=2)
    elif name=='glimmer_dust':
        p.glint(ICE,14,15,3)
        p.glint(ICE,23,19)
        p.glint(ICE,10,22,1)
    elif name=='hourglass_sand':
        p.line(GOLD[5],8,23,15,14,18,12,w=2)
        p.line(TAN[3],19,16,22,20,27,22)
        p.spot(GOLD[5],5,27,8,28,24,26,26,25,19,24)


def hides(p,name):
    if name=='abyssal_iron_plate':
        p.fill(EBONY[0],3,9,27,2,30,6,28,25,4,29,1,25)
        p.fill(AZURE[1],4,10,26,3,29,6,27,23,4,27,2,25)
        p.fill(STEEL[2],4,10,26,3,25,14,4,26)
        p.line(STEEL[4],3,16,4,10,26,3)
        for x,y in ((7,12),(24,7),(6,24),(24,20)):
            p.dot(STEEL,x,y)
        p.line(AZURE[4],9,21,14,12,20,8,18,13,22,13,13,19,20,19,16,22)
    elif name=='stonehorn_plate':
        for x,y in ((19,4),(10,8),(23,12),(15,12),(12,17)):
            p.fill(ROCK[1],x-7,y+11,x-5,y+2,x+1,y,x+6,y-2,x+5,y+5,x,y+8)
            p.fill(ROCK[3],x-6,y+9,x-4,y+3,x+5,y-1,x+4,y+4,x,y+6)
            p.line(ROCK[5],x-6,y+8,x-4,y+3,x+1,y+1)
            p.line(ROCK[1],x-4,y+10,x+2,y+7,x+5,y+5)
            p.line(ROCK[4],x-3,y+6,x+3,y+3)
        p.fill(BONE[2],3,30,5,21,10,18,14,18)
        p.line(BONE[5],4,28,7,21,12,19,w=2)
    elif name=='mossback_scute':
        p.fill(OLIVE[0],3,30,2,17,9,8,20,3,27,6,29,15,23,24,15,26)
        for x,y in ((9,19),(18,18),(24,12),(15,10)):
            p.fill(OLIVE[2],x-5,y,x-2,y-5,x+4,y-4,x+5,y+1,x,y+6,x-5,y+4)
            p.line(OLIVE[4],x-5,y+4,x-5,y,x-2,y-5,x+4,y-4)
        moss(p,10,10)
        moss(p,17,6)
        moss(p,23,7)
        moss(p,7,23)
    elif name in ('rime_fur','shadow_pelt'):
        mat = PEARL if name=='rime_fur' else EBONY
        p.fill(mat[2],3,23,5,13,12,5,23,3,28,8,27,21,16,25,6,28)
        for x,y in ((13,4),(19,4),(10,9),(18,10),(24,7),(9,16),(16,15),(23,15)):
            p.fill(mat[2],x-8,y+12,x-5,y+4,x-7,y+4,x,y,x+4,y,x+6,y+9,x+3,y+7,
                   x,y+13,x-1,y+8,x-5,y+13,x-4,y+8)
            p.fill(mat[3],x-6,y+9,x-1,y+2,x+4,y+1,x+5,y+7,x+2,y+4,x,y+10,x,y+6,x-4,y+10,x-3,y+6)
            p.line(mat[4],x-4,y+6,x+1,y+1,x+4,y+1)
            if mat==PEARL:
                p.line(WHITE,x-5,y+9,x+1,y+3,w=2)
                p.line(PEARL[4],x-2,y+7,x+1,y+5)
            else:
                p.line(VIOLET[1],x-3,y+8,x,y+5,w=2)
    elif name=='skyray_membrane':
        p.fill(ICE[1],2,30,5,14,4,10,8,6,12,6,24,2,30,4,25,8,25,12,29,17,23,16,20,19,18,29,15,24,9,23)
        p.fill(ICE[3],4,27,8,10,26,4,23,9,27,15,21,16,17,25,12,21,9,21)
        p.fill(ICE[4],10,13,16,17,16,24,10,20,6,23)
        for pts in ((2,30,8,9,17,5,29,3),(8,9,19,10,29,17),(8,9,15,16,18,28)):
            p.line(STEEL[2],*pts,w=3)
            p.line(STEEL[5],*pts)
        p.jewel(STEEL,8,9,3,4)


def draw(name):
    p = Tile()
    if name in DUSTS:
        heap(p,name,DUSTS[name])
    else:
        gems(p,name)
        shards(p,name)
        plumes(p,name)
        hides(p,name)
    if not p.image.getbbox():
        raise ValueError(name)
    return p.finish()
