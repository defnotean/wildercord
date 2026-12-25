"""Treasury plate. Jewellery, tools and field materials for the small inventory grid."""
from math import cos, pi, sin
from PIL import Image
from keepsake_art import INK, GOLD, MILK, MOSS, OAK, STEEL, panel, band, canvas
from regalia_art import rgb
from inscription_art import mix

CORDS = {
    'twine_cord': 'c5a274', 'amethyst_cord':'bb73fc', 'echo_cord':'2bdcdd',
    'copper_cord':'ee8e57', 'knot':'db7496', 'breath_sash':'f0cd92',
    'skyray_bridle':'4f86d7', 'cinnamon_harness':'a93c48',
    'cinnamon_bow':'ff7bb3', 'cinnamon_grand_bow':'ff549d',
}
FOCI = {
    'focus_of_echoes':('ed8fff','ring'), 'focus_of_grounding':('8be6b2','rock'),
    'focus_of_haste':('54ffee','wings'), 'focus_of_reprieve':('baacff','glass'),
    'focus_of_resolve':('ffd66a','shield'), 'focus_of_the_deep_well':('3e88d8','well'),
    'focus_of_thrift':('74e96e','coin'), 'leyline_sigil':('93f8ff','sun'),
    'stormglass_relic':('90dbff','arc'), 'rootbound_relic':('c5f170','roots'),
    'astral_lens':('9b82ec','ring'),
}
DIALS = {
    'astrolabe_dial':('ca8fff',-1.1), 'sanctum_wayfinder':('4cf1f2',-1.57),
    'high_meridian_compass':('ffd994',-2.3), 'cooled_kiln_compass':('ff7f4b',-.57),
    'quiet_bell_compass':('73ffcf',2.6),
}
SEALS = {'crucible_seal':('ff8935','horn'),'eclipse_seal':('bc8bff','moon'),
         'leyline_seal':('49fff7','wing'),'ritual_tablet':('bd87e8','mark'),
         'blank_rune':('9da7bc','blank'),'silent':('9889bd','unknown')}
BELLS = {
    'cat_bell_charm':('ff91be','silver'), 'leyline_bell_charm':('8fffe6','gold'),
    'maras_empty_bell':('d87842','empty'), 'forgeheart_censer':('ff623a','smoke'),
    'wisp_lantern':('8bdbff','wisp'), 'marshlight':('edffa4','reed'),
    'crossroads_incense':('c883ff','incense'), 'cave_breather':('99fbd9','filter'),
}
PEARLS = {
    'abyssal_pearl':'676bca', 'dusk_pearl':'bad183', 'leviathan_heart_pearl':'18dbef',
    'sanguine_bead':'e52756', 'mana_gel':'d569ff', 'bog_gland':'9cca50',
    'voltaic_jelly_sac':'ee5aff', 'mycelial_dew':'67eaba', 'star_barnacle_ambergris':'398cf5',
    'caldera_slag_core':'ff852f', 'living_seedpod':'b5e565',
}
SHARDS = {
    'astral_ley_shard':'5fefef', 'aura_shard':'d2aaff', 'everfrost_shard':'92d7ff',
    'fulgurite_shard':'d7a7ff', 'master_steel':'d4e9ff', 'coral_edge_fang':'ff947c',
    'ember_tuft':'f77829', 'wildbloom_petal':'ff84cd', 'galeclaw_plume':'b2eaff',
    'sky_feather':'89d1ff', 'storm_feather':'658bce', 'drowned_quill':'addcf5',
}
DUST = {'cinder_ash':'a06957','geode_grit':'e3a65c','glimmer_dust':'a5ceff',
        'hollow_dust':'a06cf1','hourglass_sand':'f9c456','star_dust':'ee96db'}


def spark(p,x,y,color,n=2):
    p.line((x,y-n,x,y+n),color)
    p.line((x-n,y,x+n,y),color)
    p.point((x,y),MILK)


