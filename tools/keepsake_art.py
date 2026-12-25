"""Relics, equipment, lore, provisions and creature eggs at 32 texels per frame."""
from collections import Counter
from math import cos, sin, pi
from PIL import Image, ImageDraw
from inscription_art import mix
from regalia_art import SCHOOLS, rgb
from cooking_art import MEALS, RARE
from aura_art import EMBLEMS
from world_art import box

INK = rgb('151023')
MILK = rgb('fff6dc')
GOLD = rgb('f3b956')
OAK = rgb('954c33')
STEEL = rgb('aac1da')
MOSS = rgb('79b750')


def canvas():
    im = Image.new('RGBA',(32,32))
    return im,ImageDraw.Draw(im)


def palette(frame):
    pixels = frame.get_flattened_data() if hasattr(frame,'get_flattened_data') else frame.getdata()
    colors = Counter(p[:3] for p in pixels if p[3]>127)
    main = colors.most_common(1)[0][0]
    accent = max(colors,key=lambda p: (max(p)-min(p))*.44+sum(abs(a-b) for a,b in zip(p,main)))
    if sum(abs(a-b) for a,b in zip(accent,main))<135:
        accent = mix(main,MILK,.64)
    return main,accent


def band(p, line, width, color, seam=True):
    p.line(line,INK,width+2,joint='curve')
    p.line(line,color,width,joint='curve')
    if seam and width>2:
        p.line(line,mix(color,MILK,.52),1,joint='curve')


def panel(p, poly, color, fill=True):
    p.polygon(poly,color if fill else None,INK)
    for (x,y),(a,b) in zip(poly,[*poly[1:],poly[0]]):
        if a>x and y<b+1:
            p.line((x+1,y+1,a-1,b+1),mix(color,MILK,.49))
        elif a<x and b>=y:
            p.line((x,y-1,a,b-1),mix(color,INK,.44))


EGG_FEATURES = {
    'ear': 'black_bobcat cinderfox dune_cougar foxfire_kitsune frost_lynx gloomstalker shrine_cat cackling_hyena caldera_cinderhound',
    'round': 'blossom_tanuki brook_otter cinnabar_panda delver_mole glowberry_dormouse mirebath_capybara mossveil_dormouse pearl_pup rimecoat_wolverine snowcap_stoat sunwatch_meerkat timbermaul_bear tussock_pika',
    'bunny': 'rimehare white_rabbit',
    'horn': 'lumen_stag ridgeback_stag cragcleaver_ram stonehorn bramblewalker',
    'crest': 'brookbill_duck floe_penguin galeclaw hushwing_owlet siltcrest_bittern stonecrest_puffin thunderwing_harpy',
    'wing': 'bloomclaw_mantis glimmerwing leyweaver_moth pitchback_beetle',
    'fin': 'coral_spine_mako glowlure_angler lumi_seahorse singing_moon_whale skyray thalassor',
    'whorl': 'capcrown_snail sporeback_snail dread_nautilus_sentinel',
    'plate': 'cinder_bailiff karakuri_sentinel fallen_knight oathbound_banner_marshal oathbound_bastion oathbound_blade_champion oathbound_halberdier mage_hunter',
    'hat': 'duelist brine_merchant oathhold_citizen sakura_villager sword_master strawman',
    'claw': 'barnacle_hulk_dredger dripfang_lurker dunestinger geode_crawler reedback_crab rootmolt_strider',
    'tendril': 'reefgrasp_octopus siren_veil_jelly sandmaw_wyrm',
    'shell': 'mossback_tortoise reefback_turtle snapjaw_turtle thistle_hedgehog',
    'leaf': 'bog_witch_frog gulper_pitcher lantern_newt',
    'spark': 'coffer_mimic mana_ooze paper_lantern_spirit',
}
EGGS = {name:key for key,names in EGG_FEATURES.items() for name in names.split()}


