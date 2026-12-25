"""Inventory miniatures for block-backed items. Keep placed and hand models intact."""
import json
from math import pi, sin, cos
from keepsake_art import INK, MILK, OAK, GOLD, STEEL, MOSS, canvas, band, panel
from fieldkit_art import CYAN, PARCHMENT, RED
from jewelcraft_art import spark
from regalia_art import rgb
from inscription_art import mix

TABLES = {
    'archive_lectern': ('69412d','67fbeb'), 'camp_pot': ('595665','f3bf64'),
    'scribing_desk': ('72422d','a995ff'), 'bounty_board': ('7c432b','ee9155'),
    'guild_request_board': ('462d28','71c496'), 'trench_anvil': ('1d4b5b','ff8037'),
    'trial_treasury': ('583e73','fff199'), 'reed_refuge': ('7c6a33','b7dc96'),
    'fungal_nursery': ('422952','70ffb2'),
}
ALTARS = {
    'arena_stone': ('48465b','cc96ff'), 'astral_prism':('7159a7','ffc8f9'),
    'caldera_slag_vent': ('5d373c','ff9337'), 'crucible_vent': ('3d2f36','ffca4b'),
    'dungeon_altar': ('433143','ff6e2f'), 'fusion_altar': ('473b72','cf84ff'),
    'kiln_heartstone': ('904834','ff9f54'), 'leyline_conduit': ('3c4758','7effdf'),
    'listening_belfry': ('397c69','7ff7fe'), 'rabbit_hole_portal': ('74513d','fef6de'),
    'rune_seal': ('55428b','d98bff'), 'runic_hearth': ('5d446b','f69eeb'),
    'sovereign_altar': ('184a63','68ebff'), 'survey_astrolabe':('316084','9ffaf9'),
    'trial_gate': ('424361','7dffee'), 'wellstone': ('525074','5fcbee'),
}
NATURAL = {
    'bearers_lantern':'81ffff','bell_shard':'76ecda','cinder_antler':'ffb948',
    'cinder_fern':'ffc056','coilroot':'bad656','glowcap':'8ff7ae',
    'leybloom_cluster':'aa86ff','rimescale':'70cbff','siren_pearl_lantern':'74e3ee',
    'weavers_silk':'eca9dc',
}