def cord(name,p,jewel,t):
    col = rgb(CORDS[name])
    light = mix(col,MILK,.63)
    dark = mix(col,INK,.46)
    if name in ('cinnamon_bow','cinnamon_grand_bow'):
        for s in (-1,1):
            panel(p,[(15,14),(15+s*7,17),(15+s*9,29),(15+s*6,26),(15+s*3,29)],dark)
            panel(p,[(15,14),(15+s*10,5),(15+s*14,7),(15+s*13,21),(15+s*8,23)],col)
            p.line((15+s*5,14,15+s*11,11),light,2)
            p.line((15+s*5,16,15+s*11,19),dark,2)
            if name=='cinnamon_grand_bow':
                p.line((15+s*9,7,15+s*12,8,15+s*11,21),GOLD,2)
        jewel(p,15,15,5,GOLD if name=='cinnamon_grand_bow' else col,.62)
        return
    if name in ('breath_sash','knot'):
        band(p,[(9,29),(15,16),(7,10),(10,4),(20,3),(25,9),(18,16),(24,24),
                (20,28),(12,27),(15,17),(23,29)],3,col)
        jewel(p,16,16,4,mix(col,MILK,t*.4),t)
        return
    band(p,[(15,24),(6,16),(4,9),(9,4),(22,4),(27,9),(25,16),(16,24)],4,dark)
    p.line((15,23,7,15,5,9,10,5,22,5,26,9,24,15,16,23),col,2)
    for x,y in ((5,11),(8,6),(13,4),(19,4),(25,7),(26,13),(10,19),(21,19)):
        p.line((x-1,y-1,x+1,y+1),light,2)
    if name=='skyray_bridle':
        band(p,[(6,13),(15,10),(25,13)],2,GOLD)
        jewel(p,15,9,5,col,1)
    elif name=='cinnamon_harness':
        panel(p,[(8,8),(23,8),(21,24),(11,24)],col)
        p.line((9,15,23,15),GOLD,2)
        jewel(p,15,15,4,GOLD,1)
    elif name=='twine_cord':
        band(p,[(12,21),(18,26),(16,29),(12,26),(18,21)],3,col)
    elif name=='copper_cord':
        p.ellipse((10,17,21,28),col,INK)
        jewel(p,15,22,5,rgb('59c6b1'),.64)
    else:
        jewel(p,15,23,7,col,t)
        for x,y in ((6,22),(24,23)):
            spark(p,x,y,mix(col,MILK,t*.62))


def focus(name,p,jewel,t):
    col,shape = FOCI[name]
    col = rgb(col)
    dark = mix(INK,col,.27)
    if shape in ('ring','well','coin','sun'):
        p.ellipse((4,4,27,27),STEEL if shape=='well' else GOLD,INK,2)
        p.ellipse((7,7,24,24),dark,INK,2)
        p.arc((5,5,26,26),183,308,MILK,2)
    if shape=='ring':
        for i in range(6):
            x,y = round(16+11*cos(i*pi/3)),round(16+11*sin(i*pi/3))
            jewel(p,x,y,3,col,.85)
        if name=='astral_lens':
            p.line((9,13,12,17,18,12,21,15),col)
            for x,y in ((9,13),(12,17),(18,12),(21,15)):
                spark(p,x,y,MILK,1)
            return
    if shape in ('rock','shield'):
        panel(p,[(3,7),(16,3),(28,7),(25,21),(16,29),(6,21)],STEEL)
        panel(p,[(6,9),(16,6),(25,9),(22,20),(16,25),(9,20)],dark)
        if shape=='rock':
            band(p,[(2,27),(6,22),(16,25),(25,22),(29,27)],3,OAK)
    if shape=='glass':
        hourglass(p,col,STEEL)
        return
    if shape=='wings':
        for s in (-1,1):
            panel(p,[(15,16),(15+s*14,6),(15+s*13,13),(15+s*8,17),
                    (15+s*11,17),(15+s*5,22),(15,21)],STEEL)
            p.line((15+s*6,16,15+s*11,11),MILK,2)
    if shape=='arc':
        for s in (-1,1):
            band(p,[(15+s*3,5),(15+s*11,9),(15+s*9,14),(15+s*13,18),(15+s*6,26)],2,STEEL)
            band(p,[(15+s*6,13),(15+s*11,16),(15+s*8,20)],1,col)
    if shape=='roots':
        for s in (-1,1):
            band(p,[(15,17),(15+s*9,13),(15+s*8,7),(15+s*12,4)],3,OAK)
            band(p,[(15,17),(15+s*5,25),(15+s*11,28)],2,MOSS)
            band(p,[(15+s*5,23),(15+s*12,20)],2,OAK)
    if shape=='sun':
        for i in range(8):
            x,y = round(16+12*cos(i*pi/4)),round(16+12*sin(i*pi/4))
            jewel(p,x,y,3,col,.76)
    if shape=='well':
        for n in [10,13]:
            p.arc((n,n,31-n,31-n),25,286,col,2)
        return
    if 0<t<1:
        p.arc((1,1,30,30),20,round(20+t*293),col)
    jewel(p,15,16,7 if shape!='coin' else 5,col,t)


