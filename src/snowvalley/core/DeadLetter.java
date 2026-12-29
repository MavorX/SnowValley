package snowvalley.core;

import java.util.EnumSet;

/** 湖岸各处共享一份物件状态。上岸、调钟、改戳都不会撤销已经发生的交互。 */
public final class DeadLetter {
    public enum Place {
        OFFICE("退信所","office"), PIER("旧渡口","pier"), TOWER("灯塔","tower"),
        HOUSE("老宅","cottage"), WOODS("白桦林","forest"), BELOW("水下候船厅","sunken");
        public final String title, plate;
        Place(String title,String plate) { this.title=title;this.plate=plate; }
        public Place next(int sign) {
            if (this==BELOW) return PIER;
            return values()[(ordinal()+(sign<0?4:1))%5];
        }
    }

    public enum Item {
        KEY("上弦钥匙",0), GLASS("红色灯片",1), SCARF("红围巾",2),
        SPECS("旧眼镜",5), ORDER("停航单",4), MITTEN("红手套",6);
        public final String caption;
        public final int picture;
        Item(String caption,int picture) { this.caption=caption;this.picture=picture; }
    }

    public enum Event {
        CALL, OPEN, KEY, GLASSES, SCARF, TIED, WOUND, WARM, FILTER, FITTED, BEAM,
        BELL, BOAT, READ, ORDER, FACE, PORTRAIT, RADIO, LAMP, RACK, WINDOWS, FLOOR, MITTEN, GAVE
    }

    private final EnumSet<Event> events=EnumSet.noneOf(Event.class);
    private final EnumSet<Place> visited=EnumSet.of(Place.OFFICE);
    private Place room=Place.OFFICE;
    private int date;
    private boolean posted;

    public boolean seen(Event e) { return events.contains(e); }
    public boolean visited(Place p) { return visited.contains(p); }
    public Place here() { return room; }
    public int date() { return date; }
    public boolean posted() { return posted; }
    public int endingCode() { return seen(Event.GAVE)?0:date; }
    public String background(boolean past) {
        if (!past) return room.plate;
        if (room==Place.HOUSE) return "memory";
        return room==Place.BELOW?"dry":room.plate+"79";
    }
    public boolean holds(Item item) {
        switch (item) {
            case KEY: return seen(Event.KEY)&&!seen(Event.WOUND);
            case GLASS: return seen(Event.FILTER)&&!seen(Event.FITTED);
            case SPECS: return seen(Event.GLASSES)&&!seen(Event.FACE);
            case SCARF: return seen(Event.SCARF)&&!seen(Event.TIED);
            case ORDER: return seen(Event.ORDER)&&!posted;
            case MITTEN: return seen(Event.MITTEN)&&!posted;
            default: return false;
        }
    }

    public boolean go(Place target) {
        if (posted||target==null||(target==Place.BELOW&&!seen(Event.BOAT))) return false;
        visited.add(target);
        room=target;
        return true;
    }

    /** 非线性调查，独立的两段准备可以先后互换。 */
    public boolean doEvent(Event e) {
        if (posted||e==null) return false;
        switch(e) {
            case CALL:case OPEN:case GLASSES:case RACK:case LAMP:
                if (room!=Place.OFFICE) return false;
                break;
            case KEY:
                if (room!=Place.OFFICE||!seen(Event.OPEN)) return false;
                break;
            case SCARF:
                if (room!=Place.WOODS) return false;
                break;
            case TIED:
                if (room!=Place.PIER||!holds(Item.SCARF)) return false;
                break;
            case BELL:
                if (room!=Place.PIER||!seen(Event.TIED)) return false;
                events.add(e);
                if (seen(Event.BEAM)) events.add(Event.BOAT);
                return true;
            case BOAT:case GAVE: return false;
            case MITTEN:
                if (room!=Place.BELOW||!seen(Event.WARM)) return false;
                break;
            case PORTRAIT:case WINDOWS:
                if (room!=Place.HOUSE) return false;
                break;
            case WOUND:
                if (room!=Place.HOUSE||!holds(Item.KEY)) return false;
                events.add(Event.WARM);
                break;
            case WARM:
                if (!seen(Event.WOUND)) return false;
                break;
            case FILTER:
                if (room!=Place.HOUSE||!seen(Event.WARM)) return false;
                break;
            case RADIO:
                if (room!=Place.TOWER) return false;
                break;
            case FITTED:
                if (room!=Place.TOWER||!holds(Item.GLASS)) return false;
                break;
            case BEAM:
                if (room!=Place.TOWER||!seen(Event.FITTED)) return false;
                break;
            case FACE:
                if (room!=Place.BELOW||!holds(Item.SPECS)) return false;
                break;
            case FLOOR:case READ:
                if (room!=Place.BELOW) return false;
                break;
            case ORDER:
                if (room!=Place.BELOW||!seen(Event.READ)) return false;
                break;
            default: return false;
        }
        if ((e==Event.WARM||e==Event.LAMP)&&events.remove(e)) return true;
        return events.add(e);
    }

