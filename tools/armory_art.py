"""Forged icons and in-hand profiles, authored tip first. One unit is a smith's half-block
in the model's 16-unit coordinate space. The same stamped profile drives both views."""
from PIL import Image, ImageDraw
import forged_weapon_art as smith
from inscription_art import mix
from regalia_art import SCHOOLS, rgb

INK = rgb('151023')
BONE = rgb('fff6cf')
BRASS = rgb('e9a149')
STEEL = rgb('a2b9d0')
# The left and right boundaries of each successive section, looking point up.
# The centre channel may bend from the hilt. Each guard has two offsets, measured
# up the blade at the inner and outer shoulders. Negative offsets hook down.
BLADES = {
    'crimson':   ([(3,4),(1,4),(0,3),(-1,3),(-2,2),(-2,1),(-3,1),(-2,2)], (0,-2), 'fang'),
    'dawn':      ([(-1,1),(-2,2),(-2,2),(-3,3),(-2,2),(-2,2),(-3,3),(-2,2)], (1,3), 'sun'),
    'dune':      ([(4,5),(1,5),(-1,5),(-3,4),(-3,3),(-2,2),(-2,2),(-1,2)], (-1,-3), 'sand'),
    'echo':      ([(1,2),(0,2),(-1,2),(-2,2),(-2,2),(-2,2),(-3,2),(-2,2)], (0,0), 'fork'),
    'ember':     ([(-2,-1),(-2,1),(-3,2),(-2,3),(-2,2),(-3,2),(-3,3),(-2,2)], (1,2), 'fang'),
    'gale':      ([(-5,-4),(-5,-2),(-4,-1),(-4,0),(-3,1),(-3,1),(-2,2),(-2,1)], (-1,1), 'wind'),
    'hollow':    ([(0,1),(-2,2),(-3,3),(-3,3),(-2,2),(-2,2),(-3,3),(-3,3)], (-1,-3), 'rift'),
    'hourglass': ([(-2,2),(-3,3),(-2,2),(-1,1),(-1,1),(-2,2),(-3,3),(-2,2)], (0,0), 'sand'),
    'iron':      ([(-2,1),(-3,2),(-3,3),(-3,3),(-3,3),(-3,3),(-3,3),(-3,3)], (0,-1), 'forge'),
    'rime':      ([(0,1),(-1,2),(-2,3),(-1,2),(-2,3),(-3,3),(-2,2),(-2,2)], (1,4), 'fork'),
    'starlit':   ([(-1,1),(-2,2),(-1,1),(-1,1),(-2,2),(-2,2),(-2,2),(-3,3)], (1,-1), 'sun'),
    'stone':     ([(-3,2),(-4,3),(-4,3),(-4,3),(-4,3),(-3,3),(-3,3),(-3,3)], (0,1), 'forge'),
    'thunder':   ([(3,4),(0,3),(-2,2),(-4,1),(-2,3),(-1,2),(-3,1),(-2,1)], (1,-2), 'wind'),
    'tide':      ([(2,3),(0,3),(-2,2),(-3,1),(-3,1),(-3,2),(-2,3),(-1,2)], (-1,2), 'wind'),
    'venom':     ([(-3,-2),(-3,0),(-2,2),(-1,3),(-1,3),(-2,2),(-3,1),(-2,2)], (0,3), 'fang'),
    'verdant':   ([(0,1),(-2,2),(-3,3),(-4,4),(-3,3),(-3,3),(-2,2),(-1,1)], (2,3), 'wind'),
    'oathkeeper':([(-1,1),(-2,2),(-3,3),(-3,3),(-3,3),(-3,3),(-3,3),(-2,2)], (0,-2), 'forge'),
    'lumenedge': ([(-1,1),(-2,2),(-2,2),(-2,2),(-2,2),(-2,2),(-3,3),(-3,3)], (0,2), 'sun'),
    'fetchblade':([(-1,1),(-2,2),(-3,3),(-3,3),(-3,3),(-3,3),(-3,3),(-2,2)], (0,1), 'fang'),
}

