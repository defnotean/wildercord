package dev.wildercord.folk;

/** Some authored pages append an unvoiced instruction to a spoken
 * sentence. Only collapse a complete, identical opening, never a
 * shared fragment of a word or a quotation later in the paragraph. */
public final class SpokenPage {
    private SpokenPage(){}
    public static boolean includes(String page,String line){
        return !line.isBlank() && page.startsWith(line)
            && (page.length()==line.length() || Character.isWhitespace(page.charAt(line.length())));
    }
}
