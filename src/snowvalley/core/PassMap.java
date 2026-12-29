package snowvalley.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 同一张可变地形供鼠标寻路、步行碰撞、随行者与地图渲染使用。
 * 网格的整数点是格子中心。两段不相邻的路点之间一定有玩家架好的救援索。
 */
public final class PassMap {
    public static final int COLS=120, ROWS=88, COUNT=COLS*ROWS;
    public static final int NORTH=20, FORD=44, SOUTH=67;
    public static final int BASE=0, HUT_WEST=1, HUT_EAST=2, BEACON=3, MILL=4, BELL=5;
    public static final int[] PLACES={at(44,46),at(27,24),at(87,44),at(104,16),at(18,64),at(47,12)};
    public static final String[] NAMES={"守夜驿站","白桦小屋","东岸木屋","山顶灯塔","松木工坊","钟楼"};
    public static final int[] STORES={
        at(52,49),at(37,33),at(15,58),at(42,70),at(78,52),
        at(94,27),at(98,71),at(22,16),at(55,21),at(75,70)
    };
    public static final int[] LAMPS={at(49,44),at(53,44),at(72,45),at(83,42),at(38,38),
        at(32,28),at(46,19),at(54,20),at(76,21),at(90,23),at(34,54),at(23,62),
        at(40,67),at(55,66),at(76,68),at(92,64),at(97,51),at(104,37)};
    private static final int[][] STARTS={
        {at(53,40),at(24,60),at(76,38),at(43,15),at(98,68),at(96,22)},
        {at(38,56),at(33,26),at(95,62),at(51,36),at(82,17),at(15,69)},
        {at(52,51),at(14,17),at(48,21),at(82,61),at(24,56),at(98,28)}
    };
    public static final int[][] ROADS={
        {10,65, 18,64, 28,58, 35,53, 44,46, 54,44, 70,44, 79,41, 87,44, 98,50, 113,49},
        {44,46, 39,39, 37,33, 29,27, 27,24, 25,20, 15,15},
        {27,24, 38,20, 46,19, 54,20, 62,20, 73,20, 83,21, 90,23, 104,16, 114,12},
        {46,6, 47,12, 46,19, 49,27, 52,35, 54,44, 52,49, 49,58, 51,67, 48,80},
        {8,44, 17,38, 28,39, 37,33},
        {22,9, 25,20, 21,29, 17,38, 19,47, 24,53, 18,64, 12,80},
        {18,64, 31,66, 41,67, 54,67, 73,67, 84,70, 98,68, 111,72},
        {35,53, 34,61, 41,67, 36,78},
        {83,21, 81,30, 76,38, 79,41, 78,52, 82,61, 84,70, 81,83},
        {104,16, 100,25, 104,37, 98,50, 96,58, 98,68, 105,77}
    };

    public static final class Landmark {
        public final int kind,cell,size;
        public final boolean mirror;
        Landmark(int kind,int cell,int size,boolean mirror) {
            this.kind=kind;this.cell=cell;this.size=size;this.mirror=mirror;
        }
    }

    public static final class Line {
        public final int a,b;
        Line(int a,int b) {this.a=a;this.b=b;}
    }

    private final boolean[] block=new boolean[COUNT], ice=new boolean[COUNT], road=new boolean[COUNT];
    private final int[] jump=new int[COUNT];
    private final List<Line> cables=new ArrayList<>();
    private final List<Landmark> scenery=new ArrayList<>();
    public final List<Landmark> decor=Collections.unmodifiableList(scenery);
    public final List<Line> lines=Collections.unmodifiableList(cables);
    private final Navigator navigator=new Navigator();
    public final int mission;
    private int serial;
    private boolean fordOpen,southOpen;

