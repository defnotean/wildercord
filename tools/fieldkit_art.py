"""Field kit. Use the original ID and material roles for every interactable tool."""
from math import pi, sin, cos
from keepsake_art import canvas, panel, band, INK, MILK, MOSS, OAK, GOLD, STEEL
from jewelcraft_art import spark
from inscription_art import mix
from regalia_art import rgb

CYAN = rgb('67deed')
RED = rgb('d3423b')
PARCHMENT = rgb('f2d59c')
PINK = rgb('f399a3')
LEAF = rgb('538151')
RIND = rgb('a8cf63')

LANG = {
    'item.wildercord.sacred_pig_map':'Map to the Sacred Pig',
    'item.wildercord.sacred_pig_left_nipple':"Sacred Pig’s Left Nipple",
    'tooltip.wildercord.sacred_pig_map':'Use to find a forest village with a sick sacred pig.',
    'tooltip.wildercord.sacred_pig_map.coords':'Sacred Pig Village · X %s · Z %s',
    'tooltip.wildercord.sacred_pig_left_nipple':'A gift from the village priest.',
    'tooltip.wildercord.sacred_pig_left_nipple.lore':'They said the reward would be priceless.',
    'message.wildercord.sacred_pig_map.lost':'No Sacred Pig Village appears nearby. Try again further afield.',
    'message.wildercord.sacred_pig_map.found':'A hoofprint marks the village at X %s, Z %s.',
    'message.wildercord.sacred_pig_map.lore':'A faint wheeze rises from the paper. Seek the village priest.',
    'message.wildercord.sacred_pig.done':'The priest has already accepted an offering.',
    'message.wildercord.sacred_pig.line1':'The priest puts a hand on the wheezing pig.',
    'message.wildercord.sacred_pig.line2':'“The price of a miracle is everything you carry.”',
    'message.wildercord.sacred_pig.line3':'You will permanently lose every item in your inventory, including armor, offhand and anything on your cursor.',
    'message.wildercord.sacred_pig.confirm':'Sneak and interact again within 30 seconds to confirm. Walk away to decline.',
    'message.wildercord.sacred_pig.complete1':'The priest accepts your offering.',
    'message.wildercord.sacred_pig.complete2':'In return, you receive the Sacred Pig’s left nipple.',
}


def paper(name,p,jewel):
    if name in ('torn_page','sacred_pig_map','ridgeback_deed'):
        fold = name=='sacred_pig_map'
        panel(p,[(3,5),(12,3),(20,5),(28,3),(28,25),(21,28),(13,26),(4,28)],PARCHMENT)
        p.polygon([(13,4),(20,6),(20,26),(13,25)],mix(PARCHMENT,OAK,.35))
        p.line((5,8,11,6,21,8,26,6),MILK)
        if fold:
            p.line((7,23,11,18,15,20,23,13),RED,2)
            for x,y in ((6,12),(10,11),(24,20)):
                p.polygon([(x,y-4),(x-3,y+2),(x+3,y+2)],LEAF)
            p.line((19,10,25,16),RED,2)
            p.line((19,16,25,10),RED,2)
        else:
            for i,w in enumerate([14,10,16,12]):
                p.line((7,10+i*3,7+w,10+i*3),OAK)
            if name=='torn_page':
                p.polygon([(28,10),(13,29),(29,30)],(0,0,0,0))
                p.line((13,28,18,21,21,21,28,10),OAK)
                spark(p,9,22,GOLD)
            else:
                p.polygon([(17,19),(23,18),(26,30),(22,27),(19,29)],RED,INK)
                jewel(p,21,20,6,RED,.55)
        return
    colors = {'intent':GOLD,'stroke':RED,'release':CYAN,'unknown':STEEL,'spell_scroll':rgb('ad6dff')}
    col = colors[name]
    panel(p,[(4,19),(18,5),(27,14),(12,28)],PARCHMENT)
    for x,y in ((5,20),(19,6)):
        band(p,[(x-1,y-1),(x+7,y+7)],7,OAK)
        p.line((x-1,y-2,x+7,y+6),MILK,4)
        p.ellipse((x+4,y+4,x+10,y+10),PARCHMENT,INK)
        p.rectangle((x+6,y+6,x+8,y+8),OAK)
    p.line((9,14,18,23),col,3)
    jewel(p,16,16,5,col,.82)
    if name=='spell_scroll':
        spark(p,7,7,MILK,3)
        spark(p,25,22,col)


