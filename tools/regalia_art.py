"""Animated boss attachments. All coordinates are local to the source rigs' rest pose."""
import json
from math import sin, cos, radians
from PIL import Image
from inscription_art import mix

# Base metal, luminous mineral. Java parts use the last 20 x 12 UV tile.
PALETTES = {
    'ashen_stag/skin': ('ab5836','ffb854'),
    'drowned_bell_warden/skin': ('b28852','44ffdc'),
    'frost_wyrmling/skin': ('75aaca','c8ffff'),
    'hollow_matron/skin': ('805778','ff3854'),
    'lantern_bearer/skin': ('ba7639','ffe79e'),
    'rootcoil_serpent/skin': ('47846a','b8ff79'),
    'glass_cartographer': ('627aaa','82fdff'),
    'ferryman': ('ad8c4e','baff94'),
    'hollow_bell': ('a1815f','58dffe'),
    'kiln_widow': ('884039','ff9748'),
    'gravekeeper': ('807493','bd9aff'),
    'sandmaw_wyrm': ('b56837','ffe1a1'),
    'timbermaul_bear': ('754833','f7d6a3'),
    'root_guardian': ('70543c','beff75'),
    'star_eater': ('6445a5','ff95fe'),
    'storm_conductor': ('b18e51','aaf5ff'),
    'tide_scribe': ('398a99','82ffce'),
    'bramblewalker': ('915932','ffaf50'),
    'gloomstalker': ('416589','98fbff'),
    'oathbound_bastion/skin': ('ae8646','ffbd4e'),
    'oathbound_blade_champion/skin': ('935f65','ff6851'),
    'oathbound_halberdier/skin': ('6d8798','7eeaff'),
    'oathbound_banner_marshal/skin': ('9e454f','ffd970'),
    'shrine_cat_freya': ('b9528a','ffcfef'),
    'shrine_cat_kuro': ('695095','b499ff'),
    'shrine_cat_odie': ('b57130','ffde79'),
    'shrine_cat_yuki': ('628eb7','92ffff'),
}
RIGS = {
    'overhaul/archivist': ('b78c51','48fff1','runes'),
    'overhaul/cinder_warden': ('814036','ff832e','glow'),
    'overhaul/thalassor': ('337a93','74faff','glow'),
    'trials/kharvok': ('a74a30','ffbd59','glow'),
    'trials/nyxara': ('7c539e','ff96f5','glow'),
    'trials/vaelkhor': ('bb8c40','96fff3','glow'),
}


def rgb(code):
    return tuple(bytes.fromhex(code))


def enamel(im, metal, light):
    """Tint shadows toward the encounter and pick out the top bevel. Preserve every cutout."""
    src = im.copy()
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a = src.getpixel((x,y))
            if not a:
                continue
            value = (r+g+b)/765
            shade = mix((10,9,27),metal,value*.75)
            color = mix((r,g,b),shade,.23*(1-value))
            if y > 0 and x > 0:
                above = src.getpixel((x,y-1))
                if (not above[3] or sum(above[:3])+110<r+g+b) and value>.17:
                    color = mix(color,light,.21)
                elif y+1<im.height and not src.getpixel((x,y+1))[3]:
                    color = mix(color,(10,8,29),.28)
            px[x,y] = (*color,a)


def tile(skin, glow, u, v, metal, gem):
    for y in range(12):
        for x in range(20):
            if x < 12:
                shade = (.28,.47,.81,.63,.47,.34)[x%6]
                if y in (2,5,9):
                    shade = .92 if y==2 else .7
                color = mix((21,15,29),metal,shade)
                if (x+y)%8==0:
                    color = mix(color,(255,226,151),.34)
            else:
                color = mix(metal,gem,.86 if (x+y)%4 else .53)
                if glow is not None:
                    glow.putpixel((u+x,v+y),(*gem,230 if (x+y)%3 else 140))
            skin.putpixel((u+x,v+y),(*color,255))


