"""Thirty work costumes for the open windows of Oathhold.

All proportions, garments, hair and embroidery are built here in sixteenths.
Keep the hand and collar pivots in register with LampHands. Tools, loose
objects and the moving face are articulated by the renderer.
"""
from math import cos, sin, radians
from folk_art import Person, SWATCH, SKINS, S, HAND
from folk_city import A, F, K, E
from folk_motion import Motion, hold
from folk_palette import weave

# SillFolk.Job order. Two different patterns per craft. Each keeps four
# independent dye choices for complexion, hair, outer cloth, edge and iris.
BREAD, CLOTH, TEA, IRON, HORSE, INK, FISH, CASH, MUSIC, READER, LUNCH, DANCER, ROWER, BLOOMS, PORTER = range(15)
ROLES = (
    ('copper', 'rouge', 'linen', 'linen', 1.22),
    ('coal', 'silk', 'rose', 'linen', .91),
    ('cloud', 'bay', 'fern', 'linen', .96),
    ('bark', 'merlot', 'wine', 'linen', 1.235),
    ('honey', 'peacock', 'sedge', 'linen', .926),
    ('cloud', 'lapis', 'gold', 'indigo', 1.02),
    ('raven', 'pine', 'sage', 'linen', 1.017),
    ('raven', 'plum', 'purple', 'lilac', 1.185),
    ('cloud', 'orchid', 'purple', 'linen', .91),
    ('coal', 'lapis', 'blue', 'linen', .917),
    ('chestnut', 'rouge', 'linen', 'linen', .91),
    ('coal', 'silk', 'rose', 'silk', .90),
    ('honey', 'sail', 'rouge', 'linen', 1.265),
    ('coal', 'bay', 'fern', 'linen', .974),
    ('raven', 'lapis', 'rouge', 'lapis', .926),
)
WOOL = {
    'rouge': '70192b 941c30 b92338 dd3c48 f17659',
    'linen': 'aa6344 d59560 e8b780 ffdda4 ffefca',
    'silk': '570e29 76102a a61537 c71b42 eb4562',
    'rose': '9d1030 c6183b e12747 fa4a65 ff8490',
    'bay': '173329 24492f 2c5d39 477741 72954e',
    'fern': '364927 577236 809b3a b6c743 e1d976',
    'bark': '1d1320 311f24 4c2c26 673b2c 8c5240',
    'merlot': '39131c 5a1e23 772528 903333 bd4f3d',
    'wine': '431626 782329 943338 b94741 e36452',
    'honey': '9e4620 c87427 e69338 f9b951 ffe18b',
    'peacock': '082432 0c3b41 0b5357 206b68 348886',
    'sedge': '09625f 017e6a 23a38c 61ceb1 95ebc3',
    'lapis': '111638 1c265e 263981 3855ab 667acf',
    'pine': '132029 1c3232 37443b 4c6050 879169',
    'plum': '300f32 50143c 782255 9d326c c64d90',
    'purple': '4e215c 7f2686 9c38a6 c25ac8 e398e3',
    'lilac': '64356b 8d508b ad67a0 ce8ec1 e9b9de',
    'orchid': '2f1337 401940 5d245b 823d85 ae62ac',
    'sail': '121331 192147 233068 334582 5762a8',
    'saffron': 'a45125 da7920 f3a832 ffcd49 fff1a2',
    'polish': '712c24 914527 b95f32 e5883e f8bc66',
    'pearl': 'b88672 d9b193 f3d5b1 ffeac8 fff6e4',
    'claret': '310d21 590f21 840f30 a8133a ca2953',
    'swirl': '110c17 1c1220 271c27 332431 4e3943',
}
RAMPS = {**SWATCH, **WOOL}
METAL = 'saffron'


def dyes(keys):
    return tuple(RAMPS[x] for x in keys)