    public PassMap(int mission) {
        if(mission<0 || mission>=STARTS.length)throw new IllegalArgumentException("mission");
        this.mission=mission;
        fordOpen=mission==0;
        Arrays.fill(jump,-1);
        for(int i=0;i<COUNT;i++) {
            int x=x(i),y=y(i);
            block[i]=x<3 || x>=COLS-3 || y<4 || y>=ROWS-3;
            ice[i]=Math.abs(x-river(y))<width(y);
        }
        for(int[] chain:ROADS)for(int j=2;j<chain.length;j+=2) {
            int x=chain[j-2],y=chain[j-1],dx=chain[j]-x,dy=chain[j+1]-y;
            int n=Math.max(Math.abs(dx),Math.abs(dy))*3;
            for(int k=0;k<=n;k++) {
                int px=(int)Math.round(x+k*dx/(double)n),py=(int)Math.round(y+k*dy/(double)n);
                for(int u=px-1;u<=px+1;u++)for(int v=py-1;v<=py+1;v++)road[at(u,v)]=true;
            }
        }
        Random r=new Random(144211+mission*226);
        for(int j=0;j<PLACES.length;j++) {
            int c=PLACES[j];
            int span=j==BASE||j==MILL?3:j==BELL?1:2;
            for(int dy=-4;dy<0;dy++)for(int dx=-span;dx<=span;dx++)block[c+dy*COLS+dx]=true;
        }
        // 宽阔的林间路留给全队。野地里的树和岩石也有独立的碰撞范围。
        for(int k=0;k<1340;k++) {
            int x=r.nextInt(COLS),y=r.nextInt(ROWS),i=at(x,y);
            if(ice[i]||road[i]||near(i,PLACES,5.5)||near(i,STORES,2)||near(i,LAMPS,1.8)||near(i,STARTS[mission],3.0))continue;
            if(Math.abs(x-river(y))<width(y)+2.25)continue;
            boolean border=block[i];
            int kind;
            if(x>88 && y>53)kind=r.nextDouble()<.48?5:1;
            else if(x<41&&y<36)kind=r.nextDouble()<.63?2:r.nextInt(2);
            else kind=r.nextDouble()<.52?3:r.nextInt(5);
            int size=61+r.nextInt(69);
            boolean obstacle=size>=86&&kind!=4;
            if(!border && obstacle && !openPatch(x,y))continue;
            if(obstacle) {
                block[i]=true;
                if(size>112&&x>0&&x<COLS-1)block[i-1]=block[i+1]=true;
            }
            scenery.add(new Landmark(kind,i,border?size+54:size,r.nextBoolean()));
        }
        for(int j=0;j<COLS;j+=2) {
            scenery.add(new Landmark(3,at(j,2),143+r.nextInt(92),r.nextBoolean()));
            scenery.add(new Landmark(0,at(j,ROWS-1),116+r.nextInt(58),r.nextBoolean()));
        }
    }

    private static boolean near(int p,int[] points,double range) {
        for(int i:points)if(dist(p,i)<range)return true;
        return false;
    }

    private boolean openPatch(int col,int row) {
        for(int x=col-1;x<=col+1;x++)for(int y=row-1;y<=row+1;y++) {
            int j=at(x,y);
            if(!valid(j)||block[j]||road[j]||ice[j])return false;
        }
        return true;
    }

    public static boolean valid(int i) {return i>=0&&i<COUNT;}
    public static int at(int x,int y) {return y*COLS+x;}
    public static int x(int i) {return i%COLS;}
    public static int y(int i) {return i/COLS;}
    public static int tile(double x,double y) {
        return at((int)Math.max(0,Math.min(COLS-1,Math.round(x))),(int)Math.max(0,Math.min(ROWS-1,Math.round(y))));
    }
    public static double dist(int i,int j) {return Math.hypot(x(i)-x(j),y(i)-y(j));}
    public static double river(double y) {return 63+4.5*Math.sin(y*.088)+1.63*Math.sin(y*.212+.21);}
    public double width(double y) {return (mission==1?4.9:3.35)+.45*Math.sin(y*.231)+.49*Math.cos(y*.139);}
    public int start(int index) {return STARTS[mission][index];}
    public boolean road(int i) {return valid(i)&&road[i];}
    public boolean riverCell(int i) {return valid(i)&&ice[i];}
    public boolean isFord(int i) {return riverCell(i)&&Math.abs(y(i)-FORD)<=2;}
    public boolean stable(int i) {return passable(i)&&!ice[i];}
    public boolean passable(int i) {
        if(!valid(i)||block[i])return false;
        int y=y(i);
        return !ice[i]||Math.abs(y-NORTH)<=1||southOpen&&Math.abs(y-SOUTH)<=1||fordOpen&&Math.abs(y-FORD)<=2;
    }
    public boolean ford() {return fordOpen;}
    public boolean bridge() {return southOpen;}
    public int version() {return serial;}
    public void closeFord() {if(fordOpen){fordOpen=false;serial++;}}
    public void repair() {if(!southOpen){southOpen=true;serial++;}}
    public int other(int i) {return valid(i)?jump[i]:-1;}

