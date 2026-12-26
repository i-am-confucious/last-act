package dev.lastact;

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
                "You lost the match to Steve", "Alex_123 has won the duel!", "Steve won the match.",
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
        check(!AutoGG.isEnd(card,false,"Other_3") && AutoGG.isEnd(card,false,"Alex_1")
                && AutoGG.isEnd(card,false,"Steve_2"),"ignore scorecards for other duels");
        Object a=new String("server"),b=new String("server"); // Equal names, separate connection identities.
        long second=1_000_000_000L;
        check(!gg.result(null,"Victory!",true,"Steve",0),"no connection");
        check(!gg.result(a,"You died!",true,"Steve",0),"non-result");
        check(gg.result(a,"Victory!",true,"Steve",0),"first match at time zero");
        check(!gg.result(a,"Winner: Alex | Loser: Steve",false,"Steve",0),"simultaneous scorecard");
        check(!gg.result(a,"You won!",false,"Steve",second),"title then message");
        check(!gg.result(a,"VICTORY!",true,"Steve",20*second-1),"repeated title within cooldown");
        check(gg.result(a,"Duel ended!",false,"Steve",20*second),"new match at threshold");
        check(!gg.result(a,"DEFEAT!",true,"Steve",21*second),"message then title");
        check(gg.result(b,"DEFEAT!",true,"Steve",21*second),"fresh connection");
        gg.reset();
        check(gg.result(b,"DEFEAT!",true,"Steve",21*second),"reset releases suppression");
        gg.reset();
        check(gg.result(a,"MATCH OVER",true,"Steve",Long.MAX_VALUE-second),"near nanoTime wrap");
        check(!gg.result(a,"MATCH OVER",true,"Steve",Long.MIN_VALUE+second),"cooldown survives nanoTime wrap");
        System.out.println("Auto GG result detection, false positives and session cooldown passed.");
    }
}
