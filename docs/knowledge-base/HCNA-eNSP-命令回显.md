# HCNA eNSP 实验手册 · 命令回显知识库

> 来源：《HCNA eNSP 实验手册 v0.6.1 完整版》
> 用途：为 RAG 检索提供命令回显（output 字段）示例，辅助大模型生成贴近真实设备的回显。
> 整理规则：按命令类型归并，命令中的 IP、接口编号、VLAN ID、设备名等可变参数视为同一类；每类最多保留一条成功回显和一条失败回显。
> 原文中的“……”表示手册本身省略了部分输出。

共归并为 102 类命令，保留 104 条示例（成功 101 条、失败 3 条），由原始 630 条提取结果去重而来。

| 章节 | 小节数 | 示例条数 |
| --- | --- | --- |
| 第一章 eNSP 及VRP 基础操作 | 5 | 26 |
| 第二章 交换机基础配置 | 1 | 1 |
| 第三章 VLAN | 4 | 4 |
| 第四章 生成树 | 3 | 10 |
| 第五章 其他交换技术 | 2 | 4 |
| 第六章 静态路由 | 2 | 3 |
| 第七章 RIP | 5 | 17 |
| 第八章 OSPF | 5 | 7 |
| 第九章 VRRP | 2 | 3 |
| 第十章 基础过滤工具 | 1 | 1 |
| 第十一章 广域网 | 3 | 6 |
| 第十二章 DHCP | 1 | 4 |
| 第十三章 IPv6 | 3 | 7 |
| 第十四章 其他特性 | 3 | 11 |

## 第一章 eNSP 及VRP 基础操作

### 1.2 熟悉VRP 基本操作

#### 1． 命令视图切换

**命令**（Huawei，PDF 第 21 页）

```text
<Huawei>display version
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
Enter system view, return user view with Ctrl+Z.
```

#### 2． 命令行帮助

**命令**（Huawei，PDF 第 22 页）

```text
[Huawei]?
```

**回显（成功示例）**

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

#### 6． 设置标题信息

**命令**（R1，PDF 第 24 页）

```text
<R1>quit
```

**回显（成功示例）**

```text

  Configuration console exit, please retry to log on
Password:
Welcome to Huawei certification lab
```

#### 7． 查看路由器基本信息

**命令**（R1，PDF 第 25 页）

```text
[R1]display interface GigabitEthernet 0/0/0
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
  The current configuration will be written to the device.
  Are you sure to continue? (y/n)[n]:y
  It will take several minutes to save configuration file, please wait........
  Configuration file had been saved successfully
  Note: The configuration file will take effect after being activated
```

#### 3. 查看路由器配置信息

**命令**（R1，PDF 第 30 页）

```text
<R1>ping 10.0.1.1
```

**回显（成功示例）**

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

**回显（失败示例）**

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

### 1.4 配置通过Telnet 登录系统

#### 2． 配置Telnet 的密码验证

**命令**（R1-ui-vty0-4，PDF 第 37 页）

```text
[R1-ui-vty0-4]authentication-mode password
```

**回显（成功示例）**

```text
Please configure the login password (maximum length 16):huawei
```

**命令**（R1，PDF 第 38 页）

```text
[R1]display users
```

**回显（成功示例）**

```text
  User-Intf    Delay    Type   Network Address     AuthenStatus    AuthorcmdFlag
+ 0   CON 0   00:00:00        no        Username : Unspecified
  34  VTY 0   00:01:26  TEL    10.1.1.2                  pass           no        U
sername : Unspecified
  35  VTY 1   00:00:30  TEL    10.1.1.1                  pass           no        U
sername : Unspecified
```

#### 3． 配置Telnet 区分不同用户的权限

**命令**（R3，PDF 第 39 页）

```text
<R3>telnet 10.1.1.254
```

**回显（成功示例）**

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

**命令**（R2，PDF 第 352 页）

```text
<R2>telnet 4.4.4.4
```

**回显（失败示例）**

```text
Press CTRL_] to quit telnet mode
Trying 4.4.4.4 ...
Error: Can't connect to the remote host
```

### 1.5 配置通过STelnet 登录系统

#### 2． 配置SSH Server

**命令**（R2，PDF 第 42 页）

