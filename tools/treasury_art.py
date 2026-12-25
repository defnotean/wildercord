"""Inventory finish. Apply once after the base artists have written their source frames."""
from math import cos, pi
from PIL import Image, ImageDraw
from inscription_art import mix

INK = (16,12,28)
GOLD = (226,158,65)
IVORY = (255,249,207)
SILVER = (175,207,225)
WOOD = (135,69,46)

# Each staff head is drawn around the socket at 21,11. Its negative space
# distinguishes it even with the crystal hidden behind a cooldown overlay.
CROWNS = {
    'fire': [(15,14),(13,7),(18,10),(18,4),(22,7),(27,1),(26,7),(30,5),(28,12),(21,16)],
    'frost': [(16,15),(12,6),(19,9),(23,1),(25,7),(31,9),(23,13),(26,19)],
    'earth': [(12,9),(17,3),(26,3),(30,9),(23,18),(16,18)],
    'arcane': [(12,11),(18,6),(21,1),(24,6),(30,10),(24,14),(21,19),(18,14)],
    'storm': [(13,12),(23,1),(22,7),(30,5),(19,20),(20,13)],
    'wind': [(12,15),(14,4),(18,10),(24,2),(29,1),(24,9),(30,8),(24,14),(19,15)],
    'life': [(14,16),(12,7),(18,11),(19,5),(28,1),(26,10),(21,13),(29,13),(23,17)],
    'void': [(12,11),(15,5),(22,2),(18,8),(21,13),(27,11),(30,6),(29,14),(23,18),(17,17)],
    'time': [(12,7),(18,1),(20,9),(29,12),(23,18),(19,12)],
    'blood': [(13,13),(15,7),(26,1),(28,11),(24,16),(18,18)],
}


def crystal(pen, x, y, size, color, pulse):
    x0,y0,x1,y1 = x-size,y-size,x+size,y+size
    pen.polygon([(x0,y),(x,y0),(x1,y),(x,y1)],mix(INK,color,.45),INK)
    pen.polygon([(x0+1,y),(x,y0+1),(x1-1,y),(x,y1-1)],color)
    pen.polygon([(x,y),(x1-1,y),(x,y1-1)],mix(INK,color,.68))
    pen.line([(x0+1,y),(x,y0+1),(x+1,y0+2)],mix(color,IVORY,.8))
    pen.rectangle((x-1,y-1,x,y),mix(color,IVORY,.5+pulse*.5))


def staff(element, color, greater, pulse):
    im = Image.new('RGBA',(32,32))
    pen = ImageDraw.Draw(im)
    metal = GOLD if greater else SILVER
    shaft = mix(INK,color,.29) if greater else WOOD
    for w,fill in [(5,INK),(3,shaft),(1,mix(shaft,metal,.55))]:
        pen.line((3,28,21,10),fill,w)
    for i in (4,8,11,15):
        pen.line((i-1,30-i,i+1,32-i),metal,2)
    if greater:
        pen.line((13,12,11,19,7,21),INK,3)
        pen.line((13,12,11,19,7,21),color)
        pen.line((20,17,18,23),metal,2)
        crystal(pen,18,24,2,color,pulse)
    points = CROWNS[element]
    pen.polygon(points,mix(INK,color,.42),INK)
    for i,(x,y) in enumerate(points):
        a,b = points[i-1]
        pen.polygon([(a,b),(x,y),(20,11)],mix(INK,metal,.34 if x<a else .7))
        pen.line((a,b,x,y),INK)
        if b>y:
            pen.line((a+1,b,x+1,y+1),mix(metal,IVORY,.45))
    if element=='void':
        pen.ellipse((19,3,28,11),(0,0,0,0))
    crystal(pen,21,10,6 if greater else 4,color,pulse)
    crystal(pen,3,28,3,color,pulse)
    if greater:
        for x,y in ((12,4),(28,18)):
            pen.line((x-1,y,x+1,y),color)
            pen.line((x,y-2,x,y+2),color)
            pen.point((x,y),IVORY)
    return im


