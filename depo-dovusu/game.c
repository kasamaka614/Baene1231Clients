/* Depo Dovusu - tek dosyalik, internetsiz Windows dovus oyunu */
#include "imports.h"
typedef unsigned int u32; typedef long long i64;
#define W 960
#define H 540
#define FLOOR 450
static u32 *px; static void *dc; static int shake, frame, state, mode, sel, rnd_t, clock_f, winner;
void *memset(void *d,int c,unsigned long long n){char*p=d;while(n--)*p++=c;return d;}
typedef struct { int x,y,vy,dir,hp,energy,act,t,hit,stun,wins,keys; u32 col; } F;
static F f[2];
static struct { int x,y,vx,vy,life; u32 c; } pt[96];
static unsigned seed=12345; static int rnd(int n){seed=seed*1103515245+12345;return (seed>>16)%n;}

static unsigned char snd[3][4044];
static void mksound(int i,int period,int noise){
  unsigned char *s=snd[i]; u32 n=4000;
  u32 h[11]={0x46464952,36+n,0x45564157,0x20746d66,16,0x10001,8000,8000,0x80001,0x61746164,n};
  for(int k=0;k<11;k++)((u32*)s)[k]=h[k];
  for(int k=0;k<(int)n;k++){int a=50*(n-k)/n;int v=noise?rnd(2*a+1)-a:((k/(period+k/400))&1?a:-a);s[44+k]=128+v;}
}
static void play(int i){PlaySoundA(snd[i],0,0x0007);}

