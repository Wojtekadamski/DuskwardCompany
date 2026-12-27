package pl.duskward.company;
import java.util.*;
public class CampaignPlaythroughTest {
 static boolean run(long seed) {
  Campaign g=new Campaign(seed);g.chooseIntro(0);
  for(int q:new int[]{0,1,2,3,7,6}){
   g.openGear();
   for(int id:new int[]{0,1,6}) if(g.roster.get(id).alive())g.rest(id);
   // Equip the most useful gear, prioritizing front armor and damage dealer weapons.
   for(int j=g.inventory.size()-1;j>=0;j--){
    Gear.Item i=g.inventory.get(j);int id=i.slot()==Gear.Slot.WEAPON?1:0;Campaign.Hero h=g.roster.get(id);
    int slot=i.slot().ordinal();Gear.Item prev=h.equipment[slot];
    if(h.alive()&&(prev==null||i.attack()+i.defense()+i.hp()>prev.attack()+prev.defense()+prev.hp()))g.equip(id,j,slot);
   }
   g.backToHub();g.openShop();while(g.supplies<4&&g.gold>=5)g.buySupply();g.backToHub();
   if(!g.selectQuest(q))return false;
   for(int id:new int[]{0,1,6})if(!g.toggleHero(id))return false;
   if(!g.embark())return false;
   for(int stage=0;stage<2;stage++){g.chooseTravel(g.supplies>0?0:1);CoreTest.fight(g);if(g.mode!=Campaign.Mode.REWARD)return false;g.chooseLoot(0);}
   if(!g.chooseReport(0))return false;
   if(g.mode==Campaign.Mode.HUB){g.openChronicle();for(int id:new int[]{0,1,6})if(g.personalAvailable(id))g.choosePersonal(id,0);g.backToHub();}
  }return g.mode==Campaign.Mode.EPILOGUE;
 }
 public static void main(String[] args){int ok=0;for(int s=1;s<=30;s++)if(run(s))ok++;if(ok<10)throw new AssertionError("Campaign balance regression: "+ok+"/30");System.out.println("Full campaign victories (basic strategy): "+ok+"/30");}
}