```text
[R2]rsa local-key-pair create
```

**回显（成功示例）**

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

**回显（成功示例）**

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

**回显（成功示例）**

```text
Info: Add a new user.
```

**命令**（R2，PDF 第 43 页）

```text
[R2]stelnet server enable
```

**回显（成功示例）**

```text
Info: Succeeded in starting the Stelnet server.
```

**命令**（R2，PDF 第 43 页）

```text
[R2]display ssh user-information huawei1
```

**回显（成功示例）**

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

**回显（成功示例）**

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

**回显（成功示例）**

```text
 --------------------------------------------------------------------
 Conn   Ver   Encry     State  Auth-type        Username
 --------------------------------------------------------------------
 VTY 0  2.0   AES       run    password         huawei1
 --------------------------------------------------------------------
```

#### 4． 配置SFTP Server 与Client

**命令**（R1，PDF 第 46 页）

```text
[R1]sftp 10.1.1.2
```

**回显（成功示例）**

```text
Please input the username:huawei2
Trying 10.1.1.2 ...
Press CTRL+K to abort
Enter password:
```

### 1.6 配置通过FTP 进行文件操作

#### 2． 配置路由器为FTP Client

**命令**（R1，PDF 第 49 页）

```text
<R1>ftp 10.0.2.1
```

**回显（成功示例）**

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

**回显（成功示例）**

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

**回显（成功示例）**

```text
250 "/config" is current directory.
```

**命令**（R1-ftp，PDF 第 50 页）

```text
[R1-ftp]get test.txt
```

**回显（成功示例）**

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

**回显（成功示例）**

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

**回显（成功示例）**

```text
Directory of flash:/
  Idx  Attr     Size(Byte)  Date        Time(LMT)  FileName
……
    3  -rw-              0  Sep 09 2013 03:32:58   test-user.txt
    4  -rw-              0  Sep 09 2013 03:25:47   test.txt
980,052 KB total (700,320 KB free)
```

## 第二章 交换机基础配置

### 2.2 理解ARP 及Proxy ARP

#### 2. 配置静态ARP

**命令**（R1，PDF 第 62 页）

```text
[R1]display arp all
```

**回显（成功示例）**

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

## 第三章 VLAN

### 3.1 VLAN 基础配置及Access 接口

#### 3. 配置Access 接口

**命令**（S1，PDF 第 69 页）

```text
[S1]display vlan
```

**回显（成功示例）**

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

### 3.2 配置Trunk 接口

#### 2. 创建VLAN，配置Access 接口

**命令**（S3，PDF 第 74 页）

```text
<S3>display vlan summary
```

**回显（成功示例）**

```text
static vlan:
Total 3 static vlan.
  1 10 20
dynamic vlan:
Total 0 dynamic vlan.
reserved vlan:
Total 0 reserved vlan.
```

### 3.3 理解Hybrid 接口的应用

#### 1. 基本配置

**命令**（S1，PDF 第 81 页）

```text
<S1>display port vlan
```

**回显（成功示例）**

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

### 3.5 利用三层交换机实现VLAN 间路由

#### 2. 配置三层交换机实现VLAN 间通信

**命令**（PC，PDF 第 101 页）

```text
PC>arp -a
```

**回显（成功示例）**

```text
Internet Address

Physical Address

Type
192.168.1.254            4C-1F-CC-63-AB-09
dynamic
```

## 第四章 生成树

### 4.1 STP 配置和选路规则

#### 3. 理解根端口的选举

**命令**（S4，PDF 第 107 页）

```text
<S4>display  stp interface  Ethernet 0/0/2
```

**回显（成功示例）**

```text
----[Port2(Ethernet0/0/2)][FORWARDING]----
 Port Protocol       :Enabled
 Port Role           :Root Port
 Port Priority       :128
 Port Cost(Dot1T )   :Config=auto / Active=1


 Designated Bridge/Port   :4096.4c1f-ccbf-cbb5 / 128.2
……
```

#### 4. 理解指定端口的选举

**命令**（S3，PDF 第 109 页）

```text
[S3]display stp brief
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
Ethernet0/0/3 current state : UP
……
Current system time: 2013-08-30 13:48:06-08:00
Hardware address is 4c1f-ccbf-cbb5
    Last 300 seconds input rate 0 bytes/sec, 0 packets/sec
……
```