def hourglass(p,col,metal):
    for s in (-1,1):
        x = 16+s*9
        band(p,[(x,5),(x,26)],2,mix(INK,metal,.56))
    panel(p,[(7,5),(24,5),(23,10),(17,16),(23,22),(24,26),(7,26),
             (8,22),(14,16),(8,10)],mix(col,STEEL,.5))
    p.polygon([(9,9),(22,9),(16,16)],col)
    p.polygon([(8,25),(16,19),(24,25)],col)
    p.line((16,11,16,20),col)
    for y in (4,27):
        band(p,[(5,y),(26,y)],3,metal)
    p.line((9,7,12,10),MILK,2)
    p.line((12,20,10,23),MILK)


def dial(name,p,jewel):
    value,rotation = DIALS[name]
    col = rgb(value)
    p.ellipse((11,0,20,9),OAK,INK)
    p.ellipse((13,2,18,7),None,MILK)
    p.ellipse((2,4,29,30),mix(GOLD,col,.33),INK,2)
    p.ellipse((5,7,26,27),mix(INK,col,.21),INK)
    p.arc((3,5,28,29),155,288,MILK)
    for a in range(12):
        x,y=round(15.5+9*cos(a*pi/6)),round(17+8*sin(a*pi/6))
        p.point((x,y),MILK if a%3==0 else col)
    if name=='astrolabe_dial':
        p.ellipse((9,10,22,23),None,col)
        p.line((6,11,24,22,17,8,11,25,25,13,6,11),col)
        jewel(p,15,17,4,col,.67)
    else:
        for s in (-1,1):
            x,y=round(16+s*10*cos(rotation)),round(17+s*9*sin(rotation))
            p.polygon([(16-3*sin(rotation),17+3*cos(rotation)),(x,y),(16+3*sin(rotation),17-3*cos(rotation))],
                      MILK if s==1 else col)
        jewel(p,16,17,3,col,1)


def seal(name,p,jewel):
    col,kind = SEALS[name]
    col = rgb(col)
    trim = mix(GOLD,col,.26) if name.endswith('_seal') else mix(INK,col,.68)
    if name=='ritual_tablet':
        panel(p,[(5,8),(11,2),(21,2),(26,8),(26,29),(5,29)],trim)
        p.rectangle((8,9,23,26),mix(INK,col,.37),INK)
        p.line((8,26,15,10,23,26,8,26),col,2)
        jewel(p,15,20,4,col,.82)
        return
    p.regular_polygon(((15.5,15.5),14),8,fill=trim,outline=INK,width=2)
    p.regular_polygon(((15.5,15.5),11),8,fill=mix(INK,col,.29),outline=col)
    for i in range(4):
        x,y=round(15.5+11*cos(pi/4+i*pi/2)),round(15.5+11*sin(pi/4+i*pi/2))
        p.rectangle((x-1,y-1,x+1,y+1),MILK)
    if kind=='blank':
        p.arc((7,7,24,24),155,300,trim)
    if kind=='unknown':
        p.line((11,13,12,10,18,10,20,13,15,17,15,19),col,2)
        p.rectangle((14,21,16,23),MILK)
    if kind=='moon':
        p.ellipse((8,8,22,23),col)
        p.ellipse((12,6,24,19),mix(INK,col,.29))
        spark(p,18,12,MILK,3)
    if kind=='horn':
        p.line((8,10,11,17,20,17,23,10),col,3)
        p.line((12,21,19,21),GOLD,2)
        jewel(p,15,14,4,col,1)
    if kind=='wing':
        p.line((9,20,9,11,16,17,22,11,22,20),col,2)
        jewel(p,16,17,4,col,1)

