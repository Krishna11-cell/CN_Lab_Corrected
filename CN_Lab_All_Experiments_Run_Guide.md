# Computer Networks Lab — Corrected Java Codebook (Windows 11)

**Basis:** Official CN Laboratory Journal (CS3213), Experiments 1–19.  
**Language:** Java (standard JDK; no third-party libraries).  
**Environment:** Windows 11 + VS Code / PowerShell.

This package uses the Java implementations embedded in the official journal as the source baseline. Java class names and run commands below match the included `.java` files.

## 0. Install and verify Java (only if not already installed)

Install a **JDK**, not just a JRE. Recommended: [Eclipse Temurin JDK downloads](https://adoptium.net/temurin/releases/). Select Windows, x64, and the `.msi` installer. During setup, enable **Add to PATH** and **Set JAVA_HOME** if offered.

Close and reopen VS Code, then open a new PowerShell terminal:

```powershell
java -version
javac -version
```

Both commands must work. `javac` is the compiler. If it is not recognized, confirm a JDK is installed and its `bin` directory is in the Windows PATH.

### Open this project

1. Extract the ZIP.
2. In VS Code choose **File → Open Folder** and select `CN_Lab_Corrected`.
3. Open the terminal with **Ctrl + `**.
4. In each experiment, run the commands from that experiment's folder.
5. For client/server experiments, open **two separate VS Code terminals**. Start the server/receiver first, then the client/sender.

> PowerShell note: if you are already in the project root, use `cd .\Q03_Hamming_Code` etc. If you open a terminal in a folder directly, skip the `cd` command.

## 1. Digital Line Encoding Techniques

**File:** `Q01_Line_Encoding/LineEncoding.java`  
**Schemes:** Unipolar NRZ, Polar NRZ-L, Polar NRZ-I, Polar RZ, Bipolar AMI, Manchester, Differential Manchester.

```powershell
cd .\Q01_Line_Encoding
javac LineEncoding.java
java LineEncoding
```

At `Choice:`, enter `8` to display all seven schemes. At `Bit stream`, enter:

```text
10110010
```

Enter `0` to exit. The console draws three signal rows (+V, 0V, -V) with half-bit slots.

## 2. Small Network Setup, Diagnostic Commands and VLAN Configuration

**No Java source file.** Use Windows commands and Cisco Packet Tracer.

### Part A — Windows diagnostics

Run these in Command Prompt or PowerShell (some require administrator privileges or Nmap installation):

```powershell
ipconfig /all
ping 192.168.5.12
arp -a
tracert google.com
pathping google.com
netstat -an
nbtstat -n
nslookup google.com
route print
nmap 127.0.0.1
```

Use the actual neighbour PC address in the `ping` command. The journal's example LAN uses `192.168.5.11`, `.12`, `.13` with mask `255.255.255.0`.

### Part B — VLAN 30 and VLAN 40

Topology: one 2960 switch (SW1), one router (R1), four PCs. Connect SW1 `Gi0/1` to R1 `Gi0/0`. PC1/PC2 are VLAN 30; PC3/PC4 are VLAN 40.

| Device | Address | VLAN / role |
|---|---|---|
| PC1 | 172.16.30.11/24, gateway 172.16.30.1 | VLAN 30 |
| PC2 | 172.16.30.12/24, gateway 172.16.30.1 | VLAN 30 |
| PC3 | 172.16.40.11/24, gateway 172.16.40.1 | VLAN 40 |
| PC4 | 172.16.40.12/24, gateway 172.16.40.1 | VLAN 40 |

**SW1 CLI:**

```text
enable
configure terminal
hostname SW1
vlan 30
 name LAB-A
vlan 40
 name LAB-B
exit
interface range fastEthernet 0/1 - 2
 switchport mode access
 switchport access vlan 30
interface range fastEthernet 0/3 - 4
 switchport mode access
 switchport access vlan 40
interface gigabitEthernet 0/1
 switchport mode trunk
end
write memory
```

**R1 CLI:**

```text
enable
configure terminal
hostname R1
interface gigabitEthernet 0/0
 no shutdown
exit
interface gigabitEthernet 0/0.30
 encapsulation dot1Q 30
 ip address 172.16.30.1 255.255.255.0
exit
interface gigabitEthernet 0/0.40
 encapsulation dot1Q 40
 ip address 172.16.40.1 255.255.255.0
end
write memory
```

Verify on SW1: `show vlan brief`, `show interfaces trunk`. On R1: `show ip interface brief`. From PC1, ping PC2 and PC3.

## 3. Error Detection and Correction with Hamming Code

**File:** `Q03_Hamming_Code/HammingCode.java`

This is the journal's general Hamming implementation. For a 7-bit data input it adds **four parity bits**, giving an **11-bit codeword**. It also accepts one 7-bit ASCII character.

```powershell
cd .\Q03_Hamming_Code
javac HammingCode.java
java HammingCode
```

**Test 1 — ASCII character with a single-bit error:**

```text
Input type: 1
Enter one character: H
Bit position to corrupt: 5
```

Expected key checks: `H` becomes `1001000`; transmitted codeword is `00110010000`; syndrome is `5`; corrected codeword is `00110010000`; recovered character is `H`.

**Test 2 — raw bit string without corruption:**

```text
Input type: 2
Enter data bits: 1011001
Bit position to corrupt: 0
```

`0` means no bit is changed. The program reports the recovered data.

**Important:** The bit position is 1-based in the complete codeword, including parity bits.

## 4. Error Detection using Cyclic Redundancy Check (CRC)

**File:** `Q04_CRC/CrcCheck.java`

```powershell
cd .\Q04_CRC
javac CrcCheck.java
java CrcCheck
```

Choose `1` for CRC-4, then enter:

```text
Data bits: 110010101
Positions to flip: [press Enter for a clean channel]
```

Expected clean result: CRC remainder `1011`, frame `1100101011011`, receiver remainder `0000`, frame accepted.

Run again and enter `3 4` at the bit-flip prompt. The receiver should report a non-zero remainder and reject the frame.

Other generator choices: `2` = CRC-8, `3` = CRC-16 CCITT, `4` = enter a custom generator bit string.

## 5. Stop-and-Wait (One-Bit Sliding Window) Protocol

**Files:** `SawReceiver.java`, `SawSender.java` in `Q05_Stop_and_Wait`.

**Terminal 1 — receiver:**

```powershell
cd .\Q05_Stop_and_Wait
javac SawReceiver.java SawSender.java
java SawReceiver
```

**Terminal 2 — sender:**

```powershell
cd .\Q05_Stop_and_Wait
java SawSender
```

Type a few messages, for example `Hello`, `How are you?`, then `EXIT`. The sender uses a 2-second timeout and alternates sequence numbers 0 and 1.

To demonstrate loss, stop the receiver and restart with explicit probabilities (values range from 0 to 1):

```powershell
java SawReceiver 6001 0.40 0.40
```

Then run `java SawSender` in Terminal 2. Frame and ACK loss cause retransmissions. Default receiver probabilities are 20% frame loss and 30% ACK loss.

## 6. Go-Back-N Sliding Window Protocol

**Files:** `GbnReceiver.java`, `GbnSender.java` in `Q06_Go_Back_N`.

**Terminal 1:**

```powershell
cd .\Q06_Go_Back_N
javac GbnReceiver.java GbnSender.java
java GbnReceiver
```

**Terminal 2:**

```powershell
cd .\Q06_Go_Back_N
java GbnSender
```

Defaults: 3 sequence bits, 12 frames, port 6002. The window size is \(2^m-1\), so for `m = 3`, the window is 7.

To use a smaller demonstration:

```powershell
java GbnSender 3 8 localhost 6002
```

Receiver options are `[port] [frameLoss] [ackLoss]`; sender options are `[m] [totalFrames] [host] [port]`. For example, restart the receiver with `java GbnReceiver 6002 0.20 0.10` to set 20% frame loss and 10% ACK loss.

## 7. Selective Repeat Sliding Window Protocol

**Files:** `SrReceiver.java`, `SrSender.java` in `Q07_Selective_Repeat`.

**Terminal 1:**

```powershell
cd .\Q07_Selective_Repeat
javac SrReceiver.java SrSender.java
java SrReceiver
```

**Terminal 2:**

```powershell
cd .\Q07_Selective_Repeat
java SrSender
```

Defaults: 3 sequence bits, 12 frames, port 6003. For 3 sequence bits the sequence space is 8 and the Selective Repeat window is 4.

Smaller demonstration:

```powershell
java SrSender 3 8 localhost 6003
```

Receiver options are `[port] [frameLoss] [ackLoss]`; sender options are `[m] [totalFrames] [host] [port]`. The receiver buffers out-of-order frames; the sender retransmits only frames whose individual timers expire.

## 8. Dynamic Routing with Single-Area OSPFv2

**No Java source file.** Configure the three-router triangle topology in Cisco Packet Tracer. All OSPF networks belong to area 0.

| Router | Interface | IP address | Connected network |
|---|---|---|---|
| R1 | Gi0/0 | 10.1.1.1/24 | LAN1, PC1 = 10.1.1.10 |
| R1 | Gi0/1 | 10.0.12.1/30 | R2 Gi0/1 |
| R1 | Gi0/2 | 10.0.13.1/30 | R3 Gi0/2 |
| R2 | Gi0/0 | 10.1.2.1/24 | LAN2, PC2 = 10.1.2.10 |
| R2 | Gi0/1 | 10.0.12.2/30 | R1 Gi0/1 |
| R2 | Gi0/2 | 10.0.23.1/30 | R3 Gi0/1 |
| R3 | Gi0/0 | 10.1.3.1/24 | LAN3, PC3 = 10.1.3.10 |
| R3 | Gi0/1 | 10.0.23.2/30 | R2 Gi0/2 |
| R3 | Gi0/2 | 10.0.13.2/30 | R1 Gi0/2 |

**R1 configuration from the journal:**

```text
enable
configure terminal
hostname R1
interface gigabitEthernet 0/0
 ip address 10.1.1.1 255.255.255.0
 no shutdown
interface gigabitEthernet 0/1
 ip address 10.0.12.1 255.255.255.252
 no shutdown
interface gigabitEthernet 0/2
 ip address 10.0.13.1 255.255.255.252
 no shutdown
exit
router ospf 1
 router-id 1.1.1.1
 network 10.1.1.0 0.0.0.255 area 0
 network 10.0.12.0 0.0.0.3 area 0
 network 10.0.13.0 0.0.0.3 area 0
 passive-interface gigabitEthernet 0/0
end
write memory
```

Configure R2 and R3 with their own interface addresses and OSPF area-0 network statements from the topology table. Verify using:

```text
show ip ospf neighbor
show ip route ospf
show ip protocols
show ip ospf interface brief
```

From PC1, test `ping 10.1.3.10` and `tracert 10.1.3.10`.

## 9. Dynamic Routing with RIP Version 2

**No Java source file.** Configure the three-router chain topology in Packet Tracer.

| Router | Interface | IP address | Connected network |
|---|---|---|---|
| R1 | Gi0/0 | 192.168.11.1/24 | LAN1, PC1 = 192.168.11.10 |
| R1 | Gi0/1 | 192.168.100.1/30 | R2 Gi0/1 |
| R2 | Gi0/1 | 192.168.100.2/30 | R1 Gi0/1 |
| R2 | Gi0/0 | 192.168.12.1/24 | LAN2, PC2 = 192.168.12.10 |
| R2 | Gi0/2 | 192.168.100.5/30 | R3 Gi0/1 |
| R3 | Gi0/1 | 192.168.100.6/30 | R2 Gi0/2 |
| R3 | Gi0/0 | 192.168.13.1/24 | LAN3, PC3 = 192.168.13.10 |

**R2 configuration from the journal:**

```text
enable
configure terminal
hostname R2
interface gigabitEthernet 0/0
 ip address 192.168.12.1 255.255.255.0
 no shutdown
interface gigabitEthernet 0/1
 ip address 192.168.100.2 255.255.255.252
 no shutdown
interface gigabitEthernet 0/2
 ip address 192.168.100.5 255.255.255.252
 no shutdown
exit
router rip
 version 2
 no auto-summary
 network 192.168.12.0
 network 192.168.100.0
 passive-interface gigabitEthernet 0/0
end
write memory
```

Configure R1 and R3 with their own connected networks and `router rip`, `version 2`, `no auto-summary`. Verify:

```text
show ip route rip
show ip protocols
show ip rip database
```

From PC1, test `ping 192.168.13.10` and `tracert 192.168.13.10`.

## 10. TCP Sockets: Greeting Exchange and File Transfer

**Files:** `TcpHelloServer.java`, `TcpHelloClient.java` in `Q10_TCP_Greeting_File`.

Create a test file in the experiment folder:

```powershell
Set-Content sample.txt "This is a TCP file transfer test."
```

**Terminal 1 — server:**

```powershell
cd .\Q10_TCP_Greeting_File
javac TcpHelloServer.java TcpHelloClient.java
java TcpHelloServer
```

**Terminal 2 — client:**

```powershell
cd .\Q10_TCP_Greeting_File
java TcpHelloClient sample.txt
```

The default port is 6010. The client and server exchange greetings, then the client uploads the file. The server stores it in `server_store`. Compare the original and stored file sizes:

```powershell
Get-Item .\sample.txt
Get-Item .\server_store\sample.txt
```

Optional arguments: `java TcpHelloServer 6010`; `java TcpHelloClient sample.txt localhost 6010`.

## 11. TCP Sockets: Arithmetic and Trigonometric Calculator

**Files:** `CalcServer.java`, `CalcClient.java` in `Q11_TCP_Calculator`.

**Terminal 1:**

```powershell
cd .\Q11_TCP_Calculator
javac CalcServer.java CalcClient.java
java CalcServer
```

**Terminal 2:**

```powershell
cd .\Q11_TCP_Calculator
java CalcClient
```

Try these requests at `calc>`:

```text
add 12 5
mul 7 8
div 7 0
mod 17 5
pow 2 10
sqrt 144
log 100
ln 2.718281828
sin 30
cos 60
tan 45
quit
```

Trigonometric angles are in degrees. The default port is 6011. The server handles multiple clients using a separate thread per connection.

## 12. TCP Sockets: Audio and Video File Transfer

**Files:** `MediaServer.java`, `MediaClient.java` in `Q12_TCP_Media`.

Create a folder named `media_share` inside `Q12_TCP_Media` and copy one audio file (for example `.mp3`) and one video file (for example `.mp4`) into it.

**Terminal 1 — server:**

```powershell
cd .\Q12_TCP_Media
javac MediaServer.java MediaClient.java
java MediaServer
```

**Terminal 2 — client:**

```powershell
cd .\Q12_TCP_Media
java MediaClient
```

The client lists files available on the server. Type the exact filename to download it. Downloads are saved in `media_downloads`. The program prints progress, elapsed time and SHA-256 hashes; the final integrity check should say `PASSED`.

Default port: 6012. Optional server form: `java MediaServer media_share 6012`.

## 13. UDP Sockets: Script, Text, Audio and Video File Transfer

**Files:** `UdpFileServer.java`, `UdpFileClient.java` in `Q13_UDP_Reliable_File`.

**Terminal 1 — receiver/server:**

```powershell
cd .\Q13_UDP_Reliable_File
javac UdpFileServer.java UdpFileClient.java
java UdpFileServer
```

Create a quick test file in the experiment folder:

```powershell
Set-Content sample.txt "Reliable UDP file transfer test."
```

**Terminal 2 — sender/client:**

```powershell
cd .\Q13_UDP_Reliable_File
java UdpFileClient sample.txt
```

Replace `sample.txt` with the path to another real file. Try `.txt`, `.java` or `.ps1`, `.mp3`, and `.mp4`. The receiver saves files in `udp_received` and checks CRC-32. Default port: 6013; default simulated drop probability: 10%.

To disable simulated loss for a clean test, restart the receiver with:

```powershell
java UdpFileServer 6013 0
```

Optional client form: `java UdpFileClient "C:\full\path\file.mp3" localhost 6013`.

## 14. Packet Format Analysis using Wireshark

**No Java source file.** Install/open Wireshark and select the active network interface.

1. Start capture.
2. Generate traffic: ping a host, open a website, or run `nslookup`.
3. Stop capture.
4. Select packets and inspect Ethernet II, IPv4, TCP and UDP fields.
5. Use these display filters:

| Goal | Wireshark display filter |
|---|---|
| ICMP echo | `icmp` |
| DNS over UDP | `udp.port == 53` |
| HTTP | `tcp.port == 80` |
| Initial TCP SYN | `tcp.flags.syn == 1 && tcp.flags.ack == 0` |
| One TCP conversation | `tcp.stream eq 0` |
| ARP | `arp` |

Know the minimum header sizes: Ethernet II 14 bytes, IPv4 20 bytes, TCP 20 bytes, UDP 8 bytes.

## 15. Subnetting and IP Addressing in Cisco Packet Tracer

**No Java source file.** The journal divides `192.168.50.0/24` into four `/26` subnets.

| Department | Network | Usable host range | Broadcast | Gateway |
|---|---|---|---|---|
| Accounts | 192.168.50.0/26 | .1 – .62 | 192.168.50.63 | 192.168.50.1 |
| HR | 192.168.50.64/26 | .65 – .126 | 192.168.50.127 | 192.168.50.65 |
| IT | 192.168.50.128/26 | .129 – .190 | 192.168.50.191 | 192.168.50.129 |
| Reserved | 192.168.50.192/26 | .193 – .254 | 192.168.50.255 | — |

Subnet mask: `255.255.255.192`. Configure router interfaces:

```text
enable
configure terminal
hostname R1
interface gigabitEthernet 0/0
 ip address 192.168.50.1 255.255.255.192
 no shutdown
interface gigabitEthernet 0/1
 ip address 192.168.50.65 255.255.255.192
 no shutdown
interface gigabitEthernet 0/2
 ip address 192.168.50.129 255.255.255.192
 no shutdown
end
write memory
```

Verify on the router with `show ip interface brief` and `show ip route`. Test inter-subnet connectivity using the journal's sample pings `192.168.50.140` and `192.168.50.70` from the appropriate PCs.

## 16. DNS Lookup: Forward and Reverse Resolution

**File:** `Q16_DNS_Lookup/DnsLookup.java`

```powershell
cd .\Q16_DNS_Lookup
javac DnsLookup.java
java DnsLookup
```

Menu:
- Choose `1` for domain → IP. Try `google.com` and `wikipedia.org`.
- Choose `2` for IP → domain. Try `8.8.8.8` and `1.1.1.1`.
- Choose `3` to exit.

The program prints IPv4/IPv6 addresses and lookup time. Public DNS queries require an internet connection. A reverse lookup may legitimately have no PTR record.

## 17. Packet Header Analyzer Program (Ethernet, IP, TCP, UDP)

**File:** `Q17_Packet_Header_Analyzer/PacketHeaderAnalyzer.java`

```powershell
cd .\Q17_Packet_Header_Analyzer
javac PacketHeaderAnalyzer.java
java PacketHeaderAnalyzer
```

Menu:
- `1` — analyse built-in TCP sample.
- `2` — analyse built-in UDP sample.
- `3` — paste a captured frame as a hexadecimal stream.
- `0` — exit.

For a Wireshark packet: right-click the packet → **Copy → ...as a Hex Stream**, then paste it into option 3. The analyzer decodes Ethernet II, IPv4, TCP/UDP and verifies the IPv4 header checksum.

## 18. TCP Sockets: Multithreaded Chat Application

**Files:** `TcpChatServer.java`, `TcpChatClient.java` in `Q18_TCP_Multithreaded_Chat`.

**Terminal 1 — server:**

```powershell
cd .\Q18_TCP_Multithreaded_Chat
javac TcpChatServer.java TcpChatClient.java
java TcpChatServer
```

**Terminal 2 — first client:**

```powershell
cd .\Q18_TCP_Multithreaded_Chat
java TcpChatClient
```

Enter nickname `alice` when asked. Open a third terminal and run another client; enter `bob`.

Commands:
- Normal text — broadcast to everyone.
- `/list` — list online users.
- `/msg bob Hello` — private message to bob.
- `/quit` — leave chat.

Default port: 6018. The server creates a thread per client.

## 19. UDP Sockets: Multithreaded Chat Application

**Files:** `UdpChatServer.java`, `UdpChatClient.java` in `Q19_UDP_Multithreaded_Chat`.

**Terminal 1 — server:**

```powershell
cd .\Q19_UDP_Multithreaded_Chat
javac UdpChatServer.java UdpChatClient.java
java UdpChatServer
```

**Terminal 2 — client 1:**

```powershell
cd .\Q19_UDP_Multithreaded_Chat
java UdpChatClient alice
```

**Terminal 3 — client 2:**

```powershell
cd .\Q19_UDP_Multithreaded_Chat
java UdpChatClient bob
```

Commands:
- Normal text — broadcast to registered users.
- `/list` — ask for online users.
- `/quit` — unregister and leave.

Default port: 6019. UDP has no connection setup; clients register their addresses with JOIN datagrams. The client waits for the server's welcome response before accepting chat input, avoiding a race where an immediate `/list` could arrive before registration is processed. The server uses a receive loop and worker pool.

## Troubleshooting

| Problem | What to check |
|---|---|
| `javac` is not recognized | Install a JDK and add its `bin` directory to PATH; reopen VS Code. |
| `Could not find or load main class` | Run `java ClassName` from the folder containing the compiled class; do not add `.java`. |
| `Connection refused` | Start the receiver/server first; confirm both programs use the same port. |
| `Address already in use` | Stop the earlier server process or choose another port consistently on both sides. |
| File not found | Use the correct filename/path; quote paths containing spaces. |
| DNS lookup fails | Check internet access and try another domain/IP. |
| Packet Tracer ping fails | Check cables, interface status, IP/mask/gateway, VLAN access ports and trunk configuration. |

## Verification performed on this package

- All **23 Java source files** compile successfully with `javac`.
- Standalone smoke runs were performed for Experiments 1, 3, 4 and 17.
- Local client/server smoke runs were performed for Experiments 5, 6, 7, 10, 11, 12, 13, 18 and 19.
- The Hamming test with ASCII `H` produced data `1001000`, a four-parity-bit 11-bit codeword `00110010000`, detected an injected error at position 5, and recovered `H`.
- Experiment 12's SHA-256 check and Experiment 13's CRC-32 check passed in the local transfer tests.

**Practical note:** Experiments 2, 8, 9, 14 and 15 require the relevant Windows networking tools, Wireshark or Cisco Packet Tracer. Their results depend on your actual topology and machine, so use live screenshots/output rather than treating illustrative output as proof of execution.