### 4.3 RSTP 基础配置

#### 2. 配置RSTP 基本功能

**命令**（S1，PDF 第 122 页）

```text
[S1]stp mode rstp
```

**回显（成功示例）**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S1，PDF 第 123 页）

```text
[S1]display stp
```

**回显（成功示例）**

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

**命令**（S2-GigabitEthernet0/0/1，PDF 第 125 页）

```text
[S2-GigabitEthernet0/0/1]shutdown
```

**回显（成功示例）**

```text
Jun 26 2013 01:01:24-08:00 S2 %%01PHY/1/PHY(l)[2]:    GigabitEthernet0/0/1: chang
e status to down
```

**命令**（S2-GigabitEthernet0/0/1，PDF 第 126 页）

```text
[S2-GigabitEthernet0/0/1]undo shutdown
```

**回显（成功示例）**

```text
Jun 26 2013 01:01:47-08:00 S2 %%01PHY/1/PHY(l)[4]:    GigabitEthernet0/0/1: chang
e statu
```

### 4.4 MSTP 基础配置

#### 3. 配置MSTP 多实例

**命令**（S1-mst-region，PDF 第 135 页）

```text
[S1-mst-region]active region-configuration
```

**回显（成功示例）**

```text
Info: This operation may take a few seconds. Please wait for a moment...done.
```

**命令**（S1，PDF 第 135 页）

```text
[S1]display stp region-configuration
```

**回显（成功示例）**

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

**命令**（S3，PDF 第 137 页）

```text
<S3>display stp instance 0 brief
```

**回显（成功示例）**

```text
 MSTID  Port                        Role  STP State     Protection
   0    Ethernet0/0/1               ROOT  FORWARDING      NONE
   0    Ethernet0/0/2               ALTE  DISCARDING      NONE
   0    Ethernet0/0/3               DESI  FORWARDING      NONE
   0    Ethernet0/0/4               DESI  FORWARDING      NONE
```

## 第五章 其他交换技术

### 5.2 Smart-Link 与Monitor-Link

#### 2. 配置回切功能

**命令**（S1，PDF 第 154 页）

```text
[S1]display smart-link group 1
```

**回显（成功示例）**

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

#### 3. 配置Eth-Trunk 实现链路聚合（手工负载分担模式）

**命令**（S2，PDF 第 160 页）

```text
[S2]display interface Eth-Trunk 1
```

**回显（成功示例）**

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

#### 4. 配置Eth-Trunk 实现链路聚合（静态LACP 模式）

**命令**（S1-Eth-Trunk1，PDF 第 162 页）

```text
[S1-Eth-Trunk1]mode lacp-static
```

**回显（失败示例）**

```text
Error: Error in changing trunk working mode. There is(are) port(s) in the trunk.
```

**命令**（S1，PDF 第 164 页）

```text
[S1]display eth-trunk 1
```

**回显（成功示例）**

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

## 第六章 静态路由

### 6.1 静态路由及默认路由基本配置

#### 1． 基本配置

**命令**（R1，PDF 第 168 页）

```text
<R1>display ip routing-table
```

**回显（成功示例）**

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

### 6.2 浮动静态路由及负载均衡

#### 3． 配置浮动静态路由实现路由备份

**命令**（R1，PDF 第 183 页）

```text
[R1]display ip routing-table protocol static
```

**回显（成功示例）**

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

**命令**（PC，PDF 第 185 页）

```text
PC>tracert 192.168.20.20
```

**回显（成功示例）**

```text
traceroute to 192.168.20.20, 8 hops max
(ICMP), press Ctrl+C to stop
 1  192.168.10.1   <1 ms  <1 ms  31 ms
 2  10.1.12.2   32 ms  31 ms  15 ms
 3  10.1.23.3   62 ms  47 ms  47 ms
 4  192.168.20.20   62 ms  47 ms  31 ms
```

## 第七章 RIP

### 7.1 RIP 路由协议基本配置

#### 2． 使用RIPv1 搭建网络

**命令**（R1，PDF 第 190 页）

```text
<R1>terminal monitor
```

**回显（成功示例）**

```text
Info: Current terminal monitor is on.
```