def egg(name, frame):
    feature = EGGS[name]
    base, accent = palette(frame)
    if sum(base)<114:
        base = mix(base,accent,.2)
    if sum(accent)<164:
        accent,base = base,accent
    shade = mix(INK,base,.5)
    light = mix(base,MILK,.51)
    im,p = canvas()
    for s in (-1,1):
        x = 16+7*s
        if feature=='ear':
            panel(p,[(x-s*4,10),(x+s*4,3),(x+s*5,16)],base)
            p.polygon([(x,10),(x+s*3,6),(x+s*3,13)],accent)
        elif feature in ('bunny','round'):
            y = 0 if feature=='bunny' else 5
            p.ellipse((x-4,y,x+4,14),shade,INK)
            p.ellipse((x-2,y+2,x+2,12),accent)
        elif feature=='horn':
            band(p,[(x-s*2,12),(x+s*4,6),(x+s*4,1)],2,accent)
            band(p,[(x+s,10),(x,3)],2,accent)
        elif feature=='wing':
            panel(p,[(x,16),(x+s*7,6),(x+s*7,15),(x+s*3,20),(x+s*6,24),(x,25)],accent)
            p.line((x+s*3,15,x+s*6,10),MILK)
        elif feature=='fin':
            panel(p,[(x,18),(x+s*7,11),(x+s*5,19),(x+s*7,23),(x,23)],accent)
            p.line((x+s*2,19,x+s*6,14),shade)
        elif feature=='claw':
            band(p,[(x,22),(x+6*s,18),(x+5*s,13)],2,shade)
            panel(p,[(x+6*s,16),(x+8*s,9),(x+5*s,12),(x+3*s,8),(x+2*s,14)],accent)
        elif feature=='leaf':
            panel(p,[(x-s*6,13),(x+s*3,3),(x-s*4,6)],accent)
        elif feature=='tendril':
            for n in (3,7):
                band(p,[(16+s*n,22),(16+s*(n+3),27),(16+s*(n+2),30)],2,accent)
    if feature=='crest':
        for n in range(3):
            band(p,[(13+2*n,11),(12+4*n,2+n)],3,accent)
    # An egg with a curved tip, specular cap and a low, broad equator.
    for y in range(5,29):
        dy = (y-16.5)/12
        w = round((1-dy*dy)**.5 * (10.3+dy*1.9))
        for x in range(16-w,16+w):
            dx = (x-15.5)/w
            t = max(-1,min(1,-dx*.46-dy*.71))
            c = mix(base,light,t*.88) if t>=0 else mix(base,shade,-t*.93)
            if abs(dx)>.94 or y in (5,28):
                c = INK
            elif dy>.55:
                c = mix(c,shade,.36)
            p.point((x,y),c)
    for x,y,r in [(12,12,2),(19,17,2),(11,21,1),(20,11,1),(17,24,1),(23,20,1)]:
        p.rounded_rectangle((x-r,y-r,x+r,y+r),1,accent)
    if feature=='plate':
        band(p,[(5,14),(15,12),(26,14)],3,accent)
        p.rectangle((8,16,23,19),INK)
        p.rectangle((14,14,17,24),accent)
        for x in (11,20):
            p.line((x-1,17,x+1,17),MILK)
    if feature=='hat':
        panel(p,[(3,13),(13,4),(18,4),(28,13),(16,15)],shade)
        band(p,[(4,13),(27,13)],2,accent)
    if feature in ('whorl','shell'):
        p.ellipse((8,10,23,25),shade,INK)
        if feature=='whorl':
            p.line((19,24,12,23,10,18,13,13,19,13,21,18,18,21,14,19,16,16),accent,2)
        else:
            for i in range(6):
                a = i*pi/3
                p.line((16,18,16+7*cos(a),18+7*sin(a)),accent)
            p.regular_polygon(((16,18),4),6,fill=base,outline=accent)
    if feature=='spark':
        p.polygon([(16,9),(18,15),(24,17),(18,19),(16,25),(14,19),(8,17),(14,15)],accent,INK)
        p.rectangle((15,16,17,18),MILK)
    if feature=='fin' and name=='glowlure_angler':
        band(p,[(15,6),(19,2),(24,2),(26,6)],1,accent)
        p.ellipse((23,5,29,11),accent,INK)
    if feature in ('ear','round','bunny','crest'):
        for x in (12,19):
            p.rectangle((x,15,x+1,18),INK)
            p.point((x,15),MILK)
        p.polygon([(13,19),(18,19),(16,22)],GOLD if feature=='crest' else INK)
    p.line((10,13,12,10,14,9),MILK)
    return im