def rig(g, stem, palette):
    geo_path = g.ASSETS / f"models/entity/{stem}.geo.json"
    data = json.loads(geo_path.read_text())
    bones = {b['name']:b for b in data['minecraft:geometry'][0]['bones']}
    name = stem.split('/')[-1]
    base = g.ASSETS / 'textures/entity'
    path = base / (stem+'.png')
    emission = base / (stem+'_'+palette[2]+'.png')
    skin, glow = Image.open(path).convert('RGBA'), Image.open(emission).convert('RGBA')
    metal, gem = map(rgb,palette[:2])
    enamel(skin,metal,gem)
    tile(skin,glow,232,240,metal,gem)
    import hero_armor
    hero_armor.adorn(name,bones,skin,glow)
    skin.save(path)
    glow.save(emission)

    def box(joint, x,y,z, w,h,d, roll=0, pitch=0, lit=False):
        # Band, edge and gem each have a dedicated swatch in the unused lower-right corner.
        uv = {side:{'uv':[244 if lit else 232,240], 'uv_size':[8 if lit else 12,12]}
              for side in ('north','south','east','west','up','down')}
        cube = dict(origin=[round(x-w/2,3),round(y-h/2,3),round(z-d/2,3)],
                    size=[w,h,d],pivot=[x,y,z],rotation=[pitch,0,roll],uv=uv)
        bones[joint].setdefault('cubes',[]).append(cube)

    for s in (-1,1):
        if name=='archivist':
            # Stacked, tipped book leaves framing the mask and loose bookmark tails.
            for i in range(3):
                box('head',s*(6.6+i*1.4),48-i*1.1,-2.7,1.5,10-i,4,-s*(15+i*12))
                box('head',s*(6.6+i*1.4),48-i*1.1,-4.8,.7,8-i,.45,-s*(15+i*12),lit=True)
            box('chest',s*5,31,-6,2,15,1,s*8)
            box('chest',s*5.7,24,-6,1.6,1.6,1.2,45,lit=True)
        elif name=='cinder_warden':
            # Tapered furnace chimneys with white-hot throats.
            for i in range(3):
                box('chest',s*(8+i),38+i*3,3,5-i,4,5-i,s*16)
                box('chest',s*(8+i),39+i*3,.45+i*.5,3-i*.65,.7,.5,s*16,lit=True)
            box('head',s*3,43,-6.8,5,1.5,1.6,s*18)
            box('head',s*5,46,-4,2,9,2,-s*24)
        elif name=='thalassor':
            # Gill fans swept back from the jawline, edged with bioluminescence.
            for i in range(4):
                box('head',s*(8+i*.9),29-i*2,-25,1.5,5,13,s*(22+i*8),-38+i*16)
                box('head',s*(9+i*.9),29-i*2,-25,.65,1,14,s*(22+i*8),-38+i*16,True)
            box('jaw',s*6,19,-39,1.5,6,2,s*9,12)
        elif name=='kharvok':
            # Ram cheek guards, stepped iron gorget and rivet heads.
            for i in range(3):
                box('chest',s*(4+i*1.9),42-i*3,-6,9,3,2,s*22)
                box('chest',s*(5+i*1.9),42-i*3,-7.2,1.5,1.5,.7,45,lit=True)
            box('head',s*5,51,-4,2,8,4,s*13,18)
            box('head',s*4.4,54,-6,1,5,1,s*13,lit=True)
        elif name=='nyxara':
            # A broken night halo, with alternating lunar glass and metal.
            for i in range(5):
                a = radians(18+i*29)
                x,y = s*10*sin(a),52+10*cos(a)
                box('head',x,y,3,4.3,1.5,1.4,s*(18+i*29),lit=i%2==1)
            box('chest',s*6,40,-4,1,12,1,s*14)
            box('chest',s*7.6,33,-4,2,2,1,45,lit=True)
        elif name=='vaelkhor':
            # Swept vanes following the sovereign’s head.
            for i in range(3):
                box('head',s*(6.2+i*1.9),57-i,-9,2,11-i,2,-s*(15+i*16),-18)
                box('head',s*(6.2+i*1.9),57-i,-10.2,.8,8-i,.5,-s*(15+i*16),-18,True)
            box('chest',s*6,41,-7,8,1.2,2,s*20)
            box('chest',s*8,39,-7,1,6,1,s*15,lit=True)
    geo_path.write_text(json.dumps(data,separators=(',',':'))+'\n',newline='\n')