def plinth(p,x,y,size,h,base,trim):
    left,right = x-size,x+size
    z = max(2,size//3)
    panel(p,[(left,y),(x,y-z),(right,y),(right,y+h),(x,y+z+h),(left,y+h)],base)
    p.polygon([(x,y+z),(right-1,y+1),(right-1,y+h-1),(x,y+z+h-1)],mix(INK,base,.61))
    p.polygon([(left+1,y),(x,y-z+1),(right-1,y),(x,y+z-1)],mix(base,MILK,.29))
    p.line((left+1,y+1,x,y+z,right-1,y+1),trim)
    p.line((left+1,y+h-1,x,y+h+z-1,right-1,y+h-1),mix(INK,trim,.51))


def table(name,p,jewel):
    base,accent = map(rgb,TABLES[name])
    if name.endswith('_board'):
        for x in (7,24):
            band(p,[(x,29),(x,9)],3,base)
        panel(p,[(4,7),(16,3),(27,7),(27,23),(4,23)],base)
        band(p,[(2,8),(16,3),(29,8)],2,accent)
        for x,y in ((7,10),(16,12)):
            p.rectangle((x,y,x+8,y+9),PARCHMENT,INK)
            for h in (3,5,7):
                p.line((x+2,y+h,x+5,y+h),OAK)
            p.point((x+4,y+1),RED)
        if name=='guild_request_board':
            jewel(p,22,16,4,accent,.6)
    elif name in ('archive_lectern','scribing_desk'):
        if name=='archive_lectern':
            plinth(p,15,21,10,4,base,GOLD)
            plinth(p,15,12,5,10,base,GOLD)
            jewel(p,15,20,3,accent,.6)
        else:
            for x,y in ((4,14),(26,14),(15,18)):
                plinth(p,x,y,2,9,base,GOLD)
            band(p,[(6,17),(15,21),(25,17)],2,accent)
        plinth(p,15,11,14,4,base,GOLD)
        for s in (-1,1):
            panel(p,[(15,9),(15+s*10,5),(15+s*10,11),(15,15)],PARCHMENT)
            for y in (10,12):
                p.line((15+s*2,y,15+s*8,y-2),OAK)
        if name=='scribing_desk':
            band(p,[(18,11),(27,1)],2,accent)
        else:
            spark(p,16,5,accent)
    elif name=='camp_pot':
        for x in (6,24):
            band(p,[(x,21),(x,28)],3,base)
        p.rounded_rectangle((3,9,27,25),5,base,INK,2)
        p.ellipse((2,5,28,15),accent,INK,2)
        p.arc((2,5,28,15),0,180,STEEL,2)
        p.rectangle((8,8,13,10),RED)
        p.rectangle((17,9,20,12),MOSS)
        for x in (11,18):
            p.line((x,7,x-2,4,x+1,1),MILK)
        p.line((6,17,8,21,12,22),STEEL)
    elif name=='trench_anvil':
        plinth(p,15,23,10,4,base,accent)
        plinth(p,15,12,5,11,base,GOLD)
        panel(p,[(1,7),(26,5),(29,9),(27,14),(13,18),(5,13)],base)
        p.line((3,8,14,12,28,8),STEEL,2)
        p.line((9,15,17,16,26,12),accent,2)
        spark(p,18,5,GOLD,3)
    elif name=='trial_treasury':
        plinth(p,15,10,13,14,base,GOLD)
        plinth(p,15,8,13,6,base,GOLD)
        for x in (5,25):
            band(p,[(x,10),(x,24)],2,GOLD)
        jewel(p,15,18,6,accent,.6)
        spark(p,18,6,accent)
    else:
        plinth(p,15,19,12,5,base,GOLD)
        for x in (6,24):
            band(p,[(x,9),(x,22)],2,OAK)
        if name=='reed_refuge':
            p.polygon([(7,20),(12,12),(15,20),(21,12),(23,20)],MOSS)
        else:
            p.ellipse((11,13,20,22),accent,INK)
            p.pieslice((8,11,22,19),180,360,rgb('a461c2'),INK)
        panel(p,[(2,12),(9,4),(23,4),(29,12),(15,15)],mix(accent,base,.55))
        for x in (7,12,17,22):
            p.line((x+1,6,x-2,11),accent)


def altar(name,p,jewel):
    base,col = map(rgb,ALTARS[name])
    plinth(p,15,22,13,4,base,col)
    if name=='rabbit_hole_portal':
        p.ellipse((3,11,28,26),OAK,INK)
        p.ellipse((6,13,25,23),INK,MOSS,2)
        for s in (-1,1):
            p.ellipse((12+s*4,3,17+s*4,17),col,INK)
            p.line((15+s*4,6,15+s*4,13),rgb('f9b9bb'))
        return
    if name in ('trial_gate','listening_belfry','sovereign_altar'):
        for x in (6,24):
            plinth(p,x,9,3,13,base,GOLD)
            p.line((x,11,x,21),col)
        panel(p,[(2,10),(9,5),(15,2),(22,5),(29,10),(22,12),(9,12)],base)
        p.line((4,9,15,4,26,9),GOLD,2)
        if name=='listening_belfry':
            p.ellipse((11,11,19,20),GOLD,INK)
            p.line((10,19,20,19),col,2)
            p.point((15,21),GOLD)
        elif name=='trial_gate':
            jewel(p,15,14,6,col,.66)
        else:
            p.line((10,14,10,18,20,18,20,14),col,2)
            p.line((15,12,15,23),GOLD,2)
            spark(p,15,12,MILK)
        return
    if name in ('caldera_slag_vent','crucible_vent','kiln_heartstone','runic_hearth'):
        plinth(p,15,10,11,13,base,GOLD)
        p.rounded_rectangle((8,12,22,24),4,INK)
        p.polygon([(10,21),(12,15),(14,18),(18,12),(21,21),(15,23)],col)
        if name.endswith('_vent'):
            for x in (9,13,17,21):
                p.line((x,13,x,22),base,2)
            for x in (10,15,20):
                p.line((x,8,x+2,5,x,2),col)
        if name=='kiln_heartstone':
            jewel(p,15,17,5,GOLD,1)
        if name=='runic_hearth':
            spark(p,15,8,col,4)
        return
    plinth(p,15,13,8,10,base,GOLD)
    plinth(p,15,11,12,4,base,col)
    if name=='arena_stone':
        p.line((4,12,15,8,26,12,15,15,4,12),col,2)
        for x in (10,20):
            spark(p,x,10,MILK)
    elif name=='survey_astrolabe':
        p.ellipse((6,1,24,18),None,GOLD,2)
        p.line((7,13,22,6),col,2)
        p.line((15,3,15,19),OAK)
        jewel(p,15,10,3,col,1)
    elif name=='wellstone':
        p.ellipse((6,8,24,14),col,INK)
        p.ellipse((10,9,21,12),mix(col,INK,.52))
        for x,y in ((12,5),(19,2),(23,6)):
            spark(p,x,y,col)
        jewel(p,15,21,3,col,1)
    elif name=='fusion_altar':
        jewel(p,10,8,6,col,.55)
        jewel(p,20,8,6,CYAN,.72)
        spark(p,15,13,MILK,3)
    elif name=='dungeon_altar':
        for x in (6,24):
            band(p,[(x,12),(x,4)],2,base)
        p.polygon([(10,12),(12,4),(16,8),(20,1),(21,12)],col,INK)
    elif name=='rune_seal':
        p.ellipse((5,2,25,22),base,INK)
        p.line((15,4,22,12,15,20,8,12,15,4),col,2)
        spark(p,15,12,MILK)
    else:
        jewel(p,15,9,8,col,.74)
        if name=='leyline_conduit':
            for x in (8,22):
                p.line((x,5,x,13),col,2)
            jewel(p,15,21,4,col,.5)
        else:
            p.line((9,9,20,7,16,14,9,9),MILK)
            spark(p,23,4,col)


def natural(name,p,jewel):
    col = rgb(NATURAL[name])
    if name.endswith('_lantern'):
        brass = GOLD if name=='bearers_lantern' else STEEL
        p.ellipse((11,1,20,10),None,brass,2)
        panel(p,[(4,11),(10,6),(22,6),(27,11),(25,25),(16,29),(6,25)],brass)
        panel(p,[(7,11),(24,11),(22,23),(16,26),(9,23)],mix(INK,col,.3))
        jewel(p,16,17,7 if name=='siren_pearl_lantern' else 5,col,1)
        if name=='bearers_lantern':
            for x in (9,22):
                p.line((x,10,x,25),OAK,2)
            p.line((5,10,26,10),INK,2)
        else:
            spark(p,16,17,MILK,4)
    elif name=='glowcap':
        band(p,[(16,13),(14,27)],6,PARCHMENT)
        p.ellipse((3,10,28,19),col,INK)
        p.pieslice((2,3,29,28),180,360,rgb('45887f'),INK)
        for x,y in ((9,9),(15,6),(22,11)):
            p.rectangle((x-1,y-1,x+2,y+2),col)
    elif name=='weavers_silk':
        p.ellipse((5,5,25,26),mix(col,INK,.45),INK)
        for y in (8,12,16,20):
            p.arc((6,y-3,24,y+6),5,175,col,2)
        p.line((16,25,22,29,29,23),MILK)
        p.line((11,6,20,22),MILK,2)
        spark(p,24,5,col)
    elif name=='rimescale':
        for x,y in ((15,16),(9,11),(21,11),(15,6)):
            panel(p,[(x-6,y),(x,y-3),(x+6,y),(x+5,y+6),(x,y+12),(x-5,y+6)],col)
            p.line((x-4,y+2,x,y+8,x+4,y+2),MILK)
    elif name=='bell_shard':
        panel(p,[(5,6),(12,9),(18,4),(23,16),(28,22),(22,26),(5,27),(8,17)],OAK)
        p.line((6,23,26,20),GOLD,3)
        p.line((15,8,13,14,18,16,14,23),col,2)
        spark(p,13,14,MILK)
    elif name=='leybloom_cluster':
        for x,y in ((8,16),(15,12),(23,17)):
            jewel(p,x,y,7,col,.8)
            band(p,[(x,y+6),(16,28)],2,MOSS)
    elif name=='coilroot':
        for i in range(3):
            p.arc((6-i,4+i*6,23+i,16+i*6),155,489,col,3)
        band(p,[(18,27),(22,29),(28,23)],2,OAK)
    elif name=='cinder_antler':
        band(p,[(6,28),(14,18),(21,8),(28,3)],4,OAK)
        for x,y in ((9,23),(15,15),(21,8)):
            band(p,[(x,y),(x-4,y-4),(x-4,y-7)],2,col)
            spark(p,x-4,y-7,MILK)
        p.line((15,17,25,15,28,11),col,2)
    else:
        band(p,[(12,28),(15,16),(19,4)],2,OAK)
        for i in range(3):
            x,y=14+i*2,22-i*6
            for s in (-1,1):
                panel(p,[(x,y),(x+11*s,y-7),(x+7*s,y)],col)
                p.line((x,y,x+s*6,y-3),RED)


def write(g,jewel):
    for name in [*TABLES,*ALTARS,*NATURAL]:
        draw = table if name in TABLES else altar if name in ALTARS else natural
        image,p = canvas()
        draw(name,p,jewel)
        path = 'placed/'+name
        g.save(image,g.ASSETS/('textures/item/'+path+'.png'))
        g.item_model(path,path)
        definition = g.ASSETS/('items/'+name+'.json')
        original = json.loads(definition.read_text())
        assert original['model']['type']=='minecraft:model', name
        icon = {'type':'minecraft:model','model':'wildercord:item/'+path}
        original['model'] = {
            'type':'minecraft:select','property':'minecraft:display_context',
            'cases':[{'when':['gui','fixed','on_shelf','none'],'model':icon}],
            'fallback':original['model'],
        }
        g.write_json(definition,original)
