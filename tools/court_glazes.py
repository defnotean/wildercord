"""Original ceramic tile faces and inventory miniatures for the six school kilns."""
from math import sin
from PIL import Image, ImageDraw

# Shadow through rim light. The white of the crescent doubles as its inlay.
KILNS = {
    'sunleaf': ('Sunleaf', 'yellow', '7c310f af4d0e cf6616 e58613 f99d19 ffb529 ffcf44 ffdc6b fff3a2 fffad5'),
    'moonpearl': ('Moonpearl', 'white', '504664 6a627e 857e99 a199af b5aec2 cbc0ca dccfc6 eaded3 f7ede1 fffcf1'),
    'cobalt': ('Star Map', 'blue', '06093a 0e1150 101864 12227d 112f98 153fae 2451d5 4b7eef c6904c fff4a8'),
    'cinnabar': ('Cinnabar', 'red', '510c15 771019 931117 b41b18 c02516 d93317 f35513 fc8021 ffac43 ffe487'),
    'jade': ('Jade Curl', 'lime', '14504b 246353 2f7d5d 399461 48ab72 6dbc82 85cf8f a1dd96 c7eda5 f1ffd2'),
    'stormgilt': ('Stormgilt', 'black', '0c0910 120f18 19161e 201d25 29242a 302d32 454047 ab5c19 e09e3f ffe797'),
}
NAMES = {name + '_tile' for name in KILNS}
LANG = {'block.wildercord.' + name + '_tile': desc + ' Tile' for name,(desc,_,_) in KILNS.items()}
PICKAXE = ['wildercord:' + n for n in sorted(NAMES)]


def face(name, top=False):
    col = [tuple(bytes.fromhex(h)) for h in KILNS[name][2].split()]
    im = Image.new('RGB',(32,32))
    for x in range(32):
        for y in range(32):
            diagonal = x*.51 + y + 1.4*sin(x*.27) + .41*sin(x*.8+y*.3)
            slip = sin(diagonal*.45) + .55*sin(diagonal*.72) + .25*sin(x*3+y*2.7)
            enamel = (5 if top else 4) - (x+y)/48
            gleam = 2 if name in ('sunleaf','moonpearl') else 1
            im.putpixel((x,y),col[max(1,min(7,int(enamel + gleam*max(-.5,slip))))])
    d = ImageDraw.Draw(im)
    def line(index,*xy):
        d.line(xy,fill=col[index])
    def jewel(x,y,size):
        for i in range(size,0,-1):
            line(8 if i == size else 9,x-i,y,x+i,y)
            line(8 if i == size else 9,x,y-i,x,y+i)
        d.point((x,y),col[9])
    def fill(points,idx):
        d.polygon(points,fill=col[idx])
    metal = name=='stormgilt'
    line(7 if metal else 6,0,31,0,0,31,0)
    line(0,0,31,31,31,31,0)
    if name!='cobalt' or top:
        line(1,1,29,1,1,30,1)
        line(8 if metal else 6,1,30,30,30,30,1)
        line(8 if metal else 7,2,29,2,2,29,2)
        line(1,3,29,29,29,29,2)
        line(9 if metal else 7,1,0,10,0)
        if name!='cinnabar':
            line(8 if metal else 7,0,3,0,7)
    if top:
        line(7,7,14,10,13,13,13,16,12)
        line(6 if metal else 7,21,16,25,14,26,14)
        return im
    if name == 'sunleaf':
        for i in range(4):
            fill([(3,3),(9,3),(3,9)],1)
            fill([(3,3),(7,3),(3,7)],7)
            line(9,3,3,5,3)
            line(2,3,4,6,7)
            im = im.transpose(Image.Transpose.ROTATE_90)
            d = ImageDraw.Draw(im)
        line(8,9,17,12,15,15,14,17,13,19,13)
        line(9,14,15,16,14)
    if name == 'moonpearl':
        for i in range(2):
            d.ellipse((5,6-i,26,27-i),outline=col[1 if i==0 else 8])
            for u,v in [(3,7),(24,28)]:
                line(1 if i==0 else 8,v,11-i,u,11-i,u,22-i,v,22-i)
        # Carve a crescent bounded by two different circular arcs.
        for y in range(7,25):
            for x in range(7,25):
                a = (x-16)**2+(y-15)**2
                b = (x-20)**2+(y-13)**2
                if a<=59 and b>44:
                    d.point((x,y),col[9 if a>=45 or b<60 else 8])
                elif 59<a<=79 and b>37 and (x<15 or y>15):
                    d.point((x,y),col[2])
        line(9,13,17,14,19,17,21)
    if name == 'cobalt':
        for y in [1,26]:
            line(6,0,y,31,y)
            line(0,0,y+4,31,y+4)
            for x in [5,15,25]:
                jewel(x,y+2,1)
            line(8,9,y+2,11,y+2)
            line(8,19,y+2,21,y+2)
        line(8,6,21,10,19,14,15,20,14,23,9)
        for x,y,s in [(5,21,3),(10,19,1),(14,15,2),(20,14,2),(23,9,3),(26,21,1),(5,10,1),(8,14,0),(15,22,0),(17,8,0)]:
            jewel(x,y,s)
    if name == 'cinnabar':
        for i in range(4):
            line(1,2,9,5,9,5,7,8,7,8,2)
            line(6,3,9,3,6,6,6,6,4,5,4)
            im = im.transpose(Image.Transpose.ROTATE_90)
            d = ImageDraw.Draw(im)
        fill([(11,25),(7,21),(7,16),(10,13),(9,17),(11,19),(12,14),(17,10),(17,6),(20,9),
              (20,12),(17,16),(20,15),(23,11),(22,17),(20,19),(24,18),(25,16),(25,20),(22,24),(17,26),(16,28),(15,25)],2)
        fill([(11,25),(7,20),(8,16),(10,19),(12,19),(13,14),(18,10),(18,7),(19,11),(15,16),(17,18),
              (20,16),(22,14),(20,19),(22,21),(24,18),(23,22),(16,27),(17,23)],6)
        fill([(11,24),(9,19),(12,21),(15,14),(15,18),(19,20),(20,22),(18,25),(16,26)],8)
        d.ellipse((12,21,17,26),fill=col[3])
        line(7,15,27,15,24,16,23)
        line(9,13,20,14,18,16,19)
    if name == 'jade':
        for i in range(2):
            line(7,2,14,4,10,8,10,10,8,9,6,7,6,7,7)
            line(6,3,12,3,6,5,4,11,5,15,3)
            im = im.transpose(Image.Transpose.ROTATE_180)
            d = ImageDraw.Draw(im)
        fill([(8,24),(8,16),(11,12),(16,9),(21,8),(24,5),(23,14),(21,18),(17,21),(12,22)],7)
        fill([(9,21),(9,16),(13,12),(21,9),(22,9),(20,16),(17,19),(12,20)],5)
        line(9,8,28,10,21,13,17,20,12,24,6)
        line(8,12,18,13,14,15,12)
        line(7,16,15,20,15,22,13)
        line(8,10,21,15,18,19,17)
    if metal:
        for i in range(4):
            line(8,2,5,5,5,5,2)
            im = im.transpose(Image.Transpose.ROTATE_90)
            d = ImageDraw.Draw(im)
        for mx in [1,-1]:
            for my in [1,-1]:
                bolt = ('..***..', '.**+...', '.**....', '**+****', '...***.', '...**..', '..**...', '.*.....', '*......')
                for j,row in enumerate(bolt):
                    for i,px in enumerate(row):
                        if px=='.':
                            continue
                        x,y = 6+i,6+j
                        im.putpixel((x if mx>0 else 31-x,y if my>0 else 31-y),col[9 if px=='+' else 8])
    return im


