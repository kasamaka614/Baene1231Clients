import struct,subprocess as sp
D={"kernel32":"GetModuleHandleA Sleep ExitProcess",
"user32":"LoadCursorA SetProcessDPIAware RegisterClassA CreateWindowExA DefWindowProcA IsWindow PeekMessageA TranslateMessage DispatchMessageA GetAsyncKeyState GetForegroundWindow GetDC ReleaseDC GetClientRect",
"gdi32":"CreateCompatibleDC CreateDIBSection SelectObject CreateFontW SetTextAlign SetBkMode SetTextColor TextOutW StretchBlt",
"winmm":"PlaySoundA timeBeginPeriod timeGetTime"}
h="#include <stddef.h>\n"
for d,n in D.items():
    p="I"+d[0]; n=n.split()
    h+="enum{%s};\nvoid *%s[%d]={(void*)1};\n"%(",".join(f"{p}_{x}" for x in n),p,len(n)+1)
    for x in n:
        ret="int" if x in("IsWindow","PeekMessageA") else "short" if x=="GetAsyncKeyState" else "unsigned" if x=="timeGetTime" else "void*"
        h+=f"#define {x}(...) (({ret}(*)()){p}[{p}_{x}])(__VA_ARGS__)\n"
open("imports.h","w").write(h)
run=lambda c:sp.check_output(c.split(),text=True)
run("gcc -Os -mabi=ms -ffreestanding -fno-builtin -fno-tree-loop-distribute-patterns -fshort-wchar -fpie -fno-stack-protector -fno-stack-clash-protection -fcf-protection=none -fno-asynchronous-unwind-tables -mno-red-zone -w -c game.c -o game.o")
open("l.ld","w").write("SECTIONS{. = 0x140001000; .t : {*(.text*) *(.rodata*) *(.data*) *(.bss*) *(COMMON)} __end = .; /DISCARD/ : {*(.note*) *(.comment) *(.eh_frame)}}")
run("ld -T l.ld -e start -static game.o -o game.elf")
sym={l.split()[2]:int(l.split()[0],16) for l in run("nm game.elf").splitlines()}
run("objcopy -O binary game.elf game.bin")
img=bytearray(open("game.bin","rb").read()); img+=bytes((sym["__end"]-0x140001000+15&~15)-len(img))
rva=lambda:0x1000+len(img)
desc=[]
for d,n in D.items():
    th=[]
    for x in n.split():
        th.append(rva()); img+=bytes(2)+x.encode()+b"\0"; img+=bytes(len(img)%2)
    name=rva(); img+=(d+".dll").encode()+b"\0"; img+=bytes(-len(img)%8)
    ilt=rva(); t=struct.pack(f"<{len(th)+1}Q",*th,0); img+=t
    iat=sym["I"+d[0]]-0x140000000; img[iat-0x1000:iat-0x1000+len(t)]=t
    desc.append(struct.pack("<5I",ilt,0,0,name,iat))
imp=rva(); img+=b"".join(desc)+bytes(20); vs=len(img); img+=bytes(-len(img)%512)
dirs=[(0,0)]*16; dirs[1]=(imp,20*len(desc)+20)
opt=struct.pack("<HBBIIIIIQIIHHHHHHIIIIHHQQQQII",0x20b,2,0,len(img),0,0,sym["start"]-0x140000000,0x1000,0x140000000,0x1000,512,6,0,0,0,6,0,0,0x1000+(vs+4095&~4095),512,0,2,0x100,1<<20,4096,1<<20,4096,0,16)+b"".join(struct.pack("<II",*d) for d in dirs)
hdr=b"MZ"+bytes(58)+struct.pack("<I",64)+b"PE\0\0"+struct.pack("<HHIIIHH",0x8664,1,0,0,0,len(opt),0x23)+opt+struct.pack("<8sIIIIIIHHI",b".game",vs,0x1000,len(img),512,0,0,0,0,0xE00000E0)
open("DepoDovusu.exe","wb").write(hdr+bytes(512-len(hdr))+img)