def bell(name,p,jewel):
    col,kind = BELLS[name]
    col = rgb(col)
    metal = STEEL if kind in ('silver','wisp','filter') else OAK if kind=='empty' else GOLD
    if kind=='incense':
        for x,c in ((6,col),(15,MILK),(24,GOLD)):
            band(p,[(15,19),(x,7)],1,OAK)
            p.line((x,7,x+2,5,x,3,x+1,1),c)
        panel(p,[(3,17),(28,17),(24,23),(19,24),(22,27),(9,27),(12,24),(7,23)],metal)
        p.line((6,20,25,20),OAK,2)
        jewel(p,15,21,3,col,1)
        return
    p.ellipse((11,2,20,11),None,INK,4)
    p.ellipse((12,3,19,10),None,col,2)
    if kind in ('wisp','reed','filter'):
        panel(p,[(5,11),(12,7),(20,7),(26,11),(24,24),(18,29),(12,29),(7,24)],metal)
        panel(p,[(8,13),(16,10),(23,13),(21,23),(16,26),(10,23)],mix(col,INK,.48))
        if kind=='filter':
            for y in (13,16,19,22):
                p.line((9,y,22,y),col,2)
            for x in (6,24):
                p.rectangle((x-2,13,x+2,23),OAK,INK)
        else:
            p.ellipse((11,14,20,23),col)
            spark(p,15,18,MILK,3)
            if kind=='reed':
                p.line((15,9,15,26),OAK)
        p.line((8,11,23,11),INK)
        p.line((8,24,23,24),INK)
    elif kind=='silver':
        p.ellipse((4,8,27,29),metal,INK,2)
        p.arc((7,11,24,25),181,270,MILK,2)
        band(p,[(4,18),(26,18)],2,col)
        p.ellipse((13,21,18,26),INK)
        p.line((16,24,16,28),INK,2)
    else:
        if kind!='empty':
            p.ellipse((12,22,19,30),col,INK)
        else:
            p.ellipse((4,22,27,28),INK)
        panel(p,[(3,25),(7,19),(8,12),(12,8),(19,8),(23,12),(24,19),(28,25)],metal)
        p.polygon([(16,9),(20,10),(22,13),(23,19),(26,24),(17,24)],mix(INK,metal,.59))
        p.line((10,12,8,22),mix(metal,MILK,.6),2)
        if kind=='empty':
            p.line((18,25,17,21,20,19,18,16),INK,2)
        else:
            band(p,[(6,22),(25,22)],2,col)
            jewel(p,15,16,4,col,.83)
        if kind=='smoke':
            for x in (6,25):
                p.line((x,16,x-2,10,x+1,5,x,2),col,2)
                spark(p,x,5,MILK,1)