ARMOR = {
    'emberweave':('b04324','ffb92c'), 'stonebound':('737967','e7cf8e'),
    'rimebound':('3d7098','bafaff'), 'mirror_thread':('816997','f9dbff'),
    'abyssal_diving':('996432','4ff4fb'), 'kelp_weave':('237657','adf671'),
    'reedwater':('637242','eec466'), 'rootbound':('764528','bce153'),
    'bathysphere':('187879','f2b55a'), 'trench':('335772','fdd281'),
    'mossveil':('3e753d','dbed78'), 'sovereign':('253758','68f4ed'),
}
SLOTS = {
    'abyssal_diving_helm':('abyssal_diving','helmet'),
    'kelp_weave_greaves':('kelp_weave','leggings'), 'reedwater_waders':('reedwater','boots'),
    'rootbound_greaves':('rootbound','boots'), 'mossveil_cowl':('mossveil','helmet'),
    'mirror_thread_mantle':('mirror_thread','mantle'), 'sovereigns_mantle':('sovereign','mantle'),
    'bathysphere_chestplate':('bathysphere','chestplate'), 'trench_boots':('trench','boots'),
}
for _style in ('emberweave','rimebound','stonebound'):
    for _part in ('helmet','chestplate','leggings','boots'):
        SLOTS[_style+'_'+_part] = (_style,_part)


def armor(name,jewel):
    style,slot = SLOTS[name]
    base,trim = map(rgb,ARMOR[style])
    light,dark = mix(base,MILK,.36),mix(base,INK,.53)
    im,p = canvas()
    def side(points,s,col):
        panel(p,[(15+x if s==1 else 16-x,y) for x,y in points],col)
    if slot=='helmet':
        panel(p,[(4,12),(9,6),(15,4),(22,6),(27,12),(27,25),(23,28),(20,20),(11,20),(8,28),(4,25)],base)
        p.polygon([(5,12),(10,7),(15,5),(15,15),(5,18)],light)
        p.rectangle((8,14,23,20),INK)
        if style=='abyssal_diving':
            p.ellipse((6,8,25,27),GOLD,INK,2)
            p.ellipse((9,11,22,24),mix(trim,INK,.54),INK)
            p.arc((10,12,21,23),183,290,MILK,2)
            for x in [14,18]:
                p.line((x,12,x,23),base)
        else:
            for s in (-1,1):
                side([(1,13),(11,10),(12,7),(14,5),(13,14),(9,18)],s,trim)
                side([(7,16),(11,15),(11,24),(8,26)],s,dark)
                x = 15+s*5
                p.line((x-2,16,x+1,16),trim)
            jewel(p,15,12,4,trim,.87)
    if slot in ('mantle','chestplate'):
        panel(p,[(6,5),(11,4),(13,8),(18,8),(20,4),(25,5),(26,14),
                 (23,17),(24,26),(16,29),(7,26),(8,17),(5,14)],base)
        for s in (-1,1):
            side([(1,10),(10,6),(14,10),(14,15),(8,14),(5,20),(1,22)],s,light if s==-1 else dark)
            if slot=='mantle':
                side([(5,11),(11,9),(14,27),(10,25),(6,29),(2,26)],s,base)
                side([(3,13),(5,16),(9,26),(6,28)],s,trim)
            else:
                side([(5,6),(10,4),(14,7),(15,13),(9,12)],s,base)
                for y in (17,21):
                    side([(1,y+1),(8,y-2),(8,y+1),(1,y+4)],s,dark)
            p.line((16,13,16+s*11,7),trim,2)
        band(p,[(8,24),(15,26),(23,24)],2,trim)
        jewel(p,15,13,5,trim,.7)
    if slot in ('leggings','boots'):
        for s in (-1,1):
            if slot=='leggings':
                side([(0,5),(10,5),(12,12),(11,26),(4,28),(3,15),(0,13)],s,base)
                side([(3,13),(12,11),(11,19),(7,21),(4,19)],s,light if s==-1 else dark)
                side([(4,22),(11,20),(11,24),(4,26)],s,trim)
                jewel(p,16+7*s,16,3,trim,.65)
            else:
                side([(3,8),(11,8),(11,18),(14,22),(14,27),(3,27),(2,20)],s,base)
                side([(2,7),(12,5),(12,11),(3,14)],s,light)
                side([(3,21),(10,18),(14,22),(14,25),(3,25)],s,dark)
                band(p,[(15+s*3,24),(15+s*13,24)],2,trim)
                jewel(p,15+7*s,12,3,trim,.65)
        if slot=='leggings':
            p.rectangle((5,5,26,10),dark,INK)
            p.line((6,7,25,7),trim,2)
            jewel(p,15,8,4,trim,.75)
    return im


