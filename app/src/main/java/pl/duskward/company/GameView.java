package pl.duskward.company;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.*;
import static pl.duskward.company.HeroCatalog.*;

final class GameView extends View {
    private static final int BG=0xff171822,PANEL=0xff242737,LINE=0xff45455b,INK=0xffe6dfd0,MUTED=0xffa8a9b5,GOLD=0xffe5b97b,RED=0xffe17b76,GREEN=0xff8fcba5;
    final MainActivity host; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final GameArt art;
    long effectStart;float effectX,effectY;int effectColor;String effectText="";
    final ArrayList<Hit> hits=new ArrayList<>();
    Campaign g;boolean menu=true;int page=0,gearHero=0,gearSlot=0,itemPage=0,actor=-1,skill=0,target=-99,focus=-1,journalTab=0,journalPage=0,personalPage=0,personalHero=0;float scale=1,ox,oy;Canvas c;String debugGeometry="";
    final int[] questChoice={0,0,0};
    record Hit(RectF rect,Runnable action){}
    GameView(MainActivity host){super(host);this.host=host;art=new GameArt(host);setFocusableInTouchMode(true);setFocusable(true);setContentDescription("Duskward Company");}
    void suspend(){if(g!=null)host.store(g);}
    void back(){if(menu){host.finish();return;}if(g.mode==Campaign.Mode.PARTY||g.mode==Campaign.Mode.SHOP||g.mode==Campaign.Mode.GEAR||g.mode==Campaign.Mode.CHRONICLE){g.backToHub();changed();}else{menu=true;suspend();invalidate();}}
    void changed(){focus=-1;if(g!=null&&!host.store(g))host.notice("Nie udało się zapisać kampanii.");invalidate();}
    void action(boolean success){if(success)changed();else host.notice("Ta akcja jest teraz niedostępna.");}
    void box(float x,float y,float w,float h,int color){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
    void border(float x,float y,float w,float h,int color){box(x,y,w,h,0xee111522);box(x+2,y+2,w-4,h-4,0xe5232937);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawRect(x+1,y+1,x+w-1,y+h-1,p);p.setStyle(Paint.Style.FILL);
        int corner=color==GOLD?GOLD:0xff746957;box(x,y,7,2,corner);box(x,y,2,7,corner);box(x+w-7,y,7,2,corner);box(x+w-2,y,2,7,corner);box(x,y+h-2,7,2,corner);box(x,y+h-7,2,7,corner);box(x+w-7,y+h-2,7,2,corner);box(x+w-2,y+h-7,2,7,corner);}
    void shade(float x,float y,float w,float h,int top,int bottom){p.setShader(new LinearGradient(x,y,x,y+h,top,bottom,Shader.TileMode.CLAMP));c.drawRect(x,y,x+w,y+h,p);p.setShader(null);}
    void txt(String v,float x,float y,float size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));c.drawText(v,x,y,p);}
    void title(String v,float x,float y,float size){p.setColor(GOLD);p.setTextSize(size);p.setTypeface(Typeface.create("serif",Typeface.BOLD));c.drawText(v,x,y,p);}
    void wrap(String v,float x,float y,float width,float size,int color,int lines){p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setTextSize(size);String line="";int n=0;for(String word:v.split(" ")){String next=line.isEmpty()?word:line+" "+word;if(p.measureText(next)>width&&!line.isEmpty()){txt(line,x,y,size,color);y+=size*1.35f;n++;line=word;if(n>=lines)return;}else line=next;}if(n<lines&&!line.isEmpty())txt(line,x,y,size,color);}
    void button(String text,float x,float y,float w,float h,boolean enabled,boolean active,Runnable run){
        border(x,y,w,h,active?GOLD:0xff71644d);if(active)shade(x+3,y+3,w-6,h-6,0xff655036,0xff39303a);else if(enabled)shade(x+3,y+3,w-6,h-6,0xeb323a48,0xee1b1f2c);
        p.setTextSize(15);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));float size=15;while(p.measureText(text)>w-16&&size>10){p.setTextSize(--size);}txt(text,x+(w-p.measureText(text))/2,y+h/2+size*.35f,size,enabled?INK:MUTED);
        if(enabled)hits.add(new Hit(new RectF(x,y,x+w,y+h),run));
    }
    void hit(float x,float y,float w,float h,Runnable r){hits.add(new Hit(new RectF(x,y,x+w,y+h),r));}
    void bar(float x,float y,float w,float h,int value,int max,int col){box(x,y,w,h,0xff10121b);box(x,y,w*Math.max(0,Math.min(1,value/(float)Math.max(1,max))),h,col);}
    void header(String text){shade(0,0,1000,92,0xf20b101d,0xc80b101d);title(text,28,47,29);button("MENU",865,15,113,42,true,false,()->{menu=true;suspend();invalidate();});if(g!=null)txt("Złoto "+g.gold+"    Zapasy "+g.supplies+"    Rozdział "+Math.min(4,g.act+1)+"    Nadzieja "+g.hope,30,74,16,MUTED);box(25,86,950,2,LINE);}
    void backdrop(){
        boolean battle=!menu&&g!=null&&(g.mode==Campaign.Mode.TRAVEL||g.mode==Campaign.Mode.COMBAT||g.mode==Campaign.Mode.REWARD);
        art.scene(c,battle);shade(0,0,1000,110,0xaf080b15,0x00080b15);
        shade(0,475,1000,125,0x20080b15,0xf50a0d18);
        if(!menu&&g!=null&&g.mode!=Campaign.Mode.HUB&&g.mode!=Campaign.Mode.COMBAT&&g.mode!=Campaign.Mode.TRAVEL&&g.mode!=Campaign.Mode.INTRO)box(0,89,1000,511,0x96101a26);
    }
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);c=canvas;scale=Math.min(getWidth()/1000f,getHeight()/600f);ox=(getWidth()-1000*scale)/2;oy=(getHeight()-600*scale)/2;c.drawColor(BG);c.save();c.translate(ox,oy);c.scale(scale,scale);hits.clear();backdrop();
        if((host.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0){int[] origin=new int[2];getLocationOnScreen(origin);String geometry=origin[0]+" "+origin[1]+" "+getWidth()+" "+getHeight();if(!geometry.equals(debugGeometry)){debugGeometry=geometry;android.util.Log.i("DuskwardSmoke","View geometry: "+geometry);}}
        if(menu||g==null)main();else switch(g.mode){case INTRO->intro();case HUB->hub();case PARTY->party();case GEAR->gear();case SHOP->shop();case TRAVEL->travel();case COMBAT->combat();case REWARD->reward();case REPORT->report();case EPILOGUE->epilogue(false);case DEFEAT->epilogue(true);case CHRONICLE->chronicle();}
        if(focus>=0&&focus<hits.size()){RectF r=hits.get(focus).rect();p.setColor(GOLD);p.setStrokeWidth(3);p.setStyle(Paint.Style.STROKE);c.drawRect(r,p);p.setStyle(Paint.Style.FILL);}c.restore();
    }
    void main(){shade(0,0,570,600,0xe0090d18,0xb6090d18);title("DUSKWARD COMPANY",54,126,56);txt("Kronika Trzynastej Godziny",58,170,24,MUTED);wrap("Trzynasty rok zmierzchu. Trzy osoby. Jedna ostatnia latarnia.",58,223,520,22,INK,3);
        for(int i=0;i<3;i++){art.ground(c,640+i*118,416,58,GOLD,false);art.hero(c,new int[]{0,6,11}[i],640+i*118,305,224,false);}
        button("KONTYNUUJ",58,330,390,56,host.hasSave(),true,()->{try{g=host.load();menu=false;actor=-1;changed();}catch(Exception e){host.notice("Nie można odczytać kampanii.");}});
        button("NOWA KAMPANIA",58,398,390,56,true,false,()->host.newCampaign(()->{g=new Campaign(System.nanoTime());menu=false;page=0;changed();}));
        button("AKTUALIZACJE",58,466,390,48,true,false,host::checkUpdates);txt("Wersja rozwojowa • Android",58,563,15,MUTED);
    }
    void storyPanel(String title,String body){border(55,120,890,300,0xffa88e65);title(title,82,170,31);wrap(body,82,220,830,23,INK,6);}
    void intro(){header("Prolog");storyPanel(Campaign.INTRO_TITLE,Campaign.INTRO_TEXT);button("Pokaż list Mirze",55,450,430,82,true,false,()->action(g.chooseIntro(0)));button("Zachowaj list dla siebie",515,450,430,82,true,false,()->action(g.chooseIntro(1)));}
    ArrayList<Integer> available(int faction){ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<QuestCatalog.ALL.size();i++)if(QuestCatalog.ALL.get(i).faction()==faction&&g.availableQuest(i))ids.add(i);return ids;}
    void hub(){
        header("Miasto ostatnich latarni");
        txt("Wybierz budynek, aby poznać historię zleceniodawcy.",30,113,16,INK);
        for(int i=0;i<3;i++){final int f=i;float x=30+i*317;ArrayList<Integer> ids=available(i);
            String[] places={"ARCHIWUM","STRAŻNICA","RYNEK"};String[] names={"Mira","Veyra","Rovan"};int[] accents={0xff77c7d4,0xffd78977,0xffdcb16d};
            border(x+15,127,275,37,accents[i]);title(places[i],x+30,152,20);
            if(ids.isEmpty()){border(x,368,305,96,LINE);txt("Brak nowych kontraktów.",x+15,420,17,MUTED);continue;}
            int id=ids.get(Math.floorMod(questChoice[i],ids.size()));QuestCatalog.Quest q=QuestCatalog.ALL.get(id);
            Runnable dialog=()->new android.app.AlertDialog.Builder(host).setTitle(q.npc()+" — "+q.title()).setMessage(g.briefing(id)+"\n\nNagroda: "+q.coins()+" złota. "+(QuestCatalog.repeatable(id)?"Kontrakt powtarzalny.":"Kontrakt fabularny jednorazowy.")).setPositiveButton("Rozumiem",null).show();
            hit(x,167,305,197,dialog);border(x,367,305,98,accents[i]);
            txt(names[i]+" • "+(q.main()?"GŁÓWNA HISTORIA":"POBOCZNE")+" • Rep "+g.reputation[i],x+11,387,12,accents[i]);
            wrap(q.title(),x+11,407,278,17,INK,1);
            button("Wyprawa",x+13,417,145,40,true,false,()->{page=0;action(g.selectQuest(id));});
            button("Dialog",x+165,417,68,40,true,false,dialog);
            button("›",x+240,417,51,40,ids.size()>1,false,()->{questChoice[f]++;invalidate();});
        }
        button("Ekwipunek i leczenie",30,492,305,58,true,false,()->{g.openGear();gearHero=0;itemPage=0;changed();});
        button("Sklep i zapasy",347,492,305,58,true,false,()->{g.openShop();changed();});
        int available=0;for(int id=0;id<Campaign.ROSTER;id++)if(g.personalAvailable(id))available++;
        button("Kronika i bohaterowie"+(available>0?" • "+available:""),664,492,305,58,true,available>0,()->{g.openChronicle();journalTab=0;journalPage=personalPage=0;personalHero=0;changed();});
    }
    void chronicle(){
        header("Kronika kompanii");button("Kampania",30,105,455,40,true,journalTab==0,()->{journalTab=0;invalidate();});
        button("Historie bohaterów",515,105,455,40,true,journalTab==1,()->{journalTab=1;invalidate();});
        if(journalTab==0){
            title(Chronicle.chapter(g.act),30,176,25);txt(g.chronicleSummary(),30,203,16,INK);
            txt(g.introDecision==1?"Prolog: pokazano list Mirze.":g.introDecision==2?"Prolog: list zachowano w tajemnicy.":"Prolog: decyzja ze starszego zapisu.",30,229,14,MUTED);
            ArrayList<Integer> ids=new ArrayList<>();for(int id:new int[]{0,3,7,6,1,2,4,5,8,9,10,11,12})ids.add(id);
            int pages=(ids.size()+4)/5;journalPage=Math.min(journalPage,pages-1);
            for(int j=0;j<5;j++){int n=journalPage*5+j;if(n>=ids.size())break;int id=ids.get(n);QuestCatalog.Quest q=QuestCatalog.ALL.get(id);float y=242+j*49;int color=g.completed(id)?GREEN:g.availableQuest(id)?GOLD:MUTED;
                border(30,y,940,44,LINE);txt(q.title(),42,y+27,15,color);wrap(g.completed(id)?Chronicle.result(g,id):g.availableQuest(id)?"Dostępny kontrakt":"Jeszcze nieodkryte",480,y+27,468,14,INK,1);}
            button("‹",30,500,130,48,journalPage>0,false,()->{journalPage--;invalidate();});
            txt("Strona "+(journalPage+1)+"/"+pages,180,529,15,MUTED);
            button("›",360,500,130,48,journalPage+1<pages,false,()->{journalPage++;invalidate();});
        }else{
            for(int i=0;i<6;i++){int id=personalPage*6+i;Campaign.Hero h=g.roster.get(id);float y=158+i*53;boolean available=g.personalAvailable(id);border(30,y,335,48,personalHero==id?GOLD:LINE);
                txt(h.def().name()+" · "+h.def().roleName(),42,y+20,15,g.unlocked(id)?INK:MUTED);
                txt(!g.unlocked(id)?"Zablokowany":!h.alive()?"Poległ":h.personalChoice>0?"Historia zakończona":available?"Nowa historia":"Po awansie lub wyprawie",42,y+37,12,available?GOLD:MUTED);hit(30,y,335,48,()->{personalHero=id;invalidate();});}
            Campaign.Hero hero=g.roster.get(personalHero);Chronicle.Personal personal=Chronicle.personal(personalHero);
            border(382,158,588,325,LINE);art.hero(c,personalHero,912,208,83,!g.unlocked(personalHero)||!hero.alive());title(personal.title(),400,192,22);txt(hero.def().name()+" • "+hero.def().roleName(),400,218,16,GOLD);
            if(!g.unlocked(personalHero))wrap(g.unlockRequirement(personalHero),400,246,550,18,MUTED,4);
            else if(!hero.alive())wrap("Historia tej osoby pozostanie w kronice. "+hero.def().past(),400,246,548,17,INK,5);
            else if(hero.personalChoice>0){wrap(hero.personalChoice==1?personal.accepted():personal.resolved(),400,250,548,19,INK,5);
                wrap(hero.personalChoice==1?"Trwały efekt: mniej stresu po trafieniach i na początku wyprawy.":"Trwały efekt: +1 obrażenia podstawowego ataku.",400,355,548,16,GREEN,4);}
            else if(g.personalAvailable(personalHero)){
                wrap(personal.scene(),400,246,548,17,INK,5);
                button(personal.care(),400,359,552,39,g.gold>=6,false,()->action(g.choosePersonal(personalHero,0)));
                txt("−6 zł, −12 stresu teraz; trwała odporność na stres",405,416,13,GREEN);
                button(personal.pragmatic(),400,425,552,39,true,false,()->action(g.choosePersonal(personalHero,1)));
                txt("+6 zł, +6 stresu teraz; trwałe +1 DMG",405,479,13,GOLD);
            }else wrap(hero.def().past()+" Historia otworzy się po ukończeniu wyprawy lub awansie na poziom 2.",400,249,548,17,INK,6);
            button("‹",30,500,110,48,personalPage>0,false,()->{personalPage--;personalHero=personalPage*6;invalidate();});
            txt("Pula "+(personalPage+1)+"/4",152,529,15,MUTED);
            button("›",255,500,110,48,personalPage<3,false,()->{personalPage++;personalHero=personalPage*6;invalidate();});
        }
        button("Wróć do miasta",680,500,290,48,true,false,()->{g.backToHub();changed();});
    }
    void party(){header("Drużyna • "+g.quest().title());txt("Wybierz 3 osoby. Pierwsza zajmuje przednią pozycję.",30,111,17,MUTED);
        for(int j=0;j<12;j++){int id=page*12+j;Campaign.Hero h=g.roster.get(id);Def d=h.def();float x=30+(j%4)*237,y=124+(j/4)*112;int selected=g.party.indexOf(id);boolean unlocked=g.unlocked(id)&&h.alive();border(x,y,225,104,selected>=0?GOLD:LINE);art.hero(c,id,x+39,y+55,94,!unlocked);txt(d.name()+(selected>=0?"  #"+(selected+1):""),x+76,y+23,17,unlocked?INK:MUTED);txt(d.roleName(),x+76,y+43,12,MUTED);txt(unlocked?"HP "+h.hp+"/"+h.maxHp()+" • lvl "+h.level:h.alive()?"Zablokowany":"Poległ",x+76,y+62,12,unlocked?GREEN:RED);wrap(d.trait().title,x+76,y+81,145,12,GOLD,1);if(unlocked)hit(x,y,225,104,()->action(g.toggleHero(id)));}
        String names="";for(int id:g.party)names+=(names.isEmpty()?"":"  →  ")+g.roster.get(id).def().name();txt("Drużyna "+g.party.size()+"/3: "+names,30,479,17,INK);
        button("Wróć",30,505,130,54,true,false,()->{g.backToHub();changed();});button("Pula "+(page+1)+"/2",172,505,174,54,true,false,()->{page=1-page;invalidate();});button("Rozpocznij • 1 zapas",700,505,270,54,g.party.size()==3&&g.supplies>0,true,()->action(g.embark()));
        button("Biografie / pasywne",358,505,320,54,true,false,()->{StringBuilder b=new StringBuilder();for(int i=page*12;i<page*12+12;i++){Def d=ALL.get(i);b.append(d.name()).append(" — ").append(d.past()).append("\n").append(d.trait().title).append(": ").append(d.trait().description).append("\n").append(g.unlockRequirement(i)).append("\n\n");}new android.app.AlertDialog.Builder(host).setTitle("Kronika bohaterów").setMessage(b.toString()).setPositiveButton("Zamknij",null).show();});
    }
    void nextHero(int step){for(int i=0;i<Campaign.ROSTER;i++){gearHero=Math.floorMod(gearHero+step,Campaign.ROSTER);if(g.unlocked(gearHero)&&g.roster.get(gearHero).alive())break;}invalidate();}
    void gear(){header("Ekwipunek • kuźnia");Campaign.Hero h=g.roster.get(gearHero);Def d=h.def();button("‹",30,108,48,40,true,false,()->nextHero(-1));button("›",410,108,48,40,true,false,()->nextHero(1));title(d.name()+" • "+d.roleName(),88,137,19);txt("HP "+h.hp+"/"+h.maxHp()+"  DMG "+h.power()+"  PANC "+h.armor()+"  STRES "+h.stress,30,173,16,INK);
        for(int i=0;i<5;i++){int slot=i;float y=190+i*54;Gear.Item item=h.equipment[i];border(30,y,428,49,gearSlot==i?GOLD:LINE);txt(Gear.Slot.values()[i].label,item==null?40:78,y+17,12,MUTED);if(item!=null)art.item(c,item,37,y+7,34);txt(item==null?"(puste)":item.title(),item==null?40:78,y+37,15,item==null?MUTED:item.rarity().color);if(item!=null)txt("+"+item.attack()+" DMG",340,y+32,13,GREEN);hit(30,y,428,49,()->{gearSlot=slot;invalidate();});}
        Gear.Item current=h.equipment[gearSlot];button("Ulepsz"+(current==null?"":" • "+current.upgradeCost()+" zł"),30,469,220,42,current!=null&&current.rank()<3&&g.gold>=current.upgradeCost(),false,()->action(g.upgrade(gearHero,gearSlot)));button("Odpoczynek • 8 zł",260,469,198,42,h.alive()&&g.gold>=8,false,()->action(g.rest(gearHero)));button("Wróć",30,524,428,42,true,false,()->{g.backToHub();changed();});
        title("Magazyn ("+g.inventory.size()+")",480,137,22);int maxPage=Math.max(0,(g.inventory.size()-1)/5);itemPage=Math.min(itemPage,maxPage);for(int i=0;i<5;i++){int index=itemPage*5+i;if(index>=g.inventory.size())break;Gear.Item item=g.inventory.get(index);float y=155+i*70;border(480,y,490,65,LINE);art.item(c,item,487,y+10,44);txt(item.title(),538,y+19,15,item.rarity().color);txt(item.stats(),538,y+40,11,INK);int slot=item.slot()==Gear.Slot.CHARM&&(gearSlot==3||gearSlot==4)?gearSlot:item.slot().ordinal();button("Załóż",775,y+6,91,49,true,false,()->action(g.equip(gearHero,index,slot)));button("Sprzedaj",872,y+6,91,49,true,false,()->action(g.sell(index)));}
        button("‹",480,524,92,42,itemPage>0,false,()->{itemPage--;invalidate();});txt("Strona "+(itemPage+1)+"/"+(maxPage+1),595,550,15,MUTED);button("›",878,524,92,42,itemPage<maxPage,false,()->{itemPage++;invalidate();});
    }
    void shop(){header("Targ Rovana");txt("Kup wyposażenie przed następną wyprawą.",30,115,18,MUTED);
        for(int i=0;i<6;i++){int id=i;Gear.Item item=g.shop.get(i);float x=30+(i%3)*317,y=135+i/3*167;border(x,y,305,153,LINE);if(item==null){txt("SPRZEDANE",x+20,y+48,18,MUTED);continue;}itemPanel(item,x+15,y+25);button("Kup • "+item.price()+" zł",x+15,y+96,275,44,g.gold>=item.price(),false,()->action(g.buy(id)));}
        button("Kup zapas • 5 zł",30,489,460,60,g.gold>=5&&g.supplies<15,false,()->action(g.buySupply()));button("Wróć do miasta",508,489,460,60,true,false,()->{g.backToHub();changed();});
    }
    void itemPanel(Gear.Item item,float x,float y){art.item(c,item,x,y-18,40);wrap(item.title(),x+48,y,220,17,item.rarity().color,2);txt(item.rarity().label+" • "+item.slot().label,x,y+44,14,MUTED);txt(item.stats(),x,y+65,13,INK);}
    void travel(){header(g.quest().location());storyPanel(g.stage==0?"Na szlaku":"Przed ostatnią bramą",g.travelText());txt(g.partyReaction(0),82,365,17,GOLD);button(g.travelChoice(0),55,450,430,82,g.canChooseTravel(0),false,()->{actor=-1;action(g.chooseTravel(0));});button(g.travelChoice(1),515,450,430,82,true,false,()->{actor=-1;action(g.chooseTravel(1));});}
    void selectActor(int a){actor=a;if(!g.canAct(a,skill))skill=g.canAct(a,0)?0:1;target=-99;autoTarget();invalidate();}
    void autoTarget(){if(actor<0)return;Skill s=g.roster.get(g.party.get(actor)).def().skill(skill);if(s.target()==Target.SELF)target=actor;else if(s.target()==Target.ALL_ALLIES||s.target()==Target.ALL_ENEMIES)target=-1;else if(!g.validTarget(actor,skill,target)){target=-99;}}
    void unitCard(float x,boolean active,int color){
        if(active){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(color);c.drawRoundRect(x+3,141,x+142,383,7,7,p);p.setStyle(Paint.Style.FILL);}
        shade(x,315,145,76,0xd8080a14,0xef111825);
    }
    void combat(){
        header(g.quest().location()+" • starcie "+(g.stage+1)+"/2");shade(0,90,1000,44,0xd407101b,0x5007101b);txt(g.intent(),30,113,16,RED);
        if(actor<0||(!g.canAct(actor,0)&&!g.canAct(actor,1))){actor=-1;for(int a:g.possibleActors()){actor=a;skill=g.canAct(a,0)?0:1;break;}target=-99;}autoTarget();
        for(int i=0;i<g.party.size();i++){int idx=i;Campaign.Hero h=g.roster.get(g.party.get(i));float x=30+i*156;
            boolean heal=actor>=0&&g.roster.get(g.party.get(actor)).def().skill(skill).target()==Target.ALLY;boolean active=actor==i,selected=heal&&target==i;
            unitCard(x,active||selected,selected?GREEN:GOLD);art.ground(c,x+73,314,58,selected?GREEN:GOLD,active||selected);art.hero(c,h.id,x+73,230,174,!h.alive());
            if(active)txt("AKTYWNY",x+9,153,12,GOLD);
            txt(h.def().name(),x+8,337,16,INK);bar(x+8,344,128,9,h.hp,h.maxHp(),GREEN);txt("HP "+h.hp+"/"+h.maxHp(),x+8,366,12,INK);bar(x+8,372,128,6,h.stress,100,RED);txt(h.conditions().isEmpty()?"Stres "+h.stress:h.conditions(),x+8,388,10,h.conditions().isEmpty()?MUTED:RED);
            if(h.alive()){if(g.canAct(idx,0)||g.canAct(idx,1))hit(x,133,145,29,()->selectActor(idx));hit(x,162,145,223,()->{if(heal&&g.validTarget(actor,skill,idx)){target=idx;invalidate();}else if(g.canAct(idx,0)||g.canAct(idx,1))selectActor(idx);else host.notice("Inny bohater musi wykonać turę.");});}}
        for(int i=0;i<g.enemies.size();i++){int idx=i;Campaign.Enemy e=g.enemies.get(i);float x=510+i*156;boolean selected=target==i&&actor>=0&&g.roster.get(g.party.get(actor)).def().skill(skill).target()==Target.ENEMY;
            unitCard(x,selected,RED);if(e.alive()){art.ground(c,x+72,314,e.boss?70:60,RED,selected);art.enemy(c,e.type,e.boss,e.name.equals("Widmo dzwonu"),x+72,228,e.boss?190:170,false);}
            wrap(e.name,x+8,335,129,13,INK,2);bar(x+8,357,128,10,e.hp,e.maxHp,RED);txt(e.hp+"/"+e.maxHp+" HP",x+8,380,12,INK);if(!e.conditions().isEmpty())txt(e.conditions(),x+8,393,10,GOLD);
            if(e.alive())hit(x,133,145,252,()->{if(actor>=0&&g.validTarget(actor,skill,idx)&&g.roster.get(g.party.get(actor)).def().skill(skill).target()==Target.ENEMY){target=idx;invalidate();}});}
        drawCombatEffect();shade(0,393,1000,207,0xec090d16,0xfc090d16);
        if(actor>=0){Campaign.Hero h=g.roster.get(g.party.get(actor));for(int i=0;i<2;i++){int s=i;float x=30+i*245;Skill sk=h.def().skill(i);button(sk.name()+(h.cooldown[i]>0?" • CD "+h.cooldown[i]:""),x,401,235,42,g.canAct(actor,i),skill==i,()->{skill=s;target=-99;autoTarget();invalidate();});wrap(sk.description(),x+5,463,225,12,MUTED,2);}
            button("WYKONAJ AKCJĘ",510,401,300,53,g.validTarget(actor,skill,target),true,this::executeCombatAction);button("Odwrót",825,401,145,53,true,false,()->host.confirmRetreat(()->action(g.retreat())));txt(target==-99?"Wybierz cel; górny pasek karty zmienia bohatera.":"Cel wybrany • potwierdź akcję.",510,476,13,MUTED);}
        int first=Math.max(0,g.log.size()-3);for(int i=first;i<g.log.size();i++)txt(g.log.get(i),30,512+(i-first)*20,14,i==g.log.size()-1?INK:MUTED);
    }
    void executeCombatAction(){
        if(!g.validTarget(actor,skill,target))return;
        Skill sk=g.roster.get(g.party.get(actor)).def().skill(skill);boolean enemy=sk.target()==Target.ENEMY||sk.target()==Target.ALL_ENEMIES;
        float x=enemy?582+Math.max(0,target)*156:103+Math.max(0,target)*156;
        int before=0;if(sk.target()==Target.ENEMY)before=g.enemies.get(target).hp;
        boolean ok=g.act(actor,skill,target);
        if(ok){effectX=x;effectY=235;effectStart=android.os.SystemClock.uptimeMillis();effectColor=enemy?0xffffc18a:GREEN;
            effectText=sk.target()==Target.ENEMY?"−"+Math.max(0,before-g.enemies.get(target).hp):enemy?"✦":"✧";}
        actor=-1;target=-99;action(ok);
    }
    void drawCombatEffect(){
        float t=(android.os.SystemClock.uptimeMillis()-effectStart)/600f;
        if(effectStart==0||t>=1)return;int a=(int)(255*(1-t));int color=(effectColor&0x00ffffff)|(a<<24);
        p.setColor(color);p.setStrokeWidth(4);p.setStyle(Paint.Style.STROKE);c.drawCircle(effectX,effectY,18+40*t,p);
        for(int i=0;i<8;i++){double angle=i*Math.PI/4;float r=18+42*t;float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);c.drawLine(effectX+dx*r,effectY+dy*r,effectX+dx*(r+12),effectY+dy*(r+12),p);}p.setStyle(Paint.Style.FILL);
        title(effectText,effectX-14,effectY-32-36*t,27);postInvalidateOnAnimation();
    }
    void reward(){header("Zwycięstwo");txt("Wybierz jeden przedmiot dla kompanii.",55,126,22,INK);for(int i=0;i<g.loot.size();i++){int id=i;float x=55+i*300;border(x,158,285,270,LINE);Gear.Item it=g.loot.get(i);title(it.rarity().label,x+15,202,23);itemPanel(it,x+15,256);button("Zabierz",x+15,365,255,48,g.inventory.size()<Campaign.MAX_INVENTORY,false,()->action(g.chooseLoot(id)));}button("Pomiń łup",55,470,890,60,true,false,()->action(g.chooseLoot(-1)));}
    void report(){header("Raport • "+g.quest().npc());storyPanel(g.quest().title(),g.quest().report());button(g.quest().publicChoice(),55,450,430,82,true,false,()->action(g.chooseReport(0)));button(g.quest().secretChoice(),515,450,430,82,true,false,()->action(g.chooseReport(1)));}
    void epilogue(boolean defeat){header(defeat?"Kompania upadła":"Epilog");storyPanel(defeat?"Cena ciemności":"Trzynasta godzina",defeat?"Poległych nie przywróci żadna latarnia. Jeśli w mieście pozostała wystarczająca liczba bohaterów, możesz podjąć kolejną wyprawę.":g.epilogueText());button(defeat?"Powrót do miasta":"Menu główne",55,450,890,70,!defeat||g.aliveRoster()>=3,true,()->{if(defeat)action(g.retreat());else{menu=true;suspend();invalidate();}});}
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        int kind=e.getActionMasked();
        if(kind!=MotionEvent.ACTION_UP && kind!=MotionEvent.ACTION_DOWN)return true;
        float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;
        boolean debug=(host.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0;
        if(debug)android.util.Log.i("DuskwardSmoke","Touch "+kind+" raw="+e.getX()+","+e.getY()+" logical="+x+","+y+" screen="+(menu?"MENU":g.mode)+" hits="+hits.size());
        if(kind==MotionEvent.ACTION_DOWN){requestFocus();return true;}
        if(!menu&&g!=null&&g.mode==Campaign.Mode.PARTY&&x>=30&&x<978&&y>=124&&y<460){
            int col=(int)((x-30)/237),row=(int)((y-124)/112);
            if(col>=0&&col<4&&row>=0&&row<3&&(x-30)%237<225&&(y-124)%112<104){
                int id=page*12+row*4+col;if(debug)android.util.Log.i("DuskwardSmoke","Party card "+id+" before="+g.party);
                focus=-1;action(g.toggleHero(id));performClick();return true;
            }
        }
        for(Hit h:new ArrayList<>(hits))if(h.rect().contains(x,y)){
            if(debug)android.util.Log.i("DuskwardSmoke","Matched "+h.rect());
            focus=-1;h.action().run();performClick();break;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    @Override public boolean onKeyDown(int key,KeyEvent e){if(hits.isEmpty())return super.onKeyDown(key,e);switch(key){case KeyEvent.KEYCODE_DPAD_RIGHT:case KeyEvent.KEYCODE_DPAD_DOWN:focus=(focus+1)%hits.size();invalidate();return true;case KeyEvent.KEYCODE_DPAD_LEFT:case KeyEvent.KEYCODE_DPAD_UP:focus=Math.floorMod(focus-1,hits.size());invalidate();return true;case KeyEvent.KEYCODE_BUTTON_A:case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:if(focus>=0&&focus<hits.size())hits.get(focus).action().run();return true;case KeyEvent.KEYCODE_BUTTON_B:back();return true;default:return super.onKeyDown(key,e);}}
}


