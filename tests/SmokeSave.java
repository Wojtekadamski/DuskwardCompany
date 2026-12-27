package pl.duskward.company;
import java.nio.file.*;
public class SmokeSave {
    public static void main(String[] args) throws Exception {
        Campaign game=CampaignSave.decode(Files.readAllBytes(Path.of(args[0])));
        if(game.mode!=Campaign.Mode.COMBAT || game.questId!=0 || game.party.size()!=3 || game.turn<1)
            throw new AssertionError("Unexpected smoke state: "+game.mode+" / quest "+game.questId+" / party "+game.party+" / turn "+game.turn);
        System.out.println("Android tap/save smoke passed: "+game.mode+", turn "+game.turn);
    }
}