def meal(name):
    im,p = canvas()
    if name in MEALS:
        _,broth,top = MEALS[name]
        broth,top = rgb(broth[1:]),rgb(top[1:])
    else:
        broth,top = rgb('ffe299'),rgb('fda368')
    if name=='hunters_skewer':
        band(p,[(2,30),(30,2)],2,GOLD)
        for x in (7,14,21):
            y = 28-x
            panel(p,[(x-5,y),(x,y-5),(x+7,y+2),(x+2,y+7)],broth)
            p.line((x-3,y,x,y-3,x+4,y+1),top,2)
            p.line((x+2,y+4,x+4,y+2),mix(INK,broth,.3),2)
            p.line((x+3,y-5,x+6,y-2),MOSS,3)
        return im
    if name in ('titans_roast','honeyed_ham'):
        band(p,[(16,18),(26,6)],5,MILK)
        p.ellipse((22,1,29,8),MILK,INK)
        p.ellipse((25,5,31,11),MILK,INK)
        p.ellipse((4,8,25,28),mix(INK,broth,.74),INK)
        p.arc((4,9,24,26),180,328,broth,5)
        for n in (11,15,19):
            p.line((n,10,n+3,15),top,2)
        p.ellipse((2,14,18,29),top,INK)
        p.ellipse((5,16,16,26),mix(broth,rgb('ff6495'),.37))
        p.ellipse((8,19,12,23),MILK,INK)
        return im
    if name=='sweetberry_tart':
        p.rounded_rectangle((2,11,29,26),7,broth,INK)
        p.ellipse((2,6,29,23),MILK,INK)
        p.ellipse((4,8,27,21),top,broth)
        for i in range(3):
            p.line((8+5*i,10,14+5*i,19),broth,2)
            p.line((14+5*i,10,8+5*i,19),broth,2)
        p.ellipse((11,7,18,13),top,INK)
        p.line((15,8,20,4),MOSS,3)
        p.point((14,9),MILK)
        return im
    if name=='kelp_wrapped_sashimi':
        for x,y in ((13,6),(3,14)):
            p.rounded_rectangle((x,y,x+15,y+12),4,MILK,INK)
            panel(p,[(x,y+3),(x+10,y-2),(x+16,y+3),(x+4,y+8)],rgb('ff875c'))
            p.line((x+2,y+3,x+6,y+6),MILK)
            p.line((x+6,y+2,x+10,y+5),MILK)
            band(p,[(x+13,y),(x+8,y+6),(x+8,y+12)],4,rgb('274e3a'))
        return im
    tea = name=='scholars_tea'
    soup = name not in ('everfrost_sorbet','wildbloom_salad','spiced_compote')
    bowl = rgb('6952a5') if tea else rgb('3e4278') if name in RARE else rgb('25778f') if name in ('sea_salt_ramen','mana_risotto','frostfin_soup') else OAK
    rim = GOLD if name in RARE or tea or name=='archmages_feast' else mix(bowl,MILK,.38)
    if tea:
        p.ellipse((18,12,30,24),bowl,INK)
        p.ellipse((20,14,28,22),(0,0,0,0),rim)
        p.rounded_rectangle((2,10,22,27),4,bowl,INK)
        p.ellipse((2,8,22,16),broth,rim,2)
        p.arc((5,8,22,14),178,286,MILK)
        p.line((3,23,21,23),rim,2)
        p.line((16,12,19,20),MILK)
        p.rectangle((17,17,21,21),MOSS,INK)
    else:
        panel(p,[(2,14),(29,14),(26,23),(21,28),(10,28),(5,23)],bowl)
        p.polygon([(3,16),(11,17),(13,27),(8,24)],mix(bowl,MILK,.22))
        p.polygon([(21,18),(27,17),(24,23),(20,27),(17,27)],mix(INK,bowl,.6))
        p.line((6,22,16,24,25,22),rim,2)
        p.ellipse((1,8,30,20),rim,INK)
        p.ellipse((3,9,28,17),broth,mix(INK,broth,.49))
        for x,y in ((8,12),(16,14),(23,12),(13,10),(19,11)):
            p.rectangle((x-1,y-1,x+2,y+1),top)
            p.line((x-1,y-1,x+1,y-1),mix(top,MILK,.5))
        p.line((8,15,12,14,13,16),MOSS,2)
        p.line((17,11,19,8,24,9),MOSS,2)
        if name in ('forager_soup','mutton_pottage','hearty_stew','miners_hash','emberroot_curry'):
            p.rectangle((18,9,21,15),MILK,INK)
            p.pieslice((13,5,25,13),180,360,top,INK)
            p.point((18,7),MILK)
        if name in ('frostfin_soup','fishers_bouillabaisse','salmon_chowder'):
            panel(p,[(17,13),(17,4),(21,7),(26,4),(23,13)],top)
        if name in ('everfrost_sorbet','wildbloom_salad','spiced_compote'):
            for x,y in ((10,11),(21,11),(15,8)):
                p.ellipse((x-5,y-5,x+5,y+4),mix(broth,MILK,.16),mix(broth,INK,.34))
                p.arc((x-3,y-3,x+3,y+3),180,266,MILK,2)
                p.rectangle((x+1,y,x+3,y+2),top)
        if name=='sea_salt_ramen':
            band(p,[(20,13),(29,3)],1,GOLD)
            band(p,[(18,12),(24,1)],1,GOLD)
            p.ellipse((5,6,14,15),MILK,INK)
            p.ellipse((7,9,12,13),GOLD)
        if name in ('starlit_consomme','starfall_bisque','archmages_feast'):
            soup = False
            for x,y in ((5,6),(14,3),(24,5)):
                p.line((x-2,y,x+2,y),top)
                p.line((x,y-2,x,y+2),top)
                p.point((x,y),MILK)
    if soup:
        for x in (8,14):
            p.line((x,7,x-1,5,x+1,3,x,1),(*MILK,203))
    return im


