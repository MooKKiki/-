# HCNA eNSP 实验手册 · 命令回显提取

> 来源：《HCNA eNSP 实验手册 v0.6.1 完整版》（464 页）
> 用途：作为外部知识文档，用于 RAG 检索命令执行回显（output 字段），辅助大模型生成贴近真实设备的回显。
> 说明：内容按 PDF 原文的等宽字体排版识别提取；原文中的“……”表示手册本身省略了部分输出。

共提取 630 条「命令 + 回显」，原文重复 24 条已去重。

| 章节 | 小节数 | 回显条数 |
| --- | --- | --- |
| 第一章 eNSP 及VRP 基础操作 | 5 | 45 |
| 第二章 交换机基础配置 | 2 | 17 |
| 第三章 VLAN | 5 | 43 |
| 第四章 生成树 | 4 | 86 |
| 第五章 其他交换技术 | 3 | 30 |
| 第六章 静态路由 | 2 | 38 |
| 第七章 RIP | 10 | 133 |
| 第八章 OSPF | 9 | 63 |
| 第九章 VRRP | 3 | 29 |
| 第十章 基础过滤工具 | 3 | 29 |
| 第十一章 广域网 | 4 | 44 |
| 第十二章 DHCP | 3 | 13 |
| 第十三章 IPv6 | 3 | 28 |
| 第十四章 其他特性 | 3 | 32 |

## 第一章 eNSP 及VRP 基础操作

### 1.2 熟悉VRP 基本操作

#### 1． 命令视图切换

**命令**（Huawei，PDF 第 21 页）

```text
<Huawei>display version
```

**回显**

```text
Huawei Versatile Routing Platform Software
VRP (R) software, Version 5.130 (AR2200 V200R001C01SPC300)
Copyright (C) 2011 HUAWEI TECH CO., LTD
Huawei AR2220 Router uptime is 0 week, 0 day, 0 hour, 2 minutes
BKP 0 version information:
……output omit……
```

**命令**（Huawei，PDF 第 21 页）

```text
<Huawei>system-view
```

**回显**

```text
Enter system view, return user view with Ctrl+Z.
```

**命令**（Huawei，PDF 第 22 页）

```text
<Huawei>system-view
```

**回显**

```text
Enter system view, return user view with Ctrl+Z
```

#### 2． 命令行帮助

**命令**（Huawei，PDF 第 22 页）

```text
[Huawei]?
```

**回显**

```text
System view commands:
  aaa                          <Group> aaa command group
  aaa-authen-bypass            Set remote authentication bypass
  aaa-author-bypass            Set remote authorization bypass
  aaa-author-cmd-bypass       Set remote command authorization bypass
  access-user                   User access
  acl                            Specify ACL configuration information
  alarm                          Alarm
……
```

**命令**（Huawei，PDF 第 22 页）

```text
[Huawei]interface ?
```

**回显**

```text
  Bridge-if           Bridge-if interfac。
  Cellular            Cellular interface
  Dialer              Dialer interface
  Eth-Trunk          Ethernet-Trunk interface
  GigabitEthernet   GigabitEthernet interface
……
```

**命令**（Huawei，PDF 第 23 页）

```text
[Huawei]rou? route                   Routing Module route-policy           Route-policy
```

**回显**

```text
  route-policy-change  Specify route policy change parameter
  router                  Configure router information
```

#### 6． 设置标题信息

**命令**（R1，PDF 第 24 页）

```text
<R1>quit
```

**回显**

```text

  Configuration console exit, please retry to log on
Password:
Welcome to Huawei certification lab
```

#### 7． 查看路由器基本信息

**命令**（R1，PDF 第 24 页）

```text
<R1>display version
```

**回显**

```text
Huawei Versatile Routing Platform Software
VRP (R) software, Version 5.130 (AR2200 V200R003C00)
Copyright (C) 2011-2012 HUAWEI TECH CO., LTD
Huawei AR2220 Router uptime is 0 week, 0 day, 0 hour, 17 minutes
BKP 0 version information:
……
```

**命令**（R1，PDF 第 25 页）

```text
[R1]display interface GigabitEthernet 0/0/0
```

**回显**

```text
GigabitEthernet0/0/0 current state : DOWN
Line protocol current state : DOWN
Description:HUAWEI, AR Series, GigabitEthernet0/0/0 Interface
Route Port,The Maximum Transmit Unit is 1500
Internet Address is 10.1.1.1/24
IP Sending Frames' Format is PKTFMT_ETHNT_2, Hardware address is 00e0-fc03-3a27
……
```

### 1.3 熟悉常用的IP 相关命令

#### 1. 基本配置

**命令**（R1，PDF 第 28 页）

```text
<R1>save
```

**回显**

```text
  The current configuration will be written to the device.
  Are you sure to continue? (y/n)[n]:y
  It will take several minutes to save configuration file, please wait........
  Configuration file had been saved successfully
  Note: The configuration file will take effect after being activated
```

#### 2. 配置路由器接口IP 地址

**命令**（R1-GigabitEthernet0/0/0，PDF 第 28 页）

```text
[R1-GigabitEthernet0/0/0]display ip interface brief
```

**回显**

```text
*down: administratively down
^down: standby
(l): loopback
(s): spoofing


The number of interface that is UP in Physical is 3
The number of interface that is DOWN in Physical is 1
The number of interface that is UP in Protocol is 2
The number of interface that is DOWN in Protocol is 2
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              10.0.1.254/24        up         up
GigabitEthernet0/0/1              unassigned            up         down
GigabitEthernet0/0/2              unassigned            down       down
NULL0                                unassigned            up         up(s)
```

**命令**（Huawei，PDF 第 29 页）

```text
[Huawei]inter?
```

**回显**

```text
  interface  Specify the interface configuration view
```

**命令**（R1，PDF 第 29 页）

```text
<R1>display ip interface brief
```

**回显**

```text
*down: administratively down
^down: standby
(l): loopback
(s): spoofing
The number of interface that is UP in Physical is 3
The number of interface that is DOWN in Physical is 1
The number of interface that is UP in Protocol is 3
The number of interface that is DOWN in Protocol is 1
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              10.0.1.254/24        up         up
GigabitEthernet0/0/1              10.0.2.254/24        up         up
GigabitEthernet0/0/2              unassigned           down       down
NULL0                                unassigned           up         up(s)
```

#### 3. 查看路由器配置信息

**命令**（R1，PDF 第 30 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.1.0/24          Direct  0    0           D   10.0.1.254  GigabitEthernet0/0/0
10.0.1.254/32        Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
10.0.1.255/32        Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
10.0.2.0/24          Direct  0    0           D   10.0.2.254  GigabitEthernet0/0/1
10.0.2.254/32        Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
10.0.2.255/32        Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
127.0.0.0/8          Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32         Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32  Direct  0    0           D   127.0.0.1       InLoopBack0
255.255.255.255/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R1，PDF 第 30 页）

```text
<R1>ping 10.0.1.1
```

**回显**

```text
  PING 10.0.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.0.1.1: bytes=56 Sequence=1 ttl=128 time=200 ms
    Reply from 10.0.1.1: bytes=56 Sequence=2 ttl=128 time=70 ms
    Reply from 10.0.1.1: bytes=56 Sequence=3 ttl=128 time=40 ms
    Reply from 10.0.1.1: bytes=56 Sequence=4 ttl=128 time=1 ms
    Reply from 10.0.1.1: bytes=56 Sequence=5 ttl=128 time=10 ms
  --- 10.0.1.1 ping statistics ---


    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 1/64/200 ms
```

**命令**（R1，PDF 第 31 页）

```text
<R1>ping 10.0.1.1
```

**回显**

```text
  PING 10.0.1.1: 56  data bytes, press CTRL_C to break
    Request time out
    Request time out
    Request time out
    Request time out
    Request time out
  --- 10.0.1.1 ping statistics ---
    5 packet(s) transmitted
    0 packet(s) received
100.00% packet loss
```

**命令**（PC，PDF 第 32 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=127 time=47 ms
From 10.0.2.1: bytes=32 seq=2 ttl=127 time=47 ms
From 10.0.2.1: bytes=32 seq=3 ttl=127 time=47 ms
From 10.0.2.1: bytes=32 seq=4 ttl=127 time=62 ms
From 10.0.2.1: bytes=32 seq=5 ttl=127 time=32 ms
--- 10.0.2.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 32/47/62 ms
```

### 1.4 配置通过Telnet 登录系统

#### 1． 基本配置

**命令**（R2，PDF 第 37 页）

```text
R2>ping 10.1.1.254
```

**回显**

```text
Ping 10.1.1.254: 32 data bytes, Press Ctrl_C to break
From 10.1.1.254: bytes=32 seq=1 ttl=255 time=47 ms
From 10.1.1.254: bytes=32 seq=2 ttl=255 time=32 ms
From 10.1.1.254: bytes=32 seq=3 ttl=255 time=47 ms
From 10.1.1.254: bytes=32 seq=4 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=5 ttl=255 time=31 ms
--- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/68/120 ms
```

#### 2． 配置Telnet 的密码验证

**命令**（R1-ui-vty0-4，PDF 第 37 页）

```text
[R1-ui-vty0-4]authentication-mode password
```

**回显**

```text
Please configure the login password (maximum length 16):huawei
```

**命令**（PC-1，PDF 第 37 页）

```text
<PC-1>telnet 10.1.1.254
```

**回显**

```text
Trying 10.1.1.254 ...
Press CTRL+K to abor
Connected to 10.1.1.254 ...
Login authentication
Password:
Info: The max number of VTY users is 10, and the number
      of current VTY users on line is 1.
      The current login time is 2013-06-25 13:56:34.
```

**命令**（R3，PDF 第 38 页）

```text
<R3>telnet 10.1.1.254
```

**回显**

```text
Trying 10.1.1.254 ...
Press CTRL+K to abort
Connected to 10.1.1.254 ...
Login authentication
Password:
Info: The max number of VTY users is 10, and the number
      of current VTY users on line is 1.
      The current login time is 2013-06-25 19:08:01.
```

**命令**（R1，PDF 第 38 页）

```text
[R1]display users
```

**回显**

```text
  User-Intf    Delay    Type   Network Address     AuthenStatus    AuthorcmdFlag
+ 0   CON 0   00:00:00        no        Username : Unspecified
  34  VTY 0   00:01:26  TEL    10.1.1.2                  pass           no        U
sername : Unspecified
  35  VTY 1   00:00:30  TEL    10.1.1.1                  pass           no        U
sername : Unspecified
```

#### 3． 配置Telnet 区分不同用户的权限

**命令**（R2，PDF 第 38 页）

```text
<R2>telnet 10.1.1.254
```

**回显**

```text
Trying 10.1.1.254 ...
Press CTRL+K to abort
Connected to 10.1.1.254 ...
Login authentication
Password:
```

**命令**（R1，PDF 第 39 页）

```text
<R1>system-view
```

**回显**

```text
    ^
Error: Unrecognized command found at '^' position.
```

**命令**（R3，PDF 第 39 页）

```text
<R3>telnet 10.1.1.254
```

**回显**

```text
Trying 10.1.1.254 ...
Press CTRL+K to abort
Connected to 10.1.1.254 ...
Login authentication
Username:admin
Password:
Info: The max number of VTY users is 10, and the number
      of current VTY users on line is 1.
      The current login time is 2013-06-24 12:28:38.
```

**命令**（R1，PDF 第 39 页）

```text
<R1>system-view
```

**回显**

```text
Enter system view, return user view with Ctrl+Z.
```

### 1.5 配置通过STelnet 登录系统

#### 1． 基本配置

**命令**（R2，PDF 第 41 页）

```text
[R2]ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=64 time=30 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=64 time=30 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=64 time=30 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=64 time=10 ms
    Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=64 time=20 ms
  --- 10.1.1.1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 10/24/30 ms
```

#### 2． 配置SSH Server

**命令**（R2，PDF 第 42 页）

```text
[R2]rsa local-key-pair create
```

**回显**

```text
The key name will be: R2_Host
The range of public key size is (512 ~ 2048).
NOTES: If the key modulus is greater than 512,
       it will take a few minutes.
Input the bits in the modulus[default = 512]:
Generating keys...
....................++++++++++++
.................++++++++++++
.++++++++
.................++++++++
```

**命令**（R2，PDF 第 42 页）

```text
[R2]display rsa local-key-pair public
```

**回显**

```text
=====================================================
Time of Key pair created: 2013-06-24 12:33:22-05:13
Key name: R2_Host
Key type: RSA encryption Key
=====================================================
Key code:
3047
  0240
    B7C2165E 055CE5B2 ACB91781 18996572 05AF6068
    F6B71A08 729D0494 84AD336D EAB8727C 2A8D4FB9
    DC0E2AE8 FAD182F6 37BF685B 7D730889 173FA1CE
    9621BF67
  0203
    010001
=====================================================
Time of Key pair created: 2013-06-24 12:33:27-05:13
Key name: Server
Key type: RSA encryption Key
=====================================================
Key code:
3067
  0260
    CEFA28DF E88B986F 8785B54E 035C0C4D 4671B975
    C71871E3 6F069F1C C1D7ACA2 DE279ED9 368EC812
    33E162D8 D03776C1 7757F05D A6D5F12E C5BBD88A
    40EDD70F 071E2E99 B5D7330C 26E3D393 BDDB3B98


    14E3086C 292F697D A973DC38 63C3570D
  0203
010001
```

**命令**（R2-aaa，PDF 第 43 页）

```text
[R2-aaa]local-user huawei1 password cipher huawei1
```

**回显**

```text
Info: Add a new user.
```

**命令**（R2，PDF 第 43 页）

```text
[R2]stelnet server enable
```

**回显**

```text
Info: Succeeded in starting the Stelnet server.
```

**命令**（R2，PDF 第 43 页）

```text
[R2]display ssh user-information huawei1
```

**回显**

```text
 ----------------------------------------------------------------------------
 Username         Auth-type          User-public-key-name
 ----------------------------------------------------------------------------
 huawei1          password           null


 ----------------------------------------------------------------------------
```

**命令**（R2，PDF 第 44 页）

```text
[R2]display ssh server status
```

**回显**

```text
 SSH version                             :1.99
 SSH connection timeout                :60 seconds
 SSH server key generating interval  :0 hours
 SSH Authentication retries            :3 times
 SFTP Server                              :Disable
 Stelnet server                          :Enable
```

#### 3． 配置SSH Client

**命令**（R2，PDF 第 45 页）

```text
[R2]display ssh server session
```

**回显**

```text
 --------------------------------------------------------------------
 Conn   Ver   Encry     State  Auth-type        Username
 --------------------------------------------------------------------
 VTY 0  2.0   AES       run    password         huawei1
 --------------------------------------------------------------------
```

#### 4． 配置SFTP Server 与Client

**命令**（R2，PDF 第 46 页）

```text
[R2]display ssh server status
```

**回显**

```text
 SSH version                         :1.99
 SSH connection timeout              :60 seconds
 SSH server key generating interval  :0 hours
 SSH Authentication retries          :3 times
 SFTP Server                         :Enable
 Stelnet server                      :Enable
```

**命令**（R1，PDF 第 46 页）

```text
[R1]sftp 10.1.1.2
```

**回显**

```text
Please input the username:huawei2
Trying 10.1.1.2 ...
Press CTRL+K to abort
Enter password:
```

**命令**（R2，PDF 第 46 页）

```text
[R2]display ssh server session
```

**回显**

```text
 --------------------------------------------------------------------
 Conn   Ver   Encry     State  Auth-type        Username
 --------------------------------------------------------------------
 VTY 0  2.0   AES       run    password         huawei2
 --------------------------------------------------------------------
```

### 1.6 配置通过FTP 进行文件操作

#### 1． 基本配置

**命令**（R1，PDF 第 48 页）

```text
<R1>ping 10.0.1.1
```

**回显**

```text
PING 10.0.1.1: 56  data bytes, press CTRL_C to break
Reply from 10.0.1.1: bytes=56 Sequence=1 ttl=255 time=40 ms
Reply from 10.0.1.1: bytes=56 Sequence=2 ttl=255 time=10 ms
Reply from 10.0.1.1: bytes=56 Sequence=3 ttl=255 time=10 ms
Reply from 10.0.1.1: bytes=56 Sequence=4 ttl=255 time=1 ms
Reply from 10.0.1.1: bytes=56 Sequence=5 ttl=255 time=20 ms
--- 10.0.1.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received


0.00% packet loss
round-trip min/avg/max = 1/16/40 ms
```

#### 2． 配置路由器为FTP Client

**命令**（R1，PDF 第 49 页）

```text
<R1>ftp 10.0.2.1
```

**回显**

```text


Trying 10.0.2.1 ...
Press CTRL+K to abort
Connected to 10.0.2.1.
220 FtpServerTry FtpD for free
User(10.0.2.1:(none)):10.0.2.1
331 Password required for 10.0.2.1 .
Enter password:
230 User 10.0.2.1 logged in , proceed
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]ls
```

**回显**

```text
200 Port command okay.
150 Opening ASCII NO-PRINT mode data connection for ls -l.
Config
226 Transfer finished successfully. Data connection closed.
FTP: 12 byte(s) received in 0.180 second(s) 66.66byte(s)/sec.
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]cd Config
```

**回显**

```text
250 "/config" is current directory.
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]dir
```

**回显**

```text
200 Port command okay.
150 Opening ASCII NO-PRINT mode data connection for ls -l.
drwxrwxrwx  1 10.0.2.1  nogroup             3 Aug 21  2013 test.txt
226 Transfer finished successfully. Data connection closed.
FTP: 66 byte(s) received in 0.050 second(s) 1.32Kbyte(s)/sec.
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]get test.txt
```

**回显**

```text
200 Port command okay.
150 Sending test.txt (3 bytes). Mode STREAM Type BINARY
226 Transfer finished successfully. Data connection closed.
FTP: 3 byte(s) received in 17.450 second(s) .17byte(s)/sec
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]put test.txt new.txt
```

**回显**

```text
200 Port command okay.


150 Opening BINARY data connection for new.txt
226 Transfer finished successfully. Data connection closed.
FTP: 3 byte(s) sent in 0.070 second(s) 42.85byte(s)/sec.
```

#### 3． 配置路由器为FTP Server

**命令**（R1，PDF 第 52 页）

```text
[R1]dir
```

**回显**

```text
Directory of flash:/
  Idx  Attr     Size(Byte)  Date        Time(LMT)  FileName
……
    3  -rw-              0  Sep 09 2013 03:32:58   test-user.txt
    4  -rw-              0  Sep 09 2013 03:25:47   test.txt
980,052 KB total (700,320 KB free)
```

## 第二章 交换机基础配置

### 2.1 交换机基础配置

#### 1. 基本配置

**命令**（PC，PDF 第 54 页）

```text
PC>ping 10.1.1.2
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=62 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time=63 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 time=31 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=47 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=78 ms
--- 10.1.1.2 ping statistics ---


  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/56/78 ms
```

### 2.2 理解ARP 及Proxy ARP

#### 1. 基本配置

**命令**（PC，PDF 第 58 页）

```text
PC>arp -a
```

**回显**

```text
Internet Address    Physical Address    Type
```

**命令**（R1，PDF 第 59 页）

```text
[R1]display arp all
```

**回显**

```text
IP ADDRESS      MAC ADDRESS     EXPIRE(M) TYPE        INTERFACE   VPN-INSTANCE
VLAN/CEVLAN PVC
---------------------------------------------------------------------------
10.1.1.254      5489-985c-8442            I -         GE0/0/1
10.1.2.254      5489-985c-8542            I -         GE0/0/2
----------------------------------------------------------------------------
Total:2         Dynamic:0       Static:0     Interface:2
```

**命令**（PC，PDF 第 59 页）

```text
PC>ping 10.1.1.254
```

**回显**

```text
Ping 10.1.1.254: 32 data bytes, Press Ctrl_C to break
From 10.1.1.254: bytes=32 seq=1 ttl=255 time=47 ms
From 10.1.1.254: bytes=32 seq=2 ttl=255 time=47 ms
From 10.1.1.254: bytes=32 seq=3 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=4 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=5 ttl=255 time=15 ms
--- 10.1.1.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/34/47 ms
```

**命令**（PC，PDF 第 59 页）

```text
PC>ping 10.1.1.2
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=16 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time<1 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 time=16 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=16 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=16 ms
--- 10.1.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/12/16 ms
```

**命令**（PC，PDF 第 59 页）

```text
PC>ping 10.1.2.254
```

**回显**

```text
Ping 10.1.2.254: 32 data bytes, Press Ctrl_C to break


From 10.1.2.254: bytes=32 seq=1 ttl=255 time=47 ms
From 10.1.2.254: bytes=32 seq=2 ttl=255 time=46 ms
From 10.1.2.254: bytes=32 seq=3 ttl=255 time=31 ms
From 10.1.2.254: bytes=32 seq=4 ttl=255 time=16 ms
From 10.1.2.254: bytes=32 seq=5 ttl=255 time=15 ms
--- 10.1.2.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/31/47 ms
```

**命令**（PC，PDF 第 60 页）

```text
PC>arp -a
```

**回显**

```text
Internet Address    Physical Address    Type
10.1.1.254          54-89-98-5C-84-42   dynamic
```

**命令**（R1，PDF 第 60 页）

```text
<R1>display arp all
```

**回显**

```text
IP ADDRESS      MAC ADDRESS     EXPIRE(M) TYPE        INTERFACE   VPN-INSTANCE


VLAN/CEVLAN PVC
----------------------------------------------------------------------------
10.1.1.254      5489-985c-8442            I -         GE0/0/1
10.1.1.1        5489-98cf-1852  20        D-0         GE0/0/1
10.1.2.254      5489-985c-8542            I -         GE0/0/2
----------------------------------------------------------------------------
Total:3          Dynamic:1       Static:0     Interface:2
```

#### 2. 配置静态ARP

**命令**（R1，PDF 第 61 页）

```text
[R1]display arp all
```

**回显**

```text
IP ADDRESS      MAC ADDRESS     EXPIRE(M) TYPE        INTERFACE   VPN-INSTANCE
VLAN/CEVLAN PVC
---------------------------------------------------------------------------
10.1.1.254      5489-985c-8442            I -         GE0/0/1
10.1.2.254      5489-985c-8542            I -         GE0/0/2
10.1.1.1        1111-1111-1111            S--
---------------------------------------------------------------------------
Total:3         Dynamic:0       Static:1     Interface:2
```

**命令**（R1，PDF 第 61 页）

```text
[R1]ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Request time out


    Request time out
    Request time out
    Request time out
    Request time out
……
```

**命令**（PC，PDF 第 62 页）

```text
PC>ping 10.1.1.254
```

**回显**

```text
Ping 10.1.1.254: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

**命令**（R1，PDF 第 62 页）

```text
[R1]display arp all
```

**回显**

```text
IP ADDRESS      MAC ADDRESS     EXPIRE(M) TYPE        INTERFACE   VPN-INSTANCE
VLAN/CEVLAN PVC
----------------------------------------------------------------------------
10.1.1.254      5489-985c-8442            I -         GE0/0/1
10.1.2.254      5489-985c-8542            I -         GE0/0/2
10.1.1.1        5489-98cf-1852            S--
10.1.1.2        5489-98cf-4f63            S--


10.1.2.3        5489-98cf-5404            S--
----------------------------------------------------------------------------
Total:5         Dynamic:0       Static:3     Interface:2
```

**命令**（PC，PDF 第 63 页）

```text
PC>ping 10.1.1.254
```

**回显**

```text
Ping 10.1.1.254: 32 data bytes, Press Ctrl_C to break
From 10.1.1.254: bytes=32 seq=1 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=2 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=3 ttl=255 time=31 ms
From 10.1.1.254: bytes=32 seq=4 ttl=255 time=16 ms
From 10.1.1.254: bytes=32 seq=5 ttl=255 time=16 ms
--- 10.1.1.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/25/31 ms
```

#### 3. 配置Proxy ARP

**命令**（R1，PDF 第 63 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cos   Flags NextHop         Interface
       10.1.1.0/24  Direct  0    0        D   10.1.1.254      GigabitEthernet0/0/1
     10.1.1.254/32  Direct  0    0       D   127.0.0.1       GigabitEthernet0/0/1
       10.1.2.0/24  Direct  0    0        D   10.1.2.254      GigabitEthernet0/0/2
     10.1.2.254/32  Direct  0    0        D   127.0.0.1       GigabitEthernet0/0/2
      127.0.0.0/8   Direct  0    0        D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0        D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 64 页）

```text
PC>ping 10.1.2.3
```

**回显**

```text
Ping 10.1.2.3: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
……
```

**命令**（PC，PDF 第 64 页）

```text
PC>arp -a
```

**回显**

```text


Internet Address    Physical Address    Type
10.1.2.3            54-89-98-5C-84-42   dynamic
```

**命令**（PC，PDF 第 65 页）

```text
PC>ping 10.1.2.3
```

**回显**

```text
Ping 10.1.2.3: 32 data bytes, Press Ctrl_C to break
From 10.1.2.3: bytes=32 seq=1 ttl=127 time=47 ms
From 10.1.2.3: bytes=32 seq=2 ttl=127 time=63 ms
From 10.1.2.3: bytes=32 seq=3 ttl=127 time=47 ms
From 10.1.2.3: bytes=32 seq=4 ttl=127 time=62 ms
From 10.1.2.3: bytes=32 seq=5 ttl=127 time=62 ms
--- 10.1.2.3 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 47/56/63 ms
```

## 第三章 VLAN

### 3.1 VLAN 基础配置及Access 接口

#### 1. 基本配置

**命令**（PC，PDF 第 67 页）

```text
[PC]ping -c 1 10.1.1.2
```

**回显**

```text
  PING 10.1.1.2: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.2: bytes=56 Sequence=1 ttl=255 time=50 ms
  --- 10.1.1.2 ping statistics ---
    1 packet(s) transmitted


    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/50/50 ms
```

#### 2. 创建VLAN

**命令**（S1，PDF 第 68 页）

```text
[S1]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(D)     Eth0/0/2(D)     Eth0/0/3(D)     Eth0/0/4(D)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)      GE0/0/2(D)
10   common
20   common
```

**命令**（S2，PDF 第 68 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;


----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(D)     Eth0/0/2(D)     Eth0/0/3(D)     Eth0/0/4(D)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)      GE0/0/2(D)
30   common
40   common
```

#### 3. 配置Access 接口

**命令**（S1，PDF 第 69 页）

```text
[S1]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;


#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
1    common  UT:Eth0/0/4(D)     Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)
                Eth0/0/8(D)     Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)
                Eth0/0/12(D)    Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)
                Eth0/0/16(D)    Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)
                Eth0/0/20(D)    Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)
                GE0/0/2(D)
10   common  UT:Eth0/0/1(D)     Eth0/0/2(D)
20   common  UT:Eth0/0/3(D)
```

**命令**（S2，PDF 第 70 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT: Eth0/0/3(D) Eth0/0/4(D)     Eth0/0/5(D)     Eth0/0/6(D)
Eth0/0/7(D)     Eth0/0/8(D)     Eth0/0/9(D)     Eth0/0/10(D)
Eth0/0/11(D)    Eth0/0/12(D)    Eth0/0/13(D)    Eth0/0/14(D)
Eth0/0/15(D)    Eth0/0/16(D)    Eth0/0/17(D)    Eth0/0/18(D)
Eth0/0/19(D)    Eth0/0/20(D)    Eth0/0/21(D)    Eth0/0/22(D)
GE0/0/1(D)      GE0/0/2(D)
30   common  UT:Eth0/0/1(D)
40   common  UT:Eth0/0/2(D)
```

#### 4. 检查配置结果

**命令**（PC，PDF 第 70 页）

```text
PC>ping -c 1 10.1.1.2
```

**回显**

```text
  PING 10.0.1.2: 56  data bytes, press CTRL_C to break


    Reply from 10.1.1.2: bytes=56 Sequence=1 ttl=255 time=50 ms
  --- 10.1.1.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/50/50 ms
```

**命令**（PC，PDF 第 71 页）

```text
PC>ping 1 10.1.1.2
```

**回显**

```text
From 0.0.0.0: Destination host unreachable
From 0.0.0.0: Destination host unreachable
From 0.0.0.0: Destination host unreachable
From 0.0.0.0: Destination host unreachable
From 0.0.0.0: Destination host unreachable
……
```

### 3.2 配置Trunk 接口

#### 1. 基本配置

**命令**（PC，PDF 第 73 页）

```text
PC>ping 10.1.1.3
```

**回显**

```text
Ping 10.1.1.3: 32 data bytes, Press Ctrl_C to break
From 10.1.1.3: bytes=32 seq=1 ttl=128 time=62 ms
From 10.1.1.3: bytes=32 seq=2 ttl=128 time=62 ms
From 10.1.1.3: bytes=32 seq=3 ttl=128 time=62 ms
From 10.1.1.3: bytes=32 seq=4 ttl=128 time=78 ms
From 10.1.1.3: bytes=32 seq=5 ttl=128 time=78 ms
--- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/68/120 ms
```

#### 2. 创建VLAN，配置Access 接口

**命令**（S3，PDF 第 73 页）

```text
<S3>display vlan
```

**回显**

```text
The total number of vlans is : 3


----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   common
20   common
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    R$D
20   enable  default       enable  disable    Market
```

**命令**（S3，PDF 第 74 页）

```text
<S3>display vlan summary
```

**回显**

```text
static vlan:
Total 3 static vlan.
  1 10 20
dynamic vlan:
Total 0 dynamic vlan.
reserved vlan:
Total 0 reserved vlan.
```

**命令**（S1，PDF 第 75 页）

```text
[S1]display port vlan
```

**回显**

```text
Port                    Link Type    PVID  Trunk VLAN List
---------------------------------------------------------------------------
Ethernet0/0/1           hybrid       1     -
Ethernet0/0/2           access       10    -
Ethernet0/0/3           access       20    -
```

**命令**（S2，PDF 第 75 页）

```text
[S2]display port vlan
```

**回显**

```text
Port                    Link Type    PVID  Trunk VLAN List
----------------------------------------------------------------------------
Ethernet0/0/1           hybrid       1     -
Ethernet0/0/2           hybrid       1     -
Ethernet0/0/3           access       10    -
Ethernet0/0/4           access       20    -
```

#### 3. 配置Trunk 接口

**命令**（PC，PDF 第 75 页）

```text
PC>ping 10.1.1.3
```

**回显**

```text
Ping 10.1.1.3: 32 data bytes, Press Ctrl_C to break
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
……
```

**命令**（PC，PDF 第 75 页）

```text
PC>ping 10.1.1.4
```

**回显**

```text
Ping 10.1.1.4: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable


From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
From 10.1.1.2: Destination host unreachable
……
```

**命令**（S3，PDF 第 76 页）

```text
[S3]display port vlan
```

**回显**

```text
Port                    Link Type    PVID  Trunk VLAN List
----------------------------------------------------------------------------
GigabitEthernet0/0/1    trunk        1     1-4094
GigabitEthernet0/0/2    trunk        1     1-4094
```

**命令**（PC，PDF 第 77 页）

```text
PC>ping 10.1.1.3
```

**回显**

```text
Ping 10.1.1.3: 32 data bytes, Press Ctrl_C to break
From 10.1.1.3: bytes=32 seq=1 ttl=128 time=46 ms
From 10.1.1.3: bytes=32 seq=2 ttl=128 time=78 ms
From 10.1.1.3: bytes=32 seq=3 ttl=128 time=78 ms
From 10.1.1.3: bytes=32 seq=4 ttl=128 time=46 ms
From 10.1.1.3: bytes=32 seq=5 ttl=128 time=47 ms
-- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/68/120 ms
```

**命令**（PC，PDF 第 77 页）

```text
PC>ping 10.1.1.4
```

**回显**

```text
Ping 10.1.1.4: 32 data bytes, Press Ctrl_C to break
From 10.1.1.4: bytes=32 seq=1 ttl=128 time=46 ms
From 10.1.1.4: bytes=32 seq=2 ttl=128 time=47 ms
From 10.1.1.4: bytes=32 seq=3 ttl=128 time=46 ms
From 10.1.1.4: bytes=32 seq=4 ttl=128 time=78 ms
From 10.1.1.4: bytes=32 seq=5 ttl=128 time=63 ms
-- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/68/120 ms
```

### 3.3 理解Hybrid 接口的应用

#### 1. 基本配置

**命令**（PC，PDF 第 80 页）

```text
PC>ping 192.168.1.2
```

**回显**

```text
Ping 192.168.1.2: 32 data bytes, Press Ctrl_C to break
From 192.168.1.2: bytes=32 seq=1 ttl=128 time=15 ms
From 192.168.1.2: bytes=32 seq=2 ttl=128 time<1 ms
From 192.168.1.2: bytes=32 seq=3 ttl=128 time<1 ms
From 192.168.1.2: bytes=32 seq=4 ttl=128 time=15 ms
From 192.168.1.2: bytes=32 seq=5 ttl=128 time<1 ms
--- 192.168.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/6/15 ms
```

**命令**（S1，PDF 第 81 页）

```text
<S1>display port vlan
```

**回显**

```text
Port                    Link Type    PVID  Trunk VLAN List
----------------------------------------------------------------------------
Ethernet0/0/1           hybrid       1     -
Ethernet0/0/2           hybrid       1     -
Ethernet0/0/3           hybrid       1     -
Ethernet0/0/4           hybrid       1     -
Ethernet0/0/5           hybrid       1     -
Ethernet0/0/6           hybrid       1     -
……
```

**命令**（S1，PDF 第 81 页）

```text
[S1]display vlan
```

**回显**

```text
The total number of vlans is : 1
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/2(U)     Eth0/0/3(U)     Eth0/0/4(U)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)      GE0/0/2(D)

VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
```

#### 2. 实现组内通信，组间隔离

**命令**（S1，PDF 第 82 页）

```text
[S1]display vlan
```

**回显**

```text
The total number of vlans is : 3


----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/4(U)     Eth0/0/5(D)     Eth0/0/6(D)
                Eth0/0/7(D)     Eth0/0/8(D)     Eth0/0/9(D)     Eth0/0/10(D)
                Eth0/0/11(D)    Eth0/0/12(D)    Eth0/0/13(D)    Eth0/0/14(D)
                Eth0/0/15(D)    Eth0/0/16(D)    Eth0/0/17(D)    Eth0/0/18(D)
                Eth0/0/19(D)    Eth0/0/20(D)    Eth0/0/21(D)    Eth0/0/22(D)
                GE0/0/1(D)      GE0/0/2(D)
10   common  UT:Eth0/0/3(U)
20   common  UT:Eth0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（S2，PDF 第 83 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/4(D)     Eth0/0/5(D)     Eth0/0/6(D)
                Eth0/0/7(D)     Eth0/0/8(D)     Eth0/0/9(D)     Eth0/0/10(D)
                Eth0/0/11(D)    Eth0/0/12(D)    Eth0/0/13(D)    Eth0/0/14(D)
                Eth0/0/15(D)    Eth0/0/16(D)    Eth0/0/17(D)    Eth0/0/18(D)
                Eth0/0/19(D)    Eth0/0/20(D)    Eth0/0/21(D)    Eth0/0/22(D)
                GE0/0/1(D)      GE0/0/2(D)
10   common  UT:Eth0/0/3(U)
20   common  UT:Eth0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（PC，PDF 第 84 页）

```text
PC> ping 192.168.1.3
```

**回显**

```text
Ping 192.168.1.3: 32 data bytes, Press Ctrl_C to break
From 192.168.1.3: bytes=32 seq=1 ttl=128 time=47 ms
From 192.168.1.3: bytes=32 seq=2 ttl=128 time=31 ms
From 192.168.1.3: bytes=32 seq=3 ttl=128 time=46 ms
From 192.168.1.3: bytes=32 seq=4 ttl=128 time=31 ms
From 192.168.1.3: bytes=32 seq=5 ttl=128 time=31 ms
--- 192.168.1.3 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/37/47 ms
```

**命令**（PC，PDF 第 84 页）

```text
PC> ping 192.168.1.4
```

**回显**

```text
Ping 192.168.1.4: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
……
```

**命令**（S1，PDF 第 85 页）

```text
[S1]display vlan
```

**回显**

```text


