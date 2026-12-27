package pl.duskward.company;

import java.util.*;
import static pl.duskward.company.HeroCatalog.*;

public final class Campaign {
    public enum Mode { INTRO, HUB, PARTY, GEAR, SHOP, TRAVEL, COMBAT, REWARD, REPORT, EPILOGUE, DEFEAT, CHRONICLE }
    static final int ROSTER=HeroCatalog.ALL.size(),SLOTS=5,MAX_INVENTORY=60;
    public static final String INTRO_TITLE="KRONIKA TRZYNASTEJ GODZINY";
    public static final String INTRO_TEXT="Zmierzch trwa od trzynastu lat. Każde uderzenie Dzwonu Godzin wymazuje wspomnienia. W ostatnim mieście rozpoznajesz podpis zmarłego kapitana: «Nie pozwól, by dzwon zabrzmiał trzynaście razy». Obejmuje cię cisza. Dziedziczysz kompanię, jej długi i ostatnią szansę.";
    public static final class Hero {
        public final int id;
        public int hp,stress,level=1,xp,bleed,poison,guard,stun,actions,expeditions,personalChoice;
        public final int[] cooldown=new int[2];
        public final Gear.Item[] equipment=new Gear.Item[SLOTS];
        Hero(int id){this.id=id;hp=def().hp();}
        public Def def(){return ALL.get(id);}
        public boolean alive(){return hp>0;}
        public int maxHp(){int result=def().hp()+(level-1)*3;for(Gear.Item i:equipment)if(i!=null)result+=i.hp();return result;}
        public int power(){int result=def().power()+level-1+(personalChoice==2?1:0);for(Gear.Item i:equipment)if(i!=null)result+=i.attack();return result;}
        public int armor(){int result=def().armor();for(Gear.Item i:equipment)if(i!=null)result+=i.defense();return result;}
        public int focus(){int result=def().focus();for(Gear.Item i:equipment)if(i!=null)result+=i.precision();return result;}
        public String conditions(){StringBuilder s=new StringBuilder();if(bleed>0)s.append("KRW ").append(bleed).append(" ");if(poison>0)s.append("JAD ").append(poison).append(" ");if(guard>0)s.append("OSŁ ").append(guard).append(" ");if(stun>0)s.append("STUN ");if(stress>=75)s.append("PANIKA");return s.toString();}
    }
    public static final class Enemy {
        public final String name;public final int maxHp,power,armor,type;public final boolean boss;
        public int hp,bleed,poison,stun,mark,actions;
        Enemy(String name,int hp,int power,int armor,int type,boolean boss){this.name=name;this.maxHp=hp;this.hp=hp;this.power=power;this.armor=armor;this.type=type;this.boss=boss;}
        public boolean alive(){return hp>0;}
        public String conditions(){return (bleed>0?"KRW "+bleed+" ":"")+(poison>0?"JAD "+poison+" ":"")+(mark>0?"ZNACZ ":"")+(stun>0?"STUN":"");}
    }
    public final ArrayList<Hero> roster=new ArrayList<>();
    public final ArrayList<Integer> party=new ArrayList<>();
    public final ArrayList<Enemy> enemies=new ArrayList<>();
    public final ArrayList<Gear.Item> inventory=new ArrayList<>(),shop=new ArrayList<>(),loot=new ArrayList<>();
    public final ArrayList<String> log=new ArrayList<>();
    public final int[] reputation=new int[3];
    public Mode mode=Mode.INTRO;
    public int gold=80,supplies=5,hope,mercy,debt,act,completedContracts,completedMask,resultMask,questId=-1,stage,branch,lastHero=-1,enemyCursor,turn,nextItem=1,ending,introDecision;
    public long rngState;
    public Campaign(long seed){rngState=seed==0?0x9e3779b97f4a7c15L:seed;for(int i=0;i<ROSTER;i++)roster.add(new Hero(i));initializeShop();inventory.add(generateGear(0));inventory.add(generateGear(0));}
    int rand(int bound){long x=rngState;x^=x<<13;x^=x>>>7;x^=x<<17;rngState=x;int remainder=(int)(x%bound);return remainder<0?remainder+bound:remainder;}
    static int clamp(int value,int lo,int hi){return Math.max(lo,Math.min(hi,value));}
    void say(String text){log.add(text);if(log.size()>9)log.remove(0);}
    public int aliveParty(){int n=0;for(int id:party)if(roster.get(id).alive())n++;return n;}
    public int aliveRoster(){int n=0;for(Hero h:roster)if(h.alive()&&unlocked(h.id))n++;return n;}
    public boolean unlocked(int id){if(id<0||id>=ROSTER)return false;Def d=ALL.get(id);return d.unlockAfter()==0||completedContracts>=d.unlockAfter()&&act>=1&&reputation[d.faction()]>=2;}
    public String unlockRequirement(int id){Def d=ALL.get(id);return d.unlockAfter()==0?"DOSTĘPNY":"Rozdział II, "+d.unlockAfter()+" wypraw, reputacja 2";}
    public boolean completed(int id){return id>=0&&id<QuestCatalog.ALL.size()&&(completedMask&(1<<id))!=0;}
    public boolean publicResult(int id){return completed(id)&&(resultMask&(1<<id))==0;}
    public String briefing(int id){
        QuestCatalog.Quest q=QuestCatalog.ALL.get(id);String extra="";
        if(id==3)extra=publicResult(0)?" Po ujawnieniu księgi mieszkańcy domagają się odpowiedzi.":" Mira wciąż ukrywa księgę. Rada nie wie, co odkryliście.";
        if(id==QuestCatalog.CHAPTER_THREE)extra=publicResult(1)?" Rodziny ocalone przy moście wskażą wam bezpieczny szlak: lżejsza zasadzka.":" Bez pomocy rodzin musicie sami przedrzeć się przez mgłę.";
        if(id==QuestCatalog.FINAL)extra=completed(QuestCatalog.CHAPTER_THREE)?(publicResult(QuestCatalog.CHAPTER_THREE)?" Sojusz ocalałych osłabi straż wieży.":" Tajne przejście pozwoli ominąć część pancerza bossa."):" Kompania zna starą drogę do wieży.";
        if(id==QuestCatalog.REFUGEE_ALLIES&&publicResult(1))extra=" Ocaleni pamiętają waszą pomoc.";
        if(id==QuestCatalog.MERCHANT_ALLIES&&publicResult(2))extra=" Rodzina Bezimiennego zaoferowała pomoc.";
        return q.briefing()+extra;
    }
    public String epilogueText(){
        StringBuilder text=new StringBuilder(ending==1?"Trzynaste uderzenie nie rozbrzmiało. Niektóre latarnie gasną, ale mieszkańcy przypominają sobie własne imiona.":"Latarnie płoną jak wcześniej, ale dzwon utracił możliwość zabrania kolejnych wspomnień. Świt nie nadszedł jeszcze.");
        if(publicResult(QuestCatalog.CHAPTER_THREE))text.append(" Sojusz ocalałych prowadzi ludzi do nowego miasta.");
        else if(completed(QuestCatalog.CHAPTER_THREE))text.append(" Kompania zna tajemne drogi i wykorzysta je, by chronić ludzi.");
        if(publicResult(QuestCatalog.REFUGEE_ALLIES))text.append(" Veyra tworzy niezależną straż.");
        if(publicResult(QuestCatalog.MERCHANT_ALLIES))text.append(" Rovan oddaje rodzinom odnalezione imiona.");
        if(hope>=5)text.append(" W kronice pozostaną imiona poległych.");else text.append(" Niewielu sprzymierzeńców pamięta jeszcze kompanię.");
        return text.toString();
    }
    public String chronicleSummary(){return "Nadzieja "+hope+" • Litość "+mercy+" • Dług "+debt+" • Ukończone wyprawy "+completedContracts;}
    public boolean personalAvailable(int id){
        if(!unlocked(id))return false;
        Hero h=roster.get(id);
        return h.alive()&&h.personalChoice==0&&(h.expeditions>0||h.level>=2);
    }
    public boolean choosePersonal(int id,int option){
        if(mode!=Mode.CHRONICLE||option<0||option>1||!personalAvailable(id))return false;
        Hero h=roster.get(id);
        if(option==0){if(gold<6)return false;gold-=6;hope++;h.stress=Math.max(0,h.stress-12);h.personalChoice=1;}
        else{debt++;gold+=6;h.stress=clamp(h.stress+6,0,100);h.personalChoice=2;}
        say(h.def().name()+": "+(option==0?Chronicle.personal(id).accepted():Chronicle.personal(id).resolved()));
        return true;
    }
    public void openChronicle(){if(mode==Mode.HUB)mode=Mode.CHRONICLE;}
    public QuestCatalog.Quest quest(){return questId<0?null:QuestCatalog.ALL.get(questId);}
    public boolean availableQuest(int id){if(id<0||id>=QuestCatalog.ALL.size())return false;QuestCatalog.Quest q=QuestCatalog.ALL.get(id);return act>=q.requiredAct()&&(QuestCatalog.repeatable(id)||!completed(id))&&
            (id!=QuestCatalog.PATROL||completed(1))&&(id!=QuestCatalog.CARAVAN||completed(2));}
    public boolean chooseIntro(int option){if(mode!=Mode.INTRO||option<0||option>1)return false;introDecision=option+1;if(option==0){hope+=2;reputation[0]++;say("Mira poznała treść listu.");}else{debt++;reputation[2]++;say("List pozostaje tajemnicą kompanii.");}mode=Mode.HUB;return true;}
    public boolean selectQuest(int id){if(mode!=Mode.HUB||!availableQuest(id))return false;questId=id;party.clear();mode=Mode.PARTY;return true;}
    public void backToHub(){if(mode==Mode.PARTY||mode==Mode.GEAR||mode==Mode.SHOP||mode==Mode.CHRONICLE){party.clear();questId=-1;mode=Mode.HUB;}}
    public boolean toggleHero(int id){if(mode!=Mode.PARTY||!unlocked(id)||!roster.get(id).alive())return false;if(party.remove(Integer.valueOf(id)))return true;if(party.size()>=3)return false;party.add(id);return true;}
    public boolean embark(){if(mode!=Mode.PARTY||party.size()!=3||aliveParty()!=3||quest()==null)return false;if(supplies<1)return false;
        supplies--;stage=0;branch=0;lastHero=-1;enemies.clear();loot.clear();log.clear();
        for(int id:party){Hero h=roster.get(id);resetBattle(h);if(h.def().trait()==Trait.PATHFINDER)h.stress=Math.max(0,h.stress-4);if(h.personalChoice==1)h.stress=Math.max(0,h.stress-3);}
        mode=Mode.TRAVEL;say("Kompania rusza: "+quest().location());return true;
    }
    private void resetBattle(Hero h){h.bleed=h.poison=h.guard=h.stun=h.actions=0;Arrays.fill(h.cooldown,0);}
    public String travelText(){String event=stage==0?quest().eventA():quest().eventB();
        if(stage==0&&questId==QuestCatalog.CHAPTER_THREE&&publicResult(1))event+=" Ocaleni z nabrzeża wyprowadzają część strażników z miasta.";
        if(stage==1&&questId==QuestCatalog.FINAL&&publicResult(QuestCatalog.CHAPTER_THREE))event+=" Ocaleni odciągają straż i osłabiają dzwon.";
        return event;}
    public String travelChoice(int option){return stage==0?(option==0?quest().goodA():quest().hardA()):(option==0?quest().goodB():quest().hardB());}
    public boolean canChooseTravel(int option){return mode==Mode.TRAVEL&&(option==1||option==0&&supplies>0);}
    public String partyReaction(int option){
        for(int id:party){Hero h=roster.get(id);if(h.alive()&&(h.def().trait()==Trait.MERCY||h.def().trait()==Trait.HOPE||h.def().trait()==Trait.OATHBOUND))
            return h.def().name()+": "+(option==0?"Nie zostawiamy ludzi za sobą.":"Nie tego mnie uczono.");
        }
        return party.isEmpty()?"":roster.get(party.get(0)).def().name()+": "+(option==0?"Zapamiętam ten gest.":"Musimy przeżyć następny krok.");
    }
    public boolean chooseTravel(int option){
        if(!canChooseTravel(option))return false;
        if(option==0){supplies--;mercy++;hope++;branch|=1<<stage;for(int id:party){Hero h=roster.get(id);if(h.alive())h.stress=Math.max(0,h.stress-(h.def().trait()==Trait.OATHBOUND?6:3));}}
        else{debt++;for(int id:party){Hero h=roster.get(id);if(h.alive())h.stress=clamp(h.stress+4,0,100);}}
        say(partyReaction(option));startBattle();return true;
    }
    private void startBattle(){
        enemies.clear();lastHero=-1;enemyCursor=turn=0;int d=quest().difficulty();
        for(int id:party)resetBattle(roster.get(id));
        if(stage==0){
            String[] names={"Napastnik z mgły","Wydrążony strażnik","Szeptacz popiołu","Pusty golem"};
            for(int i=0;i<3;i++){int type=rand(names.length);int hp=21+d*5+rand(7)+(type==3?7:0)-(questId==QuestCatalog.CHAPTER_THREE&&publicResult(1)?4:0);enemies.add(new Enemy(names[type],hp,5+d*2+type%2,1+(type==3?2:0),type,false));}
        }
        if(stage==1){
            int health=66+d*17-((branch&2)!=0?9:0);
            int armor=2+d;
            if(questId==QuestCatalog.FINAL&&completed(QuestCatalog.CHAPTER_THREE)){
                if(publicResult(QuestCatalog.CHAPTER_THREE))health-=12;else armor=Math.max(0,armor-2);
            }
            if(questId==QuestCatalog.FINAL&&publicResult(QuestCatalog.REFUGEE_ALLIES))health-=5;
            if(questId==QuestCatalog.FINAL&&publicResult(QuestCatalog.MERCHANT_ALLIES))armor=Math.max(0,armor-1);
            enemies.add(new Enemy(quest().boss(),health,9+d*2,armor,4,true));
            enemies.add(new Enemy("Widmo dzwonu",25+d*6,5+d*2,1,1,false));
        }
        mode=Mode.COMBAT;say(stage==0?"Zasadzka na szlaku!":quest().boss()+" zastępuje drogę.");
    }
    public boolean canAct(int partyIndex,int skill){
        if(mode!=Mode.COMBAT||partyIndex<0||partyIndex>=party.size()||skill<0||skill>1)return false;
        Hero h=roster.get(party.get(partyIndex));
        return h.alive()&&(lastHero!=partyIndex||aliveParty()==1)&&h.cooldown[skill]==0;
    }
    public boolean validTarget(int heroIndex,int skillIndex,int target){
        if(!canAct(heroIndex,skillIndex))return false;Skill s=roster.get(party.get(heroIndex)).def().skill(skillIndex);
        return switch(s.target()){
            case SELF -> target==heroIndex;
            case ALL_ENEMIES,ALL_ALLIES -> target==-1;
            case ENEMY -> target>=0&&target<enemies.size()&&enemies.get(target).alive();
            case ALLY -> target>=0&&target<party.size()&&roster.get(party.get(target)).alive();
        };
    }
    public List<Integer> possibleActors(){ArrayList<Integer> list=new ArrayList<>();for(int i=0;i<party.size();i++)if(canAct(i,0)||canAct(i,1))list.add(i);return list;}
    public String intent(){
        if(mode!=Mode.COMBAT)return "";
        for(int offset=0;offset<enemies.size();offset++){Enemy e=enemies.get((enemyCursor+offset)%enemies.size());if(e.alive())return e.name+(e.stun>0?" • ogłuszony":e.boss&&(e.actions+1)%3==0?" • nadchodzi FALA STRESU":" • przygotowuje atak");}
        return "";
    }
    private void stress(Hero h,int change){
        if(!h.alive())return;int old=h.stress;h.stress=clamp(h.stress+change,0,100);if(old<100&&h.stress==100)say(h.def().name()+" ulega panice: osłabiona ofensywa i leczenie!");
    }
    private void hurtHero(Hero h,int amount,boolean applyStress){
        if(!h.alive())return;
        Trait t=h.def().trait();
        if(t==Trait.IRON_HIDE)amount=Math.max(1,amount-1);
        if(h.guard>0){int absorb=Math.min(h.guard,amount);h.guard-=absorb;amount-=absorb;if(t==Trait.WARDEN)amount=Math.max(0,amount-1);}
        h.hp=Math.max(0,h.hp-amount);if(amount>0&&applyStress)stress(h,Math.max(1,(t==Trait.STEADFAST?2:6)-(h.personalChoice==1?1:0)));
        if(!h.alive())say(h.def().name()+" poległ na tej wyprawie.");
    }
    private int damage(Hero h,Enemy e,Skill s){
        Trait t=h.def().trait();int amount=h.power()+s.power()-e.armor+rand(5)-2;
        if(s.target()==Target.ALL_ENEMIES)amount=Math.round(amount*.66f);
        if(t==Trait.ARCANE)amount+=2;if(t==Trait.MARKER&&e.mark>0)amount+=3;if(t==Trait.OPPORTUNIST&&(e.bleed>0||e.poison>0))amount+=3;
        if(t==Trait.FURY&&h.hp*2<=h.maxHp())amount=Math.round(amount*1.25f);if(t==Trait.ADAPTIVE&&h.actions==0)amount+=4;
        if(e.mark>0)amount+=2;if(h.stress>=75)amount=Math.round(amount*.80f);
        if(rand(100)<Math.min(35,5+h.focus()+(t==Trait.SIEGE?10:0))){amount=Math.round(amount*1.5f);say("Krytyczne trafienie!");}
        return Math.max(1,amount);
    }
    private void attack(Hero h,Enemy e,Skill s){
        int amount=damage(h,e,s);e.hp=Math.max(0,e.hp-amount);say(h.def().name()+" → "+e.name+": "+amount+" DMG");
        if(h.def().trait()==Trait.BLOODBOUND)h.hp=Math.min(h.maxHp(),h.hp+1);
        if(s.effect()==Effect.DRAIN)h.hp=Math.min(h.maxHp(),h.hp+Math.max(1,amount/3));
        if(!e.alive())return;
        switch(s.effect()){
            case BLEED:e.bleed=Math.max(e.bleed,s.turns());break;
            case POISON:e.poison=Math.max(e.poison,s.turns()+(h.def().trait()==Trait.CHEMIST?1:0));break;
            case STUN:e.stun=Math.max(e.stun,e.boss?1:s.turns()+(h.def().trait()==Trait.MECHANIC?1:0));break;
            case MARK:e.mark=Math.max(e.mark,s.turns());break;
            default:break;
        }
    }
    private void assist(Hero h,Hero target,Skill s){
        int strength=s.power()+h.focus()/2;if(h.stress>=75)strength=Math.max(1,Math.round(strength*.8f));
        Trait t=h.def().trait();switch(s.effect()){
            case HEAL:case CLEANSE:
                if(t==Trait.MERCY)strength+=2;if(t==Trait.LASTLIGHT&&target.hp*2<=target.maxHp())strength+=4;
                target.hp=Math.min(target.maxHp(),target.hp+strength);if(t==Trait.HOPE)stress(target,-5);
                if(s.effect()==Effect.CLEANSE){target.bleed=target.poison=target.stun=0;}say(h.def().name()+" leczy "+target.def().name()+".");break;
            case GUARD:target.guard=Math.min(24,target.guard+strength+(t==Trait.COMMANDER?3:0));say(target.def().name()+" zyskuje osłonę.");break;
            case RALLY:stress(target,-strength-(t==Trait.MORALE?3:0));say(target.def().name()+" odzyskuje spokój.");break;
            default:break;
        }
    }
    public boolean act(int actor,int skillIndex,int target){
        if(!validTarget(actor,skillIndex,target))return false;
        Hero h=roster.get(party.get(actor));Skill s=h.def().skill(skillIndex);
        for(int id:party){Hero a=roster.get(id);for(int j=0;j<2;j++)a.cooldown[j]=Math.max(0,a.cooldown[j]-1);}
        if(h.bleed>0){h.bleed--;hurtHero(h,3,false);}if(h.poison>0){h.poison--;hurtHero(h,h.def().trait()==Trait.SHAMAN?1:3,false);}
        lastHero=actor;turn++;
        if(h.alive()&&h.stun==0){
            switch(s.target()){
                case ENEMY:attack(h,enemies.get(target),s);break;
                case ALL_ENEMIES:for(Enemy e:enemies)if(e.alive())attack(h,e,s);break;
                case SELF:assist(h,h,s);break;
                case ALLY:assist(h,roster.get(party.get(target)),s);break;
                case ALL_ALLIES:for(int id:party){Hero ally=roster.get(id);if(ally.alive())assist(h,ally,s);}break;
            }
            h.actions++;h.cooldown[skillIndex]=s.cooldown();
        }else if(h.alive()){h.stun--;say(h.def().name()+" jest ogłuszony.");}
        if(finishedBattle())return true;enemyTurn();finishedBattle();return true;
    }
    private void enemyTurn(){
        Enemy e=null;for(int n=0;n<enemies.size();n++){int i=(enemyCursor+n)%enemies.size();if(enemies.get(i).alive()){e=enemies.get(i);enemyCursor=(i+1)%enemies.size();break;}}
        if(e==null)return;
        if(e.bleed>0){e.bleed--;e.hp=Math.max(0,e.hp-4);}if(e.poison>0){e.poison--;e.hp=Math.max(0,e.hp-3);}if(e.mark>0)e.mark--;
        if(!e.alive()){say(e.name+" upada od działania statusu.");return;}
        if(e.stun>0){e.stun--;say(e.name+" pomija akcję.");return;}
        e.actions++;
        if(e.boss&&e.actions%3==0){say(e.name+" uderza falą niepokoju.");for(int id:party){Hero h=roster.get(id);if(h.alive()){stress(h,8);hurtHero(h,3,false);}}return;}
        ArrayList<Hero> living=new ArrayList<>();for(int id:party){Hero h=roster.get(id);if(h.alive())living.add(h);}if(living.isEmpty())return;
        Hero target=living.get(rand(100)<55?0:rand(living.size()));Trait trait=target.def().trait();
        int dodge=trait==Trait.DODGE?12:trait==Trait.SHADE&&target.stress<50?18:0;
        if(rand(100)<dodge){say(target.def().name()+" unika ataku.");return;}
        int dmg=Math.max(1,e.power+rand(5)-2-target.armor());hurtHero(target,dmg,true);say(e.name+" atakuje "+target.def().name()+".");
        if(target.alive()&&rand(100)<25){if(e.type==1)target.bleed=Math.max(target.bleed,2);if(e.type==2)target.poison=Math.max(target.poison,2);if(e.type==3&&!e.boss)target.stun=1;}
    }
    private boolean finishedBattle(){
        if(aliveParty()==0){mode=Mode.DEFEAT;say("Kompania straciła całą drużynę.");return true;}
        if(enemies.stream().anyMatch(Enemy::alive))return false;
        int xp=12+quest().difficulty()*8;for(int id:party){Hero h=roster.get(id);if(h.alive()){
            int before=h.maxHp();h.xp+=xp+(h.def().trait()==Trait.SCHOLAR?2:0);while(h.xp>=20+h.level*10){h.xp-=20+h.level*10;h.level++;say(h.def().name()+" awansuje na poziom "+h.level);}
            h.hp=Math.min(h.maxHp(),h.hp+h.maxHp()-before);h.stress=Math.max(0,h.stress-4);
        }}
        gold+=8+quest().difficulty()*4;loot.clear();for(int i=0;i<3;i++)loot.add(generateGear(quest().difficulty()+(stage==1?1:0)));
        mode=Mode.REWARD;say("Zwycięstwo! Wybierz wyposażenie.");return true;
    }
    public boolean chooseLoot(int index){
        if(mode!=Mode.REWARD||index<-1||index>=loot.size()||index>=0&&inventory.size()>=MAX_INVENTORY)return false;
        if(index>=0)inventory.add(loot.get(index));loot.clear();
        if(stage==0){stage=1;mode=Mode.TRAVEL;}else{mode=Mode.REPORT;}return true;
    }
    public boolean chooseReport(int option){
        if(mode!=Mode.REPORT||option<0||option>1)return false;QuestCatalog.Quest q=quest();
        completedContracts++;completedMask|=1<<questId;if(option==1)resultMask|=1<<questId;else resultMask&=~(1<<questId);reputation[q.faction()]+=option==0?2:1;
        if(option==0){hope+=2;mercy++;}else{debt+=2;gold+=8;}
        gold+=q.coins();for(int id:party)if(roster.get(id).alive()){Hero h=roster.get(id);h.expeditions++;if(h.def().trait()==Trait.WITNESS)gold+=5;}
        if(q.main())act=Math.max(act,q.requiredAct()+1);
        if(questId==QuestCatalog.FINAL){ending=option==0?1:2;mode=Mode.EPILOGUE;}
        else{mode=Mode.HUB;questId=-1;party.clear();initializeShop();supplies=Math.min(15,supplies+2);}
        return true;
    }
    public boolean retreat(){if(mode!=Mode.COMBAT&&mode!=Mode.TRAVEL&&mode!=Mode.DEFEAT)return false;for(int id:party){Hero h=roster.get(id);if(h.alive())stress(h,10);}
        if(aliveRoster()<3){mode=Mode.DEFEAT;return false;}mode=Mode.HUB;party.clear();questId=-1;loot.clear();enemies.clear();return true;}
    public void openGear(){if(mode==Mode.HUB)mode=Mode.GEAR;}
    public void openShop(){if(mode==Mode.HUB)mode=Mode.SHOP;}
    public boolean rest(int id){if((mode!=Mode.HUB&&mode!=Mode.GEAR)||id<0||id>=ROSTER||!unlocked(id)||gold<8)return false;Hero h=roster.get(id);if(!h.alive()||h.hp==h.maxHp()&&h.stress==0)return false;gold-=8;h.hp=h.maxHp();h.stress=Math.max(0,h.stress-20);return true;}
    public boolean equip(int id,int itemIndex,int slotIndex){
        if(mode!=Mode.GEAR||!unlocked(id)||itemIndex<0||itemIndex>=inventory.size()||slotIndex<0||slotIndex>=SLOTS)return false;Hero h=roster.get(id);if(!h.alive())return false;Gear.Item item=inventory.get(itemIndex);
        Gear.Slot slot=Gear.Slot.values()[slotIndex];if(item.slot()!=slot&&!(item.slot()==Gear.Slot.CHARM&&(slot==Gear.Slot.CHARM||slot==Gear.Slot.CHARM2)))return false;
        int max=h.maxHp();inventory.remove(itemIndex);if(h.equipment[slotIndex]!=null)inventory.add(h.equipment[slotIndex]);h.equipment[slotIndex]=item;h.hp=clamp(h.hp+h.maxHp()-max,1,h.maxHp());return true;
    }
    public boolean upgrade(int id,int slot){
        if(mode!=Mode.GEAR||!unlocked(id)||slot<0||slot>=SLOTS)return false;Hero h=roster.get(id);Gear.Item i=h.equipment[slot];if(!h.alive()||i==null||i.rank()>=3||gold<i.upgradeCost())return false;int max=h.maxHp();gold-=i.upgradeCost();h.equipment[slot]=i.upgraded();h.hp=clamp(h.hp+h.maxHp()-max,1,h.maxHp());return true;
    }
    public boolean sell(int index){if(mode!=Mode.GEAR||index<0||index>=inventory.size())return false;gold+=Math.max(1,inventory.remove(index).price()/2);return true;}
    public boolean buy(int index){if(mode!=Mode.SHOP||index<0||index>=shop.size()||shop.get(index)==null||inventory.size()>=MAX_INVENTORY)return false;Gear.Item item=shop.get(index);if(gold<item.price())return false;gold-=item.price();inventory.add(item);shop.set(index,null);return true;}
    public boolean buySupply(){if(mode!=Mode.SHOP||supplies>=15||gold<5)return false;gold-=5;supplies++;return true;}
    private void initializeShop(){shop.clear();for(int i=0;i<6;i++)shop.add(generateGear(Math.max(0,act)));}
    public Gear.Item generateGear(int difficulty){
        Gear.Slot slot=Gear.Slot.values()[rand(4)];int quality=rand(100)+Math.max(0,difficulty)*10;Gear.Rarity rarity=quality>=106?Gear.Rarity.RELIC:quality>=85?Gear.Rarity.RARE:quality>=55?Gear.Rarity.UNCOMMON:Gear.Rarity.COMMON;int b=rarity.ordinal();
        String[][] names={{"Szabla","Łuk","Młot","Runa","Ostrze"},{"Tarcza","Księga","Latarnia","Sztylet","Kapsuła"},{"Kurtka","Płaszcz","Kolczuga","Pancerz","Kamizelka"},{"Amulet","Pierścień","Szkło","Talizman","Pieczęć"}};
        String[] suffix={"Drogi","Pamięci","Mgły","Przysięgi","Trzynastej Godziny"};
        return new Gear.Item(nextItem++,names[slot.ordinal()][rand(5)]+" "+suffix[rand(5)],slot,rarity,slot==Gear.Slot.WEAPON?2+b*2:rand(2),slot==Gear.Slot.ARMOR||slot==Gear.Slot.OFFHAND?1+b:0,slot==Gear.Slot.ARMOR?2+b*2:rand(3),slot==Gear.Slot.CHARM?2+b:rand(2),0);
    }
}