def timber(name,p,jewel):
    if name in ('windreed','moonreed','wayfarer_saffron','moonreed_floss','windreed_braid'):
        blue = name.startswith('moon')
        stalk = rgb('75a291') if blue else LEAF
        head = MILK if blue else RIND
        for i,(x,y) in enumerate(((8,5),(16,3),(25,7))):
            if name=='wayfarer_saffron':
                p.line((x-4,26,x+2,17,x-1,y),RED,3)
                p.line((x-4,25,x+1,17,x-2,y),GOLD)
                continue
            band(p,[(x-3,28),(x+1,17),(x,y)],2,stalk)
            panel(p,[(x,18),(x-5,11),(x-6,16),(x,22)],head)
            if blue:
                p.ellipse((x-3,y-2,x+3,y+5),head,INK)
            else:
                panel(p,[(x-2,y),(x+3,y),(x+2,y+11),(x-1,y+12)],head)
        if name.endswith(('floss','braid')):
            for y in (15,19,23):
                band(p,[(3,y+1),(25,y-4)],3,STEEL if blue else GOLD)
    elif name in ('dried_glowcap_gills','skyray_membrane'):
        col = rgb('486597') if name.startswith('sky') else PARCHMENT
        panel(p,[(3,5),(15,4),(22,8),(29,17),(29,23),(8,27)],col)
        for x,y in ((7,6),(13,5),(20,8),(26,14),(28,20)):
            p.line((8,26,x,y),mix(col,INK,.38))
            p.line((9,26,x+1,y+1),mix(col,MILK,.6))
        p.line((5,5,15,4,23,9,29,17),CYAN,2)
    elif name in ('shadow_pelt','rime_fur'):
        col = rgb('4a2b6c') if name=='shadow_pelt' else rgb('b3d9e8')
        poly = [(2,8),(6,5),(12,9),(16,5),(21,9),(26,4),(29,9),(25,15),
                (29,22),(24,28),(20,25),(16,29),(10,25),(5,28),(3,22),(7,15)]
        panel(p,poly,col)
        for y in (10,15,20):
            for x in (8,14,20):
                p.line((x,y,x+2,y+4,x+4,y+1),mix(col,INK,.4),2)
                p.point((x+1,y),MILK)
    elif name in ('mossback_scute','abyssal_iron_plate','stonehorn_plate'):
        colors = {'mossback_scute':LEAF,'abyssal_iron_plate':rgb('876668'),'stonehorn_plate':rgb('898e69')}
        col = colors[name]
        for i in range(3):
            x,y = 3+i*3,13-i*5
            panel(p,[(x,y+4),(x+5,y),(x+18,y+1),(x+20,y+9),(x+11,y+15),(x+1,y+13)],col)
            p.line((x+2,y+5,x+6,y+2,x+17,y+3),mix(col,MILK,.5),2)
            p.line((x+3,y+11,x+10,y+13,x+19,y+8),mix(col,INK,.45),2)
        jewel(p,18,11,4,STEEL if name=='abyssal_iron_plate' else RIND,.62)
    else:
        antler = name=='lumen_antler'
        col = CYAN if antler else OAK
        band(p,[(8,28),(17,18),(16,9),(23,3)],3,col)
        for a,b,x,y in ((16,19,5,8),(15,13,10,5),(14,23,26,17),(18,17,26,8)):
            band(p,[(a,b),(x,b-3),(x,y)],2,col)
            if not antler:
                p.polygon([(x,y),(x-4,y-2),(x-4,y+2)],MOSS)
            else:
                spark(p,x,y,MILK,2)


GATHERED = set('windreed moonreed wayfarer_saffron moonreed_floss windreed_braid dried_glowcap_gills '
               'skyray_membrane shadow_pelt rime_fur mossback_scute abyssal_iron_plate stonehorn_plate '
               'lumen_antler living_bramble'.split())