def draw(key):
    name = key.removesuffix('_tile')
    side, lid = face(name), face(name,True)
    result = Image.new('RGBA',(32,32))
    for x in range(30):
        # Left and right edges lean at different angles so the story face reads at 16px.
        height = (3*x+10)//20
        right = x>=20
        start = (height+6 if not right else 9-((x-20)*6+3)//10)
        back = (6-(x*6+3)//10 if x<10 else (3*(x-10)+10)//20)
        for y in range(back,start):
            u = (6*x + 10*(y-6))/150
            v = (3*x - 20*(y-6))/150
            pixel = lid.getpixel((max(0,min(31,int(32*u))), max(0,min(31,int(32*v)))))
            result.putpixel((x+1,y+1),pixel)
        for dy in range(20):
            pixel = side.getpixel((int(((x-20+.5)/10 if right else (x+.5)/20)*32),int((dy+.5)*1.6)))
            factor = .76 if right else 1
            if dy==0:
                factor = 1.23
            if x in (0,29) or dy==19:
                factor = .55
            result.putpixel((x+1,start+dy+1),tuple(min(255,int(factor*c)) for c in pixel))
    return result


def write(g):
    for name,(_,dye,_) in KILNS.items():
        tile = name + '_tile'
        path = 'wildercord:block/' + tile
        g.save(face(name),g.ASSETS/('textures/block/'+tile+'.png'))
        g.save(face(name,True),g.ASSETS/('textures/block/'+tile+'_top.png'))
        g.write_json(g.ASSETS/('models/block/'+tile+'.json'),{
            'parent':'minecraft:block/cube_bottom_top',
            'textures':{'side':path,'top':path+'_top','bottom':path+'_top'}})
        g.write_json(g.ASSETS/('blockstates/'+tile+'.json'),{'variants':{'':{'model':path}}})
        g.write_json(g.ASSETS/('items/'+tile+'.json'),{'model':{'type':'minecraft:model','model':path}})
        g.write_json(g.DATA/('loot_table/blocks/'+tile+'.json'),{'type':'minecraft:block','pools':[{
            'rolls':1,'entries':[{'type':'minecraft:item','name':'wildercord:'+tile}],
            'condition':{'type':'minecraft:survives_explosion'}}]})
        g.write_json(g.DATA/('recipe/'+tile+'.json'),{'type':'minecraft:crafting_shaped','category':'building',
            'pattern':['BTB','TDT','BTB'],'key':{'B':'minecraft:brick','T':'minecraft:terracotta','D':'minecraft:'+dye+'_dye'},
            'result':{'id':'wildercord:'+tile,'count':8}})