def tailor(index):
    job, girl = divmod(index, 2)
    locks, coat, trim, shirt, width = ROLES[job]
    if girl:
        width *= .952
    cloth = (coat, ('wine', 'bay', 'pine', 'merlot', 'peacock', 'lapis')[job%6],
             ('orchid', 'silk', 'pine', 'rouge', 'peacock', 'sail')[job%6], coat)
    lining = (trim, 'saffron', ('rose', 'linen', 'fern', 'lapis', 'sedge')[job%5], 'pearl')
    hair = (locks, 'bark', 'copper' if job%3 else 'honey', 'swirl')
    if job in (MUSIC, TEA, INK):
        hair = (locks, 'grey', 'swirl', 'silver')
    swatches = {
        'skin': (0, tuple(SKINS[n] for n in (3, 6, 5, 7))),
        K: (2, dyes(hair)), A: (4, dyes(cloth)), F: (6, dyes(lining)),
        E: (8, dyes(('bark', 'glass', 'jade', 'chestnut'))),
    }
    p = Person('sill_'+str(index), 3, K, A, shirt, 'indigo' if job%3 else 'belt',
               width=width, eye=E, smile=1, face=job*5+girl, bald=True,
               dyes={**WOOL, **{k: v[1][0] for k, v in swatches.items()}})
    p.swatches = swatches
    # Put the neutral expression on its own bone. It remains visible to the
    # viewer in a static model and on sleeping or distant residents.
    skull = p.head.boxes
    p.face.boxes.extend(skull[i] for i in (3, 4, 6, 7))
    skull[:] = [skull[i] for i in (0, 1, 2, 5)]
    head(p, job, girl)
    sleeves(p, job, girl, shirt, width)
    clothes(p, job, girl, width)
    hats(p, job, girl)
    p.bend_knees()
    # Keep working joints, without drawing folded trousers through a
    # floor-length garment. A moving toe or ankle still clears the hem.
    full = job in (TEA, INK) or girl and job in (CLOTH, CASH, DANCER, BLOOMS, READER)
    for name, joint in p.rig.joints.items():
        if full and name.startswith('leg_'):
            joint.boxes.clear()
        if full and name.startswith('shin_') and job != READER:
            joint.boxes.clear()
            side = -1 if name.endswith('left') else 1
            joint.box('hide' if job not in (CLOTH, DANCER) else A, 2.09*side, 2.575, 0, 3.019, 2.457, 3.672)
        if job == DANCER and girl and name.startswith('foot_'):
            side = -1 if name.endswith('left') else 1
            joint.boxes.clear()
            joint.box(A, 2.09*side, 1.165, -.567, 3.364, 1.713, 5.263)
            joint.box(METAL, 2.09*side, 1.967, -1.824, 3.625, .591, 1.564, rx=-11)
            joint.box('belt', 2.09*side, .348, -.549, 3.532, .644, 5.492)
    # The entity faces -Z. Map the artist's left to the actor's right
    # without inverting the winding of clothing or either arm chain.
    for joint in (p.head, p.hair, p.pack, p.trim, p.cape, p.skirt, p.body):
        for box in joint.boxes:
            box["origin"][0] = round(-box["origin"][0] - box["size"][0], 5)
            if "pivot" in box:
                box["pivot"][0] *= -1
                box["rotation"][1] *= -1
                box["rotation"][2] *= -1
    m = Motion(p, hold(7, 19), hold(5, 17), step=20+index%5, pace=1.07, phase=.084*(index%9))
    a = m.work(3.6)
    m.arms(a, 1, {.31: hold(15, 47), .64: hold(21, 41)})
    m.turn(a, 'head', {.27: (13, 2, 5), .63: (-4, -11, 0)})
    m.soften(a)
    return p


def ring(b, mat, x, y, z, r, width, depth=.33, count=8, aspect=1):
    for i in range(count):
        a = radians((i+.5)*360/count)
        b.box(mat, x+r*cos(a), y+r*aspect*sin(a), z, width, 2.22*r*sin(radians(180/count)),
              depth, rz=360*(i+.5)/count)


def bud(b, x, y, z, r=1, mat='rose'):
    for i in range(5):
        a = radians(72*i+9)
        b.box(mat, x+.68*r*cos(a), y+.61*r*sin(a), z-.062*(i%2), 1.14*r, 1.03*r, 1.26*r,
              rx=17, ry=19*i, rz=72*i+17)
    b.box('claret' if mat == 'rose' else 'polish', x, y, z-.485*r, 1.38*r, 1.21*r, .62*r, rz=22)
    b.box(mat, x+.1*r, y+.081*r, z-.845*r, .823*r, .77*r, .43*r, rz=-16)