def field(path,jewel):
    im,p = canvas()
    name = path.stem
    if name in ('sacred_pig_map','ridgeback_deed','torn_page','spell_scroll') or path.parent.name=='technique_scroll':
        paper(name,p,jewel)
    elif name in GATHERED:
        timber(name,p,jewel)
    elif name=='sovereign_crown':
        panel(p,[(2,6),(9,13),(10,7),(13,11),(16,3),(19,11),(22,7),(23,13),(29,6),
                 (26,25),(6,25)],GOLD)
        p.polygon([(4,11),(9,16),(13,14),(15,22),(6,21)],OAK)
        p.polygon([(18,14),(24,16),(28,11),(25,22),(17,22)],OAK)
        band(p,[(5,22),(26,22)],3,GOLD)
        for x,y,n in ((8,18,3),(15,16,6),(23,18,3)):
            jewel(p,x,y,n,CYAN,.9)
        for x,y in ((4,5),(16,3),(28,5)):
            spark(p,x,y,MILK)
    elif name=='room_key':
        band(p,[(11,11),(27,27)],3,GOLD)
        for x in (18,23):
            band(p,[(x+2,x+2),(x-2,x+6)],2,GOLD)
        p.ellipse((2,3,15,16),GOLD,INK)
        p.ellipse((6,7,11,12),(0,0,0,0),INK)
        jewel(p,12,7,3,RED,.7)
    elif name in ('bastion_poultice','fungal_poultice'):
        col = PARCHMENT if name.startswith('fungal') else LEAF
        panel(p,[(4,11),(8,6),(23,6),(28,12),(26,26),(6,26)],col)
        p.polygon([(5,12),(14,19),(27,11),(26,20),(13,24)],mix(col,INK,.34))
        for x in (11,20):
            p.line((x,7,x,25),mix(MILK,OAK,.33),2)
        band(p,[(5,17),(27,17)],2,GOLD)
        if name.startswith('fungal'):
            p.rectangle((13,13,18,20),MILK,INK)
            p.pieslice((8,6,23,18),180,360,RED,INK)
        else:
            panel(p,[(10,12),(21,12),(20,19),(16,23),(11,19)],STEEL)
    elif name=='bottled_gale':
        p.rounded_rectangle((6,9,25,28),6,CYAN,INK,2)
        p.ellipse((9,11,22,26),mix(CYAN,INK,.4))
        p.arc((9,11,22,23),32,325,MILK,2)
        p.arc((13,15,20,21),197,450,MILK)
        p.rectangle((12,2,19,10),OAK,INK)
        band(p,[(10,8),(21,8)],2,GOLD)
        spark(p,8,13,MILK)
    elif name=='cinnamon_toy':
        band(p,[(9,19),(22,12)],6,RED)
        for x,y in ((5,18),(9,24),(22,7),(26,13)):
            p.ellipse((x-4,y-4,x+4,y+4),RED,INK)
            p.arc((x-3,y-3,x+3,y+3),168,268,PINK,2)
        p.line((9,19,22,12),RED,5)
        p.line((8,18,21,11),PINK)
    elif name in ('cinnamon_whistle','ridge_whistle','reed_rattle'):
        rattle = name=='reed_rattle'
        band(p,[(4,27),(25,6)],4,OAK)
        if name=='cinnamon_whistle' or rattle:
            p.ellipse((10,3,28,21),OAK,INK,2)
            p.arc((12,5,25,19),165,283,GOLD,2)
            p.line((12,15,25,8),MOSS if rattle else PINK,3)
            p.line((14,18,27,11),GOLD,2)
        else:
            panel(p,[(4,23),(21,4),(29,8),(9,28)],OAK)
            p.line((6,23,22,6),GOLD,2)
            p.line((20,7,25,11),STEEL,2)
            for x in (12,15,18):
                p.rectangle((x,31-x,x+1,32-x),INK)
        band(p,[(3,24),(8,29)],2,GOLD)
    elif name=='dewglass_spectacles':
        band(p,[(4,15),(7,5)],2,OAK)
        band(p,[(26,15),(23,5)],2,OAK)
        band(p,[(5,16),(26,16)],2,GOLD)
        for x in (8,23):
            p.ellipse((x-7,10,x+7,24),GOLD,INK)
            p.ellipse((x-5,12,x+5,22),CYAN,INK)
            p.line((x-3,17,x,14),MILK,2)
    elif name=='dewglass_lens':
        band(p,[(4,28),(16,16)],4,OAK)
        p.ellipse((8,2,29,23),GOLD,INK,2)
        p.ellipse((11,5,26,20),CYAN,INK)
        p.arc((13,7,23,18),131,274,MILK,2)
        spark(p,25,6,MILK)
    elif name=='draft_kite':
        p.line((15,16,22,24,18,28,28,29),PARCHMENT)
        panel(p,[(3,12),(14,2),(27,11),(16,25)],CYAN)
        p.polygon([(4,12),(14,3),(15,12),(26,11),(16,24),(15,12)],PARCHMENT)
        p.line((14,3,16,24),OAK)
        p.line((3,12,27,11),OAK)
        for x,y in ((20,23),(23,28)):
            p.polygon([(x-3,y-2),(x+3,y+2),(x+3,y-2),(x-3,y+2)],RED)
    elif name=='rooks_rainshield':
        band(p,[(3,28),(18,13)],3,OAK)
        panel(p,[(5,4),(14,4),(23,8),(28,16),(29,26),(20,22),(14,23),(9,18),(8,11)],PARCHMENT)
        for x,y in ((8,10),(10,17),(14,22),(21,22),(28,25)):
            p.line((x,y,18,13),OAK,2)
        p.line((5,4,14,4,23,8,28,16,29,26),RED,2)
        jewel(p,18,13,4,GOLD,.55)
    elif name=='bank_surveyors_line':
        for y in (6,23):
            band(p,[(4,y),(26,y)],5,OAK)
        p.rectangle((7,8,23,20),PARCHMENT,INK)
        for y in range(10,21,3):
            p.line((8,y,22,y-2),OAK)
        p.line((10,12,28,17,28,26),MILK,2)
        jewel(p,27,26,3,GOLD,.75)
        jewel(p,16,6,3,GOLD,.75)
    elif name=='training_dummy':
        band(p,[(15,5),(15,28)],4,OAK)
        band(p,[(3,14),(28,14)],4,OAK)
        p.rectangle((10,1,20,9),PARCHMENT,INK)
        p.rectangle((11,4,13,5),INK)
        p.rectangle((17,4,19,5),INK)
        p.ellipse((7,8,23,24),MILK,INK)
        p.ellipse((9,10,21,22),RED)
        p.ellipse((12,13,18,19),MILK)
        p.rectangle((14,15,16,17),RED)
        band(p,[(7,28),(23,28)],2,OAK)
    elif name=='tidecaller_conch':
        panel(p,[(1,20),(7,12),(11,5),(23,6),(29,15),(26,23),(18,27),(9,24)],PARCHMENT)
        p.ellipse((8,6,27,24),PINK,INK)
        p.arc((10,8,25,22),210,520,MILK,3)
        p.arc((13,11,22,19),10,288,OAK,2)
        p.line((4,20,9,18,10,23),MILK,2)
        spark(p,25,6,CYAN)
    elif name=='sacred_pig_left_nipple':
        p.ellipse((6,7,25,26),mix(OAK,PINK,.68),INK,2)
        p.ellipse((8,9,22,23),PINK)
        p.ellipse((12,13,19,20),mix(RED,PINK,.67),OAK)
        p.line((12,15,14,13,16,13),MILK)
        p.arc((4,2,27,11),10,355,GOLD,2)
        spark(p,24,6,MILK)
    elif name in MATERIALS:
        material(name,p)
    else:
        return None
    return im