**命令**（R1，PDF 第 190 页）

```text
<R1>debugging rip 1 event
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
Info: All possible debugging has been turned off.
```

#### 3． 使用RIPv2 搭建网络

**命令**（R1，PDF 第 192 页）

```text
<R1>debugging rip 1
```

**回显（成功示例）**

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

### 7.3 RIP 路由协议的汇总

#### 2． 配置RIPv1 协议

**命令**（R3，PDF 第 203 页）

```text
<R3>display default-parameter rip
```

**回显（成功示例）**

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

### 7.4 配置RIP 的版本兼容、定时器及协议优先级

#### 3． 配置RIP 的定时器

**命令**（R2，PDF 第 213 页）

```text
[R2]display rip 1 database
```

**回显（成功示例）**

```text
 ---------------------------------------------------
 Advertisement State : [A] - Advertised
```

**命令**（R1，PDF 第 213 页）

```text
[R1]display rip
```

**回显（成功示例）**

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

### 7.7 RIP 的水平分割及触发更新

#### 4． 验证水平分割

**命令**（R2，PDF 第 240 页）

```text
<R2>terminal debugging
```

**回显（成功示例）**

```text
Jun 19 2013 19:21:53.910.4-08:00 R2 RIP/7/DBG: 6: 12315: Dest 172.16.0.0/16, Next
hop 0.0.0.0, Cost 1, Tag 0
Jun 19 2013 19:21:53.910.5-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.1.0/24,
Nexthop 0.0.0.0, Cost 3, Tag 0
Jun 19 2013 19:21:53.910.6-08:00 R2 RIP/7/DBG: 6: 12315: Dest 192.168.2.0/24,
Nexthop 0.0.0.0, Cost 1, Tag 0
```

### 7.9 RIP 的故障处理

#### 2． 排除R1 与R2 间的故障

**命令**（R2，PDF 第 251 页）

```text
[R2]display ip interface brief GigabitEthernet 0/0/0
```

**回显（成功示例）**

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

**命令**（R1，PDF 第 252 页）

```text
[R1]display rip 1 interface GigabitEthernet 0/0/0 verbose
```

**回显（成功示例）**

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

**命令**（R2，PDF 第 253 页）

```text
[R2]display current-configuration interface GigabitEthernet 0/0/0
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
#
rip 1
version 2
network 172.16.0.0
network 192.168.1.0
```

**命令**（R1，PDF 第 254 页）

```text
[R1]display rip 1 statistics  interface GigabitEthernet 0/0/0
```

**回显（成功示例）**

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

**命令**（R2，PDF 第 255 页）

```text
[R2]display current-configuration
```

**回显（成功示例）**

```text
#
interface GigabitEthernet0/0/0
 ip address 192.168.1.1 255.255.255.0
 rip authentication-mode simple cipher %$%$B""x"|=aa$$Ys*OM$OA&*pSf%$%$
```

**命令**（R1，PDF 第 255 页）

```text
[R1]display rip 1 route
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
rip metricin 15
rip 1
```

#### 3． 排除R1 与R3 间的故障

**命令**（R1，PDF 第 257 页）

```text
[R1]display ip interface brief
```

**回显（成功示例）**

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

## 第八章 OSPF

### 8.1 OSPF 单区域配置

#### 2． 部署单区域OSPF 网络

**命令**（R1，PDF 第 272 页）

```text
[R1]display ospf interface
```

**回显（成功示例）**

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

**命令**（R1，PDF 第 274 页）

```text
<R1>display ip routing-table protocol ospf
```

**回显（成功示例）**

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

### 8.2 OSPF 多区域配置

#### 3． 配置非骨干区域路由器

**命令**（R5，PDF 第 280 页）

```text
<R5>display ospf lsdb
```

**回显（成功示例）**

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

### 8.3 配置OSPF 的认证

#### 7. 配置公司分部OSPF 区域明文认证

**命令**（R2，PDF 第 287 页）

```text
[R2]display ospf peer brief
```

**回显（成功示例）**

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

### 8.5 理解OSPF Router-ID

#### 1. 验证Router-ID 选举规则

**命令**（R1，PDF 第 297 页）

```text
[R1]display Router-ID
```

**回显（成功示例）**

