"""Small pictograms for each gemstone. The larger casting seals use the
continuous stroke paths in wildercord-strokes.txt instead.

Each coordinate pair is XY on a 10 by 10 design grid. The grid covers the
central twenty pixels of the icon, leaving room for the bevel and tier marks.
L and S are line and bold stroke, F is filled polygon, B is block, O is disk,
R is ring, D is two-pixel dot, T is a fine line. Lower case cuts a hole.
"""
from pathlib import Path
from PIL import Image, ImageDraw


def load():
    motifs = {}
    for line in Path(__file__).with_name('rune_symbols.txt').read_text(encoding='utf8').splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        name,*marks = line.split()
        if name in motifs or not marks:
            raise ValueError(line)
        motifs[name] = marks
    return motifs


DESIGNS = load()


def draw(name):
    mask = Image.new('L',(32,32))
    p = ImageDraw.Draw(mask)
    for mark in DESIGNS[name]:
        tool,coords = mark[0],mark[1:]
        assert len(coords)%2==0 and coords.isdigit(), (name,mark)
        points = [(7+int(x)*2,7+int(y)*2) for x,y in zip(coords[::2],coords[1::2])]
        ink = 255 if tool.isupper() else 0
        tool = tool.upper()
        if tool in 'LST':
            assert len(points)>1, (name,mark)
            width = {'L':2,'S':3,'T':1}[tool]
            p.line(points,ink,width,joint='curve')
            if width==2:
                for x,y in points:
                    p.rectangle((x,y,x+1,y+1),ink)
        elif tool=='D':
            for x,y in points:
                p.rectangle((x,y,x+1,y+1),ink)
        elif tool=='F':
            assert len(points)>=3, (name,mark)
            p.polygon(points,ink)
        elif tool in 'ORB':
            assert len(points)==2, (name,mark)
            (x,y),(u,v) = points
            assert x<=u and y<=v, (name,mark)
            bounds = (x,y,u+1,v+1)
            if tool=='B':
                p.rectangle(bounds,ink)
            elif tool=='O':
                p.ellipse(bounds,ink)
            else:
                p.ellipse(bounds,outline=ink,width=2)
        else:
            raise ValueError(mark)
    return mask
