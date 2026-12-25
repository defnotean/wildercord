"""Held weapon geometry, drawn from point to socket. Separate materials are
forged to different thicknesses. The flat inventory sprites live in blade_school
and staff_art so their silhouettes can stay legible in a sixteen-pixel slot.
"""
import forged_weapon_art as smith
from inscription_art import mix
from regalia_art import SCHOOLS, rgb

INK = rgb('151023')
BONE = rgb('fff6cf')
STEEL = rgb('a2b9d0')

# s = silver edge, e = enamel, c = crystal, g = metal, d = dark, r = ribbon.
BLADES = {
    'ember': (
        '.........s.....', '........ss.....', '.......sse.....', '......ssec.....',
        '......seec.....', '.....seeec.....', '.....seeecc....', '....seeeccc....',
        '....seecee.....', '.....seecee....', '.....seeeee....', '....seeeec.....',
        '...seececc.....', '....seeecc.....', '.....seeec.....', '.....seeec.....',
        '....seeecc.....', '.....seeec.....', '...g.seeec.g...', '...ggseeecgg...',
        '...ggggcgggg...', '.gg.gcccccgg...', 'g.gggeeegg.gggg', 'c....ggggg....c',
    ),
    'gale': (
        '............s..', '...........ss..', '..........sss..', '.........sees..',
        '........seecs..', '........seec...', '.......seecc...', '.......secc....',
        '......seecc....', '......secc.....', '.....seecs.....', '.....seecs.....',
        '.....scees.....', '.....scees.....', '.....scees.....', '.....seecs.....',
        '......secs.....', '......secs.....', '.s....scs....s.', '.ss...gcg...ss.',
        '..sgs.gcg.gsg..', 's..sggcccgss..s', '.ggggsgcccgsgg.', '...ssgggggss...',
        '.....ssgss.....',
    ),
    'stone': (
        '....sgsgsgs....', '...ssggggses...', '..seeeeegess...', '..sseeeecess...',
        '..sseeeeeces...', '..sseeeccses...', '..sseeceees....', '...sesceess....',
        '....ssceess....', '....geeccsg....', '...gsscessg....', '...ssseesssg...',
        '...sseeecees...', '...sceeecess...', '...sceeecess...', '...sseecsess...',
        '...sseceesss...', '...ssceesess...', '....seeeees....', '.....sgggs.....',
        '..gggsgcgsggg..', '.gggggcccgssss.', '.gggsggcggsggg.', '..gggsgggsggg..',
        '.....sgggs.....',
    ),
    'rime': (
        '.......s.......', '.......s.......', '......cs.......', '......scs......',
        '......scs......', '.....gcccg.....', '......scs......', '......scs......',
        '......scs......', '.......c.......', '.......c.......', '......scs......',
        '......scs......', '.....scccs.....', '......scs......', '......scs......',
        '.s....scs....s.', '..ss..scs..ss..', '...sgsscssgs...', 's...sscscs....s',
        '.ssgggcccgsgss.', '.ggsscccccssgg.', '...sgcccccgs...', '.sssgggcgggsss.',
        '.....sscss.....', '....s..g..s....',
    ),
    'thunder': (
        '............c..', '...........sc..', '..........scc..', '.........sccc..',
        '........sccg...', '.......sccg....', '......scccg....', '.....sccccgggg.',
        '....sgggccccc..', '........sccc...', '.......sccc....', '......sccc.....',
        '.....sccc......', '....sccggggg...', '...sgggcccc....', '......sccc.....',
        '......scc......', '......sc.......', '.g....gcg....g.', 'gg...gcg...ggg.',
        '..ggggcccgsgg..', 'ggggggcccgggggg', '.gg..ggcgg..gg.', '....ggggggg....',
    ),
    'verdant': (
        '.........s.....', '........sss....', '.......scs.....', '......sccs.....',
        '......sces.....', '.....scees.....', '.....sceec.....', '....sceecs.....',
        '....seeecs.....', '...seceees.....', '....seeecc.....', '....seeeecs....',
        '.....seceec....', '......secec....', '.....ceees.....', '....seccs......',
        '.....eces......', '......ecs......', '...rr..ecs..rr.', '..rrrrgcgrrrr..',
        '..errrgrgrrre..', 'ceeergggggrreec', '.ceerrrggrrrec.', '....regrger....',
        '......ege......',
    ),
    'hollow': (
        '.......s.......', '.......s.......', '......ds.......', '......dcd......',
        '......dcd......', '.....eced......', '......dcd......', '.......c.......',
        '...............', '.......d.......', '......dcd......', '......cdc......',
        '......gcg......', '......dc.......', '.......d.......', '...............',
        '...............', '.......c.......', '......dcd......', '..d...dcd...d..',
        '..dd..dcd..dd..', '..dcd.dee.dcd..', '.d.dddeceddd.d.', '..dddeccceddd..',
        '....deccced....', '.dcd.dgcgd.dcd.', '..dd...g...dd..',
    ),
    'starlit': (
        '.......s.......', '......scs......', '......ses......', '.....sees......',
        '.....seees.....', '.....seees.....', '....secees.....', '.....seees.....',
        '.....seges.....', '.....scecs.....', '.....seces.....', '.....seees.....',
        '.....seees.....', '.....seees.....', '.....seces.....', '.....scecs.....',
        '.....seges.....', '.....seees.....', '.....seees.....', '.g....ses....g.',
        '.gg...gcg...gg.', '.egg.ggsgg.gge.', '..eggggcgggge..', '...gggcccgsg...',
        '....gggcggg....', '.....egege.....',
    ),
    'hourglass': (
        '.......s.......', '.......s.......', '.......s.......', '.......g.......',
        '.......g.......', '.......g.......', '.......g.......', '.......g.......',
        '.......g.......', '.......g.......', '.......g.......', '.......g.......',
        '.......g.......', '.......g.......', '.......g.......', '.......g.......',
        '......gg.......', '......ggg......', '..ggggggggggg..', '.gg.gcccccg.gg.',
        '.g...gcccg...g.', '.g....gcg....g.', '.g.....c.....g.', '.g....gcg....g.',
        '.g...gcgcg...g.', '.gg.gcccccg.gg.', '..ggggggggggg..', '.....gcgcg.....',
    ),
    'crimson': (
        '.........c.....', '........ec.....', '........ces....', '.......cees....',
        '......cees.....', '.....cees......', '....scees......', '....scees......',
        '.....scees.....', '.....seces.....', '......seces....', '......seecs....',
        '.......seecs...', '.......scees...', '......scees....', '.....scees.....',
        '.....seces.....', '......secs.....', 'd.....ses.....d', 'ddd...scs...ddd',
        'dccdd.gcg.ddccd', 'deceedgccdeeced', 'dddeeeccceeeddd', 'd.d.degcged.d.d',
        '..d...dgd...d..',
    ),
    'tide': (
        '..........ss...', '.........sccs..', '........scccs..', '........sc.es..',
        '........sc.scs.', '........cc.ecs.', '.......sc..cs..', '......sc..cs...',
        '......scccs....', '.....ssccs.....', '.....sccs......', '....scs..ss....',
        '....scs.scss...', '....scs..scs...', '....scs..scs...', '.....sccscs....',
        '.....ssccs.....', '.....gscs......', '...gg.gsg.gg...', '..g..ggcgg..g..',
        '..gsggcccgsgg..', '...ggccsccgg...', '....ggccsgg....', '.....ggcgg.....',
    ),
    'iron': (
        '......sgs......', '......sgs......', '......sgs......', '.....ssss......',
        '.....ssess.....', '.....ssess.....', '.....ssess.....', '.....ssess.....',
        '.....ssess.....', '.....ssess.....', '.....ssess.....', '.....ssess.....',
        '.....ssess.....', '.....ssess.....', '.....ssess.....', '.....ssess.....',
        '.....ssess.....', '.....ssess.....', '.....ssess.....', '.....sdeds.....',
        '.....sdeds.....', '.g...sdeds...g.', '.ggggggcgggggg.', '.gssgggcgggssg.',
        '.d...ggcgg...d.', '.....ggggg.....',
    ),
    'dune': (
        '...........g...', '...........gg..', '...........gg..', '...........gsg.',
        '..........gssg.', '.........gsssg.', '.........gssg..', '........gsssg..',
        '.......gsssg...', '......gsssg....', '.....gsssg.....', '....gsssg......',
        '....gsccg......', '.....gscg......', '.....gscg......', '......gsg......',
        '......gsg......', '......gsg......', '..g...gcg......', '..sgg.gcg......',
        '..gggggcgggggg.', '....gggrrrrgg..', '.....rrgrrrr...', '.....rrgr.rrr..',
        '.....r.g..rrr..', '.......g...rrr.',
    ),
    'echo': (
        '....c.....c....', '....cs...sc....', '....ce...ec....', '....ce...ec....',
        '....ce...ec....', '....ce...ec....', '....ce...ec....', '....ce...ec....',
        '....ce...ec....', '....ce...ec....', '....ce...ec....', '....ce...ec....',
        '....ce...ec....', '....ce...ec....', '....ce...ec....', '....ce...ec....',
        '....cg...gc....', '....cgg.ggc....', '...sggcccggs...', '..sgcceeeccgs..',
        '.sgceegeeecgs..', '..sgcceeeccgs..', '...sggcccggs...', '....ggggggg....',
        '....ssgggss....',
    ),
    'dawn': (
        '.......s.......', '......scs......', '......scs......', '......scs......',
        '......scs......', '.....scccs.....', '.....scccs.....', '.....scccs.....',
        '.....sgcgs.....', '.....sgcgs.....', '.....sgcgs.....', '.....sgcgs.....',
        '.....sgcgs.....', '.....sgcgs.....', '.....sgcgs.....', '.....sgcgs.....',
        '.....sgcgs.....', '.....scgcs.....', '.g..ssgggss..g.', '..g..ggcgg..g..',
        '...ggggcgggg...', '.g..gcccccg..g.', 'gggggccsccggggg', '...gggcccgsg...',
        '.g.ggggcgggg.g.', '..g..ggggg..g..', 'g...g..g..g...g',
    ),
    'venom': (
        '..........c....', '..........cc...', '.........sec...', '.........sec...',
        '........seec...', '.......seec....', '......seeec....', '.....seeec.....',
        '.....secc......', '.....sescc.....', '.....se.c......', '.....ssec......',
        '......ssec.....', '......seec.....', '.......sec.....', '.......sec.....',
        '..gg...sec.....', '.ggcgg.se......', '.gcggggsec.....', '.g...gggec.....',
        '..g....geg.....', '..gggggggggg...', '...gggggg...g..', '.....gggggggg..',
        '.....ggggg.....', '......ggg......',
    ),
}