def head(p, j, girl):
    h, braid = p.head, p.hair
    waves = j in (CLOTH, DANCER, READER, BLOOMS, CASH)
    # Broad unbroken crown with a lower, slightly off-centre fringe.
    h.box(K, 0, 31.19, .09, 9.07, 2.15, 8.85)
    h.box(K, 0, 29.411, 3.181, 8.95, 7.364, 3.06)
    for s in S:
        h.box(K, s*4.19, 29.32, .015, 1.465, 4.37, 7.73, rz=s*5)
        h.box(K, s*4.063, 29.515, -3.795, 1.138, 3.296, 1.448, rx=-8, rz=s*9)
        if j not in (CLOTH, DANCER, READER, BLOOMS, CASH, TEA):
            h.box(K, s*2.83, 30.41, -4.015, 2.083, 1.438, 1.365, rz=-14*s)
        if not girl and j in (BREAD, IRON, INK, FISH, ROWER, MUSIC):
            beard = j != MUSIC
            if beard:
                length = {BREAD: 2.71, IRON: 3.27, INK: 3.173, FISH: 1.049, ROWER: 2.136}[j]
                h.box(K, s*3.651, 25.69, -3.134, 1.543, 4.02, 2.938, rz=s*5)
                h.box(K, s*2.87, 24.02, -3.931, 1.854, length+1.217, 2.679, rz=-s*11)
                h.box(K, s*1.052, 24.3-length*.352, -4.05, 2.457, length, 3.136, rz=s*3)
            if j != INK:
                h.box(K, s*1.454, 26.19, -4.661, 2.842, .687 if j != ROWER else 1.008, 1.25, rz=-s*8)
                h.box(K, s*2.717, 25.77, -4.724, .87, .816, .967, rz=-s*29)
        if j in (MUSIC, TEA):
            h.box(K, s*4.09, 29.984, -3.99, 2.581, 1.169, 1.085, rz=s*19)
            h.box(K, s*4.314, 26.139, 2.1, 1.483, 3.137, 4.415, rz=-s*12)
        if girl and (waves or j == TEA):
            h.box(METAL, s*4.836, 25.58, -.837, .485, .675, .622)
            if j in (CLOTH, DANCER, CASH):
                h.box(METAL, s*4.974, 24.615, -.777, 1.017, 1.108, .811, rz=11)
                h.box('claret', s*4.974, 24.703, -1.233, .484, .652, .233)
            else:
                h.box('sedge', s*4.813, 24.577, -.792, .674, 1.588, .72, rz=17)
    if j == MUSIC and not girl:
        h.box(K, 0, 23.701, -4.227, 2.333, 1.546, 1.188, rx=15)
    if waves or girl and j in (LUNCH, BREAD, IRON, PORTER):
        for s in S:
            span = 5 if girl and waves else 2
            for i in range(span):
                # Squared ringlets in overlaps, turning behind the ears.
                side = 4.34+sin(i*1.84+s)*.564
                h.box(K, s*side, 31.763-i*1.721, -2.68+i*1.437, 2.49, 2.692, 2.977,
                      rz=16*s*(1 if i%2 else -1), rx=12, ry=6*i)
        for i in range(4):
            h.box(K, -3.899+2.138*i, 30.998+1.169*sin(.78*i), -4.208, 2.31, 2.301, 1.659,
                  rx=14, rz=21-i*16)
        if girl and waves:
            long = j in (READER, DANCER)
            for i in range(5):
                side = i-2
                for n in range(4 if long else 3):
                    x = side*2.468+.635*sin(n*1.92+i)
                    y = 29.69-2.68*n-.842*cos(i)
                    z = 3.536+.78*n+.831*cos(i*1.79)
                    braid.box(K, x, y, z, 3.186, 3.561, 3.457, rx=16, rz=17*sin(n+i), ry=18*cos(i+n))
                    if j == READER and (i+n)%4 == 1:
                        braid.box(METAL, x, y-.51, z, 3.38, .736, 3.681, rx=16, rz=17*sin(n+i))
            if j in (DANCER, CLOTH):
                for (x, y, z, r) in [(-4.295,31.91,-3.95,1.15),(-2.395,33.23,-3.62,1),(-5.04,29.952,-3.234,.816)]:
                    bud(h, x, y, z, r)
                h.box(METAL,-4.481,27.782,-2.874,.439,1.671,.541,rz=-7)
                h.box(METAL,-4.731,26.956,-2.987,.824,.749,.684,rz=42)
                h.box(METAL,1.716,32.638,-3.657,1.994,.823,.688,rz=42)
    elif girl:
        h.box(K, 0, 28.682, 4.839, 6.764, 6.315, 3.126, rx=12)
        h.box(K, 1.835, 31.62, 4.227, 4.871, 4.884, 4.598, rx=29, rz=-12)


