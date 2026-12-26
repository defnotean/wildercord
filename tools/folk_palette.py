"""Pack four colorways into the model's material sheet.

A cube face picks the two saved style bits for its material. This keeps
the draw count and the number of skins independent of city population.
The texels use the rig's original bevel formula and one-pixel gutters.
"""
from rig_art import Image, W, tone


def weave(rig, dyes):
    skin=rig.skin
    assert len(skin.textures)==1
    used=sum(shelf[2] for shelf in skin.shelves)
    step=1<<(used-1).bit_length()
    sheet=Image.new('RGBA',(W,step*4))
    for (mat,w,h,pattern),face in skin.tiles.items():
        x,y=face['uv']
        assert y+h<step
        count=1
        if mat in dyes:
            shift,colors=dyes[mat]
            assert shift in range(0,16,2) and len(colors)==4
            face['wildercord_dye']=shift
            choices=list(map(tone,colors))
            count=4
        for j in range(-1,h+1):
            for i in range(-1,w+1):
                u,v=min(w-1,max(i,0)),min(h-1,max(j,0))
                pix=skin.paint[pattern][2](u,v) if pattern else None
                kind,index=pix or skin.sample(mat,u,v,w,h)
                for k in range(count):
                    dye=choices[k] if mat==kind and count>1 else skin.color[kind]
                    sheet.putpixel((x+i,y+j+k*step),dye[index]+(255,))
    skin.textures['skin']=sheet
    return rig
