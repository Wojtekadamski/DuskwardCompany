package pl.duskward.company;

import java.io.*;
import java.util.*;
import java.util.zip.CRC32;

/** Versioned, validated binary campaign, including in-progress encounters. */
public final class CampaignSave {
    public static final int MAX_BYTES=256*1024;
    private static final int MAGIC=0x44574331;
    private CampaignSave(){}
    public static byte[] encode(Campaign g)throws IOException{
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        try(DataOutputStream out=new DataOutputStream(data)){
            out.writeInt(MAGIC);out.writeInt(2);out.writeLong(g.rngState);out.writeByte(g.mode.ordinal());
            for(int n:new int[]{g.gold,g.supplies,g.hope,g.mercy,g.debt,g.act,g.completedContracts,g.completedMask,g.resultMask,g.questId,g.stage,g.branch,g.lastHero,g.enemyCursor,g.turn,g.nextItem,g.ending})out.writeInt(n);
            for(int n:g.reputation)out.writeInt(n);
            out.writeByte(g.roster.size());for(Campaign.Hero h:g.roster){
                for(int n:new int[]{h.hp,h.stress,h.level,h.xp,h.bleed,h.poison,h.guard,h.stun,h.actions,h.cooldown[0],h.cooldown[1]})out.writeInt(n);
                for(Gear.Item item:h.equipment)writeItem(out,item);
            }
            out.writeByte(g.party.size());for(int id:g.party)out.writeByte(id);
            out.writeByte(g.enemies.size());for(Campaign.Enemy e:g.enemies){
                out.writeUTF(e.name);for(int n:new int[]{e.maxHp,e.hp,e.power,e.armor,e.type,e.bleed,e.poison,e.stun,e.mark,e.actions})out.writeInt(n);out.writeBoolean(e.boss);
            }
            writeList(out,g.inventory);writeList(out,g.shop);writeList(out,g.loot);
            out.writeByte(g.log.size());for(String line:g.log)out.writeUTF(line);
            out.writeByte(g.introDecision);for(Campaign.Hero h:g.roster){out.writeInt(h.expeditions);out.writeByte(h.personalChoice);}
        }
        byte[] raw=data.toByteArray();CRC32 crc=new CRC32();crc.update(raw);data.reset();data.write(raw);new DataOutputStream(data).writeLong(crc.getValue());
        if(data.size()>MAX_BYTES)throw new IOException("Campaign too large");return data.toByteArray();
    }
    private static void writeItem(DataOutputStream out,Gear.Item i)throws IOException{
        out.writeBoolean(i!=null);if(i==null)return;out.writeInt(i.id());out.writeUTF(i.name());out.writeByte(i.slot().ordinal());out.writeByte(i.rarity().ordinal());for(int n:new int[]{i.power(),i.armor(),i.health(),i.focus(),i.rank()})out.writeInt(n);
    }
    private static void writeList(DataOutputStream out,List<Gear.Item> items)throws IOException{out.writeByte(items.size());for(Gear.Item item:items)writeItem(out,item);}
    public static Campaign decode(byte[] saved)throws IOException{
        if(saved==null||saved.length<100||saved.length>MAX_BYTES)throw new IOException("Size");
        int payload=saved.length-8;CRC32 crc=new CRC32();crc.update(saved,0,payload);if(new DataInputStream(new ByteArrayInputStream(saved,payload,8)).readLong()!=crc.getValue())throw new IOException("Checksum");
        try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(saved,0,payload))){
            if(in.readInt()!=MAGIC)throw new IOException("Magic");int version=in.readInt();if(version!=1&&version!=2)throw new IOException("Version");
            long rng=in.readLong();if(rng==0)throw new IOException("RNG");Campaign g=new Campaign(rng);g.rngState=rng;g.mode=readEnum(in,Campaign.Mode.values());if(version==1&&g.mode==Campaign.Mode.CHRONICLE)throw new IOException("Legacy mode");
            g.gold=range(in.readInt(),0,1_000_000_000);g.supplies=range(in.readInt(),0,15);g.hope=positive(in.readInt());g.mercy=positive(in.readInt());g.debt=positive(in.readInt());g.act=range(in.readInt(),0,version==1?3:4);g.completedContracts=positive(in.readInt());
            int questCount=version==1?7:QuestCatalog.ALL.size();g.completedMask=range(in.readInt(),0,(1<<questCount)-1);g.resultMask=range(in.readInt(),0,(1<<questCount)-1);
            if((g.resultMask&~g.completedMask)!=0)throw new IOException("Story results");
            g.questId=range(in.readInt(),-1,questCount-1);g.stage=range(in.readInt(),0,1);g.branch=range(in.readInt(),0,3);g.lastHero=range(in.readInt(),-1,2);g.enemyCursor=range(in.readInt(),0,3);g.turn=positive(in.readInt());g.nextItem=range(in.readInt(),1,Integer.MAX_VALUE);g.ending=range(in.readInt(),0,2);
            for(int i=0;i<g.reputation.length;i++)g.reputation[i]=positive(in.readInt());
            if(in.readUnsignedByte()!=Campaign.ROSTER)throw new IOException("Roster size");
            Set<Integer> ids=new HashSet<>();
            for(Campaign.Hero h:g.roster){
                int hp=positive(in.readInt());h.stress=range(in.readInt(),0,100);h.level=range(in.readInt(),1,10000);h.xp=positive(in.readInt());h.bleed=range(in.readInt(),0,10);h.poison=range(in.readInt(),0,10);h.guard=range(in.readInt(),0,24);h.stun=range(in.readInt(),0,10);h.actions=positive(in.readInt());h.cooldown[0]=range(in.readInt(),0,10);h.cooldown[1]=range(in.readInt(),0,10);
                for(int i=0;i<Campaign.SLOTS;i++){h.equipment[i]=readItem(in,ids,g.nextItem);if(h.equipment[i]!=null){Gear.Slot slot=Gear.Slot.values()[i],kind=h.equipment[i].slot();if(kind!=slot&&!(kind==Gear.Slot.CHARM&&slot==Gear.Slot.CHARM2))throw new IOException("Equipment slot");}}
                h.hp=range(hp,0,h.maxHp());if(h.xp>=20+h.level*10)throw new IOException("XP");
            }
            g.party.clear();int count=range(in.readUnsignedByte(),0,3);for(int i=0;i<count;i++){int id=range(in.readUnsignedByte(),0,Campaign.ROSTER-1);if(g.party.contains(id)||!g.unlocked(id))throw new IOException("Party");g.party.add(id);}
            g.enemies.clear();count=range(in.readUnsignedByte(),0,4);for(int i=0;i<count;i++){
                String name=in.readUTF();if(name.trim().isEmpty()||name.length()>80)throw new IOException("Enemy name");
                int maxHp=range(in.readInt(),1,1000),hp=range(in.readInt(),0,maxHp),power=range(in.readInt(),1,100),armor=range(in.readInt(),0,50),type=range(in.readInt(),0,4);
                int bleed=range(in.readInt(),0,10),poison=range(in.readInt(),0,10),stun=range(in.readInt(),0,10),mark=range(in.readInt(),0,10),actions=positive(in.readInt());boolean boss=in.readBoolean();
                Campaign.Enemy e=new Campaign.Enemy(name,maxHp,power,armor,type,boss);e.hp=hp;e.bleed=bleed;e.poison=poison;e.stun=stun;e.mark=mark;e.actions=actions;g.enemies.add(e);
            }
            readList(in,g.inventory,Campaign.MAX_INVENTORY,false,ids,g.nextItem);readList(in,g.shop,6,true,ids,g.nextItem);readList(in,g.loot,3,false,ids,g.nextItem);
            g.log.clear();count=range(in.readUnsignedByte(),0,9);for(int i=0;i<count;i++){String message=in.readUTF();if(message.length()>240)throw new IOException("Log");g.log.add(message);}
            if(version==2){g.introDecision=range(in.readUnsignedByte(),0,2);for(Campaign.Hero h:g.roster){h.expeditions=positive(in.readInt());h.personalChoice=range(in.readUnsignedByte(),0,2);}}
            boolean onQuest=EnumSet.of(Campaign.Mode.PARTY,Campaign.Mode.TRAVEL,Campaign.Mode.COMBAT,Campaign.Mode.REWARD,Campaign.Mode.REPORT,Campaign.Mode.EPILOGUE,Campaign.Mode.DEFEAT).contains(g.mode);
            if(onQuest&&g.questId<0||!onQuest&&g.questId!=-1)throw new IOException("Quest state");
            if(onQuest&&g.mode!=Campaign.Mode.PARTY&&g.party.size()!=3)throw new IOException("Party size");
            if(g.mode==Campaign.Mode.COMBAT&&(g.enemies.stream().noneMatch(Campaign.Enemy::alive)||g.aliveParty()==0))throw new IOException("Combat state");
            if(g.mode==Campaign.Mode.REWARD&&g.loot.size()!=3)throw new IOException("Reward state");
            if(in.available()!=0)throw new IOException("Trailing data");return g;
        }catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new IOException("Invalid campaign",e);}
    }
    private static Gear.Item readItem(DataInputStream in,Set<Integer> ids,int next)throws IOException{
        if(!in.readBoolean())return null;int id=range(in.readInt(),1,next-1);if(!ids.add(id))throw new IOException("Duplicate item");
        String name=in.readUTF();if(name.trim().isEmpty()||name.length()>80)throw new IOException("Item name");Gear.Slot slot=readEnum(in,Gear.Slot.values());Gear.Rarity rarity=readEnum(in,Gear.Rarity.values());
        return new Gear.Item(id,name,slot,rarity,range(in.readInt(),0,30),range(in.readInt(),0,20),range(in.readInt(),0,40),range(in.readInt(),0,20),range(in.readInt(),0,3));
    }
    private static void readList(DataInputStream in,List<Gear.Item> list,int max,boolean nulls,Set<Integer> ids,int next)throws IOException{
        list.clear();int n=range(in.readUnsignedByte(),0,max);for(int i=0;i<n;i++){Gear.Item item=readItem(in,ids,next);if(item==null&&!nulls)throw new IOException("Null item");list.add(item);}
    }
    private static <T> T readEnum(DataInputStream in,T[] list)throws IOException{return list[range(in.readUnsignedByte(),0,list.length-1)];}
    private static int positive(int n)throws IOException{return range(n,0,Integer.MAX_VALUE);}
    private static int range(int n,int min,int max)throws IOException{if(n<min||n>max)throw new IOException("Range");return n;}
}

