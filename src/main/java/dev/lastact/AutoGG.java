package dev.lastact;

import java.lang.ref.WeakReference;
import java.util.regex.Pattern;

/** Feed only server titles and non-overlay game messages. Player chat is never an input. */
final class AutoGG {
    enum Outcome { WIN, LOSS, UNKNOWN }
    private static final long COOLDOWN=20_000_000_000L;
    private static final Pattern UNSAFE=Pattern.compile("[§\\p{Cc}\\p{Cf}\\p{Cs}\\p{Zl}\\p{Zp}]");
    private static final Pattern EDGES=Pattern.compile("^\\h+|\\h+$");
    private static final Pattern FORMAT=Pattern.compile("(?i)§(?:x(?:§[0-9a-f]){6}|[0-9a-fl-or])");
    private static final Pattern SPACES=Pattern.compile("\\h+");
    private static final Pattern LINE_BREAK=Pattern.compile("\\R");
    private static final String GAME="(?:duel|match|game)";
    private static final String FINISH="(?:(?:the|your) )?"+GAME+" (?:(?:is )?over|(?:has )?(?:ended|finished)|(?:is )?complete)";
    private static final String NAME="(?:\\[(?:VIP\\+?|MVP\\+{0,2})] )?[a-z0-9_]{3,16}";
    private static final String PUNCT="(?:!{1,3}|\\.)?";
    private static final String EVENT="(?: (?:the|this) "+GAME+")?";
    private static final String PREFIX="(?:(?:duel|match) |"+FINISH+"(?:[!.:] | [-–—|] ))";
    private static final String WINNER="winner: ?("+NAME+")";

    // Only whole lines. Never strip a chat prefix, take a substring or infer a match from a kill.
    private static final Pattern WIN=line("victory|you (?:win|(?:have )?won)"+EVENT+"(?: against "+NAME+")?");
    private static final Pattern LOSS=line("defeat|you (?:lose|(?:have )?lost)"+EVENT+"(?: (?:against|to) "+NAME+")?");
    private static final Pattern NEUTRAL=line(FINISH+"|(?:(?:the|your) )?"+GAME+" (?:has )?ended in a draw");
    private static final Pattern PAIR=line(PREFIX+"?"+WINNER+"(?:, | [-–—|] | )loser: ?("+NAME+")");
    private static final Pattern ANNOUNCEMENT=line("("+NAME+") (?:has )?won the (?:duel|match)(?: against ("+NAME+"))?");
    private static final Pattern RESULT=line(PREFIX+WINNER);
    // In system chat these can name a raffle winner or give an instruction.
    private static final Pattern TITLE_WINNER=line(WINNER);
    private static final Pattern DRAW=line("draw|tie");

    private static Pattern line(String body){
        return Pattern.compile("(?i)(?:"+body+")"+PUNCT);
    }

    /** Empty disables the outcome. Invalid input returns null, never a truncated message. */
    static String clean(String input){
        if(input==null || input.length()>100 || UNSAFE.matcher(input).find())return null;
        String line=EDGES.matcher(input).replaceAll("");
        return line.startsWith("/")?null:line;
    }

    static boolean isEnd(String plain,boolean title){
        return classify(plain,title,null)!=null;
    }
    /** UNKNOWN means a genuine neutral ending. Null means ignore the packet entirely. */
    static Outcome classify(String plain,boolean title,String player){
        if(plain==null || plain.length()>256 || LINE_BREAK.matcher(plain).find())return null;
        String text=SPACES.matcher(FORMAT.matcher(plain).replaceAll("")).replaceAll(" ").strip();
        if(WIN.matcher(text).matches())return Outcome.WIN;
        if(LOSS.matcher(text).matches())return Outcome.LOSS;
        if(NEUTRAL.matcher(text).matches() || title && DRAW.matcher(text).matches())return Outcome.UNKNOWN;
        var pair=PAIR.matcher(text);
        if(pair.matches())return named(pair.group(1),pair.group(2),player);
        var announcement=ANNOUNCEMENT.matcher(text);
        if(announcement.matches())return named(announcement.group(1),announcement.group(2),player);
        var winner=RESULT.matcher(text);
        if(winner.matches())return named(winner.group(1),null,player);
        if(title){
            var shortTitle=TITLE_WINNER.matcher(text);
            if(shortTitle.matches())return named(shortTitle.group(1),null,player);
        }
        return null;
    }
    // Some networks broadcast every scorecard. Someone else's win alone never proves a local loss.
    private static Outcome named(String winner,String loser,String player){
        String first=winner.substring(winner.lastIndexOf(' ')+1);
        String second=loser==null?null:loser.substring(loser.lastIndexOf(' ')+1);
        if(first.equalsIgnoreCase(second))return null;
        if(player==null)return Outcome.UNKNOWN; // Syntax-only isEnd check.
        if(first.equalsIgnoreCase(player))return Outcome.WIN;
        return player.equalsIgnoreCase(second)?Outcome.LOSS:null;
    }

    // A dimension change or respawn can replace the world while result packets are still arriving.
    private WeakReference<Object> session=new WeakReference<>(null);
    private long accepted;

    String message(Object connection,String plain,boolean title,String player,long nowNanos,String win,String loss){
        if(connection==null || player==null || player.isBlank())return null;
        if(session.refersTo(connection) && nowNanos-accepted<COOLDOWN)return null;
        Outcome outcome=classify(plain,title,player);
        if(outcome==null)return null;
        String reply=switch(outcome){
            case WIN -> clean(win);
            case LOSS -> clean(loss);
            case UNKNOWN -> {
                // Match Over can precede Victory. Leave the slot open unless either result sends the same text.
                String both=clean(win);
                yield both!=null && both.equals(clean(loss))?both:null;
            }
        };
        if(reply==null || reply.isEmpty())return null;
        session=new WeakReference<>(connection);
        accepted=nowNanos;
        return reply;
    }

    void reset(){
        session.clear();
        accepted=0;
    }
}