SPECIAL = {
    'oathkeeper':'51f5ff', 'lumenedge':'ffd43c', 'fetchblade':'ff414c',
    'bulwark_maul':'ce79ff', 'crucible_maul':'ff853f', 'skyrend_glaive':'83dfff',
    'leviathan_glaive':'4effd7', 'tide_cleaver_harpoon':'a3eef8',
    'sovereign_halberd':'54fff0', 'eclipse_twinblade':'c193ff',
}


def edge(name):
    return rgb((SCHOOLS | SPECIAL)[name])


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
}


FOCUSES = {
    'fire': (
        '.....c.....', '......cc...', '......cc...', '....c.cccg.',
        '....cccccg.', '...gcccgcg.', '..ggcccccg.', '..gggccgg..',
        '...ggcgg...', '....ege....',
    ),
    'frost': (
        '.....c.....', '....scs....', '....scs....', '...scccs...',
        '...scccs...', '..gcccccg..', '...gccc....', '...gggg....',
        '....ggg....', '....ege....',
    ),
    'earth': (
        '...ccsc....', '..ceggcec..', '.eccsgccce.', '.eeeggceee.',
        '.sseeeeggs.', '..ssseeess.', '...ssggg...', '....gcg....',
        '.....g.....', '....ege....',
    ),
    'arcane': (
        '.....c.....', '...gcccg...', '...gcccg...', '..gcccccg..',
        '..gccgccg..', '..gcccccg..', '...gcccg...', '....gcg....',
        '....ggg....', '....ege....',
    ),
    'storm': (
        '.......cc..', '......ccc..', '.....ccc...', '....cccg...',
        '...gccccgg.', '..ggcccccgg', '.....ccc...', '....ccc....',
        '....cc.....', '....ege....',
    ),
    'wind': (
        '...ccccg...', '..ccggccc..', '.cgccggc...', 'cgcg..gccc.',
        'cgeg.ecg.c.', 'cgegeggg.c.', '.ccgcecceg.', '..gggccgg..',
        '....ggg....', '....ege....',
    ),
    'life': (
        '.......c...', '......ecg..', '.....cecg..', '.....cecg..',
        '....ccg....', '.c..ce.....', '.gccegcg...', '..gcgcggc..',
        '...ggcgg...', '....ege....',
    ),
    'void': (
        '....eee....', '..eeddddee.', '.eddgccgdd.', '.ddgccccgd.',
        'gggccdccggg', '.ddgccccgd.', '..ddgccgd..', '...eedde...',
        '....gcg....', '....ege....',
    ),
    'time': (
        '.ggggggggg.', '..gcccccg..', '..g.ccc.g..', '..g..c..g..',
        '..g..g..g..', '..g..c..g..', '..g.ccc.g..', '..gcccccg..',
        '.ggggggggg.', '....ege....',
    ),
    'blood': (
        '.....c.....', '.....c.....', '....ecg....', '...ecccg...',
        '...ecccg...', '..ecccccg..', '..geccceg..', '..eggcggg..',
        '...eggge...', '....ege....',
    ),
}