```text
Router-ID:0.0.0.0
```

#### 3. 理解OSPF 的Router-ID

**命令**（R2，PDF 第 300 页）

```text
<R2>reset ospf process
```

**回显（成功示例）**

```text
Warning: The OSPF process will be reset. Continue? [Y/N]:y
```

### 8.7 OSPF 开销值、协议优先级及计时器的修改

#### 4. 配置OSPF 计时器

**命令**（R1，PDF 第 316 页）

```text
<R1>display ospf peer
```

**回显（成功示例）**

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

## 第九章 VRRP

### 9.1 VRRP 基本配置

#### 3. 配置VRRP 协议

**命令**（R2，PDF 第 333 页）

```text
[R2]display vrrp interface ethernet1/0/1
```

**回显（成功示例）**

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

### 9.2 配置VRRP 多备份组

#### 4. 验证VRRP 抢占特性

**命令**（R2-Ethernet1/0/1，PDF 第 339 页）

```text
[R2-Ethernet1/0/1]display vrrp
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
VRID  State        Interface                Type     Virtual IP
----------------------------------------------------------------
1     Backup       Eth1/0/1                 Normal   172.16.1.254
2     Master       Eth1/0/1                 Normal   172.16.1.253
----------------------------------------------------------------
Total:2     Master:1     Backup:1     Non-active:0
```

## 第十章 基础过滤工具

### 10.1 配置基本的访问控制列表

#### 4. 基本ACL 的语法规则

**命令**（R4，PDF 第 353 页）

```text
[R4]display acl all
```

**回显（成功示例）**

```text
 Total quantity of nonempty ACL number is 1
Basic ACL 2000, 2 rules
Acl's step is 5
 rule 5 permit source 1.1.1.1 0
 rule 10 deny
```

## 第十一章 广域网

### 11.1 WAN 接入配置

#### 2. 配置PPP

**命令**（R1，PDF 第 369 页）

```text
[R1]display interface serial1/0/0
```

**回显（成功示例）**

```text
Serial1/0/0 current state : UP
……
Internet Address is 192.168.1.2/24
Link layer protocol is PPP
LCP opened, IPCP opened
……
```

#### 3. 配置HDLC

**命令**（R1-Serial1/0/1，PDF 第 370 页）

```text
[R1-Serial1/0/1]link-protocol hdlc
```

**回显（成功示例）**

```text
Warning: The encapsulation protocol of the link will be changed.
Continue? [Y/N]:y
```

### 11.3 帧中继基本配置

#### 2. 静态与动态映射的配置

**命令**（R1-Serial1/0/0，PDF 第 382 页）

```text
[R1-Serial1/0/0]link-protocol fr
```

**回显（成功示例）**

```text
Warning: The encapsulation protocol of the link will be changed. Continue? [Y/N]:y
```

**命令**（R1，PDF 第 383 页）

```text
<R1>display fr pvc-info
```

**回显（成功示例）**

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

### 11.4 OSPF 在帧中继网络中的配置

#### 1. 基本配置

**命令**（R1，PDF 第 388 页）

```text
<R1>display fr map-info
```

**回显（成功示例）**

```text
Map Statistics for interface Serial1/0/0 (DTE)
  DLCI = 102, IP 10.0.123.2, Serial1/0/0
    create time = 2013/05/30 20:35:41, status = ACTIVE
    encapsulation = ietf, vlink = 1


  DLCI = 103, IP 10.0.123.3, Serial1/0/0
    create time = 2013/05/30 20:35:52, status = ACTIVE
encapsulation = ietf, vlink = 2
```

#### 2. 在帧中继上搭建OSPF 网络

**命令**（R1，PDF 第 391 页）

```text
<R1>display ip routing protocol ospf
```

**回显（成功示例）**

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

## 第十二章 DHCP

### 12.3 配置DHCP 中继

#### 3. 配置DHCP 服务器

**命令**（R3，PDF 第 411 页）

```text
[R3]dhcp enable
```

**回显（成功示例）**

```text
Info: The operation may take a few seconds. Please wait for a moment.done.
```

**命令**（R3，PDF 第 411 页）

```text
[R3]ip pool dhcp-pool
```

**回显（成功示例）**

```text
Info:It's successful to create an IP address pool.
```