    public boolean stamp(int year) {
        if (room!=Place.OFFICE||!holds(Item.ORDER)||(year!=1979&&year!=1999)) return false;
        date=year;
        return true;
    }

    public boolean mail() {
        if (room!=Place.WOODS||date==0||!holds(Item.ORDER)) return false;
        posted=true;
        return true;
    }

    public boolean returnMitten() {
        if (room!=Place.WOODS||!seen(Event.WARM)||!holds(Item.MITTEN)||!holds(Item.ORDER)) return false;
        events.add(Event.GAVE);
        posted=true;
        return true;
    }

    public boolean chooseAgain() {
        if (!posted) return false;
        events.remove(Event.GAVE);
        date=0;
        posted=false;
        return go(Place.OFFICE);
    }

    /** 只存离散的道具和地点。半途松手、关闭窗口后可从当前场景接着调查。 */
    public String encode() {
        int flags=0,places=0;
        for (Event event:events) flags|=1<<event.ordinal();
        for (Place place:visited) places|=1<<place.ordinal();
        return "1/"+room.name()+"/"+flags+"/"+places+"/"+date+"/"+(posted?1:0);
    }

    public static DeadLetter decode(String s) {
        if (s==null||s.length()>96) return null;
        String[] part=s.split("/",-1);
        if (part.length!=6||!"1".equals(part[0])) return null;
        try {
            DeadLetter game=new DeadLetter();
            game.room=Place.valueOf(part[1]);
            int flags=Integer.parseInt(part[2]), places=Integer.parseInt(part[3]);
            for (Event e:Event.values()) if ((flags&(1<<e.ordinal()))!=0) game.events.add(e);
            for (Place p:Place.values()) if ((places&(1<<p.ordinal()))!=0) game.visited.add(p);
            game.date=Integer.parseInt(part[4]);
            game.posted="1".equals(part[5]);
            return s.equals(game.encode())&&game.consistent()?game:null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private boolean consistent() {
        if (!visited(room)||visited(Place.BELOW)&&!seen(Event.BOAT)) return false;
        if (date!=0&&((date!=1979&&date!=1999)||!seen(Event.ORDER))) return false;
        if (posted&&(room!=Place.WOODS||date==0&&!seen(Event.GAVE))) return false;
        if (seen(Event.GAVE)&&(!posted||!seen(Event.WARM)||!seen(Event.MITTEN)||!seen(Event.ORDER))) return false;
        return before(Event.KEY,Event.OPEN,Place.OFFICE)
            &&before(Event.TIED,Event.SCARF,Place.PIER)
            &&before(Event.BELL,Event.TIED,Place.PIER)
            &&before(Event.WOUND,Event.KEY,Place.HOUSE)
            &&before(Event.WARM,Event.WOUND,Place.HOUSE)
            &&before(Event.FILTER,Event.WOUND,Place.HOUSE)
            &&before(Event.FITTED,Event.FILTER,Place.TOWER)
            &&before(Event.BEAM,Event.FITTED,Place.TOWER)
            &&before(Event.BOAT,Event.BEAM,Place.PIER)
            &&before(Event.BOAT,Event.BELL,Place.PIER)
            &&before(Event.READ,Event.BOAT,Place.BELOW)
            &&before(Event.ORDER,Event.READ,Place.BELOW)
            &&before(Event.FACE,Event.GLASSES,Place.BELOW)
            &&before(Event.MITTEN,Event.BOAT,Place.BELOW)
            &&(!seen(Event.SCARF)||visited(Place.WOODS))
            &&(!seen(Event.PORTRAIT)&&!seen(Event.WINDOWS)||visited(Place.HOUSE))
            &&(!seen(Event.RADIO)||visited(Place.TOWER))&&(!seen(Event.FLOOR)||visited(Place.BELOW));
    }
    private boolean before(Event event,Event prior,Place place) {
        return !seen(event)||seen(prior)&&visited(place);
    }
}