GREATER = {
    'fire': (
        '.......c.....', '.......cc....', '......ccc....', '..g...ccc.g..',
        '..cg.gcccgcc.', '.cccecccgcc..', '.ccccgccccc..', '.ccccggcccc..',
        '.ccgccccccg..', '.gcgcccccg...', '..ggccscggg..', '..ggggcggg...',
        '...ggcccgg...', '....egcge....', '.....ege.....',
    ),
    'frost': (
        '......c......', '..c...c...c..', '..cc..c..cc..', '...cc.c.cc...',
        '....ccccc....', '..c..ccc..c..', '...cccccc....', 'scccccccccccs',
        '...cccccc....', '..c..ccc..c..', '....ccccc....', '...cc.c.cc...',
        '..cs..c..sc..', '.....gcg.....', '.....ege.....',
    ),
    'earth': (
        '......c......', '.....cccg....', '..g..gccg..g.', '..cgcgccgcgc.',
        '.gcgcgccgcgcg', '.gcccgccgccc.', '.eggcccccggg.', '..sgggcgggs..',
        '..ssggcggss..', '...ssgggss...', '...essggse...', '....gegeg....',
        '.....gcg.....', '.....gcg.....', '.....ege.....',
    ),
    'arcane': (
        '....ggggg....', '..ggg........', '.gg..........', '.g.....c.....',
        '..gg....ccc..', '.gg...ccccc..', '.gg..cccsccc.', '.gg...ccccc..',
        '.gg...ccc....', '.gg....c.....', '..ggg....ggg.', '...ggggggg...',
        '....gggcg....', '.....gcg.....', '.....ege.....',
    ),
    'storm': (
        '...ss..cc....', '..sssseeccs..', '.gssseecccss.', '.sssscccssee.',
        'sseeeccceeess', 'ggggcccccccgg', '.ggggcccccgg.', '......cccg...',
        '.....cccg....', '....ccc......', '....cc.......', '...sc.gc.....',
        '..cc.ggg.....', '....ggcgg....', '.....ege.....',
    ),
    'wind': (
        '.....ccccc...', '....ccggccc..', '....cg..egcc.', '...cc.cgc.ec.',
        's..cg.cc..cg.', 'ss.ccgg..ccc.', '.ssggccccgg..', '.sssgggcgsss.',
        '..sssggcgss..', '.ssssgggsss..', '.sssggg.ssss.', '..ss.ggg.ss..',
        '...s.egcge.s.', '....g.g.g....', '.....ege.....',
    ),
    'life': (
        '.....ccc.....', '...cecccce...', '..ceeeeececc.', '.cccceggcecc.',
        'eccecccecccec', 'cceeggeeegcec', '.cgegcccgegc.', '..eeeegggee..',
        '..c.egge.e...', '....eegge....', '...ceggegc...', '..cgeeggeec..',
        '....egcge....', '.....gcg.....', '.....ege.....',
    ),
    'void': (
        '...eeeeee....', '..eddd..de...', '.edd....d.e..', '.ed.....c.de.',
        'ed....cgc..dd', 'ed.....c...de', 'ed.........de', '.ed.......de.',
        '.eed......de.', '..eed.....ed.', '...eeggdeed..', '....eeegee...',
        '....geceg....', '.....gcg.....', '.....ege.....',
    ),
    'time': (
        '....ggcgg....', '..ggg.g.ggg..', '..g...g...g..', '.g.c..g..c.g.',
        'gg...gg....gg', 'g.....gg....g', 'gc....cg...cg', 'g....g......g',
        '.g.c.....c.g.', '..g...g...g..', '..ggg.g.ggg..', '....ggggg....',
        '.....grg.....', '...rrgggrr...', '.....ege.....',
    ),
    'blood': (
        'd...........d', 'dd.........dd', 'edd..c....dde', 'eccd.ccc.dcce',
        'eccdccccdccce', 'egccgcccgccge', 'edgggcccgggde', 'd..eggcccge.d',
        '...eegccge...', '...deggcgd...', '....degcd....', '.....gcg.....',
        '.....gcg.....', '.....ggg.....', '.....ege.....',
    ),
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
            z = {'s':.33,'e':.47,'g':.61,'d':.72,'c':.74,'r':.34}[ch]*thick
            mat = {'s':'edge','e':'shaft','g':'metal','d':'wrap','c':'crystal','r':'ribbon'}[ch]
            parts.append(smith._b((8+l,top+b,8-z),(8+r,top+t,8+z),mat))
    return parts


def staff_build(element, greater, handle):
    parts = list(handle)
    stamp = (GREATER if greater else FOCUSES)[element]
    step = .55 if greater else .61
    height = 14.42 + len(stamp)*step
    parts += stamp_boxes(stamp,height,step,1.29 if greater else 1.15)
    if greater:
        for y in (7,8,11.4,12.3):
            parts.append(smith._b((7.3,y,7.22),(8.7,y+.28,8.78),'metal'))
        parts.append(smith._b((7.22,.21,7.04),(8.78,.7,8.96),'crystal'))
    return parts,height


def grip():
    return [
        smith._b((7.05,.0,7.05),(8.95,1.35,8.95),'metal'),
        smith._b((7.45,.34,6.94),(8.55,1,9.06),'crystal'),
        smith._b((7.32,1.35,7.32),(8.68,5.7,8.68),'wrap'),
        *[smith._b((7.2,y,7.2),(8.8,y+.33,8.8),'metal') for y in [1.35,3.1,5.32]],
    ]


def master_build(name):
    stamp = BLADES[name]
    step = .58 if name not in ('iron','stone','echo') else .64
    height = 5.58 + len(stamp)*step
    thickness = 1.42 if name in ('stone','iron') else 1.0
    return grip()+stamp_boxes(stamp,height,step,thickness),height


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
        if name in SCHOOLS:
            display.update(smith.view(48,34,[-1.62,5.32,-.48],.72))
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
            'ribbon': 'wildercord:block/staff_gem_blood',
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
    master_armory(g)


def master_armory(g):
    # Use the same authored stamps and thicknesses on the articulated rig.
    # The grip is centred on the palm. The blade runs down local -Z.
    from PIL import Image
    materials = ('shaft','wrap','metal','ribbon','edge','crystal')
    atlas = Image.new('RGBA',(256,512))
    collection = {}
    for row, name in enumerate(sorted(SCHOOLS)):
        metal = 'silver' if name in ('rime','iron','echo','starlit','gale','tide','stone') else 'gold'
        for column,texture in enumerate((f'forge_{name}_shaft', 'staff_ebony','staff_'+metal,
                                          'staff_gem_blood','skyrend_glaive_edge',f'forge_{name}_crystal')):
            with Image.open(g.ASSETS / f'textures/block/{texture}.png') as source:
                assert source.size==(32,32)
                atlas.paste(source,(32*column,32*row))
        boxes,length = master_build(name)
        # A full draw is slightly longer than a player sword. Keep the
        # guard clear of the fingers and retain the point of every fork.
        blade = []
        for (x,y,z),(x2,y2,z2),mat,_ in boxes:
            def grip(at):
                return (3.12-at)*(1.06 if at<=3.12 else 24.25/(length-3.12))
            box = ((z-8)*1.12,-grip(y),(8-x2)*1.28,(z2-z)*1.12,grip(y)-grip(y2),(x2-x)*1.28)
            assert min(box[3:])>0 and 2*(box[3]+box[5])<32 and box[4]+box[5]<32
            blade.append([materials.index(mat),*[round(v,4) for v in box]])
        collection[name] = dict(row=row,boxes=blade)
    import json
    g.save(atlas,g.ASSETS / 'textures/entity/master_rig/armory.png')
    path = g.ASSETS / 'rigs/master_blades.json'
    path.write_text(json.dumps(collection,separators=(',',':'))+'\n',encoding='utf8',newline='\n')
