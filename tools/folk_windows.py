"""Undressed work rig for the lower city. Leave the crown of the
head, hands and shoulders clear for the moving tools and cloth in
WindowDress. Only the layers below the apron are in this mesh.
"""
from folk_art import SWATCH, S, HAND
from folk_city import citizen, A, F, K
from folk_motion import Motion, hold
from folk_palette import weave


# Shop colour family and the four choices for main cloth and lapels.
HOUSES = (
    (5, ('berry', 'carmine', 'hide', 'mulberry'), ('ochre', 'brass', 'berry', 'gold')),
    (7, ('blue', 'indigo', 'sea', 'violet'), ('white', 'blue', 'gold', 'sea')),
    (3, ('jade', 'sea', 'sage', 'moss'), ('paper', 'gold', 'moss', 'sage')),
    (8, ('violet', 'mulberry', 'berry', 'indigo'), ('violet', 'brass', 'gold', 'berry')),
)


def tailor(index):
    family, cut = divmod(index, 4)
    trade, main, trim = HOUSES[family]
    shirt = ('paper', 'white', 'indigo', 'white')[cut]
    p = citizen(trade, cut, width=(1.047, .98, .944, 1.005)[cut],
                brow=(1, 6, -2, 2)[family], smile=1 if cut in (0, 3) else 0,
                age=cut == 2, shirt=shirt, boots=('belt', 'indigo', 'coal', 'belt')[family],
                hair=('short', 'curl', 'short', 'wave')[cut], bearded=cut == 0 and family != 3)
    p.role = p.rig.name = 'sill_' + str(index)
    p.rig.stem = 'folk/' + p.role
    p.swatches[A] = (4, tuple(SWATCH[m] for m in main))
    p.swatches[F] = (6, tuple(SWATCH[m] for m in trim))
    if cut == 2:
        p.swatches[K] = (2, tuple(SWATCH[m] for m in ('grey', 'chestnut', 'silver', 'raven')))
    # A narrow placket and turned back cuffs leave the palms open.
    p.body.box(A, 0, 17.8, 0, 8.98*p.width, 8.22, 6.134)
    p.body.box(F, 0, 17.66, -3.116, .868, 8.14, .38)
    for s in S:
        x = HAND*s
        arm = p.arms[s]
        arm.box(A, x, 20.657, 0, 4.17, 3.387, 4.716, rz=3*s)
        arm.box(F, x, 19.37, 0, 4.349, .587, 4.872)
        arm.box(shirt, x, 17.262, -.04, 4.177, 1.449, 4.437)
        p.fore[s].box(shirt, x, 16.16, 0, 3.621, 1.936, 3.982)
        p.fore[s].box(F, x, 15.311, 0, 3.796, .696, 4.119)
        p.legs[s].box(F, 2.09*s, 5.676, .05, 3.961, .711, 4.062)
        p.legs[s].box('gold', 3.655*s, 4.847, -1.992, .733, .879, .399)
        if cut in (1, 3):
            p.skirt.box(A, 3.199*s, 9.946, 1.536, 3.544, 6.653, 4.643, rz=10*s)
            p.skirt.box(F, 3.819*s, 6.982, 1.526, 3.813, .758, 4.744, rz=10*s)
    for i in range(3):
        p.trim.box('brass', -.038, 15.3+2.19*i, -3.331, .649, .598, .367)
    p.bend_knees()
    # The server clock supplies the live gestures. Include base clips
    # for a viewer inspecting the rig in isolation.
    m = Motion(p, hold(7, 19), hold(5, 17), step=21+cut, pace=1.07, phase=.13*cut)
    a = m.work(3.6)
    m.arms(a, 1, {.31: hold(15, 47), .64: hold(21, 41)})
    m.turn(a, 'head', {.27: (13, 2, 5), .63: (-4, -11, 0)})
    m.soften(a)
    return p


def write(g):
    for i in range(16):
        p = tailor(i)
        weave(p.rig, p.swatches).write(g)