# Full sheets used as UV surfaces by the lens, spool and rainshield models.
MATERIALS = {
    'dewglass_brass':('8c5727','ffe290'), 'dewglass_glass':('35887b','c6fdf5'),
    'dewglass_grip':('502b1f','ab6f3c'), 'dewglass_thread':('91825d','f3f1c8'),
    'rainshield_cloth':('967044','fff4c1'), 'rainshield_feather':('172038','576a8b'),
    'rainshield_pivot':('793321','d88438'), 'rainshield_reed':('61391e','cc8745'),
    'tideward_spool_brass':('9a5321','ffd665'), 'tideward_spool_thread':('a47d56','fff3db'),
    'tideward_spool_wood':('6e3e2b','d5974a'),
}


def material(name,p):
    dark,light = map(rgb,MATERIALS[name])
    kind = name.split('_')[-1]
    for y in range(32):
        for x in range(32):
            if kind in ('brass','glass','pivot'):
                t = (.12,.38,.62,.91,.98,.6,.47,.35)[((x+y)//3)%8]
                if kind=='glass' and (x+y)%24 in (9,11):
                    t = 1
            elif kind in ('grip','wood','reed'):
                t = (.23,.64,.45,.54,.4,.31)[(x+int(sin(y/6+x/7)*1.5))%6]
                if y%16 in (2,3) and kind=='reed':
                    t = .93
            elif kind=='feather':
                t = .18 if x%8==0 else (.84 if (y+abs(x%8-4))%4<1 else .46)
            else:
                t = .81 if (x+(y%5))%3 else .6
                if kind=='thread' and y%4==1:
                    t = .93
                if kind=='cloth' and (x in (2,29) or y in (2,29)):
                    t = .17
            p.point((x,y),mix(dark,light,t))