def scribe(name, group, original, jewel, phase):
    im,p = canvas()
    manual = group=='breathing_manual'
    accent = rgb(SCHOOLS.get(name,'b7a0db'))
    if group=='manual_page':
        panel(p,[(5,2),(22,2),(27,7),(27,22),(23,27),(22,24),(17,30),(14,26),(5,29)],rgb('ffeac0'))
        panel(p,[(22,2),(27,7),(22,7)],GOLD)
        p.line((8,5,8,25),mix(OAK,MILK,.62))
        for y,n in ((8,7),(11,12),(14,6),(17,13),(20,11),(23,6)):
            p.line((10,y,10+n,y),OAK)
        band(p,[(20,16),(23,28)],2,accent)
        band(p,[(19,17),(17,26)],2,accent)
        jewel(p,20,17,6,accent,.65)
        return im
    if not manual:
        base,_ = palette(original)
        accent = mix(base,MILK,.54)
    else:
        base = mix(INK,accent,.45)
    shade = mix(base,INK,.37)
    panel(p,[(4,5),(23,3),(27,6),(27,27),(6,30),(3,27)],shade)
    panel(p,[(6,23),(26,21),(26,26),(6,29)],MILK)
    p.line((9,26,25,24),mix(OAK,MILK,.62))
    p.polygon([(17,22),(21,22),(21,31),(19,29),(17,31)],GOLD if manual else rgb('c33d58'),INK)
    panel(p,[(3,4),(24,1),(26,2),(26,22),(5,25),(3,24)],base)
    p.line((6,5,24,3,24,20,6,22,6,5),accent)
    p.rectangle((3,5,7,24),shade,INK)
    for y in (7,11,19,22):
        p.line((2,y,7,y),GOLD,2)
        p.point((3,y),MILK)
    if manual:
        for y,row in enumerate(EMBLEMS.get(name,EMBLEMS['unknown'])):
            for x,ch in enumerate(row):
                if ch in ('#','+'):
                    cx,cy=10+x*2,7+y*2
                    p.rectangle((cx,cy,cx+1,cy+1),mix(accent,MILK,.49) if ch=='#' else accent)
                    p.point((cx,cy),MILK)
        p.line((10,19,21,18),GOLD,2)
    else:
        # Bind the original lesson's calligraphy and tiny diagrams into the new cover.
        stamp = original.crop((5,3,12,10)).resize((14,14),0)
        im.paste(stamp,(9,5),stamp)
        if name=='tome_of_the_fifth_page':
            jewel(p,16,12,5,rgb('ffe29b'),phase)
    p.line((22,3,25,3,25,6),GOLD,2)
    p.line((23,21,25,21,25,18),GOLD,2)
    return im


