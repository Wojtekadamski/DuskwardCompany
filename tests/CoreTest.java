package pl.duskward.company;

import java.util.*;
import static pl.duskward.company.HeroCatalog.*;

public class CoreTest {
    static int checks;
    static void check(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
    static Campaign fresh(long seed){Campaign g=new Campaign(seed);check(g.chooseIntro(0),"intro");return g;}
    static void party(Campaign g,int q){check(g.selectQuest(q),"select quest");check(g.toggleHero(0),"tank");check(g.toggleHero(1),"damage");check(g.toggleHero(6),"mage");check(!g.toggleHero(7),"party cap");check(g.embark(),"embark");}
    static void fight(Campaign g){int rounds=0;while(g.mode==Campaign.Mode.COMBAT&&rounds++<100){
        int actor=g.possibleActors().stream().max(Comparator.comparingInt(a->g.roster.get(g.party.get(a)).power())).orElseThrow();
        int slot=0,target=-1;Campaign.Hero h=g.roster.get(g.party.get(actor));Skill sk=h.def().skill(0);
        if(sk.target()==Target.ENEMY){for(int i=0;i<g.enemies.size();i++)if(g.enemies.get(i).alive()&&(target<0||g.enemies.get(i).hp<g.enemies.get(target).hp))target=i;}
        else if(sk.target()==Target.SELF)target=actor;else if(sk.target()==Target.ALLY)target=actor;
        check(g.validTarget(actor,slot,target),"target");check(g.act(actor,slot,target),"act");if(g.mode==Campaign.Mode.COMBAT&&g.aliveParty()>1)check(!g.canAct(actor,0),"alternate heroes");
    }check(rounds<100,"battle terminates");}
    public static void main(String[] args)throws Exception{
        check(ALL.size()==24,"24 heroes");check(ALL.stream().filter(d->d.unlockAfter()==0).count()==12,"12 starters");check(ALL.stream().map(Def::trait).distinct().count()==24,"unique traits");
        Campaign g=fresh(42);check(g.availableQuest(0)&&g.availableQuest(1)&&g.availableQuest(2)&&!g.availableQuest(3),"initial quests");
        g.openShop();Gear.Item item=g.shop.get(0);int gold=g.gold;check(g.buy(0),"buy");check(g.gold==gold-item.price(),"price");check(!g.buy(0),"no double buy");g.backToHub();g.openGear();int slot=item.slot().ordinal(), power=g.roster.get(0).power();check(g.equip(0,g.inventory.size()-1,slot),"equip");check(g.roster.get(0).power()==power+item.attack(),"gear stats");check(g.upgrade(0,slot),"upgrade");check(g.roster.get(0).equipment[slot].rank()==1,"upgrade rank");g.backToHub();
        party(g,0);check(g.chooseTravel(0),"travel");check(g.hope==3&&g.mercy==1,"choice effects");byte[] data=CampaignSave.encode(g);Campaign copy=CampaignSave.decode(data);check(copy.mode==g.mode&&copy.rngState==g.rngState&&copy.party.equals(g.party)&&copy.enemies.size()==3,"roundtrip mid battle");check(Arrays.equals(data,CampaignSave.encode(copy)),"exact roundtrip");data[data.length-1]^=1;boolean denied=false;try{CampaignSave.decode(data);}catch(Exception x){denied=true;}check(denied,"corruption detected");
        int victories=0,reports=0;
        for(int seed=1;seed<=30;seed++){Campaign run=fresh(seed);party(run,0);check(run.chooseTravel(0),"route");fight(run);if(run.mode==Campaign.Mode.REWARD){victories++;check(run.loot.size()==3,"loot");check(run.chooseLoot(0),"take loot");check(run.chooseTravel(0),"second route");fight(run);if(run.mode==Campaign.Mode.REWARD){check(run.chooseLoot(0),"boss loot");check(run.mode==Campaign.Mode.REPORT,"report");check(run.chooseReport(0),"report choice");check(run.act==1&&run.reputation[0]>=3&&run.availableQuest(3),"story progression");reports++;}}}
        check(victories>=25,"starter battle viability "+victories);check(reports>=10,"first quest viability "+reports);
        System.out.println("PASS "+checks+" checks; starter encounters "+victories+"/30, first contracts "+reports+"/30");
    }
}
