package pl.duskward.company;

import java.util.*;
import java.nio.file.*;

public final class StoryTest {
    static int checks;
    static void check(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
    static Campaign fresh(long seed){Campaign g=new Campaign(seed);g.chooseIntro(0);return g;}
    static Campaign legacy(String file)throws Exception {
        return CampaignSave.decode(Base64.getMimeDecoder().decode(Files.readString(Path.of("tests/fixtures/"+file+".b64"))));
    }
    static void enter(Campaign g,int q){check(g.selectQuest(q),"select "+q);for(int id:new int[]{0,1,6})check(g.toggleHero(id),"party "+id);check(g.embark(),"embark");}
    static void report(Campaign g,int q,int opt){
        g.mode=Campaign.Mode.REPORT;g.questId=q;
        if(g.party.isEmpty())Collections.addAll(g.party,0,1,6);
        check(g.chooseReport(opt),"report "+q);
    }
    static Campaign branch(long seed,boolean rescue,boolean useAllies) {
        Campaign g=fresh(seed);g.act=2;g.completedMask=(1<<0)|(1<<3)|(1<<1);g.resultMask=rescue?0:1<<1;
        if(useAllies){g.act=3;g.completedMask|=(1<<7);g.resultMask|=rescue?0:1<<7;}
        return g;
    }
    static void restAndLevel(Campaign g){
        g.gold+=200;g.supplies=15;
        g.openGear();
        for(int id:new int[]{0,1,6}){Campaign.Hero h=g.roster.get(id);check(h.alive(),"survivor");g.rest(id);}
        g.backToHub();
    }
    public static void main(String[] args)throws Exception{
        check(QuestCatalog.ALL.size()==13,"catalog size");
        Set<String> events=new HashSet<>();for(int i=0;i<Campaign.ROSTER;i++){Chronicle.Personal personal=Chronicle.personal(i);check(events.add(personal.title())&&personal.scene().length()>35,"unique authored story "+i);}
        Campaign hub=legacy("v1-hub");check(hub.mode==Campaign.Mode.HUB&&hub.gold==80&&hub.act==0,"legacy hub");
        Campaign combat=legacy("v1-combat");check(combat.mode==Campaign.Mode.COMBAT&&combat.party.equals(Arrays.asList(0,1,6))&&combat.enemies.size()==3,"legacy combat");
        Campaign epilogue=legacy("v1-epilogue");check(epilogue.mode==Campaign.Mode.EPILOGUE&&epilogue.ending==1,"legacy ending");
        check(CampaignSave.decode(CampaignSave.encode(epilogue)).ending==1,"legacy migrated");
        check(Arrays.equals(CampaignSave.encode(combat),CampaignSave.encode(CampaignSave.decode(CampaignSave.encode(combat)))),"new save stable");
        Campaign g=fresh(11);
        check(!g.availableQuest(QuestCatalog.CHAPTER_THREE)&&!g.availableQuest(QuestCatalog.FINAL),"later quests locked");
        report(g,0,0);check(g.act==1&&g.availableQuest(3)&&!g.availableQuest(0),"chapter two");
        report(g,3,1);check(g.act==2&&g.availableQuest(7)&&!g.availableQuest(6),"chapter three before final");
        report(g,7,0);check(g.act==3&&g.availableQuest(6)&&g.publicResult(7),"fourth chapter unlocked");
        report(g,6,0);check(g.act==4&&g.mode==Campaign.Mode.EPILOGUE&&g.epilogueText().contains("Sojusz ocalałych"),"ending remembers alliance");
        check(CampaignSave.decode(CampaignSave.encode(g)).act==4,"act four saved");
        Campaign side=fresh(55);check(!side.availableQuest(11),"patrol gated");report(side,1,0);check(!side.availableQuest(1)&&side.availableQuest(11),"story side one-off, patrol available");
        report(side,11,0);check(side.availableQuest(11),"patrol repeatable");
        Campaign support=branch(123,true,false),lone=branch(123,false,false);
        enter(support,7);enter(lone,7);
        check(support.travelText().contains("Ocaleni")&&!lone.travelText().contains("wyprowadzają"),"branch text");
        support.chooseTravel(0);lone.chooseTravel(0);
        for(int i=0;i<3;i++)check(support.enemies.get(i).maxHp+4==lone.enemies.get(i).maxHp,"rescue affects real combat");
        Campaign alliance=branch(123,true,true),secret=branch(123,false,true);
        enter(alliance,6);enter(secret,6);alliance.stage=secret.stage=1;
        alliance.chooseTravel(0);secret.chooseTravel(0);
        check(alliance.enemies.get(0).maxHp+12==secret.enemies.get(0).maxHp,"alliance weakens boss hp");
        check(alliance.enemies.get(0).armor==secret.enemies.get(0).armor+2,"secret route weakens armor");
        Campaign personal=fresh(31);check(!personal.personalAvailable(0),"story initially locked");report(personal,0,0);check(personal.personalAvailable(0),"survivor unlock");personal.openChronicle();
        int gold=personal.gold;int hope=personal.hope;Campaign.Hero h=personal.roster.get(0);h.stress=30;
        check(personal.choosePersonal(0,0),"support choice");check(h.personalChoice==1&&h.stress==18&&personal.gold==gold-6&&personal.hope==hope+1,"support effect");
        check(!personal.choosePersonal(0,1),"no repeat exploit");int power=personal.roster.get(1).power();check(personal.choosePersonal(1,1),"pragmatic choice");check(personal.roster.get(1).power()==power+1,"persistent dmg");
        Campaign resumed=CampaignSave.decode(CampaignSave.encode(personal));check(resumed.mode==Campaign.Mode.CHRONICLE&&resumed.roster.get(0).personalChoice==1&&resumed.roster.get(1).personalChoice==2,"personal choices saved");
        resumed.backToHub();check(resumed.mode==Campaign.Mode.HUB,"return to town");
        // Verify a full real first story contract still unlocks personal events.
        Campaign actual=fresh(42);CoreTest.party(actual,0);check(actual.chooseTravel(0),"first travel");
        CoreTest.fight(actual);check(actual.mode==Campaign.Mode.REWARD,"first battle won");actual.chooseLoot(0);
        actual.chooseTravel(0);CoreTest.fight(actual);check(actual.mode==Campaign.Mode.REWARD,"boss won");actual.chooseLoot(0);
        check(actual.chooseReport(0),"first report");check(actual.party.isEmpty()&&actual.roster.get(0).expeditions==1,"expedition recorded");
        check(actual.personalAvailable(0),"real unlock");
        System.out.println("PASS "+checks+" story/branch/migration checks");
    }
}