BOOKS = set('keeper_testament last_oath nursery_journal reed_roof_notes sporeback_journal tideward_notes three_bows tome_of_the_fifth_page'.split())
MEAL_NAMES = set(MEALS) | {'sea_salt_ramen','kelp_wrapped_sashimi'}


def special(path, frame, jewel, phase):
    name,group = path.stem,path.parent.name
    if name.endswith('_spawn_egg'):
        return egg(name.removesuffix('_spawn_egg'),frame)
    if name in SLOTS:
        return armor(name,jewel)
    if name in MEAL_NAMES:
        return meal(name)
    if (group in ('breathing_manual','manual_page') or name in BOOKS or name.endswith('_lesson')
            or name.startswith(('battlefield_','drainhouse_','breathmark_'))):
        return scribe(name,group,frame,jewel,phase)
    return None

# Each row is an eight-wide breastplate carving. Reuse its centre on the brow,
# cuffs and greaves, so the complete set reads across the different UV islands.
CARVINGS = {
    'emberweave': [
        '...o....', '..ox....', '..ox.o..', '.oxxox..',
        '.oxxxxo.', '..oxxo..', '...oo...', '..x..x..'],
    'rimebound': [
        '...x....', '.o.x.o..', '..oxo...', 'xxxxxxx.',
        '..oxo...', '.o.x.o..', '...x....', '...o....'],
    'stonebound': [
        '...oo...', '..oxxo..', '.ox..xo.', '.ox..xo.',
        '.ox..xo.', '.oxxxxo.', '..oooo..', '...xx...'],
    'mirror_thread': [
        '..x..x..', '.xo..ox.', '.ox..xo.', '..xxxx..',
        '..xxxx..', '.ox..xo.', '.xo..ox.', '..x..x..'],
    'abyssal_diving': [
        '...xx...', '...oo...', '..oxxo..', '..oxxo..',
        'x..oo..x', 'ox.oo.xo', '.oxxxxo.', '...oo...'],
    'sovereign': [
        '...xx...', 'x..oo..x', 'ox.xx.xo', '.oxxxxo.',
        '..oxxo..', '.ox..xo.', '.x....x.', '...xx...'],
}


