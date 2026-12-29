package snowvalley.core;

import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import snowvalley.core.DeadLetter.Event;
import snowvalley.core.DeadLetter.Item;
import snowvalley.core.DeadLetter.Place;

/** 两种准备顺序、跨年代往返、三种收尾、存档一致性。 */
public final class DeadLetterTest {
    private DeadLetterTest() {}
    private static void require(boolean value,String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void saveCheck(DeadLetter game) {
        DeadLetter restored=DeadLetter.decode(game.encode());
        require(restored!=null&&game.encode().equals(restored.encode()),"round trip "+game.encode());
    }
    private static void perform(DeadLetter game,Place room,Event... actions) {
        require(game.go(room),"travel "+room);
        for (Event action:actions) {
            require(game.doEvent(action),"event "+room+" "+action);
            saveCheck(game);
        }
    }

    private static DeadLetter explore(boolean bellFirst,boolean portrait) {
        DeadLetter game=new DeadLetter();
        require(!game.go(BELOW)&&!game.doEvent(BOAT)&&!game.doEvent(ORDER),"no early boat");
        for (Place p:Place.values()) {
            if (p==BELOW) continue;
            require(game.go(p)&&p.next(1).next(-1)==p,"unlocked "+p);
            require(!game.doEvent(WARM),"calendar locked");
        }
        if (bellFirst) {
            perform(game,WOODS,SCARF);
            perform(game,PIER,TIED,BELL);
            require(!game.go(BELOW)&&game.seen(BELL),"dry bell");
        }
        require(!game.stamp(1979)&&!game.mail(),"no premature stamp");
        perform(game,OFFICE,OPEN,KEY);
        if (portrait) perform(game,OFFICE,CALL,GLASSES);
        require(game.holds(Item.KEY)&&!game.doEvent(WOUND),"key retained");
        perform(game,HOUSE,WOUND);
        require(!game.holds(Item.KEY)&&game.seen(WARM),"used key");
        for (Place place:new Place[]{PIER,TOWER,WOODS,OFFICE,HOUSE}) {
            perform(game,place,WARM);
            require(!game.seen(WARM)&&!game.doEvent(FILTER),"cold filter "+place);
            perform(game,place,WARM);
            require(!game.background(true).equals(game.background(false)),"time plates");
        }
        perform(game,HOUSE,FILTER);
        perform(game,TOWER,FITTED,BEAM);
        if (!bellFirst) {
            perform(game,WOODS,SCARF);
            perform(game,PIER,TIED);
        }
        require(!game.go(BELOW),"must ring in the light");
        perform(game,PIER,BELL,BELL);
        require(game.seen(BOAT)&&!game.holds(Item.SCARF)&&!game.holds(Item.GLASS),"boat");
        perform(game,BELOW,WARM);
        if (portrait) {
            perform(game,BELOW,FACE);
            require(!game.holds(Item.SPECS),"glasses given");
        } else require(!game.doEvent(FACE),"face needs specs");
        require(!game.doEvent(MITTEN)&&!game.doEvent(ORDER),"wet station");
        perform(game,BELOW,READ,ORDER);
        require(!game.doEvent(ORDER)&&!game.stamp(1999),"single slip");
        perform(game,OFFICE);
        require(!game.stamp(2000)&&game.stamp(1999)&&game.stamp(1979),"reversible date");
        require(!game.mail(),"no mailing at desk");
        perform(game,WOODS);
        require(game.mail()&&!game.go(OFFICE)&&game.endingCode()==1979,"first end");
        saveCheck(game);
        return game;
    }

    public static void main(String[] args) throws Exception {
        for (String input:new String[]{null,"","3","1/OFFICE/4/1/0/0","1/OFFICE/0/1/1979/0",
                "1/BELOW/0/33/0/0","1/FOG/1/3/0/0","1/WOODS/-1/63/1979/1","1/OFFICE/0/1/0/9"}) {
            require(DeadLetter.decode(input)==null,"broken save "+input);
        }
        explore(true,false);explore(false,true);explore(false,false);
        DeadLetter game=explore(true,true);
        QuestionBank bank=QuestionBank.load();
        Path state=Files.createTempFile(Paths.get("."),"lake",".properties");
        try {
            try (Journal journal=new Journal(bank.questions(),state)) {
                journal.backgroundSaves();
                journal.startAdventure(614);
                journal.saveLetter(game);
                require(game.chooseAgain()&&game.here()==OFFICE&&game.holds(Item.ORDER),"repeat from drawer");
                require(game.stamp(1999)&&game.go(WOODS)&&game.mail()&&game.endingCode()==1999,"second end");
                journal.saveLetter(game);
                require(game.chooseAgain()&&!game.returnMitten(),"no early third");
                perform(game,BELOW,WARM,MITTEN);
                perform(game,WOODS,WARM);
                require(!game.returnMitten(),"wrong year");
                perform(game,WOODS,WARM);
                require(game.returnMitten()&&game.endingCode()==0,"personal delivery");
                journal.saveLetter(game);
            }
            try (Journal journal=new Journal(bank.questions(),state)) {
                require(journal.letter()!=null&&journal.letter().posted()&&journal.letter().endingCode()==0,"restore third");
                require(journal.readEnding(1979)&&journal.readEnding(1999)&&journal.readEnding(0),"ending collection");
                require(journal.resume()!=null,"legacy save preserved");
                DeadLetter again=journal.letter();
                require(again.chooseAgain()&&again.holds(Item.MITTEN)&&again.holds(Item.ORDER),"reset letter only");
                saveCheck(again);
                journal.saveLetter(new DeadLetter());
                require(journal.readEnding(0),"new game preserves collection");
            }
        } finally { Files.deleteIfExists(state); }
        System.out.println("DEAD LETTER PASS  6 locations / 2 years / independent routes / 3 endings / resume and replay");
    }
}