def blade(color, index):
    im = Image.new('RGBA',(32,32))
    pen = ImageDraw.Draw(im)
    metal = mix(color,SILVER,.55)
    tip = [(30,1),(29,1),(30,3),(28,1)][index%4]
    shoulder = 19-(index%3)
    curve = index%4
    pen.polygon([(8,21),(shoulder,10),(26-curve,3),tip,(29,7+curve),(12,25)],INK)
    pen.polygon([(9,21),(shoulder+1,10),(tip[0]-1,tip[1]+1),(27,7+curve),(12,24)],metal)
    pen.polygon([(11,21),(tip[0]-2,tip[1]+3),(26,8+curve),(12,23)],mix(color,INK,.45))
    pen.line((10,21,shoulder+1,10,tip[0]-1,tip[1]+1),IVORY)
    pen.line((12,21,25,8),color)
    for i in range(1+index//4):
        x=15+i*3
        pen.line((x,31-x,x+1,32-x),IVORY)
    for w,c in ((5,INK),(3,mix(INK,color,.4)),(1,GOLD)):
        pen.line((3,28,11,20),c,w)
    for w,c in ((4,INK),(2,GOLD)):
        pen.line([(5,13+curve),(7,18),(14,25),(18+curve,26)],c,w)
    crystal(pen,10,21,4,color,1)
    crystal(pen,3,28,3,color,0)
    return im


def finish(frame):
    """Chisel the light-facing edges of every material. Keep the original cutout,
    including tint masks, intact. Never sample across animation frames."""
    n = frame.width
    px = frame.load()
    out = Image.new('RGBA',(32,32))
    step = 32//n
    def lum(x,y):
        if x < 0 or x >= n or y < 0 or y >= n or not px[x,y][3]:
            return -64
        r,g,b,_ = px[x,y]
        return (r*3+g*6+b)//10
    for y in range(n):
        for x in range(n):
            r,g,b,a = px[x,y]
            if not a:
                continue
            light = lum(x,y)
            rgb = (r,g,b)
            if max(rgb)-min(rgb)>6:
                rgb = tuple(max(0,min(255,round(k+(k-light)*.22))) for k in rgb)
            neutral = max(rgb)-min(rgb)<7
            shadow = (13,13,13) if neutral else INK
            shine = (255,255,255) if neutral else IVORY
            for j in range(step):
                for i in range(step):
                    top = j==0 and light-lum(x,y-1)>23
                    left = i==0 and light-lum(x-1,y)>22
                    bottom = j==step-1 and light-lum(x,y+1)>22
                    right = i==step-1 and light-lum(x+1,y)>22
                    tint = min(1,light/88)
                    if (top or left) and light>40:
                        c = mix(rgb,shine,tint*(.35 if top and left else .19))
                    elif bottom or right:
                        c = mix(rgb,shadow,.32)
                    else:
                        c = mix(rgb,shadow,.13 if (x+y)%4 else .05)
                    out.putpixel((x*step+i,y*step+j),(*c,a))
    return out


def write(g):
    base = g.ASSETS / 'textures/item'
    blades = sorted((base/'master_blade').glob('*.png'))
    for path in sorted(base.rglob('*.png')):
        if path.parent.name == 'rune' and path.stem != 'silent':
            continue
        original = g.ROOT / 'art/items' / path.name
        with Image.open(original if original.exists() else path) as image:
            src = image.convert('RGBA')
        size = src.width
        assert size in (16,32) and src.height % size == 0, path
        count = src.height//size
        result = Image.new('RGBA',(32,32*count))
        for i in range(count):
            frame = src.crop((0,i*size,size,(i+1)*size))
            name = path.stem
            if name.endswith('_staff'):
                element = name.removeprefix('greater_').removesuffix('_staff')
                art = staff(element,g.ELEMENT_COLOR[element],name.startswith('greater_'),(1-cos(2*pi*i/count))/2)
            elif path in blades:
                color = max((p[:3] for p in (frame.get_flattened_data() if hasattr(frame, "get_flattened_data") else frame.getdata()) if p[3]),key=lambda c:max(c)-min(c)+sum(c)*.15)
                art = blade(color,blades.index(path))
            elif name == 'mana_crystal':
                art = Image.new('RGBA',(32,32))
                pen = ImageDraw.Draw(art)
                phase = (1-cos(2*pi*i/count))/2
                crystal(pen,15,15,14,(121,90,245),phase)
                pen.line((6,16,15,4,21,14,15,27,6,16), (203,177,255))
                crystal(pen,15,15,7,(93,208,255),phase)
                crystal(pen,26,6,3,(203,176,255),phase)
            else:
                art = finish(frame)
            result.paste(art,(0,i*32))
        result.save(path)
