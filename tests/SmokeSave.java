package pl.duskward.company;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
public class SmokeSave {
    public static void main(String[] args) throws Exception {
        Campaign game=CampaignSave.decode(Files.readAllBytes(Path.of(args[0])));
        String party=game.party.stream().map(String::valueOf).collect(Collectors.joining(","));
        if(party.isEmpty())party="-";
        int minTurn=args.length>3?Integer.parseInt(args[3]):0;
        if(!game.mode.name().equals(args[1]) || !party.equals(args[2]) || game.turn<minTurn)
            throw new AssertionError("Unexpected smoke state: "+game.mode+" / quest "+game.questId+" / party "+game.party+" / turn "+game.turn+"; expected "+args[1]+" / "+args[2]+" / min turn "+minTurn);
        System.out.println("Android tap/save checkpoint passed: "+game.mode+", party "+game.party+", turn "+game.turn);
    }
}