SCHOOLS = {
    'ember':'ff6d36', 'tide':'3ed4f8', 'iron':'c7ddf2', 'dune':'ffba65',
    'dawn':'ffce6b', 'thunder':'f7e954', 'gale':'93ffe0', 'verdant':'88d247',
    'venom':'bfef35', 'hollow':'ad83ff', 'stone':'b59379', 'starlit':'b1b3ff',
    'echo':'68e8df', 'hourglass':'f3ca7a', 'crimson':'fb3955', 'rime':'95e3fc',
}


# Keep the slots in sync with GuardianPanels.Finish. The final two materials
# are the only emissive surfaces. Splitting glass from the light source keeps
# the thin face and gauge marks visible in daylight.
PANELS = {
    'glass_cartographer':'2a3348 18202e 455978 e3ae5c 246687 56bcd2 76fffa ffffea',
    'hollow_bell':'302d39 231e29 417d73 c48a51 235059 6bd8ad 3fffc6 faffec',
    'kiln_widow':'34232d 2c222a 9a3f29 cc7041 643443 d16539 ff6d24 ffd583',
}


# Additional material strips occupy a dedicated 256x128 region to the right
# of each painted skin. Preserve the placement of the original phase masks.
INSETS = {
    'rootcoil_serpent/skin':'36402e 182728 258363 d89147 165047 9dc45b b2ff68 fffab4',
    'bramblewalker': '403031 291f23 985136 d8994b 567237 a6bd4c ff7130 ffe2a0',
    'gloomstalker': '303551 141935 4f72ab cda765 376087 9ddff3 54eaff f6ffff',
    'shrine_cat_yuki': '4c567d 232c48 567cd0 f4c674 355886 aee7ff 8cdeff f6faff',
    'shrine_cat_kuro': '3b2d5a 1f1630 77509c d89050 493773 c7baf5 b88cfc ffedff',
    'shrine_cat_freya': '673446 2f2139 b53657 eebb62 803558 ffab9d f764ad fff1c5',
    'shrine_cat_odie': '6c482f 302437 c96428 f1b85d 814239 ffcd80 ffa94b fff3b8',
    'oathbound_halberdier/skin': '4b5271 272b44 547cb2 d6c495 384d79 c0dafa 41d6ff e6ffff',
    'oathbound_banner_marshal/skin': '67423c 2f2344 a93446 dbab52 32796d f4d9a9 ffce51 fffbd8',
    'oathbound_blade_champion/skin': '555173 1e2645 b53240 e6ad51 743951 e2e6f5 ff4a44 fff8c0',
    'oathbound_bastion/skin': '4d4f62 1a2436 39496b f1ac35 1d3454 88a8cb ffbb4a fffdb6',
    'tide_scribe': '224056 1d1a36 1c7693 e3ad5e 3e497a 69e0e0 53ffc9 f8ffcf',
    'root_guardian': '43342d 271e27 72442d cf894d 59722c acd552 b3ff42 fffabb',
    'storm_conductor': '41475f 202031 5a7492 e1a65b 245473 50c5fb 77edff fffce4',
    'timbermaul_bear': '492f2a 211826 713728 b67540 4a2925 c99e6c f7c651 ffe6c1',
    'lantern_bearer/skin': '493343 17172a 764036 d79a44 3d4761 93ad9d ff9e39 fffdb3',
    'ferryman': '382f38 213131 287665 dda75c 7c5836 a6bc57 76ffce e5ffed',
    'sandmaw_wyrm': '4f3033 2e1b28 a25131 e2ae59 632434 f8df9c ff6728 fff3b7',
    'star_eater': '201a45 0f0925 66359e d687bc 39296d 9784fc f455da fcf8ff',
    'ashen_stag/skin': '3d2a32 211d28 844139 d17c43 82342f e3c192 ff7731 ffe9a9',
    'frost_wyrmling/skin': '243359 19273a 4073a9 ffcf7f 365f83 91ddfa 85faff f2ffff',
    'hollow_matron/skin': '3b263d 211728 71334a c97066 76243e f2cfad ff3439 fff1bd',
    'drowned_bell_warden/skin': '31404f 1b2731 287366 eab65e 804335 76bab4 51ffdd fdf2b6',
    'gravekeeper': '352840 221e32 59425d c6a06f 465568 b7a391 a979e7 f8e5ff',
}
OVERLAYS = {
    'star_eater': ('eye','shards'),
    'tide_scribe': ('script',),
    'bramblewalker': ('eyes',),
    'gloomstalker': ('eyes','flare'),
}


