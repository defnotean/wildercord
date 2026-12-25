"""A hand drawn shell marking for each of the creature eggs."""
from math import pi, cos, sin
from PIL import Image, ImageDraw
from pixel_tools import (
    Tile, INK, WHITE, EBONY, BONE, STEEL, GOLD, MOSS, WOOD, FLAME, RED, JADE, AZURE, ROSE, BLUE, VIOLET,
)
from inscription_art import mix

SHELLS = {
    'barnacle_hulk_dredger':'115d67',
    'black_bobcat':'292635',
    'bloomclaw_mantis':'f5c0d2',
    'blossom_tanuki':'8a4128',
    'bog_witch_frog':'728220',
    'bramblewalker':'62391d',
    'brine_merchant':'13467c',
    'brook_otter':'593624',
    'brookbill_duck':'9f492d',
    'cackling_hyena':'ecaa4f',
    'caldera_cinderhound':'341727',
    'capcrown_snail':'b08ecb',
    'cinder_bailiff':'803524',
    'cinderfox':'a95234',
    'cinnabar_panda':'c83534',
    'coffer_mimic':'96502a',
    'coral_spine_mako':'253663',
    'cragcleaver_ram':'8e8a8b',
    'delver_mole':'4d1f3a',
    'dread_nautilus_sentinel':'11646b',
    'dripfang_lurker':'886149',
    'duelist':'8e4b2a',
    'dune_cougar':'d58d38',
    'dunestinger':'edb977',
    'fallen_knight':'47618d',
    'floe_penguin':'26222e',
    'foxfire_kitsune':'e6eeff',
    'frost_lynx':'d0cad4',
    'galeclaw':'64bec4',
    'geode_crawler':'30283f',
    'glimmerwing':'92cbf3',
    'gloomstalker':'371443',
    'glowberry_dormouse':'a1552a',
    'glowlure_angler':'276147',
    'gulper_pitcher':'6c9228',
    'hushwing_owlet':'ac9183',
    'karakuri_sentinel':'952a22',
    'lantern_newt':'90cf99',
    'leyweaver_moth':'1b2a55',
    'lumen_stag':'aa8470',
    'lumi_seahorse':'088079',
    'mage_hunter':'302a36',
    'mana_ooze':'ff78ae',
    'mirebath_capybara':'b87041',
    'mossback_tortoise':'53672b',
    'mossveil_dormouse':'8b4927',
    'oathbound_banner_marshal':'afaeb0',
    'oathbound_bastion':'45659e',
    'oathbound_blade_champion':'421828',
    'oathbound_halberdier':'4f628a',
    'oathhold_citizen':'0d6335',
    'paper_lantern_spirit':'ffe1a9',
    'pearl_pup':'e9dbec',
    'pitchback_beetle':'252132',
    'reedback_crab':'a39d5e',
    'reefback_turtle':'79a599',
    'reefgrasp_octopus':'ae5928',
    'ridgeback_stag':'804029',
    'rimecoat_wolverine':'563a31',
    'rimehare':'d9e3ff',
    'rootmolt_strider':'ae5251',
    'sakura_villager':'f6e7ec',
    'sandmaw_wyrm':'d28e3f',
    'shrine_cat':'ff989f',
    'siltcrest_bittern':'e2bd93',
    'singing_moon_whale':'161955',
    'siren_veil_jelly':'542880',
    'skyray':'1f2a63',
    'snapjaw_turtle':'364a22',
    'snowcap_stoat':'efebef',
    'sporeback_snail':'f3d6b1',
    'stonecrest_puffin':'32303d',
    'stonehorn':'657050',
    'strawman':'b3551f',
    'sunwatch_meerkat':'e8ae72',
    'sword_master':'2c2037',
    'thalassor':'053343',
    'thistle_hedgehog':'5a2b24',
    'thunderwing_harpy':'3e5190',
    'timbermaul_bear':'432520',
    'tussock_pika':'a47663',
    'white_rabbit':'e6e2f8',
}