SPECIAL = {
    'oathkeeper':'51f5ff', 'lumenedge':'ffd43c', 'fetchblade':'ff414c',
    'bulwark_maul':'ce79ff', 'crucible_maul':'ff853f', 'skyrend_glaive':'83dfff',
    'leviathan_glaive':'4effd7', 'tide_cleaver_harpoon':'a3eef8',
    'sovereign_halberd':'54fff0', 'eclipse_twinblade':'c193ff',
}


def edge(name):
    return rgb((SCHOOLS | SPECIAL)[name])


def blade_icon(name, jewel):
    """Lay out an enamelled edge at native GUI resolution, avoiding rotation resampling."""
    profile, (inner, outer), kind = BLADES[name]
    color = edge(name)
    metal = STEEL if name in ('iron','stone','rime','echo','starlit','gale','tide','hollow') else BRASS
    base = mix(INK, color, .36 if name!='iron' else .43)
    highlight = mix(color, BONE, .67)
    im = Image.new('RGBA',(32,32))
    p = ImageDraw.Draw(im)

    def pos(i, n):
        return (27 - 2*i + n, 4 + 2*i + n)
    # The tip tapers and the lit edge follows the curvature of the cutting side.
    left = [pos(i,a) for i,(a,b) in enumerate(profile)]
    right = [pos(i,b) for i,(a,b) in enumerate(profile)]
    mid = [pos(i,(a+b)//2) for i,(a,b) in enumerate(profile)]
    t = min(30, mid[0][0]+2), max(1, mid[0][1]-2)
    left[0] = tuple(min(30,max(1,v)) for v in left[0])
    right[0] = tuple(min(30,max(1,v)) for v in right[0])
    mid[0] = tuple(min(30,max(1,v)) for v in mid[0])
    ring = [t] + left + [(9,22)] + right[::-1] + [t]
    p.line(ring,INK,3,joint='curve')
    p.polygon(ring,base)
    p.polygon([t]+left+mid[::-1],mix(color,STEEL,.3))
    p.line([t]+left,highlight)
    p.line([t]+right,mix(color,INK,.25))
    p.line(mid,INK,2)
    p.line(mid[1:],color)
    if kind in ('forge','rift','sun'):
        for i in (2,4,6):
            x,y = mid[i]
            p.line((x-1,y-1,x+1,y+1),highlight)
    if kind=='rift':
        p.polygon([(24,5),(24,10),(20,13),(20,10)],(0,0,0,0))
    if kind=='fork':
        p.line((18,7,11,14,11,17),INK,3)
        p.line((18,7,11,14,11,17),color)
    if kind=='wind':
        p.line((18,20,22,16,23,12),color)
        p.point((18,20),BONE)
    if kind=='sand':
        p.line((14,14,17,17,21,13,21,10),metal)
    for w,c in [(5,INK),(3,base),(1,mix(metal,INK,.27))]:
        p.line((3,28,11,20),c,w)
    for k in (4,7):
        p.line((k-1,30-k,k+1,32-k),metal)
    for s in (-1,1):
        a,b = 10+s*4+inner,21+s*4-inner
        x,y = 10+s*7+outer,21+s*7-outer
        tip = (x+2,y-2) if kind in ('fang','fork') else (x,y)
        line = [(10,21),(a,b),(x,y),tip]
        for w,c in [(5,INK),(3,mix(metal,INK,.22)),(1,mix(metal,BONE,.43))]:
            p.line(line,c,w,joint='curve')
        if kind in ('sun','forge','sand'):
            jewel(p,x,y,2,color,1)
    if kind=='sun':
        for x,y in [(13,7),(24,16),(7,10)]:
            p.line((x-1,y,x+1,y),metal)
            p.line((x,y-1,x,y+1),BONE)
    gem = rgb('71ffb2') if name=='fetchblade' else color
    jewel(p,10,21,4,gem,1)
    jewel(p,3,28,3,gem,.15)
    return im


# Rows describe the blade facing the player, from the finial towards the grip.
# Instead of warping a generic axe, each head is carved with its own negative space.
STAMPS = {
    'sovereign_halberd': (
        '........s........',
        '.......sgs.......',
        '.......sgs...s...',
        '..s....sgs...ss..',
        '.s.....sgs..seg..',
        'ssgggggggggseegs.',
        '...eeggcgggeeees.',
        '.....gcgcg.geees.',
        '.....ggcgg..gees.',
        '......ggg....ges.',
        '.......g......gs.',
        '.......g.......s.',
    ),
    'crucible_maul': (
        '.......gcg.......',
        '....ggggggggg....',
        '..sgddcccccddgs..',
        '.sggddgcccgddggs.',
        '.sggdegcgcgedggs.',
        '.sggddgcccgddggs.',
        '..sgddcccccddgs..',
        '....ggggggggg....',
        '.....dgcgcgd.....',
        '......dgggd......',
    ),
    'eclipse_twinblade': (
        '............s....',
        '...........ss....',
        '..........ses....',
        '.........sec.....',
        '........seec.....',
        '.......seec......',
        '......seec.......',
        '......sec........',
        '.....secg........',
        '.....seg...gg....',
        '......gggggg.....',
        '.......gcg.......',
    ),
    'bulwark_maul': (
        '......sssss......',
        '.sss.ggggggg.sss.',
        'sdddgsddcddsgddds',
        'sggggsdcccdsggggs',
        'sdddgsccgccsgddds',
        'sggggsdcccdsggggs',
        'sdddgsddcddsgddds',
        '.sss.ggggggg.sss.',
        '......ggggg......',
    ),
    'skyrend_glaive': (
        '.............s...',
        '...........sss...',
        '..........ses....',
        '.........secs....',
        '........seecs....',
        '.......seecs.....',
        '......seecs......',
        '.....sseecs......',
        '.......secs......',
        '......sees.......',
        '.....sseg...s....',
        '.......ggggg.....',
        '.......gcg.......',
    ),
    'leviathan_glaive': (
        '........s........',
        '.......scs.......',
        '......scccs......',
        '.....sccccc..s...',
        '....seccces.ss...',
        '....seccceese....',
        '...seecccees.....',
        '....seecees......',
        '....seeces.......',
        '.....seeeg...g...',
        '......ggggggg....',
        '.......gcg.......',
    ),
    'tide_cleaver_harpoon': (
        '........s........',
        '.......sss.......',
        '......ssgss......',
        '.....ssecess.....',
        '.....seecees.....',
        '....sseeceess....',
        '...ssssecessss...',
        '...ss..scs..ss...',
        '...s...sgs...s...',
        '.......sgs.......',
        '......ggggg......',
        '.......gcg.......',
    ),
}

# Separate stamps for the elemental focuses. The socket is the middle of the final row.
FOCUSES = {
    'fire': (
        '......g....', '.....gcg...', '..g..gcg...', '..cg.gccg.g',
        'g.gggcccg.g', 'gggcccccggg', '.ggcccccgg.',
        '.gggcccgg..', '..eggcgge..', '...ggggg...', '....ege....'),
    'frost': (
        '.....c.....', '....gcg....', '..g.gcg.g..', '...ggcgg...',
        '.gggcccggg.', 'ccccccccccc', '.gggcccggg.', '...ggcgg...',
        '..g.gcg.g..', '....gcg....', '....ege....'),
    'earth': (
        '...eeeee...', '..eggggge..', '.egcgcgcge.', 'eggcccccgge',
        'egccgggccge', 'egcccgcccge', 'eggcccccgge',
        '.eggcccgge.', '..eggggge..', '...eegee...', '....ege....'),
    'arcane': (
        '.....g.....', '....gcg....', '....gcg....', '...ggcgg...',
        '.gggcccggg.', 'gcccccccccg', '.gggcccggg.', '...ggcgg...',
        '....gcg....', '....gcg....', '....ege....'),
    'storm': (
        '......ggcg.', '.....ggcg..', '....ggcg...', '...ggcg....',
        '..ggccgggg.', '.ggcccccg..', 'ggggcccg...', '....gcg....',
        '...gcg.....', '..gcgg.....', '.cg.ege....'),
    'wind': (
        '....ggggggg', '..gggccccg.', '.ggcccgg...', 'ggccgg.....',
        'gcgg...ggg.', 'gg..gggccg.', 'ggggccgg...',
        '.ggggg.....', '..gg..gg...', '...gggg....', '....ege....'),
    'life': (
        '.....gg....', '....gcg....', '....gcg...g', 'g...gcg..gg',
        'gg..gcg.gcg', 'gcg.ggg.gcg', 'gccggggccg.', '.ggccgccg..',
        '...ggcgg...', '....gcg....', '....ege....'),
    'void': (
        '....ggg....', '..gggc.....', '.ggg.......', 'ggg.....c..',
        'ggc....ccc.', 'ggc.....c..', 'gggc......g', '.gggcccgggg',
        '..gggggggg.', '....gggg...', '....ege....'),
    'time': (
        '.ggggggggg.', '..gcccccg..', '..ggcccgg..', '...ggcgg...',
        '....gcg....', '....ggg....', '...ggcgg...', '..gg.c.gg..',
        '..g.ccc.g..', '.ggggggggg.', '....ege....'),
    'blood': (
        '.....c.....', '....gcg....', '....gcg....', '...gcccg...',
        '..gcccccg..', '.gcccccccg.', '.gcgcccccg.', '.ggcccccgg.',
        '..ggcccgg..', '...ggggg...', '....ege....'),
}


def stamp_boxes(stamp, top, scale, thick=1.0, flip=False):
    """Merge adjacent cells of each material and extrude the rim, crystal and blade
    at different depths. Internal cuts stay open, including the hourglass."""
    width = len(stamp[0])
    assert width % 2 == 1 and all(len(row)==width for row in stamp), stamp
    grid = [list(row) for row in stamp]
    parts = []
    for y,row in enumerate(grid):
        for x,ch in enumerate(row):
            if ch == '.':
                continue
            x1 = x + 1
            while x1 < width and row[x1]==ch:
                x1 += 1
            y1 = y + 1
            while y1 < len(grid) and all(c==ch for c in grid[y1][x:x1]):
                y1 += 1
            for i in range(y,y1):
                grid[i][x:x1] = ['.']*(x1-x)
            l,r = (x-width/2)*scale,(x1-width/2)*scale
            b,t = -y1*scale,-y*scale
            if flip:
                l,r,b,t = -r,-l,-t,-b
            z = {'s':.33,'e':.47,'g':.61,'d':.72,'c':.74}[ch]*thick
            mat = {'s':'edge','e':'shaft','g':'metal','d':'wrap','c':'crystal'}[ch]
            parts.append(smith._b((8+l,top+b,8-z),(8+r,top+t,8+z),mat))
    return parts


def staff_build(element, greater, handle):
    # The engraved haft keeps the existing first-person grip and hand offsets.
    parts = list(handle)
    step = .72 if greater else .6
    parts += stamp_boxes(FOCUSES[element],14.45+11*step,step,1.35 if greater else 1.2)
    if greater:
        for s in (-1,1):
            x = 8 + s*2.1
            parts += [
                smith._b((x-.3,12,7.75),(x+.3,14.45,8.25),'metal'),
                smith._b((x-.46,11.25,7.55),(x+.46,12,8.45),'crystal'),
                smith._b((min(x,8)-.2,14,7.62),(max(x,8)+.2,14.45,8.38),'metal'),
            ]
        parts.append(smith._b((7.22,.21,7.04),(8.78,.7,8.96),'crystal'))
    return parts,21.4


def pole_icon(name, jewel):
    stamp, color = STAMPS[name], edge(name)
    depth = len(stamp)
    palette = {'s':mix(color,BONE,.73), 'e':mix(color,INK,.43),
               'c':color, 'd':mix(INK,STEEL,.23), 'g':BRASS}
    im = Image.new('RGBA',(32,32))
    p = ImageDraw.Draw(im)
    double = name=='eclipse_twinblade'
    for w,c in [(5,INK),(3,mix(INK,STEEL,.28)),(1,BRASS)]:
        p.line((3,28,25,6),c,w)
    for k in range(5,22,4):
        p.line((k-1,30-k,k+1,32-k),BRASS,2)
        p.point((k-1,30-k),BONE)
    if double:
        p.line((11,20,20,11),mix(color,INK,.4),4)
        p.line((11,20,20,11),BRASS,2)
    else:
        jewel(p,3,28,3,color,0)
    for side in range(2 if double else 1):
        pixels = {}
        for j in range(32):
            for i in range(32):
                # Reverse-map at 45 degrees with a little oversampling for narrow prongs.
                u = round((i+j-31)*.62+8)
                v = round((24-i+j)*.56)
                if 0<=u<17 and 0<=v<depth:
                    ch = stamp[v][u]
                    if ch!='.':
                        x,y = (31-i,31-j) if side else (i,j)
                        col = palette[ch]
                        if u<8:
                            col = mix(col,BONE,.19)
                        elif u>9:
                            col = mix(col,INK,.19)
                        pixels[x,y] = col
        for x,y in pixels:
            p.rectangle((x-1,y-1,x+1,y+1),INK)
        for (x,y),col in pixels.items():
            if (x,y-1) not in pixels:
                col = mix(col,BONE,.31)
            p.point((x,y),col)
        cx=round(27-(depth-2)*.9)
        jewel(p,31-cx if side else cx,cx if side else 31-cx, 2 if double else 3,color,.84)
    return im


def grip():
    return [
        smith._b((7.05,.0,7.05),(8.95,1.35,8.95),'metal'),
        smith._b((7.45,.34,6.94),(8.55,1,9.06),'crystal'),
        smith._b((7.32,1.35,7.32),(8.68,5.7,8.68),'wrap'),
        *[smith._b((7.2,y,7.2),(8.8,y+.33,8.8),'metal') for y in [1.35,3.1,5.32]],
    ]


def master_build(name):
    profile, (inner, outer), kind = BLADES[name]
    boxes = grip()
    def box(x,y,w,h,d,material):
        boxes.append(smith._b((8+x-w/2,y,8-d/2),(8+x+w/2,y+h,8+d/2),material))
    for s in (-1,1):
        box(s*1.42,5.5+inner*.25,3.2,.86,1.24,'metal')
        box(s*3.17,5.5+min(inner,outer)*.25,1.12,.86+abs(outer-inner)*.25,1.32,'metal')
        box(s*3.75,5.57+outer*.25,.65,1.8 if kind in ('fang','fork') else .72,1.13,'crystal')
    box(0,5.46,2.66,1.66,1.85,'metal')
    box(0,5.68,1.23,1.18,2.06,'crystal')
    # The blade is eight flared sections with a recessed luminous channel.
    for i,(a,b) in enumerate(reversed(profile)):
        x,w = (a+b)*.245,(b-a)*.49
        y = 7.12 + i*1.8
        if kind=='rift' and i in (4,5):
            for s in (-1,1):
                box(x+s*w*.33,y,w*.34,1.8,.8,'edge')
        else:
            box(x,y,w,1.8,.64,'edge')
            if w>.6:
                box(x,y,w*.63,1.8,.78,'shaft')
                box(x,y,min(.42,w*.35),1.8,.86,'crystal')
    return boxes,21.52


def trial_build(name):
    double = name=='eclipse_twinblade'
    parts = []
    def shaft(y,h,w,mat):
        parts.append(smith._b((8-w/2,y,8-w/2),(8+w/2,y+h,8+w/2),mat))
    if double:
        shaft(10,7,1.26,'wrap')
        for y in [10,11.25,15.25,16.55]:
            shaft(y,.5,1.72,'metal')
        parts += stamp_boxes(STAMPS[name],27,.85,1.45)
        parts += stamp_boxes(STAMPS[name],0,.85,1.45,True)
        return parts,27
    parts += grip()
    shaft(5.7,12,1.2,'shaft')
    for y in [6.5,11,13,15.8,17.2]:
        shaft(y,.5,1.59,'metal')
    if name=='crucible_maul':
        parts += stamp_boxes(STAMPS[name],24.9,.77,3.6)
        return parts,24.9
    parts += stamp_boxes(STAMPS[name],27.9,.86,1.4)
    return parts,27.9


def write(g):
    for name in list(SCHOOLS) + ['eclipse_twinblade','crucible_maul','sovereign_halberd']:
        path = 'master_blade/'+name if name in SCHOOLS else name
        color = edge(name)
        key = 'forge_'+name
        for channel, style in [('crystal','crystal'), ('shaft','brushed')]:
            shade, main, glint = (mix(INK,color,t) for t in (.25,.76,1.0))
            if channel=='shaft':
                shade,main,glint = INK, mix(INK,color,.38), mix(color,STEEL,.5)
            to_hex = lambda p: bytes(p).hex()
            img = smith._material(style,to_hex(shade),to_hex(main),to_hex(mix(glint,BONE,.33)))
            g.save(img,g.ASSETS / ('textures/block/'+key+'_'+channel+'.png'))
        parts,length = master_build(name) if name in SCHOOLS else trial_build(name)
        display = dict(smith.GLAIVE_DISPLAY if name=='sovereign_halberd' else
                       smith.MAUL_DISPLAY if name=='crucible_maul' else smith.HANDHELD)
        if name=='eclipse_twinblade':
            # Keep the player's knuckles between the two points.
            for k,t in (('firstperson',[-1.85,3.8,-1.3]), ('thirdperson',[0,0,0])):
                for hand in ['righthand','lefthand']:
                    display[k+'_'+hand] = dict(display[k+'_'+hand],translation=t)
        display['ground'] = {'rotation':[0,0,0],'translation':[0,2,0],'scale':[.5,.5,.5]}
        display['fixed'] = {'rotation':[0,180,0],'translation':[0,0,0],'scale':[1,1,1]}
        metal = 'silver' if name in ('rime','iron','echo','starlit','gale','tide','stone') else 'gold'
        tex = {
            'shaft': 'wildercord:block/'+key+'_shaft',
            'metal': 'wildercord:block/staff_'+metal,
            'wrap': 'wildercord:block/staff_ebony',
            'crystal': 'wildercord:block/'+key+'_crystal',
            'edge': 'wildercord:block/skyrend_glaive_edge',
            'particle': 'wildercord:block/'+key+'_shaft',
        }
        g.write_json(g.ASSETS / ('models/item/'+path+'_in_hand.json'), {
            'textures': tex, 'elements': smith.elements(parts,length,-45), 'display': display})
        ref = 'wildercord:item/'+path
        g.write_json(g.ASSETS / ('items/'+path+'.json'), {'model': {
            'type': 'minecraft:select', 'property':'minecraft:display_context',
            'cases':[{'when':['gui','fixed','on_shelf','none'],
                      'model':{'type':'minecraft:model','model':ref}}],
            'fallback':{'type':'minecraft:model','model':ref+'_in_hand'}}})
