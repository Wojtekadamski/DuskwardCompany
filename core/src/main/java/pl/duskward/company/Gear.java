package pl.duskward.company;

public final class Gear {
    private Gear(){}
    public enum Slot { WEAPON("Broń"), OFFHAND("Ręka pomocnicza"), ARMOR("Pancerz"), CHARM("Talizman 1"), CHARM2("Talizman 2");public final String label;Slot(String label){this.label=label;} }
    public enum Rarity { COMMON("Zwykły",0xffaeb2c0),UNCOMMON("Niezwykły",0xff73c89f),RARE("Rzadki",0xff86aefe),RELIC("Relikt",0xffdca676);public final String label;public final int color;Rarity(String label,int color){this.label=label;this.color=color;} }
    public record Item(int id,String name,Slot slot,Rarity rarity,int power,int armor,int health,int focus,int rank){
        public int attack(){return power+(slot==Slot.WEAPON?rank*2:rank);}
        public int defense(){return armor+(slot==Slot.ARMOR||slot==Slot.OFFHAND?rank:0);}
        public int hp(){return health+(slot==Slot.ARMOR?rank*2:0);}
        public int precision(){return focus;}
        public int price(){return 10+rarity.ordinal()*12+power*2+armor*3+health+focus+rank*8;}
        public int upgradeCost(){return 12+rarity.ordinal()*7+rank*12;}
        public Item upgraded(){return rank>=3?this:new Item(id,name,slot,rarity,power,armor,health,focus,rank+1);}
        public String title(){return name+(rank>0?" +"+rank:"");}
        public String stats(){return "DMG +"+attack()+"  PANC +"+defense()+"  HP +"+hp()+"  CEL +"+precision();}
    }
}