static void box(int x,int y,int w,int h,u32 c){
  int sx=shake?rnd(shake)-shake/2:0; x+=sx;
  for(int j=y<0?0:y;j<y+h&&j<H;j++)for(int i=x<0?0:x;i<x+w&&i<W;i++)px[j*W+i]=c;
}
static void line(int x0,int y0,int x1,int y1,int th,u32 c){
  for(int i=0;i<=40;i++)box(x0+(x1-x0)*i/40-th/2,y0+(y1-y0)*i/40-th/2,th,th,c);
}
static void text(int x,int y,int size,u32 c,const wchar_t *s){
  static void *fonts[3]; int k=size>50?2:size>28?1:0; int n=0; while(s[n])n++;
  if(!fonts[k])fonts[k]=CreateFontW(size,0,0,0,800,0,0,0,1,0,0,4,0,L"Segoe UI");
  SelectObject(dc,fonts[k]); SetTextAlign(dc,6); SetBkMode(dc,1);
  SetTextColor(dc,0); TextOutW(dc,x+2,y+2,s,n);
  SetTextColor(dc,((c&255)<<16)|(c&0xff00)|(c>>16)); TextOutW(dc,x,y,s,n);
}
static void burst(int x,int y,u32 c){
  int made=0; for(int i=0;i<96&&made<18;i++)if(!pt[i].life){pt[i].x=x;pt[i].y=y;pt[i].vx=rnd(15)-7;pt[i].vy=rnd(15)-10;pt[i].life=20+rnd(15);pt[i].c=c;made++;}
}
static void newround(void){
  for(int i=0;i<2;i++){F*p=&f[i];p->x=i?680:280;p->y=FLOOR;p->vy=p->act=p->t=p->stun=0;p->dir=i?-1:1;p->hp=100;}
  rnd_t=90; clock_f=60*60; state=1;
}
static void newmatch(void){mode=sel;for(int i=0;i<2;i++)f[i].wins=f[i].energy=0;newround();}
/* tuslar: 1 sol 2 sag 4 zipla 8 savun 16 yumruk 32 tekme 64 ozel */
static int down(int vk){return GetForegroundWindow()&&(GetAsyncKeyState(vk)&0x8000);}
static int readkeys(int i){
  static const int k[2][7]={{'A','D','W','S','F','G','H'},{37,39,38,40,'J','K','L'}};
  int m=0;for(int b=0;b<7;b++)if(down(k[i][b]))m|=1<<b;return m;
}
static int ai(void){
  F*me=&f[1],*o=&f[0];int d=me->x-o->x,ad=d<0?-d:d,toward=d>0?1:2;
  if(o->act&&ad<130&&rnd(100)<6)me->hit=20;
  if(me->hit>0){me->hit--;return 8;}
  if(me->energy>=100&&ad<200&&rnd(20)==0)return 64;
  if(ad>95)return toward|(rnd(120)==0?4:0);
  int r=rnd(100);return r<5?16:r<8?32:r<9?3^toward:0;
}
static void update(int i,int in){
  F*p=&f[i],*o=&f[1-i];int pressed=in&~p->keys;p->keys=in;
  if(p->y<FLOOR||p->vy<0){p->y+=p->vy;p->vy+=1;if(p->y>=FLOOR){p->y=FLOOR;p->vy=0;}}
  if(p->stun){p->stun--;p->act=0;return;}
  p->dir=o->x>p->x?1:-1;
  if(p->act>1){
    int dur=p->act==2?18:p->act==3?30:42, at=p->act==2?7:p->act==3?14:18;
    if(++p->t==at){
      int reach=p->act==2?90:p->act==3?115:190,dmg=p->act==2?6:p->act==3?11:28;
      int d=(o->x-p->x)*p->dir;
      if(d>0&&d<reach&&o->y>p->y-90){
        int blk=o->act==1; if(blk)dmg=p->act==4?8:1;
        o->hp-=dmg;if(o->hp<0)o->hp=0;
        o->stun=blk?6:p->act==4?30:14;o->x+=p->dir*(blk?12:p->act==4?80:28);
        p->energy+=blk?5:14;o->energy+=8;
        burst(o->x,o->y-90,blk?0x88ccff:0xffdd33);shake=blk?4:p->act==4?24:10;play(blk?1:0);
      }
    }
    if(p->t>=dur)p->act=0;
  } else {
    p->act=0;
    if((pressed&64)&&p->energy>=100){p->act=4;p->t=0;p->energy=0;play(2);}
    else if(pressed&16){p->act=2;p->t=0;}
    else if(pressed&32){p->act=3;p->t=0;}
    else if((in&8)&&p->y==FLOOR)p->act=1;
    if(!p->act){
      p->x+=((in&2)?5:0)-((in&1)?5:0);
      if((pressed&4)&&p->y==FLOOR){p->vy=-19;p->y--;}
    }
  }
  if(p->energy>100)p->energy=100;
}
static void fighter(F*p){
  int x=p->x,y=p->y,d=p->dir,walk=(p->keys&3)&&!p->act?((frame/5&1)?14:-14):0;
  u32 c=p->stun&&(frame&2)?0xffffff:p->col;
  box(x-35,FLOOR+4,70,8,0x15101c);
  int hx=x-(p->stun?14*d:0),hy=y-145;
  if(p->act==4)for(int r=0;r<3;r++)box(x-40+rnd(80),y-160+rnd(150),8,8,0xffffaa);
  line(x,y-60,x-22-walk,y,13,c);
  if(p->act==3&&p->t>9&&p->t<22)line(x,y-60,x+95*d,y-80,15,c);else line(x,y-60,x+22+walk,y,13,c);
  line(hx,hy+20,x,y-60,20,c);
  box(hx-18,hy-22,36,36,c);box(hx-18,hy-14,36,7,0x222233);box(hx+6*d-4,hy-4,8,7,0xffffff);
  int sh=y-112;
  if(p->act==1){line(x,sh,x+30*d,sh-4,11,c);line(x+30*d,sh-4,x+28*d,sh-40,11,c);box(x+44*d-4,y-160,8,130,0x88ccff);}
  else{
    int ext=p->act==2&&p->t>4&&p->t<13?85:p->act==4&&p->t>12&&p->t<30?130:34;
    line(x,sh,x+ext*d,sh+(ext>34?0:18),11,c);line(x,sh,x+18*d,sh+30,11,c);
    box(x+ext*d-10,sh+(ext>34?0:18)-10,p->act==4?30:20,p->act==4?30:20,p->act==4?0xffee55:c);
  }
}
static void scene(void){
  for(int y=0;y<H;y++){u32 c=y<FLOOR?((30+y/8)<<16)|((20+y/14)<<8)|(55+y/7):0x3a2f2a;for(int x=0;x<W;x++)px[y*W+x]=c;}
  for(int i=0;i<8;i++){box(i*130-10,250+(i%3)*30,100,FLOOR-250-(i%3)*30,0x2a2140);box(i*130+20,280+(i%3)*30,12,16,0xffcc66);}
  for(int i=0;i<5;i++){box(30+i*220,390,60,60,0x7a5230);line(34+i*220,394,86+i*220,446,6,0x5a3a20);}
  box(0,FLOOR,W,6,0x80664d);
}
static void hud(void){
  for(int i=0;i<2;i++){F*p=&f[i];int x=i?540:40,w=380;
    box(x-3,37,w+6,32,0x000000);box(x,40,w,26,0x552222);
    int hw=p->hp*w/100;box(i?x:x+w-hw,40,hw,26,p->hp>30?0x44dd66:0xee4433);
    int ew=p->energy*200/100;box(i?x+w-200:x,74,200,10,0x222233);box(i?x+w-ew:x,74,ew,10,p->energy==100&&(frame&8)?0xffffff:0xffcc22);
    for(int k=0;k<2;k++)box(i?x+k*24:x+w-18-k*24,92,18,18,k<p->wins?0xffdd33:0x443355);
  }
  wchar_t t[3]={L'0'+clock_f/600,L'0'+clock_f/60%10,0};text(480,34,40,0xffffff,t);
  text(120,92,22,f[0].col,L"KIZIL");text(840,92,22,f[1].col,mode?L"MAVİ":L"MAVİ (BOT)");
}
__attribute__((force_align_arg_pointer)) void start(void){
  void *inst=GetModuleHandleA(0);
  struct{u32 style;void*proc;int a,b;void*inst,*icon,*cur,*bg;const char*menu,*name;}wc={0};
  wc.proc=(void*)Iu[Iu_DefWindowProcA];wc.inst=inst;wc.cur=LoadCursorA(0,(void*)32512);wc.name="DD";
  SetProcessDPIAware();RegisterClassA(&wc);
  void *win=CreateWindowExA(0,"DD","Depo Dovusu",0x10cf0000,80,60,W+16,H+39,0,0,inst,0);
  struct{u32 size;int w,h;short planes,bits;u32 z[6];}bi={40,W,-H,1,32,{0}};
  dc=CreateCompatibleDC(0);SelectObject(dc,CreateDIBSection(dc,&bi,0,&px,0,0));
  mksound(0,0,1);mksound(1,4,0);mksound(2,12,0);timeBeginPeriod(1);
  f[0].col=0xff5566;f[1].col=0x44aaff;
  u32 next=timeGetTime();int old=0,paused=0;
  while(IsWindow(win)){
    char msg[64];while(PeekMessageA(msg,0,0,0,1)){TranslateMessage(msg);DispatchMessageA(msg);}
    if((int)(timeGetTime()-next)<0){Sleep(1);continue;}
    next+=16;if((int)(timeGetTime()-next)>100)next=timeGetTime();
    int m=down(13)|down('P')<<1|down(27)<<2|(down('W')||down(38))<<3|(down('S')||down(40))<<4;
    int hit=m&~old;old=m;
    if(state&&(hit&2))paused=!paused;
    if(state&&(hit&4)){state=0;paused=0;}else if(!state&&(hit&4))break;
    if(!paused){frame++;if(shake)shake--;}
    if(state==0){ if(hit&24)sel=!sel; if(hit&1)newmatch(); }
    else if(state==1&&!paused){
      if(rnd_t)rnd_t--;else{
        update(0,readkeys(0));update(1,mode?readkeys(1):ai());clock_f--;
        int gap=f[1].x-f[0].x,ag=gap<0?-gap:gap;
        if(ag<55&&f[0].y>FLOOR-80&&f[1].y>FLOOR-80){int s=gap>=0?1:-1,push=(55-ag)/2+1;f[0].x-=s*push;f[1].x+=s*push;}
        for(int i=0;i<2;i++){if(f[i].x<35)f[i].x=35;if(f[i].x>W-35)f[i].x=W-35;}
        if(!f[0].hp||!f[1].hp||clock_f<=0){
          winner=f[0].hp==f[1].hp?2:f[0].hp>f[1].hp?0:1;
          if(winner<2)f[winner].wins++;
          state=(winner<2&&f[winner].wins==2)?3:2;rnd_t=120;play(2);
        }
      }
    } else if(state==2&&!paused){if(!--rnd_t)newround();}
    else if(state==3&&(hit&1))newmatch();
    scene();if(state){fighter(&f[0]);fighter(&f[1]);}
    if(!paused)for(int i=0;i<96;i++)if(pt[i].life){pt[i].life--;pt[i].x+=pt[i].vx;pt[i].y+=pt[i].vy++;}
    for(int i=0;i<96;i++)if(pt[i].life)box(pt[i].x,pt[i].y,6,6,pt[i].c);
    if(!state){
      text(480,70,72,0xffdd33,L"DEPO DÖVÜŞÜ");
      text(480,190,36,sel?0x888899:0xffffff,sel?L"1 OYUNCU (bota karşı)":L"► 1 OYUNCU (bota karşı)");
      text(480,240,36,sel?0xffffff:0x888899,sel?L"► 2 OYUNCU":L"2 OYUNCU");
      text(480,310,22,0xff8899,L"Oyuncu 1:  A/D yürü · W zıpla · S savun · F yumruk · G tekme · H özel");
      text(480,344,22,0x88ccff,L"Oyuncu 2:  ←/→ yürü · ↑ zıpla · ↓ savun · J yumruk · K tekme · L özel");
      text(480,492,22,0xffffff,L"ENTER başla · P duraklat · ESC menü / çıkış");
    } else {
      hud();
      if(state==1&&rnd_t)text(480,180,72,0xffffff,rnd_t>35?L"HAZIR?":L"DÖVÜŞ!");
      if(state>1)text(480,160,72,0xffdd33,winner==2?L"BERABERE":winner?L"MAVİ KAZANDI":L"KIZIL KAZANDI");
      if(state==3)text(480,260,36,0xffffff,L"ENTER: rövanş   ESC: menü");
      if(paused)text(480,240,72,0xffffff,L"DURAKLATILDI");
    }
    void *wd=GetDC(win);int r[4];GetClientRect(win,r);
    StretchBlt(wd,0,0,r[2],r[3],dc,0,0,W,H,0xcc0020);ReleaseDC(win,wd);
  }
  ExitProcess(0);
}