def extend_layers(root,stem,skin,glow):
    width,height = skin.size
    assert width in (64,128,512) and height in (64,128,512), stem
    def extended(image, inset=None):
        assert image.size==(width,height)
        result = Image.new('RGBA',(width+256,max(height,128)))
        result.paste(image,(0,0))
        if inset:
            result.paste(inset,(width,0))
        return result
    colors = Image.new('RGBA',(256,128))
    lights = Image.new('RGBA',(256,128))
    panels(stem,colors,lights)
    for channel in OVERLAYS.get(stem,()):
        path = root/(stem+'_'+channel+'.png')
        # Shard highlights and the eye have separate intensity curves.
        overlay = Image.open(path).convert('RGBA')
        layer = None
        if stem=='star_eater':
            layer = lights.copy()
            x = 128 if channel=='eye' else 0
            layer.paste((0,0,0,0),(x,96,x+128,128))
        extended(overlay,layer).save(path)
    return extended(skin,colors), extended(glow,lights) if glow is not None else None


# Armour, trim, enamel and glass. Order matches the sixteen master robes.
FITTINGS = {
    'ember':     'b04a2e f1af53 673243 f9984c',
    'gale':      '267963 f2e094 336b7c 9bded9',
    'stone':     '5d5261 d1a777 765648 bf9981',
    'rime':      '3564a4 c1e3ff 42336b 8ae7ff',
    'thunder':   '836338 fbb443 50326e fff291',
    'verdant':   '43683b d7ab64 285344 9fd350',
    'hollow':    '473561 cc9683 312f58 a073ce',
    'starlit':   '72569b fbc98b 29376d 9faceb',
    'hourglass': '745440 e5af58 315866 ffe29b',
    'crimson':   '9e1c36 e4af5b 4e172d f4795a',
    'tide':      '167586 e6c17b 28567d 6bd3d1',
    'iron':      '667d8e c5894f 463e60 b2cee3',
    'dune':      'bc6742 f7b14c 8d4e39 ffde96',
    'echo':      '2a847d c58a48 29516d 7abade',
    'dawn':      'd07739 f5d970 a1433b f5d29b',
    'venom':     '506c2a d6bd78 373c61 89c659',
}


# Eight materials per style, in the same order as GuardianPanels.Finish.
TRIM = {
    'emberweave':    '512331 2e1527 97262e ec9a31 ee4f20 ffac1c ffd33d ffeea1',
    'rimebound':     '354675 253056 8aaddd c9eaff 609cec 59c7ff a6f8ff f1fffc',
    'stonebound':    '827669 3d3537 93522e cf923e 69962e a3cc3b d9f85a f5db99',
    'sovereign':     '30346a 1c1941 24368c f5b544 334399 1ccfe8 8affff fffecf',
    'mirror_thread': '64598e 221e4a 7268ab efeaff a5a2ec 91cef9 b1f3ff ffffee',
    'mossveil':      '394225 242519 59712f d88c45 89a53a 739427 cfe45c fff1ba',
    'reedwater':     '474329 36251d d6c779 f3ae43 787f29 cba44a ffea9e fff1c7',
    'rootbound':     '512e28 37181f 96562c d88c36 859531 987530 f6bd59 ffea95',
}