    /** 只允许在稳定的地面下锚。现有索道不占行走空间，两端均可乘坐。 */
    boolean link(int a,int b,double limit) {
        if(!stable(a)||!stable(b)||jump[a]>=0||jump[b]>=0||dist(a,b)<4||dist(a,b)>limit)return false;
        cables.add(new Line(a,b));
        jump[a]=b;jump[b]=a;serial++;
        return true;
    }

    public int nearest(int cell,int radius,boolean land) {
        if(!valid(cell))return -1;
        if(land?stable(cell):passable(cell))return cell;
        int winner=-1;double min=radius+.01;
        for(int i=-radius;i<=radius;i++)for(int k=-radius;k<=radius;k++) {
            int cx=x(cell)+i,cy=y(cell)+k;
            if(cx<0||cy<0||cx>=COLS||cy>=ROWS)continue;
            int next=at(cx,cy);
            if(!(land?stable(next):passable(next)))continue;
            double d=Math.hypot(i,k);
            if(d<min){min=d;winner=next;}
        }
        return winner;
    }

    public int[] path(int from,int to) {return navigator.search(from,to);}
    public int[] homePath(int from,int mask) {return navigator.search(from,-mask-1);}

    /**
     * 对带跨河边的图求实际最短用时。没有使用欧氏距离估计，防止新索道被错误剪掉。
     * 对出发点相同的多个避难所只搜索一次。工作数组随地图复用。
     */
    private final class Navigator {
        final int[] dist=new int[COUNT],prior=new int[COUNT],heap=new int[COUNT+1],slot=new int[COUNT];
        final int[] directions={1,-1,COLS,-COLS,COLS+1,COLS-1,1-COLS,-COLS-1};
        int used;
        void move(int node,int index) {
            heap[index]=node;slot[node]=index;
        }
        void offer(int from,int node,int cost) {
            if(slot[node]<0||cost>=dist[node])return;
            int p=slot[node]==0?++used:slot[node];
            prior[node]=from;dist[node]=cost;
            while(p>1 && cost<dist[heap[p/2]]) {move(heap[p/2],p);p/=2;}
            move(node,p);
        }
        int pop() {
            int root=heap[1],tail=heap[used--],p=1;
            while(p*2<=used) {
                int q=p*2;
                if(q<used&&dist[heap[q+1]]<dist[heap[q]])q++;
                if(dist[heap[tail]]<=dist[heap[q]])break;
                move(heap[q],p);p=q;
            }
            if(used>0)move(tail,p);
            slot[root]=-1;
            return root;
        }
        boolean destination(int u,int target) {
            if(target>=0)return u==target;
            int mask=-target-1;
            for(int i=0;i<4;i++)if((mask&(1<<i))!=0&&PLACES[i]==u)return true;
            return false;
        }
        int[] backtrack(int u) {
            int length=0;
            for(int i=u;i!=-1;i=prior[i])length++;
            int[] result=new int[length];
            for(int i=length-1;i>=0;i--){result[i]=u;u=prior[u];}
            return result;
        }
        int[] search(int from,int target) {
            if(!passable(from)||target>=0&&!passable(target))return new int[0];
            used=0;
            Arrays.fill(dist,Integer.MAX_VALUE);
            Arrays.fill(slot,0);
            offer(-1,from,0);
            while(used>0) {
                int u=pop(),cost=dist[u];
                if(destination(u,target))return backtrack(u);
                int end=jump[u];
                if(end>=0)offer(u,end,cost+24+(int)(dist(u,end)*29));
                for(int step:directions) {
                    int next=u+step;
                    if(!passable(next)||slot[next]<0)continue;
                    boolean diagonal=step%COLS!=0&&Math.abs(step)>1;
                    if(diagonal) {
                        int dx=step==COLS+1||step==1-COLS?1:-1;
                        if(!passable(u+dx)||!passable(next-dx))continue;
                    }
                    int weight=road[next]?100:ice[next]?109:130;
                    offer(u,next,cost+(diagonal?weight*141/100:weight));
                }
            }
            return new int[0];
        }
    }
}