def sleeves(p, j, girl, shirt, width):
    # The forearm crosses its partner frequently. Leave the inside of the
    # elbow clear. Stack rolled cuffs toward the shoulder, away from grips.
    for s in S:
        x = s*HAND
        arm, wrist = p.arms[s], p.fore[s]
        firm = j in (BREAD, IRON, ROWER)
        loose = j in (CLOTH, TEA, INK, CASH, DANCER, PORTER)
        aproned = j in (BREAD, IRON, FISH, HORSE, BLOOMS)
        under = A if j in (CLOTH, DANCER, CASH, INK, PORTER) else shirt
        if j == DANCER:
            arm.boxes.clear()
            arm.box('skin', x, 19.028, 0, 3.327, 5.722, 3.662)
        arm.box(under, x, 19.947 if j != DANCER else 19.175, 0,
                4.992 if firm else 4.334, 4.294, 4.926, rz=-s*4)
        if j in (TEA, INK, CASH, READER, IRON):
            arm.box(A, x, 21.69, .216, 4.882, 2.385, 5.313, rz=-s*11)
            arm.box(F, x+s*.153, 20.59, .216, 4.89, .45, 5.362, rz=-s*11)
        if j == ROWER:
            for i in range(2):
                arm.box(A, x, 21.339-2.798*i, 0, 5.107, 1.317, 5.01, rz=-s*4)
        if loose:
            rim = 'pearl' if j == CLOTH else METAL
            arm.box(under, x, 17.676, .032, 4.808, 1.263, 5.139)
            wrist.box(under, x, 15.786, .064, 4.826, 2.968, 4.961)
            wrist.box(under, x, 14.992, .081, 5.174, 2.313, 5.277)
            wrist.box(rim, x, 14.306, .068, 5.283, .527, 5.363)
            if j == CLOTH:
                wrist.box('linen', x, 13.618, .169, 5.052, .911, 5.462)
            if j in (DANCER, CLOTH, CASH):
                wrist.box(METAL, x, 12.94, -.076, 3.825, .516, 4.125)
        elif aproned or firm:
            arm.box('pearl', x, 17.943, -.018, 5.129 if firm else 4.582, 1.583, 5.193, rz=s*4)
            arm.box('linen', x, 17.331, -.032, 4.982 if firm else 4.57, .583, 5.249, rz=s*4)
            if firm:
                wrist.box('skin', x, 14.611, .058, 3.898, 3.812, 4.325)
                wrist.box('skin', x, 12.43, -.21, 4.04, 2.964, 4.227)
            if j == IRON:
                wrist.box('belt', x, 15.088, 0, 4.242, 2.907, 4.546)
                for d in S:
                    wrist.box('hide', x, 15.08+d*1.27, 0, 4.346, .38, 4.693)
                    wrist.box('brass', x+s*2.151, 15.08+d*.776, -.65, .235, .411, .479)
        else:
            wrist.box(shirt, x, 15.654, 0, 4.095, 2.443, 4.617)
            wrist.box('pearl', x, 14.53, 0, 4.328, .957, 4.751)
        # Thumb pad and curled fingers around the moving wrist.
        for k in range(3):
            wrist.box('skin', x+s*(k-1)*.874, 12.076, -1.916-.187*(k == 1),
                      .852, 1.906-.334*(k == 2), .938, rx=-14)
        if j == ROWER and s == 1:
            for edge in S:
                wrist.box('sail', x+1.957, 14.327, edge*.535, .159, .45, .843, rx=25*edge)
            wrist.box('sail', x+1.957, 15.224, 0, .16, 2.336, .334)
            wrist.box('sail', x+1.957, 15.638, 0, .162, .336, 1.189)


def pouch(b, s, y, z, material='hide', needles=False):
    x = s*5.174
    b.box('belt', x, y, z, 3.373, 3.838, 1.793, rz=6*s)
    b.box(material, x, y, z-.491, 3.226, 3.562, 1.299, rz=6*s)
    b.box('polish', x, y+.869, z-.969, 3.376, 1.381, .712, rz=6*s)
    b.box('brass', x, y+.322, z-1.42, .779, .748, .288, rz=6*s)
    if needles:
        for n in range(3):
            x1 = x+(n-1)*1.052
            b.box(('hide', 'brass', 'silver')[n], x1, y+2.407, z-.341, .493, 2.875-.26*n, .618, rz=(1-n)*10)
            b.box('iron', x1, y+3.672-.154*n, z-.341, .631, .494, .662)


def hem(b, mat, trim, bottom, width, *, border=True, light=False):
    # Narrow to wide, with the front and rear layers at different lengths.
    # A turned fold instead of a single rectangular bell.
    length = 13.47-bottom
    for n in range(3):
        u = (n+1)/3
        w = 9.5+u*(width-9.5)
        d = 6.936+u*3.586
        y = bottom+length*(1-u)
        b.box(mat, 0, y+length/6, .709, w-.962, length/3+.147, d)
        for s in S:
            b.box(mat, s*(w*.5-.834), y+length/6, .821, 2.369, length/3+.323, d*.711, rz=13*s)
            b.box(mat, s*(w*.42-.713), y+length/6, -d*.402, 2.288, length/3+.39, 2.686, ry=-21*s, rz=s*12)
    for s in S:
        for i in range(2):
            x = 1.215+2.13*i
            angle = 13+i*7
            b.box(mat, s*(x+.822), 13.012-length*.5, -4.076+.258*i,
                  2.026, length-.324, 1.095, rx=10, rz=angle*s)
    if not border:
        return
    b.box(trim, 0, bottom+.548, .691, width-.537, .884, 10.818)
    if light:
        b.box('pearl', 0, bottom-.486, .737, width-.868, 1.296, 10.687)
    for s in S:
        b.box(trim, s*(width*.5-.656), bottom+.641, .683, 2.374, .795, 8.412, rz=13*s)
        b.box(trim, s*(width*.42-.367), bottom+.633, -4.254, 2.559, .716, 2.374, ry=-21*s, rz=s*12)


def sprig(b, x, y, z, flower, leaf='fern', size=1):
    b.box(leaf, x, y, z, .291*size, 2.582*size, .211, rz=-8)
    for s in S:
        b.box(leaf, x+s*.577*size, y-.36*size, z, .511*size, 1.539*size, .217, rz=-s*43)
    if flower:
        b.box(flower, x+.064, y+1.333*size, z, 1.386*size, 1.205*size, .251, rz=39)
        b.box(METAL, x, y+1.442*size, z-.113, .587*size, .631*size, .218)