def panels(stem,skin,glow):
    assert skin.size==glow.size==(256,128)
    if stem in TRIM:
        colors = TRIM[stem]
    elif stem in FITTINGS:
        colors = '464155 1a1a30 '+FITTINGS[stem]+' '+SCHOOLS[stem]+' fffedf'
    else:
        colors = PANELS[stem] if stem in PANELS else INSETS[stem]
    values = [rgb(v) for v in colors.split()]
    assert len(values)==8
    glow.paste((0,0,0,0),(0,0,256,128))
    for slot,color in enumerate(values):
        left,top = slot%2*128,slot//2*32
        for y in range(32):
            for x in range(128):
                # Uneven course edges on fired clay, softer tarnish on the bell.
                fleck = (x*13+y*19+x*y*7)%23
                amount = (.66,.77,.86,.97)[fleck//6]
                if slot==2 and stem=='kiln_widow' and (y%4==0 or (x+4*(y//4))%9==0):
                    amount = .42
                if slot in (1,3,4):
                    amount = (.65,.96,.78,.71,.72,.76,.63,.89)[x%8] + (fleck-11)*.005
                if slot==5:
                    amount = (.63,.7,.78,.88,.99,.94,.82,.72)[(x+y//2)%8]
                if slot>=6:
                    amount = .97
                    glow.putpixel((left+x,top+y),(*color,255 if slot==7 else 210))
                shade = mix((12,10,24),color,amount)
                if (x+y*2)%17==4 and slot in (3,5):
                    shade = mix(shade,(255,255,212),.34)
                skin.putpixel((left+x,top+y),(*shade,255))


def write(g):
    root = g.ASSETS / 'textures/entity'
    for stem, colors in PALETTES.items():
        path = root / (stem+'.png')
        skin = Image.open(path).convert('RGBA')
        emission = root / (stem.removesuffix('/skin') + ('/glow.png' if '/' in stem else '_glow.png'))
        glow = Image.open(emission).convert('RGBA') if emission.exists() else None
        metal, gem = map(rgb, colors)
        if stem in PANELS:
            panels(stem,skin,glow)
        elif stem not in ('bramblewalker','gloomstalker'):
            enamel(skin,metal,gem)
        if stem not in PANELS and stem != 'rootcoil_serpent/skin':
            v = 20 if stem=='gravekeeper' else skin.height-12
            tile(skin,glow,skin.width-20,v,metal,gem)
        if stem in INSETS:
            skin,glow = extend_layers(root,stem,skin,glow)
        skin.save(path)
        if glow is not None:
            glow.save(emission)
    for stem,palette in RIGS.items():
        rig(g,stem,palette)
    for style in TRIM:
        trim = Image.new('RGBA',(256,128))
        panels(style,trim,Image.new('RGBA',(256,128)))
        g.save(trim,root/'armor_trim'/(style+'.png'))
    for school, accent in SCHOOLS.items():
        color = rgb(accent)
        fittings = Image.new('RGBA',(256,128))
        panels(school, fittings, Image.new('RGBA',(256,128)))
        g.save(fittings,root / 'master_regalia' / (school+'.png'))
        for folder in ('master','master_rig'):
            path = root / folder / (school+'.png')
            source = g.ROOT / 'art/master' / path.name if folder=='master_rig' else path
            skin = Image.open(source).convert('RGBA')
            enamel(skin,color,(255,222,155))
            if folder=='master_rig':
                # Re-colour the brocade and scarf only. The pale shared vfx mask
                # in the lower half must retain its original alpha.
                for x0,y0,x1,y1 in ((20,0,40,12),(44,0,70,10),(0,32,48,40)):
                    for y in range(y0,y1):
                        for x in range(x0,x1):
                            r,green,b,a = skin.getpixel((x,y))
                            if not a:
                                continue
                            factor = (r+green+b)/765
                            target = mix((17,11,31),color,min(1,factor*1.55))
                            if y==y1-2 and x%4!=1:
                                target = (241,186,99)
                            skin.putpixel((x,y),(*mix((r,green,b),target,.63),a))
            skin.save(path)