**命令**（R3，PDF 第 412 页）

```text
[R3]display ip pool
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
Info:It's successful to create a DHCP server group.
```

## 第十三章 IPv6

### 13.1 IPv6 基础配置

#### 1. 配置IPv6 单播地址

**命令**（R1，PDF 第 418 页）

```text
[R1]display ipv6 interface
```

**回显（成功示例）**

```text
GigabitEthernet0/0/0 current state : UP
IPv6 protocol current state : UP
IPv6 is enabled, link-local address is FE80::2E0:FCFF:FE03:19AB
  No global unicast address configured
……
```

**命令**（R1，PDF 第 419 页）

```text
[R1]display ipv6 interface GigabitEthernet 0/0/1
```

**回显（成功示例）**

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
<R2>ping ipv6 2031:0:130F::1
```

**回显（成功示例）**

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

**回显（成功示例）**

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

### 13.2 RIPng 基础配置

#### 3. 检查RIPng 的路由表

**命令**（R1，PDF 第 426 页）

```text
[R1]display ripng 1 route
```

**回显（成功示例）**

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

### 13.3 OSPFv3 基础配置

#### 2. 搭建OSPFv3 网络

**命令**（R1，PDF 第 430 页）

```text
[R1]display ospfv3 peer
```

**回显（成功示例）**

```text
OSPFv3 Process (1)
OSPFv3 Area (0.0.0.0)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
2.2.2.2           1  Full/DR          00:00:37  GE0/0/0                        0
OSPFv3 Area (0.0.0.1)
Neighbor ID     Pri  State            Dead Time Interface            Instance ID
3.3.3.3           1  Full/DR          00:00:36  GE0/0/1                        0
```

**命令**（R3，PDF 第 432 页）

```text
[R3]display ipv6 routing-table
```

**回显（成功示例）**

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

## 第十四章 其他特性

### 14.2 SNMP 基础配置

#### 2. 开启Agent 服务

**命令**（Agent，PDF 第 443 页）

```text
[Agent]display snmp-agent sys-info
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
   SNMP version running in the system:
           SNMPv3
```

#### 4. 配置NMS 管理权限

**命令**（Agent，PDF 第 444 页）

```text
[Agent]display snmp-agent usm-user
```

**回显（成功示例）**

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

**回显（成功示例）**

```text
Info: All switches of SNMP trap/notification will be open. Continue? [Y/N]:y
```

**命令**（Agent，PDF 第 446 页）

```text
[Agent]display snmp-agent target-host
```

**回显（成功示例）**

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

#### 2. 配置GRE Tunnel

**命令**（R1，PDF 第 449 页）

```text
[R1]display interface Tunnel 0/0/0
```

**回显（成功示例）**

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

#### 3. 配置基于GRE 接口的动态路由协议

**命令**（R1，PDF 第 451 页）

```text
[R1]display rip 1 neighbor
```

**回显（成功示例）**

```text
---------------------------------------------------------------------
 IP Address      Interface                   Type   Last-Heard-Time
---------------------------------------------------------------------
 172.16.1.2      Tunnel0/0/0                 RIP    0:0:7
 Number of RIP routes  : 1
```

### 14.4 配置NAT

#### 2. 配置静态NAT

**命令**（R1，PDF 第 456 页）

```text
<R1>display  nat  static
```

**回显（成功示例）**

```text
  Static Nat Information:
  Interface  : GigabitEthernet0/0/0
    Global IP/Port     : 202.169.10.5/----
    Inside IP/Port     : 10.1.1.1/----
    Protocol : ----
……
```

#### 3. 配置NAT Outbound

**命令**（R1，PDF 第 458 页）

```text
[R1]display nat outbound
```

**回显（成功示例）**

```text
 NAT Outbound Information:
 --------------------------------------------------------------------------
 Interface                     Acl     Address-group/IP/Interface      Type
 --------------------------------------------------------------------------
 GigabitEthernet0/0/0         2001                              1    no-pat
 --------------------------------------------------------------------------
  Total : 1
```

#### 4. 配置NAT Easy－IP

**命令**（R1，PDF 第 460 页）

```text
<R1>display  nat session protocol udp verbose
```

**回显（成功示例）**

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

**回显（成功示例）**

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

