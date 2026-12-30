package dev.wildercord.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DialogueSizeTest {
    @Test void useEachExactJobTitleOnce(){
        assertEquals("Quinn Yvette Ironbrow",DialogueSize.speaker("Quinn Yvette Ironbrow — Citizen","Citizen"));
        assertEquals("Quinn — Citizen",DialogueSize.speaker("Quinn — Citizen","Canals"));
        assertEquals("Citizen",DialogueSize.speaker("Citizen","Citizen"));
        assertEquals("Mina — North",DialogueSize.speaker("Mina — North — Pupil","Pupil"));
        assertEquals("橋の下 — 船頭",DialogueSize.speaker("橋の下 — 船頭",""));
    }

    @Test void readShortRepliesAndScrollLongConversationsWithoutLosingTheScene(){
        int n=0;
        for(int width:new int[]{320,356,400,427,640,960,1920})
        for(int height:new int[]{240,270,360,540,720})
        for(boolean bars:new boolean[]{false,true})
        for(boolean large:new boolean[]{false,true})
        for(int words:new int[]{0,1,3,11,98})
        for(int count=0;count<=6;count++)
        for(int longest:new int[]{0,44,89,180,415,2966}){
            int[] labels=new int[count];
            java.util.Arrays.fill(labels,longest);
            var b=DialogueSize.fit(width,height,labels,words,bars,large);
            assertTrue(b.height()<=height*(large?.45:.3),b.toString());
            assertTrue(b.width()<=width-8);
            assertEquals(count,b.cells().size());
            assertTrue(b.lines()>0 && b.rows()<=count);
            for(int i=0;i<count;i++){
                assertTrue(b.cell(i)>65);
                assertTrue(b.x(i)>=6 && b.x(i)+b.cell(i)<=b.width()-6);
                if(i>0)assertTrue(b.y(i)>b.y(i-1) || b.x(i)>b.x(i-1));
                assertTrue(b.y(i)>=b.header()+b.step()*b.lines()+b.meter());
                assertTrue(b.y(i)+b.reply()<=b.height()-3);
                for(int j=0;j<i;j++)
                    assertTrue(b.x(i)>=b.x(j)+b.cell(j)+3 || b.y(i)>=b.y(j)+b.reply());
            }
            var offsets=new int[words+1];
            for(int i=1;i<=words;i++)offsets[i]=i*19;
            assertEquals(0,ReadingPassage.window(offsets,b.lines(),-2,false).first());
            var last=ReadingPassage.window(offsets,b.lines(),Integer.MAX_VALUE,true);
            assertEquals(words,last.end());
            assertTrue(last.end()-last.first()<=b.lines());
            if(b.pages())assertEquals(words,last.first()+b.lines());
            n++;
        }
        System.out.println("READING "+n+" layouts including six replies and all four meters");
        assertThrows(IllegalArgumentException.class,()->DialogueSize.fit(480,240,new int[7],9,false,false));
    }
    @Test void largerMetersKeepAllDigitsAndGiveStrengthTheSpaceItNeeds(){
        for(int width:new int[]{320,356,400,427,640,960})for(boolean large:new boolean[]{false,true})
        for(int high:new int[]{9,98,100}){
            int full=DialogueSize.textWidth(width,large);
            float scale=large?1.25F:1;
            int[] labels=java.util.Arrays.stream(new int[]{24,36,48,24}).map(w->(int)Math.ceil(w*scale)).toArray();
            int[] digits=java.util.Arrays.stream(new int[]{20,high,high,high})
                .map(n->(int)Math.ceil(Integer.toString(n).length()*6*scale)).toArray();
            var slots=DialogueSize.meters(full,labels,digits);
            int start=0;
            for(int j=0;j<4;j++){
                var s=slots.get(j);
                assertEquals(start,s.x());
                assertTrue(s.label()>=labels[j]);
                assertTrue(s.x()+s.label()+4<=s.valueX());
                assertTrue(s.barStart()>=s.x() && s.barEnd()>s.barStart());
                if(!s.below()){
                    assertTrue(s.x()+s.label()<s.barStart());
                    assertTrue(s.barEnd()<s.valueX());
                }
                start=s.valueX()+digits[j]+4;
            }
            assertEquals(full,start-4);
        }
    }
    @Test void translationsNeverOverwriteTheMeterValue(){
        var slots=DialogueSize.meters(298,new int[]{55,108,490,16},new int[]{15,23,23,15});
        for(var s:slots){
            assertTrue(s.below());
            assertTrue(s.x()+s.label()<=s.valueX()-4);
        }
        assertEquals(16,slots.getLast().label());
        assertThrows(IllegalArgumentException.class,()->DialogueSize.meters(300,new int[3],new int[4]));
    }
    @Test void marigoldBeforeAndAfterEditingTheDialogue(){
        // The 26.3 bitmap font reports these advances. The native
        // reading test also measures both menus in the loaded pack.
        for(int[] lengths:new int[][]{{185,199,106},{115,124,106}})
        for(int width:new int[]{320,356,400,427,640,960})
        for(boolean large:new boolean[]{false,true}){
            int[] labels=java.util.Arrays.stream(lengths).map(i->large?(int)Math.ceil(i*1.25):i).toArray();
            var b=DialogueSize.fit(width,240,labels,3,false,large);
            for(int i=0;i<labels.length;i++)assertTrue(b.label(i)>=labels[i],b.toString());
        }
    }
    @Test void longOpeningAnswersCanBorrowTheBlankPartOfTheLastRow(){
        int[] labels={214,221,99};
        var b=DialogueSize.fit(427,240,labels,2,false,false);
        assertEquals(2,b.rows());
        assertEquals(2,b.lines());
        assertEquals(6,b.x(0));
        assertEquals(6,b.x(1));
        assertEquals(b.y(1),b.y(2));
        assertTrue(b.cell(1)>b.cell(2));
        for(int i=0;i<labels.length;i++)assertTrue(b.label(i)>=labels[i]);
        for(int w:new int[]{320,356,400,427,640}){
            for(boolean large:new boolean[]{false,true}){
                int[] lengths=java.util.Arrays.stream(labels).map(i->large?(int)Math.ceil(i*1.25):i).toArray();
                var small=DialogueSize.fit(w,240,lengths,12,false,large);
                for(int i=0;i<lengths.length;i++)assertTrue(small.label(i)>=lengths[i],small.toString());
            }
        }
    }
    @Test void theLoafDecisionKeepsAllFourAnswersEvenAtMinimumWidthAndLargeType(){
        int[] lengths={158,113,189,114};
        var b=DialogueSize.fit(320,240,lengths,4,false,true);
        assertTrue(b.height()<=108);
        assertEquals(4,b.rows());
        assertEquals(17,b.reply());
        for(int i=0;i<lengths.length;i++)assertTrue(b.label(i)>=lengths[i]);
    }
    @Test void sixTranslatedAnswersKeepTheirOrderEvenWhenAMeterLeavesOnlyOneLine(){
        var b=DialogueSize.fit(320,240,new int[]{608,98,94,132,66,93},63,true,false);
        assertEquals(1,b.lines());
        assertEquals(2,b.rows());
        assertEquals(2,b.previewRows());
        assertEquals(6,b.cells().size());
        for(int i=0;i<6;i++){
            assertTrue(b.label(i)>0);
            assertTrue(b.header()+b.step()*b.previewRows()<b.y(i));
        }
    }
    @Test void walkingCaptionYieldsToTheCurrentWarningAndKeepsTheReticleVisible(){
        for(int height:new int[]{240,270,360,450,720})
        for(float scale:new float[]{1F,1.25F})
        for(int edge=0;edge<=height-52;edge++){
            for(boolean duplicate:new boolean[]{false,true}){
                int rows=DialogueSize.walkingRows(new ReadingArea(320,edge,height/2-6,height/2+6),scale,duplicate,6);
                assertTrue(rows>=-1 && rows<=(duplicate?0:2));
                if(rows>=0)assertTrue(edge-Math.ceil(scale*(17+rows*10))>=height/2+6);
            }
        }
        assertEquals(2,DialogueSize.walkingRows(new ReadingArea(320,188,114,126),1.25F,false,6));
        assertEquals(0,DialogueSize.walkingRows(new ReadingArea(320,170,114,126),1.25F,true,6));
        assertEquals(-1,DialogueSize.walkingRows(new ReadingArea(320,120,114,126),1F,false,6));
    }
    @Test void oneSentenceLeavesTheHandsInViewAndLongLabelsKeepTheirPreview(){
        for(boolean large:new boolean[]{false,true}){
            var shortTurn=DialogueSize.fit(320,240,new int[]{73,56},1,false,large);
            assertEquals(1,shortTurn.lines());
            assertTrue(shortTurn.height()<=55);
            var translated=DialogueSize.fit(320,240,new int[]{620},1,false,large);
            assertEquals(2,translated.previewRows());
            assertTrue(translated.label(0)<620);
        }
    }
    @Test void keepTheEndOfASpokenSentenceWithAllFiveQuestions(){
        int[] widths={94,130,147,121,128};
        for(int height=240;height<=280;height++){
            var b=DialogueSize.fit(427,height,widths,2,false,false);
            assertEquals(3,b.rows());
            assertEquals(2,b.lines());
            assertFalse(b.pages());
            assertTrue(b.header()>=13 && b.step()>=9 && b.reply()>=12);
            assertTrue(b.height()<=height*.30);
            for(int i=0;i<widths.length;i++)assertTrue(b.label(i)>=widths[i]);
            assertEquals(2,b.cells().get(4).row());
        }
    }
    @Test void atTheDefaultScaleKeepTheChoiceAndAboutAQuarterOfTheWindowTogether(){
        var b=DialogueSize.fit(427,240,new int[]{142,142},3,false,false);
        assertEquals(1,b.rows());
        assertTrue(b.height()>=60 && b.height()<=72);
        assertEquals(3,b.lines());
        assertFalse(b.pages());
    }
}
