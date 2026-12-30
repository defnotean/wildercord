"""Dimensions of the instructor's head and the moving expression mask."""
from rig_art import vector

# The court teacher is an adult. His crown and jaw occupy just over one
# fifth of the figure, compared with the high knotted hair of a pupil.
# StreetFace.pupil uses the same factor about the very same pivot.
SIZE=.728


def head_fit(p,size=SIZE):
    base=p.head.point
    def point(x):
        return vector([a+(b-a)*size for a,b in zip(base,x)])
    def reshape(part):
        part.point=tuple(point(part.point))
        part.data['pivot']=vector(part.point)
        for box in part.boxes:
            box['origin']=point(box['origin'])
            box['size']=vector(v*size for v in box['size'])
            if 'pivot' in box:
                box['pivot']=point(box['pivot'])
            for row in box.get('wildercord_sections',()):
                # Offsets, extents and corner radius are lengths.
                # Slopes and rotations are dimensionless.
                row[:5]=vector(v*size for v in row[:5])
        for child in p.rig.joints.values():
            if child.data.get('parent')==part.name:
                reshape(child)
    reshape(p.head)


def speech_fit(p,size=SIZE):
    for clip in p.rig.clips.values():
        for part in ('blink','mouth'):
            offsets=clip.tracks.get(part,{}).get('position',{})
            for time,position in offsets.items():
                offsets[time]=vector(v*size for v in position)