def clothes(p, j, girl, w):
    torso, b, hemline, fine = p.body, p.trim, p.skirt, p.trim
    thin = j in (CLOTH, DANCER)
    apron = j in (BREAD, TEA, HORSE, IRON, BLOOMS, LUNCH)
    belt = 'belt' if j not in (DANCER, BREAD, CASH) else 'claret'
    exposed = 'skin' if j == DANCER else 'linen' if apron or j in (READER, FISH, MUSIC) else A
    torso.boxes.clear()
    fine.boxes.clear()
    torso.box(exposed, 0, 17.021, 0, 7.718*w, 9.484, 5.868)
    torso.box(exposed, 0, 21.227, .018, 9.217*w, 3.781, 6.113)
    if j == DANCER:
        torso.box(A, 0, 19.222, -.086, 8.414, 3.734, 6.234)
        torso.box('claret', 0, 17.56, -.184, 8.269, .631, 6.337)
        torso.box(A, 0, 14.049, 0, 8.131, 1.017, 6.26)
    else:
        if j == ROWER:
            for n in range(4):
                torso.box(A, 0, 21.877-2.377*n, -.116, 9.61*w, 1.151, 6.679)
                torso.box('pearl', 0, 20.688-2.377*n, -.115, 9.611*w, 1.229, 6.652)
        else:
            torso.box(A, 0, 17.963, .916, 8.999*w, 8.289, 5.693)
            if j not in (MUSIC, READER, IRON, FISH):
                torso.box(A, 0, 16.855, -1.197, 8.768*w, 6.59, 4.244)
        for s in S:
            strap = j in (BREAD, IRON, HORSE, MUSIC, ROWER, FISH)
            mat = ('belt' if j in (MUSIC, FISH, HORSE) else A)
            if strap:
                torso.box(mat, s*w*3.022, 18.15, -3.186, 1.283 if j != MUSIC else 1.744,
                          9.055, 1.05, rz=-s*6)
                torso.box(mat, s*3.492*w, 22.841, 0, 1.43, 1.216, 7.19)
                b.box(METAL, s*3.279*w, 19.894, -3.861, .61, .638, .537, rz=12*s)
            else:
                torso.box(A, s*3.33*w, 18.561, -2.025, 2.607, 8.436, 3.284, rz=-s*6)
                torso.box(F, s*1.801, 21.475, -3.381, .689, 4.581, .761, rz=-s*48)
    if j in (BREAD, TEA, LUNCH):
        bib = A if j != TEA else 'linen'
        torso.box(bib, 0, 16.789, -3.369, 7.961*w, 5.029, .852)
        torso.box(bib, 0, 19.076, -3.532, 8.198*w, .763, .843)
    if j in (CLOTH, DANCER, BLOOMS, CASH):
        for s in S:
            b.box(METAL, s*1.412, 22.051, -3.68, .389, 3.201, .362, rz=-s*61)
        b.box(METAL, 0, 21.09, -3.922, 1.261, 1.244, .485, rz=45)
        b.box('gem' if j == CASH else 'pearl', 0, 21.185, -4.193, .611, .58, .226, rz=37)

    if j in (TEA, READER, INK, CASH):
        p.cape.box(A, 0, 15.361, 3.982, 11.133*w, 14.632, 2.472, rx=-6)
        for s in S:
            p.cape.box(A, s*5.412*w, 15.718, 3.248, 2.477, 14.373, 2.793, rx=-8, rz=12*s)
            p.cape.box(F, s*6.256*w, 9.267, 4.61, 2.86, .766, 3.09, rz=11*s)
        p.cape.box(F, 0, 8.747, 4.712, 12.801*w, .721, 2.712)
    if j in (ROWER, PORTER):
        torso.box('rouge', 0, 22.475, 0, 8.371, 2.263, 7.569, rz=6)
        b.box('wine', 2.931, 21.887, -3.768, 2.093, 1.861, 1.584, rz=24)
        b.box('rouge', 3.686, 20.427, -3.983, 1.571, 3.022, .656, rz=25)
        if j == PORTER:
            p.cape.box('rouge', -4.76, 23.183, 5.52, 6.232, 1.514, .691, rz=22, ry=18)
            p.cape.box('wine', -8.188, 24.361, 6.279, 2.188, 1.512, .612, rz=3)
    if j in (TEA, READER, LUNCH, FISH, PORTER):
        x = 1 if j not in (TEA, LUNCH) else -1
        b.box('belt', 0, 18.061, -3.657, 1.165, 12.328, .458, rz=-43*x)
        b.box(METAL, x*2.231, 20.611, -4.004, 1.526, 1.194, .343, rz=-43*x)
    # Outer skirt. Front embroidery lives on the cloth bone, including the
    # underskirt where it peeks through a split panel.
    gown = girl and j in (TEA, CLOTH, CASH, DANCER, BLOOMS, READER)
    if gown:
        floor = {TEA:1.88,CLOTH:1.37,CASH:1.729,DANCER:2.564,BLOOMS:2.236,READER:4.912}[j]
        breadth = 17.094 if j in (CLOTH, CASH, DANCER) else 14.916
        hem(hemline, A, METAL if j != TEA else F, floor, breadth, light=j in (DANCER, BLOOMS, READER))
        if j in (CLOTH, BLOOMS, TEA):
            if j == CLOTH:
                for i in range(4):
                    hemline.box('linen', 1.788+i*.144, 11.697-2.974*i, -4.339-.307*i,
                                2.914+i*1.198, 3.23, .875, rx=6)
                for s in S:
                    hemline.box(A, s*4.067+1.55, 7.268, -4.858, 1.984, 11.293, 1.355, rx=7, rz=14*s)
                for n in range(3):
                    sprig(hemline, .52+n*1.869, 3.521+.448*(n%2), -5.823, 'rose', size=.871)
            elif j == BLOOMS:
                for n in range(3):
                    sprig(hemline, .733+n*1.766, 4.458+.551*(n%2), -5.088, 'rose' if n!=1 else 'saffron', size=.836)
            else:
                hemline.box('linen', 0, 8.323, -4.862, 8.347, 9.579, .657, rx=7)
                for s in S:
                    sprig(hemline, s*1.104, 6.168, -5.566, None, 'bay', 1.167)
        else:
            for s in S:
                col = 'saffron' if j != CASH else 'pearl'
                hemline.box(col, 4.684*s, floor+2.14, -5.01, .571, 2.643, .382, rz=s*11)
                hemline.box(col, 3.811*s, floor+1.137, -5.023, 2, .549, .43)
                hemline.box(col, 3.341*s, floor+2.319, -5.116, .689, .748, .438, rz=34)
    else:
        if j in (INK, PORTER, MUSIC, LUNCH, CASH, TEA):
            hem(hemline, A, F if j in (INK, MUSIC) else METAL,
                2.228 if j in (INK, TEA) else 8.576 if j==LUNCH else 6.841, 13.614)
        else:
            hemline.box(A, 0, 11.929, .09, 9.432*w, 2.453, 6.317)
        if apron and j != LUNCH:
            apron_mat = 'hide' if j in (IRON,HORSE) else A
            hemline.box(apron_mat, 0, 10.74, -3.71, 8.784*w, 5.781, 1.248, rx=9)
            hemline.box(F if j != BREAD else METAL, 0, 8.187, -4.076, 8.895*w, .483, 1.303, rx=9)
            if j == BREAD:
                sprig(hemline, 0, 10.614, -4.871, None, METAL, 1.32)
        for s in S:
            pants = 'pine' if j in (LUNCH, FISH) else 'belt' if j in (BREAD, IRON, HORSE) else 'sail'
            leg = p.legs[s]
            width = 4.54 if j in (BREAD, IRON, ROWER) else 4.193
            leg.box(pants, 2.095*s, 8.38, -.147, width, 6.589, 4.747)
            leg.box('linen' if j == ROWER else 'hide', 2.095*s, 4.849, .03, width-.095, 1.44, 4.368)
            if j in (ROWER, BREAD, IRON):
                leg.box('belt', 2.133*s, 2.328, -.497, 4.131, 3.152, 5.291)
                leg.box('hide', 2.169*s, 1.568, -2.169, 4.226, 1.797, 3.124)
            if j == FISH and s == -1:
                leg.box('straw', -2.264, 6.591, -2.632, 2.471, 2.071, .313, rz=-12)
    belt_width = 9.61*w if not gown else 9.739
    torso.box(belt, 0, 13.618, -.259, belt_width, 1.938, 7.579)
    if j == DANCER:
        for i in range(7):
            x=(i-3)*1.608
            y=13.877+.922*sin(i*1.188)
            b.box(METAL, x, y, -4.283+.035*x*x, 1.913, .332, .372, rz=24*cos(i*1.188))
            b.box(METAL, x+.167, y-.715, -4.682+.035*x*x, .376, 1.431, .267)
            b.box(METAL, x+.232, y-1.363, -4.917+.035*x*x, 1.059, 1.073, .478, rz=21)
    elif j != BREAD:
        b.box(METAL, .413, 13.63, -4.202, 2.659, 2.183, .577)
        b.box(belt, .413, 13.63, -4.538, 1.826, 1.419, .246)
        b.box('polish', -.257, 13.61, -4.703, 1.367, .356, .218)
    if j in (TEA, IRON, MUSIC, READER, CASH, BLOOMS):
        pouch(fine, -1, 12.147, -3.322, 'hide', j not in (TEA, CASH))
    if j == CLOTH:
        for s in S:
            ring(b, METAL, -3.619+s*.711, 13.306, -4.67, .682, .311)
        for s in S:
            b.box(METAL, -4.056, 11.646, -4.893, .34, 3.341, .296, rz=-17+10*s)
        b.box('rose', 5.118, 11.722, -3.732, 3.224, 2.478, 2.379, rz=14)
        for k in range(3):
            b.box('silver', 4.311+k, 13.679, -3.683, .193, 2.436, .232, rz=(1-k)*17)
            b.box(('pearl','saffron','rose')[k], 3.993+1.322*k, 14.825, -3.677, .47, .461, .458)
    if j == FISH:
        pouch(fine, 1, 12.537, -2.543)
    if j == ROWER:
        pouch(fine, 1, 11.925, -2.794, 'belt', True)
    if j == INK:
        ring(b, METAL, -5.207, 12.876, -4.124, 1.512, .419, .424, 12)
        b.box('glass', -5.207, 12.876, -4.06, 2.267, 2.267, .57)
        b.box('pearl', -5.207, 12.876, -4.488, .411, 2.419, .252, rz=24)
        b.box('rouge', -5.421, 13.49, -4.571, .424, 1.193, .147, rz=24)
    if j == LUNCH:
        for s in S:
            b.box('linen', s*3.382, 12.54, 4.556, 7.282, 1.358, 1.463, rz=-s*21)


