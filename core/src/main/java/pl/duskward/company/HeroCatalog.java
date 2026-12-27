package pl.duskward.company;

import java.util.*;

public final class HeroCatalog {
    private HeroCatalog(){}
    public enum Target { ENEMY, ALL_ENEMIES, ALLY, ALL_ALLIES, SELF }
    public enum Effect { HIT, BLEED, POISON, STUN, MARK, HEAL, GUARD, CLEANSE, RALLY, DRAIN }
    public enum Trait {
        STEADFAST("Żelazna wola","Mniej stresu od trafień"), FURY("Krwawy szał","+25% obrażeń przy niskim HP"),
        DODGE("Ruch bez cienia","12% szansy na unik"), MARKER("Cichy trop","+3 DMG przeciw oznaczonym"),
        OPPORTUNIST("Słaby punkt","+3 DMG przeciw rannym lub zatrutym"), MECHANIC("Zębatki","Ogłuszenie trwa o turę dłużej"),
        ARCANE("Dawny znak","+2 obrażenia umiejętności"), CHEMIST("Sól i jad","Trucizna trwa o turę dłużej"),
        MERCY("Spokojne dłonie","+2 leczenia"), HOPE("Ostatnia modlitwa","Leczenie redukuje stres o 5"),
        MORALE("Pieśń drogi","+3 do redukcji stresu"), PATHFINDER("Zna szlak","-4 stresu na początku wyprawy"),
        SHAMAN("Szept korzeni","Mniejsze obrażenia trucizny"), BLOODBOUND("Krew za krew","Trafienie przywraca 1 HP"),
        IRON_HIDE("Kamienna skóra","Otrzymuje o 1 mniej obrażeń"), COMMANDER("Taktyczna osłona","+3 do osłony"),
        WITNESS("Pamięta cenę","+5 złota po wyprawie"), SCHOLAR("Czyta runy","+2 XP po starciu"),
        WARDEN("Żywa twierdza","Dodatkowy punkt ochrony w osłonie"), SIEGE("Kruchy mur","+10% szansy na krytyk"),
        ADAPTIVE("Pierwsze uderzenie","+4 DMG przy pierwszej akcji"), OATHBOUND("Przysięga","-6 stresu przy litości"),
        SHADE("Między cieniami","18% szansy na unik przy niskim stresie"), LASTLIGHT("Nie gaśnij","+4 leczenia przy niskim HP celu");
        public final String title,description;Trait(String title,String description){this.title=title;this.description=description;}
    }
    public enum Role { FRONT("Obrona"), DAMAGE("Atak"), CONTROL("Kontrola"), SUPPORT("Wsparcie"); public final String label;Role(String label){this.label=label;} }
    public record Skill(String name,Effect effect,Target target,int power,int turns,int cooldown){
        public String description(){
            return switch(effect){
                case HIT -> "Obrażenia "+power;
                case BLEED -> "Obrażenia "+power+" • krwawienie "+turns+" t.";
                case POISON -> "Obrażenia "+power+" • trucizna "+turns+" t.";
                case STUN -> "Obrażenia "+power+" • ogłuszenie";
                case MARK -> "Obrażenia "+power+" • oznaczenie "+turns+" t.";
                case HEAL -> "Leczenie "+power;
                case GUARD -> "Osłona "+power;
                case CLEANSE -> "Leczenie "+power+" + usuń statusy";
                case RALLY -> "Zmniejsza stres o "+power;
                case DRAIN -> "Obrażenia "+power+" + odzyskanie HP";
            }+(target==Target.ALL_ENEMIES||target==Target.ALL_ALLIES?" • obszar":"")+(cooldown>0?" • CD "+cooldown:"");
        }
    }
    public record Def(String name,String roleName,Role role,int hp,int power,int armor,int focus,Trait trait,Skill first,Skill second,String past,int unlockAfter,int faction,int color){
        public Skill skill(int i){return i==0?first:second;}
    }
    private static Skill hit(String n,int p){return new Skill(n,Effect.HIT,Target.ENEMY,p,0,0);}
    private static Skill skill(String n,Effect e,Target t,int p,int d,int cd){return new Skill(n,e,t,p,d,cd);}
    private static final Target E=Target.ENEMY,AE=Target.ALL_ENEMIES,A=Target.ALLY,AA=Target.ALL_ALLIES,S=Target.SELF;
    public static final List<Def> ALL=Collections.unmodifiableList(Arrays.asList(
        new Def("Seren","Strażniczka",Role.FRONT,46,8,4,0,Trait.STEADFAST,hit("Cios tarczą",5),skill("Mur kompanii",Effect.GUARD,AA,5,0,3),"Przysięgła wrócić po brata z mostu, zanim dzwon zabierze jego imię.",0,-1,0xff8d9da9),
        new Def("Rusk","Berserker",Role.DAMAGE,36,13,1,0,Trait.FURY,hit("Topór burzy",8),skill("Gniew na głębię",Effect.HIT,AE,4,0,3),"Stracił swoją osadę, ale pamięta głos osoby, którą zostawił.",0,-1,0xffce675e),
        new Def("Ilya","Szermierka",Role.DAMAGE,33,12,2,2,Trait.DODGE,hit("Pchnięcie",7),skill("Pancerz riposty",Effect.GUARD,S,12,0,2),"Była mistrzynią dworu, którego nazwy nikt już nie pamięta.",0,-1,0xffd5b9a2),
        new Def("Mara","Łuczniczka",Role.DAMAGE,30,11,1,4,Trait.MARKER,skill("Znacznik popiołu",Effect.MARK,E,6,3,0),skill("Deszcz strzał",Effect.HIT,AE,6,0,3),"Nosi na kołczanie wstążki z imionami klientów, którzy zniknęli.",0,-1,0xff78b68b),
        new Def("Kest","Skrytobójca",Role.CONTROL,28,12,1,5,Trait.OPPORTUNIST,skill("Nacięcie cienia",Effect.BLEED,E,5,3,0),skill("Pochłaniająca mgła",Effect.GUARD,AA,4,0,2),"Zna przejścia pod miastem, których nauczyły go bezimienne dzieci.",0,-1,0xff987cb1),
        new Def("Nela","Kuszniczka",Role.CONTROL,32,10,2,3,Trait.MECHANIC,hit("Bełt zębaty",7),skill("Zapadka",Effect.STUN,E,4,1,3),"Próbuje skonstruować mechanizm mierzący czas, gdy czas przestaje istnieć.",0,-1,0xffd7a05f),
        new Def("Orin","Runiczny mag",Role.DAMAGE,26,13,0,5,Trait.ARCANE,hit("Runiczna igła",7),skill("Pęknięcie run",Effect.HIT,AE,7,0,3),"W księdze zaklęć znalazł własny podpis sprzed narodzin.",0,-1,0xff8f91f3),
        new Def("Tala","Alchemiczka",Role.CONTROL,29,8,1,6,Trait.CHEMIST,skill("Flakon soli",Effect.POISON,E,4,3,0),skill("Odtrutka",Effect.CLEANSE,A,12,0,2),"Sypie sól po progach wiosek, by pamiętać drogę do domu.",0,-1,0xff91b7a2),
        new Def("Vela","Medyczka",Role.SUPPORT,31,6,2,6,Trait.MERCY,skill("Opatrunek",Effect.HEAL,A,12,0,0),skill("Szycie ran",Effect.CLEANSE,A,20,0,3),"Ratowała żołnierzy po obu stronach rebelii i nigdy tego nie żałowała.",0,-1,0xffc7d7e2),
        new Def("Garin","Kapłan",Role.SUPPORT,34,8,2,4,Trait.HOPE,hit("Laska świtu",5),skill("Modlitwa drogi",Effect.HEAL,AA,8,0,2),"Wątpi w bogów, lecz nie w wartość człowieka.",0,-1,0xfff0d091),
        new Def("Lut","Bard",Role.SUPPORT,30,7,2,5,Trait.MORALE,hit("Dysonans",6),skill("Pieśń wędrowców",Effect.RALLY,AA,12,0,2),"Zbiera melodie ludzi, którzy przestali znać własne imiona.",0,-1,0xffe6a3b2),
        new Def("Siv","Łowca potworów",Role.DAMAGE,35,11,2,3,Trait.PATHFINDER,skill("Hak za trzon",Effect.MARK,E,7,2,0),skill("Nóż i latarnia",Effect.STUN,E,8,1,3),"Nosi latarnię wykutą w kształcie dłoni dawnego towarzysza.",0,-1,0xff72baca),
        new Def("Dara","Szamanka",Role.SUPPORT,32,8,1,5,Trait.SHAMAN,skill("Korzenie",Effect.POISON,E,5,2,0),skill("Żywa ziemia",Effect.CLEANSE,AA,7,0,3),"Pamięta las, choć wszystkim wydaje się teraz kamieniołomem.",1,0,0xff8aae69),
        new Def("Vann","Krwiopijca",Role.DAMAGE,33,12,1,4,Trait.BLOODBOUND,skill("Krwawy ząb",Effect.DRAIN,E,7,0,0),skill("Szkarłatna fala",Effect.BLEED,AE,5,2,3),"Zapłacił za przeżycie cenę, którą odtąd nosi pod skórą.",1,2,0xffb66681),
        new Def("Toren","Kamienny rycerz",Role.FRONT,48,9,5,0,Trait.IRON_HIDE,hit("Młot skalny",4),skill("Schron",Effect.GUARD,A,16,0,2),"Był budowniczym mostów, zanim przyszło mu ich bronić.",2,1,0xffa19d8a),
        new Def("Asta","Dowódczyni",Role.FRONT,42,9,3,4,Trait.COMMANDER,hit("Rozkaz szarży",6),skill("Szyk straży",Effect.GUARD,AA,7,0,3),"Nie może zapomnieć rozkazu, przez który zginął oddział.",2,1,0xffc49b67),
        new Def("Jaro","Przemytnik",Role.CONTROL,28,11,1,6,Trait.WITNESS,skill("Zatruta moneta",Effect.POISON,E,5,3,0),skill("Oszustwo",Effect.MARK,AE,2,2,3),"W każdym kufrze przechowuje cudzą historię, nie zawsze łup.",3,2,0xffc0ad7b),
        new Def("Eryn","Uczona",Role.CONTROL,27,9,1,7,Trait.SCHOLAR,skill("Błysk indeksu",Effect.MARK,E,4,3,0),skill("Pismo pamięci",Effect.RALLY,AA,10,0,2),"Potrafi odczytać z wyblakłych stron daty, których nie było.",3,0,0xffb6a8e0),
        new Def("Merek","Gwardzista",Role.FRONT,44,8,4,2,Trait.WARDEN,hit("Halabarda",6),skill("Obrona iskry",Effect.GUARD,AA,8,0,3),"Był jednym z pierwszych strażników ostatniej latarni.",4,1,0xff8490a2),
        new Def("Rena","Artylerzystka",Role.DAMAGE,30,13,1,4,Trait.SIEGE,hit("Pocisk żarowy",7),skill("Pękający pocisk",Effect.HIT,AE,9,0,3),"Wyrzucono ją z gildii za konstrukcje, których bała się Rada.",4,2,0xffd98557),
        new Def("Soren","Wędrowny mistrz",Role.DAMAGE,34,12,2,3,Trait.ADAPTIVE,hit("Pierwsze ostrze",6),skill("Spiralny cios",Effect.BLEED,AE,6,2,3),"Zostawił za sobą wiele szkół i jeszcze więcej dawnych imion.",5,0,0xff819bc0),
        new Def("Maela","Przysięgła",Role.SUPPORT,37,8,3,4,Trait.OATHBOUND,hit("Znak obietnicy",5),skill("Przyrzeczenie",Effect.HEAL,AA,9,0,3),"Odmówiła wykonania wyroku, gdy skazany błagał o pamięć.",5,1,0xffe8bc9c),
        new Def("Nox","Nekromanta",Role.CONTROL,25,13,0,5,Trait.SHADE,skill("Szept zmarłych",Effect.DRAIN,E,6,0,0),skill("Noc bez imion",Effect.STUN,AE,3,1,3),"Nie wskrzesza ciał; próbuje zwrócić ich wspomnienia.",6,0,0xff6f7a9c),
        new Def("Liora","Strażniczka świtu",Role.SUPPORT,36,7,2,7,Trait.LASTLIGHT,skill("Ciepła iskra",Effect.HEAL,A,13,0,0),skill("Ostatni płomień",Effect.RALLY,AA,18,0,3),"Zna imię ostatniego dziecka urodzonego przed wiecznym zmierzchem.",6,2,0xffffbf8b)
    ));
}
