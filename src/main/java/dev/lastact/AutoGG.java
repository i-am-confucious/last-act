package dev.lastact;

import java.lang.ref.WeakReference;
import java.util.regex.Pattern;

/** Feed only server titles and non-overlay game messages. Player chat is never an input. */
final class AutoGG {
    private static final long COOLDOWN=20_000_000_000L;
    private static final Pattern FORMAT=Pattern.compile("(?i)§(?:x(?:§[0-9a-f]){6}|[0-9a-fl-or])");
    private static final Pattern SPACES=Pattern.compile("\\h+");
    private static final Pattern LINE_BREAK=Pattern.compile("\\R");
    private static final String GAME="(?:duel|match|game)";
    private static final String FINISH="(?:(?:the|your) )?"+GAME+" (?:(?:is )?over|(?:has )?(?:ended|finished)|(?:is )?complete)";
    private static final String NAME="(?:\\[(?:VIP\\+?|MVP\\+{0,2})] )?[a-z0-9_]{3,16}";
    private static final String WINNER="winner: ?"+NAME;
    private static final String PUNCT="(?:!{1,3}|\\.)?";

    // Only whole lines. Never strip a chat prefix, take a substring or infer a match from a kill.
    private static final Pattern END=Pattern.compile("(?i)(?:"
            +"victory|defeat|you (?:win|won|lose|lost)(?: (?:the|this) "+GAME+")?"
            +"|"+FINISH
            +"|(?:(?:the|your) )?"+GAME+" (?:has )?ended in a draw"
            +"|you (?:won the "+GAME+" against|lost the "+GAME+" to) "+NAME
            +"|"+NAME+" (?:has )?won the (?:duel|match)"
            +")"+PUNCT);
    private static final Pattern RESULTS=Pattern.compile("(?i)(?:"
            +"(?:duel|match) "+WINNER
            +"|"+FINISH+"(?:[!.:] | [-–—|] )"+WINNER
            +"|"+WINNER+"(?:, | [-–—|] | )loser: ?"+NAME
            +")"+PUNCT);
    // These short labels in system chat can also name a raffle winner or give an instruction.
    private static final Pattern TITLE=Pattern.compile("(?i)(?:draw|tie|"+WINNER+")"+PUNCT);
    private static final Pattern PAIR=Pattern.compile("(?i)winner: ?("+NAME+")(?:, | [-–—|] | )loser: ?("+NAME+")"+PUNCT);

    static boolean isEnd(String plain,boolean title){
        return isEnd(plain,title,null);
    }
    static boolean isEnd(String plain,boolean title,String player){
        if(plain==null || plain.length()>256 || LINE_BREAK.matcher(plain).find())return false;
        String text=SPACES.matcher(FORMAT.matcher(plain).replaceAll("")).replaceAll(" ").strip();
        // Some networks broadcast every duel scorecard to the lobby.
        if(player!=null){
            var pair=PAIR.matcher(text);
            if(pair.matches())return names(pair.group(1),player) || names(pair.group(2),player);
        }
        return END.matcher(text).matches() || RESULTS.matcher(text).matches()
                || title && TITLE.matcher(text).matches();
    }
    private static boolean names(String ranked,String player){
        return ranked.substring(ranked.lastIndexOf(' ')+1).equalsIgnoreCase(player);
    }

    // A dimension change or respawn can replace the world while result packets are still arriving.
    private WeakReference<Object> session=new WeakReference<>(null);
    private long accepted;

    boolean result(Object connection,String plain,boolean title,String player,long nowNanos){
        if(connection==null || !isEnd(plain,title,player))return false;
        if(session.refersTo(connection) && nowNanos-accepted<COOLDOWN)return false;
        session=new WeakReference<>(connection);
        accepted=nowNanos;
        return true;
    }

    void reset(){
        session.clear();
        accepted=0;
    }
}
