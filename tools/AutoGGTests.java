package dev.lastact;

import static dev.lastact.AutoGG.Outcome.*;

/** Offline tests of server result strings only. No client, connection or messages are sent. */
final class AutoGGTests {
    private static void check(boolean ok,String label){
        if(!ok)throw new AssertionError(label);
    }

    static void run(){
        for(String line:new String[]{
                "VICTORY!", "Defeat", "You win!", "You lost.", "You WON the duel!!!", "You lose this match",
                "MATCH OVER", "Game over!", "Duel ended", "Your match has finished.", "The game is over",
                "The duel has ended in a draw.", "Match complete!", "You won the duel against Alex_123!",
                "You lost the match to Steve", "You lost against Steve.", "You have won against Steve!",
                "Alex_123 has won the duel!", "Steve won the match.",
                "Match Winner: Steve", "Duel Winner:Alex_1", "Duel ended! Winner: Alex", "Match over - Winner: Steve",
                "Winner: Alex | Loser: Steve", "Winner: [MVP++] Alex_1  -  Loser: [VIP+] Steve_2",
                "Winner: Alex, Loser: Steve", "Winner: Alex    Loser: Steve",
                "   §6§lVIC§eTORY!§r   ", "§x§0§0§e§f§f§aDUEL\u00a0ENDED!", "  match\t  OVER  "
        }){
            check(AutoGG.isEnd(line,true),"missed title "+line);
            check(AutoGG.isEnd(line,false),"missed system result "+line);
        }
        for(String line:new String[]{"Draw!", "TIE", "Winner: Alex_3"}){
            check(AutoGG.isEnd(line,true),"missed short title "+line);
            check(!AutoGG.isEnd(line,false),"ambiguous system message "+line);
        }
        // Deliberately miss unknown, localized and multiline formats instead of risking an unwanted send.
        // A server that relays player input verbatim as a system packet can still imitate a whole line.
        for(String line:new String[]{
                null, "", "§a", " ", "MATCH", "Win", "WON", "Winner", "You died!", "You were defeated by Alex",
                "You killed Steve!", "You defeated Steve!", "Steve was blown up by Alex", "Final Kill!",
                "Alex popped a totem!", "Alex has been eliminated!", "Kill streak ended!", "Respawning...",
                "Spectating Alex", "Spectator: VICTORY!", "Game over in 5 seconds", "Match ends in 2s",
                "Match starting", "Duel ended in 5", "Round over!", "Round 1 victory!", "Next duel in 3",
                "Victory dance unlocked", "You won a crate!", "The lottery has ended", "Raffle winner: Steve",
                "Winner: Alex - Reward: 500 coins", "Victory! Click here", "Duel Winner: @a",
                "Winner: Alex - Loser: ALEX", "Loser: Steve", "Winner: A", "Steve won against Alex!",
                "<Steve> victory!", "Steve: Duel ended!", "§b[MVP+] Alex§r: You won!", "§7<§aJoe§7> §6VICTORY!",
                "From Bob: Match over", "[Party] You win!", "Bob » DEFEAT!", "Player won the duel at spawn",
                "Join my match! Victory!", "VICTORY?\nDEFEAT!", "Victory!\r", "gg\u2028Victory!",
                "VIC\u200bTORY!", "§kVICTORY!", "§xVICTORY!", "Victory! /say gg", "¡Victoria!", "VICTOIRE !",
                " ".repeat(257)+"Match over"
        }){
            check(!AutoGG.isEnd(line,true) && !AutoGG.isEnd(line,false),"unexpected result "+line);
        }

        var gg=new AutoGG();
        String card="Winner: [MVP++] Alex_1  -  Loser: [VIP+] Steve_2";
        check(AutoGG.classify(card,false,"Other_3")==null && AutoGG.classify(card,false,"aLeX_1")==WIN
                && AutoGG.classify(card,false,"Steve_2")==LOSS,"match the local role, including ranks");
        for(String text:new String[]{"Winner: Alex","Duel Winner: [VIP] Alex","Match over - Winner: Alex",
                "Alex won the duel!", "Alex won the match against Bob!", "Match winner: Alex | Loser: Bob"}){
            check(AutoGG.classify(text,true,"Alex")==WIN,"local named winner "+text);
            check(AutoGG.classify(text,true,"Steve")==null,"unrelated winner "+text);
        }
        check(AutoGG.classify("Alex has won the match against Steve",false,"Steve")==LOSS,"named opponent");
        check(AutoGG.classify("Duel ended! Winner: Alex, Loser: Steve",false,"Steve")==LOSS,"prefixed result");
        check(AutoGG.classify("You have won the match against [VIP+] Bob",false,"Steve")==WIN,"won against");
        check(AutoGG.classify("You lost against [MVP++] Bob.",false,"Steve")==LOSS,"lost against");
        check(AutoGG.classify("You lost the duel to Alex",false,"Steve")==LOSS,"lost to");
        check(AutoGG.classify("The match ended in a draw",false,"Steve")==UNKNOWN,"draw is neutral");
        check(AutoGG.classify("MATCH OVER",true,"Steve")==UNKNOWN,"undecided ending");

        String exact="Nice  game! 🍪";
        check(exact.equals(AutoGG.clean("  "+exact+"\u00a0")),"trim only outer spaces");
        check("".equals(AutoGG.clean("")) && "".equals(AutoGG.clean(" \u00a0 ")),"blank disables");
        String hundred="🍪".repeat(50);
        check(hundred.equals(AutoGG.clean(hundred)),"100 UTF-16 units allowed");
        check("gg 10/10".equals(AutoGG.clean("gg 10/10")),"allow normal punctuation");
        for(String bad:new String[]{null,"/tell Alex test","   /say gg","gg§4","§kgg",
                "\rgg","gg\n","gg\u2028gg","gg\u2029","g\tg","g\u0000g","gg\u007f","\u200bgg",
                "\u202egg","\ud83c","gg\udf6a","a".repeat(101),hundred+"!"}){
            check(AutoGG.clean(bad)==null,"unsafe text "+bad);
            check(gg.message(gg,"Victory!",true,"Steve",0,bad,"safe")==null,"unsafe message");
        }
        Object a=new String("server"),b=new String("server"); // Equal names, separate connection identities.
        long second=1_000_000_000L;
        check(gg.message(null,"Victory!",true,"Steve",0,"gg","gg")==null,"no connection");
        check(gg.message(a,"Victory!",true,null,0,"gg","gg")==null,"no player");
        check(gg.message(a,"You died!",true,"Steve",0,"gg","gg")==null,"non-result");
        check(gg.message(a,"Winner: Alex",true,"Steve",0,"gg","gg")==null,"ignore unrelated winner");
        check(gg.message(a,"Match over",false,"Steve",0,exact,"wp")==null,"neutral before win");
        check(exact.equals(gg.message(a,"Victory!",true,"Steve",0," "+exact+" ","wp")),"first match at time zero");
        check(gg.message(a,"Winner: Alex | Loser: Steve",false,"Steve",0,exact,"wp")==null,"simultaneous scorecard");
        check(gg.message(a,"You won!",false,"Steve",second,exact,"wp")==null,"title then message");
        check(gg.message(a,"VICTORY!",true,"Steve",20*second-1,exact,"wp")==null,"duplicate within cooldown");
        check("gg".equals(gg.message(a,"Duel ended!",false,"Steve",20*second,"gg"," gg ")),"same text at threshold");
        check(gg.message(a,"DEFEAT!",true,"Steve",21*second,"gg","gg")==null,"message then title");
        check("wp".equals(gg.message(b,"DEFEAT!",true,"Steve",21*second,exact,"wp")),"fresh connection");
        gg.reset();
        check(gg.message(b,"Duel ended!",true,"Steve",21*second,"","wp")==null,"neutral with win disabled");
        check("wp".equals(gg.message(b,"You lost!",true,"Steve",21*second,"","wp")),"loss after neutral and reset");
        check(gg.message(b,"You win!",true,"Steve",42*second,"","wp")==null,"disabled win");
        check(gg.message(b,"You lost!",true,"Steve",63*second,"gg","  ")==null,"disabled loss");
        check(gg.message(b,"Draw!",true,"Steve",84*second,"","")==null,"both disabled");
        gg.reset();
        check("gg".equals(gg.message(a,"MATCH OVER",true,"Steve",Long.MAX_VALUE-second,"gg","gg")),"near nanoTime wrap");
        check(gg.message(a,"MATCH OVER",true,"Steve",Long.MIN_VALUE+second,"gg","gg")==null,"nanoTime wrap");
        System.out.println("Auto GG outcomes, custom messages, false positives and session cooldown passed.");
    }
}