def pearl(name,p,jewel):
    col = rgb(PEARLS[name])
    shade = mix(INK,col,.43)
    light = mix(col,MILK,.53)
    if name=='mycelial_dew':
        panel(p,[(15,1),(24,16),(25,23),(20,28),(11,28),(6,23),(7,16)],col)
        p.polygon([(16,5),(23,18),(22,24),(17,27)],mix(INK,col,.65))
        p.line((13,12,9,20,11,23),MILK,2)
        spark(p,24,7,light)
        return
    for n,c in enumerate((INK,shade,mix(col,INK,.32),col,light)):
        p.ellipse((4+n,5+n,27-n*3,28-n*3),c)
    p.arc((6,7,25,25),7,134,col,2)
    p.arc((9,9,22,21),174,270,MILK,2)
    p.rectangle((11,11,13,13),MILK)
    if name=='sanguine_bead':
        p.ellipse((12,12,19,19),INK,light,2)
        band(p,[(16,16),(23,6),(28,4)],2,GOLD)
    if name in ('bog_gland','living_seedpod'):
        panel(p,[(16,10),(18,1),(25,2),(21,8)],MOSS)
        p.line((12,8,9,4,4,4),MOSS,3)
        for x,y in ((16,16),(19,19),(12,21)):
            p.rectangle((x-1,y-1,x+1,y+1),shade)
    if name=='caldera_slag_core':
        for n in range(7):
            a = n*pi*2/7
            x,y=round(16+9*cos(a)),round(16+9*sin(a))
            p.regular_polygon(((x,y),4),5,fill=mix(INK,OAK,.37),outline=INK)
            p.point((x-1,y-2),GOLD)
    if name in ('voltaic_jelly_sac','star_barnacle_ambergris'):
        p.line((21,7,16,14,22,14,13,25,15,17,11,17),MILK if 'voltaic' in name else GOLD,2)
    if name=='leviathan_heart_pearl':
        for s in (-1,1):
            panel(p,[(16,29),(16+s*13,23),(16+s*15,14),(16+s*9,20)],GOLD)
        jewel(p,16,25,4,col,1)
    if name=='dusk_pearl':
        p.ellipse((11,11,22,23),shade)
        p.ellipse((14,9,23,19),light)
    if name in ('abyssal_pearl','mana_gel'):
        p.line((5,21,5,16,11,20,20,16,27,19,28,24,24,28,9,28),col,2)
        spark(p,22,6,MILK)
        spark(p,26,12,light,1)


def shard(name,p,jewel):
    col = rgb(SHARDS[name])
    light,shadow = mix(col,MILK,.7),mix(INK,col,.52)
    if name.endswith(('_feather','_quill','_plume')):
        band(p,[(3,29),(24,6)],2,GOLD if name=='drowned_quill' else STEEL)
        panel(p,[(8,22),(10,15),(15,13),(13,13),(17,7),(29,2),(28,11),
                 (23,14),(27,14),(23,18),(16,19),(20,20),(16,23)],col)
        p.polygon([(8,22),(27,6),(24,12),(16,17),(23,16),(15,21)],shadow)
        p.line((3,29,16,15,26,7),light)
        p.line((16,13,20,8),MILK)
        if name=='storm_feather':
            p.line((18,11,20,13,15,15,19,15),GOLD,2)
        if name=='drowned_quill':
            p.ellipse((4,25,7,29),rgb('126996'))
        return
    outlines = {
        'coral_edge_fang':[(3,29),(8,16),(16,8),(25,4),(29,8),(18,14),(14,22)],
        'wildbloom_petal':[(5,27),(6,14),(15,5),(26,3),(28,14),(19,23)],
        'master_steel':[(3,25),(19,4),(25,3),(29,7),(12,27),(6,29)],
        'fulgurite_shard':[(3,29),(10,16),(7,14),(19,9),(24,3),(26,9),(18,16),(22,17)],
        'aura_shard':[(7,26),(9,12),(24,2),(26,16),(12,29)],
        'everfrost_shard':[(7,27),(15,9),(27,1),(24,15),(11,29)],
        'astral_ley_shard':[(10,29),(11,13),(21,1),(22,15),(16,28)],
        'ember_tuft':[(6,26),(9,12),(12,16),(23,2),(24,10),(29,9),(22,23),(11,29)],
    }
    poly = outlines[name]
    panel(p,poly,col)
    x,y = min(poly,key=lambda q:q[1])
    p.polygon([poly[0],(x,y+1),(x-5,y+12),poly[-1]],shadow)
    p.line([poly[0],(x-6,y+9),(x,y+1)],light,2)
    p.line([poly[-1],(x-6,y+9)],col)
    spark(p,x-6,y+9,MILK,1)
    if name in ('fulgurite_shard','aura_shard','astral_ley_shard'):
        for x,y in ((8,7),(24,19),(20,26)):
            spark(p,x,y,light)