def feather(b, x, y, z):
    for i in range(7):
        a=19+8*i
        b.box('linen' if i%3 else 'pearl', x-.752*i, y+.721*i-.093*i*i, z+.14*i,
              1.689, 1.203+.121*i, .823, rz=-a+22, ry=5*i)
    b.beam('polish',(x,y-.69,z-.43),(x-4.09,y+.643,z+.225),.271)


def hats(p, j, girl):
    h = p.head
    # Keep the glasses clear of the mobile brows. The lenses have open centres.
    if j in (MUSIC, TEA):
        for s in S:
            x=1.994*s
            metal='saffron' if j==TEA else 'bark'
            ring(h, metal, x, 27.247, -5.196, 1.37, .264, .381, 8, .84)
            h.box(metal, 3.868*s, 27.486, -4.714, 1.429, .322, .423)
            h.box(metal, 4.603*s, 27.549, -2.489, .309, .323, 5.108)
        h.box('saffron',0,27.48,-5.076,1.297,.307,.327)
    if j in (CLOTH, DANCER):
        if not girl:
            h.box(A, 0, 30.842, -.236, 9.867, 1.406, 9.406)
            bud(h, -3.881, 31.364, -4.419, .993)
        return
    if j == BREAD:
        h.box('linen', 0, 31.94, 0, 9.778, 2.506, 9.623, rz=6)
        h.box('pearl', 0, 30.98, -.033, 9.889, .906, 9.679, rz=6)
        for n in range(6):
            a=radians(n*60-19)
            h.box('pearl' if n!=4 else 'linen', 4.081*cos(a)-.613, 34.078+.815*cos(a),
                  3.641*sin(a), 5.306, 3.673, 5.227, rz=15.19+11*cos(a), ry=n*28)
        h.box('pearl', -.452, 35.472, -.04, 7.883, 2.613, 7.902, rz=13, ry=9)
    if j == LUNCH:
        h.box('linen', 0, 31.703, .133, 9.664, 1.184, 9.36, rz=7)
        for i in range(5):
            h.box('pearl', -4.343+i*1.947, 32.317+.833*sin(i*.735), .718,
                  3.116, 2.637, 8.874, rz=29-i*9, ry=7-i*4)
        h.box(A,0,31.261,.227,9.857,.594,9.632,rz=6)
    if j == TEA:
        h.box(K, 1.438, 34.218, 1.684, 5.195, 4.917, 5.183, rx=22, rz=16)
        h.box(K, 1.089, 35.333, 1.853, 4.637, 3.876, 5.299, rx=-12, rz=-11)
        h.box('bay', 1.162, 32.81, 1.447, 5.305, .639, 5.46, rx=9)
        for i in range(6):
            a=radians(i*30-77)
            h.box('fern' if i%2 else 'bay', -4.596-1.26*cos(a), 31.545+2.399*sin(a), -.937+i*.264,
                  3.823, 1.309, 1.682, ry=12*i, rz=-i*30+77)
        h.box(K,-2.191,30.729,-4.628,5.682,1.906,1.494,rz=18)
        h.box(K,2.314,30.887,-4.372,4.904,1.806,1.383,rz=-22)
    if j == IRON:
        h.box('belt', 0, 31.239, -.145, 9.906, 1.876, 9.208, rz=-5)
        for s in S:
            ring(h, METAL, 2.122*s, 31.651-.193*s, -4.785, 1.708, .609, 1.351)
            h.box('iron', s*2.122, 31.657-.193*s, -4.911, 2.692, 2.679, .707, rz=-8)
            h.box('glass', s*2.122, 31.657-.193*s, -5.265, 2.215, 2.164, .185)
            h.box('white', s*2.122-.668, 32.137-.19*s, -5.426, .405, .867, .194, rz=-18)
        h.box('brass',0,31.664,-4.921,1.36,.714,.886)
        ring(h, METAL,-4.693,25.227,.011,.62,.414)
    if j in (HORSE, BLOOMS):
        rim = A if j==HORSE else 'straw'
        for n in range(10):
            angle=n*36
            a=radians(angle)
            radius=4.817 if j==HORSE else 6.645
            h.box(rim,radius*sin(a),31.228+.932*sin(a),-radius*cos(a),
                  3.97 if j==HORSE else 4.949,1.314,2.74 if j==HORSE else 3.67,
                  rz=10.64,ry=-angle)
        h.box(rim,0,31.639,0,10.775,1.12,10.697,rz=8)
        h.box(rim,.384,33.349,.071,9.201,3.612,9.05,rz=5)
        if j == HORSE:
            h.box(A, 2.71, 34.211, -.582, 5.39, 2.39, 7.966, rz=-14)
            h.box(F, 0, 32.309, 0, 9.538, 1.069, 9.308, rz=4)
            feather(h,-3.243,33.824,-3.266)
            if not girl:
                h.box(K,-1.241,25.963,-4.859,2.591,.535,.727,rz=16)
                h.box(K, 1.218, 25.948, -4.862, 2.708, .651, .87, rz=-16)
        else:
            h.box('linen',0,32.649,0,9.639,1.694,9.38,rz=6)
            for i in range(3):
                bud(h,-4.054+i*1.483,32.632+i*.492,-3.653-i*.318,.817,'pearl' if i==1 else 'rose')
            h.box('fern',-5.113,33.515,-2.941,1.269,3.851,.769,rz=42)
    if j in (INK, PORTER, ROWER, FISH):
        tilt = 4 if j in (ROWER, PORTER) else 8
        dark = A if j != FISH else 'lapis'
        h.box(dark,0,31.494,.07,9.979,2.356,9.515,rz=tilt)
        h.box(dark,-.832,33.063,.438,9.476,2.032,9.675,rz=tilt+3)
        if j == INK:
            h.box(A,-.348,34.37,.22,11.967,4.483,10.617,rz=6)
            h.box(METAL,0,31.024,0,10.167,.699,9.594,rz=6)
            for i in range(3):
                h.box(METAL,2.417,34.536,-5.337,.645,3.397,.533,rz=60*i+6)
            h.box(METAL,-3.511,34.231,-5.222,.661,4.531,.289,rz=7)
        elif j == ROWER:
            for i in range(7):
                h.box('lapis' if i%2 else 'sail',-4.244+i*1.399,30.83+.127*i,-4.805,1.396,1.621,.467,rz=5)
        elif j == FISH:
            for s in S:
                h.box(dark,-5.108,29.181+s*.934,3.59,6.518,1.77,1.745,rz=14-14*s,ry=19)
            if not girl:
                h.box(K,2.371,26.004,-4.69,1.516,.551,.813,rz=-11)
        else:
            h.box(A,0,30.846,-4.535,9.786,.922,3.659,rx=4,rz=4)
            h.box(METAL,0,31.286,0,10.119,.409,9.696,rz=4)
            for s in S:
                h.box(METAL,s*.793,32.383,-4.927,1.947,.561,.439,rz=s*17)
    if j == CASH:
        h.box(A,0,32.65,1.734,10.171,2.852,9.349,rx=15,rz=7)
        h.box(A,.69,29.137,4.892,10.491,7.21,3.96,rx=8,rz=7)
        h.box(METAL,0,33.176,-3.331,6.498,.612,1.166,rz=7)
        ring(h,METAL,-1.617,33.308,-4.425,1.013,.437,.816)
        h.box('gem',-1.617,33.308,-4.718,1.363,1.446,.872,rz=39)
    if j == MUSIC:
        # Fold, tip, weighted fringe and crescent on a velvet sleeping cap.
        h.box(F,0,31.805,0,10.024,2.135,9.871,rz=6)
        h.box(A,-.398,33.276,.227,10.12,3.286,9.371,rz=9)
        h.box(A,-2.686,34.886,.249,8.65,2.466,7.526,rz=16)
        h.box(A,-5.436,33.719,.438,5.936,2.399,5.842,rz=36)
        h.box(F,-7.111,31.942,.768,3.281,1.678,3.747,rz=39)
        h.box(METAL,-8.387,30.236,.526,.498,2.844,.549)
        h.box('polish',-8.349,28.536,.559,1.732,2.746,1.691,rz=-7)
        for n in range(3):
            h.box(METAL,-8.83+.51*n,28.171,-.129,.49,2.487,.542,rz=8*n-14)
        for a in range(53,315,21):
            ang=radians(a)
            h.box(METAL,1.066+1.342*cos(ang),33.735+1.434*sin(ang),-4.738,
                  .541-.389*cos(ang),.857,.596,rz=a)
        for i in range(5):
            h.box(METAL,-3.51+i*1.853,31.171+i*.188,-4.99,.793,.366,.265,rz=6)
        for s in S:
            h.box(METAL,3.709,33.371,-4.704,.31,1.515,.507,rz=45*s)
    if j == READER:
        for n in range(3):
            h.box(METAL,-4.434,30.536+n*.517,-3.762,.843,.791,.558,rz=28)


def write(g):
    for index in range(len(ROLES)*2):
        p = tailor(index)
        weave(p.rig, p.swatches).write(g)