The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/2(U)     Eth0/0/3(U)     Eth0/0/4(U)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)      GE0/0/2(D)
10   common  UT:Eth0/0/3(U)
             TG:Eth0/0/1(U)
20   common  UT:Eth0/0/2(U)
             TG:Eth0/0/1(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（S2，PDF 第 86 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/2(U)     Eth0/0/3(U)     Eth0/0/4(D)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(D)      GE0/0/2(D)
10   common  UT:Eth0/0/3(U)
             TG:Eth0/0/1(U)
20   common  UT:Eth0/0/2(U)
             TG:Eth0/0/1(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------


1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

#### 3. 实现网管员对所有网络的访问

**命令**（PC，PDF 第 88 页）

```text
PC>ping 192.168.1.1
```

**回显**

```text
Ping 192.168.1.1: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: bytes=32 seq=1 ttl=128 time=15 ms
From 192.168.1.1: bytes=32 seq=2 ttl=128 time<1 ms
From 192.168.1.1: bytes=32 seq=3 ttl=128 time<1 ms
From 192.168.1.1: bytes=32 seq=4 ttl=128 time=15 ms
From 192.168.1.1: bytes=32 seq=5 ttl=128 time=15 ms
--- 192.168.1.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/9/15 ms
```

**命令**（PC，PDF 第 88 页）

```text
PC>ping 192.168.1.3
```

**回显**

```text
Ping 192.168.1.3: 32 data bytes, Press Ctrl_C to break


From 192.168.1.3: bytes=32 seq=1 ttl=128 time=31 ms
From 192.168.1.3: bytes=32 seq=2 ttl=128 time=62 ms
From 192.168.1.3: bytes=32 seq=3 ttl=128 time=46 ms
From 192.168.1.3: bytes=32 seq=4 ttl=128 time=31 ms
From 192.168.1.3: bytes=32 seq=5 ttl=128 time=47 ms
--- 192.168.1.3 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/43/62 ms
```

**命令**（PC，PDF 第 89 页）

```text
PC>ping 192.168.1.2
```

**回显**

```text
Ping 192.168.1.2: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
……
```

**命令**（PC，PDF 第 89 页）

```text
PC>ping 192.168.1.4
```

**回显**

```text
Ping 192.168.1.4: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
……
```

**命令**（PC，PDF 第 89 页）

```text
PC>ping 192.168.1.100
```

**回显**

```text
Ping 192.168.1.100: 32 data bytes, Press Ctrl_C to break
From 192.168.1.100: bytes=32 seq=1 ttl=128 time<1 ms
From 192.168.1.100: bytes=32 seq=2 ttl=128 time=16 ms
From 192.168.1.100: bytes=32 seq=3 ttl=128 time<1 ms
From 192.168.1.100: bytes=32 seq=4 ttl=128 time<1 ms
From 192.168.1.100: bytes=32 seq=5 ttl=128 time<1 ms
--- 192.168.1.100 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss


  round-trip min/avg/max = 0/3/16 ms
```

### 3.4 利用单臂路由实现VLAN 间路由

#### 2. 配置路由器子接口和IP 地址

**命令**（PC，PDF 第 93 页）

```text
PC>ping 20.1.1.1
```

**回显**

```text
Ping 20.1.1.1: 32 data bytes, Press Ctrl_C to break
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
……
```

**命令**（PC，PDF 第 93 页）

```text
PC>ping 30.1.1.1
```

**回显**

```text


Ping 30.1.1.1: 32 data bytes, Press Ctrl_C to break
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
From 10.1.1.1: Destination host unreachable
……
```

#### 3. 配置路由器子接口封装VLAN

**命令**（R1，PDF 第 94 页）

```text
[R1]display ip interface brief
```

**回显**

```text
*down: administratively down
……
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              unassigned           down       down


GigabitEthernet0/0/1              unassigned           up         down
GigabitEthernet0/0/1.1            10.1.1.254/24        up         up
GigabitEthernet0/0/1.2            20.1.1.254/24        up         up
GigabitEthernet0/0/1.3            30.1.1.254/24        up         up
NULL0                                 unassigned           up         up(s)
```

**命令**（R1，PDF 第 95 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 13       Routes : 13
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.1.1.0/24  Direct  0    0           D   10.1.1.254      GigabitEthernet0/0/1.1
10.1.1.254/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.1
10.1.1.255/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.1
 20.1.1.0/24  Direct  0    0           D   20.1.1.254      GigabitEthernet0/0/1.2
 20.1.1.254/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.2
 20.1.1.255/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.2
 30.1.1.0/24  Direct  0    0           D   30.1.1.254      GigabitEthernet0/0/1.3
 30.1.1.254/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.3
 30.1.1.255/32  Direct  0    0         D   127.0.0.1       GigabitEthernet0/0/1.3
 127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
 127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32  Direct  0    0     D   127.0.0.1       InLoopBack0
255.255.255.255/32  Direct  0    0     D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 95 页）

```text
PC>ping 10.1.1.254
```

**回显**

```text
Ping 192.168.1.254: 32 data bytes, Press Ctrl_C to break
From 192.168.1.254: bytes=32 seq=1 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=2 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=3 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=4 ttl=255 time=16 ms
From 192.168.1.254: bytes=32 seq=5 ttl=255 time=16 ms
--- 192.168.1.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/34/47 ms
```

**命令**（PC，PDF 第 96 页）

```text
PC>ping 20.1.1.1
```

**回显**

```text
Ping 192.168.1.254: 32 data bytes, Press Ctrl_C to break
From 192.168.1.254: bytes=32 seq=1 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=2 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=3 ttl=255 time=47 ms
From 192.168.1.254: bytes=32 seq=4 ttl=255 time=16 ms
From 192.168.1.254: bytes=32 seq=5 ttl=255 time=16 ms
--- 192.168.1.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/34/47 ms
```

**命令**（PC，PDF 第 96 页）

```text
PC>tracert 20.1.1.1
```

**回显**

```text
traceroute to 20.1.1.1, 8 hops max
(ICMP), press Ctrl+C to stop
 1  10.1.1.254   62 ms  47 ms  31 ms
2  20.1.1.1   125 ms  94 ms  94 ms
```

### 3.5 利用三层交换机实现VLAN 间路由

#### 1. 基本配置

**命令**（PC，PDF 第 98 页）

```text
PC>ping 192.168.1.1
```

**回显**

```text
Ping 192.168.1.1: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: bytes=32 seq=1 ttl=128 time=31 ms
From 192.168.1.1: bytes=32 seq=2 ttl=128 time=15 ms
From 192.168.1.1: bytes=32 seq=3 ttl=128 time<1 ms
From 192.168.1.1: bytes=32 seq=4 ttl=128 time<1 ms


From 192.168.1.1: bytes=32 seq=5 ttl=128 time<1 ms
--- 192.168.1.100 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/9/31 ms
```

**命令**（PC，PDF 第 99 页）

```text
PC>ping 192.168.2.1
```

**回显**

```text
Ping 192.168.2.1: 32 data bytes, Press Ctrl_C to break
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
From 192.168.1.1: Destination host unreachable
……
```

#### 2. 配置三层交换机实现VLAN 间通信

**命令**（S1，PDF 第 100 页）

```text
[S1]display ip interface brief
```

**回显**

```text
*down: administratively down
……
Interface                         IP Address/Mask      Physical   Protocol
MEth0/0/1                         unassigned           down       down
NULL0                              unassigned           up         up(s)
VLANif1                            unassigned           down       down
VLANif10                          192.168.1.254/24     up         up
VLANif20                          192.168.2.254/24     up         up
```

**命令**（PC，PDF 第 100 页）

```text
PC>ping 192.168.2.1
```

**回显**

```text
Ping 192.168.2.1: 32 data bytes, Press Ctrl_C to break
From 192.168.2.1: bytes=32 seq=1 ttl=127 time=-61765 ms
From 192.168.2.1: bytes=32 seq=2 ttl=127 time=-61781 ms
From 192.168.2.1: bytes=32 seq=3 ttl=127 time=-61766 ms
From 192.168.2.1: bytes=32 seq=4 ttl=127 time=-61766 ms
From 192.168.2.1: bytes=32 seq=5 ttl=127 time=-61781 ms
--- 192.168.2.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = -61781/858931687/-61765 ms
```

**命令**（PC，PDF 第 101 页）

```text
PC>arp -a
```

**回显**

```text
Internet Address

Physical Address

Type
192.168.1.254            4C-1F-CC-63-AB-09
dynamic
```

## 第四章 生成树

### 4.1 STP 配置和选路规则

#### 1. 基本配置

**命令**（S1，PDF 第 104 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :32768.4c1f-cceb-beac
……
Last TC occurred    :Ethernet0/0/1
----[Port1(Ethernet0/0/1)][FORWARDING]----
 Port Protocol       :Enabled
 Port Role           :Root Port
 Port Priority       :128
 Port Cost(Dot1T )   :Config=auto / Active=1
 Designated Bridge/Port   :32768.4c1f-ccbf-cbb5 / 128.1
……
BPDU Received       :50
          TCN: 0, Config: 50, RST: 0, MST: 0
----[Port2(Ethernet0/0/2)][DISCARDING]----
 Port Protocol       :Enabled
 Port Role           :Alternate Port
 Port Priority       :128
 Port Cost(Dot1T )   :Config=auto / Active=1
 Designated Bridge/Port   :32768.4c1f-cceb-658f / 128.2
……
```

**命令**（S2，PDF 第 104 页）

```text
[S2]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 105 页）

```text
[S3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
……
```

**命令**（S4，PDF 第 105 页）

```text
[S4]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
```

**命令**（S4，PDF 第 105 页）

```text
[S4]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :32768.4c1f-ccac-3733
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-ccac-3733 / 0
CIST RegRoot/IRPC   :32768.4c1f-ccac-3733 / 0
……
```

#### 2. 配置网络中的根交换机

**命令**（S1，PDF 第 106 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :0    .4c1f-cceb-beac
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cceb-beac / 0
CIST RegRoot/IRPC   :0    .4c1f-cceb-beac / 0
……
```

**命令**（S2，PDF 第 106 页）

```text
[S2]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :4096 .4c1f-ccbf-cbb5
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cceb-beac / 1
CIST RegRoot/IRPC   :4096 .4c1f-ccbf-cbb5 / 0
……
```

**命令**（S1，PDF 第 106 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------


CIST Bridge         :0    .4c1f-cceb-beac
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cceb-beac / 0
CIST RegRoot/IRPC   :0    .4c1f-cceb-beac / 0
……
```

#### 3. 理解根端口的选举

**命令**（S4，PDF 第 107 页）

```text
[S4]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ALTE  DISCARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
```

**命令**（S4，PDF 第 107 页）

```text
<S4>display  stp interface  Ethernet 0/0/2
```

**回显**

```text
----[Port2(Ethernet0/0/2)][FORWARDING]----
 Port Protocol       :Enabled
 Port Role           :Root Port
 Port Priority       :128
 Port Cost(Dot1T )   :Config=auto / Active=1


 Designated Bridge/Port   :4096.4c1f-ccbf-cbb5 / 128.2
……
```

**命令**（S4，PDF 第 108 页）

```text
<S4>display  stp interface  Ethernet 0/0/2
```

**回显**

```text
----[Port2(Ethernet0/0/2)][DISCARDING]----
 Port Protocol       :Enabled
 Port Role           :Alternate Port
 Port Priority       :128
 Port Cost(Dot1T )   :Config=2000 / Active=2000
 Designated Bridge/Port   :4096.4c1f-ccbf-cbb5 / 128.2
……
```

**命令**（S4，PDF 第 108 页）

```text
[S4]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               ALTE  DISCARDING      NONE
```

#### 4. 理解指定端口的选举

**命令**（S2，PDF 第 108 页）

```text
[S2]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :32768.4c1f-ccfa-a769
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20


……
```

**命令**（S2，PDF 第 109 页）

```text
[S2]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S3，PDF 第 109 页）

```text
[S3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/10              DESI  FORWARDING      NONE
   0    Ethernet0/0/11              DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 109 页）

```text
<S2>display interface Ethernet 0/0/3
```

**回显**

```text
Ethernet0/0/3 current state : UP
……
Current system time: 2013-08-30 13:48:06-08:00
Hardware address is 4c1f-ccbf-cbb5
    Last 300 seconds input rate 0 bytes/sec, 0 packets/sec
……
```

**命令**（S3，PDF 第 109 页）

```text
<S3>display  interface  Ethernet  0/0/3
```

**回显**

```text
Ethernet0/0/3 current state : UP
……
Current system time: 2013-08-30 13:49:15-08:00
Hardware address is 4c1f-cc00-58df
    Last 300 seconds input rate 0 bytes/sec, 0 packets/sec
……
```

**命令**（S2，PDF 第 110 页）

```text
[S2]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 110 页）

```text
[S3]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :4096 .4c1f-cc00-58df
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
……
```

**命令**（S3，PDF 第 110 页）

```text
[S3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
……
```

### 4.2 配置STP 定时器

#### 1. 基本配置

**命令**（PC，PDF 第 113 页）

```text
PC>ping 10.1.1.2
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=47 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time=32 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 e=78 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=79 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=46 ms
--- 10.1.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 32/56/79 ms
```

#### 2. 配置STP 定时器

**命令**（S1，PDF 第 114 页）

```text
<S1>display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :0    .4c1f-cc73-c72d
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc73-c72d / 0
……
```

**命令**（PC，PDF 第 114 页）

```text
PC>ping 10.1.1.2 -t
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=109 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time=109 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 time=79 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=78 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=109 ms
……
```

**命令**（S1，PDF 第 115 页）

```text
<S1>display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :0    .4c1f-cc73-c72d
Config Times        :Hello 2s MaxAge 20s FwDly 20s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 20s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc73-c72d / 0
……
```

**命令**（S1，PDF 第 115 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :0    .4c1f-cc73-c72d
Config Times        :Hello 2s MaxAge 12s FwDly 9s MaxHop 20
Active Times        :Hello 2s MaxAge 12s FwDly 9s MaxHop 20
……
```

#### 3. 验证Forward Delay 定时器

**命令**（S1，PDF 第 116 页）

```text
<S1>display stp brief
```

**回显**

```text
 MSTID  Port                         Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  FORWARDING      NONE
   0    Ethernet0/0/10              DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 116 页）

```text
<S2>display stp brief
```

**回显**

```text
 MSTID  Port                         Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/10              DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 116 页）

```text
<S3>display stp brief
```

**回显**

```text
 MSTID  Port                         Role  STP State     Protection
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               ROOT  FORWARDING      NONE
   0    Ethernet0/0/10              DESI  FORWARDING      NONE
```

**命令**（S4，PDF 第 116 页）

```text
<S4>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
   0    Ethernet0/0/10              DESI  FORWARDING      NONE
```

**命令**（S1，PDF 第 117 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode STP]-------
CIST Bridge         :0    .4c1f-cc73-c72d


Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
……
```

### 4.3 RSTP 基础配置

#### 1. 基本配置

**命令**（PC，PDF 第 121 页）

```text
PC>ping 10.1.1.2
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=47 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time=62 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 time=32 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=78 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=31 ms
--- 10.1.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received


  0.00% packet loss
  round-trip min/avg/max = 31/50/78 ms
```

#### 2. 配置RSTP 基本功能

**命令**（S1，PDF 第 122 页）

```text
[S1]stp mode rstp
```

**回显**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S2，PDF 第 122 页）

```text
[S2]stp mode rstp
```

**回显**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S3，PDF 第 122 页）

```text
[S3]stp mode rstp
```

**回显**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S4，PDF 第 122 页）

```text
[S4]stp mode rstp
```

**回显**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S1，PDF 第 122 页）

```text
<S1>display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc33-9812
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-cc10-279a / 2
CIST RegRoot/IRPC   :32768.4c1f-cc33-9812 / 0
……
```

**命令**（S2，PDF 第 122 页）

```text
<S2>display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc4a-bea9
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-cc10-279a / 1
CIST RegRoot/IRPC   :32768.4c1f-cc4a-bea9 / 0
……
```

**命令**（S3，PDF 第 123 页）

```text
<S3>display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc32-b9d7
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-cc10-279a / 1
CIST RegRoot/IRPC   :32768.4c1f-cc32-b9d7 / 0
……
```

**命令**（S4，PDF 第 123 页）

```text
<S4>display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc10-279a
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-cc10-279a / 0
CIST RegRoot/IRPC   :32768.4c1f-cc10-279a / 0
……
```

**命令**（S1，PDF 第 123 页）

```text
[S1]display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :0    .4c1f-cc33-9812
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc33-9812 / 0
CIST RegRoot/IRPC   :0    .4c1f-cc33-9812 / 0
CIST RootPortId     :0.0
BPDU-Protection     :Disabled
CIST Root Type      :Primary root
TC or TCN received  :33
……
```

**命令**（S2，PDF 第 124 页）

```text
[S2]display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :4096 .4c1f-cc4a-bea9
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc33-9812 / 1
CIST RegRoot/IRPC   :4096 .4c1f-cc4a-bea9 / 0
CIST RootPortId     :128.1
BPDU-Protection     :Disabled
CIST Root Type      :Secondary root
TC or TCN received  :23
……
```

**命令**（S3，PDF 第 124 页）

```text
<S3>display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc32-b9d7
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc33-9812 / 1
CIST RegRoot/IRPC   :32768.4c1f-cc32-b9d7 / 0
……
```

**命令**（S4，PDF 第 124 页）

```text
[S4]display stp
```

**回显**

```text
-------[CIST Global Info][Mode RSTP]-------
CIST Bridge         :32768.4c1f-cc10-279a
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :0    .4c1f-cc33-9812 / 2
CIST RegRoot/IRPC   :32768.4c1f-cc10-279a / 0
……
```

**命令**（S1，PDF 第 124 页）

```text
<S1>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1        DESI  FORWARDING      NONE
   0    GigabitEthernet0/0/2        DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 124 页）

```text
<S2>display stp brief
```

**回显**

```text


 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1        ROOT  FORWARDING      NONE
   0    GigabitEthernet0/0/2        DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 125 页）

```text
<S3>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               BACK  DISCARDING      NONE
```

**命令**（S4，PDF 第 125 页）

```text
<S4>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S2，PDF 第 125 页）

```text
[S2]dis stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1        ROOT  FORWARDING      NONE
   0    GigabitEthernet0/0/2        DESI  FORWARDING      NONE
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 125 页）

```text
[S2-GigabitEthernet0/0/1]shutdown
```

**回显**

```text
Jun 26 2013 01:01:24-08:00 S2 %%01PHY/1/PHY(l)[2]:    GigabitEthernet0/0/1: chang
e status to down
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 125 页）

```text
[S2-GigabitEthernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/2        DESI  DISCARDING      NONE
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 126 页）

```text
[S2-GigabitEthernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/2        ROOT  FORWARDING      NONE
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 126 页）

```text
[S2-GigabitEthernet0/0/1]undo shutdown
```

**回显**

```text
Jun 26 2013 01:01:47-08:00 S2 %%01PHY/1/PHY(l)[4]:    GigabitEthernet0/0/1: chang
e statu
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 126 页）

```text
[S2-GigabitEthernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1        ROOT  FORWARDING      NONE
   0    GigabitEthernet0/0/2        DESI  DISCARDING      NONE
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 126 页）

```text
[S2-GigabitEthernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1        ROOT  FORWARDING      NONE
   0    GigabitEthernet0/0/2        DESI  FORWARDING      NONE
```

#### 3. 配置边缘端口

**命令**（S4，PDF 第 126 页）

```text
[S4]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S4-Ethernet0/0/1，PDF 第 126 页）

```text
[S4-Ethernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  DISCARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S4-Ethernet0/0/1，PDF 第 127 页）

```text
[S4-Ethernet0/0/1]dis stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  LEARNING        NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S4-Ethernet0/0/1，PDF 第 127 页）

```text
[S4-Ethernet0/0/1]dis stp brief
```

**回显**

```text
MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

**命令**（S4-Ethernet0/0/1，PDF 第 127 页）

```text
[S4-Ethernet0/0/1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               ALTE  DISCARDING      NONE
```

#### 4. 查看备份端口状态

**命令**（S3，PDF 第 127 页）

```text
[S3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection


   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               BACK  DISCARDING      NONE
```

**命令**（S3-Ethernet0/0/3，PDF 第 128 页）

```text
[S3-Ethernet0/0/3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/4               BACK  DISCARDING      NONE
```

**命令**（S3-Ethernet0/0/3，PDF 第 128 页）

```text
[S3-Ethernet0/0/3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  LEARNING        NONE
```

**命令**（S3-Ethernet0/0/3，PDF 第 128 页）

```text
[S3-Ethernet0/0/3]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  FORWARDING      NONE
```

**命令**（S4-Ethernet0/0/2，PDF 第 128 页）

```text
[S4-Ethernet0/0/2]display stp brief
```

**回显**

```text


 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               ROOT  FORWARDING      NONE
```

### 4.4 MSTP 基础配置

#### 2. 理解MSTP 的运行机制及验证单实例

**命令**（S1，PDF 第 132 页）

```text
<S1>display stp
```

**回显**

```text
-------[CIST Global Info][Mode MSTP]-------
CIST Bridge         :32768.4c1f-cc4d-0fcf
Config Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
Active Times        :Hello 2s MaxAge 20s FwDly 15s MaxHop 20
CIST Root/ERPC      :32768.4c1f-cc4d-0fcf / 0
CIST RegRoot/IRPC   :32768.4c1f-cc4d-0fcf / 0
CIST RootPortId     :0.0
BPDU-Protection     :Disabled
TC or TCN received  :5
TC count per hello  :0
STP Converge Mode   :Normal
Time since last TC  :0 days 0h:24m:48s
Number of TC        :6
Last TC occurred    :Ethernet0/0/1
----[Port1(Ethernet0/0/1)][FORWARDING]----
 Port Protocol       :Enabled
……
```

**命令**（S1，PDF 第 132 页）

```text
<S1>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 132 页）

```text
<S2>display stp brief
```

**回显**

```text


 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 133 页）

```text
<S3>display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               ALTE  DISCARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  FORWARDING      NONE
```

**命令**（PC，PDF 第 133 页）

```text
PC>ping 192.168.10.1 -t
```

**回显**

```text
Ping 192.168.10.1: 32 data bytes, Press Ctrl_C to break
From 192.168.10.1: bytes=32 seq=1 ttl=128 time=31 ms
From 192.168.10.1: bytes=32 seq=2 ttl=128 time=47 ms
……
```

**命令**（PC，PDF 第 133 页）

```text
PC>ping 192.168.20.1 -t
```

**回显**

```text
Ping 192.168.20.1: 32 data bytes, Press Ctrl_C to break
From 192.168.20.1: bytes=32 seq=1 ttl=128 time=47 ms
From 192.168.20.1: bytes=32 seq=2 ttl=128 time=62 ms
……
```

#### 3. 配置MSTP 多实例

**命令**（S1-mst-region，PDF 第 135 页）

```text
[S1-mst-region]active region-configuration
```

**回显**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S1，PDF 第 135 页）

```text
[S1]display stp region-configuration
```

**回显**

```text
 Oper configuration
   Format selector    :0
   Region name        :huawei
   Revision level     :1
   Instance   VLANs Mapped
      0       1 to 9, 11 to 19, 21 to 4094
      1       10
      2       20
```

**命令**（S2，PDF 第 135 页）

```text
[S2]display stp region-configuration
```

**回显**

```text
 Oper configuration
   Format selector    :0
   Region name        :huawei
   Revision level     :1
   Instance   VLANs Mapped
      0       1 to 9, 11 to 19, 21 to 4094
      1       10
      2       20
```

**命令**（S3，PDF 第 135 页）

```text
[S3]display stp region-configuration
```

**回显**

```text


 Oper configuration
   Format selector    :0
   Region name        :huawei
   Revision level     :1
   Instance   VLANs Mapped
      0       1 to 9, 11 to 19, 21 to 4094
      1       10
      2       20
```

**命令**（S1，PDF 第 137 页）

```text
<S1>display stp instance 0 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               DESI  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 137 页）

```text
<S2>display stp instance 0 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               DESI  FORWARDING      NONE
   0    Ethernet0/0/2               ROOT  FORWARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 137 页）

```text
<S3>display stp instance 0 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               ALTE  DISCARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  FORWARDING      NONE
```

**命令**（S1，PDF 第 137 页）

```text
<S1>display stp instance 1 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   1    Ethernet0/0/1               DESI  FORWARDING      NONE
   1    Ethernet0/0/2               DESI  FORWARDING      NONE


   1    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 138 页）

```text
<S2>display stp instance 1 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   1    Ethernet0/0/1               DESI  FORWARDING      NONE
   1    Ethernet0/0/2               ROOT  FORWARDING      NONE
```

**命令**（S3，PDF 第 138 页）

```text
<S3>display stp instance 1 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   1    Ethernet0/0/1               ROOT  FORWARDING      NONE
   1    Ethernet0/0/2               ALTE  DISCARDING      NONE
   1    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S1，PDF 第 138 页）

```text
<S1>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               DESI  FORWARDING      NONE
   2    Ethernet0/0/2               DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 138 页）

```text
<S2>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               DESI  FORWARDING      NONE
   2    Ethernet0/0/2               ROOT  FORWARDING      NONE
   2    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 138 页）

```text
<S3>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               ROOT  FORWARDING      NONE
   2    Ethernet0/0/2               ALTE  DISCARDING      NONE
   2    Ethernet0/0/4               DESI  DISCARDING      NONE
```

**命令**（S1，PDF 第 139 页）

```text
<S1>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               ROOT  FORWARDING      NONE
   2    Ethernet0/0/2               DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 139 页）

```text
<S2>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               DESI  FORWARDING      NONE
   2    Ethernet0/0/2               DESI  FORWARDING      NONE
   2    Ethernet0/0/3               DESI  FORWARDING      NONE
```

**命令**（S3，PDF 第 139 页）

```text
<S3>display stp instance 2 brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   2    Ethernet0/0/1               ALTE  DISCARDING      NONE
   2    Ethernet0/0/2               ROOT  FORWARDING      NONE
   2    Ethernet0/0/4               DESI  FORWARDING      NONE
```

## 第五章 其他交换技术

### 5.1 GVRP 基础配置

#### 1. 基本配置

**命令**（PC，PDF 第 142 页）

```text
PC>ping 10.1.1.2
```

**回显**

```text
Ping 10.1.1.2: 32 data bytes, Press Ctrl_C to break
From 10.1.1.2: bytes=32 seq=1 ttl=128 time=16 ms
From 10.1.1.2: bytes=32 seq=2 ttl=128 time=31 ms
From 10.1.1.2: bytes=32 seq=3 ttl=128 time<1 ms
From 10.1.1.2: bytes=32 seq=4 ttl=128 time=15 ms
From 10.1.1.2: bytes=32 seq=5 ttl=128 time=15 ms
--- 10.1.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received


  0.00% packet loss
  round-trip min/avg/max = 0/15/31 ms
```

#### 2. 配置GVRP 单向注册

**命令**（S2，PDF 第 144 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   dynamic TG:GE0/0/2(U)


20   dynamic TG:GE0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（S3，PDF 第 145 页）

```text
[S3]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   dynamic TG:GE0/0/1(U)
20   dynamic TG:GE0/0/1(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（S4，PDF 第 145 页）

```text
[S4]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:Eth0/0/1(U)     Eth0/0/2(U)     Eth0/0/3(D)     Eth0/0/4(D)
                Eth0/0/5(D)     Eth0/0/6(D)     Eth0/0/7(D)     Eth0/0/8(D)
                Eth0/0/9(D)     Eth0/0/10(D)    Eth0/0/11(D)    Eth0/0/12(D)
                Eth0/0/13(D)    Eth0/0/14(D)    Eth0/0/15(D)    Eth0/0/16(D)
                Eth0/0/17(D)    Eth0/0/18(D)    Eth0/0/19(D)    Eth0/0/20(D)
                Eth0/0/21(D)    Eth0/0/22(D)    GE0/0/1(U)      GE0/0/2(D)


10   dynamic TG:GE0/0/1(U)
20   dynamic TG:GE0/0/1(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

#### 3. 配置GVRP 双向注册

**命令**（S2，PDF 第 146 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;


MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   dynamic TG:GE0/0/1(U)      GE0/0/2(U)
20   dynamic TG:GE0/0/1(U)      GE0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（S3，PDF 第 147 页）

```text
[S3]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   dynamic TG:GE0/0/1(U)      GE0/0/2(U)
20   dynamic TG:GE0/0/1(U)      GE0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

**命令**（PC，PDF 第 148 页）

```text
PC>ping 10.1.1.3
```

**回显**

```text
Ping 10.1.1.3: 32 data bytes, Press Ctrl_C to break
From 10.1.1.3: bytes=32 seq=1 ttl=128 time=78 ms
From 10.1.1.3: bytes=32 seq=2 ttl=128 time=109 ms
From 10.1.1.3: bytes=32 seq=3 ttl=128 time=63 ms
From 10.1.1.3: bytes=32 seq=4 ttl=128 time=62 ms
From 10.1.1.3: bytes=32 seq=5 ttl=128 time=31 ms
--- 10.1.1.3 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/68/109 ms
```

#### 4. 配置GVRP 的Fixed 模式

**命令**（S3，PDF 第 148 页）

```text
[S3]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)     GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)       GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   dynamic TG:GE0/0/2(U)
20   dynamic TG:GE0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------


1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

#### 5. 配置GVRP 的Forbidden 模式

**命令**（S2，PDF 第 149 页）

```text
[S2]display vlan
```

**回显**

```text
The total number of vlans is : 3
----------------------------------------------------------------------------
U: Up;         D: Down;         TG: Tagged;         UT: Untagged;
MP: Vlan-mapping;               ST: Vlan-stacking;
#: ProtocolTransparent-vlan;    *: Management-vlan;
----------------------------------------------------------------------------
VID  Type    Ports
----------------------------------------------------------------------------
1    common  UT:GE0/0/1(U)      GE0/0/2(U)      GE0/0/3(D)      GE0/0/4(D)
                GE0/0/5(D)      GE0/0/6(D)      GE0/0/7(D)      GE0/0/8(D)
                GE0/0/9(D)      GE0/0/10(D)     GE0/0/11(D)     GE0/0/12(D)
                GE0/0/13(D)     GE0/0/14(D)     GE0/0/15(D)     GE0/0/16(D)
                GE0/0/17(D)     GE0/0/18(D)     GE0/0/19(D)     GE0/0/20(D)
                GE0/0/21(D)     GE0/0/22(D)     GE0/0/23(D)     GE0/0/24(D)
10   common  TG:GE0/0/2(U)
20   common  TG:GE0/0/2(U)
VID  Status  Property      MAC-LRN Statistics Description
----------------------------------------------------------------------------
1    enable  default       enable  disable    VLAN 0001
10   enable  default       enable  disable    VLAN 0010
20   enable  default       enable  disable    VLAN 0020
```

### 5.2 Smart-Link 与Monitor-Link

#### 1. 配置Smart Link

**命令**（S1，PDF 第 152 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                 Role   State    Flush Count Last-Flush-Time
  --------------------------------------------------------------------------
  Ethernet0/0/3        Master Active    0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4        Slave  Inactive  0           0000/00/00 00:00:00 UTC+00:0
```

#### 2. 配置回切功能

**命令**（S1，PDF 第 153 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                Role   State    Flush Count Last-Flush-Time
  --------------------------------------------------------------------------
  Ethernet0/0/3        Master Inactive 0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4        Slave  Active    0           0000/00/00 00:00:00 UTC+00:00
```

**命令**（S1-Ethernet0/0/3，PDF 第 153 页）

```text
[S1-Ethernet0/0/3]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                 Role   State    Flush Count Last-Flush-Time
  -------------------------------------------------------------------------
  Ethernet0/0/3         Master Inactive 0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4         Slave  Active    0           0000/00/00 00:00:00 UTC+00:00
```

**命令**（S1，PDF 第 154 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled
  Wtr-time is: 30 sec.
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                Role   State    Flush Count Last-Flush-Time
  ---------------------------------------------------------------------------
  Ethernet0/0/3        Master Active   0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4        Slave  Inactive 0           0000/00/00 00:00:00 UTC+00:00
```

#### 3. 配置Monitor Link

**命令**（S1，PDF 第 154 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled


  Wtr-time is: 30 sec.
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                 Role   State    Flush Count Last-Flush-Time
  ---------------------------------------------------------------------------
  Ethernet0/0/3         Master Active   0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4         Slave  Inactive 0           0000/00/00 00:00:00 UTC+00:00
```

**命令**（S1，PDF 第 155 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :
  Smart Link group was enabled
  Wtr-time is: 30 sec.
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                Role   State    Flush Count Last-Flush-Time
  ---------------------------------------------------------------------------
  Ethernet0/0/3        Master Inactive 0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4        Slave  Active    0           0000/00/00 00:00:00 UTC+00:00
```

**命令**（S1，PDF 第 155 页）

```text
[S1]display smart-link group 1
```

**回显**

```text
Smart Link group 1 information :


  Smart Link group was enabled
  Wtr-time is: 30 sec.
  There is no Load-Balance
  There is no protected-vlan reference-instance
  DeviceID: 4c1f-cc83-109c
  Member                Role   State    Flush Count Last-Flush-Time
  ---------------------------------------------------------------------------
  Ethernet0/0/3        Master Active   0           0000/00/00 00:00:00 UTC+00:00
  Ethernet0/0/4        Slave  Inactive 0           0000/00/00 00:00:00 UTC+00:00
```

### 5.3 配置Eth-Trunk 链路聚合

#### 1. 基本配置

**命令**（PC，PDF 第 158 页）

```text
PC>ping 10.0.1.2
```

**回显**

```text
Ping 10.0.1.2: 32 data bytes, Press Ctrl_C to break
From 10.0.1.2: bytes=32 seq=1 ttl=128 time=16 ms
From 10.0.1.2: bytes=32 seq=2 ttl=128 time=16 ms
From 10.0.1.2: bytes=32 seq=3 ttl=128 time<1 ms
From 10.0.1.2: bytes=32 seq=4 ttl=128 time=16 ms
From 10.0.1.2: bytes=32 seq=5 ttl=128 time=46 ms
--- 10.0.1.2 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 0/18/46 ms
```

#### 2. 未配置Eth-Trunk 时的现象验证

**命令**（S1，PDF 第 159 页）

```text
[S1]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1      DESI  FORWARDING      NONE
   0    GigabitEthernet0/0/2      DESI  FORWARDING      NONE
0    GigabitEthernet0/0/3      DESI  FORWARDING      NONE
```

**命令**（S2，PDF 第 159 页）

```text
[S2]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
   0    GigabitEthernet0/0/1      ROOT  FORWARDING      NONE
   0    GigabitEthernet0/0/2      ALTE  DISCARDING      NONE
0    GigabitEthernet0/0/3      DESI  FORWARDING      NONE
```

#### 3. 配置Eth-Trunk 实现链路聚合（手工负载分担模式）

**命令**（S1，PDF 第 160 页）

```text
[S1]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
WorkingMode: NORMAL         Hash arithmetic: According to SIP-XOR-DIP
Least Active-linknumber: 1  Max Bandwidth-affected-linknumber: 8
Operate status: up          Number Of Up Port In Trunk: 2
----------------------------------------------------------------------------
PortName                      Status      Weight
GigabitEthernet0/0/1          Up          1
GigabitEthernet0/0/2          Up          1
```

**命令**（S2，PDF 第 160 页）

```text
[S2]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
WorkingMode: NORMAL         Hash arithmetic: According to SIP-XOR-DIP
Least Active-linknumber: 1  Max Bandwidth-affected-linknumber: 8
Operate status: up          Number Of Up Port In Trunk: 2
----------------------------------------------------------------------------
PortName                      Status      Weight
GigabitEthernet0/0/1          Up          1
GigabitEthernet0/0/2          Up          1
```

**命令**（S2，PDF 第 160 页）

```text
[S2]display interface Eth-Trunk 1
```

**回显**

```text
Eth-Trunk1 current state : UP
Line protocol current state : UP
Description:
Switch Port, PVID :    1, Hash arithmetic : According to SIP-XOR-DIP,Maximal BW:
4294967.29G, Current BW: 4294967.29G, The Maximum Frame Length is 9216
IP Sending Frames' Format is PKTFMT_ETHNT_2, Hardware address is 4c1f-cc71-68d4
Current system time: 2013-06-29 22:34:26-08:00


    Input bandwidth utilization  :    0%
    Output bandwidth utilization :    0%
-----------------------------------------------------
PortName                      Status      Weight
-----------------------------------------------------
GigabitEthernet0/0/1          UP          1
GigabitEthernet0/0/2          UP          1
-----------------------------------------------------
The Number of Ports in Trunk : 2
The Number of UP Ports in Trunk : 2
```

**命令**（S2，PDF 第 161 页）

```text
[S2]display stp brief
```

**回显**

```text
 MSTID  Port                        Role  STP State     Protection
0    GigabitEthernet0/0/3        DESI  FORWARDING      NONE
0    Eth-Trunk1                    ROOT  FORWARDING      NONE
```

**命令**（PC，PDF 第 161 页）

```text
PC>ping 10.0.1.2 -t
```

**回显**

```text
Ping 10.0.1.2: 32 data bytes, Press Ctrl_C to break
From 10.0.1.2: bytes=32 seq=1 ttl=128 time=63 ms
From 10.0.1.2: bytes=32 seq=2 ttl=128 time=31 ms
From 10.0.1.2: bytes=32 seq=3 ttl=128 time=31 ms
From 10.0.1.2: bytes=32 seq=4 ttl=128 time=16 ms
From 10.0.1.2: bytes=32 seq=5 ttl=128 time=31 ms
Request timeout!
From 10.0.1.2: bytes=32 seq=7 ttl=128 time=47 ms
From 10.0.1.2: bytes=32 seq=8 ttl=128 time=15 ms
From 10.0.1.2: bytes=32 seq=9 ttl=128 time=31 ms
From 10.0.1.2: bytes=32 seq=10 ttl=128 time=16 ms
```

#### 4. 配置Eth-Trunk 实现链路聚合（静态LACP 模式）

**命令**（S1-Eth-Trunk1，PDF 第 162 页）

```text
[S1-Eth-Trunk1]mode lacp-static
```

**回显**

```text
Error: Error in changing trunk working mode. There is(are) port(s) in the trunk.
```

**命令**（S2-Eth-Trunk1，PDF 第 162 页）

```text
[S2-Eth-Trunk1]mode lacp-static
```

**回显**

```text
Error: Error in changing trunk working mode. There is(are) port(s) in the trunk.
```

**命令**（S1，PDF 第 163 页）

```text
[S1]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
Local:
LAG ID: 1                   WorkingMode: STATIC
Preempt Delay: Disabled     Hash arithmetic: According to SIP-XOR-DIP
System Priority: 32768      System ID: 4c1f-cc55-b90f
Least Active-linknumber: 1  Max Active-linknumber: 8
Operate status: up          Number Of Up Port In Trunk: 3
----------------------------------------------------------------------------
ActorPortName          Status   PortType PortPri PortNo PortKey PortState Weight
GigabitEthernet0/0/2   Selected 1000TG   32768   3      401     10111100  1
GigabitEthernet0/0/1   Selected 1000TG   32768   2      401     10111100  1
GigabitEthernet0/0/5   Selected 1000TG   32768   6      401     10111100  1
Partner:
----------------------------------------------------------------------------
ActorPortName          SysPri   SystemID        PortPri PortNo PortKey PortState
GigabitEthernet0/0/2   32768    4c1f-cc71-68d4  32768   3      401     10111100
GigabitEthernet0/0/1   32768    4c1f-cc71-68d4  32768   2      401     10111100
GigabitEthernet0/0/5   32768    4c1f-cc71-68d4  32768   6      401     10111100
```

**命令**（S1，PDF 第 163 页）

```text
[S1]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
Local:
LAG ID: 1                   WorkingMode: STATIC
Preempt Delay: Disabled     Hash arithmetic: According to SIP-XOR-DIP
System Priority: 100        System ID: 4c1f-cc55-b90f
Least Active-linknumber: 1  Max Active-linknumber: 8
……
```

**命令**（S1，PDF 第 164 页）

```text
[S1]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
Local:
LAG ID: 1                   WorkingMode: STATIC
Preempt Delay: Disabled     Hash arithmetic: According to SIP-XOR-DIP
System Priority: 100        System ID: 4c1f-cc55-b90f
Least Active-linknumber: 1  Max Active-linknumber: 2
Operate status: up          Number Of Up Port In Trunk: 2
----------------------------------------------------------------------------
ActorPortName          Status   PortType PortPri PortNo PortKey PortState Weight
GigabitEthernet0/0/2   Selected 1000TG   100     3      401     10111100  1
GigabitEthernet0/0/1   Selected 1000TG   100     2      401     10111100  1
GigabitEthernet0/0/5   Unselect 1000TG   32768   6      401     10100000  1
Partner:
……
```

**命令**（S1-GigabitEthernet0/0/1，PDF 第 164 页）

```text
[S1-GigabitEthernet0/0/1]display eth-trunk 1
```

**回显**

```text
Eth-Trunk1's state information is:
Local:
LAG ID: 1                   WorkingMode: STATIC
Preempt Delay: Disabled     Hash arithmetic: According to SIP-XOR-DIP
System Priority: 100        System ID: 4c1f-cc27-e139


Least Active-linknumber: 1  Max Active-linknumber: 2
Operate status: up          Number Of Up Port In Trunk: 2
----------------------------------------------------------------------------
ActorPortName          Status   PortType PortPri PortNo PortKey PortState Weight
GigabitEthernet0/0/1   Unselect 1GE      100     2      305     10100010  1
GigabitEthernet0/0/2   Selected 1GE      100     3      305     10111100  1
GigabitEthernet0/0/5   Selected 1GE      32768   6      305     10111100  1
Partner:
……
```

## 第六章 静态路由

### 6.1 静态路由及默认路由基本配置

#### 1． 基本配置

**命令**（R1，PDF 第 167 页）

```text
<R1>ping -c 1 192.168.10.1
```

**回显**

```text
  PING 192.168.10.1: 56  data bytes, press CTRL_C to break
    Reply from 192.168.10.1: bytes=56 Sequence=1 ttl=255 time=510 ms
  --- 192.168.10.1 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 510/510/510 ms
```

**命令**（PC，PDF 第 168 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

**命令**（PC，PDF 第 168 页）

```text
PC>ping 192.168.10.1
```

**回显**

```text
Ping 192.168.10.1: 32 data bytes, Press Ctrl_C to break
From 192.168.10.1: bytes=32 seq=1 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=2 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=3 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=4 ttl=255 time=31 ms
From 192.168.10.1: bytes=32 seq=5 ttl=255 time<1 ms
--- 192.168.10.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/15/31 ms
```

**命令**（R1，PDF 第 168 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0


      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
```

**命令**（R2，PDF 第 169 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Serial0/0/1
      10.0.12.1/32  Direct  0    0           D   10.0.12.1       Serial0/0/1
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      10.0.23.0/24  Direct  0    0           D   10.0.23.2       Serial0/0/0
      10.0.23.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.23.3/32  Direct  0    0           D   10.0.23.3       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R3，PDF 第 169 页）

```text
<R3>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.23.0/24  Direct  0    0           D   10.0.23.3       Serial0/0/1
      10.0.23.2/32  Direct  0    0           D   10.0.23.2       Serial0/0/1
      10.0.23.3/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.20.0/24  Direct  0    0           D   192.168.20.3    Ethernet0/0/0
   192.168.20.3/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
```

#### 2． 实现主机PC-1 与PC-2 之间的通信

**命令**（R1，PDF 第 170 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
   192.168.20.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
```

**命令**（R2，PDF 第 170 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Serial0/0/1
      10.0.12.1/32  Direct  0    0           D   10.0.12.1       Serial0/0/1
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      10.0.23.0/24  Direct  0    0           D   10.0.23.2       Serial0/0/0
      10.0.23.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.23.3/32  Direct  0    0           D   10.0.23.3       Serial0/0/0


      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
  192.168.20.0/24  Static  60   0          RD   10.0.23.3       Serial0/0/0
```

**命令**（R1，PDF 第 171 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0


      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
   192.168.20.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
```

**命令**（R2，PDF 第 172 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Serial0/0/1
      10.0.12.1/32  Direct  0    0           D   10.0.12.1       Serial0/0/1
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      10.0.23.0/24  Direct  0    0           D   10.0.23.2       Serial0/0/0
      10.0.23.2/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.23.3/32  Direct  0    0           D   10.0.23.3       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Static  60   0           D   10.0.12.2       Serial0/0/1
   192.168.20.0/24  Static  60   0          RD   10.0.23.3       Serial0/0/0
```

**命令**（R3，PDF 第 172 页）

```text
<R3>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.23.0/24  Direct  0    0           D   10.0.23.3       Serial0/0/1
      10.0.23.2/32  Direct  0    0           D   10.0.23.2       Serial0/0/1
      10.0.23.3/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Static  60   0           D   10.0.23.2       Serial0/0/1
   192.168.20.0/24  Direct  0    0           D   192.168.20.3    Ethernet0/0/0
   192.168.20.3/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
```

**命令**（PC，PDF 第 172 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=125 time=78 ms


From 192.168.20.20: bytes=32 seq=2 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=3 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=4 ttl=125 time=62 ms
From 192.168.20.20: bytes=32 seq=5 ttl=125 time=63 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 47/59/78 ms
```

#### 3． 实现全网全通来增强网络的可靠性

**命令**（PC，PDF 第 173 页）

```text
PC>ping 192.168.10.1
```

**回显**

```text
Ping 192.168.10.1: 32 data bytes, Press Ctrl_C to break
From 192.168.10.1: bytes=32 seq=1 ttl=255 time<1 ms
From 192.168.10.1: bytes=32 seq=2 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=3 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=4 ttl=255 time=16 ms
From 192.168.10.1: bytes=32 seq=5 ttl=255 time=16 ms
--- 192.168.10.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/12/16 ms
```

**命令**（PC，PDF 第 173 页）

```text
PC>ping 10.0.23.3
```

**回显**

```text
Ping 10.0.23.3: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

**命令**（R1，PDF 第 174 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      10.0.23.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
   192.168.20.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
```

**命令**（R3，PDF 第 174 页）

```text
<R3>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9


Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Static  60   0           D   10.0.23.3       Serial0/0/1
      10.0.23.0/24  Direct  0    0           D   10.0.23.3       Serial0/0/1
      10.0.23.2/32  Direct  0    0           D   10.0.23.2       Serial0/0/1
      10.0.23.3/32  Direct  0    0           D   127.0.0.1       Serial0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Static  60   0           D   10.0.23.3       Serial0/0/1
   192.168.20.0/24  Direct  0    0           D   192.168.20.3    Ethernet0/0/0
   192.168.20.3/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
```

**命令**（PC，PDF 第 175 页）

```text
PC>ping 10.0.23.3
```

**回显**

```text
Ping 10.0.23.3: 32 data bytes, Press Ctrl_C to break
From 10.0.23.3: bytes=32 seq=1 ttl=253 time=47 ms
From 10.0.23.3: bytes=32 seq=2 ttl=253 time=47 ms
From 10.0.23.3: bytes=32 seq=3 ttl=253 time=47 ms
From 10.0.23.3: bytes=32 seq=4 ttl=253 time=47 ms
From 10.0.23.3: bytes=32 seq=5 ttl=253 time=93 ms
--- 10.0.23.3 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 47/56/93 ms
```

#### 4． 使用默认路由实现简单的网络优化

**命令**（R1，PDF 第 175 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0


      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      10.0.23.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
   192.168.20.0/24  Static  60   0          RD   10.0.12.2       Serial0/0/0
```

**命令**（R1，PDF 第 176 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   Static  60   0          RD   10.0.12.2       Serial0/0/0
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial0/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial0/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet0/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet0/0/0
```

**命令**（PC，PDF 第 176 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=125 time=63 ms
From 192.168.20.20: bytes=32 seq=2 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=3 ttl=125 time=31 ms
From 192.168.20.20: bytes=32 seq=4 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=5 ttl=125 time=47 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/47/63 ms
```

**命令**（PC，PDF 第 177 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=125 time=78 ms
From 192.168.20.20: bytes=32 seq=2 ttl=125 time=62 ms
From 192.168.20.20: bytes=32 seq=3 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=4 ttl=125 time=78 ms
From 192.168.20.20: bytes=32 seq=5 ttl=125 time=62 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 47/65/78 ms
```

### 6.2 浮动静态路由及负载均衡

#### 1． 基本配置

**命令**（R1，PDF 第 179 页）

```text
<R1>ping -c 1 10.1.12.1
```

**回显**

```text
  PING 10.1.12.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.12.1: bytes=56 Sequence=1 ttl=255 time=510 ms
  --- 192.168.10.1 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 510/510/510 ms
```

#### 2． 实现两分部间、总部与两分部间的通信

**命令**（R1，PDF 第 180 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.13.0/24  Direct  0    0           D   10.0.13.1       Serial1/0/1
      10.0.13.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      10.0.13.3/32  Direct  0    0           D   10.0.13.3       Serial1/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0          D   192.168.10.1 GigabitEthernet0/0/0
   192.168.10.1/32  Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/0
192.168.20.0/24  Static  60   0          RD   10.0.13.3       Serial1/0/1
```

**命令**（PC，PDF 第 180 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=126 time=31 ms
From 192.168.20.20: bytes=32 seq=2 ttl=126 time=32 ms
From 192.168.20.20: bytes=32 seq=3 ttl=126 time=31 ms
From 192.168.20.20: bytes=32 seq=4 ttl=126 time=62 ms
From 192.168.20.20: bytes=32 seq=5 ttl=126 time=47 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/40/62 ms
```

**命令**（PC，PDF 第 180 页）

```text
PC>tracert 192.168.20.20
```

**回显**

```text
traceroute to 192.168.20.20, 8 hops max
(ICMP), press Ctrl+C to stop
 1  192.168.10.1   16 ms  15 ms  16 ms
 2  10.0.13.3   47 ms  15 ms  31 ms
 3  192.168.20.20   47 ms  47 ms  16 ms
```

**命令**（R3，PDF 第 180 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib


----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.13.0/24  Direct  0    0           D   10.0.13.3       Serial1/0/1
      10.0.13.1/32  Direct  0    0           D   10.0.13.1       Serial1/0/1
      10.0.13.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      10.0.23.0/24  Direct  0    0           D   10.0.23.3       Serial1/0/0
      10.0.23.2/32  Direct  0    0           D   10.0.23.2       Serial1/0/0
      10.0.23.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Static  60   0          RD   10.0.13.1       Serial0/0/1
   192.168.20.0/24  Direct  0    0          D   192.168.20.1 GigabitEthernet0/0/0
   192.168.20.1/32  Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/0
```

**命令**（PC，PDF 第 181 页）

```text
PC>ping 192.168.10.10
```

**回显**

```text
Ping 192.168.10.10: 32 data bytes, Press Ctrl_C to break
From 192.168.10.10: bytes=32 seq=1 ttl=126 time=32 ms
From 192.168.10.10: bytes=32 seq=2 ttl=126 time=31 ms
From 192.168.10.10: bytes=32 seq=3 ttl=126 time=46 ms
From 192.168.10.10: bytes=32 seq=4 ttl=126 time=31 ms
From 192.168.10.10: bytes=32 seq=5 ttl=126 time=16 ms
--- 192.168.10.10 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/31/46 ms
```

**命令**（PC，PDF 第 181 页）

```text
PC>tracert 192.168.10.10
```

**回显**

```text
traceroute to 192.168.10.10, 8 hops max
(ICMP), press Ctrl+C to stop
 1  192.168.20.1   16 ms  <1 ms  15 ms
 2  10.0.13.1   47 ms  16 ms  31 ms
 3  192.168.10.10   31 ms  31 ms  16 ms
```

**命令**（R2，PDF 第 181 页）

```text
[R2]ping 192.168.10.10
```

**回显**

```text
  PING 192.168.10.10: 56  data bytes, press CTRL_C to break


    Reply from 192.168.10.10: bytes=56 Sequence=1 ttl=127 time=50 ms
    Reply from 192.168.10.10: bytes=56 Sequence=2 ttl=127 time=40 ms
    Reply from 192.168.10.10: bytes=56 Sequence=3 ttl=127 time=30 ms
    Reply from 192.168.10.10: bytes=56 Sequence=4 ttl=127 time=50 ms
    Reply from 192.168.10.10: bytes=56 Sequence=5 ttl=127 time=60 ms
  --- 192.168.10.10 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 30/46/60 ms
```

**命令**（R2，PDF 第 182 页）

```text
[R2]ping 192.168.20.20
```

**回显**

```text
  PING 192.168.20.20: 56  data bytes, press CTRL_C to break
    Reply from 192.168.20.20: bytes=56 Sequence=1 ttl=127 time=40 ms
    Reply from 192.168.20.20: bytes=56 Sequence=2 ttl=127 time=40 ms
    Reply from 192.168.20.20: bytes=56 Sequence=3 ttl=127 time=50 ms
    Reply from 192.168.20.20: bytes=56 Sequence=4 ttl=127 time=40 ms
Reply from 192.168.20.20: bytes=56 Sequence=5 ttl=127 time=10 ms
  --- 192.168.20.20 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 10/36/50 ms
```

#### 3． 配置浮动静态路由实现路由备份

**命令**（R1，PDF 第 182 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial1/0/0


      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial1/0/0
      10.0.13.0/24  Direct  0    0           D   10.0.13.1       Serial1/0/1
      10.0.13.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      10.0.13.3/32  Direct  0    0           D   10.0.13.3       Serial1/0/1
      10.0.23.0/24  Static  60   0          RD   10.0.12.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0          D   192.168.10.1 GigabitEthernet0/0/0
   192.168.10.1/32  Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/0
   192.168.20.0/24  Static  60   0          RD   10.0.13.3       Serial0/0/1
```

**命令**（R1，PDF 第 183 页）

```text
[R1]display ip routing-table protocol static
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : Static
         Destinations : 1        Routes : 2        Configured Routes : 2
Static routing table status : <Active>
         Destinations : 1        Routes : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   192.168.20.0/24  Static  60   0          RD   10.0.13.3       Serial1/0/1
Static routing table status : <Inactive>
         Destinations : 1        Routes : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   192.168.20.0/24  Static  100  0          R    10.0.12.2       Serial1/0/0
```

**命令**（R1，PDF 第 184 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial1/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial1/0/0
      10.0.23.0/24  Static  60   0          RD   10.0.12.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0          D   192.168.10.1 GigabitEthernet0/0/0
   192.168.10.1/32  Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/0
192.168.20.0/24  Static  100  0          RD   10.0.12.2       Serial1/0/0
```

**命令**（R1，PDF 第 184 页）

```text
[R1]display ip routing-table protocol static
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : Static
         Destinations : 1        Routes : 2        Configured Routes : 2
Static routing table status : <Active>
         Destinations : 1        Routes : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   192.168.20.0/24  Static  100  0          RD   10.0.12.2       Serial1/0/0
Static routing table status : <Inactive>
         Destinations : 1        Routes : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   192.168.20.0/24  Static  60   0               10.0.13.3       Unknown
```

**命令**（PC，PDF 第 184 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=125 time=63 ms
From 192.168.20.20: bytes=32 seq=2 ttl=125 time=31 ms
From 192.168.20.20: bytes=32 seq=3 ttl=125 time=47 ms
From 192.168.20.20: bytes=32 seq=4 ttl=125 time=46 ms
From 192.168.20.20: bytes=32 seq=5 ttl=125 time=62 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted


  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/49/63 ms
```

**命令**（PC，PDF 第 185 页）

```text
PC>tracert 192.168.20.20
```

**回显**

```text
traceroute to 192.168.20.20, 8 hops max
(ICMP), press Ctrl+C to stop
 1  192.168.10.1   <1 ms  <1 ms  31 ms
 2  10.1.12.2   32 ms  31 ms  15 ms
 3  10.1.23.3   62 ms  47 ms  47 ms
 4  192.168.20.20   62 ms  47 ms  31 ms
```

#### 4． 通过负载均衡实现网络优化

**命令**（R1，PDF 第 185 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 13
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Serial1/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.0.12.2/32  Direct  0    0           D   10.0.12.2       Serial1/0/0
      10.0.13.0/24  Direct  0    0           D   10.0.13.1       Serial1/0/1
      10.0.13.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      10.0.13.3/32  Direct  0    0           D   10.0.13.3       Serial1/0/1
      10.0.23.0/24  Static  60   0          RD   10.0.12.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.10.0/24  Direct  0    0         D   192.168.10.1  GigabitEthernet0/0/0


   192.168.10.1/32  Direct  0    0         D   127.0.0.1     GigabitEthernet0/0/0
192.168.20.0/24  Static  60   0          RD   10.0.13.3       Serial1/0/1
Static  60   0          RD   10.0.12.2       Serial1/0/0
```

**命令**（PC，PDF 第 186 页）

```text
PC>ping 192.168.20.20
```

**回显**

```text
Ping 192.168.20.20: 32 data bytes, Press Ctrl_C to break
From 192.168.20.20: bytes=32 seq=1 ttl=126 time=31 ms
From 192.168.20.20: bytes=32 seq=2 ttl=126 time=31 ms
From 192.168.20.20: bytes=32 seq=3 ttl=126 time=32 ms
From 192.168.20.20: bytes=32 seq=4 ttl=126 time=47 ms
From 192.168.20.20: bytes=32 seq=5 ttl=126 time=31 ms
--- 192.168.20.20 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/34/47 ms
```

## 第七章 RIP

### 7.1 RIP 路由协议基本配置

#### 1． 基本配置

**命令**（R1，PDF 第 188 页）

```text
[R1]ping -c 1 10.0.12.2
```

**回显**

```text
  PING 10.0.12.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=50 ms
  --- 10.0.12.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/50/50 ms
```

#### 2． 使用RIPv1 搭建网络

**命令**（R1，PDF 第 189 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
Destinations : 7        Routes : 7
Destination/Mask   Proto Pre   Cost   Flags NextHop        Interface
10.0.1.0/24       Direct   0    0         D   10.0.1.1        LoopBack0
10.0.1.1/32       Direct   0    0         D   127.0.0.1       LoopBack0
10.0.2.0/24        RIP      100   1         D    10.0.12.2      Ethernet0/0/0
10.0.12.0/24      Direct   0     0         D   10.0.12.1       Ethernet0/0/0
10.0.12.1/32      Direct   0     0         D   127.0.0.1       Ethernet0/0/0
127.0.0.0/8       Direct   0     0         D   127.0.0.1       InLoopBack0
127.0.0.1/32      Direct   0     0         D   127.0.0.1       InLoopBack0
```

**命令**（R2，PDF 第 189 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
Destinations : 7        Routes : 7
Destination/Mask   Proto Pre   Cost   Flags   NextHop     Interface
10.0.1.0/24        RIP     100   1      D   10.0.12.1       Ethernet0/0/0
10.0.2.0/24        Direct  0     0      D   10.0.2.2        LoopBack0
10.0.2.2/32        Direct  0     0      D   127.0.0.1       LoopBack0
10.0.12.0/24       Direct  0     0      D   10.0.12.2       Ethernet0/0/0
10.0.12.2/32       Direct  0     0      D   127.0.0.1       Ethernet0/0/0
127.0.0.0/8        Direct  0     0      D   127.0.0.1       InLoopBack0
127.0.0.1/32       Direct  0     0      D   127.0.0.1       InLoopBack0
```

**命令**（R1，PDF 第 189 页）

```text
[R1]ping 10.0.2.2
```

**回显**

```text
  PING 10.0.2.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.2.2: bytes=56 Sequence=1 ttl=255 time=1 ms
    Reply from 10.0.2.2: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 10.0.2.2: bytes=56 Sequence=3 ttl=255 time=10 ms
    Reply from 10.0.2.2: bytes=56 Sequence=4 ttl=255 time=20 ms
    Reply from 10.0.2.2: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 10.0.2.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/10/20 ms
```

**命令**（R1，PDF 第 190 页）

```text
<R1>terminal debugging
```

**回显**

```text
Info: Current terminal debugging is on.
```

**命令**（R1，PDF 第 190 页）

```text
<R1>terminal monitor
```

**回显**

```text
Info: Current terminal monitor is on.
```

**命令**（R1，PDF 第 190 页）

```text
<R1>debugging rip 1 event
```

**回显**

```text
Dec  7 2012 11:21:18.690.1-08:00 R1 RIP/7/DBG: 25: 4379: RIP 1: Periodic timer
expired for interface Ethernet0/0/0 (10.0.12.1) and its added to periodic update
queue
Dec  7 2012 11:21:18.690.2-08:00 R1 RIP/7/DBG: 25: 4707: RIP 1: Interface Ethern
et0/0/0 (10.0.12.1) is deleted from the periodic update queue
```

**命令**（R1，PDF 第 190 页）

```text
<R1>undo debugging all
```

**回显**

```text
Info: All possible debugging has been turned off.
```

#### 3． 使用RIPv2 搭建网络

**命令**（R1，PDF 第 191 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto   Pre   Cost   Flags   NextHop         Interface
10.0.1.0/24        Direct   0     0          D   10.0.1.1        LoopBack0
10.0.1.1/32        Direct   0     0          D   127.0.0.1       LoopBack0
10.0.2.0/24        RIP      100   1          D   10.0.12.2       Ethernet0/0/0
10.0.12.0/24       Direct   0     0          D   10.0.12.1       Ethernet0/0/0
10.0.12.1/32       Direct   0     0          D   127.0.0.1       Ethernet0/0/0
127.0.0.0/8        Direct   0     0          D   127.0.0.1       InLoopBack0
127.0.0.1/32       Direct   0     0          D   127.0.0.1       InLoopBack0
```

**命令**（R2，PDF 第 191 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre   Cost    Flags  NextHop         Interface
10.0.1.0/24          RIP      100   1          D   10.0.12.1       Ethernet0/0/0
10.0.2.0/24          Direct   0     0          D   10.0.2.2        LoopBack0
10.0.2.2/32          Direct   0     0          D   127.0.0.1       LoopBack0
10.0.12.0/24         Direct   0     0          D   10.0.12.2       Ethernet0/0/0
10.0.12.2/32         Direct   0     0          D   127.0.0.1       Ethernet0/0/0
127.0.0.0/8          Direct   0     0          D   127.0.0.1       InLoopBack0
127.0.0.1/32         Direct   0     0          D   127.0.0.1       InLoopBack0
```

**命令**（R1，PDF 第 192 页）

```text
[R1]ping 10.0.2.2
```

**回显**

```text
  PING 10.0.2.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.2.2: bytes=56 Sequence=1 ttl=255 time=50 ms
    Reply from 10.0.2.2: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 10.0.2.2: bytes=56 Sequence=3 ttl=255 time=40 ms
    Reply from 10.0.2.2: bytes=56 Sequence=4 ttl=255 time=30 ms
    Reply from 10.0.2.2: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 10.0.2.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 10/28/50 ms
```

**命令**（R1，PDF 第 192 页）

```text
<R1>debugging rip 1
```

**回显**

```text
Dec  7 2012 11:37:47.620.3-08:00 R1 RIP/7/DBG: 6: 12247: Packet: Version 2, Cmd
response, Length 24
Dec  7 2012 11:37:47.620.4-08:00 R1 RIP/7/DBG: 6: 12315: Dest 10.0.2.0/24, Nexth
op 0.0.0.0, Cost 1, Tag 0
Dec  7 2012 11:37:48.470.1-08:00 R1 RIP/7/DBG: 6: 12176: RIP 1: Sending v2 respo
nse on Ethernet0/0/0 from 10.0.12.1 with 2 RTEs
Dec  7 2012 11:37:48.470.2-08:00 R1 RIP/7/DBG: 6: 12227: RIP 1: Sending response
 on interface Ethernet0/0/0 from 10.0.12.1 to 224.0.0.9
```

### 7.2 配置RIPv2 的认证

#### 1． 基本配置

**命令**（R1，PDF 第 194 页）

```text
[R1]ping -c 1 10.0.12.2
```

**回显**

```text
  PING 10.0.12.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=50 ms
  --- 10.0.12.2 ping statistics ---


    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/50/50 ms
```

**命令**（R1，PDF 第 195 页）

```text
[R1]ping -c 1 192.168.10.10
```

**回显**

```text
  PING 192.168.10.10: 56  data bytes, press CTRL_C to break
    Reply from 192.168.10.10: bytes=56 Sequence=1 ttl=128 time=30 ms
  --- 192.168.10.10 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/30/30 ms
```

#### 2． 搭建RIP 网络

**命令**（R1，PDF 第 195 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
Destinations : 8        Routes : 8
Destination/Mask  Proto   Pre  Cost  Flags NextHop    Interface
   10.0.12.0/24    Direct  0    0      D     10.0.12.1   GigabitEthernet0/0/1
   127.0.0.0/8     Direct  0    0      D     127.0.0.1   InLoopBack0
   127.0.0.1/32    Direct  0    0    D   127.0.0.1      InLoopBack0
   192.168.10.0/24 Direct  0   0    D   192.168.10.1  GigabitEthernet0/0/0
   192.168.10.1/32  Direct 0   0    D   127.0.0.1      GigabitEthernet0/0/0
   192.168.20.0/24  RIP    100 1    D   10.0.12.2      GigabitEthernet0/0/1
```

**命令**（R2-rip-1，PDF 第 195 页）

```text
[R2-rip-1]display ip routing-table
```

**回显**

```text


Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
Destinations : 8        Routes : 8
Destination/Mask Proto  Pre  Cost Flags NextHop      Interface
   10.0.12.0/24  Direct  0    0     D   10.0.12.2       GigabitEthernet0/0/1
   127.0.0.0/8   Direct  0    0     D   127.0.0.1       InLoopBack0
   127.0.0.1/32  Direct  0    0     D   127.0.0.1       InLoopBack0
   192.168.10.0/24  RIP  100  1     D   10.0.12.1       GigabitEthernet0/0/1
   192.168.20.0/24  Direct  0  0    D   192.168.20.1   GigabitEthernet0/0/0
  192.168.20.1/32  Direct  0  0    D   127.0.0.1       GigabitEthernet0/0/0
```

#### 3． 模拟网络攻击

**命令**（R3-rip-1，PDF 第 196 页）

```text
[R3-rip-1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
Destinations : 5       Routes : 5
Destination/Mask Proto  Pre  Cost Flags NextHop      Interface
   10.0.12.0/24  Direct  0    0     D   10.0.12.2       GigabitEthernet0/0/0
   127.0.0.0/8   Direct  0    0     D   127.0.0.1       InLoopBack0
   127.0.0.1/32  Direct  0    0     D   127.0.0.1       InLoopBack0
   192.168.10.0/24  RIP  100  1     D   10.0.12.1       GigabitEthernet0/0/0
   192.168.20.0/24  RIP  100  1     D   10.0.12.2       GigabitEthernet0/0/0
```

**命令**（R3，PDF 第 196 页）

```text
[R3]ping  -c 100000 192.168.10.10
```

**回显**

```text
  PING 192.168.20.1: 56 data bytes, press CTRL_C to break
    Reply from 192.168.10.10: bytes=56 Sequence=1 ttl=255 time=480 ms
    Reply from 192.168.10.10: bytes=56 Sequence=2 ttl=255 time=170 ms


    Reply from 192.168.10.10: bytes=56 Sequence=3 ttl=255 time=130 ms
    Reply from 192.168.10.10: bytes=56 Sequence=4 ttl=255 time=30 ms
    Reply from 192.168.10.10: bytes=56 Sequence=5 ttl=255 time=70 ms
    Reply from 192.168.10.10: bytes=56 Sequence=6 ttl=255 time=60 ms
```

**命令**（R1，PDF 第 197 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Destination/Mask Proto Pre Cost Flags NextHop     Interface
……
  192.168.20.0/24  RIP 100  1     D   10.0.12.2       GigabitEthernet0/0/1



        RIP  100  1     D   10.0.12.3       GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 197 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Destination/Mask Proto Pre Cost Flags NextHop     Interface
……
   192.168.10.0/24  RIP     100  1      D   10.0.12.1     GigabitEthernet0/0/1

              RIP     100  1      D   10.0.12.3     GigabitEthernet0/0/1
```

#### 4． 配置RIPv2 简单验证

**命令**（R1，PDF 第 198 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Destination/Mask  Proto   Pre  Cost  Flags NextHop    Interface
   10.0.12.0/24    Direct  0    0    D     10.0.12.1   GigabitEthernet0/0/1
   127.0.0.0/8     Direct  0    0    D     127.0.0.1   InLoopBack0
   127.0.0.1/32    Direct  0    0    D   127.0.0.1     InLoopBack0
   192.168.10.0/24 Direct  0   0    D   192.168.10.1  GigabitEthernet0/0/0
   192.168.10.1/32  Direct 0   0    D   127.0.0.1      GigabitEthernet0/0/0
   192.168.20.0/24  RIP    100 1    D   10.0.12.2      GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 198 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Destination/Mask Proto  Pre  Cost Flags NextHop      Interface
   10.0.12.0/24  Direct  0    0     D   10.0.12.2       GigabitEthernet0/0/1
   127.0.0.0/8   Direct  0    0     D   127.0.0.1       InLoopBack0
   127.0.0.1/32  Direct  0    0     D   127.0.0.1       InLoopBack0
   192.168.10.0/24  RIP  100  1     D   10.0.12.1       GigabitEthernet0/0/1
   192.168.20.0/24  Direct  0  0    D   192.168.20.1   GigabitEthernet0/0/0
  192.168.20.1/32  Direct  0  0    D   127.0.0.1       GigabitEthernet0/0/0
```

### 7.3 RIP 路由协议的汇总

#### 1． 基本配置

**命令**（R1，PDF 第 202 页）

```text
<R1>ping -c 1 192.168.12.2
```

**回显**

```text
  PING 192.168.12.2: 56  data bytes, press CTRL_C to break
    Reply from 192.168.12.2: bytes=56 Sequence=1 ttl=255 time=30 ms

  --- 192.168.12.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 30/30/30 ms
```

#### 2． 配置RIPv1 协议

**命令**（R1，PDF 第 202 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.0.0.0/8   RIP     100  2           D   192.168.12.2    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.12.0/24  Direct  0    0           D   192.168.12.1    Serial1/0/0
   192.168.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0


   192.168.12.2/32  Direct  0    0           D   192.168.12.2    Serial1/0/0
   192.168.23.0/24  RIP     100  1           D   192.168.12.2    Serial1/0/0
```

**命令**（R2，PDF 第 203 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.0.0.0/8   RIP     100  1           D   192.168.23.3    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.12.0/24  Direct  0    0           D   192.168.12.2    Serial1/0/1
   192.168.12.1/32  Direct  0    0           D   192.168.12.1    Serial1/0/1
   192.168.12.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
   192.168.23.0/24  Direct  0    0           D   192.168.23.2    Serial1/0/0
   192.168.23.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
   192.168.23.3/32  Direct  0    0           D   192.168.23.3    Serial1/0/0
```

**命令**（R3，PDF 第 203 页）

```text
<R3>display default-parameter rip
```

**回显**

```text
-------------------------------------------
 Protocol Level Default Configurations
--------------------------------------------
       RIP version   : 1
       Preference    : 100


       Checkzero     : Enabled
       Default-cost  : 0
       Auto Summary  : Enabled
       Host-route    : Enabled
……
```

#### 3． 配置RIPv2 自动汇总

**命令**（R1，PDF 第 204 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public


         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.3.0.0/24  RIP     100  2           D   192.168.12.2    Serial1/0/0
        3.3.1.0/24  RIP     100  2           D   192.168.12.2    Serial1/0/0
        3.3.2.0/24  RIP     100  2           D   192.168.12.2    Serial1/0/0
        3.3.3.0/24  RIP     100  2           D   192.168.12.2    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1      InLoopBack0
……
```

**命令**（R2，PDF 第 205 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.3.0.0/24  RIP     100  1           D   192.168.23.3    Serial1/0/0
        3.3.1.0/24  RIP     100  1           D   192.168.23.3    Serial1/0/0
        3.3.2.0/24  RIP     100  1           D   192.168.23.3    Serial1/0/0
        3.3.3.0/24  RIP     100  1           D   192.168.23.3    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
……
```

**命令**（R1，PDF 第 205 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public


         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.0.0.0/8   RIP     100  2           D   192.168.12.2    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
……
```

**命令**（R2，PDF 第 206 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.0.0.0/8   RIP     100  1           D   192.168.23.3    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
……
```

#### 4． 配置RIPv2 手动汇总

**命令**（R1，PDF 第 206 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.3.0.0/22  RIP     100  2           D   192.168.12.2    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.12.0/24  Direct  0    0           D   192.168.12.1    Serial1/0/0
   192.168.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
   192.168.12.2/32  Direct  0    0           D   192.168.12.2    Serial1/0/0
   192.168.23.0/24  RIP     100  1           D   192.168.12.2    Serial1/0/0
```

**命令**（R2，PDF 第 206 页）

```text
<R2>display ip routing-table
```

**回显**

```text


Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        3.3.0.0/22  RIP     100  1           D   192.168.23.3    Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.12.0/24  Direct  0    0           D   192.168.12.2    Serial1/0/1
   192.168.12.1/32  Direct  0    0           D   192.168.12.1    Serial1/0/1
   192.168.12.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
   192.168.23.0/24  Direct  0    0           D   192.168.23.2    Serial1/0/0
   192.168.23.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
   192.168.23.3/32  Direct  0    0           D   192.168.23.3    Serial1/0/0
```

### 7.4 配置RIP 的版本兼容、定时器及协议优先级

#### 1． 基本配置

**命令**（R1，PDF 第 208 页）

```text
[R1]ping -c 1 10.0.12.2
```

**回显**

```text


  PING 10.0.12.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=50 ms
  --- 10.0.12.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/50/50 ms
```

#### 2． 配置RIP 协议的版本兼容

**命令**（R1，PDF 第 209 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto   Pre  Cost Flags NextHop    Interface
   10.0.12.0/24     Direct  0    0     D     10.0.12.1    GigabitEthernet0/0/0
   10.0.12.1/32     Direct  0    0     D     127.0.0.1    GigabitEthernet0/0/0
   127.0.0.0/8      Direct  0    0     D     127.0.0.1    InLoopBack0
   127.0.0.1/32     Direct  0    0     D   127.0.0.1      InLoopBack0
   192.168.10.0/24  Direct 0    0     D   192.168.10.1   GigabitEthernet0/0/1
   192.168.10.1/32  Direct 0    0     D   127.0.0.1       GigabitEthernet0/0/1
   192.168.20.0/24  RIP    100  1     D   10.0.12.2       GigabitEthernet0/0/0
```

**命令**（R2，PDF 第 209 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask  Proto  Pre  Cost  Flags NextHop        Interface


   10.0.12.0/24     Direct  0    0    D     10.0.12.2      GigabitEthernet0/0/0
   10.0.12.2/32     Direct  0    0    D     127.0.0.1      GigabitEthernet0/0/0
127.0.0.0/8      Direct  0    0    D     127.0.0.1      InLoopBack0
   127.0.0.1/32     Direct  0    0    D     127.0.0.1      InLoopBack0
   192.168.20.0/24  Direct  0   0    D     192.168.20.1   GigabitEthernet0/0/1
   192.168.20.1/32  Direct  0   0    D     127.0.0.1       GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 210 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto Pre  Cost  Flags NextHop     Interface
   10.0.12.0/24     Direct  0    0     D   10.0.12.2     GigabitEthernet0/0/0


   10.0.12.2/32     Direct  0    0     D   127.0.0.1     GigabitEthernet0/0/0
   127.0.0.0/8      Direct  0    0     D   127.0.0.1     InLoopBack0
   127.0.0.1/32     Direct  0    0     D   127.0.0.1     InLoopBack0
   192.168.10.0/24  RIP  100  1       D   10.0.12.1     GigabitEthernet0/0/0
   192.168.20.0/24  Direct  0    0    D   192.168.20.1 GigabitEthernet0/0/1
   192.168.20.1/32  Direct  0    0    D   127.0.0.1     GigabitEthernet0/0/1
```

#### 3． 配置RIP 的定时器

**命令**（R2，PDF 第 211 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop     Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2    GigabitEthernet0/0/0
      10.0.12.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1     InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1     InLoopBack0


   192.168.10.0/24  RIP     100  1           D   10.0.12.1   GigabitEthernet0/0/0
   192.168.20.0/24  Direct  0    0          D   192.168.20.1 GigabitEthernet0/0/1
192.168.20.1/32  Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 212 页）

```text
[R2]display rip 1 database
```

**回显**

```text
Advertisement State : [A] - Advertised
```

**命令**（I，PDF 第 212 页）

```text
[I] - Not Advertised/Withdraw
```

**回显**

```text
 ---------------------------------------------------
   10.0.0.0/8, cost 0, ClassfulSumm
   10.0.12.0/24, cost 0, [A], Rip-interface
   192.168.10.0/24, cost 1, ClassfulSumm
   192.168.10.0/24, cost 1, [A], nexthop 10.0.12.1
   192.168.20.0/24, cost 0, ClassfulSumm
192.168.20.0/24, cost 0, [A], Rip-interface
```

**命令**（R2，PDF 第 212 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto  Pre  Cost  Flags NextHop   Interface
   10.0.12.0/24     Direct  0    0      D   10.0.12.2   GigabitEthernet0/0/0
   10.0.12.2/32     Direct  0    0      D   127.0.0.1    GigabitEthernet0/0/0
   127.0.0.0/8      Direct  0    0      D   127.0.0.1     InLoopBack0
   127.0.0.1/32     Direct  0    0      D   127.0.0.1     InLoopBack0
   192.168.20.0/24  Direct  0    0     D   192.168.20.1  GigabitEthernet0/0/1
  192.168.20.1/32  Direct  0    0     D   127.0.0.1      GigabitEthernet0/0/1
```

**命令**（I，PDF 第 212 页）

```text
[I] - Not Advertised/Withdraw
```

**回显**

```text
 ---------------------------------------------------
   10.0.0.0/8, cost 0, ClassfulSumm
   10.0.12.0/24, cost 0, [A], Rip-interface
   192.168.10.0/24, cost 16, ClassfulSumm
   192.168.10.0/24, cost 16, [I], nexthop 10.0.12.1


   192.168.20.0/24, cost 0, ClassfulSumm
192.168.20.0/24, cost 0, [A], Rip-interface
```

**命令**（R2，PDF 第 213 页）

```text
[R2]display rip 1 database
```

**回显**

```text
 ---------------------------------------------------
 Advertisement State : [A] - Advertised
```

**命令**（I，PDF 第 213 页）

```text
[I] - Not Advertised/Withdraw
```

**回显**

```text
 ---------------------------------------------------
   10.0.0.0/8, cost 0, ClassfulSumm
   10.0.12.0/24, cost 0, [A], Rip-interface
   192.168.20.0/24, cost 0, ClassfulSumm
   192.168.20.0/24, cost 0, [A], Rip-interface
```

**命令**（R1，PDF 第 213 页）

```text
[R1]display rip
```

**回显**

```text
Public VPN-instance
    RIP process : 1
       RIP version   : 2
       Preference    : 100
       Checkzero     : Enabled
       Default-cost  : 0
       Summary       : Enabled
       Host-route    : Enabled
       Maximum number of balanced paths : 32
       Update time   : 20 sec              Age time : 120 sec
       Garbage-collect time : 60 sec
       Graceful restart  : Disabled
       BFD               : Disabled
……
```

#### 4． 配置RIP 协议优先级

**命令**（R1，PDF 第 214 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto   Pre  Cost      Flags NextHop         Interface
   10.0.12.0/24     Direct  0    0      D   10.0.12.1    GigabitEthernet0/0/0
   10.0.12.1/32     Direct  0    0      D   127.0.0.1    GigabitEthernet0/0/0
   127.0.0.0/8      Direct  0    0      D   127.0.0.1    InLoopBack0
   127.0.0.1/32     Direct  0    0      D   127.0.0.1    InLoopBack0
   192.168.10.0/24  Direct  0    0     D   192.168.10.1  GigabitEthernet0/0/1
   192.168.10.1/32  Direct  0    0     D   127.0.0.1     GigabitEthernet0/0/1
   192.168.20.0/24  RIP     100   1     D   10.0.12.2     GigabitEthernet0/0/0
```

**命令**（R1-rip-1，PDF 第 214 页）

```text
[R1-rip-1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto   Pre  Cost  Flags NextHop   Interface
   10.0.12.0/24     Direct  0    0      D   10.0.12.1    GigabitEthernet0/0/0
   10.0.12.1/32     Direct  0    0      D   127.0.0.1    GigabitEthernet0/0/0
   127.0.0.0/8      Direct  0    0      D   127.0.0.1    InLoopBack0
   127.0.0.1/32     Direct  0    0      D   127.0.0.1    InLoopBack0
   192.168.10.0/24  Direct  0    0     D   192.168.10.1  GigabitEthernet0/0/1
   192.168.10.1/32  Direct  0    0     D   127.0.0.1     GigabitEthernet0/0/1
   192.168.20.0/24  RIP     90   1     D   10.0.12.2      GigabitEthernet0/0/0
```

### 7.5 配置RIP 抑制接口及单播更新

#### 1． 基本配置

**命令**（R1，PDF 第 216 页）

```text
[R1]ping -c 1 172.16.1.1
```

**回显**

```text


  PING 172.16.1.1: 56  data bytes, press CTRL_C to break
    Reply from 172.16.1.1: bytes=56 Sequence=1 ttl=128 time=50 ms
  --- 172.16.1.1 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 50/50/50 ms
```

#### 2． 搭建基础的RIP 网络

**命令**（R1，PDF 第 217 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8      Direct   0    0         D   127.0.0.1       InLoopBack0
   127.0.0.1/32     Direct   0    0         D   127.0.0.1       InLoopBack0
   172.16.1.0/24    Direct   0    0         D   172.16.1.254 GigabitEthernet0/0/1
   172.16.1.254/32  Direct   0    0        D   127.0.0.1     GigabitEthernet0/0/1
   172.16.2.0/24    RIP       100  1        D   172.16.1.100 GigabitEthernet0/0/1
   192.168.1.0/24   RIP       100  1        D   172.16.1.200 GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 217 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8     Direct   0    0           D   127.0.0.1        InLoopBack0


   127.0.0.1/32    Direct   0    0           D   127.0.0.1        InLoopBack0
   172.16.1.0/24   Direct   0    0           D   172.16.1.100     Ethernet1/0/1
   172.16.1.100/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/1
   172.16.2.0/24    Direct  0    0          D   172.16.2.254      Ethernet1/0/0
   172.16.2.254/32  Direct  0    0          D   127.0.0.1         Ethernet1/0/0
   192.168.1.0/24   RIP      100  1          D   172.16.1.200     Ethernet1/0/1
```

**命令**（R3，PDF 第 218 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8     Direct   0    0           D   127.0.0.1         InLoopBack0
   127.0.0.1/32    Direct   0    0           D   127.0.0.1         InLoopBack0
   172.16.1.0/24   Direct   0    0           D   172.16.1.200     Ethernet1/0/1
   172.16.1.200/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/1
   172.16.2.0/24    RIP      100  1          D   172.16.1.100     Ethernet1/0/1
   192.168.1.0/24   Direct   0    0          D   192.168.1.254    Ethernet1/0/0
   192.168.1.254/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/0
```

#### 3． 配置RIP 抑制接口，优化公司网络

**命令**（R1-rip-1，PDF 第 219 页）

```text
[R1-rip-1]display rip 1
```

**回显**

```text
Public VPN-instance
    RIP process : 1
……
       BFD               : Disabled
       Silent-interfaces :
       GigabitEthernet0/0/1
       Default-route : Disabled
……
```

#### 4． 配置RIP 单播更新，恢复网络通信

**命令**（R1，PDF 第 220 页）

```text
[R1]display IP routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8       Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32      Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32 Direct  0    0          D   127.0.0.1       InLoopBack0
172.16.1.0/24       Direct  0    0          D   172.16.1.254 GigabitEthernet0/0/1
172.16.1.254/32     Direct   0    0         D   127.0.0.1    GigabitEthernet0/0/1
172.16.1.255/32     Direct   0    0         D   127.0.0.1    GigabitEthernet0/0/1
255.255.255.255/32  Direct   0    0         D   127.0.0.1   InLoopBack0
```

**命令**（R1-rip-1，PDF 第 220 页）

```text
[R1-rip-1]display rip 1
```

**回显**

```text
Public VPN-instance
    RIP process : 1
……
       172.16.0.0
       Configured peers :
       172.16.1.200       172.16.1.100


       Number of routes in database : 4
……
```

**命令**（R2，PDF 第 221 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8     Direct   0    0           D   127.0.0.1        InLoopBack0
   127.0.0.1/32    Direct   0    0           D   127.0.0.1        InLoopBack0
   172.16.1.0/24   Direct   0    0           D   172.16.1.100     Ethernet1/0/1
   172.16.1.100/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/1
   172.16.2.0/24    Direct  0    0          D   172.16.2.254      Ethernet1/0/0
   172.16.2.254/32  Direct  0    0          D   127.0.0.1         Ethernet1/0/0
   192.168.1.0/24   RIP      100  1          D   172.16.1.200     Ethernet1/0/1
```

**命令**（R3，PDF 第 221 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------


Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8     Direct   0    0           D   127.0.0.1         InLoopBack0
   127.0.0.1/32    Direct   0    0           D   127.0.0.1         InLoopBack0
   172.16.1.0/24   Direct   0    0           D   172.16.1.200     Ethernet1/0/1
   172.16.1.200/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/1
   172.16.2.0/24    RIP      100  1          D   172.16.1.100     Ethernet1/0/1
   192.168.1.0/24   Direct   0    0          D   192.168.1.254    Ethernet1/0/0
   192.168.1.254/32 Direct  0    0           D   127.0.0.1         Ethernet1/0/0
```

#### 5． 验证另一种抑制接口方式

**命令**（R1-rip-1，PDF 第 222 页）

```text
[R1-rip-1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 5        Routes : 5
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
    127.0.0.0/8     Direct  0    0           D   127.0.0.1       InLoopBack0
    127.0.0.1/32    Direct  0    0           D   127.0.0.1       InLoopBack0
    172.16.1.0/24   Direct  0    0           D  172.16.1.254 GigabitEthernet0/0/1
    172.16.1.254/32 Direct  0    0          D  127.0.0.1     GigabitEthernet0/0/1
    172.16.2.0/24   RIP      100  1          D 172.16.1.100  GigabitEthernet0/0/1
```

**命令**（R2，PDF 第 222 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib


---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
    127.0.0.0/8      Direct  0    0           D   127.0.0.1        InLoopBack0
    127.0.0.1/32     Direct  0    0           D   127.0.0.1        InLoopBack0
    172.16.1.0/24    Direct  0    0           D   172.16.1.100    Ethernet1/0/1
    172.16.1.100/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/1
    172.16.2.0/24    Direct  0    0           D   172.16.2.254    Ethernet1/0/0
    172.16.2.254/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
```

**命令**（R1-rip-1，PDF 第 223 页）

```text
[R1-rip-1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 5        Routes : 5
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
   127.0.0.0/8      Direct  0    0           D   127.0.0.1       InLoopBack0
   127.0.0.1/32     Direct  0    0           D   127.0.0.1       InLoopBack0
   172.16.1.0/24    Direct  0    0          D   172.16.1.254 GigabitEthernet0/0/1
   172.16.1.254/32 Direct   0    0          D   127.0.0.1     GigabitEthernet0/0/1
   172.16.2.0/24    RIP     100  1          D   172.16.1.100 GigabitEthernet0/0/1
```

### 7.6 RIP 与不连续子网

#### 1． 基本配置

**命令**（R1，PDF 第 225 页）

```text
[R1]ping 10.0.12.2
```

**回显**

```text
PING 10.0.12.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=60 ms
    Reply from 10.0.12.2: bytes=56 Sequence=2 ttl=255 time=20 ms
    Reply from 10.0.12.2: bytes=56 Sequence=3 ttl=255 time=30 ms
    Reply from 10.0.12.2: bytes=56 Sequence=4 ttl=255 time=30 ms
    Reply from 10.0.12.2: bytes=56 Sequence=5 ttl=255 time=50 ms

  --- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 20/38/60 ms
```

#### 2． 组建基本的RIPv1 网络

**命令**（R1，PDF 第 226 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Ethernet1/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0   0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100 1           D   10.0.12.2       Ethernet1/0/0
   192.168.34.0/24  RIP     100 2           D   10.0.12.2       Ethernet1/0/0
```

**命令**（R2，PDF 第 226 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Ethernet1/0/0
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0   0           D   192.168.23.2    Serial2/0/0
   192.168.23.2/32  Direct  0   0           D   127.0.0.1       Serial2/0/0
   192.168.23.3/32  Direct  0   0           D   192.168.23.3    Serial2/0/0
   192.168.34.0/24  RIP     100 1           D   192.168.23.3    Serial2/0/0
```

**命令**（R3，PDF 第 227 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.0.0.0/8   RIP     100  1           D   192.168.23.2    Serial1/0/0
                      RIP     100  1           D   192.168.34.4    Serial1/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0   0           D   192.168.23.3    Serial1/0/0
   192.168.23.2/32  Direct  0   0           D   192.168.23.2    Serial1/0/0
   192.168.23.3/32  Direct  0   0           D   127.0.0.1       Serial1/0/0
   192.168.34.0/24  Direct  0   0           D   192.168.34.3    Serial1/0/1
   192.168.34.3/32  Direct  0   0           D   127.0.0.1       Serial1/0/1
   192.168.34.4/32  Direct  0   0           D   192.168.34.4    Serial1/0/1
```

**命令**（R3，PDF 第 227 页）

```text
[R3]ping 10.0.45.5
```

**回显**

```text
  PING 10.0.45.5: 56  data bytes, press CTRL_C to break
    Reply from 10.0.45.5: bytes=56 Sequence=1 ttl=254 time=80 ms
    Reply from 10.0.45.5: bytes=56 Sequence=2 ttl=254 time=40 ms
    Reply from 10.0.45.5: bytes=56 Sequence=3 ttl=254 time=80 ms
    Reply from 10.0.45.5: bytes=56 Sequence=4 ttl=254 time=80 ms
    Reply from 10.0.45.5: bytes=56 Sequence=5 ttl=254 time=80 ms
  --- 10.0.45.5 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 40/72/80 ms
```

**命令**（R3，PDF 第 227 页）

```text
[R3]ping 10.0.12.1
```

**回显**

```text
  PING 10.0.12.1: 56  data bytes, press CTRL_C to break


    Request time out
    Request time out
    Request time out
    Request time out
    Request time out
  --- 10.0.12.1 ping statistics ---
    5 packet(s) transmitted
    0 packet(s) received
    100.00% packet loss
```

#### 3． RIPv1 中解决不连续子网问题

**命令**（R1，PDF 第 229 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.0.0.0/8   RIP     100  1           D   10.0.12.2       Ethernet1/0/0
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Ethernet1/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      10.0.23.0/24  RIP     100  1           D   10.0.12.2       Ethernet1/0/0
      10.0.34.0/24  RIP     100  2           D   10.0.12.2       Ethernet1/0/0
      10.0.45.0/24  RIP     100  3           D   10.0.12.2       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  1           D   10.0.12.2       Ethernet1/0/0
   192.168.34.0/24  RIP     100  2           D   10.0.12.2       Ethernet1/0/0
```

**命令**（R2，PDF 第 229 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 13       Routes : 15
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.0.0.0/8   RIP     100  1           D   10.0.23.3       Serial2/0/0
                      RIP     100  1           D   192.168.23.3    Serial2/0/0
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Ethernet1/0/0
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      10.0.23.0/24  Direct  0    0           D   10.0.23.2       Serial2/0/0
      10.0.23.2/32  Direct  0    0           D   127.0.0.1       Serial2/0/0
      10.0.34.0/24  RIP     100  1           D   10.0.23.3       Serial2/0/0
      10.0.45.0/24  RIP     100  2           D   10.0.23.3       Serial2/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0    0           D   192.168.23.2    Serial2/0/0
   192.168.23.2/32  Direct  0    0           D   127.0.0.1       Serial2/0/0
   192.168.23.3/32  Direct  0    0           D   192.168.23.3    Serial2/0/0
   192.168.34.0/24  RIP     100  1           D   192.168.23.3    Serial2/0/0
                       RIP     100  1           D   10.0.23.3       Serial2/0/0
```

**命令**（R3，PDF 第 229 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 15       Routes : 16
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface


       10.0.0.0/8   RIP     100  1           D   192.168.23.2    Serial1/0/0
                      RIP     100  1           D   192.168.34.4    Serial1/0/1
      10.0.12.0/24  RIP     100  1           D   10.0.23.2       Serial1/0/0
      10.0.23.0/24  Direct  0    0           D   10.0.23.3       Serial1/0/0
      10.0.23.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.0.34.0/24  Direct  0    0           D   10.0.34.3       Serial1/0/1
      10.0.34.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      10.0.45.0/24  RIP     100  1           D   10.0.34.4       Serial1/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0    0           D   192.168.23.3    Serial1/0/0
   192.168.23.2/32  Direct  0    0           D   192.168.23.2    Serial1/0/0
   192.168.23.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
   192.168.34.0/24  Direct  0    0           D   192.168.34.3    Serial1/0/1
   192.168.34.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
   192.168.34.4/32  Direct  0    0           D   192.168.34.4    Serial1/0/1
```

**命令**（R4，PDF 第 230 页）

```text
[R4]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 13       Routes : 15
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.0.0.0/8   RIP     100  1           D   192.168.34.3    Serial2/0/1
                      RIP     100  1           D   10.0.34.3       Serial2/0/1
      10.0.12.0/24  RIP     100  2           D   10.0.34.3       Serial2/0/1
      10.0.23.0/24  RIP     100  1           D   10.0.34.3       Serial2/0/1
      10.0.34.0/24  Direct  0    0           D   10.0.34.4       Serial2/0/1
      10.0.34.4/32  Direct  0    0           D   127.0.0.1       Serial2/0/1
      10.0.45.0/24  Direct  0    0           D   10.0.45.4       Ethernet1/0/0
      10.0.45.4/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  1           D   192.168.34.3    Serial2/0/1
                       RIP     100  1           D   10.0.34.3       Serial2/0/1
   192.168.34.0/24  Direct  0    0           D   192.168.34.4    Serial2/0/1
   192.168.34.3/32  Direct  0    0           D   192.168.34.3    Serial2/0/1
   192.168.34.4/32  Direct  0    0           D   127.0.0.1       Serial2/0/1
```

**命令**（R5，PDF 第 230 页）

```text
[R5]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface


       10.0.0.0/8   RIP     100  1           D   10.0.45.4       Ethernet1/0/0
      10.0.12.0/24  RIP     100  3           D   10.0.45.4       Ethernet1/0/0
      10.0.23.0/24  RIP     100  2           D   10.0.45.4       Ethernet1/0/0
      10.0.34.0/24  RIP     100  1           D   10.0.45.4       Ethernet1/0/0
      10.0.45.0/24  Direct  0    0           D   10.0.45.5       Ethernet1/0/0
      10.0.45.5/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  2           D   10.0.45.4       Ethernet1/0/0
   192.168.34.0/24  RIP     100  1           D   10.0.45.4       Ethernet1/0/0
```

**命令**（R1，PDF 第 231 页）

```text
[R1]ping 10.0.45.5
```

**回显**

```text
  PING 10.0.45.5: 56  data bytes, press CTRL_C to break
    Reply from 10.0.45.5: bytes=56 Sequence=1 ttl=252 time=110 ms
    Reply from 10.0.45.5: bytes=56 Sequence=2 ttl=252 time=140 ms
    Reply from 10.0.45.5: bytes=56 Sequence=3 ttl=252 time=80 ms
    Reply from 10.0.45.5: bytes=56 Sequence=4 ttl=252 time=100 ms
    Reply from 10.0.45.5: bytes=56 Sequence=5 ttl=252 time=90 ms
  --- 10.0.45.5 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 80/104/140 ms
```

#### 4． RIPv2 中解决不连续子网问题

**命令**（R1，PDF 第 232 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.1       Ethernet1/0/0
      10.0.12.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      10.0.45.0/24  RIP     100  3           D   10.0.12.2       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  1           D   10.0.12.2       Ethernet1/0/0
   192.168.34.0/24  RIP     100  2           D   10.0.12.2       Ethernet1/0/0
```

**命令**（R2，PDF 第 232 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------


Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  Direct  0    0           D   10.0.12.2       Ethernet1/0/0
      10.0.12.2/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      10.0.45.0/24  RIP     100  2           D   192.168.23.3    Serial2/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0    0           D   192.168.23.2    Serial2/0/0
   192.168.23.2/32  Direct  0    0           D   127.0.0.1       Serial2/0/0
   192.168.23.3/32  Direct  0    0           D   192.168.23.3    Serial2/0/0
   192.168.34.0/24  RIP     100  1           D   192.168.23.3    Serial2/0/0
```

**命令**（R3，PDF 第 233 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
--------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  RIP     100  1           D   192.168.23.2    Serial1/0/0
      10.0.45.0/24  RIP     100  1           D   192.168.34.4    Serial1/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  Direct  0    0           D   192.168.23.3    Serial1/0/0
   192.168.23.2/32  Direct  0    0           D   192.168.23.2    Serial1/0/0
   192.168.23.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
   192.168.34.0/24  Direct  0    0           D   192.168.34.3    Serial1/0/1
   192.168.34.3/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
   192.168.34.4/32  Direct  0    0           D   192.168.34.4    Serial1/0/1
```

**命令**（R4，PDF 第 233 页）

```text
[R4]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  RIP     100  2           D   192.168.34.3    Serial2/0/1
      10.0.45.0/24  Direct  0    0           D   10.0.45.4       Ethernet1/0/0
      10.0.45.4/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  1           D   192.168.34.3    Serial2/0/1
   192.168.34.0/24  Direct  0    0           D   192.168.34.4    Serial2/0/1
   192.168.34.3/32  Direct  0    0           D   192.168.34.3    Serial2/0/1
   192.168.34.4/32  Direct  0    0           D   127.0.0.1       Serial2/0/1
```

**命令**（R5，PDF 第 234 页）

```text
[R5]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.0.12.0/24  RIP     100  3           D   10.0.45.4       Ethernet1/0/0
      10.0.45.0/24  Direct  0    0           D   10.0.45.5       Ethernet1/0/0
      10.0.45.5/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
   192.168.23.0/24  RIP     100  2           D   10.0.45.4       Ethernet1/0/0
   192.168.34.0/24  RIP     100  1           D   10.0.45.4       Ethernet1/0/0
```

**命令**（R1，PDF 第 234 页）

```text
[R1]ping 10.0.45.5
```

**回显**

```text
  PING 10.0.45.5: 56  data bytes, press CTRL_C to break
    Reply from 10.0.45.5: bytes=56 Sequence=1 ttl=252 time=90 ms
    Reply from 10.0.45.5: bytes=56 Sequence=2 ttl=252 time=130 ms
    Reply from 10.0.45.5: bytes=56 Sequence=3 ttl=252 time=90 ms
    Reply from 10.0.45.5: bytes=56 Sequence=4 ttl=252 time=110 ms
    Reply from 10.0.45.5: bytes=56 Sequence=5 ttl=252 time=90 ms
  --- 10.0.45.5 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 90/102/130 ms
```

### 7.7 RIP 的水平分割及触发更新

#### 1． 基本配置

**命令**（R1，PDF 第 236 页）

```text
[R1]ping -c 1 172.16.1.2
```

**回显**

```text
  PING 172.16.1.2: 56  data bytes, press CTRL_C to break
    Reply from 172.16.1.2: bytes=56 Sequence=1 ttl=255 time=80 ms
  --- 172.16.1.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received


    0.00% packet loss
round-trip min/avg/max = 80/80/80 ms
```

#### 2． 搭建RIP 网络

**命令**（R1，PDF 第 237 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
     172.16.1.0/24  Direct  0    0           D   172.16.1.1  GigabitEthernet0/0/0
     172.16.1.1/32  Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
     172.16.2.0/24  Direct  0    0           D   172.16.2.1  GigabitEthernet0/0/2
     172.16.2.1/32  Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/2
    192.168.1.0/24  RIP     100  1           D   172.16.1.2  GigabitEthernet0/0/0
    192.168.2.0/24  RIP     100  1           D   172.16.2.2  GigabitEthernet0/0/2
```

#### 3． 验证触发更新

**命令**（R2，PDF 第 238 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
  127.0.0.0/8      Direct  0    0           D   127.0.0.1       InLoopBack0
  127.0.0.1/32     Direct  0    0           D   127.0.0.1       InLoopBack0
  172.16.1.0/24    RIP     100  1           D   172.16.2.1   GigabitEthernet0/0/1
  172.16.2.0/24    Direct  0    0           D   172.16.2.2   GigabitEthernet0/0/1
  172.16.2.2/32    Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
  192.168.1.0/24   RIP     100  2           D   172.16.2.1   GigabitEthernet0/0/1
  192.168.2.0/24   Direct  0    0           D   192.168.2.254   Ethernet1/0/0
  192.168.2.254/32 Direct  0    0           D   127.0.0.1       Ethernet1/0/0
```

**命令**（R2，PDF 第 238 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
  127.0.0.0/8      Direct  0    0           D   127.0.0.1       InLoopBack0
  127.0.0.1/32     Direct  0    0           D   127.0.0.1       InLoopBack0
  172.16.1.0/24    RIP     100  1           D   172.16.2.1   GigabitEthernet0/0/1
  172.16.2.0/24    Direct  0    0           D   172.16.2.2   GigabitEthernet0/0/1
  172.16.2.2/32    Direct  0    0          D   127.0.0.1    GigabitEthernet0/0/1
  192.168.2.0/24   Direct  0    0          D   192.168.2.254   Ethernet1/0/0
  192.168.2.254/32 Direct  0    0          D   127.0.0.1       Ethernet1/0/0
```

**命令**（R2，PDF 第 238 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------


Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
  127.0.0.0/8      Direct   0    0           D   127.0.0.1       InLoopBack0
  127.0.0.1/32     Direct   0    0           D   127.0.0.1       InLoopBack0
  172.16.2.0/24    Direct   0    0           D   172.16.2.2  GigabitEthernet0/0/1
  172.16.2.2/32    Direct   0    0           D   127.0.0.1   GigabitEthernet0/0/1
  192.168.2.0/24   Direct   0    0           D   192.168.2.254   Ethernet1/0/0
192.168.2.254/32   Direct   0    0           D   127.0.0.1        Ethernet1/0/0
```

#### 4． 验证水平分割

**命令**（R2，PDF 第 240 页）

```text
<R2>terminal debugging
```

**回显**

```text
Jun 19 2013 19:21:53.910.4-08:00 R2 RIP/7/DBG: 6: 12315: Dest 172.16.0.0/16, Next
hop 0.0.0.0, Cost 1, Tag 0
Jun 19 2013 19:21:53.910.5-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.1.0/24,
Nexthop 0.0.0.0, Cost 3, Tag 0
Jun 19 2013 19:21:53.910.6-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.2.0/24,
Nexthop 0.0.0.0, Cost 1, Tag 0
```

#### 5． 验证毒性逆转

**命令**（R2，PDF 第 241 页）

```text
<R2>terminal debugging
```

**回显**

```text
Jun 19 2013 19:30:00.520.2-08:00 R2 RIP/7/DBG: 6: 12247: Packet: Version 2, Cmd
r·esponse, Length 64
Jun 19 2013 19:30:00.520.4-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.1.0/24,
Nexthop 172.16.2.1, Cost 16, Tag 0
Jun 19 2013 19:30:00.520.5-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.2.0/24,
Nexthop 0.0.0.0, Cost 1, Tag 0
```

### 7.8 配置RIP 路由附加度量值

#### 1． 基本配置

**命令**（R1，PDF 第 243 页）

```text
[R1]ping 20.1.1.2
```

**回显**

```text
PING 20.1.1.2: 56  data bytes, press CTRL_C to break
Reply from 20.1.1.2: bytes=56 Sequence=1 ttl=255 time=30 ms
Reply from 20.1.1.2: bytes=56 Sequence=2 ttl=255 time=10 ms
Reply from 20.1.1.2: bytes=56 Sequence=3 ttl=255 time=50 ms
Reply from 20.1.1.2: bytes=56 Sequence=4 ttl=255 time=10 ms
Reply from 20.1.1.2: bytes=56 Sequence=5 ttl=255 time=20 ms
--- 20.1.1.2 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/24/50 ms
```

#### 2． 搭建RIP 网络

**命令**（R1，PDF 第 243 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.1.1.0/24  Direct    0    0           D   10.1.1.254      GigabitEthernet0/0/2
10.1.1.254/32  Direct 0    0           D   127.0.0.1       GigabitEthernet0/0/2
20.1.1.0/24  Direct    0    0           D   20.1.1.1        GigabitEthernet0/0/0
20.1.1.1/32  Direct    0    0           D   127.0.0.1       GigabitEthernet0/0/0


20.2.2.0/24  Direct    0    0           D   20.2.2.1        GigabitEthernet0/0/1
20.2.2.1/32  Direct    0    0           D   127.0.0.1       GigabitEthernet0/0/1
30.1.1.0/24  RIP        100  1           D   20.1.1.2        GigabitEthernet0/0/0
30.2.2.0/24  RIP        100  1           D   20.2.2.3        GigabitEthernet0/0/1
40.1.1.0/24  RIP        100  2           D   20.2.2.3        GigabitEthernet0/0/1
               RIP        100  2           D   20.1.1.2        GigabitEthernet0/0/0
127.0.0.0/8   Direct    0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct    0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R4，PDF 第 244 页）

```text
<R4>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.1.1.0/24  RIP     100  2           D   30.2.2.3        GigabitEthernet0/0/0
               RIP     100  2           D   30.1.1.2        GigabitEthernet0/0/1
20.1.1.0/24  RIP     100  1           D   30.1.1.2        GigabitEthernet0/0/1
20.2.2.0/24  RIP     100  1           D   30.2.2.3        GigabitEthernet0/0/0
30.1.1.0/24  Direct  0    0           D   30.1.1.4        GigabitEthernet0/0/1
30.1.1.4/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/1
30.2.2.0/24  Direct  0    0           D   30.2.2.4        GigabitEthernet0/0/0
30.2.2.4/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/0
40.1.1.0/24  Direct  0    0           D   40.1.1.254      GigabitEthernet0/0/2
40.1.1.254/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/2
127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 3． 配置RIP Metricin

**命令**（R1，PDF 第 245 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.1.1.0/24  Direct    0    0           D   10.1.1.254      GigabitEthernet0/0/2
10.1.1.254/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/2
20.1.1.0/24  Direct    0    0           D   20.1.1.1        GigabitEthernet0/0/0
20.1.1.1/32  Direct    0    0           D   127.0.0.1       GigabitEthernet0/0/0
20.2.2.0/24  Direct    0    0           D   20.2.2.1        GigabitEthernet0/0/1
20.2.2.1/32  Direct    0    0           D   127.0.0.1       GigabitEthernet0/0/1
30.1.1.0/24  RIP       100  1           D   20.1.1.2        GigabitEthernet0/0/0
30.2.2.0/24  RIP       100  2           D   20.1.1.2        GigabitEthernet0/0/0
40.1.1.0/24  RIP       100  2           D   20.1.1.2        GigabitEthernet0/0/0
127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R1，PDF 第 245 页）

```text
[R1]display rip 1 database
```

**回显**

```text
 ---------------------------------------------------
 Advertisement State : [A] - Advertised
```

**命令**（I，PDF 第 245 页）

```text
[I] - Not Advertised/Withdraw
```

**回显**

```text
 ---------------------------------------------------
   10.0.0.0/8, cost 0, ClassfulSumm
       10.1.1.0/24, cost 0, [A], Rip-interface
   20.0.0.0/8, cost 0, ClassfulSumm
       20.1.1.0/24, cost 0, [A], Rip-interface
       20.2.2.0/24, cost 0, [A], Rip-interface
   30.0.0.0/8, cost 1, ClassfulSumm
       30.1.1.0/24, cost 1, [A], nexthop 20.1.1.2
       30.2.2.0/24, cost 2, [A], nexthop 20.1.1.2
       30.2.2.0/24, cost 16, [I], nexthop 20.2.2.3
   40.0.0.0/8, cost 2, ClassfulSumm
       40.1.1.0/24, cost 2, [A], nexthop 20.1.1.2
       40.1.1.0/24, cost 16, [I], nexthop 20.2.2.3
```

**命令**（PC，PDF 第 245 页）

```text
PC>tracert 40.1.1.1
```

**回显**

```text
traceroute to 40.1.1.1, 8 hops max
(ICMP), press Ctrl+C to stop


 1  10.1.1.254   31 ms  15 ms  47 ms
 2  20.1.1.2   78 ms  62 ms  47 ms
 3  30.1.1.4   156 ms  78 ms  109 ms
 4  40.1.1.1   156 ms  78 ms  63 ms
```

#### 4． 配置RIP Metricout

**命令**（R4，PDF 第 246 页）

```text
<R4>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.1.1.0/24  RIP     100  2           D   30.2.2.3        GigabitEthernet0/0/0
20.1.1.0/24  RIP     100  2           D   30.2.2.3        GigabitEthernet0/0/0
20.2.2.0/24  RIP     100  1           D   30.2.2.3        GigabitEthernet0/0/0
30.1.1.0/24  Direct  0    0           D   30.1.1.4        GigabitEthernet0/0/1
30.1.1.4/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/1
30.2.2.0/24  Direct  0    0           D   30.2.2.4        GigabitEthernet0/0/0
30.2.2.4/32  Direct  0    0           D   127.0.0.1       GigabitEthernet0/0/0
40.1.1.0/24  Direct  0    0           D   40.1.1.254      GigabitEthernet0/0/2
40.1.1.254/32  Direct 0    0        D   127.0.0.1        GigabitEthernet0/0/2
127.0.0.0/8   Direct  0    0          D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct  0    0          D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 246 页）

```text
PC>tracert 40.1.1.1
```

**回显**

```text
traceroute to 40.1.1.1, 8 hops max
(ICMP), press Ctrl+C to stop
 1  10.1.1.254   31 ms  15 ms  47 ms
 2  20.1.1.2   78 ms  62 ms  47 ms
 3  30.1.1.4   156 ms  78 ms  109 ms
 4  40.1.1.1   156 ms  78 ms  63 ms
```

### 7.9 RIP 的故障处理

#### 2． 排除R1 与R2 间的故障

**命令**（PC，PDF 第 250 页）

```text
PC>ping 172.16.2.1
```

**回显**

```text
Ping 172.16.2.1: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
--- 172.16.2.1 ping statistics ---
  5 packet(s) transmitted
  0 packet(s) received
  100.00% packet loss
```

**命令**（PC，PDF 第 250 页）

```text
PC>ping 172.16.1.254
```

**回显**

```text
Ping 172.16.1.254: 32 data bytes, Press Ctrl_C to break
From 172.16.1.254: bytes=32 seq=1 ttl=255 time=15 ms
From 172.16.1.254: bytes=32 seq=2 ttl=255 time<1 ms
From 172.16.1.254: bytes=32 seq=3 ttl=255 time<1 ms
From 172.16.1.254: bytes=32 seq=4 ttl=255 time=16 ms
From 172.16.1.254: bytes=32 seq=5 ttl=255 time=16 ms
--- 172.16.1.254 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/9/16 ms
```

**命令**（R2，PDF 第 250 页）

```text
[R2]display ip routing-table
```

**回显**

```text


Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8        Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32      Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24     Direct  0    0           D   172.16.1.254    Ethernet1/0/1
172.16.1.254/32   Direct  0    0           D   127.0.0.1       Ethernet1/0/1
192.168.1.0/24    Direct  0    0           D   192.168.1.1 GigabitEthernet0/0/0
192.168.1.1/32    Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
```

**命令**（R2，PDF 第 251 页）

```text
[R2]display ip interface brief GigabitEthernet 0/0/0
```

**回显**

```text
*down: administratively down
!down: FIB overload down
^down: standby
(l): loopback
(s): spoofing
(d): Dampening Suppressed
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              192.168.1.1/24       up         up
```

**命令**（R1，PDF 第 251 页）

```text
[R1]display ip interface brief GigabitEthernet 0/0/0
```

**回显**

```text
*down: administratively down
!down: FIB overload down
^down: standby
(l): loopback
(s): spoofing
(d): Dampening Suppressed
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              192.168.1.2/24       up         up
```

**命令**（R2，PDF 第 251 页）

```text
[R2]ping -c 1 192.168.1.2
```

**回显**

```text
  PING 192.168.1.2: 56  data bytes, press CTRL_C to break
    Reply from 192.168.1.2: bytes=56 Sequence=1 ttl=255 time=70 ms
  --- 192.168.1.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received


    0.00% packet loss
round-trip min/avg/max = 70/70/70 ms
```

**命令**（R2，PDF 第 252 页）

```text
[R2]display rip 1
```

**回显**

```text
Public VPN-instance
RIP process : 1
……
Verify-source : Enabled
Networks :
192.168.1.0        172.16.0.0
Configured peers             : None
……
```

**命令**（R1，PDF 第 252 页）

```text
[R1]display rip 1
```

**回显**

```text
Public VPN-instance
RIP process : 1
……
Verify-source : Enabled
Networks :
192.168.2.0        192.168.1.0
Configured peers             : None
……
```

**命令**（R1，PDF 第 252 页）

```text
[R1]display rip 1 interface GigabitEthernet 0/0/0 verbose
```

**回显**

```text
GigabitEthernet0/0/0(192.168.1.2)
State           : UP          MTU    : 500
Metricin        : 15
Metricout       : 1
Input           : Enabled     Output : Enabled
Protocol        : RIPv2 Multicast
Send version    : RIPv2 Multicast Packets
Receive version : RIPv2 Multicast and Broadcast Packets
Poison-reverse                : Disabled
Split-Horizon                 : Enabled
Authentication type           : Simple
Replay Protection             : Disabled
```

**命令**（R2，PDF 第 252 页）

```text
[R2]display rip 1 interface GigabitEthernet 0/0/0 verbose
```

**回显**

```text
GigabitEthernet0/0/0(192.168.1.1)


State           : UP          MTU    : 500
Metricin        : 0
Metricout       : 1
Input           : Enabled     Output : Enabled
Protocol        : RIPv2 Multicast
Send version    : RIPv2 Multicast Packets
Receive version : RIPv2 Multicast and Broadcast Packets
Poison-reverse                : Disabled
Split-Horizon                 : Enabled
Authentication type           : None
Replay Protection             : Disabled
```

**命令**（R2，PDF 第 253 页）

```text
[R2]display current-configuration interface GigabitEthernet 0/0/0
```

**回显**

```text
#
interface GigabitEthernet0/0/0
ip address 192.168.1.1 255.255.255.0
rip authentication-mode simple cipher %$%$B""x"|=aa$$Ys*OM$OA&*pSf%$%$
#
Return
```

**命令**（R2-rip-1，PDF 第 253 页）

```text
[R2-rip-1]display this
```

**回显**

```text
#
rip 1
version 2
network 172.16.0.0
network 192.168.1.0
```

**命令**（R1-rip-1，PDF 第 253 页）

```text
[R1-rip-1]display this
```

**回显**

```text
#
rip 1
version 2
network 192.168.1.0
network 192.168.2.0
```

**命令**（R2，PDF 第 254 页）

```text
[R2]display rip 1 interface GigabitEthernet 0/0/0 verbose
```

**回显**

```text
 GigabitEthernet0/0/0(192.168.1.1)
……
  Poison-reverse                : Disabled
  Split-Horizon                 : Enabled
  Authentication type           : None
  Replay Protection             : Disabled
```

**命令**（R1，PDF 第 254 页）

```text
[R1]display rip 1 interface GigabitEthernet 0/0/0 verbose
```

**回显**

```text
 GigabitEthernet0/0/0(192.168.1.2)
……
  Poison-reverse                : Disabled
  Split-Horizon                 : Enabled
  Authentication type           : None
  Replay Protection             : Disabled
```

**命令**（R1，PDF 第 254 页）

```text
[R1]display rip 1 statistics  interface GigabitEthernet 0/0/0
```

**回显**

```text
GigabitEthernet0/0/0(192.168.1.2)
Statistical information          Last min        Last 5 min       Total
-----------------------------------------------------------------------
Periodic updates sent            1                6                361
……
Bad routes received               0                0                0
Packet authentication failed    0                3                168
Packet send failed                0                0                0
```

**命令**（R2，PDF 第 254 页）

```text
[R2]display rip 1 statistics interface GigabitEthernet 0/0/0
```

**回显**

```text
GigabitEthernet0/0/0(192.168.1.1)
Statistical information          Last min        Last 5 min       Total
-----------------------------------------------------------------------
Periodic updates sent            0                4                361
……
Bad routes received                0                0                0
Packet authentication failed     0                4                328
Packet send failed                 0                0                0
```

**命令**（R2，PDF 第 255 页）

```text
[R2]display current-configuration
```

**回显**

```text
#
interface GigabitEthernet0/0/0
 ip address 192.168.1.1 255.255.255.0
 rip authentication-mode simple cipher %$%$B""x"|=aa$$Ys*OM$OA&*pSf%$%$
```

**命令**（R1，PDF 第 255 页）

```text
[R1]display current-configuration
```

**回显**

```text
#
interface GigabitEthernet0/0/0
 ip address 192.168.1.2 255.255.255.0
```

**命令**（R2，PDF 第 255 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8        Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32       Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24      Direct  0    0           D   172.16.1.254    Ethernet1/0/1
172.16.1.254/32    Direct  0    0           D   127.0.0.1       Ethernet1/0/1
192.168.1.0/24     Direct  0    0           D   192.168.1.1 GigabitEthernet0/0/0
192.168.1.1/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
```

**命令**（R1，PDF 第 255 页）

```text
[R1]display rip 1 route
```

**回显**

```text
Route Flags : R - RIP
A - Aging, G - Garbage-collect


----------------------------------------------------------------------------
Peer 192.168.1.1 on GigabitEthernet0/0/0
Destination/Mask        Nexthop     Cost   Tag     Flags   Sec
172.16.1.0/24       192.168.1.1     16    0        RG      16
```

**命令**（R1，PDF 第 256 页）

```text
[R1]display current-configuration | include rip
```

**回显**

```text
rip metricin 15
rip 1
```

**命令**（R1，PDF 第 256 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8         Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32        Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24        RIP     100  1          D   192.168.1.1 GigabitEthernet0/0/0
192.168.1.0/24      Direct  0    0           D   192.168.1.2 GigabitEthernet0/0/0
192.168.1.2/32      Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
192.168.1.255/32    Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
255.255.255.255/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 3． 排除R1 与R3 间的故障

**命令**（R1，PDF 第 257 页）

```text
[R1]display ip interface brief
```

**回显**

```text
*down: administratively down
^down: standby
(l): loopback
(s): spoofing
The number of interface that is UP in Physical is 2
The number of interface that is DOWN in Physical is 2
The number of interface that is UP in Protocol is 2
The number of interface that is DOWN in Protocol is 2
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0              192.168.1.2/24       up         up
GigabitEthernet0/0/1              192.168.2.2/24      *down      down
NULL0                                unassigned            up         up(s)
```

**命令**（R1，PDF 第 257 页）

```text
[R1]ping 192.168.2.1
```

**回显**

```text
PING 192.168.2.1: 56  data bytes, press CTRL_C to break
Reply from 192.168.2.1: bytes=56 Sequence=1 ttl=255 time=210 ms
Reply from 192.168.2.1: bytes=56 Sequence=2 ttl=255 time=60 ms
Reply from 192.168.2.1: bytes=56 Sequence=3 ttl=255 time=50 ms
Reply from 192.168.2.1: bytes=56 Sequence=4 ttl=255 time=20 ms
Reply from 192.168.2.1: bytes=56 Sequence=5 ttl=255 time=20 ms
--- 192.168.2.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss


round-trip min/avg/max = 20/72/210 ms
```

**命令**（R1，PDF 第 258 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
 127.0.0.0/8         Direct  0    0           D   127.0.0.1       InLoopBack0
 127.0.0.1/32        Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32 Direct  0    0          D   127.0.0.1       InLoopBack0
 172.16.1.0/24       RIP     100   1          D   192.168.1.1 GigabitEthernet0/0/0
 192.168.1.0/24      Direct  0    0          D   192.168.1.2 GigabitEthernet0/0/0
 192.168.1.2/32      Direct  0    0          D   127.0.0.1   GigabitEthernet0/0/0
192.168.1.255/32    Direct  0    0          D   127.0.0.1   GigabitEthernet0/0/0
255.255.255.255/32  Direct  0    0          D   127.0.0.1       InLoopBack0
```

**命令**（R3，PDF 第 258 页）

```text
[R3]display rip 1
```

**回显**

```text
Public VPN-instance
RIP process : 1
……
Verify-source : Enabled
Networks :
172.16.0.0
Configured peers             : None
……
```

**命令**（R1，PDF 第 259 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8         Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32        Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32  Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24       RIP     100  1           D   192.168.1.1 GigabitEthernet0/0/0
172.16.2.0/24       RIP     100  1           D   192.168.2.1 GigabitEthernet0/0/1
192.168.1.0/24     Direct  0    0           D   192.168.1.2 GigabitEthernet0/0/0
192.168.1.2/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
192.168.1.255/32   Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
192.168.2.0/24     Direct  0    0           D   192.168.2.2 GigabitEthernet0/0/1
192.168.2.2/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
192.168.2.255/32   Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
255.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R3，PDF 第 259 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8        Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32       Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.2.0/24      Direct  0    0           D   172.16.2.254    Ethernet1/0/1
172.16.2.254/32    Direct  0    0           D   127.0.0.1       Ethernet1/0/1
172.16.2.255/32    Direct  0    0           D   127.0.0.1       Ethernet1/0/1
255.255.255.255/32Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R1，PDF 第 259 页）

```text
[R1]display rip 1 interface GigabitEthernet 0/0/1 verbose
```

**回显**

```text
 GigabitEthernet0/0/1(192.168.2.2)
  State           : DOWN        MTU    : 500
  Metricin        : 0
  Metricout       : 1
  Input           : Enabled     Output : Enabled


  Protocol        : RIPv2 Multicast
  Send version    : RIPv2 Multicast Packets
  Receive version : RIPv2 Multicast and Broadcast Packets
  Poison-reverse                : Disabled
  Split-Horizon                 : Enabled
  Authentication type           : None
  Replay Protection             : Disabled
```

**命令**（R3，PDF 第 260 页）

```text
[R3]display rip 1 interface GigabitEthernet 0/0/1 verbose
```

**回显**

```text
 GigabitEthernet0/0/1(192.168.2.1)
  State           : DOWN        MTU    : 500
  Metricin        : 0
  Metricout       : 1
  Input           : Disabled    Output : Enabled
  Protocol        : RIPv2 Multicast
  Send version    : RIPv2 Multicast Packets
  Receive version : RIPv2 Multicast and Broadcast Packets
  Poison-reverse                : Disabled
  Split-Horizon                 : Enabled
  Authentication type           : None
  Replay Protection             : Disabled
```

**命令**（R1，PDF 第 260 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 12


Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8         Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32        Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24       RIP     100  1           D   192.168.1.1 GigabitEthernet0/0/0
172.16.2.0/24       RIP     100  1           D   192.168.2.1 GigabitEthernet0/0/1
192.168.1.0/24     Direct  0    0           D   192.168.1.2 GigabitEthernet0/0/0
192.168.1.2/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
192.168.1.255/32   Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
192.168.2.0/24     Direct  0    0           D   192.168.2.2 GigabitEthernet0/0/1
192.168.2.2/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
192.168.2.255/32   Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
255.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R3，PDF 第 261 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 12       Routes : 12
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
127.0.0.0/8         Direct  0    0           D   127.0.0.1       InLoopBack0
127.0.0.1/32        Direct  0    0           D   127.0.0.1       InLoopBack0
127.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
172.16.1.0/24       RIP     100  2           D   192.168.2.2 GigabitEthernet0/0/1
172.16.2.0/24      Direct  0    0           D   172.16.2.254    Ethernet1/0/1
172.16.2.254/32    Direct  0    0           D   127.0.0.1       Ethernet1/0/1
172.16.2.255/32    Direct  0    0           D   127.0.0.1       Ethernet1/0/1
192.168.1.0/24     RIP     100  1           D   192.168.2.2 GigabitEthernet0/0/1
192.168.2.0/24     Direct  0    0           D   192.168.2.1 GigabitEthernet0/0/1
192.168.2.1/32     Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
192.168.2.255/32   Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
255.255.255.255/32 Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 261 页）

```text
PC>ping 172.16.2.1
```

**回显**

```text
Ping 172.16.2.1: 32 data bytes, Press Ctrl_C to break
From 172.16.2.1: bytes=32 seq=1 ttl=125 time=93 ms
From 172.16.2.1: bytes=32 seq=2 ttl=125 time=31 ms
From 172.16.2.1: bytes=32 seq=3 ttl=125 time=16 ms
From 172.16.2.1: bytes=32 seq=4 ttl=125 time=16 ms
From 172.16.2.1: bytes=32 seq=5 ttl=125 time=15 ms
--- 172.16.2.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received


  0.00% packet loss
  round-trip min/avg/max = 15/34/93 ms
```

### 7.10 RIP 的路由引入

#### 1． 基本配置

**命令**（R1，PDF 第 264 页）

```text
[R1]ping 30.1.1.2
```

**回显**

```text
PING 30.1.1.2: 56  data bytes, press CTRL_C to break
Reply from 30.1.1.2: bytes=56 Sequence=1 ttl=255 time=30 ms
Reply from 30.1.1.2: bytes=56 Sequence=2 ttl=255 time=40 ms
Reply from 30.1.1.2: bytes=56 Sequence=3 ttl=255 time=30 ms
Reply from 30.1.1.2: bytes=56 Sequence=4 ttl=255 time=30 ms
Reply from 30.1.1.2: bytes=56 Sequence=5 ttl=255 time=60 ms
--- 30.1.1.2 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 30/38/60 ms
```

#### 2． 搭建公司B 的RIP 网络

**命令**（R1，PDF 第 264 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop        Interface
10.1.1.0/24  Direct  0    0           D   10.1.1.1        Ethernet1/0/1


10.1.1.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/1
10.1.2.0/24  Direct  0    0           D   10.1.2.1        Ethernet1/0/0
10.1.2.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
20.1.2.0/24  RIP     100  1           D   10.1.2.2        Ethernet1/0/0
20.1.1.0/24  RIP     100  1           D   10.1.1.2        Ethernet1/0/1
30.1.1.0/24  Direct  0    0           D   30.1.1.1        Ethernet2/0/0
30.1.1.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
127.0.0.0/8   Direct  0   0           D   127.0.0.1      InLoopBack0
127.0.0.1/32  Direct  0   0           D   127.0.0.1      InLoopBack0E
```

#### 3． 优化公司B 的RIP 网络

**命令**（R1，PDF 第 266 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop        Interface
10.1.1.0/24  Direct  0    0           D   10.1.1.1        Ethernet1/0/1
10.1.1.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/1
10.1.2.0/24  Direct  0    0           D   10.1.2.1        Ethernet1/0/0
10.1.2.1/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/0
20.1.1.0/24  RIP     100  1           D   10.1.1.2        Ethernet1/0/1
20.1.2.0/24  RIP     100  1           D   10.1.2.2        Ethernet1/0/0
30.1.1.0/24  Direct  0    0           D   30.1.1.1        Ethernet2/0/0
30.1.1.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
127.0.0.0/8   Direct  0   0           D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct  0   0           D   127.0.0.1       InLoopBack0
```

#### 4． 连接公司A 与公司B 的网络

**命令**（R2，PDF 第 267 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9


Destination/Mask    Proto   Pre  Cost      Flags NextHop        Interface
10.1.1.0/24  Direct  0    0           D   10.1.1.2          Ethernet1/0/1
10.1.1.2/32  Direct  0    0           D   127.0.0.1         Ethernet1/0/1
10.1.2.0/24  RIP     100  1           D   10.1.1.1          Ethernet1/0/1
20.1.1.0/24  Direct  0    0           D   20.1.1.254        Ethernet1/0/0
20.1.1.254/32  Direct 0  0           D   127.0.0.1          Ethernet1/0/1
20.1.2.0/24  RIP     100  2           D   10.1.1.1           Ethernet1/0/1
40.1.1.0/24  RIP     100  1           D   10.1.1.1           Ethernet1/0/1
127.0.0.0/8   Direct  0    0          D   127.0.0.1         InLoopBack0
127.0.0.1/32  Direct  0    0          D   127.0.0.1         InLoopBack0
```

**命令**（R3，PDF 第 268 页）

```text
<R3>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop        Interface
10.1.1.0/24  RIP     100  1           D   10.1.2.1          Ethernet1/0/1
10.1.2.0/24  Direct  0    0           D   10.1.2.2          Ethernet1/0/1
10.1.2.2/32  Direct  0    0           D   127.0.0.1         Ethernet1/0/1
20.1.1.0/24  RIP     100  2           D   10.1.2.1          Ethernet1/0/1
20.1.2.0/24  Direct  0    0           D   20.1.2.254        Ethernet1/0/0
20.1.2.254/32 Direct 0    0          D   127.0.0.1          Ethernet1/0/0
40.1.1.0/24   RIP     100  1           D   10.1.2.1          Ethernet1/0/1
127.0.0.0/8   Direct  0    0          D   127.0.0.1         InLoopBack0
127.0.0.1/32  Direct  0    0          D   127.0.0.1         InLoopBack0
```

**命令**（R4，PDF 第 268 页）

```text
[R4]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop        Interface
0.0.0.0/0   Static  60   0           D   30.1.1.1        Ethernet1/0/1
30.1.1.0/24  Direct  0    0          D   30.1.1.2        Ethernet1/0/1
30.1.1.2/32  Direct  0    0          D   127.0.0.1       Ethernet1/0/1
40.1.1.0/24  Direct  0    0          D   40.1.1.254      Ethernet1/0/0
40.1.1.254/32  Direct 0    0         D   127.0.0.1       Ethernet1/0/0


127.0.0.0/8   Direct  0    0         D   127.0.0.1       InLoopBack0
127.0.0.1/32  Direct  0    0         D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 269 页）

```text
PC>ping 40.1.1.1
```

**回显**

```text
Ping 40.1.1.1: 32 data bytes, Press Ctrl_C to break
From 40.1.1.1: bytes=32 seq=1 ttl=125 time=94 ms
From 40.1.1.1: bytes=32 seq=2 ttl=125 time=94 ms
From 40.1.1.1: bytes=32 seq=3 ttl=125 time=141 ms
From 40.1.1.1: bytes=32 seq=4 ttl=125 time=93 ms
From 40.1.1.1: bytes=32 seq=5 ttl=125 time=125 ms
--- 40.1.1.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 93/109/141 ms
```

## 第八章 OSPF

### 8.1 OSPF 单区域配置

#### 1． 基本配置

**命令**（R1，PDF 第 272 页）

```text
<R1>ping 172.16.20.3
```

**回显**

```text
  PING 172.16.20.3: 56  data bytes, press CTRL_C to break
    Reply from 172.16.20.3: bytes=56 Sequence=1 ttl=255 time=20 ms
    Reply from 172.16.20.3: bytes=56 Sequence=2 ttl=255 time=20 ms
    Reply from 172.16.20.3: bytes=56 Sequence=3 ttl=255 time=10 ms
    Reply from 172.16.20.3: bytes=56 Sequence=4 ttl=255 time=10 ms
    Reply from 172.16.20.3: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 172.16.20.3 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 10/14/20 ms
```

#### 2． 部署单区域OSPF 网络

**命令**（R1，PDF 第 272 页）

```text
[R1]display ospf interface
```

**回显**

```text
         OSPF Process 1 with Router-ID 172.16.1.254


                 Interfaces
 Area: 0.0.0.0          (MPLS TE not enabled)
 IP Address      Type         State    Cost    Pri   DR                BDR
 172.16.1.254    Broadcast    DR       1       1     172.16.1.254    0.0.0.0
 172.16.10.1     Broadcast    DR       1       1     172.16.10.1     0.0.0.0
 172.16.20.1     Broadcast    DR       1       1     172.16.20.1     0.0.0.0
```

#### 3． 检查OSPF 单区域的配置结果

**命令**（R1，PDF 第 273 页）

```text
<R1>display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 172.16.1.254
                 Neighbors
 Area 0.0.0.0 interface 172.16.10.1(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 172.16.2.254     Address: 172.16.10.2
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.10.1  BDR: 172.16.10.2  MTU: 0
   Dead timer due in 35  sec
   Retrans timer interval: 5
   Neighbor is up for 00:07:38
   Authentication Sequence: [ 0 ]
                 Neighbors
 Area 0.0.0.0 interface 172.16.20.1(GigabitEthernet0/0/1)'s neighbors
 Router-ID: 172.16.3.254     Address: 172.16.20.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.20.1  BDR: 172.16.20.3  MTU: 0


   Dead timer due in 29  sec
   Retrans timer interval: 5
   Neighbor is up for 00:04:14
   Authentication Sequence: [ 0 ]
```

**命令**（R1，PDF 第 274 页）

```text
<R1>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 3        Routes : 4
OSPF routing table status : <Active>
Destinations : 3        Routes : 4
Destination/Mask    Proto   Pre  Cost    Flags  NextHop         Interface
172.16.2.0/24        OSPF    10   2         D   172.16.10.2  GigabitEthernet0/0/0
172.16.3.0/24        OSPF    10   2         D   172.16.20.3  GigabitEthernet0/0/1
172.16.30.0/24       OSPF    10   2         D   172.16.10.2  GigabitEthernet0/0/0
                        OSPF    10   2         D   172.16.20.3  GigabitEthernet0/0/1
OSPF routing table status : <Inactive>
Destinations : 0        Routes : 0
```

**命令**（PC，PDF 第 274 页）

```text
PC>ping 172.16.3.1
```

**回显**

```text
Ping 172.16.3.1: 32 data bytes, Press Ctrl_C to break
From 172.16.3.1: bytes=32 seq=1 ttl=126 time=31 ms
From 172.16.3.1: bytes=32 seq=2 ttl=126 time=32 ms
From 172.16.3.1: bytes=32 seq=3 ttl=126 time=15 ms
From 172.16.3.1: bytes=32 seq=4 ttl=126 time=16 ms
From 172.16.3.1: bytes=32 seq=5 ttl=126 time=16 ms
--- 172.16.3.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/22/32 ms
```

### 8.2 OSPF 多区域配置

#### 1． 基本配置

**命令**（R1，PDF 第 277 页）

```text
<R1>ping 10.0.15.5
```

**回显**

```text
PING 10.0.15.5: 56  data bytes, press CTRL_C to break
Reply from 10.0.15.5: bytes=56 Sequence=1 ttl=255 time=210 ms
Reply from 10.0.15.5: bytes=56 Sequence=2 ttl=255 time=60 ms
Reply from 10.0.15.5: bytes=56 Sequence=3 ttl=255 time=60 ms
Reply from 10.0.15.5: bytes=56 Sequence=4 ttl=255 time=30 ms
Reply from 10.0.15.5: bytes=56 Sequence=5 ttl=255 time=30 ms
--- 10.0.15.5 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 30/78/210 ms
```

#### 2． 配置骨干区域路由器

**命令**（PC，PDF 第 278 页）

```text
PC>ping 10.0.4.1
```

**回显**

```text
Ping 10.0.4.1: 32 data bytes, Press Ctrl_C to break
From 10.0.4.1: bytes=32 seq=1 ttl=124 time=15 ms
From 10.0.4.1: bytes=32 seq=2 ttl=124 time=16 ms
From 10.0.4.1: bytes=32 seq=3 ttl=124 time=31 ms
From 10.0.4.1: bytes=32 seq=4 ttl=124 time=15 ms
From 10.0.4.1: bytes=32 seq=5 ttl=124 time=32 ms
--- 10.0.4.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/21/32 ms
```

#### 3． 配置非骨干区域路由器

**命令**（R5，PDF 第 279 页）

```text
[R5]display ospf peer
```

**回显**

```text
OSPF Process 1 with Router-ID 10.0.15.5
Neighbors
Area 0.0.0.1 interface 10.0.15.5(GigabitEthernet0/0/0)'s neighbors
Router-ID: 10.0.12.1        Address: 10.0.15.1
State: Full  Mode:Nbr is  Slave  Priority: 1
DR: 10.0.15.5  BDR: 10.0.15.1  MTU: 0
Dead timer due in 34  sec
Retrans timer interval: 5
Neighbor is up for 00:07:46
Authentication Sequence: [ 0 ]
Neighbors
Area 0.0.0.1 interface 10.0.35.5(GigabitEthernet0/0/1)'s neighbors
Router-ID: 10.0.34.3        Address: 10.0.35.3
State: Full  Mode:Nbr is  Master  Priority: 1
DR: 10.0.35.5  BDR: 10.0.35.3  MTU: 0
Dead timer due in 36  sec
Retrans timer interval: 5
Neighbor is up for 00:05:33
Authentication Sequence: [ 0 ]
```

**命令**（R5，PDF 第 279 页）

```text
[R5]display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 6        Routes : 8
OSPF routing table status : <Active>
Destinations : 6        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.3.0/24          OSPF     10     2        D   10.0.35.3   GigabitEthernet0/0/1
10.0.4.0/24          OSPF     10     3        D   10.0.35.3   GigabitEthernet0/0/1
10.0.12.0/24         OSPF     10     2        D   10.0.15.1   GigabitEthernet0/0/0
10.0.13.0/24         OSPF     10     2        D   10.0.15.1   GigabitEthernet0/0/0
                       OSPF     10      2        D   10.0.35.3  GigabitEthernet0/0/1


10.0.24.0/24         OSPF     10     3        D   10.0.15.1  GigabitEthernet0/0/0
                       OSPF     10      3        D   10.0.35.3 GigabitEthernet0/0/1
10.0.34.0/24         OSPF    10       2        D   10.0.35.3  GigabitEthernet0/0/1
OSPF routing table status : <Inactive>
Destinations : 0        Routes : 0
```

**命令**（R5，PDF 第 280 页）

```text
<R5>display ospf lsdb
```

**回显**

```text
OSPF Process 1 with Router-ID 10.0.15.5
Link State Database
Area: 0.0.0.1
Type      LinkState ID    AdvRouter          Age  Len   Sequence   Metric
Router    10.0.12.1       10.0.12.1         1151  36    80000007       1
Router    10.0.34.3       10.0.34.3         1140  36    80000007       1
Router    10.0.15.5       10.0.15.5         1124  60    8000000C       1
Network   10.0.35.3       10.0.34.3         1140  32    80000004       0
Network   10.0.15.5       10.0.15.5         1145  32    80000005       0
Sum-Net   10.0.34.0       10.0.34.3         1137  28    80000005       1
Sum-Net   10.0.34.0       10.0.12.1          595  28    80000001       2
Sum-Net   10.0.13.0       10.0.12.1         1168  28    80000004       1
Sum-Net   10.0.13.0       10.0.34.3         1181  28    80000004       1
Sum-Net   10.0.12.0       10.0.12.1         1180  28    80000004       1
Sum-Net   10.0.12.0       10.0.34.3          516  28    80000001       2
Sum-Net   10.0.3.0        10.0.34.3         1179  28    80000004       1
Sum-Net   10.0.3.0        10.0.12.1         1125  28    80000004       2
```

**命令**（R6，PDF 第 281 页）

```text
<R6>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 9        Routes : 12
OSPF routing table status : <Active>
Destinations : 8        Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.1.0/24          OSPF    10   4           D   10.0.46.4   GigabitEthernet0/0/1
                       OSPF    10   4           D   10.0.26.2   GigabitEthernet0/0/0
10.0.3.0/24          OSPF    10   3           D   10.0.46.4   GigabitEthernet0/0/1
10.0.12.0/24         OSPF    10   2           D   10.0.26.2   GigabitEthernet0/0/0
10.0.13.0/24         OSPF    10   3           D   10.0.46.4   GigabitEthernet0/0/1
                       OSPF    10   3           D   10.0.26.2   GigabitEthernet0/0/0
10.0.15.0/24         OSPF    10   3           D   10.0.26.2   GigabitEthernet0/0/0
10.0.24.0/24         OSPF    10   2           D   10.0.26.2   GigabitEthernet0/0/0
                       OSPF    10   2           D   10.0.46.4   GigabitEthernet0/0/1
10.0.34.0/24         OSPF    10   2           D   10.0.46.4   GigabitEthernet0/0/1
10.0.35.0/24         OSPF    10   3           D   10.0.46.4   GigabitEthernet0/0/1
OSPF routing table status : <Inactive>
Destinations : 1        Routes : 1
```

**命令**（PC，PDF 第 281 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=124 time=32 ms
From 10.0.2.1: bytes=32 seq=2 ttl=124 time=47 ms
From 10.0.2.1: bytes=32 seq=3 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=4 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=5 ttl=124 time=31 ms
--- 10.0.2.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 31/34/47 ms
```

### 8.3 配置OSPF 的认证

#### 5. 基本配置

**命令**（R1，PDF 第 283 页）

```text
<R1>ping 10.0.12.2
```

**回显**

```text


PING 10.0.12.2: 56  data bytes, press CTRL_C to break
Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=120 ms
Reply from 10.0.12.2: bytes=56 Sequence=2 ttl=255 time=90 ms
Reply from 10.0.12.2: bytes=56 Sequence=3 ttl=255 time=60 ms
Reply from 10.0.12.2: bytes=56 Sequence=4 ttl=255 time=40 ms
Reply from 10.0.12.2: bytes=56 Sequence=5 ttl=255 time=30 ms
--- 10.0.12.2 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 30/68/120 ms
```

#### 6. 搭建OSPF 网络

**命令**（R1，PDF 第 285 页）

```text
<R1>ping 6.6.6.6
```

**回显**

```text
PING 6.6.6.6: 56  data bytes， press CTRL_C to break
Reply from 6.6.6.6: bytes=56 Sequence=1 ttl=252 time=30 ms
Reply from 6.6.6.6: bytes=56 Sequence=2 ttl=252 time=30 ms
Reply from 6.6.6.6: bytes=56 Sequence=3 ttl=252 time=40 ms
Reply from 6.6.6.6: bytes=56 Sequence=4 ttl=252 time=30 ms
Reply from 6.6.6.6: bytes=56 Sequence=5 ttl=252 time=30 ms
--- 6.6.6.6 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 30/32/40 ms
```

#### 7. 配置公司分部OSPF 区域明文认证

**命令**（R1，PDF 第 286 页）

```text
<R1>display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 1
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 ----------------------------------------------------------------------------
```

**命令**（R1，PDF 第 286 页）

```text
<R1>display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.0.12.1
                  Peer Statistic Information
 ----------------------------------------------------------------------------


 Area Id          Interface                        Neighbor id      State
 0.0.0.1          GigabitEthernet0/0/0             10.0.12.2        Full
 ----------------------------------------------------------------------------
```

**命令**（R2，PDF 第 287 页）

```text
[R2]display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.0.12.2
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/2             10.0.23.3        Full
 0.0.0.1          GigabitEthernet0/0/0             10.0.12.1        Full
 0.0.0.1          GigabitEthernet0/0/1             10.0.24.4        Full
 ----------------------------------------------------------------------------
```

#### 8. 配置公司总部OSPF 区域密文认证

**命令**（R3，PDF 第 288 页）

```text
<R3>display ospf peer brief
```

**回显**

```text

         OSPF Process 1 with Router-ID 10.0.23.3
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/2             10.0.12.2        Full
 0.0.0.0          GigabitEthernet0/0/0             10.0.35.5        Full
 0.0.0.0          GigabitEthernet0/0/1             10.0.36.6        Full
 ----------------------------------------------------------------------------
```

#### 9. 配置OSPF 链路认证

**命令**（R2，PDF 第 288 页）

```text
[R2]display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.0.12.2
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/2             10.0.23.3        Full
 0.0.0.1          GigabitEthernet0/0/0             10.0.12.1        Full
 ----------------------------------------------------------------------------
```

**命令**（R4，PDF 第 289 页）

```text
<R4>display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.0.24.4
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.1          GigabitEthernet0/0/0             10.0.12.2        Full
 ----------------------------------------------------------------------------
```

### 8.4 OSPF 被动接口配置

#### 1. 基本配置

**命令**（R1，PDF 第 291 页）

```text
<R1>ping 10.0.3.1
```

**回显**

```text
PING 10.0.3.1: 56  data bytes， press CTRL_C to break
Reply from 10.0.3.1: bytes=56 Sequence=1 ttl=128 time=30 ms
Reply from 10.0.3.1: bytes=56 Sequence=2 ttl=128 time=10 ms
Reply from 10.0.3.1: bytes=56 Sequence=3 ttl=128 time=1 ms
Reply from 10.0.3.1: bytes=56 Sequence=4 ttl=128 time=1 ms
Reply from 10.0.3.1: bytes=56 Sequence=5 ttl=128 time=10 ms
--- 10.0.3.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 1/10/30 ms
```

#### 2. 搭建OSPF 网络

**命令**（PC，PDF 第 292 页）

```text
PC>ping 10.0.4.1
```

**回显**

```text
Ping 10.0.4.1: 32 data bytes， Press Ctrl_C to break
From 10.0.4.1: bytes=32 seq=1 ttl=125 time=16 ms
From 10.0.4.1: bytes=32 seq=2 ttl=125 time=16 ms
From 10.0.4.1: bytes=32 seq=3 ttl=125 time=15 ms
From 10.0.4.1: bytes=32 seq=4 ttl=125 time=32 ms
From 10.0.4.1: bytes=32 seq=5 ttl=125 time=15 ms
--- 10.0.4.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 15/18/32 ms
```

#### 4. 验证被动接口

**命令**（R5，PDF 第 294 页）

```text
<R5>display ospf peer
```

**回显**

```text
OSPF Process 1 with Router-ID 10.0.30.5
```

**命令**（R1，PDF 第 294 页）

```text
<R1>display ip routing-table 10.0.1.1
```

**回显**

```text
Route Flags: R - relay， D - download to fib
----------------------------------------------------------------------------
Routing Table : Public
Summary Count : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.1.0/24          OSPF     10       3      D    10.0.13.3  GigabitEthernet0/0/1
```

**命令**（PC，PDF 第 294 页）

```text
PC>ping 10.0.4.1
```

**回显**

```text
Ping 10.0.4.1: 32 data bytes, Press Ctrl_C to break
From 10.0.4.1: bytes=32 seq=1 ttl=125 time=32 ms
From 10.0.4.1: bytes=32 seq=2 ttl=125 time=46 ms
From 10.0.4.1: bytes=32 seq=3 ttl=125 time=47 ms
From 10.0.4.1: bytes=32 seq=4 ttl=125 time=32 ms
From 10.0.4.1: bytes=32 seq=5 ttl=125 time=31 ms
--- 10.0.4.1 ping statistics ---
  5 packet(s) transmitted


  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/37/47 ms
```

### 8.5 理解OSPF Router-ID

#### 1. 验证Router-ID 选举规则

**命令**（R1，PDF 第 297 页）

```text
[R1]display Router-ID
```

**回显**

```text
Router-ID:0.0.0.0
```

**命令**（R1，PDF 第 297 页）

```text
<R1>display ip interface brief
```

**回显**

```text
*down: administratively down
^down: standby
(l): loopback
(s): spoofing
The number of interface that is UP in Physical is 4
The number of interface that is DOWN in Physical is 1
The number of interface that is UP in Protocol is 4
The number of interface that is DOWN in Protocol is 1
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0            10.0.1.254/24         up         up
GigabitEthernet0/0/1            10.0.12.1/24          up         up
GigabitEthernet0/0/2             unassigned           down       down
LoopBack0                          1.1.1.1/32           up         up(s)
NULL0                               unassigned           up         up(s)
```

**命令**（R1，PDF 第 297 页）

```text
[R1]display Router-ID
```

**回显**

```text
Router-ID:10.0.12.1
```

**命令**（R1，PDF 第 298 页）

```text
[R1]display Router-ID
```

**回显**

```text
Router-ID:1.1.1.1
```

#### 2. 基本配置

**命令**（R1，PDF 第 298 页）

```text
<R1>ping 10.0.1.1
```

**回显**

```text
  PING 10.0.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.0.1.1: bytes=56 Sequence=1 ttl=128 time=170 ms
    Reply from 10.0.1.1: bytes=56 Sequence=2 ttl=128 time=70 ms
    Reply from 10.0.1.1: bytes=56 Sequence=3 ttl=128 time=30 ms
    Reply from 10.0.1.1: bytes=56 Sequence=4 ttl=128 time=30 ms
    Reply from 10.0.1.1: bytes=56 Sequence=5 ttl=128 time=10 ms
  --- 10.0.1.1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss


    round-trip min/avg/max = 10/62/170 ms
```

#### 3. 理解OSPF 的Router-ID

**命令**（PC，PDF 第 299 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=2 ttl=124 time=47 ms
From 10.0.2.1: bytes=32 seq=3 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=4 ttl=124 time=32 ms
From 10.0.2.1: bytes=32 seq=5 ttl=124 time=31 ms


--- 10.0.2.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/34/47 ms
```

**命令**（R2，PDF 第 300 页）

```text
<R2>reset ospf process
```

**回显**

```text
Warning: The OSPF process will be reset. Continue? [Y/N]:y
```

**命令**（R2，PDF 第 300 页）

```text
<R2>display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 3.3.3.3
                 Neighbors
 Area 0.0.0.0 interface 10.0.12.2(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 1.1.1.1          Address: 10.0.12.1
   State: Full  Mode:Nbr is  Slave  Priority: 1
   DR: 10.0.12.1  BDR: 10.0.12.2  MTU: 0
   Dead timer due in 40  sec
   Retrans timer interval: 5
   Neighbor is up for 00:01:36
   Authentication Sequence: [ 0 ]


 Neighbors
 Area 0.0.0.0 interface 10.0.24.2(GigabitEthernet0/0/2)'s neighbors
 Router ID: 4.4.4.4          Address: 10.0.24.4
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 10.0.24.4  BDR: 10.0.24.2  MTU: 0
   Dead timer due in 40  sec
   Retrans timer interval: 5
   Neighbor is up for 00:00:40
   Authentication Sequence: [ 0 ]
```

**命令**（PC，PDF 第 300 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!


--- 10.0.2.1 ping statistics ---
  5 packet(s) transmitted
  0 packet(s) received
  100.00% packet loss
```

**命令**（R4，PDF 第 301 页）

```text
<R4>reset ospf process
```

**回显**

```text
Warning: The OSPF process will be reset. Continue? [Y/N]:y
```

**命令**（R2，PDF 第 301 页）

```text
<R2>display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 2.2.2.2
                  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/0             1.1.1.1          Full
 0.0.0.0          GigabitEthernet0/0/1             3.3.3.3          Full
 0.0.0.0          GigabitEthernet0/0/2             3.3.3.3          Full
 ----------------------------------------------------------------------------
```

**命令**（R2，PDF 第 301 页）

```text
<R2>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 2        Routes : 2
OSPF routing table status : <Active>
Destinations : 2        Routes : 2
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.1.0/24          OSPF    10   2           D   10.0.12.1   GigabitEthernet0/0/0
10.0.3.0/24          OSPF    10   2           D   10.0.24.4   GigabitEthernet0/0/2
OSPF routing table status : <Inactive>
         Destinations : 0        Routes : 0
```

**命令**（PC，PDF 第 302 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

### 8.6 OSPF 的DR 与BDR

#### 1. 基本配置

**命令**（R1，PDF 第 304 页）

```text
<R1>ping 172.16.1.4
```

**回显**

```text
  PING 172.16.1.4: 56  data bytes, press CTRL_C to break
    Reply from 172.16.1.4: bytes=56 Sequence=1 ttl=255 time=100 ms
    Reply from 172.16.1.4: bytes=56 Sequence=2 ttl=255 time=70 ms
    Reply from 172.16.1.4: bytes=56 Sequence=3 ttl=255 time=70 ms
    Reply from 172.16.1.4: bytes=56 Sequence=4 ttl=255 time=30 ms
    Reply from 172.16.1.4: bytes=56 Sequence=5 ttl=255 time=50 ms
  --- 172.16.1.4 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 30/64/100 ms
```

#### 2. 搭建基本的OSPF 网络

**命令**（R1，PDF 第 305 页）

```text
<R1>display ospf peer brief
```

**回显**

```text
         OSPF Process 1 with Router-ID 1.1.1.1
                  Peer Statistic Information
------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/0             2.2.2.2          Full
 0.0.0.0          GigabitEthernet0/0/0             3.3.3.3          Full
 0.0.0.0          GigabitEthernet0/0/0             4.4.4.4          Full
----------------------------------------------------------------------------
```

#### 3. 查看缺省情况下的DR/BDR 状态

**命令**（R1，PDF 第 306 页）

```text
[R1]display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 1.1.1.1
                 Neighbors
 Area 0.0.0.0 interface 172.16.1.1(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 2.2.2.2          Address: 172.16.1.2
   State: 2-Way  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 35  sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:00
   Authentication Sequence: [ 0 ]
 Router-ID: 3.3.3.3          Address: 172.16.1.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 34  sec
   Retrans timer interval: 5
   Neighbor is up for 00:00:48
   Authentication Sequence: [ 0 ]
 Router-ID: 4.4.4.4          Address: 172.16.1.4
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 34  sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:46
   Authentication Sequence: [ 0 ]
```

**命令**（R1，PDF 第 307 页）

```text
[R1]display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 1.1.1.1
                 Neighbors
 Area 0.0.0.0 interface 172.16.1.1(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 2.2.2.2          Address: 172.16.1.2
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: None   BDR: None   MTU: 0
   Dead timer due in 109 sec
   Retrans timer interval: 0
   Neighbor is up for 00:01:16
   Authentication Sequence: [ 0 ]
 Router-ID: 3.3.3.3          Address: 172.16.1.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: None   BDR: None   MTU: 0
   Dead timer due in 103 sec
   Retrans timer interval: 0
   Neighbor is up for 00:01:02
   Authentication Sequence: [ 0 ]
 Router-ID: 4.4.4.4          Address: 172.16.1.4
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: None   BDR: None   MTU: 0
   Dead timer due in 113 sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:57
   Authentication Sequence: [ 0 ]
```

#### 4. 根据现网需求影响DR/BDR 选举

**命令**（R1，PDF 第 308 页）

```text
[R1]display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 1.1.1.1
                 Neighbors
 Area 0.0.0.0 interface 172.16.1.1(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 2.2.2.2          Address: 172.16.1.2
   State: 2-Way  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 35  sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:00
   Authentication Sequence: [ 0 ]
 Router-ID: 3.3.3.3          Address: 172.16.1.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 34  sec
   Retrans timer interval: 5


   Neighbor is up for 00:00:48
   Authentication Sequence: [ 0 ]
 Router-ID: 4.4.4.4          Address: 172.16.1.4
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.4  BDR: 172.16.1.3  MTU: 0
   Dead timer due in 34  sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:46
   Authentication Sequence: [ 0 ]
```

**命令**（R1，PDF 第 309 页）

```text
<R1>display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 1.1.1.1
                 Neighbors
 Area 0.0.0.0 interface 172.16.1.1(GigabitEthernet0/0/0)'s neighbors
 Router-ID: 2.2.2.2          Address: 172.16.1.2
   State: Full  Mode:Nbr is  Master  Priority: 50
   DR: 172.16.1.1  BDR: 172.16.1.2  MTU: 0
   Dead timer due in 28  sec
   Retrans timer interval: 5
   Neighbor is up for 00:00:19
   Authentication Sequence: [ 0 ]
 Router-ID: 3.3.3.3          Address: 172.16.1.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 172.16.1.1  BDR: 172.16.1.2  MTU: 0
   Dead timer due in 32  sec
   Retrans timer interval: 5
   Neighbor is up for 00:00:04
   Authentication Sequence: [ 0 ]
 Router-ID: 4.4.4.4          Address: 172.16.1.4
   State: Full  Mode:Nbr is  Master  Priority: 0
   DR: 172.16.1.1  BDR: 172.16.1.2  MTU: 0
   Dead timer due in 29  sec
   Retrans timer interval: 5
   Neighbor is up for 00:00:28
   Authentication Sequence: [ 0 ]
```

### 8.7 OSPF 开销值、协议优先级及计时器的修改

#### 1. 基本配置

**命令**（R1，PDF 第 312 页）

```text
<R1>ping 10.0.12.2
```

**回显**

```text
  PING 10.0.12.2: 56  data bytes， press CTRL_C to break
    Reply from 10.0.12.2: bytes=56 Sequence=1 ttl=255 time=50 ms
    Reply from 10.0.12.2: bytes=56 Sequence=2 ttl=255 time=40 ms
    Reply from 10.0.12.2: bytes=56 Sequence=3 ttl=255 time=20 ms
    Reply from 10.0.12.2: bytes=56 Sequence=4 ttl=255 time=10 ms
    Reply from 10.0.12.2: bytes=56 Sequence=5 ttl=255 time=40 ms
  --- 10.0.12.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 10/32/50 ms
```

#### 2. 配置协议优先级

**命令**（PC，PDF 第 313 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes， Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=124 time=47 ms
From 10.0.2.1: bytes=32 seq=2 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=3 ttl=124 time=47 ms
From 10.0.2.1: bytes=32 seq=4 ttl=124 time=31 ms
From 10.0.2.1: bytes=32 seq=5 ttl=124 time=47 ms
--- 10.0.2.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/40/47 ms
```

**命令**（R1，PDF 第 313 页）

```text
[R1]display ip routing-table 10.0.2.0
```

**回显**

```text
Route Flags: R - relay， D - download to fib
----------------------------------------------------------------------------
Routing Table : Public


Summary Count : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.2.0/24          OSPF    10   98          D   10.0.24.2       Serial4/0/0
```

**命令**（R1，PDF 第 314 页）

```text
<R1>display ip routing-table 10.0.2.0
```

**回显**

```text
Route Flags: R - relay， D - download to fib
---------------------------------------------------------------------------
Routing Table : Public
Summary Count : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.2.0/24          RIP     100  3           D   10.0.13.3   GigabitEthernet0/0/1
```

**命令**（R4，PDF 第 314 页）

```text
<R4>display ip routing-table 10.0.1.1
```

**回显**

```text
Route Flags: R - relay， D - download to fib
---------------------------------------------------------------------------
Routing Table : Public
Summary Count : 1


Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.1.0/24      RIP     100  2           D   10.0.34.3   GigabitEthernet0/0/0
```

#### 3. 配置OSPF 开销值

**命令**（R1，PDF 第 315 页）

```text
<R1>display ip routing-table  10.0.2.0
```

**回显**

```text
Route Flags: R - relay， D - download to fib
----------------------------------------------------------------------------
Routing Table : Public
Summary Count : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.2.0/24          OSPF    110  4           D   10.0.13.3   GigabitEthernet0/0/1
```

**命令**（R1，PDF 第 316 页）

```text
<R1>display ip routing-table 10.0.2.0
```

**回显**

```text
Route Flags: R - relay， D - download to fib
----------------------------------------------------------------------------
Routing Table : Public
Summary Count : 1
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
10.0.2.0/24          OSPF    110  98          D   10.0.24.2       Serial4/0/0
```

#### 4. 配置OSPF 计时器

**命令**（R1，PDF 第 316 页）

```text
<R1>display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.0.1.254


                 Neighbors
 Area 0.0.0.0 interface 10.0.13.1(GigabitEthernet0/0/1)'s neighbors
 Router-ID: 10.0.13.3        Address: 10.0.13.3
   State: Full  Mode:Nbr is  Master  Priority: 1
   DR: 10.0.13.3  BDR: None   MTU: 0
   Dead timer due in 79  sec
   Retrans timer interval: 0
   Neighbor is up for 00:00:18
   Authentication Sequence: [ 0 ]
```

### 8.8 连接RIP 与OSPF 网络

#### 1. 基本配置

**命令**（R2，PDF 第 319 页）

```text
[R2]ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=128 time=50 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=128 time=60 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=128 time=80 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=128 time=30 ms
    Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=128 time=60 ms
  --- 10.1.1.1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/56/80 ms
```

#### 2. 搭建RIP 和OSPF 网络

**命令**（R1，PDF 第 320 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask   Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  RIP     100  1           D   10.2.2.2     GigabitEthernet0/0/0
       10.2.2.0/24  Direct  0    0           D   10.2.2.1     GigabitEthernet0/0/0
       10.2.2.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
       20.1.1.0/24  OSPF    10   2           D   20.2.2.3     GigabitEthernet0/0/1
       20.2.2.0/24  Direct  0    0           D   20.2.2.1     GigabitEthernet0/0/1
       20.2.2.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 3. 配置双向路由引入

**命令**（R3，PDF 第 320 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask  Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  O_ASE   150  1           D   20.2.2.1     GigabitEthernet0/0/1
       10.2.2.0/24  O_ASE   150  1           D   20.2.2.1     GigabitEthernet0/0/1
       20.1.1.0/24  Direct  0    0           D   20.1.1.254   GigabitEthernet0/0/0
     20.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0


       20.2.2.0/24  Direct  0    0           D   20.2.2.3     GigabitEthernet0/0/1
       20.2.2.3/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R2，PDF 第 321 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask   Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  Direct  0    0           D   10.1.1.254   GigabitEthernet0/0/1
     10.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       10.2.2.0/24  Direct  0    0           D   10.2.2.2     GigabitEthernet0/0/0
       10.2.2.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
       20.1.1.0/24  RIP     100  1           D   10.2.2.1     GigabitEthernet0/0/0
       20.2.2.0/24  RIP     100  1           D   10.2.2.1     GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 4. 手工配置引入时的开销值

**命令**（R2，PDF 第 321 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib


----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  Direct  0    0           D   10.1.1.254   GigabitEthernet0/0/1
     10.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       10.2.2.0/24  Direct  0    0           D   10.2.2.2     GigabitEthernet0/0/0
       10.2.2.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
       20.1.1.0/24  RIP     100  4           D   10.2.2.1     GigabitEthernet0/0/0
       20.2.2.0/24  RIP     100  4           D   10.2.2.1     GigabitEthernet0/0/0
       24.1.1.0/24  Direct  0    0           D   24.1.1.2     GigabitEthernet0/0/2
       24.1.1.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/2
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

### 8.9 使用RIP、OSPF 发布默认路由

#### 2. 配置RIP 和OSPF 路由协议

**命令**（R2，PDF 第 325 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
---------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask  Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  Direct  0    0           D   10.1.1.254   GigabitEthernet0/0/1
     10.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       10.2.2.0/24  Direct  0    0           D   10.2.2.2     GigabitEthernet0/0/0
       10.2.2.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R3，PDF 第 325 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       20.1.1.0/24  Direct  0    0           D   20.1.1.254   GigabitEthernet0/0/0
     20.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
       20.2.2.0/24  Direct  0    0           D   20.2.2.3     GigabitEthernet0/0/1
       20.2.2.3/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 326 页）

```text
PC>ping 20.1.1.1
```

**回显**

```text
Ping 20.1.1.1: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

#### 3. 配置RIP 发布默认路由

**命令**（R2，PDF 第 326 页）

```text
[R2]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask  Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   RIP     100  1           D   10.2.2.1      GigabitEthernet0/0/0
       10.1.1.0/24  Direct  0    0           D   10.1.1.254   GigabitEthernet0/0/1
     10.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       10.2.2.0/24  Direct  0    0           D   10.2.2.2     GigabitEthernet0/0/0
       10.2.2.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 4. 配置OSPF 发布默认路由

**命令**（R3，PDF 第 327 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask   Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   O_ASE   150  1           D   20.2.2.1     GigabitEthernet0/0/1
       20.1.1.0/24  Direct  0    0           D   20.1.1.254   GigabitEthernet0/0/0
     20.1.1.254/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
       20.2.2.0/24  Direct  0    0           D   20.2.2.3     GigabitEthernet0/0/1
       20.2.2.3/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（PC，PDF 第 327 页）

```text
PC>ping 20.1.1.1
```

**回显**

```text
Ping 20.1.1.1: 32 data bytes, Press Ctrl_C to break
From 20.1.1.1: bytes=32 seq=1 ttl=125 time=109 ms
From 20.1.1.1: bytes=32 seq=2 ttl=125 time=78 ms
From 20.1.1.1: bytes=32 seq=3 ttl=125 time=78 ms
From 20.1.1.1: bytes=32 seq=4 ttl=125 time=94 ms
From 20.1.1.1: bytes=32 seq=5 ttl=125 time=62 ms
--- 20.1.1.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 62/84/109 ms
```

## 第九章 VRRP

### 9.1 VRRP 基本配置

#### 1. 基本配置

**命令**（R1，PDF 第 330 页）

```text
[R1]ping 172.16.2.100
```

**回显**

```text
  PING 172.16.2.100: 56  data bytes, press CTRL_C to break
    Reply from 172.16.2.100: bytes=56 Sequence=1 ttl=255 time=110 ms
    Reply from 172.16.2.100: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 172.16.2.100: bytes=56 Sequence=3 ttl=255 time=1 ms
    Reply from 172.16.2.100: bytes=56 Sequence=4 ttl=255 time=20 ms


    Reply from 172.16.2.100: bytes=56 Sequence=5 ttl=255 time=50 ms
  --- 172.16.2.100 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/38/110 ms
```

#### 2. 部署OSPF 网络

**命令**（R1，PDF 第 331 页）

```text
[R1]display ospf peer brief
```

**回显**

```text

 OSPF Process 1 with Router-ID 172.16.2.254


  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          GigabitEthernet0/0/0             172.16.1.100     Full
 0.0.0.0          GigabitEthernet0/0/1             172.16.1.200     Full
 ----------------------------------------------------------------------------
```

#### 3. 配置VRRP 协议

**命令**（R2，PDF 第 332 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.100
    PriorityRun : 120
    PriorityConfig : 120
    MasterPriority : 120
Preempt : YES   Delay Time : 0 s
……
```

**命令**（R3，PDF 第 332 页）

```text
[R3]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Backup
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.100
    PriorityRun : 100
    PriorityConfig : 100
    MasterPriority : 120
Preempt : YES   Delay Time : 0 s
……
```

**命令**（R2，PDF 第 333 页）

```text
[R2]display vrrp brief
```

**回显**

```text
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Master       Eth1/0/1                 Normal   172.16.1.254
----------------------------------------------------------------
Total:1     Master:1     Backup:0     Non-active:0
```

**命令**（R2，PDF 第 333 页）

```text
[R2]display vrrp interface ethernet1/0/1
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.100
    PriorityRun : 120
    PriorityConfig : 120
    MasterPriority : 120
    Preempt : YES   Delay Time : 0 s
……
```

**命令**（PC，PDF 第 333 页）

```text
PC>tracert 172.16.2.254
```

**回显**

```text
traceroute to 172.16.2.254, 8 hops max
(ICMP), press Ctrl+C to stop
 1  172.16.1.100   32 ms  31 ms  15 ms
 2  172.16.2.254   63 ms  62 ms  47 ms
```

#### 4. 验证VRRP 主备切换

**命令**（R3，PDF 第 333 页）

```text
[R3]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master


    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.200
    PriorityRun : 100
    PriorityConfig : 100
    MasterPriority : 100
    Preempt : YES   Delay Time : 0 s
……
```

**命令**（PC，PDF 第 334 页）

```text
PC>tracert 172.16.2.254
```

**回显**

```text
traceroute to 172.16.2.254, 8 hops max
(ICMP), press Ctrl+C to stop
 1  172.16.1.200   63 ms  15 ms  32 ms
 2  172.16.2.254   62 ms  62 ms  32 ms
```

**命令**（R2，PDF 第 334 页）

```text
[R2]display vrrp brief
```

**回显**

```text
Total:1     Master:1     Backup:0     Non-active:0
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Master       Eth1/0/1                 Normal   172.16.1.254
```

**命令**（R3，PDF 第 334 页）

```text
[R3]display vrrp brief
```

**回显**

```text
Total:1     Master:1     Backup:0     Non-active:0
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Backup       Eth1/0/1                 Normal   172.16.1.254
```

**命令**（PC，PDF 第 334 页）

```text
PC>tracert 172.16.2.254
```

**回显**

```text
traceroute to 172.16.2.254, 8 hops max
(ICMP), press Ctrl+C to stop
1  172.16.1.100   47 ms  47 ms  46 ms
2  172.16.2.254   78 ms  78 ms  62 ms
```

### 9.2 配置VRRP 多备份组

#### 1. 基本配置

**命令**（PC，PDF 第 336 页）

```text
PC>ping 172.16.1.2
```

**回显**

```text
Ping 172.16.1.2: 32 data bytes, Press Ctrl_C to break
From 172.16.1.2: bytes=32 seq=1 ttl=128 time=31 ms
From 172.16.1.2: bytes=32 seq=2 ttl=128 time=32 ms
From 172.16.1.2: bytes=32 seq=3 ttl=128 time=31 ms
From 172.16.1.2: bytes=32 seq=4 ttl=128 time=15 ms
From 172.16.1.2: bytes=32 seq=5 ttl=128 time=16 ms
--- 172.16.1.2 ping statistics ---


  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/25/32 ms
```

#### 3. 配置VRRP 双备份组

**命令**（R3，PDF 第 338 页）

```text
[R3]display vrrp brief
```

**回显**

```text
Total:1     Master:0     Backup:1     Non-active:0
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Backup       Eth1/0/1                 Normal   172.16.1.254
```

**命令**（R2，PDF 第 338 页）

```text
[R2]display vrrp brief
```

**回显**

```text
Total:2     Master:1     Backup:1     Non-active:0
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Master       Eth1/0/1                 Normal   172.16.1.254
2     Backup       Eth1/0/1                 Normal   172.16.1.253
```

**命令**（R3，PDF 第 338 页）

```text
[R3]display vrrp brief
```

**回显**

```text
Total:2     Master:1     Backup:1     Non-active:0
VRID  State        Interface                Type     Virtual IP


----------------------------------------------------------------
1     Backup       Eth1/0/1                 Normal   172.16.1.254
2     Master       Eth1/0/1                 Normal   172.16.1.253
```

**命令**（PC，PDF 第 339 页）

```text
PC>tracert 172.16.2.254
```

**回显**

```text
traceroute to 172.16.2.254, 8 hops max
(ICMP), press Ctrl+C to stop
 1  172.16.1.100   47 ms  15 ms  47 ms
 2  172.16.2.254   62 ms  63 ms  31 ms
```

**命令**（PC，PDF 第 339 页）

```text
PC>tracert 172.16.3.254
```

**回显**

```text
traceroute to 172.16.3.254, 8 hops max
(ICMP), press Ctrl+C to stop
 1  172.16.1.200   46 ms  47 ms  31 ms
 2  172.16.3.254   63 ms  62 ms  63 ms
```

#### 4. 验证VRRP 抢占特性

**命令**（R2-Ethernet1/0/1，PDF 第 339 页）

```text
[R2-Ethernet1/0/1]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
State : Master
……
  Ethernet1/0/1 | Virtual Router 2
    State : Backup
    Virtual IP : 172.16.1.253
    Master IP : 172.16.1.200
    PriorityRun : 200
    PriorityConfig : 200
    MasterPriority : 120
    Preempt : NO


    TimerRun : 1 s
……
```

#### 5. 配置虚拟IP 拥有者

**命令**（R3，PDF 第 340 页）

```text
[R3]display vrrp brief
```

**回显**

```text
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Backup       Eth1/0/1                 Normal   172.16.1.254
2     Master       Eth1/0/1                 Normal   172.16.1.253
----------------------------------------------------------------
Total:2     Master:1     Backup:1     Non-active:0
```

**命令**（R2，PDF 第 340 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.254
    PriorityRun : 255
    PriorityConfig : 120
    MasterPriority : 255
    Preempt : YES   Delay Time : 0 s
……
```

### 9.3 配置VRRP 的跟踪接口及认证

#### 1. 基本配置

**命令**（R2，PDF 第 342 页）

```text
[R2]ping 172.16.1.1
```

**回显**

```text
  PING 172.16.1.1: 56  data bytes, press CTRL_C to break
    Reply from 172.16.1.1: bytes=56 Sequence=1 ttl=128 time=80 ms
    Reply from 172.16.1.1: bytes=56 Sequence=2 ttl=128 time=50 ms
    Reply from 172.16.1.1: bytes=56 Sequence=3 ttl=128 time=40 ms
    Reply from 172.16.1.1: bytes=56 Sequence=4 ttl=128 time=30 ms


    Reply from 172.16.1.1: bytes=56 Sequence=5 ttl=128 time=20 ms
  --- 172.16.1.1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 20/44/80 ms
```

#### 3. VRRP 基本配置

**命令**（R2，PDF 第 344 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.100
    PriorityRun : 120
    PriorityConfig : 120
MasterPriority : 120
……
```

**命令**（R3，PDF 第 344 页）

```text
[R3]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Backup
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.100
    PriorityRun : 100
    PriorityConfig : 100
    MasterPriority : 120
……
```

**命令**（R2，PDF 第 344 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
……
```

#### 4. 配置上行接口监视

**命令**（R2，PDF 第 345 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
    State : Backup
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.200
    PriorityRun : 70
    PriorityConfig : 120
    MasterPriority : 100
    Preempt : YES   Delay Time : 0 s
    TimerRun : 1 s
    TimerConfig : 1 s
    Auth type : NONE
    Virtual MAC : 0000-5e00-0101
    Check TTL : YES
    Config type : normal-vrrp
    Backup-forward : disabled
    Track IF : GigabitEthernet0/0/0   Priority reduced : 50
    IF state : DOWN
    Create time : 2013-06-23 18:53:52 UTC-05:13
Last change time : 2013-06-23 19:21:15 UTC-05:13
```

**命令**（R3，PDF 第 345 页）

```text
[R3]display vrrp
```

**回显**

```text


  Ethernet1/0/1 | Virtual Router 1
    State : Master
    Virtual IP : 172.16.1.254
    Master IP : 172.16.1.200
    PriorityRun : 100
    PriorityConfig : 100
    MasterPriority : 100
    Preempt : YES   Delay Time : 0 s
……
```

#### 5. 在R2 和R3 上配置VRRP 认证

**命令**（R2，PDF 第 346 页）

```text
[R2]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
……
    Auth type : MD5   Auth key : %$%$!B56J6".AW`Os:5nOIM96GU"%$%$
    Virtual MAC : 0000-5e00-0101
……
```

**命令**（R3，PDF 第 346 页）

```text
[R3]display vrrp
```

**回显**

```text
  Ethernet1/0/1 | Virtual Router 1
……
    Auth type : MD5   Auth key : %$%$xASELV]Z77V(rDFgUna@6FBd%$%$
    Virtual MAC : 0000-5e00-0101
……
```

## 第十章 基础过滤工具

### 10.1 配置基本的访问控制列表

#### 1. 基本配置

**命令**（R1，PDF 第 349 页）

```text
[R1]ping 10.0.13.3
```

**回显**

```text
PING 10.0.13.3: 56  data bytes, press CTRL_C to break
Reply from 10.0.13.3: bytes=56 Sequence=1 ttl=255 time=130 ms
Reply from 10.0.13.3: bytes=56 Sequence=2 ttl=255 time=60 ms
Reply from 10.0.13.3: bytes=56 Sequence=3 ttl=255 time=40 ms
Reply from 10.0.13.3: bytes=56 Sequence=4 ttl=255 time=30 ms
Reply from 10.0.13.3: bytes=56 Sequence=5 ttl=255 time=10 ms


--- 10.0.13.3 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/54/130 ms
```

#### 2. 搭建OSPF 网络

**命令**（R1，PDF 第 350 页）

```text
<R1>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 4        Routes : 4
OSPF routing table status : <Active>
Destinations : 4        Routes : 4
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
3.3.3.3/32            OSPF    10   1           D   10.0.13.3  GigabitEthernet0/0/0
4.4.4.4/32            OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
10.0.23.0/24          OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0


10.0.34.0/24          OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
OSPF routing table status : <Inactive>
Destinations : 0        Routes : 0
```

**命令**（R1，PDF 第 351 页）

```text
<R1>ping -a 1.1.1.1 4.4.4.4
```

**回显**

```text
PING 4.4.4.4: 56  data bytes, press CTRL_C to break
Reply from 4.4.4.4: bytes=56 Sequence=1 ttl=254 time=20 ms
Reply from 4.4.4.4: bytes=56 Sequence=2 ttl=254 time=20 ms
Reply from 4.4.4.4: bytes=56 Sequence=3 ttl=254 time=10 ms
Reply from 4.4.4.4: bytes=56 Sequence=4 ttl=254 time=20 ms
Reply from 4.4.4.4: bytes=56 Sequence=5 ttl=254 time=20 ms
--- 4.4.4.4 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/18/20 ms
```

#### 3. 配置基本ACL 控制访问

**命令**（R4-ui-vty0-4，PDF 第 351 页）

```text
[R4-ui-vty0-4]authentication-mode password
```

**回显**

```text
Please configure the login password (maximum length 16):huawei
```

**命令**（R1，PDF 第 351 页）

```text
<R1>telnet 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Connected to 4.4.4.4 ...
Login authentication
Password:
```

**命令**（R2，PDF 第 351 页）

```text
<R2>telnet 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...


Connected to 4.4.4.4 ...
Login authentication
Password:
```

**命令**（R1，PDF 第 352 页）

```text
<R1>telnet -a 1.1.1.1 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Connected to 4.4.4.4 ...
Login authentication
Password:
```

**命令**（R2，PDF 第 352 页）

```text
<R2>telnet 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Error: Can't connect to the remote host
```

#### 4. 基本ACL 的语法规则

**命令**（R4，PDF 第 353 页）

```text
[R4]display acl all
```

**回显**

```text
 Total quantity of nonempty ACL number is 1
Basic ACL 2000, 2 rules
Acl's step is 5
 rule 5 permit source 1.1.1.1 0
 rule 10 deny
```

**命令**（R3，PDF 第 353 页）

```text
<R3>telnet -a 3.3.3.3 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Error: Can't connect to the remote host
```

**命令**（R3，PDF 第 353 页）

```text
<R3>telnet -a 3.3.3.3 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...


Connected to 4.4.4.4 ...
Login authentication
Password:
```

### 10.2 配置高级的访问控制列表

#### 1. 基本配置

**命令**（R1，PDF 第 355 页）

```text
[R1]ping 10.0.13.3
```

**回显**

```text
PING 10.0.13.3: 56  data bytes, press CTRL_C to break
Reply from 10.0.13.3: bytes=56 Sequence=1 ttl=255 time=130 ms
Reply from 10.0.13.3: bytes=56 Sequence=2 ttl=255 time=60 ms


Reply from 10.0.13.3: bytes=56 Sequence=3 ttl=255 time=40 ms
Reply from 10.0.13.3: bytes=56 Sequence=4 ttl=255 time=30 ms
Reply from 10.0.13.3: bytes=56 Sequence=5 ttl=255 time=10 ms
--- 10.0.13.3 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/54/130 ms
```

#### 2. 搭建OSPF 网络

**命令**（R1，PDF 第 356 页）

```text
<R1>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
Destinations : 5        Routes : 5
OSPF routing table status : <Active>
Destinations : 5        Routes : 5


Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
3.3.3.3/32            OSPF    10   1           D   10.0.13.3  GigabitEthernet0/0/0
4.4.4.4/32            OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
40.40.40.40/32       OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
10.0.23.0/24          OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
10.0.34.0/24          OSPF    10   2           D   10.0.13.3  GigabitEthernet0/0/0
OSPF routing table status : <Inactive>
Destinations : 0        Routes : 0
```

#### 3. 配置基本ACL 控制访问

**命令**（R1，PDF 第 357 页）

```text
<R1>telnet –a 1.1.1.1 4.4.4.4
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Connected to 4.4.4.4 ...
Login authentication
Password:
```

**命令**（R1，PDF 第 357 页）

```text
<R1>telnet –a 1.1.1.1 40.40.40.40
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 40.40.40.40 ...
Connected to 40.40.40.40 ...
Login authentication
Password:
```

#### 4. 配置高级ACL 控制访问

**命令**（R1-acl-adv-3000，PDF 第 358 页）

```text
[R1-acl-adv-3000]dis acl all
```

**回显**

```text
 Total quantity of nonempty ACL number is 1
Advanced ACL 3000, 1 rule
Acl's step is 5
 rule 5 permit ip source 1.1.1.1 0 destination 4.4.4.4 0
```

**命令**（R1，PDF 第 358 页）

```text
<R1>telnet -a 1.1.1.1 40.40.40.40
```

**回显**

```text
Press CTRL_] to quit telnet mode
Trying 40.40.40.40 ...
Error: Can't connect to the remote host
```

### 10.3 配置前缀列表

#### 1. 基本配置

**命令**（R1，PDF 第 360 页）

```text
<R1>ping 20.1.1.2
```

**回显**

```text
  PING 20.1.1.2: 56  data bytes, press CTRL_C to break
    Reply from 20.1.1.2: bytes=56 Sequence=1 ttl=255 time=60 ms
    Reply from 20.1.1.2: bytes=56 Sequence=2 ttl=255 time=50 ms
    Reply from 20.1.1.2: bytes=56 Sequence=3 ttl=255 time=30 ms


    Reply from 20.1.1.2: bytes=56 Sequence=4 ttl=255 time=50 ms
Reply from 20.1.1.2: bytes=56 Sequence=5 ttl=255 time=40 ms
--- 172.16.2.100 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/38/110 ms
```

#### 2. 搭建RIP 网络

**命令**（R4，PDF 第 361 页）

```text
[R4]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  RIP     100  2           D   40.1.1.1     GigabitEthernet0/0/0
       20.1.1.0/24  RIP     100  1           D   40.1.1.1     GigabitEthernet0/0/0
30.1.1.0/24  RIP     100  1           D   40.1.1.1     GigabitEthernet0/0/0
       40.1.1.0/24  Direct  0    0          D   40.1.1.4      GigabitEthernet0/0/0
       40.1.1.4/32  Direct  0    0          D   127.0.0.1     GigabitEthernet0/0/0


      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R4，PDF 第 362 页）

```text
[R4]ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=126 time=150 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=126 time=100 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=126 time=100 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=126 time=90 ms
Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=126 time=100 ms
……
```

**命令**（R4，PDF 第 362 页）

```text
[R4]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  RIP     100  2          D   40.1.1.1      GigabitEthernet0/0/0
       10.1.1.0/25  RIP     100  2          D   40.1.1.1      GigabitEthernet0/0/0
       20.1.1.0/24  RIP     100  1          D   40.1.1.1      GigabitEthernet0/0/0
       30.1.1.0/24  RIP     100  1          D   40.1.1.1      GigabitEthernet0/0/0
       40.1.1.0/24  Direct  0    0         D   40.1.1.4       GigabitEthernet0/0/0
       40.1.1.4/32  Direct  0    0         D   127.0.0.1      GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0          D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0          D   127.0.0.1       InLoopBack0
```

**命令**（R4，PDF 第 363 页）

```text
<R4>ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Request time out
    Request time out
    Request time out
    Request time out
Request time out
……
```

**命令**（R4，PDF 第 363 页）

```text
<R4>tracert 10.1.1.1
```

**回显**

```text
 traceroute to  10.1.1.1(10.1.1.1), max hops: 30 ,packet length: 40,press CTRL_C
to break
 1 40.1.1.1 70 ms  50 ms  50 ms
 2 30.1.1.3 60 ms  80 ms  60 ms
 3  *  *  *
 4  *  *  *
```

#### 3. 配置ACL 过滤路由

**命令**（R1，PDF 第 363 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public


         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       20.1.1.0/24  Direct  0    0           D   20.1.1.1     GigabitEthernet0/0/1
      20.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       30.1.1.0/24  Direct  0    0           D   30.1.1.1     GigabitEthernet0/0/2
       30.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/2
       40.1.1.0/24  Direct  0    0           D   40.1.1.1     GigabitEthernet0/0/0
       40.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

#### 4. 配置前缀列表过滤路由

**命令**（R1，PDF 第 364 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  RIP     100  1          D   20.1.1.2     GigabitEthernet0/0/1
       20.1.1.0/24  Direct  0    0           D   20.1.1.1     GigabitEthernet0/0/1
       20.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
       30.1.1.0/24  Direct  0    0           D   30.1.1.1     GigabitEthernet0/0/2
       30.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/2


       40.1.1.0/24  Direct  0    0           D   40.1.1.1     GigabitEthernet0/0/0
       40.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R4，PDF 第 365 页）

```text
<R4>ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=126 time=120 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=126 time=50 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=126 time=130 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=126 time=60 ms
    Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=126 time=110 ms
--- 172.16.2.100 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/38/110 ms
```

#### 5. 恢复新分部网络

**命令**（R1，PDF 第 365 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 9        Routes : 9
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  RIP     100  1          D   20.1.1.2     GigabitEthernet0/0/1
10.2.2.0/24  RIP     100  1          D   20.1.1.2     GigabitEthernet0/0/1
       20.1.1.0/24  Direct  0    0           D   20.1.1.1     GigabitEthernet0/0/1
       20.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1


       30.1.1.0/24  Direct  0    0           D   30.1.1.1     GigabitEthernet0/0/2
       30.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/2
       40.1.1.0/24  Direct  0    0           D   40.1.1.1     GigabitEthernet0/0/0
       40.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

**命令**（R4，PDF 第 366 页）

```text
<R4>ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=126 time=110 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=126 time=70 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=126 time=70 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=126 time=80 ms
    Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=126 time=100 ms
--- 172.16.2.100 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/38/110 ms
```

**命令**（R4，PDF 第 366 页）

```text
<R4>ping 10.2.2.1
```

**回显**

```text
  PING 10.2.2.1: 56  data bytes, press CTRL_C to break
    Reply from 10.2.2.1: bytes=56 Sequence=1 ttl=126 time=120 ms
    Reply from 10.2.2.1: bytes=56 Sequence=2 ttl=126 time=100 ms
    Reply from 10.2.2.1: bytes=56 Sequence=3 ttl=126 time=80 ms
    Reply from 10.2.2.1: bytes=56 Sequence=4 ttl=126 time=80 ms
    Reply from 10.2.2.1: bytes=56 Sequence=5 ttl=126 time=110 ms
--- 172.16.2.100 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 1/38/110 ms
```

## 第十一章 广域网

### 11.1 WAN 接入配置

#### 1. 基本配置

**命令**（R1，PDF 第 369 页）

```text
<R1>ping -c 1 172.16.2.1
```

**回显**

```text
  PING 172.16.2.1: 56  data bytes, press CTRL_C to break
    Reply from 172.16.2.1: bytes=56 Sequence=1 ttl=255 time=510 ms
  --- 172.16.2.1 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 510/510/510 ms
```

#### 2. 配置PPP

**命令**（R1，PDF 第 369 页）

```text
[R1]display interface serial1/0/0
```

**回显**

```text
Serial1/0/0 current state : UP
……
Internet Address is 192.168.1.2/24
Link layer protocol is PPP
LCP opened, IPCP opened
……
```

**命令**（PC，PDF 第 369 页）

```text
PC>ping 192.168.1.2
```

**回显**

```text
Ping 192.168.1.2: 32 data bytes, Press Ctrl_C to break
From 192.168.1.2: bytes=32 seq=1 ttl=254 time=16 ms
From 192.168.1.2: bytes=32 seq=2 ttl=254 time=31 ms
From 192.168.1.2: bytes=32 seq=3 ttl=254 time=32 ms
From 192.168.1.2: bytes=32 seq=4 ttl=254 time=31 ms
From 192.168.1.2: bytes=32 seq=5 ttl=254 time=31 ms
--- 192.168.1.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/28/32 ms
```

#### 3. 配置HDLC

**命令**（R1-Serial1/0/1，PDF 第 370 页）

```text
[R1-Serial1/0/1]link-protocol hdlc
```

**回显**

```text
Warning: The encapsulation protocol of the link will be changed.
Continue? [Y/N]:y
```

**命令**（R3-Serial1/0/1，PDF 第 370 页）

```text
[R3-Serial1/0/1]link-protocol hdlc
```

**回显**

```text
Warning: The encapsulation protocol of the link will be changed.
Continue? [Y/N]:y
```

**命令**（PC，PDF 第 370 页）

```text
PC>ping 192.168.2.2
```

**回显**

```text
Ping 192.168.2.2: 32 data bytes, Press Ctrl_C to break
From 192.168.2.2: bytes=32 seq=1 ttl=254 time=15 ms
From 192.168.2.2: bytes=32 seq=2 ttl=254 time=46 ms
From 192.168.2.2: bytes=32 seq=3 ttl=254 time=31 ms
From 192.168.2.2: bytes=32 seq=4 ttl=254 time=16 ms
From 192.168.2.2: bytes=32 seq=5 ttl=254 time=31 ms
--- 192.168.2.2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 15/27/46 ms
```

### 11.2 PPP 的认证

#### 1. 基本配置

**命令**（R1，PDF 第 372 页）

```text
<R1>ping 10.0.1.254
```

**回显**

```text
PING 10.0.1.254: 56  data bytes, press CTRL_C to break
Reply from 10.0.1.254: bytes=56 Sequence=1 ttl=255 time=90 ms
Reply from 10.0.1.254: bytes=56 Sequence=2 ttl=255 time=50 ms
Reply from 10.0.1.254: bytes=56 Sequence=3 ttl=255 time=1 ms


Reply from 10.0.1.254: bytes=56 Sequence=4 ttl=255 time=1 ms
Reply from 10.0.1.254: bytes=56 Sequence=5 ttl=255 time=1 ms
--- 10.0.1.254 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 1/28/90 ms
```

#### 2. 搭建OSPF 网络

**命令**（PC，PDF 第 373 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=252 time=78 ms
From 10.0.2.1: bytes=32 seq=2 ttl=252 time=78 ms
From 10.0.2.1: bytes=32 seq=3 ttl=252 time=63 ms
From 10.0.2.1: bytes=32 seq=4 ttl=252 time=31 ms
From 10.0.2.1: bytes=32 seq=5 ttl=252 time=31 ms
--- 10.0.2.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 31/56/78 ms
```

#### 3. 配置PPP 的PAP 认证

**命令**（R1，PDF 第 374 页）

```text
<R1>display ip interface brief
```

**回显**

```text
*down: administratively down
……
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0            10.0.1.254/24           up         up


GigabitEthernet0/0/1              unassigned           down       down
GigabitEthernet0/0/2              unassigned           down       down
NULL0                                unassigned            up         up(s)
Serial4/0/0                       10.0.13.1/24            up         down
Serial4/0/1                         unassigned           down       down
```

**命令**（R3，PDF 第 375 页）

```text
<R3>ping 10.0.13.1
```

**回显**

```text
PING 10.0.13.1: 56  data bytes, press CTRL_C to break
Request time out
Request time out
Request time out
Request time out
Request time out
……
```

**命令**（R1，PDF 第 375 页）

```text
[R1]display ip interface brief
```

**回显**

```text
*down: administratively down
……
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0             10.0.1.254/24        up         up
GigabitEthernet0/0/1             unassigned           down       down
GigabitEthernet0/0/2             unassigned           down       down
NULL0                               unassigned            up         up(s)
Serial4/0/0                        10.0.13.1/24         up         up
Serial4/0/1                        unassigned           down       down
```

**命令**（R1，PDF 第 375 页）

```text
<R1>ping 10.0.13.3
```

**回显**

```text
PING 10.0.13.3: 56  data bytes, press CTRL_C to break
Reply from 10.0.13.3: bytes=56 Sequence=1 ttl=255 time=70 ms
Reply from 10.0.13.3: bytes=56 Sequence=2 ttl=255 time=30 ms
Reply from 10.0.13.3: bytes=56 Sequence=3 ttl=255 time=50 ms
Reply from 10.0.13.3: bytes=56 Sequence=4 ttl=255 time=40 ms
Reply from 10.0.13.3: bytes=56 Sequence=5 ttl=255 time=10 ms
--- 10.0.13.3 ping statistics ---
5 packet(s) transmitted


5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/40/70 ms
```

**命令**（PC，PDF 第 376 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=125 time=31 ms
From 10.0.2.1: bytes=32 seq=2 ttl=125 time=63 ms
From 10.0.2.1: bytes=32 seq=3 ttl=125 time=47 ms
From 10.0.2.1: bytes=32 seq=4 ttl=125 time=31 ms
From 10.0.2.1: bytes=32 seq=5 ttl=125 time=31 ms
--- 10.0.2.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 31/40/63 ms
```

#### 4. 配置PPP 的CHAP 认证

**命令**（R3，PDF 第 377 页）

```text
<R3>display ip interface brief
```

**回显**

```text
*down: administratively down
……
Interface                         IP Address/Mask      Physical   Protocol
GigabitEthernet0/0/0            10.0.23.3/24           up         up
GigabitEthernet0/0/1              unassigned           down       down
GigabitEthernet0/0/2              unassigned           down       down
NULL0                                unassigned            up         up(s)
Serial4/0/0                       10.0.13.3/24           up         down
Serial4/0/1                         unassigned           down       down
```

**命令**（R3，PDF 第 377 页）

```text
<R3>ping 10.0.13.1
```

**回显**

```text
PING 10.0.13.1: 56  data bytes, press CTRL_C to break
Request time out
Request time out
Request time out
Request time out
Request time out


--- 10.0.13.1 ping statistics ---
5 packet(s) transmitted
0 packet(s) received
100.00% packet loss
```

**命令**（R1，PDF 第 378 页）

```text
<R1>ping 10.0.13.3
```

**回显**

```text
PING 10.0.13.3: 56  data bytes, press CTRL_C to break
Reply from 10.0.13.3: bytes=56 Sequence=1 ttl=255 time=50 ms
Reply from 10.0.13.3: bytes=56 Sequence=2 ttl=255 time=30 ms
Reply from 10.0.13.3: bytes=56 Sequence=3 ttl=255 time=40 ms
Reply from 10.0.13.3: bytes=56 Sequence=4 ttl=255 time=40 ms
Reply from 10.0.13.3: bytes=56 Sequence=5 ttl=255 time=10 ms
--- 10.0.13.3 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 10/30/50 ms
```

**命令**（PC，PDF 第 378 页）

```text
PC>ping 10.0.2.1
```

**回显**

```text
Ping 10.0.2.1: 32 data bytes, Press Ctrl_C to break
From 10.0.2.1: bytes=32 seq=1 ttl=125 time=31 ms
From 10.0.2.1: bytes=32 seq=2 ttl=125 time=32 ms
From 10.0.2.1: bytes=32 seq=3 ttl=125 time=47 ms
From 10.0.2.1: bytes=32 seq=4 ttl=125 time=46 ms
From 10.0.2.1: bytes=32 seq=5 ttl=125 time=32 ms
--- 10.0.2.1 ping statistics ---
5 packet(s) transmitted
5 packet(s) received
0.00% packet loss
round-trip min/avg/max = 31/37/47 ms
```

### 11.3 帧中继基本配置

#### 2. 静态与动态映射的配置

**命令**（R1-Serial1/0/0，PDF 第 382 页）

```text
[R1-Serial1/0/0]link-protocol fr
```

**回显**

```text
Warning: The encapsulation protocol of the link will be changed. Continue? [Y/N]:y
```

**命令**（R2-Serial1/0/0，PDF 第 383 页）

```text
[R2-Serial1/0/0]link-protocol fr
```

**回显**

```text
Warning: The encapsulation protocol of the link will be changed. Continue? [Y/N]:y
```

**命令**（R1，PDF 第 383 页）

```text
<R1>display fr pvc-info
```

**回显**

```text
PVC statistics for interface Serial1/0/0 (DTE, physical UP)
    DLCI = 102, USAGE = UNUSED (00000000), Serial1/0/0
    create time = 2013/06/28 07:11:45, status = ACTIVE
    InARP = Enable, PVC-GROUP = NONE
    in packets = 0, in bytes = 0
    out packets = 50, out bytes = 1500

    DLCI = 103, USAGE = UNUSED (00000000), Serial1/0/0
    create time = 2013/06/28 07:11:45, status = ACTIVE
    InARP = Enable, PVC-GROUP = NONE
    in packets = 0, in bytes = 0
out packets = 45, out bytes = 1350
```

**命令**（R2，PDF 第 383 页）

```text
<R2>display fr pvc-info
```

**回显**

```text
PVC statistics for interface Serial1/0/0 (DTE, physical UP)
    DLCI = 201, USAGE = LOCAL (00000100), Serial1/0/0
    create time = 2013/06/28 07:11:45, status = ACTIVE
    InARP = Disable, PVC-GROUP = NONE
    in packets = 0, in bytes = 0
    out packets = 50, out bytes = 1500
```

**命令**（R1，PDF 第 383 页）

```text
<R1>ping 10.1.1.2
```

**回显**

```text
  PING 10.1.1.2: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.2: bytes=56 Sequence=1 ttl=255 time=540 ms
    Reply from 10.1.1.2: bytes=56 Sequence=2 ttl=255 time=60 ms
    Reply from 10.1.1.2: bytes=56 Sequence=3 ttl=255 time=70 ms


    Reply from 10.1.1.2: bytes=56 Sequence=4 ttl=255 time=20 ms
Reply from 10.1.1.2: bytes=56 Sequence=5 ttl=255 time=50 ms
……
```

#### 3. 子接口配置和静态路由

**命令**（R3，PDF 第 384 页）

```text
<R3>display fr pvc-info
```

**回显**

```text
PVC statistics for interface Serial1/0/0 (DTE, physical UP)
    DLCI = 301, USAGE = UNUSED (00000000), Serial1/0/0
    create time = 2013/06/28 08:07:06, status = ACTIVE
    InARP = Enable, PVC-GROUP = NONE
    in packets = 0, in bytes = 0
    out packets = 65, out bytes = 2298
```

**命令**（R1，PDF 第 384 页）

```text
<R1>ping 20.1.1.3
```

**回显**

```text
  PING 20.1.1.3: 56  data bytes, press CTRL_C to break
    Reply from 20.1.1.3: bytes=56 Sequence=1 ttl=255 time=50 ms
    Reply from 20.1.1.3: bytes=56 Sequence=2 ttl=255 time=40 ms
    Reply from 20.1.1.3: bytes=56 Sequence=3 ttl=255 time=50 ms
    Reply from 20.1.1.3: bytes=56 Sequence=4 ttl=255 time=40 ms
Reply from 20.1.1.3: bytes=56 Sequence=5 ttl=255 time=30 ms
……
```

**命令**（R3，PDF 第 385 页）

```text
<R3>ping 10.1.1.2
```

**回显**

```text
  PING 10.1.1.2: 56  data bytes, press CTRL_C to break
    Request time out
    Request time out
    Request time out
    Request time out
Request time out
……
```

**命令**（R3，PDF 第 385 页）

```text
<R3>ping 10.1.1.2
```

**回显**

```text
  PING 10.1.1.2: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.2: bytes=56 Sequence=1 ttl=254 time=110 ms
    Reply from 10.1.1.2: bytes=56 Sequence=2 ttl=254 time=90 ms
    Reply from 10.1.1.2: bytes=56 Sequence=3 ttl=254 time=110 ms
    Reply from 10.1.1.2: bytes=56 Sequence=4 ttl=254 time=90 ms
Reply from 10.1.1.2: bytes=56 Sequence=5 ttl=254 time=90 ms
……
```

**命令**（R3，PDF 第 385 页）

```text
<R3>tracert 10.1.1.2
```

**回显**

```text
 traceroute to  10.1.1.2(10.1.1.2), max hops: 30 ,packet length: 40,press CTRL_C
to break
 1 20.1.1.1 50 ms  40 ms  40 ms
 2 10.1.1.2 140 ms  90 ms  70 ms
```

### 11.4 OSPF 在帧中继网络中的配置

#### 1. 基本配置

**命令**（R1，PDF 第 388 页）

```text
<R1>display fr pvc-info
```

**回显**

```text
PVC statistics for interface Serial1/0/0 (DTE, physical UP)
  DLCI = 102, USAGE = LOCAL (00000100), Serial1/0/0
    create time = 2013/05/30 20:35:14, status = ACTIVE
    InARP = Disable, PVC-GROUP = NONE
    in BECN = 0, in FECN = 0
    in packets = 1, in bytes = 30
    out packets = 2, out bytes = 60
  DLCI = 103, USAGE = LOCAL (00000100), Serial1/0/0
    create time = 2013/05/30 20:35:14, status = ACTIVE
    InARP = Disable, PVC-GROUP = NONE
    in BECN = 0, in FECN = 0
    in packets = 5, in bytes = 440
out packets = 7, out bytes = 500
```

**命令**（R1，PDF 第 388 页）

```text
<R1>display fr map-info
```

**回显**

```text
Map Statistics for interface Serial1/0/0 (DTE)
  DLCI = 102, IP 10.0.123.2, Serial1/0/0
    create time = 2013/05/30 20:35:41, status = ACTIVE
    encapsulation = ietf, vlink = 1


  DLCI = 103, IP 10.0.123.3, Serial1/0/0
    create time = 2013/05/30 20:35:52, status = ACTIVE
encapsulation = ietf, vlink = 2
```

**命令**（R1，PDF 第 389 页）

```text
<R1>ping 10.0.123.2
```

**回显**

```text
  PING 10.0.123.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.123.2: bytes=56 Sequence=1 ttl=255 time=60 ms
    Reply from 10.0.123.2: bytes=56 Sequence=2 ttl=255 time=20 ms
    Reply from 10.0.123.2: bytes=56 Sequence=3 ttl=255 time=40 ms
    Reply from 10.0.123.2: bytes=56 Sequence=4 ttl=255 time=30 ms
    Reply from 10.0.123.2: bytes=56 Sequence=5 ttl=255 time=30 ms
  --- 10.0.123.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 20/36/60 ms
```

**命令**（R1，PDF 第 389 页）

```text
<R1>ping 10.0.123.3
```

**回显**

```text
  PING 10.0.123.3: 56  data bytes, press CTRL_C to break
    Reply from 10.0.123.3: bytes=56 Sequence=1 ttl=255 time=30 ms
    Reply from 10.0.123.3: bytes=56 Sequence=2 ttl=255 time=30 ms
    Reply from 10.0.123.3: bytes=56 Sequence=3 ttl=255 time=50 ms
    Reply from 10.0.123.3: bytes=56 Sequence=4 ttl=255 time=40 ms
    Reply from 10.0.123.3: bytes=56 Sequence=5 ttl=255 time=40 ms
  --- 10.0.123.3 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 30/38/50 ms
```

#### 2. 在帧中继上搭建OSPF 网络

**命令**（R1，PDF 第 390 页）

```text
<R1>display ospf peer
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.1.1.1
```

**命令**（R1，PDF 第 390 页）

```text
[R1]ping 10.0.123.2
```

**回显**

```text
  PING 10.0.123.2: 56  data bytes, press CTRL_C to break
    Reply from 10.0.123.2: bytes=56 Sequence=1 ttl=255 time=100 ms
    Reply from 10.0.123.2: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 10.0.123.2: bytes=56 Sequence=3 ttl=255 time=10 ms
    Reply from 10.0.123.2: bytes=56 Sequence=4 ttl=255 time=10 ms
    Reply from 10.0.123.2: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 10.0.123.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 10/28/100 ms
```

**命令**（R1，PDF 第 390 页）

```text
[R1]display ospf interface
```

**回显**

```text
         OSPF Process 1 with Router-ID 10.1.1.1
                 Interfaces
 Area: 0.0.0.0          (MPLS TE not enabled)
 IP Address      Type         State    Cost    Pri    DR              BDR
 10.0.123.1      NBMA          DR       48     100     10.0.123.1     0.0.0.0
 10.1.1.1         P2P          P-2-P    0        1     0.0.0.0         0.0.0.0
```

**命令**（R1，PDF 第 391 页）

```text
<R1>display ospf peer brief
```

**回显**

```text

 OSPF Process 1 with Router-ID 10.0.1.1


  Peer Statistic Information
 ----------------------------------------------------------------------------
 Area Id          Interface                        Neighbor id      State
 0.0.0.0          Serial1/0/0                      10.1.2.2         Full
 0.0.0.0          Serial1/0/0                      10.1.3.3         Full
 ----------------------------------------------------------------------------
```

**命令**（R1，PDF 第 391 页）

```text
<R1>display ip routing protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
         Destinations : 2        Routes : 2
OSPF routing table status : <Active>
         Destinations : 2        Routes : 2


Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.2.2/32  OSPF    10   48          D   10.0.123.2      Serial1/0/0
       10.1.3.3/32  OSPF    10   48          D   10.0.123.3      Serial1/0/0
OSPF routing table status : <Inactive>
         Destinations : 0        Routes : 0
```

**命令**（R2，PDF 第 392 页）

```text
<R2>display ip routing protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
         Destinations : 2        Routes : 2
OSPF routing table status : <Active>
         Destinations : 2        Routes : 2
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.1/32  OSPF    10   48          D   10.0.123.1      Serial1/0/0
       10.1.3.3/32  OSPF    10   48          D   10.0.123.3      Serial1/0/0
OSPF routing table status : <Inactive>
         Destinations : 0        Routes : 0
```

**命令**（R3，PDF 第 392 页）

```text
<R3>display ip routing-table protocol ospf
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Public routing table : OSPF
         Destinations : 2        Routes : 2
OSPF routing table status : <Active>
         Destinations : 2        Routes : 2
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.1/32  OSPF    10   48          D   10.0.123.1      Serial1/0/0
       10.1.2.2/32  OSPF    10   48          D   10.0.123.2      Serial1/0/0
OSPF routing table status : <Inactive>
         Destinations : 0        Routes : 0
```

**命令**（R1，PDF 第 392 页）

```text
<R1> ping -a 10.1.1.1 10.1.2.2
```

**回显**

```text
  PING 10.1.2.2: 56  data bytes, press CTRL_C to break
    Reply from 10.1.2.2: bytes=56 Sequence=1 ttl=255 time=10 ms
    Reply from 10.1.2.2: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 10.1.2.2: bytes=56 Sequence=3 ttl=255 time=10 ms
    Reply from 10.1.2.2: bytes=56 Sequence=4 ttl=255 time=20 ms
    Reply from 10.1.2.2: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 10.1.2.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss


round-trip min/avg/max = 10/12/20 ms
```

**命令**（R1，PDF 第 393 页）

```text
<R1>ping -a 10.1.1.1 10.1.3.3
```

**回显**

```text
  PING 10.1.3.3: 56  data bytes, press CTRL_C to break
    Reply from 10.1.3.3: bytes=56 Sequence=1 ttl=255 time=20 ms
    Reply from 10.1.3.3: bytes=56 Sequence=2 ttl=255 time=10 ms
    Reply from 10.1.3.3: bytes=56 Sequence=3 ttl=255 time=10 ms
    Reply from 10.1.3.3: bytes=56 Sequence=4 ttl=255 time=10 ms
    Reply from 10.1.3.3: bytes=56 Sequence=5 ttl=255 time=10 ms
  --- 10.1.3.3 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 10/12/20 ms
```

**命令**（R2，PDF 第 393 页）

```text
<R2>ping -a 10.1.2.2 10.1.3.3
```

**回显**

```text
  PING 10.1.3.3: 56  data bytes, press CTRL_C to break
    Request time out
    Request time out
    Request time out
    Request time out
    Request time out
……
```

**命令**（R2，PDF 第 393 页）

```text
<R2>display fr map-info
```

**回显**

```text


Map Statistics for interface Serial1/0/0 (DTE)
  DLCI = 201, IP 10.0.123.1, Serial1/0/0
    create time = 2013/06/23 20:06:07, status = ACTIVE
encapsulation = ietf, vlink = 1
```

**命令**（R2，PDF 第 394 页）

```text
<R2>display fr map-info
```

**回显**

```text
Map Statistics for interface Serial1/0/0 (DTE)
  DLCI = 201, IP 10.0.123.1, Serial1/0/0
    create time = 2013/06/23 20:06:07, status = ACTIVE
encapsulation = ietf, vlink = 1
DLCI = 201, IP 10.0.123.3, Serial1/0/0
    create time = 2013/06/23 20:06:07, status = ACTIVE
encapsulation = ietf, vlink = 2
```

**命令**（R2，PDF 第 394 页）

```text
[R2]ping -a 10.1.2.2 10.1.3.3
```

**回显**

```text
  PING 10.1.3.3: 56  data bytes, press CTRL_C to break
    Reply from 10.1.3.3: bytes=56 Sequence=1 ttl=254 time=50 ms
    Reply from 10.1.3.3: bytes=56 Sequence=2 ttl=254 time=20 ms
    Reply from 10.1.3.3: bytes=56 Sequence=3 ttl=254 time=30 ms
    Reply from 10.1.3.3: bytes=56 Sequence=4 ttl=254 time=20 ms
    Reply from 10.1.3.3: bytes=56 Sequence=5 ttl=254 time=30 ms
  --- 10.1.3.3 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 20/30/50 ms
```

## 第十二章 DHCP

### 12.1 配置基于接口地址池的DHCP

#### 4. 配置DHCP Client

**命令**（R1，PDF 第 400 页）

```text
[R1]display ip pool
```

**回显**

```text
  -----------------------------------------------------------------------
  Pool-name      : GigabitEthernet0/0/0
  Pool-No        : 0
  Position       : Interface       Status           : Unlocked
  Gateway-0      : 192.168.1.254
  Mask           : 255.255.255.0
  VPN instance   : --
-----------------------------------------------------------------------
  Pool-name      : GigabitEthernet0/0/1
  Pool-No        : 1
  Position       : Interface       Status           : Unlocked
  Gateway-0      : 192.168.2.254
  Mask           : 255.255.255.0
  VPN instance   : --
  IP address Statistic
  Total       :506
 Used        :1          Idle        :495
Expired     :0          Conflict    :0          Disable   :10
```

### 12.2 配置基于全局地址池的DHCP

#### 2. 配置基于全局地址池的DHCP Server

**命令**（R1，PDF 第 404 页）

```text
[R1]display ip pool
```

**回显**

```text
  -----------------------------------------------------------------------
  Pool-name      : huawei1
  Pool-No        : 0
  Position       : Local           Status           : Unlocked
  Gateway-0      : 192.168.1.254
  Mask           : 255.255.255.0
  VPN instance   : --
  -----------------------------------------------------------------------
  Pool-name      : huawei2
  Pool-No        : 1
  Position       : Local           Status           : Unlocked
  Gateway-0      : 192.168.2.254
  Mask           : 255.255.255.0
  VPN instance   : --
  IP address Statistic
    Total       :506
    Used        :0          Idle        :502
Expired     :0          Conflict    :0          Disable   :4
```

#### 3. 配置DHCP Client

**命令**（R1，PDF 第 406 页）

```text
[R1]ping 192.168.1.249
```

**回显**

```text
  PING 192.168.1.249: 56  data bytes, press CTRL_C to break
    Reply from 192.168.1.249: bytes=56 Sequence=1 ttl=128 time=500 ms
    Reply from 192.168.1.249: bytes=56 Sequence=2 ttl=128 time=180 ms
    Reply from 192.168.1.249: bytes=56 Sequence=3 ttl=128 time=130 ms
    Reply from 192.168.1.249: bytes=56 Sequence=4 ttl=128 time=90 ms
    Reply from 192.168.1.249: bytes=56 Sequence=5 ttl=128 time=110 ms
  --- 192.168.1.249 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 90/202/500 ms
```

**命令**（R1，PDF 第 408 页）

```text
[R1]ping 192.168.2.253
```

**回显**

```text
  PING 192.168.2.253: 56  data bytes, press CTRL_C to break
    Reply from 192.168.2.253: bytes=56 Sequence=1 ttl=128 time=500 ms
    Reply from 192.168.2.253: bytes=56 Sequence=2 ttl=128 time=180 ms
    Reply from 192.168.2.253: bytes=56 Sequence=3 ttl=128 time=130 ms
    Reply from 192.168.2.253: bytes=56 Sequence=4 ttl=128 time=90 ms
    Reply from 192.168.2.253: bytes=56 Sequence=5 ttl=128 time=110 ms
  --- 192.168.2.253 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 90/202/500 ms
```

### 12.3 配置DHCP 中继

#### 1. 基本配置

**命令**（R1，PDF 第 410 页）

```text
<R1>ping 200.1.1.2
```

**回显**

```text
  PING 200.1.1.2: 56  data bytes, press CTRL_C to break
    Reply from 200.1.1.2: bytes=56 Sequence=1 ttl=255 time=40 ms
    Reply from 200.1.1.2: bytes=56 Sequence=2 ttl=255 time=30 ms
    Reply from 200.1.1.2: bytes=56 Sequence=3 ttl=255 time=50 ms
    Reply from 200.1.1.2: bytes=56 Sequence=4 ttl=255 time=20 ms
    Reply from 200.1.1.2: bytes=56 Sequence=5 ttl=255 time=50 ms
  --- 200.1.1.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 20/38/50 ms
```

#### 2. 搭建OSPF 网络

**命令**（R1，PDF 第 410 页）

```text
<R1>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  Direct  0    0           D   10.1.1.254      Ethernet1/0/1
     10.1.1.254/32  Direct  0    0           D   127.0.0.1       Ethernet1/0/1
      100.1.1.0/24  OSPF    10                D   200.1.1.2   GigabitEthernet0/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0


      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
      200.1.1.0/24  Direct  0    0           D   200.1.1.1   GigabitEthernet0/0/0
      200.1.1.1/32  Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/0
```

**命令**（R2，PDF 第 411 页）

```text
<R2>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 7        Routes : 7
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  OSPF    10   2           D   200.1.1.1   GigabitEthernet0/0/0
      100.1.1.0/24  Direct  0    0           D   100.1.1.2   GigabitEthernet0/0/1
      100.1.1.2/32  Direct  0    0           D   127.0.0.1   GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
      200.1.1.0/24  Direct  0    0           D   200.1.1.2    GigabitEthernet0/0/1
      200.1.1.2/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/0
```

**命令**（R3，PDF 第 411 页）

```text
<R3>display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 6        Routes : 6
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
       10.1.1.0/24  OSPF    10   3           D   100.1.1.2    GigabitEthernet0/0/1
      100.1.1.0/24  Direct  0    0           D   100.1.1.1    GigabitEthernet0/0/1
      100.1.1.1/32  Direct  0    0           D   127.0.0.1    GigabitEthernet0/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
      200.1.1.0/24  OSPF    10   2           D   100.1.1.2    GigabitEthernet0/0/1
```

#### 3. 配置DHCP 服务器

**命令**（R3，PDF 第 411 页）

```text
[R3]dhcp enable
```

**回显**

```text
Info: The operation may take a few seconds. Please wait for a moment.done.
```

**命令**（R3，PDF 第 411 页）

```text
[R3]ip pool dhcp-pool
```

**回显**

```text
Info:It's successful to create an IP address pool.
```

**命令**（R3，PDF 第 412 页）

```text
[R3]display ip pool
```

**回显**

```text
 -----------------------------------------------------------------------
  Pool-name      : dhcp-pool
  Pool-No        : 0
  Position       : Local           Status           : Unlocked
  Gateway-0      : 10.1.1.254
  Mask           : 255.255.255.0
  VPN instance   : --
  IP address Statistic
    Total       :253
    Used        :0          Idle        :253
    Expired     :0          Conflict    :0          Disable   :0
```

#### 4. 配置DHCP 中继

**命令**（R1，PDF 第 412 页）

```text
[R1]dhcp server group dhcp-group
```

**回显**

```text
Info:It's successful to create a DHCP server group.
```

#### 5. 配置PC 获取地址方式为DHCP

**命令**（PC，PDF 第 414 页）

```text
PC>ping 10.1.1.253
```

**回显**

```text
Ping 10.1.1.253: 32 data bytes, Press Ctrl_C to break
From 10.1.1.253: bytes=32 seq=1 ttl=128 time=32 ms


From 10.1.1.253: bytes=32 seq=2 ttl=128 time<1 ms
From 10.1.1.253: bytes=32 seq=3 ttl=128 time=16 ms
From 10.1.1.253: bytes=32 seq=4 ttl=128 time<1 ms
From 10.1.1.253: bytes=32 seq=5 ttl=128 time=15 ms
--- 10.1.1.253 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/12/32 ms
```

## 第十三章 IPv6

### 13.1 IPv6 基础配置

#### 1. 配置IPv6 单播地址

**命令**（R1，PDF 第 418 页）

```text
[R1]display ipv6 interface
```

**回显**

```text
GigabitEthernet0/0/0 current state : UP
IPv6 protocol current state : UP
IPv6 is enabled, link-local address is FE80::2E0:FCFF:FE03:19AB
  No global unicast address configured
……
```

**命令**（PC，PDF 第 418 页）

```text
PC>ping FE80::2E0:FCFF:FE03:19AB
```

**回显**

```text
Ping fe80::2e0:fcff:fe03:19ab: 32 data bytes, Press Ctrl_C to break
From fe80::2e0:fcff:fe03:19ab: bytes=32 seq=1 hop limit=64 time=141 ms
From fe80::2e0:fcff:fe03:19ab: bytes=32 seq=2 hop limit=64 time=47 ms
From fe80::2e0:fcff:fe03:19ab: bytes=32 seq=3 hop limit=64 time=47 ms
From fe80::2e0:fcff:fe03:19ab: bytes=32 seq=4 hop limit=64 time=31 ms
From fe80::2e0:fcff:fe03:19ab: bytes=32 seq=5 hop limit=64 time=16 ms
--- fe80::2e0:fcff:fe03:19ab ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/56/141 ms
```

**命令**（PC，PDF 第 418 页）

```text
PC>ping FE80::2E0:FCFF:FE03:3B30
```

**回显**

```text
Ping fe80::2e0:fcff:fe03:3b30: 32 data bytes, Press Ctrl_C to break
From fe80::2e0:fcff:fe03:3b30: bytes=32 seq=1 hop limit=64 time=109 ms
From fe80::2e0:fcff:fe03:3b30: bytes=32 seq=2 hop limit=64 time=16 ms
From fe80::2e0:fcff:fe03:3b30: bytes=32 seq=3 hop limit=64 time<1 ms
From fe80::2e0:fcff:fe03:3b30: bytes=32 seq=4 hop limit=64 time<1 ms
From fe80::2e0:fcff:fe03:3b30: bytes=32 seq=5 hop limit=64 time=16 ms


--- fe80::2e0:fcff:fe03:3b30 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 0/28/109 ms
```

**命令**（R1，PDF 第 419 页）

```text
[R1]display ipv6 interface GigabitEthernet 0/0/1
```

**回显**

```text
GigabitEthernet0/0/1 current state : UP
IPv6 protocol current state : UP
IPv6 is enabled, link-local address is FE80::2E0:FCFF:FE03:19AC
  Global unicast address(es):
    2031:0:130F::1, subnet is 2031:0:130F::/64
  Joined group address(es):
……
```

**命令**（R2，PDF 第 419 页）

```text
[R2]display ipv6 interface GigabitEthernet 0/0/1
```

**回显**

```text
GigabitEthernet0/0/1 current state : UP
IPv6 protocol current state : UP
IPv6 is enabled, link-local address is FE80::2E0:FCFF:FE03:3B31
  Global unicast address(es):
    2031:0:130F::2, subnet is 2031:0:130F::/64
  Joined group address(es):
……
```

**命令**（R2，PDF 第 419 页）

```text
<R2>ping ipv6 2031:0:130F::1
```

**回显**

```text
  PING 2031:0:130F::1 : 56  data bytes, press CTRL_C to break


    Reply from 2031:0:130F::1
    bytes=56 Sequence=1 hop limit=64  time = 340 ms
    Reply from 2031:0:130F::1
    bytes=56 Sequence=2 hop limit=64  time = 70 ms
    Reply from 2031:0:130F::1
    bytes=56 Sequence=3 hop limit=64  time = 50 ms
    Reply from 2031:0:130F::1
    bytes=56 Sequence=4 hop limit=64  time = 50 ms
    Reply from 2031:0:130F::1
    bytes=56 Sequence=5 hop limit=64  time = 30 ms
  --- 2031:0:130F::1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 30/108/340 ms
```

#### 2. 用EUI－64 方式配置IPv6 地址

**命令**（R1，PDF 第 420 页）

```text
[R1]display ipv6 interface brief
```

**回显**

```text
*down: administratively down
(l): loopback
(s): spoofing
Interface                    Physical              Protocol
GigabitEthernet0/0/0         up                    up
[IPv6 Address] 2001:3:FD:0:2E0:FCFF:FE03:19AB
GigabitEthernet0/0/1         up                    up
[IPv6 Address] 2031:0:130F::1
```

**命令**（R2，PDF 第 420 页）

```text
[R2]display ipv6 interface brief
```

**回显**

```text


*down: administratively down
(l): loopback
(s): spoofing
Interface                    Physical              Protocol
GigabitEthernet0/0/0         up                    up
[IPv6 Address] 2002:3:DE:0:2E0:FCFF:FE03:3B30
GigabitEthernet0/0/1         up                    up
[IPv6 Address] 2031:0:130F::2
```

#### 3. 配置IPv6 静态路由和缺省路由

**命令**（PC，PDF 第 421 页）

```text
PC>ping 2002:3:DE::2
```

**回显**

```text
Ping 2002:3:de::2: 32 data bytes, Press Ctrl_C to break
From 2002:3:de::2: bytes=32 seq=1 hop limit=253 time=31 ms
From 2002:3:de::2: bytes=32 seq=2 hop limit=253 time=47 ms
From 2002:3:de::2: bytes=32 seq=3 hop limit=253 time=47 ms
From 2002:3:de::2: bytes=32 seq=4 hop limit=253 time=47 ms
From 2002:3:de::2: bytes=32 seq=5 hop limit=253 time=32 ms
--- 2002:3:de::2 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/40/47 ms
```

### 13.2 RIPng 基础配置

#### 1. 基本配置

**命令**（R1，PDF 第 423 页）

```text
[R1]ping ipv6 2002::2
```

**回显**

```text
  PING 2002::2 : 56  data bytes, press CTRL_C to break
    Reply from 2002::2
    bytes=56 Sequence=1 hop limit=64  time = 140 ms
    Reply from 2002::2
    bytes=56 Sequence=2 hop limit=64  time = 50 ms
    Reply from 2002::2


    bytes=56 Sequence=3 hop limit=64  time = 70 ms
    Reply from 2002::2
    bytes=56 Sequence=4 hop limit=64  time = 30 ms
    Reply from 2002::2
    bytes=56 Sequence=5 hop limit=64  time = 20 ms
  --- 2002::2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 20/62/140 ms
```

#### 3. 检查RIPng 的路由表

**命令**（R1，PDF 第 424 页）

```text
[R1]display ipv6 routing-table
```

**回显**

```text


Routing Table : Public
        Destinations : 8        Routes : 10
……
 Destination  : 3001::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:832B       Preference   : 100
 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/0            Flags        : D
……
 Destination  : 3002::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:8224       Preference   : 100
 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
```

**命令**（R2，PDF 第 425 页）

```text
[R2]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public
        Destinations : 8        Routes : 12
……
Destination  : 2002::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:8223       Preference   : 100
 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/0            Flags        : D
……
 Destination  : 3002::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:8223       Preference   : 100
 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/0            Flags        : D
……
```

**命令**（R3，PDF 第 425 页）

```text
[R3]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public
        Destinations : 8        Routes : 12
……
Destination  : 2001::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:830C       Preference   : 100
 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
 Destination  : 3001::                          PrefixLength : 64
 NextHop      : FE80::5689:98FF:FE76:832C       Preference   : 100


 Cost         : 1                               Protocol     : RIPng
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
```

**命令**（R1，PDF 第 426 页）

```text
[R1]display ripng 1 route
```

**回显**

```text
   Route Flags: R - RIPng
                A - Aging, G - Garbage-collect
 ----------------------------------------------------------------
 Peer FE80::5689:98FF:FE76:832B on GigabitEthernet0/0/0
 Dest 3001::/64,
     via FE80::5689:98FF:FE76:832B, cost  1, tag 0, RA, 29 Sec
 Peer FE80::5689:98FF:FE76:832C on GigabitEthernet0/0/1
 Dest 3001::/64,
     via FE80::5689:98FF:FE76:832C, cost  1, tag 0, RA, 14 Sec
 Peer FE80::5689:98FF:FE76:8223 on GigabitEthernet0/0/0
 Dest 3002::/64,
     via FE80::5689:98FF:FE76:8223, cost  1, tag 0, RA, 15 Sec
 Peer FE80::5689:98FF:FE76:8224 on GigabitEthernet0/0/1
 Dest 3002::/64,
     via FE80::5689:98FF:FE76:8224, cost  1, tag 0, RA, 13 Sec
```

**命令**（PC，PDF 第 426 页）

```text
PC>ping 3002::1
```

**回显**

```text
Ping 3002::1: 32 data bytes, Press Ctrl_C to break
From 3002::1: bytes=32 seq=1 hop limit=64 time=172 ms
From 3002::1: bytes=32 seq=2 hop limit=64 time=46 ms
From 3002::1: bytes=32 seq=3 hop limit=64 time=93 ms
From 3002::1: bytes=32 seq=4 hop limit=64 time=16 ms
From 3002::1: bytes=32 seq=5 hop limit=64 time=16 ms
--- 3002::1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 16/68/172 ms
```

### 13.3 OSPFv3 基础配置

#### 1. 基本配置

**命令**（R1，PDF 第 429 页）

```text
[R1]ping ipv6 2001::2
```

**回显**

```text
  PING 2001::2 : 56  data bytes, press CTRL_C to break
    Reply from 2001::2
    bytes=56 Sequence=1 hop limit=64  time = 270 ms
    Reply from 2001::2
    bytes=56 Sequence=2 hop limit=64  time = 70 ms
    Reply from 2001::2
    bytes=56 Sequence=3 hop limit=64  time = 50 ms
    Reply from 2001::2
    bytes=56 Sequence=4 hop limit=64  time = 40 ms
    Reply from 2001::2
    bytes=56 Sequence=5 hop limit=64  time = 40 ms
  --- 2001::2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 40/94/270 ms
```

#### 2. 搭建OSPFv3 网络

**命令**（R1，PDF 第 430 页）

```text
[R1]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.0)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
2.2.2.2           1  Full/DR          00:00:37  GE0/0/0                        0
OSPFv3 Area (0.0.0.1)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
3.3.3.3           1  Full/DR          00:00:36  GE0/0/1                        0
```

**命令**（R2，PDF 第 430 页）

```text
[R2]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.0)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
1.1.1.1           1  Full/Backup      00:00:32  GE0/0/0                        0
OSPFv3 Area (0.0.0.2)


Neighbor ID     Pri  State            Dead Time Interface            Instance ID
4.4.4.4           1  Full/DR          00:00:34  GE0/0/1                        0
```

**命令**（R3，PDF 第 431 页）

```text
[R3]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.1)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
1.1.1.1           1  Full/Backup      00:00:34  GE0/0/1                        0
```

**命令**（R4，PDF 第 431 页）

```text
[R4]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.2)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
2.2.2.2           1  Full/Backup      00:00:32  GE0/0/1                        0
```

**命令**（R1，PDF 第 431 页）

```text
[R1]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public

Destinations : 9
Routes : 9
……
Destination  : 3001::                           PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:1B68      Preference   : 10
 Cost         : 2                                  Protocol     : OSPFv3
 RelayNextHop : ::                               TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1           Flags        : D
 Destination  : 3002::                           PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:56F0      Preference   : 10
 Cost         : 3                                  Protocol     : OSPFv3
 RelayNextHop : ::                               TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/0          Flags        : D
……
```

**命令**（R2，PDF 第 431 页）

```text
[R2]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public

Destinations : 9
Routes : 9
……
 Destination  : 3001::                          PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:F661        Preference   : 10
 Cost         : 3                               Protocol     : OSPFv3
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/0            Flags        : D
 Destination  : 3002::                          PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:2906        Preference   : 10
 Cost         : 2                               Protocol     : OSPFv3


 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
```

**命令**（R3，PDF 第 432 页）

```text
[R3]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public

Destinations : 9
Routes : 9
……
Destination  : 3002::                          PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:F662        Preference   : 10
 Cost         : 4                               Protocol     : OSPFv3
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
```

**命令**（R4，PDF 第 432 页）

```text
[R4]display ipv6 routing-table
```

**回显**

```text
Routing Table : Public

Destinations : 9
Routes : 9
 ……
 Destination  : 3001::                          PrefixLength : 64
 NextHop      : FE80::2E0:FCFF:FE03:56F1        Preference   : 10
 Cost         : 4                               Protocol     : OSPFv3
 RelayNextHop : ::                              TunnelID     : 0x0
 Interface    : GigabitEthernet0/0/1            Flags        : D
……
```

**命令**（PC，PDF 第 432 页）

```text
PC>ping 3002::1
```

**回显**

```text
Ping 3002::1: 32 data bytes, Press Ctrl_C to break
From 3002::1: bytes=32 seq=1 hop limit=64 time=47 ms
From 3002::1: bytes=32 seq=2 hop limit=64 time=32 ms
From 3002::1: bytes=32 seq=3 hop limit=64 time=31 ms
From 3002::1: bytes=32 seq=4 hop limit=64 time=31 ms
From 3002::1: bytes=32 seq=5 hop limit=64 time=31 ms
--- 3002::1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 31/34/47 ms
```

#### 3. 验证OSPFv3 建立邻居的特性

**命令**（R1，PDF 第 433 页）

```text
[R1]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.1)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
3.3.3.3           1  Full/DR          00:00:36  GE0/0/1                        0
```

**命令**（R1，PDF 第 433 页）

```text
[R1]display ospfv3 peer
```

**回显**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.0)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
2.2.2.2           1  Full/DR          00:00:31  GE0/0/0                        0
OSPFv3 Area (0.0.0.1)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
3.3.3.3           1  Full/DR          00:00:34  GE0/0/1                        0
```

**命令**（R1，PDF 第 433 页）

```text
[R1]display ipv6 interface GigabitEthernet 0/0/0
```

**回显**

```text
GigabitEthernet0/0/0 current state : UP
IPv6 protocol current state : UP
IPv6 is enabled, link-local address is FE80::2E0:FCFF:FE03:330F
  Global unicast address(es):
……
```

## 第十四章 其他特性

### 14.2 SNMP 基础配置

#### 1. 基本配置

**命令**（Agent，PDF 第 443 页）

```text
[Agent]ping 10.1.1.1
```

**回显**

```text
  PING 10.1.1.1: 56  data bytes, press CTRL_C to break
    Reply from 10.1.1.1: bytes=56 Sequence=1 ttl=128 time=550 ms
    Reply from 10.1.1.1: bytes=56 Sequence=2 ttl=128 time=200 ms
    Reply from 10.1.1.1: bytes=56 Sequence=3 ttl=128 time=150 ms
    Reply from 10.1.1.1: bytes=56 Sequence=4 ttl=128 time=90 ms
    Reply from 10.1.1.1: bytes=56 Sequence=5 ttl=128 time=120 ms
  --- 10.1.1.1 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 90/222/550 ms
```

#### 2. 开启Agent 服务

**命令**（Agent，PDF 第 443 页）

```text
[Agent]display snmp-agent sys-info
```

**回显**

```text
   The contact person for this managed node:
           R&D Shenzhen, Huawei Technologies Co., Ltd.
   The physical location of this node:
           Shenzhen China


   SNMP version running in the system:
           SNMPv1 SNMPv2c SNMPv3
```

#### 3. 配置SNMP 版本

**命令**（Agent，PDF 第 444 页）

```text
[Agent]display snmp-agent sys-info version
```

**回显**

```text
   SNMP version running in the system:
           SNMPv3
```

#### 4. 配置NMS 管理权限

**命令**（Agent，PDF 第 444 页）

```text
[Agent]display snmp-agent usm-user
```

**回显**

```text
   User name: user
   Engine ID: 800007DB03000000000000
   Group name: group


   Authentication mode: No authentication mode, Privacy mode: No privacy mode
   Storage type: nonVolatile
   User status: active
   Acl: 2000
   Total number is 1
```

#### 5. 配置向SNMP Agent 输出Trap 信息

**命令**（Agent，PDF 第 445 页）

```text
[Agent]snmp-agent trap enable
```

**回显**

```text
Info: All switches of SNMP trap/notification will be open. Continue? [Y/N]:y
```

**命令**（Agent，PDF 第 445 页）

```text
[Agent]display snmp-agent sys-info
```

**回显**

```text
   The contact person for this managed node:
           call admin 400-822-9999
   The physical location of this node:
           ShenZhen China
   SNMP version running in the system:
           SNMPv3
```

**命令**（Agent，PDF 第 446 页）

```text
[Agent]display snmp-agent target-host
```

**回显**

```text
   Traphost list:
   Target host name: adminNMS2
   Traphost address: 10.1.1.2
   Traphost portnumber: 9991
   Target host parameter: trapNMS2
   Total number is 1
   Parameter list trap target host:
   Total number is 0
```

### 14.3 GRE 协议基础配置

#### 1. 基本配置

**命令**（R1，PDF 第 447 页）

```text
<R1>ping -c 1 192.168.10.10
```

**回显**

```text
  PING 192.168.10.10: 56  data bytes, press CTRL_C to break
    Reply from 192.168.10.10: bytes=56 Sequence=1 ttl=255 time=510 ms
  --- 192.168.10.10 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 510/510/510 ms
```

**命令**（PC，PDF 第 448 页）

```text
PC>ping 192.168.10.10
```

**回显**

```text
Ping 192.168.10.10: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

#### 2. 配置GRE Tunnel

**命令**（R1，PDF 第 448 页）

```text
[R1]ping -a 172.16.1.1 172.16.1.2
```

**回显**

```text
  PING 172.16.1.2: 56  data bytes, press CTRL_C to break
    Reply from 172.16.1.2: bytes=56 Sequence=1 ttl=255 time=60 ms


    Reply from 172.16.1.2: bytes=56 Sequence=2 ttl=255 time=60 ms
    Reply from 172.16.1.2: bytes=56 Sequence=3 ttl=255 time=50 ms
    Reply from 172.16.1.2: bytes=56 Sequence=4 ttl=255 time=50 ms
    Reply from 172.16.1.2: bytes=56 Sequence=5 ttl=255 time=60 ms
  --- 172.16.1.2 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
round-trip min/avg/max = 50/56/60 ms
```

**命令**（R1，PDF 第 449 页）

```text
[R1]display interface Tunnel 0/0/0
```

**回显**

```text
Tunnel0/0/0 current state : UP
Line protocol current state : UP
Last line protocol up time : 2013-05-29 15:36:53 UTC-08:00
Description:
Route Port,The Maximum Transmit Unit is 1500
Internet Address is 172.16.1.1/24
Encapsulation is TUNNEL, loopback not set
Tunnel source 10.1.12.1 (Serial1/0/0), destination 10.1.23.1
Tunnel protocol/transport GRE/IP, key disabled
keepalive disabled
……
```

**命令**（R3，PDF 第 449 页）

```text
[R3]display interface Tunnel 0/0/0
```

**回显**

```text
Tunnel0/0/0 current state : UP
Line protocol current state : UP
Last line protocol up time : 2013-05-29 16:06:09 UTC-08:00
Description:
Route Port,The Maximum Transmit Unit is 1500
Internet Address is 172.16.1.2/24
Encapsulation is TUNNEL, loopback not set
Tunnel source 10.1.23.1 (Serial1/0/0), destination 10.1.12.1
Tunnel protocol/transport GRE/IP, key disabled
keepalive disabled
……
```

**命令**（R1，PDF 第 449 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib


----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   Static  60   0          RD   10.1.12.2       Serial1/0/0
      10.1.12.0/24  Direct  0    0           D   10.1.12.1       Serial1/0/0
      10.1.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.1.12.2/32  Direct  0    0           D   10.1.12.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
     172.16.1.0/24  Direct  0    0           D   172.16.1.1      Tunnel0/0/0
     172.16.1.1/32  Direct  0    0           D   127.0.0.1       Tunnel0/0/0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet2/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
```

**命令**（R3，PDF 第 450 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 10       Routes : 10
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   Static  60   0          RD   10.1.23.2       Serial1/0/0
      10.1.23.0/24  Direct  0    0           D   10.1.23.1       Serial1/0/0
      10.1.23.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.1.23.2/32  Direct  0    0           D   10.1.23.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
     172.16.1.0/24  Direct  0    0           D   172.16.1.2      Tunnel0/0/0
     172.16.1.2/32  Direct  0    0           D   127.0.0.1       Tunnel0/0/0
   192.168.20.0/24  Direct  0    0           D   192.168.20.1    Ethernet2/0/0
   192.168.20.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
```

#### 3. 配置基于GRE 接口的动态路由协议

**命令**（PC，PDF 第 450 页）

```text
PC>ping 192.168.10.10
```

**回显**

```text
Ping 192.168.10.10: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!


Request timeout!
Request timeout!
……
```

**命令**（R1，PDF 第 451 页）

```text
[R1]display rip 1 neighbor
```

**回显**

```text
---------------------------------------------------------------------
 IP Address      Interface                   Type   Last-Heard-Time
---------------------------------------------------------------------
 172.16.1.2      Tunnel0/0/0                 RIP    0:0:7
 Number of RIP routes  : 1
```

**命令**（R3，PDF 第 451 页）

```text
[R3]display rip 1 neighbor
```

**回显**

```text
---------------------------------------------------------------------
 IP Address      Interface                   Type   Last-Heard-Time
---------------------------------------------------------------------
 172.16.1.1      Tunnel0/0/0                 RIP    0:0:12
 Number of RIP routes  : 1
```

**命令**（R1，PDF 第 451 页）

```text
[R1]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   Static  60   0          RD   10.1.12.2       Serial1/0/0
      10.1.12.0/24  Direct  0    0           D   10.1.12.1       Serial1/0/0
      10.1.12.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0


      10.1.12.2/32  Direct  0    0           D   10.1.12.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
     172.16.1.0/24  Direct  0    0           D   172.16.1.1      Tunnel0/0/0
     172.16.1.1/32  Direct  0    0           D   127.0.0.1       Tunnel0/0/0
   192.168.10.0/24  Direct  0    0           D   192.168.10.1    Ethernet2/0/0
   192.168.10.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
   192.168.20.0/24  RIP     100  1           D   172.16.1.2      Tunnel0/0/0
```

**命令**（R3，PDF 第 452 页）

```text
[R3]display ip routing-table
```

**回显**

```text
Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 11       Routes : 11
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
        0.0.0.0/0   Static  60   0          RD   10.1.23.2       Serial1/0/0
      10.1.23.0/24  Direct  0    0           D   10.1.23.1       Serial1/0/0
      10.1.23.1/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.1.23.2/32  Direct  0    0           D   10.1.23.2       Serial1/0/0
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
     172.16.1.0/24  Direct  0    0           D   172.16.1.2      Tunnel0/0/0
     172.16.1.2/32  Direct  0    0           D   127.0.0.1       Tunnel0/0/0
   192.168.10.0/24  RIP     100  1           D   172.16.1.1      Tunnel0/0/0
   192.168.20.0/24  Direct  0    0           D   192.168.20.1    Ethernet2/0/0
   192.168.20.1/32  Direct  0    0           D   127.0.0.1       Ethernet2/0/0
```

**命令**（PC，PDF 第 452 页）

```text
PC>ping 192.168.10.10
```

**回显**

```text
Ping 192.168.10.10: 32 data bytes, Press Ctrl_C to break
From 192.168.10.10: bytes=32 seq=1 ttl=126 time=47 ms
From 192.168.10.10: bytes=32 seq=2 ttl=126 time=46 ms
From 192.168.10.10: bytes=32 seq=3 ttl=126 time=47 ms
From 192.168.10.10: bytes=32 seq=4 ttl=126 time=62 ms
From 192.168.10.10: bytes=32 seq=5 ttl=126 time=47 ms
--- 192.168.10.10 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 46/49/62 ms
```

**命令**（R2，PDF 第 452 页）

```text
[R2]dis ip routing-table
```

**回显**

```text


Route Flags: R - relay, D - download to fib
----------------------------------------------------------------------------
Routing Tables: Public
         Destinations : 8        Routes : 8
Destination/Mask    Proto   Pre  Cost      Flags NextHop         Interface
      10.1.12.0/24  Direct  0    0           D   10.1.12.2       Serial1/0/0
      10.1.12.1/32  Direct  0    0           D   10.1.12.1       Serial1/0/0
      10.1.12.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/0
      10.1.23.0/24  Direct  0    0           D   10.1.23.2       Serial1/0/1
      10.1.23.1/32  Direct  0    0           D   10.1.23.1       Serial1/0/1
      10.1.23.2/32  Direct  0    0           D   127.0.0.1       Serial1/0/1
      127.0.0.0/8   Direct  0    0           D   127.0.0.1       InLoopBack0
      127.0.0.1/32  Direct  0    0           D   127.0.0.1       InLoopBack0
```

### 14.4 配置NAT

#### 1. 基本配置

**命令**（R1，PDF 第 455 页）

```text
<R1>ping -c 1 202.169.10.2
```

**回显**

```text
  PING 202.169.10.2: 56  data bytes, press CTRL_C to break
    Reply from 202.169.10.2: bytes=56 Sequence=1 ttl=255 time=140 ms
  --- 202.169.10.2 ping statistics ---
    1 packet(s) transmitted
    1 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 140/140/140 ms
```

#### 2. 配置静态NAT

**命令**（R1，PDF 第 456 页）

```text
<R1>display  nat  static
```

**回显**

```text
  Static Nat Information:
  Interface  : GigabitEthernet0/0/0
    Global IP/Port     : 202.169.10.5/----
    Inside IP/Port     : 10.1.1.1/----
    Protocol : ----
……
```

**命令**（PC，PDF 第 456 页）

```text
PC>ping 202.169.20.1
```

**回显**

```text
Ping 202.169.20.1: 32 data bytes, Press Ctrl_C to break
Request timeout!
Request timeout!
Request timeout!
Request timeout!
Request timeout!
……
```

**命令**（PC，PDF 第 457 页）

```text
PC>ping 202.169.20.1
```

**回显**

```text
Ping 202.169.20.1: 32 data bytes, Press Ctrl_C to break
From 202.169.20.1: bytes=32 seq=1 ttl=254 time=422 ms
From 202.169.20.1: bytes=32 seq=2 ttl=254 time=156 ms
From 202.169.20.1: bytes=32 seq=3 ttl=254 time=203 ms
From 202.169.20.1: bytes=32 seq=4 ttl=254 time=47 ms
From 202.169.20.1: bytes=32 seq=5 ttl=254 time=63 ms
--- 202.169.20.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received
  0.00% packet loss
  round-trip min/avg/max = 47/178/422 ms
```

**命令**（R2，PDF 第 457 页）

```text
<R2>ping -a 202.169.20.1 202.169.10.5
```

**回显**

```text
  PING 202.169.10.5: 56  data bytes, press CTRL_C to break
    Reply from 202.169.10.5: bytes=56 Sequence=1 ttl=127 time=260 ms
    Reply from 202.169.10.5: bytes=56 Sequence=2 ttl=127 time=140 ms
    Reply from 202.169.10.5: bytes=56 Sequence=3 ttl=127 time=110 ms
    Reply from 202.169.10.5: bytes=56 Sequence=4 ttl=127 time=130 ms
    Reply from 202.169.10.5: bytes=56 Sequence=5 ttl=127 time=40 ms
  --- 202.169.10.5 ping statistics ---
    5 packet(s) transmitted
    5 packet(s) received
    0.00% packet loss
    round-trip min/avg/max = 40/136/260 ms
```

#### 3. 配置NAT Outbound

**命令**（R1，PDF 第 458 页）

```text
[R1]display nat outbound
```

**回显**

```text
 NAT Outbound Information:
 --------------------------------------------------------------------------
 Interface                     Acl     Address-group/IP/Interface      Type
 --------------------------------------------------------------------------
 GigabitEthernet0/0/0         2001                              1    no-pat
 --------------------------------------------------------------------------
  Total : 1
```

**命令**（PC，PDF 第 458 页）

```text
PC>ping 202.169.20.1
```

**回显**

```text
Ping 202.169.20.1: 32 data bytes, Press Ctrl_C to break
From 202.169.20.1: bytes=32 seq=1 ttl=254 time=219 ms
From 202.169.20.1: bytes=32 seq=2 ttl=254 time=141 ms
From 202.169.20.1: bytes=32 seq=3 ttl=254 time=94 ms
From 202.169.20.1: bytes=32 seq=4 ttl=254 time=47 ms
From 202.169.20.1: bytes=32 seq=5 ttl=254 time=94 ms
--- 202.169.20.1 ping statistics ---
  5 packet(s) transmitted
  5 packet(s) received


  0.00% packet loss
  round-trip min/avg/max = 47/119/219 ms
```

#### 4. 配置NAT Easy－IP

**命令**（R1，PDF 第 460 页）

```text
<R1>display  nat session protocol udp verbose
```

**回显**

```text
  NAT Session Table Information:


     Protocol          : UDP(17)
     SrcAddr  Port Vpn : 20.1.1.2        2560
     DestAddr Port Vpn : 202.169.20.1    2560
     Time To Live      : 120 s
     NAT-Info
       New SrcAddr     : 202.169.10.1
       New SrcPort     : 10255
       New DestAddr    : ----
       New DestPort    : ----

     Protocol          : UDP(17)
     SrcAddr  Port Vpn : 20.1.1.3        2560
     DestAddr Port Vpn : 202.169.20.1    2560
     Time To Live      : 120 s
     NAT-Info
       New SrcAddr     : 202.169.10.1
       New SrcPort     : 10256
       New DestAddr    : ----
       New DestPort    : ----
  Total : 2
```

#### 5. 配置NAT Server

**命令**（R1，PDF 第 462 页）

```text
<R1>display  nat server
```

**回显**

```text
  Nat Server Information:
  Interface  : GigabitEthernet0/0/0
    Global IP/Port     : 202.169.10.6/21(ftp)
    Inside IP/Port     : 10.1.1.3/21(ftp)
    Protocol : 6(tcp)
    VPN instance-name  : ----
    Acl number         : ----
    Description : ----
Total :    1
```

**命令**（R2，PDF 第 462 页）

```text
<R2>ftp 202.169.10.6
```

**回显**

```text
Trying 202.169.10.6 ...
Press CTRL+K to abort
Connected to 202.169.10.6.
220 FtpServerTry FtpD for free
User(202.169.10.6:(none)):huawei
331 Password required for huawei .
Enter password:
230 User huawei logged in , proceed
```

**命令**（R2-ftp，PDF 第 462 页）

```text
[R2-ftp]ls
```

**回显**

```text


200 Port command okay.
150 Opening ASCII NO-PRINT mode data connection for ls -l.
test.txt
226 Transfer finished successfully. Data connection closed.
FTP: 10 byte(s) received in 0.160 second(s) 62.50byte(s)/sec.
```