def equipment(g):
    for path in (g.ASSETS/'textures/entity/equipment').rglob('*.png'):
        style = path.stem
        if style=='dewglass':
            base,gem = rgb('a9732e'),rgb('95fbfa')
        elif style in ARMOR:
            base,gem = map(rgb,ARMOR[style])
        else:
            continue
        skin = Image.open(path).convert('RGBA')
        assert skin.size==(64,32),path
        out = Image.new('RGBA',(128,64))
        pen = ImageDraw.Draw(out)
        gild = STEEL if style in ('rimebound','mirror_thread','stonebound','reedwater') else GOLD
        for (u,v,w,h,d) in [(0,0,8,8,8),(16,16,8,12,4),(40,16,4,12,4),(0,16,4,12,4)]:
            for face,(x0,y0,fw,fh) in box(u,v,w,h,d).items():
                for y in range(fh):
                    for x in range(fw):
                        a,b=x0+x,y0+y
                        r,green,blue,alpha = skin.getpixel((a,b))
                        if not alpha:
                            continue
                        dist = min(x,fw-1-x)
                        lum = (r+green+blue)/765
                        shade = mix(INK,base,.52+.44*lum)
                        light = mix(shade,gild,.26)
                        c = mix((r,green,blue),shade,.57)
                        hem = False
                        if style=='dewglass':
                            c = gild if lum>.61 else mix(gem,gild,.25)
                        elif face in ('top','bottom','up','down'):
                            c = light if dist==0 or y==0 else shade
                        elif style in CARVINGS:
                            c = light if dist==0 else shade
                            if y==0 or y==fh-2:
                                c = gild
                                hem = True
                            if y==fh-1:
                                c = mix(INK,base,.37)
                            if u==16 and face in ('front','back') and 1<=y<=8:
                                symbol = CARVINGS[style][y-1][x if face=='front' else 7-x]
                                if symbol=='x': c = gem
                                if symbol=='o': c = gild
                            if v==0 and face=='front':
                                if x in (3,4) and y<2: c = gem
                                if x in (0,7) and y in (4,5): c = gild
                            if fw==4 and face in ('front','back'):
                                if y in (2,6) and dist==0: c = gild
                                if y in (3,7) and dist==1: c = gem
                        else:
                            if y==fh-2 and (x+y)%3!=0:
                                c = mix(gild,gem,.4)
                            if dist==0:
                                c = mix(c,INK,.3)
                        pen.rectangle((a*2,b*2,a*2+1,b*2+1),(*c,alpha))
                        pen.point((a*2,b*2),(*mix(c,MILK,.38 if hem else .15),alpha))
                        pen.point((a*2+1,b*2+1),(*mix(c,INK,.17),alpha))
        # A mask outside the vanilla cube unwrap belongs to a custom overlay.
        for y in range(32):
            for x in range(64):
                c = skin.getpixel((x,y))
                if c[3] and not out.getpixel((x*2,y*2))[3]:
                    pen.rectangle((x*2,y*2,x*2+1,y*2+1),c)
        out.save(path)