def shell(name):
    base = tuple(bytes.fromhex(SHELLS[name]))
    mark = Tile()
    f,l,b = mark.fill,mark.line,mark.bar
    cream, brown, leaf = BONE[5],WOOD[0],MOSS[3]
    pink, yellow, aqua = ROSE[4],GOLD[4],AZURE[4]

    def dots(ink,r,*centers):
        for x,y in centers:
            mark.oval(ink,x-r,y-r,x+r,y+r)

    def flower(x,y,r,ink):
        for i in range(5):
            a=i*pi*.4+.4
            u,v=x+round(cos(a)*r),y+round(sin(a)*r)
            dots(ink,max(1,r-2),(u,v))
            l(ink,x,y,u,v,w=2)
        dots(BONE[4],1,(x,y))

    def antlers(ink,spread):
        for s in (-1,1):
            x=16 if s==1 else 15
            l(ink,x,28,x+s,23,x+s*spread,18,x+s*8,13,x+s*7,9,w=2)
            l(ink,x+s*5,20,x+s*4,15,w=2)
            l(ink,x+s*spread,18,x+s*12,15,w=2)

    def hexes(ink,edge,centers):
        for x,y in centers:
            mark.pen.polygon((x-5,y-2,x-1,y-5,x+4,y-3,x+5,y+2,x+1,y+5,x-4,y+4),ink,edge)

    def thorns(ink,edge=INK):
        for y in (4,11,18,25):
            for x in range(1+(y%2)*5,36,10):
                f(edge,x-5,y,x+5,y,x+4,y+4,x,y+10,x-5,y+4)
                f(ink,x-4,y,x+4,y,x+3,y+4,x,y+8,x-4,y+4)

    if name=='barnacle_hulk_dredger':
        for x,y,r in ((8,18,5),(13,25,3),(24,8,4),(25,24,4)):
            dots(ROSE[3],r,(x,y))
            dots(pink,r-1,(x-1,y-1))
            dots(RED[0],r-2,(x,y))
    elif name=='black_bobcat':
        for x,y in ((3,23),(9,27),(16,28)):
            f(GOLD[3],x,y,x+5,y-9,x+17,y-17,x+12,y-9)
            l(yellow,x+2,y-4,x+9,y-10,x+15,y-15)
    elif name=='bloomclaw_mantis':
        flower(14,20,5,ROSE[2])
        dots(ROSE[3],3,(23,9),(26,24))
    elif name=='blossom_tanuki':
        l(WOOD[3],12,30,15,24,20,13,w=2)
        flower(20,13,4,pink)
        flower(12,21,3,pink)
        dots(pink,1,(6,14),(23,22))
    elif name=='bog_witch_frog':
        l(MOSS[1],2,19,9,17,16,23,22,18,28,19,w=3)
        mark.orb(RED,20,10,4)
        mark.orb(RED,13,15,3)
        dots(leaf,2,(6,24),(21,24))
    elif name=='bramblewalker':
        l(MOSS[1],10,29,13,19,19,13,22,6,w=4)
        l(MOSS[4],10,29,13,19,19,13,22,6,w=2)
        for x,y,s in ((12,22,-1),(14,18,1),(16,15,-1),(19,11,1),(20,9,-1),(19,23,1)):
            f(MOSS[4],x,y,x+s*4,y-5,x+s*5,y-2,x+s*2,y)
    elif name=='brine_merchant':
        for y in (7,13,19,25):
            for x in range(1+((y//6)%2)*5,32,10):
                l(GOLD[3],x-5,y,x-2,y+3,x+2,y+3,x+5,y,w=2)
                l(yellow,x-2,y+3,x+2,y+3)
    elif name=='brook_otter':
        dots(BONE[3],3,(19,10),(18,24),(10,18),(24,15))
        dots(BONE[4],2,(19,9),(17,23),(10,18),(13,16))
        dots(cream,1,(6,13),(24,18))
    elif name=='brookbill_duck':
        for x,y in ((-2,20),(6,26),(13,30)):
            l(BLUE[3],x,y,x+8,y-6,x+18,y-9,x+23,y-15,w=4)
            l(BLUE[4],x+3,y-4,x+8,y-8,x+17,y-10)
    elif name=='cackling_hyena':
        for x,y in ((7,15),(18,8),(18,20),(11,28)):
            mark.rim(brown,x-4,y-3,x+4,y+4,w=2)
            dots(brown,1,(x+2,y-1))
        dots(brown,1,(24,14),(13,14),(24,24))
    elif name=='caldera_cinderhound':
        for path in ((3,11,8,14,15,18,19,17,25,12,29,10),
                     (17,1,21,7,22,14),(7,27,10,22,15,18),(17,18,19,23,26,27),(20,24,26,20)):
            l(FLAME[1],*path,w=4)
            l(FLAME[3],*path,w=2)
            l(FLAME[4],*path)
    elif name=='capcrown_snail':
        for x,y,r in ((9,18,5),(21,11,5),(21,24,3)):
            b(cream,x-2,y,x+2,y+r)
            mark.oval(RED[3],x-r,y-r,x+r,y+2)
            dots(BONE[5],1,(x-2,y-2),(x+2,y-3))
    elif name=='cinder_bailiff':
        for i in range(3):
            x=8*i-4
            f(FLAME[2],x,25,x+2,18,x+11,12,x+14,7,x+13,14,x+4,21)
            l(FLAME[3],x+2,21,x+4,18,x+11,13,w=2)
    elif name=='cinderfox':
        f(cream,3,24,5,15,11,11,17,10,20,14,16,13,9,17,6,22,6,26)
        f(cream,20,4,24,8,28,15,23,19,17,20,13,17,19,18,24,14,24,10)
        f(cream,10,20,16,24,23,25,18,29,12,26)
    elif name=='cinnabar_panda':
        dots(cream,5,(22,10),(7,20),(12,23),(23,27))
        dots(BONE[4],1,(25,14),(5,14))
    elif name=='coffer_mimic':
        for x in (6,12,19,25):
            l(brown,x,2,x+1,28)
        b(brown,1,12,30,18)
        b(GOLD[3],1,13,30,16)
        l(yellow,3,13,28,13)
        b(GOLD[0],11,10,20,21)
        b(GOLD[3],12,11,19,20)
        l(GOLD[5],12,18,12,11,19,11)
        dots(INK,1,(15,14))
        b(INK,15,15,16,18)
    elif name=='coral_spine_mako':
        for x,y in ((3,18),(13,13),(18,23)):
            f(pink,x,y,x+13,y-6,x+11,y+2,x+8,y-1,x+5,y+5,x+3,y+1)
    elif name=='cragcleaver_ram':
        for x,s in ((14,-1),(17,1)):
            l(EBONY[1],x,28,x,16,x+s*3,12,x+s*7,12,x+s*10,15,
              x+s*10,19,x+s*6,21,x+s*4,19,x+s*5,17,w=3)
    elif name=='delver_mole':
        for i in (0,5,10):
            f(pink,i+4,23+i//2,i+6,17+i//2,i+11,13+i//2,i+20,8+i//2,i+15,14+i//2)
    elif name=='dread_nautilus_sentinel':
        l(GOLD[0],7,29,7,21,13,13,20,11,24,15,24,20,20,22,16,19,18,16,w=7)
        l(GOLD[3],7,29,7,21,13,13,20,11,24,15,24,20,20,22,16,19,18,16,w=4)
        l(GOLD[0],23,15,21,14,16,15,14,19,16,22,20,23,22,22)
        for a in ((3,23,10,24),(7,15,11,19),(14,9,16,14),(22,9,20,15),(22,18,26,18)):
            l(GOLD[1],*a)
    elif name=='dripfang_lurker':
        f(cream,2,18,9,13,15,13,20,9,29,12,25,20,23,13,21,23,19,14,15,16,
          13,25,11,16,9,17,7,24,6,18)
    elif name=='duelist':
        f(yellow,6,29,14,17,4,21,9,16,16,14,25,5,20,14,27,14,18,18,12,27)
        l(FLAME[5],11,22,17,15,23,9,w=2)
    elif name=='dune_cougar':
        dots(cream,3,(8,21),(23,15),(14,26))
        dots(cream,2,(17,11),(2,14),(23,24),(21,5),(16,18))
    elif name=='dunestinger':
        for x,y in ((13,11),(18,9),(23,11),(24,16),(22,21),(18,24),(13,25)):
            dots(brown,2,(x,y))
        f(brown,10,18,9,13,12,10,15,13)
        f(brown,5,27,10,22,15,26)
    elif name=='fallen_knight':
        l(RED[2],8,29,13,24,18,25,24,18,w=2)
        l(RED[2],18,25,19,30,21,23,27,22)
        l(STEEL[0],1,19,29,11,w=8)
        l(STEEL[3],1,19,29,11,w=6)
        l(STEEL[5],1,16,29,8)
        for x,y in ((7,17),(16,15),(23,13)):
            mark.dot(STEEL,x,y,1)
    elif name=='floe_penguin':
        mark.oval(cream,8,14,23,32)
        mark.oval(WHITE,10,15,19,27)
    elif name=='foxfire_kitsune':
        for i in (0,7,14):
            y=28+i//3
            f(AZURE[3],4+i,y,6+i,y-8,12+i,y-12,16+i,y-18,15+i,y-11,9+i,y-5,9+i,y)
        f(AZURE[3],16,14,17,9,21,5,19,11)
    elif name=='frost_lynx':
        for x,y in ((8,16),(16,22),(20,11),(25,19)):
            f(EBONY[1],x-3,y+4,x-3,y,x+2,y-4,x+3,y)
    elif name=='galeclaw':
        f(BONE[4],5,24,9,16,12,15,15,11,18,10,22,4,22,12,17,18,9,23)
        f(GOLD[3],7,26,16,21,22,15,22,17,27,12,24,20,17,23,19,25)
        l(cream,5,24,19,10)
        l(base,7,25,20,14,23,9)
    elif name=='geode_crawler':
        for x,y,r in ((10,21,6),(23,10,5),(22,25,3)):
            mark.jewel(VIOLET,x,y,r,r+1)
            dots(VIOLET[1],r-3,(x,y))
            mark.spot(VIOLET[5],x-1,y-r+2)
    elif name=='glimmerwing':
        for x,y in ((10,16),(16,22),(23,11),(7,24)):
            f(cream,x-5,y+4,x-3,y,x+5,y-5,x+3,y)
    elif name=='gloomstalker':
        for x,y in ((8,17),(15,15),(20,20)):
            f(VIOLET[3],x-6,y+7,x-3,y,x+7,y-7,x+4,y-1)
    elif name=='glowberry_dormouse':
        l(WOOD[0],11,29,14,20,20,9,w=2)
        l(WOOD[0],14,20,23,17,w=2)
        for x,y in ((20,10),(10,17),(19,22)):
            mark.orb(FLAME,x,y,4)
    elif name=='glowlure_angler':
        for x,y in ((8,20),(16,23),(23,14)):
            l(GOLD[3],22,4,18,9,x,15,x,y,w=2)
            mark.orb(GOLD,x,y,3)
            dots(cream,1,(x,y))
    elif name=='gulper_pitcher':
        l(MOSS[0],1,21,29,9,w=3)
        for x,y in ((5,18),(11,16),(17,13),(23,11)):
            f(RED[3],x,y,x+5,y-2,x+4,y+6)
    elif name=='hushwing_owlet':
        dots(BONE[4],6,(17,14))
        dots(base,5,(20,12))
        dots(yellow,2,(11,24),(23,22))
        dots(cream,1,(6,16),(25,15),(17,25))
    elif name=='karakuri_sentinel':
        for x in (6,14,22):
            l(WOOD[0],x,0,x,28)
        for i in range(8):
            a = pi*i/4
            l(GOLD[3],13,18,round(13+9*cos(a)),round(18+9*sin(a)),w=3)
        dots(GOLD[3],7,(13,18))
        dots(RED[1],3,(13,18))
        dots(yellow,2,(22,8))
    elif name=='lantern_newt':
        dots(cream,3,(8,19),(19,10),(24,18))
        dots(BONE[4],2,(16,24),(6,12))
    elif name=='leyweaver_moth':
        for x,s in ((14,-1),(17,1)):
            f(AZURE[3],x,15,x+6*s,12,x+10*s,16,x+7*s,21,x+s*3,20)
            l(aqua,x+s,16,x+4*s,14,x+8*s,15)
            l(aqua,x,12,x+s*4,8,w=2)
            f(AZURE[3],x,19,x+s*4,23,x+s*2,26)
        b(aqua,15,13,16,21)
    elif name=='lumen_stag':
        antlers(cream,7)
    elif name=='lumi_seahorse':
        for y in (0,7,14,21,28):
            for x in range(0 if y%2 else 5,33,10):
                mark.oval(AZURE[1],x-5,y-4,x+5,y+4)
                mark.oval(JADE[3],x-4,y-4,x+4,y+2)
                l(aqua,x-3,y+1,x,y+3,x+3,y+1,w=2)
    elif name=='mage_hunter':
        for x,s in ((14,-1),(17,1)):
            for y in (14,20):
                f(VIOLET[3],x,y+5,x-2*s,y,x+5*s,y-3,x+10*s,y-6,x+8*s,y-2)
    elif name=='mana_ooze':
        for x,y,r in ((11,19,5),(21,11,4),(19,24,3),(25,19,2)):
            mark.oval((255,161,205),x-r,y-r,x+r,y+r)
            mark.rim(WHITE,x-r,y-r,x+r,y+r)
            dots(WHITE,1 if r>2 else 0,(x-1,y-1))
    elif name=='mirebath_capybara':
        f(WOOD[1],0,18,11,15,16,19,21,14,27,14,31,21,25,32,4,32)
        l(WOOD[0],0,20,9,17,14,21,20,19,24,16,29,17,w=3)
        l(WOOD[0],16,13,21,9,25,11,w=2)
        l(base,12,18,14,19,17,16,w=2)
    elif name=='mossback_tortoise':
        hexes((159,136,107),BONE[3],[(17,4),(18,15),(8,21),(24,24),(28,10)])
    elif name=='mossveil_dormouse':
        f(BONE[4],9,27,14,24,7,22,6,20,10,20,5,17,5,13,9,16,10,12,12,15,12,19,15,23,
          16,19,14,12,17,14,17,8,20,10,22,5,25,10,23,14,26,13,24,17,19,18,17,22)
        l(BONE[3],9,26,16,23,22,12)
    elif name=='oathbound_banner_marshal':
        f(GOLD[3],8,2,23,2,23,27,16,21,8,27)
        f((19,99,62),10,1,21,1,21,23,16,19,10,23)
        mark.jewel(GOLD,15,13,3,5)
        l(yellow,12,13,19,13,w=2)
    elif name=='oathbound_bastion':
        for x in range(4,28,8):
            b(GOLD[3],x,13,x+4,20)
            l(yellow,x,14,x+4,14)
        b(GOLD[3],2,17,29,20)
        l(GOLD[1],2,21,29,21)
    elif name=='oathbound_blade_champion':
        for x,s in ((13,-1),(18,1)):
            f(RED[2],x,28,x+10*s,19,x+9*s,10,x+7*s,15,x+4*s,22,x+2*s,20)
            l(FLAME[3],x,27,x+8*s,18,x+9*s,15,w=2)
        b(GOLD[3],14,6,17,24)
        f(GOLD[3],14,22,17,22,16,30)
        b(yellow,10,13,21,14)
        l(GOLD[5],15,7,15,26)
    elif name=='oathbound_halberdier':
        l(AZURE[2],7,29,21,8,w=4)
        l(aqua,7,29,21,8,w=2)
        f(aqua,11,18,14,9,18,6,16,11,23,15,25,11,25,17,21,21,20,17,14,14)
        l(WHITE,8,27,22,6)
    elif name=='oathhold_citizen':
        for i in range(7):
            a=pi*(i+1)/8
            l(yellow,15,23,round(15+13*cos(a)),round(23-16*sin(a)),w=2)
        dots(base,8,(15,24))
        dots(yellow,6,(15,24))
        b(base,0,24,30,30)
        l(GOLD[3],1,23,30,23,w=2)
    elif name=='paper_lantern_spirit':
        l(RED[1],16,0,16,31,w=2)
        mark.oval(RED[1],7,8,24,22)
        mark.oval(FLAME[3],8,9,23,21)
        mark.oval(FLAME[4],10,13,22,20)
        mark.rim(RED[2],12,9,19,21)
        b(RED[1],13,6,18,8)
        b(RED[1],13,21,18,23)
        for x in (5,10,21,26):
            f(FLAME[3],x,30,x+1,21,x+3,26,x+5,22,x+3,30)
    elif name=='pearl_pup':
        for x,y in ((7,16),(20,10),(15,23),(25,23)):
            dots(AZURE[4],4,(x,y))
            dots((184,246,255),3,(x-1,y-1))
            dots(WHITE,1,(x-2,y-2))
    elif name=='pitchback_beetle':
        dots(GOLD[3],5,(16,9))
        dots(base,4,(16,7))
        mark.oval(GOLD[3],9,13,22,26)
        l(GOLD[5],10,17,12,14,17,14)
        b(GOLD[0],15,14,16,26)
        for x,s in ((10,-1),(21,1)):
            for y in (14,20):
                l(GOLD[3],x,y,x+3*s,y-1,x+5*s,y+2,w=2)
    elif name=='reedback_crab':
        for x,s in ((13,1),(18,-1)):
            f(FLAME[2],x,10,x-4*s,15,x,13,x-s,18,x-5*s,21,x-9*s,17,x-7*s,13)
            f(FLAME[3],x,10,x-5*s,16,x,14,x-2*s,18,x-6*s,19,x-8*s,16,x-6*s,13)
            l(FLAME[2],x-6*s,18,x-7*s,22,x-3*s,26,w=2)
            l(FLAME[4],x-6*s,13,x-2*s,11)
    elif name=='reefback_turtle':
        hexes((245,110,105),(134,53,62),[(16,15),(16,3),(16,27),(5,9),(27,9),(5,21),(27,21)])
    elif name=='reefgrasp_octopus':
        l(FLAME[2],8,30,7,23,10,18,20,13,22,9,18,7,w=7)
        for x,y in ((8,26),(7,20),(12,17),(17,15),(22,12),(22,8),(18,7),(25,24)):
            dots(GOLD[4],2,(x,y))
            dots(FLAME[3],1,(x,y))
    elif name=='ridgeback_stag':
        antlers(BONE[4],9)
        l(BONE[4],11,16,8,14,7,11,w=2)
        l(BONE[4],20,16,23,14,24,11,w=2)
    elif name=='rimecoat_wolverine':
        for x,y in ((0,20),(3,27)):
            f(BONE[3],x,y,x+4,y-6,x+17,y-13,x+14,y-10,x+24,y-15,
              x+19,y-8,x+14,y-7,x+11,y-3,x+10,y-5)
    elif name=='rimehare':
        b((137,168,251),0,23,30,31)
        for x,y,r in ((4,21,3),(11,17,2),(14,24,4),(20,18,3),(26,22,3),(24,12,1)):
            dots(BLUE[2],r,(x,y))
    elif name=='rootmolt_strider':
        l(leaf,13,29,15,20,21,12,w=2)
        for x,y,s in ((16,17,1),(14,23,-1),(16,25,1)):
            f(leaf,x,y,x+1*s,y-6,x+s*7,y-9,x+s*6,y-4)
            l(MOSS[2],x,y,x+s*5,y-7)
    elif name=='sakura_villager':
        l(WOOD[2],20,31,17,24,10,20,w=2)
        flower(10,21,4,ROSE[4])
        flower(20,12,5,ROSE[4])
        f(leaf,18,26,20,21,27,19,24,24)
        f(leaf,4,11,9,8,8,12,4,14)
    elif name=='sandmaw_wyrm':
        l(RED[1],3,25,6,16,13,10,22,9,28,14,w=5)
        l(RED[1],26,29,16,26,15,21,18,17,23,18,21,21,w=3)
        for i in range(7):
            a=i*pi/7
            f(BONE[4],(16+round(11*cos(a)),20-round(11*sin(a))),
              (16+round(6*cos(a)),20-round(6*sin(a))),
              (16+round(11*cos(a+.25)),20-round(11*sin(a+.25))))
    elif name=='shrine_cat':
        mark.orb(GOLD,11,17,7)
        f(GOLD[1],7,16,10,14,12,16,14,14,16,16,12,21)
        for x,y in ((19,8),(21,23),(26,16)):
            mark.orb(GOLD,x,y,3)
    elif name=='siltcrest_bittern':
        for x,y in ((9,10),(21,7),(24,16),(20,22)):
            l(WOOD[2],10,29,12,y+6,x,y,w=2)
            l(WOOD[1],x,y,x-3,y+5,w=3)
        dots(WOOD[3],1,(7,16),(22,26),(25,13))
    elif name=='singing_moon_whale':
        dots(yellow,5,(13,10))
        dots(base,5,(16,8))
        l(yellow,8,26,16,20,25,13)
        for x,y in ((9,25),(16,20),(24,14),(20,8),(6,17),(22,24)):
            mark.glint(GOLD,x,y,2)
    elif name=='siren_veil_jelly':
        for i in range(4):
            x=12+i*4
            l(AZURE[3],x,11,x-3,16,x-7,19,x-6,25,x-9,29,w=2)
        f(aqua,8,12,12,6,19,5,24,8,27,16,22,13,16,13)
        l(AZURE[2],9,12,15,11,23,13,27,16,w=2)
    elif name=='skyray':
        for x,y,r in ((11,21,6),(21,11,5),(7,12,2),(24,23,3),(17,27,2)):
            f((160,181,250),x-r,y,x-2,y-2,x,y-r,x+2,y-2,x+r,y,x+2,y+2,x,y+r,x-2,y+2)
            mark.glint(STEEL,x,y,r)
            mark.spot(WHITE,x-1,y-1,x+1,y-1,x-1,y+1,x+1,y+1)
    elif name=='snapjaw_turtle':
        thorns((148,165,81),MOSS[0])
    elif name=='snowcap_stoat':
        dots(EBONY[1],3,(11,18),(19,8))
        dots(EBONY[1],1,(8,13),(21,16),(25,12),(17,17))
        f(EBONY[1],4,26,13,25,23,19,14,29)
    elif name=='sporeback_snail':
        l(VIOLET[1],15,13,14,18,10,22,15,27,21,25,20,21,17,21,17,24,w=2)
        for x,y,r in ((16,11,8),(7,18,4),(24,17,4)):
            f(VIOLET[2],x-r,y+1,x-r+1,y-2,x,y-r+1,x+r-1,y-2,x+r,y+1)
            l(VIOLET[4],x-r+1,y-2,x,y-r+1)
            l(VIOLET[1],x,y+1,x,y+4,w=2)
    elif name=='stonecrest_puffin':
        f(FLAME[3],0,18,15,13,26,4,23,14,14,18)
        f(WHITE,0,18,16,16,25,11,18,19,7,21,2,20)
        f(STEEL[4],15,30,19,24,28,17,29,22)
    elif name=='stonehorn':
        dots(MOSS[2],2,(9,14),(20,24),(13,24),(6,21),(26,18))
        l(BONE[3],17,2,19,8,11,15,12,21,17,23,20,20,18,17,w=6)
        l(cream,18,3,20,8,12,15,13,20,17,22,w=3)
    elif name=='strawman':
        for x,y in ((0,10),(0,17),(11,29),(20,29),(30,22),(31,11),(23,5)):
            l(GOLD[3],x,y,15,16,w=4)
            l(GOLD[4],x,y,15,16)
        mark.orb(GOLD,15,16,3)
    elif name=='sunwatch_meerkat':
        for x,y in ((18,9),(9,16),(20,23),(2,25)):
            f(WOOD[1],x-8,y,x,y-4,x+8,y,x,y+4)
            f(BONE[3],x-5,y,x,y-2,x+5,y,x,y+2)
            dots(WOOD[1],1,(x,y))
    elif name=='sword_master':
        l(VIOLET[2],1,16,20,0,w=3)
        l(VIOLET[2],8,32,29,15,w=3)
        l(VIOLET[2],16,31,30,21,w=2)
        l(GOLD[3],6,26,14,20,25,6,w=3)
        l(GOLD[5],6,25,14,19,20,11)
        l(GOLD[3],16,10,24,16,w=3)
        l(GOLD[5],17,9,25,15)
    elif name=='thalassor':
        for x,s in ((14,-1),(17,1)):
            for i in range(3):
                f(AZURE[2],x+3*s,22+i*4,x+8*s,17+i*4,x+13*s,16+i*4,x+8*s,21+i*4)
            l(AZURE[3],x+4*s,9,x+5*s,15,x,17,w=2)
        b(AZURE[3],14,7,17,30)
        f(aqua,12,9,16,4,19,9)
        l(aqua,15,6,15,20)
    elif name=='thistle_hedgehog':
        l(leaf,15,31,16,18,18,13,w=2)
        l(leaf,15,26,9,21,w=2)
        f(leaf,16,27,23,19,26,19,23,24)
        for x,y in ((18,13),(9,20)):
            dots(leaf,3,(x,y+2))
            f(VIOLET[3],x,y+1,x-6,y-4,x-3,y-3,x-2,y-6,x,y-4,x+2,y-7,x+3,y-3,x+6,y-4)
    elif name=='thunderwing_harpy':
        for x,y in ((6,24),(3,12),(20,30),(27,22),(13,6)):
            l(STEEL[3],x-6,y+2,x+5,y-5,w=3)
        f(GOLD[5],20,3,25,3,17,11,23,11,8,29,14,17,9,17)
    elif name=='timbermaul_bear':
        dots((138,152,55),5,(11,21))
        for x,y in ((8,14),(14,12),(20,17),(23,23)):
            f((163,173,73),x-2,y+1,x,y-4,x+6,y-8,x+2,y)
    elif name=='tussock_pika':
        for x,y in ((14,6),(8,15),(24,12),(16,19),(23,24),(9,26)):
            f((93,63,54),x-4,y+1,x-1,y-3,x+2,y-3,x+3,y,x,y+3,x-3,y+3)
    elif name=='white_rabbit':
        f(RED[1],0,9,15,13,31,9,29,21,14,19,1,22)
        l(RED[3],1,13,16,16,30,12,w=3)
        l(RED[2],1,19,16,17,30,18,w=3)
        b(RED[1],13,12,18,32)
        b(RED[3],14,13,17,18)
        l(RED[4],14,13,17,13)
    else:
        raise ValueError(name)
    # Paint in the curvature after the markings so even the enamel on a strap
    # follows the shell. The highlight is a single cluster at inventory scale.
    outline = [(12,2),(19,2),(23,5),(26,10),(28,16),(28,21),
               (26,26),(21,29),(11,29),(6,26),(3,21),(3,16),(5,10),(8,6)]
    mask=Image.new('L',(32,32))
    ImageDraw.Draw(mask).polygon(outline,255)
    p = Tile()
    for x in range(3,29):
        for y in range(2,30):
            if not mask.getpixel((x,y)):
                continue
            sample = mark.image.getpixel((x,y))
            col = sample[:3] if sample[3] else base
            radius = ((x-12)/15)**2+((y-12)/17)**2
            if radius>1.19:
                col=mix(col,INK,.48)
            elif radius>.91:
                col=mix(col,INK,.32)
            elif radius>.62:
                col=mix(col,INK,.16)
            elif radius<.13:
                col=mix(col,WHITE,.11)
            elif radius<.34:
                col=mix(col,WHITE,.05)
            if not mask.getpixel((x-1,y)) or not mask.getpixel((x,y-1)):
                col=mix(col,INK,.35)
            elif not mask.getpixel((x+1,y)) or not mask.getpixel((x,y+1)):
                col=mix(col,INK,.5)
            p.spot(col,x,y)
    p.line(mix(base,WHITE,.45),8,10,10,7,14,5)
    p.line(WHITE,9,9,12,6,w=2)
    p.spot(WHITE,12,7,11,8,10,9)
    return p.finish()