def dust(name,p):
    col = rgb(DUST[name])
    if name!='star_dust':
        panel(p,[(3,26),(5,21),(10,18),(14,12),(19,14),(26,22),(28,26)],mix(INK,col,.55))
        p.polygon([(5,24),(10,18),(14,13),(19,14),(16,19),(19,24)],col)
        p.line((8,21,14,14,19,16),mix(col,MILK,.55),2)
    for x,y in ((5,10),(11,5),(23,11),(18,8),(9,23),(17,19),(22,23)):
        if name in ('geode_grit','cinder_ash','hourglass_sand'):
            p.rectangle((x-1,y-1,x+1,y+1),col)
            p.point((x-1,y-1),MILK)
        else:
            spark(p,x,y,col,2 if y>8 else 3)
    if name=='star_dust':
        spark(p,14,14,MILK,4)


def heart(name,p,jewel):
    col = rgb('ea2751') if name=='giant_heart' else rgb('fa6128')
    panel(p,[(2,10),(7,5),(12,5),(16,9),(20,5),(25,5),(29,10),(29,16),
             (16,29),(2,16)],mix(col,INK,.68))
    p.polygon([(4,10),(8,6),(12,6),(16,11),(20,6),(25,6),(28,10),(25,15),(15,24),(4,15)],col)
    p.line((6,13,6,10,9,8,12,9),mix(col,MILK,.76),2)
    if name=='giant_heart':
        band(p,[(14,9),(12,3),(9,2)],2,OAK)
        band(p,[(17,9),(19,3),(24,2)],2,OAK)
        p.line((5,16,12,16,14,12,17,21,20,15,27,15),GOLD,2)
        spark(p,14,12,MILK)
    else:
        p.line((16,10,13,15,18,17,15,21,16,26),GOLD,2)
        jewel(p,16,17,5,GOLD,1)


def pack(name,p,jewel,phase):
    grade = 2 if 'runewoven' in name else 1 if 'reinforced' in name else 0
    if name.endswith('_overlay'):
        for x in (9,22):
            band(p,[(x,6),(x,24)],2,(OAK,STEEL,GOLD)[grade])
            p.rectangle((x-2,13,x+2,17),GOLD,INK)
            p.line((x-1,15,x+1,15),INK)
        if grade>0:
            for x in (5,23):
                p.rectangle((x,24,x+3,27),STEEL,INK)
        if grade==2:
            jewel(p,15,10,5,rgb('cc85fa'),phase)
        return
    # Every pixel in layer0 stays neutral for the equipment dye renderer.
    p.rounded_rectangle((10,1,21,10),4,None,(107,)*3,3)
    p.rounded_rectangle((4,5,27,28),5,(140,)*3,(26,)*3,2)
    p.rounded_rectangle((2,14,29,26),3,(115,)*3,(40,)*3)
    p.rounded_rectangle((5,5,26,16),4,(215,)*3,(37,)*3)
    p.line((7,7,23,7),(244,)*3,2)
    p.rounded_rectangle((10,18,21,26),2,(173,)*3,(40,)*3)
    p.line((11,20,20,20),(237,)*3)
    if grade==1:
        p.line((6,6,8,4,22,4,25,6),(75,)*3,2)
        for y in (20,23):
            p.line((5,y,9,y),(201,)*3,2)
            p.line((22,y,26,y),(201,)*3,2)
    if grade==2:
        p.line((11,23,15,21,19,23,15,25,11,23),(90,)*3)

def draw(path,jewel,t):
    name = path.stem
    im,p = canvas()
    if name in CORDS: cord(name,p,jewel,t)
    elif name in FOCI: focus(name,p,jewel,t)
    elif name in DIALS: dial(name,p,jewel)
    elif name in SEALS: seal(name,p,jewel)
    elif name in BELLS: bell(name,p,jewel)
    elif name in PEARLS: pearl(name,p,jewel)
    elif name in SHARDS: shard(name,p,jewel)
    elif name in DUST: dust(name,p)
    elif name in ('cinder_heart','giant_heart'): heart(name,p,jewel)
    elif name=='keepers_hourglass': hourglass(p,GOLD,STEEL)
    elif 'backpack' in name: pack(name,p,jewel,t)
    else: return None
    return im
