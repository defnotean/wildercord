package dev.wildercord.client.render;

/** If the upper screen edge would push the words behind a pupil's
 * head, use the empty side of the screen. Only a face-to-face view too
 * narrow for either side needs SpokenLine's closer depth plane. */
record SchoolCaption(float shift,boolean close) {
    private static final SchoolCaption ABOVE=new SchoolCaption(0,false);

    static SchoolCaption place(float x,float y,float w,float h,float height,int width,int rows,boolean visible){
        var p=SpokenLine.fit(x,y,w,h,.0195F,width,rows);
        if(p==null || p.dy()>-.135F*height)return ABOVE;
        float shoulder=.485F*height;
        float half=(width*.5F+1)*p.pixel();
        // Hold the right side while the visitor is centred. Looking
        // directly at someone's nose shouldn't make the words flicker.
        float margin=w*.935F-half;
        float sign=x>w*.095F || x>0 && x+shoulder+half>margin && shoulder+half-x<=margin?-1:1;
        float goal=Math.clamp(x+sign*(shoulder+half),-margin,margin);
        if(visible && Math.abs(goal-x)<shoulder+half-.001F){
            // Account for the change of angular scale at the nearer
            // plane. An obstructed view must stay at the speaker's depth.
            p=SpokenLine.fit(x,y,w,h,.0179F,width,rows);
            half=(width*.5F+1)*p.pixel();
            margin=w*.935F-half;
            goal=Math.clamp(x+sign*(shoulder+half),-margin,margin);
            return new SchoolCaption((goal-x-p.dx())*(1-.294F),true);
        }
        return new SchoolCaption(goal-x-p.dx(),false);
    }
}
